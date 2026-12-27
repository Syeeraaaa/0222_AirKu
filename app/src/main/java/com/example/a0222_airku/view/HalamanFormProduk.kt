package com.example.a0222_airku.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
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
import com.example.a0222_airku.uicontroller.route.DestinasiTambahProduk
import com.example.a0222_airku.uicontroller.route.DestinasiUbahProduk
import com.example.a0222_airku.uicontroller.viewmodel.FormProdukViewModel
import com.example.a0222_airku.uicontroller.viewmodel.PenyediaViewModel

// Form tambah / ubah produk (Admin) + foto produk
@Composable
fun HalamanFormProduk(
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FormProdukViewModel = viewModel(factory = PenyediaViewModel.Factory),
) {
    val ui = viewModel.uiState
    val context = LocalContext.current
    val judul = if (viewModel.modeUbah) DestinasiUbahProduk.titleRes else DestinasiTambahProduk.titleRes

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
                FieldTeks(
                    nilai = ui.nama,
                    onNilaiBerubah = viewModel::ubahNama,
                    label = stringResource(R.string.label_nama_produk),
                    pesanError = pesanField(ui.errorNama, ui.errorServer["nama"]),
                )
                PilihanDropdown(
                    label = stringResource(R.string.label_jenis),
                    opsi = Konstanta.JENIS_PRODUK,
                    terpilih = ui.jenis,
                    onPilih = { indeks -> viewModel.pilihJenis(Konstanta.JENIS_PRODUK[indeks]) },
                    pesanError = pesanField(ui.errorJenis, ui.errorServer["jenis"]),
                )
                FieldTeks(
                    nilai = ui.deskripsi,
                    onNilaiBerubah = viewModel::ubahDeskripsi,
                    label = stringResource(R.string.label_deskripsi),
                    pesanError = ui.errorServer["deskripsi"],
                    singleLine = false,
                )
                FieldTeks(
                    nilai = ui.harga,
                    onNilaiBerubah = viewModel::ubahHarga,
                    label = stringResource(R.string.label_harga),
                    pesanError = pesanField(ui.errorHarga, ui.errorServer["harga"]),
                    keyboardType = KeyboardType.Number,
                )
                FieldTeks(
                    nilai = ui.stok,
                    onNilaiBerubah = viewModel::ubahStok,
                    label = stringResource(R.string.label_stok),
                    pesanError = pesanField(ui.errorStok, ui.errorServer["stok"]),
                    keyboardType = KeyboardType.Number,
                )

                // aktifkan / nonaktifkan produk hanya saat ubah (REQ-PRD-03)
                if (viewModel.modeUbah) {
                    Text(text = stringResource(R.string.label_status_produk), style = MaterialTheme.typography.labelLarge)
                    BarisFilter(
                        opsi = opsiAktif(),
                        terpilih = ui.status,
                        onPilih = { nilai -> nilai?.let(viewModel::pilihStatus) },
                    )
                }

                PemilihFoto(
                    judul = stringResource(R.string.label_foto_produk),
                    fileLokal = ui.fotoBaru,
                    fotoServer = ui.fotoLama,
                    onFotoDipilih = viewModel::pilihFoto,
                    onGagal = viewModel::fotoGagal,
                    pesanError = pesanField(ui.errorFoto, ui.errorServer["foto"]),
                )

                TeksPesanGagal(pesan = ui.pesanGagal, gagalJaringan = ui.gagalJaringan)
                TombolUtama(teks = stringResource(R.string.tombol_simpan), onClick = viewModel::simpan, sedangMemuat = ui.sedangMemuat)
            }
        }
    }
}