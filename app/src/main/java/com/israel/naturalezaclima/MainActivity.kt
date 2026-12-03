package com.israel.naturalezaclima

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.israel.naturalezaclima.model.WeatherInfo
import java.text.DateFormat
import java.util.Date

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { NatureScreen() } }
}
private val Green = Color(0xFF176B52)
@Composable fun NatureScreen(vm: NatureViewModel = viewModel()) {
    var section by remember { mutableIntStateOf(0) }
    LaunchedEffect(section) { vm.open(section) }
    MaterialTheme(colorScheme = lightColorScheme(primary = Green, secondary = Color(0xFF4A806D))) {
        Scaffold(topBar = { Surface(color = Green) { Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Text("Explorador de naturaleza", style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
            Text("La Paz · clima, perros y gatos", color = Color.White)
        } } }) { padding -> Column(Modifier.padding(padding).fillMaxSize()) {
            TabRow(selectedTabIndex = section) { listOf("Clima", "Perros", "Gatos").forEachIndexed { index, title -> Tab(selected = section == index, onClick = { section = index }, text = { Text(title) }) } }
            when(section) {
                0 -> Content(vm.weather, onRefresh = { vm.refresh(0) }) { item ->
                    item?.let { WeatherContent(it) }
                }
                1 -> Content(vm.dogs, onRefresh = { vm.refresh(1) }) { list ->
                    list?.let { LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        item { Column { Text("${list.size} razas registradas", fontWeight = FontWeight.Bold); if (list.isNotEmpty()) Text("Guardado: ${DateFormat.getDateTimeInstance().format(Date(list.first().savedAt))}", style = MaterialTheme.typography.bodySmall) } }
                        items(list, key = { it.name }) { breed -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp)) {
                            Text(breed.name.replaceFirstChar { it.uppercase() }, fontWeight = FontWeight.Bold)
                            Text(if (breed.subBreeds.isEmpty()) "Sin subrazas" else "Subrazas: ${breed.subBreeds.joinToString(", ")}")
                        } } }
                    } }
                }
                2 -> Content(vm.cats, onRefresh = { vm.refresh(2) }) { list ->
                    list?.let { LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        item { Column { Text("${list.size} datos curiosos", fontWeight = FontWeight.Bold); if (list.isNotEmpty()) Text("Guardado: ${DateFormat.getDateTimeInstance().format(Date(list.first().savedAt))}", style = MaterialTheme.typography.bodySmall) } }
                        items(list, key = { it.position }) { fact -> Card(Modifier.fillMaxWidth()) { Text("${fact.position}. ${fact.fact}", Modifier.padding(16.dp)) } }
                    } }
                }
            }
        } }
    }
}
@Composable private fun <T> Content(state: SectionState<T>, onRefresh: () -> Unit, body: @Composable (T?) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(if (state.local) "Datos locales guardados" else if (state.data != null) "Datos actualizados" else "Consultando datos", color = Green)
            TextButton(onClick = onRefresh, enabled = !state.loading) { Text("Actualizar") }
        }
        if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (state.error != null) Text(if (state.data == null) "No se pudieron obtener datos: ${state.error}" else "No se pudo actualizar. Se muestran datos locales.", Modifier.padding(16.dp), color = MaterialTheme.colorScheme.error)
        if (state.data == null && !state.loading && state.error == null) Text("No hay datos disponibles", Modifier.padding(16.dp))
        body(state.data)
    }
}
@Composable private fun WeatherContent(item: WeatherInfo) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Clima actual en La Paz", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("🌡  ${item.temperature} ${item.temperatureUnit}", style = MaterialTheme.typography.headlineMedium)
            Text("Humedad: ${item.humidity} ${item.humidityUnit}", style = MaterialTheme.typography.titleMedium)
            Text("Viento: ${item.wind} ${item.windUnit}", style = MaterialTheme.typography.titleMedium)
            Text("Observación: ${item.observedAt.replace('T', ' ')}")
        } }
        Text("Guardado: ${DateFormat.getDateTimeInstance().format(Date(item.savedAt))}", style = MaterialTheme.typography.bodySmall)
        Text("Cierra y vuelve a abrir la app sin Internet para comprobar la persistencia.", style = MaterialTheme.typography.bodySmall)
    }
}
