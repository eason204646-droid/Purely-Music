//Copyright (c) [2026] [eason204646]
//[purelymusic] is licensed under Mulan PSL v2.
//You can use this software according to the terms and conditions of the Mulan
//PSL v2.
//You may obtain a copy of Mulan PSL v2 at:
//         http://license.coscl.org.cn/MulanPSL2
//THIS SOFTWARE IS PROVIDED ON AN "AS IS" BASIS, WITHOUT WARRANTIES OF ANY
//KIND, EITHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO
//NON-INFRINGEMENT, MERCHANTABILITY OR FIT FOR A PARTICULAR PURPOSE.
//See the Mulan PSL v2 for more details.
//
//Mulan Permissive Software License，Version 2
//
//Mulan Permissive Software License，Version 2 (Mulan PSL v2)
//
//January 2020 http://license.coscl.org.cn/MulanPSL2
package com.music.purelymusic.ui // 1. 确保包名一致

import androidx.annotation.OptIn
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.PauseCircleFilled
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.util.UnstableApi
import coil.compose.AsyncImage
import com.music.purelymusic.model.Song
import com.music.purelymusic.viewmodel.PlayerViewModel
import com.music.purelymusic.R
import com.music.purelymusic.ui.theme.*
import com.music.purelymusic.ui.utils.AppDimensions
import com.music.purelymusic.ui.utils.rememberWindowSizeClass
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

@OptIn(UnstableApi::class)
@Composable
fun HomeScreen(
    viewModel: PlayerViewModel,
    onNavigateToPlayer: () -> Unit,
    onPickFile: () -> Unit,
    onBatchPickFile: () -> Unit,
    onNavigateToCreatePlaylist: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    BackHandler(showMenu) { showMenu = false }
    val importHazeState = remember { HazeState() }
    val windowClass = rememberWindowSizeClass()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = if (windowClass.isExpanded) Alignment.TopCenter else Alignment.TopStart
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (windowClass.isExpanded) Modifier.widthIn(max = 720.dp) else Modifier)
                .hazeSource(importHazeState)
                .padding(horizontal = AppDimensions.paddingScreen())
        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = AppDimensions.paddingScreen(), bottom = AppDimensions.paddingCard()),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (viewModel.currentLanguage == "zh") "现在想听什么？" else "What are we playing?",
                    fontSize = AppDimensions.textXXXL().value.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (viewModel.currentLanguage == "zh") "你的私人聆听空间" else "Your private listening space",
                    fontSize = AppDimensions.textS().value.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Spacer(modifier = Modifier.size(AppDimensions.iconButtonSizeM()))
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = AppDimensions.miniPlayerHeight() + 96.dp)
        ) {
            if (viewModel.recentSongs.isNotEmpty()) {
                item {
                    Column(modifier = Modifier.padding(vertical = AppDimensions.spacingS())) {
                        Text(
                            text = if (viewModel.currentLanguage == "zh") "最近播放" else "Recently Played",
                            fontSize = AppDimensions.homeSectionTitleSize().value.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(bottom = AppDimensions.paddingCard())
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(AppDimensions.spacingM())
                        ) {
                            items(viewModel.recentSongs) { song ->
                                RecentSongItem(song = song, onClick = {
                                    viewModel.playSong(song)
                                    onNavigateToPlayer()
                                })
                            }
                        }
                    }
                }
            }

            if (viewModel.libraryList.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = Gray100,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (viewModel.currentLanguage == "zh") "还没有导入歌曲" else "No songs yet",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = AppDimensions.textM().value.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (viewModel.currentLanguage == "zh") "点击右上角 + 开始导入" else "Tap + to import music",
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                fontSize = AppDimensions.textS().value.sp
                            )
                        }
                    }
                }
            } else {
                item {
                    Text(
                        text = if (viewModel.currentLanguage == "zh") "所有歌曲" else "All Songs",
                        fontSize = AppDimensions.homeSectionTitleSize().value.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = AppDimensions.paddingScreen(), bottom = AppDimensions.paddingCard())
                    )
                }

                items(viewModel.libraryList) { song ->
                    SongItem(song = song, onClick = { viewModel.playSong(song) })
                }
            }
        }
        } // 🚩 v2.5: 关闭外层 Box

        if (showMenu) {
            Box(
                modifier = Modifier.matchParentSize().clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { showMenu = false }
                )
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (windowClass.isExpanded) Modifier.widthIn(max = 720.dp) else Modifier)
                .align(Alignment.TopCenter)
                .padding(horizontal = AppDimensions.paddingScreen())
                .padding(top = AppDimensions.paddingScreen()),
            contentAlignment = Alignment.TopEnd
        ) {
            CompositionLocalProvider(LocalLiquidGlassHazeState provides importHazeState) {
                Column(horizontalAlignment = Alignment.End) {
                    GlassImportMenuButton(
                        expanded = showMenu,
                        language = viewModel.currentLanguage,
                        onClick = { showMenu = !showMenu },
                        modifier = Modifier.size(AppDimensions.iconButtonSizeM()),
                        iconSize = AppDimensions.iconM()
                    )
                    GlassInlineMenu(
                        expanded = showMenu,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        GlassMenuItem(
                            label = if (viewModel.currentLanguage == "zh") "导入歌曲" else "Import Song",
                            icon = Icons.Default.MusicNote,
                            onClick = { showMenu = false; onPickFile() }
                        )
                        GlassMenuItem(
                            label = if (viewModel.currentLanguage == "zh") "批量导入" else "Batch Import",
                            icon = Icons.Default.LibraryMusic,
                            onClick = { showMenu = false; onBatchPickFile() }
                        )
                        GlassMenuItem(
                            label = if (viewModel.currentLanguage == "zh") "创建播放列表" else "Create Playlist",
                            icon = Icons.AutoMirrored.Filled.PlaylistAdd,
                            onClick = { showMenu = false; onNavigateToCreatePlaylist() }
                        )
                    }
                }
            }
        }


    }
}

@Composable
fun RecentSongItem(song: Song, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(AppDimensions.homeRecentCardWidth())
            .clickable { onClick() }
    ) {
        AsyncImage(
            model = song.coverUri ?: R.drawable.default_cover,
            contentDescription = null,
            modifier = Modifier
                .size(AppDimensions.homeRecentCardWidth())
                .clip(RoundedCornerShape(AppDimensions.cornerRadiusM())),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(AppDimensions.spacingS()))
        Text(
            text = song.title,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = AppDimensions.textM().value.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = song.artist,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = AppDimensions.textS().value.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SongItem(
    song: Song,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showDragHandle: Boolean = false,
    isDragging: Boolean = false
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = AppDimensions.spacingM()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onClick() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = song.coverUri ?: R.drawable.default_cover,
                    contentDescription = null,
                    modifier = Modifier
                        .size(AppDimensions.coverM())
                        .clip(RoundedCornerShape(AppDimensions.cornerRadiusS())),
                    contentScale = ContentScale.Crop
                )
                Column(
                    modifier = Modifier
                        .padding(start = AppDimensions.spacingM())
                        .weight(1f)
                ) {
                Text(
                    song.title,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = AppDimensions.textL().value.sp,
                    fontWeight = if (isDragging) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                    Spacer(modifier = Modifier.height(AppDimensions.spacingXS()))
                Text(
                    song.artist,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = AppDimensions.textM().value.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                }
            }
            // 拖拽手柄
            if (showDragHandle) {
                Box(
                    modifier = modifier
                        .size(40.dp)
                        .padding(end = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DragHandle,
                        contentDescription = "Drag to reorder",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (isDragging) 1f else 0.6f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
        HorizontalDivider(
            color = Gray50,
            thickness = 1.dp
        )
    }
}

@OptIn(UnstableApi::class)
@Composable
fun MiniPlayer(viewModel: PlayerViewModel, overDarkContent: Boolean = false, onClick: () -> Unit) {
    val currentSong = viewModel.currentSong ?: return
    val dark = overDarkContent || androidx.compose.foundation.isSystemInDarkTheme()
    val foreground = if (overDarkContent) Color(0xFFF5F8F8) else MaterialTheme.colorScheme.onSurface
    val secondary = if (overDarkContent) Color(0xFFBDC8CC) else MaterialTheme.colorScheme.onSurfaceVariant
    val shape = RoundedCornerShape(28.dp)
    GlassPressable(
        modifier = Modifier.fillMaxWidth().height(AppDimensions.miniPlayerHeight()).padding(horizontal = AppDimensions.miniPlayerPaddingH()),
        shape = shape,
        feedbackColor = foreground,
        onClick = onClick
    ) {
        LiquidGlass(
            modifier = Modifier.fillMaxSize(),
            shape = shape,
            dark = dark,
            opacity = 0.88f,
            highlightAlpha = 0.22f
        )
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = AppDimensions.miniPlayerPaddingH()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = currentSong.coverUri ?: R.drawable.default_cover,
                contentDescription = null,
                modifier = Modifier.size(AppDimensions.coverS()).clip(RoundedCornerShape(AppDimensions.cornerRadiusS())),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.weight(1f).padding(start = AppDimensions.paddingCard())) {
                Text(currentSong.title, color = foreground, fontWeight = FontWeight.Bold, fontSize = AppDimensions.textM().value.sp, maxLines = 1)
                Text(currentSong.artist, color = secondary, fontSize = AppDimensions.textS().value.sp, maxLines = 1)
            }
            GlassControl(
                modifier = Modifier.size(AppDimensions.iconButtonSizeM()),
                shape = CircleShape,
                dark = dark,
                onClick = { viewModel.togglePlayPause() }
            ) {
                Icon(
                    imageVector = if (viewModel.isActuallyPlaying) Icons.Default.PauseCircleFilled else Icons.Default.PlayCircleFilled,
                    contentDescription = if (viewModel.isActuallyPlaying) "Pause" else "Play",
                    tint = foreground,
                    modifier = Modifier.size(AppDimensions.iconXL())
                )
            }
        }
    }
}

@Composable
fun BatchImportProgressDialog(
    progress: Int,
    total: Int,
    currentSong: String?,
    currentLanguage: String
) {
    GlassAlertDialog(
        onDismissRequest = { /* 不允许手动关闭 */ },
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Text(
                text = if (currentLanguage == "zh") "批量导入中" else "Batch Importing",
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppDimensions.spacingM()),
                modifier = Modifier.fillMaxWidth()
            ) {
                CircularProgressIndicator(
                    progress = { if (total > 0) progress.toFloat() / total.toFloat() else 0f },
                    modifier = Modifier.size(64.dp),
                    strokeWidth = 6.dp,
                    color = RedPrimary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                
                Text(
                    text = "$progress / $total",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                if (currentSong != null) {
                    Text(
                        text = if (currentLanguage == "zh") "正在处理: $currentSong" else "Processing: $currentSong",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        confirmButton = { },
        dismissButton = { }
    )
}

// BatchImportPausedDialog 定义在 LibraryScreen.kt 中，同包名可共享
