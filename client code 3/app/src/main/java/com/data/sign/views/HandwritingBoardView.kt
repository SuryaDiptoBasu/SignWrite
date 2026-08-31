package com.data.sign.views

import android.content.Context
import android.graphics.*
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.data.sign.pen.BasePen
import com.data.sign.pen.SteelPen
import com.data.sign.utils.GlobalSettings
import com.data.sign.utils.NetworkManager
import kotlin.math.max

class HandwritingBoardView:View {
    private var pen: Paint? = null //基础画笔
    private var strokebrush_pen: BasePen? = null //笔锋渲染的笔
    private var stroke_width = 0
    private var can_undo = false //是否可以undo
    private var canvas:Canvas? = null
    private var sbitmap:Bitmap? = null //保存每次绘制出来的图
        private set
        get() {
            return field
        }

    private var bitmap_storage:MutableList<Bitmap> = ArrayList()
    private var cur_index:Int = -1
    private var is_finger:Boolean = false
    var info_storage = ArrayList<ArrayList<String>>()
    var info_sublist = ArrayList<String>() //info_storage的元素全是sublist

    var pen_color:Int = Color.BLACK
        set(value) {
            // get set方法的介绍https://blog.csdn.net/c1392851600/article/details/80933130
            if (pen != null){
                pen!!.color = value
            }
            field = value
        }
    var background_color:Int = Color.TRANSPARENT //背景透明

    constructor(context: Context):super(context) { // 次构造函数
        init()
    }
    constructor(context: Context,attrs:AttributeSet):super(context,attrs) {
        init()
    }
    constructor(context: Context,attrs: AttributeSet,defStyleAttr:Int):super(context,attrs,defStyleAttr) {
        init()
    }

    //android:screenOrientation="landscape"是限制此页面横屏显示
    private fun init() {
        strokebrush_pen = SteelPen()
        init_pen()
        is_finger = GlobalSettings.writing_mode == "finger"
    }

    //dp转为像素px
    fun dp2px(context: Context,dp_val:Float): Int {
        val scale = context.resources.displayMetrics.density
        return (dp_val * scale + 0.5f).toInt()
    }

    private fun init_pen() {
        stroke_width = dp2px(context,6f)
        pen = Paint()
        pen!!.isAntiAlias = true //抗锯齿
        pen!!.style = Paint.Style.STROKE
        pen!!.strokeJoin = Paint.Join.ROUND //设置外边缘,stroke是描边的意思
        pen!!.strokeCap = Paint.Cap.ROUND //形状
        pen!!.strokeWidth = stroke_width.toFloat()
        pen!!.color = pen_color
        pen!!.strokeMiter = 1.0f
        strokebrush_pen!!.setPaint(pen!!)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        sbitmap = Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888)
        canvas = Canvas(sbitmap!!) //保存每一次绘制出来的图形
        canvas!!.drawColor(background_color)
    }

    override fun onDraw(c: Canvas?) {
        super.onDraw(c)
        c!!.drawColor(background_color)
        c.drawBitmap(sbitmap!!,0f,0f,pen!!) //将前面已经画过的显示出来
        //Canvas是在一个Bitmap上画图，所以他现在就是把位图画到画布上
        strokebrush_pen!!.draw(c)
        //测试证明，是引用传值
    }

    fun set_touch_mode(_is_finger:Boolean = false) {
        is_finger = _is_finger
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        //val start = System.currentTimeMillis()
        val tool_type = event.getToolType(event.actionIndex)
//        if (tool_type == MotionEvent.TOOL_TYPE_FINGER)
//            return false
        if (!is_finger) { // 笔写
            if (tool_type == MotionEvent.TOOL_TYPE_FINGER)
                return false
        } else {
            if (tool_type != MotionEvent.TOOL_TYPE_FINGER)
                return false
        }
        strokebrush_pen!!.onTouchEvent(event,canvas,info_sublist,info_storage.size)
//        val new_text = info_text.format(event.getX(),event.getY(),event.getPressure(), System.currentTimeMillis())
//        info_sublist.add(new_text)
        //File(savepath).appendText(new_text)
        when(event.action) {
            MotionEvent.ACTION_MOVE -> {
                invalidate()
            }
            MotionEvent.ACTION_UP -> { //松开前的最后一个点
                touch_up()
                invalidate()
            }
        }
        //val end = System.currentTimeMillis()
        //println(1.0 / ((end - start) / 1000.0))
        return true
        //return super.onTouchEvent(event)
    }

    private fun touch_up() {
        if (cur_index < 0) { //这个时候就空白一片了，就不应该存储之前的图了，清掉他，不然按上一步回到之前会很奇怪
            bitmap_storage.clear()
            info_storage.clear()
        }
        val temp_bitmap = Bitmap.createBitmap(sbitmap!!,0,0,sbitmap!!.width,sbitmap!!.height,null,true)
        bitmap_storage.add(temp_bitmap) //就是在这里多了个createBitmap的操作
        info_storage.add(info_sublist)
        //info_sublist.clear() //add完之后要clear，不然就会重复添加
        val new_info_sublist = ArrayList<String>() //830update，不能clear，这东西是引用，一clear全盘清空
        info_sublist = new_info_sublist
        cur_index = bitmap_storage.size - 1
        can_undo = true
    }

    //undo
    fun undo() {
        if (cur_index >= 1 && can_undo) {
            canvas!!.drawColor(background_color,PorterDuff.Mode.CLEAR)
            bitmap_storage.removeAt(cur_index) //必须得删掉，830update
            info_storage.removeAt(cur_index) //加入sublist，830update，保证这两个是同步更新的
            cur_index--
            val cur_bitmap = bitmap_storage[cur_index]
            println("undo current index: " + cur_index)
            val pixels = IntArray(cur_bitmap.width * cur_bitmap.height) //保存所有像素
            cur_bitmap.getPixels(pixels,0,cur_bitmap.width,0,0,cur_bitmap.width,cur_bitmap.height)
            sbitmap!!.setPixels(pixels,0,cur_bitmap.width,0,0,cur_bitmap.width,cur_bitmap.height)
            canvas!!.setBitmap(sbitmap)
        } else if (cur_index <= 0 && can_undo){
            canvas!!.drawColor(background_color,PorterDuff.Mode.CLEAR)
            cur_index--
            can_undo = false //只能清一次
        }
        invalidate()
    }

    //重画，清空
    fun clear() {
        bitmap_storage.clear()
        info_storage.clear()
        canvas!!.drawColor(background_color,PorterDuff.Mode.CLEAR)
        cur_index = -1 //你写了东西上去的画，cur_index就会加，如果不变回来-1就会炸裂
        invalidate()
    }

    val bitmap: Bitmap?
        get() = if (cur_index < 0) null else bitmap_storage[cur_index]

    val get_info_storage: ArrayList<ArrayList<String>>
        get() = info_storage
}
