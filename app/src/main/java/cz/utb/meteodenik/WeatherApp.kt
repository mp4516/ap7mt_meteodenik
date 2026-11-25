package cz.utb.meteodenik

import android.app.Application
import androidx.room.Room
import cz.utb.meteodenik.data.*
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

class WeatherApp: Application() {
    val repository: CityRepository by lazy {
        val database = Room.databaseBuilder(this, CityDatabase::class.java, "weather.db").build()
        val client = OkHttpClient.Builder().connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS).build()
        val json = Json { ignoreUnknownKeys = true }
        fun retrofit(url: String): Retrofit = Retrofit.Builder().baseUrl(url).client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType())).build()
        DefaultCityRepository(database.cities(),
            retrofit("https://geocoding-api.open-meteo.com/").create(GeocodingApi::class.java),
            retrofit("https://api.open-meteo.com/").create(WeatherApi::class.java))
    }
}
