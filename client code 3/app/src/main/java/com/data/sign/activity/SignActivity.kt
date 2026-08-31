package com.data.sign.activity

import android.Manifest
import android.app.AlertDialog
import android.content.ContentValues
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.provider.Settings
import android.view.MotionEvent
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.data.sign.utils.BitmapUtils.save_image
import java.io.File
import java.io.FileOutputStream
import com.data.sign.utils.NetworkManager
import com.data.sign.utils.DateTimeUtils
import com.data.sign.R
import com.data.sign.utils.GlobalSettings
import com.data.sign.utils.UserRecord
import com.data.sign.views.HandwritingBoardView
import com.data.sign.views.WritingProgressBar
import java.io.ByteArrayOutputStream

class SignActivity: BaseActivity(), View.OnClickListener {
    private lateinit var signwrite: HandwritingBoardView
    private lateinit var writing_progress: WritingProgressBar
    private var undo_view: ImageView? = null
    private var redo_view: ImageView? = null
    private var flash_view: ImageView? = null
    private var clear_view: ImageView? = null //按钮
    private var save_view: ImageView? = null
    private var text_area_view: TextView? = null
    private var user_name_view: TextView? = null
    private var progress_view: TextView? = null
    private var cur_user_name: String? = null
    private lateinit var root_dynamic_dir: String
    private lateinit var root_static_dir: String
    private lateinit var relative_dynamic_dir: String
    private lateinit var relative_static_dir: String
    private lateinit var go_lastone_view: ImageView
    private lateinit var stylus_view: ImageView

    private val info_text: String = "%12s %12s %12s %15s %12s %15s\n"

    private fun init_views() {
        progress_view = findViewById(R.id.tv_progress)
        user_name_view = findViewById(R.id.tv_name)
        text_area_view = findViewById(R.id.text_area)
        undo_view = findViewById(R.id.btn_undo)
        flash_view = findViewById(R.id.btn_flash)
        clear_view = findViewById(R.id.btn_clear)
        save_view = findViewById(R.id.btn_save)
        signwrite = findViewById(R.id.sign_interface)
        writing_progress = findViewById(R.id.writing_pbar)
        go_lastone_view = findViewById(R.id.btn_go_lastone)
        stylus_view = findViewById(R.id.iv_stylus)
        undo_view?.setOnClickListener(this)
        redo_view?.setOnClickListener(this)
        flash_view?.setOnClickListener(this)
        clear_view?.setOnClickListener(this)
        save_view?.setOnClickListener(this)
        go_lastone_view.setOnClickListener(this)
        user_name_view?.setText(cur_user_name)
        flash_view?.setEnabled(false)
        undo_view?.setEnabled(true)
        redo_view?.setEnabled(true)
        clear_view?.setEnabled(true)
        go_lastone_view.setEnabled(true)
        if (GlobalSettings.writing_mode == "finger") {
            val finger_image = R.drawable.finger
            stylus_view.setImageResource(finger_image)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign)
        NetworkManager.init_context(this)
        if(GlobalSettings.privacyConsent) {
            GlobalSettings.show_tips(this, "This task is Signing Your Signature")
        }
        else {
            GlobalSettings.show_tips(this, "This task is Writing Your First Name")
        }
        init_user_name()
        init_views()
        init_local_storage()
        set_progress_text()
        update_progressbar()
        jump_next()
    }

    private fun init_user_name() {
        cur_user_name = intent.getStringExtra("current_users_name")
        if (cur_user_name != GlobalSettings.last_user_name) {
            GlobalSettings.reset_sign_cnt()
        }
    }

    private fun init_local_storage() {
        relative_dynamic_dir = "${GlobalSettings.country}/${DateTimeUtils.get_date()}/$cur_user_name/${GlobalSettings.writing_mode}/signature/dynamic"
        relative_static_dir = "${GlobalSettings.country}/${DateTimeUtils.get_date()}/$cur_user_name/${GlobalSettings.writing_mode}/signature/static"
        root_dynamic_dir = "${getExternalFilesDir(null).toString()}/$relative_dynamic_dir"
        root_static_dir = "${getExternalFilesDir(null).toString()}/$relative_static_dir"

        var save_dir = File(root_dynamic_dir)
        if (!save_dir.exists()) {
            save_dir.mkdirs() //mkdir()只能创建一层目录，mkdirs可以有多层
        } //必须要先把所有目录都创建了，才能下来继续
        save_dir = File(root_static_dir)
        if (!save_dir.exists()) {
            save_dir.mkdirs() //mkdir()只能创建一层目录，mkdirs可以有多层
        }

        val label_file_path = "$root_dynamic_dir/label.txt"
        val label_file = File(label_file_path)
        if (!label_file.exists()) label_file.createNewFile()
        val label_fos = FileOutputStream(label_file)
        label_fos.write("current writer: ${cur_user_name}\n".toByteArray())
        label_fos.write("password: ${GlobalSettings.password}\n".toByteArray())
        label_fos.write("country: ${GlobalSettings.country}\n".toByteArray())
        label_fos.write("age: ${GlobalSettings.age}\n".toByteArray())
        label_fos.write("gender: ${GlobalSettings.gender}\n".toByteArray())
        label_fos.write("career: ${GlobalSettings.career}\n".toByteArray())
        label_fos.write("education level: ${GlobalSettings.education}\n".toByteArray())
        label_fos.write("right-handed: ${GlobalSettings.right_handed}\n".toByteArray())
        label_fos.close()
        NetworkManager.upload_file(label_file_path,relative_dynamic_dir)

        val tmp_path = "${getExternalFilesDir(null).toString()}/${GlobalSettings.country}/${DateTimeUtils.get_date()}/$cur_user_name/device.txt"
        val device_file = File(tmp_path)
        if (!device_file.exists()) device_file.createNewFile()
        val device_fos = FileOutputStream(device_file)
        device_fos.write("current device manufacturer: ${Build.MANUFACTURER}\n".toByteArray())
        device_fos.write("current device model: ${Build.MODEL}\n".toByteArray())
        device_fos.write("current device Android version: ${Build.VERSION.RELEASE}\n".toByteArray())
        device_fos.write("current device sdk: ${Build.VERSION.SDK_INT}\n".toByteArray())
        device_fos.write("current device name: ${Build.DEVICE}\n".toByteArray())
        device_fos.write("current device product: ${Build.PRODUCT}\n".toByteArray())
        device_fos.write("current device hardware: ${Build.HARDWARE}\n".toByteArray())
        device_fos.write("current device serial: ${Build.SERIAL}\n".toByteArray())
        device_fos.write("current device IsPad: ${resources.configuration.isLayoutSizeAtLeast(
            Configuration.SCREENLAYOUT_SIZE_XLARGE)}\n".toByteArray())
        device_fos.write("current device resolution: ${resources.displayMetrics}\n".toByteArray())
        device_fos.close()
        NetworkManager.upload_file(tmp_path,"${GlobalSettings.country}/${DateTimeUtils.get_date()}/$cur_user_name")
    }

    private fun check_local_storage() { /* 这里先创建文件，.png如果存在就删除了*/
        val file_path = "$root_dynamic_dir/signature-${GlobalSettings.sign_progress_cnt}.txt"
        val file = File(file_path)
        if (!file.exists()) file.createNewFile() //txt可以不用删除直接覆盖写
        val fos = FileOutputStream(file_path)
        val new_text = info_text.format("x","y","pressure","orientation","stroke","timestamp")
        fos.write(new_text.toByteArray()) //覆写
        fos.close()

        val bmp_path = "$root_static_dir/signature-${GlobalSettings.sign_progress_cnt}.png"
        val bmp_file = File(bmp_path)
        if (bmp_file.exists()) bmp_file.delete() //这里只是用来判断是否存在
    }

    override fun onClick(v: View?) {
        when(v?.id) {
            R.id.btn_flash -> { //刷新屏幕和签名
                signwrite.clear()
            }
            R.id.btn_save -> {
                save_signature()
                signwrite.clear() //这里把info bitmap 画布全都清空了
            }
            R.id.btn_go_lastone -> {
                if (0 < GlobalSettings.sign_progress_cnt - 1 && GlobalSettings.sign_progress_cnt - 1 <= 9) {
                    GlobalSettings.sign_progress_cnt--
                    update_progressbar()
                }
                else return
                signwrite.clear()
            }
            R.id.btn_clear -> { //清空重画
                signwrite.clear()
            }
            R.id.btn_undo -> { //撤销上一步
                signwrite.undo()
            }
        }
    }

    override fun onBackPressed() {
    }

    private fun save_time_series() {
        val save_path = "$root_dynamic_dir/signature-${GlobalSettings.sign_progress_cnt}.txt"
        val time_series = signwrite.get_info_storage
        for (each in time_series) {
            for (i in each) {
                File(save_path).appendText(i)
            }
        }
        NetworkManager.upload_file(save_path,relative_dynamic_dir)

        try {
            val contentValues = ContentValues().apply {
                put(MediaStore.Files.FileColumns.DISPLAY_NAME, "signature-${GlobalSettings.sign_progress_cnt}.txt")
                put(MediaStore.Files.FileColumns.MIME_TYPE, "text/plain")
                put(MediaStore.Files.FileColumns.RELATIVE_PATH, "Documents/$relative_dynamic_dir")
            }

            val resolver = contentResolver
            val uri = resolver.insert(MediaStore.Files.getContentUri("external"), contentValues)

            uri?.let {
                resolver.openOutputStream(it)?.use { outputStream ->
                    for (each in time_series) {
                        for (i in each) {
                            outputStream.write(i.toByteArray())
                        }
                    }
                }
                Toast.makeText(this, "Saved .txt to Documents folder", Toast.LENGTH_SHORT).show()
            } ?: run {
                Toast.makeText(this, "Failed to save .txt to Documents", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Exception saving .txt in Documents", Toast.LENGTH_SHORT).show()
        }
    }

    private fun save_image() {
        val bitmap_tosave = signwrite.bitmap
        val save_image_path = save_image(bitmap_tosave,100, root_static_dir, "signature-${GlobalSettings.sign_progress_cnt}")
        if (save_image_path == null || bitmap_tosave == null) {
            Toast.makeText(applicationContext,"Save failed",Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(applicationContext,"Save successfully",Toast.LENGTH_SHORT).show()
            NetworkManager.upload_file(save_image_path,relative_static_dir)
        }

        val byteStream = ByteArrayOutputStream()
        bitmap_tosave?.compress(Bitmap.CompressFormat.PNG, 100, byteStream)
        val success = NetworkManager.saveFileToDocuments(
            context = this,
            relativePath = relative_static_dir,
            fileName = "signature-${GlobalSettings.sign_progress_cnt}.png",
            byteData = byteStream.toByteArray()
        )
        if (success) {
            Toast.makeText(applicationContext, "Saved to Documents too", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(applicationContext, "Failed to save to Documents", Toast.LENGTH_SHORT).show()
        }
    }

    private fun save_signature() {
        if (signwrite.bitmap == null) {
            Toast.makeText(applicationContext,"Nothing written",Toast.LENGTH_SHORT).show()
            return
        }
        //先检查是否有存储权限
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(
                Manifest.permission.WRITE_EXTERNAL_STORAGE),1)
        }

        check_local_storage()
        try {
            save_image()
            save_time_series()
        } catch (e:Exception) {
            e.printStackTrace()
        }

        GlobalSettings.sign_progress_cnt++
        update_progressbar()
        if (GlobalSettings.sign_progress_cnt > GlobalSettings.sign_max) {
            if (GlobalSettings.writing_mode == "finger") {
                val intent = Intent(this, PhoneNumberActivity::class.java)
                intent.putExtra("current_users_name", cur_user_name) //setClass是利用自身跳转到另外一个页面
                intent.putExtra("phone_number", GlobalSettings.phone_number)
                startActivity(intent)
            } else {
                if (GlobalSettings.user_exist) {
                    val intent = Intent(this, PhoneNumberActivity::class.java)
                    val existing_phone_number = UserRecord.content[cur_user_name]!![1]
                    intent.putExtra("current_users_name", cur_user_name) //setClass是利用自身跳转到另外一个页面
                    intent.putExtra("phone_number", existing_phone_number)
                    startActivity(intent)
                }
                else {
                    val intent = Intent(this, StartPhoneNumberActivity::class.java)
                    intent.putExtra("current_users_name", cur_user_name) //setClass是利用自身跳转到另外一个页面
                    startActivity(intent)
                }
            }
        }
    }

    private fun set_progress_text() {
        // val str = "当前进度（1/5）：签名（${ProgressCnts.sign_progress_cnt}/${ProgressCnts.sign_max}）"
        if(GlobalSettings.privacyConsent){
            progress_view!!.setText("Signature")
        }
        else{
            progress_view!!.setText("First Name")
        }
        text_area_view!!.setText(cur_user_name)
    }

    fun update_progressbar() {
        val cur_progress_len = (GlobalSettings.sign_progress_cnt - 1).toFloat() / GlobalSettings.sign_max * writing_progress.max
        writing_progress.set_progress(cur_progress_len)
        set_progress_text()
    }

    fun jump_next() {
//        println("in user existing judge: ${GlobalSettings.user_exist}")
        if (GlobalSettings.sign_progress_cnt > GlobalSettings.sign_max) {
            val click_listener = DialogInterface.OnClickListener { _, which ->
                when(which) {
                    DialogInterface.BUTTON_POSITIVE -> {
                        if (GlobalSettings.writing_mode == "finger") {
                            val intent = Intent(this, PhoneNumberActivity::class.java)
                            intent.putExtra("current_users_name", cur_user_name) //setClass是利用自身跳转到另外一个页面
                            intent.putExtra("phone_number", GlobalSettings.phone_number)
                            startActivity(intent)
                        } else {
                            if (GlobalSettings.user_exist) {
//                                println("in the user existing")
                                val intent = Intent(this, PhoneNumberActivity::class.java)
                                val existing_phone_number = UserRecord.content[cur_user_name]!![1]
                                intent.putExtra("current_users_name", cur_user_name) //setClass是利用自身跳转到另外一个页面
                                intent.putExtra("phone_number", existing_phone_number)
                                startActivity(intent)
                            }
                            else {
//                                println("out of the user existing")
                                val intent = Intent(this, StartPhoneNumberActivity::class.java)
                                intent.putExtra("current_users_name", cur_user_name) //setClass是利用自身跳转到另外一个页面
                                startActivity(intent)
                            }
                        }
                    }
                }
            }
            val builder = AlertDialog.Builder(this).apply {
                setTitle("Tips")
                setMessage("Task of this stage finished")
                setCancelable(false)
            }
            builder.setPositiveButton("Next task",click_listener)
//            builder.setNegativeButton("Cancel",click_listener)
            builder.show()
        }
    }

    override fun onRestart() {
        super.onRestart()
        jump_next()
    }

    /*
    override fun onResume() {//在Home键和旋转之后调用的是onPause，回来是onResume
        println("on Resume\n")
        super.onResume()
        cur_user_name = my_outState?.getString("cur_user_name")
        cur_gen_sign = my_outState?.getString("cur_gen_sign")
        root_dir = my_outState?.getString("root_dir")
        is_finger = my_outState?.getBoolean("is_finger") == true
        //ProgressCnts.set_sign_cnt(my_outState?.getInt("sign_progress_cnt")!!)
        init()
        val str:String = "当前进度（1/5）：签名（" + ProgressCnts.sign_progress_cnt.toString() + "/" + ProgressCnts.sign_max.toString() + "）"
        progress_view!!.setText(str)
    }

    override fun onPause() {//companion object就是静态类
        println("on Pause\n")
        super.onPause()
        if(my_outState != null) {
            my_outState!!.clear()
            my_outState = null
        }
        my_outState = Bundle()
        my_outState!!.putString("cur_user_name",cur_user_name)
        my_outState!!.putString("cur_gen_sign",cur_gen_sign)
        my_outState!!.putString("root_dir",root_dir)
        my_outState!!.putBoolean("is_finger",is_finger)
        my_outState!!.putInt("sign_progress_cnt",ProgressCnts.sign_progress_cnt)
    }

    override fun onSaveInstanceState(outState: Bundle, outPersistentState: PersistableBundle) {
        println("on Save\n")
        super.onSaveInstanceState(outState, outPersistentState)
        outState.putString("cur_user_name",cur_user_name)
        outState.putString("cur_gen_sign",cur_gen_sign)
        outState.putString("root_dir",root_dir)
        outState.putBoolean("is_finger",is_finger)
        outState.putInt("sign_progress_cnt",ProgressCnts.sign_progress_cnt)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        println("on Restore\n")
        super.onRestoreInstanceState(savedInstanceState)
        cur_user_name = my_outState?.getString("cur_user_name")
        cur_gen_sign = my_outState?.getStr ing("cur_gen_sign")
        root_dir = my_outState?.getString("root_dir")
        is_finger = my_outState?.getBoolean("is_finger") == true
        ProgressCnts.set_sign_cnt(my_outState?.getInt("sign_progress_cnt")!!)
        init()
        val str:String = "当前进度（1/5）：签名（" + ProgressCnts.sign_progress_cnt.toString() + "/" + ProgressCnts.sign_max.toString() + "）"
        progress_view!!.setText(str)
    }
     */
}
