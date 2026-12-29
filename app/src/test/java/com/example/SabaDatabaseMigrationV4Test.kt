package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.db.SabaDatabase
import com.example.data.db.UserEventEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Verifies non-destructive Room migration v3 -> v4 preserves all existing rows
 * and defaults new calendar event fields cleanly.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SabaDatabaseMigrationV4Test {

    @Test
    fun migrate3To4_preservesAllRowsAndAddsEventFields(): Unit = runBlocking {
        val context: Context = ApplicationProvider.getApplicationContext()
        val dbName = "migration_test_v3_to_v4.db"
        context.deleteDatabase(dbName)

        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()
        val v3Db = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        v3Db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `shift_templates` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `name` TEXT NOT NULL,
                `shortCode` TEXT NOT NULL,
                `startTime` TEXT NOT NULL,
                `endTime` TEXT NOT NULL,
                `durationMinutes` INTEGER NOT NULL,
                `colorHex` INTEGER NOT NULL,
                `iconKey` TEXT NOT NULL,
                `isBuiltIn` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        v3Db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `shift_assignments` (
                `isoDate` TEXT NOT NULL,
                `templateId` INTEGER NOT NULL,
                `note` TEXT NOT NULL,
                PRIMARY KEY(`isoDate`)
            )
            """.trimIndent()
        )
        v3Db.execSQL("CREATE INDEX IF NOT EXISTS `index_shift_assignments_templateId` ON `shift_assignments` (`templateId`)")
        v3Db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `user_events` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `isoDate` TEXT NOT NULL,
                `title` TEXT NOT NULL,
                `timeText` TEXT NOT NULL,
                `note` TEXT NOT NULL,
                `colorHex` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        v3Db.execSQL("CREATE INDEX IF NOT EXISTS `index_user_events_isoDate` ON `user_events` (`isoDate`)")
        v3Db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `tasbih_items` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `arabicText` TEXT NOT NULL,
                `meaningFa` TEXT NOT NULL,
                `targetCount` INTEGER NOT NULL,
                `currentCount` INTEGER NOT NULL,
                `totalCompleted` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        v3Db.execSQL(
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
        v3Db.execSQL("CREATE INDEX IF NOT EXISTS `index_personal_alarms_enabled` ON `personal_alarms` (`enabled`)")

        v3Db.execSQL(
            "INSERT INTO `user_events` (`id`, `isoDate`, `title`, `timeText`, `note`, `colorHex`) " +
                "VALUES (7, '2026-12-29', 'جلسه کاری', '10:30', 'سالن ۲', 9494646)"
        )
        v3Db.execSQL(
            "INSERT INTO `personal_alarms` (`id`, `title`, `hour`, `minute`, `enabled`, `repeatMode`, `repeatDaysMask`, `intervalDays`, `specificIsoDate`, `soundKey`, `vibrate`, `snoozeMinutes`, `gradualVolume`, `createdAtMillis`) " +
                "VALUES (11, 'بیداری', 6, 15, 1, 'DAILY', 0, 1, '', 'chime', 1, 10, 1, 1000)"
        )
        v3Db.version = 3
        v3Db.close()

        val db = Room.databaseBuilder(context, SabaDatabase::class.java, dbName)
            .addMigrations(SabaDatabase.MIGRATION_3_4)
            .allowMainThreadQueries()
            .build()

        val events = db.userEventDao().getAllOnce()
        assertEquals(1, events.size)
        val existing = events.first()
        assertEquals("جلسه کاری", existing.title)
        assertEquals("PERSONAL", existing.category)
        assertFalse(existing.repeatYearlyJalali)
        assertFalse(existing.reminderEnabled)
        assertEquals(0, existing.reminderMinutesBefore)

        assertEquals(1, db.personalAlarmDao().getAllOnce().size)

        val newId = db.userEventDao().insert(
            UserEventEntity(
                isoDate = "2026-03-21",
                title = "تولد مادر",
                timeText = "09:00",
                note = "خرید گل",
                category = "BIRTHDAY",
                repeatYearlyJalali = true,
                reminderEnabled = true,
                reminderMinutesBefore = 60
            )
        )
        val inserted = db.userEventDao().getById(newId)
        assertEquals("BIRTHDAY", inserted?.category)
        assertTrue(inserted?.repeatYearlyJalali == true)
        assertEquals(60, inserted?.reminderMinutesBefore)
        assertEquals(1, db.userEventDao().getReminderEnabledOnce().size)
        assertEquals(4, db.openHelper.writableDatabase.version)

        db.close()
        context.deleteDatabase(dbName)
    }
}
