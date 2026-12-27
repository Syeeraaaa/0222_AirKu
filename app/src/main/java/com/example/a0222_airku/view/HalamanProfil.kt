package com.example.a0222_airku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.a0222_airku.R
import com.example.a0222_airku.modeldata.DataUser
import com.example.a0222_airku.modeldata.PERAN_ADMIN
import com.example.a0222_airku.uicontroller.route.DestinasiProfil

// Halaman Profil (Admin dan Pelanggan): data akun, ubah profil, tombol Keluar
@Composable
fun HalamanProfil(
    user: DataUser?,
    menu: List<ItemMenu>,
    onPilihMenu: (String) -> Unit,
    keUbahProfil: () -> Unit,
    onKeluar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    KerangkaMenu(destinasi = DestinasiProfil, menu = menu, onPilihMenu = onPilihMenu, modifier = modifier) { innerPadding ->
        if (user == null) {
            LayarMemuat(modifier = Modifier.padding(innerPadding))
        } else {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.padding_besar)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sedang)),
            ) {
                KartuAirKu {
                    BarisInfo(stringResource(R.string.label_nama), user.nama)
                    BarisInfo(stringResource(R.string.label_email), user.email)
                    BarisInfo(stringResource(R.string.label_no_hp), user.noHp)
                    BarisInfo(
                        stringResource(R.string.label_peran),
                        stringResource(if (user.role == PERAN_ADMIN) R.string.peran_admin else R.string.peran_pelanggan),
                    )
                    BarisInfo(stringResource(R.string.label_status_akun), teksAktif(user.status))
                }

                TombolUtama(teks = stringResource(R.string.tombol_ubah_profil), onClick = keUbahProfil)
                TombolMerah(teks = stringResource(R.string.keluar), onClick = onKeluar)
            }
        }
    }
}