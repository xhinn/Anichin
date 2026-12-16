package com.anichin.app.pemutar

import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector

/**
 * Pilihan kualitas nyata dari sumber terpilih.
 * Daftar diambil dari varian HLS yang benar-benar disediakan stream
 * (trek video pemutar), bukan tebakan: sumber 720p saja hanya
 * menampilkan 720p, sumber 1080/720/480/360 menampilkan keempatnya.
 * Semua pilihan nyata ditampilkan + Otomatis (keputusan pengguna
 * 2026-12-15): Otomatis mulai maks 720p supaya cepat lalu adaptif
 * naik, pilihan manual mengunci varian itu di tengah putar.
 * Semua judul maksimal 1080p, varian di atasnya tidak ditampilkan
 * dan tidak pernah dipilih.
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
                if (h in 1..1080) hasil += h
            }
        }
        return hasil.toList()
    }

    /**
     * Kunci kualitas manual [tinggi] (0 = Otomatis) tanpa mengulang
     * putar: posisi dan sub tidak berubah. Maksimal 1080p selalu.
     */
    fun pilih(player: Player, pemilih: DefaultTrackSelector, tinggi: Int) {
        val b = pemilih.buildUponParameters()
            .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
            .setMaxVideoSize(1920, 1080)
        if (tinggi in 1..1080) {
            for (grup in player.currentTracks.groups) {
                if (grup.type != C.TRACK_TYPE_VIDEO) continue
                // Tinggi playlist bisa beda tipis dari format trek
                // (mis. 816 vs 720 crop): pilih trek terdekat <=16px,
                // jangan diam-diam tidak mengganti apa pun.
                val semua = (0 until grup.length)
                    .map { it to grup.getTrackFormat(it).height }
                    .filter { it.second in 1..1080 }
                val terdekat = semua.minByOrNull { kotlin.math.abs(it.second - tinggi) }
                    ?.takeIf { kotlin.math.abs(it.second - tinggi) <= 16 }?.second
                val indeks = semua.filter { it.second == terdekat }.map { it.first }
                if (indeks.isNotEmpty()) {
                    b.addOverride(TrackSelectionOverride(grup.mediaTrackGroup, indeks))
                    break
                }
            }
        }
        pemilih.parameters = b.build()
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

