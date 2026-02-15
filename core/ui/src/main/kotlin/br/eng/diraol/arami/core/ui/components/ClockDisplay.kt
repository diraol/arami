package br.eng.diraol.arami.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.eng.diraol.arami.core.domain.model.ClockStyle
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ClockDisplay(
    clockStyle: ClockStyle,
    textColor: Color = Color.White,
    modifier: Modifier = Modifier,
) {
    var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val now = remember(currentTime) { LocalDateTime.now() }

    when (clockStyle) {
        ClockStyle.DIGITAL_LARGE -> DigitalLargeClock(now = now, textColor = textColor, modifier = modifier)
        ClockStyle.DIGITAL_MINIMAL -> DigitalMinimalClock(now = now, textColor = textColor, modifier = modifier)
        ClockStyle.ANALOG_SIMPLE -> AnalogSimpleClock(now = now, color = textColor, modifier = modifier)
    }
}

@Composable
private fun DigitalLargeClock(
    now: LocalDateTime,
    textColor: Color,
    modifier: Modifier = Modifier,
) {
    val timeText = remember(now.hour, now.minute) {
        now.format(DateTimeFormatter.ofPattern("HH:mm"))
    }

    Text(
        text = timeText,
        style = MaterialTheme.typography.displayLarge.copy(
            fontSize = 72.sp,
            fontWeight = FontWeight.Thin,
            letterSpacing = 4.sp,
        ),
        color = textColor,
        modifier = modifier,
    )
}

@Composable
private fun DigitalMinimalClock(
    now: LocalDateTime,
    textColor: Color,
    modifier: Modifier = Modifier,
) {
    val timeText = remember(now.hour, now.minute) {
        now.format(DateTimeFormatter.ofPattern("HH:mm"))
    }

    Text(
        text = timeText,
        style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Light,
            letterSpacing = 2.sp,
        ),
        color = textColor,
        modifier = modifier,
    )
}

@Composable
private fun AnalogSimpleClock(
    now: LocalDateTime,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val hour = now.hour % 12
    val minute = now.minute
    val second = now.second

    Canvas(modifier = modifier.size(120.dp)) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.minDimension / 2 * 0.85f

        // Clock face circle
        drawCircle(
            color = color.copy(alpha = 0.3f),
            radius = radius,
            center = center,
            style = Stroke(width = 2.dp.toPx()),
        )

        // Hour hand
        val hourAngle = Math.toRadians(((hour + minute / 60.0) * 30.0 - 90.0))
        drawLine(
            color = color,
            start = center,
            end = Offset(
                center.x + (radius * 0.5f * cos(hourAngle)).toFloat(),
                center.y + (radius * 0.5f * sin(hourAngle)).toFloat(),
            ),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round,
        )

        // Minute hand
        val minuteAngle = Math.toRadians((minute * 6.0 - 90.0))
        drawLine(
            color = color,
            start = center,
            end = Offset(
                center.x + (radius * 0.7f * cos(minuteAngle)).toFloat(),
                center.y + (radius * 0.7f * sin(minuteAngle)).toFloat(),
            ),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )

        // Second hand
        val secondAngle = Math.toRadians((second * 6.0 - 90.0))
        drawLine(
            color = color.copy(alpha = 0.6f),
            start = center,
            end = Offset(
                center.x + (radius * 0.75f * cos(secondAngle)).toFloat(),
                center.y + (radius * 0.75f * sin(secondAngle)).toFloat(),
            ),
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Round,
        )

        // Center dot
        drawCircle(color = color, radius = 3.dp.toPx(), center = center)
    }
}

@Composable
fun DateDisplay(
    textColor: Color = Color.White,
    modifier: Modifier = Modifier,
) {
    val now = remember { LocalDateTime.now() }
    val dateText = remember(now.dayOfMonth) {
        now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM"))
    }

    Text(
        text = dateText,
        style = MaterialTheme.typography.bodyLarge.copy(
            fontWeight = FontWeight.Light,
            letterSpacing = 1.sp,
        ),
        color = textColor.copy(alpha = 0.8f),
        modifier = modifier,
    )
}
