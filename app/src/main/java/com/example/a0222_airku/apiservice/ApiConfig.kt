package com.example.a0222_airku.apiservice

import com.example.a0222_airku.repository.SessionManager
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

// Pengaturan JSON: abaikan field yang tidak dikenal supaya tidak crash
val JsonAirKu = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    coerceInputValues = true
}

// bagian ini untuk konfigurasi koneksi ke backend
object ApiConfig {

    // Alamat backend
    // Emulator       : http://10.0.2.2:3000/
    // HP + kabel USB : http://localhost:3000/  (jalankan dulu: adb reverse tcp:3000 tcp:3000)
    // HP + WiFi      : http://IP-LAPTOP:3000/
    const val BASE_URL = "http://10.0.2.2:3000/"

    // Foto disimpan backend di folder uploads (REQ-FIL-04)
    fun urlFoto(namaFile: String): String = BASE_URL + "uploads/" + namaFile

    fun buatService(session: SessionManager): ApiService {
        val klien = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(session))               // tempel access token
            .authenticator(TokenAuthenticator(session, BASE_URL))   // 401 -> refresh token otomatis
            // BASIC: hanya mencatat alamat dan kode status, token tidak ikut tercatat
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(klien)
            .addConverterFactory(JsonAirKu.asConverterFactory("application/json".toMediaType()))
            .build()

        return retrofit.create(ApiService::class.java)
    }
}