package com.example.climaapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WeatherUiState(
    val loading: Boolean = false,
    val city: String = "",
    val forecast: ForecastResponse? = null,
    val error: String? = null
)

class WeatherViewModel : ViewModel() {
    private val _state = MutableStateFlow(WeatherUiState())
    val state = _state.asStateFlow()

    fun search(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            _state.value = WeatherUiState(loading = true)
            try {
                val cityOnly = name.substringBefore(",").trim()
                val place = Api.geo.search(cityOnly).results?.firstOrNull()
                if (place == null) {
                    _state.value = WeatherUiState(error = "Ciudad no encontrada")
                    return@launch
                }
                val f = Api.weather.forecast(place.latitude, place.longitude)
                _state.value = WeatherUiState(
                    city = "${place.name}, ${place.country ?: ""}",
                    forecast = f
                )
            } catch (e: Exception) {
                _state.value = WeatherUiState(error = "Error de red: ${e.message}")
            }
        }
    }
}