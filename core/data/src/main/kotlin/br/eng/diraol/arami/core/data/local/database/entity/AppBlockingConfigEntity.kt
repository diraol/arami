package br.eng.diraol.arami.core.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_blocking_config")
data class AppBlockingConfigEntity(
    @PrimaryKey
    val packageName: String,
    val isBlocked: Boolean = false,
    val hasMindfulDelay: Boolean = false,
    val mindfulDelaySeconds: Int = 15,
    val dailyTimeLimitMinutes: Int? = null,
)
