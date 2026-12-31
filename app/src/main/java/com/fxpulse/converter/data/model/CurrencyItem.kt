package com.fxpulse.converter.data.model

/**
 * Represents a single world currency available for selection and conversion.
 *
 * @property code 3-letter ISO 4217 currency code (e.g., "USD", "SGD").
 * @property name Full English name of the currency (e.g., "Singapore Dollar").
 * @property country Primary country or region associated with the currency, used for search filtering.
 * @property flag Emoji flag representing the currency's primary nation or bloc.
 */
data class CurrencyItem(
    val code: String,
    val name: String,
    val country: String,
    val flag: String
) {
    /**
     * Evaluates whether this currency matches a user's search query.
     * Matches case-insensitively against the ISO code, currency name, or country/region.
     */
    fun matchesQuery(query: String): Boolean {
        // Empty or blank queries match every currency so the full list is visible.
        if (query.isBlank()) return true
        // Trim whitespace and normalize case once for predictable comparisons.
        val normalized = query.trim().lowercase()
        return code.lowercase().contains(normalized) ||
            name.lowercase().contains(normalized) ||
            country.lowercase().contains(normalized)
    }
}
