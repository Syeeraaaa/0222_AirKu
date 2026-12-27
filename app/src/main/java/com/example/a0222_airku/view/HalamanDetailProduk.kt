package com.example.a0222_airku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0222_airku.R
import com.example.a0222_airku.modeldata.DataProduk
import com.example.a0222_airku.uicontroller.route.DestinasiDetailProduk
import com.example.a0222_airku.uicontroller.viewmodel.DetailProdukViewModel
import com.example.a0222_airku.uicontroller.viewmodel.PenyediaViewModel

// Detail produk. Pelanggan: form pesanan. Admin: tombol Ubah dan Hapus.
@Composable
fun HalamanDetailProduk(
    isAdmin: Boolean,
    navigateUp: () -> Unit,
    keUbah: (Int) -> Unit,
    keDetailPesanan: (Int) -> Unit,
    keAlamat: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailProdukViewModel = viewModel(factory = PenyediaViewModel.Factory),
) {
    var tampilDialogHapus by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.muat(isAdmin) }
    LaunchedEffect(viewModel.sudahDihapus) { if (viewModel.sudahDihapus) navigateUp() }
    LaunchedEffect(viewModel.form.pesananBaruId) {
        viewModel.form.pesananBaruId?.let {
            keDetailPesanan(it)
            viewModel.navigasiSelesai()
        }
    }
    TampilkanPesanAksi(viewModel.pesanAksi, viewModel::pesanAksiSelesai)

    Scaffold(
        modifier = modifier,
        topBar = {
            AirKuTopAppBar(judul = stringResource(DestinasiDetailProduk.titleRes), bisaKembali = true, navigateUp = navigateUp)
        },
    ) { innerPadding ->
        KontenStatus(
            status = viewModel.status,
            onCobaLagi = { viewModel.muat(isAdmin) },
            modifier = Modifier.padding(innerPadding),
        ) { produk ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.padding_besar)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sedang)),
            ) {
                InfoProduk(produk = produk, isAdmin = isAdmin)

                if (isAdmin) {
                    Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sedang))) {
                        TombolUtama(
                            teks = stringResource(R.string.tombol_ubah),
                            onClick = { keUbah(produk.id) },
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedButton(
                            onClick = { tampilDialogHapus = true },
                            modifier = Modifier.weight(1f).height(dimensionResource(R.dimen.tinggi_tombol)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        ) { Text(stringResource(R.string.tombol_hapus)) }
                    }
                } else {
                    HorizontalDivider()
                    FormPesanan(produk = produk, viewModel = viewModel, keAlamat = keAlamat)
                }
            }
        }
    }

    if (tampilDialogHapus) {
        DialogKonfirmasi(
            judul = stringResource(R.string.hapus_produk_judul),
            pesan = stringResource(R.string.hapus_produk_pesan),
            onYa = {
                tampilDialogHapus = false
                viewModel.hapus()
            },
            onBatal = { tampilDialogHapus = false },
        )
    }
}

@Composable
private fun InfoProduk(produk: DataProduk, isAdmin: Boolean) {
    FotoAirKu(
        namaFile = produk.foto,
        modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.tinggi_foto_detail)),
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = produk.nama, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
        if (isAdmin) LabelStatus(teks = teksAktif(produk.status), warna = warnaStatus(produk.status))
    }
    Text(text = produk.jenis, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(text = teksRupiah(produk.harga), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
    Text(text = stringResource(R.string.info_stok, produk.stok), style = MaterialTheme.typography.bodyLarge)
    if (!produk.deskripsi.isNullOrBlank()) {
        Text(text = produk.deskripsi, style = MaterialTheme.typography.bodyMedium)
    }
}

// Form pesanan: jumlah, alamat (utama terpilih otomatis), catatan, total otomatis
@Composable
private fun FormPesanan(produk: DataProduk, viewModel: DetailProdukViewModel, keAlamat: () -> Unit) {
    val form = viewModel.form
    Text(text = stringResource(R.string.judul_form_pesanan), style = MaterialTheme.typography.titleMedium)

    FieldTeks(
        nilai = form.jumlah,
        onNilaiBerubah = viewModel::ubahJumlah,
        label = stringResource(R.string.label_jumlah),
        pesanError = form.sisaStok?.let { stringResource(R.string.error_stok_kurang, it) }
            ?: pesanField(form.errorJumlah, form.errorServer["jumlah"]),
        keyboardType = KeyboardType.Number,
    )

    if (form.daftarAlamat.isEmpty()) {
        Text(text = stringResource(R.string.belum_ada_alamat), color = MaterialTheme.colorScheme.error)
        OutlinedButton(onClick = keAlamat) { Text(stringResource(R.string.tombol_ke_alamat)) }
    } else {
        PilihanDropdown(
            label = stringResource(R.string.label_alamat_pengantaran),
            opsi = form.daftarAlamat.map { it.label },
            terpilih = form.daftarAlamat.find { it.id == form.alamatId }?.label,
            onPilih = { indeks -> viewModel.pilihAlamat(form.daftarAlamat[indeks].id) },
            pesanError = pesanField(form.errorAlamat, form.errorServer["alamat_id"]),
        )
        form.daftarAlamat.find { it.id == form.alamatId }?.let {
            Text(text = it.alamatLengkap, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }

    FieldTeks(
        nilai = form.catatan,
        onNilaiBerubah = viewModel::ubahCatatan,
        label = stringResource(R.string.label_catatan),
        singleLine = false,
    )

    BarisInfo(label = stringResource(R.string.label_total), nilai = teksRupiah(viewModel.total(produk.harga)))
    Text(text = stringResource(R.string.info_bayar_cod), style = MaterialTheme.typography.bodySmall)

    TeksPesanGagal(pesan = form.pesanGagal ?: form.errorServer["produk_id"], gagalJaringan = form.gagalJaringan)
    TombolUtama(teks = stringResource(R.string.tombol_pesan), onClick = viewModel::pesan, sedangMemuat = form.sedangMemuat)
}