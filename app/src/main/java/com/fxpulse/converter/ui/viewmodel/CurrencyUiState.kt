package com.fxpulse.converter.ui.viewmodel

import com.fxpulse.converter.data.model.CurrencyItem

/**
 * Immutable UI state snapshot emitted by [CurrencyViewModel] and observed by Compose.
 *
 * @property allCurrencies Full list of available currencies (catalog + any extra codes from the API).
 * @property selectedCodes Ordered set of ISO currency codes currently pinned for simultaneous conversion.
 * @property baseCurrency ISO code of the currency whose amount the user is actively editing.
 * @property baseAmountInput Raw text entered in the base currency input field (preserves decimals/typing state).
 * @property rates Latest exchange rates keyed by ISO code, relative to [baseCurrency].
 * @property searchQuery Active filter query matched against country name, currency name, or ISO code.
 * @property lastRefreshDisplay Formatted local timestamp of the most recent successful sync.
 * @property lastRefreshMillis Epoch millis of the most recent successful sync, used for the live
 *   "(30s ago)" style relative age in the top bar. Null until the first sync succeeds.
 * @property isLoading True while a live rate fetch is in flight.
 * @property errorMessage Non-null message if the latest refresh failed.
 */
data class CurrencyUiState(
    val allCurrencies: List<CurrencyItem> = emptyList(),
    val selectedCodes: List<String> = listOf("USD", "EUR", "GBP", "SGD", "JPY", "KRW"),
    val baseCurrency: String = "USD",
    val baseAmountInput: String = "100",
    val rates: Map<String, Double> = emptyMap(),
    val searchQuery: String = "",
    val lastRefreshDisplay: String = "Not synced yet",
    val lastRefreshMillis: Long? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    /**
     * Parses [baseAmountInput] safely into a Double, falling back to 0.0 when blank or invalid.
     */
    val parsedBaseAmount: Double
        get() = baseAmountInput.toDoubleOrNull() ?: 0.0

    /**
     * Computes the list of currencies currently visible in the search/picker drawer or list.
     */
    val filteredCatalog: List<CurrencyItem>
        get() = allCurrencies.filter { it.matchesQuery(searchQuery) }
}
