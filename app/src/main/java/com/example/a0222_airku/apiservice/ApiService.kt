package com.example.airku.apiservice

import com.example.a0222_airku.modeldata.DataLogin
import com.example.a0222_airku.modeldata.DataLoginResponse
import com.example.a0222_airku.modeldata.DataRefresh
import com.example.a0222_airku.modeldata.DataRefreshResponse
import com.example.a0222_airku.modeldata.DataRegister
import com.example.a0222_airku.modeldata.DataResponse
import com.example.a0222_airku.modeldata.DataUser
import kotlinx.serialization.json.JsonElement
import retrofit2.http.Body
import retrofit2.http.POST


interface ApiService {

    // ===== Autentikasi =====
    @POST("auth/register")
    suspend fun register(@Body body: DataRegister): DataResponse<DataUser>

    @POST("auth/login")
    suspend fun login(@Body body: DataLogin): DataResponse<DataLoginResponse>

    @POST("auth/refresh")
    suspend fun refresh(@Body body: DataRefresh): DataResponse<DataRefreshResponse>

    @POST("auth/logout")
    suspend fun logout(@Body body: DataRefresh): DataResponse<JsonElement>
}