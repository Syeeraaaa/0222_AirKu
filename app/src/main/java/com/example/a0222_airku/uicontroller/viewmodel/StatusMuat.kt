package com.example.a0222_airku.uicontroller.viewmodel

import com.example.a0222_airku.modeldata.Hasil

// Status halaman yang memuat data dari server
sealed interface StatusMuat<out T> {
    data object Memuat : StatusMuat<Nothing>
    data class Sukses<T>(val data: T) : StatusMuat<T>
    data class Gagal(val pesan: String?) : StatusMuat<Nothing> // pesan null = gagal koneksi
    data object TidakDitemukan : StatusMuat<Nothing>
}

fun <T> Hasil<T>.keStatusMuat(): StatusMuat<T> = when (this) {
    is Hasil.Sukses -> StatusMuat.Sukses(data)
    is Hasil.Gagal -> StatusMuat.Gagal(pesan)
}

// Pesan singkat (Toast) setelah aksi seperti hapus atau ubah status.
// pesan null = gagal koneksi (tampilkan R.string.error_jaringan)
data class PesanAksi(val pesan: String?, val berhasil: Boolean)

fun <T> Hasil<T>.kePesanAksi(): PesanAksi = when (this) {
    is Hasil.Sukses -> PesanAksi(pesan, true)
    is Hasil.Gagal -> PesanAksi(pesan, false)
}