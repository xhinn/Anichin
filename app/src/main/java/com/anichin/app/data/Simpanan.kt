package com.anichin.app.data

import android.content.Context
import org.json.JSONObject

data class Progres(val id: Int, val episode: Int, val posisi: Long, val durasi: Long, val judul: String, val poster: String)

object Simpanan {
    private fun prefs(ctx: Context) = ctx.getSharedPreferences("anichin", Context.MODE_PRIVATE)

    fun favorit(ctx: Context): Set<Int> =
        prefs(ctx).getStringSet("favorit", emptySet())?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()

    fun ubahFavorit(ctx: Context, id: Int): Boolean {
        val kini = favorit(ctx).toMutableSet()
        val masuk = if (id in kini) { kini.remove(id); false } else { kini.add(id); true }
        prefs(ctx).edit().putStringSet("favorit", kini.map { it.toString() }.toSet()).apply()
        return masuk
    }

    fun simpanProgres(ctx: Context, p: Progres) {
        val o = JSONObject().put("id", p.id).put("ep", p.episode).put("pos", p.posisi)
            .put("dur", p.durasi).put("judul", p.judul).put("poster", p.poster)
            .put("waktu", System.currentTimeMillis())
        val semua = JSONObject(prefs(ctx).getString("progres", "{}") ?: "{}")
        semua.put(p.id.toString(), o)
        prefs(ctx).edit().putString("progres", semua.toString())
            .putInt("terakhir", p.id).apply()
    }

    fun progres(ctx: Context): List<Progres> {
        val semua = JSONObject(prefs(ctx).getString("progres", "{}") ?: "{}")
        val terakhir = prefs(ctx).getInt("terakhir", 0)
        return semua.keys().asSequence().map { semua.getJSONObject(it) }
            .sortedWith(compareByDescending<JSONObject> { it.optLong("waktu") }
                .thenByDescending { it.optInt("id") == terakhir })
            .map { o ->
            Progres(o.optInt("id"), o.optInt("ep", 1), o.optLong("pos"), o.optLong("dur"),
                o.optString("judul"), o.optString("poster"))
        }.toList()
    }

    fun progresJudul(ctx: Context, id: Int): Progres? = progres(ctx).firstOrNull { it.id == id }

    fun modeTampilan(ctx: Context): Int = prefs(ctx).getInt("tampilan", 0)

    fun ubahModeTampilan(ctx: Context, nilai: Int) =
        prefs(ctx).edit().putInt("tampilan", nilai).apply()

    fun pengaturan(ctx: Context, kunci: String, bawaan: Boolean = true): Boolean =
        prefs(ctx).getBoolean(kunci, bawaan)

    fun ubahPengaturan(ctx: Context, kunci: String, nilai: Boolean) =
        prefs(ctx).edit().putBoolean(kunci, nilai).apply()

    // Kesehatan host lokal (pola QoE Media3 PlaybackStatsListener):
    // host yang terbukti gagal di jaringan HP ini dicatat di HP saja,
    // tidak dikirim ke mana pun. Skor -6..6; sukses +1, gagal -2.
    // Catatan lebih dari 14 hari dianggap basi (host bisa pulih).
    fun catatHost(ctx: Context, host: String, sukses: Boolean) {
        if (host.isBlank()) return
        val kini = skorHost(ctx, host) + if (sukses) 1f else -2f
        prefs(ctx).edit()
            .putFloat("host:$host", kini.coerceIn(-6f, 6f))
            .putLong("hostw:$host", System.currentTimeMillis()).apply()
    }

    fun skorHost(ctx: Context, host: String): Float {
        val p = prefs(ctx)
        val umur = System.currentTimeMillis() - p.getLong("hostw:$host", 0L)
        if (umur > 14L * 24 * 3600 * 1000) return 0f
        return p.getFloat("host:$host", 0f)
    }

    // Host terbukti gagal berulang (skor <= -3) turun ke belakang
    // antrean calon, urutan lain tidak diubah: calon bersih/selaras
    // tercepat tetap pertama, dub tetap sesudah sub. Skor hanya
    // mengurutkan, tidak pernah melewati gerbang bersih/selaras.
    fun urutSehat(ctx: Context, calon: List<Calon>): List<Calon> {
        if (calon.size < 2) return calon
        fun buruk(c: Calon): Boolean {
            val host = runCatching { java.net.URI(c.url).host }.getOrNull()
                ?: return false
            return skorHost(ctx, host) <= -3f
        }
        if (calon.none(::buruk)) return calon
        return calon.sortedWith(compareBy({ it.dub }, { buruk(it) }))
    }
}
