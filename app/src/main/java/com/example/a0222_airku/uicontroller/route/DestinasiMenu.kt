package com.example.a0222_airku.uicontroller.route

import com.example.a0222_airku.R

// ===== Menu Pelanggan =====
object DestinasiPesananSaya : DestinasiNavigasi {
    override val route = "pesanan_saya"
    override val titleRes = R.string.judul_pesanan_saya
}

object DestinasiLanggananSaya : DestinasiNavigasi {
    override val route = "langganan_saya"
    override val titleRes = R.string.judul_langganan_saya
}

object DestinasiAlamatSaya : DestinasiNavigasi {
    override val route = "alamat_saya"
    override val titleRes = R.string.judul_alamat_saya
}

// ===== Menu Admin =====
object DestinasiKelolaProduk : DestinasiNavigasi {
    override val route = "kelola_produk"
    override val titleRes = R.string.judul_kelola_produk
}

object DestinasiKelolaPelanggan : DestinasiNavigasi {
    override val route = "kelola_pelanggan"
    override val titleRes = R.string.judul_kelola_pelanggan
}

object DestinasiLanggananAdmin : DestinasiNavigasi {
    override val route = "langganan_admin"
    override val titleRes = R.string.judul_langganan_pelanggan
}

// ===== Profil (Admin dan Pelanggan) =====
object DestinasiProfil : DestinasiNavigasi {
    override val route = "profil"
    override val titleRes = R.string.judul_profil
}

object DestinasiUbahProfil : DestinasiNavigasi {
    override val route = "ubah_profil"
    override val titleRes = R.string.judul_ubah_profil
}