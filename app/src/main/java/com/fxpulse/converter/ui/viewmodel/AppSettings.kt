package com.fxpulse.converter.ui.viewmodel

/**
 * How much currency metadata is shown under each ISO code on the currency cards.
 */
enum class CurrencyInfoDetail {
    NOTHING,
    COUNTRY,
    COUNTRY_AND_NAME
}

/**
 * User preferences, persisted across launches.
 *
 * @property darkTheme null follows the system light/dark setting; true/false is an explicit choice.
 * @property fontScale Multiplier applied to every text size in the app.
 * @property infoDetail Which extra details to show for each currency.
 */
data class AppSettings(
    val darkTheme: Boolean? = null,
    val fontScale: Float = DEFAULT_FONT_SCALE,
    val infoDetail: CurrencyInfoDetail = CurrencyInfoDetail.COUNTRY
) {
    companion object {
        const val DEFAULT_FONT_SCALE = 1f
        const val MIN_FONT_SCALE = 0.85f
        const val MAX_FONT_SCALE = 1.4f
    }
}
