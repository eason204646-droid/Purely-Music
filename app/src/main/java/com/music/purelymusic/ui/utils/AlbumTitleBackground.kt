// Copyright (c) 2026 eason204646. Licensed under Mulan PSL v2.
package com.music.purelymusic.ui.utils

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Rect
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlin.random.Random

private data class BackgroundSample(val x: Float, val y: Float, val color: Int)

internal class TitleBackgroundPlane private constructor(
    private val width: Int,
    private val height: Int,
    private val origin: FloatArray,
    private val horizontal: FloatArray,
    private val vertical: FloatArray,
    val noiseRadius: Float
) {
    fun colorAt(x: Int, y: Int): Int {
        val nx = x.toFloat() / width
        val ny = y.toFloat() / height
        fun channel(index: Int): Int =
            (origin[index] + nx * horizontal[index] + ny * vertical[index]).roundToInt().coerceIn(0, 255)
        return Color.rgb(channel(0), channel(1), channel(2))
    }

    private fun error(sample: BackgroundSample): Float {
        val red = origin[0] + sample.x * horizontal[0] + sample.y * vertical[0] - Color.red(sample.color)
        val green = origin[1] + sample.x * horizontal[1] + sample.y * vertical[1] - Color.green(sample.color)
        val blue = origin[2] + sample.x * horizontal[2] + sample.y * vertical[2] - Color.blue(sample.color)
        return 0.30f * red * red + 0.46f * green * green + 0.24f * blue * blue
    }

    companion object {
        /** Estimates a smooth, sloping backdrop from consistent samples on the selection's perimeter. */
        fun estimate(cover: Bitmap, region: Rect): TitleBackgroundPlane? {
            val width = region.width()
            val height = region.height()
            val samples = ArrayList<BackgroundSample>()
            val neighborDifferences = ArrayList<Float>()
            val gap = (min(width, height) / 22).coerceIn(3, 16)
            fun sample(x: Int, y: Int, neighborX: Int, neighborY: Int) {
                if (x !in 0 until cover.width || y !in 0 until cover.height) return
                val color = cover.getPixel(x, y)
                if (Color.alpha(color) < 250) return
                samples += BackgroundSample((x - region.left).toFloat() / width, (y - region.top).toFloat() / height, color)
                val neighbor = cover.getPixel(neighborX.coerceIn(0, cover.width - 1), neighborY.coerceIn(0, cover.height - 1))
                if (Color.alpha(neighbor) >= 250) neighborDifferences += sqrt(colorDistanceSquared(neighbor, color))
            }
            for (distance in intArrayOf(gap, gap * 2)) {
                for (x in region.left until region.right step max(1, width / 36)) {
                    sample(x, region.top - distance, x + 1, region.top - distance)
                    sample(x, region.bottom - 1 + distance, x + 1, region.bottom - 1 + distance)
                }
                for (y in region.top until region.bottom step max(1, height / 36)) {
                    sample(region.left - distance, y, region.left - distance, y + 1)
                    sample(region.right - 1 + distance, y, region.right - 1 + distance, y + 1)
                }
            }
            if (samples.size < 16 || neighborDifferences.isEmpty()) return null
            neighborDifferences.sort()
            val threshold = (5f + 1.8f * neighborDifferences[neighborDifferences.size / 2]).coerceAtMost(14f)
            val thresholdSquared = threshold * threshold
            val random = Random(0)
            var best: TitleBackgroundPlane? = null
            var bestLoss = Float.POSITIVE_INFINITY
            // A photo or a stroke crossing one edge can pollute the perimeter.
            // Fit several small subsets and cap the influence of outlying samples.
            repeat(64) {
                val subset = List(3) { samples[random.nextInt(samples.size)] }
                val plane = fit(width, height, subset) ?: return@repeat
                val loss = samples.fold(0f) { sum, point -> sum + min(plane.error(point), thresholdSquared) }
                if (loss < bestLoss) {
                    best = plane
                    bestLoss = loss
                }
            }
            val initial = best ?: return null
            val inliers = samples.filter { initial.error(it) <= thresholdSquared }
            if (inliers.size < samples.size * 0.72f) return null
            val fitted = fit(width, height, inliers) ?: return null
            val residuals = inliers.map { sqrt(fitted.error(it)) }.sorted()
            val envelope = (residuals[(residuals.lastIndex * 0.90f).toInt()] + 1.5f).coerceIn(3f, threshold)
            val horizontalChange = colorDistanceSquared(fitted.colorAt(0, height / 2), fitted.colorAt(width, height / 2))
            val verticalChange = colorDistanceSquared(fitted.colorAt(width / 2, 0), fitted.colorAt(width / 2, height))
            if (max(horizontalChange, verticalChange) < 4f * envelope * envelope) return null
            return TitleBackgroundPlane(width, height, fitted.origin, fitted.horizontal, fitted.vertical, envelope)
        }

        private fun fit(width: Int, height: Int, points: List<BackgroundSample>): TitleBackgroundPlane? {
            var meanX = 0f
            var meanY = 0f
            val meanColor = FloatArray(3)
            for (point in points) {
                meanX += point.x
                meanY += point.y
                meanColor[0] += Color.red(point.color)
                meanColor[1] += Color.green(point.color)
                meanColor[2] += Color.blue(point.color)
            }
            meanX /= points.size
            meanY /= points.size
            for (channel in meanColor.indices) meanColor[channel] /= points.size

            var xx = 0f
            var yy = 0f
            var xy = 0f
            val xColor = FloatArray(3)
            val yColor = FloatArray(3)
            for (point in points) {
                val x = point.x - meanX
                val y = point.y - meanY
                xx += x * x
                yy += y * y
                xy += x * y
                for (channel in meanColor.indices) {
                    val difference = (point.color ushr (16 - channel * 8) and 255) - meanColor[channel]
                    xColor[channel] += x * difference
                    yColor[channel] += y * difference
                }
            }
            val determinant = xx * yy - xy * xy
            if (abs(determinant) < 0.0001f) return null
            val horizontal = FloatArray(3) { channel -> (xColor[channel] * yy - yColor[channel] * xy) / determinant }
            val vertical = FloatArray(3) { channel -> (yColor[channel] * xx - xColor[channel] * xy) / determinant }
            val origin = FloatArray(3) { channel -> meanColor[channel] - meanX * horizontal[channel] - meanY * vertical[channel] }
            return TitleBackgroundPlane(width, height, origin, horizontal, vertical, noiseRadius = 0f)
        }
    }
}
