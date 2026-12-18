package com.animekit.app.ui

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.platform.LocalContext
import com.animekit.app.data.Judul

/** Avatar/logo A kuning Animekit. */
@Composable
fun LogoAnimekit(ukuran: Int = 36) {
    Box(Modifier.size(ukuran.dp).clip(CircleShape).background(Kuning),
        contentAlignment = Alignment.Center) {
        Text("A", color = Hitam, fontWeight = FontWeight.ExtraBold,
            fontSize = (ukuran * 0.52).sp)
    }
}

@Composable
fun JudulBagian(teks: String, modifier: Modifier = Modifier) {
    Text(teks, modifier.padding(horizontal = 16.dp),
        style = MaterialTheme.typography.titleLarge, color = Putih,
        maxLines = 2, overflow = TextOverflow.Ellipsis)
}

/** Lencana kuning kecil di pojok poster (EP BARU / BARU / EKSKLUSIF). */
@Composable
fun Lencana(teks: String, modifier: Modifier = Modifier) {
    Text(teks, modifier.clip(RoundedCornerShape(6.dp)).background(Kuning)
        .padding(horizontal = 7.dp, vertical = 3.dp),
        color = Hitam, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold,
        maxLines = 1)
}

@Composable
fun KartuPoster(judul: Judul, peringkat: Int = 0, lebar: Int = 132,
                lencana: String? = null, onKlik: () -> Unit) {
    if (peringkat > 0) {
        // Sedang Trending: nomor besar berongga di kiri bawah poster.
        Row(Modifier.clickable { onKlik() }, verticalAlignment = Alignment.Bottom) {
            Text(peringkat.toString(),
                style = TextStyle(color = Putih, fontSize = 72.sp,
                    fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic,
                    drawStyle = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f)),
                modifier = Modifier.offset(x = 6.dp, y = 6.dp))
            Column(Modifier.width(lebar.dp)) {
                Box(Modifier.fillMaxWidth().aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(8.dp)).background(KremGelap)) {
                    Gambar(judul.poster, judul.judul, Modifier.matchParentSize(),
                        contentScale = ContentScale.Crop)
                    if (lencana != null) Lencana(lencana,
                        Modifier.align(Alignment.TopStart).padding(6.dp))
                }
                Spacer(Modifier.height(6.dp))
                Text(judul.judul, color = Putih, fontSize = 14.sp, lineHeight = 18.sp,
                    minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        return
    }
    Column(Modifier.width(lebar.dp).clickable { onKlik() }) {
        Box(Modifier.fillMaxWidth().aspectRatio(2f / 3f)
            .clip(RoundedCornerShape(8.dp)).background(KremGelap)) {
            Gambar(judul.poster, judul.judul, Modifier.matchParentSize(),
                contentScale = ContentScale.Crop)
            if (lencana != null) Lencana(lencana,
                Modifier.align(Alignment.TopStart).padding(6.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(judul.judul, color = Putih, fontSize = 14.sp, lineHeight = 18.sp,
            minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

/** Ruang kosong bawah daftar. Scaffold sudah memberi inset menu bawah + navigasi sistem. */
@Composable
fun ruangBawah(): Dp = 24.dp

/** Gambar dengan crossfade, placeholder, dan latar saat gagal dimuat. */
@Composable
fun Gambar(url: String, deskripsi: String?, modifier: Modifier = Modifier,
           contentScale: ContentScale = ContentScale.Fit) {
    val ctx = LocalContext.current
    val permintaan = remember(url) {
        ImageRequest.Builder(ctx).data(url.ifBlank { null }).crossfade(300).build()
    }
    val dasar = ColorPainter(KremGelap)
    AsyncImage(permintaan, deskripsi, modifier, placeholder = dasar, error = dasar,
        fallback = dasar, contentScale = contentScale)
}

val POLA_MUSIM = listOf(
    Regex("""(?i)season\s*(\d+)"""),
    Regex("""(?i)(\d+)(?:st|nd|rd|th)\s+season"""),
)

/** "Musim N Episode M" bila musim terbaca dari judul; selain itu "Episode M". */
fun labelEpisode(judul: String, ep: Int): String {
    val musim = POLA_MUSIM.firstNotNullOfOrNull { it.find(judul)?.groupValues?.get(1) }
    return if (musim != null) "Musim $musim Episode $ep" else "Episode $ep"
}
