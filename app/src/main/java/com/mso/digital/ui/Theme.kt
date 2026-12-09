package com.mso.digital.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.mso.digital.R

val NavyBlue = Color(0xFF1E2A6E)
val PageBackground = Color(0xFFEEF1F7)
val ButtonLight = Color(0xFFDDE2F0)
val SplashBlue = Color(0xFF2A88C6)
val WarnYellow = Color(0xFFFFF3CD)

// Urdu font bundled inside the app (no internet needed)
val UrduFont = FontFamily(Font(R.font.jameel_noori))

fun fontFor(lang: String): FontFamily? = if (lang == "en") null else UrduFont

fun tr(lang: String, ur: String, en: String): String = if (lang == "en") en else ur
