package com.mso.digital.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class Entry(val ur: String, val en: String, val key: String)

private val mainButtons = listOf(
    Entry("فیصلہ جات کمپوز کریں", "Compose Faisla Jat", "fay"),
    Entry("آڈٹ کمپوز کریں", "Compose Audit", "aud"),
    Entry("نیا ریکارڈ شروع کریں", "Start New Record", "new"),
    Entry("فیصلہ جات بنانے کا طریقہ", "How to Compose Faisla Jat", "howFay"),
    Entry("آڈٹ بنانے کا طریقہ", "How to Compose Audit", "howAudit"),
    Entry("مطالعہ سرکل", "Study Circle", "study"),
    Entry("خصوصی ایام", "Special Days", "days")
)

private val menuItems = listOf(
    Entry("سابقہ ریکارڈ", "Saved Record", "records"),
    Entry("MSO کا تعارف", "About MSO", "about"),
    Entry("مالیات کے ریکارڈ فارم", "Maliyat record form", "fin"),
    Entry("تربیتی امور کے ریکارڈ فارم", "Tarbiyati umoor record form", "train"),
    Entry("رابطہ", "Contact", "contact")
)

@Composable
fun MenuScreen(lang: String, onOpen: (String) -> Unit, onToggleLang: () -> Unit) {
    var menuOpen by remember { mutableStateOf(false) }
    val en = lang == "en"
    val font = fontFor(lang)

    Column(modifier = Modifier.fillMaxSize()) {
        // top bar: three dots on the left, Urdu motto
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyBlue)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ہم نئے عزم سے بنیاد سحر رکھتے ہیں",
                color = Color.White,
                fontFamily = UrduFont,
                fontSize = 18.sp,
                modifier = Modifier.weight(1f),
                textAlign = if (en) TextAlign.Start else TextAlign.End
            )
            Spacer(Modifier.width(4.dp))
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = null, tint = Color.White)
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    menuItems.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(if (en) item.en else item.ur, fontFamily = font) },
                            onClick = {
                                menuOpen = false
                                onOpen(item.key)
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Language / زبان") },
                        onClick = {
                            menuOpen = false
                            onToggleLang()
                        }
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (en) "What do you want to create?" else "کیا بنانا ہے؟",
                fontFamily = font,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = NavyBlue,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )
            mainButtons.forEachIndexed { index, item ->
                val primary = index < 2
                Button(
                    onClick = { onOpen(item.key) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (primary) NavyBlue else ButtonLight,
                        contentColor = if (primary) Color.White else NavyBlue
                    )
                ) {
                    Text(
                        text = if (en) item.en else item.ur,
                        fontFamily = font,
                        fontSize = 18.sp
                    )
                }
            }
        }

        // footer (small)
        Text(
            text = "Created by Sudheer Ahmad",
            color = Color(0xFF6B7280),
            fontSize = 11.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            textAlign = TextAlign.Center
        )
    }
}
