package com.example.data.repo

import com.example.data.db.PersonalAlarmEntity
import com.example.data.db.SabaDatabase
import com.example.data.db.ShiftAssignmentEntity
import com.example.data.db.ShiftTemplateEntity
import com.example.data.db.TasbihItemEntity
import com.example.data.db.UserEventEntity
import com.example.domain.PersianCalendarEngine
import kotlinx.coroutines.flow.Flow

class SabaRepository(private val db: SabaDatabase) {
    private val templateDao = db.shiftTemplateDao()
    private val assignmentDao = db.shiftAssignmentDao()
    private val eventDao = db.userEventDao()
    private val tasbihDao = db.tasbihDao()
    private val alarmDao = db.personalAlarmDao()

    val shiftTemplates: Flow<List<ShiftTemplateEntity>> = templateDao.observeAll()
    val shiftAssignments: Flow<List<ShiftAssignmentEntity>> = assignmentDao.observeAll()
    val userEvents: Flow<List<UserEventEntity>> = eventDao.observeAll()
    val tasbihItems: Flow<List<TasbihItemEntity>> = tasbihDao.observeAll()
    val personalAlarms: Flow<List<PersonalAlarmEntity>> = alarmDao.observeAll()

    suspend fun ensureSeedData() {
        if (templateDao.count() == 0) {
            val defaults = listOf(
                ShiftTemplateEntity(
                    name = "شیفت صبح",
                    shortCode = "ص",
                    startTime = "07:00",
                    endTime = "15:00",
                    durationMinutes = 480,
                    colorHex = 0xFF0E7C76,
                    iconKey = "sun",
                    isBuiltIn = true
                ),
                ShiftTemplateEntity(
                    name = "شیفت عصر",
                    shortCode = "ع",
                    startTime = "15:00",
                    endTime = "23:00",
                    durationMinutes = 480,
                    colorHex = 0xFFD99A4E,
                    iconKey = "twilight",
                    isBuiltIn = true
                ),
                ShiftTemplateEntity(
                    name = "شیفت شب",
                    shortCode = "ش",
                    startTime = "23:00",
                    endTime = "07:00",
                    durationMinutes = 480,
                    colorHex = 0xFF39509A,
                    iconKey = "moon",
                    isBuiltIn = true
                ),
                ShiftTemplateEntity(
                    name = "استراحت / آف",
                    shortCode = "آ",
                    startTime = "00:00",
                    endTime = "00:00",
                    durationMinutes = 0,
                    colorHex = 0xFF4A9D6F,
                    iconKey = "rest",
                    isBuiltIn = true
                ),
                ShiftTemplateEntity(
                    name = "اضافه‌کاری",
                    shortCode = "ض",
                    startTime = "16:00",
                    endTime = "20:00",
                    durationMinutes = 240,
                    colorHex = 0xFFC83E4D,
                    iconKey = "bolt",
                    isBuiltIn = true
                ),
                ShiftTemplateEntity(
                    name = "دوشیفت (۲۴ ساعته)",
                    shortCode = "د",
                    startTime = "08:00",
                    endTime = "08:00",
                    durationMinutes = 1440,
                    colorHex = 0xFF7B4DA8,
                    iconKey = "work",
                    isBuiltIn = true
                )
            )
            defaults.forEach { templateDao.insert(it) }
        }

        if (tasbihDao.count() == 0) {
            listOf(
                TasbihItemEntity(arabicText = "اَللّٰهُ أَکْبَرُ", meaningFa = "خداوند بزرگ‌تر از هر چیز است", targetCount = 34),
                TasbihItemEntity(arabicText = "اَلْحَمْدُ لِلّٰهِ", meaningFa = "ستایش مخصوص خداوند است", targetCount = 33),
                TasbihItemEntity(arabicText = "سُبْحَانَ اللّٰهِ", meaningFa = "خداوند منزه و پاک است", targetCount = 33),
                TasbihItemEntity(arabicText = "اَللّٰهُمَّ صَلِّ عَلٰی مُحَمَّدٍ وَ آلِ مُحَمَّدٍ", meaningFa = "درود بر محمد و آل محمد", targetCount = 100),
                TasbihItemEntity(arabicText = "لَا إِلٰهَ إِلَّا اللّٰهُ", meaningFa = "معبودی جز خداوند یکتا نیست", targetCount = 100),
                TasbihItemEntity(arabicText = "أَسْتَغْفِرُ اللّٰهَ رَبِّی وَ أَتُوبُ إِلَیْهِ", meaningFa = "از خداوند آمرزش می‌خواهم", targetCount = 70)
            ).forEach { tasbihDao.insert(it) }
        }
    }

    suspend fun getTemplatesOnce(): List<ShiftTemplateEntity> = templateDao.getAllOnce()

    suspend fun getShiftForDateOnce(isoDate: String): Pair<ShiftAssignmentEntity, ShiftTemplateEntity>? {
        val assignment = assignmentDao.getForDate(isoDate) ?: return null
        val template = templateDao.getById(assignment.templateId) ?: return null
        return assignment to template
    }

    suspend fun saveTemplate(template: ShiftTemplateEntity): Long = templateDao.insert(template)

    suspend fun updateTemplate(template: ShiftTemplateEntity) = templateDao.update(template)

    suspend fun deleteTemplate(template: ShiftTemplateEntity) {
        assignmentDao.deleteByTemplateId(template.id)
        templateDao.delete(template)
    }

    suspend fun assignShift(isoDate: String, templateId: Long, note: String = "") {
        assignmentDao.upsert(ShiftAssignmentEntity(isoDate = isoDate, templateId = templateId, note = note))
    }

    suspend fun clearShift(isoDate: String) {
        assignmentDao.deleteForDate(isoDate)
    }

    suspend fun applyCyclicPattern(
        startJdn: Int,
        totalDays: Int,
        patternTemplateIds: List<Long>
    ) {
        if (patternTemplateIds.isEmpty() || totalDays <= 0) return
        val entities = (0 until totalDays).map { offset ->
            val iso = PersianCalendarEngine.formatIsoKey(startJdn + offset)
            val tid = patternTemplateIds[offset % patternTemplateIds.size]
            ShiftAssignmentEntity(isoDate = iso, templateId = tid, note = "")
        }
        assignmentDao.upsertAll(entities)
    }

    suspend fun clearShiftRange(startJdn: Int, endJdn: Int) {
        assignmentDao.deleteRange(
            PersianCalendarEngine.formatIsoKey(startJdn),
            PersianCalendarEngine.formatIsoKey(endJdn)
        )
    }

    suspend fun getAllAssignmentsOnce(): List<ShiftAssignmentEntity> = assignmentDao.getAllOnce()
    suspend fun getAllEventsOnce(): List<UserEventEntity> = eventDao.getAllOnce()
    suspend fun getReminderEnabledEventsOnce(): List<UserEventEntity> = eventDao.getReminderEnabledOnce()
    suspend fun getEventById(id: Long): UserEventEntity? = eventDao.getById(id)
    suspend fun addEvent(event: UserEventEntity): Long = eventDao.insert(event)
    suspend fun updateEvent(event: UserEventEntity) = eventDao.update(event)
    suspend fun deleteEvent(event: UserEventEntity) = eventDao.delete(event)

    suspend fun getAllTasbihOnce(): List<TasbihItemEntity> = tasbihDao.getAllOnce()
    suspend fun addTasbih(item: TasbihItemEntity): Long = tasbihDao.insert(item)
    suspend fun updateTasbih(item: TasbihItemEntity) = tasbihDao.update(item)
    suspend fun deleteTasbih(item: TasbihItemEntity) = tasbihDao.delete(item)

    suspend fun getAllAlarmsOnce(): List<PersonalAlarmEntity> = alarmDao.getAllOnce()
    suspend fun getEnabledAlarmsOnce(): List<PersonalAlarmEntity> = alarmDao.getEnabledOnce()
    suspend fun getAlarmById(id: Long): PersonalAlarmEntity? = alarmDao.getById(id)
    suspend fun insertAlarm(alarm: PersonalAlarmEntity): Long = alarmDao.insert(alarm)
    suspend fun updateAlarm(alarm: PersonalAlarmEntity) = alarmDao.update(alarm)
    suspend fun deleteAlarm(alarm: PersonalAlarmEntity) = alarmDao.delete(alarm)
    suspend fun deleteAlarmById(id: Long) = alarmDao.deleteById(id)

    suspend fun restoreSnapshot(
        templates: List<ShiftTemplateEntity>,
        assignments: List<ShiftAssignmentEntity>,
        events: List<UserEventEntity>,
        tasbihItems: List<TasbihItemEntity>,
        alarms: List<PersonalAlarmEntity>,
        replaceExisting: Boolean
    ) {
        if (replaceExisting) {
            assignmentDao.deleteAll()
            templateDao.deleteAll()
            eventDao.deleteAll()
            tasbihDao.deleteAll()
            alarmDao.deleteAll()
        }
        val templateIdMap = mutableMapOf<Long, Long>()
        val existingTemplates = if (replaceExisting) emptyList() else templateDao.getAllOnce()
        templates.forEach { t ->
            if (replaceExisting) {
                val newId = templateDao.insert(t)
                templateIdMap[t.id] = newId
            } else {
                val match = existingTemplates.find { it.name == t.name && it.startTime == t.startTime && it.endTime == t.endTime }
                if (match != null) {
                    templateIdMap[t.id] = match.id
                } else {
                    val newId = templateDao.insert(t.copy(id = 0L))
                    templateIdMap[t.id] = newId
                }
            }
        }
        val mappedAssignments = assignments.mapNotNull { a ->
            val mappedId = templateIdMap[a.templateId] ?: if (!replaceExisting && existingTemplates.any { it.id == a.templateId }) a.templateId else null
            mappedId?.let { a.copy(templateId = it) }
        }
        if (mappedAssignments.isNotEmpty()) {
            assignmentDao.upsertAll(mappedAssignments)
        }
        val existingEvents = if (replaceExisting) emptyList() else eventDao.getAllOnce()
        events.forEach { e ->
            if (replaceExisting) {
                eventDao.insert(e.copy(id = 0L))
            } else {
                val dup = existingEvents.any { it.isoDate == e.isoDate && it.title == e.title && it.timeText == e.timeText }
                if (!dup) eventDao.insert(e.copy(id = 0L))
            }
        }
        val existingTasbih = if (replaceExisting) emptyList() else tasbihDao.getAllOnce()
        tasbihItems.forEach { item ->
            if (replaceExisting) {
                tasbihDao.insert(item.copy(id = 0L))
            } else {
                val dup = existingTasbih.any { it.arabicText == item.arabicText && it.targetCount == item.targetCount }
                if (!dup) tasbihDao.insert(item.copy(id = 0L))
            }
        }
        val existingAlarms = if (replaceExisting) emptyList() else alarmDao.getAllOnce()
        alarms.forEach { alarm ->
            if (replaceExisting) {
                alarmDao.insert(alarm.copy(id = 0L))
            } else {
                val dup = existingAlarms.any { it.hour == alarm.hour && it.minute == alarm.minute && it.title == alarm.title && it.repeatMode == alarm.repeatMode }
                if (!dup) alarmDao.insert(alarm.copy(id = 0L))
            }
        }
    }
}
