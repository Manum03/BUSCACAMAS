package com.buscacamas.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.buscacamas.app.AppViewModel
import com.buscacamas.app.data.Amenidad
import com.buscacamas.app.data.moteles
import com.buscacamas.app.navigation.Rutas
import com.buscacamas.app.ui.components.BarraInferior
import com.buscacamas.app.ui.components.CampoSelector
import com.buscacamas.app.ui.components.ChipsDuracion
import com.buscacamas.app.ui.components.MotelCard
import com.buscacamas.app.ui.components.MotelCardCompacta
import com.buscacamas.app.ui.components.TituloSeccion
import com.buscacamas.app.ui.components.coloresChip
import com.buscacamas.app.ui.theme.RosaSuave
import com.buscacamas.app.ui.theme.TextoSecundario
import com.buscacamas.app.ui.theme.Vino
import com.buscacamas.app.ui.theme.VinoOscuro
import com.buscacamas.app.util.formatoFecha
import com.buscacamas.app.util.mostrarCalendario

/**
 * Vista 2 · Explorar (inicio)
 * Buscador principal: zona/nombre, fecha, duración y filtros rápidos.
 * Muestra moteles cercanos y mejor calificados.
 * Navega a: Resultados, Detalle del motel y a las otras pestañas.
 */
@Composable
fun ExplorarScreen(vm: AppViewModel, nav: NavController) {
    val context = LocalContext.current
    val cercanos = moteles.sortedBy { it.distanciaKm }
    val mejores = moteles.sortedByDescending { it.calificacion }
    val buscar = { nav.navigate(Rutas.RESULTADOS) }

    Scaffold(bottomBar = { BarraInferior(nav, Rutas.EXPLORAR) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            // Saludo + ciudad
            item {
                Row(
                    Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Hola 👋", color = TextoSecundario, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "¿Dónde quieres descansar hoy?",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Surface(shape = CircleShape, color = RosaSuave) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = Vino, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Bogotá", color = VinoOscuro, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Panel de búsqueda
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    shadowElevation = 3.dp,
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = vm.texto,
                            onValueChange = { vm.texto = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Zona o nombre del motel") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { buscar() }),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                            ),
                        )
                        CampoSelector(
                            icono = Icons.Filled.CalendarToday,
                            etiqueta = "Fecha de llegada",
                            valor = formatoFecha(vm.fecha),
                            onClick = { mostrarCalendario(context, vm.fecha) { vm.fecha = it } },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text("¿Cuánto tiempo?", style = MaterialTheme.typography.labelLarge, color = TextoSecundario)
                        ChipsDuracion(vm.duracion, { vm.duracion = it })
                        Button(
                            onClick = buscar,
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Icon(Icons.Filled.Search, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Buscar moteles", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }

            // Filtros rápidos (se aplican al buscar)
            item {
                Column {
                    TituloSeccion("Filtros rápidos")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(Amenidad.entries) { a ->
                            FilterChip(
                                selected = a in vm.filtros,
                                onClick = { vm.alternarFiltro(a) },
                                label = { Text(a.etiqueta) },
                                leadingIcon = { Icon(a.icono, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                colors = coloresChip(),
                            )
                        }
                    }
                }
            }

            // Carrusel horizontal
            item {
                Column {
                    TituloSeccion("Cerca de ti", accion = "Ver todos", onAccion = {
                        vm.texto = ""
                        vm.filtros = emptySet() // "Ver todos" muestra todos, sin filtros
                        buscar()
                    })
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(cercanos, key = { it.id }) { m ->
                            MotelCardCompacta(m, vm.duracion, onClick = { nav.navigate(Rutas.detalle(m.id)) })
                        }
                    }
                }
            }

            item { TituloSeccion("Mejor calificados") }
            items(mejores, key = { it.id }) { m ->
                MotelCard(
                    motel = m,
                    duracion = vm.duracion,
                    esFavorito = vm.esFavorito(m),
                    onFavorito = { vm.alternarFavorito(m) },
                    onClick = { nav.navigate(Rutas.detalle(m.id)) },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                )
            }
        }
    }
}
