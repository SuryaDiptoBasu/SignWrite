package com.data.sign.views

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.text.TextUtils
import android.util.AttributeSet
import android.util.DisplayMetrics
import android.view.View
import androidx.annotation.Nullable
import com.data.sign.R
import java.text.DecimalFormat

class WritingProgressBar @JvmOverloads constructor(
    context: Context, @Nullable attrs: AttributeSet? = null,
    defStyleAttr: Int = 0) : View(context, attrs, defStyleAttr) {

    var max = 100f //进度条最大值
        private set

    private var cur_progress = 10f //进度条当前进度值，10~100

    // 默认已完成颜色
    private val DEFAULT_FINISHED_COLOR = resources.getColor(R.color.pbar_finished_color)

    //默认未完成颜色
    private val DEFAULT_UNFINISHED_COLOR = resources.getColor(R.color.pbar_unfinished_color)
    private var reached_bar_color = 0 //已完成进度颜色
    private var unreached_bar_color = 0 //未完成进度颜色
    private var pb_rect_color = 0
    private var bar_height = 0f //进度条高度
    private var text_color = 0 //the progress text color.
    private var suffix = "%" //后缀
    private var prefix = "" //前缀
    private val unreached_rect = RectF(0f, 0f, 0f, 0f) //未完成进度条所在矩形区域
    private val reached_rect = RectF(0f, 0f, 0f, 0f) //已完成进度条所在矩形区域
    private var paint: Paint? = null // 画笔
    private var text_visibility = false
    private var radius = 0f
    private val inner_thickness = 1.5f
    var metrics = DisplayMetrics()

    init {
        init_attrs(context, attrs)
        init_painters()
    }

    @SuppressLint("CustomViewStyleable")
    private fun init_attrs(context: Context, attrs: AttributeSet?) {
        //val typedArray = context.obtainStyledAttributes(attrs, R.styleable.UpdataAPPProgressBar)
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.pbar) //最上面那个，name

        max = typedArray.getInteger(R.styleable.pbar_max,max.toInt()).toFloat()

        cur_progress = typedArray.getInteger(R.styleable.pbar_cur_progress, cur_progress.toInt()).toFloat()
        reached_bar_color = typedArray.getColor(R.styleable.pbar_reached_color, DEFAULT_FINISHED_COLOR)
        unreached_bar_color = typedArray.getColor(R.styleable.pbar_unreached_color, DEFAULT_UNFINISHED_COLOR)
        pb_rect_color = typedArray.getColor(R.styleable.pbar_pb_rect_color, DEFAULT_UNFINISHED_COLOR)
        radius = typedArray.getDimension(R.styleable.pbar_radius,0f) * 2
        text_color = typedArray.getColor(R.styleable.pbar_text_color,DEFAULT_UNFINISHED_COLOR)
        suffix = if (TextUtils.isEmpty(typedArray.getString(R.styleable.pbar_suffix))) suffix else
            typedArray.getString(R.styleable.pbar_suffix)!!
        prefix = if (TextUtils.isEmpty(typedArray.getString(R.styleable.pbar_prefix))) prefix else
            typedArray.getString(R.styleable.pbar_prefix)!!
        bar_height = typedArray.getDimension(R.styleable.pbar_height,dp2px(2f).toFloat())
        text_visibility = typedArray.getBoolean(R.styleable.pbar_text_visibility,true)
        typedArray.recycle()
    }

    private fun init_painters() {
        paint = Paint(Paint.ANTI_ALIAS_FLAG) //抗锯齿
        paint!!.isAntiAlias = true //防抖动
        paint!!.strokeCap = Paint.Cap.ROUND
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        //println("onDraw") //会自动调用onDraw
        paint!!.color = pb_rect_color
        unreached_rect.left = paddingLeft.toFloat()
        unreached_rect.top = height / 2.0f + -bar_height / 2.0f
        unreached_rect.right = (width - paddingRight).toFloat()
        unreached_rect.bottom = height / 2.0f + bar_height / 2.0f

        canvas.drawRoundRect(unreached_rect,radius,radius,paint!!)
        calculate_drawrect_without_progresstext()
        paint!!.color = unreached_bar_color
        canvas.drawRoundRect(unreached_rect, radius, radius, paint!!)
        //rx和ry是x方向上的圆角半径和y方向上的圆角半径
        paint!!.color = reached_bar_color
        canvas.drawRoundRect(reached_rect, radius, radius, paint!!)
        paint!!.color = text_color
        paint!!.textSize = bar_height * 0.6f
        var current_drawtext = DecimalFormat("#").format((get_progress() * 100 / max).toDouble())
        current_drawtext = prefix + current_drawtext + suffix
        val drawtext_width = paint!!.measureText(current_drawtext)

        if (text_visibility && get_progress() > 0 && reached_rect.right > drawtext_width) {
            canvas.drawText(current_drawtext, reached_rect.right - drawtext_width - bar_height * 0.4f,
                (height / 2.0f - (paint!!.descent() + paint!!.ascent()) / 2.0f), paint!!)
        }
        invalidate()
    }

    private fun calculate_drawrect_without_progresstext() {
        getDisplay().getRealMetrics(metrics)
        //计算边框厚度值
        val thickness = inner_thickness * metrics.density
        reached_rect.left = paddingLeft.toFloat() + thickness
        reached_rect.top = height / 2.0f - bar_height / 2.0f + thickness
        reached_rect.right = (width - paddingLeft - paddingRight) / (max * 1.0f) * get_progress() + paddingLeft - thickness
        reached_rect.bottom = height / 2.0f + bar_height / 2.0f - thickness
        unreached_rect.left = paddingLeft.toFloat() + thickness
        unreached_rect.top = height / 2.0f + -bar_height / 2.0f + thickness
        unreached_rect.right = (width - paddingRight).toFloat() - thickness
        unreached_rect.bottom = height / 2.0f + bar_height / 2.0f - thickness
    }

    fun set_progress(_progress: Float) {
        cur_progress = check_progress(_progress)
        //println("cur_progress: " + cur_progress)
        invalidate()
    }

    fun get_progress(): Float{
        return cur_progress
    }

    private fun check_progress(cur_progress: Float): Float {
        if(cur_progress < 0) return 0f
        return if (cur_progress > max) max else cur_progress
    }

    private fun dp2px(dpValue: Float): Int {
        val scale = context.resources.displayMetrics.density
        return (dpValue * scale + 0.5f).toInt()
    }
}
