package com.data.sign.pen

//触摸点信息
class MotionElement(var x:Float, var y:Float,
                    //压力值，设备决定
                    var pressure:Float,
                    //绘制的工具是手指或者是笔
                    var toolType: Int
                    )
