package cz.utb.meteodenik

import androidx.lifecycle.ViewModelStore
import cz.utb.meteodenik.data.CityRepository
import cz.utb.meteodenik.model.*
import cz.utb.meteodenik.ui.WeatherViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

private class FakeRepository: CityRepository {
    override val cities = MutableStateFlow(listOf(City(Place(1, "Zlín", "Česko", 49.2, 17.6),
        Weather(2.8, 88, 2.4, 2, "2026-12-16T20:15"))))
    var error: LoadError? = null
    var gate: CompletableDeferred<Unit>? = null
    val refreshes = mutableListOf<Int?>()
    override suspend fun refresh(id: Int?): LoadError? { refreshes.add(id); gate?.await(); return error }
    override suspend fun search(query: String): ApiResult<List<Place>> = ApiResult.Success(emptyList())
    override suspend fun add(place: Place): Boolean {
        if (cities.value.any { it.place.id == place.id }) return false
        cities.value = cities.value + City(place)
        return true
    }
    override suspend fun remove(id: Int) { cities.value = cities.value.filterNot { it.place.id == id } }
}

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val store = ViewModelStore()
    @Before fun before() { Dispatchers.setMain(dispatcher) }
    @After fun after() { store.clear(); Dispatchers.resetMain() }

    @Test fun `chyba obnovy zachova data a opakovani chybu odstrani`() = runTest {
        val repository = FakeRepository().apply { gate = CompletableDeferred(); error = LoadError.OFFLINE }
        val model = WeatherViewModel(repository); store.put("weather", model)
        runCurrent()
        assertTrue(model.state.value.refreshing)
        model.refresh()
        assertEquals(1, repository.refreshes.size)
        repository.gate!!.complete(Unit); runCurrent()
        assertFalse(model.state.value.refreshing)
        assertEquals(LoadError.OFFLINE, model.state.value.error)
        assertEquals(2.8, model.state.value.cities.single().weather!!.temperature, 0.001)
        repository.error = null
        model.refresh(); runCurrent()
        assertNull(model.state.value.error)
    }

    @Test fun `mesto pridane behem obnovy dostane vlastni pozadavek`() = runTest {
        val repository = FakeRepository().apply { gate = CompletableDeferred() }
        val model = WeatherViewModel(repository); store.put("weather", model)
        runCurrent()
        model.add(Place(2, "Brno", "Česko", 49.2, 16.6)); runCurrent()
        repository.gate!!.complete(Unit); runCurrent()
        assertEquals(listOf(null, 2), repository.refreshes)
        assertEquals(2, model.state.value.cities.size)
        model.remove(2); runCurrent()
        assertEquals(1, model.state.value.cities.size)
    }
}
