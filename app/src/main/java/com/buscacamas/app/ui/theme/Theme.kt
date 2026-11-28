package com.buscacamas.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/*
 * Paleta de BuscaCamas
 * - Vino: color principal. Transmite calidez e intimidad sin ser explícito.
 *   Con texto blanco el contraste es 8,4:1 (WCAG AAA).
 * - Dorado: acento para calificaciones (estrellas) y detalles.
 * - Neutros cálidos de fondo para que tarjetas e imágenes resalten.
 * - Contorno: borde de campos y botones, con 4,1:1 sobre blanco (WCAG 1.4.11 pide 3:1).
 */
val Vino = Color(0xFF8E2447)
val VinoOscuro = Color(0xFF5E1530)
val Dorado = Color(0xFFE0A84B)
val Fondo = Color(0xFFFAF7F8)
val Texto = Color(0xFF2B1A20)
val TextoSecundario = Color(0xFF6B5A60)
val Borde = Color(0xFFE8DDE1)
val Contorno = Color(0xFF8A7980)
val RosaSuave = Color(0xFFF6E7EC)
val Exito = Color(0xFF2E7D32)
val ErrorRojo = Color(0xFFB3261E)

private val esquemaClaro = lightColorScheme(
    primary = Vino,
    onPrimary = Color.White,
    primaryContainer = RosaSuave,
    onPrimaryContainer = VinoOscuro,
    secondary = Dorado,
    onSecondary = Texto,
    secondaryContainer = Color(0xFFFBEBD0),
    onSecondaryContainer = Color(0xFF4A3000),
    background = Fondo,
    onBackground = Texto,
    surface = Fondo,
    onSurface = Texto,
    surfaceVariant = Color(0xFFF3ECEF),
    onSurfaceVariant = TextoSecundario,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color(0xFFF3ECEF),
    outline = Contorno,
    outlineVariant = Borde,
    error = ErrorRojo,
    onError = Color.White,
)

@Composable
fun BuscaCamasTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = esquemaClaro,
        typography = Typography(),
        content = content,
    )
}
