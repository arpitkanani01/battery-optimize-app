package com.example.batterycoach.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.batterycoach.domain.BatterySample
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "battery_samples")
data class BatterySampleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val level: Int,
    val charging: Boolean,
    val tempTenthsC: Int,
) {
    fun toDomain() = BatterySample(timestamp, level, charging, tempTenthsC)

    companion object {
        fun from(s: BatterySample) =
            BatterySampleEntity(timestamp = s.timestamp, level = s.level,
                charging = s.charging, tempTenthsC = s.tempTenthsC)
    }
}

@Dao
interface BatterySampleDao {
    @Insert
    suspend fun insert(sample: BatterySampleEntity)

    @Query("SELECT * FROM battery_samples WHERE timestamp >= :since ORDER BY timestamp ASC")
    fun samplesSince(since: Long): Flow<List<BatterySampleEntity>>

    @Query("SELECT * FROM battery_samples WHERE timestamp >= :since ORDER BY timestamp ASC")
    suspend fun samplesSinceOnce(since: Long): List<BatterySampleEntity>

    @Query("SELECT * FROM battery_samples ORDER BY timestamp DESC LIMIT 1")
    fun latest(): Flow<BatterySampleEntity?>

    /** Keeps the log to the last 7 days (PRD F5). */
    @Query("DELETE FROM battery_samples WHERE timestamp < :cutoff")
    suspend fun deleteOlderThan(cutoff: Long)

    @Query("DELETE FROM battery_samples")
    suspend fun clear()
}

@Database(entities = [BatterySampleEntity::class], version = 1, exportSchema = false)
abstract class BatteryDatabase : RoomDatabase() {
    abstract fun batterySampleDao(): BatterySampleDao

    companion object {
        fun create(context: android.content.Context): BatteryDatabase =
            Room.databaseBuilder(context, BatteryDatabase::class.java, "battery_coach.db")
                .build()
    }
}
