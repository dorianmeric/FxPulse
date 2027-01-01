package com.fxpulse.converter.data.repository

import android.content.Context
import com.fxpulse.converter.ui.viewmodel.AppLanguage
import com.fxpulse.converter.ui.viewmodel.AppSettings
import com.fxpulse.converter.ui.viewmodel.CurrencyInfoDetail

/**
 * Tiny SharedPreferences wrapper that persists the user's settings.
 */
class SettingsStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): AppSettings {
        val darkTheme = when (prefs.getInt(KEY_DARK_THEME, THEME_UNSET)) {
            THEME_LIGHT -> false
            THEME_DARK -> true
            else -> null
        }
        val fontScale = prefs.getFloat(KEY_FONT_SCALE, AppSettings.DEFAULT_FONT_SCALE)
            .coerceIn(AppSettings.MIN_FONT_SCALE, AppSettings.MAX_FONT_SCALE)
        val infoDetail = runCatching {
            CurrencyInfoDetail.valueOf(prefs.getString(KEY_INFO_DETAIL, null).orEmpty())
        }.getOrDefault(CurrencyInfoDetail.COUNTRY)

        val language = AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, null))

        return AppSettings(
            darkTheme = darkTheme,
            fontScale = fontScale,
            infoDetail = infoDetail,
            language = language
        )
    }

    fun save(settings: AppSettings) {
        val darkTheme = when (settings.darkTheme) {
            null -> THEME_UNSET
            false -> THEME_LIGHT
            true -> THEME_DARK
        }
        prefs.edit()
            .putInt(KEY_DARK_THEME, darkTheme)
            .putFloat(KEY_FONT_SCALE, settings.fontScale)
            .putString(KEY_INFO_DETAIL, settings.infoDetail.name)
            .putString(KEY_LANGUAGE, settings.language.code)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "fx_settings"
        const val KEY_DARK_THEME = "dark_theme"
        const val KEY_FONT_SCALE = "font_scale"
        const val KEY_INFO_DETAIL = "info_detail"
        const val KEY_LANGUAGE = "language"
        const val THEME_UNSET = -1
        const val THEME_LIGHT = 0
        const val THEME_DARK = 1
    }
}
