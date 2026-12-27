package com.example.a0222_airku.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0222_airku.modeldata.DataUser
import com.example.a0222_airku.repository.RepositoryAirKu
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Kelola Pelanggan (Admin): daftar + cari nama/no. HP + filter status akun (REQ-PLG-02, REQ-PLG-05)
class PelangganViewModel(private val repositoryAirKu: RepositoryAirKu) : ViewModel() {
    var status by mutableStateOf<StatusMuat<List<DataUser>>>(StatusMuat.Memuat)
        private set
    var kataKunci by mutableStateOf("")
        private set
    var filterStatus by mutableStateOf<String?>(null)
        private set

    private var jobCari: Job? = null

    fun muat() {
        viewModelScope.launch {
            status = StatusMuat.Memuat
            status = repositoryAirKu.daftarPelanggan(kataKunci, filterStatus).keStatusMuat()
        }
    }

    fun ubahKataKunci(nilai: String) {
        kataKunci = nilai
        jobCari?.cancel()
        jobCari = viewModelScope.launch {
            delay(JEDA_CARI)
            muat()
        }
    }

    fun pilihStatus(nilai: String?) {
        filterStatus = nilai
        muat()
    }
}