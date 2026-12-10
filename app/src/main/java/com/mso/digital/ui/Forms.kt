package com.mso.digital.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.sp

@Composable
private fun DateRow(lang: String, label: String, value: String, onChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Field(label = label, value = value, onChange = onChange, lang = lang)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val day = weekdayOf(value)
            if (day.isNotEmpty()) {
                Text(
                    text = tr(lang, "بروز: ", "Day: ") + day,
                    fontFamily = fontFor(lang),
                    fontSize = 15.sp,
                    color = NavyBlue
                )
            }
            TextButton(onClick = { onChange(todayStr()) }) {
                Text(tr(lang, "آج کی تاریخ", "Today"), fontFamily = fontFor(lang), fontSize = 15.sp)
            }
        }
    }
}

@Composable
private fun AgendaCard(
    index: Int,
    a: Agenda,
    lang: String,
    onChange: (Agenda) -> Unit,
    onRemove: (() -> Unit)?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = tr(lang, "ایجنڈا نمبر ", "Agenda no. ") + (index + 1).toString(),
                fontFamily = fontFor(lang),
                fontWeight = FontWeight.Bold,
                color = NavyBlue,
                fontSize = 17.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )
            if (index == 0) {
                Text(
                    text = FIRST_AGENDA,
                    fontFamily = UrduFont,
                    fontSize = 18.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start
                )
            } else {
                Field(
                    label = tr(lang, "ایجنڈے کا عنوان", "Agenda title"),
                    value = a.title,
                    onChange = { onChange(a.copy(title = it)) },
                    lang = lang
                )
            }
            Field(
                label = tr(lang, "فیصلہ", "Decision"),
                value = a.decision,
                onChange = { onChange(a.copy(decision = it)) },
                lang = lang,
                singleLine = false,
                minLines = 3
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(tr(lang, "ٹیبل شامل کریں", "Add table"), fontFamily = fontFor(lang), fontSize = 16.sp)
                Switch(checked = a.hasTable, onCheckedChange = { onChange(a.copy(hasTable = it)) })
            }
            if (a.hasTable) {
                Stepper(tr(lang, "قطاریں", "Rows"), a.rows, 1, 15, lang) { onChange(a.copy(rows = it)) }
                Stepper(tr(lang, "کالم", "Columns"), a.cols, 1, 15, lang) { onChange(a.copy(cols = it)) }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        Column {
                            for (r in 0 until a.rows) {
                                Row {
                                    val order = if (lang == "ur") (a.cols - 1 downTo 0) else (0 until a.cols)
                                    for (c in order) {
                                        OutlinedTextField(
                                            value = a.cell(r, c),
                                            onValueChange = { v -> onChange(a.withCell(r, c, v)) },
                                            modifier = Modifier.width(110.dp),
                                            singleLine = true,
                                            textStyle = TextStyle(fontFamily = fontFor(lang), fontSize = 16.sp),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (onRemove != null) {
                TextButton(onClick = onRemove) {
                    Text(tr(lang, "اس ایجنڈے کو حذف کریں", "Remove this agenda"), fontFamily = fontFor(lang))
                }
            }
        }
    }
}

@Composable
fun FayScreen(lang: String, onBack: () -> Unit, onPreview: () -> Unit) {
    val f = Store.fay
    ScreenFrame(tr(lang, "فیصلہ جات کمپوز کریں", "Compose Faisla Jat"), lang, onBack) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SectionTitle(tr(lang, "اجلاس کی قسم", "Meeting type"), lang)
            RadioRow(listOf(tr(lang, "عاملہ", "Amila"), tr(lang, "شوریٰ", "Shura")), f.kind, lang) { v ->
                Store.updFay { it.copy(kind = v, to = autoTo(v)) }
            }
            LaunchedEffect(f.kind) { Store.updFay { it.copy(to = autoTo(it.kind)) } }
            Text(
                text = tr(lang, "بجانب : ", "To : ") + autoTo(f.kind),
                fontFamily = fontFor(lang), fontSize = 17.sp, color = NavyBlue,
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start
            )
            DistrictPicker(lang, f.district) { v -> Store.updFay { it.copy(district = v) } }
            Text(
                text = tr(lang, "منجانب : ناظم عمومی ایم ایس او ضلع ", "From : General Secretary MSO ") + tr(lang, DISTRICTS[f.district.coerceIn(0, 6)], DISTRICTS_EN[f.district.coerceIn(0, 6)]),
                fontFamily = fontFor(lang), fontSize = 17.sp, color = NavyBlue,
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start
            )
            Field(
                label = tr(lang, "حوالہ نمبر", "Reference no."),
                value = f.ref,
                onChange = { v -> Store.updFay { it.copy(ref = v) } },
                lang = lang
            )
            DateRow(lang, tr(lang, "تاریخ (مثلاً 21-08-2026)", "Date (e.g. 21-08-2026)"), f.date) { v ->
                Store.updFay { it.copy(date = v) }
            }
            Field(
                label = tr(lang, "اجلاس نمبر", "Meeting no."),
                value = f.number,
                onChange = { v -> Store.updFay { it.copy(number = v) } },
                lang = lang,
                keyboard = KeyboardType.Number
            )
            Field(
                label = tr(lang, "سیشن", "Session"),
                value = f.session,
                onChange = { v -> Store.updFay { it.copy(session = v) } },
                lang = lang
            )
            Field(
                label = tr(lang, "تلاوت", "Recitation"),
                value = f.recitation,
                onChange = { v -> Store.updFay { it.copy(recitation = v) } },
                lang = lang
            )
            Field(
                label = tr(lang, "زیر صدارت: عہدہ (نام)", "Presided by: Title (Name)"),
                value = f.presided,
                onChange = { v -> Store.updFay { it.copy(presided = v) } },
                lang = lang
            )
            Field(
                label = tr(lang, "مقام", "Place"),
                value = f.place,
                onChange = { v -> Store.updFay { it.copy(place = v) } },
                lang = lang
            )
            Field(
                label = tr(lang, "وقت (مثلاً صبح 10 بجے)", "Time"),
                value = f.time,
                onChange = { v -> Store.updFay { it.copy(time = v) } },
                lang = lang
            )

            SectionTitle(tr(lang, "ایجنڈا اور فیصلے", "Agenda and decisions"), lang)
            f.agendas.forEachIndexed { i, a ->
                AgendaCard(
                    index = i,
                    a = a,
                    lang = lang,
                    onChange = { na ->
                        Store.updFay { cur ->
                            val l = ArrayList<Agenda>(cur.agendas)
                            if (i < l.size) l[i] = na
                            cur.copy(agendas = l)
                        }
                    },
                    onRemove = if (i == 0) null else ({
                        Store.updFay { cur ->
                            val l = ArrayList<Agenda>(cur.agendas)
                            if (i < l.size) l.removeAt(i)
                            cur.copy(agendas = l)
                        }
                    })
                )
            }
            if (f.agendas.size < 10) {
                Button(
                    onClick = {
                        Store.updFay { cur -> cur.copy(agendas = cur.agendas + Agenda()) }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ButtonLight, contentColor = NavyBlue)
                ) {
                    Text(tr(lang, "+ ایجنڈا شامل کریں", "+ Add agenda"), fontFamily = fontFor(lang), fontSize = 16.sp)
                }
            }

            Field(
                label = tr(lang, "دیگر امور (ہر نکتہ نئی لائن پر)", "Other matters (one point per line)"),
                value = f.other,
                onChange = { v -> Store.updFay { it.copy(other = v) } },
                lang = lang,
                singleLine = false,
                minLines = 4
            )

            SectionTitle(tr(lang, "دستخط: منجانب (ناظم عمومی)", "Signature: from (General Secretary)"), lang)
            Field(
                label = tr(lang, "نام", "Name"),
                value = f.sendName,
                onChange = { v -> Store.updFay { it.copy(sendName = v) } },
                lang = lang
            )
            Field(
                label = tr(lang, "موبائل نمبر", "Mobile no."),
                value = f.sendMobile,
                onChange = { v -> Store.updFay { it.copy(sendMobile = v) } },
                lang = lang,
                keyboard = KeyboardType.Phone
            )
            SectionTitle(tr(lang, "دستخط: جاری کردہ (ناظم اطلاعات)", "Signature: issued by (Information Secretary)"), lang)
            Field(
                label = tr(lang, "نام", "Name"),
                value = f.issueName,
                onChange = { v -> Store.updFay { it.copy(issueName = v) } },
                lang = lang
            )
            Field(
                label = tr(lang, "موبائل نمبر", "Mobile no."),
                value = f.issueMobile,
                onChange = { v -> Store.updFay { it.copy(issueMobile = v) } },
                lang = lang,
                keyboard = KeyboardType.Phone
            )

            Button(
                onClick = onPreview,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NavyBlue, contentColor = Color.White)
            ) {
                Text(tr(lang, "پیش نظارہ", "Preview"), fontFamily = fontFor(lang), fontSize = 18.sp)
            }
        }
    }
}

@Composable
private fun RowsEditor(
    title: String,
    labelA: String,
    rows: List<Row2>,
    lang: String,
    onChange: (List<Row2>) -> Unit
) {
    SectionTitle(title, lang)
    rows.forEachIndexed { i, r ->
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier.padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Field(
                        label = labelA + " " + (i + 1).toString(),
                        value = r.a,
                        onChange = { v -> onChange(rows.mapIndexed { j, x -> if (j == i) x.copy(a = v) else x }) },
                        lang = lang
                    )
                    Field(
                        label = tr(lang, "رقم", "Amount"),
                        value = r.amount,
                        onChange = { v -> onChange(rows.mapIndexed { j, x -> if (j == i) x.copy(amount = v) else x }) },
                        lang = lang,
                        keyboard = KeyboardType.Number
                    )
                }
                TextButton(onClick = {
                    if (rows.size > 1) onChange(rows.filterIndexed { j, _ -> j != i })
                }) {
                    Text("×", fontSize = 24.sp, color = Color(0xFFB00020))
                }
            }
        }
    }
    Button(
        onClick = { onChange(rows + Row2()) },
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp),
        colors = ButtonDefaults.buttonColors(containerColor = ButtonLight, contentColor = NavyBlue)
    ) {
        Text(tr(lang, "+ قطار شامل کریں", "+ Add row"), fontFamily = fontFor(lang), fontSize = 16.sp)
    }
}

@Composable
fun AuditScreen(lang: String, onBack: () -> Unit, onPreview: () -> Unit) {
    val a = Store.aud
    val inc = sumRows(a.income)
    val exp = sumRows(a.expense)
    ScreenFrame(tr(lang, "آڈٹ کمپوز کریں", "Compose Audit"), lang, onBack) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DistrictPicker(lang, a.district) { v -> Store.updAud { it.copy(district = v) } }
            Field(
                label = tr(lang, "پروگرام کا نام", "Program name"),
                value = a.program,
                onChange = { v -> Store.updAud { it.copy(program = v) } },
                lang = lang
            )
            Field(
                label = tr(lang, "حوالہ نمبر", "Reference no."),
                value = a.ref,
                onChange = { v -> Store.updAud { it.copy(ref = v) } },
                lang = lang
            )
            DateRow(lang, tr(lang, "تاریخ (مثلاً 21-08-2026)", "Date (e.g. 21-08-2026)"), a.date) { v ->
                Store.updAud { it.copy(date = v) }
            }

            RowsEditor(
                title = tr(lang, "آمدن", "Income"),
                labelA = tr(lang, "نام", "Name"),
                rows = a.income,
                lang = lang
            ) { l -> Store.updAud { it.copy(income = l) } }
            Text(
                text = tr(lang, "کل جمع: ", "Total income: ") + fmtAmount(inc),
                fontFamily = fontFor(lang),
                fontSize = 17.sp,
                color = NavyBlue,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )

            RowsEditor(
                title = tr(lang, "اخراجات", "Expenses"),
                labelA = tr(lang, "تفصیل", "Detail"),
                rows = a.expense,
                lang = lang
            ) { l -> Store.updAud { it.copy(expense = l) } }
            Text(
                text = tr(lang, "کل اخراجات: ", "Total expenses: ") + fmtAmount(exp),
                fontFamily = fontFor(lang),
                fontSize = 17.sp,
                color = NavyBlue,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )

            if (exp > inc) {
                SectionTitle(
                    tr(lang, "قرضہ: ", "Debt: ") + fmtAmount(exp - inc),
                    lang
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tr(lang, "قرضہ ادا ہو گیا", "Debt paid"), fontFamily = fontFor(lang), fontSize = 16.sp)
                    Switch(checked = a.paid, onCheckedChange = { v -> Store.updAud { it.copy(paid = v) } })
                }
                if (a.paid) {
                    RadioRow(
                        listOf(
                            tr(lang, "ضلعی فنڈ", "District fund"),
                            tr(lang, "ڈویژن", "Division"),
                            tr(lang, "دیگر", "Other")
                        ),
                        a.paidBy, lang
                    ) { v -> Store.updAud { it.copy(paidBy = v) } }
                    if (a.paidBy == 2) {
                        Field(
                            label = tr(lang, "از طرف (دیگر)", "Paid by (other)"),
                            value = a.paidOther,
                            onChange = { v -> Store.updAud { it.copy(paidOther = v) } },
                            lang = lang
                        )
                    }
                }
            } else if (inc > exp) {
                Text(
                    text = tr(lang, "بچت: ", "Savings: ") + fmtAmount(inc - exp),
                    fontFamily = fontFor(lang),
                    fontSize = 17.sp,
                    color = NavyBlue,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start
                )
            }

            SectionTitle(tr(lang, "ناظم مالیات", "Finance Secretary"), lang)
            Field(
                label = tr(lang, "نام", "Name"),
                value = a.finName,
                onChange = { v -> Store.updAud { it.copy(finName = v) } },
                lang = lang
            )

            Button(
                onClick = onPreview,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NavyBlue, contentColor = Color.White)
            ) {
                Text(tr(lang, "پیش نظارہ", "Preview"), fontFamily = fontFor(lang), fontSize = 18.sp)
            }
        }
    }
}

// اجلاس کی قسم کے مطابق بجانب کا خودکار متن
fun autoTo(kind: Int): String = if (kind == 0) "اراکین مجلس عاملہ" else "اراکین مجلس شوریٰ"
