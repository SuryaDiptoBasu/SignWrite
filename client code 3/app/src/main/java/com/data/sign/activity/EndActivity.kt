package com.data.sign.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import com.data.sign.R
import com.data.sign.utils.GlobalSettings
import com.data.sign.utils.NetworkManager

class EndActivity : BaseActivity() {
    private var cur_user_name: String? = null
    private var cur_imitated_user_name: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cur_user_name = intent.getStringExtra("current_users_name")
        cur_imitated_user_name = intent.getStringExtra("current_imitated_users_name")
        setContentView(R.layout.activity_end)
    }

    fun End(view: View) {
        GlobalSettings.last_user_name = cur_user_name!!

        NetworkManager.send_finish(
            cur_user_name!!,
            cur_imitated_user_name!!,
            GlobalSettings.country
        ) {
            Toast.makeText(applicationContext, "State sent to server", Toast.LENGTH_SHORT).show()

            // ✅ Reset global state
            GlobalSettings.sign_progress_cnt = 1
            GlobalSettings.phone_number_progress_cnt = 1
            GlobalSettings.random_number_progress_cnt = 1
            GlobalSettings.random_phone_number_progress_cnt = 1
            GlobalSettings.random_number_list.clear()
            GlobalSettings.imitated_user_name = ""
            GlobalSettings.imitated_user_date = ""
            GlobalSettings.writing_mode = "stylus"

            // ✅ Restart app from MainActivity with correct context and flags
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }
    }

    override fun onBackPressed() {
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
        finish()
    }
}
