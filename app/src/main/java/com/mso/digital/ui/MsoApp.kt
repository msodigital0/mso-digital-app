package com.mso.digital.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import android.widget.Toast

@Composable
fun MsoApp() {
    var splash by rememberSaveable { mutableStateOf(true) }
    var stackStr by rememberSaveable { mutableStateOf("menu") }
    var lang by rememberSaveable { mutableStateOf("ur") }

    val direction = if (lang == "en") LayoutDirection.Ltr else LayoutDirection.Rtl
    MaterialTheme {
        CompositionLocalProvider(LocalLayoutDirection provides direction) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding(),
            color = PageBackground
        ) {
            if (splash) {
                SplashScreen(onDone = { splash = false })
            } else {
                AppBody(
                    stackStr = stackStr,
                    setStack = { stackStr = it },
                    lang = lang,
                    onToggleLang = { lang = if (lang == "ur") "en" else "ur" }
                )
            }
        }
        }
    }
}

@Composable
private fun AppBody(
    stackStr: String,
    setStack: (String) -> Unit,
    lang: String,
    onToggleLang: () -> Unit
) {
    val ctx = LocalContext.current
    val parts = stackStr.split("|")
    val screen = parts.last()
    var askNew by remember { mutableStateOf(false) }

    fun push(k: String) {
        setStack(stackStr + "|" + k)
    }

    fun pop() {
        setStack(if (parts.size > 1) parts.dropLast(1).joinToString("|") else "menu")
    }

    BackHandler(enabled = parts.size > 1) { pop() }

    if (screen == "menu") {
        MenuScreen(
            lang = lang,
            onOpen = { key -> if (key == "new") askNew = true else push(key) },
            onToggleLang = onToggleLang
        )
    } else if (screen == "fay") {
        FayScreen(lang, { pop() }, { push("pvfay") })
    } else if (screen == "aud") {
        AuditScreen(lang, { pop() }, { push("pvaud") })
    } else if (screen == "pvfay") {
        PreviewScreen("fay", 0L, lang) { pop() }
    } else if (screen == "pvaud") {
        PreviewScreen("aud", 0L, lang) { pop() }
    } else if (screen.startsWith("view:")) {
        val id = screen.removePrefix("view:").toLongOrNull() ?: 0L
        val rec = Store.records.firstOrNull { it.id == id }
        if (rec == null) {
            InfoScreen(tr(lang, "سابقہ ریکارڈ", "Saved Records"), tr(lang, "ریکارڈ نہیں ملا۔", "Record not found."), lang) { pop() }
        } else {
            PreviewScreen(rec.type, id, lang) { pop() }
        }
    } else if (screen == "records") {
        RecordsScreen(
            lang = lang,
            onBack = { pop() },
            onView = { id -> push("view:" + id.toString()) },
            onEdit = { rec ->
                Store.loadRecord(rec)
                push(rec.type)
            }
        )
    } else if (screen == "train") {
        TrainingScreen(lang) { pop() }
    } else if (screen == "study") {
        StudyCircleScreen(lang, { pop() }) { key -> push("book:" + key) }
    } else if (screen.startsWith("book:")) {
        val b = BOOKS.firstOrNull { it.key == screen.removePrefix("book:") }
        if (b == null) {
            InfoScreen(tr(lang, "مطالعہ سرکل", "Study Circle"), tr(lang, "کتاب نہیں ملی۔", "Book not found."), lang) { pop() }
        } else {
            PdfViewerScreen(b.title, b.asset, lang) { pop() }
        }
    } else if (screen == "days") {
        SpecialDaysScreen(lang) { pop() }
    } else {
        InfoScreen(screenTitle(screen, lang), screenBody(screen, lang), lang) { pop() }
    }

    if (askNew) {
        AlertDialog(
            onDismissRequest = { askNew = false },
            title = { Text(tr(lang, "نیا ریکارڈ شروع کریں؟", "Start a new record?"), fontFamily = fontFor(lang)) },
            text = {
                Text(
                    tr(
                        lang,
                        "موجودہ فارم خالی ہو جائے گا۔ ضلع، اجلاس کی قسم، سیشن، بجانب، تلاوت، زیر صدارت، مقام، وقت اور دستخط کے نام/نمبر محفوظ رہیں گے۔ بن چکی PDF کا ریکارڈ سابقہ ریکارڈ میں موجود رہے گا۔",
                        "The current form will be cleared. District, meeting type, session, to, recitation, presided by, place, time and signature names/numbers are kept. Records already saved stay in Saved Records."
                    ),
                    fontFamily = fontFor(lang)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    askNew = false
                    Store.startNew()
                    Toast.makeText(ctx, tr(lang, "نیا ریکارڈ شروع ہو گیا", "New record started"), Toast.LENGTH_SHORT).show()
                }) { Text(tr(lang, "ہاں", "Yes"), fontFamily = fontFor(lang)) }
            },
            dismissButton = {
                TextButton(onClick = { askNew = false }) {
                    Text(tr(lang, "نہیں", "No"), fontFamily = fontFor(lang))
                }
            }
        )
    }
}

fun screenTitle(key: String, lang: String): String = when (key) {
    "about" -> tr(lang, "MSO کا تعارف", "About MSO")
    "fin" -> tr(lang, "مالیات کے ریکارڈ فارم", "Maliyat record form")
    "train" -> tr(lang, "تربیتی امور کے ریکارڈ فارم", "Tarbiyati umoor record form")
    "contact" -> tr(lang, "رابطہ", "Contact")
    "howFay" -> tr(lang, "فیصلہ جات بنانے کا طریقہ", "How to Compose Faisla Jat")
    "howAudit" -> tr(lang, "آڈٹ بنانے کا طریقہ", "How to Compose Audit")
    else -> ""
}

fun screenBody(key: String, lang: String): String = when (key) {
    "howFay" -> HOW_FAY_TEXT
    "howAudit" -> HOW_AUDIT_TEXT
    "about", "fin", "train", "contact" ->
        tr(lang, "اس کا متن بعد میں شامل کیا جائے گا۔", "Its text will be added later.")
    else -> ""
}
