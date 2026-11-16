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

enum class LoadError { OFFLINE, TIMEOUT, SERVICE, INVALID_DATA, STORAGE }

sealed interface ApiResult<out T> {
    data class Success<T>(val value: T): ApiResult<T>
    data class Failure(val error: LoadError): ApiResult<Nothing>
}
