package mg.alphaprod.mreservation.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Modèle de données local — version 1.
 *
 * Convention de dates : toutes les dates sont des `epochDay` (jours depuis
 * 1970-01-01, java.time.LocalDate.toEpochDay()).
 * L'intervalle d'une ligne est toujours **semi-ouvert** : [startDay, endDay).
 *  - Hébergement : startDay = arrivée, endDay = départ (le jour de départ est
 *    libéré et peut être re-réservé — règle « arrivée incluse, départ exclu »).
 *  - Autres prestations : startDay = date, endDay = date + 1 (jour unique) ou
 *    dernière journée + 1 pour une plage.
 */

/** Établissement : espace privé unique de l'installation (un responsable). */
@Entity(tableName = "establishment")
data class Establishment(
    @PrimaryKey val id: Long = 1,
    val name: String,
    val currency: String = "Ar",
    val timezone: String = "Indian/Antananarivo",
    val createdAt: Long = System.currentTimeMillis()
)

/** Catégorie personnalisable de l'établissement (ex. « Chambres », « Bateau »). */
@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val sortOrder: Int = 0,
    val archived: Boolean = false
)

/**
 * Option personnalisée créée manuellement par l'utilisateur DANS une
 * catégorie (nom + description libre). Ex. pour « Bateau » :
 * « Vue lac — bungalows face au lac ».
 */
@Entity(
    tableName = "category_options",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("categoryId")]
)
data class CategoryOption(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryId: Long,
    val name: String,
    val description: String = "",
    val sortOrder: Int = 0,
    val archived: Boolean = false
)

/**
 * Option ajoutée par l'utilisateur DIRECTEMENT sur un service, au moment où
 * il crée/édite ce service (ex. « Fabricant : Steinberg »). Descriptive.
 */
@Entity(
    tableName = "service_options",
    foreignKeys = [
        ForeignKey(
            entity = Service::class,
            parentColumns = ["id"],
            childColumns = ["serviceId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("serviceId")]
)
data class ServiceOption(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val serviceId: Long,
    val name: String,
    val description: String = "",
    val sortOrder: Int = 0,
    val archived: Boolean = false
)

/** Copie d'une option figée dans une ligne de réservation (historique). */
data class OptionSnapshot(
    val optionId: Long,
    val name: String,
    val description: String
)

/** Unité de tarification d'un service. */
enum class PricingUnit { PER_NIGHT, PER_TRIP, PER_PERSON, PER_HOUR, PER_DAY, PER_UNIT, PER_FLAT }

/**
 * Mode de contrôle de disponibilité :
 *  - NONE : pas de limite (menus, forfaits…), jamais bloqué artificiellement ;
 *  - NIGHTS : chevauchement interdit sur des intervalles de nuits ;
 *  - QUANTITY : somme des quantités sur la période <= capacité.
 */
enum class OccupancyMode { NONE, NIGHTS, QUANTITY }

/**
 * Service (prestation commercialisée) — « Chambre 101 » peut être un service
 * de capacité 1 (le cas échéant, la distinction service/ressource physique
 * sera affinée dans une version ultérieure).
 */
@Entity(
    tableName = "services",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("categoryId")]
)
data class Service(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryId: Long,
    val name: String,
    val description: String = "",
    /** Prix par unité, en unités de devise entières (ex. ariary). */
    val price: Long = 0,
    val unit: PricingUnit = PricingUnit.PER_UNIT,
    /** Capacité maximale simultanée ; 0 = illimitée. */
    val capacity: Int = 0,
    val occupancyMode: OccupancyMode = OccupancyMode.NONE,
    val active: Boolean = true,
    val archived: Boolean = false,
    val sortOrder: Int = 0
)

enum class ReservationStatus { PENDING, CONFIRMED, COMPLETED, CANCELLED }
enum class PaymentStatus { UNPAID, PARTIAL, PAID }

/** Dossier de réservation (en-tête). */
@Entity(
    tableName = "reservations",
    indices = [Index("reference"), Index("startDay"), Index("endDay")]
)
data class Reservation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reference: String,
    val clientName: String,
    val clientPhone: String = "",
    val clientEmail: String = "",
    val status: ReservationStatus = ReservationStatus.CONFIRMED,
    val paymentStatus: PaymentStatus = PaymentStatus.UNPAID,
    /** Montant total calculé à l'enregistrement. */
    val total: Long = 0,
    /** Acompte versé. */
    val deposit: Long = 0,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    /** Min des lignes. */
    val startDay: Long = 0,
    /** Max des lignes (semi-ouvert). */
    val endDay: Long = 0,
    /**
     * Options choisies (catégories) figées en JSON au moment de la
     * réservation : `[{"optionId":1,"name":"Vue lac","description":"..."}]`
     */
    @ColumnInfo(defaultValue = "")
    val selectedOptions: String = ""
) {
    val solde: Long get() = total - deposit
}

/**
 * Ligne de réservation : un service, une quantité, des dates et le prix
 * **appliqué au moment de la réservation** (snapshots pour que l'historique
 * ne change pas si le tarif du service évolue ensuite).
 */
@Entity(
    tableName = "reservation_lines",
    foreignKeys = [
        ForeignKey(
            entity = Reservation::class,
            parentColumns = ["id"],
            childColumns = ["reservationId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Service::class,
            parentColumns = ["id"],
            childColumns = ["serviceId"],
            onDelete = ForeignKey.NO_ACTION
        )
    ],
    indices = [Index("reservationId"), Index("serviceId")]
)
data class ReservationLine(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reservationId: Long = 0,
    val serviceId: Long,
    val serviceName: String,
    val unitPrice: Long,
    val unit: PricingUnit,
    val quantity: Int = 1,
    val startDay: Long,
    val endDay: Long,
    /** Heure optionnelle (minutes depuis minuit) pour les prestations horaires. */
    val startTime: Int? = null,
    val endTime: Int? = null,
    /** Montant de la ligne calculé à l'enregistrement. */
    val lineTotal: Long = 0
)
