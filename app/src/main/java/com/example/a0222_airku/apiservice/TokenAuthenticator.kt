package com.example.a0222_airku.apiservice

import com.example.a0222_airku.modeldata.DataRefresh
import com.example.a0222_airku.modeldata.DataRefreshResponse
import com.example.a0222_airku.modeldata.DataResponse
import com.example.a0222_airku.repository.SessionManager
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import java.io.IOException

// bagian ini untuk kalau backend menjawab 401 (access token kedaluwarsa),
// minta access token baru memakai refresh token, lalu ulangi request-nya.
// Kalau refresh token juga sudah tidak berlaku, sesi dihapus -> aplikasi kembali ke Login.
class TokenAuthenticator(
    private val session: SessionManager,
    private val baseUrl: String,
) : Authenticator {

    // Klien terpisah tanpa interceptor/authenticator supaya tidak berputar terus
    private val klienPolos = OkHttpClient()

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        // Login/register/refresh yang gagal tidak perlu di-refresh
        if (path.endsWith("auth/login") || path.endsWith("auth/register") || path.endsWith("auth/refresh")) return null
        // Sudah dicoba sekali tapi tetap 401 -> berhenti
        if (response.priorResponse != null) return null

        synchronized(this) {
            // Kalau request lain sudah berhasil refresh duluan, pakai token barunya saja
            val tokenDipakai = response.request.header("Authorization")?.removePrefix("Bearer ")
            val tokenSekarang = session.ambilAccessTokenSekarang()
            if (tokenSekarang != null && tokenSekarang != tokenDipakai) {
                return response.request.newBuilder().header("Authorization", "Bearer $tokenSekarang").build()
            }

            val refreshToken = session.ambilRefreshTokenSekarang() ?: return null
            val body = JsonAirKu.encodeToString(DataRefresh(refreshToken))
                .toRequestBody("application/json".toMediaType())
            val requestRefresh = Request.Builder().url(baseUrl + "auth/refresh").post(body).build()

            val hasil = try {
                klienPolos.newCall(requestRefresh).execute()
            } catch (e: IOException) {
                return null // gagal jaringan: jangan hapus sesi
            }

            hasil.use { r ->
                if (!r.isSuccessful) {
                    runBlocking { session.hapus() } // refresh token tidak berlaku -> keluar
                    return null
                }
                val respon = JsonAirKu.decodeFromString<DataResponse<DataRefreshResponse>>(r.body?.string().orEmpty())
                val data = respon.data ?: return null
                runBlocking { session.simpanAccessToken(data.accessToken, data.user) }
                return response.request.newBuilder().header("Authorization", "Bearer ${data.accessToken}").build()
            }
        }
    }
}