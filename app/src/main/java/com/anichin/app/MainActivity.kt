package com.anichin.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.anichin.app.ui.Aplikasi
import com.anichin.app.ui.TemaAnichin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Ikon status bar selalu gelap karena latar aplikasi terang.
        val terang = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = terang, navigationBarStyle = terang)
        val bukaId = intent?.getIntExtra("bukaId", 0) ?: 0
        val episode = intent?.getIntExtra("episode", 1) ?: 1
        setContent { TemaAnichin { Aplikasi(bukaId, episode) } }
    }
}
