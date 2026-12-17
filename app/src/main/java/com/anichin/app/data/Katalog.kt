package com.anichin.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

/** Katalog dan aturan Anichin di alamat Pages sendiri, terpisah dari Animekit. */
object Katalog {
    const val PAGES = "https://anichin-23w.pages.dev"
    @Volatile var basisSumber = "https://tsukuyomi.tv"
    @Volatile var basisCadangan = "https://anipm.pk"
    // Pintu cepat ketiga (lolos frame+selaras 3/3, 2026-12-16): alamat
    // bisa diganti lewat aturan Pages bila domain pintunya pindah.
    @Volatile var basisMegaplay = "https://megaplay.buzz"
    // Pintu cepat kedua (vidtube, lolos frame 3 titik 6/6 dan
    // median hangat 174 ms vs megaplay 245 ms, 2026-12-17):
    // gudang/encode sama megaplay, host CDN beda.
    @Volatile var basisVidtube = "https://vidtube.site"
    // Sumber keempat (lolos pilot frame donghua+anime, 2026-12-16).
    @Volatile var basisAnikage = "https://anikage.cc"
    @Volatile var basisAnikageProxy = "https://og.bakayaro.live"
    // Sumber mandiri kelima (CDN sendiri, frame 3 titik 6/6 bersih
    // 2026-12-17): domainnya berputar, alamat wajib dari aturan Pages
    // kunci "kickass" supaya bisa diganti tanpa APK baru.
    @Volatile var basisKickass = "https://kaa.lt"
    // Sumber mandiri keenam (shikai server Karl/FlixCloud, CDN
    // fernbucket beda dari semua sumber lama, frame 3 titik 12/12
    // bersih Frieren/Black Clover/One Piece/Link Click 2026-12-17):
    // alamat API dari aturan Pages kunci "shikai".
    @Volatile var basisShikai = "https://api.shikai.biz"
    // Sumber mandiri ketujuh (STRM.CX lewat proxy NekoWatch, host
    // segmen *.top beda dari semua sumber lama, frame 3 titik 12/12
    // bersih Frieren/Black Clover/One Piece/Link Click 2026-12-17): alamat
    // proxy dari aturan Pages kunci "nekowatch".
    @Volatile var basisNekowatch = "https://nekowatch.xyz"
    // Sumber donghua mandiri kedelapan (rajadonghua, gudang MP4
    // sendiri beda dari semua sumber lama, frame 3 titik bersih
    // Link Click/Immortal King S2/S3/S4/King's Avatar ep1
    // 2026-12-17): hanya episode gratisnya, sisanya VIP tidak
    // pernah ditampilkan. Alamat dari aturan Pages kunci
    // "rajadonghua".
    @Volatile var basisRajadonghua = "https://rajadonghua.com"
    val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        // Satu kolam bersama katalog+validasi+pra-ambil+pemutar
        // (pola aplikasi streaming matang/Media3): 10 koneksi idle
        // 5 menit, jabat tangan TLS host segmen dipakai ulang saat
        // ganti calon/episode, bukan dibangun dari nol di 4G.
        .connectionPool(ConnectionPool(10, 5, TimeUnit.MINUTES))
        .dispatcher(okhttp3.Dispatcher().apply {
            // Validasi calon paralel tidak boleh antre di batas bawaan OkHttp.
            maxRequests = 64; maxRequestsPerHost = 16
        })
        .build()

    suspend fun muat(ctx: Context): List<Judul> = withContext(Dispatchers.IO) {
        val berkas = File(ctx.filesDir, "katalog.json")
        // Aturan jarak jauh: alamat sumber bisa diganti tanpa APK baru.
        runCatching {
            val r = http.newCall(Request.Builder().url("$PAGES/aturan.json").build()).execute()
            if (r.isSuccessful) {
                val o = JSONObject(r.body?.string() ?: "")
                o.optString("sumber").takeIf { it.startsWith("https://") }?.let { basisSumber = it }
                o.optString("cadangan").takeIf { it.startsWith("https://") }?.let { basisCadangan = it }
                o.optString("megaplay").takeIf { it.startsWith("https://") }?.let { basisMegaplay = it }
                o.optString("vidtube").takeIf { it.startsWith("https://") }?.let { basisVidtube = it }
                o.optString("anikage").takeIf { it.startsWith("https://") }?.let { basisAnikage = it }
                o.optString("anikageProxy").takeIf { it.startsWith("https://") }?.let { basisAnikageProxy = it }
                o.optString("kickass").takeIf { it.startsWith("https://") }?.let { basisKickass = it.trimEnd('/') }
                o.optString("shikai").takeIf { it.startsWith("https://") }?.let { basisShikai = it.trimEnd('/') }
                o.optString("nekowatch").takeIf { it.startsWith("https://") }?.let { basisNekowatch = it.trimEnd('/') }
                o.optString("rajadonghua").takeIf { it.startsWith("https://") }?.let { basisRajadonghua = it.trimEnd('/') }
            }
        }
        val segar = runCatching {
            val r = http.newCall(Request.Builder().url("$PAGES/katalog.json").build()).execute()
            if (r.isSuccessful) r.body?.string() else null
        }.getOrNull()
        // Cache hanya ditimpa bila respons benar-benar katalog; respons rusak
        // (HTML portal WiFi, JSON terpotong) jatuh ke cache lama.
        fun urai(teks: String?): List<Judul>? = runCatching {
            teks?.let { uraiKatalog(it) }?.takeIf { it.isNotEmpty() }
        }.getOrNull()
        urai(segar)?.let {
            runCatching { berkas.writeText(segar!!) }
            return@withContext it
        }
        urai(runCatching { berkas.readText() }.getOrNull()) ?: emptyList()
    }

    private fun uraiKatalog(teks: String): List<Judul> {
        val arr = JSONObject(teks).optJSONArray("judul") ?: return emptyList()
        val hasil = mutableListOf<Judul>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            hasil += Judul(
                id = o.optInt("id"), judul = o.optString("judul"),
                romaji = o.optString("romaji"), poster = o.optString("poster"),
                banner = o.optString("banner"), skor = o.optDouble("skor"),
                tahun = o.optInt("tahun"), episode = o.optInt("episode"),
                genre = o.optJSONArray("genre")?.let { g -> List(g.length()) { g.optString(it) } } ?: emptyList(),
                status = o.optString("status"), format = o.optString("format"),
                sinopsis = o.optString("sinopsis"),
                baris = o.optJSONArray("baris")?.let { g -> List(g.length()) { g.optString(it) } } ?: emptyList(),
                subEpisode = o.optJSONArray("subEpisode")?.let { g -> List(g.length()) { g.optInt(it) } } ?: emptyList(),
                durasiDetik = o.optInt("durasi"),
                cadanganId = o.optInt("cadanganId"),
                cadanganRute = o.optString("cadanganRute"),
                bersihTambahan = o.optJSONArray("bersihTambahan")?.let { g -> List(g.length()) { g.optString(it) } } ?: emptyList(),
                tolakPenyedia = o.optJSONArray("tolakPenyedia")?.let { g -> List(g.length()) { g.optString(it) } } ?: emptyList(),
                cadanganEpisode = o.optJSONArray("cadanganEpisode")?.let { g -> List(g.length()) { g.optInt(it) } } ?: emptyList(),
            )
        }
        return hasil.filter { it.id > 0 && it.judul.isNotBlank() && it.poster.isNotBlank() && it.subEpisode.isNotEmpty() }
            .distinctBy { it.id }
    }

    // Cache alamat+isi sub Indonesia: pra-ambil di Detail membuat overlay
    // langsung siap saat Putar diketuk, tanpa HEAD/GET tambahan.
    private val cacheSub = mutableMapOf<String, Pair<String, String>>()

    /** Sub Indonesia hasil terjemahan di cache Pages; null bila belum ada. */
    suspend fun subIndonesia(id: Int, episode: Int): String? {
        synchronized(cacheSub) { cacheSub["$id/$episode"]?.let { return it.first } }
        return withContext(Dispatchers.IO) {
            val url = "$PAGES/sub/$id/$episode.vtt"
            runCatching {
                val r = http.newBuilder().callTimeout(6, TimeUnit.SECONDS).build()
                    .newCall(Request.Builder().url(url).build()).execute()
                val isi = if (r.isSuccessful) r.body?.string() ?: "" else ""
                // Isi kosong/gagal TIDAK di-cache: cache kosong membuat
                // overlay sub kosong seumur proses (audit donghua
                // 2026-12-16). Gagal sekali harus bisa dicoba lagi.
                if (isi.contains("-->")) {
                    synchronized(cacheSub) { cacheSub["$id/$episode"] = url to isi }
                    url
                } else null
            }.getOrNull()
        }
    }

    /** Isi VTT Indonesia yang sudah diunduh (dari pra-ambil), bila ada. */
    fun isiSubIndonesia(id: Int, episode: Int): String? =
        synchronized(cacheSub) { cacheSub["$id/$episode"]?.second }
            ?.takeIf { it.contains("-->") }
}


