package com.example.dolar

import android.os.Bundle
import androidx.activity.ComponentActivity
import dagger.hilt.android.AndroidEntryPoint

/**
 * Placeholder. La capa UI se rehará por completo; de momento solo mantiene
 * el entry point para que el proyecto compile. Backend (domain/data/di) intacto.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }
}
