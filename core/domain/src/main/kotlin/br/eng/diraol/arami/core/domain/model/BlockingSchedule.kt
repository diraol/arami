package br.eng.diraol.arami.core.domain.model

import java.time.DayOfWeek
import java.time.LocalTime

data class BlockingSchedule(
    val id: Long = 0,
    val name: String,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val daysOfWeek: Set<DayOfWeek>,
    val blockedPackages: Set<String>,
    val isEnabled: Boolean = true,
)

data class AppBlockingConfig(
    val packageName: String,
    val isBlocked: Boolean = false,
    val hasMindfulDelay: Boolean = false,
    val mindfulDelaySeconds: Int = 15,
    val dailyTimeLimitMinutes: Int? = null,
)
