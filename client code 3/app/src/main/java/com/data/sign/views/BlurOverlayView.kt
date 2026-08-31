package com.data.sign.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.animation.ObjectAnimator
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.Gravity.CENTER
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RelativeLayout
import androidx.annotation.RequiresApi
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderEffectBlur
import eightbitlab.com.blurview.RenderScriptBlur

class BlurOverlayView : RelativeLayout {

    private lateinit var iv_logo: ImageView
    private lateinit var blurView: BlurView
    private lateinit var blur_view_surface: BlurView

    @RequiresApi(31)
    constructor(context: Context) : super(context) {
        init()
    }

    @RequiresApi(31)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        init()
    }

    @RequiresApi(31)
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        init()
    }

//    @RequiresApi(31)
//    private fun init() {
//        setBackgroundColor(Color.TRANSPARENT)
//        blurView = BlurView(context)
//        blurView.setupWith(this,RenderEffectBlur())
//        var params = LayoutParams(resources.displayMetrics.widthPixels / 4, resources.displayMetrics.widthPixels / 4)
//        params.addRule(CENTER_VERTICAL)
//        blurView.layoutParams = params
//        blurView.clipToOutline = true
//        blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
//        blurView.setOverlayColor(Color.parseColor("#20000000"))
//        blurView.setBlurRadius(10f) // 调整毛玻璃半径
//        addView(blurView)
//
//        val containerLayout = FrameLayout(context)
//        params = LayoutParams(resources.displayMetrics.widthPixels / 4, resources.displayMetrics.widthPixels / 4)
//        blurView.addView(containerLayout, params)
//
//        // 创建 ImageView，并设置在 FrameLayout 中央
//        iv_logo = ImageView(context)
//        params = LayoutParams(resources.displayMetrics.widthPixels / 7, resources.displayMetrics.widthPixels / 7)
//        params.addRule(ABOVE)
//        containerLayout.addView(iv_logo, params)
//
//        val frameLayoutParams = iv_logo.layoutParams as FrameLayout.LayoutParams
//        frameLayoutParams.gravity = CENTER
//        iv_logo.layoutParams = frameLayoutParams
//
//        // 设置毛玻璃窗口圆角
//        val blurShape = GradientDrawable()
//        blurShape.cornerRadius = 40f
//        blurView.background = blurShape
//
//        blur_view_surface = BlurView(context)
//        blur_view_surface.setupWith(this,RenderEffectBlur())
//        params = LayoutParams(resources.displayMetrics.widthPixels / 4, resources.displayMetrics.widthPixels / 4)
//        params.addRule(CENTER_VERTICAL)
//        blur_view_surface.layoutParams = params
//        blur_view_surface.clipToOutline = true
//        blur_view_surface.outlineProvider = ViewOutlineProvider.BACKGROUND
//        blur_view_surface.setOverlayColor(Color.parseColor("#20000000"))
//        blur_view_surface.setBlurRadius(10f) // 调整毛玻璃半径
//        addView(blur_view_surface)
//        blur_view_surface.background = blurShape
//
////         添加 ImageView
////        iv_logo = ImageView(context)
////        params = LayoutParams(resources.displayMetrics.widthPixels / 5, resources.displayMetrics.heightPixels / 5)
////        params.addRule(CENTER_VERTICAL)
////        iv_logo.layoutParams = params
////        iv_logo.scaleType = ImageView.ScaleType.FIT_CENTER
////        addView(iv_logo)
//    }

    @RequiresApi(31)
    private fun init() {
        setBackgroundColor(Color.TRANSPARENT)
        // 创建外层 FrameLayout
        val outerLayout = FrameLayout(context)
        var params = LayoutParams(resources.displayMetrics.widthPixels / 4, resources.displayMetrics.widthPixels / 4)
        params.addRule(CENTER_VERTICAL)
        outerLayout.layoutParams = params
        addView(outerLayout)

        // 创建毛玻璃窗口
        val blurView = BlurView(context)
        blurView.setupWith(outerLayout, RenderEffectBlur())
        params = LayoutParams(resources.displayMetrics.widthPixels / 4, resources.displayMetrics.widthPixels / 4)
        params.addRule(CENTER_VERTICAL)
        blurView.layoutParams = params

        blurView.setOverlayColor(Color.parseColor("#20000000"))
        blurView.setBlurRadius(10f) // 调整毛玻璃半径
        blurView.clipToOutline = true // 允许裁剪为圆角
        blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
        outerLayout.addView(blurView)

        val containerLayout = FrameLayout(context)
        params = LayoutParams(resources.displayMetrics.widthPixels / 4, resources.displayMetrics.widthPixels / 4)
        outerLayout.addView(containerLayout, params)

        // 创建 ImageView，并设置在 FrameLayout 中央
        iv_logo = ImageView(context)
        params = LayoutParams(resources.displayMetrics.widthPixels / 6, resources.displayMetrics.widthPixels / 6)
        params.addRule(ABOVE)
        containerLayout.addView(iv_logo, params)

        val frameLayoutParams = iv_logo.layoutParams as FrameLayout.LayoutParams
        frameLayoutParams.gravity = CENTER
        iv_logo.layoutParams = frameLayoutParams

        val blurShape = GradientDrawable()
        blurShape.cornerRadius = 40f
        blurView.background = blurShape

//        val containerLayout = FrameLayout(context)
//        params = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
//        params.addRule(CENTER)
//
//        iv_logo = ImageView(context)
//        params = LayoutParams(resources.displayMetrics.widthPixels / 6, resources.displayMetrics.widthPixels / 6)
//        params.addRule(CENTER)
//        containerLayout.addView(iv_logo, params)
//
//        val frameLayoutParams = iv_logo.layoutParams as FrameLayout.LayoutParams
//        frameLayoutParams.gravity = CENTER
//        iv_logo.layoutParams = frameLayoutParams
////        frameLayoutParams.gravity = CENTER
////        iv_logo.scaleType = ImageView.ScaleType.FIT_CENTER
//        outerLayout.addView(containerLayout, params)
    }

    fun setImageResource(resId: Int) {
        iv_logo.setImageResource(resId)
        val blurScript = RenderScriptBlur(context)
    }

    fun play_animation() {
        val screenWidth = resources.displayMetrics.widthPixels
        // 创建从左侧滑入的动画
        val slideInAnimator = ObjectAnimator.ofFloat(this, "translationX", -screenWidth.toFloat(), screenWidth.toFloat() / 7.5f)
        slideInAnimator.duration = 500 // 调整动画持续时间
        slideInAnimator.interpolator = DecelerateInterpolator() // 调整动画插值器
        slideInAnimator.start()
    }
}
