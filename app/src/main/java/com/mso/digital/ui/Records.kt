package com.mso.digital.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RecordsScreen(
    lang: String,
    onBack: () -> Unit,
    onView: (Long) -> Unit,
    onEdit: (Record) -> Unit
) {
    var q by remember { mutableStateOf("") }
    var editTarget by remember { mutableStateOf<Record?>(null) }
    var deleteTarget by remember { mutableStateOf<Record?>(null) }
    val all = Store.records
    var nf = 0
    var na = 0
    for (r in all) {
        if (r.type == "fay") nf++ else na++
    }
    val nq = normUrdu(q.trim())
    val list = all.filter {
        nq.isEmpty() || normUrdu(it.title).contains(nq) || normDigits(it.number).contains(nq)
    }
    val fmt = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.US)

    ScreenFrame(tr(lang, "سابقہ ریکارڈ", "Saved Records"), lang, onBack) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = tr(lang, "فیصلہ جات: ", "Faisla Jat: ") + nf + "    " +
                    tr(lang, "آڈٹ: ", "Audit: ") + na + "    " +
                    tr(lang, "کل: ", "Total: ") + all.size,
                fontFamily = fontFor(lang),
                fontSize = 16.sp,
                color = NavyBlue,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )
            Field(
                label = tr(lang, "تلاش (اجلاس نمبر یا نام)", "Search (meeting no. or name)"),
                value = q,
                onChange = { q = it },
                lang = lang
            )
            if (list.isEmpty()) {
                Text(
                    text = tr(lang, "کوئی ریکارڈ نہیں ملا۔", "No record found."),
                    fontFamily = fontFor(lang),
                    fontSize = 17.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(list.size) { i ->
                    val r = list[i]
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = r.title,
                                fontFamily = UrduFont,
                                fontSize = 17.sp,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Start
                            )
                            Text(
                                text = fmt.format(Date(r.created)),
                                fontSize = 12.sp,
                                color = Color.Gray,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Start
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(onClick = { deleteTarget = r }) {
                                    Text(tr(lang, "حذف", "Delete"), fontFamily = fontFor(lang), color = Color(0xFFB00020))
                                }
                                TextButton(onClick = { editTarget = r }) {
                                    Text(tr(lang, "ترمیم", "Edit"), fontFamily = fontFor(lang))
                                }
                                TextButton(onClick = { onView(r.id) }) {
                                    Text(tr(lang, "کھولیں", "Open"), fontFamily = fontFor(lang))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val et = editTarget
    if (et != null) {
        AlertDialog(
            onDismissRequest = { editTarget = null },
            title = { Text(tr(lang, "ترمیم کریں؟", "Edit?"), fontFamily = fontFor(lang)) },
            text = {
                Text(
                    tr(
                        lang,
                        "یہ ریکارڈ فارم میں کھلے گا اور موجودہ فارم کی جگہ لے گا۔ محفوظ کرنے پر نیا ریکارڈ بنے گا، پرانا برقرار رہے گا۔",
                        "This record will open in the form and replace the current form. Saving creates a new record; the old one stays."
                    ),
                    fontFamily = fontFor(lang)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    editTarget = null
                    onEdit(et)
                }) { Text(tr(lang, "ہاں", "Yes"), fontFamily = fontFor(lang)) }
            },
            dismissButton = {
                TextButton(onClick = { editTarget = null }) {
                    Text(tr(lang, "نہیں", "No"), fontFamily = fontFor(lang))
                }
            }
        )
    }

    val dt = deleteTarget
    if (dt != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(tr(lang, "ریکارڈ حذف کریں؟", "Delete record?"), fontFamily = fontFor(lang)) },
            text = { Text(dt.title, fontFamily = UrduFont) },
            confirmButton = {
                TextButton(onClick = {
                    deleteTarget = null
                    Store.deleteRecord(dt.id)
                }) { Text(tr(lang, "حذف کریں", "Delete"), fontFamily = fontFor(lang)) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text(tr(lang, "منسوخ", "Cancel"), fontFamily = fontFor(lang))
                }
            }
        )
    }
}
