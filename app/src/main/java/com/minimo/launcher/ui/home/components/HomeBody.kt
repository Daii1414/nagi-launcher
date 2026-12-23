package com.minimo.launcher.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.minimo.launcher.R
import com.minimo.launcher.data.naminori.NaminoriState
import com.minimo.launcher.data.naminori.NaminoriWidgetStyle
import com.minimo.launcher.ui.components.DayProgressView
import com.minimo.launcher.ui.components.TimeAndDateView
import com.minimo.launcher.ui.entities.AppInfo
import com.minimo.launcher.ui.home.HomeScreenState
import com.minimo.launcher.ui.home.HomeViewModel
import com.minimo.launcher.ui.theme.Dimens
import com.minimo.launcher.utils.Constants
import com.minimo.launcher.utils.openDefaultCalendarApp
import com.minimo.launcher.utils.openDefaultClockApp
import com.minimo.launcher.utils.openDigitalWellbeing
import com.minimo.launcher.utils.openNaminori
import com.minimo.launcher.utils.openPowerUsageSummary

@Composable
fun HomeBody(
    paddingValues: PaddingValues,
    state: HomeScreenState,
    viewModel: HomeViewModel,
    homeLazyListState: LazyListState,
    nestedScrollConnection: NestedScrollConnection,
    systemNavigationHeight: Dp,
    statusBarVisible: Boolean,
    navigationBarVisible: Boolean,
    useDarkBottomSheetStatusBarIcons: Boolean,
    useDarkBottomSheetNavigationBarIcons: Boolean,
    onDeleteShortcutClick: (AppInfo) -> Unit,
    onWeatherClick: () -> Unit,
    onScreenTimeDetailsClick: () -> Unit
) {
    val context = LocalContext.current
    val iconCacheRevision by viewModel.iconCacheRevision.collectAsStateWithLifecycle()
    val hasWeatherData by viewModel.hasWeatherData.collectAsStateWithLifecycle()
    val naminoriState by viewModel.naminoriState.collectAsStateWithLifecycle()

    fun launchPreferredApp(preference: String, fallback: () -> Unit) {
        if (!viewModel.onPreferenceAppLaunchRequest(preference)) {
            fallback()
        }
    }

    val onSurfaceColor = MaterialTheme.colorScheme.onSurface

    val textColor =
        remember(state.enableWallpaper, state.lightTextOnWallpaper, onSurfaceColor) {
            if (state.enableWallpaper) {
                if (state.lightTextOnWallpaper) Color.White else Color.Black
            } else {
                onSurfaceColor
            }
        }

    val textShadow = remember(state.enableWallpaper, state.lightTextOnWallpaper) {
        if (state.enableWallpaper && state.lightTextOnWallpaper) {
            Shadow(
                color = Color.Black.copy(alpha = 0.5f),
                offset = Offset(2f, 2f),
                blurRadius = 4f
            )
        } else {
            null
        }
    }

    val itemStyle = rememberLauncherItemStyle(
        state = state,
        home = true,
        textColor = textColor,
        textShadow = textShadow,
        statusBarVisible = statusBarVisible,
        navigationBarVisible = navigationBarVisible,
        useDarkStatusBarIcons = useDarkBottomSheetStatusBarIcons,
        useDarkNavigationBarIcons = useDarkBottomSheetNavigationBarIcons
    )

    val lazyColumnPadding = remember(systemNavigationHeight, paddingValues) {
        PaddingValues(
            bottom = max(systemNavigationHeight, paddingValues.calculateBottomPadding()) + 16.dp
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .consumeWindowInsets(paddingValues)
    ) {
        val dayProgressBarWidth: Dp? = when (state.dayProgressBarWidth) {
            0 -> 120.dp
            1 -> 200.dp
            else -> null
        }
        val showScreenTime = state.showScreenTimeWidget && state.screenTimeMinutes != null
        val showWeather = state.showWeatherWidget && hasWeatherData
        // In the day progress layout the battery moves to the line under the progress bar,
        // like on the minimal home screen.
        val batteryInInfoLine = state.showDayProgress && state.showBatteryLevel
        val showClockArea = state.showHomeClock || (state.showBatteryLevel && !batteryInInfoLine)
        val onBatteryClick = {
            launchPreferredApp(state.batteryAppPreference) {
                context.openPowerUsageSummary()
            }
        }
        val naminoriData = (naminoriState as? NaminoriState.Ready)?.data
        val showNaminoriStats = state.naminoriStats.isNotEmpty() && naminoriData != null
        val showHeaderLeft = showClockArea || state.showDayProgress ||
                showScreenTime || showWeather || batteryInInfoLine
        if (
            state.showHomeClock ||
            state.showBatteryLevel ||
            state.showDayProgress ||
            state.showScreenTimeWidget ||
            // No empty header while the weather has not loaded yet.
            showWeather ||
            state.naminoriWidgetStyle != NaminoriWidgetStyle.Off ||
            state.naminoriStats.isNotEmpty()
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = Dimens.APP_HORIZONTAL_SPACING,
                    vertical = 16.dp
                )
            ) {
                if (showHeaderLeft || showNaminoriStats) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = state.homeClockAlignment
                        ) {
                if (showClockArea) {
                    TimeAndDateView(
                        horizontalAlignment = state.homeClockAlignment,
                        showHomeClock = state.showHomeClock,
                        clockMode = state.homeClockMode,
                        timeTextSize = state.homeTimeTextSize,
                        dateTextSize = state.homeDateTextSize,
                        timeFont = state.homeTimeFont,
                        dateFormat = state.homeDateFormat,
                        timeFormat = state.timeFormat,
                        showBatteryLevel = state.showBatteryLevel && !batteryInInfoLine,
                        textColor = textColor,
                        textShadow = textShadow,
                        onClockClick = {
                            launchPreferredApp(state.clockAppPreference) {
                                context.openDefaultClockApp()
                            }
                        },
                        onDateClick = {
                            launchPreferredApp(state.calendarAppPreference) {
                                context.openDefaultCalendarApp()
                            }
                        },
                        onBatteryClick = onBatteryClick
                    )
                }

                if (state.showDayProgress) {
                    if (state.showHomeClock) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    DayProgressView(
                        horizontalAlignment = state.homeClockAlignment,
                        textColor = textColor,
                        textShadow = textShadow,
                        barWidth = dayProgressBarWidth
                    )
                }

                if (showScreenTime || showWeather || batteryInInfoLine) {
                    if (showClockArea || state.showDayProgress) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    HomeInfoLine(
                        horizontalAlignment = state.homeClockAlignment,
                        screenTimeMinutes = state.screenTimeMinutes.takeIf { showScreenTime },
                        onScreenTimeClick = {
                            if (state.screenTimeAppPreference ==
                                Constants.SCREEN_TIME_DETAILS_TARGET
                            ) {
                                onScreenTimeDetailsClick()
                            } else {
                                // Without the chosen app or a Digital Wellbeing, Minimo's own.
                                launchPreferredApp(state.screenTimeAppPreference) {
                                    if (!context.openDigitalWellbeing()) onScreenTimeDetailsClick()
                                }
                            }
                        },
                        weatherData = viewModel.weatherData.takeIf { showWeather },
                        onWeatherClick = onWeatherClick,
                        textColor = textColor,
                        textShadow = textShadow,
                        showBattery = batteryInInfoLine,
                        onBatteryClick = onBatteryClick,
                        spacedWithoutDivider = state.showDayProgress
                    )
                }

                        }

                        if (showNaminoriStats) {
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 12.dp)
                                    .width(1.dp)
                                    .fillMaxHeight()
                                    .background(textColor.copy(alpha = 0.14f))
                            )
                            NaminoriStatsColumn(
                                data = naminoriData,
                                stats = state.naminoriStats,
                                textColor = textColor,
                                textShadow = textShadow
                            )
                        }
                    }
                }

                if (state.naminoriWidgetStyle != NaminoriWidgetStyle.Off) {
                    if (naminoriData != null) {
                        if (showHeaderLeft || showNaminoriStats) {
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        NaminoriWidget(
                            data = naminoriData,
                            style = state.naminoriWidgetStyle,
                            heatmapTheme = state.naminoriHeatmapTheme,
                            heatmapShape = state.naminoriHeatmapShape,
                            heatmapSize = state.naminoriHeatmapSize,
                            showMonthLabels = state.naminoriShowMonthLabels,
                            horizontalAlignment = state.homeClockAlignment,
                            textColor = textColor,
                            textShadow = textShadow,
                            onClick = { context.openNaminori() }
                        )
                    } else if (naminoriState is NaminoriState.Error) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.naminori_unavailable),
                            fontSize = 13.sp,
                            color = textColor.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }

        val homeRows = remember(state.folders, state.favouriteApps) { state.homeRows }
        LazyColumn(
            state = homeLazyListState,
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(nestedScrollConnection),
            contentPadding = lazyColumnPadding,
            verticalArrangement = state.appsArrangementVertical
        ) {
            items(
                items = homeRows,
                key = { it.key },
                contentType = { it.contentType }
            ) { row ->
                LauncherListItem(
                    modifier = Modifier.animateItem(),
                    row = row,
                    style = itemStyle,
                    viewModel = viewModel,
                    context = context,
                    home = true,
                    iconCacheRevision = iconCacheRevision,
                    showAppUsageTime = state.showAppUsageTime,
                    appUsageTimeGapPercent = state.appUsageTimeGapPercent,
                    appUsageMinutes = state.appUsageMinutes,
                    onDeleteShortcut = onDeleteShortcutClick
                )
            }

        }
    }
}
