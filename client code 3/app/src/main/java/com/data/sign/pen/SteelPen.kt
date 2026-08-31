package com.data.sign.pen

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF

class SteelPen:BasePen() { //钢笔

    override fun doPreDraw(canvas: Canvas?) {
        for (i in 1 until point_list!!.size) {
            val point = point_list!![i]
            drawToPoint(canvas!!,point,pen!!)
            cur_point = point
        }
    }

    override fun doMove(cur_distance: Double) {
        val steps: Int = 1 + cur_distance.toInt() / BasePen.Companion.STEP_FACTOR
        val step = 1.0 / steps
        var t = 0.0
        while (t < 1.0) {
            val point = bezier.get_point(t)
            point_list!!.add(point)
            t += step
        }
    }

    override fun doDraw(canvas: Canvas, point: ControllerPoint, cur_pen: Paint) {
        draw_line(canvas,cur_point!!.x.toDouble(),cur_point!!.y.toDouble(),
            cur_point!!.width.toDouble(),point.x.toDouble(),point.y.toDouble(),
            point.width.toDouble(),cur_pen)
    }

    //画线，实现笔锋效果
    private fun draw_line(canvas: Canvas,x0:Double,y0:Double,w0:Double,x1:Double,
        y1:Double,w1:Double,cur_pen:Paint) {
        //求两个数字的平方根，x方+y方再开方，这就是一个圆。x2 + y2 = 1
        val cur_distance = Math.hypot(x0 - x1,y0 - y1)
        val steps:Int
        //绘制的笔的宽度是多少就绘制多少个椭圆
        steps = if (cur_pen.strokeWidth < 6) {
            1 + (cur_distance / 2).toInt()
        } else if (cur_pen.strokeWidth > 60) {
            1 + (cur_distance / 4).toInt()
        } else {
            1 + (cur_distance / 3).toInt()
        }
        val delta_x = (x1 - x0) / steps
        val delta_y = (y1 - y0) / steps
        val delta_w = (w1 - w0) / steps
        var x = x0
        var y = y0
        var w = w0
        for (i in 0 until steps) {
            val oval = RectF() //oval椭圆，RectF是内置的
            val top = (y - w / 2.0f).toFloat()
            val left = (x - w / 4.0f).toFloat()
            val right = (x + w / 4.0f).toFloat()
            val bottom = (y + w / 2.0f).toFloat()
            oval[left,top,right] = bottom
            //最基本的实现，通过点控制线，绘制椭圆
            canvas.drawOval(oval,cur_pen) //在这里画
            x += delta_x
            y += delta_y
            w += delta_w
        }
    }
}
