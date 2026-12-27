package com.example.a0222_airku.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0222_airku.modeldata.DataPesanan
import com.example.a0222_airku.repository.RepositoryAirKu
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Pesanan Saya (Pelanggan) dan Semua Pesanan (Admin):
// cari nama pelanggan/produk, filter status, filter tanggal (REQ-PSN-03, REQ-PSN-09)
class PesananViewModel(private val repositoryAirKu: RepositoryAirKu) : ViewModel() {
    var status by mutableStateOf<StatusMuat<List<DataPesanan>>>(StatusMuat.Memuat)
        private set
    var kataKunci by mutableStateOf("")
        private set
    var filterStatus by mutableStateOf<String?>(null)
        private set
    var tanggal by mutableStateOf<String?>(null) // YYYY-MM-DD
        private set

    private var jobCari: Job? = null

    fun muat() {
        viewModelScope.launch {
            status = StatusMuat.Memuat
            status = repositoryAirKu.daftarPesanan(kataKunci, filterStatus, tanggal).keStatusMuat()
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

    fun pilihTanggal(nilai: String?) {
        tanggal = nilai
        muat()
    }
}