package com.data.sign.generation

import com.data.sign.utils.GlobalSettings

object RandomNumberGenerate {
    private val digits = listOf("০","১","২","৩","৪","৫","৬","৭","৮","৯")
    private val count = 10

    fun generate(): String {
        val phone_number_len:Int = (4..12).random()
        var current_random_number = digits.random()
        var count = 0
        if(GlobalSettings.writing_mode == "finger"){count=4}
        else {count=9}
        for (i in 0 until (count)) {
            current_random_number += digits[(0 until count).random()]
        }
        return current_random_number
    }

    fun generate_random_phone_number(): String {
        var current_random_number = digits.random()
        val phone_number_len:Int = GlobalSettings.phone_number_character_num
        var count = 0
        if(GlobalSettings.writing_mode == "finger"){count=4}
        else {count=9}
        for (i in 0 until (count)) {
            current_random_number += digits.random()
        }
        return current_random_number
    }
}

//fun main() {
//    for (i in 0..20) {
//        val test = PhoneNumberGenerate.generate()
//        println(test)
//    }
//}