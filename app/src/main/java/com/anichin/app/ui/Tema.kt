package com.anichin.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Warna mengikuti mode. Dibaca lewat getter agar layar ikut berubah saat mode diganti.
object Mode {
    const val SISTEM = 0
    const val TERANG = 1
    const val GELAP = 2
    var pilihan by mutableIntStateOf(SISTEM)
    var gelap by mutableStateOf(false)
}

private fun w(terang: Long, gelap: Long) = Color(if (Mode.gelap) gelap else terang)

val Krem: Color get() = w(0xFFFAF8F5, 0xFF0F0E0D)       // latar
val KremGelap: Color get() = w(0xFFEDE9E3, 0xFF2A2724)  // isian lembut
val Kartu: Color get() = w(0xFFFFFFFF, 0xFF1C1A18)
val Tinta: Color get() = w(0xFF1A1715, 0xFFF3EFEA)
val TintaLembut: Color get() = w(0xFF6F6861, 0xFFA8A099)
val Vermillion: Color get() = w(0xFFD93A22, 0xFFE64B32)
val Garis: Color get() = w(0xFFE8E3DC, 0xFF35312D)
val Putih = Color(0xFFFFFFFF) // selalu putih: di atas merah, poster, dan video

private val tipografi = Typography(
    displaySmall = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 34.sp, lineHeight = 38.sp),
    headlineMedium = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 30.sp),
    titleLarge = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 21.sp, lineHeight = 25.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 20.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
)

@Composable
fun TemaAnichin(isi: @Composable () -> Unit) {
    val gelap = when (Mode.pilihan) {
        Mode.TERANG -> false
        Mode.GELAP -> true
        else -> isSystemInDarkTheme()
    }
    if (Mode.gelap != gelap) Mode.gelap = gelap
    val dasar = if (gelap) darkColorScheme() else lightColorScheme()
    val skema = dasar.copy(
        primary = Vermillion, onPrimary = Putih,
        background = Krem, onBackground = Tinta,
        surface = Kartu, onSurface = Tinta,
        surfaceVariant = KremGelap, onSurfaceVariant = TintaLembut,
        outline = Garis,
    )
    MaterialTheme(colorScheme = skema, typography = tipografi) {
        Surface(color = Krem, contentColor = Tinta, content = isi)
    }
}
