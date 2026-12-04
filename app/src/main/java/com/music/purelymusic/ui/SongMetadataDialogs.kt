// Copyright (c) 2026 eason204646. Licensed under Mulan PSL v2.
package com.music.purelymusic.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.media3.common.util.UnstableApi
import coil.compose.AsyncImage
import com.music.purelymusic.viewmodel.PlayerViewModel
import com.music.purelymusic.viewmodel.SongMetadataReview
import com.music.purelymusic.viewmodel.SongMetadataSelection

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
internal fun SongMetadataDialogs(viewModel: PlayerViewModel) {
    val chinese = viewModel.currentLanguage == "zh"
    val review = viewModel.songMetadataReview
    when {
        review != null -> key(review.id) { SongMetadataDialog(viewModel, review, chinese) }
        viewModel.isBatchImporting -> BatchImportProgressDialog(
            progress = viewModel.batchImportProgress,
            total = viewModel.batchImportTotal,
            currentSong = viewModel.batchImportCurrentSong,
            currentLanguage = viewModel.currentLanguage
        )
        viewModel.songMetadataBusy -> GlassAlertDialog(
            onDismissRequest = {},
            title = { Text(if (chinese) "正在读取歌曲信息" else "Reading song info") },
            text = { LinearProgressIndicator(Modifier.fillMaxWidth()) },
            confirmButton = {}
        )
        viewModel.batchImportSummary != null -> GlassAlertDialog(
            onDismissRequest = viewModel::clearBatchImportSummary,
            title = { Text(if (chinese) "批量导入完成" else "Batch import complete") },
            text = { Text(viewModel.batchImportSummary.orEmpty()) },
            confirmButton = {
                TextButton(onClick = viewModel::clearBatchImportSummary) { Text(if (chinese) "确定" else "OK") }
            }
        )
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
private fun SongMetadataDialog(viewModel: PlayerViewModel, review: SongMetadataReview, chinese: Boolean) {
    val busy = viewModel.songMetadataBusy
    val existing = review.existingSong != null
    val batch = review.batchFileName != null
    var title by rememberSaveable { mutableStateOf(review.title) }
    var artist by rememberSaveable { mutableStateOf(review.artist) }
    var albumInput by rememberSaveable { mutableStateOf<String?>(null) }
    var albumId by rememberSaveable { mutableStateOf<String?>(null) }
    val albumName = albumInput ?: review.albumName.orEmpty()
    val existingAlbum = viewModel.albums.firstOrNull { it.id == albumId }
    val albumMatches = remember(viewModel.albums, albumInput, artist) {
        val query = albumInput?.trim().orEmpty()
        viewModel.albums.filter { query.isEmpty() || it.name.contains(query, ignoreCase = true) }
            .sortedByDescending { it.artist.equals(artist.trim(), ignoreCase = true) }
            .take(10)
    }
    var showAlbums by remember { mutableStateOf(false) }
    var selectedCover by rememberSaveable(review.online.coverPath) { mutableStateOf(review.defaultCover) }
    var customCover by rememberSaveable { mutableStateOf<Uri?>(null) }
    var customLyrics by rememberSaveable { mutableStateOf<Uri?>(null) }
    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
        if (it != null) customCover = it
    }
    val lyricPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
        if (it != null) customLyrics = it
    }
    val covers = listOfNotNull(
        review.existingSong?.coverUri?.let { (if (chinese) "当前封面" else "Current cover") to it },
        review.tags.coverPath?.takeIf { review.online.coverPath == null || review.coverConflict }
            ?.let { (if (chinese) "内嵌封面" else "Embedded cover") to it },
        review.online.coverPath?.let { (if (chinese) "在线封面" else "Online cover") to it }
    ).distinctBy { it.second }
    val canSave = title.isNotBlank() && (!existing || albumName.isNotBlank()) &&
        (!review.coverConflict || selectedCover != null || customCover != null)

    GlassAlertDialog(
        onDismissRequest = { if (!batch) viewModel.dismissSongMetadata() },
        title = { Text(if (existing) {
            if (chinese) "补全专辑信息" else "Complete album info"
        } else if (chinese) "导入歌曲" else "Import song") },
        text = {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (review.coverConflict) {
                    Text(if (chinese) "内嵌封面和在线封面不同。请选择要使用的封面。" else
                        "The embedded and online covers differ. Choose a cover to use.")
                }
                if (existing) {
                    Text(listOf(title, artist).filter(String::isNotBlank).joinToString(" · "))
                } else {
                    review.batchFileName?.let {
                        Text(it, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
                    }
                    GlassDialogTextField(title, { title = it }, { Text(if (chinese) "歌名" else "Title") }, enabled = !busy)
                    GlassDialogTextField(artist, { artist = it }, { Text(if (chinese) "歌手" else "Artist") }, enabled = !busy)
                }
                GlassDialogTextField(
                    value = albumName,
                    onValueChange = { albumInput = it; albumId = null },
                    label = { Text(if (chinese) "专辑名" else "Album name") },
                    enabled = !busy
                )
                existingAlbum?.let {
                    Text(
                        if (chinese) "已选资料库专辑 · ${it.artist}" else "Library album · ${it.artist}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (viewModel.albums.isNotEmpty()) {
                    Box {
                        TextButton(onClick = { showAlbums = true }, enabled = !busy) {
                            Text(if (chinese) "选择已有专辑" else "Choose library album")
                        }
                        DropdownMenu(expanded = showAlbums, onDismissRequest = { showAlbums = false }) {
                            if (albumMatches.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text(if (chinese) "无匹配专辑" else "No matching albums") },
                                    enabled = false,
                                    onClick = {}
                                )
                            }
                            albumMatches.forEach { album ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(album.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            if (album.artist.isNotBlank()) {
                                                Text(album.artist, style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    },
                                    onClick = {
                                        albumInput = album.name
                                        albumId = album.id
                                        showAlbums = false
                                    }
                                )
                            }
                        }
                    }
                }
                if (!viewModel.offlineMode) {
                    OutlinedButton(
                        onClick = { viewModel.searchSongMetadata(title, artist) },
                        enabled = !busy && title.isNotBlank()
                    ) {
                        Text(if (chinese) "查找在线封面" else "Look up online cover")
                    }
                }
                if (!busy && !viewModel.offlineMode && review.searched && review.online.coverPath == null) {
                    Text(
                        if (chinese) "未找到可用的在线封面。" else "No online cover was found.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (covers.isNotEmpty()) {
                    Row(
                        Modifier.fillMaxWidth().selectableGroup(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        covers.forEach { (label, path) ->
                            val selected = selectedCover == path && customCover == null
                            Surface(
                                modifier = Modifier.weight(1f).selectable(
                                    selected = selected,
                                    enabled = !busy,
                                    role = Role.RadioButton,
                                    onClick = { selectedCover = path; customCover = null }
                                ),
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) MaterialTheme.colorScheme.secondaryContainer else
                                    MaterialTheme.colorScheme.surfaceContainer
                            ) {
                                Column(Modifier.padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    AsyncImage(
                                        model = path,
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxWidth().height(96.dp).clip(RoundedCornerShape(7.dp)),
                                        contentScale = ContentScale.Fit
                                    )
                                    Text(label, style = MaterialTheme.typography.labelSmall)
                                    RadioButton(selected = selected, onClick = null, enabled = !busy, modifier = Modifier.size(24.dp))
                                }
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { coverPicker.launch("image/*") }, enabled = !busy) {
                        Text(if (chinese) "选择图片" else "Choose image")
                    }
                    customCover?.let {
                        AsyncImage(
                            model = it,
                            contentDescription = if (chinese) "自选封面" else "Custom cover",
                            modifier = Modifier.size(42.dp).clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
                if (!existing) {
                    TextButton(onClick = { lyricPicker.launch("*/*") }, enabled = !busy) {
                        Text(when {
                            customLyrics != null && chinese -> "已选择歌词"
                            customLyrics != null -> "Lyrics selected"
                            chinese -> "选择歌词（LRC）"
                            else -> "Choose lyrics (LRC)"
                        })
                    }
                    if (!viewModel.offlineMode) {
                        val linkColor = MaterialTheme.colorScheme.primary
                        Text(
                            buildAnnotatedString {
                                withLink(LinkAnnotation.Url("https://xiaojiangclub.com/", TextLinkStyles(style = SpanStyle(color = linkColor)))) {
                                    append(if (chinese) "寻找 LRC 歌词" else "Find LRC lyrics")
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                }
                if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (viewModel.songMetadataSaveFailed) {
                    Text(
                        if (chinese) "保存失败，请重试。" else "Could not save. Try again.",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = canSave && !busy,
                onClick = {
                    viewModel.saveSongMetadata(
                        SongMetadataSelection(
                            title = title,
                            artist = artist,
                            albumName = albumInput ?: review.albumName,
                            albumId = albumId,
                            coverPath = selectedCover,
                            customCover = customCover,
                            customLyrics = customLyrics
                        )
                    )
                }
            ) { Text(if (chinese) "保存" else "Save") }
        },
        dismissButton = {
            TextButton(onClick = { viewModel.dismissSongMetadata() }, enabled = !busy) {
                Text(if (batch) {
                    if (chinese) "跳过" else "Skip"
                } else if (chinese) "取消" else "Cancel")
            }
            if (batch) {
                TextButton(onClick = { viewModel.dismissSongMetadata(cancelBatch = true) }, enabled = !busy) {
                    Text(if (chinese) "取消全部" else "Cancel all")
                }
            }
        }
    )
}
