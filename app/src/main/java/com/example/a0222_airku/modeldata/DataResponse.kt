package com.example.a0222_airku.modeldata

import kotlinx.serialization.Serializable

// Bentuk respons sukses dari backend: { success, message, data }
@Serializable
data class DataResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null,
)