package com.example.a0222_airku.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0222_airku.modeldata.DataAlamat
import com.example.a0222_airku.modeldata.DataAlamatRequest
import com.example.a0222_airku.modeldata.Hasil
import com.example.a0222_airku.repository.RepositoryAirKu
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Alamat Saya: daftar, cari, hapus, jadikan utama (REQ-ALM-02..05)
class AlamatViewModel(private val repositoryAirKu: RepositoryAirKu) : ViewModel() {
    var status by mutableStateOf<StatusMuat<List<DataAlamat>>>(StatusMuat.Memuat)
        private set
    var kataKunci by mutableStateOf("")
        private set
    var pesanAksi by mutableStateOf<PesanAksi?>(null)
        private set

    private var jobCari: Job? = null

    fun muat() {
        viewModelScope.launch {
            status = StatusMuat.Memuat
            status = repositoryAirKu.daftarAlamat(kataKunci).keStatusMuat()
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

    // Ditolak backend bila alamat dipakai pesanan atau langganan (pesannya ditampilkan)
    fun hapus(id: Int) {
        viewModelScope.launch {
            val hasil = repositoryAirKu.hapusAlamat(id)
            pesanAksi = hasil.kePesanAksi()
            if (hasil is Hasil.Sukses) muat()
        }
    }

    fun jadikanUtama(alamat: DataAlamat) {
        viewModelScope.launch {
            val data = DataAlamatRequest(alamat.label, alamat.alamatLengkap, alamat.catatan.orEmpty(), isUtama = true)
            val hasil = repositoryAirKu.ubahAlamat(alamat.id, data)
            pesanAksi = hasil.kePesanAksi()
            if (hasil is Hasil.Sukses) muat()
        }
    }

    fun pesanAksiSelesai() {
        pesanAksi = null
    }
}