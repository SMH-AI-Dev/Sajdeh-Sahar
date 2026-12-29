package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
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
 * Verifies non-destructive Room migration v1 -> v2 preserves 100% of existing rows
 * across all four tables and creates both new query indices cleanly.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SabaDatabaseMigrationTest {

    @Test
    fun migrate1To2_preservesAllUserDataAndCreatesIndices(): Unit = runBlocking {
        val context: Context = ApplicationProvider.getApplicationContext()
        val dbName = "migration_test_v1_to_v2.db"
        context.deleteDatabase(dbName)

        // 1. Create authentic v1 schema database with NO v2 indices
        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()
        val v1Db = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        v1Db.execSQL(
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
        v1Db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `shift_assignments` (
                `isoDate` TEXT NOT NULL,
                `templateId` INTEGER NOT NULL,
                `note` TEXT NOT NULL,
                PRIMARY KEY(`isoDate`)
            )
            """.trimIndent()
        )
        v1Db.execSQL(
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
        v1Db.execSQL(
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

        // Seed realistic user rows into all 4 tables
        v1Db.execSQL(
            "INSERT INTO `shift_templates` (`id`, `name`, `shortCode`, `startTime`, `endTime`, `durationMinutes`, `colorHex`, `iconKey`, `isBuiltIn`) " +
                "VALUES (10, 'شیفت صبح', 'ص', '07:00', '15:00', 480, 949366, 'sun', 1)"
        )
        v1Db.execSQL(
            "INSERT INTO `shift_assignments` (`isoDate`, `templateId`, `note`) " +
                "VALUES ('2026-03-21', 10, 'نوروز ۱۴۰۵ - نگهبانی')"
        )
        v1Db.execSQL(
            "INSERT INTO `user_events` (`id`, `isoDate`, `title`, `timeText`, `note`, `colorHex`) " +
                "VALUES (5, '2026-03-21', 'دیدار خانواده', '10:30', 'منزل پدری', 14260814)"
        )
        v1Db.execSQL(
            "INSERT INTO `tasbih_items` (`id`, `arabicText`, `meaningFa`, `targetCount`, `currentCount`, `totalCompleted`) " +
                "VALUES (3, 'سُبْحَانَ اللَّهِ', 'پاک و منزه است خداوند', 33, 19, 4)"
        )
        v1Db.version = 1
        v1Db.close()

        // 2. Open with Room v3 and execute full migration chain MIGRATION_1_2 -> MIGRATION_2_3
        val migratedDb = Room.databaseBuilder(context, SabaDatabase::class.java, dbName)
            .addMigrations(*SabaDatabase.ALL_MIGRATIONS)
            .allowMainThreadQueries()
            .build()

        // Trigger schema migration by accessing DAO
        val templates = migratedDb.shiftTemplateDao().observeAll().first()
        val assignments = migratedDb.shiftAssignmentDao().observeAll().first()
        val events = migratedDb.userEventDao().observeAll().first()
        val tasbih = migratedDb.tasbihDao().observeAll().first()

        // 3. Verify all records survived intact
        assertEquals(1, templates.size)
        assertEquals(10L, templates.first().id)
        assertEquals("شیفت صبح", templates.first().name)

        assertEquals(1, assignments.size)
        assertEquals("2026-03-21", assignments.first().isoDate)
        assertEquals(10L, assignments.first().templateId)
        assertEquals("نوروز ۱۴۰۵ - نگهبانی", assignments.first().note)

        assertEquals(1, events.size)
        assertEquals(5L, events.first().id)
        assertEquals("دیدار خانواده", events.first().title)
        assertEquals("10:30", events.first().timeText)

        assertEquals(1, tasbih.size)
        assertEquals(3L, tasbih.first().id)
        assertEquals(19, tasbih.first().currentCount)
        assertEquals(4, tasbih.first().totalCompleted)

        // 4. Verify SQLite version and all indices exist
        val raw = migratedDb.openHelper.writableDatabase
        assertEquals(4, raw.version)

        val indices = mutableSetOf<String>()
        raw.query("SELECT name FROM sqlite_master WHERE type='index'").use { cursor ->
            while (cursor.moveToNext()) {
                indices.add(cursor.getString(0))
            }
        }
        assertTrue("Expected index_shift_assignments_templateId", indices.contains("index_shift_assignments_templateId"))
        assertTrue("Expected index_user_events_isoDate", indices.contains("index_user_events_isoDate"))
        assertTrue("Expected index_personal_alarms_enabled", indices.contains("index_personal_alarms_enabled"))

        migratedDb.close()
        context.deleteDatabase(dbName)
    }
}
