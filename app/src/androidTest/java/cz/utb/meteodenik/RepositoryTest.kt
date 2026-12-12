package cz.utb.meteodenik

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import cz.utb.meteodenik.data.*
import cz.utb.meteodenik.model.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith
import java.net.UnknownHostException
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class RepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val filename = "repository-test-${UUID.randomUUID()}.db"
    private lateinit var database: CityDatabase
    private val api = object: WeatherApi {
        var offline = false
        var gate: CompletableDeferred<Unit>? = null
        val started = CompletableDeferred<Unit>()
        override suspend fun forecast(latitude: Double, longitude: Double, current: String, daily: String,
            pastDays: Int, forecastDays: Int, timezone: String): ForecastDto {
            started.complete(Unit); gate?.await()
            if (offline) throw UnknownHostException()
            return ForecastDto(CurrentDto("2026-12-16T20:15", 2.8, 88, 2.4, 2),
                DailyDto(listOf("2026-12-15", "2026-12-16"), listOf(-1.4, 1.7), listOf(4.9, 6.4)))
        }
    }
    private val geocoding = object: GeocodingApi {
        override suspend fun search(name: String, language: String, count: Int) = SearchDto()
    }
    private fun openDatabase() = Room.databaseBuilder(context, CityDatabase::class.java, filename).build()
    private fun createRepository() = DefaultCityRepository(database.cities(), geocoding, api)
    @Before fun before() { database = openDatabase() }
    @After fun after() { database.close(); context.deleteDatabase(filename) }

    @Test fun stejne_nazvy_s_ruznym_ID_lze_ulozit() = runBlocking {
        val repository = createRepository()
        assertTrue(repository.add(Place(1, "Springfield", "Illinois", 39.8, -89.6)))
        assertTrue(repository.add(Place(2, "Springfield", "Massachusetts", 42.1, -72.6)))
        assertFalse(repository.add(Place(1, "Springfield", "Illinois", 39.8, -89.6)))
        assertEquals(setOf(1, 2), repository.cities.first().map { it.place.id }.toSet())
    }

    @Test fun pocasi_i_historie_preziji_nove_otevreni_bez_site() = runBlocking {
        val repository = createRepository()
        repository.add(Place(1, "Zlín", "Česko", 49.2, 17.6))
        assertNull(repository.refresh())
        database.close(); database = openDatabase(); api.offline = true
        val afterRestart = createRepository()
        assertEquals(LoadError.OFFLINE, afterRestart.refresh())
        val saved = afterRestart.cities.first().single()
        assertEquals(2.8, saved.weather!!.temperature, 0.001)
        assertEquals("2026-12-15", saved.weather!!.history.single().date)
    }

    @Test fun dokonceny_pozadavek_neobnovi_mezitim_smazane_mesto() = runBlocking {
        val repository = createRepository()
        repository.add(Place(1, "Zlín", "Česko", 49.2, 17.6))
        api.gate = CompletableDeferred()
        val refresh = async { repository.refresh() }
        api.started.await()
        repository.remove(1)
        api.gate!!.complete(Unit); refresh.await()
        assertTrue(repository.cities.first().isEmpty())
    }
}
