package com.mso.digital.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// One training record form: header fields, table columns (rows are added by the user), and long text fields.
class TrainForm(
    val title: String,
    val headers: List<String>,
    val columns: List<String>,
    val longFields: List<String>
)

val TRAIN_FORMS = listOf(
    TrainForm(
        "ضلعی ایکٹویٹیز",
        listOf("نام ضلع", "ماہ", "سیشن"),
        listOf("نمبر شمار", "نوعیت پروگرام", "مہمان", "عنوان", "تعداد", "تاریخ"),
        emptyList()
    ),
    TrainForm(
        "ورکشاپ و سیمینار",
        listOf("نام ضلع", "ماہ", "سیشن"),
        listOf("نمبر شمار", "نوعیت پروگرام", "تاریخ", "مقام", "تعداد", "مہمان و عنوان"),
        emptyList()
    ),
    TrainForm(
        "یونٹس ایکٹویٹیز",
        listOf("نام ضلع", "ماہ", "سیشن"),
        listOf("نمبر شمار", "یونٹ نام", "نوعیت پروگرام", "مہمان", "عنوان", "تعداد", "تاریخ"),
        emptyList()
    ),
    TrainForm(
        "یونٹس نشست کی تفصیل",
        listOf("تاریخ", "یونٹ", "ادارہ/علاقہ", "نام ضلع", "عنوان", "مہمان", "تعداد"),
        emptyList(),
        listOf(
            "مہمان کی گفتگو عنوان کے مطابق تھی یا نہیں، اپنی رائے تحریر کریں",
            "گفتگو کا خلاصہ",
            "آج کی نشست میں نیا کیا سیکھا"
        )
    )
)

// The training record forms. The list comes first; a chosen form opens below it.
@Composable
fun TrainingScreen(lang: String, onBack: () -> Unit) {
    var selected by rememberSaveable { mutableStateOf(-1) }
    if (selected < 0) {
        ScreenFrame(tr(lang, "تربیتی امور کے ریکارڈ فارم", "Tarbiyati umoor record form"), lang, onBack) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TRAIN_FORMS.forEachIndexed { i, f ->
                    Button(
                        onClick = { selected = i },
                        modifier = Modifier.fillMaxWidth().height(54.dp)
                    ) {
                        Text(f.title, fontFamily = UrduFont, fontSize = 18.sp)
                    }
                }
            }
        }
    } else {
        val form = TRAIN_FORMS[selected]
        ScreenFrame(form.title, lang, { selected = -1 }) {
            TrainFormBody(form, lang)
        }
    }
}

@Composable
private fun TrainFormBody(form: TrainForm, lang: String) {
    val headerVals = remember(form.title) { mutableStateListOf<String>().apply { repeat(form.headers.size) { add("") } } }
    val longVals = remember(form.title) { mutableStateListOf<String>().apply { repeat(form.longFields.size) { add("") } } }
    val rows = remember(form.title) { mutableStateListOf<List<String>>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        form.headers.forEachIndexed { i, label ->
            TrainField(label, headerVals[i], 1) { headerVals[i] = it }
        }
        form.longFields.forEachIndexed { i, label ->
            TrainField(label, longVals[i], 3) { longVals[i] = it }
        }
        if (form.columns.isNotEmpty()) {
            Text(
                text = tr(lang, "جدول", "Table"),
                fontFamily = UrduFont,
                fontSize = 18.sp,
                modifier = Modifier.fillMaxWidth().padding(top = 14.dp)
            )
            rows.forEachIndexed { r, row ->
                Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    form.columns.forEachIndexed { c, label ->
                        TrainField(label, row[c], 1) { v ->
                            val copy = row.toMutableList()
                            copy[c] = v
                            rows[r] = copy
                        }
                    }
                    Button(
                        onClick = { rows.removeAt(r) },
                        colors = ButtonDefaults.buttonColors(containerColor = ButtonLight, contentColor = NavyBlue)
                    ) {
                        Text("حذف کریں", fontFamily = UrduFont, fontSize = 16.sp)
                    }
                }
            }
            Button(
                onClick = { rows.add(List(form.columns.size) { "" }) },
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp).height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ButtonLight, contentColor = NavyBlue)
            ) {
                Text("+ قطار شامل کریں", fontFamily = UrduFont, fontSize = 17.sp)
            }
        }
    }
}

@Composable
private fun TrainField(label: String, value: String, lines: Int, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, fontFamily = UrduFont) },
        textStyle = TextStyle(fontFamily = UrduFont, fontSize = 17.sp),
        minLines = lines,
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
    )
}
