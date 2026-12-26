package com.example.a0222_airku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Produk dari backend
@Serializable
data class DataProduk(
    val id: Int,
    val nama: String,
    val jenis: String,
    val deskripsi: String? = null,
    val harga: Int,
    val stok: Int,
    val foto: String? = null,
    val status: String,
)

// Body POST /produk dan PUT /produk/{id}
// deskripsi "" = dikosongkan, foto null = tidak diubah, status hanya dipakai saat ubah
@Serializable
data class DataProdukRequest(
    val nama: String,
    val jenis: String,
    val deskripsi: String,
    val harga: Int,
    val stok: Int,
    val foto: String? = null,
    val status: String? = null,
)

// Hasil POST /upload
@Serializable
data class DataUpload(
    @SerialName("nama_file") val namaFile: String,
    val url: String,
)