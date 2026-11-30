package mg.alphaprod.mreservation.domain

import android.net.Uri
import android.util.Base64
import mg.alphaprod.mreservation.data.AppDatabase
import mg.alphaprod.mreservation.data.Category
import mg.alphaprod.mreservation.data.CategoryOption
import mg.alphaprod.mreservation.data.Establishment
import mg.alphaprod.mreservation.data.Reservation
import mg.alphaprod.mreservation.data.ReservationLine
import mg.alphaprod.mreservation.data.Service
import mg.alphaprod.mreservation.data.ServiceOption
import androidx.room.withTransaction
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Export / restauration d'une sauvegarde complète.
 *
 * Format (version 1) :
 * ```json
 * {
 *   "format": "myreservation.backup",
 *   "version": 1,
 *   "createdAt": "2026-06-12T10:00:00Z",
 *   "encrypted": false,
 *   "checksum": "<sha256 hex du champ payload>",
 *   "payload": { ...données... }
 * }
 * ```
 * Si un mot de passe est fourni, `payload` est une chaîne chiffrée
 * AES-256-GCM (clé dérivée par PBKDF2-SHA256, 120 000 itérations) contenant
 * `iv` et `data` en base64. Sans mot de passe, `payload` est l'objet JSON brut.
 *
 * La restauration **remplace** toutes les données existantes, dans une seule
 * transaction : une interruption laisse la base dans son état précédent.
 */
object BackupManager {

    const val FORMAT = "myreservation.backup"
    const val VERSION = 3
    private const val PBKDF2_ITERATIONS = 120_000
    private const val GCM_TAG_BITS = 128

    sealed class BackupException(message: String) : Exception(message) {
        class Invalid(message: String) : BackupException(message)
        class UnsupportedVersion(val version: Int) : BackupException("version=$version")
        class ChecksumMismatch : BackupException("checksum")
        class WrongPassword : BackupException("password")
        class Io(message: String) : BackupException(message)
    }

    // ---------------------------------------------------------------- export

    suspend fun exportJson(db: AppDatabase, password: String?): String {
        val payload = JSONObject().apply {
            put("establishment", establishmentArray(db))
            put("categories", categoryArray(db))
            put("options", optionArray(db))
            put("serviceOptions", serviceOptionArray(db))
            put("services", serviceArray(db))
            put("reservations", reservationArray(db))
            put("lines", lineArray(db))
        }.toString()

        val checksum = sha256Hex(payload)
        val envelope = JSONObject().apply {
            put("format", FORMAT)
            put("version", VERSION)
            put("createdAt", java.time.Instant.now().toString())
            put("checksum", checksum)
            if (password.isNullOrEmpty()) {
                put("encrypted", false)
                put("payload", JSONObject(payload))
            } else {
                put("encrypted", true)
                put("payload", encrypt(payload, password))
            }
        }
        return envelope.toString(2)
    }

    fun writeBackup(context: android.content.Context, uri: Uri, json: String) {
        try {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: throw BackupException.Io("cannot open")
        } catch (e: BackupException) {
            throw e
        } catch (e: Exception) {
            throw BackupException.Io(e.message ?: "io")
        }
    }

    // --------------------------------------------------------------- import

    /** Lit le fichier et retourne l'enveloppe : permet de savoir si un mot de passe est demandé. */
    fun readEnvelope(context: android.content.Context, uri: Uri): JSONObject {
        val text = try {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
                ?: throw BackupException.Io("cannot open")
        } catch (e: BackupException) {
            throw e
        } catch (e: Exception) {
            throw BackupException.Io(e.message ?: "io")
        }
        return parseEnvelope(text)
    }

    fun isEncrypted(envelope: JSONObject): Boolean = envelope.optBoolean("encrypted", false)

    private fun parseEnvelope(text: String): JSONObject {
        val env = try {
            JSONObject(text)
        } catch (e: Exception) {
            throw BackupException.Invalid("not json")
        }
        if (env.optString("format") != FORMAT) throw BackupException.Invalid("format")
        val version = env.optInt("version", -1)
        if (version < 1) throw BackupException.Invalid("version")
        if (version > VERSION) throw BackupException.UnsupportedVersion(version)
        val payloadString = when (env.optBoolean("encrypted", false)) {
            false -> env.optJSONObject("payload")?.toString() ?: throw BackupException.Invalid("payload")
            true -> env.optString("payload", "")
        }
        val expected = env.optString("checksum", "")
        if (expected.isEmpty() || !constantTimeEquals(expected, sha256Hex(payloadString))) {
            throw BackupException.ChecksumMismatch()
        }
        return env
    }

    /**
     * Remplace toutes les données par celles du fichier, dans UNE transaction.
     * Appeler uniquement après confirmation de l'utilisateur.
     */
    suspend fun restore(context: android.content.Context, db: AppDatabase, uri: Uri, password: String?) {
        val env = readEnvelope(context, uri)
        val payloadString = if (isEncrypted(env)) {
            if (password.isNullOrEmpty()) throw BackupException.WrongPassword()
            decrypt(env.optString("payload", ""), password)
        } else {
            env.optJSONObject("payload")?.toString() ?: throw BackupException.Invalid("payload")
        }

        val payload = try {
            JSONObject(payloadString)
        } catch (e: Exception) {
            throw BackupException.Invalid("payload")
        }

        val establishment = payload.optJSONArray("establishment")?.let { parseEstablishment(it) }
            ?: throw BackupException.Invalid("establishment")
        val categories = payload.optJSONArray("categories")?.let { parseCategories(it) }
            ?: throw BackupException.Invalid("categories")
        val options = payload.optJSONArray("options")?.let { parseOptions(it) }
            ?: emptyList()
        val serviceOptions = payload.optJSONArray("serviceOptions")?.let { parseServiceOptions(it) }
            ?: emptyList()
        val services = payload.optJSONArray("services")?.let { parseServices(it) }
            ?: throw BackupException.Invalid("services")
        val reservations = payload.optJSONArray("reservations")?.let { parseReservations(it) }
            ?: throw BackupException.Invalid("reservations")
        val lines = payload.optJSONArray("lines")?.let { parseLines(it) }
            ?: throw BackupException.Invalid("lines")

        db.withTransaction {
            val dao = db.backupDao()
            dao.clearLines()
            dao.clearReservations()
            dao.clearServices()
            dao.clearOptions()
            dao.clearServiceOptions()
            dao.clearCategories()
            dao.clearEstablishment()

            db.establishmentDao().upsert(establishment)
            for (c in categories) db.categoryDao().insert(c)
            for (o in options) db.categoryOptionDao().insert(o)
            for (s in services) db.serviceDao().insert(s)
            for (o in serviceOptions) db.serviceOptionDao().insert(o)
            for (r in reservations) db.reservationDao().insert(r)
            db.reservationDao().insertLines(lines)
        }
    }

    // ---------------------------------------------------------- sérialisation

    private suspend fun establishmentArray(db: AppDatabase): JSONArray = JSONArray().apply {
        for (e in db.backupDao().allEstablishments()) {
            put(JSONObject().apply {
                put("id", e.id)
                put("name", e.name)
                put("currency", e.currency)
                put("timezone", e.timezone)
                put("createdAt", e.createdAt)
            })
        }
    }

    private suspend fun categoryArray(db: AppDatabase): JSONArray = JSONArray().apply {
        for (c in db.backupDao().allCategories()) {
            put(JSONObject().apply {
                put("id", c.id)
                put("name", c.name)
                put("sortOrder", c.sortOrder)
                put("archived", c.archived)
            })
        }
    }

    private suspend fun optionArray(db: AppDatabase): JSONArray = JSONArray().apply {
        for (o in db.backupDao().allOptions()) {
            put(JSONObject().apply {
                put("id", o.id)
                put("categoryId", o.categoryId)
                put("name", o.name)
                put("description", o.description)
                put("sortOrder", o.sortOrder)
                put("archived", o.archived)
            })
        }
    }

    private suspend fun serviceOptionArray(db: AppDatabase): JSONArray = JSONArray().apply {
        for (o in db.backupDao().allServiceOptions()) {
            put(JSONObject().apply {
                put("id", o.id)
                put("serviceId", o.serviceId)
                put("name", o.name)
                put("description", o.description)
                put("sortOrder", o.sortOrder)
                put("archived", o.archived)
            })
        }
    }

    private suspend fun serviceArray(db: AppDatabase): JSONArray = JSONArray().apply {
        for (s in db.backupDao().allServices()) {
            put(JSONObject().apply {
                put("id", s.id)
                put("categoryId", s.categoryId)
                put("name", s.name)
                put("description", s.description)
                put("price", s.price)
                put("unit", s.unit.name)
                put("capacity", s.capacity)
                put("occupancyMode", s.occupancyMode.name)
                put("active", s.active)
                put("archived", s.archived)
                put("sortOrder", s.sortOrder)
            })
        }
    }

    private suspend fun reservationArray(db: AppDatabase): JSONArray = JSONArray().apply {
        for (r in db.backupDao().allReservations()) {
            put(JSONObject().apply {
                put("id", r.id)
                put("reference", r.reference)
                put("clientName", r.clientName)
                put("clientPhone", r.clientPhone)
                put("clientEmail", r.clientEmail)
                put("status", r.status.name)
                put("paymentStatus", r.paymentStatus.name)
                put("total", r.total)
                put("deposit", r.deposit)
                put("notes", r.notes)
                put("createdAt", r.createdAt)
                put("startDay", r.startDay)
                put("endDay", r.endDay)
                put("selectedOptions", r.selectedOptions)
            })
        }
    }

    private suspend fun lineArray(db: AppDatabase): JSONArray = JSONArray().apply {
        for (l in db.backupDao().allLines()) {
            put(JSONObject().apply {
                put("id", l.id)
                put("reservationId", l.reservationId)
                put("serviceId", l.serviceId)
                put("serviceName", l.serviceName)
                put("unitPrice", l.unitPrice)
                put("unit", l.unit.name)
                put("quantity", l.quantity)
                put("startDay", l.startDay)
                put("endDay", l.endDay)
                if (l.startTime != null) put("startTime", l.startTime)
                if (l.endTime != null) put("endTime", l.endTime)
                put("lineTotal", l.lineTotal)
            })
        }
    }

    private fun parseEstablishment(a: JSONArray): Establishment {
        val o = a.optJSONObject(0) ?: throw BackupException.Invalid("establishment")
        return Establishment(
            id = o.optLong("id", 1),
            name = o.getString("name"),
            currency = o.optString("currency", "Ar"),
            timezone = o.optString("timezone", "Indian/Antananarivo"),
            createdAt = o.optLong("createdAt", System.currentTimeMillis())
        )
    }

    private fun parseCategories(a: JSONArray): List<Category> = (0 until a.length()).map { i ->
        val o = a.getJSONObject(i)
        Category(
            id = o.optLong("id"),
            name = o.getString("name"),
            sortOrder = o.optInt("sortOrder"),
            archived = o.optBoolean("archived", false)
        )
    }

    private fun parseOptions(a: JSONArray): List<CategoryOption> = (0 until a.length()).map { i ->
        val o = a.getJSONObject(i)
        CategoryOption(
            id = o.optLong("id"),
            categoryId = o.getLong("categoryId"),
            name = o.getString("name"),
            description = o.optString("description"),
            sortOrder = o.optInt("sortOrder"),
            archived = o.optBoolean("archived", false)
        )
    }

    private fun parseServiceOptions(a: JSONArray): List<ServiceOption> = (0 until a.length()).map { i ->
        val o = a.getJSONObject(i)
        ServiceOption(
            id = o.optLong("id"),
            serviceId = o.getLong("serviceId"),
            name = o.getString("name"),
            description = o.optString("description"),
            sortOrder = o.optInt("sortOrder"),
            archived = o.optBoolean("archived", false)
        )
    }

    private fun parseServices(a: JSONArray): List<Service> = (0 until a.length()).map { i ->
        val o = a.getJSONObject(i)
        Service(
            id = o.optLong("id"),
            categoryId = o.getLong("categoryId"),
            name = o.getString("name"),
            description = o.optString("description"),
            price = o.optLong("price"),
            unit = mg.alphaprod.mreservation.data.PricingUnit.valueOf(o.getString("unit")),
            capacity = o.optInt("capacity"),
            occupancyMode = mg.alphaprod.mreservation.data.OccupancyMode.valueOf(
                o.getString("occupancyMode")
            ),
            active = o.optBoolean("active", true),
            archived = o.optBoolean("archived", false),
            sortOrder = o.optInt("sortOrder")
        )
    }

    private fun parseReservations(a: JSONArray): List<Reservation> = (0 until a.length()).map { i ->
        val o = a.getJSONObject(i)
        Reservation(
            id = o.optLong("id"),
            reference = o.getString("reference"),
            clientName = o.getString("clientName"),
            clientPhone = o.optString("clientPhone"),
            clientEmail = o.optString("clientEmail"),
            status = mg.alphaprod.mreservation.data.ReservationStatus.valueOf(o.getString("status")),
            paymentStatus = mg.alphaprod.mreservation.data.PaymentStatus.valueOf(
                o.getString("paymentStatus")
            ),
            total = o.optLong("total"),
            deposit = o.optLong("deposit"),
            notes = o.optString("notes"),
            createdAt = o.optLong("createdAt"),
            startDay = o.optLong("startDay"),
            endDay = o.optLong("endDay"),
            selectedOptions = o.optString("selectedOptions", "")
        )
    }

    private fun parseLines(a: JSONArray): List<ReservationLine> = (0 until a.length()).map { i ->
        val o = a.getJSONObject(i)
        ReservationLine(
            id = o.optLong("id"),
            reservationId = o.getLong("reservationId"),
            serviceId = o.getLong("serviceId"),
            serviceName = o.getString("serviceName"),
            unitPrice = o.optLong("unitPrice"),
            unit = mg.alphaprod.mreservation.data.PricingUnit.valueOf(o.getString("unit")),
            quantity = o.optInt("quantity", 1),
            startDay = o.getLong("startDay"),
            endDay = o.getLong("endDay"),
            startTime = if (o.has("startTime")) o.getInt("startTime") else null,
            endTime = if (o.has("endTime")) o.getInt("endTime") else null,
            lineTotal = o.optLong("lineTotal")
        )
    }

    // -------------------------------------------------------------- cryptage

    private fun sha256Hex(s: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(s.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var diff = 0
        for (i in a.indices) diff = diff or (a[i].code xor b[i].code)
        return diff == 0
    }

    private fun deriveKey(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, 256)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    }

    private fun encrypt(plaintext: String, password: String): String {
        val salt = ByteArray(16).also { java.security.SecureRandom().nextBytes(it) }
        val iv = ByteArray(12).also { java.security.SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(
            Cipher.ENCRYPT_MODE,
            SecretKeySpec(deriveKey(password, salt), "AES"),
            GCMParameterSpec(GCM_TAG_BITS, iv)
        )
        val ct = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        return JSONObject().apply {
            put("kdf", "PBKDF2WithHmacSHA256")
            put("iterations", PBKDF2_ITERATIONS)
            put("salt", Base64.encodeToString(salt, Base64.NO_WRAP))
            put("iv", Base64.encodeToString(iv, Base64.NO_WRAP))
            put("data", Base64.encodeToString(ct, Base64.NO_WRAP))
        }.toString()
    }

    private fun decrypt(payloadString: String, password: String): String {
        val o = try {
            JSONObject(payloadString)
        } catch (e: Exception) {
            throw BackupException.Invalid("encrypted payload")
        }
        val salt = Base64.decode(o.getString("salt"), Base64.NO_WRAP)
        val iv = Base64.decode(o.getString("iv"), Base64.NO_WRAP)
        val data = Base64.decode(o.getString("data"), Base64.NO_WRAP)
        val iterations = o.optInt("iterations", PBKDF2_ITERATIONS)
        return try {
            val spec = PBEKeySpec(password.toCharArray(), salt, iterations, 256)
            val key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(data), Charsets.UTF_8)
        } catch (e: Exception) {
            throw BackupException.WrongPassword()
        }
    }
}
