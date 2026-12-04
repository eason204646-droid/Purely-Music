// Copyright (c) 2026 eason204646. Licensed under Mulan PSL v2.
package com.music.purelymusic

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.music.purelymusic.data.coversDiffer
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class AlbumCoverComparisonTest {
    @Test
    fun coverComparisonIgnoresResolutionAndCompressionButDetectsDifferentArtwork() = runBlocking {
        val cache = ApplicationProvider.getApplicationContext<Context>().cacheDir
        val embedded = File.createTempFile("cover-local-", ".png", cache)
        val online = File.createTempFile("cover-online-", ".jpg", cache)
        try {
            drawCover(embedded, 480, Color.RED, Bitmap.CompressFormat.PNG)
            drawCover(online, 160, Color.RED, Bitmap.CompressFormat.JPEG)
            assertFalse(coversDiffer(embedded.absolutePath, online.absolutePath))

            drawCover(online, 160, Color.BLUE, Bitmap.CompressFormat.JPEG)
            assertTrue(coversDiffer(embedded.absolutePath, online.absolutePath))
            assertFalse(coversDiffer(embedded.absolutePath, null))
        } finally {
            embedded.delete()
            online.delete()
        }
    }

    private fun drawCover(file: File, size: Int, accent: Int, format: Bitmap.CompressFormat) {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.DKGRAY)
        canvas.drawCircle(size * 0.5f, size * 0.5f, size * 0.3f, Paint().apply { color = accent })
        file.outputStream().use { bitmap.compress(format, 82, it) }
        bitmap.recycle()
    }
}
