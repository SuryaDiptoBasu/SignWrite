package com.data.sign.utils

import android.annotation.SuppressLint
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date

object DateTimeUtils {
    fun get_date(): String {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1 // 月份从0开始计算，需要加1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val date = "$year-$month-$day"
        return date
    }

    @SuppressLint("SimpleDateFormat")
    fun check_date(begin_date_str:String):Pair<Boolean,Int> { //检查是否21天以上
        val sdf = SimpleDateFormat("yyyy-MM-dd") //mm不行，非得MM
        val begin_date = sdf.parse(begin_date_str)
        val end_date = sdf.parse(sdf.format(Date()))
        val begin_calendar = Calendar.getInstance()
        val end_calendar = Calendar.getInstance()
        begin_calendar.setTime(begin_date!!)
        end_calendar.setTime(end_date!!)
        val begin_days = begin_calendar.get(Calendar.DAY_OF_YEAR) //在今年的第几天
        val end_days = end_calendar.get(Calendar.DAY_OF_YEAR)
        val begin_year = begin_calendar.get(Calendar.YEAR)
        val end_year = begin_calendar.get(Calendar.YEAR)
        var days = 0
        if(end_year == begin_year) {
            days = end_days - begin_days
        } else  {
            var time_interval  = 0
            for (i in begin_year until end_year) {
                time_interval += if(i % 4 == 0 && i % 100 != 0 || i % 400 == 0) { 366 } else { 365 }
            }
            days = time_interval + end_days - begin_days
        }
        var more = false
        println(days > 21)
        println(days)
//        if (days >= 21) more = true
        more = true
        return Pair(more,days)
    }
}