package com.animekit.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.animekit.app.data.DebugWaktu // DEBUG-WAKTU
import com.animekit.app.data.Judul
import com.animekit.app.data.Simpanan
import com.animekit.app.data.Sumber
import com.animekit.app.data.labelGenre
import com.animekit.app.data.labelFormat
import com.animekit.app.data.labelStatus

private const val PER_RENTANG = 30

@Composable
fun LayarDetail(judul: Judul, onKembali: () -> Unit, onPutar: (Int) -> Unit) {
    val ctx = LocalContext.current
    // Pra-ambil calon + segmen pertama selagi penonton membaca detail.
    LaunchedEffect(judul.id) {
        val ep = Simpanan.progresJudul(ctx, judul.id)?.episode ?: judul.episodePertama
        Sumber.hangatkanServer(judul.id, ep)
        Sumber.praAmbil(judul.id, ep, judul.cadanganId, judul.cadanganRute,
            bersihTambahan = judul.bersihTambahan,
            tolakPenyedia = judul.tolakPenyedia,
            cadanganEpisode = judul.cadanganEpisode,
            judulTeks = judul.judul, donghua = "donghua" in judul.baris,
            ctx = ctx)
    }
    var favorit by remember { mutableStateOf(judul.id in Simpanan.favorit(ctx)) }
    var nilai by remember { mutableIntStateOf(Simpanan.nilai(ctx, judul.id)) }
    var unduhInfo by remember { mutableStateOf(false) }
    val progres = remember { Simpanan.progresJudul(ctx, judul.id) }
    val epAktif = progres?.episode ?: judul.episodePertama
    if (unduhInfo) AlertDialog(
        onDismissRequest = { unduhInfo = false },
        title = { Text("Unduhan") },
        text = { Text("Unduhan offline belum tersedia di versi ini. " +
            "Episode tetap bisa ditonton langsung.") },
        confirmButton = { TextButton({ unduhInfo = false }) { Text("Mengerti") } })

    Box(Modifier.fillMaxSize().background(Hitam)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Box(Modifier.fillMaxWidth().aspectRatio(16f / 10f).background(KremGelap)) {
                Gambar(gambarUnggulan(judul.banner.ifBlank { judul.poster }), judul.judul,
                    Modifier.matchParentSize(), contentScale = ContentScale.Crop)
                Box(Modifier.matchParentSize().background(Brush.verticalGradient(
                    0f to Color(0x66000000), 0.55f to Color.Transparent, 1f to Hitam)))
            }
            Column(Modifier.padding(horizontal = 16.dp)) {
                Text(judul.judul, color = Putih, fontWeight = FontWeight.ExtraBold,
                    fontSize = 27.sp, lineHeight = 32.sp, maxLines = 3,
                    overflow = TextOverflow.Ellipsis)
                if (judul.romaji.isNotBlank() && judul.romaji != judul.judul) {
                    Spacer(Modifier.height(4.dp))
                    Text(judul.romaji, color = TintaLembut, fontSize = 13.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.height(12.dp))
                // Baris 1: skor + format, tahun, status. Baris 2: chip genre.
                val infoTeks = androidx.compose.ui.text.buildAnnotatedString {
                    val f = if (judul.format.isNotBlank()) labelFormat(judul.format) else ""
                    if (f.isNotBlank()) {
                        pushStyle(androidx.compose.ui.text.SpanStyle(
                            color = Putih, fontWeight = FontWeight.Medium))
                        append(f); pop()
                    }
                    listOfNotNull(
                        judul.tahun.takeIf { it > 0 }?.toString(),
                        judul.status.takeIf { it.isNotBlank() }?.let { labelStatus(it) },
                    ).forEach { if (length > 0) append("  ·  "); append(it) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    if (judul.skor > 0) Row(Modifier.clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF2B2B2E))
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Star, null, tint = Kuning,
                            modifier = Modifier.size(15.dp))
                        Text(" %.1f".format(judul.skor), color = Putih, fontSize = 13.sp)
                    }
                    if (infoTeks.isNotEmpty()) Text(infoTeks, color = TintaLembut,
                        fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false))
                }
                if (judul.genre.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        judul.genre.take(3).forEach { g ->
                            Text(labelGenre(g), color = Putih, fontSize = 13.sp,
                                modifier = Modifier.clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF2B2B2E))
                                    .padding(horizontal = 8.dp, vertical = 5.dp))
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                Row(Modifier.fillMaxWidth().height(52.dp)
                    .clip(RoundedCornerShape(8.dp)).background(Putih)
                    .clickable { DebugWaktu.ketuk(); onPutar(epAktif) }, // DEBUG-WAKTU
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.PlayArrow, null, tint = Hitam,
                        modifier = Modifier.size(28.dp))
                    Text(if (progres != null) " Lanjut Episode ${progres.episode}"
                        else " Tonton Sekarang",
                        color = Hitam, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(Modifier.height(18.dp))
                Row(Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row {
                            (1..5).forEach { b ->
                                Icon(if (b <= nilai) Icons.Filled.Star
                                    else Icons.Outlined.StarBorder,
                                    "Nilai $b", tint = if (b <= nilai) Kuning else Putih,
                                    modifier = Modifier.size(24.dp).clickable {
                                        nilai = if (nilai == b) 0 else b
                                        Simpanan.ubahNilai(ctx, judul.id, nilai)
                                    })
                            }
                        }
                        Spacer(Modifier.height(5.dp))
                        Text("Nilai", color = Putih, fontSize = 12.sp)
                    }
                    AksiDetail(if (favorit) Icons.Filled.Check else Icons.Filled.Add,
                        "Daftar Saya") { favorit = Simpanan.ubahFavorit(ctx, judul.id) }
                    AksiDetail(Icons.Filled.Download, "Unduh") { unduhInfo = true }
                }
                val sinopsis = remember(judul.sinopsis) { bersihkanSinopsis(judul.sinopsis) }
                if (sinopsis.isNotBlank()) {
                    Spacer(Modifier.height(24.dp))
                    Text("Sinopsis", color = Putih, fontWeight = FontWeight.Bold,
                        fontSize = 18.sp)
                    Spacer(Modifier.height(8.dp))
                    var buka by remember { mutableStateOf(false) }
                    Text(sinopsis, color = Color(0xFFD8D8DC), fontSize = 14.sp,
                        lineHeight = 21.sp,
                        maxLines = if (buka) Int.MAX_VALUE else 4,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable { buka = !buka })
                    if (sinopsis.length > 220) Text(
                        if (buka) "Sembunyikan" else "Selengkapnya",
                        color = Kuning, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                        modifier = Modifier.clickable { buka = !buka }
                            .padding(vertical = 6.dp))
                }
                Spacer(Modifier.height(26.dp))
                DaftarEpisode(judul, epAktif,
                    { DebugWaktu.ketuk(); onPutar(it) }) // DEBUG-WAKTU
                Spacer(Modifier.navigationBarsPadding().height(32.dp))
            }
        }
        Box(Modifier.statusBarsPadding().padding(14.dp).size(42.dp)
            .clip(CircleShape).background(Color(0x66000000))
            .clickable { onKembali() }, Alignment.Center) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali", tint = Putih)
        }
    }
}

@Composable
private fun AksiDetail(ikon: androidx.compose.ui.graphics.vector.ImageVector,
                       label: String, onKlik: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onKlik() }.padding(horizontal = 10.dp)) {
        Icon(ikon, label, tint = Putih, modifier = Modifier.size(28.dp))
        Spacer(Modifier.height(5.dp))
        Text(label, color = Putih, fontSize = 12.sp)
    }
}

@Composable
private fun DaftarEpisode(judul: Judul, aktif: Int, onPutar: (Int) -> Unit) {
    val eps = judul.episodeTampil
    val rentang = remember(eps) { eps.chunked(PER_RENTANG) }
    var pilih by remember(eps) {
        mutableIntStateOf(rentang.indexOfFirst { aktif in it }.coerceAtLeast(0))
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("Episode", color = Putih, fontWeight = FontWeight.Bold, fontSize = 18.sp,
            modifier = Modifier.weight(1f))
        Text("${eps.size} tersedia", color = TintaLembut, fontSize = 13.sp)
    }
    if (rentang.size > 1) {
        Spacer(Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(0.dp)) {
            items(rentang.indices.toList()) { i ->
                val on = i == pilih
                Box(Modifier.clip(RoundedCornerShape(50))
                    .background(if (on) Kuning else Kartu)
                    .border(1.dp, if (on) Kuning else Garis, RoundedCornerShape(50))
                    .clickable { pilih = i }
                    .padding(horizontal = 14.dp, vertical = 7.dp)) {
                    Text("${rentang[i].first()}–${rentang[i].last()}", fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (on) Hitam else Putih)
                }
            }
        }
    }
    Spacer(Modifier.height(14.dp))
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        rentang[pilih.coerceIn(0, rentang.lastIndex)].forEach { ep ->
            Row(Modifier.fillMaxWidth().clickable { onPutar(ep) },
                verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(150.dp).aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(8.dp)).background(KremGelap)) {
                    Gambar(judul.banner.ifBlank { judul.poster }, judul.judul,
                        Modifier.matchParentSize(), contentScale = ContentScale.Crop)
                    Box(Modifier.align(Alignment.Center).size(38.dp).clip(CircleShape)
                        .background(Color(0x99000000)), Alignment.Center) {
                        Icon(Icons.Filled.PlayArrow, "Putar", tint = Putih,
                            modifier = Modifier.size(22.dp))
                    }
                    if (ep == aktif) Lencana("TERAKHIR",
                        Modifier.align(Alignment.BottomEnd).padding(5.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(labelEpisode(judul.judul, ep), color = Putih,
                        fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    if (judul.durasiDetik > 0) Text(
                        "${judul.durasiDetik / 60} menit",
                        color = TintaLembut, fontSize = 13.sp)
                }
                Icon(Icons.Filled.Download, "Unduh episode", tint = Putih,
                    modifier = Modifier.size(24.dp))
            }
        }
    }
}

private fun bersihkanSinopsis(s: String): String =
    s.replace(Regex("<[^>]*>"), "")
        .replace(Regex("""\s*\[Written by [^\]]*]"""), "")
        .replace(Regex("""\s*\((Source|Sumber):[^)]*\)"""), "")
        .trim()

