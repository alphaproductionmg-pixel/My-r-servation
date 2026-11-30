package mg.alphaprod.mreservation.data

import android.content.Context
import androidx.room.Database
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
        CategoryOption::class,
        Service::class,
        ServiceOption::class,
        Reservation::class,
        ReservationLine::class
    ],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun establishmentDao(): EstablishmentDao
    abstract fun categoryDao(): CategoryDao
    abstract fun categoryOptionDao(): CategoryOptionDao
    abstract fun serviceDao(): ServiceDao
    abstract fun serviceOptionDao(): ServiceOptionDao
    abstract fun reservationDao(): ReservationDao
    abstract fun backupDao(): BackupDao

    companion object {
        /**
         * Migration 1 → 2 : ajoute les options personnalisées par catégorie
         * et la colonne d'options choisies sur les lignes de réservation.
         * Les données existantes sont conservées (exigence du cahier des charges).
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `category_options` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `categoryId` INTEGER NOT NULL,
                        `name` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `sortOrder` INTEGER NOT NULL,
                        `archived` INTEGER NOT NULL,
                        FOREIGN KEY(`categoryId`) REFERENCES `categories`(`id`) ON DELETE CASCADE
                    )"""
                )
                db.execSQL(
                    """CREATE INDEX IF NOT EXISTS `index_category_options_categoryId`
                        ON `category_options` (`categoryId`)"""
                )
                db.execSQL(
                    """ALTER TABLE `reservations`
                        ADD COLUMN `selectedOptions` TEXT NOT NULL DEFAULT ''"""
                )
            }
        }

        /**
         * Migration 2 → 3 : options ajoutées directement sur un service
         * (l'utilisateur crée lui-même ses options, ex. « Fabricant : Steinberg »).
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `service_options` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `serviceId` INTEGER NOT NULL,
                        `name` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `sortOrder` INTEGER NOT NULL,
                        `archived` INTEGER NOT NULL,
                        FOREIGN KEY(`serviceId`) REFERENCES `services`(`id`) ON DELETE CASCADE
                    )"""
                )
                db.execSQL(
                    """CREATE INDEX IF NOT EXISTS `index_service_options_serviceId`
                        ON `service_options` (`serviceId`)"""
                )
            }
        }

        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "myreservation.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { instance = it }
            }
    }
}
