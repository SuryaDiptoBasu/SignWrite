package com.data.sign.utils

import org.json.JSONArray
import java.io.File
import java.io.FileOutputStream

object TextUtils {
    val info_text: String = "%12s %12s %12s %15s %12s %15s\n"

    fun save_labels(list: ArrayList<String>, file_path: String) {
        val jsonArray = JSONArray(list) // 将ArrayList转换为JSONArray
        val jsonString = jsonArray.toString() // 将JSONArray转换为字符串
        val file = File(file_path)
        val fileOutputStream = FileOutputStream(file) // 创建文件输出流
        fileOutputStream.write(jsonString.toByteArray()) // 将字符串写入文件
        fileOutputStream.close() // 关闭文件输出流
    }
}