package br.eng.diraol.arami.core.data.backup

import android.content.Context
import br.eng.diraol.arami.core.data.local.database.AramiDatabase
import br.eng.diraol.arami.core.data.local.database.entity.AppBlockingConfigEntity
import br.eng.diraol.arami.core.data.local.database.entity.AppFolderEntity
import br.eng.diraol.arami.core.data.local.database.entity.BlockingScheduleEntity
import br.eng.diraol.arami.core.data.local.database.entity.HiddenAppEntity
import br.eng.diraol.arami.core.data.local.datastore.SettingsDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: AramiDatabase,
    private val settingsDataStore: SettingsDataStore,
) {
    suspend fun exportBackup(outputStream: OutputStream) {
        val backup = JSONObject()
        backup.put("version", 1)

        // Hidden apps
        val hiddenApps = database.hiddenAppDao().getAllHiddenApps().first()
        val hiddenArray = JSONArray()
        hiddenApps.forEach { app ->
            hiddenArray.put(JSONObject().apply {
                put("packageName", app.packageName)
                put("hiddenAt", app.hiddenAt)
            })
        }
        backup.put("hiddenApps", hiddenArray)

        // Blocking configs
        val configs = database.appBlockingConfigDao().getAll().first()
        val configsArray = JSONArray()
        configs.forEach { config ->
            configsArray.put(JSONObject().apply {
                put("packageName", config.packageName)
                put("isBlocked", config.isBlocked)
                put("hasMindfulDelay", config.hasMindfulDelay)
                put("mindfulDelaySeconds", config.mindfulDelaySeconds)
                config.dailyTimeLimitMinutes?.let { put("dailyTimeLimitMinutes", it) }
            })
        }
        backup.put("blockingConfigs", configsArray)

        // Schedules
        val schedules = database.blockingScheduleDao().getAll().first()
        val schedulesArray = JSONArray()
        schedules.forEach { schedule ->
            schedulesArray.put(JSONObject().apply {
                put("name", schedule.name)
                put("startTimeMinutes", schedule.startTimeMinutes)
                put("endTimeMinutes", schedule.endTimeMinutes)
                put("daysOfWeekBitmask", schedule.daysOfWeekBitmask)
                put("blockedPackages", schedule.blockedPackages)
                put("isEnabled", schedule.isEnabled)
            })
        }
        backup.put("schedules", schedulesArray)

        // Folders
        val folders = database.appFolderDao().getAll().first()
        val foldersArray = JSONArray()
        folders.forEach { folder ->
            foldersArray.put(JSONObject().apply {
                put("name", folder.name)
                put("packageNames", folder.packageNames)
                put("position", folder.position)
            })
        }
        backup.put("folders", foldersArray)

        // Settings
        val settings = settingsDataStore.userSettings.first()
        backup.put("settings", JSONObject().apply {
            put("themeMode", settings.themeMode.name)
            put("clockStyle", settings.clockStyle.name)
            put("fontSize", settings.fontSize.toDouble())
            put("isMonochromeEnabled", settings.isMonochromeEnabled)
            put("appListDisplayMode", settings.appListDisplayMode.name)
            settings.defaultPhonePackage?.let { put("defaultPhonePackage", it) }
            settings.defaultCameraPackage?.let { put("defaultCameraPackage", it) }
            settings.defaultBrowserPackage?.let { put("defaultBrowserPackage", it) }
        })

        outputStream.write(backup.toString(2).toByteArray())
    }

    suspend fun importBackup(inputStream: InputStream) {
        val json = inputStream.bufferedReader().readText()
        val backup = JSONObject(json)

        // Hidden apps
        val hiddenArray = backup.optJSONArray("hiddenApps")
        if (hiddenArray != null) {
            for (i in 0 until hiddenArray.length()) {
                val obj = hiddenArray.getJSONObject(i)
                database.hiddenAppDao().hideApp(
                    HiddenAppEntity(
                        packageName = obj.getString("packageName"),
                        hiddenAt = obj.optLong("hiddenAt", System.currentTimeMillis()),
                    ),
                )
            }
        }

        // Blocking configs
        val configsArray = backup.optJSONArray("blockingConfigs")
        if (configsArray != null) {
            for (i in 0 until configsArray.length()) {
                val obj = configsArray.getJSONObject(i)
                database.appBlockingConfigDao().upsert(
                    AppBlockingConfigEntity(
                        packageName = obj.getString("packageName"),
                        isBlocked = obj.optBoolean("isBlocked", false),
                        hasMindfulDelay = obj.optBoolean("hasMindfulDelay", false),
                        mindfulDelaySeconds = obj.optInt("mindfulDelaySeconds", 15),
                        dailyTimeLimitMinutes = if (obj.has("dailyTimeLimitMinutes"))
                            obj.getInt("dailyTimeLimitMinutes") else null,
                    ),
                )
            }
        }

        // Schedules
        val schedulesArray = backup.optJSONArray("schedules")
        if (schedulesArray != null) {
            for (i in 0 until schedulesArray.length()) {
                val obj = schedulesArray.getJSONObject(i)
                database.blockingScheduleDao().upsert(
                    BlockingScheduleEntity(
                        name = obj.getString("name"),
                        startTimeMinutes = obj.getInt("startTimeMinutes"),
                        endTimeMinutes = obj.getInt("endTimeMinutes"),
                        daysOfWeekBitmask = obj.getInt("daysOfWeekBitmask"),
                        blockedPackages = obj.getString("blockedPackages"),
                        isEnabled = obj.optBoolean("isEnabled", true),
                    ),
                )
            }
        }

        // Folders
        val foldersArray = backup.optJSONArray("folders")
        if (foldersArray != null) {
            for (i in 0 until foldersArray.length()) {
                val obj = foldersArray.getJSONObject(i)
                database.appFolderDao().upsert(
                    AppFolderEntity(
                        name = obj.getString("name"),
                        packageNames = obj.getString("packageNames"),
                        position = obj.optInt("position", 0),
                    ),
                )
            }
        }

        // Settings
        val settingsObj = backup.optJSONObject("settings")
        if (settingsObj != null) {
            settingsObj.optString("themeMode").takeIf { it.isNotBlank() }?.let {
                runCatching {
                    settingsDataStore.updateThemeMode(
                        br.eng.diraol.arami.core.domain.model.ThemeMode.valueOf(it),
                    )
                }
            }
            settingsObj.optString("clockStyle").takeIf { it.isNotBlank() }?.let {
                runCatching {
                    settingsDataStore.updateClockStyle(
                        br.eng.diraol.arami.core.domain.model.ClockStyle.valueOf(it),
                    )
                }
            }
            if (settingsObj.has("fontSize")) {
                settingsDataStore.updateFontSize(settingsObj.getDouble("fontSize").toFloat())
            }
            if (settingsObj.has("isMonochromeEnabled")) {
                settingsDataStore.updateMonochromeEnabled(settingsObj.getBoolean("isMonochromeEnabled"))
            }
            settingsObj.optString("appListDisplayMode").takeIf { it.isNotBlank() }?.let {
                runCatching {
                    settingsDataStore.updateAppListDisplayMode(
                        br.eng.diraol.arami.core.domain.model.AppListDisplayMode.valueOf(it),
                    )
                }
            }
        }
    }
}
