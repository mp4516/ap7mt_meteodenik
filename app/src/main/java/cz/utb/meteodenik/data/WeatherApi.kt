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

interface GeocodingApi {
    @GET("v1/search")
    suspend fun search(@Query("name") name: String, @Query("language") language: String,
        @Query("count") count: Int = 10): SearchDto
}

@Serializable data class SearchDto(val results: List<PlaceDto> = emptyList())
@Serializable data class PlaceDto(val id: Int, val name: String, val latitude: Double, val longitude: Double,
    val admin1: String = "", val country: String = "")
fun PlaceDto.toPlace(): Place {
    require(id > 0 && name.isNotBlank() && latitude in -90.0..90.0 && longitude in -180.0..180.0)
    return Place(id, name, listOf(admin1, country).filter(String::isNotBlank).distinct().joinToString(", "), latitude, longitude)
}
