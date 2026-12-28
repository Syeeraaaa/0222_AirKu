package com.example.a0222_airku.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0222_airku.R
import com.example.a0222_airku.modeldata.Konstanta
import com.example.a0222_airku.uicontroller.route.DestinasiTambahLangganan
import com.example.a0222_airku.uicontroller.route.DestinasiUbahLangganan
import com.example.a0222_airku.uicontroller.viewmodel.FormLanggananViewModel
import com.example.a0222_airku.uicontroller.viewmodel.PenyediaViewModel

// Form tambah / ubah langganan (Pelanggan)
@Composable
fun HalamanFormLangganan(
    navigateUp: () -> Unit,
    keAlamat: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FormLanggananViewModel = viewModel(factory = PenyediaViewModel.Factory),
) {
    val ui = viewModel.uiState
    val context = LocalContext.current
    val judul = if (viewModel.modeUbah) DestinasiUbahLangganan.titleRes else DestinasiTambahLangganan.titleRes
    val teksFrekuensi = listOf(stringResource(R.string.frekuensi_harian), stringResource(R.string.frekuensi_mingguan))

    LaunchedEffect(ui.berhasil) {
        if (ui.berhasil) {
            Toast.makeText(context, context.getString(R.string.data_tersimpan), Toast.LENGTH_SHORT).show()
            navigateUp()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = { AirKuTopAppBar(judul = stringResource(judul), bisaKembali = true, navigateUp = navigateUp) },
    ) { innerPadding ->
        KontenStatus(status = viewModel.statusMuat, onCobaLagi = viewModel::muatData, modifier = Modifier.padding(innerPadding)) {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.padding_besar)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sedang)),
            ) {
                if (viewModel.modeUbah) {
                    // produk dan alamat tidak bisa diubah (backend hanya menerima jumlah, jadwal, status)
                    FieldTeks(nilai = ui.namaProduk, onNilaiBerubah = {}, label = stringResource(R.string.label_produk), enabled = false)
                    FieldTeks(nilai = ui.labelAlamat, onNilaiBerubah = {}, label = stringResource(R.string.label_alamat), enabled = false)
                    Text(
                        text = stringResource(R.string.info_produk_alamat_tetap),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    PilihanDropdown(
                        label = stringResource(R.string.label_produk),
                        opsi = ui.daftarProduk.map { it.nama },
                        terpilih = ui.daftarProduk.find { it.id == ui.produkId }?.nama,
                        onPilih = { indeks -> viewModel.pilihProduk(ui.daftarProduk[indeks].id) },
                        pesanError = pesanField(ui.errorProduk, ui.errorServer["produk_id"]),
                    )
                    if (ui.daftarAlamat.isEmpty()) {
                        Text(text = stringResource(R.string.belum_ada_alamat), color = MaterialTheme.colorScheme.error)
                        OutlinedButton(onClick = keAlamat) { Text(stringResource(R.string.tombol_ke_alamat)) }
                    } else {
                        PilihanDropdown(
                            label = stringResource(R.string.label_alamat_pengantaran),
                            opsi = ui.daftarAlamat.map { it.label },
                            terpilih = ui.daftarAlamat.find { it.id == ui.alamatId }?.label,
                            onPilih = { indeks -> viewModel.pilihAlamat(ui.daftarAlamat[indeks].id) },
                            pesanError = pesanField(ui.errorAlamat, ui.errorServer["alamat_id"]),
                        )
                    }
                }

                FieldTeks(
                    nilai = ui.jumlah,
                    onNilaiBerubah = viewModel::ubahJumlah,
                    label = stringResource(R.string.label_jumlah),
                    pesanError = pesanField(ui.errorJumlah, ui.errorServer["jumlah"]),
                    keyboardType = KeyboardType.Number,
                )
                PilihanDropdown(
                    label = stringResource(R.string.label_frekuensi),
                    opsi = teksFrekuensi,
                    terpilih = ui.frekuensi?.let { teksFrekuensi[Konstanta.FREKUENSI.indexOf(it)] },
                    onPilih = { indeks -> viewModel.pilihFrekuensi(Konstanta.FREKUENSI[indeks]) },
                    pesanError = pesanField(ui.errorFrekuensi, ui.errorServer["frekuensi"]),
                )
                // hari hanya untuk langganan mingguan
                if (ui.frekuensi == Konstanta.MINGGUAN) {
                    PilihanDropdown(
                        label = stringResource(R.string.label_hari),
                        opsi = Konstanta.HARI,
                        terpilih = ui.hari,
                        onPilih = { indeks -> viewModel.pilihHari(Konstanta.HARI[indeks]) },
                        pesanError = pesanField(ui.errorHari, ui.errorServer["hari"]),
                    )
                }
                FieldTanggal(
                    nilai = ui.tanggalMulai,
                    label = stringResource(R.string.label_tanggal_mulai),
                    onPilih = viewModel::pilihTanggal,
                    pesanError = pesanField(ui.errorTanggal, ui.errorServer["tanggal_mulai"]),
                )

                // ubah status Aktif / Jeda / Berhenti (REQ-LGN-03)
                if (viewModel.modeUbah) {
                    Text(text = stringResource(R.string.label_status_langganan), style = MaterialTheme.typography.labelLarge)
                    BarisFilter(
                        opsi = Konstanta.STATUS_LANGGANAN.map { it to it },
                        terpilih = ui.status,
                        onPilih = { nilai -> nilai?.let(viewModel::pilihStatus) },
                    )
                }

                TeksPesanGagal(pesan = ui.pesanGagal, gagalJaringan = ui.gagalJaringan)
                TombolUtama(teks = stringResource(R.string.tombol_simpan), onClick = viewModel::simpan, sedangMemuat = ui.sedangMemuat)
            }
        }
    }
}