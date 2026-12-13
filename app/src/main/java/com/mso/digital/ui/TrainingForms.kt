package com.mso.digital.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// One training record form, built to match the form sent by the user.
class TrainForm(
    val heading: String,
    val headers: List<String>,
    val columns: List<String>,
    val longFields: List<String>,
    val signatures: List<String>
)

private const val UNIT_HEADING = "ریکارڈ فارم برائے یونٹس درس قرآن وحدیث وتربیتی نشست"

val TRAIN_FORMS = listOf(
    TrainForm(
        heading = "ریکارڈ فارم برائے ضلعی درس قرآن وحدیث وتربیتی نشست",
        headers = listOf("نام ضلع", "ماہ", "سیشن"),
        columns = listOf("نمبر شمار", "نوعیت پروگرام", "مہمان", "عنوان", "تعداد", "تاریخ"),
        longFields = emptyList(),
        signatures = listOf("دستخط ناظم تربیتی امور (ڈویژن)", "دستخط ناظم تربیتی امور (ضلع)")
    ),
    TrainForm(
        heading = "ریکارڈ فارم برائے ضلعی ورکشاپ، سیمینار",
        headers = listOf("نام ضلع", "ماہ", "سیشن"),
        columns = listOf("نمبر شمار", "نوعیت پروگرام", "تاریخ", "مقام", "تعداد", "مہمان و عنوان"),
        longFields = emptyList(),
        signatures = listOf("دستخط ناظم تربیتی امور (ڈویژن)", "دستخط ناظم تربیتی امور (ضلع)")
    ),
    TrainForm(
        heading = UNIT_HEADING,
        headers = listOf("نام ضلع", "ماہ", "سیشن"),
        columns = listOf("نمبر شمار", "یونٹ نام", "نوعیت پروگرام", "مہمان", "عنوان", "تعداد", "تاریخ"),
        longFields = emptyList(),
        signatures = listOf("دستخط ناظم تربیتی امور (ڈویژن)", "دستخط ناظم تربیتی امور (ضلع)")
    ),
    TrainForm(
        heading = UNIT_HEADING,
        headers = listOf("تاریخ", "یونٹ", "ادارہ/علاقہ", "نام ضلع", "عنوان", "مہمان", "تعداد"),
        columns = emptyList(),
        longFields = listOf(
            "مہمان کی گفتگو عنوان کے مطابق تھی یا نہیں، اپنی رائے تحریر کریں",
            "گفتگو کا خلاصہ",
            "آج کی نشست میں نیا کیا سیکھا"
        ),
        signatures = listOf("دستخط ناظم تربیتی امور (ضلع)", "دستخط ناظم تربیتی امور (یونٹ)")
    )
)

@Composable
fun TrainingScreen(lang: String, onBack: () -> Unit) {
    var selected by rememberSaveable { mutableStateOf(-1) }
    if (selected < 0) {
        ScreenFrame(tr(lang, "تربیتی امور کے ریکارڈ فارم", "Tarbiyati umoor record form"), lang, onBack) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TRAIN_FORMS.forEachIndexed { i, f ->
                    Button(onClick = { selected = i }, modifier = Modifier.fillMaxWidth().height(54.dp)) {
                        Text(f.heading, fontFamily = UrduFont, fontSize = 15.sp)
                    }
                }
            }
        }
    } else {
        ScreenFrame(tr(lang, "تربیتی امور کے ریکارڈ فارم", "Tarbiyati umoor record form"), lang, { selected = -1 }) {
            TrainFormBody(TRAIN_FORMS[selected], lang)
        }
    }
}

@Composable
private fun TrainFormBody(form: TrainForm, lang: String) {
    val headerVals = remember(form.heading, form.headers) { mutableStateListOf<String>().apply { repeat(form.headers.size) { add("") } } }
    val longVals = remember(form.heading, form.longFields) { mutableStateListOf<String>().apply { repeat(form.longFields.size) { add("") } } }
    val rows = remember(form.heading, form.columns) { mutableStateListOf<List<String>>() }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp)
    ) {
        Text(
            text = form.heading,
            fontFamily = UrduFont,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = NavyBlue,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        // header fields: three in a line, like the form
        form.headers.chunked(3).forEachIndexed { rowIdx, chunk ->
            Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                chunk.forEachIndexed { j, label ->
                    val i = rowIdx * 3 + j
                    TrainField(label, headerVals[i], Modifier.weight(1f)) { headerVals[i] = it }
                }
            }
        }

        // long text fields (the last form)
        form.longFields.forEachIndexed { i, label ->
            OutlinedTextField(
                value = longVals[i],
                onValueChange = { longVals[i] = it },
                label = { Text(label, fontFamily = UrduFont) },
                textStyle = TextStyle(fontFamily = UrduFont, fontSize = 16.sp),
                minLines = 3,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
        }

        // the table: a header row, then one row for each entry
        if (form.columns.isNotEmpty()) {
            Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp).background(Color(0xFFFFF2CC))) {
                form.columns.forEach { col ->
                    Text(
                        text = col,
                        fontFamily = UrduFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f).padding(4.dp)
                    )
                }
                Spacer2()
            }
            rows.forEachIndexed { r, row ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    form.columns.forEachIndexed { c, _ ->
                        OutlinedTextField(
                            value = row[c],
                            onValueChange = { v ->
                                val copy = row.toMutableList()
                                copy[c] = v
                                rows[r] = copy
                            },
                            singleLine = true,
                            textStyle = TextStyle(fontFamily = UrduFont, fontSize = 13.sp),
                            modifier = Modifier.weight(1f).padding(1.dp)
                        )
                    }
                    Button(
                        onClick = { rows.removeAt(r) },
                        colors = ButtonDefaults.buttonColors(containerColor = ButtonLight, contentColor = NavyBlue),
                        modifier = Modifier.padding(start = 2.dp)
                    ) {
                        Text("×", fontSize = 16.sp)
                    }
                }
            }
            Button(
                onClick = { rows.add(List(form.columns.size) { "" }) },
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp).height(46.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ButtonLight, contentColor = NavyBlue)
            ) {
                Text("+ قطار شامل کریں", fontFamily = UrduFont, fontSize = 16.sp)
            }
        }

        // signatures, then the footer of the form
        Row(modifier = Modifier.fillMaxWidth().padding(top = 28.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            form.signatures.forEach { sig ->
                Column(modifier = Modifier.weight(1f).padding(horizontal = 6.dp)) {
                    Text("__________________", fontSize = 15.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    Text(sig, fontFamily = UrduFont, fontSize = 14.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
            }
        }
        Text(
            text = "شعبہ تربیتی امور MSO کراچی ڈویژن",
            fontFamily = UrduFont,
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 22.dp)
        )
    }
}

@Composable
private fun TrainField(label: String, value: String, modifier: Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, fontFamily = UrduFont, fontSize = 12.sp) },
        textStyle = TextStyle(fontFamily = UrduFont, fontSize = 15.sp),
        singleLine = true,
        modifier = modifier.padding(top = 4.dp)
    )
}

@Composable
private fun Spacer2() {
    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(40.dp))
}
