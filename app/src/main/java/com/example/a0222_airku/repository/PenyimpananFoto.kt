package com.example.a0222_airku.repository

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.annotation.StringRes
import com.example.a0222_airku.R
import java.io.File
import java.io.IOException

sealed interface HasilFoto {
    data class Berhasil(val file: File) : HasilFoto
    data class Gagal(@StringRes val pesan: Int) : HasilFoto
}

// Penyimpanan file lokal (REQ-FIL-01..03):
// foto dari galeri/kamera disalin ke folder aplikasi, lalu file itu yang dipakai
// untuk pratinjau dan diunggah ke server. Hanya JPG/PNG, maksimal 2 MB.
object PenyimpananFoto {
    private const val UKURAN_MAKS = 2L * 1024 * 1024
    private const val KUALITAS_JPG = 90

    private fun folderFoto(context: Context): File = File(context.filesDir, "foto").apply { mkdirs() }

    // Foto dari galeri
    fun simpanDariUri(context: Context, uri: Uri): HasilFoto {
        val ekstensi = when (context.contentResolver.getType(uri)) {
            "image/jpeg" -> "jpg"
            "image/png" -> "png"
            else -> return HasilFoto.Gagal(R.string.error_foto_format)
        }
        return try {
            val file = File(folderFoto(context), "foto_${System.currentTimeMillis()}.$ekstensi")
            val input = context.contentResolver.openInputStream(uri) ?: return HasilFoto.Gagal(R.string.error_foto_gagal)
            input.use { masuk -> file.outputStream().use { keluar -> masuk.copyTo(keluar) } }
            cekUkuran(file)
        } catch (e: IOException) {
            HasilFoto.Gagal(R.string.error_foto_gagal)
        }
    }

    // Foto dari kamera (disimpan sebagai JPG)
    fun simpanDariKamera(context: Context, bitmap: Bitmap): HasilFoto = try {
        val file = File(folderFoto(context), "kamera_${System.currentTimeMillis()}.jpg")
        file.outputStream().use { keluar -> bitmap.compress(Bitmap.CompressFormat.JPEG, KUALITAS_JPG, keluar) }
        cekUkuran(file)
    } catch (e: IOException) {
        HasilFoto.Gagal(R.string.error_foto_gagal)
    }

    private fun cekUkuran(file: File): HasilFoto =
        if (file.length() > UKURAN_MAKS) {
            file.delete()
            HasilFoto.Gagal(R.string.error_foto_ukuran)
        } else {
            HasilFoto.Berhasil(file)
        }
}