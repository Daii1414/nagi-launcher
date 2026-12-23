package com.minimo.launcher.ui.home.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.minimo.launcher.data.weather.WeatherData
import com.minimo.launcher.ui.components.BatteryPercentView
import com.minimo.launcher.ui.components.ScreenTimeView
import com.minimo.launcher.ui.components.WeatherView
import kotlinx.coroutines.flow.StateFlow

/**
 * The line under the clock: battery (in the day progress layout), screen time, then the weather,
 * each shown when enabled and loaded. The weather is collected here, so its updates recompose
 * only this line.
 */
@Composable
fun HomeInfoLine(
    horizontalAlignment: Alignment.Horizontal,
    screenTimeMinutes: Long?,
    onScreenTimeClick: () -> Unit,
    weatherData: StateFlow<WeatherData?>?,
    onWeatherClick: () -> Unit,
    textColor: Color,
    textShadow: Shadow?,
    showBattery: Boolean = false,
    onBatteryClick: () -> Unit = {},
    // The day progress layout has no dividers, only gaps, like the battery/weather line
    // of the minimal home screen.
    spacedWithoutDivider: Boolean = false
) {
    val weather = weatherData?.collectAsStateWithLifecycle()?.value
    val showScreenTime = screenTimeMinutes != null
    val showWeather = weather != null

    if (!showBattery && !showScreenTime && !showWeather) return

    Row(
        // Placed like the clock above it.
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentWidth(horizontalAlignment),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showBattery) {
            BatteryPercentView(
                fontSize = 18.sp,
                fontWeight = null,
                textColor = textColor,
                textShadow = textShadow,
                onClick = onBatteryClick
            )
        }
        if (showBattery && (showScreenTime || showWeather)) {
            InfoSeparator(spacedWithoutDivider, textColor, textShadow)
        }
        if (screenTimeMinutes != null) {
            ScreenTimeView(
                minutes = screenTimeMinutes,
                onClick = onScreenTimeClick,
                textColor = textColor,
                textShadow = textShadow
            )
        }
        if (showScreenTime && showWeather) {
            InfoSeparator(spacedWithoutDivider, textColor, textShadow)
        }
        if (weather != null) {
            WeatherView(
                weather = weather,
                onClick = onWeatherClick,
                textColor = textColor,
                textShadow = textShadow
            )
        }
    }
}

@Composable
private fun InfoSeparator(spacedOnly: Boolean, textColor: Color, textShadow: Shadow?) {
    Text(
        // Non-breaking spaces keep the gap when the text wraps.
        text = if (spacedOnly) "\u00A0\u00A0\u00A0" else "  |  ",
        fontSize = 18.sp,
        color = textColor,
        style = LocalTextStyle.current.copy(shadow = textShadow)
    )
}
