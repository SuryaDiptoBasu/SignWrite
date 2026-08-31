package com.data.sign.pen

//每个点的控制，宽度，坐标
class ControllerPoint {
    var x:Float = 0f
    var y:Float = 0f
    var width = 0f

    constructor() {}

    constructor(_x:Float,_y:Float) {
        this.x = _x
        this.y = _y
    }

    operator fun set(_x: Float,_y: Float,_w:Float) {
        this.x = _x
        this.y = _y
        this.width = _w
    }

    fun set(point: ControllerPoint) { //重载=？？
        this.x = point.x
        this.y = point.y
        this.width = point.width
    }
}