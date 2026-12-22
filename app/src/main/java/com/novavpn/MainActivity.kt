package com.novavpn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.novavpn.app.MainUiState
import com.novavpn.app.MainViewModel
import com.novavpn.app.NovaVpnApp
import com.novavpn.core.designsystem.component.LoadingState
import com.novavpn.core.designsystem.theme.NovaVpnTheme
import com.novavpn.core.localization.ProvideAppLocale
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            when (val state = uiState) {
                MainUiState.Loading -> {
                    NovaVpnTheme {
                        Surface(color = MaterialTheme.colorScheme.background) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                LoadingState()
                            }
                        }
                    }
                }
                is MainUiState.Ready -> {
                    NovaVpnTheme(themeMode = state.themeMode) {
                        ProvideAppLocale(languageTag = state.languageTag) {
                            NovaVpnApp()
                        }
                    }
                }
            }
        }
    }
}
