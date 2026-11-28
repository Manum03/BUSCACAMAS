@file:OptIn(ExperimentalMaterial3Api::class)

package com.buscacamas.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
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
import com.buscacamas.app.data.Reserva
import com.buscacamas.app.navigation.Rutas
import com.buscacamas.app.navigation.irATab
import com.buscacamas.app.ui.components.BarraInferior
import com.buscacamas.app.ui.components.EstadoChip
import com.buscacamas.app.ui.components.EstadoVacio
import com.buscacamas.app.ui.components.MotelCard
import com.buscacamas.app.ui.components.MotelImagen
import com.buscacamas.app.ui.theme.Borde
import com.buscacamas.app.ui.theme.Fondo
import com.buscacamas.app.ui.theme.RosaSuave
import com.buscacamas.app.ui.theme.TextoSecundario
import com.buscacamas.app.ui.theme.Vino
import com.buscacamas.app.util.formatoFecha
import com.buscacamas.app.util.formatoHora

// ===========================================================================
// Vista 7 · Mis reservas
// Pestañas "Próximas" e "Historial". Navega a: Detalle de reserva o Explorar.
// ===========================================================================
@Composable
fun MisReservasScreen(vm: AppViewModel, nav: NavController) {
    var pestana by rememberSaveable { mutableStateOf(0) }
    val proximas = vm.proximas
    val historial = vm.historial
    val lista = if (pestana == 0) proximas else historial

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis reservas", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Fondo),
            )
        },
        bottomBar = { BarraInferior(nav, Rutas.RESERVAS) },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = pestana, containerColor = Fondo, contentColor = Vino) {
                Tab(selected = pestana == 0, onClick = { pestana = 0 }, text = { Text("Próximas (${proximas.size})") })
                Tab(selected = pestana == 1, onClick = { pestana = 1 }, text = { Text("Historial (${historial.size})") })
            }
            if (lista.isEmpty()) {
                if (pestana == 0) {
                    EstadoVacio(
                        icono = Icons.AutoMirrored.Filled.EventNote,
                        titulo = "No tienes reservas próximas",
                        mensaje = "Cuando reserves, aquí verás tu código y la hora de llegada.",
                        textoBoton = "Explorar moteles",
                        onBoton = { nav.irATab(Rutas.EXPLORAR) },
                    )
                } else {
                    EstadoVacio(
                        icono = Icons.AutoMirrored.Filled.EventNote,
                        titulo = "Sin historial",
                        mensaje = "Tus reservas pasadas y canceladas aparecerán aquí.",
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(lista, key = { it.codigo }) { r ->
                        TarjetaReserva(r, vm.modoDiscreto) {
                            nav.navigate(Rutas.confirmacion(r.codigo, false))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaReserva(reserva: Reserva, modoDiscreto: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Borde),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            MotelImagen(reserva.motel, Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)), tamanoIcono = 28.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    // En modo discreto no se muestra el nombre del motel en la lista.
                    if (modoDiscreto) "Reserva ${reserva.codigo}" else reserva.motel.nombre,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "${formatoFecha(reserva.llegada.toLocalDate())}, ${formatoHora(reserva.llegada)} · ${reserva.duracion.largo}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoSecundario,
                )
                Text(reserva.habitacion.nombre, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
            }
            Spacer(Modifier.width(8.dp))
            EstadoChip(reserva.estado)
        }
    }
}

// ===========================================================================
// Vista 8 · Favoritos
// Moteles guardados con el corazón. Navega a: Detalle del motel o Explorar.
// ===========================================================================
@Composable
fun FavoritosScreen(vm: AppViewModel, nav: NavController) {
    val favoritos = vm.listaFavoritos

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Favoritos", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Fondo),
            )
        },
        bottomBar = { BarraInferior(nav, Rutas.FAVORITOS) },
    ) { padding ->
        if (favoritos.isEmpty()) {
            EstadoVacio(
                icono = Icons.Filled.FavoriteBorder,
                titulo = "Aún no tienes favoritos",
                mensaje = "Toca el corazón en cualquier motel para guardarlo aquí.",
                modifier = Modifier.padding(padding),
                textoBoton = "Explorar moteles",
                onBoton = { nav.irATab(Rutas.EXPLORAR) },
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(favoritos, key = { it.id }) { m ->
                    MotelCard(
                        motel = m,
                        duracion = Duracion.TRES_HORAS,
                        esFavorito = true,
                        onFavorito = { vm.alternarFavorito(m) },
                        onClick = { nav.navigate(Rutas.detalle(m.id)) },
                    )
                }
            }
        }
    }
}

// ===========================================================================
// Vista 9 · Perfil
// Preferencias de privacidad, acceso para dueños y soporte.
// Navega a: Publicar motel o Bienvenida (al salir).
// ===========================================================================
@Composable
fun PerfilScreen(
    vm: AppViewModel,
    nav: NavController,
    nombre: String,
    correo: String,
    onCerrarSesion: () -> Unit,
) {
    val context = LocalContext.current
    var confirmarSalida by remember { mutableStateOf(false) }
    val proximamente = { Toast.makeText(context, "Disponible en la próxima versión", Toast.LENGTH_SHORT).show() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Perfil", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Fondo),
            )
        },
        bottomBar = { BarraInferior(nav, Rutas.PERFIL) },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(64.dp).clip(CircleShape).background(RosaSuave),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Person, contentDescription = null, tint = Vino, modifier = Modifier.size(36.dp))
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        nombre.ifBlank { "Mi cuenta" },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(correo, color = TextoSecundario, style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(Modifier.padding(top = 16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Estadistica("Reservas", vm.reservas.size.toString(), Modifier.weight(1f))
                Estadistica("Favoritos", vm.favoritos.size.toString(), Modifier.weight(1f))
            }

            Seccion("Privacidad")
            FilaInterruptor(
                Icons.Filled.VisibilityOff,
                "Modo discreto",
                "Oculta el nombre del motel en tus reservas y notificaciones",
                vm.modoDiscreto,
            ) { vm.modoDiscreto = it }
            FilaInterruptor(
                Icons.Filled.Notifications,
                "Recordatorios de llegada",
                "Te avisamos 30 minutos antes",
                vm.recordatorios,
            ) { vm.recordatorios = it }

            Seccion("Para negocios")
            FilaNavegable(Icons.Filled.Storefront, "Publicar mi motel", "Llega a más clientes con BuscaCamas") {
                nav.navigate(Rutas.PUBLICAR)
            }

            Seccion("Soporte")
            FilaNavegable(Icons.AutoMirrored.Filled.HelpOutline, "Ayuda y preguntas frecuentes", null, proximamente)
            FilaNavegable(Icons.Filled.Accessibility, "Accesibilidad", "La app respeta el tamaño de letra de tu teléfono", proximamente)
            HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Borde)
            FilaNavegable(Icons.AutoMirrored.Filled.Logout, "Cerrar sesión", null) {
                confirmarSalida = true
            }
        }
    }

    if (confirmarSalida) {
        AlertDialog(
            onDismissRequest = { confirmarSalida = false },
            title = { Text("¿Cerrar sesión?") },
            text = { Text("Tendrás que ingresar tu correo y contraseña para volver a entrar.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarSalida = false
                    onCerrarSesion()
                }) { Text("Cerrar sesión") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarSalida = false }) { Text("Cancelar") }
            },
        )
    }
}

@Composable
private fun Estadistica(etiqueta: String, valor: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(16.dp), color = Color.White, border = BorderStroke(1.dp, Borde)) {
        Column(Modifier.padding(14.dp)) {
            Text(valor, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Vino)
            Text(etiqueta, color = TextoSecundario)
        }
    }
}

@Composable
private fun Seccion(titulo: String) {
    Text(
        titulo.uppercase(),
        modifier = Modifier.padding(top = 24.dp, bottom = 4.dp),
        style = MaterialTheme.typography.labelLarge,
        color = TextoSecundario,
        fontWeight = FontWeight.Bold,
    )
}

/** Fila completa tocable con interruptor (área táctil grande). */
@Composable
private fun FilaInterruptor(
    icono: ImageVector,
    titulo: String,
    descripcion: String,
    valor: Boolean,
    onCambio: (Boolean) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .toggleable(value = valor, role = Role.Switch, onValueChange = onCambio)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icono, contentDescription = null, tint = Vino)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(titulo, fontWeight = FontWeight.SemiBold)
            Text(descripcion, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
        }
        Spacer(Modifier.width(8.dp))
        Switch(checked = valor, onCheckedChange = null)
    }
}

@Composable
private fun FilaNavegable(icono: ImageVector, titulo: String, descripcion: String?, onClick: () -> Unit) {
    Surface(onClick = onClick, color = Color.Transparent, shape = RoundedCornerShape(12.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icono, contentDescription = null, tint = Vino)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(titulo, fontWeight = FontWeight.SemiBold)
                if (descripcion != null) {
                    Text(descripcion, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextoSecundario)
        }
    }
}
