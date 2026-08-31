package com.data.sign.utils
import com.google.gson.JsonObject
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.*

interface ClientInterface {
    @Multipart
    @POST("/upload-file/") // 必须和django的urls的path（有include函数那个）的文件夹名字一样
    fun uploadFile(@Part file: MultipartBody.Part, @Part file_path: MultipartBody.Part): Call<String>

    @GET("/get-image/")
    fun getPngData(@Query("file_path") file_path: String): Call<ResponseBody>

    @GET("/get-imitated/")  // 这里的路径需要与 Django 服务器端的 URL 配置一致
    fun getStringFromJson(@Query("cur_user_name") cur_user_name: String,
                          @Query("country") country: String): Call<ResponseBody>

    @GET("/get-txt/")
    fun getText(@Query("file_path") file_path: String): Call<ResponseBody>

    @FormUrlEncoded
    @POST("/send-user-name/") // 必须和django的urls的path（有include函数那个）的文件夹名字一样
    fun sendUserName(@Field("cur_user_name") cur_user_name: String,
                     @Field("cur_date") cur_date: String,
                     @Field("country") country: String): Call<String>

    @FormUrlEncoded
    @POST("/send-password/") // 必须和django的urls的path（有include函数那个）的文件夹名字一样
    fun sendPassword(@Field("password") password: String): Call<String>

    @FormUrlEncoded
    @POST("/send-imitated-name/") // 必须和django的urls的path（有include函数那个）的文件夹名字一样
    fun sendImiatedName(@Field("cur_user_name") cur_user_name: String,
                        @Field("cur_imitated_user_name") cur_imitated_user_name: String,
                        @Field("cur_imitated_user_date") cur_imitated_user_date: String,
                        @Field("country") country: String): Call<String>

    @GET("/get-video/")
    fun getVideo(@Query("video_path") video_path: String): Call<ResponseBody>

    @FormUrlEncoded
    @POST("/send-finish/") // 必须和django的urls的path（有include函数那个）的文件夹名字一样
    fun sendFinish(@Field("cur_user_name") cur_user_name: String,
                   @Field("cur_imitated_user_name") cur_imitated_user_name: String,
                   @Field("country") country: String): Call<String>
}
