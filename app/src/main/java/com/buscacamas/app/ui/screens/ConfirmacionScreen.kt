@file:OptIn(ExperimentalMaterial3Api::class)

package com.buscacamas.app.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.KingBed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.buscacamas.app.AppViewModel
import com.buscacamas.app.navigation.Rutas
import com.buscacamas.app.navigation.irATab
import com.buscacamas.app.ui.components.EstadoChip
import com.buscacamas.app.ui.components.EstadoVacio
import com.buscacamas.app.ui.theme.Borde
import com.buscacamas.app.ui.theme.ErrorRojo
import com.buscacamas.app.ui.theme.Exito
import com.buscacamas.app.ui.theme.Fondo
import com.buscacamas.app.ui.theme.Texto
import com.buscacamas.app.ui.theme.TextoSecundario
import com.buscacamas.app.ui.theme.Vino
import com.buscacamas.app.util.formatoCOP
import com.buscacamas.app.util.formatoFechaLarga
import com.buscacamas.app.util.formatoHora

/**
 * Vista 6 · Confirmación / detalle de reserva
 * Recién creada: muestra éxito, código y QR para recepción.
 * Abierta desde "Mis reservas": muestra el estado y permite cancelar.
 * Navega a: Mis reservas, Explorar (inicio) o la app de mapas.
 */
@Composable
fun ConfirmacionScreen(vm: AppViewModel, nav: NavController, codigo: String, esNueva: Boolean) {
    val reserva = vm.buscarReserva(codigo)
    val context = LocalContext.current
    var preguntarCancelar by remember { mutableStateOf(false) }

    // Desde una reserva recién hecha, "atrás" lleva al inicio (no de nuevo al formulario).
    BackHandler(enabled = esNueva) { nav.irATab(Rutas.EXPLORAR) }

    if (reserva == null) {
        Scaffold { p -> EstadoVacio(Icons.Filled.SearchOff, "Reserva no encontrada", "Puede que haya sido eliminada.", Modifier.padding(p)) }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (esNueva) "Reserva confirmada" else "Detalle de reserva", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    if (!esNueva) {
                        IconButton(onClick = { nav.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Fondo),
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (esNueva) {
                Box(
                    Modifier.size(96.dp).clip(CircleShape).background(Exito.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Exito, modifier = Modifier.size(64.dp))
                }
                Text(
                    "¡Listo, tu reserva está confirmada!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    if (vm.modoDiscreto) "Te enviamos el código por SMS sin mencionar el nombre del motel."
                    else "Te enviamos el código y los detalles por SMS.",
                    color = TextoSecundario,
                    textAlign = TextAlign.Center,
                )
            } else {
                EstadoChip(reserva.estado)
            }

            // "Tiquete" con código y QR
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Borde),
            ) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Código de reserva", color = TextoSecundario, style = MaterialTheme.typography.labelLarge)
                    Text(
                        reserva.codigo,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Vino,
                        letterSpacing = 4.sp,
                    )
                    Icon(
                        Icons.Filled.QrCode2,
                        contentDescription = "Código QR de la reserva ${reserva.codigo}",
                        tint = Texto,
                        modifier = Modifier.size(150.dp),
                    )
                    Text("Muestra este código en recepción", color = TextoSecundario, style = MaterialTheme.typography.bodySmall)
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Borde),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FilaDetalle(Icons.Filled.LocationOn, "Motel", "${reserva.motel.nombre} · ${reserva.motel.zona}")
                    FilaDetalle(Icons.Filled.KingBed, "Habitación", reserva.habitacion.nombre)
                    FilaDetalle(
                        Icons.Filled.CalendarToday,
                        "Llegada",
                        "${formatoFechaLarga(reserva.llegada.toLocalDate())}, ${formatoHora(reserva.llegada)}",
                    )
                    FilaDetalle(Icons.Filled.Timer, "Duración", "${reserva.duracion.largo} (sales ${formatoHora(reserva.salida)})")
                    FilaDetalle(Icons.Filled.Payments, "Pago", reserva.metodoPago.titulo)
                    FilaDetalle(Icons.AutoMirrored.Filled.ReceiptLong, "Total", formatoCOP(reserva.total))
                }
            }

            OutlinedButton(
                onClick = {
                    val uri = Uri.parse("geo:0,0?q=" + Uri.encode("${reserva.motel.direccion}, ${reserva.motel.ciudad}"))
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                    } catch (e: ActivityNotFoundException) {
                        Toast.makeText(context, "No hay una app de mapas instalada", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Filled.Directions, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Cómo llegar")
            }

            if (esNueva) {
                Button(
                    onClick = { nav.irATab(Rutas.RESERVAS) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                ) { Text("Ver mis reservas", style = MaterialTheme.typography.titleMedium) }
                TextButton(onClick = { nav.irATab(Rutas.EXPLORAR) }) { Text("Volver al inicio") }
            } else if (reserva.esProxima) {
                OutlinedButton(
                    onClick = { preguntarCancelar = true },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ErrorRojo),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRojo),
                ) { Text("Cancelar reserva") }
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (preguntarCancelar) {
        AlertDialog(
            onDismissRequest = { preguntarCancelar = false },
            title = { Text("¿Cancelar esta reserva?") },
            text = { Text("La cancelación es gratis hasta 1 hora antes de tu llegada. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    preguntarCancelar = false
                    vm.cancelar(codigo)
                    Toast.makeText(context, "Reserva cancelada", Toast.LENGTH_SHORT).show()
                    nav.popBackStack()
                }) { Text("Sí, cancelar", color = ErrorRojo) }
            },
            dismissButton = {
                TextButton(onClick = { preguntarCancelar = false }) { Text("No, mantener") }
            },
        )
    }
}

@Composable
private fun FilaDetalle(icono: ImageVector, etiqueta: String, valor: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, contentDescription = null, tint = Vino, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(etiqueta, style = MaterialTheme.typography.labelMedium, color = TextoSecundario)
            Text(valor, fontWeight = FontWeight.SemiBold)
        }
    }
}
