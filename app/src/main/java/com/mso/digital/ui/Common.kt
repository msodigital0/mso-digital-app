package com.mso.digital.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mso.digital.R
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onDone: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(3000)
        onDone()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SplashBlue)
            .clickable { onDone() }
    ) {
        Image(
            painter = painterResource(R.drawable.ishtehar),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
fun ScreenFrame(
    title: String,
    lang: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyBlue)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text(
                    text = tr(lang, "واپس", "Back"),
                    color = Color.White,
                    fontFamily = fontFor(lang),
                    fontSize = 16.sp
                )
            }
            Text(
                text = title,
                color = Color.White,
                fontFamily = fontFor(lang),
                fontSize = 18.sp,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End
            )
        }
        content()
    }
}

@Composable
fun Field(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    lang: String,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboard: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, fontFamily = fontFor(lang)) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = singleLine,
        minLines = minLines,
        textStyle = TextStyle(fontFamily = fontFor(lang), fontSize = 18.sp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboard)
    )
}

@Composable
fun SectionTitle(text: String, lang: String) {
    Text(
        text = text,
        fontFamily = fontFor(lang),
        fontSize = 18.sp,
        color = NavyBlue,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        textAlign = TextAlign.End
    )
}

@Composable
fun DistrictPicker(lang: String, selected: Int, onSelect: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val names = if (lang == "en") DISTRICTS_EN else DISTRICTS
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = tr(lang, "ضلع", "District"),
            fontFamily = fontFor(lang),
            color = NavyBlue,
            fontSize = 14.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.End
        )
        Box {
            Button(
                onClick = { open = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = ButtonLight, contentColor = NavyBlue)
            ) {
                Text(names[selected.coerceIn(0, 6)] + "  ▼", fontFamily = fontFor(lang), fontSize = 17.sp)
            }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                for (i in names.indices) {
                    DropdownMenuItem(
                        text = { Text(names[i], fontFamily = fontFor(lang)) },
                        onClick = {
                            open = false
                            onSelect(i)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun RadioRow(options: List<String>, selected: Int, lang: String, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in options.indices) {
            Text(
                text = options[i],
                fontFamily = fontFor(lang),
                fontSize = 17.sp,
                modifier = Modifier.clickable { onSelect(i) }
            )
            RadioButton(selected = selected == i, onClick = { onSelect(i) })
            Spacer(Modifier.width(8.dp))
        }
    }
}

@Composable
fun Stepper(label: String, value: Int, min: Int, max: Int, lang: String, onChange: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = { if (value > min) onChange(value - 1) }) {
            Text("−", fontSize = 24.sp)
        }
        Text("$value", fontSize = 18.sp)
        TextButton(onClick = { if (value < max) onChange(value + 1) }) {
            Text("+", fontSize = 24.sp)
        }
        Text(label, fontFamily = fontFor(lang), fontSize = 16.sp)
    }
}

@Composable
fun InfoScreen(title: String, body: String, lang: String, onBack: () -> Unit) {
    ScreenFrame(title, lang, onBack) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = body,
                fontFamily = fontFor(lang),
                fontSize = 18.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )
        }
    }
}
