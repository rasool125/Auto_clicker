package com.example.autoclicker.Commons.Domain.Utils

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.autoclicker.R

val fontFamily = FontFamily(
    Font(R.font.lato_regular, FontWeight.Thin),
    Font(R.font.lato_black, FontWeight.Black),
    Font(R.font.lato_bold, FontWeight.Bold)
)


const val ACTION_SHOW_FLOATING_VIEWS = "SHOW_FLOATING_VIEWS"
const val ACTION_CLEAR_FLOATING_VIEWS = "CLEAR_FLOATING_VIEWS"

const val SERVICE_BUTTON_CLICK_KEY= "SERVICE_BUTTON_CLICK_KEY"
const val ACTION_SAVE = "ACTION_SAVE"
const val ACTION_SETTING = "ACTION_SETTING"

const val ACTION_CLOSE = "ACTION_CLOSE"

const val KEY_BROADCAST_RECEIVER = "KEY_BROADCAST_RECEIVER"