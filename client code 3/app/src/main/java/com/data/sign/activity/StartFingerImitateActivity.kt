package com.data.sign.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import com.data.sign.R
import com.data.sign.utils.GlobalSettings

class StartFingerImitateActivity: BaseActivity() {
    private var cur_usr_name: String? = null
    private var cur_imitated_user_name: String? = null
    private var cur_imitated_user_date: String? = null
    private var tv_info: TextView? = null
    private var btn_continue: Button? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_finger)

        cur_usr_name = intent.getStringExtra("current_users_name")

        // Fallback to GlobalSettings if intent extras are missing
        cur_imitated_user_name = intent.getStringExtra("current_imitated_users_name") ?: GlobalSettings.imitated_user_name
        cur_imitated_user_date = intent.getStringExtra("current_imitated_users_date") ?: GlobalSettings.imitated_user_date

        // Safety: update GlobalSettings again in case it wasn't populated earlier
        GlobalSettings.imitated_user_name = cur_imitated_user_name ?: ""
        GlobalSettings.imitated_user_date = cur_imitated_user_date ?: ""

        tv_info = findViewById(R.id.tv_info)
        btn_continue = findViewById(R.id.btn_continue)

        GlobalSettings.sign_max = 5
        GlobalSettings.phone_number_max = 5
        GlobalSettings.random_number_max = 5
        GlobalSettings.random_phone_number_max = 5
        GlobalSettings.writing_mode = "finger"

        tv_info?.text = "Now you will enter the finger mode for imitation"

        btn_continue?.setOnClickListener {
            val intent = Intent(this, SignForgeryActivity::class.java).apply {
                putExtra("current_users_name", cur_usr_name)
                putExtra("current_imitated_users_name", cur_imitated_user_name)
                putExtra("current_imitated_users_date", cur_imitated_user_date)
            }
            startActivity(intent)
        }
    }


    override fun onBackPressed() {
    }
}
