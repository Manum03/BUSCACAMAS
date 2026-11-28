package com.buscacamas.app.ui.components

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.buscacamas.app.data.Duracion
import com.buscacamas.app.data.EstadoReserva
import com.buscacamas.app.data.Motel
import com.buscacamas.app.navigation.Rutas
import com.buscacamas.app.navigation.irATab
import com.buscacamas.app.ui.theme.Borde
import com.buscacamas.app.ui.theme.Contorno
import com.buscacamas.app.ui.theme.Dorado
import com.buscacamas.app.ui.theme.RosaSuave
import com.buscacamas.app.ui.theme.TextoSecundario
import com.buscacamas.app.ui.theme.Vino
import com.buscacamas.app.ui.theme.VinoOscuro
import com.buscacamas.app.util.formatoCOP
import com.buscacamas.app.util.formatoCalificacion
import com.buscacamas.app.util.formatoDistancia

/** "Foto" del motel: degradado con ícono, mientras no haya imágenes reales. */
@Composable
fun MotelImagen(motel: Motel, modifier: Modifier = Modifier, tamanoIcono: Dp = 56.dp) {
    Box(
        modifier = modifier.background(Brush.linearGradient(motel.colores)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = motel.icono,
            contentDescription = null, // decorativa: el nombre del motel ya se lee en el texto
            tint = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.size(tamanoIcono),
        )
    }
}

/** Estrella + "4,8 (326)". Se lee como una sola frase en TalkBack. */
@Composable
fun Calificacion(valor: Double, resenas: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "Calificación ${formatoCalificacion(valor)} de 5, $resenas reseñas"
        },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Star, contentDescription = null, tint = Dorado, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text(formatoCalificacion(valor), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
        Text(" ($resenas)", color = TextoSecundario, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Corazón para guardar en favoritos. */
@Composable
fun BotonFavorito(esFavorito: Boolean, onClick: () -> Unit, sobreImagen: Boolean = true) {
    val descripcion = if (esFavorito) "Quitar de favoritos" else "Agregar a favoritos"
    IconButton(onClick = onClick) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (sobreImagen) Color.White.copy(alpha = 0.92f) else Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (esFavorito) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = descripcion,
                tint = Vino,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

/** Etiqueta pequeña sobre la imagen ("Abierto 24 h"). */
@Composable
fun Etiqueta(texto: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(8.dp), color = Color.White.copy(alpha = 0.92f)) {
        Text(
            texto,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            color = VinoOscuro,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/** Tarjeta grande de motel usada en listas verticales. */
@Composable
fun MotelCard(
    motel: Motel,
    duracion: Duracion,
    esFavorito: Boolean,
    onFavorito: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Borde),
    ) {
        Box(Modifier.fillMaxWidth().height(150.dp)) {
            MotelImagen(motel, Modifier.fillMaxSize())
            if (motel.abierto24h) {
                Etiqueta("Abierto 24 h", Modifier.align(Alignment.TopStart).padding(12.dp))
            }
            Box(Modifier.align(Alignment.TopEnd).padding(4.dp)) {
                BotonFavorito(esFavorito, onFavorito)
            }
        }
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    motel.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Calificacion(motel.calificacion, motel.numResenas)
            }
            Text(
                "${motel.zona} · a ${formatoDistancia(motel.distanciaKm)}",
                color = TextoSecundario,
                style = MaterialTheme.typography.bodyMedium,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                motel.amenidades.take(5).forEach { a ->
                    Icon(a.icono, contentDescription = a.etiqueta, tint = TextoSecundario, modifier = Modifier.size(20.dp))
                }
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text("Desde ", color = TextoSecundario, style = MaterialTheme.typography.bodyMedium)
                Text(
                    formatoCOP(motel.precioDesde(duracion)),
                    color = Vino,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(" / ${duracion.largo}", color = TextoSecundario, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/** Tarjeta angosta para carruseles horizontales ("Cerca de ti"). */
@Composable
fun MotelCardCompacta(
    motel: Motel,
    duracion: Duracion,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.width(220.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Borde),
    ) {
        Box(Modifier.fillMaxWidth().height(110.dp)) {
            MotelImagen(motel, Modifier.fillMaxSize(), tamanoIcono = 44.dp)
            Etiqueta(formatoDistancia(motel.distanciaKm), Modifier.align(Alignment.TopStart).padding(10.dp))
        }
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(motel.nombre, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(motel.zona, color = TextoSecundario, style = MaterialTheme.typography.bodySmall)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Calificacion(motel.calificacion, motel.numResenas, Modifier.weight(1f))
            }
            Text(
                "${formatoCOP(motel.precioDesde(duracion))} · ${duracion.corto}",
                color = Vino,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun TituloSeccion(texto: String, modifier: Modifier = Modifier, accion: String? = null, onAccion: () -> Unit = {}) {
    Row(
        modifier = modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 20.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            texto,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
        )
        if (accion != null) {
            TextButton(onClick = onAccion) { Text(accion) }
        }
    }
}

/** Fila de chips para elegir la duración de la estadía. */
@Composable
fun ChipsDuracion(seleccionada: Duracion, onSeleccion: (Duracion) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Duracion.entries.forEach { d ->
            FilterChip(
                selected = d == seleccionada,
                onClick = { onSeleccion(d) },
                label = { Text(d.corto) },
                colors = coloresChip(),
            )
        }
    }
}

@Composable
fun coloresChip() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = RosaSuave,
    selectedLabelColor = VinoOscuro,
    selectedLeadingIconColor = Vino,
    selectedTrailingIconColor = Vino,
)

/** Campo "botón" que muestra un valor y abre un selector (fecha, hora). */
@Composable
fun CampoSelector(
    icono: ImageVector,
    etiqueta: String,
    valor: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 56.dp),
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Contorno),
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icono, contentDescription = null, tint = Vino)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(etiqueta, style = MaterialTheme.typography.labelMedium, color = TextoSecundario)
                Text(valor, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/** Mensaje amable cuando una lista está vacía, con una acción para salir de ahí. */
@Composable
fun EstadoVacio(
    icono: ImageVector,
    titulo: String,
    mensaje: String,
    modifier: Modifier = Modifier,
    textoBoton: String? = null,
    onBoton: () -> Unit = {},
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.size(88.dp).clip(CircleShape).background(RosaSuave),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icono, contentDescription = null, tint = Vino, modifier = Modifier.size(44.dp))
        }
        Text(titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(mensaje, color = TextoSecundario, textAlign = TextAlign.Center)
        if (textoBoton != null) {
            Button(onClick = onBoton, shape = RoundedCornerShape(14.dp)) { Text(textoBoton) }
        }
    }
}

/** Píldora con el estado de la reserva. Usa texto además de color. */
@Composable
fun EstadoChip(estado: EstadoReserva) {
    val (fondo, texto) = when (estado) {
        EstadoReserva.CONFIRMADA -> Color(0xFFE8F5E9) to Color(0xFF1B5E20)
        EstadoReserva.COMPLETADA -> Color(0xFFF3ECEF) to TextoSecundario
        EstadoReserva.CANCELADA -> Color(0xFFFDECEA) to Color(0xFFB3261E)
    }
    Surface(shape = CircleShape, color = fondo) {
        Text(
            estado.etiqueta,
            color = texto,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

// ---------------------------------------------------------------------------
// Menú inferior (presente en las 4 pestañas principales)
// ---------------------------------------------------------------------------

private data class PestanaInfo(
    val ruta: String,
    val etiqueta: String,
    val icono: ImageVector,
    val iconoSeleccionado: ImageVector,
)

private val pestanas = listOf(
    PestanaInfo(Rutas.EXPLORAR, "Explorar", Icons.Outlined.Explore, Icons.Filled.Explore),
    PestanaInfo(Rutas.RESERVAS, "Reservas", Icons.AutoMirrored.Outlined.EventNote, Icons.AutoMirrored.Filled.EventNote),
    PestanaInfo(Rutas.FAVORITOS, "Favoritos", Icons.Filled.FavoriteBorder, Icons.Filled.Favorite),
    PestanaInfo(Rutas.PERFIL, "Perfil", Icons.Outlined.Person, Icons.Filled.Person),
)

@Composable
fun BarraInferior(nav: NavController, rutaActual: String) {
    NavigationBar(containerColor = Color.White) {
        pestanas.forEach { p ->
            val seleccionada = p.ruta == rutaActual
            NavigationBarItem(
                selected = seleccionada,
                onClick = { if (!seleccionada) nav.irATab(p.ruta) },
                icon = { Icon(if (seleccionada) p.iconoSeleccionado else p.icono, contentDescription = null) },
                label = { Text(p.etiqueta) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = RosaSuave,
                    selectedIconColor = Vino,
                    selectedTextColor = Vino,
                    unselectedIconColor = TextoSecundario,
                    unselectedTextColor = TextoSecundario,
                ),
            )
        }
    }
}
