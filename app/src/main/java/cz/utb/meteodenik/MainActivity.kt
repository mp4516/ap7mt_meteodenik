package cz.utb.meteodenik

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cz.utb.meteodenik.ui.*

class MainActivity: ComponentActivity() {
    private val weatherModel: WeatherViewModel by viewModels {
        viewModelFactory { initializer { WeatherViewModel((application as WeatherApp).repository) } }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { WeatherTheme {
            val state by weatherModel.state.collectAsStateWithLifecycle()
            var query by rememberSaveable { mutableStateOf("") }
            val keyboard = LocalSoftwareKeyboardController.current
            val snackbar = remember { SnackbarHostState() }
            CityListScreen(state, query,
                onQuery = { query = it.take(120); weatherModel.editQuery() },
                onSearch = { keyboard?.hide(); weatherModel.search(query) },
                onAdd = { keyboard?.hide(); query = ""; weatherModel.add(it) },
                onRemove = weatherModel::remove, onOpen = {},
                onRefresh = { weatherModel.refresh() }, onShare = {}, snackbar = snackbar)
        } }
    }
}
