package com.example.a0222_airku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0222_airku.R
import com.example.a0222_airku.uicontroller.viewmodel.LoginViewModel
import com.example.a0222_airku.uicontroller.viewmodel.PenyediaViewModel

// Halaman Login
@Composable
fun HalamanLogin(
    keBeranda: (String) -> Unit,
    keRegister: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel(factory = PenyediaViewModel.Factory),
) {
    val ui = viewModel.uiState

    LaunchedEffect(ui.roleBerhasil) {
        ui.roleBerhasil?.let {
            keBeranda(it)
            viewModel.navigasiSelesai()
        }
    }

    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.padding_besar)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sedang)),
        ) {
            Spacer(Modifier.height(dimensionResource(R.dimen.jarak_atas_login)))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.login_subjudul),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.jarak_besar)))

            FieldTeks(
                nilai = ui.email,
                onNilaiBerubah = viewModel::ubahEmail,
                label = stringResource(R.string.label_email),
                pesanError = pesanField(ui.errorEmail, ui.errorServer["email"]),
                keyboardType = KeyboardType.Email,
            )
            FieldPassword(
                nilai = ui.password,
                onNilaiBerubah = viewModel::ubahPassword,
                label = stringResource(R.string.label_password),
                pesanError = pesanField(ui.errorPassword, ui.errorServer["password"]),
            )

            TeksPesanGagal(pesan = ui.pesanGagal, gagalJaringan = ui.gagalJaringan)

            TombolUtama(
                teks = stringResource(R.string.tombol_masuk),
                onClick = viewModel::login,
                sedangMemuat = ui.sedangMemuat,
            )
            TextButton(onClick = keRegister) {
                Text(stringResource(R.string.login_belum_punya_akun))
            }
        }
    }
}