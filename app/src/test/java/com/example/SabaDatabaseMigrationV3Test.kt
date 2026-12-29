package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.db.PersonalAlarmEntity
import com.example.data.db.SabaDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Verifies non-destructive Room migration v2 -> v3 preserves all user data
 * and supports unlimited personal alarms CRUD without limits.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SabaDatabaseMigrationV3Test {

    @Test
    fun migrate2To3_preservesRowsAndSupportsUnlimitedAlarms(): Unit = runBlocking {
        val context: Context = ApplicationProvider.getApplicationContext()
        val dbName = "migration_test_v2_to_v3.db"
        context.deleteDatabase(dbName)

        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()
        val v2Db = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        v2Db.execSQL(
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
        v2Db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `shift_assignments` (
                `isoDate` TEXT NOT NULL,
                `templateId` INTEGER NOT NULL,
                `note` TEXT NOT NULL,
                PRIMARY KEY(`isoDate`)
            )
            """.trimIndent()
        )
        v2Db.execSQL("CREATE INDEX IF NOT EXISTS `index_shift_assignments_templateId` ON `shift_assignments` (`templateId`)")
        v2Db.execSQL(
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
        v2Db.execSQL("CREATE INDEX IF NOT EXISTS `index_user_events_isoDate` ON `user_events` (`isoDate`)")
        v2Db.execSQL(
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
        v2Db.execSQL(
            "INSERT INTO `shift_templates` (`id`, `name`, `shortCode`, `startTime`, `endTime`, `durationMinutes`, `colorHex`, `iconKey`, `isBuiltIn`) " +
                "VALUES (21, 'شیفت عصر', 'ع', '14:00', '22:00', 480, 14260814, 'twilight', 1)"
        )
        v2Db.execSQL(
            "INSERT INTO `shift_assignments` (`isoDate`, `templateId`, `note`) " +
                "VALUES ('2026-12-29', 21, 'بخش داخلی')"
        )
        v2Db.version = 2
        v2Db.close()

        val db = Room.databaseBuilder(context, SabaDatabase::class.java, dbName)
            .addMigrations(SabaDatabase.MIGRATION_2_3, SabaDatabase.MIGRATION_3_4)
            .allowMainThreadQueries()
            .build()

        // Existing rows preserved
        val templates = db.shiftTemplateDao().getAllOnce()
        assertEquals(1, templates.size)
        assertEquals("شیفت عصر", templates.first().name)
        assertEquals("بخش داخلی", db.shiftAssignmentDao().getForDate("2026-12-29")?.note)

        // Verify unlimited personal alarm insertion (35 alarms)
        val alarmDao = db.personalAlarmDao()
        repeat(35) { idx ->
            alarmDao.insert(
                PersonalAlarmEntity(
                    title = "زنگ آزمایشی ${idx + 1}",
                    hour = idx % 24,
                    minute = (idx * 5) % 60,
                    enabled = idx % 2 == 0,
                    repeatMode = if (idx % 3 == 0) "DAILY" else "WEEKDAYS",
                    repeatDaysMask = 0b0101010
                )
            )
        }
        val all = alarmDao.observeAll().first()
        assertEquals(35, all.size)
        assertTrue(alarmDao.getEnabledOnce().size in 15..20)

        // Verify update + delete
        val first = all.first()
        alarmDao.update(first.copy(title = "بیداری صبح"))
        assertEquals("بیداری صبح", alarmDao.getById(first.id)?.title)
        alarmDao.deleteById(first.id)
        assertEquals(34, alarmDao.getAllOnce().size)

        assertEquals(4, db.openHelper.writableDatabase.version)
        db.close()
        context.deleteDatabase(dbName)
    }
}
