package com.fxpulse.converter.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fxpulse.converter.data.model.CurrencyCatalog
import com.fxpulse.converter.data.repository.CurrencyRepository
import com.fxpulse.converter.data.repository.RateCache
import com.fxpulse.converter.data.repository.SettingsStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Holds and manages all UI state for the multi-currency converter screen.
 * Performs live rate fetching, unlimited currency selection, search filtering,
 * and simultaneous cross-rate conversion across all selected currencies.
 */
class CurrencyViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: CurrencyRepository = CurrencyRepository(),
    private val rateCache: RateCache = RateCache(application),
    private val settingsStore: SettingsStore = SettingsStore(application)
) : AndroidViewModel(application) {

    companion object {
        /** Rates older than this are refreshed automatically while the app is open. */
        const val AUTO_REFRESH_AFTER_MILLIS: Long = 60L * 60L * 1000L
    }

    // Private mutable backing flow; exposed publicly as read-only StateFlow.
    private val _uiState = MutableStateFlow(
        CurrencyUiState(
            allCurrencies = CurrencyCatalog.allSorted()
        )
    )
    val uiState: StateFlow<CurrencyUiState> = _uiState.asStateFlow()

    // User preferences (theme, font size, currency info level), loaded from disk on start.
    private val _settings = MutableStateFlow(settingsStore.load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    // Number formatter for displaying converted amounts with commas and at most 2 decimal places.
    private val amountFormatter = DecimalFormat("#,##0.##")

    init {
        // Show the last saved rates straight away (works offline), then refresh if they are stale.
        restoreCachedRates()
        refreshRatesIfStale()
    }

    /**
     * Refreshes the rates only when there is no data yet or when the last successful sync is older
     * than [AUTO_REFRESH_AFTER_MILLIS] (1 hour).
     * Called when the app opens/resumes and then periodically while it stays in the foreground.
     *
     * This is a background top-up: it only runs when the device actually has a working connection
     * and any failure stays silent, so the user is never nagged by automatic refreshes.
     */
    fun refreshRatesIfStale(nowMillis: Long = System.currentTimeMillis()) {
        val state = _uiState.value
        if (state.isLoading) return
        val lastRefresh = state.lastRefreshMillis
        val isStale = lastRefresh == null || nowMillis - lastRefresh >= AUTO_REFRESH_AFTER_MILLIS
        if (!isStale) return
        if (!hasInternetConnection()) return
        refreshRates(silent = true)
    }

    /**
     * True when the device has an active network with validated internet access.
     */
    private fun hasInternetConnection(): Boolean {
        val connectivityManager = getApplication<Application>()
            .getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    /**
     * Loads the last successful rate snapshot from disk so the converter has data even when the
     * app starts without a connection.
     */
    private fun restoreCachedRates() {
        val snapshot = rateCache.load() ?: return
        _uiState.update { state ->
            val restoredRates = reAnchorRates(snapshot.base, state.baseCurrency, snapshot.rates)
            if (restoredRates.isEmpty()) return@update state
            val mergedCatalog = restoredRates.keys
                .map { code -> CurrencyCatalog.getOrFallback(code) }
                .sortedBy { it.code }
            state.copy(
                allCurrencies = mergedCatalog,
                rates = restoredRates,
                lastRefreshDisplay = "Updated ${formatTimestamp(snapshot.savedAtMillis)}",
                lastRefreshMillis = snapshot.savedAtMillis
            )
        }
    }

    /**
     * Converts a rate map quoted against [fromBase] so it is quoted against [toBase].
     * Returns an empty map when the conversion is not possible.
     */
    private fun reAnchorRates(
        fromBase: String,
        toBase: String,
        rates: Map<String, Double>
    ): Map<String, Double> {
        if (rates.isEmpty()) return emptyMap()
        if (fromBase.equals(toBase, ignoreCase = true)) return rates
        val factor = rates[toBase.uppercase()] ?: return emptyMap()
        if (!factor.isFinite() || factor <= 0.0) return emptyMap()
        return rates.mapValues { (_, rate) -> rate / factor }
    }

    private fun formatTimestamp(millis: Long): String =
        SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault()).format(Date(millis))

    /**
     * Explicit dark theme choice. Once set, the app no longer follows the system setting.
     */
    fun updateDarkTheme(enabled: Boolean) = updateSettings { it.copy(darkTheme = enabled) }

    /**
     * Changes the global text size multiplier.
     */
    fun updateFontScale(scale: Float) = updateSettings {
        it.copy(fontScale = scale.coerceIn(AppSettings.MIN_FONT_SCALE, AppSettings.MAX_FONT_SCALE))
    }

    /**
     * Changes how much currency info is shown under each ISO code.
     */
    fun updateInfoDetail(detail: CurrencyInfoDetail) = updateSettings { it.copy(infoDetail = detail) }

    private fun updateSettings(transform: (AppSettings) -> AppSettings) {
        _settings.update { current ->
            val updated = transform(current)
            settingsStore.save(updated)
            updated
        }
    }

    /**
     * Updates the user's search query for filtering currencies by country name or ISO code.
     */
    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    /**
     * Updates the raw text typed for the active base currency amount.
     * Restricts input to valid non-negative decimal characters.
     */
    fun onBaseAmountChanged(input: String) {
        // Allow digits and at most one decimal point so the user can type naturally.
        val sanitized = input.filter { it.isDigit() || it == '.' }
        if (sanitized.count { it == '.' } > 1) return
        _uiState.update { it.copy(baseAmountInput = sanitized) }
    }

    /**
     * Switches the active base currency to [newBaseCode] and immediately recalculates
     * all rates mathematically relative to the new base (no network wait required).
     */
    fun onBaseCurrencySelected(newBaseCode: String) {
        val current = _uiState.value
        // Ignore redundant taps on the already-active base currency.
        if (newBaseCode == current.baseCurrency) return

        // Ensure the chosen currency is included in the selected list and promote it to the top
        // so the selected currency always leads the list (and is rendered pinned above it).
        val updatedSelected = listOf(newBaseCode) + current.selectedCodes.filter { it != newBaseCode }

        // Convert the existing numeric amount into the new base currency so values stay continuous.
        val factorFromOldBase = current.rates[newBaseCode] ?: 1.0
        val newBaseAmount = if (current.rates.isNotEmpty() && factorFromOldBase > 0.0) {
            current.parsedBaseAmount * factorFromOldBase
        } else {
            current.parsedBaseAmount
        }

        // Re-anchor every rate in the map against the new base currency instantaneously.
        val reAnchoredRates = if (current.rates.isNotEmpty() && factorFromOldBase > 0.0) {
            current.rates.mapValues { (_, rate) -> rate / factorFromOldBase }
        } else {
            current.rates
        }

        _uiState.update {
            it.copy(
                baseCurrency = newBaseCode,
                selectedCodes = updatedSelected,
                baseAmountInput = formatForInput(newBaseAmount),
                rates = reAnchoredRates
            )
        }
    }

    /**
     * Moves a currency within the active list so the user can re-order cards by dragging.
     * Called repeatedly while a drag is in flight, which makes the list re-order live.
     */
    fun moveCurrency(fromIndex: Int, toIndex: Int) {
        _uiState.update { state ->
            val current = state.selectedCodes
            if (fromIndex !in current.indices || toIndex !in current.indices || fromIndex == toIndex) {
                return@update state
            }
            val reordered = current.toMutableList().apply {
                val moved = removeAt(fromIndex)
                add(toIndex, moved)
            }
            state.copy(selectedCodes = reordered)
        }
    }

    /**
     * Adds or removes a currency from the user's unlimited active conversion list.
     * Prevents removing the last remaining currency or the currently active base currency without reassigning.
     */
    fun toggleCurrencySelection(code: String) {
        _uiState.update { state ->
            val currentList = state.selectedCodes.toMutableList()
            if (currentList.contains(code)) {
                // Keep at least one currency selected at all times.
                if (currentList.size <= 1) return@update state
                currentList.remove(code)
                // If the removed currency was the base, promote the first remaining item as base
                // and keep it at the top of the list.
                if (state.baseCurrency == code) {
                    val nextBase = currentList.first()
                    val reordered = listOf(nextBase) + currentList.drop(1)
                    state.copy(selectedCodes = reordered, baseCurrency = nextBase)
                } else {
                    state.copy(selectedCodes = currentList)
                }
            } else {
                // Append the newly selected currency with no upper limit.
                currentList.add(code)
                state.copy(selectedCodes = currentList)
            }
        }
    }

    /**
     * User-triggered refresh (refresh button). Errors are reported in the UI.
     */
    fun refreshRates() = refreshRates(silent = false)

    /**
     * Fetches fresh exchange rates from the live API for the current base currency.
     * Merges any newly discovered ISO codes from the API into the searchable catalog.
     *
     * @param silent when true, a failed fetch keeps the last good rates without showing an error.
     */
    private fun refreshRates(silent: Boolean) {
        val requestedBase = _uiState.value.baseCurrency
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = repository.fetchRates(requestedBase)
            result.onSuccess { response ->
                // Build a complete sorted currency catalog combining curated metadata with live API codes.
                val mergedCatalog = response.rates.keys
                    .map { code -> CurrencyCatalog.getOrFallback(code) }
                    .sortedBy { it.code }

                val refreshedAt = System.currentTimeMillis()
                // Remember the last good snapshot so a later failure (or an offline start) can fall
                // back to it.
                rateCache.save(response.baseCode.uppercase(), response.rates, refreshedAt)

                _uiState.update { state ->
                    // The user may have switched the base currency while the request was in flight.
                    val ratesForCurrentBase = reAnchorRates(
                        fromBase = response.baseCode,
                        toBase = state.baseCurrency,
                        rates = response.rates
                    )
                    state.copy(
                        allCurrencies = mergedCatalog,
                        rates = ratesForCurrentBase.ifEmpty { state.rates },
                        lastRefreshDisplay = "Updated ${formatTimestamp(refreshedAt)}",
                        lastRefreshMillis = refreshedAt,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            }.onFailure { throwable ->
                // Keep the last good rates and only surface the error for user-triggered refreshes.
                _uiState.update { state ->
                    val hasRates = state.rates.isNotEmpty()
                    state.copy(
                        isLoading = false,
                        errorMessage = if (silent) {
                            state.errorMessage
                        } else {
                            buildString {
                                append("Refresh failed: ")
                                append(throwable.localizedMessage ?: "Check internet connection")
                                if (hasRates) append(" \u2014 showing last saved rates")
                            }
                        }
                    )
                }
            }
        }
    }

    /**
     * Calculates and formats the converted amount for a target currency [targetCode].
     */
    fun getFormattedConversion(targetCode: String): String {
        val state = _uiState.value
        val rate = if (targetCode == state.baseCurrency) 1.0 else (state.rates[targetCode] ?: return "—")
        val converted = state.parsedBaseAmount * rate
        return amountFormatter.format(converted)
    }

    /**
     * Returns a concise unit rate string such as "1 USD = 1.3421 SGD".
     */
    fun getUnitRateLabel(targetCode: String): String {
        val state = _uiState.value
        if (targetCode == state.baseCurrency) return "Base currency"
        val rate = state.rates[targetCode] ?: return "Loading rate..."
        val formatted = DecimalFormat("0.####").format(rate)
        return "1 ${state.baseCurrency} = $formatted $targetCode"
    }

    /**
     * Formats a double cleanly for placement inside an editable numeric text field.
     */
    private fun formatForInput(value: Double): String {
        return if (value == 0.0) "" else DecimalFormat("0.##").format(value)
    }
}
