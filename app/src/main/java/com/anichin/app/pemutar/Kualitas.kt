package com.anichin.app.pemutar

import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi

/**
 * Pilihan kualitas nyata dari sumber terpilih.
 * Daftar diambil dari varian HLS yang benar-benar disediakan stream
 * (trek video pemutar), bukan tebakan: sumber 720p saja hanya
 * menampilkan 720p, sumber 1080/720/480/360 menampilkan keempatnya.
 * Kualitas otomatis menyesuaikan jaringan: mulai maks 720p supaya
 * cepat, lalu batas diangkat dan adaptif naik ke varian terbaik
 * yang disediakan sumber. Panel hanya menampilkan kualitas aktif,
 * tanpa pilihan manual (keputusan pengguna 2026-12-15).
 */
@UnstableApi
object Kualitas {
    /** Tinggi varian yang disediakan stream saat ini, terbesar dulu. */
    fun tersedia(player: Player): List<Int> {
        val hasil = sortedSetOf<Int>(reverseOrder())
        for (grup in player.currentTracks.groups) {
            if (grup.type != C.TRACK_TYPE_VIDEO) continue
            for (i in 0 until grup.length) {
                val h = grup.getTrackFormat(i).height
                if (h > 0) hasil += h
            }
        }
        return hasil.toList()
    }

    /** Tinggi varian yang sedang diputar; 0 bila belum diketahui. */
    fun terpilih(player: Player): Int {
        for (grup in player.currentTracks.groups) {
            if (grup.type != C.TRACK_TYPE_VIDEO) continue
            for (i in 0 until grup.length) {
                if (grup.isTrackSelected(i)) {
                    val h = grup.getTrackFormat(i).height
                    if (h > 0) return h
                }
            }
        }
        return 0
    }

}
