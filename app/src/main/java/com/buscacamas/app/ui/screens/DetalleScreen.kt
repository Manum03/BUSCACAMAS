package com.buscacamas.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.buscacamas.app.AppViewModel
import com.buscacamas.app.data.Duracion
import com.buscacamas.app.data.Habitacion
import com.buscacamas.app.data.motelPorId
import com.buscacamas.app.navigation.Rutas
import com.buscacamas.app.ui.components.Calificacion
import com.buscacamas.app.ui.components.ChipsDuracion
import com.buscacamas.app.ui.components.EstadoVacio
import com.buscacamas.app.ui.components.MotelImagen
import com.buscacamas.app.ui.theme.Borde
import com.buscacamas.app.ui.theme.RosaSuave
import com.buscacamas.app.ui.theme.TextoSecundario
import com.buscacamas.app.ui.theme.Vino
import com.buscacamas.app.util.formatoCOP
import com.buscacamas.app.util.formatoDistancia

/**
 * Vista 4 · Detalle del motel
 * Información completa: servicios, descripción, duración y tipos de habitación con precio.
 * Navega a: Formulario de reserva (botón "Reservar") o de vuelta a la lista.
 */
@Composable
fun DetalleScreen(vm: AppViewModel, nav: NavController, motelId: String) {
    val motel = motelPorId(motelId)
    if (motel == null) {
        Scaffold { p -> EstadoVacio(Icons.Filled.SearchOff, "Motel no encontrado", "Vuelve e intenta de nuevo.", Modifier.padding(p)) }
        return
    }
    val context = LocalContext.current
    var habitacionId by rememberSaveable { mutableStateOf(motel.habitaciones.first().id) }
    val habitacion = motel.habitaciones.firstOrNull { it.id == habitacionId } ?: motel.habitaciones.first()
    val esFavorito = vm.esFavorito(motel)

    Scaffold(
        // La imagen va detrás de la barra de estado; los márgenes se manejan a mano.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            Surface(color = Color.White, shadowElevation = 12.dp) {
                Row(
                    Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            "${habitacion.nombre} · ${vm.duracion.largo}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextoSecundario,
                        )
                        Text(
                            formatoCOP(habitacion.precioPara(vm.duracion)),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Vino,
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Button(
                        onClick = { nav.navigate(Rutas.reserva(motel.id, habitacion.id)) },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text("Reservar", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        },
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize(), contentPadding = padding) {
            item {
                Box(Modifier.fillMaxWidth().height(280.dp)) {
                    MotelImagen(motel, Modifier.fillMaxSize(), tamanoIcono = 96.dp)
                    Row(Modifier.fillMaxWidth().statusBarsPadding().padding(8.dp)) {
                        BotonCircular(Icons.AutoMirrored.Filled.ArrowBack, "Volver") { nav.popBackStack() }
                        Spacer(Modifier.weight(1f))
                        BotonCircular(
                            if (esFavorito) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            if (esFavorito) "Quitar de favoritos" else "Agregar a favoritos",
                        ) { vm.alternarFavorito(motel) }
                        BotonCircular(Icons.Filled.Share, "Compartir") {
                            val envio = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Mira ${motel.nombre} (${motel.zona}) en BuscaCamas")
                            }
                            context.startActivity(Intent.createChooser(envio, "Compartir"))
                        }
                    }
                }
            }

            item {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(motel.nombre, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Calificacion(motel.calificacion, motel.numResenas)
                    FilaInfo(Icons.Filled.LocationOn, "${motel.direccion}, ${motel.zona} · a ${formatoDistancia(motel.distanciaKm)}")
                    FilaInfo(Icons.Filled.Schedule, motel.horario)

                    HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Borde)
                    Text("Servicios", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    motel.amenidades.chunked(2).forEach { fila ->
                        Row {
                            fila.forEach { a ->
                                Row(Modifier.weight(1f).padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(a.icono, contentDescription = null, tint = Vino, modifier = Modifier.size(22.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Text(a.etiqueta)
                                }
                            }
                            if (fila.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }

                    HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Borde)
                    Text("Acerca del lugar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(motel.descripcion, color = TextoSecundario)

                    HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Borde)
                    Text("¿Cuánto tiempo?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    ChipsDuracion(vm.duracion, { vm.duracion = it })
                    Spacer(Modifier.height(8.dp))
                    Text("Elige tu habitación", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }

            items(motel.habitaciones, key = { it.id }) { h ->
                TarjetaHabitacion(
                    habitacion = h,
                    duracion = vm.duracion,
                    seleccionada = h.id == habitacion.id,
                    onClick = { habitacionId = h.id },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                )
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun BotonCircular(icono: ImageVector, descripcion: String, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.92f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icono, contentDescription = descripcion, tint = Vino)
        }
    }
}

@Composable
private fun FilaInfo(icono: ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, contentDescription = null, tint = TextoSecundario, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(texto, color = TextoSecundario, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Opción de habitación. Funciona como botón de radio para TalkBack. */
@Composable
private fun TarjetaHabitacion(
    habitacion: Habitacion,
    duracion: Duracion,
    seleccionada: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val forma = RoundedCornerShape(16.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(forma)
            .selectable(selected = seleccionada, onClick = onClick, role = Role.RadioButton),
        shape = forma,
        color = if (seleccionada) RosaSuave else Color.White,
        border = BorderStroke(if (seleccionada) 2.dp else 1.dp, if (seleccionada) Vino else Borde),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = seleccionada, onClick = null)
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(habitacion.nombre, fontWeight = FontWeight.Bold)
                Text(habitacion.descripcion, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.People, contentDescription = null, tint = TextoSecundario, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Hasta ${habitacion.capacidad} personas", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                }
            }
            Text(formatoCOP(habitacion.precioPara(duracion)), fontWeight = FontWeight.Bold, color = Vino)
        }
    }
}
