package com.example.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "shift_templates")
data class ShiftTemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val shortCode: String,
    val startTime: String, // HH:mm
    val endTime: String,   // HH:mm
    val durationMinutes: Int,
    val colorHex: Long,
    val iconKey: String,   // sun, twilight, moon, rest, bolt, work
    val isBuiltIn: Boolean = false
)

@Entity(
    tableName = "shift_assignments",
    indices = [Index(value = ["templateId"], name = "index_shift_assignments_templateId")]
)
data class ShiftAssignmentEntity(
    @PrimaryKey val isoDate: String, // yyyy-MM-dd
    val templateId: Long,
    val note: String = ""
)

@Entity(
    tableName = "user_events",
    indices = [Index(value = ["isoDate"], name = "index_user_events_isoDate")]
)
data class UserEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val isoDate: String, // yyyy-MM-dd (Gregorian anchor)
    val title: String,
    val timeText: String = "",
    val note: String = "",
    val colorHex: Long = 0xFF0E7C76,
    val category: String = "PERSONAL", // PERSONAL, BIRTHDAY, WORK, SPIRITUAL, MEDICAL, BILL
    val repeatYearlyJalali: Boolean = false,
    val reminderEnabled: Boolean = false,
    val reminderMinutesBefore: Int = 0 // 0=at time, 15, 30, 60, 1440
)

@Entity(tableName = "tasbih_items")
data class TasbihItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val arabicText: String,
    val meaningFa: String,
    val targetCount: Int,
    val currentCount: Int = 0,
    val totalCompleted: Int = 0
)

@Entity(
    tableName = "personal_alarms",
    indices = [Index(value = ["enabled"], name = "index_personal_alarms_enabled")]
)
data class PersonalAlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val hour: Int, // 0..23
    val minute: Int, // 0..59
    val enabled: Boolean = true,
    val repeatMode: String = "ONCE", // ONCE, DAILY, WEEKDAYS, INTERVAL_DAYS
    val repeatDaysMask: Int = 0, // bit 0=Sun .. bit 6=Sat (Calendar.DAY_OF_WEEK - 1)
    val intervalDays: Int = 1, // used when repeatMode == INTERVAL_DAYS
    val specificIsoDate: String = "", // optional yyyy-MM-dd for ONCE
    val soundKey: String = "chime", // chime, dawn_bell, calm_pulse, default_alarm, silent
    val vibrate: Boolean = true,
    val snoozeMinutes: Int = 10,
    val gradualVolume: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
)
