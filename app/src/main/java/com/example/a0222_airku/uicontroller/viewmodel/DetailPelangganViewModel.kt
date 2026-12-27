package com.example.a0222_airku.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0222_airku.modeldata.DataDetailPelanggan
import com.example.a0222_airku.modeldata.Hasil
import com.example.a0222_airku.repository.RepositoryAirKu
import com.example.a0222_airku.uicontroller.route.ARG_ID
import kotlinx.coroutines.launch

// Detail pelanggan: data diri, alamat, riwayat pesanan, dan hapus (REQ-PLG-02, REQ-PLG-04)
class DetailPelangganViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryAirKu: RepositoryAirKu,
) : ViewModel() {
    private val idPelanggan: Int = checkNotNull(savedStateHandle[ARG_ID])

    var status by mutableStateOf<StatusMuat<DataDetailPelanggan>>(StatusMuat.Memuat)
        private set
    var pesanAksi by mutableStateOf<PesanAksi?>(null)
        private set
    var sudahDihapus by mutableStateOf(false)
        private set

    fun muat() {
        viewModelScope.launch {
            status = StatusMuat.Memuat
            status = repositoryAirKu.detailPelanggan(idPelanggan).keStatusMuat()
        }
    }

    // Backend menghapus pelanggan, atau menonaktifkan bila sudah punya pesanan
    fun hapus() {
        viewModelScope.launch {
            val hasil = repositoryAirKu.hapusPelanggan(idPelanggan)
            pesanAksi = hasil.kePesanAksi()
            if (hasil is Hasil.Sukses) sudahDihapus = true
        }
    }

    fun pesanAksiSelesai() {
        pesanAksi = null
    }
}