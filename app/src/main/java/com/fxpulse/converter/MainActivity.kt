package com.fxpulse.converter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.fxpulse.converter.ui.screens.CurrencyConverterScreen
import com.fxpulse.converter.ui.theme.FxPulseTheme
import com.fxpulse.converter.ui.viewmodel.CurrencyViewModel

/**
 * Single-activity host for the FxPulse Jetpack Compose UI.
 * Enables edge-to-edge rendering and mounts [CurrencyConverterScreen] inside [FxPulseTheme],
 * applying the user's theme and font size preferences.
 */
class MainActivity : ComponentActivity() {

    private val viewModel: CurrencyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by viewModel.settings.collectAsState()
            FxPulseTheme(
                darkTheme = settings.darkTheme ?: isSystemInDarkTheme(),
                fontScale = settings.fontScale
            ) {
                CurrencyConverterScreen(viewModel = viewModel)
            }
        }
    }
}
