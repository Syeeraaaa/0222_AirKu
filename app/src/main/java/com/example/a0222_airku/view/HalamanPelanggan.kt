package com.example.a0222_airku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0222_airku.R
import com.example.a0222_airku.modeldata.DataUser
import com.example.a0222_airku.uicontroller.route.DestinasiKelolaPelanggan
import com.example.a0222_airku.uicontroller.viewmodel.PelangganViewModel
import com.example.a0222_airku.uicontroller.viewmodel.PenyediaViewModel

// Kelola Pelanggan (Admin): daftar, cari, filter status, tambah
@Composable
fun HalamanPelanggan(
    menu: List<ItemMenu>,
    onPilihMenu: (String) -> Unit,
    keDetail: (Int) -> Unit,
    keTambah: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PelangganViewModel = viewModel(factory = PenyediaViewModel.Factory),
) {
    LaunchedEffect(Unit) { viewModel.muat() }

    KerangkaMenu(
        destinasi = DestinasiKelolaPelanggan,
        menu = menu,
        onPilihMenu = onPilihMenu,
        modifier = modifier,
        tombolTambah = keTambah,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(
                    start = dimensionResource(R.dimen.padding_sedang),
                    end = dimensionResource(R.dimen.padding_sedang),
                    top = dimensionResource(R.dimen.padding_kecil),
                ),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sedang)),
        ) {
            KolomCari(viewModel.kataKunci, viewModel::ubahKataKunci, stringResource(R.string.cari_pelanggan))
            BarisFilter(opsi = opsiDenganSemua(opsiAktif()), terpilih = viewModel.filterStatus, onPilih = viewModel::pilihStatus)

            KontenStatus(status = viewModel.status, onCobaLagi = viewModel::muat) { daftar ->
                if (daftar.isEmpty()) {
                    LayarKosong()
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sedang)),
                        contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.ruang_fab)),
                    ) {
                        items(daftar, key = { it.id }) { pelanggan ->
                            KartuPelanggan(pelanggan = pelanggan, onClick = { keDetail(pelanggan.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuPelanggan(pelanggan: DataUser, onClick: () -> Unit) {
    KartuAirKu(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = pelanggan.nama, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            LabelStatus(teks = teksAktif(pelanggan.status), warna = warnaStatus(pelanggan.status))
        }
        Text(text = pelanggan.noHp, style = MaterialTheme.typography.bodyMedium)
        Text(text = pelanggan.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}