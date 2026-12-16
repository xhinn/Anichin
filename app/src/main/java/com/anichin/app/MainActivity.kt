package com.anichin.app

import android.graphics.Color
import android.os.Bundle
import androidx.compose.runtime.LaunchedEffect
import com.anichin.app.data.Simpanan
import com.anichin.app.ui.Mode
import androidx.activity.SystemBarStyle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.anichin.app.ui.Aplikasi
import com.anichin.app.ui.TemaAnichin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Mode.pilihan = Simpanan.modeTampilan(this)
        val bukaId = intent?.getIntExtra("bukaId", 0) ?: 0
        val episode = intent?.getIntExtra("episode", 1) ?: 1
        setContent {
            TemaAnichin {
                val gelap = Mode.gelap
                // Ikon status bar dan navigasi mengikuti mode.
                LaunchedEffect(gelap) {
                    val gaya = if (gelap) SystemBarStyle.dark(Color.TRANSPARENT)
                        else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    enableEdgeToEdge(statusBarStyle = gaya, navigationBarStyle = gaya)
                }
                Aplikasi(bukaId, episode)
            }
        }
    }
}
