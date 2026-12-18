package com.animekit.app

import android.graphics.Color
import android.os.Bundle
import androidx.compose.runtime.LaunchedEffect
import com.animekit.app.data.Simpanan
import com.animekit.app.ui.Mode
import androidx.activity.SystemBarStyle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.animekit.app.ui.Aplikasi
import com.animekit.app.ui.TemaAnimekit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Mode.pilihan = Simpanan.modeTampilan(this)
        val bukaId = intent?.getIntExtra("bukaId", 0) ?: 0
        val episode = intent?.getIntExtra("episode", 1) ?: 1
        setContent {
            TemaAnimekit {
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
