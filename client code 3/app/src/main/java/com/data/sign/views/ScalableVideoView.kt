package com.data.sign.views

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.util.AttributeSet
import android.widget.VideoView
import kotlin.math.min

class ScalableVideoView : VideoView {

    private var mVideoWidth: Int = 0
    private var mVideoHeight: Int = 0

    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr)

    init {
        // 初始化 VideoView
        initialize()
    }

    private fun initialize() {
        setOnPreparedListener(object : MediaPlayer.OnPreparedListener {
            override fun onPrepared(mp: MediaPlayer) {
                // 计算视频的宽高比例来修改 ScalableVideoView 的大小
                calculate(mp.videoWidth, mp.videoHeight)
                // 准备好自动播放
                mp.isLooping = true
                start()
            }
        })
    }

    private fun calculate(videoWidth: Int, videoHeight: Int) {
        var videoViewWidth = width // 659
//        var videoViewHeight = height // 640
        // videoWidth: 872, videoHeight: 400, rate: 400/872
        val rate = videoWidth.toFloat() / videoHeight.toFloat()
        val newHeight = rate * videoViewWidth
        set_width_height(videoViewWidth,newHeight.toInt())
    }

    fun setVideoPath(path: String, width: Int, height: Int) {
        super.setVideoPath(path)
        set_width_height(width, height)
    }

    fun setVideoURI(uri: Uri, width: Int, height: Int) {
        super.setVideoURI(uri)
        set_width_height(width, height)
    }

    private fun set_width_height(new_width: Int,new_height: Int) {
        val lp = layoutParams
        lp.width = new_width
        lp.height = new_height
        layoutParams = lp
    }
}