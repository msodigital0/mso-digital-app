package com.mso.digital.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.mso.digital.R
import kotlinx.coroutines.delay

// First screen after opening the app. It shows the advertisement image
// (file: app/src/main/res/drawable-nodpi/splash_ad.jpg) for 4 seconds.
// If the file is missing, the app icon is shown instead.
@Composable
fun SplashScreen(onDone: () -> Unit) {
    val context = LocalContext.current
    val ad = remember { loadDrawableBitmap(context, "splash_ad", 1) }

    LaunchedEffect(Unit) {
        delay(4000)
        onDone()
    }

    Box(
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
        contentAlignment = Alignment.Center
    ) {
        if (ad != null) {
            Image(
                bitmap = ad,
                contentDescription = null,
    Box(
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        } else {
            Image(
                painter = painterResource(id = R.mipmap.ic_launcher),
                contentDescription = null,
    Box(
                modifier = Modifier.size(160.dp)
            )
        }
    }
}
