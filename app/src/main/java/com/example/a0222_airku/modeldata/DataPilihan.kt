package com.example.a0222_airku.modeldata

// Nilai yang dikirim/diterima dari backend (bukan teks tampilan).
object Konstanta {
    // Produk
    val JENIS_PRODUK = listOf("Galon Isi Ulang", "Galon Baru", "Segel/Tutup")
    const val PRODUK_AKTIF = "aktif"
    const val PRODUK_NONAKTIF = "nonaktif"

    // Akun pelanggan
    const val AKUN_AKTIF = "aktif"
    const val AKUN_NONAKTIF = "nonaktif"

    // Pesanan
    const val MENUNGGU = "Menunggu"
    const val DIPROSES = "Diproses"
    const val DIANTAR = "Diantar"
    const val SELESAI = "Selesai"
    const val DIBATALKAN = "Dibatalkan"
    val URUTAN_STATUS = listOf(MENUNGGU, DIPROSES, DIANTAR, SELESAI)
    val STATUS_PESANAN = listOf(MENUNGGU, DIPROSES, DIANTAR, SELESAI, DIBATALKAN)

    // Langganan
    const val HARIAN = "harian"
    const val MINGGUAN = "mingguan"
    val FREKUENSI = listOf(HARIAN, MINGGUAN)
    val HARI = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
    const val LANGGANAN_AKTIF = "Aktif"
    const val LANGGANAN_JEDA = "Jeda"
    const val LANGGANAN_BERHENTI = "Berhenti"
    val STATUS_LANGGANAN = listOf(LANGGANAN_AKTIF, LANGGANAN_JEDA, LANGGANAN_BERHENTI)
}