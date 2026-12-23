package com.minimo.launcher.ui.settings.naminori

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.minimo.launcher.R
import com.minimo.launcher.data.naminori.NaminoriData
import com.minimo.launcher.data.naminori.NaminoriHeatmapShape
import com.minimo.launcher.data.naminori.NaminoriHeatmapSize
import com.minimo.launcher.data.naminori.NaminoriHeatmapTheme
import com.minimo.launcher.data.naminori.NaminoriStat
import com.minimo.launcher.data.naminori.NaminoriWidgetStyle
import com.minimo.launcher.ui.home.components.NaminoriStatsColumn
import com.minimo.launcher.ui.settings.customisation.components.NaminoriStyleDropdown
import com.minimo.launcher.ui.settings.customisation.components.NaminoriTokenDialog
import com.minimo.launcher.ui.settings.customisation.components.SettingsDropdownRow
import com.minimo.launcher.ui.settings.customisation.components.SettingsItem
import com.minimo.launcher.ui.settings.customisation.components.ToggleItem
import com.minimo.launcher.ui.theme.Dimens

private val STAT_ROW_HEIGHT = 52.dp

/** The Naminori tab of the settings: the home block, its design, the token and the stats. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NaminoriSettingsScreen(
    viewModel: NaminoriSettingsViewModel,
    onBackClick: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showTokenDialog by remember { mutableStateOf(false) }
    val heatmapThemeLabels = NaminoriHeatmapTheme.entries.associateWith {
        stringResource(heatmapThemeNameRes(it))
    }
    val heatmapShapeLabels = NaminoriHeatmapShape.entries.associateWith {
        stringResource(heatmapShapeNameRes(it))
    }
    val heatmapSizeLabels = NaminoriHeatmapSize.entries.associateWith {
        stringResource(heatmapSizeNameRes(it))
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.naminori_name)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { paddingValues ->
        if (!state.loaded) return@Scaffold

        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            ToggleItem(
                title = stringResource(R.string.naminori_widget),
                subtitle = stringResource(R.string.naminori_widget_description),
                isChecked = state.style != NaminoriWidgetStyle.Off,
                onToggleClick = {
                    val turningOn = state.style == NaminoriWidgetStyle.Off
                    viewModel.onToggleNaminoriWidget()
                    // Without a token there is no data: ask for it right away.
                    if (turningOn && state.token.isBlank()) showTokenDialog = true
                }
            )

            if (state.style != NaminoriWidgetStyle.Off) {
                HorizontalDivider(modifier = Modifier.padding(top = 16.dp))

                NaminoriStyleDropdown(
                    selectedStyle = state.style,
                    onStyleSelected = viewModel::onStyleChanged
                )

                if (state.style != NaminoriWidgetStyle.Line) {
                    HorizontalDivider()

                    SettingsDropdownRow(
                        title = stringResource(R.string.naminori_heatmap_theme),
                        selectedOption = state.heatmapTheme,
                        options = NaminoriHeatmapTheme.entries,
                        onOptionSelected = viewModel::onHeatmapThemeChanged,
                        optionLabel = heatmapThemeLabels::getValue
                    )

                    HorizontalDivider()

                    SettingsDropdownRow(
                        title = stringResource(R.string.naminori_heatmap_shape),
                        selectedOption = state.heatmapShape,
                        options = NaminoriHeatmapShape.entries,
                        onOptionSelected = viewModel::onHeatmapShapeChanged,
                        optionLabel = heatmapShapeLabels::getValue
                    )

                    HorizontalDivider()

                    SettingsDropdownRow(
                        title = stringResource(R.string.naminori_heatmap_size),
                        selectedOption = state.heatmapSize,
                        options = NaminoriHeatmapSize.entries,
                        onOptionSelected = viewModel::onHeatmapSizeChanged,
                        optionLabel = heatmapSizeLabels::getValue
                    )

                    ToggleItem(
                        title = stringResource(R.string.naminori_heatmap_months),
                        isChecked = state.showMonthLabels,
                        onToggleClick = viewModel::onShowMonthLabelsToggled
                    )
                }

                HorizontalDivider()

                SettingsItem(
                    name = stringResource(R.string.naminori_token),
                    onClick = { showTokenDialog = true }
                )
            }

            HorizontalDivider(modifier = Modifier.padding(top = 16.dp))

            Column(modifier = Modifier.padding(horizontal = Dimens.APP_HORIZONTAL_SPACING)) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.naminori_stats_title),
                    fontSize = 20.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.naminori_stats_description),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                NaminoriStatsPreview(stats = state.statsEnabled)
            }

            Spacer(modifier = Modifier.height(8.dp))

            NaminoriStatsList(state = state, viewModel = viewModel)

            TextButton(
                onClick = viewModel::onStatsReset,
                modifier = Modifier.padding(horizontal = Dimens.APP_HORIZONTAL_SPACING)
            ) {
                Text(text = stringResource(R.string.naminori_stats_reset))
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showTokenDialog) {
        NaminoriTokenDialog(
            currentToken = state.token,
            onSave = { token ->
                viewModel.onTokenChanged(token)
                showTokenDialog = false
            },
            onDismiss = { showTokenDialog = false }
        )
    }
}

/** The stats list: enabled ones on top with a drag handle, disabled ones below. */
@Composable
private fun NaminoriStatsList(
    state: NaminoriSettingsState,
    viewModel: NaminoriSettingsViewModel
) {
    val rowHeightPx = with(LocalDensity.current) { STAT_ROW_HEIGHT.toPx() }
    val haptics = LocalHapticFeedback.current
    var draggingStat by remember { mutableStateOf<NaminoriStat?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    Column {
        state.statsEnabled.forEach { stat ->
            key(stat) {
                val dragging = draggingStat == stat
                StatRow(
                    stat = stat,
                    enabled = true,
                    modifier = Modifier
                        .zIndex(if (dragging) 1f else 0f)
                        .graphicsLayer {
                            translationY = if (dragging) dragOffsetY else 0f
                        },
                    onToggle = { show -> viewModel.onStatToggled(stat, show) },
                    onDragStart = {
                        draggingStat = stat
                        dragOffsetY = 0f
                    },
                    onDrag = { delta ->
                        dragOffsetY += delta
                        while (true) {
                            val steps = (dragOffsetY / rowHeightPx).toInt()
                            if (steps == 0) break
                            val step = if (steps > 0) 1 else -1
                            if (viewModel.onStatMoved(stat, step)) {
                                dragOffsetY -= step * rowHeightPx
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            } else {
                                // Already at the top or bottom: the row stays under the finger.
                                dragOffsetY = step * rowHeightPx * 0.45f
                                break
                            }
                        }
                    },
                    onDragEnd = {
                        draggingStat = null
                        dragOffsetY = 0f
                    }
                )
            }
        }
        state.statsDisabled.forEach { stat ->
            key(stat) {
                StatRow(
                    stat = stat,
                    enabled = false,
                    onToggle = { show -> viewModel.onStatToggled(stat, show) }
                )
            }
        }
    }
}

@Composable
private fun StatRow(
    stat: NaminoriStat,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onDragStart: () -> Unit = {},
    onDrag: (Float) -> Unit = {},
    onDragEnd: () -> Unit = {}
) {
    // Updated on every recomposition, so the drag gesture keeps calling the current callbacks
    // while the list reorders around the dragged row.
    val startDrag by rememberUpdatedState(onDragStart)
    val drag by rememberUpdatedState(onDrag)
    val endDrag by rememberUpdatedState(onDragEnd)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(STAT_ROW_HEIGHT)
            .padding(horizontal = Dimens.APP_HORIZONTAL_SPACING),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (enabled) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(44.dp)
                    .pointerInput(stat) {
                        detectDragGestures(
                            onDragStart = { startDrag() },
                            onDragEnd = { endDrag() },
                            onDragCancel = { endDrag() },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                drag(dragAmount.y)
                            }
                        )
                    },
                contentAlignment = Alignment.CenterStart
            ) {
                DragHandle(color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            Spacer(modifier = Modifier.width(44.dp))
        }
        Text(
            text = stringResource(statNameRes(stat)),
            fontSize = 18.sp,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = enabled, onCheckedChange = onToggle)
    }
}

/** Live preview of the top-right block with sample values, in the current language. */
@Composable
private fun NaminoriStatsPreview(stats: List<NaminoriStat>) {
    if (stats.isEmpty()) return
    val sample = remember {
        NaminoriData(
            totalTimeMs = (123 * 60 + 45) * 60_000L,
            todayMs = 12 * 60_000L,
            todayBySkillMs = emptyMap(),
            monthMs = 0L,
            streakDays = 7,
            totalCards = 2345,
            todayCards = 24,
            dailyCardsGoal = 30,
            retentionPercent = 92,
            wordsLearned = 1234,
            dueReviews = 42,
            goalPct = 12,
            dayTimeMs = emptyMap(),
            dayCards = emptyMap(),
            rank = 125,
            rankTotal = 462,
            questsDone = 1,
            questsTotal = 3,
            dailyTimeGoalMs = 170 * 60_000L,
            bestStreak = 24,
            newWordsYear = 4005,
            readingTitle = "雪国",
            readingPercent = 6,
            readingLeftMs = 45 * 60_000L,
            deckLearnedCards = 14543,
            deckTotalCards = 36300,
            avgPerDayMs = 11 * 60_000L
        )
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        NaminoriStatsColumn(
            data = sample,
            stats = stats,
            textColor = MaterialTheme.colorScheme.onSurface,
            textShadow = null,
            modifier = Modifier.align(Alignment.TopEnd)
        )
    }
}

/** Two columns of three dots: the grip of a reorderable row. */
@Composable
private fun DragHandle(color: Color) {
    Canvas(
        modifier = Modifier
            .width(14.dp)
            .height(20.dp)
    ) {
        val radius = 1.6.dp.toPx()
        val columnX = listOf(size.width * 0.25f, size.width * 0.75f)
        val rowY = listOf(size.height * 0.15f, size.height * 0.5f, size.height * 0.85f)
        for (x in columnX) {
            for (y in rowY) {
                drawCircle(color = color, radius = radius, center = Offset(x, y))
            }
        }
    }
}

private fun heatmapThemeNameRes(theme: NaminoriHeatmapTheme): Int = when (theme) {
    NaminoriHeatmapTheme.Mono -> R.string.naminori_heatmap_theme_mono
    NaminoriHeatmapTheme.Lime -> R.string.naminori_heatmap_theme_lime
    NaminoriHeatmapTheme.Olive -> R.string.naminori_heatmap_theme_olive
    NaminoriHeatmapTheme.Ice -> R.string.naminori_heatmap_theme_ice
    NaminoriHeatmapTheme.Magenta -> R.string.naminori_heatmap_theme_magenta
    NaminoriHeatmapTheme.Flame -> R.string.naminori_heatmap_theme_flame
}

private fun heatmapShapeNameRes(shape: NaminoriHeatmapShape): Int = when (shape) {
    NaminoriHeatmapShape.Rounded -> R.string.naminori_heatmap_shape_rounded
    NaminoriHeatmapShape.Square -> R.string.naminori_heatmap_shape_square
    NaminoriHeatmapShape.Circle -> R.string.naminori_heatmap_shape_circle
}

private fun heatmapSizeNameRes(size: NaminoriHeatmapSize): Int = when (size) {
    NaminoriHeatmapSize.Compact -> R.string.naminori_heatmap_size_compact
    NaminoriHeatmapSize.Normal -> R.string.naminori_heatmap_size_normal
    NaminoriHeatmapSize.Large -> R.string.naminori_heatmap_size_large
}

private fun statNameRes(stat: NaminoriStat): Int = when (stat) {
    NaminoriStat.TodayTime -> R.string.naminori_stat_today_name
    NaminoriStat.CardsToday -> R.string.naminori_stat_cards_name
    NaminoriStat.Retention -> R.string.naminori_stat_retention_name
    NaminoriStat.Streak -> R.string.naminori_stat_streak_name
    NaminoriStat.Words -> R.string.naminori_stat_words_name
    NaminoriStat.Due -> R.string.naminori_stat_due_name
    NaminoriStat.YearCards -> R.string.naminori_stat_year_name
    NaminoriStat.TotalTime -> R.string.naminori_stat_total_name
    NaminoriStat.Goal -> R.string.naminori_stat_goal_name
    NaminoriStat.Rank -> R.string.naminori_stat_rank_name
    NaminoriStat.Quests -> R.string.naminori_stat_quests_name
    NaminoriStat.TimeGoal -> R.string.naminori_stat_time_goal_name
    NaminoriStat.BestStreak -> R.string.naminori_stat_best_streak_name
    NaminoriStat.NewWords -> R.string.naminori_stat_new_words_name
    NaminoriStat.Reading -> R.string.naminori_stat_reading_name
    NaminoriStat.Deck -> R.string.naminori_stat_deck_name
    NaminoriStat.Avg -> R.string.naminori_stat_avg_name
}
