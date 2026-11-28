@file:OptIn(ExperimentalMaterial3Api::class)

package com.buscacamas.app.ui.screens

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.buscacamas.app.AppViewModel
import com.buscacamas.app.data.Amenidad
import com.buscacamas.app.data.MetodoPago
import com.buscacamas.app.data.motelPorId
import com.buscacamas.app.navigation.Rutas
import com.buscacamas.app.ui.components.CampoSelector
import com.buscacamas.app.ui.components.ChipsDuracion
import com.buscacamas.app.ui.components.EstadoVacio
import com.buscacamas.app.ui.components.MotelImagen
import com.buscacamas.app.ui.theme.Borde
import com.buscacamas.app.ui.theme.Fondo
import com.buscacamas.app.ui.theme.RosaSuave
import com.buscacamas.app.ui.theme.TextoSecundario
import com.buscacamas.app.ui.theme.Vino
import com.buscacamas.app.util.formatoCOP
import com.buscacamas.app.util.formatoFecha
import com.buscacamas.app.util.formatoHora
import com.buscacamas.app.util.mostrarCalendario
import com.buscacamas.app.util.mostrarReloj
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.math.roundToInt

/**
 * Vista 5 · Formulario de reserva
 * Pide lo mínimo: cuándo llega, cuánto tiempo, un nombre o alias, un celular y el método de pago.
 * Valida los datos antes de enviar y muestra el total en todo momento.
 * Navega a: Confirmación (al confirmar) o de vuelta al Detalle.
 */
@Composable
fun ReservaScreen(
    vm: AppViewModel,
    nav: NavController,
    motelId: String,
    habitacionId: String,
    nombreInicial: String = "",
) {
    val motel = motelPorId(motelId)
    val habitacion = motel?.habitaciones?.firstOrNull { it.id == habitacionId }
    if (motel == null || habitacion == null) {
        Scaffold { p -> EstadoVacio(Icons.Filled.SearchOff, "Habitación no disponible", "Vuelve e intenta de nuevo.", Modifier.padding(p)) }
        return
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    // Hora sugerida: la próxima hora en punto.
    val sugerida = remember { LocalDateTime.now().plusHours(1).withMinute(0).withSecond(0).withNano(0) }
    var fecha by rememberSaveable {
        mutableStateOf(if (vm.fecha.isAfter(LocalDate.now())) vm.fecha else sugerida.toLocalDate())
    }
    var hora by rememberSaveable { mutableStateOf(sugerida.toLocalTime()) }
    var duracion by rememberSaveable { mutableStateOf(vm.duracion) }
    var nombre by rememberSaveable { mutableStateOf(nombreInicial) } // se prellena con el nombre de la cuenta
    var telefono by rememberSaveable { mutableStateOf("") }
    var notas by rememberSaveable { mutableStateOf("") }
    var garaje by rememberSaveable { mutableStateOf(Amenidad.GARAJE in motel.amenidades) }
    var pago by rememberSaveable { mutableStateOf(MetodoPago.EN_EL_LUGAR) }
    var intentoEnviar by rememberSaveable { mutableStateOf(false) }
    var enviando by remember { mutableStateOf(false) }

    val llegada = LocalDateTime.of(fecha, hora)
    val salida = llegada.plusHours(duracion.horas)
    val subtotal = habitacion.precioPara(duracion)
    val servicio = (subtotal * 0.05 / 100).roundToInt() * 100 // 5 % redondeado a la centena
    val total = subtotal + servicio
    val errorNombre = intentoEnviar && nombre.isBlank()
    // Celular colombiano: 10 dígitos y empieza por 3
    val telefonoValido = telefono.length == 10 && telefono.startsWith("3")
    val errorTelefono = intentoEnviar && !telefonoValido

    fun confirmar() {
        intentoEnviar = true
        if (nombre.isBlank() || !telefonoValido) {
            scope.launch { snackbar.showSnackbar("Revisa los campos marcados en rojo") }
            return
        }
        if (llegada.isBefore(LocalDateTime.now())) {
            scope.launch { snackbar.showSnackbar("Elige una hora de llegada futura") }
            return
        }
        enviando = true
        scope.launch {
            delay(900) // simula la llamada al servidor
            val reserva = vm.crearReserva(
                motel = motel,
                habitacion = habitacion,
                llegada = llegada,
                duracion = duracion,
                nombre = nombre,
                telefono = telefono,
                metodoPago = pago,
                subtotal = subtotal,
                tarifaServicio = servicio,
                garajePrivado = garaje,
                notas = notas,
            )
            enviando = false
            nav.navigate(Rutas.confirmacion(reserva.codigo, true)) {
                popUpTo(Rutas.RESERVA) { inclusive = true }
            }
        }
    }

    val coloresCampo = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        errorContainerColor = Color.White,
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Completa tu reserva", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Fondo),
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            Surface(color = Color.White, shadowElevation = 12.dp) {
                Button(
                    onClick = { confirmar() },
                    enabled = !enviando,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    if (enviando) {
                        CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(Modifier.width(12.dp))
                        Text("Confirmando…")
                    } else {
                        Text("Confirmar reserva · ${formatoCOP(total)}", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Resumen de lo elegido
            Surface(shape = RoundedCornerShape(16.dp), color = Color.White, border = BorderStroke(1.dp, Borde)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    MotelImagen(motel, Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)), tamanoIcono = 28.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(motel.nombre, fontWeight = FontWeight.Bold)
                        Text(habitacion.nombre, color = TextoSecundario)
                        Text(motel.zona, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                    }
                }
            }

            Paso(1, "¿Cuándo llegas?")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoSelector(
                    icono = Icons.Filled.CalendarToday,
                    etiqueta = "Fecha",
                    valor = formatoFecha(fecha),
                    onClick = { mostrarCalendario(context, fecha) { fecha = it } },
                    modifier = Modifier.weight(1f),
                )
                CampoSelector(
                    icono = Icons.Filled.Schedule,
                    etiqueta = "Hora de llegada",
                    valor = formatoHora(hora),
                    onClick = { mostrarReloj(context, hora) { hora = it } },
                    modifier = Modifier.weight(1f),
                )
            }
            Text("¿Cuánto tiempo?", style = MaterialTheme.typography.labelLarge, color = TextoSecundario)
            ChipsDuracion(duracion, { duracion = it })
            Text(
                "Sales aprox. ${formatoFecha(salida.toLocalDate()).lowercase()} a las ${formatoHora(salida)}",
                style = MaterialTheme.typography.bodySmall,
                color = TextoSecundario,
            )

            Paso(2, "Tus datos")
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nombre o alias") },
                supportingText = {
                    Text(if (errorNombre) "Escribe un nombre o alias" else "Puedes usar un alias: solo lo verá recepción.")
                },
                isError = errorNombre,
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                colors = coloresCampo,
            )
            OutlinedTextField(
                value = telefono,
                onValueChange = { nuevo -> telefono = nuevo.filter { it.isDigit() }.take(10) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Celular") },
                prefix = { Text("+57 ") },
                supportingText = {
                    Text(if (errorTelefono) "Ingresa un celular de 10 dígitos que empiece por 3" else "Para enviarte el código por SMS.")
                },
                isError = errorTelefono,
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                colors = coloresCampo,
            )
            if (Amenidad.GARAJE in motel.amenidades) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .toggleable(value = garaje, role = Role.Switch, onValueChange = { garaje = it })
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.DirectionsCar, contentDescription = null, tint = Vino)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Garaje privado al llegar", fontWeight = FontWeight.SemiBold)
                        Text("Te esperamos con el garaje abierto", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                    }
                    Switch(checked = garaje, onCheckedChange = null)
                }
            }
            OutlinedTextField(
                value = notas,
                onValueChange = { notas = it.take(200) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Peticiones especiales (opcional)") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                colors = coloresCampo,
            )

            Paso(3, "Método de pago")
            MetodoPago.entries.forEach { m ->
                val sel = m == pago
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .selectable(selected = sel, role = Role.RadioButton, onClick = { pago = m }),
                    shape = RoundedCornerShape(14.dp),
                    color = if (sel) RosaSuave else Color.White,
                    border = BorderStroke(if (sel) 2.dp else 1.dp, if (sel) Vino else Borde),
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = sel, onClick = null)
                        Spacer(Modifier.width(8.dp))
                        Icon(m.icono, contentDescription = null, tint = Vino)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(m.titulo, fontWeight = FontWeight.SemiBold)
                            Text(m.descripcion, style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                        }
                    }
                }
            }

            Paso(4, "Resumen")
            Surface(shape = RoundedCornerShape(16.dp), color = Color.White, border = BorderStroke(1.dp, Borde)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilaPrecio("${habitacion.nombre} · ${duracion.largo}", formatoCOP(subtotal))
                    FilaPrecio("Tarifa de servicio", formatoCOP(servicio))
                    HorizontalDivider(color = Borde)
                    FilaPrecio("Total", formatoCOP(total), destacado = true)
                }
            }
            Text(
                "Cancelación gratis hasta 1 hora antes de tu llegada.",
                style = MaterialTheme.typography.bodySmall,
                color = TextoSecundario,
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun Paso(numero: Int, titulo: String) {
    Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(28.dp).clip(CircleShape).background(Vino),
            contentAlignment = Alignment.Center,
        ) {
            Text(numero.toString(), color = Color.White, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun FilaPrecio(etiqueta: String, valor: String, destacado: Boolean = false) {
    Row(Modifier.fillMaxWidth()) {
        Text(
            etiqueta,
            modifier = Modifier.weight(1f),
            fontWeight = if (destacado) FontWeight.Bold else FontWeight.Normal,
            color = if (destacado) MaterialTheme.colorScheme.onSurface else TextoSecundario,
        )
        Text(
            valor,
            fontWeight = FontWeight.Bold,
            color = if (destacado) Vino else MaterialTheme.colorScheme.onSurface,
            style = if (destacado) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
        )
    }
}
