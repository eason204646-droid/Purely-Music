package com.music.purelymusic.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.purelymusic.R
import com.music.purelymusic.ui.theme.AMPlayerTheme

internal const val RELEASE_NOTES_VERSION = "3.1"

@Composable
fun ReleaseNotesScreen(language: String, onDismiss: () -> Unit) {
    val chinese = language == "zh"
    BackHandler(onBack = onDismiss)

    FirstRunPage(
        screenTitle = if (chinese) "$RELEASE_NOTES_VERSION 更新说明" else "What’s new in $RELEASE_NOTES_VERSION",
        actionLabel = if (chinese) "开始使用" else "Start listening",
        onContinue = onDismiss,
        showScreenTitle = true
    ) {
        FirstRunHeading(
            title = if (chinese) "专辑艺术字" else "Album title artwork",
            chinese = chinese
        )
        AlbumTitleArtworkSample(Modifier.padding(top = 18.dp))
        Text(
            text = if (chinese) "从封面提取原有字样，或导入透明图片，把它用作专辑页的标题。"
                else "Extract lettering from a cover or import a transparent image to use as the album page title.",
            modifier = Modifier.padding(top = 14.dp),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 15.sp,
            lineHeight = 23.sp
        )
        Text(
            text = if (chinese) "在资料库长按专辑，选择「专辑艺术字」。"
                else "In Library, touch and hold an album and select Album title artwork.",
            modifier = Modifier.padding(top = 6.dp, bottom = 18.dp),
            color = MaterialTheme.colorScheme.primary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 20.sp
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        FirstRunDetail(
            icon = Icons.Outlined.PlayCircleOutline,
            title = if (chinese) "播放界面重塑" else "Redesigned player",
            description = if (chinese) "封面融入背景，播放控件与歌词各有清晰的空间。"
                else "Artwork blends into the backdrop, with clearer space for playback controls and lyrics."
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        FirstRunDetail(
            icon = Icons.Outlined.Album,
            title = if (chinese) "专辑界面重塑" else "Redesigned album pages",
            description = if (chinese) "封面铺满页首，背景与强调色呼应封面，曲目列表紧随其后。"
                else "Cover art fills the header and sets the page colors, with the track list just below."
        )
    }
}

@Composable
private fun AlbumTitleArtworkSample(modifier: Modifier = Modifier) {
    BoxWithConstraints(
        modifier = modifier.fillMaxWidth().aspectRatio(1.86f)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF341C21))
            .clearAndSetSemantics {}
    ) {
        Image(
            painter = painterResource(R.drawable.onboarding_album_art),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            Modifier.matchParentSize().background(
                Brush.verticalGradient(
                    0.25f to Color.Transparent,
                    1f to Color(0xEB210F17)
                )
            )
        )
        // The lettering is part of the sample cover composition and scales with the image.
        val letteringSize = with(LocalDensity.current) { (maxWidth * 0.155f).toSp() }
        Text(
            text = "Afterglow",
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 19.dp, bottom = 12.dp),
            color = Color(0xFFFFE8D2),
            fontFamily = FontFamily.Serif,
            fontStyle = FontStyle.Italic,
            fontSize = letteringSize,
            lineHeight = letteringSize * 1.10f,
            letterSpacing = (-1.5).sp,
            maxLines = 1
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ReleaseNotesPreview() {
    AMPlayerTheme { ReleaseNotesScreen("zh", onDismiss = {}) }
}
