package com.anichin.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Desain4 editorial krem/merah: latar krem gading, tinta hitam hangat, aksen vermillion.
val Krem = Color(0xFFF7F2E9)
val KremGelap = Color(0xFFEEE5D3)
val Tinta = Color(0xFF1A1611)
val TintaLembut = Color(0xFF6B6257)
val Vermillion = Color(0xFFD93A22)
val Garis = Color(0xFFE3D9C6)
val Putih = Color(0xFFFFFFFF)

private val skema = lightColorScheme(
    primary = Vermillion, onPrimary = Putih,
    background = Krem, onBackground = Tinta,
    surface = Putih, onSurface = Tinta,
    surfaceVariant = KremGelap, onSurfaceVariant = TintaLembut,
    outline = Garis,
)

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
    MaterialTheme(colorScheme = skema, typography = tipografi, content = isi)
}
