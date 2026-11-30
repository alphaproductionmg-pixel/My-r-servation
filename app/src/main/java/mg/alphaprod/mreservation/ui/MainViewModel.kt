package mg.alphaprod.mreservation.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mg.alphaprod.mreservation.data.AppDatabase
import mg.alphaprod.mreservation.data.Category
import mg.alphaprod.mreservation.data.CategoryOption
import mg.alphaprod.mreservation.data.Establishment
import mg.alphaprod.mreservation.data.OptionSnapshot
import mg.alphaprod.mreservation.data.PaymentStatus
import mg.alphaprod.mreservation.data.Reservation
import mg.alphaprod.mreservation.data.ReservationLine
import mg.alphaprod.mreservation.data.ReservationStatus
import mg.alphaprod.mreservation.data.Service
import mg.alphaprod.mreservation.data.ServiceOption
import mg.alphaprod.mreservation.data.SettingsStore
import mg.alphaprod.mreservation.domain.Availability
import mg.alphaprod.mreservation.domain.BackupManager
import mg.alphaprod.mreservation.domain.CheckLine
import mg.alphaprod.mreservation.domain.ConflictInfo
import mg.alphaprod.mreservation.domain.Format
import androidx.room.withTransaction
import java.time.LocalDate
import org.json.JSONArray
import org.json.JSONObject

/** Brouillon d'une ligne de réservation saisi dans l'interface. */
data class LineDraft(
    val serviceId: Long,
    val quantity: Int,
    val startDay: Long,
    val endDay: Long,
    val startTime: Int? = null,
    val endTime: Int? = null
)

/** Brouillon complet d'une réservation (nouvelle ou en cours d'édition). */
data class ReservationDraft(
    val id: Long = 0,
    val clientName: String,
    val clientPhone: String = "",
    val clientEmail: String = "",
    val status: ReservationStatus = ReservationStatus.CONFIRMED,
    val paymentStatus: PaymentStatus = PaymentStatus.UNPAID,
    val deposit: Long = 0,
    val notes: String = "",
    val selectedOptions: List<OptionSnapshot> = emptyList(),
    val lines: List<LineDraft>
)

sealed class SaveResult {
    data class Success(val id: Long) : SaveResult()
    data class Conflicts(val conflicts: List<ConflictInfo>) : SaveResult()
    data class Failure(val message: String?) : SaveResult()
}

/**
 * Point d'entrée unique de l'interface : flux Room réactifs et opérations
 * métier (écritures atomiques, sauvegardes).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val db = AppDatabase.get(app)
    private val settingsStore = SettingsStore(app)
    private val context get() = getApplication<Application>()

    // ------------------------------------------------------------ préférences
    val language: StateFlow<String> = settingsStore.language
    fun setLanguage(code: String) = settingsStore.setLanguage(code)

    // -------------------------------------------------------------- démarrage
    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready

    init {
        viewModelScope.launch {
            db.establishmentDao().get()
            _ready.value = true
        }
    }

    // ------------------------------------------------------------------ flux
    val establishment: StateFlow<Establishment?> = db.establishmentDao().observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val categories: StateFlow<List<Category>> = db.categoryDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val services: StateFlow<List<Service>> = db.serviceDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categoryOptions: StateFlow<List<CategoryOption>> = db.categoryOptionDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val serviceOptions: StateFlow<List<ServiceOption>> = db.serviceOptionDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allReservations: StateFlow<List<Reservation>> = db.reservationDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val today = MutableStateFlow(Format.today())

    val dayLines: StateFlow<List<ReservationLine>> = today
        .flatMapLatest { db.reservationDao().observeLinesOnDay(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dayBookings: StateFlow<List<Reservation>> = today
        .flatMapLatest { db.reservationDao().observeOnDay(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val upcoming: StateFlow<List<Reservation>> = today
        .flatMapLatest { db.reservationDao().observeUpcoming(it, 20) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun refreshToday() {
        today.value = Format.today()
    }

    fun reservationsOnDay(day: Long) = db.reservationDao().observeOnDay(day)

    // ------------------------------------------------- recherche / filtres UI
    val searchQuery = MutableStateFlow("")
    val statusFilter = MutableStateFlow<ReservationStatus?>(null)

    val filteredReservations: StateFlow<List<Reservation>> =
        combine(allReservations, searchQuery, statusFilter) { list, query, status ->
            list.filter { r ->
                (status == null || r.status == status) &&
                    (query.isBlank() ||
                        r.clientName.contains(query, ignoreCase = true) ||
                        r.reference.contains(query, ignoreCase = true))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ------------------------------------------------------------- catalogue
    val selectedCategoryId = MutableStateFlow<Long?>(null)
    val showArchivedCategories = MutableStateFlow(false)
    val showArchivedServices = MutableStateFlow(false)

    fun servicesOfCategory(categoryId: Long?): List<Service> =
        services.value.filter { it.categoryId == categoryId }

    // ------------------------------------------------------- établissement
    suspend fun createEstablishment(name: String, currency: String, timezone: String) {
        db.establishmentDao().upsert(
            Establishment(id = 1, name = name, currency = currency, timezone = timezone)
        )
    }

    suspend fun updateEstablishment(name: String, currency: String, timezone: String) {
        val current = db.establishmentDao().get() ?: return
        db.establishmentDao().upsert(
            current.copy(name = name, currency = currency, timezone = timezone)
        )
    }

    // ------------------------------------------------------------ catégories
    suspend fun addCategory(name: String) {
        val sort = db.categoryDao().nextSortOrder()
        db.categoryDao().insert(Category(name = name.trim(), sortOrder = sort))
    }

    suspend fun renameCategory(id: Long, name: String) = db.categoryDao().rename(id, name.trim())

    suspend fun setCategoryArchived(id: Long, archived: Boolean) =
        db.categoryDao().setArchived(id, archived)

    suspend fun moveCategory(id: Long, up: Boolean) {
        val list = db.categoryDao().listActive()
        val index = list.indexOfFirst { it.id == id }
        if (index < 0) return
        val other = if (up) index - 1 else index + 1
        if (other < 0 || other >= list.size) return
        db.categoryDao().setSortOrder(list[index].id, list[other].sortOrder)
        db.categoryDao().setSortOrder(list[other].id, list[index].sortOrder)
    }

    // -------------------------------------------------------------- services
    /** Enregistre le service et retourne son id (pour rattacher les options). */
    suspend fun saveService(service: Service): Long {
        return if (service.id == 0L) {
            val sort = db.serviceDao().nextSortOrder(service.categoryId)
            db.serviceDao().insert(service.copy(sortOrder = sort))
        } else {
            db.serviceDao().update(service)
            service.id
        }
    }

    /**
     * Remplace les options d'un service par celles saisies par l'utilisateur
     * dans la fiche service (nom + description, ajout libre).
     */
    suspend fun replaceServiceOptions(serviceId: Long, drafts: List<Pair<String, String>>) {
        db.serviceOptionDao().deleteAllForService(serviceId)
        drafts.forEachIndexed { index, (name, description) ->
            db.serviceOptionDao().insert(
                ServiceOption(
                    serviceId = serviceId,
                    name = name,
                    description = description,
                    sortOrder = index
                )
            )
        }
    }

    suspend fun setServiceArchived(id: Long, archived: Boolean) =
        db.serviceDao().setArchived(id, archived)

    suspend fun setServiceActive(id: Long, active: Boolean) =
        db.serviceDao().setActive(id, active)

    // ------------------------------------------------------ options (catégorie)
    suspend fun saveOption(option: CategoryOption) {
        if (option.id == 0L) {
            val sort = db.categoryOptionDao().nextSortOrder(option.categoryId)
            db.categoryOptionDao().insert(option.copy(sortOrder = sort))
        } else {
            db.categoryOptionDao().update(option)
        }
    }

    suspend fun deleteOption(id: Long) = db.categoryOptionDao().delete(id)

    // ------------------------------------------------------------ réservations
    suspend fun getReservation(id: Long): Reservation? = db.reservationDao().get(id)

    suspend fun getLines(id: Long): List<ReservationLine> = db.reservationDao().linesOf(id)

    /** Reconstruit les options choisies (JSON) pour l'édition. */
    fun parseReservationOptions(reservation: Reservation): List<OptionSnapshot> =
        optionsFromJson(reservation.selectedOptions)

    suspend fun getService(id: Long): Service? = db.serviceDao().get(id)

    private fun optionsToJson(list: List<OptionSnapshot>): String =
        JSONArray().apply {
            for (o in list) {
                put(
                    JSONObject().apply {
                        put("optionId", o.optionId)
                        put("name", o.name)
                        put("description", o.description)
                    }
                )
            }
        }.toString()

    private fun optionsFromJson(json: String): List<OptionSnapshot> =
        if (json.isBlank()) emptyList()
        else try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                OptionSnapshot(
                    optionId = o.optLong("optionId"),
                    name = o.optString("name"),
                    description = o.optString("description")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }

    /**
     * Enregistrement atomique : contrôle de disponibilité + écriture dans la
     * MÊME transaction. Si un conflit est détecté, rien n'est écrit.
     */
    suspend fun saveReservation(draft: ReservationDraft): SaveResult =
        withContext(Dispatchers.IO) {
            try {
                db.withTransaction {
                    if (draft.lines.isEmpty()) {
                        return@withTransaction SaveResult.Failure("no-lines")
                    }

                    // Construction des lignes avec snapshots de prix.
                    val built = mutableListOf<Pair<LineDraft, ReservationLine>>()
                    for (d in draft.lines) {
                        val service = db.serviceDao().get(d.serviceId)
                            ?: return@withTransaction SaveResult.Failure("missing-service")
                        val (start, end) = Availability.normalize(d.startDay, d.endDay)
                        val line = ReservationLine(
                            reservationId = draft.id,
                            serviceId = service.id,
                            serviceName = service.name,
                            unitPrice = service.price,
                            unit = service.unit,
                            quantity = d.quantity.coerceAtLeast(1),
                            startDay = start,
                            endDay = end,
                            startTime = d.startTime,
                            endTime = d.endTime,
                            lineTotal = Format.lineTotal(
                                service.price, d.quantity.coerceAtLeast(1), service.unit, start, end
                            )
                        )
                        built += d to line
                    }

                    // Contrôle de conflits dans la transaction.
                    val checkLines = built.map { (_, line) ->
                        val service = db.serviceDao().get(line.serviceId)!!
                        CheckLine(
                            serviceId = service.id,
                            serviceName = service.name,
                            capacity = service.capacity,
                            occupancyMode = service.occupancyMode,
                            quantity = line.quantity,
                            startDay = line.startDay,
                            endDay = line.endDay
                        )
                    }
                    val conflicts = Availability.findConflicts(db, checkLines, draft.id)
                    if (conflicts.isNotEmpty()) {
                        return@withTransaction SaveResult.Conflicts(conflicts)
                    }

                    val lines = built.map { it.second }
                    val total = lines.sumOf { it.lineTotal }
                    val startDay = lines.minOf { it.startDay }
                    val endDay = lines.maxOf { it.endDay }
                    val deposit = draft.deposit.coerceIn(0L, total)

                    val reservationId = if (draft.id == 0L) {
                        val prefix = "R-${LocalDate.now().year}-"
                        val seq = db.reservationDao().countWithReferencePrefix(prefix) + 1
                        val reference = prefix + seq.toString().padStart(4, '0')
                        db.reservationDao().insert(
                            Reservation(
                                reference = reference,
                                clientName = draft.clientName.trim(),
                                clientPhone = draft.clientPhone.trim(),
                                clientEmail = draft.clientEmail.trim(),
                                status = draft.status,
                                paymentStatus = draft.paymentStatus,
                                total = total,
                                deposit = deposit,
                                notes = draft.notes,
                                startDay = startDay,
                                endDay = endDay,
                                selectedOptions = optionsToJson(draft.selectedOptions)
                            )
                        )
                    } else {
                        val existing = db.reservationDao().get(draft.id)
                            ?: return@withTransaction SaveResult.Failure("missing-reservation")
                        db.reservationDao().update(
                            existing.copy(
                                clientName = draft.clientName.trim(),
                                clientPhone = draft.clientPhone.trim(),
                                clientEmail = draft.clientEmail.trim(),
                                status = draft.status,
                                paymentStatus = draft.paymentStatus,
                                total = total,
                                deposit = deposit,
                                notes = draft.notes,
                                startDay = startDay,
                                endDay = endDay,
                                selectedOptions = optionsToJson(draft.selectedOptions)
                            )
                        )
                        db.reservationDao().deleteLines(draft.id)
                        draft.id
                    }

                    db.reservationDao().insertLines(
                        lines.map { it.copy(reservationId = reservationId) }
                    )
                    SaveResult.Success(reservationId)
                }
            } catch (e: Exception) {
                SaveResult.Failure(e.message)
            }
        }

    suspend fun setReservationStatus(id: Long, status: ReservationStatus) =
        withContext(Dispatchers.IO) {
            val r = db.reservationDao().get(id) ?: return@withContext
            db.reservationDao().update(r.copy(status = status))
        }

    suspend fun deleteReservation(id: Long) = withContext(Dispatchers.IO) {
        db.reservationDao().delete(id)
    }

    // ------------------------------------------------------------ sauvegarde
    suspend fun exportBackup(uri: Uri, password: String?): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val json = BackupManager.exportJson(db, password)
                BackupManager.writeBackup(context, uri, json)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    /** Lit l'enveloppe : permet de savoir si un mot de passe est nécessaire. */
    fun readBackupEncrypted(uri: Uri): Boolean =
        try {
            BackupManager.isEncrypted(BackupManager.readEnvelope(context, uri))
        } catch (e: Exception) {
            false
        }

    suspend fun restoreBackup(uri: Uri, password: String?): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                BackupManager.restore(context, db, uri, password)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
