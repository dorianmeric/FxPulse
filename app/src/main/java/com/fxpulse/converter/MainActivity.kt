package com.fxpulse.converter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.fxpulse.converter.ui.screens.CurrencyConverterScreen
import com.fxpulse.converter.ui.theme.FxPulseTheme

/**
 * Single-activity host for the FxPulse Jetpack Compose UI.
 * Enables edge-to-edge rendering and mounts [CurrencyConverterScreen] inside [FxPulseTheme].
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FxPulseTheme {
                CurrencyConverterScreen()
            }
        }
    }
}
