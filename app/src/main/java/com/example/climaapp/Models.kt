package com.example.climaapp

data class GeoResponse(val results: List<GeoResult>?)
data class GeoResult(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String?
)

data class ForecastResponse(val current: Current, val daily: Daily)
data class Current(
    val temperature_2m: Double,
    val relative_humidity_2m: Int,
    val wind_speed_10m: Double,
    val weather_code: Int
)
data class Daily(
    val time: List<String>,
    val weather_code: List<Int>,
    val temperature_2m_max: List<Double>,
    val temperature_2m_min: List<Double>
)