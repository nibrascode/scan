package com.nibras.scan.idcard

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View

/** Shows a card image; drag to add a black box, tap a box to remove it. Boxes are in image pixels. */
class RedactView(context: Context) : View(context) {

    var bitmap: Bitmap? = null
        set(v) { field = v; requestLayout(); invalidate() }
    val boxes = mutableListOf<RectF>()
    var onChanged: (() -> Unit)? = null

    private val toView = Matrix()
    private val toImage = Matrix()
    private val fill = Paint().apply { color = Color.BLACK; alpha = 235 }
    private val draft = Paint().apply { color = Color.argb(140, 229, 57, 53) }
    private val bmpPaint = Paint(Paint.FILTER_BITMAP_FLAG)
    private var start: FloatArray? = null
    private var current: RectF? = null

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        val b = bitmap
        val h = if (b == null) w * 54 / 86 else (w.toLong() * b.height / b.width).toInt()
        setMeasuredDimension(w, h)
    }

    override fun onDraw(canvas: Canvas) {
        val b = bitmap ?: return
        val s = width.toFloat() / b.width
        toView.setScale(s, s); toView.invert(toImage)
        canvas.drawBitmap(b, toView, bmpPaint)
        canvas.save(); canvas.concat(toView)
        boxes.forEach { canvas.drawRect(it, fill) }
        current?.let { canvas.drawRect(it, draft) }
        canvas.restore()
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (bitmap == null) return false
        val p = floatArrayOf(e.x, e.y); toImage.mapPoints(p)
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> { start = p; current = null; parent?.requestDisallowInterceptTouchEvent(true) }
            MotionEvent.ACTION_MOVE -> start?.let { s ->
                current = RectF(minOf(s[0], p[0]), minOf(s[1], p[1]), maxOf(s[0], p[0]), maxOf(s[1], p[1])); invalidate()
            }
            MotionEvent.ACTION_UP -> {
                val r = current
                val s = start
                if (r != null && r.width() > 8 && r.height() > 8) boxes.add(r)
                else if (s != null) boxes.firstOrNull { it.contains(s[0], s[1]) }?.let { boxes.remove(it) }
                current = null; start = null; invalidate(); onChanged?.invoke()
                performClick()
            }
            MotionEvent.ACTION_CANCEL -> { current = null; start = null; invalidate() }
        }
        return true
    }

    override fun performClick(): Boolean { super.performClick(); return true }
}
