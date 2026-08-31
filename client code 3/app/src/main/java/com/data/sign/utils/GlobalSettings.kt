package com.data.sign.utils

import android.app.AlertDialog
import android.content.Context
import com.data.sign.R

object GlobalSettings {
    var sign_progress_cnt = 1
    var phone_number_progress_cnt = 1
    var postal_code_progress_cnt = 1
    var random_number_progress_cnt = 1
    var random_phone_number_progress_cnt = 1
    var phone_number_character_num = 1
    var postal_code_character_num = 1
    var phone_number: String = ""
    var postal_code: String = ""
    var random_phone_number: String = ""
    var writing_mode: String = "stylus"
    var last_user_name: String = ""
    var text_progress_cnt = 0
    var right_handed = true
    var country = "India"
    var gender = ""
    var career = ""
    var education = ""
    var privacyConsent: Boolean = false
    var age = ""
    var imitated_user_name = ""
    var imitated_user_date = ""
    var password = ""
    var user_exist = false
    var sign_max = 10
    var phone_number_max = 10
    var postal_code_max = 10
    var random_number_max = 10
    var random_phone_number_max = 10
    var random_number_list = ArrayList<String>()
    var round_num = "First-round"

    fun reset_sign_cnt() {
        sign_progress_cnt = 1
    }

    fun reset_phone_number_cnt() {
        phone_number_progress_cnt = 1
    }

    fun reset_postal_code_cnt() {
        postal_code_progress_cnt = 1
    }

    fun reset_random_number_cnt() {
        random_number_progress_cnt = 1
    }

    fun reset_random_phone_number_cnt() {
        random_phone_number_progress_cnt = 1
    }

    fun reset_text_cnt() {
        text_progress_cnt = 1
    }

    fun reset_all() {
        sign_progress_cnt = 1
        phone_number_progress_cnt = 1
        postal_code_progress_cnt = 1
        random_number_progress_cnt = 1
        random_phone_number_progress_cnt = 1
        phone_number_character_num = 1
        phone_number = ""
        postal_code = ""
        random_phone_number = ""
        writing_mode = "stylus"
        last_user_name = ""
        text_progress_cnt = 0
        sign_max = 10
        phone_number_max = 10
        postal_code_max = 10
        random_number_max = 10
        random_phone_number_max = 10
    }

    fun show_tips(context: Context, message: String) {
        val builder = AlertDialog.Builder(context).apply {
            setIcon(R.drawable.attention)
            setTitle("Attention!!")
            setMessage(message)
            setCancelable(false)
        }
        builder.setPositiveButton("Ok",null)
        builder.show()
    }
}