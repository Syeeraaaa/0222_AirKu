package com.example.a0222_airku.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0222_airku.modeldata.DataProduk
import com.example.a0222_airku.repository.RepositoryAirKu
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Daftar produk + pencarian nama + filter jenis (REQ-PRD-02, REQ-PRD-05).
// Dipakai Beranda Pelanggan dan Kelola Produk (Admin, bisa filter status).
class ProdukViewModel(private val repositoryAirKu: RepositoryAirKu) : ViewModel() {
    var status by mutableStateOf<StatusMuat<List<DataProduk>>>(StatusMuat.Memuat)
        private set
    var kataKunci by mutableStateOf("")
        private set
    var jenis by mutableStateOf<String?>(null)
        private set
    var filterStatus by mutableStateOf<String?>(null)
        private set

    private var jobCari: Job? = null

    fun muat() {
        viewModelScope.launch {
            status = StatusMuat.Memuat
            status = repositoryAirKu.daftarProduk(kataKunci, jenis, filterStatus).keStatusMuat()
        }
    }

    // tunggu sebentar setelah mengetik supaya tidak memanggil server tiap huruf
    fun ubahKataKunci(nilai: String) {
        kataKunci = nilai
        jobCari?.cancel()
        jobCari = viewModelScope.launch {
            delay(JEDA_CARI)
            muat()
        }
    }

    fun pilihJenis(nilai: String?) {
        jenis = nilai
        muat()
    }

    fun pilihStatus(nilai: String?) {
        filterStatus = nilai
        muat()
    }
}

// Jeda pencarian (milidetik), dipakai semua halaman daftar
const val JEDA_CARI = 400L