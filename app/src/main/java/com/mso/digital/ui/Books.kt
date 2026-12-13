package com.mso.digital.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color as AColor
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

// ---------- list of books (add new books here) ----------
class Book(val key: String, val title: String, val asset: String)

val BOOKS: List<Book> = listOf(
    Book("rahnumai", "رہنمائے کارکن", "books/rahnumai_karkun.pdf"),
    Book("karkun_ausaf", "کارکن کے اوصاف", "books/karkun_ke_ausaf.pdf"),
    Book("manshoor", "منشور MSO", "books/manshoor_mso.pdf"),
    Book("islam_aqaid", "اسلام کے بنیادی عقائد", "books/islam_bunyadi_aqaid.pdf"),
    Book("kawaif_shia", "کوائف شیعہ", "books/kawaif_shia_ghulam_mustafa.pdf"),
    Book("char_taare", "چار تارے", "books/char_taare.pdf"),
    Book("difa_sahaba", "دفاع صحابہ کرام", "books/difa_sahaba.pdf"),
    Book("maqam_sahaba", "مقام صحابہ", "books/maqam_sahaba_mufti_shafi.pdf"),
    Book("tanzimi_hamsafar", "تنظیمی ہمسفر", "books/tanzimi_hamsafar.pdf")
)

// ---------- PDF reader (inside the app, no browser) ----------
class PdfBook(ctx: Context, assetPath: String) {
    private val file: File = File(ctx.cacheDir, assetPath.replace('/', '_'))

    init {
        if (!file.exists() || file.length() == 0L) {
            ctx.assets.open(assetPath).use { input ->
                file.outputStream().use { out -> input.copyTo(out) }
            }
        }
    }

    private val pfd: ParcelFileDescriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
    private val renderer: PdfRenderer = PdfRenderer(pfd)
    private val mutex = Mutex()
    val pageCount: Int = renderer.pageCount

    suspend fun render(index: Int, width: Int): Bitmap {
        return mutex.withLock {
            withContext(Dispatchers.Default) {
                val page = renderer.openPage(index)
                try {
                    val h = (width.toFloat() * page.height / page.width).toInt().coerceAtLeast(1)
                    val bmp = Bitmap.createBitmap(width, h, Bitmap.Config.ARGB_8888)
                    bmp.eraseColor(AColor.WHITE)
                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bmp
                } finally {
                    page.close()
                }
            }
        }
    }

    fun close() {
        try {
            renderer.close()
            pfd.close()
        } catch (e: Exception) {
            // ignore
        }
    }
}

@Composable
fun PdfPageView(book: PdfBook, index: Int, targetPx: Int) {
    val bmp by produceState<Bitmap?>(initialValue = null, index, targetPx) {
        value = try {
            book.render(index, targetPx)
        } catch (e: Exception) {
            null
        }
    }
    val b = bmp
    if (b != null) {
        Image(
            bitmap = b.asImageBitmap(),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            contentScale = ContentScale.FillWidth
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp)
                .background(Color.White)
        )
    }
}

@Composable
fun PdfViewerScreen(title: String, asset: String, lang: String, onBack: () -> Unit) {
    val ctx = LocalContext.current
    var zoomIndex by remember { mutableStateOf(0) }
    val zooms = listOf(1f, 1.5f, 2f, 3f)
    val zoom = zooms[zoomIndex]
    val book: PdfBook? = remember(asset) {
        try {
            PdfBook(ctx, asset)
        } catch (e: Exception) {
            null
        }
    }
    DisposableEffect(book) {
        onDispose { book?.close() }
    }

    ScreenFrame(title, lang, onBack) {
        if (book == null) {
            Text(
                text = tr(lang, "فائل نہیں کھل سکی۔", "Could not open the file."),
                fontFamily = fontFor(lang),
                modifier = Modifier.padding(16.dp)
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { if (zoomIndex > 0) zoomIndex = zoomIndex - 1 }) {
                    Text("−", fontSize = 26.sp)
                }
                Text("${(zoom * 100).toInt()}%", fontSize = 16.sp)
                TextButton(onClick = { if (zoomIndex < zooms.size - 1) zoomIndex = zoomIndex + 1 }) {
                    Text("+", fontSize = 26.sp)
                }
                Text(
                    text = tr(lang, "زوم", "Zoom"),
                    fontFamily = fontFor(lang),
                    fontSize = 16.sp
                )
            }
            BoxWithConstraints(modifier = Modifier.weight(1f)) {
                val containerWidth = maxWidth
                val screenPx = with(LocalDensity.current) { containerWidth.toPx() }
                val targetPx = (screenPx * zoom).toInt().coerceAtMost(1800)
                val hScroll = rememberScrollState()
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .horizontalScroll(hScroll)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .width(containerWidth * zoom)
                            .fillMaxHeight()
                    ) {
                        items(book.pageCount) { i ->
                            PdfPageView(book, i, targetPx)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudyCircleScreen(lang: String, onBack: () -> Unit, onOpen: (String) -> Unit) {
    var q by remember { mutableStateOf("") }
    ScreenFrame(tr(lang, "مطالعہ سرکل", "Study Circle"), lang, onBack) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Field(
                label = tr(lang, "کتاب کا نام تلاش کریں", "Search book name"),
                value = q,
                onChange = { q = it },
                lang = lang
            )
            val nq = normUrdu(q.trim())
            val list = BOOKS.filter { nq.isEmpty() || normUrdu(it.title).contains(nq) }
            if (list.isEmpty()) {
                Text(
                    text = tr(lang, "کوئی کتاب نہیں ملی۔", "No book found."),
                    fontFamily = fontFor(lang),
                    fontSize = 17.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start
                )
            }
            list.forEachIndexed { i, b ->
                Button(
                    onClick = { onOpen(b.key) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyBlue, contentColor = Color.White)
                ) {
                    Text("${i + 1}.  ${b.title}", fontFamily = UrduFont, fontSize = 19.sp)
                }
            }
        }
    }
}

@Composable
fun SpecialDaysScreen(lang: String, onBack: () -> Unit) {
    ScreenFrame(tr(lang, "خصوصی ایام", "Special Days"), lang, onBack) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth().background(ButtonLight).border(0.5.dp, Color.Gray)) {
                    Text(
                        text = "تاریخ",
                        fontFamily = UrduFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        modifier = Modifier
                            .weight(0.36f)
                            .padding(8.dp),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "خصوصی دن",
                        fontFamily = UrduFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        modifier = Modifier
                            .weight(0.64f)
                            .padding(8.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
            items(SPECIAL_DAYS.size) { i ->
                val r = SPECIAL_DAYS[i]
                if (r.kind == 0) {
                    Row(modifier = Modifier.fillMaxWidth().background(Color.White).border(0.5.dp, Color.Gray)) {
                        Text(
                            text = r.a,
                            fontFamily = UrduFont,
                            fontSize = 16.sp,
                            modifier = Modifier
                                .weight(0.36f)
                                .padding(8.dp),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = r.b,
                            fontFamily = UrduFont,
                            fontSize = 16.sp,
                            modifier = Modifier
                                .weight(0.64f)
                                .padding(8.dp),
                            textAlign = TextAlign.End
                        )
                    }
                } else {
                    val bg = if (r.kind == 1) Color(0xFFCBD2E6) else if (r.kind == 3) NavyBlue else ButtonLight
                    val fg = if (r.kind == 3) Color.White else NavyBlue
                    Text(
                        text = r.a,
                        fontFamily = UrduFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (r.kind == 3) 22.sp else 18.sp,
                        color = fg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(bg)
                            .border(0.5.dp, Color.Gray)
                            .padding(8.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
