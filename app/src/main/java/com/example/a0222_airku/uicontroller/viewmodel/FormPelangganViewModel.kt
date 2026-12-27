package com.example.a0222_airku.uicontroller.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0222_airku.R
import com.example.a0222_airku.modeldata.DataPelangganRequest
import com.example.a0222_airku.modeldata.Hasil
import com.example.a0222_airku.modeldata.Konstanta
import com.example.a0222_airku.repository.RepositoryAirKu
import com.example.a0222_airku.uicontroller.route.ARG_ID
import kotlinx.coroutines.launch

data class UiStateFormPelanggan(
    val nama: String = "",
    val email: String = "",
    val noHp: String = "",
    val password: String = "",
    val status: String = Konstanta.AKUN_AKTIF,
    @StringRes val errorNama: Int? = null,
    @StringRes val errorEmail: Int? = null,
    @StringRes val errorNoHp: Int? = null,
    @StringRes val errorPassword: Int? = null,
    val errorServer: Map<String, String> = emptyMap(),
    val pesanGagal: String? = null,
    val gagalJaringan: Boolean = false,
    val sedangMemuat: Boolean = false,
    val berhasil: Boolean = false,
)

// Admin: tambah pelanggan (password awal wajib) dan ubah pelanggan
// (password opsional, bisa ubah status akun) - REQ-PLG-01, REQ-PLG-03
class FormPelangganViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryAirKu: RepositoryAirKu,
) : ViewModel() {
    private val idPelanggan: Int? = savedStateHandle[ARG_ID]
    val modeUbah: Boolean get() = idPelanggan != null

    var uiState by mutableStateOf(UiStateFormPelanggan())
        private set
    var statusMuat by mutableStateOf<StatusMuat<Unit>>(if (idPelanggan == null) StatusMuat.Sukses(Unit) else StatusMuat.Memuat)
        private set

    init {
        muatData()
    }

    fun muatData() {
        val id = idPelanggan ?: return
        viewModelScope.launch {
            statusMuat = StatusMuat.Memuat
            statusMuat = when (val hasil = repositoryAirKu.detailPelanggan(id)) {
                is Hasil.Sukses -> {
                    val p = hasil.data
                    uiState = uiState.copy(nama = p.nama, email = p.email, noHp = p.noHp, status = p.status)
                    StatusMuat.Sukses(Unit)
                }
                is Hasil.Gagal -> StatusMuat.Gagal(hasil.pesan)
            }
        }
    }

    private fun bersihkan(s: UiStateFormPelanggan) = s.copy(errorServer = emptyMap(), pesanGagal = null, gagalJaringan = false)

    fun ubahNama(nilai: String) { uiState = bersihkan(uiState).copy(nama = nilai, errorNama = null) }
    fun ubahEmail(nilai: String) { uiState = bersihkan(uiState).copy(email = nilai, errorEmail = null) }
    fun ubahNoHp(nilai: String) { uiState = bersihkan(uiState).copy(noHp = nilai, errorNoHp = null) }
    fun ubahPassword(nilai: String) { uiState = bersihkan(uiState).copy(password = nilai, errorPassword = null) }
    fun pilihStatus(nilai: String) { uiState = bersihkan(uiState).copy(status = nilai) }

    fun simpan() {
        val s = uiState
        val errorNama = PesanError.wajib(s.nama, R.string.error_nama_wajib)
        val errorEmail = PesanError.email(s.email)
        val errorNoHp = PesanError.noHp(s.noHp)
        val errorPassword = PesanError.password(s.password, wajib = !modeUbah)
        if (listOf(errorNama, errorEmail, errorNoHp, errorPassword).any { it != null }) {
            uiState = s.copy(errorNama = errorNama, errorEmail = errorEmail, errorNoHp = errorNoHp, errorPassword = errorPassword)
            return
        }

        uiState = s.copy(sedangMemuat = true, pesanGagal = null, gagalJaringan = false)
        viewModelScope.launch {
            val data = DataPelangganRequest(
                nama = s.nama.trim(),
                noHp = s.noHp.trim(),
                password = s.password.ifEmpty { null },
                email = s.email.trim(),
                status = if (modeUbah) s.status else null,
            )
            val id = idPelanggan
            val hasil = if (id == null) repositoryAirKu.tambahPelanggan(data) else repositoryAirKu.ubahPelanggan(id, data)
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