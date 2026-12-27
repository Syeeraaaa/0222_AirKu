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
import com.example.a0222_airku.uicontroller.route.DestinasiUbahProfil
import com.example.a0222_airku.uicontroller.viewmodel.PenyediaViewModel
import com.example.a0222_airku.uicontroller.viewmodel.UbahProfilViewModel

// Form ubah profil sendiri: nama, no. HP, password baru (opsional)
@Composable
fun HalamanUbahProfil(
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: UbahProfilViewModel = viewModel(factory = PenyediaViewModel.Factory),
) {
    val ui = viewModel.uiState
    val context = LocalContext.current

    LaunchedEffect(ui.berhasil) {
        if (ui.berhasil) {
            Toast.makeText(context, context.getString(R.string.profil_berhasil), Toast.LENGTH_SHORT).show()
            navigateUp()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            AirKuTopAppBar(judul = stringResource(DestinasiUbahProfil.titleRes), bisaKembali = true, navigateUp = navigateUp)
        },
    ) { innerPadding ->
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
                nilai = ui.noHp,
                onNilaiBerubah = viewModel::ubahNoHp,
                label = stringResource(R.string.label_no_hp),
                pesanError = pesanField(ui.errorNoHp, ui.errorServer["no_hp"]),
                keyboardType = KeyboardType.Phone,
            )
            FieldPassword(
                nilai = ui.password,
                onNilaiBerubah = viewModel::ubahPassword,
                label = stringResource(R.string.label_password_baru),
                pesanError = pesanField(ui.errorPassword, ui.errorServer["password"]),
            )
            Text(
                text = stringResource(R.string.bantuan_password_baru),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            TeksPesanGagal(pesan = ui.pesanGagal, gagalJaringan = ui.gagalJaringan)
            TombolUtama(teks = stringResource(R.string.tombol_simpan), onClick = viewModel::simpan, sedangMemuat = ui.sedangMemuat)
        }
    }
}