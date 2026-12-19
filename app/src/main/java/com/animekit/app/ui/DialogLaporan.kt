package com.animekit.app.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.animekit.app.data.LaporanGalat

/** Dialog laporan galat: muncul bila ada catatan crash/galat di HP. Salin atau Bagikan. */
@Composable
fun DialogLaporan() {
    val ctx = LocalContext.current
    val naik = LaporanGalat.versi.intValue
    var isi by remember(naik) { mutableStateOf(LaporanGalat.baca(ctx)) }
    val teks = isi ?: return
    AlertDialog(onDismissRequest = {},
        containerColor = Color(0xFF1C1C1F), titleContentColor = Putih, textContentColor = Putih,
        title = { Text("Laporan galat aplikasi") },
        text = {
            Column {
                Text("Aplikasi sempat berhenti atau ada galat. Tekan Salin, lalu tempel ke chat Claude supaya penyebabnya bisa diperbaiki.",
                    fontSize = 13.sp, color = TintaLembut)
                Spacer(Modifier.height(10.dp))
                Box(Modifier.heightIn(max = 280.dp).verticalScroll(rememberScrollState())) {
                    Text(teks.take(4000), fontFamily = FontFamily.Monospace, fontSize = 10.sp,
                        lineHeight = 13.sp, color = Putih)
                }
            }
        },
        confirmButton = {
            Row {
                TextButton(onClick = { salin(ctx, teks) }) { Text("Salin", color = Kuning) }
                TextButton(onClick = { bagikan(ctx, teks) }) { Text("Bagikan", color = Kuning) }
            }
        },
        dismissButton = {
            TextButton(onClick = { LaporanGalat.hapus(ctx); isi = null }) {
                Text("Tutup", color = Putih) }
        })
}

private fun salin(ctx: Context, teks: String) {
    val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("Laporan galat", teks.take(12000)))
    Toast.makeText(ctx, "Laporan disalin", Toast.LENGTH_SHORT).show()
}

private fun bagikan(ctx: Context, teks: String) {
    val kirim = Intent(Intent.ACTION_SEND).setType("text/plain")
        .putExtra(Intent.EXTRA_TEXT, teks.take(12000))
    ctx.startActivity(Intent.createChooser(kirim, "Bagikan laporan")
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}
