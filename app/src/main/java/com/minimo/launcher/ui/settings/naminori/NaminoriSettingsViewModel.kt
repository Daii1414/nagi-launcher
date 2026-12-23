package com.minimo.launcher.ui.settings.naminori

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minimo.launcher.data.Pref
import com.minimo.launcher.data.PreferenceHelper
import com.minimo.launcher.data.Prefs
import com.minimo.launcher.data.naminori.NaminoriHeatmapShape
import com.minimo.launcher.data.naminori.NaminoriHeatmapSize
import com.minimo.launcher.data.naminori.NaminoriHeatmapTheme
import com.minimo.launcher.data.naminori.NaminoriStat
import com.minimo.launcher.data.naminori.NaminoriWidgetStyle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NaminoriSettingsState(
    val loaded: Boolean = false,
    val token: String = "",
    val style: NaminoriWidgetStyle = NaminoriWidgetStyle.Off,
    /** Stats shown in the top-right block of Home, in their order. */
    val statsEnabled: List<NaminoriStat> = NaminoriStat.DEFAULT_ENABLED,
    /** Stats not shown; they keep their order and join the end when turned on. */
    val statsDisabled: List<NaminoriStat> = NaminoriStat.DEFAULT_DISABLED,
    /** Heatmap look, like the Anki Review Heatmap add-on. */
    val heatmapTheme: NaminoriHeatmapTheme = NaminoriHeatmapTheme.Mono,
    val heatmapShape: NaminoriHeatmapShape = NaminoriHeatmapShape.Rounded,
    val heatmapSize: NaminoriHeatmapSize = NaminoriHeatmapSize.Normal,
    val showMonthLabels: Boolean = true
)

/** All Naminori settings: the home block, its design, the API token and the top-right stats. */
@HiltViewModel
class NaminoriSettingsViewModel @Inject constructor(
    private val preferenceHelper: PreferenceHelper
) : ViewModel() {
    private val _state = MutableStateFlow(NaminoriSettingsState())
    val state: StateFlow<NaminoriSettingsState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            preferenceHelper.getHomePreferencesFlow().collect { prefs ->
                val (enabled, disabled) = NaminoriStat.parse(prefs.naminoriStats)
                _state.update {
                    it.copy(
                        loaded = true,
                        token = prefs.naminoriToken,
                        style = NaminoriWidgetStyle.fromStorage(prefs.naminoriWidgetStyle),
                        statsEnabled = enabled,
                        statsDisabled = disabled,
                        heatmapTheme =
                            NaminoriHeatmapTheme.fromStorage(prefs.naminoriHeatmapTheme),
                        heatmapShape =
                            NaminoriHeatmapShape.fromStorage(prefs.naminoriHeatmapShape),
                        heatmapSize =
                            NaminoriHeatmapSize.fromStorage(prefs.naminoriHeatmapSize),
                        showMonthLabels = prefs.naminoriHeatmapMonths
                    )
                }
            }
        }
    }

    fun onToggleNaminoriWidget() {
        val turningOn = _state.value.style == NaminoriWidgetStyle.Off
        save(
            Prefs.naminoriWidgetStyle,
            if (turningOn) NaminoriWidgetStyle.Year.storage else NaminoriWidgetStyle.Off.storage
        )
    }

    fun onStyleChanged(style: NaminoriWidgetStyle) =
        save(Prefs.naminoriWidgetStyle, style.storage)

    fun onTokenChanged(token: String) = save(Prefs.naminoriToken, token.trim())

    fun onHeatmapThemeChanged(theme: NaminoriHeatmapTheme) =
        save(Prefs.naminoriHeatmapTheme, theme.storage)

    fun onHeatmapShapeChanged(shape: NaminoriHeatmapShape) =
        save(Prefs.naminoriHeatmapShape, shape.storage)

    fun onHeatmapSizeChanged(size: NaminoriHeatmapSize) =
        save(Prefs.naminoriHeatmapSize, size.storage)

    fun onShowMonthLabelsToggled() =
        save(Prefs.naminoriHeatmapMonths, !_state.value.showMonthLabels)

    fun onStatToggled(stat: NaminoriStat, show: Boolean) {
        val state = _state.value
        if (show == (stat in state.statsEnabled)) return
        val enabled: List<NaminoriStat>
        val disabled: List<NaminoriStat>
        if (show) {
            enabled = state.statsEnabled + stat
            disabled = state.statsDisabled - stat
        } else {
            enabled = state.statsEnabled - stat
            disabled = state.statsDisabled + stat
        }
        _state.update { it.copy(statsEnabled = enabled, statsDisabled = disabled) }
        save(Prefs.naminoriStats, NaminoriStat.storage(enabled, disabled))
    }

    /** Brings the stats back to the default set and order. */
    fun onStatsReset() {
        _state.update {
            it.copy(
                statsEnabled = NaminoriStat.DEFAULT_ENABLED,
                statsDisabled = NaminoriStat.DEFAULT_DISABLED
            )
        }
        save(Prefs.naminoriStats, NaminoriStat.DEFAULT_STORAGE)
    }

    /** Moves an enabled stat by [by] places; false when it is already at the edge. */
    fun onStatMoved(stat: NaminoriStat, by: Int): Boolean {
        val state = _state.value
        val from = state.statsEnabled.indexOf(stat)
        if (from < 0) return false
        val to = from + by
        if (to !in state.statsEnabled.indices) return false
        val enabled = state.statsEnabled.toMutableList().apply { add(to, removeAt(from)) }
        _state.update { it.copy(statsEnabled = enabled) }
        save(Prefs.naminoriStats, NaminoriStat.storage(enabled, state.statsDisabled))
        return true
    }

    private fun <T> save(pref: Pref<T, *>, value: T) {
        viewModelScope.launch { preferenceHelper.set(pref, value) }
    }
}
