package mg.alphaproduction.mreservation.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class Converters {
    @TypeConverter fun fromPricingUnit(v: PricingUnit): String = v.name
    @TypeConverter fun toPricingUnit(v: String): PricingUnit = PricingUnit.valueOf(v)

    @TypeConverter fun fromOccupancyMode(v: OccupancyMode): String = v.name
    @TypeConverter fun toOccupancyMode(v: String): OccupancyMode = OccupancyMode.valueOf(v)

    @TypeConverter fun fromReservationStatus(v: ReservationStatus): String = v.name
    @TypeConverter fun toReservationStatus(v: String): ReservationStatus = ReservationStatus.valueOf(v)

    @TypeConverter fun fromPaymentStatus(v: PaymentStatus): String = v.name
    @TypeConverter fun toPaymentStatus(v: String): PaymentStatus = PaymentStatus.valueOf(v)
}

/**
 * Base locale privée de l'application. Aucune donnée ne quitte le téléphone :
 * il n'existe ni client réseau ni permission INTERNET.
 *
 * IMPORTANT : toute évolution de schéma doit s'accompagner d'une migration
 * `Migration(n, n+1)` conservant les données (voir checklist du projet).
 * Version 1 = schéma initial, aucune migration nécessaire.
 */
@TypeConverters(Converters::class)
@Database(
    entities = [
        Establishment::class,
        Category::class,
        Service::class,
        Reservation::class,
        ReservationLine::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun establishmentDao(): EstablishmentDao
    abstract fun categoryDao(): CategoryDao
    abstract fun serviceDao(): ServiceDao
    abstract fun reservationDao(): ReservationDao
    abstract fun backupDao(): BackupDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "myreservation.db"
                )
                    .build()
                    .also { instance = it }
            }
    }
}
