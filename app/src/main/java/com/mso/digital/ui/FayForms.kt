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

// All values typed or chosen while making one minutes (فیصلہ جات).
class FayForm {
    var district by mutableStateOf("")
    var ref by mutableStateOf("")
    var date by mutableStateOf("")
    var day by mutableStateOf("")
    var bajanib by mutableStateOf("")
    var maqam by mutableStateOf("")
    var waqt by mutableStateOf("")
    var tilawat by mutableStateOf("")
    var zair by mutableStateOf("")
    var session by mutableStateOf("")
    var ijlas by mutableStateOf("")
    var qisam by mutableStateOf("عاملہ")
}

// Page 1: choose the district. Its letterhead is shown below the choice.
@Composable
fun DistrictScreen(form: FayForm, onBack: () -> Unit, onNext: () -> Unit) {
    val context = LocalContext.current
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
            textAlign = TextAlign.End
        )
        Spacer(Modifier.height(12.dp))

        districtList.forEach { d ->
            val chosen = form.district == d.key
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (chosen) NavyBlue else Color.White)
                    .clickable { form.district = d.key }
                    .padding(14.dp)
            ) {
                Text(
                    text = d.label,
                    fontFamily = UrduFont,
                    fontSize = 18.sp,
                    color = if (chosen) Color.White else NavyBlue,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )
            }
        }

        if (form.district.isNotEmpty()) {
            val letterhead = remember(form.district) {
                loadDrawableBitmap(context, "letterhead_${form.district}", 2)
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "لیٹر ہیڈ",
                fontFamily = UrduFont,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = NavyBlue,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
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
                    textAlign = TextAlign.End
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
                enabled = form.district.isNotEmpty(),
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
            textAlign = TextAlign.End
        )

        DetailField("حوالہ نمبر", form.ref) { form.ref = it }
        DetailField("تاریخ", form.date) { form.date = it }
        DetailField("بروز (دن)", form.day) { form.day = it }
        DetailField("بجانب", form.bajanib) { form.bajanib = it }
        DetailField("مقام", form.maqam) { form.maqam = it }
        DetailField("وقت (جیسے لکھنا ہے ویسے لکھیں)", form.waqt) { form.waqt = it }
        DetailField("تلاوت", form.tilawat) { form.tilawat = it }
        DetailField("زیر صدارت (نام اور عہدہ، عہدہ قوسین میں)", form.zair) { form.zair = it }
        DetailField("سیشن", form.session) { form.session = it }
        DetailField("اجلاس نمبر", form.ijlas) { form.ijlas = it }

        Spacer(Modifier.height(12.dp))
        Text(
            text = "اجلاس کی قسم",
            fontFamily = UrduFont,
            fontSize = 16.sp,
            color = NavyBlue,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.End
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("عاملہ", "شوری").forEach { kind ->
                FilterChip(
                    selected = form.qisam == kind,
                    onClick = { form.qisam = kind },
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
