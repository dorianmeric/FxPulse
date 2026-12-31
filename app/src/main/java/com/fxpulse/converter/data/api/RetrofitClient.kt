package com.fxpulse.converter.data.api

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Singleton provider for the Retrofit HTTP client.
 * Configures sensible connect/read timeouts so mobile networks fail fast instead of hanging.
 */
object RetrofitClient {

    private const val BASE_URL = "https://open.er-api.com/"

    // Shared OkHttpClient with 15-second timeouts.
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Lazily instantiated [ExchangeRateApiService] ready for coroutine suspend calls.
     */
    val apiService: ExchangeRateApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ExchangeRateApiService::class.java)
    }
}
