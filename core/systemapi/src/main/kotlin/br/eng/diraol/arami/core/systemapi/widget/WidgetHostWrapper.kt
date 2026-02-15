package br.eng.diraol.arami.core.systemapi.widget

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.Intent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WidgetHostWrapper @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    companion object {
        private const val HOST_ID = 1024
    }

    val appWidgetHost: AppWidgetHost by lazy {
        AppWidgetHost(context, HOST_ID)
    }

    val appWidgetManager: AppWidgetManager by lazy {
        AppWidgetManager.getInstance(context)
    }

    fun startListening() {
        appWidgetHost.startListening()
    }

    fun stopListening() {
        appWidgetHost.stopListening()
    }

    fun allocateAppWidgetId(): Int =
        appWidgetHost.allocateAppWidgetId()

    fun deleteAppWidgetId(widgetId: Int) {
        appWidgetHost.deleteAppWidgetId(widgetId)
    }

    fun createView(widgetId: Int, providerInfo: AppWidgetProviderInfo): AppWidgetHostView =
        appWidgetHost.createView(context, widgetId, providerInfo)

    fun getInstalledProviders(): List<AppWidgetProviderInfo> =
        appWidgetManager.installedProviders

    fun getAppWidgetInfo(widgetId: Int): AppWidgetProviderInfo? =
        appWidgetManager.getAppWidgetInfo(widgetId)

    fun bindAppWidgetIdIfAllowed(widgetId: Int, providerInfo: AppWidgetProviderInfo): Boolean =
        appWidgetManager.bindAppWidgetIdIfAllowed(widgetId, providerInfo.provider)

    fun createBindIntent(widgetId: Int, providerInfo: AppWidgetProviderInfo): Intent =
        Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, providerInfo.provider)
        }
}
