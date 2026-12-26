package com.example.a0222_airku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Data singkat yang ikut di dalam pesanan, langganan, dan alamat (hasil include di backend)
@Serializable
data class DataRingkasUser(
    val id: Int,
    val nama: String,
    @SerialName("no_hp") val noHp: String? = null,
)

@Serializable
data class DataRingkasProduk(
    val id: Int,
    val nama: String,
    val jenis: String? = null,
    val harga: Int? = null,
    val foto: String? = null,
    val status: String? = null,
)

@Serializable
data class DataRingkasAlamat(
    val id: Int,
    val label: String,
    @SerialName("alamat_lengkap") val alamatLengkap: String? = null,
    val catatan: String? = null,
)