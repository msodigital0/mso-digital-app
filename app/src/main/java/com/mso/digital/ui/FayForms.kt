package com.mso.digital.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Page 1: choose the district. Its letterhead is shown below the choice.
@Composable
fun DistrictScreen(form: FayForm, onBack: () -> Unit, onNext: () -> Unit) {
    val context = LocalContext.current
    var selectedKey by remember {
        mutableStateOf(
            if (form.district in DISTRICTS_EN.indices) letterheadKeyOf(form.district) else ""
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "ضلع منتخب کریں",
            fontFamily = UrduFont,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = NavyBlue,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )
        Spacer(Modifier.height(12.dp))

        DISTRICTS.forEachIndexed { idx, label ->
            val key = letterheadKeyOf(idx)
            val chosen = form.district == idx && selectedKey == key
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (chosen) NavyBlue else Color.White)
                    .clickable {
                        selectedKey = key
                        Store.updFay { it.copy(district = idx) }
                    }
                    .padding(14.dp)
            ) {
                Text(
                    text = label,
                    fontFamily = UrduFont,
                    fontSize = 18.sp,
                    color = if (chosen) Color.White else NavyBlue,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start
                )
            }
        }

        if (selectedKey.isNotEmpty()) {
            val letterhead = remember(selectedKey) {
                loadDrawableBitmap(context, "letterhead_$selectedKey", 2)
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "لیٹر ہیڈ",
                fontFamily = UrduFont,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = NavyBlue,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )
            if (letterhead != null) {
                Image(
                    bitmap = letterhead,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp)
                        .padding(top = 8.dp)
                )
            } else {
                Text(
                    text = "اس ضلع کا لیٹر ہیڈ نہیں ملا",
                    fontFamily = UrduFont,
                    fontSize = 16.sp,
                    color = Color(0xFFAA3333),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onNext,
                enabled = selectedKey.isNotEmpty(),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Text("آگے", fontFamily = UrduFont, fontSize = 18.sp)
            }
            Button(
                onClick = onBack,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ButtonLight, contentColor = NavyBlue)
            ) {
                Text("واپس", fontFamily = UrduFont, fontSize = 18.sp)
            }
        }
    }
}

// Page 2: details of the meeting (بجانب، تاریخ، حوالہ وغیرہ).
@Composable
fun DetailsScreen(form: FayForm, onBack: () -> Unit, onNext: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "اجلاس کی تفصیلات",
            fontFamily = UrduFont,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = NavyBlue,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )

        DetailField("حوالہ نمبر", form.ref) { v -> Store.updFay { it.copy(ref = v) } }
        DetailField("تاریخ", form.date) { v -> Store.updFay { it.copy(date = v) } }
        DetailField("بجانب", form.to) { v -> Store.updFay { it.copy(to = v) } }
        DetailField("مقام", form.place) { v -> Store.updFay { it.copy(place = v) } }
        DetailField("وقت (جیسے لکھنا ہے ویسے لکھیں)", form.time) { v -> Store.updFay { it.copy(time = v) } }
        DetailField("تلاوت", form.recitation) { v -> Store.updFay { it.copy(recitation = v) } }
        DetailField("زیر صدارت (نام اور عہدہ، عہدہ قوسین میں)", form.presided) { v -> Store.updFay { it.copy(presided = v) } }
        DetailField("سیشن", form.session) { v -> Store.updFay { it.copy(session = v) } }
        DetailField("اجلاس نمبر", form.number) { v -> Store.updFay { it.copy(number = v) } }

        Spacer(Modifier.height(12.dp))
        Text(
            text = "اجلاس کی قسم",
            fontFamily = UrduFont,
            fontSize = 16.sp,
            color = NavyBlue,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("عاملہ", "شوری").forEachIndexed { idx, kind ->
                FilterChip(
                    selected = form.kind == idx,
                    onClick = { Store.updFay { it.copy(kind = idx) } },
                    label = { Text(kind, fontFamily = UrduFont, fontSize = 16.sp) }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onNext,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Text("آگے", fontFamily = UrduFont, fontSize = 18.sp)
            }
            Button(
                onClick = onBack,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ButtonLight, contentColor = NavyBlue)
            ) {
                Text("واپس", fontFamily = UrduFont, fontSize = 18.sp)
            }
        }
    }
}

@Composable
private fun DetailField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, fontFamily = UrduFont) },
        textStyle = TextStyle(fontFamily = UrduFont, fontSize = 18.sp),
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    )
}
