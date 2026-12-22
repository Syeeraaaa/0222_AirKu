package com.example.a0222_airku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ---------- Dikirim ke backend ----------
@Serializable
data class DataLogin(val email: String, val password: String)

@Serializable
data class DataRegister(
    val nama: String,
    val email: String,
    @SerialName("no_hp") val noHp: String,
    val password: String,
)

@Serializable
data class DataRefresh(@SerialName("refresh_token") val refreshToken: String)

// ---------- Diterima dari backend (isi "data") ----------
@Serializable
data class DataLoginResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    val user: DataUser,
)

@Serializable
data class DataRefreshResponse(
    @SerialName("access_token") val accessToken: String,
    val user: DataUser,
)