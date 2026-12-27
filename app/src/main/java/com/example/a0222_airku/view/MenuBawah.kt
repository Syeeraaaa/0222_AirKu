package com.example.a0222_airku.view

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.example.a0222_airku.R
import com.example.a0222_airku.uicontroller.route.DestinasiAlamatSaya
import com.example.a0222_airku.uicontroller.route.DestinasiBerandaAdmin
import com.example.a0222_airku.uicontroller.route.DestinasiBerandaPelanggan
import com.example.a0222_airku.uicontroller.route.DestinasiKelolaPelanggan
import com.example.a0222_airku.uicontroller.route.DestinasiKelolaProduk
import com.example.a0222_airku.uicontroller.route.DestinasiLanggananAdmin
import com.example.a0222_airku.uicontroller.route.DestinasiLanggananSaya
import com.example.a0222_airku.uicontroller.route.DestinasiNavigasi
import com.example.a0222_airku.uicontroller.route.DestinasiPesananSaya
import com.example.a0222_airku.uicontroller.route.DestinasiProfil

// Satu item di menu bawah
data class ItemMenu(
    val destinasi: DestinasiNavigasi,
    @StringRes val labelRes: Int,
    val ikon: ImageVector,
)

// Menu Pelanggan
val menuPelanggan = listOf(
    ItemMenu(DestinasiBerandaPelanggan, R.string.menu_beranda, Icons.Filled.Home),
    ItemMenu(DestinasiPesananSaya, R.string.menu_pesanan, Icons.AutoMirrored.Filled.List),
    ItemMenu(DestinasiLanggananSaya, R.string.menu_langganan, Icons.Filled.DateRange),
    ItemMenu(DestinasiAlamatSaya, R.string.menu_alamat, Icons.Filled.LocationOn),
    ItemMenu(DestinasiProfil, R.string.menu_profil, Icons.Filled.Person),
)

// Menu Admin. Kelola Produk, Kelola Pelanggan, dan Semua Pesanan hanya untuk Admin (REQ-OTO-02)
val menuAdmin = listOf(
    ItemMenu(DestinasiBerandaAdmin, R.string.menu_pesanan, Icons.AutoMirrored.Filled.List),
    ItemMenu(DestinasiKelolaProduk, R.string.menu_produk, Icons.Filled.ShoppingCart),
    ItemMenu(DestinasiKelolaPelanggan, R.string.menu_pelanggan, Icons.Filled.AccountCircle),
    ItemMenu(DestinasiLanggananAdmin, R.string.menu_langganan, Icons.Filled.DateRange),
    ItemMenu(DestinasiProfil, R.string.menu_profil, Icons.Filled.Person),
)

@Composable
fun MenuBawah(
    menu: List<ItemMenu>,
    ruteAktif: String,
    onPilihMenu: (String) -> Unit,
) {
    NavigationBar {
        menu.forEach { item ->
            NavigationBarItem(
                selected = item.destinasi.route == ruteAktif,
                onClick = { if (item.destinasi.route != ruteAktif) onPilihMenu(item.destinasi.route) },
                icon = { Icon(item.ikon, contentDescription = null) },
                label = { Text(stringResource(item.labelRes)) },
            )
        }
    }
}