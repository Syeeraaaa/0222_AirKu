package com.example.a0222_airku.view

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import com.example.a0222_airku.R

// ===== Top app bar =====
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AirKuTopAppBar(
    judul: String,
    bisaKembali: Boolean,
    modifier: Modifier = Modifier,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    navigateUp: () -> Unit = {},
    aksi: @Composable RowScope.() -> Unit = {},
) {
    CenterAlignedTopAppBar(
        title = { Text(judul) },
        modifier = modifier,
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        navigationIcon = {
            if (bisaKembali) {
                IconButton(onClick = navigateUp) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.kembali))
                }
            }
        },
        actions = aksi,
    )
}

@Composable
fun pesanField(@StringRes pesanLokal: Int?, pesanServer: String?): String? =
    pesanLokal?.let { stringResource(it) } ?: pesanServer

// ===== Text field dengan pesan error di bawahnya =====
@Composable
fun FieldTeks(
    nilai: String,
    onNilaiBerubah: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    pesanError: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    singleLine: Boolean = true,
    enabled: Boolean = true,
) {
    OutlinedTextField(
        value = nilai,
        onValueChange = onNilaiBerubah,
        label = { Text(label) },
        isError = pesanError != null,
        supportingText = if (pesanError != null) { { Text(pesanError) } } else null,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        singleLine = singleLine,
        enabled = enabled,
        modifier = modifier.fillMaxWidth(),
    )
}

// ===== Field password dengan tombol Lihat/Tutup =====
@Composable
fun FieldPassword(
    nilai: String,
    onNilaiBerubah: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    pesanError: String? = null,
    imeAction: ImeAction = ImeAction.Done,
) {
    var terlihat by rememberSaveable { mutableStateOf(false) }
    OutlinedTextField(
        value = nilai,
        onValueChange = onNilaiBerubah,
        label = { Text(label) },
        isError = pesanError != null,
        supportingText = if (pesanError != null) { { Text(pesanError) } } else null,
        visualTransformation = if (terlihat) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = imeAction),
        trailingIcon = {
            TextButton(onClick = { terlihat = !terlihat }) {
                Text(stringResource(if (terlihat) R.string.tutup else R.string.lihat))
            }
        },
        singleLine = true,
        modifier = modifier.fillMaxWidth(),
    )
}

// ===== Tombol utama dengan loading =====
@Composable
fun TombolUtama(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    sedangMemuat: Boolean = false,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !sedangMemuat,
        modifier = modifier.fillMaxWidth().height(dimensionResource(R.dimen.tinggi_tombol)),
    ) {
        if (sedangMemuat) {
            CircularProgressIndicator(
                modifier = Modifier.size(dimensionResource(R.dimen.ukuran_loading_kecil)),
                strokeWidth = dimensionResource(R.dimen.tebal_loading),
                color = MaterialTheme.colorScheme.onPrimary,
            )
        } else {
            Text(teks)
        }
    }
}

// ===== Pesan gagal dari backend, atau pesan gagal koneksi =====
@Composable
fun TeksPesanGagal(pesan: String?, gagalJaringan: Boolean, modifier: Modifier = Modifier) {
    val teks = pesan ?: if (gagalJaringan) stringResource(R.string.error_jaringan) else null
    if (teks != null) {
        Text(
            text = teks,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = modifier.fillMaxWidth(),
        )
    }
}

// ===== Tampilan saat memuat =====
@Composable
fun LayarMemuat(modifier: Modifier = Modifier, teks: String? = null) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sedang)),
        ) {
            CircularProgressIndicator(modifier = Modifier.size(dimensionResource(R.dimen.ukuran_loading)))
            if (teks != null) Text(teks, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

// ===== Tampilan saat gagal memuat, dengan tombol Coba Lagi =====
@Composable
fun LayarGagal(pesan: String?, onCobaLagi: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize().padding(dimensionResource(R.dimen.padding_besar)), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sedang)),
        ) {
            Text(
                text = pesan ?: stringResource(R.string.error_jaringan),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
            OutlinedButton(onClick = onCobaLagi) { Text(stringResource(R.string.coba_lagi)) }
        }
    }
}