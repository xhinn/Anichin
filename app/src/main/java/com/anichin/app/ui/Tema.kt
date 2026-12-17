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
import androidx.compose.material3.Shapes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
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

// Palet 2026: gelap sedalam OLED, terang bersih, aksen koral-merah hidup.
val Krem: Color get() = w(0xFFF7F6F4, 0xFF0B0B0D)       // latar
val KremGelap: Color get() = w(0xFFECEAE6, 0xFF222227)  // isian lembut
val Kartu: Color get() = w(0xFFFFFFFF, 0xFF16161A)
val Tinta: Color get() = w(0xFF16151A, 0xFFF4F3F6)
val TintaLembut: Color get() = w(0xFF6B6975, 0xFF9E9CA8)
val Vermillion: Color get() = w(0xFFE5361C, 0xFFFF4B33)
val Garis: Color get() = w(0xFFE6E4E0, 0xFF2A2A31)
val Putih = Color(0xFFFFFFFF) // selalu putih: di atas merah, poster, dan video

private val tipografi = Typography(
    displaySmall = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 34.sp, lineHeight = 38.sp, letterSpacing = (-0.8).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, lineHeight = 30.sp, letterSpacing = (-0.5).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 24.sp, letterSpacing = (-0.3).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 20.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
    labelMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
)

private val bentuk = Shapes(
    extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp), large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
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
        outline = Garis, outlineVariant = Garis,
        // Dialog, lembar bawah, dan menu netral, tanpa semburat ungu bawaan.
        surfaceTint = Color.Transparent,
        surfaceContainerLowest = Kartu, surfaceContainerLow = Kartu,
        surfaceContainer = Kartu, surfaceContainerHigh = Kartu,
        surfaceContainerHighest = KremGelap,
        secondaryContainer = KremGelap, onSecondaryContainer = Tinta,
        primaryContainer = KremGelap, onPrimaryContainer = Tinta,
    )
    MaterialTheme(colorScheme = skema, typography = tipografi, shapes = bentuk) {
        Surface(color = Krem, contentColor = Tinta, content = isi)
    }
}
