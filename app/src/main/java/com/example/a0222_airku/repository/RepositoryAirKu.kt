package com.example.a0222_airku.repository

import com.example.a0222_airku.modeldata.DataLogin
import com.example.a0222_airku.modeldata.DataLoginResponse
import com.example.a0222_airku.modeldata.DataRefresh
import com.example.a0222_airku.modeldata.DataRefreshResponse
import com.example.a0222_airku.modeldata.DataRegister
import com.example.a0222_airku.modeldata.DataUser
import com.example.a0222_airku.modeldata.Hasil
import com.example.airku.apiservice.ApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Sumber data aplikasi. Fungsi fitur lain (produk, alamat, dst.) ditambahkan di tahap berikutnya.
class RepositoryAirKu(
    private val service: ApiService,
    private val session: SessionManager,
) {
    val userLogin: Flow<DataUser?> = session.user
    val sudahLogin: Flow<Boolean> = session.refreshToken.map { it != null }

    // ===== Autentikasi =====
    suspend fun register(nama: String, email: String, noHp: String, password: String): Hasil<DataUser> =
        panggilApi { service.register(DataRegister(nama, email, noHp, password)) }

    // token disimpan setelah login berhasil
    suspend fun login(email: String, password: String): Hasil<DataLoginResponse> {
        val hasil = panggilApi { service.login(DataLogin(email, password)) }
        if (hasil is Hasil.Sukses) session.simpanLogin(hasil.data)
        return hasil
    }

    // saat aplikasi dibuka, minta access token baru memakai refresh token
    suspend fun cekSesi(): Hasil<DataRefreshResponse> {
        val refreshToken = session.refreshToken.first() ?: return Hasil.Gagal(pesan = null, kode = 401)
        val hasil = panggilApi { service.refresh(DataRefresh(refreshToken)) }
        when (hasil) {
            is Hasil.Sukses -> session.simpanAccessToken(hasil.data.accessToken, hasil.data.user)
            is Hasil.Gagal -> if (hasil.kode == 401) session.hapus()
        }
        return hasil
    }

    // cabut refresh token di server, lalu hapus sesi lokal
    suspend fun logout() {
        val refreshToken = session.refreshToken.first()
        if (refreshToken != null) panggilApi { service.logout(DataRefresh(refreshToken)) }
        session.hapus()
    }
}