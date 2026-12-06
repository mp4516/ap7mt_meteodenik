package cz.utb.meteodenik

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import cz.utb.meteodenik.ui.*
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import java.io.IOException

@Serializable data object CityList
@Serializable data class CityDetail(val id: Int)

class MainActivity: ComponentActivity() {
    private val weatherModel: WeatherViewModel by viewModels {
        viewModelFactory { initializer { WeatherViewModel((application as WeatherApp).repository) } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { WeatherTheme { WeatherNavigation(weatherModel) } }
    }
}

@Composable
internal fun WeatherNavigation(model: WeatherViewModel) {
    val state by model.state.collectAsStateWithLifecycle()
    val navigation = rememberNavController()
    NavHost(navigation, startDestination = CityList) {
        composable<CityList> {
            var query by rememberSaveable { mutableStateOf("") }
            val keyboard = LocalSoftwareKeyboardController.current
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val snackbar = remember { SnackbarHostState() }
            CityListScreen(state, query,
                onQuery = { query = it.take(120); model.editQuery() },
                onSearch = { keyboard?.hide(); model.search(query) },
                onAdd = { keyboard?.hide(); query = ""; model.add(it) },
                onRemove = model::remove,
                onOpen = { navigation.navigate(CityDetail(it)) { launchSingleTop = true } },
                onRefresh = { model.refresh() },
                onShare = {}, snackbar = snackbar)
        }
        composable<CityDetail> { entry ->
            val id = entry.toRoute<CityDetail>().id
            CityDetailScreen(state.cities.firstOrNull { it.place.id == id }, state.initialLoading,
                state.refreshing, state.error, onBack = { navigation.popBackStack() }, onRefresh = { model.refresh(id) })
        }
    }
}
