package com.example.a0222_airku.uicontroller.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0222_airku.R
import com.example.a0222_airku.modeldata.DataAlamat
import com.example.a0222_airku.modeldata.DataPesananRequest
import com.example.a0222_airku.modeldata.DataProduk
import com.example.a0222_airku.modeldata.Hasil
import com.example.a0222_airku.repository.RepositoryAirKu
import com.example.a0222_airku.uicontroller.route.ARG_ID
import kotlinx.coroutines.launch

// Form pesanan di halaman detail produk (REQ-PSN-01, REQ-PSN-02)
data class UiStatePesanProduk(
    val jumlah: String = "1",
    val catatan: String = "",
    val daftarAlamat: List<DataAlamat> = emptyList(),
    val alamatId: Int? = null,
    @StringRes val errorJumlah: Int? = null,
    val sisaStok: Int? = null, // terisi bila jumlah melebihi stok
    @StringRes val errorAlamat: Int? = null,
    val errorServer: Map<String, String> = emptyMap(),
    val pesanGagal: String? = null,
    val gagalJaringan: Boolean = false,
    val sedangMemuat: Boolean = false,
    val pesananBaruId: Int? = null,
)

class DetailProdukViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryAirKu: RepositoryAirKu,
) : ViewModel() {
    private val idProduk: Int = checkNotNull(savedStateHandle[ARG_ID])

    var status by mutableStateOf<StatusMuat<DataProduk>>(StatusMuat.Memuat)
        private set
    var form by mutableStateOf(UiStatePesanProduk())
        private set
    var pesanAksi by mutableStateOf<PesanAksi?>(null)
        private set
    var sudahDihapus by mutableStateOf(false)
        private set

    // Pelanggan juga memuat alamatnya; alamat utama dipilih otomatis
    fun muat(isAdmin: Boolean) {
        viewModelScope.launch {
            status = StatusMuat.Memuat
            status = repositoryAirKu.detailProduk(idProduk).keStatusMuat()
            if (!isAdmin) {
                val hasil = repositoryAirKu.daftarAlamat()
                if (hasil is Hasil.Sukses) {
                    val pilihan = form.alamatId ?: (hasil.data.firstOrNull { it.isUtama } ?: hasil.data.firstOrNull())?.id
                    form = form.copy(daftarAlamat = hasil.data, alamatId = pilihan)
                }
            }
        }
    }

    private fun bersihkan(s: UiStatePesanProduk) = s.copy(errorServer = emptyMap(), pesanGagal = null, gagalJaringan = false)

    fun ubahJumlah(nilai: String) { form = bersihkan(form).copy(jumlah = nilai, errorJumlah = null, sisaStok = null) }
    fun ubahCatatan(nilai: String) { form = bersihkan(form).copy(catatan = nilai) }
    fun pilihAlamat(id: Int) { form = bersihkan(form).copy(alamatId = id, errorAlamat = null) }

    // total = harga x jumlah (dihitung otomatis)
    fun total(harga: Int): Int = harga * (form.jumlah.trim().toIntOrNull()?.coerceAtLeast(0) ?: 0)

    fun pesan() {
        val produk = (status as? StatusMuat.Sukses)?.data ?: return
        val errorJumlah = PesanError.angka(form.jumlah, 1, R.string.error_jumlah_wajib, R.string.error_jumlah_min)
        val jumlah = form.jumlah.trim().toIntOrNull() ?: 0
        val sisaStok = if (errorJumlah == null && jumlah > produk.stok) produk.stok else null
        val errorAlamat = PesanError.pilih(form.alamatId, R.string.error_alamat_pilih)
        if (errorJumlah != null || sisaStok != null || errorAlamat != null) {
            form = form.copy(errorJumlah = errorJumlah, sisaStok = sisaStok, errorAlamat = errorAlamat)
            return
        }

        form = form.copy(sedangMemuat = true, pesanGagal = null, gagalJaringan = false)
        viewModelScope.launch {
            val data = DataPesananRequest(
                produkId = produk.id,
                jumlah = jumlah,
                alamatId = form.alamatId,
                catatan = form.catatan.trim().ifEmpty { null },
            )
            form = when (val hasil = repositoryAirKu.buatPesanan(data)) {
                is Hasil.Sukses -> form.copy(sedangMemuat = false, pesananBaruId = hasil.data.id)
                is Hasil.Gagal -> form.copy(
                    sedangMemuat = false,
                    errorServer = hasil.errors,
                    pesanGagal = if (hasil.errors.isEmpty()) hasil.pesan else null,
                    gagalJaringan = hasil.pesan == null,
                )
            }
        }
    }

    fun navigasiSelesai() {
        form = form.copy(pesananBaruId = null)
    }

    // Admin: hapus produk (atau dinonaktifkan oleh backend bila sudah dipakai) - REQ-PRD-04
    fun hapus() {
        viewModelScope.launch {
            val hasil = repositoryAirKu.hapusProduk(idProduk)
            pesanAksi = hasil.kePesanAksi()
            if (hasil is Hasil.Sukses) sudahDihapus = true
        }
    }

    fun pesanAksiSelesai() {
        pesanAksi = null
    }
}