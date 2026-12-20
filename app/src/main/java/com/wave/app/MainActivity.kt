package com.wave.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wave.app.data.ThemeMode
import com.wave.app.ui.WaveRoot
import com.wave.app.ui.WaveViewModel
import com.wave.app.ui.theme.WaveTheme
import com.wave.app.util.MoneySettings

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: WaveViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val useDarkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            MoneySettings.currency = settings.currency
            WaveTheme(darkTheme = useDarkTheme) {
                WaveRoot(viewModel = viewModel, settings = settings)
            }
        }
    }
}
