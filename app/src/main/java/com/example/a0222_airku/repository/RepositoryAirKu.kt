package com.example.a0222_airku.repository

import com.example.a0222_airku.apiservice.ApiService
import com.example.a0222_airku.modeldata.DataAlamat
import com.example.a0222_airku.modeldata.DataAlamatRequest
import com.example.a0222_airku.modeldata.DataDetailPelanggan
import com.example.a0222_airku.modeldata.DataLangganan
import com.example.a0222_airku.modeldata.DataLanggananRequest
import com.example.a0222_airku.modeldata.DataLogin
import com.example.a0222_airku.modeldata.DataLoginResponse
import com.example.a0222_airku.modeldata.DataPelangganRequest
import com.example.a0222_airku.modeldata.DataPesanan
import com.example.a0222_airku.modeldata.DataPesananRequest
import com.example.a0222_airku.modeldata.DataProduk
import com.example.a0222_airku.modeldata.DataProdukRequest
import com.example.a0222_airku.modeldata.DataRefresh
import com.example.a0222_airku.modeldata.DataRefreshResponse
import com.example.a0222_airku.modeldata.DataRegister
import com.example.a0222_airku.modeldata.DataStatusPesananRequest
import com.example.a0222_airku.modeldata.DataUpload
import com.example.a0222_airku.modeldata.DataUser
import com.example.a0222_airku.modeldata.Hasil
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.JsonElement
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

// Satu-satunya sumber data aplikasi. ViewModel hanya memanggil fungsi di sini.
class RepositoryAirKu(
    private val service: ApiService,
    private val session: SessionManager,
) {
    val userLogin: Flow<DataUser?> = session.user
    val sudahLogin: Flow<Boolean> = session.refreshToken.map { it != null }

    // kata kunci kosong tidak dikirim ke backend
    private fun kataKunci(teks: String?): String? = teks?.trim()?.ifEmpty { null }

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

    // ===== Profil =====
    // password null = tidak diganti. Data user baru disimpan supaya halaman Profil ikut berubah.
    suspend fun ubahProfil(id: Int, nama: String, noHp: String, password: String?): Hasil<DataUser> {
        val hasil = panggilApi {
            service.ubahPelanggan(id, DataPelangganRequest(nama = nama, noHp = noHp, password = password))
        }
        if (hasil is Hasil.Sukses) session.simpanUser(hasil.data)
        return hasil
    }

    // ===== Produk =====
    suspend fun daftarProduk(search: String?, jenis: String?, status: String?): Hasil<List<DataProduk>> =
        panggilApi { service.daftarProduk(kataKunci(search), jenis, status) }

    suspend fun detailProduk(id: Int): Hasil<DataProduk> = panggilApi { service.detailProduk(id) }

    suspend fun tambahProduk(data: DataProdukRequest): Hasil<DataProduk> = panggilApi { service.tambahProduk(data) }

    suspend fun ubahProduk(id: Int, data: DataProdukRequest): Hasil<DataProduk> = panggilApi { service.ubahProduk(id, data) }

    suspend fun hapusProduk(id: Int): Hasil<JsonElement> = panggilApi { service.hapusProduk(id) }

    // ===== Upload foto =====
    // File dibaca dari penyimpanan lokal aplikasi lalu dikirim sebagai field "foto" (REQ-FIL-02)
    suspend fun uploadFoto(file: File): Hasil<DataUpload> {
        val tipe = if (file.extension.lowercase() == "png") "image/png" else "image/jpeg"
        val bagian = MultipartBody.Part.createFormData("foto", file.name, file.asRequestBody(tipe.toMediaType()))
        return panggilApi { service.uploadFoto(bagian) }
    }

    // ===== Alamat =====
    suspend fun daftarAlamat(search: String? = null): Hasil<List<DataAlamat>> =
        panggilApi { service.daftarAlamat(kataKunci(search)) }

    suspend fun tambahAlamat(data: DataAlamatRequest): Hasil<DataAlamat> = panggilApi { service.tambahAlamat(data) }

    suspend fun ubahAlamat(id: Int, data: DataAlamatRequest): Hasil<DataAlamat> = panggilApi { service.ubahAlamat(id, data) }

    suspend fun hapusAlamat(id: Int): Hasil<JsonElement> = panggilApi { service.hapusAlamat(id) }

    // ===== Pelanggan (Admin) =====
    suspend fun daftarPelanggan(search: String?, status: String?): Hasil<List<DataUser>> =
        panggilApi { service.daftarPelanggan(kataKunci(search), status) }

    suspend fun detailPelanggan(id: Int): Hasil<DataDetailPelanggan> = panggilApi { service.detailPelanggan(id) }

    suspend fun tambahPelanggan(data: DataPelangganRequest): Hasil<DataUser> = panggilApi { service.tambahPelanggan(data) }

    suspend fun ubahPelanggan(id: Int, data: DataPelangganRequest): Hasil<DataUser> =
        panggilApi { service.ubahPelanggan(id, data) }

    suspend fun hapusPelanggan(id: Int): Hasil<JsonElement> = panggilApi { service.hapusPelanggan(id) }

    // ===== Pesanan =====
    suspend fun daftarPesanan(search: String?, status: String?, tanggal: String?): Hasil<List<DataPesanan>> =
        panggilApi { service.daftarPesanan(kataKunci(search), status, tanggal) }

    suspend fun detailPesanan(id: Int): Hasil<DataPesanan> = panggilApi { service.detailPesanan(id) }

    suspend fun buatPesanan(data: DataPesananRequest): Hasil<DataPesanan> = panggilApi { service.buatPesanan(data) }

    suspend fun ubahStatusPesanan(id: Int, status: String, fotoBukti: String?): Hasil<DataPesanan> =
        panggilApi { service.ubahStatusPesanan(id, DataStatusPesananRequest(status, fotoBukti)) }

    suspend fun hapusPesanan(id: Int): Hasil<JsonElement> = panggilApi { service.hapusPesanan(id) }

    // ===== Langganan =====
    suspend fun daftarLangganan(search: String?, status: String?): Hasil<List<DataLangganan>> =
        panggilApi { service.daftarLangganan(kataKunci(search), status) }

    // Backend tidak punya GET /langganan/{id}, jadi dicari dari daftar milik pelanggan
    suspend fun cariLangganan(id: Int): Hasil<DataLangganan?> =
        when (val hasil = daftarLangganan(null, null)) {
            is Hasil.Sukses -> Hasil.Sukses(hasil.data.find { it.id == id }, hasil.pesan)
            is Hasil.Gagal -> hasil
        }

    suspend fun tambahLangganan(data: DataLanggananRequest): Hasil<DataLangganan> =
        panggilApi { service.tambahLangganan(data) }

    suspend fun ubahLangganan(id: Int, data: DataLanggananRequest): Hasil<DataLangganan> =
        panggilApi { service.ubahLangganan(id, data) }

    suspend fun hapusLangganan(id: Int): Hasil<JsonElement> = panggilApi { service.hapusLangganan(id) }

    // Tombol Pesan Sekarang: pesanan dibuat dari data langganan (REQ-LGN-05)
    suspend fun pesanDariLangganan(langgananId: Int): Hasil<DataPesanan> =
        panggilApi { service.buatPesanan(DataPesananRequest(langgananId = langgananId)) }
}