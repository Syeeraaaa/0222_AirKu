package com.example.a0222_airku.repository


import com.example.a0222_airku.apiservice.JsonAirKu
import com.example.a0222_airku.modeldata.DataMessage
import com.example.a0222_airku.modeldata.DataResponse
import com.example.a0222_airku.modeldata.Hasil
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

// Membungkus pemanggilan API supaya ViewModel cukup menangani Sukses atau Gagal
suspend fun <T> panggilApi(blok: suspend () -> DataResponse<T>): Hasil<T> = try {
    val respon = blok()
    @Suppress("UNCHECKED_CAST")
    Hasil.Sukses(respon.data as T, respon.message)
} catch (e: HttpException) {
    // 400/401/403/404 dari backend: ambil pesan dan error per field
    val isi = e.response()?.errorBody()?.string()
    val gagal = isi?.let { runCatching { JsonAirKu.decodeFromString<DataMessage>(it) }.getOrNull() }
    Hasil.Gagal(gagal?.message, gagal?.errors.orEmpty(), e.code())
} catch (e: IOException) {
    Hasil.Gagal(null) // tidak bisa terhubung ke server
} catch (e: SerializationException) {
    Hasil.Gagal(null)
}