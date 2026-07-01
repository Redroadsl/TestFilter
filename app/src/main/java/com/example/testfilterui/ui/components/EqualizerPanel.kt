package com.example.testfilterui.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun EqualizerPanel(
    bands: List<Float>,
    frequencies: List<Float>,
    onBandChanged: (Int, Float) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.height(310.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        userScrollEnabled = true
    ) {
        itemsIndexed(bands) { index, value ->
            EqualizerSlider(
                index = index,
                value = value,
                frequency = frequencies[index],
                onValueChange = { onBandChanged(index, it) },
                enabled = enabled
            )
        }
    }
}

@Composable
private fun EqualizerSlider(
    index: Int,
    value: Float,
    frequency: Float,
    onValueChange: (Float) -> Unit,
    enabled: Boolean
) {
    val sliderTrackLength = 240.dp
    val sliderThumbWidth = 36.dp

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(sliderThumbWidth)
            .padding(horizontal = 2.dp)
    ) {
        Text(
            text = "${value.toInt()}",
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = if (value >= 0) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.error
        )

        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = -12f..12f,
            steps = 48,
            enabled = enabled,
            modifier = Modifier
                .rotate(-90f)
                .layout { measurable, _ ->
                    val w = sliderTrackLength.roundToPx()
                    val h = sliderThumbWidth.roundToPx()
                    val placeable = measurable.measure(Constraints.fixed(w, h))
                    val repW = placeable.height
                    val repH = placeable.width
                    layout(repW, repH) {
                        placeable.placeRelative(
                            (repW - placeable.width) / 2,
                            (repH - placeable.height) / 2
                        )
                    }
                }
                .clipToBounds(),
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )

        val label = when {
            frequency >= 1000f -> "${(frequency / 1000).toInt()}k"
            else -> "${frequency.toInt()}"
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
