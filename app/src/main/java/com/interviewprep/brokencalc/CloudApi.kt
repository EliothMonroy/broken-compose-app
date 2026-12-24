package com.interviewprep.brokencalc

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

@Serializable
data class LoginRequest(val user: String)

@Serializable
data class RefreshRequest(val refreshToken: String)

@Serializable
data class TokenResponse(val accessToken: String, val refreshToken: String, val expiresInSeconds: Int)

@Serializable
data class AccountResponse(val name: String)

@Serializable
data class DevicesResponse(val devices: List<String>)

@Serializable
data class HistoryResponse(val entries: List<String>)

@Serializable
data class UploadRequest(val entries: List<String>)

@Serializable
data class UploadResponse(val saved: Int, val total: Int)

interface CloudApi {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): TokenResponse

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): TokenResponse

    @GET("account")
    suspend fun account(): AccountResponse

    @GET("devices")
    suspend fun devices(): DevicesResponse

    @GET("history")
    suspend fun download(): retrofit2.Response<HistoryResponse>

    @POST("history")
    suspend fun upload(@Body body: UploadRequest): UploadResponse
}

// who's signed in right now
object Session {
    var accessToken = ""
    var refreshToken = ""
    var expiresAt = 0L

    fun save(tokens: TokenResponse) {
        accessToken = tokens.accessToken
        refreshToken = tokens.refreshToken
        expiresAt = System.currentTimeMillis() + tokens.expiresInSeconds * 1000
    }

    fun clear() {
        accessToken = ""
        refreshToken = ""
        expiresAt = 0L
    }
}

// takes care of auth so nobody else has to think about it
class TokenInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .header("Authorization", "Bearer " + Session.accessToken)
            .build()
        return chain.proceed(request)
    }
}

// not in NetworkModule, that one is for the converter
object CloudClient {
    private val http = OkHttpClient.Builder()
        .dns(CloudDns)
        .socketFactory(CloudSocketFactory)
        .addInterceptor(TokenInterceptor())
        .readTimeout(3, TimeUnit.SECONDS) // nobody waits longer than that
        .build()

    val api: CloudApi = Retrofit.Builder()
        .baseUrl("http://" + CLOUD_HOST + "/")
        .client(http)
        .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(CloudApi::class.java)
}
