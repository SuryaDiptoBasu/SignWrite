package com.data.sign.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.View
import com.data.sign.utils.NetworkManager

class HandwritingDisplayView(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
    private val MAX_STROKE_WIDTH = 10
    private var DRAW_DELAY_MILLIS: Long = 0
    private var handwriting_handler: Handler = Handler(Looper.getMainLooper())
    private val handwriting_paint = Paint().apply {
        color = Color.BLACK
        style = Paint.Style.STROKE
    }
    private var point_list: ArrayList<NetworkManager.handwritten_point> = ArrayList()
    private var draw_idx = 0
    private var draw_width = 0f
    private var draw_height = 0f
    private var xmin = 0f
    private var ymin = 0f
    private var xmax = 0f
    private var ymax = 0f
    private var offset = 0f
    private var clear = false

    fun set_point_list(points: ArrayList<NetworkManager.handwritten_point>) {
        stop_animation()
        point_list = points
        draw_idx = 0
        point_list.let { info ->
            val xCoordinates = info.map { it.x }
            xmin = xCoordinates.minOrNull() ?: 0f
            xmax = xCoordinates.maxOrNull() ?: 0f
            draw_width = xmax - xmin
        }
        point_list.let { info ->
            val yCoordinates = info.map { it.y }
            ymin = yCoordinates.minOrNull() ?: 0f
            ymax = yCoordinates.maxOrNull() ?: 0f
            draw_height = ymax - ymin
        }
        point_list.let { info ->
            val t = info.map { it.timestamp }
            val tmin = t.minOrNull() ?: 0
            val tmax = t.maxOrNull() ?: 0
            DRAW_DELAY_MILLIS = Math.min(((tmax - tmin).toFloat() / point_list.size / 2).toLong(),2)
        }
    }

    fun draw_handwriting() {
        handwriting_handler.post(draw_runnable)
    }

    private val draw_runnable = object : Runnable {
        override fun run() {
            invalidate()
            draw_idx++
            if (draw_idx >= point_list.size) {
                draw_idx = 0  // 重置为0，实现循环播放
                handwriting_handler.postDelayed(this, DRAW_DELAY_MILLIS * 100)
            }
            else {
                handwriting_handler.postDelayed(this, DRAW_DELAY_MILLIS)
            }
        }
    }

    fun stop_animation() {
        clear_canvas()
        handwriting_handler.removeCallbacks(draw_runnable)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (clear) {
            canvas.drawColor(Color.WHITE)
            clear = false
        }
        val view_width = width.toFloat()
        val scale = view_width / draw_width * 0.96f // 假设originalWidth是txt中的原始宽度
        offset = Math.abs(draw_height * scale - height) / 2
        val scaled_points = point_list.take(draw_idx + 1).map {
            NetworkManager.handwritten_point((it.x - xmin) * scale - (x - xmin) * 0.02f, (it.y - ymin) * scale + offset,
                it.pressure, it.timestamp, it.stroke_idx)
        }

        for (i in 0 until scaled_points.size - 1) {
            val start_point = scaled_points[i]
            val end_point = scaled_points[i + 1]
            handwriting_paint.strokeWidth = MAX_STROKE_WIDTH * Math.pow(end_point.pressure.toDouble(),1.4).toFloat()
            if (start_point.stroke_idx == end_point.stroke_idx)
                canvas.drawLine(start_point.x, start_point.y, end_point.x, end_point.y, handwriting_paint)
        }
        if (draw_idx == point_list.size) canvas.drawColor(Color.WHITE)
    }

    fun clear_canvas() {
        clear = true
    }
}
