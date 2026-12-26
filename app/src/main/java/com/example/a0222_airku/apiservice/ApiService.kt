package com.example.a0222_airku.apiservice

import com.example.a0222_airku.modeldata.DataAlamat
import com.example.a0222_airku.modeldata.DataAlamatRequest
import com.example.a0222_airku.modeldata.DataDetailPelanggan
import com.example.a0222_airku.modeldata.DataLangganan
import com.example.a0222_airku.modeldata.DataLanggananRequest
import com.example.a0222_airku.modeldata.DataLogin
import com.example.a0222_airku.modeldata.DataLoginResponse
import com.example.a0222_airku.modeldata.DataPelangganRequest
import com.example.a0222_airku.modeldata.DataPesanan
import com.example.a0222_airku.modeldata.DataPesananRequest
import com.example.a0222_airku.modeldata.DataProduk
import com.example.a0222_airku.modeldata.DataProdukRequest
import com.example.a0222_airku.modeldata.DataRefresh
import com.example.a0222_airku.modeldata.DataRefreshResponse
import com.example.a0222_airku.modeldata.DataRegister
import com.example.a0222_airku.modeldata.DataResponse
import com.example.a0222_airku.modeldata.DataStatusPesananRequest
import com.example.a0222_airku.modeldata.DataUpload
import com.example.a0222_airku.modeldata.DataUser
import kotlinx.serialization.json.JsonElement
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

// Parameter @Query yang bernilai null tidak ikut dikirim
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

    // ===== Produk =====
    @GET("produk")
    suspend fun daftarProduk(
        @Query("search") search: String?,
        @Query("jenis") jenis: String?,
        @Query("status") status: String?,
    ): DataResponse<List<DataProduk>>

    @GET("produk/{id}")
    suspend fun detailProduk(@Path("id") id: Int): DataResponse<DataProduk>

    @POST("produk")
    suspend fun tambahProduk(@Body body: DataProdukRequest): DataResponse<DataProduk>

    @PUT("produk/{id}")
    suspend fun ubahProduk(@Path("id") id: Int, @Body body: DataProdukRequest): DataResponse<DataProduk>

    @DELETE("produk/{id}")
    suspend fun hapusProduk(@Path("id") id: Int): DataResponse<JsonElement>

    // ===== Upload foto (produk & bukti pengantaran) =====
    @Multipart
    @POST("upload")
    suspend fun uploadFoto(@Part foto: MultipartBody.Part): DataResponse<DataUpload>

    // ===== Alamat =====
    @GET("alamat")
    suspend fun daftarAlamat(@Query("search") search: String?): DataResponse<List<DataAlamat>>

    @POST("alamat")
    suspend fun tambahAlamat(@Body body: DataAlamatRequest): DataResponse<DataAlamat>

    @PUT("alamat/{id}")
    suspend fun ubahAlamat(@Path("id") id: Int, @Body body: DataAlamatRequest): DataResponse<DataAlamat>

    @DELETE("alamat/{id}")
    suspend fun hapusAlamat(@Path("id") id: Int): DataResponse<JsonElement>

    // ===== Pelanggan / Profil =====
    @GET("pelanggan")
    suspend fun daftarPelanggan(
        @Query("search") search: String?,
        @Query("status") status: String?,
    ): DataResponse<List<DataUser>>

    @GET("pelanggan/{id}")
    suspend fun detailPelanggan(@Path("id") id: Int): DataResponse<DataDetailPelanggan>

    @POST("pelanggan")
    suspend fun tambahPelanggan(@Body body: DataPelangganRequest): DataResponse<DataUser>

    @PUT("pelanggan/{id}")
    suspend fun ubahPelanggan(@Path("id") id: Int, @Body body: DataPelangganRequest): DataResponse<DataUser>

    @DELETE("pelanggan/{id}")
    suspend fun hapusPelanggan(@Path("id") id: Int): DataResponse<JsonElement>

    // ===== Pesanan =====
    @GET("pesanan")
    suspend fun daftarPesanan(
        @Query("search") search: String?,
        @Query("status") status: String?,
        @Query("tanggal") tanggal: String?,
    ): DataResponse<List<DataPesanan>>

    @GET("pesanan/{id}")
    suspend fun detailPesanan(@Path("id") id: Int): DataResponse<DataPesanan>

    @POST("pesanan")
    suspend fun buatPesanan(@Body body: DataPesananRequest): DataResponse<DataPesanan>

    @PATCH("pesanan/{id}/status")
    suspend fun ubahStatusPesanan(@Path("id") id: Int, @Body body: DataStatusPesananRequest): DataResponse<DataPesanan>

    @DELETE("pesanan/{id}")
    suspend fun hapusPesanan(@Path("id") id: Int): DataResponse<JsonElement>

    // ===== Langganan =====
    @GET("langganan")
    suspend fun daftarLangganan(
        @Query("search") search: String?,
        @Query("status") status: String?,
    ): DataResponse<List<DataLangganan>>

    @POST("langganan")
    suspend fun tambahLangganan(@Body body: DataLanggananRequest): DataResponse<DataLangganan>

    @PUT("langganan/{id}")
    suspend fun ubahLangganan(@Path("id") id: Int, @Body body: DataLanggananRequest): DataResponse<DataLangganan>

    @DELETE("langganan/{id}")
    suspend fun hapusLangganan(@Path("id") id: Int): DataResponse<JsonElement>
}