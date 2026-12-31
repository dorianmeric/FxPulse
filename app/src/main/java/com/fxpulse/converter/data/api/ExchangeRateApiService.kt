package com.fxpulse.converter.data.api

import com.fxpulse.converter.data.model.ExchangeRateResponse
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * Retrofit service interface defining the live FX rate endpoints.
 * Uses the open, API-key-free v6 endpoint from ExchangeRate-API.
 */
interface ExchangeRateApiService {

    /**
     * Fetches the latest exchange rates relative to the specified [baseCurrency].
     *
     * @param baseCurrency 3-letter ISO 4217 currency code (e.g., "USD", "SGD").
     * @return [ExchangeRateResponse] containing the rates map and server update timestamp.
     */
    @GET("v6/latest/{base}")
    suspend fun getLatestRates(
        @Path("base") baseCurrency: String
    ): ExchangeRateResponse
}
