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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0222_airku.R
import com.example.a0222_airku.modeldata.DataAlamat
import com.example.a0222_airku.uicontroller.route.DestinasiAlamatSaya
import com.example.a0222_airku.uicontroller.viewmodel.AlamatViewModel
import com.example.a0222_airku.uicontroller.viewmodel.PenyediaViewModel

// Alamat Saya (Pelanggan): daftar, cari, tambah, ubah, hapus, jadikan utama
@Composable
fun HalamanAlamat(
    menu: List<ItemMenu>,
    onPilihMenu: (String) -> Unit,
    keTambah: () -> Unit,
    keUbah: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AlamatViewModel = viewModel(factory = PenyediaViewModel.Factory),
) {
    var alamatDihapus by remember { mutableStateOf<DataAlamat?>(null) }

    LaunchedEffect(Unit) { viewModel.muat() }
    TampilkanPesanAksi(viewModel.pesanAksi, viewModel::pesanAksiSelesai)

    KerangkaMenu(
        destinasi = DestinasiAlamatSaya,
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
            KolomCari(viewModel.kataKunci, viewModel::ubahKataKunci, stringResource(R.string.cari_alamat))

            KontenStatus(status = viewModel.status, onCobaLagi = viewModel::muat) { daftar ->
                if (daftar.isEmpty()) {
                    LayarKosong()
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sedang)),
                        contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.ruang_fab)),
                    ) {
                        items(daftar, key = { it.id }) { alamat ->
                            KartuAlamat(
                                alamat = alamat,
                                onUbah = { keUbah(alamat.id) },
                                onHapus = { alamatDihapus = alamat },
                                onJadikanUtama = { viewModel.jadikanUtama(alamat) },
                            )
                        }
                    }
                }
            }
        }
    }

    alamatDihapus?.let { alamat ->
        DialogKonfirmasi(
            judul = stringResource(R.string.hapus_alamat_judul),
            pesan = stringResource(R.string.hapus_alamat_pesan),
            onYa = {
                alamatDihapus = null
                viewModel.hapus(alamat.id)
            },
            onBatal = { alamatDihapus = null },
        )
    }
}

// Kartu alamat. Tombol aksi hanya tampil bila fungsinya diberikan (Detail Pelanggan hanya melihat).
@Composable
fun KartuAlamat(
    alamat: DataAlamat,
    onUbah: (() -> Unit)? = null,
    onHapus: (() -> Unit)? = null,
    onJadikanUtama: (() -> Unit)? = null,
) {
    KartuAirKu(onClick = onUbah) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = alamat.label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            if (alamat.isUtama) {
                LabelStatus(teks = stringResource(R.string.alamat_utama), warna = colorResource(R.color.biru_utama))
            }
        }
        Text(text = alamat.alamatLengkap, style = MaterialTheme.typography.bodyMedium)
        if (!alamat.catatan.isNullOrBlank()) {
            Text(text = alamat.catatan, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (onUbah != null || onHapus != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_kecil))) {
                if (onUbah != null) TextButton(onClick = onUbah) { Text(stringResource(R.string.tombol_ubah)) }
                if (onHapus != null) {
                    TextButton(onClick = onHapus) {
                        Text(stringResource(R.string.tombol_hapus), color = MaterialTheme.colorScheme.error)
                    }
                }
                if (onJadikanUtama != null && !alamat.isUtama) {
                    TextButton(onClick = onJadikanUtama) { Text(stringResource(R.string.tombol_jadikan_utama)) }
                }
            }
        }
    }
}