package com.minimo.launcher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minimo.launcher.R
import kotlin.math.roundToInt

/**
 * "Day in progress N%" under the date, with a bar that is solid for the elapsed part of the day
 * and dotted for the rest. [barWidth] null stretches the bar across the whole header column.
 */
@Composable
fun DayProgressView(
    horizontalAlignment: Alignment.Horizontal,
    textColor: Color,
    textShadow: Shadow?,
    barWidth: Dp? = 120.dp
) {
    val currentDateTime = rememberCurrentDateTime(enabled = true, updateEveryMinute = true)
    val minutes = currentDateTime.hour * 60 + currentDateTime.minute
    val percent = (minutes * 100f / MINUTES_IN_DAY).roundToInt().coerceIn(0, 100)
    val fraction = minutes / MINUTES_IN_DAY

    Column(
        horizontalAlignment = horizontalAlignment,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(R.string.day_in_progress, percent),
            fontSize = 14.sp,
            color = textColor,
            style = LocalTextStyle.current.copy(shadow = textShadow)
        )

        Spacer(modifier = Modifier.height(5.dp))

        Canvas(
            modifier = Modifier
                .then(
                    if (barWidth != null) Modifier.width(barWidth)
                    else Modifier.fillMaxWidth()
                )
                .height(6.dp)
        ) {
            // Dots for the part of the day that is still ahead.
            val dotRadius = 1.1.dp.toPx()
            val dotStep = 3.4.dp.toPx()
            var x = dotRadius
            while (x < size.width) {
                drawCircle(
                    color = textColor.copy(alpha = 0.35f),
                    radius = dotRadius,
                    center = Offset(x, size.height / 2f)
                )
                x += dotStep
            }
            // Solid rounded bar for the part of the day that has passed.
            val radius = CornerRadius(size.height / 2f, size.height / 2f)
            drawRoundRect(
                color = textColor,
                size = Size(size.width * fraction, size.height),
                cornerRadius = radius
            )
        }
    }
}

private const val MINUTES_IN_DAY = 24f * 60f
