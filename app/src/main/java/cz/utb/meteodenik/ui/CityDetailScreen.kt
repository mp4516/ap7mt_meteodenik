package cz.utb.meteodenik.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.City
import cz.utb.meteodenik.model.LoadError

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityDetailScreen(city: City?, loading: Boolean, refreshing: Boolean, error: LoadError?, onBack: () -> Unit, onRefresh: () -> Unit) {
    Scaffold(topBar = {
        TopAppBar(title = { Text(city?.place?.name ?: stringResource(R.string.details)) },
            navigationIcon = { TextButton(onClick = onBack) { Text(stringResource(R.string.back)) } },
            actions = { TextButton(onClick = onRefresh, enabled = !refreshing) { Text(stringResource(R.string.refresh)) } })
    }) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (loading || refreshing) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            error?.let { item { ErrorMessage(it, onRefresh) } }
            if (city == null && !loading) item { Text(stringResource(R.string.city_missing)) }
            city?.let { saved ->
                item { Text(saved.place.area, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                val weather = saved.weather
                if (weather == null) item { Text(stringResource(R.string.no_weather)) } else {
                    item {
                        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(stringResource(R.string.current_weather), style = MaterialTheme.typography.labelLarge)
                                Text(stringResource(R.string.temperature, weather.temperature), style = MaterialTheme.typography.displayMedium)
                                Text(stringResource(conditionText(weather.code)), style = MaterialTheme.typography.titleMedium)
                                Text(stringResource(R.string.measured_at, displayTime(weather.observedAt)), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    item { DetailValue(stringResource(R.string.humidity), weather.humidity?.let { stringResource(R.string.percent, it) } ?: "—") }
                    item { DetailValue(stringResource(R.string.wind), weather.wind?.let { stringResource(R.string.wind_value, it) } ?: "—") }
                    item {
                        Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(stringResource(R.string.history), style = MaterialTheme.typography.titleLarge)
                            Text(stringResource(R.string.history_source), style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (weather.history.isEmpty()) item { Text(stringResource(R.string.history_empty)) }
                    items(weather.history, key = { it.date }) { day ->
                        DetailValue(displayDate(day.date), stringResource(R.string.minimum_maximum,
                            day.minimum?.let { stringResource(R.string.temperature, it) } ?: "—",
                            day.maximum?.let { stringResource(R.string.temperature, it) } ?: "—"))
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailValue(label: String, value: String) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Text(value, style = MaterialTheme.typography.titleSmall)
        }
    }
}
