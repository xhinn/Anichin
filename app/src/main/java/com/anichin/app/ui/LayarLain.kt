package com.anichin.app.ui

import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.SkipNext
import com.anichin.app.CekEpisode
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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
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
fun LayarJelajah(daftar: List<Judul>, fokusCari: Boolean, onDetail: (Judul) -> Unit) {
    val fokus = remember { FocusRequester() }
    LaunchedEffect(Unit) { if (fokusCari) fokus.requestFocus() }
    var cari by rememberSaveable { mutableStateOf("") }
    var genre by rememberSaveable { mutableStateOf("Semua") }
    val genreSemua = listOf("Semua") + daftar.flatMap { it.genre }.distinct()
        .sorted()
    val lokal = daftar.filter {
        (genre == "Semua" || genre in it.genre) &&
            (cari.isBlank() || it.judul.contains(cari, true) || it.romaji.contains(cari, true))
    }
    // Hanya judul bersub Indonesia yang tampil.
    val tampil = lokal
    Column(Modifier.fillMaxSize()) {
        Kepala("Jelajah")
        OutlinedTextField(cari, { cari = it }, Modifier.fillMaxWidth().padding(horizontal = 20.dp).focusRequester(fokus),
            placeholder = { Text("Cari anime atau donghua…") },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            singleLine = true, shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Vermillion, unfocusedBorderColor = Garis,
                focusedContainerColor = Kartu, unfocusedContainerColor = Kartu))
        Spacer(Modifier.height(12.dp))
        androidx.compose.foundation.lazy.LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(genreSemua) { g ->
                val aktif = g == genre
                Box(Modifier.clip(RoundedCornerShape(50))
                    .background(if (aktif) Vermillion else Kartu)
                    .clickable { genre = g }.padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Text(if (g == "Semua") g else labelGenre(g), fontSize = 13.sp,
                        color = if (aktif) Putih else Tinta,
                        fontWeight = if (aktif) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        LazyVerticalGrid(GridCells.Fixed(3), Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp, 8.dp, 20.dp, ruangBawah()),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)) {
            items(tampil, key = { it.id }) { j ->
                KartuPoster(j, lebar = 110) { onDetail(j) }
            }
        }
    }
}

@Composable
fun LayarDaftarSaya(daftar: List<Judul>, tab: Int, onTab: (Int) -> Unit,
                    onDetail: (Judul) -> Unit,
                    onPutar: (Judul, Int) -> Unit) {
    val ctx = LocalContext.current
    val favorit = remember { Simpanan.favorit(ctx) }
    val progres = remember { Simpanan.progres(ctx) }
    Column(Modifier.fillMaxSize()) {
        Kepala("Daftar Saya")
        Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Menonton", "Daftar Tunggu").forEachIndexed { i, t ->
                val aktif = i == tab
                Box(Modifier.clip(RoundedCornerShape(50))
                    .background(if (aktif) Vermillion else Kartu)
                    .clickable { onTab(i) }.padding(horizontal = 16.dp, vertical = 9.dp)) {
                    Text(t, fontSize = 13.sp, color = if (aktif) Putih else Tinta,
                        fontWeight = if (aktif) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        if (tab == 0) {
            if (progres.isEmpty()) Kosong("Belum ada tontonan. Putar satu episode, lanjutannya muncul di sini.")
            LazyColumn(contentPadding = PaddingValues(20.dp, 0.dp, 20.dp, ruangBawah()),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(progres, key = { it.id }) { p ->
                    val j = daftar.firstOrNull { it.id == p.id }
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Kartu)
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
                contentPadding = PaddingValues(20.dp, 0.dp, 20.dp, ruangBawah()),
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
fun LayarAkun(onDaftar: (Int) -> Unit) {
    val ctx = LocalContext.current
    var tentang by remember { mutableStateOf(false) }
    if (tentang) AlertDialog(
        onDismissRequest = { tentang = false },
        title = { Text("Anichin 1.0.0") },
        text = { Text("Anime dan donghua sub Indonesia, satu kartu untuk satu judul.") },
        confirmButton = { TextButton({ tentang = false }) { Text("Tutup") } })
    var otomatis by remember { mutableStateOf(Simpanan.pengaturan(ctx, "otomatis")) }
    var notif by remember { mutableStateOf(Simpanan.pengaturan(ctx, "notif", false)) }
    var lewati by remember { mutableStateOf(Simpanan.pengaturan(ctx, "lewati", false)) }
    fun aturNotif(nilai: Boolean) {
        notif = nilai; Simpanan.ubahPengaturan(ctx, "notif", nilai); CekEpisode.atur(ctx, nilai)
    }
    val izin = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        aturNotif(it)
    }
    val favorit = remember { Simpanan.favorit(ctx).size }
    val ditonton = remember { Simpanan.progres(ctx).size }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = ruangBawah())) {
        item { Kepala("Akun") }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(20.dp)).background(Kartu).padding(18.dp),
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
                .background(Kartu).padding(vertical = 6.dp)) {
                Text("Tampilan", Modifier.padding(16.dp, 10.dp), fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Sistem", "Terang", "Gelap").forEachIndexed { i, nama ->
                        val aktif = Mode.pilihan == i
                        Box(Modifier.weight(1f).clip(RoundedCornerShape(50))
                            .background(if (aktif) Vermillion else KremGelap)
                            .clickable { Mode.pilihan = i; Simpanan.ubahModeTampilan(ctx, i) }
                            .padding(vertical = 10.dp), Alignment.Center) {
                            Text(nama, fontSize = 13.sp, color = if (aktif) Putih else Tinta)
                        }
                    }
                }
                BarisSaklar(Icons.Filled.Notifications, "Notifikasi episode baru", notif) {
                    if (it && Build.VERSION.SDK_INT >= 33) izin.launch(Manifest.permission.POST_NOTIFICATIONS)
                    else aturNotif(it)
                }
                BarisSaklar(Icons.Filled.SkipNext, "Lewati pembuka otomatis", lewati) {
                    lewati = it; Simpanan.ubahPengaturan(ctx, "lewati", it)
                }
                BarisSaklar(Icons.Filled.PlayArrow, "Putar otomatis episode berikutnya", otomatis) {
                    otomatis = it; Simpanan.ubahPengaturan(ctx, "otomatis", it)
                }
            }
            Spacer(Modifier.height(20.dp))
        }
        item {
            Column(Modifier.padding(horizontal = 20.dp).clip(RoundedCornerShape(20.dp))
                .background(Kartu).padding(vertical = 6.dp)) {
                BarisMenu(Icons.Filled.Bookmark, "Daftar Saya", "$favorit judul") { onDaftar(1) }
                BarisMenu(Icons.Filled.History, "Riwayat Tontonan", "$ditonton judul") { onDaftar(0) }
                BarisMenu(Icons.Filled.Info, "Tentang Anichin", "Versi 1.0.0") { tentang = true }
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
private fun BarisMenu(ikon: ImageVector, teks: String, kanan: String, onKlik: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { onKlik() }.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(38.dp).clip(CircleShape).background(Krem), Alignment.Center) {
            Icon(ikon, null, tint = Vermillion, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.size(12.dp))
        Text(teks, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(kanan, style = MaterialTheme.typography.bodySmall, color = TintaLembut)
    }
}
