package com.example.a0222_airku.uicontroller.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0222_airku.modeldata.DataPesanan
import com.example.a0222_airku.modeldata.Hasil
import com.example.a0222_airku.modeldata.Konstanta
import com.example.a0222_airku.repository.RepositoryAirKu
import com.example.a0222_airku.uicontroller.route.ARG_ID
import kotlinx.coroutines.launch
import java.io.File

// Detail pesanan + aksi:
// Pelanggan batalkan saat Menunggu (REQ-PSN-06)
// Admin maju satu tahap + foto bukti saat Selesai (REQ-PSN-05, REQ-PSN-07), hapus (REQ-PSN-08)
class DetailPesananViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryAirKu: RepositoryAirKu,
) : ViewModel() {
    private val idPesanan: Int = checkNotNull(savedStateHandle[ARG_ID])

    var status by mutableStateOf<StatusMuat<DataPesanan>>(StatusMuat.Memuat)
        private set
    var fotoBukti by mutableStateOf<File?>(null)
        private set
    var errorFoto by mutableStateOf<Int?>(null)
        private set
    var sedangProses by mutableStateOf(false)
        private set
    var pesanAksi by mutableStateOf<PesanAksi?>(null)
        private set
    var sudahDihapus by mutableStateOf(false)
        private set

    fun muat() {
        viewModelScope.launch {
            status = StatusMuat.Memuat
            status = repositoryAirKu.detailPesanan(idPesanan).keStatusMuat()
        }
    }

    // Status berikutnya untuk admin, null bila sudah Selesai/Dibatalkan
    fun statusBerikutnya(sekarang: String): String? {
        val posisi = Konstanta.URUTAN_STATUS.indexOf(sekarang)
        return if (posisi in 0 until Konstanta.URUTAN_STATUS.lastIndex) Konstanta.URUTAN_STATUS[posisi + 1] else null
    }

    fun pilihFoto(file: File) {
        fotoBukti = file
        errorFoto = null
    }

    fun fotoGagal(@StringRes pesan: Int) {
        errorFoto = pesan
    }

    fun majukanStatus() {
        val pesanan = (status as? StatusMuat.Sukses)?.data ?: return
        val berikutnya = statusBerikutnya(pesanan.status) ?: return
        sedangProses = true
        viewModelScope.launch {
            // foto bukti hanya dikirim saat status menjadi Selesai (opsional)
            var namaFoto: String? = null
            val file = fotoBukti
            if (berikutnya == Konstanta.SELESAI && file != null) {
                when (val unggah = repositoryAirKu.uploadFoto(file)) {
                    is Hasil.Sukses -> namaFoto = unggah.data.namaFile
                    is Hasil.Gagal -> {
                        pesanAksi = PesanAksi(unggah.errors["foto"] ?: unggah.pesan, false)
                        sedangProses = false
                        return@launch
                    }
                }
            }
            val hasil = repositoryAirKu.ubahStatusPesanan(idPesanan, berikutnya, namaFoto)
            pesanAksi = hasil.kePesanAksi()
            if (hasil is Hasil.Sukses) {
                status = StatusMuat.Sukses(hasil.data)
                fotoBukti = null
            }
            sedangProses = false
        }
    }

    fun batalkan() {
        sedangProses = true
        viewModelScope.launch {
            val hasil = repositoryAirKu.ubahStatusPesanan(idPesanan, Konstanta.DIBATALKAN, null)
            pesanAksi = hasil.kePesanAksi()
            if (hasil is Hasil.Sukses) status = StatusMuat.Sukses(hasil.data)
            sedangProses = false
        }
    }

    fun hapus() {
        sedangProses = true
        viewModelScope.launch {
            val hasil = repositoryAirKu.hapusPesanan(idPesanan)
            pesanAksi = hasil.kePesanAksi()
            if (hasil is Hasil.Sukses) sudahDihapus = true
            sedangProses = false
        }
    }

    fun pesanAksiSelesai() {
        pesanAksi = null
    }
}