package com.example.a0222_airku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Pesanan dari backend
@Serializable
data class DataPesanan(
    val id: Int,
    @SerialName("user_id") val userId: Int = 0,
    @SerialName("produk_id") val produkId: Int = 0,
    @SerialName("alamat_id") val alamatId: Int = 0,
    val jumlah: Int,
    @SerialName("total_harga") val totalHarga: Int,
    val catatan: String? = null,
    val status: String,
    @SerialName("foto_bukti") val fotoBukti: String? = null,
    @SerialName("tanggal_pesan") val tanggalPesan: String = "",
    val user: DataRingkasUser? = null,
    val produk: DataRingkasProduk? = null,
    val alamat: DataRingkasAlamat? = null,
    @SerialName("riwayat_status") val riwayatStatus: List<DataRiwayatStatus> = emptyList(),
)

// Satu tahap di stepper riwayat status (REQ-PSN-04)
@Serializable
data class DataRiwayatStatus(
    val status: String,
    val selesai: Boolean,
)

// Body POST /pesanan
// Pesanan biasa: produkId, jumlah, alamatId. Pesan Sekarang: langgananId saja.
@Serializable
data class DataPesananRequest(
    @SerialName("produk_id") val produkId: Int? = null,
    val jumlah: Int? = null,
    @SerialName("alamat_id") val alamatId: Int? = null,
    @SerialName("langganan_id") val langgananId: Int? = null,
    val catatan: String? = null,
)

// Body PATCH /pesanan/{id}/status
@Serializable
data class DataStatusPesananRequest(
    val status: String,
    @SerialName("foto_bukti") val fotoBukti: String? = null,
)