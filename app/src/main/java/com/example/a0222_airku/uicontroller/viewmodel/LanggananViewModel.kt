package com.example.a0222_airku.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0222_airku.modeldata.DataLangganan
import com.example.a0222_airku.modeldata.Hasil
import com.example.a0222_airku.repository.RepositoryAirKu
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Langganan Saya (Pelanggan) dan Daftar Langganan Pelanggan (Admin):
// cari nama produk, filter status, hapus, Pesan Sekarang (REQ-LGN-02, 04, 05, 06)
class LanggananViewModel(private val repositoryAirKu: RepositoryAirKu) : ViewModel() {
    var status by mutableStateOf<StatusMuat<List<DataLangganan>>>(StatusMuat.Memuat)
        private set
    var kataKunci by mutableStateOf("")
        private set
    var filterStatus by mutableStateOf<String?>(null)
        private set
    var sedangProses by mutableStateOf(false)
        private set
    var pesanAksi by mutableStateOf<PesanAksi?>(null)
        private set

    private var jobCari: Job? = null

    fun muat() {
        viewModelScope.launch {
            status = StatusMuat.Memuat
            status = repositoryAirKu.daftarLangganan(kataKunci, filterStatus).keStatusMuat()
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

    fun pesanSekarang(id: Int) {
        sedangProses = true
        viewModelScope.launch {
            val hasil = repositoryAirKu.pesanDariLangganan(id)
            pesanAksi = hasil.kePesanAksi()
            if (hasil is Hasil.Sukses) muat()
            sedangProses = false
        }
    }

    fun hapus(id: Int) {
        sedangProses = true
        viewModelScope.launch {
            val hasil = repositoryAirKu.hapusLangganan(id)
            pesanAksi = hasil.kePesanAksi()
            if (hasil is Hasil.Sukses) muat()
            sedangProses = false
        }
    }

    fun pesanAksiSelesai() {
        pesanAksi = null
    }
}