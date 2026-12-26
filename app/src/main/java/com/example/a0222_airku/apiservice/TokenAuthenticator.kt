package com.example.a0222_airku.apiservice

import com.example.a0222_airku.modeldata.DataRefresh
import com.example.a0222_airku.repository.SessionManager
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.IOException

// Dipanggil OkHttp saat backend menjawab 401 (access token kedaluwarsa).
// Minta access token baru memakai refresh token, lalu ulangi request (REQ-AUT-06).
// Kalau refresh token juga tidak valid, sesi dihapus -> PetaNavigasi pindah ke Login.
class TokenAuthenticator(
    private val session: SessionManager,
    baseUrl: String,
) : Authenticator {

    // Retrofit terpisah tanpa interceptor supaya tidak berputar-putar
    private val serviceRefresh: ApiService = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(OkHttpClient())
        .addConverterFactory(JsonAirKu.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(ApiService::class.java)

    override fun authenticate(route: Route?, response: Response): Request? {
        // 401 dari login/refresh/logout bukan karena token kedaluwarsa
        if (response.request.url.encodedPath.contains("/auth/")) return null
        // sudah pernah dicoba ulang -> berhenti
        if (response.priorResponse != null) return null

        synchronized(this) {
            // kalau request lain sudah berhasil refresh, pakai token yang baru
            val tokenDipakai = response.request.header("Authorization")?.removePrefix("Bearer ")
            val tokenSekarang = session.ambilAccessTokenSekarang()
            if (tokenSekarang != null && tokenSekarang != tokenDipakai) {
                return response.request.newBuilder().header("Authorization", "Bearer $tokenSekarang").build()
            }

            val refreshToken = session.ambilRefreshTokenSekarang() ?: return null
            return runBlocking {
                try {
                    val data = serviceRefresh.refresh(DataRefresh(refreshToken)).data
                    if (data == null) {
                        null
                    } else {
                        session.simpanAccessToken(data.accessToken, data.user)
                        response.request.newBuilder().header("Authorization", "Bearer ${data.accessToken}").build()
                    }
                } catch (e: HttpException) {
                    if (e.code() == 401) session.hapus()
                    null
                } catch (e: IOException) {
                    null
                }
            }
        }
    }
}