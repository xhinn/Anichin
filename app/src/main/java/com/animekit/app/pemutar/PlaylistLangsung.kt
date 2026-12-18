package com.animekit.app.pemutar

import com.animekit.app.data.CachePlaylist
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

/**
 * Menjawab permintaan playlist HLS dari cache memori pra-ambil (sekali
 * pakai) tanpa ke jaringan. Dipasang PALING DALAM, sesudah
 * PenambahResolusi, supaya playlist dari cache tetap dilengkapi
 * RESOLUTION. Hanya GET tanpa Range; segmen tidak pernah dijawab dari sini.
 */
internal object PlaylistLangsung : Interceptor {
    private val tipe = "application/vnd.apple.mpegurl".toMediaType()

    override fun intercept(chain: Interceptor.Chain): Response {
        val req = chain.request()
        if (req.method == "GET" && req.header("Range") == null) {
            CachePlaylist.ambil(req.url.toString())?.let { teks ->
                return Response.Builder().request(req)
                    .protocol(Protocol.HTTP_1_1).code(200).message("OK")
                    .header("Content-Type", tipe.toString())
                    .body(teks.toResponseBody(tipe)).build()
            }
        }
        return chain.proceed(req)
    }
}
