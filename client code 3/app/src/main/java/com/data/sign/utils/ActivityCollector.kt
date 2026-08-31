package com.data.sign.utils

import android.app.Activity

object ActivityCollector {
    private val activities = ArrayList<Activity>()

    fun addActivity(activity: Activity) {
        activities.add(activity)
    }

    fun removeActivity(activity: Activity) {
        activities.remove(activity)
    }

    fun finishAll() {
        for (act in activities) {
            if (!act.isFinishing) //如果过程中有其他操作销毁他，就不用专门调用finish来销毁他
                act.finish()
        }
        activities.clear()
    }
}