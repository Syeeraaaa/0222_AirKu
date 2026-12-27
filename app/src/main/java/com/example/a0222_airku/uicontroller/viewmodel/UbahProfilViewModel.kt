package com.example.a0222_airku.uicontroller.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0222_airku.R
import com.example.a0222_airku.modeldata.Hasil
import com.example.a0222_airku.repository.RepositoryAirKu
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class UiStateUbahProfil(
    val nama: String = "",
    val noHp: String = "",
    val password: String = "",
    @StringRes val errorNama: Int? = null,
    @StringRes val errorNoHp: Int? = null,
    @StringRes val errorPassword: Int? = null,
    val errorServer: Map<String, String> = emptyMap(),
    val pesanGagal: String? = null,
    val gagalJaringan: Boolean = false,
    val sedangMemuat: Boolean = false,
    val berhasil: Boolean = false,
)

// Ubah profil sendiri: nama, no. HP, password (REQ-PLG-03)
class UbahProfilViewModel(private val repositoryAirKu: RepositoryAirKu) : ViewModel() {
    var uiState by mutableStateOf(UiStateUbahProfil())
        private set

    private var idUser: Int? = null

    // isi form dengan data user yang sedang login
    init {
        viewModelScope.launch {
            repositoryAirKu.userLogin.first()?.let { user ->
                idUser = user.id
                uiState = uiState.copy(nama = user.nama, noHp = user.noHp)
            }
        }
    }

    private fun bersihkanPesan(s: UiStateUbahProfil) = s.copy(errorServer = emptyMap(), pesanGagal = null, gagalJaringan = false)

    fun ubahNama(nilai: String) { uiState = bersihkanPesan(uiState).copy(nama = nilai, errorNama = null) }
    fun ubahNoHp(nilai: String) { uiState = bersihkanPesan(uiState).copy(noHp = nilai, errorNoHp = null) }
    fun ubahPassword(nilai: String) { uiState = bersihkanPesan(uiState).copy(password = nilai, errorPassword = null) }

    fun simpan() {
        val id = idUser ?: return
        val errorNama = PesanError.wajib(uiState.nama, R.string.error_nama_wajib)
        val errorNoHp = PesanError.noHp(uiState.noHp)
        val errorPassword = PesanError.password(uiState.password, wajib = false)
        if (listOf(errorNama, errorNoHp, errorPassword).any { it != null }) {
            uiState = uiState.copy(errorNama = errorNama, errorNoHp = errorNoHp, errorPassword = errorPassword)
            return
        }

        uiState = uiState.copy(sedangMemuat = true, pesanGagal = null, gagalJaringan = false)
        viewModelScope.launch {
            val hasil = repositoryAirKu.ubahProfil(
                id, uiState.nama.trim(), uiState.noHp.trim(), uiState.password.ifEmpty { null },
            )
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