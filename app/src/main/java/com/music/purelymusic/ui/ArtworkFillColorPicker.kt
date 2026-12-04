// Copyright (c) 2026 eason204646. Licensed under Mulan PSL v2.
package com.music.purelymusic.ui

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

private data class ArtworkColorPreset(val color: Int, val chinese: String, val english: String)

private val presetRows = listOf(
    listOf(
        ArtworkColorPreset(0xFFFFFFFF.toInt(), "白色", "White"),
        ArtworkColorPreset(0xFF000000.toInt(), "黑色", "Black"),
        ArtworkColorPreset(0xFFE64B52.toInt(), "红色", "Red"),
        ArtworkColorPreset(0xFFF58838.toInt(), "橙色", "Orange"),
        ArtworkColorPreset(0xFFFFD85A.toInt(), "黄色", "Yellow")
    ),
    listOf(
        ArtworkColorPreset(0xFF5CC568.toInt(), "绿色", "Green"),
        ArtworkColorPreset(0xFF30C8BB.toInt(), "青色", "Teal"),
        ArtworkColorPreset(0xFF3973DB.toInt(), "蓝色", "Blue"),
        ArtworkColorPreset(0xFF9368E8.toInt(), "紫色", "Purple"),
        ArtworkColorPreset(0xFFF785AE.toInt(), "粉色", "Pink")
    )
)

private val artworkFillHex = Regex("[a-fA-F0-9]{6}")

internal fun Int.toArtworkFillHex() = "#%06X".format(this and 0xFFFFFF)

internal fun parseArtworkFillColor(hex: String): Int? =
    hex.trim().removePrefix("#").takeIf(artworkFillHex::matches)?.toIntOrNull(16)?.or(0xFF000000.toInt())

@Composable
internal fun ArtworkFillColorPicker(
    hex: String?,
    color: Int?,
    chinese: Boolean,
    enabled: Boolean,
    onChange: (String?) -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var hsv by rememberSaveable {
        mutableStateOf(
            if (color == null) floatArrayOf(220f, 0.75f, 0.85f)
            else FloatArray(3).also { AndroidColor.colorToHSV(color, it) }
        )
    }
    val (hue, saturation, brightness) = hsv

    fun adjust(hue: Float, saturation: Float, brightness: Float) {
        hsv = floatArrayOf(hue, saturation, brightness)
        onChange(AndroidColor.HSVToColor(hsv).toArtworkFillHex())
    }

    Column {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = hex == null,
                onClick = { onChange(null) },
                enabled = enabled,
                label = { Text(if (chinese) "原色" else "Original") }
            )
            TextButton(onClick = { expanded = !expanded }, enabled = enabled) {
                Text(if (chinese) "更多颜色" else "More colors")
                Icon(
                    if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Column(Modifier.fillMaxWidth().selectableGroup()) {
            presetRows.forEach { row ->
                Row(Modifier.fillMaxWidth()) {
                    row.forEach { preset ->
                        val swatch = Color(preset.color)
                        val selected = color == preset.color
                        Box(
                            Modifier.weight(1f).height(48.dp)
                                .selectable(selected, enabled = enabled, role = Role.RadioButton) {
                                    hsv = FloatArray(3).also { AndroidColor.colorToHSV(preset.color, it) }
                                    onChange(preset.color.toArtworkFillHex())
                                }
                                .semantics { contentDescription = if (chinese) preset.chinese else preset.english },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                Modifier.size(34.dp).background(swatch, CircleShape)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = if (swatch.luminance() > 0.36f) Color.Black else Color.White,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        if (expanded) {
            ArtworkColorSlider(
                label = if (chinese) "色相" else "Hue",
                value = hue,
                range = 0f..360f,
                colors = rainbow,
                enabled = enabled,
                onChange = { adjust(it, saturation, brightness) }
            )
            ArtworkColorSlider(
                label = if (chinese) "饱和度" else "Saturation",
                value = saturation,
                range = 0f..1f,
                colors = listOf(Color.hsv(hue, 0f, brightness), Color.hsv(hue, 1f, brightness)),
                enabled = enabled,
                onChange = { adjust(hue, it, brightness) }
            )
            ArtworkColorSlider(
                label = if (chinese) "亮度" else "Brightness",
                value = brightness,
                range = 0f..1f,
                colors = listOf(Color.Black, Color.hsv(hue, saturation, 1f)),
                enabled = enabled,
                onChange = { adjust(hue, saturation, it) }
            )
            OutlinedTextField(
                value = hex.orEmpty(),
                onValueChange = { input ->
                    parseArtworkFillColor(input)?.let { parsed ->
                        hsv = FloatArray(3).also { AndroidColor.colorToHSV(parsed, it) }
                    }
                    onChange(input.takeUnless(String::isBlank))
                },
                label = { Text(if (chinese) "色值（#RRGGBB）" else "Hex color (#RRGGBB)") },
                isError = hex != null && color == null,
                enabled = enabled,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private val rainbow = (0..6).map { Color.hsv((it * 60f) % 360f, 1f, 1f) }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArtworkColorSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    colors: List<Color>,
    enabled: Boolean,
    onChange: (Float) -> Unit
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.width(80.dp), style = MaterialTheme.typography.labelMedium)
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            enabled = enabled,
            modifier = Modifier.weight(1f).semantics { contentDescription = label },
            track = {
                Box(
                    Modifier.fillMaxWidth().height(6.dp)
                        .background(Brush.horizontalGradient(colors), CircleShape)
                )
            }
        )
    }
}
