package com.example.dolar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.dolar.ui.navigation.AppRoot
import dagger.hilt.android.AndroidEntryPoint

/**
 * Entry point de la app. Monta el árbol Compose sobre [AppRoot], que orquesta la capa UI
 * (MVVM: RatesViewModel -> RatesUiState -> pantallas).
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppRoot()
        }
    }
}
