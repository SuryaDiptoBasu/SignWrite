package com.data.sign.pen

import android.graphics.Canvas
import android.graphics.Paint
import android.view.MotionEvent
import com.data.sign.pen.PenConfig.DIS_VELOCITY_CAL_FACTOR
import java.util.ArrayList

abstract class BasePen {
    protected var point_list: ArrayList<ControllerPoint>? = ArrayList()
    protected var last_point = ControllerPoint(0.0f,0.0f)
    protected var pen: Paint? = null

    //笔的宽度信息
    private var base_width = 0.0
    private var last_velocity = 0.0 //应该是最后的速度
    private var last_width = 0.0
    protected var bezier = Bezier()
    protected var cur_point: ControllerPoint? = null
    private val info_text: String = "%12s %12s %12s %15s %12s %15s\n"

    fun setPaint(paint: Paint) {
        pen = paint
        base_width = paint.strokeWidth.toDouble()
    }

    fun draw(canvas: Canvas?) {
        pen!!.style = Paint.Style.FILL
        //集合内的点少，不画了，0个点不画
        if (point_list == null || point_list!!.size < 1) {
            return
        }
        cur_point = point_list!![0]
        doPreDraw(canvas)
    }

    private var last_id = 0 //记录最先/最后的手指id
    fun onTouchEvent(event: MotionEvent,canvas: Canvas?, info_sublist: ArrayList<String>,stroke_idx: Int):Boolean {
        //event会被下一次事件重用，这里必须生成新的，否则会出问题
        val action = event.action and event.actionMasked
        //大坑之一：要跟这个MASK做与运算才能监听ACTION_POINTER_DOWN
        /*
        * 相同点：
        * 都表示此次MotionEvent的事件类型-手指按下/移动/抬起
        * 不同点：
        * action 无法直接识别第二根手指的按下与抬起，而 actionMasked 可以。action 的类型有
        * 按下、移动、抬起，而 actionMasked 有额外两种类型：
        * ACTION_POINTER_DOWN - “已经有手指按着了，又按下了新手指”
        * ACTION_POINTER_UP - “手指抬起了，但仍有其它手指按着”
        * 使用建议：
        * action比actionMasked少了多指识别，适合"检测点击位置"、"记录按下时间"这种只涉及按下抬起的动作。
        * 对于单指拖拽动作要确保用户只用一根手指，不会出现类似“按下第二根手指后抬起第一根手指，继续拖拽”
        * 这种临时多指的动作，否则位置会跳。
        * actionMasked比action更全面，无论处理简单拖拽还是复杂的多指事件都适用。
        * */
        val event2 = MotionEvent.obtain(event)

        val history_size = event2.historySize
        if (history_size == 0) {
            val new_text = info_text.format(event2.getX(),event2.getY(),event2.getPressure(),event2.getOrientation(),
                stroke_idx,event2.eventTime)
            // println("get: "+new_text)
            info_sublist.add(new_text)
        }
        else {
            for (i in 0 until event2.historySize) {
                val x = event2.getHistoricalX(i)
                val y = event2.getHistoricalY(i)
                val p = event2.getHistoricalPressure(i)
                val t = event2.getHistoricalEventTime(i)
                val o = event2.getHistoricalOrientation(i)
                val new_text = info_text.format(x,y,p,o,stroke_idx,t)
                // println("hist: "+new_text)
                info_sublist.add(new_text)
            }
            val new_text = info_text.format(event2.getX(),event2.getY(),event2.getPressure(),event2.getOrientation(),
                stroke_idx,event2.eventTime)
            // println("get: "+new_text)
            info_sublist.add(new_text)
        }

        when (action) {
            MotionEvent.ACTION_DOWN -> { //第一个点按下
                last_id = event2.getPointerId(0) //根据触点的index获取对应的id
                onDown(createMotionElement(event2),canvas) //重载的方法
                return true
            }
            MotionEvent.ACTION_POINTER_DOWN -> { //有非主要的点按下，就是第二个点
                last_id = 0
                last_velocity = 0.0
                last_point = ControllerPoint(event2.getX(event2.actionIndex),event2.getY(event2.actionIndex))
                //这个是第二个点的动作index
            }
            MotionEvent.ACTION_MOVE -> {
                if (last_id != event2.getPointerId(event2.actionIndex)) {
                    return true
                }
                onMove(createMotionElement(event2),canvas)
                return true
            }
            MotionEvent.ACTION_POINTER_UP -> { //第二个点抬起
                onUp(createMotionElement(event2),canvas)
                return true
            }
            MotionEvent.ACTION_UP -> {
                last_id = event2.getPointerId(0)
                onUp(createMotionElement(event2),canvas)
                return true
            }
            else -> {
            }
        }
        return false
    }

    //按下的事件
    fun onDown(mElement: MotionElement,canvas: Canvas?) {
        if (pen == null) {
            throw NullPointerException("pen不能为null")
        }
        if (getNewPen(pen) != null) {
            var _pen = getNewPen(pen)
            pen = _pen
            _pen = null
        }
        point_list!!.clear() //先清空所有点，重新记录
        //记录down的控制点信息
        val _cur_point = ControllerPoint(mElement.x,mElement.y)
        last_width = 0.7 * base_width
        //down下的点的宽度
        _cur_point.width = last_width.toFloat()
        last_velocity = 0.0
        //记录当前点
        last_point = _cur_point
    }

    protected fun getNewPen(paint: Paint?): Paint? {
        return null
    }

    //笔移动事件
    fun onMove(mElement: MotionElement,canvas: Canvas?) {
        val _cur_point = ControllerPoint(mElement.x,mElement.y)
        val delta_x = _cur_point.x - last_point.x.toDouble()
        val delta_y = _cur_point.y - last_point.y.toDouble()
        //delta_x,delta_y的平方根，滑动得越快，delta_x+delta_y值越大，这个越大则cur_distance也越大
        val cur_distance = Math.hypot(delta_x,delta_y) //就是平方根
        //求出的这个值越小，画的点或者是绘制的椭圆就越多；值越大的话就画得越少，笔就越细，宽度越小
        val cur_velocity = cur_distance * DIS_VELOCITY_CAL_FACTOR
        val cur_width:Double
        //现在点的集合少，必须得改变宽度，每次点击down的时候，触发这个事件
        if (point_list!!.size < 2) { //onMove添加点
            cur_width = calc_new_width(cur_velocity,last_velocity,cur_distance,1.7,last_width)
            _cur_point.width = cur_width.toFloat()
            bezier.init(last_point,_cur_point)
        } else {
            last_velocity = cur_velocity
            cur_width = calc_new_width(cur_velocity,last_velocity,cur_distance,1.7,last_width)
            _cur_point.width = cur_width.toFloat()
            bezier.add_node(_cur_point)
        }
        //每次移动的这里就赋新的值，相当于记录新的信息
        last_width = cur_width
        doMove(cur_distance)
        last_point = _cur_point
    }

    //手指抬起的事件
    fun onUp(mElement: MotionElement,canvas: Canvas?) {
        if (point_list!!.size == 0) //没点就返回
            return
        cur_point = ControllerPoint(mElement.x,mElement.y)
        val delta_x = cur_point!!.x - last_point.x.toDouble()
        val delta_y = cur_point!!.y - last_point.y.toDouble()
        val cur_distance = Math.hypot(delta_x,delta_y)
        cur_point!!.width = 0.0f
        bezier.add_node(cur_point!!)
        val steps = 1 + cur_distance.toInt() / STEP_FACTOR
        val step = 1.0 / steps
        run {
            var t = 0.0
            while (t < 1.0) {
                val point = bezier.get_point(t)
                point_list!!.add(point)
                t += step
            }
        }
        bezier.end()
        var t = 0.0
        while (t < 1.0) {
            val point = bezier.get_point(t)
            point_list!!.add(point)
            t += step
        }
        draw(canvas)
        clear()
    }

    //计算新的宽度信息
    fun calc_new_width(cur_vel:Double, last_vel:Double, cur_dis:Double,
                       factor: Double,last_w:Double):Double {
        val cal_vel = cur_vel * 0.6 + last_vel * (1 - 0.6)
        val vfac = Math.log(factor * 2.0f) * -cal_vel
        return base_width * Math.exp(vfac)
    }

    //创建触摸点信息
    fun createMotionElement(motionEvent: MotionEvent):MotionElement {
        return MotionElement(motionEvent.getX(0),motionEvent.getY(0),
            motionEvent.pressure,motionEvent.getToolType(0))
    }

    //清楚缓存的触摸点
    fun clear() {
        point_list!!.clear()
    }

    //绘制，当现在的点和触摸点的位置相同的时候不用去绘制，画就是这里画的
    protected fun drawToPoint(canvas: Canvas, point: ControllerPoint, cur_pen: Paint) {
        if (cur_point!!.x == point.x && cur_point!!.y == point.y)
            return
        doDraw(canvas,point,cur_pen)
    }

    //判断笔是否为空
    val is_null_paint:Boolean
        get() = pen == null

    //移动的时候的方法，是子类继承实现的
    protected abstract fun doMove(cur_distance:Double)

    //绘制方法，子类实现
    protected abstract fun doDraw(canvas: Canvas, point: ControllerPoint, cur_pen: Paint)

    //onDraw之前的操作
    protected abstract fun doPreDraw(canvas: Canvas?) //定义成抽象类或抽象函数的目的，就是为了在子类中实现抽象类或抽象函数

    companion object {
        //绘制计算的次数，数值越小计算的次数越多
        const val STEP_FACTOR = 10
    }
}