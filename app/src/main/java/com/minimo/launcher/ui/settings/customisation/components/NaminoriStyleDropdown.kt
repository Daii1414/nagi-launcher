package com.minimo.launcher.ui.settings.customisation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.minimo.launcher.R
import com.minimo.launcher.data.naminori.NaminoriWidgetStyle

private val SHOWN_STYLES = listOf(
    NaminoriWidgetStyle.Year,
    NaminoriWidgetStyle.MonthStrip,
    NaminoriWidgetStyle.MonthCalendar,
    NaminoriWidgetStyle.Line
)

/** Picks one of the Naminori block designs; "Off" is the toggle above this row. */
@Composable
fun NaminoriStyleDropdown(
    selectedStyle: NaminoriWidgetStyle,
    onStyleSelected: (NaminoriWidgetStyle) -> Unit
) {
    val labels = mapOf(
        NaminoriWidgetStyle.Year to stringResource(R.string.naminori_style_year),
        NaminoriWidgetStyle.MonthStrip to stringResource(R.string.naminori_style_month_strip),
        NaminoriWidgetStyle.MonthCalendar to stringResource(R.string.naminori_style_month_calendar),
        NaminoriWidgetStyle.Line to stringResource(R.string.naminori_style_line)
    )
    SettingsDropdownRow(
        title = stringResource(R.string.naminori_style),
        selectedOption = selectedStyle.takeIf { it != NaminoriWidgetStyle.Off },
        options = SHOWN_STYLES,
        onOptionSelected = onStyleSelected,
        optionLabel = labels::getValue
    )
}
