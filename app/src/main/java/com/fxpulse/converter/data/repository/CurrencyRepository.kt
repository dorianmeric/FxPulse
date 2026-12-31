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
        val base = baseCurrency.uppercase()
        return try {
            // Execute the suspend Retrofit GET call off the main thread.
            val response = apiService.getLatestRates(base)
            // Only accept data that is actually usable for this base currency.
            if (isUsable(response, base)) {
                Result.success(response)
            } else {
                Result.failure(IllegalStateException("API returned unusable rate data"))
            }
        } catch (e: Exception) {
            // Return wrapped exception so the ViewModel can surface a user-friendly error message.
            Result.failure(e)
        }
    }

    /**
     * A payload is only accepted when the API reported success for the requested base currency and
     * every rate is a positive, finite number. Anything else is treated as a failed refresh so the
     * app keeps showing the last good rates.
     */
    private fun isUsable(response: ExchangeRateResponse, expectedBase: String): Boolean {
        if (!response.result.equals("success", ignoreCase = true)) return false
        if (!response.baseCode.equals(expectedBase, ignoreCase = true)) return false
        if (response.rates.isEmpty()) return false
        return response.rates.values.none { !it.isFinite() || it <= 0.0 }
    }
}
