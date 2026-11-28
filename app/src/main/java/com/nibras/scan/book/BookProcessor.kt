package com.nibras.scan.book

import android.graphics.Bitmap
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Book mode: one photo of an open book -> two flat, straight pages.
 *
 *  1. [findSpine] finds the gutter (the dark, continuous shadow between the pages) in the
 *     middle band of the spread, so the split follows the real spine, not just the centre.
 *  2. [estimateCurl] measures how text lines bend: the page is cut into vertical strips,
 *     each strip's row-ink profile is cross-correlated with its neighbour, and the
 *     vertical drift is accumulated outward from the flattest strip. A cubic fit gives a
 *     smooth per-column offset.
 *  3. [dewarp] shifts every column by that offset (bilinear in y), which straightens the
 *     "smile" curve near the spine, then the result is cropped to the content.
 *
 * The maths works on plain luminance arrays so it is unit-tested on the JVM.
 */
object BookProcessor {

    class Gray(val w: Int, val h: Int, val px: IntArray)

    fun toGray(b: Bitmap, maxW: Int): Pair<Gray, Float> {
        val scale = min(1f, maxW.toFloat() / b.width)
        val sb = if (scale < 1f) Bitmap.createScaledBitmap(b, (b.width * scale).toInt().coerceAtLeast(1), (b.height * scale).toInt().coerceAtLeast(1), true) else b
        val px = IntArray(sb.width * sb.height)
        sb.getPixels(px, 0, sb.width, 0, 0, sb.width, sb.height)
        for (i in px.indices) {
            val c = px[i]
            px[i] = (((c shr 16) and 0xFF) * 299 + ((c shr 8) and 0xFF) * 587 + (c and 0xFF) * 114) / 1000
        }
        val g = Gray(sb.width, sb.height, px)
        if (sb !== b) sb.recycle()
        return g to scale
    }

    /** Column (in [g] coordinates) of the book spine, searched in the 30–70% band. */
    fun findSpine(g: Gray): Int {
        val y0 = (g.h * 0.1).toInt(); val y1 = (g.h * 0.9).toInt().coerceAtLeast(y0 + 1)
        val col = DoubleArray(g.w)
        for (x in 0 until g.w) {
            var s = 0L
            for (y in y0 until y1) s += g.px[y * g.w + x]
            col[x] = s.toDouble() / (y1 - y0)
        }
        val win = max(1, g.w / 60)
        val smooth = DoubleArray(g.w)
        for (x in 0 until g.w) {
            var s = 0.0; var n = 0
            for (k in max(0, x - win)..min(g.w - 1, x + win)) { s += col[k]; n++ }
            smooth[x] = s / n
        }
        val lo = (g.w * 0.3).toInt(); val hi = (g.w * 0.7).toInt()
        var best = g.w / 2; var bestScore = Double.MAX_VALUE
        for (x in lo..hi) {
            // Slight preference for the centre so a dark photo in one page does not win.
            val score = smooth[x] + abs(x - g.w / 2.0) / g.w * 20.0
            if (score < bestScore) { bestScore = score; best = x }
        }
        return best
    }

    /** Per-column vertical offset (pixels, in [g] coordinates) that flattens curved text lines. */
    fun estimateCurl(g: Gray, strips: Int = 16): FloatArray {
        val ink = inkMask(g)
        val sw = max(1, g.w / strips)
        val profiles = Array(strips) { s ->
            val p = DoubleArray(g.h)
            val x0 = s * sw; val x1 = if (s == strips - 1) g.w else min(g.w, x0 + sw)
            for (y in 0 until g.h) {
                var c = 0
                for (x in x0 until x1) if (ink[y * g.w + x]) c++
                p[y] = c.toDouble()
            }
            smooth1d(p, 2)
        }
        val mass = profiles.map { it.sum() }
        val minMass = (mass.maxOrNull() ?: 0.0) * 0.15
        val maxStep = max(2, g.h / 60)
        val shift = DoubleArray(strips)
        val valid = BooleanArray(strips) { mass[it] > minMass && mass[it] > 0 }
        // Reference: the strip whose profile is most "peaky" (sharpest text lines = flattest part).
        val ref = (0 until strips).filter { valid[it] }.maxByOrNull { variance(profiles[it]) } ?: return FloatArray(g.w)
        for (dir in intArrayOf(-1, 1)) {
            var prev = ref
            var s = ref + dir
            while (s in 0 until strips) {
                if (valid[s]) {
                    shift[s] = shift[prev] + bestLag(profiles[prev], profiles[s], maxStep)
                    prev = s
                }
                s += dir
            }
        }
        // Weighted cubic fit through strip centres.
        val xs = ArrayList<Double>(); val ys = ArrayList<Double>(); val ws = ArrayList<Double>()
        for (s in 0 until strips) if (valid[s]) {
            xs.add((s * sw + sw / 2.0) / g.w); ys.add(shift[s]); ws.add(mass[s])
        }
        if (xs.size < 4) return FloatArray(g.w)
        val coef = polyFit(xs, ys, ws, 3) ?: return FloatArray(g.w)
        val limit = g.h * 0.08
        return FloatArray(g.w) { x ->
            val t = x.toDouble() / g.w
            (coef[0] + coef[1] * t + coef[2] * t * t + coef[3] * t * t * t).coerceIn(-limit, limit).toFloat()
        }
    }

    /** Column shift d(x): output(x, y) = input(x, y + d(x)). */
    fun dewarpGray(g: Gray, offsets: FloatArray): Gray {
        val out = IntArray(g.w * g.h)
        for (x in 0 until g.w) {
            val d = offsets[x]
            for (y in 0 until g.h) {
                val sy = y + d
                val y0 = sy.toInt()
                val f = sy - y0
                val a = if (y0 in 0 until g.h) g.px[y0 * g.w + x] else 255
                val b = if (y0 + 1 in 0 until g.h) g.px[(y0 + 1) * g.w + x] else 255
                out[y * g.w + x] = (a + (b - a) * f).roundToInt()
            }
        }
        return Gray(g.w, g.h, out)
    }

    fun dewarp(src: Bitmap, offsetsSmall: FloatArray, scale: Float): Bitmap {
        val w = src.width; val h = src.height
        val inPx = IntArray(w * h); src.getPixels(inPx, 0, w, 0, 0, w, h)
        val outPx = IntArray(w * h)
        val sw = offsetsSmall.size
        for (x in 0 until w) {
            val xs = ((x * scale).toInt()).coerceIn(0, sw - 1)
            val d = offsetsSmall[xs] / scale
            for (y in 0 until h) {
                val sy = y + d
                val y0 = kotlin.math.floor(sy).toInt()
                val f = sy - y0
                val a = if (y0 in 0 until h) inPx[y0 * w + x] else -1
                val b = if (y0 + 1 in 0 until h) inPx[(y0 + 1) * w + x] else -1
                outPx[y * w + x] = lerpColor(a, b, f)
            }
        }
        return Bitmap.createBitmap(outPx, w, h, Bitmap.Config.ARGB_8888)
    }

    /** Full pipeline for one spread photo. Returns [left, right] pages (each dewarped). */
    fun processSpread(spread: Bitmap): List<Bitmap> {
        val (g, scale) = toGray(spread, 900)
        val spine = (findSpine(g) / scale).toInt().coerceIn(1, spread.width - 1)
        val gutter = (spread.width * 0.01f).toInt()
        val left = Bitmap.createBitmap(spread, 0, 0, max(1, spine - gutter), spread.height)
        val right = Bitmap.createBitmap(spread, min(spread.width - 1, spine + gutter), 0,
            max(1, spread.width - spine - gutter), spread.height)
        return listOf(flatten(left), flatten(right))
    }

    /** Dewarps a single curved page. */
    fun flatten(page: Bitmap): Bitmap {
        val (g, scale) = toGray(page, 700)
        val off = estimateCurl(g)
        if (off.all { abs(it) < 0.75f }) return page
        val out = dewarp(page, off, scale)
        if (out !== page) page.recycle()
        return out
    }

    // ------------------------------------------------------------------ helpers

    internal fun inkMask(g: Gray): BooleanArray {
        // Local mean threshold on a coarse grid: robust to the gutter shadow.
        val cell = max(8, min(g.w, g.h) / 24)
        val gw = (g.w + cell - 1) / cell; val gh = (g.h + cell - 1) / cell
        val mean = DoubleArray(gw * gh)
        for (cy in 0 until gh) for (cx in 0 until gw) {
            var s = 0L; var n = 0
            for (y in cy * cell until min(g.h, (cy + 1) * cell)) for (x in cx * cell until min(g.w, (cx + 1) * cell)) { s += g.px[y * g.w + x]; n++ }
            mean[cy * gw + cx] = if (n == 0) 255.0 else s.toDouble() / n
        }
        return BooleanArray(g.w * g.h) { i ->
            val x = i % g.w; val y = i / g.w
            g.px[i] < mean[(y / cell) * gw + (x / cell)] * 0.78
        }
    }

    private fun smooth1d(p: DoubleArray, r: Int): DoubleArray {
        val o = DoubleArray(p.size)
        for (i in p.indices) {
            var s = 0.0; var n = 0
            for (k in max(0, i - r)..min(p.size - 1, i + r)) { s += p[k]; n++ }
            o[i] = s / n
        }
        return o
    }

    private fun variance(p: DoubleArray): Double {
        val m = p.average(); return p.sumOf { (it - m) * (it - m) } / p.size
    }

    /** Lag L maximising correlation of a[y] with b[y + L]. */
    internal fun bestLag(a: DoubleArray, b: DoubleArray, maxLag: Int): Double {
        val ma = a.average(); val mb = b.average()
        var best = 0; var bestC = Double.NEGATIVE_INFINITY
        val scores = DoubleArray(2 * maxLag + 1)
        for (lag in -maxLag..maxLag) {
            var c = 0.0
            for (y in a.indices) {
                val yb = y + lag
                if (yb < 0 || yb >= b.size) continue
                c += (a[y] - ma) * (b[yb] - mb)
            }
            scores[lag + maxLag] = c
            if (c > bestC) { bestC = c; best = lag }
        }
        // Sub-pixel refinement (parabola through the peak).
        val i = best + maxLag
        if (i in 1 until scores.size - 1) {
            val l = scores[i - 1]; val c = scores[i]; val r = scores[i + 1]
            val den = l - 2 * c + r
            if (den < 0) return best + 0.5 * (l - r) / den
        }
        return best.toDouble()
    }

    internal fun polyFit(xs: List<Double>, ys: List<Double>, ws: List<Double>, deg: Int): DoubleArray? {
        val n = deg + 1
        val a = Array(n) { DoubleArray(n + 1) }
        for (k in xs.indices) {
            val p = DoubleArray(n) { Math.pow(xs[k], it.toDouble()) }
            for (i in 0 until n) {
                for (j in 0 until n) a[i][j] += ws[k] * p[i] * p[j]
                a[i][n] += ws[k] * p[i] * ys[k]
            }
        }
        for (c in 0 until n) {
            val piv = (c until n).maxByOrNull { abs(a[it][c]) } ?: return null
            if (abs(a[piv][c]) < 1e-12) return null
            val t = a[c]; a[c] = a[piv]; a[piv] = t
            for (r in 0 until n) if (r != c) {
                val f = a[r][c] / a[c][c]
                for (k in c..n) a[r][k] -= f * a[c][k]
            }
        }
        return DoubleArray(n) { a[it][n] / a[it][it] }
    }

    private fun lerpColor(a: Int, b: Int, f: Float): Int {
        if (f <= 0.001f) return a
        val ar = (a shr 16) and 0xFF; val ag = (a shr 8) and 0xFF; val ab = a and 0xFF
        val br = (b shr 16) and 0xFF; val bg = (b shr 8) and 0xFF; val bb = b and 0xFF
        return (0xFF shl 24) or
            ((ar + (br - ar) * f).toInt() shl 16) or
            ((ag + (bg - ag) * f).toInt() shl 8) or
            (ab + (bb - ab) * f).toInt()
    }
}
