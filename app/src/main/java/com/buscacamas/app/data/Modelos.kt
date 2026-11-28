package com.buscacamas.app.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.HotTub
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.RoomService
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import java.time.LocalDate
import java.time.LocalDateTime

/** Bloques de tiempo en los que se alquila una habitación. */
enum class Duracion(val corto: String, val largo: String, val horas: Long) {
    TRES_HORAS("3 h", "3 horas", 3),
    SEIS_HORAS("6 h", "6 horas", 6),
    DOCE_HORAS("12 h", "12 horas", 12),
    NOCHE("Noche", "Amanecida", 14),
}

/** Servicios de un motel. Cada uno tiene ícono propio para reconocerlo sin leer. */
enum class Amenidad(val etiqueta: String, val icono: ImageVector) {
    JACUZZI("Jacuzzi", Icons.Filled.HotTub),
    GARAJE("Garaje privado", Icons.Filled.DirectionsCar),
    TEMATICA("Temática", Icons.Filled.AutoAwesome),
    SAUNA("Sauna / turco", Icons.Filled.Spa),
    MINIBAR("Minibar", Icons.Filled.LocalBar),
    ROOM_SERVICE("Room service", Icons.Filled.RoomService),
    WIFI("Wi-Fi", Icons.Filled.Wifi),
    SMART_TV("Smart TV", Icons.Filled.Tv),
}

enum class MetodoPago(val titulo: String, val descripcion: String, val icono: ImageVector) {
    EN_EL_LUGAR("Pagar al llegar", "Efectivo o datáfono en recepción", Icons.Filled.Payments),
    TARJETA("Tarjeta débito / crédito", "El cobro aparece como \"BC Servicios\"", Icons.Filled.CreditCard),
    BILLETERA("Nequi / Daviplata", "Paga desde tu billetera digital", Icons.Filled.AccountBalanceWallet),
}

enum class EstadoReserva(val etiqueta: String) {
    CONFIRMADA("Confirmada"),
    COMPLETADA("Completada"),
    CANCELADA("Cancelada"),
}

data class Habitacion(
    val id: String,
    val nombre: String,
    val descripcion: String,
    val capacidad: Int,
    val precios: Map<Duracion, Int>,
) {
    fun precioPara(d: Duracion): Int = precios[d] ?: precios.values.first()
}

data class Motel(
    val id: String,
    val nombre: String,
    val zona: String,
    val ciudad: String,
    val direccion: String,
    val descripcion: String,
    val horario: String,
    val distanciaKm: Double,
    val calificacion: Double,
    val numResenas: Int,
    val amenidades: List<Amenidad>,
    val habitaciones: List<Habitacion>,
    /** Colores del degradado que hace de "foto" mientras no hay imágenes reales. */
    val colores: List<Color>,
    val icono: ImageVector,
) {
    fun precioDesde(d: Duracion): Int = habitaciones.minOf { it.precioPara(d) }
    val abierto24h: Boolean get() = horario.contains("24")
}

data class Reserva(
    val codigo: String,
    val motel: Motel,
    val habitacion: Habitacion,
    val llegada: LocalDateTime,
    val duracion: Duracion,
    val nombre: String,
    val telefono: String,
    val metodoPago: MetodoPago,
    val subtotal: Int,
    val tarifaServicio: Int,
    val garajePrivado: Boolean = false,
    val notas: String = "",
    val estado: EstadoReserva = EstadoReserva.CONFIRMADA,
) {
    val total: Int get() = subtotal + tarifaServicio
    val salida: LocalDateTime get() = llegada.plusHours(duracion.horas)
    val esProxima: Boolean
        get() = estado == EstadoReserva.CONFIRMADA && salida.isAfter(LocalDateTime.now())
}

/** Criterio de orden en la pantalla de resultados. */
enum class Orden(val etiqueta: String) {
    RECOMENDADOS("Recomendados"),
    PRECIO("Menor precio"),
    CALIFICACION("Mejor calificados"),
    DISTANCIA("Más cercanos"),
}

fun hoy(): LocalDate = LocalDate.now()
