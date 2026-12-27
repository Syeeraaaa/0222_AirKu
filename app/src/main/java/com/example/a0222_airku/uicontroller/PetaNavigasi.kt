package com.example.a0222_airku.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a0222_airku.modeldata.PERAN_ADMIN
import com.example.a0222_airku.uicontroller.route.ARG_ID
import com.example.a0222_airku.uicontroller.route.DestinasiAlamatSaya
import com.example.a0222_airku.uicontroller.route.DestinasiBerandaAdmin
import com.example.a0222_airku.uicontroller.route.DestinasiBerandaPelanggan
import com.example.a0222_airku.uicontroller.route.DestinasiDetailPelanggan
import com.example.a0222_airku.uicontroller.route.DestinasiDetailPesanan
import com.example.a0222_airku.uicontroller.route.DestinasiDetailProduk
import com.example.a0222_airku.uicontroller.route.DestinasiKelolaPelanggan
import com.example.a0222_airku.uicontroller.route.DestinasiKelolaProduk
import com.example.a0222_airku.uicontroller.route.DestinasiLanggananAdmin
import com.example.a0222_airku.uicontroller.route.DestinasiLanggananSaya
import com.example.a0222_airku.uicontroller.route.DestinasiLogin
import com.example.a0222_airku.uicontroller.route.DestinasiPesananSaya
import com.example.a0222_airku.uicontroller.route.DestinasiProfil
import com.example.a0222_airku.uicontroller.route.DestinasiRegister
import com.example.a0222_airku.uicontroller.route.DestinasiSplash
import com.example.a0222_airku.uicontroller.route.DestinasiTambahAlamat
import com.example.a0222_airku.uicontroller.route.DestinasiTambahLangganan
import com.example.a0222_airku.uicontroller.route.DestinasiTambahPelanggan
import com.example.a0222_airku.uicontroller.route.DestinasiTambahProduk
import com.example.a0222_airku.uicontroller.route.DestinasiUbahAlamat
import com.example.a0222_airku.uicontroller.route.DestinasiUbahLangganan
import com.example.a0222_airku.uicontroller.route.DestinasiUbahPelanggan
import com.example.a0222_airku.uicontroller.route.DestinasiUbahProduk
import com.example.a0222_airku.uicontroller.route.DestinasiUbahProfil
import com.example.a0222_airku.uicontroller.viewmodel.PenyediaViewModel
import com.example.a0222_airku.uicontroller.viewmodel.SesiViewModel
import com.example.a0222_airku.view.HalamanAlamat
import com.example.a0222_airku.view.HalamanDetailPelanggan
import com.example.a0222_airku.view.HalamanDetailPesanan
import com.example.a0222_airku.view.HalamanDetailProduk
import com.example.a0222_airku.view.HalamanFormAlamat
import com.example.a0222_airku.view.HalamanFormLangganan
import com.example.a0222_airku.view.HalamanFormPelanggan
import com.example.a0222_airku.view.HalamanFormProduk
import com.example.a0222_airku.view.HalamanLangganan
import com.example.a0222_airku.view.HalamanLogin
import com.example.a0222_airku.view.HalamanPelanggan
import com.example.a0222_airku.view.HalamanPesanan
import com.example.a0222_airku.view.HalamanProduk
import com.example.a0222_airku.view.HalamanProfil
import com.example.a0222_airku.view.HalamanRegister
import com.example.a0222_airku.view.HalamanSplash
import com.example.a0222_airku.view.HalamanUbahProfil
import com.example.a0222_airku.view.menuAdmin
import com.example.a0222_airku.view.menuPelanggan

// Halaman yang boleh dibuka tanpa login
private val RUTE_PUBLIK = setOf(DestinasiSplash.route, DestinasiLogin.route, DestinasiRegister.route)

// Argumen id (angka) untuk halaman detail dan ubah
private val argumenId = listOf(navArgument(ARG_ID) { type = NavType.IntType })

// Beranda sesuai peran (REQ-OTO-02)
fun ruteBeranda(role: String?): String =
    if (role == PERAN_ADMIN) DestinasiBerandaAdmin.route else DestinasiBerandaPelanggan.route

@Composable
fun PetaNavigasi(
    navController: NavHostController = rememberNavController(),
    sesiViewModel: SesiViewModel = viewModel(factory = PenyediaViewModel.Factory),
) {
    val sudahLogin by sesiViewModel.sudahLogin.collectAsState()
    val user by sesiViewModel.user.collectAsState()
    val ruteSekarang = navController.currentBackStackEntryAsState().value?.destination?.route

    // Sesi habis (logout / refresh token tidak valid) -> kembali ke Login (REQ-AUT-06, REQ-AUT-07)
    LaunchedEffect(sudahLogin, ruteSekarang) {
        if (sudahLogin == false && ruteSekarang != null && ruteSekarang !in RUTE_PUBLIK) {
            navController.navigate(DestinasiLogin.route) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    val isAdmin = user?.role == PERAN_ADMIN
    val menu = if (isAdmin) menuAdmin else menuPelanggan

    // Pindah antar menu bawah tanpa menumpuk halaman
    val pindahMenu: (String) -> Unit = { rute ->
        navController.navigate(rute) {
            popUpTo(ruteBeranda(user?.role)) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    val kembali: () -> Unit = { navController.navigateUp() }
    val keDetailPesanan: (Int) -> Unit = { id -> navController.navigate("${DestinasiDetailPesanan.route}/$id") }

    NavHost(navController = navController, startDestination = DestinasiSplash.route) {

        // ===== Autentikasi =====
        composable(DestinasiSplash.route) {
            HalamanSplash(
                keLogin = {
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(DestinasiSplash.route) { inclusive = true }
                    }
                },
                keBeranda = { role ->
                    navController.navigate(ruteBeranda(role)) {
                        popUpTo(DestinasiSplash.route) { inclusive = true }
                    }
                },
            )
        }
        composable(DestinasiLogin.route) {
            HalamanLogin(
                keBeranda = { role ->
                    navController.navigate(ruteBeranda(role)) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                keRegister = { navController.navigate(DestinasiRegister.route) },
            )
        }
        composable(DestinasiRegister.route) {
            HalamanRegister(keLogin = { navController.popBackStack() }, navigateUp = kembali)
        }

        // ===== Produk =====
        // Beranda Pelanggan = daftar produk; Kelola Produk = daftar produk versi Admin
        composable(DestinasiBerandaPelanggan.route) {
            HalamanProduk(
                isAdmin = false,
                menu = menu,
                onPilihMenu = pindahMenu,
                keDetail = { id -> navController.navigate("${DestinasiDetailProduk.route}/$id") },
                keTambah = {},
            )
        }
        composable(DestinasiKelolaProduk.route) {
            HalamanProduk(
                isAdmin = true,
                menu = menu,
                onPilihMenu = pindahMenu,
                keDetail = { id -> navController.navigate("${DestinasiDetailProduk.route}/$id") },
                keTambah = { navController.navigate(DestinasiTambahProduk.route) },
            )
        }
        composable(DestinasiDetailProduk.routeDenganArg, arguments = argumenId) {
            HalamanDetailProduk(
                isAdmin = isAdmin,
                navigateUp = kembali,
                keUbah = { id -> navController.navigate("${DestinasiUbahProduk.route}/$id") },
                // setelah memesan: buka detail pesanan, halaman detail produk ditutup
                keDetailPesanan = { id ->
                    navController.navigate("${DestinasiDetailPesanan.route}/$id") {
                        popUpTo(DestinasiBerandaPelanggan.route)
                    }
                },
                keAlamat = { navController.navigate(DestinasiTambahAlamat.route) },
            )
        }
        composable(DestinasiTambahProduk.route) { HalamanFormProduk(navigateUp = kembali) }
        composable(DestinasiUbahProduk.routeDenganArg, arguments = argumenId) { HalamanFormProduk(navigateUp = kembali) }

        // ===== Pesanan =====
        // Beranda Admin = Semua Pesanan
        composable(DestinasiBerandaAdmin.route) {
            HalamanPesanan(isAdmin = true, menu = menu, onPilihMenu = pindahMenu, keDetail = keDetailPesanan)
        }
        composable(DestinasiPesananSaya.route) {
            HalamanPesanan(isAdmin = false, menu = menu, onPilihMenu = pindahMenu, keDetail = keDetailPesanan)
        }
        composable(DestinasiDetailPesanan.routeDenganArg, arguments = argumenId) {
            HalamanDetailPesanan(isAdmin = isAdmin, navigateUp = kembali)
        }

        // ===== Alamat (Pelanggan) =====
        composable(DestinasiAlamatSaya.route) {
            HalamanAlamat(
                menu = menu,
                onPilihMenu = pindahMenu,
                keTambah = { navController.navigate(DestinasiTambahAlamat.route) },
                keUbah = { id -> navController.navigate("${DestinasiUbahAlamat.route}/$id") },
            )
        }
        composable(DestinasiTambahAlamat.route) { HalamanFormAlamat(modeUbah = false, navigateUp = kembali) }
        composable(DestinasiUbahAlamat.routeDenganArg, arguments = argumenId) {
            HalamanFormAlamat(modeUbah = true, navigateUp = kembali)
        }

        // ===== Pelanggan (Admin) =====
        composable(DestinasiKelolaPelanggan.route) {
            HalamanPelanggan(
                menu = menu,
                onPilihMenu = pindahMenu,
                keDetail = { id -> navController.navigate("${DestinasiDetailPelanggan.route}/$id") },
                keTambah = { navController.navigate(DestinasiTambahPelanggan.route) },
            )
        }
        composable(DestinasiDetailPelanggan.routeDenganArg, arguments = argumenId) {
            HalamanDetailPelanggan(
                navigateUp = kembali,
                keUbah = { id -> navController.navigate("${DestinasiUbahPelanggan.route}/$id") },
                keDetailPesanan = keDetailPesanan,
            )
        }
        composable(DestinasiTambahPelanggan.route) { HalamanFormPelanggan(navigateUp = kembali) }
        composable(DestinasiUbahPelanggan.routeDenganArg, arguments = argumenId) { HalamanFormPelanggan(navigateUp = kembali) }

        // ===== Langganan =====
        composable(DestinasiLanggananSaya.route) {
            HalamanLangganan(
                isAdmin = false,
                menu = menu,
                onPilihMenu = pindahMenu,
                keTambah = { navController.navigate(DestinasiTambahLangganan.route) },
                keUbah = { id -> navController.navigate("${DestinasiUbahLangganan.route}/$id") },
            )
        }
        composable(DestinasiLanggananAdmin.route) {
            HalamanLangganan(isAdmin = true, menu = menu, onPilihMenu = pindahMenu, keTambah = {}, keUbah = {})
        }
        composable(DestinasiTambahLangganan.route) {
            HalamanFormLangganan(navigateUp = kembali, keAlamat = { navController.navigate(DestinasiTambahAlamat.route) })
        }
        composable(DestinasiUbahLangganan.routeDenganArg, arguments = argumenId) {
            HalamanFormLangganan(navigateUp = kembali, keAlamat = { navController.navigate(DestinasiTambahAlamat.route) })
        }

        // ===== Profil (Admin dan Pelanggan) =====
        composable(DestinasiProfil.route) {
            HalamanProfil(
                user = user,
                menu = menu,
                onPilihMenu = pindahMenu,
                keUbahProfil = { navController.navigate(DestinasiUbahProfil.route) },
                onKeluar = sesiViewModel::logout,
            )
        }
        composable(DestinasiUbahProfil.route) { HalamanUbahProfil(navigateUp = kembali) }
    }
}