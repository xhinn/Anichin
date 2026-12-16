package com.anichin.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.anichin.app.data.Judul
import com.anichin.app.data.labelGenre

@Composable
fun LogoAnichin(ukuran: Int = 36) {
    Box(Modifier.size(ukuran.dp).clip(CircleShape).background(Vermillion),
        contentAlignment = Alignment.Center) {
        Text("A", color = Putih, fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold, fontSize = (ukuran * 0.55).sp)
    }
}

@Composable
fun JudulBagian(teks: String, modifier: Modifier = Modifier) {
    Column(modifier.padding(horizontal = 20.dp)) {
        Text(teks, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(4.dp))
        Box(Modifier.width(36.dp).height(3.dp).clip(RoundedCornerShape(2.dp)).background(Vermillion))
    }
}

@Composable
fun KartuPoster(judul: Judul, peringkat: Int = 0, lebar: Int = 132, onKlik: () -> Unit) {
    Column(Modifier.width(lebar.dp).clickable { onKlik() }) {
        Box(Modifier.fillMaxWidth().aspectRatio(2f / 3f)
            .shadow(6.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp)).background(KremGelap)) {
            AsyncImage(judul.poster, judul.judul, Modifier.matchParentSize(),
                contentScale = ContentScale.Crop)
            Box(Modifier.matchParentSize().background(
                Brush.verticalGradient(listOf(Color.Transparent, Color(0x66000000)),
                    startY = 220f)))
            if (peringkat > 0) Text(peringkat.toString(),
                color = Putih, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                fontSize = 34.sp, modifier = Modifier.align(Alignment.BottomStart)
                    .padding(start = 8.dp, bottom = 2.dp))
            if (judul.skor > 0) Row(Modifier.align(Alignment.TopEnd).padding(6.dp)
                .clip(RoundedCornerShape(8.dp)).background(Color(0xB31A1611))
                .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Star, null, tint = Color(0xFFFFC94D), modifier = Modifier.size(12.dp))
                Text(" %.1f".format(judul.skor), color = Putih, fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(judul.judul, style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 17.sp),
            fontWeight = FontWeight.SemiBold, minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis)
        val meta = listOfNotNull(
            judul.tahun.takeIf { it > 0 }?.toString(),
            judul.genre.firstOrNull()?.let { labelGenre(it) },
            judul.episode.takeIf { it > 0 }?.let { "$it ep" }).joinToString(" · ")
        if (meta.isNotBlank()) Text(meta, style = MaterialTheme.typography.bodySmall, color = TintaLembut)
    }
}

/** Ruang kosong di bawah daftar supaya isi tidak tertutup navigasi melayang. */
@Composable
fun ruangBawah(): Dp =
    96.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
