package com.example.a0222_airku.apiservice

import com.example.a0222_airku.repository.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

// Menempelkan "Authorization: Bearer <access_token>" ke setiap request
class AuthInterceptor(private val session: SessionManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = session.ambilAccessTokenSekarang()
        val request = if (token != null) {
            chain.request().newBuilder().header("Authorization", "Bearer $token").build()
        } else {
            chain.request()
        }
        return chain.proceed(request)
    }
}