package br.eng.diraol.arami.core.data.repository

import android.content.Context
import br.eng.diraol.arami.core.domain.model.AppUsageInfo
import br.eng.diraol.arami.core.domain.model.DailyUsageSummary
import br.eng.diraol.arami.core.domain.repository.UsageRepository
import br.eng.diraol.arami.core.systemapi.usage.UsageStatsWrapper
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UsageRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val usageStatsWrapper: UsageStatsWrapper,
) : UsageRepository {

    override fun hasUsageStatsPermission(): Boolean =
        usageStatsWrapper.hasUsageStatsPermission()

    override suspend fun getDailyUsage(date: LocalDate): DailyUsageSummary {
        val zone = ZoneId.systemDefault()
        val startTime = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val endTime = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()

        val stats = usageStatsWrapper.queryUsageStats(startTime, endTime)
        val pm = context.packageManager

        val appUsages = stats
            .filter { (_, stat) -> stat.totalTimeInForeground > 0 }
            .map { (packageName, stat) ->
                val label = runCatching {
                    pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
                }.getOrDefault(packageName)

                AppUsageInfo(
                    packageName = packageName,
                    label = label,
                    totalTimeInForeground = Duration.ofMillis(stat.totalTimeInForeground),
                    lastTimeUsed = stat.lastTimeUsed,
                )
            }
            .sortedByDescending { it.totalTimeInForeground }

        val totalScreenTime = appUsages.fold(Duration.ZERO) { acc, info ->
            acc + info.totalTimeInForeground
        }

        return DailyUsageSummary(
            date = date,
            totalScreenTime = totalScreenTime,
            appUsages = appUsages,
        )
    }

    override suspend fun getAppUsageToday(packageName: String): AppUsageInfo? {
        val today = LocalDate.now()
        val zone = ZoneId.systemDefault()
        val startTime = today.atStartOfDay(zone).toInstant().toEpochMilli()
        val endTime = System.currentTimeMillis()

        val stats = usageStatsWrapper.queryUsageStats(startTime, endTime)
        val stat = stats[packageName] ?: return null
        if (stat.totalTimeInForeground <= 0) return null

        val pm = context.packageManager
        val label = runCatching {
            pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
        }.getOrDefault(packageName)

        return AppUsageInfo(
            packageName = packageName,
            label = label,
            totalTimeInForeground = Duration.ofMillis(stat.totalTimeInForeground),
            lastTimeUsed = stat.lastTimeUsed,
        )
    }
}
