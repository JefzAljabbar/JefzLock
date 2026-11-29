package com.jefz.lock

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View

class PatternView(c: Context) : View(c) {
    var onDone: (List<Int>) -> Unit = {}
    var onDoubleTap: () -> Unit = {}
    var hint: String = "Gambar pola"
        set(v) { field = v; invalidate() }
    /** Mode terang untuk di bawah matahari: warna dibalik (latar putih, titik hitam). */
    var inverted: Boolean = false
        set(v) { field = v; invalidate() }

    private val d = resources.displayMetrics.density
    private val dotP = Paint(Paint.ANTI_ALIAS_FLAG)
    private val selP = Paint(Paint.ANTI_ALIAS_FLAG)
    private val lineP = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = 6f * d; style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    private val txtP = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 14f * d; textAlign = Paint.Align.CENTER }
    private val sel = ArrayList<Int>()
    private var fx = 0f
    private var fy = 0f
    private var touching = false
    private val gd = GestureDetector(c, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDoubleTap(e: MotionEvent): Boolean { onDoubleTap(); return true }
    })

    private fun step() = minOf(width, height) * 0.3f
    private fun px(i: Int) = width / 2f + (i % 3 - 1) * step()
    private fun py(i: Int) = height / 2f + (i / 3 - 1) * step()

    override fun onMeasure(w: Int, h: Int) {
        val s = (320 * d).toInt()
        setMeasuredDimension(resolveSize(s, w), resolveSize(s, h))
    }

    override fun onDraw(canvas: Canvas) {
        val bg = if (inverted) Color.WHITE else Color.BLACK
        dotP.color = if (inverted) 0xFF666666.toInt() else 0xFF555555.toInt()
        selP.color = if (inverted) Color.BLACK else 0xFFAAAAAA.toInt()
        lineP.color = selP.color
        txtP.color = if (inverted) 0xFF222222.toInt() else 0xFF777777.toInt()
        canvas.drawColor(bg)
        canvas.drawText(hint, width / 2f, py(0) - step() * 0.7f, txtP)
        for (k in 1 until sel.size) canvas.drawLine(px(sel[k - 1]), py(sel[k - 1]), px(sel[k]), py(sel[k]), lineP)
        if (sel.isNotEmpty() && touching) canvas.drawLine(px(sel.last()), py(sel.last()), fx, fy, lineP)
        for (i in 0..8) {
            val on = i in sel
            canvas.drawCircle(px(i), py(i), step() * (if (on) 0.1f else 0.06f), if (on) selP else dotP)
        }
    }

    private fun hit() {
        for (i in 0..8) if (i !in sel && Math.hypot((fx - px(i)).toDouble(), (fy - py(i)).toDouble()) < step() * 0.3) sel.add(i)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        gd.onTouchEvent(e)
        fx = e.x; fy = e.y
        when (e.action) {
            MotionEvent.ACTION_DOWN -> { sel.clear(); touching = true; hit() }
            MotionEvent.ACTION_MOVE -> hit()
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                touching = false
                val r = sel.toList(); sel.clear(); invalidate()
                if (r.size >= 2) onDone(r) // ketukan biasa (1 titik) diabaikan
            }
        }
        invalidate()
        return true
    }
}
