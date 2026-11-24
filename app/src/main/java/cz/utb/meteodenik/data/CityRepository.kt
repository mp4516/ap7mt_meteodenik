package cz.utb.meteodenik.data

import cz.utb.meteodenik.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

interface CityRepository {
    val cities: Flow<List<City>>
    suspend fun search(query: String): ApiResult<List<Place>>
    suspend fun add(place: Place): Boolean
    suspend fun remove(id: Int)
    suspend fun refresh(id: Int? = null): LoadError?
}

class DefaultCityRepository(
    private val dao: CityDao,
    private val geocoding: GeocodingApi,
    private val weather: WeatherApi
): CityRepository {
    override val cities = dao.observeCities().map { rows -> rows.map(SavedCity::toCity) }

    override suspend fun search(query: String): ApiResult<List<Place>> = apiCall {
        val language = if (Locale.getDefault().language == "cs") "cs" else "en"
        geocoding.search(query.trim(), language).results.map(PlaceDto::toPlace)
    }

    override suspend fun add(place: Place): Boolean = dao.add(
        SavedCity(place.id, place.name, place.area, place.latitude, place.longitude)
    ) != -1L

    override suspend fun remove(id: Int) = dao.remove(id)

    override suspend fun refresh(id: Int?): LoadError? {
        val selected = if (id == null) dao.getCities() else listOfNotNull(dao.getCity(id))
        var firstError: LoadError? = null
        for (city in selected) {
            when (val result = apiCall { weather.forecast(city.latitude, city.longitude).toWeather() }) {
                is ApiResult.Success -> dao.updateWeather(city.id, result.value)
                is ApiResult.Failure -> if (firstError == null) firstError = result.error
            }
        }
        return firstError
    }
}
