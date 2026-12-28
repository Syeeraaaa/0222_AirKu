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
import com.example.a0222_airku.uicontroller.route.DestinasiTambahPelanggan
import com.example.a0222_airku.uicontroller.route.DestinasiUbahPelanggan
import com.example.a0222_airku.uicontroller.viewmodel.FormPelangganViewModel
import com.example.a0222_airku.uicontroller.viewmodel.PenyediaViewModel

// Form tambah / ubah pelanggan (Admin)
@Composable
fun HalamanFormPelanggan(
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FormPelangganViewModel = viewModel(factory = PenyediaViewModel.Factory),
) {
    val ui = viewModel.uiState
    val context = LocalContext.current
    val judul = if (viewModel.modeUbah) DestinasiUbahPelanggan.titleRes else DestinasiTambahPelanggan.titleRes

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
                    label = stringResource(R.string.label_nama),
                    pesanError = pesanField(ui.errorNama, ui.errorServer["nama"]),
                )
                FieldTeks(
                    nilai = ui.email,
                    onNilaiBerubah = viewModel::ubahEmail,
                    label = stringResource(R.string.label_email),
                    pesanError = pesanField(ui.errorEmail, ui.errorServer["email"]),
                    keyboardType = KeyboardType.Email,
                )
                FieldTeks(
                    nilai = ui.noHp,
                    onNilaiBerubah = viewModel::ubahNoHp,
                    label = stringResource(R.string.label_no_hp),
                    pesanError = pesanField(ui.errorNoHp, ui.errorServer["no_hp"]),
                    keyboardType = KeyboardType.Phone,
                )
                FieldPassword(
                    nilai = ui.password,
                    onNilaiBerubah = viewModel::ubahPassword,
                    label = stringResource(if (viewModel.modeUbah) R.string.label_password_baru else R.string.label_password_awal),
                    pesanError = pesanField(ui.errorPassword, ui.errorServer["password"]),
                )
                if (viewModel.modeUbah) {
                    Text(
                        text = stringResource(R.string.bantuan_password_baru),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    // admin dapat mengaktifkan / menonaktifkan akun (REQ-PLG-03)
                    Text(text = stringResource(R.string.label_status_akun), style = MaterialTheme.typography.labelLarge)
                    BarisFilter(
                        opsi = opsiAktif(),
                        terpilih = ui.status,
                        onPilih = { nilai -> nilai?.let(viewModel::pilihStatus) },
                    )
                }

                TeksPesanGagal(pesan = ui.pesanGagal, gagalJaringan = ui.gagalJaringan)
                TombolUtama(teks = stringResource(R.string.tombol_simpan), onClick = viewModel::simpan, sedangMemuat = ui.sedangMemuat)
            }
        }
    }
}