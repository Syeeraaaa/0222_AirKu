package com.example.a0222_airku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Nilai peran dan status dari backend
const val PERAN_ADMIN = "admin"
const val STATUS_AKTIF = "aktif"

// Data user dari backend (admin atau pelanggan)
@Serializable
data class DataUser(
    val id: Int,
    val nama: String,
    val email: String,
    @SerialName("no_hp") val noHp: String,
    val role: String,
    val status: String,
    @SerialName("created_at") val createdAt: String? = null,
)