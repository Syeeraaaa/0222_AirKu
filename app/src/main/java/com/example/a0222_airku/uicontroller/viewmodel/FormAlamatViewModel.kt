package com.example.a0222_airku.uicontroller.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0222_airku.R
import com.example.a0222_airku.modeldata.DataAlamatRequest
import com.example.a0222_airku.modeldata.Hasil
import com.example.a0222_airku.repository.RepositoryAirKu
import com.example.a0222_airku.uicontroller.route.ARG_ID
import kotlinx.coroutines.launch

data class UiStateFormAlamat(
    val label: String = "",
    val alamatLengkap: String = "",
    val catatan: String = "",
    val isUtama: Boolean = false,
    val sudahUtama: Boolean = false, // alamat utama tidak bisa dibatalkan, pilih alamat lain sebagai utama
    @StringRes val errorLabel: Int? = null,
    @StringRes val errorAlamatLengkap: Int? = null,
    val errorServer: Map<String, String> = emptyMap(),
    val pesanGagal: String? = null,
    val gagalJaringan: Boolean = false,
    val sedangMemuat: Boolean = false,
    val berhasil: Boolean = false,
)

// Tambah alamat (tanpa id) dan ubah alamat (dengan id) - REQ-ALM-01, REQ-ALM-03
class FormAlamatViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryAirKu: RepositoryAirKu,
) : ViewModel() {
    private val idAlamat: Int? = savedStateHandle[ARG_ID]

    var uiState by mutableStateOf(UiStateFormAlamat())
        private set
    var statusMuat by mutableStateOf<StatusMuat<Unit>>(if (idAlamat == null) StatusMuat.Sukses(Unit) else StatusMuat.Memuat)
        private set

    init {
        muatData()
    }

    // Backend tidak punya GET /alamat/{id}, jadi dicari dari daftar alamat milik pelanggan
    fun muatData() {
        val id = idAlamat ?: return
        viewModelScope.launch {
            statusMuat = StatusMuat.Memuat
            statusMuat = when (val hasil = repositoryAirKu.daftarAlamat()) {
                is Hasil.Sukses -> {
                    val alamat = hasil.data.find { it.id == id }
                    if (alamat == null) {
                        StatusMuat.TidakDitemukan
                    } else {
                        uiState = uiState.copy(
                            label = alamat.label,
                            alamatLengkap = alamat.alamatLengkap,
                            catatan = alamat.catatan.orEmpty(),
                            isUtama = alamat.isUtama,
                            sudahUtama = alamat.isUtama,
                        )
                        StatusMuat.Sukses(Unit)
                    }
                }
                is Hasil.Gagal -> StatusMuat.Gagal(hasil.pesan)
            }
        }
    }

    private fun bersihkan(s: UiStateFormAlamat) = s.copy(errorServer = emptyMap(), pesanGagal = null, gagalJaringan = false)

    fun ubahLabel(nilai: String) { uiState = bersihkan(uiState).copy(label = nilai, errorLabel = null) }
    fun ubahAlamatLengkap(nilai: String) { uiState = bersihkan(uiState).copy(alamatLengkap = nilai, errorAlamatLengkap = null) }
    fun ubahCatatan(nilai: String) { uiState = bersihkan(uiState).copy(catatan = nilai) }
    fun ubahUtama(nilai: Boolean) { if (!uiState.sudahUtama) uiState = bersihkan(uiState).copy(isUtama = nilai) }

    fun simpan() {
        val errorLabel = PesanError.wajib(uiState.label, R.string.error_label_wajib)
        val errorAlamat = PesanError.wajib(uiState.alamatLengkap, R.string.error_alamat_lengkap_wajib)
        if (errorLabel != null || errorAlamat != null) {
            uiState = uiState.copy(errorLabel = errorLabel, errorAlamatLengkap = errorAlamat)
            return
        }

        uiState = uiState.copy(sedangMemuat = true, pesanGagal = null, gagalJaringan = false)
        viewModelScope.launch {
            val data = DataAlamatRequest(
                label = uiState.label.trim(),
                alamatLengkap = uiState.alamatLengkap.trim(),
                catatan = uiState.catatan.trim(),
                isUtama = if (uiState.isUtama) true else null,
            )
            val id = idAlamat
            val hasil = if (id == null) repositoryAirKu.tambahAlamat(data) else repositoryAirKu.ubahAlamat(id, data)
            uiState = when (hasil) {
                is Hasil.Sukses -> uiState.copy(sedangMemuat = false, berhasil = true)
                is Hasil.Gagal -> uiState.copy(
                    sedangMemuat = false,
                    errorServer = hasil.errors,
                    pesanGagal = if (hasil.errors.isEmpty()) hasil.pesan else null,
                    gagalJaringan = hasil.pesan == null,
                )
            }
        }
    }
}