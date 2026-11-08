package com.lsagwityi.cybersafecheck

import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

interface PwnedPasswordsApi {
    @GET("range/{prefix}")
    suspend fun checkRange(
        @Path("prefix") prefix: String
    ): ResponseBody
}

object PwnedPasswordsClient {
    private const val BASE_URL = "https://api.pwnedpasswords.com/"
    val api: PwnedPasswordsApi by lazy {
        Retrofit.Builder().baseUrl(BASE_URL).addConverterFactory(
                ScalarsConverterFactory.create()
            ).build().create(PwnedPasswordsApi::class.java)
    }
}