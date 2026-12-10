package com.mso.digital.ui

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PreviewScreen(kind: String, recordId: Long, lang: String, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val rec: Record? = remember(recordId) { Store.records.firstOrNull { it.id == recordId } }
    val liveFay = Store.fay
    val liveAud = Store.aud
    val fay: FayForm = if (kind == "fay") {
        if (rec != null) remember(rec.id) { fayFromJson(rec.data) } else liveFay
    } else {
        FayForm()
    }
    val aud: AuditForm = if (kind == "aud") {
        if (rec != null) remember(rec.id) { auditFromJson(rec.data) } else liveAud
    } else {
        AuditForm()
    }
    val missing: List<String> = if (kind == "fay") missingFay(fay) else missingAud(aud)

    val docState = produceState<RenderedDoc?>(initialValue = null, fay, aud) {
        value = withContext(Dispatchers.Default) {
            if (kind == "fay") DocBuilder.fay(ctx, fay) else DocBuilder.audit(ctx, aud)
        }
    }
    val doc: RenderedDoc? = docState.value

    val pagesState = produceState<List<Bitmap>>(initialValue = emptyList(), doc) {
        val d = doc
        value = if (d == null) {
            emptyList()
        } else {
            withContext(Dispatchers.Default) {
                val l = ArrayList<Bitmap>()
                for (i in 0 until d.pageCount) l.add(DocBuilder.pageBitmap(ctx, d, i, 1131))
                l
            }
        }
    }
    val pages: List<Bitmap> = pagesState.value

    var askMissing by remember { mutableStateOf(false) }
    var askName by remember { mutableStateOf(false) }
    var fileName by remember { mutableStateOf("MSO DIGITAL") }

    val title = if (kind == "fay") tr(lang, "فیصلہ جات: پیش نظارہ", "Faisla Jat: Preview")
    else tr(lang, "آڈٹ: پیش نظارہ", "Audit: Preview")

    ScreenFrame(title, lang, onBack) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (missing.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = WarnYellow)
                ) {
                    Text(
                        text = tr(lang, "خالی خانے: ", "Empty fields: ") + missing.joinToString("، "),
                        fontFamily = fontFor(lang),
                        fontSize = 16.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        textAlign = TextAlign.Start
                    )
                }
            }
            if (pages.isEmpty()) {
                Text(
                    text = tr(lang, "تیار ہو رہا ہے…", "Preparing…"),
                    fontFamily = fontFor(lang),
                    fontSize = 17.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
            for (b in pages) {
                Image(
                    bitmap = b.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color.Gray),
                    contentScale = ContentScale.FillWidth
                )
            }
            Button(
                onClick = {
                    if (doc != null) {
                        if (missing.isNotEmpty()) askMissing = true else askName = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NavyBlue, contentColor = Color.White)
            ) {
                Text(tr(lang, "PDF محفوظ کریں", "Save PDF"), fontFamily = fontFor(lang), fontSize = 18.sp)
            }
        }
    }

    if (askMissing) {
        AlertDialog(
            onDismissRequest = { askMissing = false },
            title = { Text(tr(lang, "کچھ خانے خالی ہیں", "Some fields are empty"), fontFamily = fontFor(lang)) },
            text = {
                Text(
                    tr(lang, "خالی: ", "Empty: ") + missing.joinToString("، "),
                    fontFamily = fontFor(lang)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    askMissing = false
                    askName = true
                }) { Text(tr(lang, "پھر بھی بنائیں", "Create anyway"), fontFamily = fontFor(lang)) }
            },
            dismissButton = {
                TextButton(onClick = {
                    askMissing = false
                    onBack()
                }) { Text(tr(lang, "واپس جائیں", "Go back"), fontFamily = fontFor(lang)) }
            }
        )
    }

    if (askName) {
        AlertDialog(
            onDismissRequest = { askName = false },
            title = { Text(tr(lang, "PDF کا نام لکھیں", "PDF file name"), fontFamily = fontFor(lang)) },
            text = {
                OutlinedTextField(
                    value = fileName,
                    onValueChange = { fileName = it },
                    singleLine = true,
                    textStyle = TextStyle(fontFamily = fontFor(lang), fontSize = 18.sp)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    askName = false
                    val d = doc
                    if (d != null) {
                        scope.launch {
                            val loc = withContext(Dispatchers.IO) { DocBuilder.savePdf(ctx, d, fileName) }
                            if (loc != null) {
                                if (recordId == 0L) {
                                    if (kind == "fay") {
                                        Store.addRecord(
                                            "fay",
                                            "فیصلہ جات - اجلاس نمبر " + normDigits(fay.number) + " - " + fay.date,
                                            fayToJson(fay).toString(),
                                            normDigits(fay.number)
                                        )
                                    } else {
                                        Store.addRecord(
                                            "aud",
                                            "آڈٹ - " + aud.program + " - " + aud.date,
                                            auditToJson(aud).toString(),
                                            ""
                                        )
                                    }
                                }
                                Toast.makeText(
                                    ctx,
                                    tr(lang, "PDF محفوظ ہو گئی: ", "PDF saved: ") + loc,
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
                                Toast.makeText(
                                    ctx,
                                    tr(lang, "PDF محفوظ نہیں ہو سکی", "Could not save PDF"),
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                }) { Text(tr(lang, "محفوظ کریں", "Save"), fontFamily = fontFor(lang)) }
            },
            dismissButton = {
                TextButton(onClick = { askName = false }) {
                    Text(tr(lang, "منسوخ", "Cancel"), fontFamily = fontFor(lang))
                }
            }
        )
    }
}
