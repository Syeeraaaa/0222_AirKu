package com.example.a0222_airku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Alamat pengantaran dari backend
@Serializable
data class DataAlamat(
    val id: Int,
    @SerialName("user_id") val userId: Int = 0,
    val label: String,
    @SerialName("alamat_lengkap") val alamatLengkap: String,
    val catatan: String? = null,
    @SerialName("is_utama") val isUtama: Boolean = false,
    val user: DataRingkasUser? = null,
)

// Body POST /alamat dan PUT /alamat/{id}
// catatan "" = dikosongkan, isUtama null = tidak dikirim
@Serializable
data class DataAlamatRequest(
    val label: String,
    @SerialName("alamat_lengkap") val alamatLengkap: String,
    val catatan: String,
    @SerialName("is_utama") val isUtama: Boolean? = null,
)