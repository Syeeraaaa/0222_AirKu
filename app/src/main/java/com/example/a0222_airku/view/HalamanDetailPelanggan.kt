package com.example.a0222_airku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0222_airku.R
import com.example.a0222_airku.uicontroller.route.DestinasiDetailPelanggan
import com.example.a0222_airku.uicontroller.viewmodel.DetailPelangganViewModel
import com.example.a0222_airku.uicontroller.viewmodel.PenyediaViewModel

// Detail pelanggan (Admin): data diri, alamat, riwayat pesanan, ubah, hapus
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDetailPelanggan(
    navigateUp: () -> Unit,
    keUbah: (Int) -> Unit,
    keDetailPesanan: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailPelangganViewModel = viewModel(factory = PenyediaViewModel.Factory),
) {
    var tampilDialogHapus by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.muat() }
    LaunchedEffect(viewModel.sudahDihapus) { if (viewModel.sudahDihapus) navigateUp() }
    TampilkanPesanAksi(viewModel.pesanAksi, viewModel::pesanAksiSelesai)

    Scaffold(
        modifier = modifier,
        topBar = {
            AirKuTopAppBar(judul = stringResource(DestinasiDetailPelanggan.titleRes), bisaKembali = true, navigateUp = navigateUp)
        },
    ) { innerPadding ->
        KontenStatus(status = viewModel.status, onCobaLagi = viewModel::muat, modifier = Modifier.padding(innerPadding)) { pelanggan ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.padding_besar)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sedang)),
            ) {
                KartuAirKu {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = pelanggan.nama, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                        LabelStatus(teks = teksAktif(pelanggan.status), warna = warnaStatus(pelanggan.status))
                    }
                    BarisInfo(label = stringResource(R.string.label_email), nilai = pelanggan.email)
                    BarisInfo(label = stringResource(R.string.label_no_hp), nilai = pelanggan.noHp)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sedang))) {
                    TombolUtama(
                        teks = stringResource(R.string.tombol_ubah),
                        onClick = { keUbah(pelanggan.id) },
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedButton(
                        onClick = { tampilDialogHapus = true },
                        modifier = Modifier.weight(1f).height(dimensionResource(R.dimen.tinggi_tombol)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) { Text(stringResource(R.string.tombol_hapus)) }
                }

                // Admin dapat melihat alamat semua pelanggan (REQ-ALM-02)
                Text(text = stringResource(R.string.label_daftar_alamat), style = MaterialTheme.typography.titleMedium)
                if (pelanggan.alamat.isEmpty()) {
                    Text(text = stringResource(R.string.data_kosong), color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    pelanggan.alamat.forEach { KartuAlamat(alamat = it) }
                }

                Text(text = stringResource(R.string.label_riwayat_pesanan), style = MaterialTheme.typography.titleMedium)
                if (pelanggan.pesanan.isEmpty()) {
                    Text(text = stringResource(R.string.data_kosong), color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    pelanggan.pesanan.forEach { pesanan ->
                        KartuPesanan(pesanan = pesanan, tampilPelanggan = false, onClick = { keDetailPesanan(pesanan.id) })
                    }
                }
            }
        }
    }

    if (tampilDialogHapus) {
        DialogKonfirmasi(
            judul = stringResource(R.string.hapus_pelanggan_judul),
            pesan = stringResource(R.string.hapus_pelanggan_pesan),
            onYa = {
                tampilDialogHapus = false
                viewModel.hapus()
            },
            onBatal = { tampilDialogHapus = false },
        )
    }
}