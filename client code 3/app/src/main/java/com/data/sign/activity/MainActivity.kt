package com.data.sign.activity

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.data.sign.R
import com.data.sign.utils.DateTimeUtils
import com.data.sign.utils.GlobalSettings
import com.data.sign.utils.NetworkManager
import com.data.sign.utils.UserRecord
import kotlinx.android.synthetic.main.activity_main.*

class MainActivity : AppCompatActivity() {
    private val SIGN_REQUEST: Int = 1000
    private var cur_usr_name: String? = null
    private var spinner_hand: Spinner? = null
    private var spinner_gender: Spinner? = null
    private var spinner_country: Spinner? = null
    private var spinner_edu: Spinner? = null
    private var spinner_privacy: Spinner? = null
    private var card_view: CardView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.hide(WindowInsets.Type.navigationBars())
        } else {
            window.addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS)
        }

        spinner_hand = findViewById(R.id.spinner_hand)
        var adapter = ArrayAdapter.createFromResource(this, R.array.spinner_hand_items, android.R.layout.simple_spinner_item)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner_hand?.adapter = adapter
        spinner_hand?.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View, position: Int, id: Long) {
                val item = parent.getItemAtPosition(position).toString()
                GlobalSettings.right_handed = item != "Left/左手"
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                GlobalSettings.right_handed = true
            }
        }

        spinner_country = findViewById(R.id.spinner_country)
        adapter = ArrayAdapter.createFromResource(this, R.array.spinner_country_items, android.R.layout.simple_spinner_item)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner_country?.adapter = adapter
        spinner_country?.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View, position: Int, id: Long) {
                val item = parent.getItemAtPosition(position).toString()
                GlobalSettings.country = when (item) {
                    "Australia" -> "Australia"
                    "China/中国" -> "China"
                    "India" -> "India"
                    "England" -> "England"
                    "Japan" -> "Japan"
                    "Spain" -> "Spain"
                    else -> "India"
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                GlobalSettings.country = "China"
            }
        }
        spinner_country?.setSelection(1)

        spinner_gender = findViewById(R.id.spinner_gender)
        adapter = ArrayAdapter.createFromResource(this, R.array.spinner_gender_items, android.R.layout.simple_spinner_item)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner_gender?.adapter = adapter
        spinner_gender?.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View, position: Int, id: Long) {
                val item = parent.getItemAtPosition(position).toString()
                GlobalSettings.gender = if (item == "Female/女性") "Female" else "Male"
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                GlobalSettings.gender = "Male"
            }
        }

        spinner_edu = findViewById(R.id.spinner_education)
        adapter = ArrayAdapter.createFromResource(this, R.array.spinner_edu_items, android.R.layout.simple_spinner_item)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner_edu?.adapter = adapter
        spinner_edu?.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View, position: Int, id: Long) {
                val item = parent.getItemAtPosition(position).toString()
                GlobalSettings.education = when (item) {
                    "Primary/小学" -> "Primary"
                    "Junior/初中" -> "Junior"
                    "Senior/高中" -> "Senior"
                    "Bachelor/本科" -> "Bachelor"
                    "Master/硕士" -> "Master"
                    "Doctoral/博士" -> "Doctoral"
                    "PostDoctoral/博士后" -> "PostDoctoral"
                    else -> "Bachelor"
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                GlobalSettings.education = "Bachelor"
            }
        }

        spinner_privacy = findViewById(R.id.spinner_privacy)
        val privacyAdapter = ArrayAdapter.createFromResource(this, R.array.spinner_privacy_items, android.R.layout.simple_spinner_item)
        privacyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner_privacy?.adapter = privacyAdapter
        spinner_privacy?.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val item = parent.getItemAtPosition(position).toString()
                GlobalSettings.privacyConsent = item == "Yes"
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                GlobalSettings.privacyConsent = false
            }
        }


        blurOverlayView.setImageResource(R.drawable.logo)
        blurOverlayView.play_animation()

        card_view = findViewById(R.id.card_view)!!
        val screenWidth = resources.displayMetrics.widthPixels
        val slideInAnimator = ObjectAnimator.ofFloat(card_view, "translationX", screenWidth.toFloat(), 0f)
        slideInAnimator.duration = 500
        slideInAnimator.interpolator = DecelerateInterpolator()
        slideInAnimator.start()
    }

    fun onSign(view: View) {
        val name = current_user_name.text.toString()
        if (name.isEmpty()) {
            Toast.makeText(applicationContext, "Please input your name first", Toast.LENGTH_SHORT).show()
            return
        }
        if (ed_age.text.toString().isEmpty() || ed_career.text.toString().isEmpty()) {
            Toast.makeText(applicationContext, "Please input complete information", Toast.LENGTH_SHORT).show()
            return
        }

        cur_usr_name = name
        GlobalSettings.user_exist = cur_usr_name in UserRecord.content.keys

        if (!GlobalSettings.country.contains(GlobalSettings.round_num))
            GlobalSettings.country = "${GlobalSettings.country}/${GlobalSettings.round_num}"

        if (GlobalSettings.last_user_name == cur_usr_name) {
            Toast.makeText(applicationContext, "The data from this user has been collected", Toast.LENGTH_SHORT).show()
            return
        }

        GlobalSettings.age = ed_age.text.toString()
        GlobalSettings.career = ed_career.text.toString()
        GlobalSettings.password = ed_password.text.toString()
        GlobalSettings.reset_all()

        NetworkManager.send_password(GlobalSettings.password) {
            if (NetworkManager.password_authenticate == "successful") {
                NetworkManager.send_user_name(cur_usr_name!!, DateTimeUtils.get_date(), GlobalSettings.country) {}
                val intent = Intent()
                intent.setClass(this, StartImitateActivity().javaClass)
                intent.putExtra("current_users_name", cur_usr_name)
                startActivityForResult(intent, SIGN_REQUEST)
            } else {
                Toast.makeText(applicationContext, "Verify failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        Toast.makeText(applicationContext, "All writing finished", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        finish()
    }
}
