package com.anichin.app.pemutar
import androidx.activity.compose.BackHandler
import com.anichin.app.data.AniList
import com.anichin.app.data.DebugWaktu // DEBUG-WAKTU
import com.anichin.app.data.PanelDebugWaktu // DEBUG-WAKTU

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
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items as itemsRow
import com.anichin.app.ui.Kuning
import com.anichin.app.ui.Hitam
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
import com.anichin.app.data.Calon
import com.anichin.app.data.Judul
import com.anichin.app.data.Katalog
import com.anichin.app.data.Progres
import com.anichin.app.data.Simpanan
import com.anichin.app.data.Sumber
import com.anichin.app.data.labelGenre
import com.anichin.app.data.labelStatus
import com.anichin.app.ui.Kartu
import com.anichin.app.ui.Krem
import com.anichin.app.ui.Putih
import com.anichin.app.ui.Tinta
import com.anichin.app.ui.TintaLembut
import com.anichin.app.ui.Vermillion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.Request
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale

/**
 * Batas tinggi otomatis (Otomatis saja; pilihan manual penonton
 * tidak disentuh): naik bertahap hanya bila buffer di depan dan
 * estimasi kecepatan sama-sama sehat. Dulu batas 480p diangkat
 * bebas ke 1080p begitu posisi melewati 10 detik tanpa melihat
 * jaringan: di 4G lambat segmen 1080p menguras buffer dan video
 * macet di tengah (Dragon Ball Super: Beerus ep1 macet 0:29
 * "Sambungan lambat", laporan pengguna 2026-12-17). Tersendat
 * dengan buffer tipis: turun ke 480p dulu, jalur yang sama
 * berkesempatan pulih sebelum ganti calon.
 */
internal fun batasOtomatis(bufferDepanMs: Long, estimasiBps: Long,
                           tersendat: Boolean): Int = when {
    tersendat && bufferDepanMs < 3_000 -> 480
    bufferDepanMs >= 20_000 && estimasiBps >= 6_000_000 -> 1080
    bufferDepanMs >= 12_000 && estimasiBps >= 3_000_000 -> 720
    else -> 480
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
    val layarPenuh = remember { mutableStateOf(true) }
    DisposableEffect(Unit) {
        ctx.cariActivity()?.requestedOrientation =
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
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
    BackHandler(layarPenuh && !panel && panelBawah.isEmpty()) { onKembali() }
    var bingkai by remember { mutableStateOf(false) }
    var cues by remember { mutableStateOf<List<CueSub>>(emptyList()) }
    var batasKini by remember { mutableIntStateOf(480) }
    var macetSejak by remember { mutableLongStateOf(0L) }
    var tanpaBingkai by remember { mutableLongStateOf(0L) }
    // Total tanpa frame per episode: TIDAK di-reset saat ganti calon/cari ulang,
    // supaya tenggat benar-benar berlaku walau calon bergilir tiap 10 dtk.
    var totalTanpaBingkai by remember { mutableLongStateOf(0L) }
    var hostMati by remember { mutableStateOf<Set<String>>(emptySet()) }
    var sudahCariUlang by remember { mutableIntStateOf(0) }
    var hostSuksesTercatat by remember { mutableStateOf<String?>(null) }
    // Panel kualitas LEBUR semua sumber: ember 1080/720/480
    // nyata dari semua calon + Otomatis (0). Pilih ember di luar
    // jalur kini = pindah calon sumber yang punya ember itu.
    var kualitasAda by remember { mutableStateOf<List<Int>>(emptyList()) }
    var kualitasJalan by remember { mutableIntStateOf(0) }
    // Bawaan selalu 720p (tanpa Otomatis).
    var kualitasPilih by remember { mutableIntStateOf(Kualitas.BAWAAN) }
    // Pindah calon otomatis demi ember bawaan cukup sekali per episode
    // (cegah bolak-balik bila trek nyata tidak sesuai data probe).
    var sudahPindahKualitas by remember { mutableStateOf(false) }
    // Frame pertama ringan: mulai maks 480p walau bawaan panel
    // 720p, naik ke bawaan hanya sesudah buffer+estimasi sehat
    // (aturan macet Beerus). Pilihan manual penonton langsung
    // diterapkan dan tidak ditimpa aturan awal ini.
    var kualitasManual by remember { mutableStateOf(false) }
    var sudahTerapBawaan by remember { mutableStateOf(false) }
    // Kunci trek awal setara manual: panel HP Death Note ep1
    // siap 936ms kualitas 480p tapi frame '-' layar hitam,
    // pilih kualitas manual langsung tampil. Batas ukuran
    // saja (tanpa override) tidak memaksa renderer mulai;
    // override eksplisit 480p sejak trek terbaca yang bekerja.
    var sudahKunciAwal by remember { mutableStateOf(false) }
    var sudahSentakAwal by remember { mutableStateOf(false) }
    val pemilih = remember {
        // ABR konservatif: naik kualitas butuh buffer sehat 12 dtk,
        // hanya memakai 70% estimasi kecepatan (sisa untuk naik-turun 4G).
        DefaultTrackSelector(ctx,
            AdaptiveTrackSelection.Factory(12_000, 25_000, 25_000, 0.7f)).apply {
            parameters = buildUponParameters()
                .setPreferredTextLanguage("id")
                .setMaxVideoSize(854, 480)
                .setExceedVideoConstraintsIfNecessary(false)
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
                .setBufferDurationsMs(30_000, 60_000, 120, 600)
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
        subId?.let {
            subs += MediaItem.SubtitleConfiguration.Builder(Uri.parse(it))
                .setMimeType(MimeTypes.TEXT_VTT).setLanguage("id").setLabel("Indonesia")
                .setRoleFlags(C.ROLE_FLAG_SUBTITLE)
                .setSelectionFlags(if (pilihanSub == "id") C.SELECTION_FLAG_DEFAULT else 0).build()
        }
        if (pilihanSub == "off") subs.clear()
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
        // Label kualitas dari master sejak prepare (panel HP
        // 10:59 kualitas '-' padahal siap 810ms): awal maks
        // 480p, manual pilihan penonton, selain itu ember
        // nyata terendah calon ini. Trek terpilih memperbarui.
        kualitasJalan = when {
            kualitasManual && kualitasPilih > 0 -> kualitasPilih
            480 in kualitasAda -> 480
            else -> kualitasAda.minOrNull() ?: 480
        }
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
            // Awal 480 ketat: exceed=true dulu membuat ABR
            // langsung 720 (panel HP kualitas 720 ep1).
            // Dilonggarkan di onTracksChanged hanya bila jalur
            // ini memang tidak punya varian <=480.
            .setExceedVideoConstraintsIfNecessary(
                kualitasManual && kualitasPilih > 0)
            // Awal selalu maks 480p (segmen pertama kecil, frame
            // cepat di 4G); manual 1080/720 dibuka onKualitas,
            // bawaan 720p dibuka loop progres sesudah buffer sehat.
            .setMaxVideoSize(
                if (kualitasManual && kualitasPilih > 0) 1920 else 854,
                if (kualitasManual && kualitasPilih > 0) 1080 else 480)
            .build()
        batasKini = if (kualitasManual && kualitasPilih > 0) 1080 else 480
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
    fun gantiCalon(berikutnya: Int, blacklist: Boolean = true,
                   lompatKeluarga: Boolean = blacklist) {
        if (blacklist) calon.getOrNull(indeks)?.let { c ->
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
                !calon[it].dub && Kualitas.punya(calon[it], kualitasPilih) }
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
        sudahPindahKualitas = false; kualitasManual = false
        sudahTerapBawaan = false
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
                                android.util.Log.i("AnichinPutar",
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
            override fun onPlayWhenReadyChanged(p: Boolean, alasan: Int) { ingin = p }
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
                // Jalur tanpa varian <=480: longgarkan batas awal
                // supaya varian terendah nyata tetap bisa tampil.
                if (!bingkai && !kualitasManual && kualitasJalan == 0 &&
                    Kualitas.tersedia(player).isNotEmpty() &&
                    Kualitas.tersedia(player).none { it <= 480 }) {
                    pemilih.parameters = pemilih.buildUponParameters()
                        .setExceedVideoConstraintsIfNecessary(true)
                        .setMaxVideoSize(1280, 720).build()
                }
                // Awal bukan manual: kunci override 480p eksplisit
                // begitu trek terbaca, persis seperti penonton
                // memilih manual (yang terbukti membuat frame
                // tampil di HP). Sekali per siapkan, cegah loop
                // onTracksChanged. Naik 720p tetap loop progres.
                if (!bingkai && !kualitasManual && !sudahKunciAwal &&
                    Kualitas.tersedia(player).isNotEmpty()) {
                    sudahKunciAwal = true
                    Kualitas.pilih(player, pemilih, 480)
                }
                if (kualitasManual && kualitasPilih > 0) {
                    // Jalur kini tidak punya ember pilihan (bawaan 720p):
                    // pindah sekali ke calon yang punya, kalau tidak ada
                    // pakai ember terdekat di jalur ini.
                    val ada = Kualitas.tersedia(player)
                    if (ada.isNotEmpty() && kualitasPilih !in ada && !sudahPindahKualitas) {
                        sudahPindahKualitas = true
                        val tujuan = Kualitas.calonUntuk(calon, kualitasPilih, indeks)
                        if (tujuan != null && tujuan != indeks) {
                            gantiCalon(tujuan, blacklist = false)
                            return
                        }
                    }
                    Kualitas.pilih(player, pemilih, kualitasPilih)
                }
            }
            override fun onPlayerError(error: PlaybackException) {
                android.util.Log.e("AnichinPutar",
                    "gagal calon=$indeks kode=${error.errorCodeName} " +
                    "penyedia=${calon.getOrNull(indeks)?.penyedia}")
                // Gagal langsung ganti calon berikutnya, tidak mengulang tautan mati.
                gantiCalon(indeks + 1)
            }
            override fun onPlaybackStateChanged(state: Int) {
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
        var posisiTerakhir = -1L
        var bufferingSejak = 0L
        while (true) {
            delay(500)
            posisi = player.currentPosition.coerceAtLeast(0)
            // Siap tapi frame tidak render 3 dtk (panel HP siap
            // 936ms frame '-'): sentak sekali setara ganti
            // manual, kunci ulang 480p + seek posisi kini
            // (snap keyframe), renderer mulai dari segmen utuh.
            if (!bingkai && !sudahSentakAwal && !kualitasManual &&
                calon.isNotEmpty() && totalTanpaBingkai >= 3000 &&
                player.playbackState == Player.STATE_READY) {
                sudahSentakAwal = true
                Kualitas.pilih(player, pemilih, 480)
                player.seekTo(posisi)
            }
            // Batas otomatis bertahap mengikuti buffer+estimasi
            // (lihat batasOtomatis): tidak ada lagi angkat bebas ke
            // 1080p di detik 10 yang menguras buffer 4G lambat.
            if (bingkai && kualitasPilih == 0) {
                val target = batasOtomatis(
                    player.bufferedPosition - posisi,
                    Sumber.meterBandwidth(ctx).bitrateEstimate,
                    player.playbackState == Player.STATE_BUFFERING)
                if (target != batasKini) {
                    batasKini = target
                    val (lebar, tinggi) = when (target) {
                        1080 -> 1920 to 1080
                        720 -> 1280 to 720
                        else -> 854 to 480
                    }
                    pemilih.parameters = pemilih.buildUponParameters()
                        .setMaxVideoSize(lebar, tinggi).build()
                }
            }
            // Naik ke bawaan 720p hanya buffer+estimasi sehat
            // (batasOtomatis >= 720: buffer >=12 dtk dan estimasi
            // >=3 Mbps); di 4G lemah tetap 480p, tidak macet.
            if (bingkai && !kualitasManual && !sudahTerapBawaan &&
                kualitasPilih > 0 &&
                batasOtomatis(player.bufferedPosition - posisi,
                    Sumber.meterBandwidth(ctx).bitrateEstimate,
                    player.playbackState == Player.STATE_BUFFERING) >=
                    kualitasPilih) {
                sudahTerapBawaan = true
                Kualitas.pilih(player, pemilih, kualitasPilih)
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
            if (posisi > 3000) Simpanan.simpanProgres(ctx,
                Progres(judul.id, episode, posisi, durasi, judul.judul, judul.poster))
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
                // Turun kualitas dulu sebelum ganti jalur: cap 480p
                // pada 3 dtk buffering (Otomatis saja), supaya segmen
                // kecil sempat tiba di 4G lemah.
                if (bufferingSejak == 3000L && kualitasPilih == 0 && batasKini > 480) {
                    batasKini = 480
                    pemilih.parameters = pemilih.buildUponParameters()
                        .setMaxVideoSize(854, 480).build()
                }
                if (bufferingSejak >= 6000) {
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
                .padding(start = 8.dp, top = 48.dp))
            if (cincin && sibuk)
                CircularProgressIndicator(Modifier.align(Alignment.Center).size(36.dp),
                    color = Putih, strokeWidth = 2.dp)
            // Padding samping lebar: teks galat tidak menimpa ikon atas
            // (laporan pengguna 2026-12-16, teks tertutup ikon pengaturan).
            if (gagal) Box(Modifier.fillMaxSize().background(Color.Black)) {
                Row(Modifier.align(Alignment.TopStart).statusBarsPadding()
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
                    Text("Ups! Tidak ada sambungan.", color = Putih,
                        fontWeight = FontWeight.ExtraBold, fontSize = 22.sp,
                        textAlign = TextAlign.Center)
                    Spacer(Modifier.height(8.dp))
                    Text("Periksa internetmu dan coba lagi.",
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
                Subtitel.cuePada(cues, posisi -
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
                    .padding(end = 18.dp, bottom = 96.dp).clip(RoundedCornerShape(8.dp))
                    .background(Putih).clickable { player.seekTo(r.last) }
                    .padding(18.dp, 11.dp), color = Hitam, fontWeight = FontWeight.Bold)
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
                // Scrim atas dan bawah: ikon terbaca di adegan terang tanpa tombol berlatar.
                Box(Modifier.align(Alignment.TopCenter).fillMaxWidth().height(96.dp)
                    .background(Brush.verticalGradient(
                        listOf(Color(0x99000000), Color.Transparent))))
                Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    IkonDatar(Icons.AutoMirrored.Filled.ArrowBack) { onKembali() }
                    Text("${judul.judul}  ·  Episode $episode", color = Putih,
                        fontWeight = FontWeight.Bold, fontSize = 16.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp))
                    val putaran by animateFloatAsState(if (panel) 90f else 0f, tween(250),
                        label = "roda")
                    Box(Modifier.rotate(putaran)) {
                        IkonDatar(Icons.Outlined.Settings) { panel = !panel; ketukan++ }
                    }
                }
                if (!gagal && bingkai && !sibuk) Row(Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(32.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    IkonDatar(Icons.Filled.Replay10, 52, 34) {
                        player.seekTo((posisi - 10000).coerceAtLeast(0)); ketukan++ }
                    Box(Modifier.size(64.dp).clip(CircleShape).background(Color(0x66000000))
                        .clickable { if (ingin) player.pause() else player.play(); ketukan++ },
                        Alignment.Center) {
                        Icon(if (ingin) Icons.Filled.Pause else Icons.Filled.PlayArrow, null,
                            tint = Putih, modifier = Modifier.size(38.dp))
                    }
                    IkonDatar(Icons.Filled.Forward10, 52, 34) {
                        player.seekTo(posisi + 10000); ketukan++ }
                }
                // Bar bawah: waktu berjalan, seek tipis, durasi.
                Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .background(Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xAA000000))))
                    .padding(start = 16.dp, end = 6.dp, top = 18.dp, bottom = 52.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(waktu(posisi), color = Putih, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    val pecahPosisi = if (durasi > 0) (posisi.toFloat() / durasi).coerceIn(0f, 1f) else 0f
                    // Selama digeser, thumb mengikuti jari (bukan posisi pemutar yang
                    // masih lama); seek dilakukan sekali saat jari dilepas.
                    var geser by remember { mutableStateOf<Float?>(null) }
                    val pecah = geser ?: pecahPosisi
                    Slider(value = pecah,
                        onValueChange = { geser = it; ketukan++ },
                        onValueChangeFinished = {
                            geser?.let { if (durasi > 0) player.seekTo((it * durasi).toLong()) }
                            geser = null
                        },
                        modifier = Modifier.weight(1f).height(32.dp).padding(horizontal = 8.dp),
                        thumb = { Box(Modifier.size(12.dp).clip(CircleShape).background(Kuning)) },
                        track = {
                            Box(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape)
                                .background(Color(0x59FFFFFF))) {
                                Box(Modifier.fillMaxWidth(pecah).fillMaxHeight().background(Kuning))
                            }
                        })
                    Text(if (durasi > 0) waktu(durasi) else "--:--", color = Color(0xCCFFFFFF), fontSize = 12.sp,
                        modifier = Modifier.padding(end = 4.dp))
                    if (layarPenuh) judul.episodeSesudah(episode)?.let { berikut ->
                        Spacer(Modifier.size(12.dp))
                        Row(Modifier.clickable { onEpisode(berikut) },
                            verticalAlignment = Alignment.CenterVertically) {
                            Text("Berikutnya", color = Putih, fontSize = 12.sp)
                            Icon(Icons.Filled.SkipNext, null, tint = Putih, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    MenuBawahPutar("Audio & Subtitle") {
                        panelBawah = "audio"; ketukan++ }
                    MenuBawahPutar("Episode") { panelBawah = "episode"; ketukan++ }
                    judul.episodeSesudah(episode)?.let { berikut ->
                        MenuBawahPutar("Episode Berikutnya") { onEpisode(berikut) }
                    } ?: Spacer(Modifier.width(10.dp))
                    Row(Modifier.clickable { terkunci = true; tampil = false },
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Lock, null, tint = Putih,
                            modifier = Modifier.size(19.dp))
                        Text(" Kunci", color = Putih, fontSize = 14.sp)
                    }
                }
            }
        }
        if (!layarPenuh) Column(Modifier.weight(1f).verticalScroll(gulir)
            .padding(horizontal = 16.dp, vertical = 12.dp)) {
            // Judul di kiri, tombol Berikutnya di kanan, tepat di bawah pemutar.
            // Tanpa teks "Episode x dari y".
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(judul.judul, Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                judul.episodeSesudah(episode)?.let { berikut ->
                    Spacer(Modifier.size(12.dp))
                    Row(Modifier.clip(RoundedCornerShape(999.dp)).background(Vermillion)
                        .clickable { onEpisode(berikut) }
                        .padding(start = 12.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text("Berikutnya", color = Putih, fontSize = 13.sp,
                            fontWeight = FontWeight.Bold)
                        Icon(Icons.Filled.SkipNext, null, tint = Putih,
                            modifier = Modifier.padding(start = 2.dp).size(18.dp))
                    }
                }
            }

            // Info judul: chip ringkas satu baris (bisa digeser).
            val info = remember(judul) {
                buildList {
                    if (judul.skor > 0) add("★ %.1f".format(judul.skor))
                    if (judul.tahun > 0) add(judul.tahun.toString())
                    if (judul.format.isNotBlank()) add(judul.format.replace("_", " "))
                    if (judul.status.isNotBlank()) add(labelStatus(judul.status))
                    addAll(judul.genre.take(3).map { labelGenre(it) })
                }
            }
            if (info.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(info.joinToString("  ·  "), fontSize = 12.sp, color = TintaLembut,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            val sinopsis = remember(judul.sinopsis) { bersihSinopsisPutar(judul.sinopsis) }
            if (sinopsis.isNotBlank()) {
                var buka by remember { mutableStateOf(false) }
                val panjang = sinopsis.length > 90
                Column(Modifier.fillMaxWidth().animateContentSize()
                    .clickable(enabled = panjang) { buka = !buka }.padding(top = 10.dp)) {
                    Text(sinopsis, fontSize = 13.sp, lineHeight = 19.sp, color = TintaLembut,
                        maxLines = if (buka || !panjang) Int.MAX_VALUE else 2,
                        overflow = TextOverflow.Ellipsis)
                    if (panjang) Text(if (buka) "Sembunyikan" else "Selengkapnya",
                        color = Vermillion, fontWeight = FontWeight.SemiBold, fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp))
                }
            }
            // Grid episode dipertahankan di bawah sinopsis: penonton
            // tetap bisa pindah episode dari pemutar.
            Spacer(Modifier.height(22.dp))
            Text("Episode", style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            val eps = judul.episodeTampil
            LazyVerticalGrid(GridCells.Fixed(5),
                Modifier.height(((eps.size + 4) / 5 * 62).dp.coerceAtMost(360.dp)),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(eps) { ep ->
                    Box(Modifier.height(52.dp).clip(RoundedCornerShape(14.dp))
                        .background(if (ep == episode) Vermillion else Kartu)
                        .clickable { if (ep != episode) onEpisode(ep) }, Alignment.Center) {
                        Text(ep.toString(), fontWeight = FontWeight.Bold,
                            color = if (ep == episode) Putih else Tinta)
                    }
                }
            }
            Box(Modifier.padding(vertical = 14.dp).fillMaxWidth().height(1.dp)
                .background(TintaLembut.copy(alpha = 0.2f)))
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
    if (panel) PanelPengaturan(
        calon = calon, indeks = indeks, subAdaId = subId != null,
        subMenempel = calon.getOrNull(indeks)?.subMenempel == true,
        pilihanSub = pilihanSub,
        onSub = { p ->
            pilihanSub = p; panel = false
            calon.getOrNull(indeks)?.let { siapkan(it, posisi) }
        },
        kualitasAda = kualitasAda, kualitasJalan = kualitasJalan,
        kualitasPilih = kualitasPilih,
        onKualitas = { h ->
            kualitasPilih = h; kualitasManual = true; panel = false
            if (h == 0) {
                Kualitas.pilih(player, pemilih, 0)
                // pilih() membuka batas 1080p: pasang lagi batas awal,
                // loop progres menaikkannya sesuai buffer.
                batasKini = 480
                pemilih.parameters = pemilih.buildUponParameters()
                    .setMaxVideoSize(854, 480).build()
            } else {
                // Ember ada di jalur kini: kunci trek saja. Tidak
                // ada: pindah ke calon sumber yang punya ember itu
                // (bersih+selaras dulu), posisi dikoreksi geser
                // timeline di gantiCalon, sub tetap pas. Jalur lama
                // tidak di-blacklist: bukan jalur mati.
                val tujuan = Kualitas.calonUntuk(calon, h, indeks)
                if (tujuan == null || tujuan == indeks)
                    Kualitas.pilih(player, pemilih, h)
                else gantiCalon(tujuan, blacklist = false)
            }
        },
        onCalon = { i -> panel = false; gantiCalon(i, blacklist = false) },
        kecepatan = kecepatan,
        onKecepatan = { k -> kecepatan = k; player.setPlaybackSpeed(k) },
        otomatis = otomatisBerikut,
        onOtomatis = { v -> otomatisBerikut = v
            Simpanan.ubahPengaturan(ctx, "otomatis", v) },
        modifier = Modifier.align(Alignment.TopEnd)
            .statusBarsPadding().padding(top = 64.dp, end = 12.dp))
    if (panelBawah == "audio") PanelAudioSub(
        calon = calon, indeks = indeks, subAdaId = subId != null,
        subMenempel = calon.getOrNull(indeks)?.subMenempel == true,
        pilihanSub = pilihanSub,
        onSub = { p -> pilihanSub = p; panelBawah = ""
            calon.getOrNull(indeks)?.let { siapkan(it, posisi) } },
        onCalon = { i -> panelBawah = ""; gantiCalon(i, blacklist = false) },
        modifier = Modifier.align(Alignment.BottomEnd)
            .padding(end = 18.dp, bottom = 64.dp))
    if (panelBawah == "episode") PanelEpisode(judul, episode,
        onEpisode = { ep -> panelBawah = ""; onEpisode(ep) },
        modifier = Modifier.align(Alignment.BottomCenter)
            .padding(horizontal = 18.dp, vertical = 64.dp))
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
        layarPenuh && kontrol -> 50.dp
        layarPenuh -> 20.dp
        kontrol -> 38.dp
        else -> 10.dp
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
    return "%d:%02d".format(d / 60, d % 60)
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

@Composable
private fun PanelPengaturan(calon: List<Calon>, indeks: Int, subAdaId: Boolean,
                            subMenempel: Boolean = false,
                            pilihanSub: String, onSub: (String) -> Unit,
                            kualitasAda: List<Int>, kualitasJalan: Int,
                            kualitasPilih: Int, onKualitas: (Int) -> Unit,
                            onCalon: (Int) -> Unit,
                            kecepatan: Float = 1f, onKecepatan: (Float) -> Unit = {},
                            otomatis: Boolean = false,
                            onOtomatis: (Boolean) -> Unit = {},
                            modifier: Modifier = Modifier) {
    Column(modifier.widthIn(min = 220.dp, max = 260.dp).heightIn(max = 520.dp)
        .clip(RoundedCornerShape(28.dp)).background(Color(0xEB0F0F12))
        .border(1.dp, Color(0x24FFFFFF), RoundedCornerShape(28.dp))
        .verticalScroll(rememberScrollState()).padding(12.dp)) {
        // Kualitas pertama dan selalu tampil: hanya kualitas nyata
        // sumber (tanpa Otomatis), maks 1080p, bawaan 720p. Baris
        // pilihan kini selalu ada (720p sejak awal, sebelum daftar
        // nyata selesai dimuat).
        JudulPanel("Kualitas")
        (kualitasAda + kualitasPilih).filter { it in Kualitas.EMBER }
            .distinct().sortedDescending().forEach { h ->
                BarisPanel("${h}p", kualitasPilih == h,
                    when (h) { 1080 -> "Full HD"; 720 -> "HD"; else -> null }) { onKualitas(h) }
            }
        Spacer(Modifier.height(12.dp))
        JudulPanel("Subtitle")
        if (subMenempel) {
            // Sub Indonesia sudah di dalam video jalur ini.
            BarisPanel("Indonesia", true) { }
        } else {
            BarisPanel("Indonesia", pilihanSub == "id" && subAdaId) { onSub("id") }
            if (!subAdaId) Text("Indonesia belum tersedia untuk episode ini",
                color = Color(0xFFAAAAAA), fontSize = 11.sp)
        }
        // Audio Sub/Dub ada di menu ini (seperti aplikasi streaming lain),
        // hanya tampil bila episode punya keduanya.
        if (calon.any { it.dub } && calon.any { !it.dub }) {
            Spacer(Modifier.height(12.dp))
            JudulPanel("Audio")
            val dubAktif = calon.getOrNull(indeks)?.dub == true
            BarisPanel("Jepang", !dubAktif) {
                val i = calon.indexOfFirst { !it.dub }; if (i >= 0 && dubAktif) onCalon(i) }
            BarisPanel("Inggris", dubAktif) {
                val i = calon.indexOfFirst { it.dub }; if (i >= 0 && !dubAktif) onCalon(i) }
        }
        Spacer(Modifier.height(12.dp))
        JudulPanel("Kecepatan")
        listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f).forEach { k ->
            BarisPanel(if (k == 1f) "Normal" else "${k}x", kecepatan == k) {
                onKecepatan(k) }
        }
        Spacer(Modifier.height(12.dp))
        JudulPanel("Putar Otomatis Berikutnya")
        BarisPanel("Aktif", otomatis) { onOtomatis(true) }
        BarisPanel("Mati", !otomatis) { onOtomatis(false) }
    }
}

@Composable
private fun MenuBawahPutar(teks: String, onKlik: () -> Unit) {
    Text(teks, color = Putih, fontSize = 14.sp, fontWeight = FontWeight.Medium,
        modifier = Modifier.clickable { onKlik() }.padding(vertical = 8.dp))
}

/** Panel Audio & Subtitle dua kolom. */
@Composable
private fun PanelAudioSub(calon: List<Calon>, indeks: Int, subAdaId: Boolean,
                          subMenempel: Boolean, pilihanSub: String,
                          onSub: (String) -> Unit, onCalon: (Int) -> Unit,
                          modifier: Modifier = Modifier) {
    Row(modifier.widthIn(min = 380.dp, max = 520.dp)
        .clip(RoundedCornerShape(16.dp)).background(Color(0xF20F0F12))
        .border(1.dp, Color(0x24FFFFFF), RoundedCornerShape(16.dp))
        .padding(18.dp), horizontalArrangement = Arrangement.spacedBy(28.dp)) {
        Column(Modifier.weight(1f)) {
            JudulPanel("Audio")
            val dubAktif = calon.getOrNull(indeks)?.dub == true
            BarisPanel("Jepang", !dubAktif) {
                val i = calon.indexOfFirst { !it.dub }
                if (i >= 0 && dubAktif) onCalon(i) }
            if (calon.any { it.dub }) BarisPanel("Inggris", dubAktif) {
                val i = calon.indexOfFirst { it.dub }
                if (i >= 0 && !dubAktif) onCalon(i) }
        }
        Column(Modifier.weight(1f)) {
            JudulPanel("Subtitle")
            if (subMenempel) BarisPanel("Indonesia", true) { }
            else {
                BarisPanel("Indonesia", pilihanSub == "id" && subAdaId) { onSub("id") }
                if (!subAdaId) Text("Indonesia belum tersedia untuk episode ini",
                    color = Color(0xFFAAAAAA), fontSize = 11.sp)
                BarisPanel("Mati", pilihanSub == "off") { onSub("off") }
            }
        }
    }
}

/** Panel Episode: thumbnail mendatar geser. */
@Composable
private fun PanelEpisode(judul: Judul, episode: Int, onEpisode: (Int) -> Unit,
                         modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
        .background(Color(0xF20F0F12))
        .border(1.dp, Color(0x24FFFFFF), RoundedCornerShape(16.dp))
        .padding(vertical = 14.dp)) {
        Text("Episode", color = Putih, fontWeight = FontWeight.Bold, fontSize = 16.sp,
            modifier = Modifier.padding(horizontal = 18.dp))
        Spacer(Modifier.height(12.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            itemsRow(judul.episodeTampil) { ep ->
                Column(Modifier.width(168.dp)
                    .clickable { if (ep != episode) onEpisode(ep) }) {
                    Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(8.dp)).background(Color(0xFF232326))
                        .border(if (ep == episode) 2.dp else 0.dp,
                            if (ep == episode) Kuning else Color.Transparent,
                            RoundedCornerShape(8.dp))) {
                        coil.compose.AsyncImage(
                            judul.banner.ifBlank { judul.poster }, judul.judul,
                            Modifier.matchParentSize(),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                        Box(Modifier.align(Alignment.Center).size(38.dp)
                            .clip(CircleShape).background(Color(0x99000000)),
                            Alignment.Center) {
                            Icon(Icons.Filled.PlayArrow, null, tint = Putih,
                                modifier = Modifier.size(22.dp))
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Musim 1 Episode $ep",
                        color = if (ep == episode) Kuning else Putih,
                        fontWeight = FontWeight.Bold, fontSize = 13.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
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
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
        .background(if (aktif) Color(0x29FFD400) else Color.Transparent)
        .border(1.dp, if (aktif) Color(0x66FFD400) else Color.Transparent,
            RoundedCornerShape(16.dp))
        .clickable { onKlik() }.padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(teks, Modifier.weight(1f), color = if (aktif) Putih else Color(0xFFD0CFD6),
            fontSize = 14.sp, fontWeight = if (aktif) FontWeight.Bold else FontWeight.Normal)
        if (ket != null) Text(ket, color = if (aktif) Kuning else Color(0xFF8E8C98),
            fontSize = 11.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(end = if (aktif) 8.dp else 0.dp))
        if (aktif) Icon(Icons.Filled.Check, null, tint = Kuning,
            modifier = Modifier.size(18.dp))
    }
}

private fun bersihSinopsisPutar(s: String): String =
    s.replace(Regex("<[^>]*>"), "")
        .replace(Regex("""\s*\[Written by [^\]]*]"""), "")
        .replace(Regex("""\s*\((Source|Sumber):[^)]*\)"""), "")
        .trim()





