package br.eng.diraol.arami.core.domain.repository

import br.eng.diraol.arami.core.domain.model.AppUsageInfo
import br.eng.diraol.arami.core.domain.model.DailyUsageSummary
import java.time.LocalDate

interface UsageRepository {
    fun hasUsageStatsPermission(): Boolean
    suspend fun getDailyUsage(date: LocalDate): DailyUsageSummary
    suspend fun getAppUsageToday(packageName: String): AppUsageInfo?
}
