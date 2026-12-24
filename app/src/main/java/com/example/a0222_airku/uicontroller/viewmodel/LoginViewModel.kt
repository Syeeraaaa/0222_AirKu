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

data class UiStateLogin(
    val email: String = "",
    val password: String = "",
    @StringRes val errorEmail: Int? = null,
    @StringRes val errorPassword: Int? = null,
    val errorServer: Map<String, String> = emptyMap(),
    val pesanGagal: String? = null,
    val gagalJaringan: Boolean = false,
    val sedangMemuat: Boolean = false,
    val roleBerhasil: String? = null,
)

class LoginViewModel(private val repositoryAirKu: RepositoryAirKu) : ViewModel() {
    var uiState by mutableStateOf(UiStateLogin())
        private set

    fun ubahEmail(nilai: String) {
        uiState = uiState.copy(email = nilai, errorEmail = null, errorServer = emptyMap(), pesanGagal = null, gagalJaringan = false)
    }

    fun ubahPassword(nilai: String) {
        uiState = uiState.copy(password = nilai, errorPassword = null, errorServer = emptyMap(), pesanGagal = null, gagalJaringan = false)
    }


    fun login() {
        val errorEmail = PesanError.wajib(uiState.email, R.string.error_email_wajib)
        val errorPassword = if (uiState.password.isEmpty()) R.string.error_password_wajib else null
        if (errorEmail != null || errorPassword != null) {
            uiState = uiState.copy(errorEmail = errorEmail, errorPassword = errorPassword)
            return
        }

        uiState = uiState.copy(sedangMemuat = true, pesanGagal = null, gagalJaringan = false)
        viewModelScope.launch {
            uiState = when (val hasil = repositoryAirKu.login(uiState.email.trim(), uiState.password)) {
                is Hasil.Sukses -> uiState.copy(sedangMemuat = false, roleBerhasil = hasil.data.user.role)
                is Hasil.Gagal -> uiState.copy(
                    sedangMemuat = false,
                    errorServer = hasil.errors,
                    pesanGagal = hasil.pesan,
                    gagalJaringan = hasil.pesan == null,
                )
            }
        }
    }

    fun navigasiSelesai() {
        uiState = uiState.copy(roleBerhasil = null)
    }
}