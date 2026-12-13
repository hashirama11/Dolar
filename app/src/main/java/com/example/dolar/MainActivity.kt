package com.example.dolar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.dolar.ui.DolarViewModel
import com.example.dolar.ui.screens.DolarMainShell
import com.example.dolar.ui.theme.DolarAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val dolarViewModel: DolarViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DolarAppTheme {
                DolarMainShell(viewModel = dolarViewModel)
            }
        }
    }
}
