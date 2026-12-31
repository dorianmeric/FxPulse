package com.fxpulse.converter.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fxpulse.converter.data.model.CurrencyCatalog
import com.fxpulse.converter.data.repository.CurrencyRepository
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
class CurrencyViewModel(
    private val repository: CurrencyRepository = CurrencyRepository()
) : ViewModel() {

    // Private mutable backing flow; exposed publicly as read-only StateFlow.
    private val _uiState = MutableStateFlow(
        CurrencyUiState(
            allCurrencies = CurrencyCatalog.allSorted()
        )
    )
    val uiState: StateFlow<CurrencyUiState> = _uiState.asStateFlow()

    // Number formatter for displaying converted amounts with commas and at most 2 decimal places.
    private val amountFormatter = DecimalFormat("#,##0.##")

    init {
        // Trigger an initial live rate sync immediately when the screen loads.
        refreshRates()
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
     * Fetches fresh exchange rates from the live API for the current base currency.
     * Merges any newly discovered ISO codes from the API into the searchable catalog.
     */
    fun refreshRates() {
        val base = _uiState.value.baseCurrency
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = repository.fetchRates(base)
            result.onSuccess { response ->
                // Build a complete sorted currency catalog combining curated metadata with live API codes.
                val mergedCatalog = response.rates.keys
                    .map { code -> CurrencyCatalog.getOrFallback(code) }
                    .sortedBy { it.code }

                // Format the device's current local time so the user clearly knows when data was refreshed.
                val localTime = SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault())
                    .format(Date())

                _uiState.update { state ->
                    state.copy(
                        allCurrencies = mergedCatalog,
                        rates = response.rates,
                        lastRefreshDisplay = "Updated $localTime",
                        lastRefreshMillis = System.currentTimeMillis(),
                        isLoading = false,
                        errorMessage = null
                    )
                }
            }.onFailure { throwable ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        errorMessage = "Refresh failed: ${throwable.localizedMessage ?: "Check internet connection"}"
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
