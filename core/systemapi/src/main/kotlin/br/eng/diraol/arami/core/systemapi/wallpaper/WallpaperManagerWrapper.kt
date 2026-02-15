package br.eng.diraol.arami.core.systemapi.wallpaper

import android.app.WallpaperManager
import android.content.Context
import android.graphics.drawable.Drawable
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WallpaperManagerWrapper @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val wallpaperManager: WallpaperManager by lazy {
        WallpaperManager.getInstance(context)
    }

    fun getWallpaperDrawable(): Drawable? =
        wallpaperManager.drawable
}
