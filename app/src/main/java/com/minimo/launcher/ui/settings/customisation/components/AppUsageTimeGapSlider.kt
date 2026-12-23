package com.minimo.launcher.ui.settings.customisation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minimo.launcher.R
import com.minimo.launcher.ui.theme.Dimens
import kotlin.math.roundToInt

@Composable
fun AppUsageTimeGapSlider(
    gapPercent: Float,
    onGapPercentChanged: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.padding(
            horizontal = Dimens.APP_HORIZONTAL_SPACING,
        )
    ) {
        Text(
            text = stringResource(R.string.app_usage_time_gap),
            fontSize = 20.sp
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = "${gapPercent.roundToInt()}%",
            fontSize = 20.sp
        )
    }

    Spacer(modifier = Modifier.height(8.dp))

    Slider(
        modifier = Modifier
            .padding(horizontal = Dimens.APP_HORIZONTAL_SPACING),
        value = gapPercent,
        onValueChange = {
            onGapPercentChanged(it.roundToInt())
        },
        valueRange = 0f..100f,
        steps = 19
    )

    Spacer(modifier = Modifier.height(12.dp))
}
