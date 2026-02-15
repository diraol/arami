package br.eng.diraol.arami.core.data.repository

import br.eng.diraol.arami.core.data.local.database.dao.AppBlockingConfigDao
import br.eng.diraol.arami.core.data.local.database.dao.BlockingScheduleDao
import br.eng.diraol.arami.core.data.local.database.entity.AppBlockingConfigEntity
import br.eng.diraol.arami.core.data.local.database.entity.BlockingScheduleEntity
import br.eng.diraol.arami.core.domain.model.AppBlockingConfig
import br.eng.diraol.arami.core.domain.model.BlockingSchedule
import br.eng.diraol.arami.core.domain.repository.BlockingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BlockingRepositoryImpl @Inject constructor(
    private val appBlockingConfigDao: AppBlockingConfigDao,
    private val blockingScheduleDao: BlockingScheduleDao,
) : BlockingRepository {

    override fun getAppBlockingConfig(packageName: String): Flow<AppBlockingConfig?> =
        appBlockingConfigDao.getByPackage(packageName).map { it?.toDomain() }

    override fun getAllBlockingConfigs(): Flow<List<AppBlockingConfig>> =
        appBlockingConfigDao.getAll().map { list -> list.map { it.toDomain() } }

    override suspend fun updateBlockingConfig(config: AppBlockingConfig) {
        appBlockingConfigDao.upsert(config.toEntity())
    }

    override suspend fun removeBlockingConfig(packageName: String) {
        appBlockingConfigDao.delete(packageName)
    }

    override fun getSchedules(): Flow<List<BlockingSchedule>> =
        blockingScheduleDao.getAll().map { list -> list.map { it.toDomain() } }

    override suspend fun upsertSchedule(schedule: BlockingSchedule): Long =
        blockingScheduleDao.upsert(schedule.toEntity())

    override suspend fun deleteSchedule(id: Long) {
        blockingScheduleDao.deleteById(id)
    }

    override suspend fun isAppCurrentlyBlocked(packageName: String): Boolean {
        // Check direct block
        val config = appBlockingConfigDao.getByPackageSync(packageName)
        if (config?.isBlocked == true) return true

        // Check active schedules
        val now = LocalDateTime.now()
        val currentDay = now.dayOfWeek
        val currentMinutes = now.hour * 60 + now.minute

        val schedules = blockingScheduleDao.getEnabled().firstOrNull() ?: return false
        return schedules.any { schedule ->
            val dayBit = 1 shl (currentDay.value - 1)
            val isDayActive = schedule.daysOfWeekBitmask and dayBit != 0
            val isTimeActive = currentMinutes in schedule.startTimeMinutes until schedule.endTimeMinutes
            val isPackageBlocked = packageName in schedule.blockedPackages.split(",")
            isDayActive && isTimeActive && isPackageBlocked
        }
    }

    private fun AppBlockingConfigEntity.toDomain() = AppBlockingConfig(
        packageName = packageName,
        isBlocked = isBlocked,
        hasMindfulDelay = hasMindfulDelay,
        mindfulDelaySeconds = mindfulDelaySeconds,
        dailyTimeLimitMinutes = dailyTimeLimitMinutes,
    )

    private fun AppBlockingConfig.toEntity() = AppBlockingConfigEntity(
        packageName = packageName,
        isBlocked = isBlocked,
        hasMindfulDelay = hasMindfulDelay,
        mindfulDelaySeconds = mindfulDelaySeconds,
        dailyTimeLimitMinutes = dailyTimeLimitMinutes,
    )

    private fun BlockingScheduleEntity.toDomain() = BlockingSchedule(
        id = id,
        name = name,
        startTime = LocalTime.of(startTimeMinutes / 60, startTimeMinutes % 60),
        endTime = LocalTime.of(endTimeMinutes / 60, endTimeMinutes % 60),
        daysOfWeek = DayOfWeek.entries.filter { daysOfWeekBitmask and (1 shl (it.value - 1)) != 0 }.toSet(),
        blockedPackages = blockedPackages.split(",").filter { it.isNotBlank() }.toSet(),
        isEnabled = isEnabled,
    )

    private fun BlockingSchedule.toEntity() = BlockingScheduleEntity(
        id = id,
        name = name,
        startTimeMinutes = startTime.hour * 60 + startTime.minute,
        endTimeMinutes = endTime.hour * 60 + endTime.minute,
        daysOfWeekBitmask = daysOfWeek.fold(0) { acc, day -> acc or (1 shl (day.value - 1)) },
        blockedPackages = blockedPackages.joinToString(","),
        isEnabled = isEnabled,
    )
}
