// Copyright (c) 2026 eason204646. Licensed under Mulan PSL v2.
package com.music.purelymusic.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.math.abs
import kotlin.math.max

internal data class AudioFileMetadata(
    val title: String? = null,
    val artist: String? = null,
    val albumName: String? = null,
    val albumArtist: String? = null,
    val coverPath: String? = null
)

internal suspend fun readAudioFileMetadata(
    context: Context,
    uri: Uri,
    fileStore: AppFileStore
): AudioFileMetadata = withContext(Dispatchers.IO) {
    val retriever = MediaMetadataRetriever()
    try {
        if (uri.scheme == "file") {
            retriever.setDataSource(requireNotNull(uri.path))
        } else {
            retriever.setDataSource(context, uri)
        }
        fun tag(key: Int) = retriever.extractMetadata(key)?.trim()?.takeIf(String::isNotEmpty)

        val title = tag(MediaMetadataRetriever.METADATA_KEY_TITLE)
        val albumArtist = tag(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST)
        val artist = tag(MediaMetadataRetriever.METADATA_KEY_ARTIST) ?: albumArtist
            ?: tag(MediaMetadataRetriever.METADATA_KEY_AUTHOR)
            ?: tag(MediaMetadataRetriever.METADATA_KEY_COMPOSER)
        val album = tag(MediaMetadataRetriever.METADATA_KEY_ALBUM)
        val embedded = runCatching { retriever.embeddedPicture }.getOrNull()
        val cover = embedded?.takeIf { it.size <= 15 * 1024 * 1024 }?.let { bytes ->
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            if (bounds.outWidth > 0 && bounds.outHeight > 0) {
                fileStore.saveStream(bytes.inputStream(), "cov_${UUID.randomUUID()}.img")
            } else {
                null
            }
        }
        AudioFileMetadata(title, artist, album, albumArtist, cover)
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        Log.w("AudioFileMetadata", "Could not read audio tags", error)
        AudioFileMetadata()
    } finally {
        runCatching { retriever.release() }
    }
}

internal fun isReadableCover(path: String): Boolean {
    val bounds = coverBounds(path)
    return bounds.outWidth > 0 && bounds.outHeight > 0
}

internal suspend fun coversDiffer(local: String?, online: String?): Boolean = withContext(Dispatchers.IO) {
    if (local == null || online == null || local == online) return@withContext false
    val localBounds = coverBounds(local)
    val onlineBounds = coverBounds(online)
    if (localBounds.outHeight <= 0 || onlineBounds.outHeight <= 0) return@withContext true
    val localAspect = localBounds.outWidth.toFloat() / localBounds.outHeight
    val onlineAspect = onlineBounds.outWidth.toFloat() / onlineBounds.outHeight
    if (abs(localAspect - onlineAspect) > max(localAspect, onlineAspect) * 0.03f) return@withContext true

    val localPixels = coverThumbnail(local, localBounds) ?: return@withContext true
    val onlinePixels = coverThumbnail(online, onlineBounds) ?: return@withContext true
    // Compare the image itself so changes in JPEG quality or resolution don't prompt a choice.
    localPixels.indices.count { index ->
        val a = localPixels[index]
        val b = onlinePixels[index]
        abs(Color.alpha(a) - Color.alpha(b)) + abs(Color.red(a) - Color.red(b)) +
            abs(Color.green(a) - Color.green(b)) +
            abs(Color.blue(a) - Color.blue(b)) > 45
    } > localPixels.size / 25
}

private fun coverBounds(path: String) = BitmapFactory.Options().apply {
    inJustDecodeBounds = true
    BitmapFactory.decodeFile(path, this)
}

private fun coverThumbnail(path: String, bounds: BitmapFactory.Options): IntArray? {
    val options = BitmapFactory.Options().apply {
        val ratio = max(bounds.outWidth, bounds.outHeight) / 96
        inSampleSize = Integer.highestOneBit(ratio).coerceAtLeast(1)
    }
    val bitmap = BitmapFactory.decodeFile(path, options) ?: return null
    val size = 24
    val scaled = Bitmap.createScaledBitmap(bitmap, size, size, true)
    return IntArray(size * size).also {
        scaled.getPixels(it, 0, size, 0, 0, size, size)
        if (scaled != bitmap) scaled.recycle()
        bitmap.recycle()
    }
}
