package com.fxpulse.converter.data.model

import com.google.gson.annotations.SerializedName

/**
 * Maps the JSON payload returned by `https://open.er-api.com/v6/latest/{base}`.
 *
 * @property result Status string from the API ("success" or "error").
 * @property baseCode The 3-letter ISO currency code used as the reference base.
 * @property timeLastUpdateUnix Unix epoch timestamp (in seconds) when the API last updated rates.
 * @property timeLastUpdateUtc Human-readable UTC string describing the last rate update.
 * @property rates Map of ISO currency code (e.g., "SGD", "EUR") to conversion factor relative to [baseCode].
 */
data class ExchangeRateResponse(
    @SerializedName("result")
    val result: String,

    @SerializedName("base_code")
    val baseCode: String,

    @SerializedName("time_last_update_unix")
    val timeLastUpdateUnix: Long = 0L,

    @SerializedName("time_last_update_utc")
    val timeLastUpdateUtc: String = "",

    @SerializedName("rates")
    val rates: Map<String, Double> = emptyMap()
)
