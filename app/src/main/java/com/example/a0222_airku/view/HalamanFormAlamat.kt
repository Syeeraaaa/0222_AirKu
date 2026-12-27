package com.example.a0222_airku.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0222_airku.R
import com.example.a0222_airku.uicontroller.route.DestinasiTambahAlamat
import com.example.a0222_airku.uicontroller.route.DestinasiUbahAlamat
import com.example.a0222_airku.uicontroller.viewmodel.FormAlamatViewModel
import com.example.a0222_airku.uicontroller.viewmodel.PenyediaViewModel

// Form tambah / ubah alamat (Pelanggan)
@Composable
fun HalamanFormAlamat(
    modeUbah: Boolean,
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FormAlamatViewModel = viewModel(factory = PenyediaViewModel.Factory),
) {
    val ui = viewModel.uiState
    val context = LocalContext.current
    val judul = if (modeUbah) DestinasiUbahAlamat.titleRes else DestinasiTambahAlamat.titleRes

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
                    nilai = ui.label,
                    onNilaiBerubah = viewModel::ubahLabel,
                    label = stringResource(R.string.label_label_alamat),
                    pesanError = pesanField(ui.errorLabel, ui.errorServer["label"]),
                )
                FieldTeks(
                    nilai = ui.alamatLengkap,
                    onNilaiBerubah = viewModel::ubahAlamatLengkap,
                    label = stringResource(R.string.label_alamat_lengkap),
                    pesanError = pesanField(ui.errorAlamatLengkap, ui.errorServer["alamat_lengkap"]),
                    singleLine = false,
                )
                FieldTeks(
                    nilai = ui.catatan,
                    onNilaiBerubah = viewModel::ubahCatatan,
                    label = stringResource(R.string.label_catatan_patokan),
                    pesanError = ui.errorServer["catatan"],
                    singleLine = false,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = ui.isUtama, onCheckedChange = viewModel::ubahUtama, enabled = !ui.sudahUtama)
                    Text(stringResource(R.string.label_jadikan_utama))
                }

                TeksPesanGagal(pesan = ui.pesanGagal, gagalJaringan = ui.gagalJaringan)
                TombolUtama(teks = stringResource(R.string.tombol_simpan), onClick = viewModel::simpan, sedangMemuat = ui.sedangMemuat)
            }
        }
    }
}