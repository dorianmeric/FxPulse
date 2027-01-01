package com.fxpulse.converter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.fxpulse.converter.ui.localization.LocalStrings
import com.fxpulse.converter.ui.localization.Translations
import com.fxpulse.converter.ui.screens.CurrencyConverterScreen
import com.fxpulse.converter.ui.theme.FxPulseTheme
import com.fxpulse.converter.ui.viewmodel.AppLanguage
import com.fxpulse.converter.ui.viewmodel.CurrencyViewModel

/**
 * Single-activity host for the FxPulse Jetpack Compose UI.
 * Enables edge-to-edge rendering and mounts [CurrencyConverterScreen] inside [FxPulseTheme],
 * applying the user's language, theme and font size preferences.
 */
class MainActivity : ComponentActivity() {

    private val viewModel: CurrencyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by viewModel.settings.collectAsState()
            val strings = Translations.forLanguage(settings.language)
            val layoutDirection =
                if (settings.language == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr

            CompositionLocalProvider(
                LocalStrings provides strings,
                LocalLayoutDirection provides layoutDirection
            ) {
                FxPulseTheme(
                    darkTheme = settings.darkTheme ?: isSystemInDarkTheme(),
                    fontScale = settings.fontScale
                ) {
                    CurrencyConverterScreen(viewModel = viewModel)
                }
            }
        }
    }
}
