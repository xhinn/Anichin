package com.anichin.app.data

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import java.security.KeyFactory
import java.security.SecureRandom
import java.security.spec.MGF1ParameterSpec
import java.security.spec.X509EncodedKeySpec
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.OAEPParameterSpec
import javax.crypto.spec.PSource

/**
 * Provider modular: satu sumber bersih, banyak host di belakangnya.
 * Semua calon stream dikumpulkan, divalidasi paralel di jaringan HP,
 * gagal langsung ganti calon berikutnya, tautan mati tidak diulang.
 * Nama sumber dan host tidak pernah tampil ke penonton.
 */
object Sumber {
    private const val UA = "Mozilla/5.0"
    @Volatile private var csrf: String? = null
    @Volatile private var kunci: SecretKey? = null
    @Volatile private var terbungkus: String? = null
    // Cache calon 5 menit: pra-ambil di Detail membuat ketuk Putar langsung jalan.
    private val cacheCalon = mutableMapOf<String, Pair<Long, List<Calon>>>()

    private fun ambilTeks(url: String): String {
        val r = Katalog.http.newCall(Request.Builder().url(url)
            .header("User-Agent", UA).header("Referer", Katalog.basisSumber + "/").build()).execute()
        return r.body?.string() ?: ""
    }

    @Synchronized
    private fun siapkan() {
        if (csrf != null && kunci != null) return
        val basis = Katalog.basisSumber
        csrf = JSONObject(ambilTeks("$basis/api/csrf")).optString("token")
        val pk = JSONObject(ambilTeks("$basis/api/.ek")).optString("pk")
        val pub = KeyFactory.getInstance("RSA")
            .generatePublic(X509EncodedKeySpec(Base64.decode(pk, Base64.DEFAULT)))
        val gen = KeyGenerator.getInstance("AES"); gen.init(256)
        kunci = gen.generateKey()
        val cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding")
        cipher.init(Cipher.WRAP_MODE, pub,
            OAEPParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT))
        terbungkus = Base64.encodeToString(cipher.wrap(kunci), Base64.NO_WRAP)
    }

    private fun tanya(path: String): JSONObject {
        siapkan()
        val basis = Katalog.basisSumber
        val tanya = path.substringAfter('?', "")
        val payload = JSONObject().put("p", path.substringBefore('?')).put("m", "GET")
            .put("b", JSONObject.NULL)
        if (tanya.isNotEmpty()) payload.put("q", tanya)
        val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val enc = Cipher.getInstance("AES/GCM/NoPadding")
        enc.init(Cipher.ENCRYPT_MODE, kunci, GCMParameterSpec(128, iv))
        enc.updateAAD(csrf!!.toByteArray())
        val data = enc.doFinal(payload.toString().toByteArray())
        val nonce = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val amplop = JSONObject()
            .put("k", terbungkus)
            .put("iv", Base64.encodeToString(iv, Base64.NO_WRAP))
            .put("d", Base64.encodeToString(data, Base64.NO_WRAP))
            .put("n", Base64.encodeToString(nonce, Base64.NO_WRAP))
        val r = Katalog.http.newCall(Request.Builder().url("$basis/api/q")
            .header("User-Agent", UA).header("Referer", "$basis/")
            .header("X-CSRF-Token", csrf!!)
            .post(amplop.toString().toRequestBody("application/json".toMediaType())).build()).execute()
        val j = JSONObject(r.body?.string() ?: "{}")
        val encB64 = j.optString("enc")
        if (encB64.isBlank()) return j
        val raw = Base64.decode(encB64, Base64.DEFAULT)
        val dec = Cipher.getInstance("AES/GCM/NoPadding")
        dec.init(Cipher.DECRYPT_MODE, kunci, GCMParameterSpec(128, raw.copyOfRange(0, 12)))
        dec.updateAAD(csrf!!.toByteArray())
        return JSONObject(String(dec.doFinal(raw.copyOfRange(12, raw.size))))
    }

    private fun subsDari(o: JSONObject): List<SubBerkas> {
        val arr = o.optJSONArray("subtitles") ?: return emptyList()
        return List(arr.length()) {
            val s = arr.getJSONObject(it)
            SubBerkas(s.optString("lang"), s.optString("url"))
        }.filter { it.url.isNotBlank() }
    }

    /** Semua calon untuk satu episode, sudah divalidasi dan diurutkan terbaik dulu. */
    suspend fun calon(id: Int, episode: Int): List<Calon> = withContext(Dispatchers.IO) {
        val kunciCache = "$id/$episode"
        synchronized(cacheCalon) {
            cacheCalon[kunciCache]?.takeIf { System.currentTimeMillis() - it.first < 300_000 }
                ?.let { return@withContext it.second }
        }
        val hasil = runCatching {
            tanya("/api/miruro/all-sources?anilistId=$id&episode=$episode")
        }.getOrNull() ?: run {
            // Sesi enkripsi basi: buat baru sekali, lalu coba lagi.
            csrf = null; kunci = null; terbungkus = null
            runCatching { tanya("/api/miruro/all-sources?anilistId=$id&episode=$episode") }
                .getOrNull() ?: return@withContext emptyList()
        }
        val mentah = mutableListOf<Calon>()
        for ((kunciKat, dub) in listOf("sub" to false, "dub" to true)) {
            val kat: JSONArray = hasil.optJSONArray(kunciKat) ?: continue
            for (i in 0 until kat.length()) {
                val penyedia = kat.getJSONObject(i)
                val subs = subsDari(penyedia)
                val streams = penyedia.optJSONArray("streams") ?: continue
                for (j in 0 until streams.length()) {
                    val st = streams.getJSONObject(j)
                    val url = st.optString("url")
                    if (!url.contains(".m3u8")) continue
                    val ref = st.optJSONObject("headers")?.optString("Referer")
                        ?.takeIf { it.isNotBlank() } ?: (Katalog.basisSumber + "/")
                    mentah += Calon(url, ref, if (dub) "Dub" else "Sub", subs = subs, dub = dub)
                }
            }
        }
        val unik = mentah.distinctBy { it.url }
        // Validasi paralel: master HLS harus menjawab di jaringan HP ini.
        val tervalidasi = coroutineScope {
            unik.map { c -> async(Dispatchers.IO) { validasi(c) } }.awaitAll()
        }.filterNotNull()
        // Sub dulu, 720p dulu supaya frame pertama cepat (1080 menyusul di panel).
        val urut = tervalidasi.sortedWith(
            compareBy<Calon> { it.dub }
                .thenBy { when (it.tinggi) { 720 -> 0; 1080 -> 1; 480 -> 2; else -> 3 } })
        synchronized(cacheCalon) { cacheCalon[kunciCache] = System.currentTimeMillis() to urut }
        urut
    }

    private fun validasi(c: Calon): Calon? = runCatching {
        // Host lambat tidak boleh menahan semua calon: batas 5 detik per calon.
        val klien = Katalog.http.newBuilder().callTimeout(5, TimeUnit.SECONDS).build()
        val r = klien.newCall(Request.Builder().url(c.url)
            .header("User-Agent", UA).header("Referer", c.referer).build()).execute()
        val teks = r.body?.string() ?: ""
        if (!r.isSuccessful || !teks.contains("#EXTM3U")) return null
        val tinggi = Regex("RESOLUTION=\\d+x(\\d+)").findAll(teks)
            .map { it.groupValues[1].toInt() }.maxOrNull() ?: 0
        c.copy(tinggi = tinggi, label = if (tinggi > 0) "${tinggi}p" else c.label)
    }.getOrNull()

    /** Pencarian katalog sumber untuk Jelajah di luar katalog siap. */
    suspend fun cari(q: String): List<Judul> = withContext(Dispatchers.IO) {
        runCatching {
            val teks = ambilTeks(Katalog.basisSumber +
                "/api/library/media/search?q=" + URLEncoder.encode(q, "UTF-8") + "&perPage=24")
            val media = JSONObject(teks).optJSONObject("data")?.optJSONObject("Page")
                ?.optJSONArray("media") ?: return@runCatching emptyList()
            List(media.length()) { i ->
                val m = media.getJSONObject(i)
                val t = m.optJSONObject("title")
                Judul(
                    id = m.optInt("id"),
                    judul = t?.optString("english")?.takeIf { it.isNotBlank() }
                        ?: t?.optString("romaji") ?: "",
                    romaji = t?.optString("romaji") ?: "",
                    poster = m.optJSONObject("coverImage")?.optString("extraLarge") ?: "",
                    banner = m.optString("bannerImage"),
                    skor = m.optDouble("averageScore", 0.0) / 10.0,
                    tahun = m.optInt("seasonYear"), episode = m.optInt("episodes"),
                    genre = m.optJSONArray("genres")?.let { g -> List(g.length()) { g.optString(it) } }
                        ?: emptyList(),
                    status = m.optString("status"), format = m.optString("format"),
                    sinopsis = m.optString("description").replace(Regex("<[^>]+>"), "").trim(),
                )
            }.filter { it.id > 0 && it.judul.isNotBlank() && it.poster.isNotBlank() }
                .distinctBy { it.id }
        }.getOrDefault(emptyList())
    }

    /** Pra-ambil saat Detail dibuka: calon tersimpan di cache + segmen pertama
     *  calon teratas dihangatkan di CDN, jadi ketuk Putar langsung frame. */
    suspend fun praAmbil(id: Int, episode: Int) {
        val teratas = runCatching { calon(id, episode).firstOrNull() }.getOrNull() ?: return
        withContext(Dispatchers.IO) {
            runCatching {
                val klien = Katalog.http.newBuilder().callTimeout(8, TimeUnit.SECONDS).build()
                fun teks(url: String): String = klien.newCall(Request.Builder().url(url)
                    .header("User-Agent", UA).header("Referer", teratas.referer).build())
                    .execute().use { it.body?.string() ?: "" }
                val master = teks(teratas.url)
                val varian = master.lines().firstOrNull { it.isNotBlank() && !it.startsWith("#") }
                val urlVarian = when {
                    varian == null -> teratas.url
                    varian.startsWith("http") -> varian
                    else -> teratas.url.substringBeforeLast("/") + "/" + varian
                }
                val daftar = if (urlVarian == teratas.url) master else teks(urlVarian)
                val segmen = daftar.lines().firstOrNull { it.isNotBlank() && !it.startsWith("#") }
                    ?: return@runCatching
                val urlSegmen = if (segmen.startsWith("http")) segmen
                    else urlVarian.substringBeforeLast("/") + "/" + segmen
                klien.newCall(Request.Builder().url(urlSegmen)
                    .header("User-Agent", UA).header("Referer", teratas.referer)
                    .header("Range", "bytes=0-262143").build())
                    .execute().use { it.body?.bytes() }
            }
        }
    }
}
