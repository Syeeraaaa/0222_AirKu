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
import com.example.a0222_airku.modeldata.DataLangganan
import com.example.a0222_airku.modeldata.Konstanta
import com.example.a0222_airku.uicontroller.route.DestinasiLanggananAdmin
import com.example.a0222_airku.uicontroller.route.DestinasiLanggananSaya
import com.example.a0222_airku.uicontroller.viewmodel.LanggananViewModel
import com.example.a0222_airku.uicontroller.viewmodel.PenyediaViewModel

// Langganan Saya (Pelanggan) dan Daftar Langganan Pelanggan (Admin, hanya melihat)
@Composable
fun HalamanLangganan(
    isAdmin: Boolean,
    menu: List<ItemMenu>,
    onPilihMenu: (String) -> Unit,
    keTambah: () -> Unit,
    keUbah: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LanggananViewModel = viewModel(factory = PenyediaViewModel.Factory),
) {
    var langgananDihapus by remember { mutableStateOf<DataLangganan?>(null) }

    LaunchedEffect(Unit) { viewModel.muat() }
    TampilkanPesanAksi(viewModel.pesanAksi, viewModel::pesanAksiSelesai)

    KerangkaMenu(
        destinasi = if (isAdmin) DestinasiLanggananAdmin else DestinasiLanggananSaya,
        menu = menu,
        onPilihMenu = onPilihMenu,
        modifier = modifier,
        tombolTambah = if (isAdmin) null else keTambah,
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
            KolomCari(viewModel.kataKunci, viewModel::ubahKataKunci, stringResource(R.string.cari_langganan))
            BarisFilter(
                opsi = opsiDenganSemua(Konstanta.STATUS_LANGGANAN.map { it to it }),
                terpilih = viewModel.filterStatus,
                onPilih = viewModel::pilihStatus,
            )

            KontenStatus(status = viewModel.status, onCobaLagi = viewModel::muat) { daftar ->
                if (daftar.isEmpty()) {
                    LayarKosong()
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sedang)),
                        contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.ruang_fab)),
                    ) {
                        items(daftar, key = { it.id }) { langganan ->
                            KartuLangganan(
                                langganan = langganan,
                                isAdmin = isAdmin,
                                sedangProses = viewModel.sedangProses,
                                onPesanSekarang = { viewModel.pesanSekarang(langganan.id) },
                                onUbah = { keUbah(langganan.id) },
                                onHapus = { langgananDihapus = langganan },
                            )
                        }
                    }
                }
            }
        }
    }

    langgananDihapus?.let { langganan ->
        DialogKonfirmasi(
            judul = stringResource(R.string.hapus_langganan_judul),
            pesan = stringResource(R.string.hapus_langganan_pesan),
            onYa = {
                langgananDihapus = null
                viewModel.hapus(langganan.id)
            },
            onBatal = { langgananDihapus = null },
        )
    }
}

@Composable
private fun KartuLangganan(
    langganan: DataLangganan,
    isAdmin: Boolean,
    sedangProses: Boolean,
    onPesanSekarang: () -> Unit,
    onUbah: () -> Unit,
    onHapus: () -> Unit,
) {
    KartuAirKu(onClick = if (isAdmin) null else onUbah) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = langganan.produk?.nama.orEmpty(),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            LabelStatus(teks = langganan.status, warna = warnaStatus(langganan.status))
        }
        if (isAdmin && langganan.user != null) {
            Text(text = langganan.user.nama, style = MaterialTheme.typography.bodyMedium)
        }
        Text(text = stringResource(R.string.info_jumlah, langganan.jumlah), style = MaterialTheme.typography.bodyMedium)
        Text(
            text = if (langganan.frekuensi == Konstanta.HARIAN) {
                stringResource(R.string.jadwal_harian)
            } else {
                stringResource(R.string.jadwal_mingguan, langganan.hari.orEmpty())
            },
            style = MaterialTheme.typography.bodyMedium,
        )
        langganan.alamat?.let {
            Text(text = it.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
            text = stringResource(R.string.info_mulai, langganan.tanggalMulai),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // Penanda jatuh tempo + tombol Pesan Sekarang (REQ-LGN-05)
        if (langganan.jatuhTempo) {
            LabelStatus(teks = stringResource(R.string.jatuh_tempo), warna = colorResource(R.color.oranye_peringatan))
        }
        if (!isAdmin) {
            if (langganan.bisaPesan) {
                TombolUtama(
                    teks = stringResource(R.string.tombol_pesan_sekarang),
                    onClick = onPesanSekarang,
                    sedangMemuat = sedangProses,
                )
            } else if (langganan.jatuhTempo && langganan.sudahDipesanHariIni) {
                Text(
                    text = stringResource(R.string.sudah_dipesan_hari_ini),
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.hijau_sukses),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_kecil))) {
                TextButton(onClick = onUbah) { Text(stringResource(R.string.tombol_ubah)) }
                TextButton(onClick = onHapus) {
                    Text(stringResource(R.string.tombol_hapus), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}