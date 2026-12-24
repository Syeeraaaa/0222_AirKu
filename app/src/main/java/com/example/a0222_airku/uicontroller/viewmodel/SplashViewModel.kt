package com.example.a0222_airku.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0222_airku.modeldata.Hasil
import com.example.a0222_airku.repository.RepositoryAirKu
import kotlinx.coroutines.launch

sealed interface StatusSplash {
    data object Memeriksa : StatusSplash
    data object KeLogin : StatusSplash
    data class KeBeranda(val role: String) : StatusSplash
    data object GagalJaringan : StatusSplash
}

// saat aplikasi dibuka, cek refresh token. Masih berlaku -> langsung ke beranda.
class SplashViewModel(private val repositoryAirKu: RepositoryAirKu) : ViewModel() {
    var status by mutableStateOf<StatusSplash>(StatusSplash.Memeriksa)
        private set

    init {
        periksa()
    }

    fun periksa() {
        status = StatusSplash.Memeriksa
        viewModelScope.launch {
            status = when (val hasil = repositoryAirKu.cekSesi()) {
                is Hasil.Sukses -> StatusSplash.KeBeranda(hasil.data.user.role)
                is Hasil.Gagal -> if (hasil.kode in 400..499) StatusSplash.KeLogin else StatusSplash.GagalJaringan
            }
        }
    }
}