// Copyright (c) 2026 eason204646. Licensed under Mulan PSL v2.
package com.music.purelymusic.ui.utils

import android.graphics.Color
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private const val INK_CLUSTER_RADIUS = 24

// Vote for recurring colors that differ from the local background, then verify that
// the peak is compact and occurs much more often inside the selection than outside.
internal fun findFlatTitleInk(
    pixels: IntArray,
    width: Int,
    height: Int,
    backgroundSamples: List<IntArray>,
    knownBackground: BooleanArray?,
    sampledColor: Int?,
    contrast: (x: Int, y: Int, color: Int) -> Float
): Int? {
    val votes = FloatArray(4096)
    val red = FloatArray(votes.size)
    val green = FloatArray(votes.size)
    val blue = FloatArray(votes.size)
    val step = max(1, max(width, height) / 180)
    var samples = 0
    var total = 0f
    for (y in 0 until height step step) {
        for (x in (y / step) % step until width step step) {
            samples++
            val index = y * width + x
            if (knownBackground?.get(index) == true) continue
            val color = pixels[index]
            if (Color.alpha(color) < 96) continue
            val vote = ((contrast(x, y, color) + 3f) / 14f).coerceIn(0f, 1f)
            if (vote == 0f) continue
            val r = Color.red(color)
            val g = Color.green(color)
            val b = Color.blue(color)
            val bin = (r shr 4 shl 8) or (g shr 4 shl 4) or (b shr 4)
            votes[bin] += vote
            red[bin] += vote * r
            green[bin] += vote * g
            blue[bin] += vote * b
            total += vote
        }
    }

    val peak = votes.indices.maxBy { votes[it] }
    if (votes[peak] < max(10f, samples * 0.006f)) return null
    fun center(bin: Int) = Color.rgb(
        (red[bin] / votes[bin]).roundToInt(),
        (green[bin] / votes[bin]).roundToInt(),
        (blue[bin] / votes[bin]).roundToInt()
    )
    val ink = center(peak)
    if (sampledColor != null && titleInkDistance(sampledColor, ink) > INK_CLUSTER_RADIUS) return null
    var matchingVotes = 0f
    var coreVotes = 0f
    for (bin in votes.indices) {
        if (votes[bin] == 0f) continue
        val distance = titleInkDistance(center(bin), ink)
        if (distance <= INK_CLUSTER_RADIUS) {
            matchingVotes += votes[bin]
            if (distance <= 14) coreVotes += votes[bin]
        } else if (votes[bin] >= votes[peak] * 0.17f) {
            // A second compact color can be another part of the title.
            return null
        }
    }
    if (matchingVotes < total * 0.52f || coreVotes < matchingVotes * 0.80f) return null
    // A verified backdrop already separates the title. Only collapse it to one
    // ink color when that color also accounts for nearly all foreground evidence.
    if (knownBackground != null && coreVotes < total * 0.88f) return null
    val outsideMatches = backgroundSamples.sumOf { band -> band.count { titleInkDistance(it, ink) <= 16 } }
    val outsidePixels = backgroundSamples.sumOf { it.size }
    if (outsideMatches.toFloat() / outsidePixels > matchingVotes / samples * 0.32f) return null
    return ink
}

private fun titleInkDistance(color: Int, ink: Int): Int = maxOf(
    abs(Color.red(color) - Color.red(ink)),
    abs(Color.green(color) - Color.green(ink)),
    abs(Color.blue(color) - Color.blue(ink))
)

internal suspend fun extractFlatTitleInk(
    pixels: IntArray,
    width: Int,
    height: Int,
    ink: Int,
    strength: Float,
    edgeRadius: Int,
    knownBackground: BooleanArray?
): IntArray {
    val context = currentCoroutineContext()
    val coreTolerance = 18f - strength * 9f
    val core = BooleanArray(pixels.size) {
        val color = pixels[it]
        knownBackground?.get(it) != true && Color.alpha(color) > 5 && titleInkDistance(color, ink) <= coreTolerance
    }
    val nearCore = BooleanArray(pixels.size)
    for (y in 0 until height) {
        context.ensureActive()
        for (x in 0 until width) {
            val index = y * width + x
            if (!core[index]) continue
            if (x in 1 until width - 1 && y in 1 until height - 1 &&
                core[index - 1] && core[index + 1] && core[index - width] && core[index + width]
            ) continue
            val left = max(0, x - edgeRadius)
            val right = min(width, x + edgeRadius + 1)
            for (row in max(0, y - edgeRadius)..min(height - 1, y + edgeRadius)) {
                nearCore.fill(true, row * width + left, row * width + right)
            }
        }
    }

    val matte = IntArray(pixels.size)
    for (y in 0 until height) {
        context.ensureActive()
        for (x in 0 until width) {
            val index = y * width + x
            val color = pixels[index]
            if (core[index]) {
                matte[index] = color
            } else if (nearCore[index] && knownBackground?.get(index) != true && Color.alpha(color) > 0) {
                val opacity = inkEdgeAlpha(pixels, core, width, height, x, y, ink, edgeRadius, strength)
                val alpha = (Color.alpha(color) * opacity).roundToInt()
                if (alpha >= 6) matte[index] = (alpha shl 24) or (ink and 0x00ffffff)
            }
        }
    }
    return matte
}

private val edgeDirections = arrayOf(
    -1 to -1, 0 to -1, 1 to -1, -1 to 0, 1 to 0, -1 to 1, 0 to 1, 1 to 1
)

// For varied ink, use only edges bracketed by confident foreground and background pixels.
internal fun recoverVariableTitleEdge(
    pixels: IntArray,
    matte: FloatArray,
    width: Int,
    height: Int,
    x: Int,
    y: Int
): Int? {
    if (x == 0 || x == width - 1 || y == 0 || y == height - 1) return null
    val index = y * width + x
    val color = pixels[index]
    var bestCost = 5f
    var result: Int? = null
    for ((dx, dy) in edgeDirections) {
        val offset = dy * width + dx
        val inner = index - offset
        val outer = index + offset
        if (matte[inner] < 0.95f || matte[outer] > 0.04f) continue
        val ink = pixels[inner]
        val background = pixels[outer]
        if (Color.alpha(ink) < 250 || Color.alpha(background) < 250) continue
        val blend = fitEdgeBlend(color, ink, background) ?: continue
        val cost = blend.error + abs(blend.opacity - matte[index]) * 2f
        if (cost < bestCost) {
            bestCost = cost
            val alpha = (Color.alpha(color) * blend.opacity).roundToInt()
            result = when {
                alpha < 6 -> Color.TRANSPARENT
                blend.opacity >= 0.995f -> color
                else -> (alpha shl 24) or (ink and 0x00ffffff)
            }
        }
    }
    return result
}

// Compare the edge pixel with a blend of the ink and pixels just across that edge.
private fun inkEdgeAlpha(
    pixels: IntArray,
    core: BooleanArray,
    width: Int,
    height: Int,
    x: Int,
    y: Int,
    ink: Int,
    radius: Int,
    strength: Float
): Float {
    val color = pixels[y * width + x]
    var bestCost = 10f - 5f * strength
    var bestAlpha = 0f
    for ((dx, dy) in edgeDirections) {
        var distanceToCore = 0
        for (distance in 1..radius) {
            val innerX = x - dx * distance
            val innerY = y - dy * distance
            if (innerX !in 0 until width || innerY !in 0 until height) break
            if (core[innerY * width + innerX]) {
                distanceToCore = distance
                break
            }
        }
        if (distanceToCore == 0) continue

        for (distance in 1..(radius + 2)) {
            val outerX = x + dx * distance
            val outerY = y + dy * distance
            if (outerX !in 0 until width || outerY !in 0 until height) break
            val outer = outerY * width + outerX
            if (core[outer]) break
            val background = pixels[outer]
            if (Color.alpha(background) < 128) continue
            val blend = fitEdgeBlend(color, ink, background) ?: continue
            val cost = blend.error + blend.opacity * 5f + (distance - 1) + (distanceToCore - 1) * 2f
            if (cost < bestCost) {
                bestCost = cost
                bestAlpha = blend.opacity
            }
        }
    }
    return bestAlpha
}

private data class EdgeBlend(val opacity: Float, val error: Float)

private fun fitEdgeBlend(color: Int, ink: Int, background: Int): EdgeBlend? {
    val red = Color.red(color) - Color.red(ink)
    val green = Color.green(color) - Color.green(ink)
    val blue = Color.blue(color) - Color.blue(ink)
    val bgRed = Color.red(background) - Color.red(ink)
    val bgGreen = Color.green(background) - Color.green(ink)
    val bgBlue = Color.blue(background) - Color.blue(ink)
    val separation = bgRed * bgRed + bgGreen * bgGreen + bgBlue * bgBlue
    if (separation < 24 * 24) return null
    val backgroundAmount = ((red * bgRed + green * bgGreen + blue * bgBlue) / separation.toFloat())
        .coerceIn(0f, 1f)
    val error = maxOf(
        abs(red - bgRed * backgroundAmount),
        abs(green - bgGreen * backgroundAmount),
        abs(blue - bgBlue * backgroundAmount)
    )
    return EdgeBlend(1f - backgroundAmount, error)
}
