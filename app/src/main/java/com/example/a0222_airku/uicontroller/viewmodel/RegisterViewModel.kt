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
import kotlinx.coroutines.launch

data class UiStateRegister(
    val nama: String = "",
    val email: String = "",
    val noHp: String = "",
    val password: String = "",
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

class RegisterViewModel(private val repositoryAirKu: RepositoryAirKu) : ViewModel() {
    var uiState by mutableStateOf(UiStateRegister())
        private set

    private fun bersihkanPesan(s: UiStateRegister) = s.copy(errorServer = emptyMap(), pesanGagal = null, gagalJaringan = false)

    fun ubahNama(nilai: String) { uiState = bersihkanPesan(uiState).copy(nama = nilai, errorNama = null) }
    fun ubahEmail(nilai: String) { uiState = bersihkanPesan(uiState).copy(email = nilai, errorEmail = null) }
    fun ubahNoHp(nilai: String) { uiState = bersihkanPesan(uiState).copy(noHp = nilai, errorNoHp = null) }
    fun ubahPassword(nilai: String) { uiState = bersihkanPesan(uiState).copy(password = nilai, errorPassword = null) }

    // validasi di aplikasi dulu, lalu dikirim ke backend
    fun register() {
        val errorNama = PesanError.wajib(uiState.nama, R.string.error_nama_wajib)
        val errorEmail = PesanError.email(uiState.email)
        val errorNoHp = PesanError.noHp(uiState.noHp)
        val errorPassword = PesanError.password(uiState.password)
        if (listOf(errorNama, errorEmail, errorNoHp, errorPassword).any { it != null }) {
            uiState = uiState.copy(errorNama = errorNama, errorEmail = errorEmail, errorNoHp = errorNoHp, errorPassword = errorPassword)
            return
        }

        uiState = uiState.copy(sedangMemuat = true, pesanGagal = null, gagalJaringan = false)
        viewModelScope.launch {
            val hasil = repositoryAirKu.register(
                uiState.nama.trim(), uiState.email.trim(), uiState.noHp.trim(), uiState.password,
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