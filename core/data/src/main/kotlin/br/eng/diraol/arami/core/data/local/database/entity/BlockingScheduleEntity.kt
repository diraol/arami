package br.eng.diraol.arami.core.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blocking_schedules")
data class BlockingScheduleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val startTimeMinutes: Int,   // minutes since midnight
    val endTimeMinutes: Int,     // minutes since midnight
    val daysOfWeekBitmask: Int,  // bit 0 = Monday, bit 6 = Sunday
    val blockedPackages: String, // comma-separated package names
    val isEnabled: Boolean = true,
)
