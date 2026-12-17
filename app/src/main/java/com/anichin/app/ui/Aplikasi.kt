package com.anichin.app.ui

import androidx.core.view.WindowCompat
import androidx.compose.ui.platform.LocalView
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.animation.core.animateFloatAsState
import android.app.Activity
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Animatable
import kotlin.math.absoluteValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.util.lerp
import androidx.compose.ui.draw.blur
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.shadow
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

private data class TabNav(val label: String, val ikon: ImageVector, val ikonAktif: ImageVector)
private val TAB = listOf(
    TabNav("Beranda", Icons.Outlined.Home, Icons.Rounded.Home),
    TabNav("Jelajah", Icons.Outlined.Explore, Icons.Rounded.Explore),
    TabNav("Jadwal", Icons.Outlined.CalendarMonth, Icons.Rounded.CalendarMonth),
    TabNav("Daftar Saya", Icons.Outlined.BookmarkBorder, Icons.Rounded.Bookmark),
    TabNav("Akun", Icons.Outlined.Person, Icons.Rounded.Person),
)

@Composable
fun Aplikasi(bukaIdAwal: Int = 0, episodeAwal: Int = 1) {
    val ctx = LocalContext.current
    var katalog by remember { mutableStateOf<List<Judul>?>(null) }
    var tab by remember { mutableIntStateOf(0) }
    var detail by remember { mutableStateOf<Judul?>(null) }
    var putar by remember { mutableStateOf<Pair<Judul, Int>?>(null) }
    var ulang by remember { mutableIntStateOf(0) }
    var subDaftar by rememberSaveable { mutableIntStateOf(0) }
    // Posisi gulir, pencarian, dan pilihan tiap layar bertahan saat kembali.
    val simpan = rememberSaveableStateHolder()
    fun tutupDetail() { detail = null; simpan.removeState("detail") }
    LaunchedEffect(ulang) {
        katalog = null
        launch { Sumber.hangatkan(ctx) }
        // Cache disk tampil seketika; versi segar menyusul di latar.
        Katalog.dariCache(ctx)?.let { katalog = it }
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
            detail != null -> tutupDetail()
            else -> tab = 0
        }
    }
    val daftar = katalog
    when {
        putar != null -> LayarPutar(putar!!.first, putar!!.second,
            onKembali = { putar = null },
            onEpisode = { ep -> putar = putar!!.first to ep })
        detail != null -> simpan.SaveableStateProvider("detail") {
            LayarDetail(detail!!,
                onKembali = { tutupDetail() },
                onPutar = { ep -> putar = detail!! to ep })
        }
        else -> Scaffold(
            containerColor = Krem,
            bottomBar = { NavigasiBawah(tab) { fokusCari = false; tab = it } },
        ) { pad ->
            // Beranda digambar penuh sampai belakang status bar; layar lain
            // tetap mulai di bawahnya.
            val atas = if (tab == 0 && daftar?.isNotEmpty() == true) 0.dp
                else pad.calculateTopPadding()
            Box(Modifier.fillMaxSize()
                .padding(top = atas)
                .consumeWindowInsets(PaddingValues(top = atas,
                    bottom = pad.calculateBottomPadding()))) {
                simpan.SaveableStateProvider("tab$tab") { when {
                    daftar == null -> KerangkaBeranda()
                    daftar.isEmpty() -> Box(Modifier.fillMaxSize().padding(32.dp), Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Katalog belum bisa dimuat. Periksa sambunganmu.",
                                style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = { ulang++ },
                                colors = ButtonDefaults.buttonColors(containerColor = Vermillion)) {
                                Text("Coba lagi", color = Putih)
                            }
                        }
                    }
                    tab == 0 -> LayarBeranda(daftar, onDetail = { detail = it },
                        onPutar = { j, ep -> putar = j to ep },
                        onJelajah = { fokusCari = true; tab = 1 })
                    tab == 1 -> LayarJelajah(daftar, fokusCari) { fokusCari = false; detail = it }
                    tab == 2 -> LayarJadwal(daftar) { detail = it }
                    tab == 3 -> LayarDaftarSaya(daftar, subDaftar, { subDaftar = it }, onDetail = { detail = it },
                        onPutar = { j, ep -> putar = j to ep })
                    else -> LayarAkun { subDaftar = it; tab = 3 }
                } }
            }
        }
    }
}

@Composable
private fun NavigasiBawah(aktif: Int, onPilih: (Int) -> Unit) {
    Box(Modifier.fillMaxWidth().navigationBarsPadding()
        .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 12.dp)) {
        Row(Modifier.fillMaxWidth()
            .shadow(14.dp, RoundedCornerShape(32.dp), clip = false,
                ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
            .background(Kartu.copy(alpha = 0.98f), RoundedCornerShape(32.dp))
            .border(1.dp, Garis, RoundedCornerShape(32.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            TAB.forEachIndexed { i, t ->
                val dipilih = i == aktif
                val warnaLatar by androidx.compose.animation.animateColorAsState(
                    if (dipilih) Vermillion else Color.Transparent, label = "latarTab")
                val warnaIkon by androidx.compose.animation.animateColorAsState(
                    if (dipilih) Color.White else TintaLembut, label = "ikonTab")
                val skala by androidx.compose.animation.core.animateFloatAsState(
                    if (dipilih) 1.08f else 1f,
                    androidx.compose.animation.core.spring(
                        dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy,
                        stiffness = androidx.compose.animation.core.Spring.StiffnessMedium),
                    label = "skalaTab")
                Box(Modifier
                    .size(48.dp)
                    .graphicsLayer { scaleX = skala; scaleY = skala }
                    .clip(CircleShape)
                    .background(warnaLatar)
                    .clickable(interactionSource = remember { MutableInteractionSource() },
                        indication = null) { onPilih(i) },
                    contentAlignment = Alignment.Center) {
                    Icon(if (dipilih) t.ikonAktif else t.ikon, t.label, tint = warnaIkon,
                        modifier = Modifier.size(24.dp))
                }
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
    val lanjut = remember { Simpanan.progres(ctx) }
    // Unggulan campuran, maks 5: judul yang terakhir ditonton dulu (jadi
    // Lanjutkan), lalu judul bergambar poster di luar baris Tren.
    val terakhirTonton = daftar.firstOrNull { it.id == lanjut.firstOrNull()?.id }
        ?.takeIf { it.poster.isNotBlank() }
    val unggulan = (listOfNotNull(terakhirTonton) +
        daftar.filter { "tren" !in it.baris && it.poster.isNotBlank() })
        .distinctBy { it.id }.take(5)
        .ifEmpty { daftar.filter { it.poster.isNotBlank() }.take(5) }
    val hero = unggulan.firstOrNull()
    var favoritSet by remember { mutableStateOf(Simpanan.favorit(ctx)) }
    // Siapkan tautan lebih awal untuk tontonan yang paling mungkin
    // diketuk: 2 Lanjutkan Menonton teratas + hero karusel, maks 5
    // episode berurutan di latar (antre dibatalkan saat Putar/Detail
    // diketuk, tidak berebut bandwidth dengan putar aktif).
    LaunchedEffect(Unit) {
        val sasaran = mutableListOf<Sumber.PraSiap>()
        fun tambah(j: Judul, ep: Int) {
            if (sasaran.none { it.id == j.id }) sasaran += Sumber.PraSiap(
                j.id, ep, j.cadanganId, j.cadanganRute,
                bersihTambahan = j.bersihTambahan,
                tolakPenyedia = j.tolakPenyedia,
                cadanganEpisode = j.cadanganEpisode, judulTeks = j.judul,
                donghua = "donghua" in j.baris)
        }
        lanjut.take(2).forEach { p ->
            daftar.firstOrNull { it.id == p.id }?.let { tambah(it, p.episode) }
        }
        unggulan.forEach { tambah(it, it.episodePertama) }
        Sumber.praAmbilAntre(ctx, sasaran)
    }
    val jam = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val sapaan = when { jam < 11 -> "Selamat pagi"; jam < 15 -> "Selamat siang"
        jam < 19 -> "Selamat sore"; else -> "Selamat malam" }
    // Status bar transparan di paling atas, baru berlatar setelah digulir.
    val gulir = rememberLazyListState()
    val tergulir by remember { derivedStateOf {
        gulir.firstVisibleItemIndex > 0 || gulir.firstVisibleItemScrollOffset > 8 } }
    val pekat by animateFloatAsState(if (tergulir) 1f else 0f, tween(200), label = "statusBar")
    val status = rememberPagerState(pageCount = { unggulan.size })
    // Di atas banner gelap ikon harus terang, termasuk pada mode terang.
    val tampilan = LocalView.current
    val gelap = Mode.gelap
    DisposableEffect(gelap, tergulir) {
        val bilah = (tampilan.context as? Activity)?.window
            ?.let { WindowCompat.getInsetsController(it, tampilan) }
        bilah?.isAppearanceLightStatusBars = false
        onDispose { bilah?.isAppearanceLightStatusBars = !gelap }
    }
    Box(Modifier.fillMaxSize()) {
    LazyColumn(Modifier.fillMaxSize(), state = gulir,
        contentPadding = PaddingValues(bottom = ruangBawah())) {
        // Bagian atas: latar poster buram, bar atas transparan (nama + cari
        // + notifikasi), kartu poster di tengah dengan tetangga mengintip.
        item {
            val sekarang = unggulan.getOrNull(status.currentPage)
            // Geser otomatis tiap 6 detik; berhenti selama jari menarik,
            // hitungan mulai ulang dari nol sesudah halaman menetap.
            val ditarik by status.interactionSource.collectIsDraggedAsState()
            val hitung = remember { Animatable(0f) }
            LaunchedEffect(status.settledPage, ditarik, unggulan.size) {
                hitung.snapTo(0f)
                if (unggulan.size < 2 || ditarik) return@LaunchedEffect
                hitung.animateTo(1f, tween(6000, easing = LinearEasing))
                status.animateScrollToPage((status.settledPage + 1) % unggulan.size)
            }
            Box(Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(Color(0xFF08080A))) {
                if (sekarang != null) AsyncImage(sekarang.poster, null,
                    Modifier.matchParentSize().blur(48.dp), contentScale = ContentScale.Crop,
                    alpha = 0.55f)
                Box(Modifier.matchParentSize().background(Brush.verticalGradient(
                    0f to Color(0x66000000), 0.5f to Color(0x33000000), 1f to Color(0xF208080A))))
                Column(Modifier.fillMaxWidth().statusBarsPadding().padding(bottom = 24.dp)) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(androidx.compose.ui.text.buildAnnotatedString {
                            withStyle(androidx.compose.ui.text.SpanStyle(color = Color.White)) { append("ani") }
                            withStyle(androidx.compose.ui.text.SpanStyle(color = Vermillion)) { append("chin") }
                        }, modifier = Modifier.weight(1f), fontWeight = FontWeight.Black,
                            fontSize = 30.sp, letterSpacing = (-1.2).sp)
                        Box(Modifier.size(40.dp).clickable { onJelajah() }, Alignment.Center) {
                            Icon(Icons.Filled.Search, "Cari", tint = Putih)
                        }
                        Box(Modifier.size(40.dp), Alignment.Center) {
                            Icon(Icons.Filled.Notifications, "Notifikasi", tint = Putih)
                            Box(Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 9.dp)
                                .size(8.dp).clip(CircleShape).background(Vermillion))
                        }
                    }
                    if (sekarang != null) {
                        val lebarKartu = 200.dp
                        val sisi = (LocalConfiguration.current.screenWidthDp.dp - lebarKartu) / 2
                        Spacer(Modifier.height(8.dp))
                        HorizontalPager(status, Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = sisi),
                            pageSize = PageSize.Fixed(lebarKartu), pageSpacing = 14.dp) { i ->
                            val j = unggulan[i]
                            val jarak = ((status.currentPage - i) + status.currentPageOffsetFraction)
                                .absoluteValue.coerceIn(0f, 1f)
                            Box(Modifier.width(lebarKartu).aspectRatio(2f / 3f)
                                .graphicsLayer {
                                    val skala = lerp(1f, 0.86f, jarak)
                                    scaleX = skala; scaleY = skala
                                    alpha = lerp(1f, 0.6f, jarak)
                                }
                                .clip(RoundedCornerShape(24.dp)).background(KremGelap)
                                .border(1.dp, Color(0x26FFFFFF), RoundedCornerShape(24.dp))
                                .clickable { onDetail(j) }) {
                                AsyncImage(j.poster, j.judul, Modifier.matchParentSize(),
                                    contentScale = ContentScale.Crop)
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        Text(sekarang.judul, color = Putih, maxLines = 2,
                            overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp))
                        val meta = listOfNotNull(
                            sekarang.tahun.takeIf { it > 0 }?.toString(),
                            sekarang.genre.take(2).joinToString(", ") { labelGenre(it) }
                                .ifBlank { null },
                            sekarang.skor.takeIf { it > 0 }?.let { "★ %.1f".format(it) })
                            .joinToString(" · ")
                        Text(meta, color = Color(0xFFD8D4E0), textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
                        Spacer(Modifier.height(16.dp))
                        val prog = lanjut.firstOrNull { it.id == sekarang.id }
                        val disimpan = sekarang.id in favoritSet
                        Row(Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Button(onClick = {
                                    onPutar(sekarang, prog?.episode ?: sekarang.episodePertama) },
                                modifier = Modifier.weight(1f).height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                shape = RoundedCornerShape(50)) {
                                Icon(Icons.Filled.PlayArrow, null, tint = Color(0xFF16151A))
                                Text(if (prog != null) " Lanjutkan Eps ${prog.episode}" else " Putar",
                                    color = Color(0xFF16151A), fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp, maxLines = 1)
                            }
                            Box(Modifier.size(48.dp).clip(CircleShape)
                                .background(Color(0x29FFFFFF))
                                .border(1.dp, if (disimpan) Vermillion else Color(0x33FFFFFF), CircleShape)
                                .clickable {
                                    Simpanan.ubahFavorit(ctx, sekarang.id)
                                    favoritSet = Simpanan.favorit(ctx) },
                                Alignment.Center) {
                                Icon(if (disimpan) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                    if (disimpan) "Hapus dari daftar" else "Tambah ke daftar",
                                    tint = if (disimpan) Vermillion else Putih)
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                            repeat(unggulan.size) { i ->
                                val isi = when {
                                    i < status.currentPage -> 1f
                                    i == status.currentPage -> hitung.value
                                    else -> 0f
                                }
                                Box(Modifier.padding(horizontal = 2.dp).size(26.dp, 4.dp)
                                    .clip(CircleShape).background(Color(0x40FFFFFF))) {
                                    Box(Modifier.fillMaxHeight().fillMaxWidth(isi)
                                        .background(Color.White))
                                }
                            }
                        }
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
    // Saat digulir, status bar memakai tampilan banner (poster buram + gradasi)
    // agar warnanya sama dengan posisi paling atas, tidak hitam polos.
    Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars)
        .graphicsLayer { alpha = pekat }.background(Color(0xFF08080A))) {
        val poster = unggulan.getOrNull(status.currentPage)?.poster
        if (poster != null) AsyncImage(poster, null,
            Modifier.matchParentSize().blur(48.dp), contentScale = ContentScale.Crop,
            alpha = 0.55f)
        Box(Modifier.matchParentSize().background(Color(0x66000000)))
    }
    }
}

