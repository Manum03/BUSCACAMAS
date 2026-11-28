package com.buscacamas.app.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HotTub
import androidx.compose.material.icons.filled.KingBed
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Spa
import androidx.compose.ui.graphics.Color
import java.text.Normalizer

/*
 * Datos de ejemplo para esta primera versión (todavía no hay backend).
 * Los nombres y direcciones son ficticios.
 */

private fun precios(tres: Int, seis: Int, doce: Int, noche: Int): Map<Duracion, Int> = mapOf(
    Duracion.TRES_HORAS to tres,
    Duracion.SEIS_HORAS to seis,
    Duracion.DOCE_HORAS to doce,
    Duracion.NOCHE to noche,
)

val moteles: List<Motel> = listOf(
    Motel(
        id = "aurora",
        nombre = "Aurora Suites",
        zona = "Chapinero",
        ciudad = "Bogotá",
        direccion = "Cra. 13 # 58-21",
        descripcion = "Suites modernas con iluminación regulable, sonido envolvente y jacuzzi " +
            "privado. Ingreso directo desde el garaje a la habitación.",
        horario = "Abierto 24 horas",
        distanciaKm = 1.2,
        calificacion = 4.8,
        numResenas = 326,
        amenidades = listOf(Amenidad.JACUZZI, Amenidad.GARAJE, Amenidad.SMART_TV, Amenidad.MINIBAR, Amenidad.WIFI),
        habitaciones = listOf(
            Habitacion("aurora-std", "Suite Estándar", "Cama king, Smart TV y baño privado.", 2, precios(75000, 110000, 150000, 170000)),
            Habitacion("aurora-jac", "Suite Jacuzzi", "Jacuzzi para dos, luces LED y minibar.", 2, precios(120000, 165000, 220000, 250000)),
            Habitacion("aurora-pres", "Suite Presidencial", "Jacuzzi, sauna privado y sala con bar.", 2, precios(180000, 240000, 310000, 350000)),
        ),
        colores = listOf(Color(0xFF8E2447), Color(0xFF3B0A1E)),
        icono = Icons.Filled.Favorite,
    ),
    Motel(
        id = "luna",
        nombre = "Luna Azul",
        zona = "Usaquén",
        ciudad = "Bogotá",
        direccion = "Cl. 140 # 9-45",
        descripcion = "Ambiente tranquilo y elegante, ideal para desconectarse. Habitaciones " +
            "insonorizadas y room service toda la noche.",
        horario = "Abierto 24 horas",
        distanciaKm = 4.6,
        calificacion = 4.6,
        numResenas = 198,
        amenidades = listOf(Amenidad.GARAJE, Amenidad.ROOM_SERVICE, Amenidad.SMART_TV, Amenidad.WIFI),
        habitaciones = listOf(
            Habitacion("luna-std", "Habitación Clásica", "Cama doble, TV y baño privado.", 2, precios(60000, 90000, 125000, 140000)),
            Habitacion("luna-sup", "Habitación Superior", "Cama king, sillón y ducha doble.", 2, precios(85000, 120000, 160000, 180000)),
        ),
        colores = listOf(Color(0xFF1E3A8A), Color(0xFF0B1437)),
        icono = Icons.Filled.NightlightRound,
    ),
    Motel(
        id = "refugio",
        nombre = "Refugio 80",
        zona = "Calle 80",
        ciudad = "Bogotá",
        direccion = "Av. Cl. 80 # 69-12",
        descripcion = "Opción económica y práctica sobre la Calle 80. Habitaciones limpias, " +
            "garaje privado y check-in en menos de un minuto.",
        horario = "Abierto 24 horas",
        distanciaKm = 6.3,
        calificacion = 4.2,
        numResenas = 411,
        amenidades = listOf(Amenidad.GARAJE, Amenidad.WIFI, Amenidad.SMART_TV),
        habitaciones = listOf(
            Habitacion("ref-std", "Habitación Sencilla", "Cama doble y baño privado.", 2, precios(45000, 65000, 90000, 100000)),
            Habitacion("ref-jac", "Habitación con Jacuzzi", "Jacuzzi, cama king y TV.", 2, precios(80000, 110000, 140000, 155000)),
        ),
        colores = listOf(Color(0xFF7C2D12), Color(0xFF2A0E05)),
        icono = Icons.Filled.KingBed,
    ),
    Motel(
        id = "oasis",
        nombre = "Oasis Norte",
        zona = "Autopista Norte",
        ciudad = "Bogotá",
        direccion = "Autopista Norte # 175-30",
        descripcion = "Habitaciones temáticas (selva, Caribe y espacio), sauna y turco. " +
            "Perfecto para celebrar una fecha especial.",
        horario = "Abierto 24 horas",
        distanciaKm = 9.8,
        calificacion = 4.7,
        numResenas = 254,
        amenidades = listOf(Amenidad.TEMATICA, Amenidad.JACUZZI, Amenidad.SAUNA, Amenidad.GARAJE, Amenidad.MINIBAR),
        habitaciones = listOf(
            Habitacion("oasis-tem", "Temática Caribe", "Decoración de playa, jacuzzi y luces cálidas.", 2, precios(110000, 150000, 200000, 230000)),
            Habitacion("oasis-spa", "Suite Spa", "Sauna, turco y jacuzzi privados.", 2, precios(150000, 200000, 260000, 300000)),
        ),
        colores = listOf(Color(0xFF065F46), Color(0xFF022C22)),
        icono = Icons.Filled.Spa,
    ),
    Motel(
        id = "nido",
        nombre = "Nido Urbano",
        zona = "Teusaquillo",
        ciudad = "Bogotá",
        direccion = "Cl. 45 # 20-08",
        descripcion = "Pequeño, céntrico y muy bien calificado por su limpieza. Wi-Fi rápido " +
            "y minibar con productos locales.",
        horario = "10:00 a. m. – 4:00 a. m.",
        distanciaKm = 2.4,
        calificacion = 4.5,
        numResenas = 142,
        amenidades = listOf(Amenidad.WIFI, Amenidad.MINIBAR, Amenidad.SMART_TV),
        habitaciones = listOf(
            Habitacion("nido-std", "Habitación Urbana", "Cama queen y ducha tipo lluvia.", 2, precios(55000, 80000, 110000, 125000)),
            Habitacion("nido-loft", "Loft", "Dos niveles, sala y Smart TV de 55\".", 2, precios(90000, 125000, 165000, 185000)),
        ),
        colores = listOf(Color(0xFF6B21A8), Color(0xFF2E0A4A)),
        icono = Icons.Filled.LocationCity,
    ),
    Motel(
        id = "terra",
        nombre = "Terra Motel & Spa",
        zona = "Kennedy",
        ciudad = "Bogotá",
        direccion = "Av. 1 de Mayo # 72-40",
        descripcion = "Amplias suites con jacuzzi y sauna a precio justo. Parqueadero " +
            "cubierto e ingreso discreto por vía lateral.",
        horario = "Abierto 24 horas",
        distanciaKm = 7.1,
        calificacion = 4.4,
        numResenas = 287,
        amenidades = listOf(Amenidad.JACUZZI, Amenidad.SAUNA, Amenidad.GARAJE, Amenidad.ROOM_SERVICE),
        habitaciones = listOf(
            Habitacion("terra-std", "Suite Terra", "Cama king y jacuzzi.", 2, precios(70000, 100000, 135000, 150000)),
            Habitacion("terra-spa", "Suite Spa", "Jacuzzi, sauna y zona de masajes.", 2, precios(115000, 155000, 205000, 235000)),
        ),
        colores = listOf(Color(0xFF9A3412), Color(0xFF431407)),
        icono = Icons.Filled.HotTub,
    ),
)

fun motelPorId(id: String): Motel? = moteles.firstOrNull { it.id == id }

/** Minúsculas y sin tildes, para que "usaquen" encuentre "Usaquén". */
private fun normalizar(texto: String): String =
    Normalizer.normalize(texto, Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .lowercase()
        .trim()

/** Filtra por texto (nombre, zona o ciudad) y por servicios requeridos. */
fun buscarMoteles(texto: String, filtros: Set<Amenidad>): List<Motel> {
    val q = normalizar(texto)
    return moteles.filter { m ->
        val coincideTexto = q.isEmpty() ||
            normalizar(m.nombre).contains(q) ||
            normalizar(m.zona).contains(q) ||
            normalizar(m.ciudad).contains(q)
        coincideTexto && m.amenidades.containsAll(filtros)
    }
}
