package cz.utb.meteodenik.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityListScreen(
    state: WeatherState, query: String, onQuery: (String) -> Unit, onSearch: () -> Unit,
    onAdd: (Place) -> Unit, onRemove: (Int) -> Unit, onOpen: (Int) -> Unit,
    onRefresh: () -> Unit, onShare: () -> Unit, snackbar: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    Scaffold(modifier.fillMaxSize(), topBar = {
        TopAppBar(title = { Text(stringResource(R.string.app_name)) }, actions = {
            TextButton(onClick = onRefresh, enabled = !state.refreshing) { Text(stringResource(R.string.refresh)) }
            IconButton(onClick = onShare, enabled = state.cities.isNotEmpty()) {
                Icon(painterResource(R.drawable.ic_share), stringResource(R.string.share))
            }
        })
    }, snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize().imePadding(),
            contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item(key = "search") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.your_places), style = MaterialTheme.typography.headlineLarge)
                    Text(stringResource(R.string.list_subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(query, onQuery, Modifier.weight(1f), singleLine = true,
                            shape = RoundedCornerShape(16.dp), label = { Text(stringResource(R.string.city_name)) },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { if (query.trim().length >= 2) onSearch() }))
                        FilledTonalButton(onClick = onSearch, enabled = query.trim().length >= 2 && !state.searching,
                            modifier = Modifier.padding(top = 8.dp).heightIn(min = 56.dp)) { Text(stringResource(R.string.search)) }
                    }
                    if (state.searching) LinearProgressIndicator(Modifier.fillMaxWidth())
                    state.searchError?.let { ErrorMessage(it, onSearch) }
                    if (state.searchFinished && state.results.isEmpty()) Text(stringResource(R.string.no_results))
                    if (state.alreadySaved) Text(stringResource(R.string.already_saved))
                }
            }
            items(state.results, key = { "result-${it.id}" }) { place ->
                OutlinedCard(onClick = { onAdd(place) }, modifier = Modifier.fillMaxWidth().testTag("result-${place.id}")) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(place.name, style = MaterialTheme.typography.titleMedium)
                            Text(place.area, style = MaterialTheme.typography.bodySmall)
                        }
                        Text(stringResource(R.string.add), color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            item(key = "status") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.refreshing || state.initialLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
                    state.error?.let { ErrorMessage(it, onRefresh) }
                    Text(pluralStringResource(R.plurals.saved_cities, state.cities.size, state.cities.size),
                        style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (state.cities.isEmpty() && !state.initialLoading) item(key = "empty") {
                Card(Modifier.fillMaxWidth()) { Text(stringResource(R.string.empty_diary), Modifier.padding(24.dp)) }
            }
            items(state.cities, key = { "city-${it.place.id}" }) { city ->
                CityCard(city, { onOpen(city.place.id) }, { onRemove(city.place.id) })
            }
            item(key = "source") {
                Text(stringResource(R.string.attribution), style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 8.dp))
            }
        }
    }
}

@Composable
private fun CityCard(city: City, onOpen: () -> Unit, onRemove: () -> Unit) {
    Card(onClick = onOpen, modifier = Modifier.fillMaxWidth().testTag("city-${city.place.id}"),
        shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(city.place.name, style = MaterialTheme.typography.titleLarge)
                Text(city.place.area, style = MaterialTheme.typography.bodySmall)
                val weather = city.weather
                if (weather == null) Text(stringResource(R.string.no_weather)) else {
                    Text(stringResource(R.string.temperature, weather.temperature), style = MaterialTheme.typography.headlineLarge)
                    Text(stringResource(conditionText(weather.code)))
                    Text(stringResource(R.string.measured_at, displayTime(weather.observedAt)), style = MaterialTheme.typography.labelSmall)
                }
            }
            IconButton(onClick = onRemove) {
                Icon(painterResource(R.drawable.ic_delete), stringResource(R.string.remove_city, city.place.name, city.place.area))
            }
        }
    }
}

@Composable
fun ErrorMessage(error: LoadError, retry: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
        Column(Modifier.padding(16.dp)) {
            Text(stringResource(error.text()))
            TextButton(onClick = retry) { Text(stringResource(R.string.retry)) }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun EmptyPreview() {
    WeatherTheme { CityListScreen(WeatherState(initialLoading = false), "", {}, {}, {}, {}, {}, {}, {}, SnackbarHostState()) }
}
