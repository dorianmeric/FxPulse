package com.fxpulse.converter.data.repository

import android.content.Context
import org.json.JSONObject

/**
 * Small on-disk cache holding the last successful exchange-rate snapshot.
 * Lets the app keep converting with the last good rates when a refresh fails or when it starts
 * without a connection.
 */
class RateCache(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /**
     * @property base ISO code the [rates] are relative to.
     * @property rates Conversion factors keyed by ISO code.
     * @property savedAtMillis Wall-clock time the snapshot was successfully fetched.
     */
    data class Snapshot(
        val base: String,
        val rates: Map<String, Double>,
        val savedAtMillis: Long
    )

    fun save(base: String, rates: Map<String, Double>, savedAtMillis: Long = System.currentTimeMillis()) {
        val json = JSONObject().apply {
            put(KEY_BASE, base)
            put(KEY_SAVED_AT, savedAtMillis)
            put(KEY_RATES, JSONObject(rates as Map<*, *>))
        }
        prefs.edit().putString(KEY_SNAPSHOT, json.toString()).apply()
    }

    fun load(): Snapshot? {
        val raw = prefs.getString(KEY_SNAPSHOT, null) ?: return null
        return try {
            val json = JSONObject(raw)
            val base = json.optString(KEY_BASE)
            val savedAt = json.optLong(KEY_SAVED_AT, 0L)
            val ratesJson = json.optJSONObject(KEY_RATES) ?: return null
            val rates = buildMap {
                ratesJson.keys().forEach { code ->
                    val value = ratesJson.optDouble(code, Double.NaN)
                    if (value.isFinite() && value > 0.0) put(code, value)
                }
            }
            if (base.isBlank() || savedAt <= 0L || rates.isEmpty()) null else Snapshot(base, rates, savedAt)
        } catch (e: Exception) {
            // Corrupted cache: ignore it and let the next successful refresh replace it.
            null
        }
    }

    private companion object {
        const val PREFS_NAME = "fx_rates_cache"
        const val KEY_SNAPSHOT = "snapshot"
        const val KEY_BASE = "base"
        const val KEY_SAVED_AT = "saved_at"
        const val KEY_RATES = "rates"
    }
}
