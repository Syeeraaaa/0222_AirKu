package com.example.a0222_airku.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.a0222_airku.apiservice.JsonAirKu
import com.example.a0222_airku.modeldata.DataLoginResponse
import com.example.a0222_airku.modeldata.DataUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString

private val Context.dataStoreSesi by preferencesDataStore(name = "sesi_airku")

// Menyimpan token dan data user di penyimpanan lokal (DataStore), bukan Room (REQ-AUT-05)
class SessionManager(private val context: Context) {

    private object Kunci {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val USER = stringPreferencesKey("user")
    }

    val accessToken: Flow<String?> = context.dataStoreSesi.data.map { it[Kunci.ACCESS_TOKEN] }
    val refreshToken: Flow<String?> = context.dataStoreSesi.data.map { it[Kunci.REFRESH_TOKEN] }
    val user: Flow<DataUser?> = context.dataStoreSesi.data.map { pref ->
        pref[Kunci.USER]?.let { runCatching { JsonAirKu.decodeFromString<DataUser>(it) }.getOrNull() }
    }

    suspend fun simpanLogin(data: DataLoginResponse) {
        context.dataStoreSesi.edit {
            it[Kunci.ACCESS_TOKEN] = data.accessToken
            it[Kunci.REFRESH_TOKEN] = data.refreshToken
            it[Kunci.USER] = JsonAirKu.encodeToString(data.user)
        }
    }

    suspend fun simpanAccessToken(token: String, user: DataUser) {
        context.dataStoreSesi.edit {
            it[Kunci.ACCESS_TOKEN] = token
            it[Kunci.USER] = JsonAirKu.encodeToString(user)
        }
    }

    suspend fun simpanUser(user: DataUser) {
        context.dataStoreSesi.edit { it[Kunci.USER] = JsonAirKu.encodeToString(user) }
    }

    suspend fun hapus() {
        context.dataStoreSesi.edit { it.clear() }
    }

    // Dipakai interceptor OkHttp (berjalan di thread jaringan, bukan coroutine)
    fun ambilAccessTokenSekarang(): String? = runBlocking { accessToken.first() }
    fun ambilRefreshTokenSekarang(): String? = runBlocking { refreshToken.first() }
}