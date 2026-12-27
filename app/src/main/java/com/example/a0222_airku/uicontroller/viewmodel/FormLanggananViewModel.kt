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
import com.example.a0222_airku.modeldata.DataLanggananRequest
import com.example.a0222_airku.modeldata.DataProduk
import com.example.a0222_airku.modeldata.Hasil
import com.example.a0222_airku.modeldata.Konstanta
import com.example.a0222_airku.repository.RepositoryAirKu
import com.example.a0222_airku.uicontroller.route.ARG_ID
import kotlinx.coroutines.launch

data class UiStateFormLangganan(
    val daftarProduk: List<DataProduk> = emptyList(),
    val daftarAlamat: List<DataAlamat> = emptyList(),
    val produkId: Int? = null,
    val alamatId: Int? = null,
    val namaProduk: String = "", // mode ubah: hanya ditampilkan
    val labelAlamat: String = "", // mode ubah: hanya ditampilkan
    val jumlah: String = "1",
    val frekuensi: String? = null,
    val hari: String? = null,
    val tanggalMulai: String = hariIniIso(),
    val status: String = Konstanta.LANGGANAN_AKTIF,
    @StringRes val errorProduk: Int? = null,
    @StringRes val errorAlamat: Int? = null,
    @StringRes val errorJumlah: Int? = null,
    @StringRes val errorFrekuensi: Int? = null,
    @StringRes val errorHari: Int? = null,
    @StringRes val errorTanggal: Int? = null,
    val errorServer: Map<String, String> = emptyMap(),
    val pesanGagal: String? = null,
    val gagalJaringan: Boolean = false,
    val sedangMemuat: Boolean = false,
    val berhasil: Boolean = false,
)

// Tambah langganan (tanpa id) dan ubah langganan (dengan id) - REQ-LGN-01, REQ-LGN-03.
// Saat ubah, backend hanya menerima jumlah, jadwal, tanggal mulai, dan status.
class FormLanggananViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryAirKu: RepositoryAirKu,
) : ViewModel() {
    private val idLangganan: Int? = savedStateHandle[ARG_ID]
    val modeUbah: Boolean get() = idLangganan != null

    var uiState by mutableStateOf(UiStateFormLangganan())
        private set
    var statusMuat by mutableStateOf<StatusMuat<Unit>>(StatusMuat.Memuat)
        private set

    init {
        muatData()
    }

    fun muatData() {
        viewModelScope.launch {
            statusMuat = StatusMuat.Memuat
            val id = idLangganan
            statusMuat = if (id == null) muatPilihan() else muatLangganan(id)
        }
    }

    // Mode tambah: daftar produk dan alamat untuk dipilih, alamat utama terpilih otomatis
    private suspend fun muatPilihan(): StatusMuat<Unit> {
        val daftarProduk = when (val produk = repositoryAirKu.daftarProduk(null, null, null)) {
            is Hasil.Sukses -> produk.data
            is Hasil.Gagal -> return StatusMuat.Gagal(produk.pesan)
        }
        val daftarAlamat = when (val alamat = repositoryAirKu.daftarAlamat()) {
            is Hasil.Sukses -> alamat.data
            is Hasil.Gagal -> return StatusMuat.Gagal(alamat.pesan)
        }
        uiState = uiState.copy(
            daftarProduk = daftarProduk,
            daftarAlamat = daftarAlamat,
            alamatId = uiState.alamatId ?: (daftarAlamat.firstOrNull { it.isUtama } ?: daftarAlamat.firstOrNull())?.id,
        )
        return StatusMuat.Sukses(Unit)
    }

    // Mode ubah: isi form dari data langganan
    private suspend fun muatLangganan(id: Int): StatusMuat<Unit> =
        when (val hasil = repositoryAirKu.cariLangganan(id)) {
            is Hasil.Gagal -> StatusMuat.Gagal(hasil.pesan)
            is Hasil.Sukses -> {
                val l = hasil.data
                if (l == null) {
                    StatusMuat.TidakDitemukan
                } else {
                    uiState = uiState.copy(
                        produkId = l.produkId,
                        alamatId = l.alamatId,
                        namaProduk = l.produk?.nama.orEmpty(),
                        labelAlamat = l.alamat?.label.orEmpty(),
                        jumlah = l.jumlah.toString(),
                        frekuensi = l.frekuensi,
                        hari = l.hari,
                        tanggalMulai = l.tanggalMulai,
                        status = l.status,
                    )
                    StatusMuat.Sukses(Unit)
                }
            }
        }

    private fun bersihkan(s: UiStateFormLangganan) = s.copy(errorServer = emptyMap(), pesanGagal = null, gagalJaringan = false)

    fun pilihProduk(id: Int) { uiState = bersihkan(uiState).copy(produkId = id, errorProduk = null) }
    fun pilihAlamat(id: Int) { uiState = bersihkan(uiState).copy(alamatId = id, errorAlamat = null) }
    fun ubahJumlah(nilai: String) { uiState = bersihkan(uiState).copy(jumlah = nilai, errorJumlah = null) }
    fun pilihHari(nilai: String) { uiState = bersihkan(uiState).copy(hari = nilai, errorHari = null) }
    fun pilihTanggal(nilai: String) { uiState = bersihkan(uiState).copy(tanggalMulai = nilai, errorTanggal = null) }
    fun pilihStatus(nilai: String) { uiState = bersihkan(uiState).copy(status = nilai) }

    // hari hanya dipakai untuk mingguan; harian -> hari dikosongkan
    fun pilihFrekuensi(nilai: String) {
        uiState = bersihkan(uiState).copy(
            frekuensi = nilai,
            hari = if (nilai == Konstanta.HARIAN) null else uiState.hari,
            errorFrekuensi = null,
            errorHari = null,
        )
    }

    fun simpan() {
        val s = uiState
        val errorProduk = if (modeUbah) null else PesanError.pilih(s.produkId, R.string.error_produk_pilih)
        val errorAlamat = if (modeUbah) null else PesanError.pilih(s.alamatId, R.string.error_alamat_pilih)
        val errorJumlah = PesanError.angka(s.jumlah, 1, R.string.error_jumlah_wajib, R.string.error_jumlah_min)
        val errorFrekuensi = PesanError.pilih(s.frekuensi, R.string.error_frekuensi_wajib)
        val errorHari = if (s.frekuensi == Konstanta.MINGGUAN) PesanError.pilih(s.hari, R.string.error_hari_wajib) else null
        val errorTanggal = PesanError.wajib(s.tanggalMulai, R.string.error_tanggal_mulai_wajib)
        if (listOf(errorProduk, errorAlamat, errorJumlah, errorFrekuensi, errorHari, errorTanggal).any { it != null }) {
            uiState = s.copy(
                errorProduk = errorProduk, errorAlamat = errorAlamat, errorJumlah = errorJumlah,
                errorFrekuensi = errorFrekuensi, errorHari = errorHari, errorTanggal = errorTanggal,
            )
            return
        }

        uiState = s.copy(sedangMemuat = true, pesanGagal = null, gagalJaringan = false)
        viewModelScope.launch {
            val hari = if (s.frekuensi == Konstanta.MINGGUAN) s.hari else null
            val id = idLangganan
            val hasil = if (id == null) {
                repositoryAirKu.tambahLangganan(
                    DataLanggananRequest(
                        produkId = s.produkId, jumlah = s.jumlah.trim().toInt(), alamatId = s.alamatId,
                        frekuensi = s.frekuensi, hari = hari, tanggalMulai = s.tanggalMulai,
                    ),
                )
            } else {
                repositoryAirKu.ubahLangganan(
                    id,
                    DataLanggananRequest(
                        jumlah = s.jumlah.trim().toInt(), frekuensi = s.frekuensi, hari = hari,
                        tanggalMulai = s.tanggalMulai, status = s.status,
                    ),
                )
            }
            uiState = when (hasil) {
                is Hasil.Sukses -> uiState.copy(sedangMemuat = false, berhasil = true)
                is Hasil.Gagal -> uiState.copy(
                    sedangMemuat = false,
                    errorServer = hasil.errors,
                    pesanGagal = if (hasil.errors.isEmpty()) hasil.pesan else null,
                    gagalJaringan = hasil.pesan == null,
                )
            }
        }
    }
}