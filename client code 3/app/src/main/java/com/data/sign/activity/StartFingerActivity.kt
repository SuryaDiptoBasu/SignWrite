package com.data.sign.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import com.data.sign.R
import com.data.sign.utils.GlobalSettings

class StartFingerActivity: BaseActivity() {
    private var cur_usr_name: String? = null
    private var stylus = false
    private var tv_info: TextView? = null
    private var btn_continue: Button? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_finger)
        cur_usr_name = intent.getStringExtra("current_users_name")
        tv_info = findViewById(R.id.tv_info)
        btn_continue = findViewById(R.id.btn_continue)
        GlobalSettings.sign_max = 5
        GlobalSettings.phone_number_max = 5
        GlobalSettings.random_number_max = 5
        GlobalSettings.random_phone_number_max = 5
        GlobalSettings.writing_mode = "finger"

        btn_continue?.setOnClickListener { view ->
            val intent = Intent()
            intent.setClass(this, SignActivity().javaClass)
            intent.putExtra("current_users_name", cur_usr_name)
            //setClass是利用自身跳转到另外一个页面
            startActivity(intent)
        }
    }

    override fun onBackPressed() {
    }
}
