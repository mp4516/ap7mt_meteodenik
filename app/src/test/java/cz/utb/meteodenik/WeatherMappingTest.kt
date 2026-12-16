package cz.utb.meteodenik

import cz.utb.meteodenik.data.*
import cz.utb.meteodenik.model.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class WeatherMappingTest {
    private val format = Json { ignoreUnknownKeys = true }
    private fun forecast(): ForecastDto {
        val json = checkNotNull(javaClass.getResource("/forecast.json")).readText()
        return format.decodeFromString<ForecastDto>(json)
    }

    @Test fun `historie pochazi z odpovedi API a neobsahuje dnesek`() {
        val result = forecast().toWeather()
        assertEquals(2.8, result.temperature, 0.001)
        assertEquals(7, result.history.size)
        assertEquals("2026-12-15", result.history.first().date)
        assertEquals(-1.4, result.history.first().minimum!!, 0.001)
        assertFalse(result.history.any { it.date == "2026-12-16" })
    }

    @Test fun `nesouhlasici pole historie jsou neplatna data`() = runBlocking {
        val broken = forecast().let { it.copy(daily = it.daily.copy(minimum = emptyList())) }
        assertEquals(ApiResult.Failure(LoadError.INVALID_DATA), apiCall { broken.toWeather() })
    }

    @Test fun `chyba pripojeni a timeout maji ruzne vysledky`() = runBlocking {
        assertEquals(ApiResult.Failure(LoadError.OFFLINE), apiCall<Unit> { throw UnknownHostException() })
        assertEquals(ApiResult.Failure(LoadError.TIMEOUT), apiCall<Unit> { throw SocketTimeoutException() })
    }

    @Test fun `zruseni pozadavku se nezmeni na chybu site`() = runBlocking {
        val cancellation = CancellationException("cancelled")
        try { apiCall<Unit> { throw cancellation }; fail("Pozadavek musi zustat zruseny") }
        catch (actual: CancellationException) { assertSame(cancellation, actual) }
    }
}
