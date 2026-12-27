package com.example.a0222_airku.uicontroller.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0222_airku.R
import com.example.a0222_airku.modeldata.DataProdukRequest
import com.example.a0222_airku.modeldata.Hasil
import com.example.a0222_airku.modeldata.Konstanta
import com.example.a0222_airku.repository.RepositoryAirKu
import com.example.a0222_airku.uicontroller.route.ARG_ID
import kotlinx.coroutines.launch
import java.io.File

data class UiStateFormProduk(
    val nama: String = "",
    val jenis: String? = null,
    val deskripsi: String = "",
    val harga: String = "",
    val stok: String = "",
    val status: String = Konstanta.PRODUK_AKTIF,
    val fotoLama: String? = null, // nama file di server
    val fotoBaru: File? = null,   // salinan lokal yang belum diunggah
    @StringRes val errorNama: Int? = null,
    @StringRes val errorJenis: Int? = null,
    @StringRes val errorHarga: Int? = null,
    @StringRes val errorStok: Int? = null,
    @StringRes val errorFoto: Int? = null,
    val errorServer: Map<String, String> = emptyMap(),
    val pesanGagal: String? = null,
    val gagalJaringan: Boolean = false,
    val sedangMemuat: Boolean = false,
    val berhasil: Boolean = false,
)

// Tambah produk (tanpa id) dan ubah produk (dengan id) - REQ-PRD-01, REQ-PRD-03
class FormProdukViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryAirKu: RepositoryAirKu,
) : ViewModel() {
    val idProduk: Int? = savedStateHandle[ARG_ID]
    val modeUbah: Boolean get() = idProduk != null

    var uiState by mutableStateOf(UiStateFormProduk())
        private set
    var statusMuat by mutableStateOf<StatusMuat<Unit>>(if (idProduk == null) StatusMuat.Sukses(Unit) else StatusMuat.Memuat)
        private set

    init {
        muatData()
    }

    // Mode ubah: isi form dengan data produk
    fun muatData() {
        val id = idProduk ?: return
        viewModelScope.launch {
            statusMuat = StatusMuat.Memuat
            statusMuat = when (val hasil = repositoryAirKu.detailProduk(id)) {
                is Hasil.Sukses -> {
                    val p = hasil.data
                    uiState = uiState.copy(
                        nama = p.nama, jenis = p.jenis, deskripsi = p.deskripsi.orEmpty(),
                        harga = p.harga.toString(), stok = p.stok.toString(), status = p.status, fotoLama = p.foto,
                    )
                    StatusMuat.Sukses(Unit)
                }
                is Hasil.Gagal -> StatusMuat.Gagal(hasil.pesan)
            }
        }
    }

    private fun bersihkan(s: UiStateFormProduk) = s.copy(errorServer = emptyMap(), pesanGagal = null, gagalJaringan = false)

    fun ubahNama(nilai: String) { uiState = bersihkan(uiState).copy(nama = nilai, errorNama = null) }
    fun pilihJenis(nilai: String) { uiState = bersihkan(uiState).copy(jenis = nilai, errorJenis = null) }
    fun ubahDeskripsi(nilai: String) { uiState = bersihkan(uiState).copy(deskripsi = nilai) }
    fun ubahHarga(nilai: String) { uiState = bersihkan(uiState).copy(harga = nilai, errorHarga = null) }
    fun ubahStok(nilai: String) { uiState = bersihkan(uiState).copy(stok = nilai, errorStok = null) }
    fun pilihStatus(nilai: String) { uiState = bersihkan(uiState).copy(status = nilai) }
    fun pilihFoto(file: File) { uiState = bersihkan(uiState).copy(fotoBaru = file, errorFoto = null) }
    fun fotoGagal(@StringRes pesan: Int) { uiState = uiState.copy(errorFoto = pesan) }

    fun simpan() {
        val s = uiState
        val errorNama = PesanError.wajib(s.nama, R.string.error_nama_produk_wajib)
        val errorJenis = PesanError.pilih(s.jenis, R.string.error_jenis_wajib)
        val errorHarga = PesanError.angka(s.harga, 0, R.string.error_harga_wajib, R.string.error_harga_format)
        val errorStok = PesanError.angka(s.stok, 0, R.string.error_stok_wajib, R.string.error_stok_format)
        if (listOf(errorNama, errorJenis, errorHarga, errorStok).any { it != null }) {
            uiState = s.copy(errorNama = errorNama, errorJenis = errorJenis, errorHarga = errorHarga, errorStok = errorStok)
            return
        }

        uiState = s.copy(sedangMemuat = true, pesanGagal = null, gagalJaringan = false)
        viewModelScope.launch {
            // 1. unggah foto baru dulu (kalau ada), lalu simpan nama filenya (REQ-FIL-04)
            var namaFoto: String? = null
            val fileBaru = uiState.fotoBaru
            if (fileBaru != null) {
                when (val unggah = repositoryAirKu.uploadFoto(fileBaru)) {
                    is Hasil.Sukses -> namaFoto = unggah.data.namaFile
                    is Hasil.Gagal -> {
                        gagal(unggah)
                        return@launch
                    }
                }
            }

            // 2. simpan data produk
            val data = DataProdukRequest(
                nama = uiState.nama.trim(),
                jenis = uiState.jenis.orEmpty(),
                deskripsi = uiState.deskripsi.trim(),
                harga = uiState.harga.trim().toInt(),
                stok = uiState.stok.trim().toInt(),
                foto = namaFoto,
                status = if (modeUbah) uiState.status else null,
            )
            val id = idProduk
            val hasil = if (id == null) repositoryAirKu.tambahProduk(data) else repositoryAirKu.ubahProduk(id, data)
            when (hasil) {
                is Hasil.Sukses -> uiState = uiState.copy(sedangMemuat = false, berhasil = true)
                is Hasil.Gagal -> gagal(hasil)
            }
        }
    }

    private fun gagal(hasil: Hasil.Gagal) {
        uiState = uiState.copy(
            sedangMemuat = false,
            errorServer = hasil.errors,
            pesanGagal = if (hasil.errors.isEmpty()) hasil.pesan else null,
            gagalJaringan = hasil.pesan == null,
        )
    }
}