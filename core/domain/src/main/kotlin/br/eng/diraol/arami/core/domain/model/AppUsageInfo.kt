package br.eng.diraol.arami.core.domain.model

import java.time.Duration

data class AppUsageInfo(
    val packageName: String,
    val label: String,
    val totalTimeInForeground: Duration,
    val lastTimeUsed: Long,
)

data class DailyUsageSummary(
    val date: java.time.LocalDate,
    val totalScreenTime: Duration,
    val appUsages: List<AppUsageInfo>,
    val unlockCount: Int = 0,
)
