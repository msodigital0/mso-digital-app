package com.mso.digital.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.foundation.layout.fillMaxSize

@Composable
fun MsoApp() {
    val form = remember { FayForm() }
    var showSplash by rememberSaveable { mutableStateOf(true) }
    var screen by rememberSaveable { mutableStateOf("menu") }
    var lang by rememberSaveable { mutableStateOf("ur") }

    val direction = if (lang == "en") LayoutDirection.Ltr else LayoutDirection.Rtl

    MaterialTheme {
        CompositionLocalProvider(LocalLayoutDirection provides direction) {
            Surface(modifier = Modifier.fillMaxSize(), color = PageBackground) {
                when {
                    showSplash -> SplashScreen(onDone = { showSplash = false })
                    screen == "menu" -> MenuScreen(
                        lang = lang,
                        onOpen = { screen = it },
                        onToggleLang = { lang = if (lang == "ur") "en" else "ur" }
                    )
                    screen == "fay" || screen == "district" -> DistrictScreen(
                        form = form,
                        onBack = { screen = "menu" },
                        onNext = { screen = "details" }
                    )
                    screen == "details" -> DetailsScreen(
                        form = form,
                        onBack = { screen = "district" },
                        onNext = { screen = "agenda" }
                    )
                    screen == "agenda" -> PlaceholderScreen(
                        title = "ایجنڈا",
                        body = "یہ حصہ اگلے مرحلے میں بنے گا۔",
                        onBack = { screen = "details" }
                    )
                    else -> PlaceholderScreen(
                        title = screenTitle(screen),
                        body = screenBody(screen),
                        onBack = { screen = "menu" }
                    )
                }
            }
        }
    }
}

fun screenTitle(key: String): String = when (key) {
    "aud" -> "آڈٹ کمپوز کریں"
    "records" -> "سابقہ ریکارڈ"
    "about" -> "MSO کا تعارف"
    "fin" -> "مالیات کے ریکارڈ فارم"
    "train" -> "تربیتی امور کے ریکارڈ فارم"
    "contact" -> "رابطہ"
    else -> ""
}

fun screenBody(key: String): String = when (key) {
    "aud", "records" -> "یہ حصہ اگلے مرحلے میں مکمل ہوگا۔"
    "about", "fin", "train", "contact" -> "اس کا متن بعد میں شامل کیا جائے گا۔"
    else -> ""
}
