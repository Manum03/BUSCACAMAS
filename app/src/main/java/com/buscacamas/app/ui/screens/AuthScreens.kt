@file:OptIn(ExperimentalMaterial3Api::class)

package com.buscacamas.app.ui.screens

import android.util.Patterns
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.KingBed
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.buscacamas.app.auth.AuthViewModel
import com.buscacamas.app.ui.theme.ErrorRojo
import com.buscacamas.app.ui.theme.Exito
import com.buscacamas.app.ui.theme.Fondo
import com.buscacamas.app.ui.theme.TextoSecundario
import com.buscacamas.app.ui.theme.Vino
import com.buscacamas.app.ui.theme.VinoOscuro

private fun correoValido(correo: String): Boolean =
    Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches()

private const val CLAVE_MINIMA = 6

/**
 * Vista 11 · Iniciar sesión
 * Correo + contraseña con Firebase Authentication. Permite recuperar la contraseña
 * por correo y lleva a "Crear cuenta".
 * Navega a: Explorar (al entrar) o Registro.
 */
@Composable
fun LoginScreen(
    authVm: AuthViewModel,
    onEntrar: () -> Unit,
    onCrearCuenta: () -> Unit,
) {
    var correo by rememberSaveable { mutableStateOf("") }
    var clave by rememberSaveable { mutableStateOf("") }
    var intento by rememberSaveable { mutableStateOf(false) }
    var pidioRecuperar by rememberSaveable { mutableStateOf(false) }

    // Al llegar a esta pantalla no se arrastran errores de otra.
    LaunchedEffect(Unit) { authVm.limpiarMensajes() }

    val errCorreo = intento && !correoValido(correo)
    val errClave = intento && clave.isEmpty()

    fun entrar() {
        intento = true
        if (correoValido(correo) && clave.isNotEmpty()) {
            authVm.iniciarSesion(correo, clave, onEntrar)
        }
    }

    Scaffold { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(Modifier.height(16.dp))
            Logo()
            Text("Inicia sesión", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Tus reservas y favoritos quedan asociados a tu cuenta.",
                color = TextoSecundario,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))

            CampoCorreo(correo, { correo = it }, errCorreo)
            CampoClave(
                valor = clave,
                onCambio = { clave = it },
                etiqueta = "Contraseña",
                error = if (errClave) "Escribe tu contraseña" else null,
                imeAction = ImeAction.Done,
                onListo = { entrar() },
            )

            Avisos(authVm)

            BotonPrincipal("Iniciar sesión", cargando = authVm.cargando, onClick = { entrar() })

            TextButton(
                onClick = {
                    pidioRecuperar = true
                    if (correoValido(correo)) authVm.recuperarClave(correo)
                },
                enabled = !authVm.cargando,
            ) { Text("¿Olvidaste tu contraseña?") }
            if (pidioRecuperar && !correoValido(correo)) {
                Text(
                    "Para recuperar la contraseña, escribe primero tu correo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario,
                )
            }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            Text("¿No tienes cuenta?", color = TextoSecundario)
            OutlinedButton(
                onClick = onCrearCuenta,
                enabled = !authVm.cargando,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
            ) { Text("Crear cuenta", style = MaterialTheme.typography.titleMedium) }
        }
    }
}

/**
 * Vista 12 · Crear cuenta
 * Registro con nombre, correo y contraseña (mínimo 6 caracteres, confirmada).
 * Navega a: Explorar (al crear la cuenta) o de vuelta a Iniciar sesión.
 */
@Composable
fun RegistroScreen(
    authVm: AuthViewModel,
    onRegistrado: () -> Unit,
    onVolver: () -> Unit,
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var clave by rememberSaveable { mutableStateOf("") }
    var confirmacion by rememberSaveable { mutableStateOf("") }
    var intento by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) { authVm.limpiarMensajes() }

    val errNombre = intento && nombre.isBlank()
    val errCorreo = intento && !correoValido(correo)
    val errClave = intento && clave.length < CLAVE_MINIMA
    val errConfirmacion = intento && confirmacion != clave

    fun crear() {
        intento = true
        val valido = nombre.isNotBlank() && correoValido(correo) &&
            clave.length >= CLAVE_MINIMA && confirmacion == clave
        if (valido) authVm.registrar(nombre, correo, clave, onRegistrado)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear cuenta", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "Solo pedimos lo necesario. Tu nombre puede ser un alias.",
                color = TextoSecundario,
            )
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it.take(40) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nombre o alias") },
                isError = errNombre,
                supportingText = { if (errNombre) Text("Escribe un nombre o alias") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next,
                ),
                colors = coloresCampoAuth(),
            )
            CampoCorreo(correo, { correo = it }, errCorreo)
            CampoClave(
                valor = clave,
                onCambio = { clave = it },
                etiqueta = "Contraseña",
                error = if (errClave) "Mínimo $CLAVE_MINIMA caracteres" else null,
                ayuda = "Mínimo $CLAVE_MINIMA caracteres",
                imeAction = ImeAction.Next,
            )
            CampoClave(
                valor = confirmacion,
                onCambio = { confirmacion = it },
                etiqueta = "Confirmar contraseña",
                error = if (errConfirmacion) "Las contraseñas no coinciden" else null,
                imeAction = ImeAction.Done,
                onListo = { crear() },
            )

            Avisos(authVm)

            BotonPrincipal("Crear cuenta", cargando = authVm.cargando, onClick = { crear() })
            Spacer(Modifier.height(8.dp))
        }
    }
}

// ---------------------------------------------------------------------------
// Piezas compartidas por Login y Registro
// ---------------------------------------------------------------------------

@Composable
private fun Logo() {
    Box(
        Modifier
            .size(72.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Vino, VinoOscuro))),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Filled.KingBed, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
    }
}

@Composable
private fun coloresCampoAuth() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    errorContainerColor = Color.White,
)

@Composable
private fun CampoCorreo(valor: String, onCambio: (String) -> Unit, conError: Boolean) {
    OutlinedTextField(
        value = valor,
        onValueChange = { onCambio(it.trim()) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Correo electrónico") },
        isError = conError,
        supportingText = { if (conError) Text("Escribe un correo válido, por ejemplo nombre@correo.com") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        colors = coloresCampoAuth(),
    )
}

/** Campo de contraseña con botón para mostrar u ocultar lo escrito. */
@Composable
private fun CampoClave(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    error: String?,
    imeAction: ImeAction,
    ayuda: String? = null,
    onListo: () -> Unit = {},
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(etiqueta) },
        isError = error != null,
        supportingText = {
            when {
                error != null -> Text(error)
                ayuda != null -> Text(ayuda)
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = if (visible) "Ocultar contraseña" else "Mostrar contraseña",
                )
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = { onListo() }),
        colors = coloresCampoAuth(),
    )
}

/** Muestra el error o el mensaje informativo del AuthViewModel, si hay. */
@Composable
private fun Avisos(authVm: AuthViewModel) {
    val error = authVm.error
    val mensaje = authVm.mensaje
    if (error != null) {
        Aviso(Icons.Filled.ErrorOutline, error, fondo = Color(0xFFFDECEA), color = ErrorRojo)
    } else if (mensaje != null) {
        Aviso(Icons.Filled.CheckCircle, mensaje, fondo = Color(0xFFE8F5E9), color = Exito)
    }
}

@Composable
private fun Aviso(icono: androidx.compose.ui.graphics.vector.ImageVector, texto: String, fondo: Color, color: Color) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), color = fondo) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icono, contentDescription = null, tint = color)
            Spacer(Modifier.width(10.dp))
            Text(texto, color = color, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun BotonPrincipal(texto: String, cargando: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = !cargando,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        if (cargando) {
            CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
            Spacer(Modifier.width(12.dp))
            Text("Un momento…")
        } else {
            Text(texto, style = MaterialTheme.typography.titleMedium)
        }
    }
}
