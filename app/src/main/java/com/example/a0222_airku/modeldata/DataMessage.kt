package com.example.a0222_airku.modeldata

import kotlinx.serialization.Serializable

// Bentuk respons gagal dari backend: { success: false, message, errors }
@Serializable
data class DataMessage(
    val success: Boolean = false,
    val message: String = "",
    val errors: Map<String, String>? = null,
)