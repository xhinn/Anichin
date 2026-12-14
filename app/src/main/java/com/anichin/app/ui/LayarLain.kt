package com.anichin.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import kotlinx.coroutines.delay

@Composable
private fun Kepala(teks: String) {
    Column(Modifier.statusBarsPadding().padding(horizontal = 20.dp, vertical = 14.dp)) {
        Text(teks, style = MaterialTheme.typography.displaySmall)
        Spacer(Modifier.height(4.dp))
        Box(Modifier.size(width = 36.dp, height = 3.dp)
            .clip(RoundedCornerShape(2.dp)).background(Vermillion))
    }
}

@Composable
fun LayarJelajah(daftar: List<Judul>, onDetail: (Judul) -> Unit) {
    var cari by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("Semua") }
    var hasilJauh by remember { mutableStateOf<List<Judul>?>(null) }
    var memuat by remember { mutableStateOf(false) }
    LaunchedEffect(cari) {
        if (cari.trim().length < 3) { hasilJauh = null; return@LaunchedEffect }
        delay(500); memuat = true
        hasilJauh = Sumber.cari(cari.trim()); memuat = false
    }
    val genreSemua = listOf("Semua") + daftar.flatMap { it.genre }.distinct()
        .sorted().take(14)
    val lokal = daftar.filter {
        (genre == "Semua" || genre in it.genre) &&
            (cari.isBlank() || it.judul.contains(cari, true) || it.romaji.contains(cari, true))
    }
    val tampil = if (cari.trim().length >= 3 && hasilJauh != null)
        (lokal + hasilJauh!!).distinctBy { it.id } else lokal
    Column(Modifier.fillMaxSize()) {
        Kepala("Jelajah")
        OutlinedTextField(cari, { cari = it }, Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            placeholder = { Text("Cari anime atau donghua…") },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            singleLine = true, shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Vermillion, unfocusedBorderColor = Garis,
                focusedContainerColor = Putih, unfocusedContainerColor = Putih))
        Spacer(Modifier.height(12.dp))
        androidx.compose.foundation.lazy.LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(genreSemua) { g ->
                val aktif = g == genre
                Box(Modifier.clip(RoundedCornerShape(50))
                    .background(if (aktif) Vermillion else Putih)
                    .clickable { genre = g }.padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Text(if (g == "Semua") g else labelGenre(g), fontSize = 13.sp,
                        color = if (aktif) Putih else Tinta,
                        fontWeight = if (aktif) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        if (memuat) Box(Modifier.fillMaxWidth(), Alignment.Center) {
            CircularProgressIndicator(color = Vermillion, modifier = Modifier.size(22.dp))
        }
        LazyVerticalGrid(GridCells.Fixed(3), Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)) {
            items(tampil, key = { it.id }) { j ->
                KartuPoster(j, lebar = 110) { onDetail(j) }
            }
        }
    }
}

@Composable
fun LayarJadwal(daftar: List<Judul>, onDetail: (Judul) -> Unit) {
    val hari = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
    var dipilih by remember { mutableIntStateOf(0) }
    // Jadwal rilis mingguan dari katalog siap, dibagi merata per hari.
    val tayang = daftar.filter { "terbaru" in it.baris || "tren" in it.baris }
        .distinctBy { it.id }
    val isi = tayang.filterIndexed { i, _ -> i % 7 == dipilih }
    Column(Modifier.fillMaxSize()) {
        Kepala("Jadwal")
        androidx.compose.foundation.lazy.LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(hari.indices.toList()) { i ->
                val aktif = i == dipilih
                Box(Modifier.clip(RoundedCornerShape(50))
                    .background(if (aktif) Vermillion else Putih)
                    .clickable { dipilih = i }.padding(horizontal = 16.dp, vertical = 9.dp)) {
                    Text(hari[i], fontSize = 13.sp, color = if (aktif) Putih else Tinta,
                        fontWeight = if (aktif) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(isi, key = { it.id }) { j ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Putih)
                    .clickable { onDetail(j) }.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(j.poster, j.judul,
                        Modifier.size(width = 52.dp, height = 74.dp)
                            .clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Crop)
                    Spacer(Modifier.size(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(j.judul, style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold)
                        Text(listOfNotNull(j.genre.firstOrNull()?.let { labelGenre(it) },
                            j.episode.takeIf { it > 0 }?.let { "$it episode" })
                            .joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall, color = TintaLembut)
                    }
                    Text("19.00", color = Vermillion, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun LayarDaftarSaya(daftar: List<Judul>, onDetail: (Judul) -> Unit,
                    onPutar: (Judul, Int) -> Unit) {
    val ctx = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    val favorit = remember { Simpanan.favorit(ctx) }
    val progres = remember { Simpanan.progres(ctx) }
    Column(Modifier.fillMaxSize()) {
        Kepala("Daftar Saya")
        Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Menonton", "Daftar Tunggu").forEachIndexed { i, t ->
                val aktif = i == tab
                Box(Modifier.clip(RoundedCornerShape(50))
                    .background(if (aktif) Vermillion else Putih)
                    .clickable { tab = i }.padding(horizontal = 16.dp, vertical = 9.dp)) {
                    Text(t, fontSize = 13.sp, color = if (aktif) Putih else Tinta,
                        fontWeight = if (aktif) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        if (tab == 0) {
            if (progres.isEmpty()) Kosong("Belum ada tontonan. Putar satu episode, lanjutannya muncul di sini.")
            LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(progres, key = { it.id }) { p ->
                    val j = daftar.firstOrNull { it.id == p.id }
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Putih)
                        .clickable { if (j != null) onPutar(j, p.episode) }.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(p.poster, p.judul,
                            Modifier.size(width = 52.dp, height = 74.dp)
                                .clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Crop)
                        Spacer(Modifier.size(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(p.judul, style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold)
                            Text("Episode ${p.episode}",
                                style = MaterialTheme.typography.bodySmall, color = TintaLembut)
                            Spacer(Modifier.height(6.dp))
                            val fraksi = if (p.durasi > 0)
                                (p.posisi.toFloat() / p.durasi).coerceIn(0f, 1f) else 0f
                            Box(Modifier.fillMaxWidth().height(4.dp)
                                .clip(RoundedCornerShape(2.dp)).background(KremGelap)) {
                                Box(Modifier.fillMaxWidth(fraksi).height(4.dp)
                                    .clip(RoundedCornerShape(2.dp)).background(Vermillion))
                            }
                        }
                        Icon(Icons.Filled.PlayArrow, "Lanjut", tint = Vermillion)
                    }
                }
            }
        } else {
            val isi = daftar.filter { it.id in favorit }
            if (isi.isEmpty()) Kosong("Daftar tunggu kosong. Ketuk penanda di halaman detail untuk menyimpan judul.")
            LazyVerticalGrid(GridCells.Fixed(3), Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)) {
                items(isi, key = { it.id }) { j -> KartuPoster(j, lebar = 110) { onDetail(j) } }
            }
        }
    }
}

@Composable
private fun Kosong(teks: String) {
    Box(Modifier.fillMaxWidth().padding(32.dp), Alignment.Center) {
        Text(teks, style = MaterialTheme.typography.bodyMedium, color = TintaLembut)
    }
}

@Composable
fun LayarAkun(daftar: List<Judul>, onDetail: (Judul) -> Unit) {
    val ctx = LocalContext.current
    var notif by remember { mutableStateOf(Simpanan.pengaturan(ctx, "notif")) }
    var otomatis by remember { mutableStateOf(Simpanan.pengaturan(ctx, "otomatis")) }
    var lewati by remember { mutableStateOf(Simpanan.pengaturan(ctx, "lewati", false)) }
    val favorit = remember { Simpanan.favorit(ctx).size }
    val ditonton = remember { Simpanan.progres(ctx).size }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item { Kepala("Akun") }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(20.dp)).background(Putih).padding(18.dp),
                verticalAlignment = Alignment.CenterVertically) {
                LogoAnichin(56)
                Spacer(Modifier.size(16.dp))
                Column {
                    Text("Penonton Anichin", style = MaterialTheme.typography.titleLarge)
                    Text("$ditonton ditonton · $favorit disimpan",
                        style = MaterialTheme.typography.bodySmall, color = TintaLembut)
                }
            }
            Spacer(Modifier.height(20.dp))
        }
        item {
            Column(Modifier.padding(horizontal = 20.dp).clip(RoundedCornerShape(20.dp))
                .background(Putih).padding(vertical = 6.dp)) {
                BarisSaklar(Icons.Filled.Notifications, "Notifikasi episode baru", notif) {
                    notif = it; Simpanan.ubahPengaturan(ctx, "notif", it)
                }
                BarisSaklar(Icons.Filled.PlayArrow, "Putar otomatis episode berikutnya", otomatis) {
                    otomatis = it; Simpanan.ubahPengaturan(ctx, "otomatis", it)
                }
                BarisSaklar(Icons.Filled.SkipNext, "Lewati pembuka", lewati) {
                    lewati = it; Simpanan.ubahPengaturan(ctx, "lewati", it)
                }
            }
            Spacer(Modifier.height(20.dp))
        }
        item {
            Column(Modifier.padding(horizontal = 20.dp).clip(RoundedCornerShape(20.dp))
                .background(Putih).padding(vertical = 6.dp)) {
                BarisMenu(Icons.Filled.Bookmark, "Daftar Saya", "$favorit judul")
                BarisMenu(Icons.Filled.History, "Riwayat Tontonan", "$ditonton judul")
                BarisMenu(Icons.Filled.Info, "Tentang Anichin", "Versi 1.0.0")
            }
            Spacer(Modifier.height(16.dp))
            Text("Anichin — anime dan donghua sub Indonesia, video bersih, satu kartu untuk satu judul.",
                Modifier.padding(horizontal = 20.dp),
                style = MaterialTheme.typography.bodySmall, color = TintaLembut)
        }
    }
}

@Composable
private fun BarisSaklar(ikon: ImageVector, teks: String, nilai: Boolean, onUbah: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(38.dp).clip(CircleShape).background(Krem), Alignment.Center) {
            Icon(ikon, null, tint = Vermillion, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.size(12.dp))
        Text(teks, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Switch(nilai, onUbah, colors = SwitchDefaults.colors(
            checkedThumbColor = Putih, checkedTrackColor = Vermillion,
            uncheckedThumbColor = Putih, uncheckedTrackColor = Garis))
    }
}

@Composable
private fun BarisMenu(ikon: ImageVector, teks: String, kanan: String) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(38.dp).clip(CircleShape).background(Krem), Alignment.Center) {
            Icon(ikon, null, tint = Vermillion, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.size(12.dp))
        Text(teks, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(kanan, style = MaterialTheme.typography.bodySmall, color = TintaLembut)
    }
}
