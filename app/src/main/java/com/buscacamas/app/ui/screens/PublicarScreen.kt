@file:OptIn(ExperimentalMaterial3Api::class)

package com.buscacamas.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.buscacamas.app.data.Amenidad
import com.buscacamas.app.ui.components.coloresChip
import com.buscacamas.app.ui.theme.ErrorRojo
import com.buscacamas.app.ui.theme.Exito
import com.buscacamas.app.ui.theme.Fondo
import com.buscacamas.app.ui.theme.TextoSecundario

private val ciudades = listOf("Bogotá", "Medellín", "Cali", "Barranquilla", "Bucaramanga", "Otra")

/**
 * Vista 10 · Publicar mi motel
 * Formulario para que un dueño solicite listar su establecimiento en la app.
 * Navega a: de vuelta a la pantalla anterior (Perfil o Bienvenida) tras enviar.
 */
@Composable
fun PublicarScreen(nav: NavController) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var direccion by rememberSaveable { mutableStateOf("") }
    var ciudad by rememberSaveable { mutableStateOf("Bogotá") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var habitaciones by rememberSaveable { mutableStateOf("") }
    var precio by rememberSaveable { mutableStateOf("") }
    var servicios by rememberSaveable { mutableStateOf(listOf<String>()) }
    var aceptaLegal by rememberSaveable { mutableStateOf(false) }
    var intento by rememberSaveable { mutableStateOf(false) }
    var enviado by rememberSaveable { mutableStateOf(false) }

    val errNombre = intento && nombre.isBlank()
    val errDireccion = intento && direccion.isBlank()
    val errTelefono = intento && telefono.length != 10
    val errHabitaciones = intento && (habitaciones.toIntOrNull() ?: 0) <= 0
    val errPrecio = intento && (precio.toIntOrNull() ?: 0) < 10000
    val errLegal = intento && !aceptaLegal

    val colores = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        errorContainerColor = Color.White,
    )
    val forma = RoundedCornerShape(14.dp)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Publicar mi motel", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Fondo),
            )
        },
        bottomBar = {
            Surface(color = Color.White, shadowElevation = 12.dp) {
                Button(
                    onClick = {
                        intento = true
                        val valido = nombre.isNotBlank() && direccion.isNotBlank() && telefono.length == 10 &&
                            (habitaciones.toIntOrNull() ?: 0) > 0 && (precio.toIntOrNull() ?: 0) >= 10000 && aceptaLegal
                        if (valido) enviado = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .height(52.dp),
                    shape = forma,
                ) { Text("Enviar solicitud", style = MaterialTheme.typography.titleMedium) }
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
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                "Cuéntanos de tu establecimiento. Un asesor verificará los datos antes de publicarlo.",
                color = TextoSecundario,
            )
            OutlinedTextField(
                value = nombre, onValueChange = { nombre = it },
                label = { Text("Nombre del motel") },
                isError = errNombre,
                supportingText = { if (errNombre) Text("Campo obligatorio") },
                singleLine = true, shape = forma, colors = colores,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = direccion, onValueChange = { direccion = it },
                label = { Text("Dirección") },
                isError = errDireccion,
                supportingText = { if (errDireccion) Text("Campo obligatorio") },
                singleLine = true, shape = forma, colors = colores,
                modifier = Modifier.fillMaxWidth(),
            )

            Text("Ciudad", style = MaterialTheme.typography.labelLarge, color = TextoSecundario)
            ciudades.chunked(3).forEach { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    fila.forEach { c ->
                        FilterChip(
                            selected = c == ciudad,
                            onClick = { ciudad = c },
                            label = { Text(c) },
                            colors = coloresChip(),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            OutlinedTextField(
                value = telefono, onValueChange = { v -> telefono = v.filter { it.isDigit() }.take(10) },
                label = { Text("Teléfono de contacto") },
                prefix = { Text("+57 ") },
                isError = errTelefono,
                supportingText = { if (errTelefono) Text("Ingresa 10 dígitos") },
                singleLine = true, shape = forma, colors = colores,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = habitaciones, onValueChange = { v -> habitaciones = v.filter { it.isDigit() }.take(3) },
                    label = { Text("Habitaciones") },
                    isError = errHabitaciones,
                    supportingText = { if (errHabitaciones) Text("Mínimo 1") },
                    singleLine = true, shape = forma, colors = colores,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = precio, onValueChange = { v -> precio = v.filter { it.isDigit() }.take(7) },
                    label = { Text("Precio 3 h") },
                    prefix = { Text("\$ ") },
                    isError = errPrecio,
                    supportingText = { if (errPrecio) Text("Mínimo \$10.000") },
                    singleLine = true, shape = forma, colors = colores,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
            }

            Text("Servicios que ofreces", style = MaterialTheme.typography.labelLarge, color = TextoSecundario)
            Amenidad.entries.chunked(2).forEach { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    fila.forEach { a ->
                        val sel = a.name in servicios
                        FilterChip(
                            selected = sel,
                            onClick = { servicios = if (sel) servicios - a.name else servicios + a.name },
                            label = { Text(a.etiqueta) },
                            leadingIcon = { Icon(a.icono, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            colors = coloresChip(),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(forma)
                    .toggleable(value = aceptaLegal, role = Role.Checkbox, onValueChange = { aceptaLegal = it })
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(checked = aceptaLegal, onCheckedChange = null, modifier = Modifier.padding(12.dp))
                Text(
                    "Confirmo que el establecimiento cuenta con registro mercantil y permiso de funcionamiento.",
                    color = if (errLegal) ErrorRojo else MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    if (enviado) {
        AlertDialog(
            onDismissRequest = { },
            icon = { Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Exito) },
            title = { Text("¡Solicitud enviada!") },
            text = { Text("Recibimos los datos de \"${nombre.trim()}\". Un asesor te contactará en las próximas 48 horas.") },
            confirmButton = {
                TextButton(onClick = {
                    enviado = false
                    nav.popBackStack()
                }) { Text("Entendido") }
            },
        )
    }
}
