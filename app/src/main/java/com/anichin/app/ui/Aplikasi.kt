package com.anichin.app.ui

import androidx.compose.material.icons.filled.CalendarMonth
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.anichin.app.data.Judul
import com.anichin.app.data.Katalog
import com.anichin.app.data.Simpanan
import com.anichin.app.data.Sumber
import com.anichin.app.data.labelGenre
import com.anichin.app.pemutar.LayarPutar
import kotlinx.coroutines.launch
import java.util.Calendar

private data class TabNav(val label: String, val ikon: ImageVector)
private val TAB = listOf(
    TabNav("Beranda", Icons.Filled.Home),
    TabNav("Jelajah", Icons.Filled.Explore),
    TabNav("Jadwal", Icons.Filled.CalendarMonth),
    TabNav("Daftar Saya", Icons.Filled.VideoLibrary),
    TabNav("Akun", Icons.Filled.Person),
)

@Composable
fun Aplikasi(bukaIdAwal: Int = 0, episodeAwal: Int = 1) {
    val ctx = LocalContext.current
    var katalog by remember { mutableStateOf<List<Judul>?>(null) }
    var tab by remember { mutableIntStateOf(0) }
    var detail by remember { mutableStateOf<Judul?>(null) }
    var putar by remember { mutableStateOf<Pair<Judul, Int>?>(null) }
    LaunchedEffect(Unit) {
        launch { Sumber.hangatkan() }
        katalog = Katalog.muat(ctx)
        if (bukaIdAwal > 0) katalog?.firstOrNull { it.id == bukaIdAwal }?.let {
            putar = it to episodeAwal
        }
    }
    var fokusCari by remember { mutableStateOf(false) }
    // Tombol Kembali: pemutar -> detail -> Beranda -> keluar.
    BackHandler(putar != null || detail != null || tab != 0) {
        when {
            putar != null -> putar = null
            detail != null -> detail = null
            else -> tab = 0
        }
    }
    val daftar = katalog
    when {
        putar != null -> LayarPutar(putar!!.first, putar!!.second,
            onKembali = { putar = null },
            onEpisode = { ep -> putar = putar!!.first to ep })
        detail != null -> LayarDetail(detail!!,
            onKembali = { detail = null },
            onPutar = { ep -> putar = detail!! to ep })
        else -> Scaffold(
            containerColor = Krem,
            bottomBar = { NavigasiBawah(tab) { fokusCari = false; tab = it } },
        ) { pad ->
            Box(Modifier.fillMaxSize().padding(pad).consumeWindowInsets(pad)) {
                when {
                    daftar == null -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                        CircularProgressIndicator(color = Vermillion)
                    }
                    daftar.isEmpty() -> Box(Modifier.fillMaxSize().padding(32.dp), Alignment.Center) {
                        Text("Katalog belum bisa dimuat. Periksa sambungan lalu buka lagi.",
                            style = MaterialTheme.typography.bodyMedium)
                    }
                    tab == 0 -> LayarBeranda(daftar, onDetail = { detail = it },
                        onPutar = { j, ep -> putar = j to ep },
                        onJelajah = { fokusCari = true; tab = 1 })
                    tab == 1 -> LayarJelajah(daftar, fokusCari) { detail = it }
                    tab == 2 -> LayarJadwal(daftar) { detail = it }
                    tab == 3 -> LayarDaftarSaya(daftar, onDetail = { detail = it },
                        onPutar = { j, ep -> putar = j to ep })
                    else -> LayarAkun(daftar) { detail = it }
                }
            }
        }
    }
}

@Composable
private fun NavigasiBawah(aktif: Int, onPilih: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().background(Putih).navigationBarsPadding()
        .padding(horizontal = 8.dp, vertical = 8.dp)) {
        TAB.forEachIndexed { i, t ->
            val dipilih = i == aktif
            Column(Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                .clickable { onPilih(i) }.padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.width(56.dp).height(30.dp).clip(RoundedCornerShape(50))
                    .background(if (dipilih) Vermillion.copy(alpha = 0.12f) else Color.Transparent),
                    Alignment.Center) {
                    Icon(t.ikon, null, tint = if (dipilih) Vermillion else TintaLembut,
                        modifier = Modifier.size(22.dp))
                }
                Text(t.label, fontSize = 11.sp,
                    color = if (dipilih) Vermillion else TintaLembut,
                    fontWeight = if (dipilih) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}

@Composable
private fun LayarBeranda(daftar: List<Judul>, onDetail: (Judul) -> Unit,
                         onPutar: (Judul, Int) -> Unit, onJelajah: () -> Unit) {
    val ctx = LocalContext.current
    val tren = daftar.filter { "tren" in it.baris }
    val donghua = daftar.filter { "donghua" in it.baris }
    val terbaru = daftar.filter { "terbaru" in it.baris && it !in tren }
    val populer = daftar.filter { "populer" in it.baris && it !in tren }
    val film = daftar.filter { "film" in it.baris }
    // Banner diambil di luar Tren supaya judulnya tidak tampil dua kali.
    val hero = daftar.firstOrNull { "tren" !in it.baris && it.banner.isNotBlank() }
        ?: daftar.firstOrNull()
    val lanjut = remember { Simpanan.progres(ctx) }
    val jam = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val sapaan = when { jam < 11 -> "Selamat pagi"; jam < 15 -> "Selamat siang"
        jam < 19 -> "Selamat sore"; else -> "Selamat malam" }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Row(Modifier.fillMaxWidth().statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically) {
                LogoAnichin(36)
                Spacer(Modifier.size(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Anichin", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
                        fontSize = 22.sp)
                    Text(sapaan, style = MaterialTheme.typography.bodySmall, color = TintaLembut)
                }
                Box(Modifier.size(40.dp).clip(CircleShape).background(Putih)
                    .clickable { onJelajah() }, Alignment.Center) {
                    Icon(Icons.Filled.Search, "Cari", tint = Tinta)
                }
            }
        }
        if (hero != null) item {
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                .aspectRatio(16f / 10f).clip(RoundedCornerShape(22.dp))
                .background(KremGelap).clickable { onDetail(hero) }) {
                AsyncImage(hero.banner.ifBlank { hero.poster }, hero.judul,
                    Modifier.matchParentSize(), contentScale = ContentScale.Crop)
                Box(Modifier.matchParentSize().background(Brush.verticalGradient(
                    listOf(Color.Transparent, Color(0xCC1A1611)), startY = 160f)))
                Column(Modifier.align(Alignment.BottomStart).padding(18.dp)) {
                    Text(hero.judul, color = Putih,
                        style = MaterialTheme.typography.headlineMedium)
                    val meta = listOfNotNull(
                        hero.skor.takeIf { it > 0 }?.let { "★ %.1f".format(it) },
                        hero.tahun.takeIf { it > 0 }?.toString(),
                        hero.genre.firstOrNull()?.let { labelGenre(it) },
                        hero.episode.takeIf { it > 0 }?.let { "$it episode" }).joinToString(" · ")
                    Text(meta, color = Color(0xFFE8DFCE),
                        style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = { onPutar(hero, 1) },
                        colors = ButtonDefaults.buttonColors(containerColor = Vermillion),
                        shape = RoundedCornerShape(50)) {
                        Icon(Icons.Filled.PlayArrow, null, tint = Putih)
                        Text(" Putar", color = Putih, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
        if (lanjut.isNotEmpty()) {
            item { JudulBagian("Lanjutkan Menonton"); Spacer(Modifier.height(12.dp)) }
            item {
                LazyRow(contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(lanjut, key = { it.id }) { p ->
                        val j = daftar.firstOrNull { it.id == p.id }
                        if (j != null) Column(Modifier.clickable { onPutar(j, p.episode) }) {
                            KartuPoster(j) { onPutar(j, p.episode) }
                            Text("Episode ${p.episode}", style = MaterialTheme.typography.bodySmall,
                                color = Vermillion, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
        fun baris(judul: String, semua: List<Judul>, peringkat: Boolean = false) {
            val isi = semua.filter { it.id != hero?.id }
            if (isi.isEmpty()) return
            item { JudulBagian(judul); Spacer(Modifier.height(12.dp)) }
            item {
                LazyRow(contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    itemsIndexed(isi, key = { _, j -> j.id }) { i, j ->
                        KartuPoster(j, peringkat = if (peringkat) i + 1 else 0) { onDetail(j) }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
        baris("Sedang Tren", tren, peringkat = true)
        baris("Donghua", donghua)
        baris("Rilis Terbaru", terbaru)
        baris("Populer", populer)
        baris("Film", film)
    }
}
