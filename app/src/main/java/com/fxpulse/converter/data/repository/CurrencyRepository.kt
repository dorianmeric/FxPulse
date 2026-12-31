package com.fxpulse.converter.data.repository

import com.fxpulse.converter.data.api.ExchangeRateApiService
import com.fxpulse.converter.data.api.RetrofitClient
import com.fxpulse.converter.data.model.ExchangeRateResponse

/**
 * Repository mediating between the UI ViewModel and the remote exchange-rate API.
 * Wraps network requests in Kotlin [Result] so callers handle failures cleanly without try/catch clutter.
 */
class CurrencyRepository(
    private val apiService: ExchangeRateApiService = RetrofitClient.apiService
) {

    /**
     * Fetches live exchange rates for [baseCurrency] and validates that the API returned "success".
     *
     * @param baseCurrency 3-letter ISO code for the reference currency.
     * @return [Result.success] containing [ExchangeRateResponse], or [Result.failure] on network/API error.
     */
    suspend fun fetchRates(baseCurrency: String): Result<ExchangeRateResponse> {
        return try {
            // Execute the suspend Retrofit GET call off the main thread.
            val response = apiService.getLatestRates(baseCurrency.uppercase())
            // Verify API-level status before accepting the payload.
            if (response.result.equals("success", ignoreCase = true) && response.rates.isNotEmpty()) {
                Result.success(response)
            } else {
                Result.failure(IllegalStateException("API returned status: ${response.result}"))
            }
        } catch (e: Exception) {
            // Return wrapped exception so the ViewModel can surface a user-friendly error message.
            Result.failure(e)
        }
    }
}
