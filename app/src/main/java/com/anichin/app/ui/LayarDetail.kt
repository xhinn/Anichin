package com.anichin.app.ui

import androidx.compose.animation.animateContentSize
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.anichin.app.data.Judul
import com.anichin.app.data.Simpanan
import com.anichin.app.data.DebugWaktu // DEBUG-WAKTU
import com.anichin.app.data.Sumber
import com.anichin.app.data.labelGenre
import com.anichin.app.data.labelStatus

private val Hijau = Color(0xFF2E8B57)
private const val PER_RENTANG = 30
private const val KOLOM = 5

@Composable
fun LayarDetail(judul: Judul, onKembali: () -> Unit, onPutar: (Int) -> Unit) {
    val ctx = LocalContext.current
    // Pra-ambil calon + segmen pertama selagi penonton membaca detail.
    LaunchedEffect(judul.id) {
        val ep = Simpanan.progresJudul(ctx, judul.id)?.episode ?: judul.episodePertama
        // Server menyiapkan calon+playlist selagi penonton di
        // Detail, paralel pra-ambil HP: ketuk Putar sesudahnya
        // menjawab dari cache server, bukan kerja dingin 1-5 dtk.
        Sumber.hangatkanServer(judul.id, ep)
        Sumber.praAmbil(judul.id, ep, judul.cadanganId, judul.cadanganRute,
            bersihTambahan = judul.bersihTambahan,
            tolakPenyedia = judul.tolakPenyedia,
            cadanganEpisode = judul.cadanganEpisode,
            judulTeks = judul.judul, donghua = "donghua" in judul.baris,
            ctx = ctx)
    }
    var favorit by remember { mutableStateOf(judul.id in Simpanan.favorit(ctx)) }
    val progres = remember { Simpanan.progresJudul(ctx, judul.id) }
    val epAktif = progres?.episode ?: judul.episodePertama

    Box(Modifier.fillMaxSize().background(Krem)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            HeroDetail(judul)
            Column(Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(18.dp))
                BarisStatistik(judul)

                if (judul.genre.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(0.dp)) {
                        items(judul.genre.take(6)) { g ->
                            Box(Modifier.clip(RoundedCornerShape(50)).background(Kartu)
                                .border(1.dp, Garis, RoundedCornerShape(50))
                                .padding(horizontal = 14.dp, vertical = 7.dp)) {
                                Text(labelGenre(g), fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium, color = Tinta)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.weight(1f).height(54.dp)
                        .shadow(10.dp, RoundedCornerShape(16.dp),
                            ambientColor = Vermillion, spotColor = Vermillion)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(
                            listOf(Color(0xFFE8472C), Color(0xFFD93A22))))
                        .clickable { DebugWaktu.ketuk(); onPutar(epAktif) }, // DEBUG-WAKTU
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.PlayArrow, null, tint = Putih,
                            modifier = Modifier.size(26.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (progres != null) "Lanjut Ep ${progres.episode}" else "Putar",
                            color = Putih, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Box(Modifier.size(54.dp).clip(RoundedCornerShape(16.dp))
                        .background(if (favorit) Vermillion.copy(alpha = 0.12f) else Kartu)
                        .border(1.dp, if (favorit) Vermillion else Garis, RoundedCornerShape(16.dp))
                        .clickable { favorit = Simpanan.ubahFavorit(ctx, judul.id) },
                        Alignment.Center) {
                        Icon(if (favorit) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            if (favorit) "Tersimpan" else "Daftar Saya",
                            tint = Vermillion, modifier = Modifier.size(24.dp))
                    }
                }

                val sinopsis = remember(judul.sinopsis) { bersihkanSinopsis(judul.sinopsis) }
                if (sinopsis.isNotBlank()) {
                    Spacer(Modifier.height(26.dp))
                    KepalaBagian("Sinopsis")
                    Spacer(Modifier.height(10.dp))
                    SinopsisLipat(sinopsis)
                }

                Spacer(Modifier.height(26.dp))
                DaftarEpisode(judul.episodeTampil, epAktif, progres != null,
                        { DebugWaktu.ketuk(); onPutar(it) }) // DEBUG-WAKTU
                Spacer(Modifier.navigationBarsPadding().height(32.dp))
            }
        }
        // Tombol kembali melayang, tetap terlihat saat isi digulir.
        Box(Modifier.statusBarsPadding().padding(16.dp).size(42.dp)
            .clip(CircleShape).background(Kartu.copy(alpha = 0.8f))
            .clickable { onKembali() }, Alignment.Center) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Kembali", tint = Tinta)
        }
    }
}

/** Banner lebar + poster yang menumpang di tepi bawah, judul di sebelahnya. */
@Composable
private fun HeroDetail(judul: Judul) {
    Box(Modifier.fillMaxWidth().height(340.dp).background(Krem)) {
        Box(Modifier.fillMaxWidth().height(270.dp).background(KremGelap)) {
            AsyncImage(judul.banner.ifBlank { judul.poster }, judul.judul,
                Modifier.matchParentSize(), contentScale = ContentScale.Crop)
            Box(Modifier.matchParentSize().background(Brush.verticalGradient(
                0f to Color(0x80000000),
                0.30f to Color.Transparent,
                0.62f to Krem.copy(alpha = 0.2f),
                1f to Krem)))
        }
        Row(Modifier.align(Alignment.BottomStart).padding(horizontal = 20.dp),
            verticalAlignment = Alignment.Bottom) {
            val bentuk = RoundedCornerShape(16.dp)
            Box(Modifier.width(112.dp).aspectRatio(2f / 3f)
                .shadow(14.dp, bentuk).clip(bentuk).background(KremGelap)
                .border(2.dp, Kartu, bentuk)) {
                AsyncImage(judul.poster.ifBlank { judul.banner }, judul.judul,
                    Modifier.matchParentSize(), contentScale = ContentScale.Crop)
            }
            Column(Modifier.padding(start = 16.dp, bottom = 4.dp)) {
                if (judul.status.isNotBlank()) {
                    LencanaStatus(judul.status)
                    Spacer(Modifier.height(8.dp))
                }
                Text(judul.judul, style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 23.sp, lineHeight = 27.sp),
                    maxLines = 3, overflow = TextOverflow.Ellipsis)
                if (judul.romaji.isNotBlank() && judul.romaji != judul.judul) {
                    Spacer(Modifier.height(4.dp))
                    Text(judul.romaji, style = MaterialTheme.typography.bodySmall,
                        color = TintaLembut, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun LencanaStatus(status: String) {
    val warna = when (status.uppercase()) {
        "FINISHED" -> Hijau
        "RELEASING" -> Vermillion
        else -> TintaLembut
    }
    Row(Modifier.clip(RoundedCornerShape(50)).background(warna.copy(alpha = 0.12f))
        .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(warna))
        Spacer(Modifier.width(6.dp))
        Text(labelStatus(status), fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
            color = warna)
    }
}

/** Kartu putih berisi skor, tahun, dan jumlah episode dengan pemisah tipis. */
@Composable
private fun BarisStatistik(judul: Judul) {
    val stat = listOfNotNull(
        judul.skor.takeIf { it > 0 }?.let { Triple("%.1f".format(it), "Skor", true) },
        judul.tahun.takeIf { it > 0 }?.let { Triple(it.toString(), "Tahun", false) },
        judul.episode.takeIf { it > 0 }?.let { Triple(it.toString(), "Episode", false) },
    )
    if (stat.isEmpty()) return
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Kartu)
        .border(1.dp, Garis, RoundedCornerShape(18.dp)).padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically) {
        stat.forEachIndexed { i, (nilai, label, bintang) ->
            if (i > 0) Box(Modifier.width(1.dp).height(30.dp).background(Garis))
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (bintang) {
                        Icon(Icons.Filled.Star, null, tint = Color(0xFFF0A500),
                            modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(nilai, fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp, color = Tinta)
                }
                Text(label, style = MaterialTheme.typography.bodySmall, color = TintaLembut)
            }
        }
    }
}

@Composable
private fun KepalaBagian(teks: String, info: String? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(4.dp).height(20.dp).clip(RoundedCornerShape(2.dp))
            .background(Vermillion))
        Spacer(Modifier.width(10.dp))
        Text(teks, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        if (info != null) Text(info, style = MaterialTheme.typography.bodySmall,
            color = TintaLembut)
    }
}

@Composable
private fun SinopsisLipat(teks: String) {
    var buka by remember { mutableStateOf(false) }
    val panjang = teks.length > 220
    Column(Modifier.animateContentSize()) {
        Text(teks, style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
            color = TintaLembut,
            maxLines = if (buka || !panjang) Int.MAX_VALUE else 4,
            overflow = TextOverflow.Ellipsis)
        if (panjang) {
            Spacer(Modifier.height(6.dp))
            Text(if (buka) "Sembunyikan" else "Selengkapnya",
                color = Vermillion, fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                modifier = Modifier.clickable { buka = !buka }.padding(vertical = 4.dp))
        }
    }
}

/** Petak episode; bila lebih dari 30 dibagi per rentang supaya tidak panjang sekali. */
@Composable
private fun DaftarEpisode(eps: List<Int>, aktif: Int, adaProgres: Boolean, onPutar: (Int) -> Unit) {
    val rentang = remember(eps) { eps.chunked(PER_RENTANG) }
    var pilih by remember(eps) {
        mutableIntStateOf(rentang.indexOfFirst { aktif in it }.coerceAtLeast(0))
    }
    KepalaBagian("Episode", "${eps.size} tersedia")
    if (rentang.size > 1) {
        Spacer(Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(rentang.indices.toList()) { i ->
                val on = i == pilih
                Box(Modifier.clip(RoundedCornerShape(50))
                    .background(if (on) Tinta else Kartu)
                    .border(1.dp, if (on) Tinta else Garis, RoundedCornerShape(50))
                    .clickable { pilih = i }
                    .padding(horizontal = 14.dp, vertical = 7.dp)) {
                    Text("${rentang[i].first()}–${rentang[i].last()}", fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold, color = if (on) Krem else Tinta)
                }
            }
        }
    }
    Spacer(Modifier.height(14.dp))
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rentang[pilih.coerceIn(0, rentang.lastIndex)].chunked(KOLOM).forEach { baris ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                baris.forEach { ep ->
                    val sedang = ep == aktif
                    val sudah = adaProgres && ep < aktif
                    val bentuk = RoundedCornerShape(14.dp)
                    Box(Modifier.weight(1f).height(50.dp).clip(bentuk)
                        .background(when {
                            sedang -> Vermillion
                            sudah -> KremGelap
                            else -> Kartu
                        })
                        .border(1.dp, if (sedang) Vermillion else Garis, bentuk)
                        .clickable { onPutar(ep) }, Alignment.Center) {
                        Text(ep.toString(), fontWeight = FontWeight.Bold, fontSize = 15.sp,
                            color = when {
                                sedang -> Putih
                                sudah -> TintaLembut
                                else -> Tinta
                            })
                    }
                }
                repeat(KOLOM - baris.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** Buang tanda sumber seperti "[Written by MAL Rewrite]" dan "(Source: ...)". */
private fun bersihkanSinopsis(s: String): String =
    s.replace(Regex("""\s*\[Written by [^\]]*]"""), "")
        .replace(Regex("""\s*\((Source|Sumber):[^)]*\)"""), "")
        .trim()
