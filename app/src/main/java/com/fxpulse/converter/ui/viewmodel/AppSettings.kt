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
 * Languages the UI can be shown in. [nativeName] is always shown in the language itself.
 */
enum class AppLanguage(val code: String, val nativeName: String) {
    ENGLISH("en", "English"),
    SPANISH("es", "Español"),
    FRENCH("fr", "Français"),
    GERMAN("de", "Deutsch"),
    ITALIAN("it", "Italiano"),
    PORTUGUESE("pt", "Português"),
    DUTCH("nl", "Nederlands"),
    POLISH("pl", "Polski"),
    RUSSIAN("ru", "Русский"),
    UKRAINIAN("uk", "Українська"),
    TURKISH("tr", "Türkçe"),
    ARABIC("ar", "العربية"),
    HINDI("hi", "हिन्दी"),
    CHINESE("zh", "中文"),
    JAPANESE("ja", "日本語"),
    KOREAN("ko", "한국어"),
    INDONESIAN("id", "Bahasa Indonesia"),
    VIETNAMESE("vi", "Tiếng Việt"),
    THAI("th", "ไทย"),
    SWEDISH("sv", "Svenska");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}

/**
 * User preferences, persisted across launches.
 *
 * @property darkTheme null follows the system light/dark setting; true/false is an explicit choice.
 * @property fontScale Multiplier applied to every text size in the app.
 * @property infoDetail Which extra details to show for each currency.
 * @property language UI language.
 */
data class AppSettings(
    val darkTheme: Boolean? = null,
    val fontScale: Float = DEFAULT_FONT_SCALE,
    val infoDetail: CurrencyInfoDetail = CurrencyInfoDetail.COUNTRY,
    val language: AppLanguage = AppLanguage.ENGLISH
) {
    companion object {
        const val DEFAULT_FONT_SCALE = 1f
        /** Slider range: 20% to 400% of the default text size. */
        const val MIN_FONT_SCALE = 0.2f
        const val MAX_FONT_SCALE = 4f
    }
}
