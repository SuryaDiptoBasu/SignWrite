package com.data.sign.pen

/* 贝塞尔曲线工具类，绘制点的位置和宽度控制的贝塞尔曲线，主要是两个点，都包含了宽度和点的坐标 */
class Bezier {
    private val control_point = ControllerPoint() //控制点
    private val destination_point = ControllerPoint() //距离
    private val next_control_point = ControllerPoint() //下一个控制点
    private val source_point = ControllerPoint() //资源的点

    //初始化两个点，其实是调用另一个init
    fun init(last: ControllerPoint, cur: ControllerPoint) {
        //cur：当前点的信息，当前点的是根据事件获得，同时这个当前点的宽度是经过计算的得出的
        init(last.x,last.y,last.width,cur.x,cur.y,cur.width)
    }

    fun init(last_x:Float,last_y:Float,last_w:Float,cur_x:Float,cur_y:Float,cur_w:Float) {
        //设置资源点，最后的点为资源点
        source_point[last_x,last_y] = last_w
        val mid_x = get_mid(last_x,cur_x)
        val mid_y = get_mid(last_y,cur_y)
        val mid_w = get_mid(last_w,cur_w)
        //距离点为平均点
        destination_point[mid_x,mid_y] = mid_w //是因为set方法
        //控制点为当前的距离点
        control_point[get_mid(last_x,mid_x), get_mid(last_y,mid_y)] = get_mid(last_w,mid_w)
        //下个控制点为当前点
        next_control_point[cur_x,cur_y] = cur_w
    }

    fun add_node(cur: ControllerPoint) {
        add_node(cur.x,cur.y,cur.width)
    }

    // 替换旧的点，资源点变为原来的destination_point，控制点变为原来的next_control，destination
    // 取原来的next_control和当前新点的一半，而新点替代原来的next_control，成为新的next_control
    fun add_node(new_x:Float,new_y:Float,new_w: Float) {
        source_point.set(destination_point)
        control_point.set(next_control_point)//中点
        destination_point[get_mid(next_control_point.x,new_x), get_mid(next_control_point.y,new_y)] =
            get_mid(next_control_point.width,new_w)
        next_control_point[new_x,new_y] = new_w
    }

    /**
     * 结合手指抬起来的动作，告诉现在的曲线控制点也必须变化，其实在这里也不需要结合着up事件使用
     * 因为在down的事件中，所有点都会被重置，然后设置这个没有多少意义，但是可以改变下个事件的朝向改变
     * 先留着，因为后面如果需要控制整个颜色的改变的话，我的依靠这个方法，还有按压的时间的变化
     */
    fun end() {
        source_point.set(destination_point)
        val x = get_mid(next_control_point.x,source_point.x)
        val y = get_mid(next_control_point.y,source_point.y)
        val w = get_mid(next_control_point.width,source_point.width)
        control_point[x,y] = w
        destination_point.set(next_control_point)
    }

    //获取点的信息
    fun get_point(t:Double): ControllerPoint {
        val x = get_x(t).toFloat() //getX是自己写的方法
        val y = get_y(t).toFloat()
        val w = get_w(t).toFloat()
        val point = ControllerPoint()
        point[x,y] = w
        return point
    }

    //二阶曲线的控制点
    private fun get_value(p0:Double,p1:Double,p2:Double,t:Double): Double {
        val a = p2 - 2 * p1 + p0
        val b = 2 * (p1 - p0)
        return a * t * t + b * t + p0
        //t=1的时候就刚刚好变成destination point，0的时候也刚刚好是destination point
    }

    private fun get_x(t:Double):Double {
        return get_value(source_point.x.toDouble(),control_point.x.toDouble(),
            destination_point.x.toDouble(),t)
    }

    private fun get_y(t:Double):Double {
        return get_value(source_point.y.toDouble(),control_point.y.toDouble(),
            destination_point.y.toDouble(),t)
    }

    private fun get_w(t:Double):Double {
        return get_value(source_point.width.toDouble(),control_point.width.toDouble(),
            destination_point.width.toDouble(),t)
    }

    private fun get_mid(x1:Float,x2:Float):Float {
        return ((x1 + x2) / 2.0).toFloat()
    }

    private fun get_width(w0:Double,w1:Double,t:Double):Double {
        return w0 + (w1 - w0) * t
    }
}
