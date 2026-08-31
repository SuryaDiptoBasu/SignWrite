package com.data.sign.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import com.data.sign.R
import com.data.sign.utils.NetworkManager
import com.data.sign.utils.GlobalSettings
import kotlinx.android.synthetic.main.activity_imitate.*

class StartImitateActivity: BaseActivity() {
    private var cur_usr_name: String? = null
    private var cur_imitated_usr_name: String? = null
    private var cur_imitated_usr_date: String? = null
    private var ed_for_imitated_name: EditText? = null
    private var ed_for_imitated_date: EditText? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_imitate)
        cur_usr_name = intent.getStringExtra("current_users_name")
        ed_for_imitated_name = findViewById(R.id.ed_current_imitated_user_name)
        ed_for_imitated_date = findViewById(R.id.ed_current_imitated_user_date)
        ed_for_imitated_name!!.isEnabled = false
        ed_for_imitated_date!!.isEnabled = false

        GlobalSettings.sign_max = 10
        GlobalSettings.phone_number_max = 10
        GlobalSettings.random_number_max = 10
        GlobalSettings.random_phone_number_max = 10
        GlobalSettings.writing_mode = "stylus"
    }

    fun onGetImitated(view: View) {
        if (cur_imitated_usr_name == null) {
            NetworkManager.init_context(this)
            NetworkManager.read_imitated_user_info(cur_usr_name!!, GlobalSettings.country) {
                cur_imitated_usr_name = NetworkManager.current_imitated_user
                cur_imitated_usr_date = NetworkManager.current_imitated_user_date

                GlobalSettings.imitated_user_name = cur_imitated_usr_name ?: ""
                GlobalSettings.imitated_user_date = cur_imitated_usr_date ?: ""
                if (cur_imitated_usr_name == "None") {
                    Toast.makeText(
                        applicationContext,
                        "No available imitated. Please mannually input imitated user's name",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {
                    Toast.makeText(
                        applicationContext,
                        "Fetching imitated information successfully. Please press CONTINUE",
                        Toast.LENGTH_SHORT
                    ).show()
                    ed_for_imitated_name?.setText("Please press CONTINUE to start the imitation")
                    ed_for_imitated_name?.setText(cur_imitated_usr_name)
//                    ed_for_imitated_name?.isEnabled = false
                    ed_for_imitated_date?.setHint("Please press CONTINUE to start the imitation")
//                    ed_for_imitated_date?.isEnabled = false
                }
            }
        }
    }

    //public的方法，这个是给开始页面的button用的，还可以在xml直接绑定
    fun onSignContinue(view: View): Unit {
        if (cur_imitated_usr_name == null || cur_imitated_usr_name == "") {
            val name = ed_current_imitated_user_name.text.toString()
            if (name == "") {
                Toast.makeText(applicationContext, "Please input imitated user's name", Toast.LENGTH_SHORT).show()
                return
            }
            cur_imitated_usr_name = name
            cur_imitated_usr_date = ed_current_imitated_user_date.text.toString()
            NetworkManager.current_imitated_user = cur_imitated_usr_name
            NetworkManager.current_imitated_user_date = cur_imitated_usr_date
            NetworkManager.send_imitated_name(cur_usr_name!!,cur_imitated_usr_name!!,cur_imitated_usr_date!!,GlobalSettings.country) {
                if (NetworkManager.imitated_success != "{\"message\": \"True\"}") {
                    Toast.makeText(applicationContext, NetworkManager.imitated_success, Toast.LENGTH_SHORT).show()
                }

                if (NetworkManager.imitated_success == "{\"message\": \"True\"}") {
                    GlobalSettings.imitated_user_name = cur_imitated_usr_name ?: ""
                    GlobalSettings.imitated_user_date = cur_imitated_usr_date ?: ""
                    val intent = Intent()
                    intent.setClass(this, SignForgeryActivity().javaClass)
                    //val intent:Intent = Intent(this,SignActivity::class.java)
                    intent.putExtra("current_users_name", cur_usr_name)
                    intent.putExtra("current_imitated_users_name", cur_imitated_usr_name)
                    intent.putExtra("current_imitated_users_date", cur_imitated_usr_date)
                    //setClass是利用自身跳转到另外一个页面
                    startActivity(intent)
                }
            }
        } else {
            val intent = Intent()
            intent.setClass(this, SignForgeryActivity().javaClass)
            //val intent:Intent = Intent(this,SignActivity::class.java)
            intent.putExtra("current_users_name", cur_usr_name)
            intent.putExtra("current_imitated_users_name", cur_imitated_usr_name)
            intent.putExtra("current_imitated_users_date", cur_imitated_usr_date)
            //setClass是利用自身跳转到另外一个页面
            startActivity(intent)
        }
//        println("imitated_success: $imitated_success")
//        val intent = Intent()
//        intent.setClass(this, SignForgeryActivity().javaClass)
//        //val intent:Intent = Intent(this,SignActivity::class.java)
//        intent.putExtra("current_users_name", cur_usr_name)
//        intent.putExtra("current_imitated_users_name", cur_imitated_usr_name)
//        intent.putExtra("current_imitated_users_date", cur_imitated_usr_date)
//        //setClass是利用自身跳转到另外一个页面
//        startActivity(intent)
    }

    override fun onBackPressed() {
        GlobalSettings.sign_progress_cnt = GlobalSettings.sign_max
        GlobalSettings.phone_number_progress_cnt = GlobalSettings.phone_number_max
        GlobalSettings.random_number_progress_cnt = GlobalSettings.random_number_max
        GlobalSettings.random_phone_number_progress_cnt = GlobalSettings.random_phone_number_max
    }
}
