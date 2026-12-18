package com.animekit.app.pemutar

import okhttp3.Interceptor
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

/**
 * Master HLS yang hanya punya NAME="720p" membuat Media3 tidak tahu
 * tinggi trek, sehingga pilihan kualitas dan batas Otomatis tidak
 * berlaku. RESOLUTION ditambahkan sebelum playlist dibaca pemutar.
 */
internal fun lengkapiResolusi(master: String): String =
    master.lines().joinToString("\n") { baris ->
        val tinggi = Regex("NAME=\"(\\d{3,4})p\"").find(baris)
            ?.groupValues?.get(1)?.toInt()
        if (baris.startsWith("#EXT-X-STREAM-INF") && tinggi != null &&
            !baris.contains("RESOLUTION="))
            "${baris.trimEnd()},RESOLUTION=${tinggi * 16 / 9}x$tinggi"
        else baris
    }

internal object PenambahResolusi : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val r = chain.proceed(chain.request())
        // Hanya playlist: intip 7 byte, segmen video tidak dibaca ke memori.
        if (!r.isSuccessful || r.peekBody(7).string() != "#EXTM3U") return r
        val badan = r.body ?: return r
        val tipe = badan.contentType()
        return r.newBuilder()
            .body(lengkapiResolusi(badan.string()).toResponseBody(tipe)).build()
    }
}
