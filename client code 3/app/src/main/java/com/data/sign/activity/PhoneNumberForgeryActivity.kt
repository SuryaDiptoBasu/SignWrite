package com.data.sign.activity

import android.Manifest
import android.app.AlertDialog
import android.content.ContentValues
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.ImageView
import android.widget.MediaController
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.data.sign.R
import com.data.sign.utils.BitmapUtils.save_image
import java.io.File
import java.io.FileOutputStream
import com.data.sign.utils.NetworkManager
import com.data.sign.utils.DateTimeUtils
import com.data.sign.utils.TextUtils.info_text
import com.data.sign.utils.GlobalSettings
import com.data.sign.views.HandwritingBoardView
import com.data.sign.views.HandwritingDisplayView
import com.data.sign.views.ScalableVideoView
import com.data.sign.views.WritingProgressBar
import java.io.ByteArrayOutputStream

class PhoneNumberForgeryActivity: BaseActivity(), View.OnClickListener {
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
    private var genuine_img_view: ImageView? = null
    private var genuine_video_view: HandwritingDisplayView? = null
    private var cur_user_name: String? = null
    private var cur_imitated_user_name: String? = null
    private var cur_imitated_user_date: String? = null
    private lateinit var root_dynamic_dir: String
    private lateinit var root_static_dir: String
    private lateinit var relative_dynamic_dir: String
    private lateinit var relative_static_dir: String
    private lateinit var relative_dynamic_forgery_dir: String
    private lateinit var relative_static_forgery_dir: String
    private lateinit var go_lastone_view: ImageView
    private lateinit var stylus_view: ImageView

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
        genuine_img_view = findViewById(R.id.genuine_img)
        genuine_video_view = findViewById(R.id.genuine_video)
        stylus_view = findViewById(R.id.iv_stylus)
        undo_view?.setOnClickListener(this)
        redo_view?.setOnClickListener(this)
        flash_view?.setOnClickListener(this)
        clear_view?.setOnClickListener(this)
        save_view?.setOnClickListener(this)
        go_lastone_view.setOnClickListener(this)
        user_name_view?.setText(cur_user_name)
        flash_view?.setEnabled(true)
        undo_view?.setEnabled(true)
        redo_view?.setEnabled(true)
        clear_view?.setEnabled(true)
        go_lastone_view.setEnabled(true)
        text_area_view?.setText("imitated writer: $cur_imitated_user_name")
        if (GlobalSettings.writing_mode == "finger") {
            val finger_image = R.drawable.finger
            stylus_view.setImageResource(finger_image)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(if (GlobalSettings.right_handed) R.layout.activity_simulate else R.layout.activity_simulate_left)
        NetworkManager.init_context(this)
        GlobalSettings.show_tips(this, "This task is Imitating the Phone Number/Postal Code + Year")

        init_user_name()
        init_views()
        init_local_storage()
        set_progress_text()
        update_progressbar()
        jump_next()
    }

    private fun init_user_name() {
        cur_user_name = intent.getStringExtra("current_users_name")
        cur_imitated_user_name = intent.getStringExtra("current_imitated_users_name")
        cur_imitated_user_date = intent.getStringExtra("current_imitated_users_date")
        if (cur_user_name != GlobalSettings.last_user_name) {
            GlobalSettings.reset_phone_number_cnt()
        }
    }

    private fun init_local_storage() {
        relative_dynamic_dir = "${GlobalSettings.country}/${DateTimeUtils.get_date()}/$cur_user_name/${GlobalSettings.writing_mode}/phone_number_forged/dynamic"
        relative_static_dir = "${GlobalSettings.country}/${DateTimeUtils.get_date()}/$cur_user_name/${GlobalSettings.writing_mode}/phone_number_forged/static"
        relative_dynamic_forgery_dir = "${GlobalSettings.country}/$cur_imitated_user_date/$cur_imitated_user_name/${GlobalSettings.writing_mode}/phone_number/dynamic"
        relative_static_forgery_dir = "${GlobalSettings.country}/$cur_imitated_user_date/$cur_imitated_user_name/${GlobalSettings.writing_mode}/phone_number/static"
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
        label_fos.write("current imitated writer: ${cur_imitated_user_name}\n".toByteArray())
        label_fos.write("current imitated writer's date: ${cur_imitated_user_date}\n".toByteArray())
        label_fos.close()
        NetworkManager.upload_file(label_file_path,relative_dynamic_dir)
    }

    private fun check_local_storage() { /* 这里先创建文件，.png如果存在就删除了*/
        val file_path = "$root_dynamic_dir/phone_number-${GlobalSettings.phone_number_progress_cnt}.txt"
        val file = File(file_path)
        if (!file.exists()) file.createNewFile() //txt可以不用删除直接覆盖写
        val fos = FileOutputStream(file_path)
        val new_text = info_text.format("x","y","pressure","orientation","stroke","timestamp")
        fos.write(new_text.toByteArray()) //覆写
        fos.close()

        val bmp_path = "$root_static_dir/phone_number-${GlobalSettings.phone_number_progress_cnt}.png"
        val bmp_file = File(bmp_path)
        if (bmp_file.exists()) bmp_file.delete() //这里只是用来判断是否存在
    }

    override fun onClick(v: View?) {
        when(v?.id) {
            R.id.btn_flash -> { //刷新屏幕和签名
                set_genuine_img_for_forgery()
            }
            R.id.btn_save -> {
                save_phone_number()
                signwrite.clear() //这里把info bitmap 画布全都清空了
            }
//            R.id.btn_isfinger -> {
//                is_finger = !is_finger
//                signwrite.set_touch_mode(is_finger)
//                if (is_finger) {
//                    is_finger_view.setImageResource(R.drawable.pen)
//                    writing_mode_view.setText("当前书写模式：手指写 ")
//                } else {
//                    is_finger_view.setImageResource(R.drawable.finger)
//                    writing_mode_view.setText("当前书写模式：笔写 ")
//                }
//            }
            R.id.btn_go_lastone -> {
                if (0 < GlobalSettings.phone_number_progress_cnt - 1 && GlobalSettings.phone_number_progress_cnt - 1 <= 9) {
                    GlobalSettings.phone_number_progress_cnt--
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
        val save_path = "$root_dynamic_dir/phone_number-${GlobalSettings.phone_number_progress_cnt}.txt"
        val time_series = signwrite.get_info_storage
        for (each in time_series) {
            for (i in each) {
                File(save_path).appendText(i)
            }
        }
        NetworkManager.upload_file(save_path,relative_dynamic_dir)

        try {
            val contentValues = ContentValues().apply {
                put(MediaStore.Files.FileColumns.DISPLAY_NAME, "phone_number-${GlobalSettings.phone_number_progress_cnt}.txt")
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
        val save_image_path = save_image(bitmap_tosave,100, root_static_dir, "phone_number-${GlobalSettings.phone_number_progress_cnt}")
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
            fileName = "phone_number-${GlobalSettings.phone_number_progress_cnt}.png",
            byteData = byteStream.toByteArray()
        )
        if (success) {
            Toast.makeText(applicationContext, "Saved to Documents too", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(applicationContext, "Failed to save to Documents", Toast.LENGTH_SHORT).show()
        }
    }

    private fun save_phone_number() {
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

        GlobalSettings.phone_number_progress_cnt++
        update_progressbar()
        if (GlobalSettings.phone_number_progress_cnt > GlobalSettings.phone_number_max) {
            val intent = Intent(this, RandomPhoneNumberForgeryActivity::class.java)
            intent.putExtra("current_users_name", cur_user_name) //setClass是利用自身跳转到另外一个页面
            intent.putExtra("current_imitated_users_name", cur_imitated_user_name)
            intent.putExtra("current_imitated_users_date", cur_imitated_user_date)
            startActivity(intent)
        }
    }

    private fun set_progress_text() {
        progress_view!!.setText("ForgedPhoneNumber/PostalCode+Year")
    }

    private fun set_genuine_img_for_forgery() {
        val path = "$relative_static_forgery_dir/phone_number-${GlobalSettings.phone_number_progress_cnt}"
        // println(path)
        NetworkManager.read_png("$path.png") {
            genuine_img_view?.setImageBitmap(NetworkManager.png_bitmap!!)
        }
//        NetworkManager.get_video("$path.txt") {
//            val temp_file = createTempFile("temp_video", ".mp4", cacheDir)
//            temp_file.writeBytes(NetworkManager.video_bytes!!)
//            println(temp_file.absolutePath)
//            genuine_video_view?.setVideoPath(temp_file.absolutePath)
//            genuine_video_view?.setMediaController(MediaController(this))
//            genuine_video_view?.seekTo(0)
//            genuine_video_view?.requestFocus()
//            genuine_video_view?.start()
//        }
        NetworkManager.get_txt("$path.txt") {
            genuine_video_view?.set_point_list(NetworkManager.point_list)
            genuine_video_view?.draw_handwriting()
        }
    }

    fun update_progressbar() {
        val cur_progress_len = (GlobalSettings.phone_number_progress_cnt - 1).toFloat() / GlobalSettings.phone_number_max * writing_progress.max
        writing_progress.set_progress(cur_progress_len)
        set_progress_text()
        set_genuine_img_for_forgery()
    }

    fun jump_next() {
        if (GlobalSettings.phone_number_progress_cnt > GlobalSettings.phone_number_max) {
            val click_listener = DialogInterface.OnClickListener { _, which ->
                when(which) {
                    DialogInterface.BUTTON_POSITIVE -> {
                        val intent = Intent(this, RandomPhoneNumberActivity::class.java)
                        intent.putExtra("current_users_name", cur_user_name) //setClass是利用自身跳转到另外一个页面
                        intent.putExtra("current_imitated_users_name", cur_imitated_user_name)
                        intent.putExtra("current_imitated_users_date", cur_imitated_user_date)
                        startActivity(intent)
                    }
                    // DialogInterface.BUTTON_NEGATIVE -> {}
                }
            }
            val builder = AlertDialog.Builder(this).apply {
                setTitle("Tips")
                setTitle("Task of this stage finished")
                setCancelable(false)
            }
            builder.setPositiveButton("Next task",click_listener)
            // builder.setNegativeButton("Cancel",click_listener)
            builder.show()
        }
    }

    override fun onRestart() {
        super.onRestart()
        jump_next()
    }
}
