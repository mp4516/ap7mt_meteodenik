package cz.utb.meteodenik.data

import cz.utb.meteodenik.model.*
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import retrofit2.http.GET
import retrofit2.http.Query
import java.io.IOException
import java.net.SocketTimeoutException
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeParseException

interface WeatherApi {
    @GET("v1/forecast")
    suspend fun forecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m",
        @Query("daily") daily: String = "temperature_2m_min,temperature_2m_max",
        @Query("past_days") pastDays: Int = 7,
        @Query("forecast_days") forecastDays: Int = 1,
        @Query("timezone") timezone: String = "auto"
    ): ForecastDto
}

interface GeocodingApi {
    @GET("v1/search")
    suspend fun search(@Query("name") name: String, @Query("language") language: String,
        @Query("count") count: Int = 10): SearchDto
}

@Serializable data class SearchDto(val results: List<PlaceDto> = emptyList())
@Serializable data class PlaceDto(val id: Int, val name: String, val latitude: Double, val longitude: Double,
    val admin1: String = "", val country: String = "")
@Serializable data class ForecastDto(val current: CurrentDto, val daily: DailyDto)
@Serializable data class CurrentDto(val time: String,
    @SerialName("temperature_2m") val temperature: Double,
    @SerialName("relative_humidity_2m") val humidity: Int? = null,
    @SerialName("wind_speed_10m") val wind: Double? = null,
    @SerialName("weather_code") val code: Int)
@Serializable data class DailyDto(val time: List<String>,
    @SerialName("temperature_2m_min") val minimum: List<Double?>,
    @SerialName("temperature_2m_max") val maximum: List<Double?>)

fun PlaceDto.toPlace(): Place {
    require(id > 0 && name.isNotBlank() && latitude in -90.0..90.0 && longitude in -180.0..180.0)
    return Place(id, name, listOf(admin1, country).filter(String::isNotBlank).distinct().joinToString(", "), latitude, longitude)
}

fun ForecastDto.toWeather(): Weather {
    val today = LocalDateTime.parse(current.time).toLocalDate()
    require(daily.time.size == daily.minimum.size && daily.time.size == daily.maximum.size)
    val history = daily.time.indices.map { index ->
        DailyWeather(LocalDate.parse(daily.time[index]).toString(), daily.minimum[index], daily.maximum[index])
    }.filter { LocalDate.parse(it.date) < today }.takeLast(7).reversed()
    return Weather(current.temperature, current.humidity, current.wind, current.code, current.time, history)
}

suspend fun <T> apiCall(block: suspend () -> T): ApiResult<T> = try {
    ApiResult.Success(block())
} catch (e: SocketTimeoutException) {
    ApiResult.Failure(LoadError.TIMEOUT)
} catch (e: IOException) {
    ApiResult.Failure(LoadError.OFFLINE)
} catch (e: HttpException) {
    ApiResult.Failure(LoadError.SERVICE)
} catch (e: SerializationException) {
    ApiResult.Failure(LoadError.INVALID_DATA)
} catch (e: DateTimeParseException) {
    ApiResult.Failure(LoadError.INVALID_DATA)
} catch (e: IllegalArgumentException) {
    ApiResult.Failure(LoadError.INVALID_DATA)
}
