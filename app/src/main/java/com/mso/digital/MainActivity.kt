package com.mso.digital

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.mso.digital.ui.MsoApp
import com.mso.digital.ui.Store
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Store.init(applicationContext)

        val currentLang = resources.configuration.locales[0]?.language
            ?: Locale.getDefault().language
        val direction = if (currentLang.startsWith("ur", ignoreCase = true)) {
            LayoutDirection.Rtl
        } else {
            LayoutDirection.Ltr
        }

        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                MsoApp()
            }
        }
    }
}
