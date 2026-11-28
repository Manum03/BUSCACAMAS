@file:OptIn(ExperimentalMaterial3Api::class)

package com.buscacamas.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.buscacamas.app.AppViewModel
import com.buscacamas.app.data.Amenidad
import com.buscacamas.app.data.Orden
import com.buscacamas.app.data.buscarMoteles
import com.buscacamas.app.navigation.Rutas
import com.buscacamas.app.ui.components.EstadoVacio
import com.buscacamas.app.ui.components.MotelCard
import com.buscacamas.app.ui.components.coloresChip
import com.buscacamas.app.ui.theme.Fondo
import com.buscacamas.app.ui.theme.TextoSecundario
import com.buscacamas.app.util.formatoFecha

/**
 * Vista 3 · Resultados
 * Lista de moteles que cumplen la búsqueda, con orden y filtros editables.
 * Navega a: Detalle del motel, o de vuelta a Explorar.
 */
@Composable
fun ResultadosScreen(vm: AppViewModel, nav: NavController) {
    var orden by rememberSaveable { mutableStateOf(Orden.RECOMENDADOS) }
    var mostrarFiltros by remember { mutableStateOf(false) }

    val duracion = vm.duracion
    val base = buscarMoteles(vm.texto, vm.filtros)
    val lista = when (orden) {
        Orden.RECOMENDADOS -> base
        Orden.PRECIO -> base.sortedBy { it.precioDesde(duracion) }
        Orden.CALIFICACION -> base.sortedByDescending { it.calificacion }
        Orden.DISTANCIA -> base.sortedBy { it.distanciaKm }
    }
    val titulo = if (vm.texto.isBlank()) "Moteles en Bogotá" else "Resultados para “${vm.texto.trim()}”"
    val resumen = "${formatoFecha(vm.fecha)} · ${duracion.largo} · ${lista.size} " +
        if (lista.size == 1) "resultado" else "resultados"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(titulo, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text(resumen, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { mostrarFiltros = true }) {
                        BadgedBox(badge = {
                            if (vm.filtros.isNotEmpty()) Badge { Text(vm.filtros.size.toString()) }
                        }) {
                            Icon(Icons.Filled.Tune, contentDescription = "Filtros")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Fondo),
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // Orden
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(Orden.entries) { o ->
                    FilterChip(
                        selected = o == orden,
                        onClick = { orden = o },
                        label = { Text(o.etiqueta) },
                        colors = coloresChip(),
                    )
                }
            }
            // Filtros activos: se pueden quitar con un toque
            if (vm.filtros.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(vm.filtros.toList()) { a ->
                        FilterChip(
                            selected = true,
                            onClick = { vm.alternarFiltro(a) },
                            label = { Text(a.etiqueta) },
                            trailingIcon = {
                                Icon(Icons.Filled.Close, contentDescription = "Quitar filtro ${a.etiqueta}", modifier = Modifier.size(18.dp))
                            },
                            colors = coloresChip(),
                        )
                    }
                }
            }

            if (lista.isEmpty()) {
                EstadoVacio(
                    icono = Icons.Filled.SearchOff,
                    titulo = "No encontramos moteles",
                    mensaje = "Prueba con otra zona o quita algunos filtros.",
                    textoBoton = "Quitar filtros",
                    onBoton = {
                        vm.filtros = emptySet()
                        vm.texto = ""
                    },
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(lista, key = { it.id }) { m ->
                        MotelCard(
                            motel = m,
                            duracion = duracion,
                            esFavorito = vm.esFavorito(m),
                            onFavorito = { vm.alternarFavorito(m) },
                            onClick = { nav.navigate(Rutas.detalle(m.id)) },
                        )
                    }
                }
            }
        }
    }

    if (mostrarFiltros) {
        ModalBottomSheet(onDismissRequest = { mostrarFiltros = false }) {
            Column(
                Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row {
                    Text(
                        "Servicios",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { vm.filtros = emptySet() }) { Text("Limpiar") }
                }
                Amenidad.entries.chunked(2).forEach { fila ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        fila.forEach { a ->
                            FilterChip(
                                selected = a in vm.filtros,
                                onClick = { vm.alternarFiltro(a) },
                                label = { Text(a.etiqueta) },
                                leadingIcon = { Icon(a.icono, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                colors = coloresChip(),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = { mostrarFiltros = false },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("Ver ${buscarMoteles(vm.texto, vm.filtros).size} moteles")
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
