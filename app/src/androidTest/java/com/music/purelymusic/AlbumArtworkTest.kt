// Copyright (c) 2026 eason204646. Licensed under Mulan PSL v2.
package com.music.purelymusic

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Point
import android.graphics.Rect
import android.graphics.Shader
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.music.purelymusic.ui.utils.extractAlbumTitle
import com.music.purelymusic.ui.utils.fillAlbumTitleOnCover
import com.music.purelymusic.ui.utils.prepareImportedAlbumTitle
import com.music.purelymusic.ui.utils.refineTitleMatte
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.abs

@RunWith(AndroidJUnit4::class)
class AlbumArtworkTest {
    @Test
    fun extractionKeepsLetterColorAndHolesWithoutChangingTheOriginalCover() = runBlocking {
        val cover = Bitmap.createBitmap(240, 160, Bitmap.Config.ARGB_8888)
        val background = Color.rgb(24, 35, 39)
        val lettering = Color.rgb(13, 218, 195)
        val canvas = Canvas(cover)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = lettering }
        canvas.drawColor(background)
        canvas.drawRect(35f, 55f, 168f, 109f, paint)
        paint.color = background
        canvas.drawRect(55f, 71f, 149f, 93f, paint)
        paint.color = lettering
        canvas.drawCircle(186f, 83f, 8.5f, paint)
        cover.setPixel(24, 48, lettering) // Isolated noise inside the selection.

        val extraction = checkNotNull(extractAlbumTitle(cover, Rect(15, 42, 211, 122), 0.5f, null))
        val result = extraction.artwork
        assertEquals(162, result.width)
        assertEquals(56, result.height)
        assertEquals(0, Color.alpha(result.getPixel(60, 25)))
        assertEquals(lettering, result.getPixel(6, 6))
        assertTrue((0 until result.width).any { x ->
            (0 until result.height).any { y -> Color.alpha(result.getPixel(x, y)) in 1..254 }
        })

        val cleaned = fillAlbumTitleOnCover(cover, extraction)
        assertEquals(background, cleaned.getPixel(38, 60))
        assertEquals(background, cleaned.getPixel(5, 5))
        assertEquals(lettering, cover.getPixel(38, 60))
    }

    @Test
    fun lowContrastLetteringIsFoundWithOrWithoutSampling() = runBlocking {
        val cover = Bitmap.createBitmap(120, 80, Bitmap.Config.ARGB_8888)
        val paint = Paint().apply { color = Color.rgb(90, 126, 131) }
        val canvas = Canvas(cover)
        canvas.drawColor(Color.rgb(83, 108, 117))
        canvas.drawRect(30f, 32f, 100f, 50f, paint)
        val selection = Rect(20, 25, 110, 56)

        for (sample in listOf(null, Point(52, 40))) {
            val extracted = checkNotNull(extractAlbumTitle(cover, selection, 0.5f, sample))
            assertEquals(paint.color, extracted.artwork.getPixel(6, 6))
            assertEquals(Color.TRANSPARENT, extracted.artwork.getPixel(0, 0))
        }
    }

    @Test
    fun blackInkSurvivesAcrossLightAndDarkBackgroundsWithoutKeepingPhotoDetails() = runBlocking {
        val cover = Bitmap.createBitmap(360, 180, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(cover)
        val paint = Paint()
        canvas.drawColor(Color.rgb(232, 229, 226))
        for (x in 130 until 245 step 4) {
            val tone = x % 28
            paint.color = Color.rgb(24 + tone * 4, 3 + tone, 9 + tone * 2)
            canvas.drawRect(x.toFloat(), 0f, (x + 4).toFloat(), 180f, paint)
        }
        paint.color = Color.rgb(225, 148, 121)
        canvas.drawRect(245f, 0f, 360f, 180f, paint)
        paint.color = Color.rgb(113, 42, 35)
        canvas.drawRect(258f, 64f, 282f, 70f, paint)
        paint.color = Color.BLACK
        for (x in listOf(47f, 172f, 273f)) {
            canvas.drawRect(x, 77f, x + 44f, 84f, paint)
            canvas.drawRect(x, 84f, x + 7f, 115f, paint)
        }
        paint.alpha = 128
        canvas.drawRect(47f, 76f, 91f, 77f, paint)
        val region = Rect(28, 56, 330, 129)

        for (sample in listOf(null, Point(175, 96))) {
            val extraction = checkNotNull(extractAlbumTitle(cover, region, 0.5f, sample))
            fun pixel(x: Int, y: Int) = extraction.matte[(y - region.top) * region.width() + x - region.left]

            assertEquals(Color.BLACK, pixel(175, 96))
            assertEquals(Color.BLACK, pixel(280, 80))
            assertEquals(Color.TRANSPARENT, pixel(178, 66))
            assertEquals(Color.TRANSPARENT, pixel(270, 67))
            val edge = pixel(65, 76)
            assertTrue(Color.alpha(edge) in 110..145)
            assertEquals(0, Color.red(edge))
        }
    }

    @Test
    fun aGradientTitleKeepsItsSecondaryInkColor() = runBlocking {
        val cover = Bitmap.createBitmap(300, 150, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(cover)
        val paint = Paint().apply {
            shader = LinearGradient(
                37f, 0f, 197f, 0f, Color.rgb(18, 222, 180), Color.rgb(18, 180, 230), Shader.TileMode.CLAMP
            )
        }
        canvas.drawColor(Color.rgb(16, 25, 30))
        canvas.drawRect(37f, 60f, 197f, 91f, paint)
        paint.alpha = 128
        canvas.drawRect(37f, 59f, 197f, 60f, paint)
        paint.shader = null
        paint.color = Color.rgb(246, 145, 34)
        canvas.drawRect(213f, 60f, 252f, 91f, paint)
        val region = Rect(20, 47, 275, 104)
        val extraction = checkNotNull(extractAlbumTitle(cover, region, 0.5f, null))
        fun pixel(x: Int, y: Int) = extraction.matte[(y - region.top) * region.width() + x - region.left]

        assertEquals(cover.getPixel(42, 75), pixel(42, 75))
        assertEquals(cover.getPixel(192, 75), pixel(192, 75))
        assertEquals(paint.color, pixel(230, 75))
        assertEquals(Color.TRANSPARENT, pixel(205, 75))
        assertTrue(Color.alpha(pixel(75, 59)) in 110..145)
        assertEquals(Color.green(cover.getPixel(75, 60)), Color.green(pixel(75, 59)))
    }

    @Test
    fun aFlatBackdropStaysTransparentWhenTheSelectionClipsAnAdjacentPhoto() = runBlocking {
        val cover = Bitmap.createBitmap(320, 160, Bitmap.Config.ARGB_8888)
        val backdrop = Color.rgb(232, 230, 226)
        val canvas = Canvas(cover)
        val paint = Paint()
        canvas.drawColor(backdrop)
        paint.shader = LinearGradient(
            55f, 0f, 249f, 0f, Color.rgb(75, 89, 137), Color.rgb(96, 150, 169), Shader.TileMode.CLAMP
        )
        canvas.drawRect(55f, 57f, 152f, 84f, paint)
        canvas.drawRect(167f, 57f, 249f, 84f, paint)
        paint.shader = null
        paint.color = backdrop
        canvas.drawRect(79f, 64f, 131f, 77f, paint)
        paint.shader = LinearGradient(
            55f, 0f, 320f, 0f, Color.rgb(18, 28, 39), Color.rgb(181, 114, 95), Shader.TileMode.CLAMP
        )
        canvas.drawRect(55f, 104f, 320f, 160f, paint)
        val selection = Rect(35, 44, 275, 110)

        val extracted = checkNotNull(extractAlbumTitle(cover, selection, 0.5f, null))
        fun pixel(x: Int, y: Int) = extracted.matte[(y - selection.top) * selection.width() + x - selection.left]

        assertEquals(cover.getPixel(61, 70), pixel(61, 70))
        assertEquals(cover.getPixel(240, 70), pixel(240, 70))
        assertEquals(Color.TRANSPARENT, pixel(100, 70))
        assertTrue((95 until selection.bottom).all { y ->
            (selection.left until selection.right).all { x -> pixel(x, y) == Color.TRANSPARENT }
        })
    }

    @Test
    fun aSolidUnderlineCanExtendPastTheSelectionWithoutBeingErased() = runBlocking {
        val cover = Bitmap.createBitmap(240, 160, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(cover)
        val paint = Paint().apply { color = Color.rgb(34, 59, 120) }
        canvas.drawColor(Color.rgb(230, 229, 225))
        canvas.drawRect(70f, 58f, 169f, 76f, paint)
        canvas.drawRect(39f, 92f, 211f, 100f, paint)
        val selection = Rect(29, 42, 221, 98)

        val extracted = checkNotNull(extractAlbumTitle(cover, selection, 0.5f, null))
        fun pixel(x: Int, y: Int) = extracted.matte[(y - selection.top) * selection.width() + x - selection.left]

        assertEquals(paint.color, pixel(120, 67))
        assertEquals(paint.color, pixel(120, 96))
        assertEquals(Color.TRANSPARENT, pixel(120, 86))
    }

    @Test
    fun changingBackgroundsAndInkMatchTheKnownTransparency() = runBlocking {
        val width = 300
        val height = 170
        val selection = Rect(21, 33, 279, 133)
        val reference = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            strokeWidth = 9f
            style = Paint.Style.STROKE
        }
        Canvas(reference).apply {
            drawCircle(85f, 81f, 27f, paint)
            drawLine(127f, 58f, 156f, 105f, paint)
            drawLine(156f, 105f, 182f, 57f, paint)
            drawRect(210f, 60f, 244f, 105f, paint)
        }
        val coverage = IntArray(width * height)
        reference.getPixels(coverage, 0, width, 0, 0, width, height)

        for (style in listOf("subtle ink", "light ink", "mixed ink")) {
            val colors = IntArray(coverage.size) { index ->
                val x = index % width
                val y = index / width
                val noise = (x * 13 + y * 17) % 3 - 1
                val red = 83 + x / 4 + y / 7 + noise
                val green = 102 + x / 6 + y / 5 + noise
                val blue = 128 + x / 8 + y / 9 + noise
                val background = Color.rgb(red, green, blue)
                val ink = when (style) {
                    "subtle ink" -> Color.rgb(red + 21, green + 13, blue + 19)
                    "light ink" -> Color.rgb(211, 217, 207)
                    else -> if (x < width / 2) Color.rgb(51, 32, 86) else Color.rgb(225, 238, 202)
                }
                val alpha = Color.alpha(coverage[index])
                fun mix(base: Int, front: Int): Int = (base * (255 - alpha) + front * alpha + 127) / 255
                Color.rgb(
                    mix(Color.red(background), Color.red(ink)),
                    mix(Color.green(background), Color.green(ink)),
                    mix(Color.blue(background), Color.blue(ink))
                )
            }
            val cover = Bitmap.createBitmap(colors, width, height, Bitmap.Config.ARGB_8888)
            val title = checkNotNull(extractAlbumTitle(cover, selection, 0.5f, null)) { style }
            var expectedOpacity = 0
            var opacityError = 0
            for (y in selection.top until selection.bottom) {
                for (x in selection.left until selection.right) {
                    val expected = Color.alpha(coverage[y * width + x])
                    val actual = Color.alpha(title.matte[(y - selection.top) * selection.width() + x - selection.left])
                    expectedOpacity += expected
                    opacityError += abs(actual - expected)
                }
            }
            val relativeError = opacityError.toFloat() / expectedOpacity
            assertTrue("$style relative opacity error: $relativeError", relativeError < 0.12f)
        }
    }

    @Test
    fun aTightSelectionDoesNotTrainOnTheLetterStrokeJustOutsideIt() = runBlocking {
        val cover = Bitmap.createBitmap(280, 145, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(cover)
        val paint = Paint().apply { color = Color.rgb(17, 230, 220) }
        canvas.drawColor(Color.rgb(10, 25, 30))
        canvas.drawRect(165f, 51f, 234f, 88f, paint)
        val selection = Rect(22, 38, 249, 83)

        val extracted = checkNotNull(extractAlbumTitle(cover, selection, 0.5f, null)).artwork
        assertTrue((0 until extracted.width).count { x -> extracted.getPixel(x, 9) == paint.color } >= 65)
    }

    @Test
    fun shadedStrokeContinuesAcrossAmbiguousPixelsWithoutFillingItsHole() = runBlocking {
        val width = 100
        val height = 54
        val colors = IntArray(width * height) { Color.rgb(14, 26, 30) }
        val matte = FloatArray(colors.size)
        for (y in 10 until 44) {
            for (x in 11 until 89) {
                if (x in 33..66 && y in 22..31) continue
                val index = y * width + x
                val shadow = x in 46..51
                colors[index] = if (shadow) Color.rgb(15, 99, 117) else Color.rgb(19, 124, 142)
                matte[index] = if (shadow) 0.36f else 1f
            }
        }

        refineTitleMatte(colors, matte, width, height)

        assertTrue(matte[16 * width + 48] > 0.65f)
        assertTrue(matte[27 * width + 48] < 0.05f)
        assertTrue(matte[9 * width + 48] < 0.05f)
    }

    @Test
    fun aDistinctInkRejectsDetachedHighlightsOfUnrelatedColors() = runBlocking {
        val cover = Bitmap.createBitmap(260, 140, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(cover)
        val paint = Paint().apply { color = Color.rgb(12, 212, 224) }
        canvas.drawColor(Color.rgb(13, 26, 31))
        canvas.drawRect(48f, 57f, 174f, 94f, paint)
        paint.color = Color.WHITE
        canvas.drawRect(29f, 53f, 34f, 85f, paint)
        paint.color = Color.rgb(110, 189, 48)
        canvas.drawRect(186f, 49f, 209f, 55f, paint)
        val region = Rect(19, 41, 232, 103)
        val extracted = checkNotNull(extractAlbumTitle(cover, region, 0.5f, null))
        fun alpha(x: Int, y: Int) = Color.alpha(extracted.matte[(y - region.top) * region.width() + x - region.left])

        assertEquals(255, alpha(70, 76))
        assertEquals(0, alpha(31, 70))
        assertEquals(0, alpha(196, 52))
    }

    @Test
    fun colorFromTheOppositeEdgeDoesNotEraseAStrokeNearTheLowerEdge() = runBlocking {
        val cover = Bitmap.createBitmap(280, 180, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(cover)
        val paint = Paint().apply { color = Color.rgb(22, 203, 213) }
        canvas.drawColor(Color.rgb(12, 24, 28))
        canvas.drawRect(0f, 0f, 280f, 60f, paint)
        canvas.drawRect(70f, 118f, 200f, 139f, paint)
        val region = Rect(20, 58, 260, 145)

        val extracted = checkNotNull(extractAlbumTitle(cover, region, 0.5f, null))
        fun alpha(x: Int, y: Int) = Color.alpha(extracted.matte[(y - region.top) * region.width() + x - region.left])
        assertTrue(alpha(100, 132) > 210)
        assertEquals(0, alpha(100, 58))
        assertEquals(0, alpha(56, 132))
    }

    @Test
    fun importingTrimsTransparentPaddingAndRejectsOpaqueOrEmptyImages() = runBlocking {
        val bitmap = Bitmap.createBitmap(140, 100, Bitmap.Config.ARGB_8888)
        assertNull(prepareImportedAlbumTitle(bitmap))
        val canvas = Canvas(bitmap)
        val paint = Paint().apply { color = Color.RED }
        canvas.drawRect(20f, 40f, 110f, 58f, paint)
        val trimmed = checkNotNull(prepareImportedAlbumTitle(bitmap))
        assertEquals(92, trimmed.width)
        assertEquals(20, trimmed.height)
        assertEquals(Color.RED, trimmed.getPixel(1, 1))
        assertEquals(0, Color.alpha(trimmed.getPixel(0, 0)))

        canvas.drawColor(Color.BLACK)
        assertNull(prepareImportedAlbumTitle(bitmap))
    }
}
