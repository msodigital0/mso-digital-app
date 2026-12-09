package com.mso.digital.ui

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

data class District(val key: String, val label: String)

val districtList = listOf(
    District("central", "ضلع سینٹرل"),
    District("keamari", "ضلع کیماڑی"),
    District("korangi", "ضلع کورنگی"),
    District("east", "ضلع ایسٹ"),
    District("west", "ضلع ویسٹ"),
    District("south", "ضلع ساؤتھ"),
    District("malir", "ضلع ملیر")
)

// Loads a drawable by its file name (without extension). Returns null if it is missing,
// so the app never crashes when an image has not been added yet.
fun loadDrawableBitmap(context: Context, name: String, sample: Int): ImageBitmap? {
    val id = context.resources.getIdentifier(name, "drawable", context.packageName)
    if (id == 0) return null
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    return BitmapFactory.decodeResource(context.resources, id, options)?.asImageBitmap()
}
