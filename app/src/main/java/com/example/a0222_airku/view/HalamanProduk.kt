package com.example.a0222_airku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.example.a0222_airku.modeldata.DataProduk
import com.example.a0222_airku.modeldata.Konstanta
import com.example.a0222_airku.uicontroller.route.DestinasiBerandaPelanggan
import com.example.a0222_airku.uicontroller.route.DestinasiKelolaProduk
import com.example.a0222_airku.uicontroller.viewmodel.PenyediaViewModel
import com.example.a0222_airku.uicontroller.viewmodel.ProdukViewModel

// Beranda Pelanggan (daftar produk) dan Kelola Produk (Admin)
@Composable
fun HalamanProduk(
    isAdmin: Boolean,
    menu: List<ItemMenu>,
    onPilihMenu: (String) -> Unit,
    keDetail: (Int) -> Unit,
    keTambah: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProdukViewModel = viewModel(factory = PenyediaViewModel.Factory),
) {
    // dimuat ulang setiap kali halaman tampil (mis. setelah kembali dari form)
    LaunchedEffect(Unit) { viewModel.muat() }

    KerangkaMenu(
        destinasi = if (isAdmin) DestinasiKelolaProduk else DestinasiBerandaPelanggan,
        menu = menu,
        onPilihMenu = onPilihMenu,
        modifier = modifier,
        tombolTambah = if (isAdmin) keTambah else null,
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
            KolomCari(viewModel.kataKunci, viewModel::ubahKataKunci, stringResource(R.string.cari_produk))
            BarisFilter(
                opsi = opsiDenganSemua(Konstanta.JENIS_PRODUK.map { it to it }),
                terpilih = viewModel.jenis,
                onPilih = viewModel::pilihJenis,
            )
            if (isAdmin) {
                BarisFilter(opsi = opsiDenganSemua(opsiAktif()), terpilih = viewModel.filterStatus, onPilih = viewModel::pilihStatus)
            }

            KontenStatus(status = viewModel.status, onCobaLagi = viewModel::muat) { daftar ->
                if (daftar.isEmpty()) {
                    LayarKosong()
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sedang)),
                        contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.ruang_fab)),
                    ) {
                        items(daftar, key = { it.id }) { produk ->
                            KartuProduk(produk = produk, isAdmin = isAdmin, onClick = { keDetail(produk.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuProduk(produk: DataProduk, isAdmin: Boolean, onClick: () -> Unit) {
    KartuAirKu(onClick = onClick) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sedang)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FotoAirKu(namaFile = produk.foto, modifier = Modifier.size(dimensionResource(R.dimen.ukuran_foto_produk)))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_kecil)),
            ) {
                Text(text = produk.nama, style = MaterialTheme.typography.titleMedium)
                Text(text = produk.jenis, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = teksRupiah(produk.harga), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                Text(text = stringResource(R.string.info_stok, produk.stok), style = MaterialTheme.typography.bodySmall)
            }
            if (isAdmin) LabelStatus(teks = teksAktif(produk.status), warna = warnaStatus(produk.status))
        }
    }
}