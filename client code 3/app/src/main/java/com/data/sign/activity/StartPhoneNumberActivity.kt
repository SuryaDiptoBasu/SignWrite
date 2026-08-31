package com.data.sign.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import com.data.sign.R
import com.data.sign.utils.GlobalSettings
import kotlinx.android.synthetic.main.activity_real.*

class StartPhoneNumberActivity : BaseActivity() {
    private var cur_user_name: String? = null
    private var phone_number: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_real)

        cur_user_name = intent.getStringExtra("current_users_name")

        // Set dynamic hint based on GlobalSettings
        current_real_number.hint = if (GlobalSettings.privacyConsent) {
            "Please input your phone number"
        } else {
            "Please input your postal code + year of birth"
        }
    }

    fun onInputPhoneNumber(view: View) {
        phone_number = current_real_number.text.toString().trim()

        if (phone_number.isBlank()) {
            val message = if (GlobalSettings.privacyConsent) {
                "Please input your phone number"
            } else {
                "Please input your postal code + year of birth"
            }
            Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(this, PhoneNumberActivity::class.java).apply {
            putExtra("current_users_name", cur_user_name)
            putExtra("phone_number", phone_number)
        }
        startActivity(intent)
    }

    override fun onBackPressed() {
        // Disable back button
    }
}
