// Copyright (c) 2026 eason204646. Licensed under Mulan PSL v2.
package com.music.purelymusic.ui.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Point
import android.graphics.Rect
import android.util.Log
import androidx.core.graphics.drawable.toBitmap
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import coil.size.Precision
import coil.size.Scale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

private const val BACKGROUND_CUTOFF = 16f

internal suspend fun loadAlbumBitmap(context: Context, source: Any, size: Int = 1280): Bitmap? {
    return try {
        val request = ImageRequest.Builder(context)
            .data(source)
            .size(size, size)
            .precision(Precision.EXACT)
            .scale(Scale.FIT)
            .allowHardware(false)
            .build()
        val result = context.imageLoader.execute(request) as? SuccessResult
        withContext(Dispatchers.Default) { result?.drawable?.toBitmap() }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        Log.w("AlbumArtwork", "Could not decode album artwork", error)
        null
    }
}

internal suspend fun prepareImportedAlbumTitle(bitmap: Bitmap): Bitmap? = withContext(Dispatchers.Default) {
    val pixels = bitmap.readPixels()
    if (pixels.none { Color.alpha(it) <= 12 }) return@withContext null
    trimmedArtwork(pixels, bitmap.width, bitmap.height)
}

internal class ExtractedAlbumTitle(
    val artwork: Bitmap,
    internal val region: Rect,
    internal val matte: IntArray
)

/**
 * Estimates a soft matte from the ink and the colors around the selection.
 */
internal suspend fun extractAlbumTitle(
    cover: Bitmap,
    region: Rect,
    strength: Float,
    foreground: Point?
): ExtractedAlbumTitle? = withContext(Dispatchers.Default) {
    require(Rect(0, 0, cover.width, cover.height).contains(region))
    val width = region.width()
    val height = region.height()
    if (width < 6 || height < 6) return@withContext null
    val pixels = cover.readPixels(region)
    val bands = localBackgroundModels(cover, region)
    val backgroundSamples = bands.map { it.samples }
    val sample = foreground?.takeIf { region.contains(it.x, it.y) }
    val sampledColor = sample?.let {
        cover.getPixel(it.x, it.y)
    }
    val backdrop = findTitleBackdrop(cover, region, pixels, backgroundSamples, sample)
    val knownBackground = backdrop?.mask
    val bandPositions = FloatArray(width) { x -> x.toFloat() / (width - 1) * bands.lastIndex }
    val flatInk = findFlatTitleInk(pixels, width, height, backgroundSamples, knownBackground, sampledColor) { x, y, color ->
        backgroundContrast(color, bands[bandPositions[x].roundToInt()], backdrop, x, y)
    }
    if (flatInk != null) {
        val edgeRadius = (1 + max(cover.width, cover.height) / 550).coerceAtMost(3)
        val flatMatte = extractFlatTitleInk(pixels, width, height, flatInk, strength, edgeRadius, knownBackground)
        finishTitleExtraction(flatMatte, region, removeWeak = true)?.let { return@withContext it }
    }

    val matteColors = IntArray(pixels.size)
    val matte = FloatArray(pixels.size)
    val strengthAdjustment = (strength - 0.5f) * 56f
    val dominantInk = if (sampledColor != null) chromaOf(sampledColor) else {
        findDominantInk(pixels, width, height, bands, bandPositions, backdrop)
    }

    for (y in 0 until height) {
        ensureActive()
        val row = y.toFloat() / (height - 1)
        val rowWeight = 0.50f * smoothUnit((abs(row - 0.5f) - 0.04f) / 0.46f)
        for (x in 0 until width) {
            val index = y * width + x
            if (knownBackground?.get(index) == true) continue
            val color = pixels[index]
            val localBackdrop = backdrop?.takeIf { it.spans(x, y) }
            val background: Int
            val distance: Float
            val baseCutoff: Float
            if (localBackdrop != null) {
                background = localBackdrop.colorAt(x, y)
                distance = sqrt(colorDistanceSquared(color, background))
                baseCutoff = localBackdrop.cutoff
            } else {
                val position = bandPositions[x]
                val firstIndex = position.toInt()
                val secondIndex = min(firstIndex + 1, bands.lastIndex)
                val fraction = position - firstIndex
                val first = bands[firstIndex]
                val second = bands[secondIndex]
                val firstBackground = nearestColor(first.palette, color)
                val secondBackground = if (firstIndex == secondIndex) firstBackground else nearestColor(second.palette, color)
                val firstDistance = distanceFromBackground(first, color, firstBackground, row, rowWeight)
                val secondDistance = if (firstIndex == secondIndex) firstDistance else {
                    distanceFromBackground(second, color, secondBackground, row, rowWeight)
                }
                background = if (fraction < 0.5f) firstBackground else secondBackground
                distance = firstDistance + (secondDistance - firstDistance) * fraction
                baseCutoff = first.cutoff + (second.cutoff - first.cutoff) * fraction
            }
            val transition = localBackdrop?.transition ?: 22f
            val adjustment = if (localBackdrop?.plane != null) (strength - 0.5f) * transition * 1.8f else strengthAdjustment
            val cutoff = (baseCutoff + adjustment).coerceAtLeast(3f)
            val contrast = if (sampledColor == null) 0f else {
                val foregroundDistance = sqrt(colorDistanceSquared(color, sampledColor))
                (distance - foregroundDistance).coerceIn(-30f, 30f) * 0.84f + 7f
            }
            // Reliable backdrop contrast lets each color of a gradient stand on its own.
            val inkHint = dominantInk.takeIf { localBackdrop == null }
            val affinity = inkHint?.let { chromaAffinity(color, it) } ?: 1f
            // A darker print texture can still carry the ink hue of a bright stroke.
            val hueSupport = inkHint?.let { ink ->
                val backgroundAffinity = chromaAffinity(background, ink)
                val evidence = (distance / 12f).coerceIn(0f, 1f)
                (affinity - backgroundAffinity * 0.88f).coerceAtLeast(0f) * evidence * 46f
            } ?: 0f
            val probability = smoothUnit((distance + contrast + hueSupport - cutoff + 7f) / transition)
            // When a single ink accounts for most clear foreground pixels, keep unrelated
            // highlights from becoming foreground seeds. The manual sample can also guide mixed titles.
            val inkWeight = if (inkHint != null && sampledColor == null) {
                val match = chromaAffinity(color, inkHint, maxDifference = 0.46f)
                val intensity = maxOf(Color.red(color), Color.green(color), Color.blue(color))
                val penalty = 0.70f * smoothUnit((intensity - 52f) / 72f)
                1f - penalty * (1f - smoothUnit((match - 0.33f) / 0.45f))
            } else 1f
            matte[index] = probability * inkWeight
            matteColors[index] = background
        }
    }

    refineTitleMatte(pixels, matte, width, height)
    if (knownBackground != null) {
        for (index in matte.indices) {
            if (knownBackground[index]) matte[index] = 0f
        }
    }
    // Replace each background estimate with its recovered ARGB pixel after the matte is fixed.
    for (y in 0 until height) {
        ensureActive()
        for (x in 0 until width) {
            val index = y * width + x
            val color = pixels[index]
            val opacity = matte[index] * (Color.alpha(color) / 255f)
            val edge = if (opacity >= 0.08f) recoverVariableTitleEdge(pixels, matte, width, height, x, y) else null
            matteColors[index] = edge ?: unblend(color, matteColors[index], opacity)
        }
    }
    finishTitleExtraction(matteColors, region, removeWeak = dominantInk != null && sampledColor == null)
}

private fun finishTitleExtraction(pixels: IntArray, region: Rect, removeWeak: Boolean): ExtractedAlbumTitle? {
    removeSpecks(pixels, region.width(), region.height(), removeWeak)
    if (pixels.count { Color.alpha(it) < 16 } < pixels.size / 50) return null
    val artwork = trimmedArtwork(pixels, region.width(), region.height()) ?: return null
    return ExtractedAlbumTitle(artwork, Rect(region), pixels)
}

/** Fills the extracted lettering on a display-only copy using the surrounding cover colors. */
internal suspend fun fillAlbumTitleOnCover(cover: Bitmap, title: ExtractedAlbumTitle): Bitmap =
    withContext(Dispatchers.Default) {
        val region = title.region
        val area = Rect(region).apply {
            inset(-20, -20)
            intersect(0, 0, cover.width, cover.height)
        }
        val width = area.width()
        val height = area.height()
        val pixels = cover.readPixels(area)
        val known = BooleanArray(pixels.size) { true }
        val left = region.left - area.left
        val top = region.top - area.top
        val radius = (max(cover.width, cover.height) / 480).coerceIn(1, 3)
        for (y in 0 until region.height()) {
            ensureActive()
            for (x in 0 until region.width()) {
                if (Color.alpha(title.matte[y * region.width() + x]) < 32) continue
                for (row in max(0, top + y - radius)..min(height - 1, top + y + radius)) {
                    val start = row * width + max(0, left + x - radius)
                    val end = row * width + min(width, left + x + radius + 1)
                    known.fill(false, start, end)
                }
            }
        }
        if (known.none { it }) return@withContext cover
        fillFromSurroundings(pixels, known, width, height)
        cover.copy(Bitmap.Config.ARGB_8888, true).apply {
            setPixels(pixels, 0, width, area.left, area.top, width, height)
        }
    }

private fun Bitmap.readPixels(region: Rect = Rect(0, 0, width, height)): IntArray =
    IntArray(region.width() * region.height()).also {
        getPixels(it, 0, region.width(), region.left, region.top, region.width(), region.height())
    }

private fun trimmedArtwork(pixels: IntArray, width: Int, height: Int): Bitmap? {
    var left = width
    var top = height
    var right = -1
    var bottom = -1
    var hasVisiblePixel = false
    for (y in 0 until height) {
        for (x in 0 until width) {
            val alpha = Color.alpha(pixels[y * width + x])
            if (alpha <= 5) continue
            hasVisiblePixel = hasVisiblePixel || alpha >= 96
            left = min(left, x)
            right = max(right, x)
            top = min(top, y)
            bottom = max(bottom, y)
        }
    }
    if (!hasVisiblePixel) return null

    // Keep a one-pixel margin for the antialiased edge.
    left = max(0, left - 1)
    top = max(0, top - 1)
    right = min(width - 1, right + 1)
    bottom = min(height - 1, bottom + 1)
    val artwork = Bitmap.createBitmap(right - left + 1, bottom - top + 1, Bitmap.Config.ARGB_8888)
    artwork.setPixels(pixels, top * width + left, width, 0, 0, artwork.width, artwork.height)
    return artwork
}

private data class BackgroundBand(
    val palette: IntArray,
    val upperPalette: IntArray,
    val lowerPalette: IntArray,
    val cutoff: Float,
    val samples: IntArray
)

private class TitleBackdrop(
    val mask: BooleanArray,
    private val baseColor: Int,
    val plane: TitleBackgroundPlane?,
    private val topRows: IntArray,
    private val bottomRows: IntArray
) {
    val cutoff = plane?.let { it.noiseRadius + 8f } ?: BACKGROUND_CUTOFF
    val transition = plane?.let { (it.noiseRadius * 1.6f).coerceIn(7f, 18f) } ?: 22f

    fun colorAt(x: Int, y: Int): Int = if (plane == null) baseColor else plane.colorAt(x, y)
    fun spans(x: Int, y: Int): Boolean = y in topRows[x]..bottomRows[x]
}

private fun backgroundContrast(color: Int, band: BackgroundBand, backdrop: TitleBackdrop?, x: Int, y: Int): Float {
    return if (backdrop != null && backdrop.spans(x, y)) {
        sqrt(colorDistanceSquared(color, backdrop.colorAt(x, y))) - backdrop.cutoff
    } else {
        sqrt(colorDistanceSquared(color, nearestColor(band.palette, color))) - band.cutoff
    }
}

private fun distanceFromBackground(
    band: BackgroundBand,
    color: Int,
    nearest: Int,
    row: Float,
    rowWeight: Float
): Float {
    val distance = sqrt(colorDistanceSquared(color, nearest))
    if (rowWeight == 0f) return distance
    // The area above a title can have very different colors from the area below it.
    val nearbyPalette = if (row < 0.5f) band.upperPalette else band.lowerPalette
    if (nearbyPalette === band.palette) return distance
    val nearbyDistance = sqrt(colorDistanceSquared(color, nearestColor(nearbyPalette, color)))
    return distance + (nearbyDistance - distance).coerceAtLeast(0f) * rowWeight
}

private data class InkChroma(val redGreen: Float, val blueGreen: Float)

private fun chromaOf(color: Int): InkChroma? {
    val red = Color.red(color)
    val green = Color.green(color)
    val blue = Color.blue(color)
    val spread = maxOf(red, green, blue) - minOf(red, green, blue)
    if (spread < 22) return null
    return InkChroma((red - green) / spread.toFloat(), (blue - green) / spread.toFloat())
}

private fun chromaAffinity(color: Int, ink: InkChroma, maxDifference: Float = 0.76f): Float {
    val red = Color.red(color)
    val green = Color.green(color)
    val blue = Color.blue(color)
    val spread = maxOf(red, green, blue) - minOf(red, green, blue)
    if (spread < 14) return 0f
    val difference = abs((red - green) / spread.toFloat() - ink.redGreen) +
        abs((blue - green) / spread.toFloat() - ink.blueGreen)
    val confidence = ((spread - 14) / 35f).coerceAtMost(1f)
    return (1f - difference / maxDifference).coerceAtLeast(0f) * confidence
}

private fun findDominantInk(
    pixels: IntArray,
    width: Int,
    height: Int,
    bands: List<BackgroundBand>,
    bandPositions: FloatArray,
    backdrop: TitleBackdrop?
): InkChroma? {
    val hues = Array(24) { mutableListOf<Int>() }
    val hsv = FloatArray(3)
    val step = max(1, max(width, height) / 125)
    var candidateCount = 0
    for (y in 0 until height step step) {
        for (x in 0 until width step step) {
            val index = y * width + x
            if (backdrop?.mask?.get(index) == true) continue
            val color = pixels[index]
            val model = bands[bandPositions[x].roundToInt()]
            if (backgroundContrast(color, model, backdrop, x, y) < 14f) continue
            candidateCount++
            Color.colorToHSV(color, hsv)
            if (hsv[1] < 0.39f || hsv[2] < 0.26f) continue
            hues[(hsv[0] / 15f).toInt().coerceIn(0, hues.lastIndex)].add(color)
        }
    }
    if (candidateCount < 12) return null
    val center = hues.indices.maxBy { index ->
        hues[index].size + hues[(index + 1) % hues.size].size + hues[(index + hues.lastIndex) % hues.size].size
    }
    val neighbors = hues[center] + hues[(center + 1) % hues.size] + hues[(center + hues.lastIndex) % hues.size]
    if (neighbors.size < candidateCount * 0.85f) return null
    val colors = neighbors.mapNotNull(::chromaOf)
    if (colors.isEmpty()) return null
    return InkChroma(colors.map { it.redGreen }.average().toFloat(), colors.map { it.blueGreen }.average().toFloat())
}

private fun localBackgroundModels(cover: Bitmap, region: Rect): List<BackgroundBand> {
    val count = (region.width() / 130).coerceIn(2, 7)
    val spacing = region.width() / (count - 1f)
    val gap = (min(region.width(), region.height()) / 16).coerceIn(6, 24)
    val sideRows = if (region.height() > 120) 24 else 16
    val horizontalSurface = region.top >= gap || region.bottom + gap <= cover.height
    return List(count) { band ->
        val center = region.left + (spacing * band).roundToInt()
        val left = max(region.left, center - (spacing * 0.66f).roundToInt())
        val right = min(region.right, center + (spacing * 0.66f).roundToInt())
        val step = max(1, (right - left) / 64)
        val upper = ArrayList<Int>()
        val lower = ArrayList<Int>()
        val sides = ArrayList<Int>()
        // An inset selection can touch the strokes. Sample two wider bands away from that edge.
        for (distance in intArrayOf(gap, gap * 2)) {
            val top = region.top - distance
            val bottom = region.bottom - 1 + distance
            for (x in left until right step step) {
                if (top >= 0) upper += cover.getPixel(x, top)
                if (bottom < cover.height) lower += cover.getPixel(x, bottom)
            }
            val sideStep = max(1, region.height() / sideRows)
            val outsideLeft = region.left - distance
            val outsideRight = region.right - 1 + distance
            if (!horizontalSurface || band == 0 || band == count - 1) {
                for (y in region.top until region.bottom step sideStep) {
                    if (outsideLeft >= 0 && (!horizontalSurface || band == 0)) sides += cover.getPixel(outsideLeft, y)
                    if (outsideRight < cover.width && (!horizontalSurface || band == count - 1)) sides += cover.getPixel(outsideRight, y)
                }
            }
        }
        if (upper.isEmpty() && lower.isEmpty() && sides.isEmpty()) {
            for (x in left until right step step) {
                sides += cover.getPixel(x, region.top)
                sides += cover.getPixel(x, region.bottom - 1)
            }
        }
        val samples = (upper + lower + sides).toIntArray()
        val palette = backgroundPalette(samples)
        val distances = samples.map { color ->
            sqrt(colorDistanceSquared(color, nearestColor(palette, color)))
        }.sorted()
        val variation = distances[(distances.lastIndex * 0.85f).toInt()]
        BackgroundBand(
            palette = palette,
            upperPalette = if (upper.size >= 16) backgroundPalette(upper.toIntArray()) else palette,
            lowerPalette = if (lower.size >= 16) backgroundPalette(lower.toIntArray()) else palette,
            cutoff = variation + BACKGROUND_CUTOFF,
            samples = samples
        )
    }
}

private fun findTitleBackdrop(
    cover: Bitmap,
    region: Rect,
    pixels: IntArray,
    outsideSamples: List<IntArray>,
    sample: Point?
): TitleBackdrop? {
    // A sloping model accounts for changing illumination. Keep using a solid
    // backdrop or the local palettes if there is too little spatial evidence.
    val plane = TitleBackgroundPlane.estimate(cover, region)
    if (plane != null) {
        buildTitleBackdrop(cover, region, pixels, sample, Color.TRANSPARENT, plane)?.let { return it }
    }
    val color = findSolidBackdropColor(pixels, region.width(), region.height(), outsideSamples) ?: return null
    return buildTitleBackdrop(cover, region, pixels, sample, color, plane = null)
}

private fun findSolidBackdropColor(
    pixels: IntArray,
    width: Int,
    height: Int,
    outsideSamples: List<IntArray>
): Int? {
    val step = max(1, max(width, height) / 180)
    val red = IntArray(256)
    val green = IntArray(256)
    val blue = IntArray(256)
    var opaqueCount = 0
    var sampleCount = 0
    for (y in 0 until height step step) {
        for (x in (y / step) % step until width step step) {
            sampleCount++
            val color = pixels[y * width + x]
            if (Color.alpha(color) < 250) continue
            red[Color.red(color)]++
            green[Color.green(color)]++
            blue[Color.blue(color)]++
            opaqueCount++
        }
    }
    if (opaqueCount < sampleCount * 0.60f) return null

    fun median(histogram: IntArray): Int {
        var count = 0
        return histogram.indices.first { value ->
            count += histogram[value]
            count > opaqueCount / 2
        }
    }
    val color = Color.rgb(median(red), median(green), median(blue))
    val outsideMatches = outsideSamples.sumOf { samples ->
        samples.count { Color.alpha(it) >= 250 && colorDistanceSquared(it, color) <= 8f * 8f }
    }
    return color.takeIf { outsideMatches >= outsideSamples.sumOf { it.size } * 0.33f }
}

private fun buildTitleBackdrop(
    cover: Bitmap,
    region: Rect,
    pixels: IntArray,
    sample: Point?,
    color: Int,
    plane: TitleBackgroundPlane?
): TitleBackdrop? {
    val width = region.width()
    val height = region.height()
    val radius = plane?.noiseRadius ?: 8f
    fun matches(pixel: Int, x: Int, y: Int): Boolean {
        val background = if (plane == null) color else plane.colorAt(x, y)
        return Color.alpha(pixel) >= 250 && colorDistanceSquared(pixel, background) <= radius * radius
    }
    if (sample != null && matches(cover.getPixel(sample.x, sample.y), sample.x - region.left, sample.y - region.top)) {
        return null
    }

    // Validate the prediction inside the crop as well. An unrelated surface
    // outside the selection can be smooth even when the title sits on a photo.
    val known = BooleanArray(pixels.size)
    val topRows = IntArray(width) { height }
    val bottomRows = IntArray(width) { -1 }
    val quadrants = IntArray(4)
    var matchesInCrop = 0
    for (y in 0 until height) {
        for (x in 0 until width) {
            val index = y * width + x
            if (!matches(pixels[index], x, y)) continue
            known[index] = true
            topRows[x] = min(topRows[x], y)
            bottomRows[x] = y
            if (plane != null) {
                val row = if (y < height / 2) 0 else 2
                val column = if (x < width / 2) 0 else 1
                quadrants[row + column]++
            }
            matchesInCrop++
        }
    }
    if (plane == null) {
        if (matchesInCrop < pixels.size * 0.56f) return null
    } else if (matchesInCrop < pixels.size * 0.28f || quadrants.any { it < pixels.size * 0.025f }) {
        return null
    }

    fun includeEdgeStrip(edge: Int, direction: Int, outsideRow: Int) {
        if (outsideRow !in 0 until cover.height) return
        fun countBackground(row: Int): Int = (0 until width).count { x -> known[row * width + x] }
        if (countBackground(edge) > width * 0.42f) return
        val outside = cover.readPixels(Rect(region.left, outsideRow, region.right, outsideRow + 1))
            .filterIndexed { x, pixel -> !matches(pixel, x, outsideRow - region.top) }
        if (outside.size < width * 0.58f) return
        val middle = outside[outside.size / 2]
        if (outside.count { colorDistanceSquared(it, middle) > 18f * 18f } < outside.size * 0.25f) return
        // An almost empty row separates the title from a photo that continues
        // past the crop. Require both that gap and varied exterior colors to keep
        // solid strokes that extend a little beyond the selection.
        val depth = (1..height / 5).firstOrNull { offset ->
            countBackground(edge + direction * offset) >= width * 0.94f
        } ?: return
        for (offset in 0 until depth) {
            val start = (edge + direction * offset) * width
            known.fill(true, start, start + width)
        }
    }
    includeEdgeStrip(0, 1, region.top - 1)
    includeEdgeStrip(height - 1, -1, region.bottom)
    return TitleBackdrop(known, color, plane, topRows, bottomRows)
}

private fun backgroundPalette(samples: IntArray): IntArray {
    val bins = samples.groupBy { color ->
        (Color.red(color) / 24 shl 8) or (Color.green(color) / 24 shl 4) or (Color.blue(color) / 24)
    }.values.sortedByDescending { it.size }
    val centers = ArrayList<Int>()
    for (bin in bins) {
        val color = bin.first()
        if (centers.none { colorDistanceSquared(color, it) < 21f * 21f }) centers.add(color)
        if (centers.size == 7) break
    }
    val weights = IntArray(centers.size)
    repeat(5) {
        val red = IntArray(centers.size)
        val green = IntArray(centers.size)
        val blue = IntArray(centers.size)
        weights.fill(0)
        for (sample in samples) {
            val index = centers.indices.minBy { colorDistanceSquared(centers[it], sample) }
            weights[index]++
            red[index] += Color.red(sample)
            green[index] += Color.green(sample)
            blue[index] += Color.blue(sample)
        }
        for (index in centers.indices) {
            val count = weights[index]
            if (count > 0) centers[index] = Color.rgb(red[index] / count, green[index] / count, blue[index] / count)
        }
    }
    return centers.filterIndexed { index, _ -> weights[index] >= max(1, samples.size / 65) }
        .ifEmpty { listOf(centers.first()) }.toIntArray()
}

private fun nearestColor(palette: IntArray, color: Int): Int {
    var closest = palette[0]
    var bestDistance = colorDistanceSquared(closest, color)
    for (index in 1 until palette.size) {
        val candidate = palette[index]
        val distance = colorDistanceSquared(candidate, color)
        if (distance < bestDistance) {
            closest = candidate
            bestDistance = distance
        }
    }
    return closest
}

internal fun colorDistanceSquared(first: Int, second: Int): Float {
    val red = Color.red(first) - Color.red(second)
    val green = Color.green(first) - Color.green(second)
    val blue = Color.blue(first) - Color.blue(second)
    return 0.30f * red * red + 0.46f * green * green + 0.24f * blue * blue
}

private fun unblend(color: Int, background: Int, alpha: Float): Int {
    if (alpha < 0.023f) return Color.TRANSPARENT
    if (alpha >= 0.995f) return color
    fun channel(original: Int, base: Int): Int =
        ((original - base * (1f - alpha)) / alpha).roundToInt().coerceIn(0, 255)
    return Color.argb(
        (255 * alpha).roundToInt(),
        channel(Color.red(color), Color.red(background)),
        channel(Color.green(color), Color.green(background)),
        channel(Color.blue(color), Color.blue(background))
    )
}

private fun removeSpecks(pixels: IntArray, width: Int, height: Int, removeWeak: Boolean) {
    val visited = BooleanArray(pixels.size)
    val queue = IntArray(pixels.size)
    val minimumSize = (pixels.size / 18000).coerceIn(2, 14)
    for (start in pixels.indices) {
        if (visited[start] || pixels[start] == Color.TRANSPARENT) continue
        var next = 0
        var end = 1
        var peakAlpha = 0
        queue[0] = start
        visited[start] = true
        while (next < end) {
            val position = queue[next++]
            peakAlpha = max(peakAlpha, Color.alpha(pixels[position]))
            val x = position % width
            val y = position / width
            for (row in max(0, y - 1)..min(height - 1, y + 1)) {
                for (column in max(0, x - 1)..min(width - 1, x + 1)) {
                    val neighbor = row * width + column
                    if (!visited[neighbor] && pixels[neighbor] != Color.TRANSPARENT) {
                        visited[neighbor] = true
                        queue[end++] = neighbor
                    }
                }
            }
        }
        if (end < minimumSize || (removeWeak && peakAlpha < 120)) {
            for (index in 0 until end) pixels[queue[index]] = Color.TRANSPARENT
        }
    }
}

// Downsample valid colors, then interpolate the missing pixels from the filled coarser level.
private fun fillFromSurroundings(pixels: IntArray, known: BooleanArray, width: Int, height: Int) {
    if (width == 1 && height == 1) return
    val halfWidth = (width + 1) / 2
    val halfHeight = (height + 1) / 2
    val coarse = IntArray(halfWidth * halfHeight)
    val coarseKnown = BooleanArray(coarse.size)
    for (y in 0 until halfHeight) {
        for (x in 0 until halfWidth) {
            var red = 0
            var green = 0
            var blue = 0
            var count = 0
            for (row in y * 2 until min(height, y * 2 + 2)) {
                for (column in x * 2 until min(width, x * 2 + 2)) {
                    val index = row * width + column
                    if (!known[index]) continue
                    val color = pixels[index]
                    red += Color.red(color)
                    green += Color.green(color)
                    blue += Color.blue(color)
                    count++
                }
            }
            val index = y * halfWidth + x
            if (count > 0) {
                coarse[index] = Color.rgb(red / count, green / count, blue / count)
                coarseKnown[index] = true
            }
        }
    }
    fillFromSurroundings(coarse, coarseKnown, halfWidth, halfHeight)
    val fine = Bitmap.createBitmap(coarse, halfWidth, halfHeight, Bitmap.Config.ARGB_8888)
    val interpolated = Bitmap.createScaledBitmap(fine, width, height, true)
    val colors = interpolated.readPixels()
    if (interpolated !== fine) interpolated.recycle()
    fine.recycle()
    for (index in pixels.indices) {
        if (!known[index]) pixels[index] = colors[index]
    }
}
