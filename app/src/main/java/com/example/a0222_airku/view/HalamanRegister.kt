package com.example.a0222_airku.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0222_airku.R
import com.example.a0222_airku.uicontroller.viewmodel.PenyediaViewModel
import com.example.a0222_airku.uicontroller.viewmodel.RegisterViewModel

// Halaman Register
@Composable
fun HalamanRegister(
    keLogin: () -> Unit,
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory),
) {
    val ui = viewModel.uiState
    val context = LocalContext.current

    // Setelah berhasil: tampilkan pesan lalu kembali ke Login
    LaunchedEffect(ui.berhasil) {
        if (ui.berhasil) {
            Toast.makeText(context, context.getString(R.string.register_berhasil), Toast.LENGTH_LONG).show()
            keLogin()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            AirKuTopAppBar(
                judul = stringResource(R.string.register_judul),
                bisaKembali = true,
                navigateUp = navigateUp,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.padding_besar)),
            horizontalAlignment = Alignment.CenterHorizontally,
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
                label = stringResource(R.string.label_password),
                pesanError = pesanField(ui.errorPassword, ui.errorServer["password"]),
            )

            TeksPesanGagal(pesan = ui.pesanGagal, gagalJaringan = ui.gagalJaringan)

            TombolUtama(
                teks = stringResource(R.string.tombol_daftar),
                onClick = viewModel::register,
                sedangMemuat = ui.sedangMemuat,
            )
            TextButton(onClick = keLogin) {
                Text(stringResource(R.string.register_sudah_punya_akun))
            }
        }
    }
}