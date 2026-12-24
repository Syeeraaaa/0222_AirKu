package com.example.a0222_airku.modeldata

// Hasil setiap pemanggilan API yang dipakai ViewModel
sealed interface Hasil<out T> {
    data class Sukses<T>(val data: T, val pesan: String) : Hasil<T>

    // pesan = null artinya gagal terhubung ke server (tampilkan R.string.error_jaringan)
    // errors = pesan per field dari backend, mis. { "email": "Email sudah terdaftar" }
    data class Gagal(
        val pesan: String?,
        val errors: Map<String, String> = emptyMap(),
        val kode: Int = 0,
    ) : Hasil<Nothing>
}