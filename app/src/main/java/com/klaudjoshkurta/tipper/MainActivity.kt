package com.klaudjoshkurta.tipper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.klaudjoshkurta.tipper.core.navigation.TipperNavHost
import com.klaudjoshkurta.tipper.core.ui.theme.TipperTheme
import com.klaudjoshkurta.tipper.core.ui.theme.TipperThemeTokens
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TipperTheme {
                val mainViewModel: MainViewModel = hiltViewModel()
                val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()

                when (val state = uiState) {
                    MainUiState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(TipperThemeTokens.colors.canvas)
                        )
                    }

                    is MainUiState.Ready -> {
                        TipperNavHost(
                            startDestination = state.startDestination,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}
