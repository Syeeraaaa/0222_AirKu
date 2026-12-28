package com.example.a0222_airku.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import com.example.a0222_airku.modeldata.DataPesanan
import com.example.a0222_airku.modeldata.DataRiwayatStatus
import com.example.a0222_airku.modeldata.Konstanta
import com.example.a0222_airku.uicontroller.route.DestinasiDetailPesanan
import com.example.a0222_airku.uicontroller.viewmodel.DetailPesananViewModel
import com.example.a0222_airku.uicontroller.viewmodel.PenyediaViewModel

// Dialog yang sedang tampil di halaman detail pesanan
private enum class DialogPesanan { BATAL, UBAH_STATUS, HAPUS }

// Detail pesanan + riwayat status (stepper) + aksi sesuai peran
@Composable
fun HalamanDetailPesanan(
    isAdmin: Boolean,
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailPesananViewModel = viewModel(factory = PenyediaViewModel.Factory),
) {
    var dialog by remember { mutableStateOf<DialogPesanan?>(null) }

    LaunchedEffect(Unit) { viewModel.muat() }
    LaunchedEffect(viewModel.sudahDihapus) { if (viewModel.sudahDihapus) navigateUp() }
    TampilkanPesanAksi(viewModel.pesanAksi, viewModel::pesanAksiSelesai)

    Scaffold(
        modifier = modifier,
        topBar = {
            AirKuTopAppBar(judul = stringResource(DestinasiDetailPesanan.titleRes), bisaKembali = true, navigateUp = navigateUp)
        },
    ) { innerPadding ->
        KontenStatus(status = viewModel.status, onCobaLagi = viewModel::muat, modifier = Modifier.padding(innerPadding)) { pesanan ->
            val berikutnya = viewModel.statusBerikutnya(pesanan.status)
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.padding_besar)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sedang)),
            ) {
                InfoPesanan(pesanan = pesanan, isAdmin = isAdmin)
                RiwayatStatus(riwayat = pesanan.riwayatStatus)

                if (pesanan.fotoBukti != null) {
                    Text(text = stringResource(R.string.label_foto_bukti), style = MaterialTheme.typography.labelLarge)
                    FotoAirKu(
                        namaFile = pesanan.fotoBukti,
                        modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.tinggi_foto_detail)),
                    )
                }

                // Pelanggan: batal hanya saat Menunggu (REQ-PSN-06)
                if (!isAdmin && pesanan.status == Konstanta.MENUNGGU) {
                    TombolMerah(teks = stringResource(R.string.tombol_batalkan_pesanan), enabled = !viewModel.sedangProses) {
                        dialog = DialogPesanan.BATAL
                    }
                }

                // Admin: maju satu tahap; foto bukti opsional saat menjadi Selesai (REQ-PSN-05, REQ-PSN-07)
                if (isAdmin && berikutnya != null) {
                    if (berikutnya == Konstanta.SELESAI) {
                        PemilihFoto(
                            judul = stringResource(R.string.label_foto_bukti_opsional),
                            fileLokal = viewModel.fotoBukti,
                            fotoServer = null,
                            onFotoDipilih = viewModel::pilihFoto,
                            onGagal = viewModel::fotoGagal,
                            pesanError = viewModel.errorFoto?.let { stringResource(it) },
                        )
                    }
                    TombolUtama(
                        teks = stringResource(R.string.tombol_ubah_status, berikutnya),
                        onClick = { dialog = DialogPesanan.UBAH_STATUS },
                        sedangMemuat = viewModel.sedangProses,
                    )
                }

                // Admin: hapus pesanan berstatus Menunggu atau Dibatalkan (REQ-PSN-08)
                if (isAdmin && (pesanan.status == Konstanta.MENUNGGU || pesanan.status == Konstanta.DIBATALKAN)) {
                    TombolMerah(teks = stringResource(R.string.tombol_hapus), enabled = !viewModel.sedangProses) {
                        dialog = DialogPesanan.HAPUS
                    }
                }
            }

            when (dialog) {
                DialogPesanan.BATAL -> DialogKonfirmasi(
                    judul = stringResource(R.string.batal_pesanan_judul),
                    pesan = stringResource(R.string.batal_pesanan_pesan),
                    onYa = {
                        dialog = null
                        viewModel.batalkan()
                    },
                    onBatal = { dialog = null },
                )
                DialogPesanan.UBAH_STATUS -> DialogKonfirmasi(
                    judul = stringResource(R.string.ubah_status_judul),
                    pesan = stringResource(R.string.ubah_status_pesan, berikutnya.orEmpty()),
                    onYa = {
                        dialog = null
                        viewModel.majukanStatus()
                    },
                    onBatal = { dialog = null },
                )
                DialogPesanan.HAPUS -> DialogKonfirmasi(
                    judul = stringResource(R.string.hapus_pesanan_judul),
                    pesan = stringResource(R.string.hapus_pesanan_pesan),
                    onYa = {
                        dialog = null
                        viewModel.hapus()
                    },
                    onBatal = { dialog = null },
                )
                null -> Unit
            }
        }
    }
}

@Composable
private fun InfoPesanan(pesanan: DataPesanan, isAdmin: Boolean) {
    KartuAirKu {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = pesanan.produk?.nama.orEmpty(),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
            )
            LabelStatus(teks = pesanan.status, warna = warnaStatus(pesanan.status))
        }
        pesanan.produk?.jenis?.let {
            Text(text = it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(text = stringResource(R.string.info_jumlah, pesanan.jumlah), style = MaterialTheme.typography.bodyLarge)
        BarisInfo(label = stringResource(R.string.label_total), nilai = teksRupiah(pesanan.totalHarga))
        BarisInfo(label = stringResource(R.string.label_tanggal_pesan), nilai = pesanan.tanggalPesan)
        if (isAdmin && pesanan.user != null) {
            BarisInfo(
                label = stringResource(R.string.label_pelanggan),
                nilai = listOfNotNull(pesanan.user.nama, pesanan.user.noHp).joinToString("\n"),
            )
        }
        pesanan.alamat?.let { alamat ->
            BarisInfo(
                label = stringResource(R.string.label_alamat),
                nilai = listOfNotNull(alamat.label, alamat.alamatLengkap, alamat.catatan).joinToString("\n"),
            )
        }
        if (!pesanan.catatan.isNullOrBlank()) {
            BarisInfo(label = stringResource(R.string.label_catatan), nilai = pesanan.catatan)
        }
    }
}

// Stepper riwayat status, dibentuk dari status sekarang (REQ-PSN-04)
@Composable
private fun RiwayatStatus(riwayat: List<DataRiwayatStatus>) {
    val ukuranTitik = dimensionResource(R.dimen.ukuran_ikon)
    val tebalGaris = dimensionResource(R.dimen.tebal_garis_status)
    KartuAirKu {
        Text(text = stringResource(R.string.label_riwayat_status), style = MaterialTheme.typography.titleMedium)
        riwayat.forEachIndexed { indeks, tahap ->
            val warna = if (tahap.selesai) warnaStatus(tahap.status) else MaterialTheme.colorScheme.outline
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sedang)),
            ) {
                if (tahap.selesai) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = warna, modifier = Modifier.size(ukuranTitik))
                } else {
                    Box(modifier = Modifier.size(ukuranTitik).border(tebalGaris, warna, CircleShape))
                }
                Text(
                    text = tahap.status,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (tahap.selesai) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (indeks < riwayat.lastIndex) {
                Box(
                    modifier = Modifier
                        .padding(start = (ukuranTitik - tebalGaris) / 2)
                        .width(tebalGaris)
                        .height(dimensionResource(R.dimen.tinggi_garis_status))
                        .background(warna),
                )
            }
        }
    }
}

// Tombol garis merah untuk aksi batal / hapus
@Composable
fun TombolMerah(teks: String, enabled: Boolean = true, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.tinggi_tombol)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
    ) { Text(teks) }
}