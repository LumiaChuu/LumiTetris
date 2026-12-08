package com.lumify.app.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Flow
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "alarms")
data class Alarms(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val timeMillis: Long,
    val isActive: Boolean = true,
    val repeatDays: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
)

@Dao
interface AlarmsDao {
    @Query("SELECT * FROM alarms ORDER BY timeMillis ASC")
    fun observeAll(): Flow<List<Alarms>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(alarm: Alarms): Long

    @Update
    suspend fun update(alarm: Alarms)

    @Delete
    suspend fun delete(alarm: Alarms)
}
