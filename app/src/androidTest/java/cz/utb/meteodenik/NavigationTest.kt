package cz.utb.meteodenik

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.ViewModelStore
import androidx.test.core.app.ApplicationProvider
import cz.utb.meteodenik.data.CityRepository
import cz.utb.meteodenik.model.*
import cz.utb.meteodenik.ui.*
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Rule
import org.junit.Test

class NavigationTest {
    @get:Rule val compose = createComposeRule()
    private val store = ViewModelStore()
    @After fun after() { store.clear() }

    @Test fun detail_a_mazani_rozlisuji_stejnojmenna_mesta() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = object: CityRepository {
            override val cities = MutableStateFlow(listOf(
                City(Place(1, "Springfield", "Illinois", 39.8, -89.6), Weather(6.0, 70, 5.0, 2, "2026-12-16T12:00")),
                City(Place(2, "Springfield", "Massachusetts", 42.1, -72.6), Weather(9.0, 80, 8.0, 3, "2026-12-16T12:00"))))
            override suspend fun search(query: String) = ApiResult.Success(emptyList<Place>())
            override suspend fun refresh(id: Int?): LoadError? = null
            override suspend fun add(place: Place) = false
            override suspend fun remove(id: Int) { cities.value = cities.value.filterNot { it.place.id == id } }
        }
        lateinit var model: WeatherViewModel
        compose.runOnUiThread { model = WeatherViewModel(repository); store.put("weather", model) }
        compose.setContent { WeatherTheme { WeatherNavigation(model) } }
        compose.onNodeWithTag("city-2").performScrollTo().performClick()
        compose.onNodeWithText("Massachusetts").assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.temperature, 9.0)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.back)).performClick()
        compose.onNodeWithContentDescription(context.getString(R.string.remove_city, "Springfield", "Massachusetts")).performScrollTo().performClick()
        compose.onNodeWithTag("city-2").assertDoesNotExist()
        compose.onNodeWithTag("city-1").assertExists()
    }
}
