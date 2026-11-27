package cz.utb.meteodenik.ui

import android.database.sqlite.SQLiteException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.CityRepository
import cz.utb.meteodenik.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WeatherState(
    val cities: List<City> = emptyList(),
    val initialLoading: Boolean = true,
    val refreshing: Boolean = false,
    val error: LoadError? = null,
    val searching: Boolean = false,
    val searchError: LoadError? = null,
    val results: List<Place> = emptyList(),
    val searchFinished: Boolean = false,
    val alreadySaved: Boolean = false
)

class WeatherViewModel(private val repository: CityRepository): ViewModel() {
    private val current = MutableStateFlow(WeatherState())
    val state = current.asStateFlow()
    private var searchJob: Job? = null
    private var refreshJob: Job? = null

    init {
        viewModelScope.launch {
            try {
                repository.cities.collect { cities -> current.update { it.copy(cities = cities, initialLoading = false) } }
            } catch (e: SQLiteException) {
                current.update { it.copy(initialLoading = false, error = LoadError.STORAGE) }
            }
        }
        refresh()
    }

    fun editQuery() {
        searchJob?.cancel()
        current.update { it.copy(results = emptyList(), searching = false, searchFinished = false,
            searchError = null, alreadySaved = false) }
    }

    fun search(query: String) {
        if (query.trim().length !in 2..120) return
        searchJob?.cancel()
        current.update { it.copy(searching = true, searchError = null, results = emptyList(), searchFinished = false) }
        searchJob = viewModelScope.launch {
            when (val result = repository.search(query.trim())) {
                is ApiResult.Success -> current.update { it.copy(searching = false, searchFinished = true, results = result.value) }
                is ApiResult.Failure -> current.update { it.copy(searching = false, searchError = result.error) }
            }
        }
    }

    fun add(place: Place) {
        viewModelScope.launch {
            try {
                val added = repository.add(place)
                current.update { it.copy(results = emptyList(), searchFinished = false, alreadySaved = !added) }
                if (added) {
                    refreshJob?.join()
                    refresh(place.id)
                }
            } catch (e: SQLiteException) {
                current.update { it.copy(error = LoadError.STORAGE) }
            }
        }
    }

    fun remove(id: Int) {
        viewModelScope.launch {
            try { repository.remove(id) }
            catch (e: SQLiteException) { current.update { it.copy(error = LoadError.STORAGE) } }
        }
    }

    fun refresh(id: Int? = null) {
        if (refreshJob?.isActive == true) return
        current.update { it.copy(refreshing = true, error = null) }
        refreshJob = viewModelScope.launch {
            try {
                val error = repository.refresh(id)
                current.update { it.copy(refreshing = false, error = error) }
            } catch (e: SQLiteException) {
                current.update { it.copy(refreshing = false, error = LoadError.STORAGE) }
            }
        }
    }
}
