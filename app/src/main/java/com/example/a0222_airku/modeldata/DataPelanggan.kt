package com.example.a0222_airku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Body POST /pelanggan dan PUT /pelanggan/{id}.
// Field yang null tidak ikut dikirim (explicitNulls = false di JsonAirKu).
@Serializable
data class DataPelangganRequest(
    val nama: String,
    @SerialName("no_hp") val noHp: String,
    val password: String? = null,
    val email: String? = null,
    val status: String? = null,
)

// GET /pelanggan/{id}: data diri + alamat + riwayat pesanan (REQ-PLG-02)
@Serializable
data class DataDetailPelanggan(
    val id: Int,
    val nama: String,
    val email: String,
    @SerialName("no_hp") val noHp: String,
    val role: String,
    val status: String,
    @SerialName("created_at") val createdAt: String? = null,
    val alamat: List<DataAlamat> = emptyList(),
    val pesanan: List<DataPesanan> = emptyList(),
)