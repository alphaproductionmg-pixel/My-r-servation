package mg.alphaproduction.mreservation.domain

import mg.alphaproduction.mreservation.data.AppDatabase
import mg.alphaproduction.mreservation.data.OccupancyMode

/** Conflit de disponibilité détecté lors de l'enregistrement. */
data class ConflictInfo(
    val serviceName: String,
    val capacity: Int,
    val requested: Int,
    val existing: Int
)

/** Ligne à vérifier (le service est déjà chargé par l'appelant). */
data class CheckLine(
    val serviceId: Long,
    val serviceName: String,
    val capacity: Int,
    val occupancyMode: OccupancyMode,
    val quantity: Int,
    val startDay: Long,
    /** Semi-ouvert : [startDay, endDay). */
    val endDay: Long
)

/**
 * Contrôle de disponibilité à exécuter **dans la même transaction** que
 * l'écriture de la réservation (voir [saveInTransaction]) :
 *
 *  - capacity <= 0 ou mode NONE : jamais bloqué (pas de limite artificielle) ;
 *  - NIGHTS : chevauchement d'intervalles semi-ouverts (arrivée incluse,
 *    départ exclu) ;
 *  - QUANTITY : somme des quantités déjà réservées sur la période + nouvelle
 *    quantité <= capacité.
 *
 * Ce contrôle protège les écritures concurrentes **locales** (un seul
 * téléphone). Il ne protège pas contre des réservations saisies sur un
 * autre appareil : aucune synchronisation n'existe dans la version 1.
 */
object Availability {

    /** Garantit un intervalle au moins d'un jour. */
    fun normalize(startDay: Long, endDay: Long): Pair<Long, Long> =
        startDay to if (endDay > startDay) endDay else startDay + 1

    suspend fun findConflicts(
        db: AppDatabase,
        lines: List<CheckLine>,
        excludeReservationId: Long
    ): List<ConflictInfo> {
        val conflicts = mutableListOf<ConflictInfo>()
        for (line in lines) {
            if (line.occupancyMode == OccupancyMode.NONE) continue
            if (line.capacity <= 0) continue

            val (start, end) = normalize(line.startDay, line.endDay)
            val overlapping = db.reservationDao().overlappingLines(
                serviceId = line.serviceId,
                newStart = start,
                newEnd = end,
                excludeId = excludeReservationId
            )
            val existing = overlapping.sumOf { it.quantity }
            if (existing + line.quantity > line.capacity) {
                conflicts += ConflictInfo(
                    serviceName = line.serviceName,
                    capacity = line.capacity,
                    requested = line.quantity,
                    existing = existing
                )
            }
        }
        return conflicts
    }
}
