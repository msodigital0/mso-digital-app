package com.mso.digital.ui

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AColor
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.mso.digital.R
import java.io.File
import java.io.FileOutputStream

// Page space = letterhead pixels (1624 x 2296). Everything is drawn in this space and scaled.
private const val PW = 1624f
private const val PH = 2296f
private const val LEFT = 90f
private const val RIGHT = 1534f
private const val CW = 1444f
private const val TOP = 420f
private const val BOTTOM = 2120f

private val BORDER: Paint = Paint().apply {
    style = Paint.Style.STROKE
    strokeWidth = 2f
    color = AColor.BLACK
}
private val SHADE: Paint = Paint().apply {
    style = Paint.Style.FILL
    color = AColor.rgb(230, 233, 245)
}
private val BMP_PAINT: Paint = Paint(Paint.FILTER_BITMAP_FLAG)

object Fonts {
    private var tf: Typeface? = null

    fun get(ctx: Context): Typeface {
        val t = tf
        if (t != null) return t
        val n: Typeface = ResourcesCompat.getFont(ctx, R.font.jameel_noori) ?: Typeface.DEFAULT
        tf = n
        return n
    }
}

object Letterheads {
    private var idx = -1
    private var bmp: Bitmap? = null
    private val ids = intArrayOf(
        R.drawable.letterhead_central,
        R.drawable.letterhead_keamari,
        R.drawable.letterhead_korangi,
        R.drawable.letterhead_east,
        R.drawable.letterhead_west,
        R.drawable.letterhead_south,
        R.drawable.letterhead_malir
    )

    @Synchronized
    fun get(ctx: Context, district: Int): Bitmap {
        val i = district.coerceIn(0, 6)
        val b = bmp
        if (b != null && idx == i) return b
        val opts = BitmapFactory.Options()
        opts.inScaled = false
        val nb: Bitmap = BitmapFactory.decodeResource(ctx.resources, ids[i], opts)
        bmp = nb
        idx = i
        return nb
    }
}

private fun mkPaint(ctx: Context, size: Float, bold: Boolean): TextPaint {
    val p = TextPaint(Paint.ANTI_ALIAS_FLAG)
    p.typeface = Fonts.get(ctx)
    p.textSize = size
    p.color = AColor.BLACK
    p.isFakeBoldText = bold
    return p
}

private fun mkLayout(text: String, p: TextPaint, width: Float, align: Layout.Alignment): StaticLayout {
    val w = if (width < 1f) 1 else width.toInt()
    return StaticLayout.Builder.obtain(text, 0, text.length, p, w)
        .setAlignment(align)
        .setTextDirection(TextDirectionHeuristics.RTL)
        .setLineSpacing(0f, 1.25f)
        .setIncludePad(false)
        .build()
}

abstract class Block {
    abstract val height: Float
    abstract fun draw(c: Canvas, y: Float)
}

class TextBlock(private val lay: StaticLayout, private val x: Float) : Block() {
    override val height: Float get() = lay.height.toFloat()
    override fun draw(c: Canvas, y: Float) {
        c.save()
        c.translate(x, y)
        lay.draw(c)
        c.restore()
    }
}

class GapBlock(private val h: Float) : Block() {
    override val height: Float get() = h
    override fun draw(c: Canvas, y: Float) {}
}

class RowBlock(
    private val cells: List<StaticLayout>,
    private val xs: List<Float>,
    private val ws: List<Float>,
    private val bordered: Boolean,
    private val shaded: Boolean,
    private val fill: Int? = null
) : Block() {
    private val h: Float = computeHeight()

    private fun computeHeight(): Float {
        var m = 0
        for (l in cells) if (l.height > m) m = l.height
        return m.toFloat() + 16f
    }

    override val height: Float get() = h

    override fun draw(c: Canvas, y: Float) {
        for (i in cells.indices) {
            if (shaded) c.drawRect(xs[i], y, xs[i] + ws[i], y + h, SHADE)
            if (fill != null) {
                val fp = Paint().apply { style = Paint.Style.FILL; color = fill }
                c.drawRect(xs[i], y, xs[i] + ws[i], y + h, fp)
            }
            if (bordered) c.drawRect(xs[i], y, xs[i] + ws[i], y + h, BORDER)
            c.save()
            c.translate(xs[i] + 6f, y + 8f)
            cells[i].draw(c)
            c.restore()
        }
    }
}

class Placed(val block: Block, val y: Float)

class RenderedDoc(
    val pages: List<List<Placed>>,
    val ref: String,
    val date: String,
    val district: Int
) {
    val pageCount: Int get() = pages.size
}

object DocBuilder {
    private const val BLANK = "........"

    private fun paragraph(
        ctx: Context, text: String, size: Float, bold: Boolean, align: Layout.Alignment
    ): List<Block> {
        val out = ArrayList<Block>()
        if (text.isEmpty()) return out
        val p = mkPaint(ctx, size, bold)
        val whole = mkLayout(text, p, CW, align)
        for (i in 0 until whole.lineCount) {
            val s = whole.getLineStart(i)
            val e = whole.getLineEnd(i)
            val seg = text.substring(s, e).trimEnd('\n')
            out.add(TextBlock(mkLayout(seg, p, CW, align), LEFT))
        }
        return out
    }

    // one row of columns; logical column 0 is at the RIGHT (Urdu order)
    private fun columns(
        ctx: Context, texts: List<String>, fractions: List<Float>, size: Float,
        bold: Boolean, bordered: Boolean, shaded: Boolean, align: Layout.Alignment,
        fill: Int? = null
    ): RowBlock {
        val p = mkPaint(ctx, size, bold)
        var total = 0f
        for (f in fractions) total += f
        val xs = ArrayList<Float>()
        val ws = ArrayList<Float>()
        val lays = ArrayList<StaticLayout>()
        var cursor = RIGHT
        for (i in texts.indices) {
            val w = CW * fractions[i] / total
            cursor -= w
            xs.add(cursor)
            ws.add(w)
            lays.add(mkLayout(texts[i], p, w - 12f, align))
        }
        return RowBlock(lays, xs, ws, bordered, shaded, fill)
    }

    private fun v(s: String): String = if (s.isBlank()) BLANK else s.trim()

    fun fay(ctx: Context, f: FayForm): RenderedDoc {
        val dist = DISTRICTS[f.district.coerceIn(0, 6)]
        val kindWord = if (f.kind == 0) "عاملہ" else "شوریٰ"
        val groups = ArrayList<List<Block>>()
        fun many(bs: List<Block>) {
            for (b in bs) groups.add(listOf(b))
        }

        many(paragraph(ctx, "فیصلہ جات مجلس $kindWord ضلع $dist", 46f, true, Layout.Alignment.ALIGN_CENTER))
        groups.add(listOf<Block>(GapBlock(14f)))

        val half = listOf(1f, 1f)
        val third = listOf(1f, 1f, 1f)
        groups.add(
            listOf<Block>(
                columns(
                    ctx,
                    listOf("منجانب: ناظم عمومی ایم ایس او ضلع $dist", "زیر صدارت: " + v(f.presided)),
                    half, 30f, false, false, false, Layout.Alignment.ALIGN_NORMAL
                )
            )
        )
        groups.add(
            listOf<Block>(
                columns(
                    ctx,
                    listOf("بجانب: " + v(f.to), "مقام: " + v(f.place)),
                    half, 30f, false, false, false, Layout.Alignment.ALIGN_NORMAL
                )
            )
        )
        groups.add(
            listOf<Block>(
                columns(
                    ctx,
                    listOf("تلاوت: " + v(f.recitation), "اجلاس: " + v(normDigits(f.number)), "سیشن: " + v(f.session)),
                    third, 30f, false, false, false, Layout.Alignment.ALIGN_NORMAL
                )
            )
        )
        groups.add(listOf<Block>(GapBlock(20f)))

        // opening sentence
        val day = weekdayOf(f.date)
        val parts = presidedParts(f.presided)
        val hasBrackets = parts.first.isNotBlank()
        val presName = if (hasBrackets) parts.first else parts.second
        val presRole = if (hasBrackets) parts.second else ""
        val name = if (presName.isBlank()) BLANK else presName
        val roleText = if (presRole.isBlank()) "" else " (" + presRole + ")"
        val timeText = if (f.time.isBlank()) "" else f.time.trim() + " "
        val opening = "مسلم اسٹوڈنٹس آرگنائزیشن ضلع $dist کی مجلس $kindWord کا اجلاس بتاریخ " +
            v(f.date) + " بروز " + (if (day.isEmpty()) BLANK else day) + " " + timeText +
            "مقام " + v(f.place) + " میں زیر صدارت برادر " + name + roleText + " منعقد ہوا۔"
        many(paragraph(ctx, opening, 32f, false, Layout.Alignment.ALIGN_NORMAL))
        groups.add(listOf<Block>(GapBlock(20f)))

        // agenda list: the word ایجنڈا once, then every agenda with its number; دیگر امور is always the last one
        many(paragraph(ctx, "ایجنڈا", 34f, true, Layout.Alignment.ALIGN_NORMAL))
        val listItems = ArrayList<String>()
        f.agendas.forEachIndexed { idx, a ->
            val listTitle = if (idx == 0) FIRST_AGENDA else a.title.trim()
            listItems.add((idx + 1).toString() + "۔ " + listTitle)
        }
        listItems.add((f.agendas.size + 1).toString() + "۔ دیگر امور")
        // the list runs in rows: 1 then 2 beside it, then 3 beside 2, and so on
        for (start in listItems.indices step 3) {
            val rowItems = listItems.subList(start, minOf(start + 3, listItems.size))
            groups.add(listOf<Block>(columns(ctx, rowItems, List(rowItems.size) { 1f }, 28f, false, false, false, Layout.Alignment.ALIGN_NORMAL)))
        }
        groups.add(listOf<Block>(GapBlock(12f)))

        // agendas
        f.agendas.forEachIndexed { idx, a ->
            val title = if (idx == 0) FIRST_AGENDA else a.title.trim()
            val heading = paragraph(
                ctx,
                (idx + 1).toString() + "۔ " + title,
                34f, true, Layout.Alignment.ALIGN_NORMAL
            )
            val decision = paragraph(ctx, a.decision.trim(), 32f, false, Layout.Alignment.ALIGN_NORMAL)
            val first = ArrayList<Block>(heading)
            if (decision.isNotEmpty()) first.add(decision[0])
            groups.add(first)
            for (k in 1 until decision.size) groups.add(listOf(decision[k]))
            if (a.hasTable) {
                groups.add(listOf<Block>(GapBlock(6f)))
                val cols = a.cols.coerceIn(1, 15)
                val rows = a.rows.coerceIn(1, 15)
                val size = (CW / cols / 3.2f).coerceIn(14f, 30f)
                val fr = ArrayList<Float>()
                for (c in 0 until cols) fr.add(1f)
                for (r in 0 until rows) {
                    val cellTexts = ArrayList<String>()
                    for (c in 0 until cols) cellTexts.add(a.cell(r, c))
                    if (r == 0) {
                        groups.add(
                            listOf<Block>(columns(ctx, cellTexts, fr, size * 1.25f, true, true, false, Layout.Alignment.ALIGN_CENTER, AColor.rgb(135, 206, 235)))
                        )
                    } else {
                        groups.add(
                            listOf<Block>(columns(ctx, cellTexts, fr, size, false, true, false, Layout.Alignment.ALIGN_CENTER))
                        )
                    }
                }
            }
            groups.add(listOf<Block>(GapBlock(16f)))
        }

        // other matters
        val points = ArrayList<String>()
        for (line in f.other.split("\n")) {
            if (line.isNotBlank()) points.add(line.trim())
        }
        if (points.isNotEmpty()) {
            val h = paragraph(ctx, "دیگر امور", 34f, true, Layout.Alignment.ALIGN_NORMAL)
            var firstDone = false
            for (pt in points) {
                val lines = paragraph(ctx, "❖ " + pt, 32f, false, Layout.Alignment.ALIGN_NORMAL)
                if (!firstDone) {
                    val g = ArrayList<Block>(h)
                    if (lines.isNotEmpty()) g.add(lines[0])
                    groups.add(g)
                    for (k in 1 until lines.size) groups.add(listOf(lines[k]))
                    firstDone = true
                } else {
                    for (b in lines) groups.add(listOf(b))
                }
            }
            groups.add(listOf<Block>(GapBlock(16f)))
        }

        // signatures: right = from (General Secretary), left = issued by (Information Secretary)
        val sendLines = "منجانب\n" + v(f.sendName) + "\nناظم عمومی ایم ایس او ضلع $dist\n" + v(f.sendMobile)
        val issueLines = "جاری کردہ\n" + v(f.issueName) + "\nناظم اطلاعات ایم ایس او ضلع $dist\n" + v(f.issueMobile)
        groups.add(
            listOf<Block>(
                GapBlock(24f),
                columns(ctx, listOf(sendLines, issueLines), half, 28f, false, false, false, Layout.Alignment.ALIGN_CENTER)
            )
        )

        return RenderedDoc(paginate(groups), f.ref.trim(), f.date.trim(), f.district)
    }

    fun audit(ctx: Context, a: AuditForm): RenderedDoc {
        val dist = DISTRICTS[a.district.coerceIn(0, 6)]
        val groups = ArrayList<List<Block>>()
        val title = "آڈٹ برائے " + a.program.trim()
        for (b in paragraph(ctx, title, 44f, true, Layout.Alignment.ALIGN_CENTER)) groups.add(listOf(b))
        for (b in paragraph(ctx, "ایم ایس او ضلع $dist", 30f, false, Layout.Alignment.ALIGN_CENTER)) groups.add(listOf(b))
        groups.add(listOf<Block>(GapBlock(18f)))

        val fr = listOf(0.12f, 0.58f, 0.30f)
        val inc = sumRows(a.income)
        val exp = sumRows(a.expense)

        // income
        val g1 = ArrayList<Block>()
        g1.addAll(paragraph(ctx, "آمدن", 36f, true, Layout.Alignment.ALIGN_NORMAL))
        g1.add(columns(ctx, listOf("نمبر شمار", "نام", "رقم"), fr, 28f, true, true, true, Layout.Alignment.ALIGN_CENTER))
        var n = 0
        for (r in a.income) {
            if (r.a.isBlank() && r.amount.isBlank()) continue
            n++
            g1.add(
                columns(
                    ctx,
                    listOf(n.toString(), r.a.trim(), if (r.amount.isBlank()) "" else fmtAmount(parseAmount(r.amount))),
                    fr, 28f, false, true, false, Layout.Alignment.ALIGN_CENTER
                )
            )
        }
        g1.add(columns(ctx, listOf("", "کل جمع", fmtAmount(inc)), fr, 28f, true, true, true, Layout.Alignment.ALIGN_CENTER))
        g1.add(GapBlock(22f))
        groups.add(g1)

        // expenses + debt/savings + signature (kept together)
        val g2 = ArrayList<Block>()
        g2.addAll(paragraph(ctx, "اخراجات", 36f, true, Layout.Alignment.ALIGN_NORMAL))
        g2.add(columns(ctx, listOf("نمبر شمار", "تفصیل", "رقم"), fr, 28f, true, true, true, Layout.Alignment.ALIGN_CENTER))
        var m = 0
        for (r in a.expense) {
            if (r.a.isBlank() && r.amount.isBlank()) continue
            m++
            g2.add(
                columns(
                    ctx,
                    listOf(m.toString(), r.a.trim(), if (r.amount.isBlank()) "" else fmtAmount(parseAmount(r.amount))),
                    fr, 28f, false, true, false, Layout.Alignment.ALIGN_CENTER
                )
            )
        }
        g2.add(columns(ctx, listOf("", "کل اخراجات", fmtAmount(exp)), fr, 28f, true, true, true, Layout.Alignment.ALIGN_CENTER))
        g2.add(GapBlock(18f))
        if (exp > inc) {
            g2.addAll(
                paragraph(ctx, "ضلع $dist " + fmtAmount(exp - inc) + " روپے کا مقروض ہے۔", 32f, true, Layout.Alignment.ALIGN_NORMAL)
            )
            if (a.paid) {
                val payer = when (a.paidBy) {
                    0 -> "ضلعی فنڈ"
                    1 -> "ڈویژن"
                    else -> if (a.paidOther.isBlank()) BLANK else a.paidOther.trim()
                }
                g2.addAll(paragraph(ctx, "قرضہ ادا ہو گیا۔ از طرف: " + payer, 32f, false, Layout.Alignment.ALIGN_NORMAL))
            } else {
                g2.addAll(paragraph(ctx, "قرضہ ادا نہیں ہوا۔", 32f, false, Layout.Alignment.ALIGN_NORMAL))
            }
        } else if (inc > exp) {
            g2.addAll(
                paragraph(ctx, "ضلع کے پاس بچت: " + fmtAmount(inc - exp) + " روپے", 32f, true, Layout.Alignment.ALIGN_NORMAL)
            )
        }
        g2.add(GapBlock(40f))
        val sig = "نام: " + v(a.finName) + "\nناظم مالیات ایم ایس او ضلع $dist"
        // right cell empty, signature on the left side
        g2.add(columns(ctx, listOf("", sig), listOf(1f, 1f), 28f, false, false, false, Layout.Alignment.ALIGN_CENTER))
        groups.add(g2)

        return RenderedDoc(paginate(groups), a.ref.trim(), a.date.trim(), a.district)
    }

    private fun paginate(groups: List<List<Block>>): List<List<Placed>> {
        val pages = ArrayList<ArrayList<Placed>>()
        pages.add(ArrayList())
        var y = TOP
        val avail = BOTTOM - TOP
        for (g in groups) {
            var gh = 0f
            for (b in g) gh += b.height
            if (gh <= avail) {
                if (y + gh > BOTTOM && y > TOP) {
                    pages.add(ArrayList())
                    y = TOP
                }
                for (b in g) {
                    pages[pages.size - 1].add(Placed(b, y))
                    y += b.height
                }
            } else {
                for (b in g) {
                    if (y + b.height > BOTTOM && y > TOP) {
                        pages.add(ArrayList())
                        y = TOP
                    }
                    pages[pages.size - 1].add(Placed(b, y))
                    y += b.height
                }
            }
        }
        val out = ArrayList<List<Placed>>()
        for (p in pages) out.add(p)
        return out
    }

    private fun fitDraw(ctx: Context, c: Canvas, text: String, cx: Float, baseline: Float, maxW: Float) {
        if (text.isEmpty()) return
        val p = mkPaint(ctx, 34f, false)
        p.textAlign = Paint.Align.CENTER
        while (p.measureText(text) > maxW && p.textSize > 14f) p.textSize = p.textSize - 2f
        c.drawText(text, cx, baseline, p)
    }

    private fun drawPage(ctx: Context, doc: RenderedDoc, index: Int, c: Canvas, scale: Float) {
        val letter = Letterheads.get(ctx, doc.district)
        c.save()
        c.scale(scale, scale)
        c.drawBitmap(letter, 0f, 0f, BMP_PAINT)
        // reference number (left line) and date (right line), written just above the printed lines
        fitDraw(ctx, c, doc.ref, 212f, 346f, 290f)
        fitDraw(ctx, c, doc.date, 1360f, 350f, 290f)
        for (pl in doc.pages[index]) pl.block.draw(c, pl.y)
        if (doc.pageCount > 1) {
            val p = mkPaint(ctx, 28f, false)
            p.textAlign = Paint.Align.CENTER
            c.drawText("صفحہ " + (index + 1).toString(), PW / 2f, 2162f, p)
        }
        c.restore()
    }

    fun pageBitmap(ctx: Context, doc: RenderedDoc, index: Int, widthPx: Int): Bitmap {
        val h = (widthPx * PH / PW).toInt()
        val bmp = Bitmap.createBitmap(widthPx, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(AColor.WHITE)
        drawPage(ctx, doc, index, c, widthPx / PW)
        return bmp
    }

    private fun safeName(s: String): String {
        var t = s.trim()
        for (ch in "\\/:*?\"<>|") t = t.replace(ch.toString(), "")
        t = t.trim()
        return if (t.isEmpty()) "MSO DIGITAL" else t
    }

    // returns where the file was saved, or null on failure
    fun savePdf(ctx: Context, doc: RenderedDoc, name: String): String? {
        val pdf = PdfDocument()
        try {
            for (i in 0 until doc.pageCount) {
                val info = PdfDocument.PageInfo.Builder(595, 842, i + 1).create()
                val page = pdf.startPage(info)
                drawPage(ctx, doc, i, page.canvas, 595f / PW)
                pdf.finishPage(page)
            }
            val fname = safeName(name) + ".pdf"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues()
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fname)
                values.put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                val uri = ctx.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null
                val out = ctx.contentResolver.openOutputStream(uri) ?: return null
                out.use { pdf.writeTo(it) }
                return "Downloads/$fname"
            } else {
                val dir: File = ctx.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: ctx.filesDir
                val f = File(dir, fname)
                FileOutputStream(f).use { pdf.writeTo(it) }
                return f.absolutePath
            }
        } catch (e: Exception) {
            return null
        } finally {
            pdf.close()
        }
    }
}
