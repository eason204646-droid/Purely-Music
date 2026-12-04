package com.music.purelymusic.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun FirstRunPage(
    screenTitle: String,
    actionLabel: String,
    onContinue: () -> Unit,
    showScreenTitle: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = if (isSystemInDarkTheme()) {
        MaterialTheme.colorScheme.copy(
            background = Color(0xFF1C1818),
            onBackground = Color(0xFFF8EDE3),
            onSurfaceVariant = Color(0xFFC6B9B0),
            outlineVariant = Color(0xFF473C39),
            primary = Color(0xFFF3A9A6)
        )
    } else {
        MaterialTheme.colorScheme.copy(
            background = Color(0xFFFAF6EF),
            onBackground = Color(0xFF2A201E),
            onSurfaceVariant = Color(0xFF665A55),
            outlineVariant = Color(0xFFDED4CA),
            primary = Color(0xFF8D373D)
        )
    }

    MaterialTheme(colorScheme = colors) {
        Box(
            Modifier.fillMaxSize()
                .background(colors.background)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .semantics { paneTitle = screenTitle },
            contentAlignment = Alignment.TopCenter
        ) {
            Column(Modifier.widthIn(max = 512.dp).fillMaxSize().padding(horizontal = 24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(28.dp).background(colors.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = colors.background,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = "Purely Music",
                        modifier = Modifier.weight(1f),
                        color = colors.onBackground,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (showScreenTitle) {
                        Text(
                            text = screenTitle,
                            color = colors.primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                HorizontalDivider(color = colors.outlineVariant)

                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 22.dp),
                    verticalArrangement = Arrangement.Center,
                    content = content
                )

                HorizontalDivider(color = colors.outlineVariant)
                Button(
                    onClick = onContinue,
                    modifier = Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 12.dp)
                        .heightIn(min = 54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.onBackground,
                        contentColor = colors.background
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    Spacer(Modifier.width(18.dp))
                    Text(
                        text = actionLabel,
                        modifier = Modifier.weight(1f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun FirstRunHeading(title: String, chinese: Boolean) {
    Text(
        text = title,
        modifier = Modifier.semantics { heading() },
        color = MaterialTheme.colorScheme.onBackground,
        fontFamily = if (chinese) FontFamily.Default else FontFamily.Serif,
        fontWeight = if (chinese) FontWeight.Bold else FontWeight.Normal,
        fontSize = if (chinese) 36.sp else 44.sp,
        lineHeight = if (chinese) 44.sp else 46.sp,
        letterSpacing = (-0.6).sp
    )
}

@Composable
internal fun FirstRunDetail(icon: ImageVector, title: String, description: String) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.padding(top = 2.dp).size(21.dp)
        )
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                color = colors.onBackground,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 21.sp
            )
            Text(
                text = description,
                modifier = Modifier.padding(top = 3.dp),
                color = colors.onSurfaceVariant,
                fontSize = 14.sp,
                lineHeight = 21.sp
            )
        }
    }
}
