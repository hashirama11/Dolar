package com.example.dolar.ui.compose

import com.example.dolar.domain.RatesData

sealed interface RatesUiState {
    data object Loading : RatesUiState
    data class Success(val data: RatesData) : RatesUiState
    data class Error(val message: String) : RatesUiState
}