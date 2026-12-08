package com.mso.digital.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

@Composable
fun MsoApp() {
    var screen by rememberSaveable { mutableStateOf("menu") }
    var lang by rememberSaveable { mutableStateOf("ur") }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = PageBackground) {
            if (screen == "menu") {
                MenuScreen(
                    lang = lang,
                    onOpen = { screen = it },
                    onToggleLang = { lang = if (lang == "ur") "en" else "ur" }
                )
            } else {
                PlaceholderScreen(
                    title = screenTitle(screen),
                    body = screenBody(screen),
                    onBack = { screen = "menu" }
                )
            }
        }
    }
}

fun screenTitle(key: String): String = when (key) {
    "fay" -> "فیصلہ جات کمپوز کریں"
    "aud" -> "آڈٹ کمپوز کریں"
    "records" -> "سابقہ ریکارڈ"
    "about" -> "MSO کا تعارف"
    "fin" -> "مالیات کے ریکارڈ فارم"
    "train" -> "تربیتی امور کے ریکارڈ فارم"
    "contact" -> "رابطہ"
    else -> ""
}

fun screenBody(key: String): String = when (key) {
    "fay", "aud", "records" -> "یہ حصہ اگلے مرحلے میں مکمل ہوگا۔"
    "about", "fin", "train", "contact" -> "اس کا متن بعد میں شامل کیا جائے گا۔"
    else -> ""
}
