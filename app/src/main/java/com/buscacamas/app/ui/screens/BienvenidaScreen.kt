package com.buscacamas.app.ui.screens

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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.KingBed
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.buscacamas.app.ui.theme.RosaSuave
import com.buscacamas.app.ui.theme.TextoSecundario
import com.buscacamas.app.ui.theme.Vino
import com.buscacamas.app.ui.theme.VinoOscuro

/**
 * Vista 1 · Bienvenida
 * Presenta la propuesta de valor y pide confirmar la mayoría de edad antes de entrar.
 * Navega a: Explorar (botón "Comenzar") o Publicar motel.
 */
@Composable
fun BienvenidaScreen(onComenzar: () -> Unit, onPublicar: () -> Unit) {
    var mayorDeEdad by rememberSaveable { mutableStateOf(false) }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(24.dp))
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.linearGradient(listOf(Vino, VinoOscuro))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.KingBed, contentDescription = null, tint = Color.White, modifier = Modifier.size(52.dp))
            }
            Spacer(Modifier.height(20.dp))
            Text(
                "BuscaCamas",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Vino,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Encuentra, compara y reserva tu motel en minutos, con total discreción.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextoSecundario,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(32.dp))
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Beneficio(Icons.Filled.Search, "Busca por zona y servicios", "Filtra por jacuzzi, garaje privado, temáticas y más.")
                Beneficio(Icons.Filled.EventAvailable, "Reserva sin llamadas", "Elige habitación, hora y duración. Llegas y listo.")
                Beneficio(Icons.Filled.VerifiedUser, "Privacidad primero", "Modo discreto y cobros con nombre neutro.")
            }

            Spacer(Modifier.height(32.dp))
            // Toda la fila es tocable (no solo la casilla) para facilitar el toque.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .toggleable(value = mayorDeEdad, role = Role.Checkbox, onValueChange = { mayorDeEdad = it })
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(checked = mayorDeEdad, onCheckedChange = null, modifier = Modifier.padding(12.dp))
                Text("Confirmo que soy mayor de 18 años", style = MaterialTheme.typography.bodyLarge)
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onComenzar,
                enabled = mayorDeEdad,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("Comenzar", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onPublicar) {
                Icon(Icons.Filled.Storefront, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("¿Tienes un motel? Publícalo aquí")
            }
        }
    }
}

@Composable
private fun Beneficio(icono: ImageVector, titulo: String, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(RosaSuave),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icono, contentDescription = null, tint = Vino)
        }
        Spacer(Modifier.width(16.dp))
        Column {
            Text(titulo, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text(texto, color = TextoSecundario, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
