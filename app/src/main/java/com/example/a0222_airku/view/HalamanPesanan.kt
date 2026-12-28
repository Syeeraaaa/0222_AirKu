package com.example.a0222_airku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.a0222_airku.modeldata.DataPesanan
import com.example.a0222_airku.modeldata.Konstanta
import com.example.a0222_airku.uicontroller.route.DestinasiBerandaAdmin
import com.example.a0222_airku.uicontroller.route.DestinasiPesananSaya
import com.example.a0222_airku.uicontroller.viewmodel.PenyediaViewModel
import com.example.a0222_airku.uicontroller.viewmodel.PesananViewModel

// Pesanan Saya (Pelanggan) dan Beranda Admin / Semua Pesanan
@Composable
fun HalamanPesanan(
    isAdmin: Boolean,
    menu: List<ItemMenu>,
    onPilihMenu: (String) -> Unit,
    keDetail: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PesananViewModel = viewModel(factory = PenyediaViewModel.Factory),
) {
    LaunchedEffect(Unit) { viewModel.muat() }

    KerangkaMenu(
        destinasi = if (isAdmin) DestinasiBerandaAdmin else DestinasiPesananSaya,
        menu = menu,
        onPilihMenu = onPilihMenu,
        modifier = modifier,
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
            KolomCari(
                nilai = viewModel.kataKunci,
                onNilaiBerubah = viewModel::ubahKataKunci,
                petunjuk = stringResource(if (isAdmin) R.string.cari_pesanan else R.string.cari_pesanan_saya),
            )
            BarisFilter(
                opsi = opsiDenganSemua(Konstanta.STATUS_PESANAN.map { it to it }),
                terpilih = viewModel.filterStatus,
                onPilih = viewModel::pilihStatus,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                FieldTanggal(
                    nilai = viewModel.tanggal,
                    label = stringResource(R.string.pilih_tanggal),
                    onPilih = viewModel::pilihTanggal,
                    modifier = Modifier.weight(1f),
                )
                if (viewModel.tanggal != null) {
                    IconButton(onClick = { viewModel.pilihTanggal(null) }) {
                        Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.hapus_tanggal))
                    }
                }
            }

            KontenStatus(status = viewModel.status, onCobaLagi = viewModel::muat) { daftar ->
                if (daftar.isEmpty()) {
                    LayarKosong()
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sedang)),
                        contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.padding_sedang)),
                    ) {
                        items(daftar, key = { it.id }) { pesanan ->
                            KartuPesanan(pesanan = pesanan, tampilPelanggan = isAdmin, onClick = { keDetail(pesanan.id) })
                        }
                    }
                }
            }
        }
    }
}

// Kartu ringkas pesanan, dipakai juga di Detail Pelanggan
@Composable
fun KartuPesanan(pesanan: DataPesanan, tampilPelanggan: Boolean, onClick: () -> Unit) {
    KartuAirKu(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = pesanan.produk?.nama.orEmpty(),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            LabelStatus(teks = pesanan.status, warna = warnaStatus(pesanan.status))
        }
        if (tampilPelanggan && pesanan.user != null) {
            Text(text = pesanan.user.nama, style = MaterialTheme.typography.bodyMedium)
        }
        Text(text = stringResource(R.string.info_jumlah, pesanan.jumlah), style = MaterialTheme.typography.bodySmall)
        Text(text = teksRupiah(pesanan.totalHarga), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
        Text(
            text = pesanan.tanggalPesan,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}