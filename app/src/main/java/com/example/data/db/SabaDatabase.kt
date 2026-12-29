package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ShiftTemplateEntity::class,
        ShiftAssignmentEntity::class,
        UserEventEntity::class,
        TasbihItemEntity::class,
        PersonalAlarmEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class SabaDatabase : RoomDatabase() {
    abstract fun shiftTemplateDao(): ShiftTemplateDao
    abstract fun shiftAssignmentDao(): ShiftAssignmentDao
    abstract fun userEventDao(): UserEventDao
    abstract fun tasbihDao(): TasbihDao
    abstract fun personalAlarmDao(): PersonalAlarmDao

    companion object {
        const val DATABASE_NAME = "sabavaqt.db"

        /**
         * Non-destructive migration v1 -> v2:
         * Adds query indices on shift_assignments(templateId) and user_events(isoDate)
         * while preserving 100% of existing user records across all tables.
         */
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_shift_assignments_templateId` ON `shift_assignments` (`templateId`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_user_events_isoDate` ON `user_events` (`isoDate`)"
                )
            }
        }

        /**
         * Non-destructive migration v2 -> v3:
         * Adds `personal_alarms` table for unlimited user-created alarms without touching
         * any existing shift, event, or tasbih data.
         */
        val MIGRATION_2_3: Migration = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `personal_alarms` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `hour` INTEGER NOT NULL,
                        `minute` INTEGER NOT NULL,
                        `enabled` INTEGER NOT NULL,
                        `repeatMode` TEXT NOT NULL,
                        `repeatDaysMask` INTEGER NOT NULL,
                        `intervalDays` INTEGER NOT NULL,
                        `specificIsoDate` TEXT NOT NULL,
                        `soundKey` TEXT NOT NULL,
                        `vibrate` INTEGER NOT NULL,
                        `snoozeMinutes` INTEGER NOT NULL,
                        `gradualVolume` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_personal_alarms_enabled` ON `personal_alarms` (`enabled`)"
                )
            }
        }

        /**
         * Non-destructive migration v3 -> v4:
         * Extends `user_events` with category, yearly Jalali repeat, and reminder settings.
         */
        val MIGRATION_3_4: Migration = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `user_events` ADD COLUMN `category` TEXT NOT NULL DEFAULT 'PERSONAL'")
                db.execSQL("ALTER TABLE `user_events` ADD COLUMN `repeatYearlyJalali` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `user_events` ADD COLUMN `reminderEnabled` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `user_events` ADD COLUMN `reminderMinutesBefore` INTEGER NOT NULL DEFAULT 0")
            }
        }

        val ALL_MIGRATIONS: Array<Migration> = arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)

        @Volatile
        private var INSTANCE: SabaDatabase? = null

        fun getInstance(context: Context): SabaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SabaDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(*ALL_MIGRATIONS)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
