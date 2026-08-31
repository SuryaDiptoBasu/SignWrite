package com.data.sign.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.util.DisplayMetrics
import androidx.appcompat.widget.AppCompatTextView
import com.data.sign.R

class RoundedTextView : AppCompatTextView {
    var mPaint: Paint? = null
    var mRect: RectF? = null
    var mColor = 0
    var mSize = 0f
    var mDensity = 0f
    var mThickness = 1.5f
    var mMetric = DisplayMetrics()

    constructor(context: Context) : super(context) {
        init(context, null)
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        init(context, attrs)
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        init(context, attrs)
    }

    fun init(context: Context, attrs: AttributeSet?) {
        mPaint = Paint()
        mRect = RectF()
        if (attrs != null) {
            //获取自定义属性（注意属性的命名方式）
            val a = context.obtainStyledAttributes(attrs, R.styleable.RoundedTextView)
            mColor = a.getColor(R.styleable.RoundedTextView_rect_color, Color.BLUE)
            mSize = a.getDimension(R.styleable.RoundedTextView_tv_radius, 5f)
            a.recycle()
        }
    }

    override fun onDraw(canvas: Canvas) {
        //获取当前手机设备的像素密度
        getDisplay().getRealMetrics(mMetric)
        mDensity = mMetric.density
        //计算边框厚度值
        val thickness = mThickness * mDensity

        //获取控件的宽高
        val w: Int = getWidth()
        val h: Int = getHeight()

        //设置抗锯齿，否则锯齿会很明显
        mPaint!!.isAntiAlias = true

        //绘制外圆角矩形
        mPaint!!.color = mColor
        mRect!!.left = 0f
        mRect!!.top = 0f
        mRect!!.right = w.toFloat()
        mRect!!.bottom = h.toFloat()
        canvas.drawRoundRect(mRect!!, mSize * mDensity, mSize * mDensity, mPaint!!)
        //绘制内圆角矩形(白色)
        mPaint!!.color = Color.WHITE
        mRect!!.left = thickness
        mRect!!.top = thickness
        mRect!!.right = w - thickness
        mRect!!.bottom = h - thickness
        //计算圆角值
        val r: Float = if (mSize - 1 > 0) (mSize - 1) * mDensity else 0f
        canvas.drawRoundRect(mRect!!, r, r, mPaint!!)

        //绘制文本文字，还走原来的逻辑
        super.onDraw(canvas)
    }
}