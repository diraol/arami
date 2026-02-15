package br.eng.diraol.arami.core.ui.components

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.exp

private val LETTERS = ('A'..'Z').toList() + '#'

@Composable
fun AlphabetSidebar(
    availableLetters: Set<Char>,
    onLetterSelected: (Char) -> Unit,
    modifier: Modifier = Modifier,
    textColor: Color = Color.White,
) {
    val haptic = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    var isDragging by remember { mutableStateOf(false) }
    var touchY by remember { mutableFloatStateOf(-1f) }
    var lastSelectedLetter by remember { mutableStateOf<Char?>(null) }

    Box(
        modifier = modifier
            .fillMaxHeight()
            .width(32.dp)
            .pointerInput(availableLetters) {
                detectTapGestures { offset ->
                    val letterHeight = size.height.toFloat() / LETTERS.size
                    val index = (offset.y / letterHeight).toInt().coerceIn(0, LETTERS.size - 1)
                    val letter = LETTERS[index]
                    if (letter in availableLetters) {
                        onLetterSelected(letter)
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                }
            }
            .pointerInput(availableLetters) {
                detectDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        touchY = offset.y
                        val letterHeight = size.height.toFloat() / LETTERS.size
                        val index = (offset.y / letterHeight).toInt().coerceIn(0, LETTERS.size - 1)
                        val letter = LETTERS[index]
                        if (letter in availableLetters && letter != lastSelectedLetter) {
                            lastSelectedLetter = letter
                            onLetterSelected(letter)
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    },
                    onDrag = { change, _ ->
                        touchY = change.position.y
                        val letterHeight = size.height.toFloat() / LETTERS.size
                        val index = (change.position.y / letterHeight)
                            .toInt().coerceIn(0, LETTERS.size - 1)
                        val letter = LETTERS[index]
                        if (letter in availableLetters && letter != lastSelectedLetter) {
                            lastSelectedLetter = letter
                            onLetterSelected(letter)
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    },
                    onDragEnd = {
                        isDragging = false
                        touchY = -1f
                        lastSelectedLetter = null
                    },
                    onDragCancel = {
                        isDragging = false
                        touchY = -1f
                        lastSelectedLetter = null
                    },
                )
            }
            .drawWithContent {
                val letterHeight = size.height / LETTERS.size

                LETTERS.forEachIndexed { index, letter ->
                    val centerY = letterHeight * index + letterHeight / 2
                    val isAvailable = letter in availableLetters

                    // Wave effect: scale up letters near touch point
                    val scale = if (isDragging && touchY >= 0) {
                        val distance = abs(centerY - touchY) / letterHeight
                        val wave = exp(-distance * distance / 4.0).toFloat()
                        1f + wave * 0.8f
                    } else {
                        1f
                    }

                    val baseFontSize = with(density) { 10.sp.toPx() }
                    val fontSize = baseFontSize * scale
                    val alpha = if (isAvailable) {
                        if (isDragging) 0.6f + scale * 0.4f else 0.5f
                    } else {
                        0.2f
                    }

                    val style = TextStyle(
                        color = textColor.copy(alpha = alpha),
                        fontSize = with(density) { fontSize.toSp() },
                        fontWeight = if (scale > 1.3f) FontWeight.Bold else FontWeight.Normal,
                    )

                    val measured = textMeasurer.measure(letter.toString(), style)
                    drawText(
                        textLayoutResult = measured,
                        topLeft = Offset(
                            x = (size.width - measured.size.width) / 2,
                            y = centerY - measured.size.height / 2,
                        ),
                    )
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        // Content drawn via drawWithContent modifier
    }
}
