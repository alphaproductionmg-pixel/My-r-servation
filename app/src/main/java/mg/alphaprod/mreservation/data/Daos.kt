package mg.alphaprod.mreservation.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EstablishmentDao {
    @Query("SELECT * FROM establishment WHERE id = 1")
    fun observe(): Flow<Establishment?>

    @Query("SELECT * FROM establishment WHERE id = 1")
    suspend fun get(): Establishment?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(establishment: Establishment)
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY sortOrder, name")
    fun observeAll(): Flow<List<Category>>

    @Query("SELECT * FROM categories WHERE archived = 0 ORDER BY sortOrder, name")
    fun observeActive(): Flow<List<Category>>

    @Query("SELECT * FROM categories WHERE archived = 0 ORDER BY sortOrder, name")
    suspend fun listActive(): List<Category>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun get(id: Long): Category?

    @Insert
    suspend fun insert(category: Category): Long

    @Update
    suspend fun update(category: Category)

    @Query("UPDATE categories SET name = :name WHERE id = :id")
    suspend fun rename(id: Long, name: String)

    @Query("UPDATE categories SET archived = :archived WHERE id = :id")
    suspend fun setArchived(id: Long, archived: Boolean)

    @Query("UPDATE categories SET sortOrder = :sortOrder WHERE id = :id")
    suspend fun setSortOrder(id: Long, sortOrder: Int)

    @Query("SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM categories")
    suspend fun nextSortOrder(): Int

    @Query("SELECT COUNT(*) FROM services WHERE categoryId = :categoryId")
    suspend fun countServices(categoryId: Long): Int

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface ServiceDao {
    @Query("SELECT * FROM services ORDER BY sortOrder, name")
    fun observeAll(): Flow<List<Service>>

    @Query("SELECT * FROM services WHERE categoryId = :categoryId AND archived = 0 ORDER BY sortOrder, name")
    fun observeByCategory(categoryId: Long): Flow<List<Service>>

    @Query("SELECT * FROM services WHERE active = 1 AND archived = 0 ORDER BY name")
    suspend fun listBookable(): List<Service>

    @Query("SELECT * FROM services WHERE id = :id")
    suspend fun get(id: Long): Service?

    @Insert
    suspend fun insert(service: Service): Long

    @Update
    suspend fun update(service: Service)

    @Query("UPDATE services SET archived = :archived WHERE id = :id")
    suspend fun setArchived(id: Long, archived: Boolean)

    @Query("UPDATE services SET active = :active WHERE id = :id")
    suspend fun setActive(id: Long, active: Boolean)

    @Query("UPDATE services SET sortOrder = :sortOrder WHERE id = :id")
    suspend fun setSortOrder(id: Long, sortOrder: Int)

    @Query("SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM services WHERE categoryId = :categoryId")
    suspend fun nextSortOrder(categoryId: Long): Int
}

@Dao
interface CategoryOptionDao {
    @Query("SELECT * FROM category_options ORDER BY sortOrder, name")
    fun observeAll(): Flow<List<CategoryOption>>

    @Query("SELECT * FROM category_options WHERE categoryId = :categoryId AND archived = 0 ORDER BY sortOrder, name")
    fun observeForCategory(categoryId: Long): Flow<List<CategoryOption>>

    @Insert
    suspend fun insert(option: CategoryOption): Long

    @Update
    suspend fun update(option: CategoryOption)

    @Query("DELETE FROM category_options WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM category_options WHERE categoryId = :categoryId")
    suspend fun nextSortOrder(categoryId: Long): Int
}

@Dao
interface ServiceOptionDao {
    @Query("SELECT * FROM service_options ORDER BY sortOrder, name")
    fun observeAll(): Flow<List<ServiceOption>>

    @Query("SELECT * FROM service_options WHERE serviceId = :serviceId AND archived = 0 ORDER BY sortOrder, name")
    suspend fun listForService(serviceId: Long): List<ServiceOption>

    @Insert
    suspend fun insert(option: ServiceOption): Long

    @Query("DELETE FROM service_options WHERE serviceId = :serviceId")
    suspend fun deleteAllForService(serviceId: Long)
}

@Dao
interface ReservationDao {
    @Query("SELECT * FROM reservations ORDER BY startDay DESC, createdAt DESC")
    fun observeAll(): Flow<List<Reservation>>

    @Query("SELECT * FROM reservations WHERE id = :id")
    fun observe(id: Long): Flow<Reservation?>

    @Query("SELECT * FROM reservations WHERE id = :id")
    suspend fun get(id: Long): Reservation?

    @Insert
    suspend fun insert(reservation: Reservation): Long

    @Update
    suspend fun update(reservation: Reservation)

    @Query("DELETE FROM reservations WHERE id = :id")
    suspend fun delete(id: Long)

    /** Compteur pour générer une référence unique par année (R-2026-0001). */
    @Query("SELECT COUNT(*) FROM reservations WHERE reference LIKE :prefix || '%'")
    suspend fun countWithReferencePrefix(prefix: String): Int

    @Insert
    suspend fun insertLines(lines: List<ReservationLine>)

    @Query("DELETE FROM reservation_lines WHERE reservationId = :reservationId")
    suspend fun deleteLines(reservationId: Long)

    @Query("SELECT * FROM reservation_lines WHERE reservationId = :reservationId ORDER BY id")
    suspend fun linesOf(reservationId: Long): List<ReservationLine>

    @Query("SELECT * FROM reservation_lines WHERE reservationId = :reservationId ORDER BY id")
    fun observeLinesOf(reservationId: Long): Flow<List<ReservationLine>>

    /**
     * Lignes d'un service qui chevauchent [newStart, newEnd) (semi-ouvert),
     * hors réservations annulées et hors le dossier éventuellement édité.
     * À exécuter dans une transaction avec l'écriture (contrôle atomique).
     */
    @Query(
        """SELECT rl.* FROM reservation_lines rl
           JOIN reservations r ON r.id = rl.reservationId
           WHERE rl.serviceId = :serviceId
             AND r.status != 'CANCELLED'
             AND r.id != :excludeId
             AND rl.startDay < :newEnd
             AND :newStart < rl.endDay"""
    )
    suspend fun overlappingLines(
        serviceId: Long,
        newStart: Long,
        newEnd: Long,
        excludeId: Long
    ): List<ReservationLine>

    /** Réservations actives couvrant un jour (start <= day < end). */
    @Query(
        """SELECT * FROM reservations
           WHERE status != 'CANCELLED' AND startDay <= :day AND endDay > :day
           ORDER BY startDay"""
    )
    fun observeOnDay(day: Long): Flow<List<Reservation>>

    /** Prestations actives couvrant un jour — pour le tableau de bord. */
    @Query(
        """SELECT rl.* FROM reservation_lines rl
           JOIN reservations r ON r.id = rl.reservationId
           WHERE r.status != 'CANCELLED' AND rl.startDay <= :day AND rl.endDay > :day"""
    )
    fun observeLinesOnDay(day: Long): Flow<List<ReservationLine>>

    @Query(
        """SELECT * FROM reservations
           WHERE status != 'CANCELLED' AND endDay >= :fromDay
           ORDER BY startDay LIMIT :limit"""
    )
    fun observeUpcoming(fromDay: Long, limit: Int): Flow<List<Reservation>>
}

@Dao
interface BackupDao {
    @Query("SELECT * FROM establishment")
    suspend fun allEstablishments(): List<Establishment>

    @Query("SELECT * FROM categories")
    suspend fun allCategories(): List<Category>

    @Query("SELECT * FROM services")
    suspend fun allServices(): List<Service>

    @Query("SELECT * FROM reservations")
    suspend fun allReservations(): List<Reservation>

    @Query("SELECT * FROM reservation_lines")
    suspend fun allLines(): List<ReservationLine>

    @Query("DELETE FROM reservation_lines")
    suspend fun clearLines()

    @Query("DELETE FROM reservations")
    suspend fun clearReservations()

    @Query("DELETE FROM services")
    suspend fun clearServices()

    @Query("DELETE FROM category_options")
    suspend fun clearOptions()

    @Query("DELETE FROM service_options")
    suspend fun clearServiceOptions()

    @Query("SELECT * FROM service_options")
    suspend fun allServiceOptions(): List<ServiceOption>

    @Query("SELECT * FROM category_options")
    suspend fun allOptions(): List<CategoryOption>

    @Query("DELETE FROM categories")
    suspend fun clearCategories()

    @Query("DELETE FROM establishment")
    suspend fun clearEstablishment()
}
