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
}
