package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ShiftTemplateDao {
    @Query("SELECT * FROM shift_templates ORDER BY id ASC")
    fun observeAll(): Flow<List<ShiftTemplateEntity>>

    @Query("SELECT * FROM shift_templates ORDER BY id ASC")
    suspend fun getAllOnce(): List<ShiftTemplateEntity>

    @Query("SELECT * FROM shift_templates WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ShiftTemplateEntity?

    @Query("SELECT COUNT(*) FROM shift_templates")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ShiftTemplateEntity): Long

    @Update
    suspend fun update(entity: ShiftTemplateEntity)

    @Delete
    suspend fun delete(entity: ShiftTemplateEntity)

    @Query("DELETE FROM shift_templates WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM shift_templates")
    suspend fun deleteAll()
}

@Dao
interface ShiftAssignmentDao {
    @Query("SELECT * FROM shift_assignments")
    fun observeAll(): Flow<List<ShiftAssignmentEntity>>

    @Query("SELECT * FROM shift_assignments ORDER BY isoDate ASC")
    suspend fun getAllOnce(): List<ShiftAssignmentEntity>

    @Query("SELECT * FROM shift_assignments WHERE isoDate = :isoDate LIMIT 1")
    suspend fun getForDate(isoDate: String): ShiftAssignmentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ShiftAssignmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<ShiftAssignmentEntity>)

    @Query("DELETE FROM shift_assignments WHERE isoDate = :isoDate")
    suspend fun deleteForDate(isoDate: String)

    @Query("DELETE FROM shift_assignments WHERE templateId = :templateId")
    suspend fun deleteByTemplateId(templateId: Long)

    @Query("DELETE FROM shift_assignments WHERE isoDate BETWEEN :startIso AND :endIso")
    suspend fun deleteRange(startIso: String, endIso: String)

    @Query("DELETE FROM shift_assignments")
    suspend fun deleteAll()
}

@Dao
interface UserEventDao {
    @Query("SELECT * FROM user_events ORDER BY isoDate ASC, timeText ASC")
    fun observeAll(): Flow<List<UserEventEntity>>

    @Query("SELECT * FROM user_events ORDER BY isoDate ASC, timeText ASC")
    suspend fun getAllOnce(): List<UserEventEntity>

    @Query("SELECT * FROM user_events WHERE reminderEnabled = 1 ORDER BY isoDate ASC, timeText ASC")
    suspend fun getReminderEnabledOnce(): List<UserEventEntity>

    @Query("SELECT * FROM user_events WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): UserEventEntity?

    @Query("SELECT * FROM user_events WHERE isoDate = :isoDate ORDER BY timeText ASC")
    fun observeForDate(isoDate: String): Flow<List<UserEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: UserEventEntity): Long

    @Update
    suspend fun update(entity: UserEventEntity)

    @Delete
    suspend fun delete(entity: UserEventEntity)

    @Query("DELETE FROM user_events WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM user_events")
    suspend fun deleteAll()
}

@Dao
interface TasbihDao {
    @Query("SELECT * FROM tasbih_items ORDER BY id ASC")
    fun observeAll(): Flow<List<TasbihItemEntity>>

    @Query("SELECT * FROM tasbih_items ORDER BY id ASC")
    suspend fun getAllOnce(): List<TasbihItemEntity>

    @Query("SELECT COUNT(*) FROM tasbih_items")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TasbihItemEntity): Long

    @Update
    suspend fun update(entity: TasbihItemEntity)

    @Delete
    suspend fun delete(entity: TasbihItemEntity)

    @Query("DELETE FROM tasbih_items")
    suspend fun deleteAll()
}

@Dao
interface PersonalAlarmDao {
    @Query("SELECT * FROM personal_alarms ORDER BY hour ASC, minute ASC, id ASC")
    fun observeAll(): Flow<List<PersonalAlarmEntity>>

    @Query("SELECT * FROM personal_alarms ORDER BY hour ASC, minute ASC, id ASC")
    suspend fun getAllOnce(): List<PersonalAlarmEntity>

    @Query("SELECT * FROM personal_alarms WHERE enabled = 1")
    suspend fun getEnabledOnce(): List<PersonalAlarmEntity>

    @Query("SELECT * FROM personal_alarms WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): PersonalAlarmEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PersonalAlarmEntity): Long

    @Update
    suspend fun update(entity: PersonalAlarmEntity)

    @Delete
    suspend fun delete(entity: PersonalAlarmEntity)

    @Query("DELETE FROM personal_alarms WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM personal_alarms")
    suspend fun deleteAll()
}
