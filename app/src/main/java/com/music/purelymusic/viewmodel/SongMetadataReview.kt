// Copyright (c) 2026 eason204646. Licensed under Mulan PSL v2.
package com.music.purelymusic.viewmodel

import android.net.Uri
import com.music.purelymusic.data.AudioFileMetadata
import com.music.purelymusic.data.MetadataFetchResult
import com.music.purelymusic.model.Song
import java.util.UUID

internal data class SongMetadataReview(
    val audioUri: Uri?,
    val tags: AudioFileMetadata,
    val existingSong: Song? = null,
    val batchFileName: String? = null,
    val online: MetadataFetchResult = MetadataFetchResult(),
    val searched: Boolean = false,
    val coverConflict: Boolean = false,
    val id: String = UUID.randomUUID().toString()
) {
    val title get() = existingSong?.title ?: tags.title.orEmpty()
    val artist get() = existingSong?.artist ?: tags.artist.orEmpty()
    val albumName get() = existingSong?.album?.takeIf(String::isNotBlank) ?: online.albumName ?: tags.albumName
    val defaultCover get() = if (coverConflict) null else online.coverPath ?: existingSong?.coverUri ?: tags.coverPath
    val temporaryPaths get() = listOf(tags.coverPath, online.coverPath, online.lyricPath)

    fun albumArtist(name: String, trackArtist: String): String = when {
        tags.albumName.equals(name, ignoreCase = true) && tags.albumArtist != null -> tags.albumArtist
        online.albumName.equals(name, ignoreCase = true) && online.albumArtist != null -> online.albumArtist
        else -> trackArtist
    }
}

internal data class SongMetadataSelection(
    val title: String,
    val artist: String,
    val albumName: String?,
    val albumId: String? = null,
    val coverPath: String? = null,
    val customCover: Uri? = null,
    val customLyrics: Uri? = null
)
