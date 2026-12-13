package com.example.dolar.ui.compose

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dolar.domain.RateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RatesViewModel @Inject constructor(
    private val rateRepository: RateRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<RatesUiState>(RatesUiState.Loading)
    val uiState: StateFlow<RatesUiState> = _uiState.asStateFlow()

    init {
        fetchRates()
    }

    fun fetchRates() {
        viewModelScope.launch {
            _uiState.value = RatesUiState.Loading
            runCatching {
                rateRepository.getCurrentRates()
            }.onSuccess { response ->
                if (response.success) {
                    _uiState.value = RatesUiState.Success(response.data)
                } else {
                    _uiState.value = RatesUiState.Error("La API no devolvió tasas válidas")
                }
            }.onFailure { exception ->
                _uiState.value = RatesUiState.Error(
                    exception.localizedMessage ?: "Error de conexión al obtener las tasas"
                )
            }
        }
    }
}