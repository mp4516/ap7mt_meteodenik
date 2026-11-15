package cz.utb.meteodenik.model

import kotlinx.serialization.Serializable

data class Place(val id: Int, val name: String, val area: String, val latitude: Double, val longitude: Double)
data class City(val place: Place, val weather: Weather? = null)

@Serializable
data class Weather(
    val temperature: Double,
    val humidity: Int?,
    val wind: Double?,
    val code: Int,
    val observedAt: String,
    val history: List<DailyWeather> = emptyList()
)

@Serializable
data class DailyWeather(val date: String, val minimum: Double?, val maximum: Double?)
