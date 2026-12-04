package com.music.purelymusic.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.NoteAdd
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.music.purelymusic.R
import com.music.purelymusic.ui.theme.AMPlayerTheme

@Composable
fun OnboardingScreen(language: String, onComplete: () -> Unit) {
    val chinese = language == "zh"

    FirstRunPage(
        screenTitle = if (chinese) "新手引导" else "Getting started",
        actionLabel = if (chinese) "继续" else "Continue",
        onContinue = onComplete
    ) {
        FirstRunHeading(
            title = if (chinese) "你的音乐，\n随时开听" else "Your music,\nready to play",
            chinese = chinese
        )
        RecordSleeve(Modifier.padding(top = 20.dp, bottom = 10.dp))
        FirstRunDetail(
            icon = Icons.AutoMirrored.Outlined.NoteAdd,
            title = if (chinese) "导入本地音乐" else "Import your music",
            description = if (chinese) "点击首页右上角的「＋」，可导入一首歌或一次添加多首。"
                else "Tap + on Home to import one song or add several at once."
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        FirstRunDetail(
            icon = Icons.Outlined.LibraryMusic,
            title = if (chinese) "浏览你的资料库" else "Explore your library",
            description = if (chinese) "按专辑或歌手找歌，把喜欢的曲目加入播放列表。"
                else "Browse by album or artist and add favorites to playlists."
        )
    }
}

@Composable
private fun RecordSleeve(modifier: Modifier = Modifier) {
    BoxWithConstraints(
        modifier = modifier.fillMaxWidth().aspectRatio(1.56f)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF47272B), Color(0xFF211B20)))),
        contentAlignment = Alignment.CenterStart
    ) {
        val sleeveSize = maxWidth * 0.53f
        VinylRecord(Modifier.offset(x = maxWidth * 0.39f).size(sleeveSize))
        Image(
            painter = painterResource(R.drawable.onboarding_album_art),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.offset(x = maxWidth * 0.08f).size(sleeveSize)
                .shadow(14.dp, RoundedCornerShape(4.dp))
                .clip(RoundedCornerShape(4.dp))
        )
    }
}

@Composable
private fun VinylRecord(modifier: Modifier) {
    Canvas(modifier) {
        val radius = size.minDimension / 2f
        drawCircle(Color(0xFF121115))
        drawCircle(
            brush = Brush.linearGradient(
                0f to Color(0xFF40343E),
                0.5f to Color(0xFF1A171C),
                1f to Color(0xFF3B313B)
            ),
            radius = radius * 0.97f
        )
        for (groove in 1..21) {
            drawCircle(
                color = Color.Black.copy(alpha = 0.38f),
                radius = radius * (0.29f + groove * 0.031f),
                style = Stroke(width = 0.75.dp.toPx())
            )
        }
        val rim = radius * 0.89f
        drawArc(
            color = Color(0xFFC8B0B6).copy(alpha = 0.32f),
            startAngle = -52f,
            sweepAngle = 42f,
            useCenter = false,
            topLeft = Offset(center.x - rim, center.y - rim),
            size = Size(rim * 2, rim * 2),
            style = Stroke(width = 1.dp.toPx())
        )
        drawCircle(Color(0xFF97434A), radius = radius * 0.27f)
        drawCircle(Color(0xFF211B20), radius = radius * 0.035f)
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun OnboardingPreview() {
    AMPlayerTheme { OnboardingScreen("zh", onComplete = {}) }
}
