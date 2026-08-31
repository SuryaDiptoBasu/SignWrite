package com.data.sign.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import android.widget.VideoView
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.JsonObject
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.ResponseBody
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.io.*
import java.sql.Timestamp
import java.util.Locale
import android.os.Environment
import java.io.File
import java.io.FileOutputStream
import java.io.ByteArrayOutputStream



object NetworkManager: AppCompatActivity() {
    private var app_context: Context? = null
    var png_bitmap: Bitmap? = null
    var video_bytes: ByteArray? = null
    var current_imitated_user: String? = null
    var current_imitated_user_date: String? = null
    var imitated_success: String? = null
    var password_authenticate: String? = null
    data class handwritten_point(val x: Float, val y: Float, val pressure: Float, val timestamp: Long, val stroke_idx: Int)
    var point_list = ArrayList<handwritten_point>()

    fun init_context(context: Context) {
        app_context = context.applicationContext
    }

    // server startup: python manage.py runserver 0.0.0.0:5050
    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl("http://192.168.0.104:5050")  // change to the IP address of server, format: IP:port
//        .baseUrl("http://43.158.194.154:8000")
        .addConverterFactory(ScalarsConverterFactory.create())
        .build()

    private val client_interface: ClientInterface = retrofit.create(ClientInterface::class.java)

    fun upload_file(file_path: String, relative_path: String) {
        // val file_uri = File(file_path).toUri() // Uri的格式必须是file:///开头的
        // val file_uri = Uri.fromFile(File(file_path))
        // println(file_uri)
        // val file = get_file_request_body(file_uri)
        // println(file_path)
        val file = File(file_path)
        println(file_path)
        println(relative_path)

        val request_file: RequestBody = file.asRequestBody("multipart/form-data".toMediaTypeOrNull())
        // val request_file: RequestBody = file.asRequestBody(get_media_type(file.extension))
        val request_file_body = MultipartBody.Part.createFormData("file", file.name, request_file)
        val request_path_body = MultipartBody.Part.createFormData("file_path", relative_path)

        val call = client_interface.uploadFile(request_file_body,request_path_body)
        call.enqueue(object : Callback<String> {
            override fun onResponse(call: Call<String>, response: Response<String>) {
                if (response.isSuccessful) {
                    // 在这里处理成功上传的情况
                    // Toast.makeText(app_context,"Successfully uploaded.", Toast.LENGTH_SHORT).show()
                    // TODO
                } else {
//                    Toast.makeText(app_context,"Connected but not successfully uploaded.", Toast.LENGTH_SHORT).show()
                    // TODO
                }
            }

            override fun onFailure(call: Call<String>, t: Throwable) {
                println("Failed to upload.")
                t.printStackTrace()
                Toast.makeText(app_context,"Failed to upload.", Toast.LENGTH_SHORT).show()
            }
        })
    }

    fun saveFileToDocuments(
        context: Context,
        relativePath: String,
        fileName: String,
        byteData: ByteArray
    ): Boolean {
        return try {
            val documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
            val targetDir = File(documentsDir, relativePath)

            if (!targetDir.exists()) {
                targetDir.mkdirs()
            }

            val outputFile = File(targetDir, fileName)
            val fos = FileOutputStream(outputFile)
            fos.write(byteData)
            fos.close()

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }



    fun read_png(file_path: String, callback: () -> Unit) {
        val call = client_interface.getPngData(file_path)
        call.enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                if (response.isSuccessful) {
                    val inputStream: InputStream? = response.body()?.byteStream()
                    png_bitmap = BitmapFactory.decodeStream(inputStream)
                    callback()
                    // 在这里处理从服务器获取的Bitmap
                } else {
                    print("Connected but not successfully read png.")
//                    Toast.makeText(app_context, "Connected but not successfully read png.", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                t.printStackTrace()
                println("Failed to download.")
//                Toast.makeText(app_context,"Failed to download.", Toast.LENGTH_SHORT).show()
            }
        })
    }

    fun read_imitated_user_info(cur_user_name: String, country: String, callback: () -> Unit) {
        val call: Call<ResponseBody> = client_interface.getStringFromJson(cur_user_name,country)
        call.enqueue(object : Callback<ResponseBody> { // 异步的
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                if (response.isSuccessful) {
                    try {
                        val jsonString = response.body()?.string()
                        val imitated_info = JSONObject(jsonString!!)
                        current_imitated_user = imitated_info.getString("current imitated user")
                        current_imitated_user_date = imitated_info.getString("date of imitated user")
                        callback()
                        // 从 JSON 响应中获取多个字符串
                    } catch (e: Exception) {
                        e.printStackTrace()
                        // 处理异常
                    }
                } else {
                    // 处理请求失败的情况
                    println("Connected but not successfully get user info.")
//                    Toast.makeText(app_context, "Connected but not successfully get user info.", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                // 处理请求失败的情况
                t.printStackTrace()
            }
        })
    }

    fun get_txt(file_path: String, callback: () -> Unit) {
        val call = client_interface.getText(file_path)
        call.enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                if (response.isSuccessful) {
                    point_list.clear()
                    val inputStream: InputStream? = response.body()?.byteStream()
                    val reader = BufferedReader(InputStreamReader(inputStream))
                    val lines = reader.useLines { it.toList() }
                    lines.drop(1).forEach { line ->
                        val cleanedLine = line.replace("\\s+".toRegex(), " ").trim()
                        val parts = cleanedLine.split(" ")
                        val x = parts[0].toFloat()
                        val y = parts[1].toFloat()
                        val pressure = if (GlobalSettings.writing_mode != "finger") parts[2].toFloat() else 0.5f
                        val stroke = parts[parts.size - 2].toInt()
                        val t = parts[parts.size - 1].toLong()
                        point_list.add(handwritten_point(x, y, pressure, t, stroke))
                    }
                    callback()
                } else {
                    print("Connected but not successfully read txt.")
//                    Toast.makeText(app_context, "Connected but not successfully read png.", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                t.printStackTrace()
                println("Failed to download.")
//                Toast.makeText(app_context,"Failed to download.", Toast.LENGTH_SHORT).show()
            }
        })
    }

    fun get_video(online_series_path: String, callback: () -> Unit) {
//        println("online: $online_series_path")
        val call: Call<ResponseBody> = client_interface.getVideo(online_series_path)
        call.enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                if (response.isSuccessful) {
                    // 获取视频的字节流
                    video_bytes = response.body()?.bytes()!!
                    callback()
                } else {
                    // 处理失败响应
                    println("Connected but not successfully get video.")
//                    Toast.makeText(app_context, "Connected but not successfully get video.", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                t.printStackTrace()
            }
        })
    }

    fun send_finish(cur_user_name: String, cur_imitated_user_name: String, country: String, callback: () -> Unit) {
        val call = client_interface.sendFinish(cur_user_name,cur_imitated_user_name,country)
        call.enqueue(object : Callback<String> {
            override fun onResponse(call: Call<String>, response: Response<String>) {
                if (response.isSuccessful) {
                    // 在这里处理成功上传的情况
                    // Toast.makeText(app_context,"Successfully uploaded.", Toast.LENGTH_SHORT).show()
                    // TODO
                    callback()
                } else {
                    Toast.makeText(app_context,"Connected but not successfully sent.", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<String>, t: Throwable) {
                t.printStackTrace()
                Toast.makeText(app_context,"Failed to upload.", Toast.LENGTH_SHORT).show()
            }
        })
    }

    fun send_user_name(cur_user_name: String, cur_date: String, country: String, callback: () -> Unit) {
        val call = client_interface.sendUserName(cur_user_name,cur_date,country)
        call.enqueue(object : Callback<String> {
            override fun onResponse(call: Call<String>, response: Response<String>) {
                if (response.isSuccessful) {
                    // 在这里处理成功上传的情况
                    callback()
                } else {
                    Toast.makeText(app_context,"Connected but not successfully sent.", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<String>, t: Throwable) {
                t.printStackTrace()
                Toast.makeText(app_context,"Failed to upload.", Toast.LENGTH_SHORT).show()
            }
        })
    }

    fun send_password(password: String, callback: () -> Unit) {
        val call = client_interface.sendPassword(password)
        call.enqueue(object : Callback<String> {
            override fun onResponse(call: Call<String>, response: Response<String>) {
                if (response.isSuccessful) {
                    // 在这里处理成功上传的情况
                    val jsonString = response.body()!!
                    val verify_status = JSONObject(jsonString)
                    val status = verify_status.getString("status")
                    password_authenticate = status
//                    if (status == "successful") {
//                        callback()
//                    }
//                    else {
//                        Toast.makeText(app_context,"Verify failed.",Toast.LENGTH_SHORT).show()
//                    }
                    callback()
                } else {
                    Toast.makeText(app_context,"Connected but not successfully sent.", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<String>, t: Throwable) {
                t.printStackTrace()
                Toast.makeText(app_context,"Failed to upload.", Toast.LENGTH_SHORT).show()
            }
        })
    }

    fun send_imitated_name(cur_user_name: String, cur_imitated_user_name: String,
                           cur_imitated_usr_date: String, country: String, callback: () -> Unit) {
        val call = client_interface.sendImiatedName(cur_user_name,cur_imitated_user_name,cur_imitated_usr_date,country)
        call.enqueue(object : Callback<String> {
            override fun onResponse(call: Call<String>, response: Response<String>) {
                if (response.isSuccessful) {
                    // 在这里处理成功上传的情况
                    imitated_success = response.body()!!
                    Toast.makeText(app_context,imitated_success,Toast.LENGTH_SHORT).show()
                    callback()
                } else {
                    Toast.makeText(app_context,"Connected but not successfully sent.", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<String>, t: Throwable) {
                t.printStackTrace()
                Toast.makeText(app_context,"Failed to upload.", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun get_file_request_body(uri: Uri): RequestBody? {
        val context = app_context ?: return null
        val inputStream = context.contentResolver.openInputStream(uri)
        val byteArray = inputStream?.readBytes()
        val mediaType = context.contentResolver.getType(uri)?.toMediaTypeOrNull()
        return RequestBody.create(mediaType, byteArray!!)
    }

    private fun get_media_type(extension: String): MediaType? {
        return when (extension.toLowerCase(Locale.ROOT)) {
            "txt" -> "text/plain".toMediaTypeOrNull()
            "json" -> "application/json".toMediaTypeOrNull()
            "png" -> "image/png".toMediaTypeOrNull()
            else -> null
        }
    }
}
