package com.animekit.app.pemutar
import androidx.activity.compose.BackHandler
import com.animekit.app.data.AniList
import com.animekit.app.data.DebugWaktu // DEBUG-WAKTU
import com.animekit.app.data.PanelDebugWaktu // DEBUG-WAKTU

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.ui.unit.Dp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import android.app.Activity
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.AudioAttributes
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items as itemsRow
import com.animekit.app.ui.Kuning
import com.animekit.app.ui.Hitam
import com.animekit.app.ui.labelEpisode
import androidx.compose.ui.draw.rotate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.SeekParameters
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.HttpDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener // DEBUG-WAKTU
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.AdaptiveTrackSelection
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.PlayerView
import com.animekit.app.data.Calon
import com.animekit.app.data.Judul
import com.animekit.app.data.Katalog
import com.animekit.app.data.Progres
import com.animekit.app.data.Simpanan
import com.animekit.app.data.Sumber
import com.animekit.app.data.labelGenre
import com.animekit.app.data.labelFormat
import com.animekit.app.data.labelStatus
import com.animekit.app.ui.ChipApp
import com.animekit.app.ui.Kartu
import com.animekit.app.ui.KremGelap
import com.animekit.app.ui.Krem
import com.animekit.app.ui.Putih
import com.animekit.app.ui.Tinta
import com.animekit.app.ui.TintaLembut
import com.animekit.app.ui.Vermillion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.Request
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale

/**
 * Kualitas TETAP (perintah pengguna 2026-12-18 22:40 WITA:
 * "720p tetap, jangan naik turun sendiri"). Bawaan 720p dikunci
 * sejak prepare, tanpa Otomatis: tidak mulai 480p lalu naik,
 * tidak turun 480p saat tersendat lalu naik lagi. Kualitas hanya
 * berubah bila penonton memilih manual di panel. Tersendat/gagal
 * ditangani buffer, coba lagi, atau ganti calon bersih+selaras
 * lain pada ember terpilih yang sama. Ember terpilih tidak ada
 * di calon mana pun: ember nyata terdekat dipakai dan label
 * menunjukkan ember itu apa adanya (Kualitas.terdekat).
 */
private val AksenPutar = Putih
private val AbuPutar = Color(0xFFA7A7AD)

internal fun ukuranEmber(ember: Int): Pair<Int, Int> = when (ember) {
    1080 -> 1920 to 1080
    480 -> 854 to 480
    else -> 1280 to 720
}

/**
 * Jeda ulang muat pemutar (pola aplikasi streaming matang):
 * 403/404/410 tidak pernah sembuh dengan mengulang URL yang sama
 * (token kedaluwarsa/header ditolak), jadi langsung fatal supaya
 * ganti calon jalan. Galat lain diulang singkat 0,5-1 detik.
 * [bawaan] adalah keputusan kebijakan Media3; TIME_UNSET darinya
 * (parser dll) tetap dihormati.
 */
internal fun jedaUlangMs(kodeHttp: Int?, jumlahGalat: Int, bawaan: Long): Long =
    when {
        kodeHttp == 403 || kodeHttp == 404 || kodeHttp == 410 -> C.TIME_UNSET
        bawaan == C.TIME_UNSET -> C.TIME_UNSET
        else -> minOf(jumlahGalat.coerceAtLeast(1) * 500L, 1_000L)
    }

/**
 * Retry satu lapis untuk banyak calon: manifest cukup 1x ulang
 * (host mati cepat ditinggalkan ke calon berikut), segmen media
 * 3x (galat sesaat lebih murah diulang di tempat daripada ganti
 * calon dan menggeser posisi/sub).
 */
@OptIn(UnstableApi::class)
internal fun kebijakanGalatPutar(): LoadErrorHandlingPolicy =
    object : DefaultLoadErrorHandlingPolicy() {
        override fun getMinimumLoadableRetryCount(dataType: Int): Int =
            if (dataType == C.DATA_TYPE_MANIFEST) 1 else 3

        override fun getRetryDelayMsFor(
            loadErrorInfo: LoadErrorHandlingPolicy.LoadErrorInfo): Long {
            var sebab: Throwable? = loadErrorInfo.exception
            var kode: Int? = null
            while (sebab != null && kode == null) {
                if (sebab is HttpDataSource.InvalidResponseCodeException)
                    kode = sebab.responseCode
                sebab = sebab.cause
            }
            return jedaUlangMs(kode, loadErrorInfo.errorCount,
                super.getRetryDelayMsFor(loadErrorInfo))
        }
    }

/** Sisa di bawah 30 detik dianggap selesai: putar lagi dari awal. */
internal fun tamat(posisi: Long, durasi: Long): Boolean =
    durasi > 0 && durasi - posisi < 30_000

private fun Context.cariActivity(): Activity? {
    var c: Context? = this
    while (c is ContextWrapper) { if (c is Activity) return c; c = c.baseContext }
    return null
}

@Composable
fun LayarPutar(judul: Judul, episode: Int, onKembali: () -> Unit, onEpisode: (Int) -> Unit) {
    val ctx = LocalContext.current
    // Layar penuh bertahan antar-episode; orientasi baru direset saat keluar pemutar.
    // Mulai dari halaman potret; lanskap hanya saat penonton menekan layar penuh.
    val layarPenuh = remember { mutableStateOf(false) }
    DisposableEffect(layarPenuh.value) {
        ctx.cariActivity()?.requestedOrientation = if (layarPenuh.value)
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        else ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        onDispose { }
    }
    DisposableEffect(Unit) {
        onDispose {
            ctx.cariActivity()?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
    }
    // Layar penuh menyembunyikan status bar dan navigasi; usap dari tepi
    // memunculkannya sebentar. Dikembalikan saat keluar.
    DisposableEffect(layarPenuh.value) {
        val jendela = ctx.cariActivity()?.window
        val bilah = jendela?.let { WindowCompat.getInsetsController(it, it.decorView) }
        if (layarPenuh.value) {
            bilah?.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            bilah?.hide(WindowInsetsCompat.Type.systemBars())
        }
        onDispose { bilah?.show(WindowInsetsCompat.Type.systemBars()) }
    }
    // Ganti episode = pemutar dan seluruh state baru. Tanpa key, listener,
    // loop progres, dan gantiCalon tetap memegang nomor episode pertama.
    key(judul.id, episode) {
        IsiPutar(judul, episode, layarPenuh, onKembali, onEpisode)
    }
}

@OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IsiPutar(judul: Judul, episode: Int, layarPenuhState: MutableState<Boolean>,
                     onKembali: () -> Unit, onEpisode: (Int) -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var calon by remember { mutableStateOf<List<Calon>>(emptyList()) }
    var indeks by remember { mutableIntStateOf(0) }
    var memuat by remember { mutableStateOf(true) }
    var gagal by remember { mutableStateOf(false) }
    var subId by remember { mutableStateOf<String?>(null) }
    var pilihanSub by remember { mutableStateOf("id") }
    var panel by remember { mutableStateOf(false) }
    var panelBawah by remember { mutableStateOf("") }
    var terkunci by remember { mutableStateOf(false) }
    var kecepatan by remember { mutableStateOf(1f) }
    var otomatisBerikut by remember {
        mutableStateOf(Simpanan.pengaturan(ctx, "otomatis")) }
    var lewatiOtomatis by remember {
        mutableStateOf(Simpanan.pengaturan(ctx, "lewati", false)) }
    val drafKomentar = remember { mutableStateOf("") }
    val komentar = ingatKomentar(judul.id, episode)
    val gulir = rememberScrollState()
    var main by remember { mutableStateOf(false) }
    // Niat putar (bukan hasil buffering): ikon play/pause dan auto-sembunyi
    // tidak berkedip saat video tersendat.
    var ingin by remember { mutableStateOf(true) }
    var posisi by remember { mutableLongStateOf(0L) }
    var durasi by remember { mutableLongStateOf(0L) }
    var layarPenuh by layarPenuhState
    var pembuka by remember(judul.id, episode) { mutableStateOf<LongRange?>(null) }
    var sudahLewati by remember(judul.id, episode) { mutableStateOf(false) }
    LaunchedEffect(judul.id, episode, durasi > 0) {
        if (durasi > 0) pembuka = AniList.pembuka(judul.id, episode, durasi)
    }
    // Kembali saat menu pengaturan terbuka: tutup menu dulu, bukan keluar pemutar.
    BackHandler(panel || panelBawah.isNotEmpty()) { panel = false; panelBawah = "" }
    // Saat layar penuh, Kembali hanya keluar dari layar penuh.
    BackHandler(layarPenuh && !panel && panelBawah.isEmpty()) { layarPenuh = false }
    var bingkai by remember { mutableStateOf(false) }
    var cues by remember { mutableStateOf<List<CueSub>>(emptyList()) }
    var macetSejak by remember { mutableLongStateOf(0L) }
    // Posisi halus khusus subtitle (100 ms), terpisah dari loop 500 ms.
    var posisiSub by remember { mutableLongStateOf(0L) }
    var tanpaBingkai by remember { mutableLongStateOf(0L) }
    // Total tanpa frame per episode: TIDAK di-reset saat ganti calon/cari ulang,
    // supaya tenggat benar-benar berlaku walau calon bergilir tiap 10 dtk.
    var totalTanpaBingkai by remember { mutableLongStateOf(0L) }
    var hostMati by remember { mutableStateOf<Set<String>>(emptySet()) }
    var sudahCariUlang by remember { mutableIntStateOf(0) }
    var hostSuksesTercatat by remember { mutableStateOf<String?>(null) }
    // Panel kualitas LEBUR semua sumber: ember 1080/720/480
    // nyata dari semua calon, tanpa Otomatis. Pilih ember di luar
    // jalur kini = pindah calon sumber yang punya ember itu.
    var kualitasAda by remember { mutableStateOf<List<Int>>(emptyList()) }
    var kualitasJalan by remember { mutableIntStateOf(0) }
    // Bawaan selalu 720p TETAP sejak prepare (tanpa Otomatis,
    // tanpa naik/turun sendiri). Hanya pilihan manual penonton
    // di panel yang mengganti ember ini.
    var kualitasPilih by remember { mutableIntStateOf(Kualitas.BAWAAN) }
    // Pindah calon demi ember terpilih cukup sekali per episode
    // (cegah bolak-balik bila trek nyata tidak sesuai data probe).
    var sudahPindahKualitas by remember { mutableStateOf(false) }
    // Kunci trek ember terpilih setara manual sejak trek terbaca:
    // batas ukuran saja (tanpa override) tidak memaksa renderer
    // mulai dan ABR bisa memilih varian lain (panel HP Death
    // Note ep1 siap tapi frame '-' layar hitam, pilih manual
    // langsung tampil). Override eksplisit yang bekerja.
    var sudahKunciAwal by remember { mutableStateOf(false) }
    var sudahSentakAwal by remember { mutableStateOf(false) }
    val pemilih = remember {
        // Ember dikunci override (Kualitas.pilih); ABR tidak
        // menaikkan/menurunkan kualitas sendiri.
        DefaultTrackSelector(ctx,
            AdaptiveTrackSelection.Factory(12_000, 25_000, 25_000, 0.7f)).apply {
            parameters = buildUponParameters()
                .setPreferredTextLanguage("id")
                .setMaxVideoSize(1280, 720)
                .setExceedVideoConstraintsIfNecessary(true)
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                .build()
        }
    }
    val player = remember {
        Sumber.siapkanCache(ctx)
        ExoPlayer.Builder(ctx).setTrackSelector(pemilih)
            // Meter bersama: ABR membaca estimasi jaringan yang sama
            // dengan yang mengunduh segmen, bertahan antar-episode.
            .setBandwidthMeter(Sumber.meterBandwidth(ctx))
            // Buffer siap 30-60 dtk, mulai sesudah 0,8 dtk buffer,
            // lanjut sesudah macet 2,5 dtk: mulai tetap cepat, tapi
            // bangkit dengan buffer terlalu tipis di jaringan yang
            // baru terbukti lambat hanya menjadwalkan macet berikut.
            .setLoadControl(DefaultLoadControl.Builder()
                .setBufferDurationsMs(30_000, 60_000, 800, 2_500)
                // Utamakan durasi buffer daripada ukuran byte: di 4G
                // naik-turun kualitas varian berubah, target waktu
                // buffer tetap tercapai (fitur Media3 terbuka).
                .setPrioritizeTimeOverSizeThresholds(true)
                // Simpan 30 dtk ke belakang: geser mundur tidak
                // mengunduh ulang segmen yang baru diputar.
                .setBackBuffer(30_000, true).build())
            .setAudioAttributes(AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE).build(), true)
            .setHandleAudioBecomingNoisy(true)
            .build().also { p -> // DEBUG-WAKTU rincian muat pertama
                p.addAnalyticsListener(object : AnalyticsListener {
                    override fun onLoadCompleted(
                        eventTime: AnalyticsListener.EventTime,
                        loadEventInfo: androidx.media3.exoplayer.source
                            .LoadEventInfo,
                        mediaLoadData: androidx.media3.exoplayer.source
                            .MediaLoadData,
                    ) {
                        val jenis = when {
                            mediaLoadData.dataType == C.DATA_TYPE_MANIFEST ->
                                "playlist"
                            mediaLoadData.trackType == C.TRACK_TYPE_VIDEO ->
                                "video"
                            mediaLoadData.trackType == C.TRACK_TYPE_AUDIO ->
                                "audio"
                            // Segmen TS muxed (video+audio satu
                            // berkas): trackType UNKNOWN, dulu tidak
                            // tercatat segV 0KB di panel HP.
                            mediaLoadData.dataType == C.DATA_TYPE_MEDIA ->
                                "video"
                            else -> ""
                        }
                        if (jenis.isNotEmpty()) DebugWaktu.muatPertama(
                            jenis, loadEventInfo.bytesLoaded)
                    }
                })
            }
    }
    val siklus = (ctx.cariActivity() as? ComponentActivity)?.lifecycle

    fun siapkan(c: Calon, posisiAwal: Long) {
        // FAIL-CLOSED: calon selaras=false tidak pernah prepare.
        if (!c.selaras) {
            val berikut = calon.withIndex().firstOrNull {
                it.index > indeks && it.value.selaras && it.value.bersih }
            if (berikut != null) {
                indeks = berikut.index
                siapkan(berikut.value, posisiAwal)
            } else { gagal = true; memuat = false }
            return
        }
        val subs = mutableListOf<MediaItem.SubtitleConfiguration>()
        // Sub Indonesia sudah menempel di video: tanpa konfigurasi sub
        // sampingan sama sekali, apa pun pilihan penonton (sub ganda).
        if (!c.subMenempel) {
        // Sub sampingan TIDAK dipasang ke MediaItem: yang tampil hanya
        // overlay sendiri, dan 404 pada VTT sampingan fatal bagi video.
        }
        // URL HLS tanpa akhiran .m3u8 (proxy/sumber baru) wajib
        // mime eksplisit: tanpa ini pemutar membacanya sebagai
        // berkas biasa dan gagal total di semua judul yang calon
        // teratasnya dari jalur itu (AoT/A Silent Voice 2026-12-17).
        val mp4 = c.subMenempel || c.url.contains(".mp4") ||
            c.url.contains("pixeldrain.com/api/file/") ||
            c.url.contains("googlevideo.com/videoplayback")
        val item = MediaItem.Builder().setUri(c.url)
            .apply { if (!mp4) setMimeType(MimeTypes.APPLICATION_M3U8) }
            .setSubtitleConfigurations(subs).build()
        // Semua header penyedia ikut (Referer + Origin); tanpa Origin
        // sebagian host segmen menjawab 403 walau master lolos.
        // Pemutar wajib memakai tumpukan jaringan yang sama dengan
        // validasi calon (OkHttp: HTTP/2, alihan https<->http, header
        // persis). Dulu pemutar memakai HttpURLConnection bawaan:
        // calon lolos validasi OkHttp di HP tetapi gagal dimuat
        // pemutar di semua judul (laporan pengguna 2026-12-17).
        val pabrik = OkHttpDataSource.Factory(Katalog.http.newBuilder()
            .addInterceptor(PenambahResolusi)
            .addInterceptor(PlaylistLangsung).build())
            // Byte segmen ikut terukur meter bersama di atas.
            .setTransferListener(Sumber.meterBandwidth(ctx).transferListener)
            .setUserAgent("Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/149.0.0.0 Mobile Safari/537.36")
            .setDefaultRequestProperties(c.headers.ifEmpty { mapOf("Referer" to c.referer) })
        // Playlist ter-XOR sumber keenam dibuka lapisan DataSource;
        // calon lain kunci kosong = pabrik apa adanya.
        val pabrikPlaylist = Sumber.pabrikPlaylist(pabrik, c.kunciPlaylist)
        // DefaultMediaSourceFactory menggabungkan subtitle sampingan ke HLS;
        // HlsMediaSource langsung mengabaikannya (bug sub tidak tampil 1.0.0).
        // Pilihan kualitas tampil sejak awal dari varian master calon
        // (validasi), digabung trek pemutar begitu terbaca. Pilihan
        // manual penonton dipertahankan saat ganti calon/sub.
        kualitasAda = Kualitas.lebur(calon.ifEmpty { listOf(c) })
        // Label kualitas sejak prepare = ember terpilih (bawaan
        // 720p), atau ember nyata terdekat calon ini bila ember
        // terpilih tidak disediakan calon ini. Trek terpilih
        // memperbarui label apa adanya.
        kualitasJalan = Kualitas.terdekat(kualitasPilih,
            Kualitas.emberCalon(c)) ?: kualitasPilih
        DebugWaktu.kualitasJalan(kualitasJalan) // DEBUG-WAKTU
        pemilih.parameters = pemilih.buildUponParameters()
            // Calon audio banyak bahasa: kunci trek Jepang eksplisit,
            // bawaan pemutar bisa memilih bahasa lain. Calon lain
            // tanpa preferensi (dub tetap audio bawaannya).
            .setPreferredAudioLanguages(
                *(if (c.audioJpn) arrayOf("jpn", "ja") else emptyArray<String>()))
            .setPreferredTextLanguage("id")
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, pilihanSub == "off" || c.subMenempel)
            .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
            // Ember terpilih dikunci sejak prepare: batas ukuran
            // persis ember itu (bawaan 720p, bukan mulai 480p).
            // exceed=true hanya supaya ember nyata terdekat di
            // atasnya tetap bisa tampil bila jalur ini tidak
            // punya ember terpilih sama sekali; override trek di
            // onTracksChanged mengunci ember persis/terdekat.
            .setExceedVideoConstraintsIfNecessary(true)
            .setMaxVideoSize(ukuranEmber(kualitasPilih).first,
                ukuranEmber(kualitasPilih).second)
            .build()
        // Timer macet wajib mulai dari nol untuk calon ini: timer
        // lama membuat calon berikutnya hanya dapat sisa waktu
        // dan semua calon habis bergiliran (audit 2026-12-17).
        macetSejak = 0; tanpaBingkai = 0
        // Tanpa CacheDataSource: playlist HLS ikut ter-cache dan
        // segmen pra-ambil setengah jadi bisa meracuni pemutaran
        // berikutnya (stuck memuat semua judul 2026-12-17).
        // Resume/seek ke keyframe terdekat: posisi resume di
        // tengah GOP membuat frame hitam sampai IDR berikut
        // (Death Note ep1 resume 1:33 siap 810ms frame '-',
        // segV 331KB). Snap ke awal segmen berisi posisi.
        player.setSeekParameters(SeekParameters.CLOSEST_SYNC)
        player.setMediaSource(DefaultMediaSourceFactory(pabrikPlaylist)
            .setLoadErrorHandlingPolicy(kebijakanGalatPutar())
            .createMediaSource(item), posisiAwal)
        DebugWaktu.prepare() // DEBUG-WAKTU
        player.prepare()
        player.playWhenReady = siklus?.currentState?.isAtLeast(Lifecycle.State.STARTED) != false
        bingkai = false; sudahKunciAwal = false; sudahSentakAwal = false
    }

    // lompatKeluarga: macet/error wajib lompat ke keluarga gudang
    // lain (vidtube+megaplay satu keluarga), bukan tetangga
    // antrean berikutnya. Pilihan manual penonton tidak dilompatkan.
    var galatJaringanLokal = false
    fun gantiCalon(berikutnya: Int, blacklist: Boolean = true,
                   lompatKeluarga: Boolean = blacklist) {
        if (blacklist && !galatJaringanLokal) calon.getOrNull(indeks)?.let { c ->
            runCatching { java.net.URI(c.url).host }.getOrNull()
                ?.let { hostMati = hostMati + it
                    // Host gagal dicatat lokal: episode berikut host
                    // ini turun antrean, tidak dicoba pertama lagi.
                    Simpanan.catatHost(ctx, it, sukses = false) }
        }
        // Gagal jalur saat kualitas manual dipilih: lompat ke calon
        // berikutnya yang punya ember itu, jangan turun kualitas
        // diam-diam. Tidak ada = urutan biasa.
        // Ganti jalur dahulukan penyedia BERBEDA: antrean kepala bisa
        // berisi pintu cepat + penyedia utama satu keluarga gudang,
        // mengganti ke tetangga sekeluarga mengulang macet yang sama
        // (susunan sumber, perintah pengguna 2026-12-17).
        val penyediaGagal = calon.getOrNull(indeks)?.penyedia
        // Beda KELUARGA gudang, bukan sekadar beda nama penyedia:
        // vidtube macet tidak boleh pindah ke megaplay (gudang
        // sama) selama ada keluarga lain bersub selaras; megaplay
        // hanya jalan terakhir bila keluarga lain tidak ada.
        val bedaPenyedia = if (lompatKeluarga && berikutnya < calon.size)
            Sumber.indeksBedaKeluarga(calon, berikutnya, penyediaGagal) {
                kualitasPilih == 0 || Kualitas.punya(it, kualitasPilih) }
            else null
        val tujuan = bedaPenyedia ?: if (kualitasPilih > 0 && berikutnya < calon.size &&
            !Kualitas.punya(calon[berikutnya], kualitasPilih))
            (berikutnya until calon.size).firstOrNull {
                calon[it].dub == calon[berikutnya].dub &&
                    Kualitas.punya(calon[it], kualitasPilih) }
                ?: berikutnya
        else berikutnya
        if (tujuan < calon.size) {
            val berikutnya = tujuan
            // Koreksi posisi sebesar selisih geser timeline antarcalon,
            // supaya adegan dan sub tidak melompat saat ganti calon.
            val koreksi = calon[berikutnya].geserSubMs -
                (calon.getOrNull(indeks)?.geserSubMs ?: 0L)
            indeks = berikutnya
            siapkan(calon[berikutnya], (posisi + koreksi).coerceAtLeast(0))
            return
        }
        // Calon habis: cari ulang segar tanpa host yang terbukti mati,
        // jangan langsung menyerah (pola aplikasi serupa).
        // Cari ulang sampai 3 putaran, tiap putaran host mati
        // dikecualikan: satu putaran bisa habis di calon utama yang
        // mati semua sebelum cadangan sempat ikut (Your Lie in
        // April ep1 gagal total 2026-12-17).
        if (sudahCariUlang < 3) {
            sudahCariUlang += 1; memuat = true
            scope.launch {
                val mulaiLangsung = java.util.concurrent.atomic.AtomicBoolean(false)
                val baru = withTimeoutOrNull(24000) { Sumber.calon(judul.id, episode,
                    kecualiHost = hostMati, paksaSegar = true,
                    cadanganId = judul.cadanganId,
                    cadanganRute = judul.cadanganRute,
                    bersihTambahan = judul.bersihTambahan,
                    tolakPenyedia = judul.tolakPenyedia,
                    cadanganEpisode = judul.cadanganEpisode,
                    judulTeks = judul.judul, donghua = "donghua" in judul.baris,
                    onPertama = { daftar ->
                        if (daftar.isNotEmpty() && mulaiLangsung.compareAndSet(false, true))
                            scope.launch {
                                val pertama = Simpanan.urutSehat(ctx, daftar)
                                calon = pertama + calon.filter { c ->
                                    pertama.none { it.url == c.url } }
                                indeks = 0; memuat = false; gagal = false
                                siapkan(calon[0], posisi)
                            }
                    }) } ?: emptyList()
                if (mulaiLangsung.get()) {
                    if (baru.isNotEmpty())
                        calon = calon + baru.filter { c -> calon.none { it.url == c.url } }
                } else {
                    memuat = false
                    if (baru.isEmpty()) gagal = true
                    else { calon = Simpanan.urutSehat(ctx, baru); indeks = 0; siapkan(calon[0], posisi) }
                }
            }
        } else { gagal = true; memuat = false }
    }

    fun cobaLagi() {
        gagal = false; memuat = true; sudahCariUlang = 0; totalTanpaBingkai = 0
        scope.launch {
            val mulaiLangsung = java.util.concurrent.atomic.AtomicBoolean(false)
            val baru = withTimeoutOrNull(24000) { Sumber.calon(judul.id, episode,
                kecualiHost = hostMati, paksaSegar = true,
                    cadanganId = judul.cadanganId,
                    cadanganRute = judul.cadanganRute,
                    bersihTambahan = judul.bersihTambahan,
                    tolakPenyedia = judul.tolakPenyedia,
                    cadanganEpisode = judul.cadanganEpisode,
                    judulTeks = judul.judul, donghua = "donghua" in judul.baris,
                    onPertama = { daftar ->
                        if (daftar.isNotEmpty() && mulaiLangsung.compareAndSet(false, true))
                            scope.launch {
                                val pertama = Simpanan.urutSehat(ctx, daftar)
                                calon = pertama + calon.filter { c ->
                                    pertama.none { it.url == c.url } }
                                indeks = 0; memuat = false; gagal = false
                                siapkan(calon[0], posisi)
                            }
                    }) } ?: emptyList()
            // Semua host sudah dikecualikan tapi tetap kosong: coba sekali
            // lagi tanpa pengecualian, host bisa pulih.
            val akhir = if (baru.isEmpty() && hostMati.isNotEmpty()) {
                hostMati = emptySet()
                withTimeoutOrNull(24000) { Sumber.calon(judul.id, episode, paksaSegar = true,
                    cadanganId = judul.cadanganId, cadanganRute = judul.cadanganRute,
                    bersihTambahan = judul.bersihTambahan,
                    tolakPenyedia = judul.tolakPenyedia,
                    cadanganEpisode = judul.cadanganEpisode,
                    judulTeks = judul.judul, donghua = "donghua" in judul.baris) } ?: emptyList()
            } else baru
            if (mulaiLangsung.get()) {
                if (akhir.isNotEmpty())
                    calon = calon + akhir.filter { c -> calon.none { it.url == c.url } }
            } else {
                memuat = false
                if (akhir.isEmpty()) gagal = true
                else { calon = Simpanan.urutSehat(ctx, akhir); indeks = 0; siapkan(calon[0], posisi) }
            }
        }
    }

    LaunchedEffect(judul.id, episode) {
        DebugWaktu.masuk(judul.id, episode) // DEBUG-WAKTU
        memuat = true; gagal = false; indeks = 0
        // Posisi tersimpan + durasi katalog tampil seketika, bukan 0:00/0:00.
        posisi = Simpanan.progresJudul(ctx, judul.id)
            ?.takeIf { it.episode == episode && !tamat(it.posisi, it.durasi) }?.posisi ?: 0L
        durasi = judul.durasiDetik * 1000L
        hostMati = emptySet(); sudahCariUlang = 0; bingkai = false
        kualitasPilih = Kualitas.BAWAAN; kualitasAda = emptyList(); kualitasJalan = 0
        sudahPindahKualitas = false
        // Sub dan calon dicari paralel: sub ditunggu dulu membuat
        // layar stuck Memuat walau calon sudah siap (Black Clover
        // ep1 2026-12-17). Pilihan awal Indonesia; overlay menyusul.
        pilihanSub = "id"
        scope.launch {
            val s = withTimeoutOrNull(6000) {
                Katalog.subIndonesia(judul.id, episode) }
            if (s != null) subId = s
        }
        // Sub Indonesia gagal sekali (4G) tidak boleh menyerah seumur
        // layar (audit donghua 2026-12-16): coba lagi di latar, video
        // tidak ditahan. Pilihan manual penonton tidak ditimpa.
        if (subId == null) scope.launch {
            repeat(4) {
                delay(3000)
                val s = Katalog.subIndonesia(judul.id, episode)
                if (s != null && subId == null) {
                    subId = s
                    if (pilihanSub == "en") pilihanSub = "id"
                    return@launch
                }
            }
        }
        // Alur benar (pengguna 2026-12-17 03:32): calon bersih
        // pertama langsung diputar begitu tiba, cadangan dicari
        // di belakang layar dan digabung ke antrean, sub diambil
        // paralel di atas dan tidak menahan video, macet ganti
        // jalur otomatis. Berlaku semua judul/episode.
        val awal = Simpanan.progresJudul(ctx, judul.id)
            ?.takeIf { it.episode == episode && !tamat(it.posisi, it.durasi) }?.posisi ?: 0L
        posisi = awal
        val mulaiLangsung = java.util.concurrent.atomic.AtomicBoolean(false)
        val daftarPenuh = Simpanan.urutSehat(ctx, withTimeoutOrNull(24000) {
            Sumber.calon(judul.id, episode, cadanganId = judul.cadanganId,
            cadanganRute = judul.cadanganRute,
            bersihTambahan = judul.bersihTambahan,
            tolakPenyedia = judul.tolakPenyedia,
            cadanganEpisode = judul.cadanganEpisode,
                    judulTeks = judul.judul, donghua = "donghua" in judul.baris,
                    onPertama = { daftar ->
                        if (daftar.isNotEmpty() && mulaiLangsung.compareAndSet(false, true))
                            scope.launch {
                                val pertama = Simpanan.urutSehat(ctx, daftar)
                                calon = pertama + calon.filter { c ->
                                    pertama.none { it.url == c.url } }
                                indeks = 0; memuat = false
                                DebugWaktu.calonTiba(calon[0].penyedia, calon[0].selaras) // DEBUG-WAKTU
                                android.util.Log.i("AnimekitPutar",
                                    "calonPertama langsung penyedia=${calon[0].penyedia} " +
                                    "bersih=${calon[0].bersih} selaras=${calon[0].selaras}")
                                siapkan(calon[0], awal)
                            }
                    }) } ?: emptyList())
        if (mulaiLangsung.get()) {
            // Jalur kini tidak diganggu; cadangan penuh antre di belakang.
            if (daftarPenuh.isNotEmpty())
                calon = calon + daftarPenuh.filter { c -> calon.none { it.url == c.url } }
        } else if (daftarPenuh.isEmpty()) { gagal = true; memuat = false }
        else {
            calon = daftarPenuh
            DebugWaktu.calonTiba(calon[0].penyedia, calon[0].selaras) // DEBUG-WAKTU
            siapkan(calon[0], awal)
            memuat = false
        }
    }

    // Kerja latar (probe kualitas, cari sumber lengkap, pra-ambil
    // episode berikut) berebut bandwidth dengan segmen video bila
    // jalan sejak frame pertama: di 4G lambat buffer tidak pernah
    // terbentuk dan video macet di tengah (Beerus ep1 0:29,
    // 2026-12-17). Semua kerja latar menunggu buffer di depan
    // sehat dulu; batas tunggu supaya panel/episode berikut tetap
    // akhirnya dilengkapi di jaringan yang tidak pernah sehat.
    suspend fun tungguBufferSehat(minDepanMs: Long = 20_000,
                                  maksTungguMs: Long = 90_000) {
        val mulai = System.currentTimeMillis()
        while (System.currentTimeMillis() - mulai < maksTungguMs) {
            if (bingkai &&
                player.bufferedPosition - player.currentPosition >= minDepanMs)
                return
            delay(1_000)
        }
    }

    // Ember calon antrean ganti-jalur dilengkapi di latar (probe
    // master saja) supaya panel lebur lengkap 4 kualitas nyata;
    // frame pertama tidak ditahan. Probe gagal diulang sekali
    // lagi sesudah jeda: dulu url ditandai sudah-diprobe SEBELUM
    // probe jalan, jadi satu kegagalan 4G membuat ember 720/480
    // hilang seumur layar (Steins;Gate ep1 2026-12-17).
    var percobaanProbe by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    LaunchedEffect(calon) {
        kualitasAda = Kualitas.lebur(calon)
        val perlu = calon.filter { it.kualitas.isEmpty() && !it.subMenempel &&
            (percobaanProbe[it.url] ?: 0) < 2 }
        if (perlu.isNotEmpty()) {
            tungguBufferSehat()
            if (perlu.any { (percobaanProbe[it.url] ?: 0) >= 1 }) delay(3000)
            percobaanProbe = percobaanProbe +
                perlu.associate { it.url to ((percobaanProbe[it.url] ?: 0) + 1) }
            val lengkap = Sumber.lengkapiKualitas(calon)
            if (lengkap != calon) calon = lengkap
            kualitasAda = Kualitas.lebur(lengkap)
        }
    }

    // Balapan awal memotong sumber lambat demi frame pertama
    // cepat, jadi panel lebur bisa kehilangan ember sumber yang
    // belum terkumpul (Steins;Gate ep1 hanya 1080/360 padahal
    // jalur 720/480 ada). Sesudah putar mulai, semua sumber
    // dicari lengkap sekali di latar dan calon barunya ditambah
    // ke antrean (indeks/jalur kini tidak berubah), embernya
    // dilengkapi probe di atas. Berlaku semua judul/episode.
    var sudahLengkapiSumber by remember(judul.id, episode) {
        mutableStateOf(false) }
    LaunchedEffect(calon.isNotEmpty(), judul.id, episode) {
        if (calon.isEmpty() || sudahLengkapiSumber) return@LaunchedEffect
        sudahLengkapiSumber = true
        tungguBufferSehat(25_000)
        val lengkap = runCatching { Sumber.calon(judul.id, episode,
            paksaSegar = true, tungguSemua = true,
            cadanganId = judul.cadanganId,
            cadanganRute = judul.cadanganRute,
            bersihTambahan = judul.bersihTambahan,
            tolakPenyedia = judul.tolakPenyedia,
            cadanganEpisode = judul.cadanganEpisode,
            judulTeks = judul.judul, donghua = "donghua" in judul.baris)
        }.getOrDefault(emptyList())
        if (lengkap.isNotEmpty()) {
            val perUrl = lengkap.associateBy { it.url }
            val gabung = calon.map { lama ->
                val baru = perUrl[lama.url]
                if (baru != null && baru.kualitas.size > lama.kualitas.size)
                    lama.copy(kualitas = baru.kualitas,
                        tinggi = maxOf(lama.tinggi, baru.tinggi))
                else lama
            } + lengkap.filter { c -> calon.none { it.url == c.url } }
            if (gabung != calon) calon = gabung
            kualitasAda = Kualitas.lebur(gabung)
        }
    }

    // Overlay subtitle: ambil VTT terpilih, gambar cue mengikuti posisi.
    LaunchedEffect(pilihanSub, subId, indeks, calon) {
        // Calon sub menempel: overlay mati, cue tidak dimuat sama sekali.
        if (calon.getOrNull(indeks)?.subMenempel == true) {
            cues = emptyList(); return@LaunchedEffect
        }
        val url = when (pilihanSub) {
            "id" -> subId ?: calon.getOrNull(indeks)?.subs
                ?.firstOrNull { it.lang.startsWith("en") }?.url
            "en" -> calon.getOrNull(indeks)?.subs
                ?.firstOrNull { it.lang.startsWith("en") }?.url
            else -> null
        }
        var cacheId = if (pilihanSub == "id") Katalog.isiSubIndonesia(judul.id, episode) else null
        // Isi sub belum ada/gagal ambil: coba lagi beberapa kali,
        // jangan kosong sampai calon berubah (donghua sub kosong).
        var percobaan = 0
        while (pilihanSub == "id" && cacheId == null && percobaan < 3) {
            percobaan++
            Katalog.subIndonesia(judul.id, episode)
            cacheId = Katalog.isiSubIndonesia(judul.id, episode)
            if (cacheId == null) delay(2500)
        }
        cues = when {
            cacheId != null -> Subtitel.parse(cacheId)
            url == null -> emptyList()
            else -> withContext(Dispatchers.IO) {
            runCatching {
                Katalog.http.newCall(Request.Builder().url(url).build()).execute().use { r ->
                    if (r.isSuccessful) Subtitel.parse(r.body?.string() ?: "") else emptyList()
                }
            }.getOrDefault(emptyList())
            }
        }
    }

    // Home / pindah aplikasi: jeda dan simpan posisi.
    DisposableEffect(player, siklus) {
        val pengamat = LifecycleEventObserver { _, kejadian ->
            if (kejadian == Lifecycle.Event.ON_STOP) {
                player.pause()
                // Kecepatan terukur jadi tebakan awal sesi berikut.
                if (posisi > 0) Sumber.simpanBandwidth(ctx)
                if (posisi > 0) Simpanan.simpanProgres(ctx,
                    Progres(judul.id, episode, posisi, durasi, judul.judul, judul.poster))
            }
        }
        siklus?.addObserver(pengamat)
        onDispose { siklus?.removeObserver(pengamat) }
    }

    DisposableEffect(player) {
        val pendengar = object : Player.Listener {
            override fun onIsPlayingChanged(p: Boolean) { main = p }
            override fun onPlayWhenReadyChanged(p: Boolean, alasan: Int) {
                ingin = p && player.playbackState != Player.STATE_ENDED
            }
            override fun onRenderedFirstFrame() {
                DebugWaktu.framePertama() // DEBUG-WAKTU
                bingkai = true; gagal = false; memuat = false
                // Frame pertama = host terbukti sehat di jaringan HP
                // ini; catat lokal sekali per calon (QoE Media3).
                calon.getOrNull(indeks)?.let { c ->
                    if (hostSuksesTercatat != c.url) {
                        hostSuksesTercatat = c.url
                        runCatching { java.net.URI(c.url).host }.getOrNull()
                            ?.let { Simpanan.catatHost(ctx, it, sukses = true) }
                    }
                }
            }
            override fun onTracksChanged(tracks: androidx.media3.common.Tracks) {
                // Gabung varian master calon + trek pemutar: salah satu
                // kosong tidak membuat pilihan kualitas hilang.
                kualitasAda = (Kualitas.lebur(calon) + Kualitas.tersedia(player))
                    .distinct().sortedDescending()
                kualitasJalan = Kualitas.terpilih(player)
                DebugWaktu.kualitasJalan(kualitasJalan) // DEBUG-WAKTU
                // Kunci ember terpilih (bawaan 720p tetap) begitu
                // trek terbaca, persis seperti penonton memilih
                // manual. Jalur kini tidak punya ember terpilih:
                // pindah sekali ke calon bersih+selaras yang punya
                // ember itu; tidak ada di calon mana pun = ember
                // nyata terdekat di jalur ini, label jujur, dan
                // sesudah itu tidak naik/turun sendiri.
                val ada = Kualitas.tersedia(player)
                if (ada.isNotEmpty()) {
                    if (kualitasPilih !in ada && !sudahPindahKualitas) {
                        sudahPindahKualitas = true
                        val tujuan = Kualitas.calonUntuk(calon, kualitasPilih, indeks)
                        if (tujuan != null && tujuan != indeks) {
                            gantiCalon(tujuan, blacklist = false)
                            return
                        }
                    }
                    // Pasang kunci hanya bila belum terkunci atau
                    // trek terpilih menyimpang dari ember sasaran
                    // (ABR sempat memilih varian lain): memasang
                    // parameter yang sama berulang memicu loop
                    // onTracksChanged.
                    val sasaran = Kualitas.terdekat(kualitasPilih, ada)
                    if (!sudahKunciAwal || kualitasJalan != sasaran) {
                        sudahKunciAwal = true
                        Kualitas.pilih(player, pemilih, kualitasPilih)
                    }
                }
            }
            override fun onPlayerError(error: PlaybackException) {
                android.util.Log.e("AnimekitPutar",
                    "gagal calon=$indeks kode=${error.errorCodeName} " +
                    "penyedia=${calon.getOrNull(indeks)?.penyedia}")
                // Gagal langsung ganti calon berikutnya, tidak mengulang tautan mati.
                // Error jaringan HP sendiri (offline/timeout) bukan salah host:
                // jangan masuk daftar hitam.
                galatJaringanLokal = error.errorCode ==
                    PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED ||
                    error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT
                gantiCalon(indeks + 1)
                galatJaringanLokal = false
            }
            override fun onPlaybackStateChanged(state: Int) {
                // Tamat = bukan lagi "ingin main": ikon Play, layar boleh mati.
                if (state == Player.STATE_ENDED) ingin = false
                else if (state == Player.STATE_READY || state == Player.STATE_BUFFERING)
                    ingin = player.playWhenReady
                // DEBUG-WAKTU
                if (state == Player.STATE_BUFFERING) DebugWaktu.buffering()
                if (state == Player.STATE_READY) DebugWaktu.siap()
                if (state == Player.STATE_ENDED && Simpanan.pengaturan(ctx, "otomatis"))
                    judul.episodeSesudah(episode)?.let(onEpisode)
            }
        }
        player.addListener(pendengar)
        onDispose {
            if (posisi > 0) Simpanan.simpanProgres(ctx,
                Progres(judul.id, episode, posisi, durasi, judul.judul, judul.poster))
            if (posisi > 0) Sumber.simpanBandwidth(ctx)
            player.removeListener(pendengar); player.release()
        }
    }

    // Frame pertama tampil: pra-ambil episode berikut di latar,
    // jadi tombol Berikutnya tidak menunggu pencarian calon lagi.
    LaunchedEffect(bingkai, episode) {
        val berikut = judul.episodeSesudah(episode)
        if (bingkai && berikut != null) {
            tungguBufferSehat(25_000)
            Sumber.praAmbil(judul.id, berikut, judul.cadanganId, judul.cadanganRute,
                bersihTambahan = judul.bersihTambahan,
                tolakPenyedia = judul.tolakPenyedia,
                cadanganEpisode = judul.cadanganEpisode,
                judulTeks = judul.judul, donghua = "donghua" in judul.baris,
                ctx = ctx)
        }
    }

    LaunchedEffect(Unit) {
        while (true) { posisiSub = player.currentPosition.coerceAtLeast(0); delay(100) }
    }
    LaunchedEffect(Unit) {
        var posisiTerakhir = -1L
        var tikSimpan = 0L
        var bufferingSejak = 0L
        while (true) {
            delay(500)
            posisi = player.currentPosition.coerceAtLeast(0)
            // Siap tapi frame tidak render 3 dtk (panel HP siap
            // 936ms frame '-'): sentak sekali setara ganti
            // manual, kunci ulang ember terpilih yang sama +
            // seek posisi kini (snap keyframe), renderer mulai
            // dari segmen utuh. Kualitas tidak diganti.
            if (!bingkai && !sudahSentakAwal &&
                calon.isNotEmpty() && totalTanpaBingkai >= 3000 &&
                player.playbackState == Player.STATE_READY) {
                sudahSentakAwal = true
                Kualitas.pilih(player, pemilih, kualitasPilih)
                player.seekTo(posisi)
            }
            kualitasJalan = Kualitas.terpilih(player)
            // DEBUG-WAKTU: panel ikut loop 500ms; onTracksChanged
            // bisa terbit sebelum trek terpilih sehingga label
            // kualitas macet '-' padahal video jalan (DN ep2).
            DebugWaktu.kualitasJalan(kualitasJalan)
            val dariTrek = Kualitas.tersedia(player)
            if (dariTrek.isNotEmpty()) kualitasAda =
                (Kualitas.lebur(calon) + dariTrek)
                    .distinct().sortedDescending()
            // Durasi katalog tetap tampil sampai pemutar tahu durasi asli.
            if (player.duration > 0) durasi = player.duration
            tikSimpan += 500
            if (posisi > 3000 && tikSimpan >= 5000) { tikSimpan = 0
                Simpanan.simpanProgres(ctx,
                    Progres(judul.id, episode, posisi, durasi, judul.judul, judul.poster)) }
            // 15 detik tanpa frame DAN buffer tidak maju: ganti host.
            // Batas 6 detik lama membuang calon sehat di 4G lambat
            // sebelum frame pertama sempat tiba, lalu semua calon
            // habis bergiliran dan layar gagal total (2026-12-17).
            // Tanpa frame 10 dtk = ganti calon berapa pun
            // bufferedPosition: buffer sempat maju sedikit
            // tanpa frame pernah tampil membuat watchdog lama
            // tidak pernah jalan dan layar 0:00 sampai tenggat
            // total 45 dtk (Solo S2 ep1, pengguna 2026-12-18).
            if (!bingkai && calon.isNotEmpty() && !gagal && !memuat) {
                // Buffer masih maju = segmen 4G lambat sedang tiba,
                // jangan dibunuh watchdog (semua calon habis
                // bergiliran, layar gagal total 2026-12-18).
                if (player.bufferedPosition > posisi + 2000) macetSejak = 0
                else macetSejak += 500
                if (macetSejak >= 15000) { macetSejak = 0
                    // Tanpa frame 10 dtk = host terbukti tidak
                    // mengirim byte: blacklist supaya cari ulang
                    // tidak mengembalikan host yang sama (donghua
                    // Hitori gagal 0:00, 2026-12-17).
                    gantiCalon(indeks + 1, blacklist = true, lompatKeluarga = true) }
            } else macetSejak = 0
            // Macet di tengah (buffering 10 dtk, posisi tidak maju):
            // ganti jalur otomatis, penonton tidak menunggu host mati.
            if (bingkai && !gagal && !memuat && player.playWhenReady &&
                player.playbackState == Player.STATE_BUFFERING &&
                posisi == posisiTerakhir) {
                bufferingSejak += 500
                // Tersendat TIDAK menurunkan kualitas (720p tetap):
                // buffer/coba lagi di ember yang sama, lalu ganti
                // calon bersih+selaras lain pada ember yang sama.
                if (bufferingSejak >= 10_000) {
                    bufferingSejak = 0; gantiCalon(indeks + 1, blacklist = false, lompatKeluarga = true)
                }
            } else bufferingSejak = 0
            // Tenggat total 45 detik tanpa frame pertama: tampilkan
            // gagal + Coba lagi, jangan stuck Memuat ber menit-menit
            // (Black Clover ep1 2026-12-17). Pencarian latar yang
            // akhirnya berhasil tetap memulihkan layar lewat frame.
            if (!bingkai && !gagal && calon.isNotEmpty()) {
                totalTanpaBingkai += 500
                if (totalTanpaBingkai >= 45000) {
                    totalTanpaBingkai = 0; gagal = true; memuat = false
                }
            } else if (bingkai) totalTanpaBingkai = 0
            posisiTerakhir = posisi
        }
    }

    // Panel pengaturan di lapisan layar penuh, BUKAN di dalam kotak
    // video potret (tinggi +-233dp): di dalam kotak, bagian Kualitas
    // jatuh di bawah lipatan terpotong sehingga penonton melihat
    // tidak ada pilihan kualitas (laporan pengguna 2026-12-16).
    Box(Modifier.fillMaxSize()) {
    // Cincin ditunda 0,5 detik agar tidak berkedip; tanpa pesan tambahan.
    var tersendat by remember { mutableStateOf(false) }
    DisposableEffect(player) {
        val pendengar = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                tersendat = state == Player.STATE_BUFFERING
            }
        }
        player.addListener(pendengar)
        onDispose { player.removeListener(pendengar) }
    }
    val sibuk = !gagal && (memuat || tersendat || (!bingkai && calon.isNotEmpty()))
    var cincin by remember { mutableStateOf(false) }
    LaunchedEffect(sibuk) {
        cincin = false
        if (sibuk) { delay(500); cincin = true }
    }

    var tampil by remember { mutableStateOf(true) }
    var ketukan by remember { mutableIntStateOf(0) }
    LaunchedEffect(tampil, ingin, ketukan, panel) {
        if (tampil && ingin && !panel) { delay(3500); tampil = false }
    }
    Column(Modifier.fillMaxSize().background(if (layarPenuh) Color.Black else Krem)
        .then(if (layarPenuh) Modifier else Modifier.statusBarsPadding())) {
        Box(Modifier.fillMaxWidth()
            .then(if (layarPenuh) Modifier.weight(1f) else Modifier.aspectRatio(16f / 9f))
            .background(Color.Black)) {
            // Gambar langsung tampil: banner/poster dari cache selagi video
            // disiapkan, hilang begitu frame pertama ter-render.
            if (!bingkai) AsyncImage(judul.banner.ifBlank { judul.poster }, judul.judul,
                Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            if (!bingkai) Box(Modifier.fillMaxSize().background(Color(0x66000000)))
            AndroidView(factory = { c ->
                PlayerView(c).apply {
                    this.player = player; useController = false
                    setShutterBackgroundColor(android.graphics.Color.TRANSPARENT)
                    subtitleView?.visibility = View.GONE
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                }
            }, Modifier.fillMaxSize(),
                // Layar tetap menyala hanya selama video diputar.
                update = { it.keepScreenOn = ingin && !gagal })
            // Lapisan ketuk: tampil/sembunyi kontrol (tanpa riak).
            Box(Modifier.fillMaxSize().clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null) { tampil = !tampil; ketukan++ })
            // DEBUG-WAKTU: panel deteksi, ketuk untuk sembunyi.
            PanelDebugWaktu(Modifier.align(Alignment.TopStart)
                .padding(start = if (layarPenuh) 20.dp else 12.dp,
                    top = 54.dp))
            if (cincin && sibuk)
                CircularProgressIndicator(Modifier.align(Alignment.Center).size(36.dp),
                    color = Putih, strokeWidth = 2.dp)
            // Padding samping lebar: teks galat tidak menimpa ikon atas
            // (laporan pengguna 2026-12-16, teks tertutup ikon pengaturan).
            if (gagal) Box(Modifier.fillMaxSize().background(Color.Black)) {
                Row(Modifier.align(Alignment.TopStart)
                    .padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Close, "Tutup", tint = Putih,
                        modifier = Modifier.size(28.dp).clickable { onKembali() })
                    Spacer(Modifier.width(12.dp))
                    Text("${judul.judul}  ·  Episode $episode", color = Putih,
                        fontWeight = FontWeight.Bold, fontSize = 16.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Column(Modifier.align(Alignment.Center).padding(horizontal = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(64.dp).clip(CircleShape)
                        .border(3.dp, Putih, CircleShape), Alignment.Center) {
                        Text("!", color = Putih, fontWeight = FontWeight.ExtraBold,
                            fontSize = 34.sp)
                    }
                    Spacer(Modifier.height(20.dp))
                    Text("Ups! Video belum bisa diputar.", color = Putih,
                        fontWeight = FontWeight.ExtraBold, fontSize = 22.sp,
                        textAlign = TextAlign.Center)
                    Spacer(Modifier.height(8.dp))
                    Text("Periksa internetmu atau coba lagi sebentar lagi.",
                        color = Color(0xFFCCCCCC), fontSize = 15.sp,
                        textAlign = TextAlign.Center)
                    Spacer(Modifier.height(22.dp))
                    Box(Modifier.clip(RoundedCornerShape(8.dp)).background(Kuning)
                        .clickable { cobaLagi() }
                        .padding(horizontal = 34.dp, vertical = 13.dp)) {
                        Text("Coba Lagi", color = Hitam,
                            fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
            val kontrolTampil = (tampil || !ingin || gagal || !bingkai) && !terkunci
            // Overlay hanya di stream bersih; stream bersub menempel tidak
            // ditimpa overlay (sub ganda, laporan Your Name 1:12).
            if (calon.getOrNull(indeks)?.let { it.bersih && !it.subMenempel } == true)
                // Cue Indonesia digeser mengikuti timeline calon terpilih;
                // cue Inggris milik calon itu sendiri tidak digeser.
                Subtitel.cuePada(cues, posisiSub -
                    if (pilihanSub == "id")
                        (calon.getOrNull(indeks)?.geserSubMs ?: 0L) else 0L)
                    ?.let { cue ->
                    SubOverlay(cue.teks, layarPenuh, Modifier.align(Alignment.BottomCenter),
                        kontrol = kontrolTampil)
                }
            pembuka?.takeIf { posisi in it.first until it.last }?.let { r ->
                if (!sudahLewati && Simpanan.pengaturan(ctx, "lewati", false)) LaunchedEffect(r) {
                    sudahLewati = true; player.seekTo(r.last)
                }
                Text("Lewati Pembuka", Modifier.align(Alignment.BottomEnd)
                    .padding(end = if (layarPenuh) 20.dp else 12.dp,
                        bottom = if (layarPenuh) 112.dp else 80.dp)
                    .background(Color(0x66000000))
                    .border(1.dp, Putih)
                    .clickable { player.seekTo(r.last) }
                    .padding(horizontal = if (layarPenuh) 16.dp else 10.dp,
                        vertical = if (layarPenuh) 9.dp else 6.dp),
                    color = Putih, fontSize = if (layarPenuh) 14.sp else 12.sp)
            }
            // Kontrol modern: muncul saat ketuk, hilang sendiri 3,5 dtk
            // saat video main; selalu tampil saat jeda/memuat/gagal.
            if (terkunci && tampil) Box(Modifier.align(Alignment.BottomStart)
                .padding(18.dp).size(52.dp).clip(CircleShape)
                .background(Color(0x99000000)).clickable { terkunci = false },
                Alignment.Center) {
                Icon(Icons.Filled.LockOpen, "Buka kunci", tint = Putih,
                    modifier = Modifier.size(26.dp))
            }
            val aKontrol by animateFloatAsState(if (kontrolTampil) 1f else 0f,
                tween(220), label = "kontrol")
            if (aKontrol > 0.01f) Box(Modifier.fillMaxSize().alpha(aKontrol)) {
                Box(Modifier.align(Alignment.TopCenter).fillMaxWidth().height(96.dp)
                    .background(Brush.verticalGradient(
                        listOf(Color(0xB3000000), Color.Transparent))))
                // Susunan sama di potret dan lanskap; hanya ukurannya yang berbeda.
                val pad = if (layarPenuh) 20.dp else 12.dp
                val ukTeks = if (layarPenuh) 13.sp else 11.sp
                val ukMenu = if (layarPenuh) 13f else 10f
                val ikMenu = if (layarPenuh) 20 else 18
                // Atas: tutup + judul di kiri; menu ⋮ di kanan.
                Row(Modifier.fillMaxWidth().padding(horizontal = pad - 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    IkonDatar(Icons.Filled.Close, 40, 22) { onKembali() }
                    Text("${judul.judul}  ·  Episode $episode", color = Putih,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (layarPenuh) 17.sp else 14.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp))
                    IkonDatar(Icons.Filled.MoreVert, 40, 22) { panel = true; ketukan++ }
                }
                // Tengah: mundur 10, jeda/putar besar tanpa lingkaran, maju 10.
                if (!gagal && bingkai && (!sibuk || !ingin)) Row(
                    Modifier.align(Alignment.Center)
                        .offset(y = if (layarPenuh) (-14).dp else (-10).dp),
                    horizontalArrangement = Arrangement.spacedBy(if (layarPenuh) 72.dp else 22.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    IkonDatar(Icons.Filled.Replay10,
                        if (layarPenuh) 54 else 42, if (layarPenuh) 38 else 30) {
                        player.seekTo((player.currentPosition - 10000).coerceAtLeast(0)); ketukan++ }
                    Box(Modifier.size(if (layarPenuh) 72.dp else 52.dp).clip(CircleShape)
                        .clickable {
                            if (player.playbackState == Player.STATE_ENDED) {
                                player.seekTo(0); player.play()
                            } else if (ingin) player.pause() else player.play()
                            ketukan++ },
                        Alignment.Center) {
                        Icon(if (ingin) Icons.Filled.Pause else Icons.Filled.PlayArrow, null,
                            tint = Putih, modifier = Modifier.size(if (layarPenuh) 64.dp else 42.dp))
                    }
                    IkonDatar(Icons.Filled.Forward10,
                        if (layarPenuh) 54 else 42, if (layarPenuh) 38 else 30) {
                        val d = player.duration
                        val t = player.currentPosition + 10000
                        player.seekTo(if (d > 0) minOf(t, d) else t); ketukan++ }
                }
                // Bawah: waktu - seek bar - durasi - layar penuh, lalu baris menu.
                Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .background(Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xCC000000))))
                    .padding(horizontal = pad - 9.dp, vertical = if (layarPenuh) 4.dp else 0.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(waktu(posisi), Modifier.padding(start = 9.dp),
                            color = Putih, fontSize = ukTeks)
                        val pecahPosisi = if (durasi > 0) (posisi.toFloat() / durasi).coerceIn(0f, 1f) else 0f
                        // Selama digeser, thumb mengikuti jari; seek sekali saat dilepas.
                        var geser by remember { mutableStateOf<Float?>(null) }
                        val pecah = geser ?: pecahPosisi
                        Slider(value = pecah,
                            onValueChange = { geser = it; ketukan++ },
                            onValueChangeFinished = {
                                geser?.let {
                                    val d = if (player.duration > 0) player.duration else 0L
                                    if (d > 0) player.seekTo((it * d).toLong()) }
                                geser = null
                            },
                            modifier = Modifier.weight(1f).height(28.dp).padding(horizontal = 8.dp),
                            thumb = { Box(Modifier.size(if (layarPenuh) 16.dp else 12.dp)
                                .clip(CircleShape).background(AksenPutar)) },
                            track = {
                                Box(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape)
                                    .background(Color(0xFF6E6E73))) {
                                    Box(Modifier.fillMaxWidth(pecah).fillMaxHeight()
                                        .background(AksenPutar))
                                }
                            })
                        Text(if (durasi > 0) waktu(durasi) else "--:--", color = Putih,
                            fontSize = ukTeks)
                        IkonDatar(if (layarPenuh) Icons.Filled.FullscreenExit
                            else Icons.Filled.Fullscreen, 40, 22) {
                            layarPenuh = !layarPenuh; ketukan++ }
                    }
                    Row(Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically) {
                        MenuBawahPutar(Icons.Filled.Subtitles,
                            "Audio & Subtitle", ikMenu, ukMenu) {
                            panelBawah = "audio"; ketukan++ }
                        MenuBawahPutar(Icons.Filled.VideoLibrary, "Episode", ikMenu, ukMenu) {
                            panelBawah = "episode"; ketukan++ }
                        judul.episodeSesudah(episode)?.let { berikut ->
                            MenuBawahPutar(Icons.Filled.SkipNext,
                                if (layarPenuh) "Episode Berikutnya" else "Berikutnya",
                                ikMenu, ukMenu) { onEpisode(berikut) }
                        }
                        MenuBawahPutar(Icons.Filled.Lock, "Kunci", ikMenu, ukMenu) {
                            terkunci = true; tampil = false }
                    }
                }
            }
            // Panel menu tampil DI DALAM player (potret dan lanskap sama).
    // Menu ⋮ meluncur halus dari kanan ke kiri, keluar balik ke kanan.
    androidx.compose.animation.AnimatedVisibility(visible = panel,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(180)),
        modifier = Modifier.fillMaxSize()) { PanelPengaturan(
        kualitasAda = kualitasAda, kualitasJalan = kualitasJalan,
        kualitasPilih = kualitasPilih,
        onKualitas = { h ->
            // Pilihan manual penonton: ember dikunci tetap; ada di jalur kini =
            // kunci trek, tidak ada = pindah calon yang punya ember itu.
            kualitasPilih = h; panel = false
            sudahPindahKualitas = false; sudahKunciAwal = false
            val tujuan = Kualitas.calonUntuk(calon, h, indeks)
            if (tujuan == null || tujuan == indeks)
                Kualitas.pilih(player, pemilih, h)
            else gantiCalon(tujuan, blacklist = false)
        },
        kecepatan = kecepatan,
        onKecepatan = { k -> kecepatan = k; player.setPlaybackSpeed(k) },
        otomatis = otomatisBerikut,
        onOtomatis = { v -> otomatisBerikut = v
            Simpanan.ubahPengaturan(ctx, "otomatis", v) },
        lewati = lewatiOtomatis,
        onLewati = { v -> lewatiOtomatis = v
            Simpanan.ubahPengaturan(ctx, "lewati", v) },
        layarPenuh = layarPenuh,
        onTutup = { panel = false },
        modifier = Modifier.fillMaxSize()) }
    if (panelBawah == "audio") PanelAudioSub(
        calon = calon, indeks = indeks,
        subMenempel = calon.getOrNull(indeks)?.subMenempel == true,
        pilihanSub = pilihanSub, subAdaId = subId != null,
        layarPenuh = layarPenuh,
        onTerapkan = { dub, sub ->
            panelBawah = ""
            val dubAktif = calon.getOrNull(indeks)?.dub == true
            val i = calon.indexOfFirst { it.dub == dub }
            if (dub != dubAktif && i >= 0) {
                pilihanSub = sub; gantiCalon(i, blacklist = false)
            } else if (sub != pilihanSub) {
                pilihanSub = sub
                calon.getOrNull(indeks)?.let { siapkan(it, posisi) }
            }
        },
        onBatal = { panelBawah = "" },
        modifier = Modifier.fillMaxSize())
    if (panelBawah == "episode") PanelEpisode(judul, episode, layarPenuh,
        onEpisode = { ep -> panelBawah = ""; onEpisode(ep) },
        onTutup = { panelBawah = "" },
        modifier = Modifier.fillMaxSize())
        }
        if (!layarPenuh) Column(Modifier.weight(1f).verticalScroll(gulir)
            .padding(horizontal = 16.dp, vertical = 16.dp)) {
            Text(judul.judul, color = Putih, fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp, lineHeight = 30.sp, maxLines = 2,
                overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Text("Episode $episode", color = TintaLembut, fontSize = 15.sp)
            Spacer(Modifier.height(12.dp))
            val meta = remember(judul) {
                buildList {
                    if (judul.skor > 0) add("★ %.1f".format(judul.skor))
                    if (judul.tahun > 0) add(judul.tahun.toString())
                    if (judul.format.isNotBlank()) add(labelFormat(judul.format))
                    if (judul.status.isNotBlank()) add(labelStatus(judul.status))
                }
            }
            val genre = remember(judul) { judul.genre.take(3).map { labelGenre(it) } }
            if (meta.isNotEmpty() || genre.isNotEmpty())
                Row(Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    meta.forEachIndexed { i, t -> ChipInfo(t, sorot = i == 0 && judul.skor > 0) }
                    genre.forEach { ChipInfo(it, sorot = false) }
                }
            Spacer(Modifier.height(16.dp))
            // Aksi cepat: episode berikutnya (layar penuh cukup lewat ikon di bar video).
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                judul.episodeSesudah(episode)?.let { berikut ->
                    Row(Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                        .background(Putih).clickable { onEpisode(berikut) }
                        .padding(vertical = 13.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.SkipNext, null, tint = Hitam,
                            modifier = Modifier.size(20.dp))
                        Text(" Episode Berikutnya", color = Hitam,
                            fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
            val sinopsis = remember(judul.sinopsis) { bersihSinopsisPutar(judul.sinopsis) }
            if (sinopsis.isNotBlank()) {
                var buka by remember { mutableStateOf(false) }
                val panjang = sinopsis.length > 90
                Spacer(Modifier.height(18.dp))
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .animateContentSize()
                    .clickable(enabled = panjang) { buka = !buka }) {
                    Text("Sinopsis", color = Putih, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(sinopsis, fontSize = 14.sp, lineHeight = 22.sp, color = Color(0xFFC9C9CE),
                        maxLines = if (buka || !panjang) Int.MAX_VALUE else 3,
                        overflow = TextOverflow.Ellipsis)
                    if (panjang) Text(if (buka) "Sembunyikan" else "Selengkapnya",
                        color = Kuning, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                        modifier = Modifier.padding(top = 8.dp))
                }
            }
            Box(Modifier.padding(vertical = 16.dp).fillMaxWidth().height(1.dp)
                .background(Color(0x1FFFFFFF)))
            BagianKomentar(komentar)
            Spacer(Modifier.height(24.dp))
        }
        // Kolom tulis menempel di bawah layar, naik bersama keyboard.
        if (!layarPenuh) KolomKomentar(drafKomentar, onKirim = { teks ->
            komentar.kirim(teks)
            // Tunggu tata letak baru, lalu gulir ke komentar terbaru.
            scope.launch { delay(100); gulir.animateScrollTo(gulir.maxValue) }
        }, modifier = Modifier.imePadding().navigationBarsPadding())
    }
    }
}

/**
 * Overlay subtitle: putih ber-outline hitam tipis, bawah tengah, maks 2 baris.
 * Posisi mengikuti kontrol: saat bar bawah tampil, sub duduk tepat di atas
 * seek bar; saat kontrol hilang, sub turun ke dekat tepi bawah video (seperti
 * pemutar lain) supaya tidak menutupi wajah/adegan. Turun-naik dianimasikan.
 */
@Composable
fun SubOverlay(teks: String, layarPenuh: Boolean, modifier: Modifier = Modifier,
               kontrol: Boolean = true) {
    val bawah by animateDpAsState(when {
        layarPenuh && kontrol -> 108.dp
        layarPenuh -> 24.dp
        kontrol -> 76.dp
        else -> 12.dp
    }, tween(220), label = "posisiSub")
    val ukuran = if (layarPenuh) 19.sp else 15.sp
    val tinggiBaris = if (layarPenuh) 25.sp else 20.sp
    Box(modifier.fillMaxWidth()
        .padding(horizontal = 28.dp)
        .padding(bottom = bawah),
        contentAlignment = Alignment.Center) {
        // Lapisan outline: teks yang sama digambar stroke hitam tipis.
        Text(teks, maxLines = 2, overflow = TextOverflow.Ellipsis,
            style = TextStyle(color = Color.Black, fontSize = ukuran,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                lineHeight = tinggiBaris,
                drawStyle = Stroke(width = 3f, join = StrokeJoin.Round)))
        // Lapisan isi: putih dengan bayangan halus supaya terbaca di gambar terang.
        Text(teks, maxLines = 2, overflow = TextOverflow.Ellipsis,
            style = TextStyle(color = Putih, fontSize = ukuran,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                lineHeight = tinggiBaris,
                shadow = Shadow(Color(0xCC000000), Offset(0f, 2f), blurRadius = 4f)))
    }
}

private fun waktu(ms: Long): String {
    val d = (ms / 1000).coerceAtLeast(0)
    return "%02d:%02d".format(d / 60, d % 60)
}

@Composable
private fun IkonDatar(ikon: androidx.compose.ui.graphics.vector.ImageVector,
                      kotak: Int = 44, glif: Int = 26, onKlik: () -> Unit) {
    Box(Modifier.size(kotak.dp).clip(CircleShape).clickable { onKlik() }, Alignment.Center) {
        Icon(ikon, null, tint = Putih, modifier = Modifier.size(glif.dp))
    }
}

@Composable
private fun Lingkaran(ikon: androidx.compose.ui.graphics.vector.ImageVector,
                      ukuran: Int = 42, onKlik: () -> Unit) {
    Box(Modifier.size(ukuran.dp).clip(CircleShape).background(Color(0x59000000))
        .clickable { onKlik() }, Alignment.Center) {
        Icon(ikon, null, tint = Putih, modifier = Modifier.size((ukuran * 0.55).dp))
    }
}

private val LatarPanel = Color(0xFF1C1C1F)
private val GarisPanel = Color(0x1FFFFFFF)
private val LatarIkon = Color(0x14FFFFFF)
private val LocalKompak = compositionLocalOf { false }

/**
 * Wadah semua panel pemutar. Selalu panel samping kanan DI DALAM area player:
 *  - lanskap: setinggi layar, lebar 420dp
 *  - potret : mengisi tinggi kotak video, ukuran isi dibuat kompak
 * Latar redup hanya menutupi player; ketuk untuk menutup.
 */
@Composable
private fun WadahPanel(layarPenuh: Boolean, onTutup: () -> Unit,
                       modifier: Modifier = Modifier, lebarKompak: Float = 0.64f,
                       lebar: Dp = 420.dp, isi: @Composable ColumnScope.() -> Unit) {
    val kompak = !layarPenuh
    val status = remember { MutableTransitionState(false).apply { targetState = true } }
    Box(modifier.clipToBounds().background(Color(0x99000000)).clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null) { onTutup() }) {
        val sudut = if (kompak) 16.dp else 24.dp
        val bentuk = if (kompak && lebarKompak >= 1f) RoundedCornerShape(0.dp)
            else RoundedCornerShape(topStart = sudut, bottomStart = sudut)
        AnimatedVisibility(visibleState = status, modifier = Modifier.align(Alignment.CenterEnd),
            enter = slideInHorizontally(tween(280)) { it } + fadeIn(tween(200))) {
            CompositionLocalProvider(LocalKompak provides kompak) {
                Column((if (kompak) Modifier.fillMaxHeight().fillMaxWidth(lebarKompak)
                        else Modifier.fillMaxHeight().width(lebar))
                    .clip(bentuk).background(LatarPanel)
                    .border(1.dp, GarisPanel, bentuk)
                    .clickable(interactionSource = remember { MutableInteractionSource() },
                        indication = null) { }) {
                    isi()
                }
            }
        }
    }
}

/** Kepala panel: judul di kiri (panah kembali bila di sub-halaman), tombol tutup di kanan. */
@Composable
private fun KepalaPanel(judul: String, onKembali: (() -> Unit)?, onTutup: () -> Unit) {
    val k = LocalKompak.current
    Row(Modifier.fillMaxWidth().padding(
            start = if (onKembali != null) 6.dp else if (k) 14.dp else 22.dp,
            end = if (k) 6.dp else 12.dp,
            top = if (k) 2.dp else 8.dp, bottom = if (k) 0.dp else 6.dp),
        verticalAlignment = Alignment.CenterVertically) {
        if (onKembali != null)
            IkonDatar(Icons.AutoMirrored.Filled.ArrowBack, if (k) 32 else 40, 20) { onKembali() }
        Text(judul, Modifier.weight(1f).padding(start = if (onKembali != null) 2.dp else 0.dp),
            color = Putih, fontWeight = FontWeight.Bold, fontSize = if (k) 15.sp else 19.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        IkonDatar(Icons.Filled.Close, if (k) 32 else 40, 20) { onTutup() }
    }
}

@Composable
private fun KotakIkon(ikon: androidx.compose.ui.graphics.vector.ImageVector) {
    val k = LocalKompak.current
    Box(Modifier.size(if (k) 28.dp else 40.dp).clip(RoundedCornerShape(if (k) 8.dp else 12.dp))
        .background(LatarIkon), Alignment.Center) {
        Icon(ikon, null, tint = Putih, modifier = Modifier.size(if (k) 17.dp else 22.dp))
    }
}

/** Menu pengaturan (⋮): daftar bergaya kartu, tiap baris ikon + nilai + panah / sakelar. */
@Composable
private fun PanelPengaturan(kualitasAda: List<Int>, kualitasJalan: Int,
                            kualitasPilih: Int, onKualitas: (Int) -> Unit,
                            kecepatan: Float, onKecepatan: (Float) -> Unit,
                            otomatis: Boolean, onOtomatis: (Boolean) -> Unit,
                            lewati: Boolean, onLewati: (Boolean) -> Unit,
                            layarPenuh: Boolean,
                            onTutup: () -> Unit, modifier: Modifier = Modifier) {
    var halaman by remember { mutableStateOf("") }
    WadahPanel(layarPenuh, onTutup, modifier) {
        KepalaPanel(
            when (halaman) {
                "kualitas" -> "Kualitas"
                "kecepatan" -> "Kecepatan putar"
                else -> "Pengaturan"
            },
            if (halaman.isEmpty()) null else ({ halaman = "" }), onTutup)
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())
            .padding(horizontal = if (layarPenuh) 12.dp else 8.dp)
            .padding(top = 2.dp, bottom = if (layarPenuh) 16.dp else 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)) {
            when (halaman) {
                "kualitas" -> (kualitasAda + kualitasPilih)
                    .filter { it in Kualitas.EMBER }.distinct().sortedDescending()
                    .forEach { h -> BarisPanel("${h}p", kualitasPilih == h,
                        when (h) { 1080 -> "Full HD"; 720 -> "HD"; else -> null }) {
                        onKualitas(h) } }
                "kecepatan" -> listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f).forEach { k ->
                    BarisPanel(if (k == 1f) "Normal" else "${k}x", kecepatan == k) {
                        onKecepatan(k); halaman = "" } }
                else -> {
                    BarisMenu(Icons.Filled.HighQuality, "Kualitas",
                        "${if (kualitasJalan > 0) kualitasJalan else kualitasPilih}p") {
                        halaman = "kualitas" }
                    BarisMenu(Icons.Filled.Speed, if (layarPenuh) "Kecepatan putar" else "Kecepatan",
                        if (kecepatan == 1f) "Normal" else "${kecepatan}x") {
                        halaman = "kecepatan" }
                    Box(Modifier.padding(vertical = if (layarPenuh) 4.dp else 2.dp, horizontal = 8.dp).fillMaxWidth()
                        .height(1.dp).background(GarisPanel))
                    BarisSakelar(Icons.Filled.FastForward,
                        if (layarPenuh) "Lewati Intro/Outro Otomatis" else "Lewati Intro/Outro",
                        lewati, onLewati)
                    BarisSakelar(Icons.Filled.PlayCircle, "Putar Otomatis",
                        otomatis, onOtomatis)
                }
            }
        }
    }
}

@Composable
private fun BarisMenu(ikon: androidx.compose.ui.graphics.vector.ImageVector,
                      teks: String, nilai: String, onKlik: () -> Unit) {
    val k = LocalKompak.current
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { onKlik() }
        .padding(horizontal = 8.dp, vertical = if (k) 3.dp else 10.dp),
        verticalAlignment = Alignment.CenterVertically) {
        KotakIkon(ikon)
        Text(teks, Modifier.weight(1f).padding(start = if (k) 10.dp else 14.dp), color = Putih,
            fontSize = if (k) 13.sp else 16.sp, maxLines = 2)
        Text(nilai, color = AbuPutar, fontSize = if (k) 12.sp else 15.sp)
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = AbuPutar,
            modifier = Modifier.size(if (k) 18.dp else 22.dp))
    }
}

@Composable
private fun BarisSakelar(ikon: androidx.compose.ui.graphics.vector.ImageVector,
                         teks: String, aktif: Boolean, onUbah: (Boolean) -> Unit) {
    val k = LocalKompak.current
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
        .clickable { onUbah(!aktif) }
        .padding(horizontal = 8.dp, vertical = if (k) 3.dp else 10.dp),
        verticalAlignment = Alignment.CenterVertically) {
        KotakIkon(ikon)
        Text(teks, Modifier.weight(1f).padding(horizontal = if (k) 10.dp else 14.dp),
            color = Putih, fontSize = if (k) 13.sp else 16.sp, maxLines = 2)
        Switch(checked = aktif, onCheckedChange = null,
            modifier = Modifier.scale(if (k) 0.8f else 1f),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Hitam, checkedTrackColor = Kuning,
                checkedBorderColor = Kuning,
                uncheckedThumbColor = AbuPutar, uncheckedTrackColor = Color(0xFF2B2B2E),
                uncheckedBorderColor = Color(0xFF3A3A3F)))
    }
}

@Composable
private fun MenuBawahPutar(ikon: androidx.compose.ui.graphics.vector.ImageVector,
                           teks: String, ikonDp: Int = 24, teksSp: Float = 15f,
                           onKlik: () -> Unit) {
    Row(Modifier.clip(RoundedCornerShape(8.dp)).clickable { onKlik() }
        .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(ikon, null, tint = Putih, modifier = Modifier.size(ikonDp.dp))
        Text(" $teks", color = Putih, fontSize = teksSp.sp, maxLines = 1)
    }
}

/** Dialog Audio & Subtitle: potret dua kolom (muat di kotak video), lanskap ditumpuk. */
@Composable
private fun PanelAudioSub(calon: List<Calon>, indeks: Int, subMenempel: Boolean,
                          pilihanSub: String, subAdaId: Boolean, layarPenuh: Boolean,
                          onTerapkan: (Boolean, String) -> Unit, onBatal: () -> Unit,
                          modifier: Modifier = Modifier) {
    var dub by remember { mutableStateOf(calon.getOrNull(indeks)?.dub == true) }
    var sub by remember { mutableStateOf(if (subMenempel) "id" else pilihanSub) }
    val k = !layarPenuh
    val bagianAudio: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(if (k) 5.dp else 8.dp)) {
            LabelBagian("Audio")
            OpsiDialog("Jepang", !dub) { dub = false }
            if (calon.any { it.dub }) OpsiDialog("Inggris", dub) { dub = true }
        }
    }
    val bagianSub: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(if (k) 5.dp else 8.dp)) {
            LabelBagian("Subtitle")
            if (subMenempel) OpsiDialog("Indonesia", true) { }
            else {
                OpsiDialog("Mati", sub == "off") { sub = "off" }
                OpsiDialog("Indonesia", sub == "id") { sub = "id" }
                if (!subAdaId) Text("Indonesia belum tersedia untuk episode ini",
                    color = AbuPutar, fontSize = if (k) 10.sp else 12.sp,
                    modifier = Modifier.padding(start = 4.dp, top = 2.dp))
            }
        }
    }
    WadahPanel(layarPenuh, onBatal, modifier, lebarKompak = 1f) {
        KepalaPanel("Audio & Subtitle", null, onBatal)
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())
            .padding(horizontal = if (k) 14.dp else 20.dp).padding(top = 2.dp, bottom = 6.dp)) {
            if (k) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(Modifier.weight(1f)) { bagianAudio() }
                Box(Modifier.weight(1f)) { bagianSub() }
            } else Column(Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(18.dp)) {
                bagianAudio(); bagianSub()
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = if (k) 14.dp else 20.dp)
                .padding(top = 4.dp, bottom = if (k) 8.dp else 18.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                .border(1.dp, Color(0x40FFFFFF), RoundedCornerShape(12.dp))
                .clickable { onBatal() }.padding(vertical = if (k) 7.dp else 13.dp),
                Alignment.Center) {
                Text("Batal", color = Putih, fontWeight = FontWeight.Bold,
                    fontSize = if (k) 13.sp else 16.sp)
            }
            Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(Putih)
                .clickable { onTerapkan(dub, sub) }.padding(vertical = if (k) 7.dp else 13.dp),
                Alignment.Center) {
                Text("Terapkan", color = Hitam, fontWeight = FontWeight.Bold,
                    fontSize = if (k) 13.sp else 16.sp)
            }
        }
    }
}

@Composable
private fun LabelBagian(teks: String) {
    val k = LocalKompak.current
    Text(teks.uppercase(), color = AbuPutar, fontSize = if (k) 10.sp else 12.sp,
        fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 4.dp, bottom = 2.dp))
}

@Composable
private fun OpsiDialog(teks: String, aktif: Boolean, onKlik: () -> Unit) {
    val k = LocalKompak.current
    val bentuk = RoundedCornerShape(if (k) 10.dp else 14.dp)
    Row(Modifier.fillMaxWidth().clip(bentuk)
        .background(if (aktif) Color(0x26FFFFFF) else Color(0x0DFFFFFF))
        .border(1.dp, if (aktif) Color(0x66FFFFFF) else Color.Transparent, bentuk)
        .clickable { onKlik() }
        .padding(horizontal = if (k) 12.dp else 16.dp, vertical = if (k) 8.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(teks, Modifier.weight(1f), color = if (aktif) Putih else Color(0xFFD0CFD6),
            fontSize = if (k) 13.sp else 16.sp,
            fontWeight = if (aktif) FontWeight.Bold else FontWeight.Normal)
        if (aktif) Icon(Icons.Filled.Check, null, tint = Kuning,
            modifier = Modifier.size(if (k) 18.dp else 22.dp))
    }
}

/** Daftar episode: baris bergambar kecil, episode berjalan diberi bingkai kuning. */
@Composable
private fun PanelEpisode(judul: Judul, episode: Int, layarPenuh: Boolean,
                         onEpisode: (Int) -> Unit, onTutup: () -> Unit,
                         modifier: Modifier = Modifier) {
    val daftar = judul.episodeTampil
    val k = !layarPenuh
    val gulir = rememberLazyListState(
        initialFirstVisibleItemIndex = (daftar.indexOf(episode) - 1).coerceAtLeast(0))
    WadahPanel(layarPenuh, onTutup, modifier, lebarKompak = 0.72f) {
        KepalaPanel(judul.judul, null, onTutup)
        LazyColumn(Modifier.weight(1f, fill = false), state = gulir,
            contentPadding = PaddingValues(start = 8.dp, end = 8.dp,
                bottom = if (k) 8.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)) {
            itemsRow(daftar) { ep ->
                val sedang = ep == episode
                val bentukGambar = RoundedCornerShape(8.dp)
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(if (sedang) Color(0x1FFFFFFF) else Color.Transparent)
                    .clickable { if (!sedang) onEpisode(ep) else onTutup() }
                    .padding(if (k) 5.dp else 8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(if (k) 84.dp else 128.dp).aspectRatio(16f / 9f)
                        .clip(bentukGambar).background(Color(0xFF2B2B2E))
                        .border(if (sedang) 2.dp else 0.dp,
                            if (sedang) Kuning else Color.Transparent, bentukGambar)) {
                        AsyncImage(judul.banner.ifBlank { judul.poster }, judul.judul,
                            Modifier.matchParentSize(), contentScale = ContentScale.Crop)
                        if (sedang) Box(Modifier.matchParentSize()
                            .background(Color(0x66000000)), Alignment.Center) {
                            Icon(Icons.Filled.PlayArrow, null, tint = Putih,
                                modifier = Modifier.size(if (k) 22.dp else 30.dp))
                        }
                    }
                    Column(Modifier.weight(1f).padding(start = if (k) 9.dp else 12.dp)) {
                        Text(labelEpisode(judul.judul, ep), color = Putih,
                            fontWeight = FontWeight.SemiBold, fontSize = if (k) 13.sp else 15.sp,
                            maxLines = 2, overflow = TextOverflow.Ellipsis)
                        if (judul.durasiDetik > 0) Text("${judul.durasiDetik / 60} mnt",
                            color = AbuPutar, fontSize = if (k) 11.sp else 13.sp)
                        if (sedang) Text("Sedang diputar", color = Kuning,
                            fontSize = if (k) 10.sp else 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChipInfo(teks: String, sorot: Boolean) {
    ChipApp(if (sorot) teks.removePrefix("★ ") else teks, ukuran = 14, sudut = 12,
        padH = 14, padV = 8, bintang = sorot)
}

@Composable
private fun JudulPanel(teks: String) {
    Text(teks.uppercase(), color = Color(0xFF8E8C98), fontSize = 11.sp,
        fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp))
}

@Composable
private fun BarisPanel(teks: String, aktif: Boolean, ket: String? = null,
                       onKlik: () -> Unit) {
    val k = LocalKompak.current
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
        .background(if (aktif) Color(0x1FFFFFFF) else Color.Transparent)
        .clickable { onKlik() }
        .padding(horizontal = 14.dp, vertical = if (k) 9.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(teks, Modifier.weight(1f), color = if (aktif) Putih else Color(0xFFD0CFD6),
            fontSize = if (k) 14.sp else 16.sp,
            fontWeight = if (aktif) FontWeight.Bold else FontWeight.Normal)
        if (ket != null) Text(ket, color = AbuPutar, fontSize = if (k) 11.sp else 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(end = if (aktif) 10.dp else 0.dp))
        if (aktif) Icon(Icons.Filled.Check, null, tint = Kuning,
            modifier = Modifier.size(if (k) 18.dp else 20.dp))
    }
}

private fun bersihSinopsisPutar(s: String): String =
    s.replace(Regex("<[^>]*>"), "")
        .replace(Regex("""\s*\[Written by [^\]]*]"""), "")
        .replace(Regex("""\s*\((Source|Sumber):[^)]*\)"""), "")
        .trim()





