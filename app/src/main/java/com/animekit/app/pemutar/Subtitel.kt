package com.animekit.app.pemutar

/** Satu baris subtitle WebVTT. */
data class CueSub(val mulaiMs: Long, val selesaiMs: Long, val teks: String)

/**
 * Parser WebVTT sendiri untuk overlay subtitle.
 *
 * Akar bug 1.0.0: MediaItem.SubtitleConfiguration hanya digabungkan
 * DefaultMediaSourceFactory; HlsMediaSource langsung mengabaikannya,
 * jadi panel tercentang Indonesia tapi sub tidak pernah tampil.
 * Overlay ini menggambar cue mengikuti posisi pemutar (pola Anidesu),
 * jadi tampilnya tidak bergantung renderer teks Media3/PlayerView.
 */
object Subtitel {
    private val polaWaktu = Regex(
        """(?:(\d+):)?(\d{1,2}):(\d{2})[.,](\d{3})\s*-->\s*(?:(\d+):)?(\d{1,2}):(\d{2})[.,](\d{3})""")

    private fun ms(jam: String?, menit: String, detik: String, mili: String): Long =
        ((jam?.toLongOrNull() ?: 0) * 3600 + menit.toLong() * 60 + detik.toLong()) * 1000 +
            mili.toLong()

    fun parse(vtt: String): List<CueSub> {
        val hasil = mutableListOf<CueSub>()
        val baris = vtt.replace("\r\n", "\n").split("\n")
        var i = 0
        while (i < baris.size) {
            val m = polaWaktu.find(baris[i].trim())
            if (m == null) { i++; continue }
            val g = m.groupValues
            val mulai = ms(g[1].ifEmpty { null }, g[2], g[3], g[4])
            val selesai = ms(g[5].ifEmpty { null }, g[6], g[7], g[8])
            val teks = StringBuilder()
            i++
            while (i < baris.size && baris[i].isNotBlank()) {
                if (teks.isNotEmpty()) teks.append("\n")
                teks.append(baris[i].trim())
                i++
            }
            val bersih = teks.toString()
                .replace(Regex("<[^>]+>"), "")
                .replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">")
                .replace("&quot;", "\"").replace("&#39;", "'")
                .trim()
            if (bersih.isNotEmpty() && selesai > mulai) hasil += CueSub(mulai, selesai, bersih)
        }
        return hasil
    }

    fun cuePada(cues: List<CueSub>, posisiMs: Long): CueSub? =
        cues.firstOrNull { posisiMs in it.mulaiMs until it.selesaiMs }
}
