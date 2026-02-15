package br.eng.diraol.arami.core.ui.components

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.core.graphics.drawable.toBitmap

@Composable
fun GrayscaleImage(
    drawable: Drawable?,
    contentDescription: String?,
    isGrayscale: Boolean,
    modifier: Modifier = Modifier,
) {
    drawable ?: return

    val bitmap = androidx.compose.runtime.remember(drawable) {
        drawable.toBitmap().asImageBitmap()
    }

    val colorFilter = if (isGrayscale) {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    } else {
        null
    }

    Image(
        bitmap = bitmap,
        contentDescription = contentDescription,
        colorFilter = colorFilter,
        contentScale = ContentScale.Fit,
        modifier = modifier,
    )
}
