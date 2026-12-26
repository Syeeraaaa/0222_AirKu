package com.example.a0222_airku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Langganan dari backend
@Serializable
data class DataLangganan(
    val id: Int,
    @SerialName("user_id") val userId: Int = 0,
    @SerialName("produk_id") val produkId: Int = 0,
    @SerialName("alamat_id") val alamatId: Int = 0,
    val jumlah: Int,
    val frekuensi: String,
    val hari: String? = null,
    @SerialName("tanggal_mulai") val tanggalMulai: String,
    val status: String,
    val user: DataRingkasUser? = null,
    val produk: DataRingkasProduk? = null,
    val alamat: DataRingkasAlamat? = null,
    @SerialName("jatuh_tempo") val jatuhTempo: Boolean = false,
    @SerialName("sudah_dipesan_hari_ini") val sudahDipesanHariIni: Boolean = false,
    @SerialName("bisa_pesan") val bisaPesan: Boolean = false,
)

// Body POST /langganan dan PUT /langganan/{id}. Field null tidak ikut dikirim.
@Serializable
data class DataLanggananRequest(
    @SerialName("produk_id") val produkId: Int? = null,
    val jumlah: Int? = null,
    @SerialName("alamat_id") val alamatId: Int? = null,
    val frekuensi: String? = null,
    val hari: String? = null,
    @SerialName("tanggal_mulai") val tanggalMulai: String? = null,
    val status: String? = null,
)