package com.mso.digital.ui

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateOf
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale

val DISTRICTS: List<String> = listOf("سینٹرل", "کیماڑی", "کورنگی", "ایسٹ", "ویسٹ", "ساؤتھ", "ملیر")
val DISTRICTS_EN: List<String> = listOf("Central", "Keamari", "Korangi", "East", "West", "South", "Malir")
val DAYS_UR: List<String> = listOf("اتوار", "پیر", "منگل", "بدھ", "جمعرات", "جمعہ", "ہفتہ")
const val FIRST_AGENDA = "سابقہ کارکردگی"

fun letterheadKeyOf(districtIndex: Int): String {
    val idx = districtIndex.coerceIn(0, DISTRICTS_EN.lastIndex)
    return DISTRICTS_EN[idx].lowercase(Locale.US)
}

data class Agenda(
    val title: String = "",
    val decision: String = "",
    val hasTable: Boolean = false,
    val rows: Int = 3,
    val cols: Int = 3,
    val cells: List<String> = emptyList()
) {
    fun cell(r: Int, c: Int): String = cells.getOrElse(r * 15 + c) { "" }

    fun withCell(r: Int, c: Int, v: String): Agenda {
        val l = ArrayList<String>(cells)
        while (l.size < 225) l.add("")
        l[r * 15 + c] = v
        return copy(cells = l)
    }
}

data class FayForm(
    val district: Int = 0,
    val ref: String = "",
    val date: String = "",
    val kind: Int = 0,
    val number: String = "",
    val session: String = "",
    val to: String = "",
    val recitation: String = "",
    val presided: String = "",
    val place: String = "",
    val time: String = "",
    val agendas: List<Agenda> = listOf(Agenda(title = FIRST_AGENDA)),
    val other: String = "",
    val sendName: String = "",
    val sendMobile: String = "",
    val issueName: String = "",
    val issueMobile: String = ""
)

data class Row2(val a: String = "", val amount: String = "")

data class AuditForm(
    val district: Int = 0,
    val program: String = "",
    val ref: String = "",
    val date: String = "",
    val income: List<Row2> = listOf(Row2()),
    val expense: List<Row2> = listOf(Row2()),
    val paid: Boolean = false,
    val paidBy: Int = 0,
    val paidOther: String = "",
    val finName: String = ""
)

data class Record(
    val id: Long,
    val type: String,
    val title: String,
    val created: Long,
    val data: String,
    val number: String
)

// ---------- helpers ----------

fun normDigits(s: String): String {
    val sb = StringBuilder()
    for (ch in s) {
        if (ch in '\u06F0'..'\u06F9') {
            sb.append('0' + (ch - '\u06F0'))
        } else if (ch in '\u0660'..'\u0669') {
            sb.append('0' + (ch - '\u0660'))
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

fun normUrdu(s: String): String {
    val sb = StringBuilder()
    for (ch in normDigits(s).lowercase(Locale.US)) {
        if (ch == 'ي' || ch == 'ى' || ch == 'ے') {
            sb.append('ی')
        } else if (ch == 'ك') {
            sb.append('ک')
        } else if (ch == 'ھ' || ch == 'ۃ' || ch == 'ة') {
            sb.append('ہ')
        } else if (ch == 'أ' || ch == 'إ' || ch == 'آ') {
            sb.append('ا')
        } else if (ch in '\u064B'..'\u065F' || ch == '\u0670' || ch == '\u0612' || ch == '\u0613') {
            // diacritics: skip
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

fun parseAmount(s: String): Long {
    val t = normDigits(s).replace(",", "").replace("،", "").trim()
    val ip = t.substringBefore('.')
    return ip.filter { it.isDigit() }.toLongOrNull() ?: 0L
}

fun fmtAmount(v: Long): String = String.format(Locale.US, "%,d", v)

fun todayStr(): String {
    val c = Calendar.getInstance()
    return String.format(
        Locale.US, "%02d-%02d-%04d",
        c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.MONTH) + 1, c.get(Calendar.YEAR)
    )
}

fun weekdayOf(date: String): String {
    val m = Regex("""(\d{1,2})\D+(\d{1,2})\D+(\d{4})""").find(normDigits(date)) ?: return ""
    return try {
        val d = m.groupValues[1].toInt()
        val mo = m.groupValues[2].toInt()
        val y = m.groupValues[3].toInt()
        val cal = GregorianCalendar(y, mo - 1, d)
        cal.isLenient = false
        val w = cal.get(Calendar.DAY_OF_WEEK)
        DAYS_UR[w - 1]
    } catch (e: Exception) {
        ""
    }
}

// "عہدہ (نام)" -> Pair(عہدہ, نام)
fun presidedParts(s: String): Pair<String, String> {
    val t = s.trim()
    val i = t.indexOf('(')
    val j = t.lastIndexOf(')')
    return if (i >= 0 && j > i) {
        Pair(t.substring(0, i).trim(), t.substring(i + 1, j).trim())
    } else {
        Pair("", t)
    }
}

fun missingFay(f: FayForm): List<String> {
    val l = ArrayList<String>()
    if (f.ref.isBlank()) l.add("حوالہ نمبر")
    if (f.date.isBlank()) l.add("تاریخ")
    if (f.number.isBlank()) l.add("اجلاس نمبر")
    if (f.sendName.isBlank()) l.add("منجانب کا نام")
    if (f.issueName.isBlank()) l.add("جاری کردہ کا نام")
    return l
}

fun missingAud(a: AuditForm): List<String> {
    val l = ArrayList<String>()
    if (a.ref.isBlank()) l.add("حوالہ نمبر")
    if (a.date.isBlank()) l.add("تاریخ")
    if (a.finName.isBlank()) l.add("ناظم مالیات کا نام")
    return l
}

fun sumRows(rows: List<Row2>): Long {
    var t = 0L
    for (r in rows) t += parseAmount(r.amount)
    return t
}

// ---------- JSON ----------

fun agendaToJson(a: Agenda): JSONObject {
    val o = JSONObject()
    o.put("t", a.title)
    o.put("d", a.decision)
    o.put("h", a.hasTable)
    o.put("r", a.rows)
    o.put("c", a.cols)
    val arr = JSONArray()
    for (s in a.cells) arr.put(s)
    o.put("x", arr)
    return o
}

fun agendaFromJson(o: JSONObject): Agenda {
    val arr = o.optJSONArray("x")
    val list = ArrayList<String>()
    if (arr != null) {
        for (i in 0 until arr.length()) list.add(arr.optString(i))
    }
    return Agenda(
        title = o.optString("t"),
        decision = o.optString("d"),
        hasTable = o.optBoolean("h", false),
        rows = o.optInt("r", 3).coerceIn(1, 15),
        cols = o.optInt("c", 3).coerceIn(1, 15),
        cells = list
    )
}

fun fayToJson(f: FayForm): JSONObject {
    val o = JSONObject()
    o.put("district", f.district)
    o.put("ref", f.ref)
    o.put("date", f.date)
    o.put("kind", f.kind)
    o.put("number", f.number)
    o.put("session", f.session)
    o.put("to", f.to)
    o.put("recitation", f.recitation)
    o.put("presided", f.presided)
    o.put("place", f.place)
    o.put("time", f.time)
    o.put("other", f.other)
    o.put("sendName", f.sendName)
    o.put("sendMobile", f.sendMobile)
    o.put("issueName", f.issueName)
    o.put("issueMobile", f.issueMobile)
    val arr = JSONArray()
    for (a in f.agendas) arr.put(agendaToJson(a))
    o.put("agendas", arr)
    return o
}

fun fayFromJson(s: String): FayForm {
    return try {
        val o = JSONObject(s)
        val arr = o.optJSONArray("agendas")
        val list = ArrayList<Agenda>()
        if (arr != null) {
            for (i in 0 until arr.length()) list.add(agendaFromJson(arr.getJSONObject(i)))
        }
        if (list.isEmpty()) list.add(Agenda(title = FIRST_AGENDA))
        list[0] = list[0].copy(title = FIRST_AGENDA)
        FayForm(
            district = o.optInt("district", 0).coerceIn(0, 6),
            ref = o.optString("ref"),
            date = o.optString("date"),
            kind = o.optInt("kind", 0),
            number = o.optString("number"),
            session = o.optString("session"),
            to = o.optString("to"),
            recitation = o.optString("recitation"),
            presided = o.optString("presided"),
            place = o.optString("place"),
            time = o.optString("time"),
            agendas = list,
            other = o.optString("other"),
            sendName = o.optString("sendName"),
            sendMobile = o.optString("sendMobile"),
            issueName = o.optString("issueName"),
            issueMobile = o.optString("issueMobile")
        )
    } catch (e: Exception) {
        FayForm()
    }
}

private fun rowsToJson(rows: List<Row2>): JSONArray {
    val arr = JSONArray()
    for (r in rows) {
        val o = JSONObject()
        o.put("a", r.a)
        o.put("m", r.amount)
        arr.put(o)
    }
    return arr
}

private fun rowsFromJson(arr: JSONArray?): List<Row2> {
    val list = ArrayList<Row2>()
    if (arr != null) {
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(Row2(o.optString("a"), o.optString("m")))
        }
    }
    if (list.isEmpty()) list.add(Row2())
    return list
}

fun auditToJson(a: AuditForm): JSONObject {
    val o = JSONObject()
    o.put("district", a.district)
    o.put("program", a.program)
    o.put("ref", a.ref)
    o.put("date", a.date)
    o.put("paid", a.paid)
    o.put("paidBy", a.paidBy)
    o.put("paidOther", a.paidOther)
    o.put("finName", a.finName)
    o.put("income", rowsToJson(a.income))
    o.put("expense", rowsToJson(a.expense))
    return o
}

fun auditFromJson(s: String): AuditForm {
    return try {
        val o = JSONObject(s)
        AuditForm(
            district = o.optInt("district", 0).coerceIn(0, 6),
            program = o.optString("program"),
            ref = o.optString("ref"),
            date = o.optString("date"),
            income = rowsFromJson(o.optJSONArray("income")),
            expense = rowsFromJson(o.optJSONArray("expense")),
            paid = o.optBoolean("paid", false),
            paidBy = o.optInt("paidBy", 0),
            paidOther = o.optString("paidOther"),
            finName = o.optString("finName")
        )
    } catch (e: Exception) {
        AuditForm()
    }
}

// ---------- storage (phone memory) ----------

object Store {
    private var prefs: SharedPreferences? = null
    private val fayState = mutableStateOf(FayForm())
    private val audState = mutableStateOf(AuditForm())
    private val recState = mutableStateOf<List<Record>>(emptyList())

    val fay: FayForm get() = fayState.value
    val aud: AuditForm get() = audState.value
    val records: List<Record> get() = recState.value

    fun init(ctx: Context) {
        val p = ctx.applicationContext.getSharedPreferences("mso_digital", Context.MODE_PRIVATE)
        prefs = p
        val fs = p.getString("fay", null)
        if (fs != null) fayState.value = fayFromJson(fs)
        val au = p.getString("aud", null)
        if (au != null) audState.value = auditFromJson(au)
        val rs = p.getString("records", null)
        if (rs != null) recState.value = recordsFromJson(rs)
    }

    fun setFay(f: FayForm) {
        fayState.value = f
        prefs?.edit()?.putString("fay", fayToJson(f).toString())?.apply()
    }

    fun updFay(fn: (FayForm) -> FayForm) {
        setFay(fn(fay))
    }

    fun setAud(a: AuditForm) {
        audState.value = a
        prefs?.edit()?.putString("aud", auditToJson(a).toString())?.apply()
    }

    fun updAud(fn: (AuditForm) -> AuditForm) {
        setAud(fn(aud))
    }

    // new record: forms become empty but these fields stay
    fun startNew() {
        val f = fay
        setFay(
            FayForm(
                district = f.district, kind = f.kind, session = f.session, to = f.to,
                recitation = f.recitation, presided = f.presided, place = f.place, time = f.time,
                sendName = f.sendName, sendMobile = f.sendMobile,
                issueName = f.issueName, issueMobile = f.issueMobile
            )
        )
        val a = aud
        setAud(AuditForm(district = a.district, finName = a.finName))
    }

    fun loadRecord(r: Record) {
        if (r.type == "fay") setFay(fayFromJson(r.data)) else setAud(auditFromJson(r.data))
    }

    fun addRecord(type: String, title: String, data: String, number: String): Boolean {
        for (r in records) {
            if (r.type == type && r.data == data) return false
        }
        val rec = Record(System.currentTimeMillis(), type, title, System.currentTimeMillis(), data, number)
        saveRecords(listOf(rec) + records)
        return true
    }

    fun deleteRecord(id: Long) {
        saveRecords(records.filter { it.id != id })
    }

    private fun saveRecords(list: List<Record>) {
        recState.value = list
        val arr = JSONArray()
        for (r in list) {
            val o = JSONObject()
            o.put("id", r.id)
            o.put("type", r.type)
            o.put("title", r.title)
            o.put("created", r.created)
            o.put("data", r.data)
            o.put("number", r.number)
            arr.put(o)
        }
        prefs?.edit()?.putString("records", arr.toString())?.apply()
    }

    private fun recordsFromJson(s: String): List<Record> {
        val list = ArrayList<Record>()
        try {
            val arr = JSONArray(s)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    Record(
                        o.optLong("id"), o.optString("type"), o.optString("title"),
                        o.optLong("created"), o.optString("data"), o.optString("number")
                    )
                )
            }
        } catch (e: Exception) {
            // ignore broken data
        }
        return list
    }
}
