package com.animekit.app.data

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import androidx.compose.runtime.mutableIntStateOf
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * DETEKSI BUG BERAT (permintaan pengguna 2026-12-19).
 * Mencatat ke berkas di HP: (1) crash yang mematikan aplikasi, (2) galat yang
 * tertangkap di pemutar, (3) alasan sistem mematikan aplikasi (crash native,
 * macet/ANR, memori habis) lewat ApplicationExitInfo (Android 11+), plus
 * jejak 20 langkah terakhir sebelum galat. Pada pembukaan berikutnya (atau
 * langsung, untuk galat tertangkap) dialog Laporan muncul: Salin / Bagikan.
 * Tidak ada data yang dikirim ke mana pun; hanya tersimpan di HP.
 */
object LaporanGalat {
    private const val BERKAS = "laporan_galat.txt"
    private const val BATAS = 60_000
    private val kunci = Any()
    private val jejakAntre = java.util.ArrayDeque<String>()
    @Volatile private var app: Context? = null

    /** Naik tiap ada galat tertangkap supaya dialog muncul seketika. */
    val versi = mutableIntStateOf(0)

    fun pasang(ctx: Context) {
        app = ctx.applicationContext
        val lama = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            runCatching { tulis("FATAL (aplikasi mati)", "thread=${t.name}", e) }
            lama?.uncaughtException(t, e)
        }
        runCatching { catatAlasanKeluar(ctx.applicationContext) }
        (ctx.applicationContext as? android.app.Application)?.let { a ->
            runCatching { pasangPengawas(a) }
        }
    }

    /**
     * Pemasang di scope korutin seumur-proses (Sumber): galat di latar yang
     * tidak tertangkap dicatat lengkap dengan tumpukannya, bukan mematikan
     * aplikasi tanpa penjelasan.
     */
    val penangkap = kotlinx.coroutines.CoroutineExceptionHandler { _, e ->
        runCatching { catat("korutin latar", e) }
    }

    private val terakhirKejadian = HashMap<String, Long>()

    /**
     * Kejadian bermasalah TANPA exception (semua sumber habis, 45 dtk tanpa
     * gambar, dst). Ikut melampirkan jejak 20 langkah terakhir. Tempat yang
     * sama dilaporkan paling sering sekali per 20 detik agar tidak membanjir.
     */
    fun kejadian(ringkasan: String, lokasi: String) {
        val now = System.currentTimeMillis()
        synchronized(terakhirKejadian) {
            if (now - (terakhirKejadian[ringkasan] ?: 0L) < 20_000) return
            terakhirKejadian[ringkasan] = now
        }
        runCatching { tulis("KEJADIAN", lokasi, null, ringkasan) }
        versi.intValue = versi.intValue + 1
    }

    @Volatile private var layarDepan = 0

    /**
     * Pengawas UI macet: tiap 4 detik mengirim tugas ke thread utama. Bila
     * tidak dijawab padahal aplikasi di layar, tumpukan thread utama saat itu
     * dicatat (penyebab macet terlihat langsung, sebelum Android memutus ANR).
     * Maksimal satu laporan per 60 detik.
     */
    private fun pasangPengawas(a: android.app.Application) {
        a.registerActivityLifecycleCallbacks(object : android.app.Application.ActivityLifecycleCallbacks {
            override fun onActivityStarted(activity: android.app.Activity) { layarDepan++ }
            override fun onActivityStopped(activity: android.app.Activity) { if (layarDepan > 0) layarDepan-- }
            override fun onActivityCreated(activity: android.app.Activity, state: android.os.Bundle?) {}
            override fun onActivityResumed(activity: android.app.Activity) {}
            override fun onActivityPaused(activity: android.app.Activity) {}
            override fun onActivitySaveInstanceState(activity: android.app.Activity, state: android.os.Bundle) {}
            override fun onActivityDestroyed(activity: android.app.Activity) {}
        })
        val utamaLooper = android.os.Looper.getMainLooper()
        val utama = android.os.Handler(utamaLooper)
        val t = Thread({
            var terakhirLapor = 0L
            while (true) {
                try {
                    if (layarDepan <= 0) { Thread.sleep(3_000); continue }
                    val jawab = java.util.concurrent.atomic.AtomicBoolean(false)
                    utama.post { jawab.set(true) }
                    Thread.sleep(4_000)
                    if (jawab.get() || layarDepan <= 0) continue
                    val now = System.currentTimeMillis()
                    if (now - terakhirLapor >= 60_000) {
                        terakhirLapor = now
                        val e = Throwable("Layar tidak merespons lebih dari 4 detik")
                        e.stackTrace = utamaLooper.thread.stackTrace
                        tulis("UI MACET", "thread=${utamaLooper.thread.name}", e)
                        versi.intValue = versi.intValue + 1
                    }
                    // Tunggu sampai UI pulih sebelum memeriksa lagi.
                    var tunggu = 0
                    while (!jawab.get() && tunggu < 30) { Thread.sleep(1_000); tunggu++ }
                } catch (ie: InterruptedException) {
                    return@Thread
                } catch (te: Throwable) {
                    // Pengawas tidak boleh menjadi sumber bug baru.
                }
            }
        }, "pengawas-ui")
        t.isDaemon = true
        t.start()
    }

    /** Catatan singkat langkah pengguna/aplikasi; ikut dilampirkan ke laporan. */
    fun jejak(teks: String) {
        synchronized(jejakAntre) {
            jejakAntre.addLast("${jam()} $teks")
            while (jejakAntre.size > 20) jejakAntre.removeFirst()
        }
    }

    /** Galat yang tertangkap (aplikasi tetap hidup) tetap dilaporkan. */
    fun catat(tempat: String, e: Throwable) {
        runCatching { tulis("TERTANGKAP", tempat, e) }
        versi.intValue = versi.intValue + 1
    }

    fun baca(ctx: Context): String? = runCatching {
        File(ctx.filesDir, BERKAS).takeIf { it.exists() }?.readText()?.takeIf { it.isNotBlank() }
    }.getOrNull()

    fun hapus(ctx: Context) { runCatching { File(ctx.filesDir, BERKAS).delete() } }

    private fun jam() = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())

    /** Satu laporan yang sudah dipilah untuk ditampilkan di dialog. */
    class Entri(val tingkat: String, val judul: String, val waktu: String,
                val id: String, val ringkas: String, val isi: String)

    private fun profil(jenis: String): Pair<String, String> = when {
        jenis.startsWith("FATAL") -> "KRITIS" to "Aplikasi berhenti"
        jenis.startsWith("UI MACET") -> "TINGGI" to "Layar macet"
        jenis.startsWith("KELUAR") -> "TINGGI" to "Dihentikan sistem"
        jenis.startsWith("KEJADIAN") -> "SEDANG" to "Fungsi gagal"
        else -> "SEDANG" to "Galat ringan"
    }

    private fun tulis(jenis: String, ket: String, e: Throwable?, ringkasan: String? = null) {
        val c = app ?: return
        val rt = Runtime.getRuntime()
        val mb = 1024 * 1024
        val versiApp = runCatching {
            c.packageManager.getPackageInfo(c.packageName, 0).versionName }.getOrNull() ?: "?"
        val tumpukan = StringWriter().also { w -> e?.printStackTrace(PrintWriter(w)) }.toString()
        val jj = synchronized(jejakAntre) { jejakAntre.joinToString("\n") { "  $it" } }
        val sekarang = Date()
        val (tingkat, judul) = profil(jenis)
        val ringkas = ringkasan ?: if (e == null) ket else {
            val nama = e.javaClass.simpleName.takeIf { it != "Throwable" }?.let { "$it: " }.orEmpty()
            nama + (e.message ?: "tanpa pesan")
        }
        val blok = buildString {
            append("## [").append(tingkat).append("] ").append(judul).append('\n')
            append("ID         : AK-").append(SimpleDateFormat("MMdd-HHmmss", Locale.US).format(sekarang)).append('\n')
            append("Waktu      : ").append(SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(sekarang)).append('\n')
            append("Aplikasi   : Animekit $versiApp\n")
            append("Perangkat  : ${Build.MANUFACTURER} ${Build.MODEL} | Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})\n")
            append("Memori     : ${(rt.totalMemory() - rt.freeMemory()) / mb} / ${rt.maxMemory() / mb} MB\n")
            append("Lokasi     : ").append(ket).append('\n')
            append("Ringkasan  : ").append(ringkas.take(300)).append('\n')
            if (jj.isNotEmpty()) append("\nJejak langkah:\n").append(jj).append('\n')
            if (tumpukan.isNotEmpty()) append("\nTumpukan:\n").append(tumpukan.trimEnd()).append('\n')
        }
        synchronized(kunci) {
            val f = File(c.filesDir, BERKAS)
            val lama = if (f.exists()) f.readText() else ""
            f.writeText((blok + "\n" + lama).take(BATAS))   // terbaru di atas
        }
    }

    /** Pilah berkas laporan menjadi entri (terbaru dulu). Format lama jadi satu entri. */
    fun daftar(ctx: Context): List<Entri> {
        val teks = baca(ctx) ?: return emptyList()
        if (!teks.contains("## [")) {
            return listOf(Entri("INFO", "Catatan galat", "-", "-",
                teks.lineSequence().firstOrNull { it.isNotBlank() }.orEmpty().take(120), teks))
        }
        fun nilai(blok: String, kunci: String) = blok.lineSequence()
            .firstOrNull { it.startsWith(kunci) }?.substringAfter(':')?.trim() ?: "-"
        return teks.split(Regex("(?m)^(?=## \\[)")).filter { it.startsWith("## [") }.map { blok ->
            val kepala = blok.lineSequence().first()
            Entri(
                tingkat = kepala.substringAfter("[").substringBefore("]"),
                judul = kepala.substringAfter("] ").trim(),
                waktu = nilai(blok, "Waktu"), id = nilai(blok, "ID"),
                ringkas = nilai(blok, "Ringkasan"), isi = blok.trim())
        }
    }

    private fun catatAlasanKeluar(ctx: Context) {
        if (Build.VERSION.SDK_INT < 30) return
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val daftar = am.getHistoricalProcessExitReasons(ctx.packageName, 0, 5)
        if (daftar.isEmpty()) return
        val sp = ctx.getSharedPreferences("laporan_galat", Context.MODE_PRIVATE)
        val lalu = sp.getLong("keluar_ts", 0L)
        sp.edit().putLong("keluar_ts", daftar.maxOf { it.timestamp }).apply()
        if (lalu == 0L) return   // pertama kali: catat titik awal saja, jangan laporkan riwayat lama
        // CRASH Java sudah dicatat handler di atas; ini untuk yang tidak terlihat olehnya.
        for (h in daftar.filter { it.timestamp > lalu }.sortedBy { it.timestamp }) {
            val nama = when (h.reason) {
                ApplicationExitInfo_CRASH_NATIVE -> "CRASH NATIVE (pustaka video/kode asli)"
                ApplicationExitInfo_ANR -> "ANR (aplikasi macet tidak merespons)"
                ApplicationExitInfo_LOW_MEMORY -> "MEMORI HABIS (dimatikan sistem)"
                ApplicationExitInfo_SIGNALED -> "DIMATIKAN SINYAL (sering karena memori/hemat daya)"
                ApplicationExitInfo_EXCESSIVE -> "PEMAKAIAN SUMBER DAYA BERLEBIHAN"
                ApplicationExitInfo_INIT -> "GAGAL MULAI"
                else -> continue
            }
            tulis("KELUAR OLEH SISTEM", "$nama | ${h.description ?: ""}", null)
        }
    }

    // Konstanta ApplicationExitInfo (API 30), dipisah agar kelas ini aman dimuat di Android lama.
    private const val ApplicationExitInfo_SIGNALED = 2
    private const val ApplicationExitInfo_LOW_MEMORY = 3
    private const val ApplicationExitInfo_CRASH_NATIVE = 5
    private const val ApplicationExitInfo_ANR = 6
    private const val ApplicationExitInfo_INIT = 7
    private const val ApplicationExitInfo_EXCESSIVE = 9
}
