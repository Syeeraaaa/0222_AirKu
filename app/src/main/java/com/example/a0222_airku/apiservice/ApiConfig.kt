package com.example.a0222_airku.apiservice

import com.example.a0222_airku.repository.SessionManager
import com.example.airku.apiservice.ApiService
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

// Semua konfigurasi koneksi ke backend ada di sini
object ApiConfig {

    const val BASE_URL = "http://10.0.2.2:3000/"
    fun buatService(session: SessionManager): ApiService {
        val klien = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(session))               // tempel access token
            .authenticator(TokenAuthenticator(session, BASE_URL))   // 401 -> refresh token otomatis
            // BASIC: hanya mencatat alamat dan kode status, token tidak ikut tercatat (SRS 5.3)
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