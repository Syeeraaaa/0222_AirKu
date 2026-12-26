package com.example.a0222_airku.uicontroller.route

import com.example.a0222_airku.R

// Nama argumen id di route, dibaca ViewModel lewat SavedStateHandle
const val ARG_ID = "id"

// ===== Produk =====
object DestinasiDetailProduk : DestinasiNavigasi {
    override val route = "detail_produk"
    override val titleRes = R.string.judul_detail_produk
    val routeDenganArg = "$route/{$ARG_ID}"
}

object DestinasiTambahProduk : DestinasiNavigasi {
    override val route = "tambah_produk"
    override val titleRes = R.string.judul_tambah_produk
}

object DestinasiUbahProduk : DestinasiNavigasi {
    override val route = "ubah_produk"
    override val titleRes = R.string.judul_ubah_produk
    val routeDenganArg = "$route/{$ARG_ID}"
}

// ===== Pesanan =====
object DestinasiDetailPesanan : DestinasiNavigasi {
    override val route = "detail_pesanan"
    override val titleRes = R.string.judul_detail_pesanan
    val routeDenganArg = "$route/{$ARG_ID}"
}

// ===== Alamat =====
object DestinasiTambahAlamat : DestinasiNavigasi {
    override val route = "tambah_alamat"
    override val titleRes = R.string.judul_tambah_alamat
}

object DestinasiUbahAlamat : DestinasiNavigasi {
    override val route = "ubah_alamat"
    override val titleRes = R.string.judul_ubah_alamat
    val routeDenganArg = "$route/{$ARG_ID}"
}

// ===== Pelanggan (Admin) =====
object DestinasiDetailPelanggan : DestinasiNavigasi {
    override val route = "detail_pelanggan"
    override val titleRes = R.string.judul_detail_pelanggan
    val routeDenganArg = "$route/{$ARG_ID}"
}

object DestinasiTambahPelanggan : DestinasiNavigasi {
    override val route = "tambah_pelanggan"
    override val titleRes = R.string.judul_tambah_pelanggan
}

object DestinasiUbahPelanggan : DestinasiNavigasi {
    override val route = "ubah_pelanggan"
    override val titleRes = R.string.judul_ubah_pelanggan
    val routeDenganArg = "$route/{$ARG_ID}"
}

// ===== Langganan =====
object DestinasiTambahLangganan : DestinasiNavigasi {
    override val route = "tambah_langganan"
    override val titleRes = R.string.judul_tambah_langganan
}

object DestinasiUbahLangganan : DestinasiNavigasi {
    override val route = "ubah_langganan"
    override val titleRes = R.string.judul_ubah_langganan
    val routeDenganArg = "$route/{$ARG_ID}"
}