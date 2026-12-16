package com.anichin.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.anichin.app.data.Judul
import com.anichin.app.data.Simpanan
import com.anichin.app.data.Sumber
import com.anichin.app.data.labelGenre
import com.anichin.app.data.labelStatus

@Composable
fun LayarDetail(judul: Judul, onKembali: () -> Unit, onPutar: (Int) -> Unit) {
    val ctx = LocalContext.current
    // Pra-ambil calon + segmen pertama selagi penonton membaca detail.
    LaunchedEffect(judul.id) {
        val ep = Simpanan.progresJudul(ctx, judul.id)?.episode ?: 1
        Sumber.praAmbil(judul.id, ep, judul.cadanganId, judul.cadanganRute,
            bersihTambahan = judul.bersihTambahan,
            tolakPenyedia = judul.tolakPenyedia,
            cadanganEpisode = judul.cadanganEpisode, kompiSlug = judul.kompiSlug)
    }
    var favorit by remember { mutableStateOf(judul.id in Simpanan.favorit(ctx)) }
    val progres = remember { Simpanan.progresJudul(ctx, judul.id) }
    Column(Modifier.fillMaxSize().background(Krem).verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().aspectRatio(16f / 10f).background(KremGelap)) {
            AsyncImage(judul.banner.ifBlank { judul.poster }, judul.judul,
                Modifier.matchParentSize(), contentScale = ContentScale.Crop)
            Box(Modifier.matchParentSize().background(Brush.verticalGradient(
                listOf(Color(0x33000000), Color.Transparent, Krem),
                startY = 0f, endY = 900f)))
            Box(Modifier.statusBarsPadding().padding(16.dp).size(42.dp)
                .clip(CircleShape).background(Color(0xB3FFFFFF))
                .clickable { onKembali() }, Alignment.Center) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali", tint = Tinta)
            }
        }
        Column(Modifier.padding(horizontal = 20.dp)) {
            Text(judul.judul, style = MaterialTheme.typography.displaySmall)
            if (judul.romaji.isNotBlank() && judul.romaji != judul.judul)
                Text(judul.romaji, style = MaterialTheme.typography.bodyMedium, color = TintaLembut)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (judul.skor > 0) {
                    Icon(Icons.Filled.Star, null, tint = Color(0xFFF0A500),
                        modifier = Modifier.size(18.dp))
                    Text(" %.1f  ".format(judul.skor), fontWeight = FontWeight.Bold)
                }
                Text(listOfNotNull(
                    judul.tahun.takeIf { it > 0 }?.toString(),
                    judul.episode.takeIf { it > 0 }?.let { "$it episode" },
                    judul.status.takeIf { it.isNotBlank() }?.let { labelStatus(it) },
                ).joinToString(" · "), color = TintaLembut,
                    style = MaterialTheme.typography.bodyMedium)
            }
            if (judul.genre.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    judul.genre.take(4).forEach { g ->
                        Box(Modifier.clip(RoundedCornerShape(50)).background(Putih)
                            .padding(horizontal = 12.dp, vertical = 6.dp)) {
                            Text(labelGenre(g), fontSize = 12.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { onPutar(progres?.episode ?: 1) },
                    Modifier.weight(1f).height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Vermillion),
                    shape = RoundedCornerShape(50)) {
                    Icon(Icons.Filled.PlayArrow, null, tint = Putih)
                    Text(if (progres != null) " Lanjut Ep ${progres.episode}" else " Putar",
                        color = Putih, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                OutlinedButton(onClick = { favorit = Simpanan.ubahFavorit(ctx, judul.id) },
                    Modifier.height(52.dp), shape = RoundedCornerShape(50)) {
                    Icon(if (favorit) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        null, tint = Vermillion)
                    Text(if (favorit) " Tersimpan" else " Daftar Saya", color = Tinta)
                }
            }
            if (judul.sinopsis.isNotBlank()) {
                Spacer(Modifier.height(18.dp))
                Text(judul.sinopsis, style = MaterialTheme.typography.bodyMedium,
                    color = TintaLembut)
            }
            Spacer(Modifier.height(22.dp))
            JudulBagian("Episode", Modifier.padding(horizontal = 0.dp))
            Spacer(Modifier.height(12.dp))
            val eps = judul.episodeTampil
            LazyVerticalGrid(GridCells.Fixed(5), Modifier.height(
                ((eps.size + 4) / 5 * 62).dp.coerceAtMost(420.dp)),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)) {
                items(eps) { ep ->
                    val aktif = ep == (progres?.episode ?: 1)
                    Box(Modifier.height(52.dp).clip(RoundedCornerShape(14.dp))
                        .background(if (aktif) Vermillion else Putih)
                        .clickable { onPutar(ep) }, Alignment.Center) {
                        Text(ep.toString(), fontWeight = FontWeight.Bold,
                            color = if (aktif) Putih else Tinta)
                    }
                }
            }
        }
    }
}
