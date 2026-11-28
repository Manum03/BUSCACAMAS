package com.buscacamas.app

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.buscacamas.app.data.Amenidad
import com.buscacamas.app.data.Duracion
import com.buscacamas.app.data.EstadoReserva
import com.buscacamas.app.data.Habitacion
import com.buscacamas.app.data.MetodoPago
import com.buscacamas.app.data.Motel
import com.buscacamas.app.data.Reserva
import com.buscacamas.app.data.moteles
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.random.Random

/**
 * Estado compartido por todas las pantallas.
 *
 * En esta primera entrega no hay backend: todo vive en memoria dentro de un
 * ViewModel, que sobrevive a la rotación de pantalla. Las pantallas lo leen y
 * Compose las redibuja cuando algún valor cambia.
 */
class AppViewModel : ViewModel() {

    // ---- Búsqueda (pantalla Explorar -> Resultados) ----
    var texto by mutableStateOf("")
    var fecha by mutableStateOf(LocalDate.now())
    var duracion by mutableStateOf(Duracion.TRES_HORAS)
    var filtros by mutableStateOf(setOf<Amenidad>())

    fun alternarFiltro(a: Amenidad) {
        filtros = if (a in filtros) filtros - a else filtros + a
    }

    // ---- Preferencias (pantalla Perfil) ----
    var modoDiscreto by mutableStateOf(false)
    var recordatorios by mutableStateOf(true)

    // ---- Favoritos ----
    var favoritos by mutableStateOf(setOf("aurora", "oasis"))
        private set

    fun esFavorito(m: Motel): Boolean = m.id in favoritos

    fun alternarFavorito(m: Motel) {
        favoritos = if (m.id in favoritos) favoritos - m.id else favoritos + m.id
    }

    val listaFavoritos: List<Motel> get() = moteles.filter { it.id in favoritos }

    // ---- Reservas ----
    val reservas = mutableStateListOf<Reserva>()

    val proximas: List<Reserva> get() = reservas.filter { it.esProxima }.sortedBy { it.llegada }
    val historial: List<Reserva> get() = reservas.filterNot { it.esProxima }.sortedByDescending { it.llegada }

    fun buscarReserva(codigo: String): Reserva? = reservas.firstOrNull { it.codigo == codigo }

    fun crearReserva(
        motel: Motel,
        habitacion: Habitacion,
        llegada: LocalDateTime,
        duracion: Duracion,
        nombre: String,
        telefono: String,
        metodoPago: MetodoPago,
        subtotal: Int,
        tarifaServicio: Int,
        garajePrivado: Boolean,
        notas: String,
    ): Reserva {
        var codigo: String
        do {
            codigo = "BC-" + Random.nextInt(1000, 10000)
        } while (buscarReserva(codigo) != null) // el código debe ser único

        val reserva = Reserva(
            codigo = codigo,
            motel = motel,
            habitacion = habitacion,
            llegada = llegada,
            duracion = duracion,
            nombre = nombre.trim(),
            telefono = telefono,
            metodoPago = metodoPago,
            subtotal = subtotal,
            tarifaServicio = tarifaServicio,
            garajePrivado = garajePrivado,
            notas = notas.trim(),
        )
        reservas.add(reserva)
        return reserva
    }

    fun cancelar(codigo: String) {
        val i = reservas.indexOfFirst { it.codigo == codigo }
        if (i >= 0) reservas[i] = reservas[i].copy(estado = EstadoReserva.CANCELADA)
    }

    init {
        sembrarDemo()
    }

    /**
     * Borra los datos de la sesión (reservas, favoritos, búsqueda y preferencias).
     * Se llama al cerrar sesión para que el siguiente usuario no vea lo del anterior.
     */
    fun reiniciar() {
        texto = ""
        fecha = LocalDate.now()
        duracion = Duracion.TRES_HORAS
        filtros = emptySet()
        modoDiscreto = false
        recordatorios = true
        favoritos = setOf("aurora", "oasis")
        reservas.clear()
        sembrarDemo()
    }

    /** Una reserva pasada para que el historial no aparezca vacío en la demo. */
    private fun sembrarDemo() {
        val motel = moteles[3]
        val habitacion = motel.habitaciones.first()
        val hace10Dias = LocalDate.now().minusDays(10)
        reservas.add(
            Reserva(
                codigo = "BC-2718",
                motel = motel,
                habitacion = habitacion,
                llegada = hace10Dias.atTime(21, 0),
                duracion = Duracion.SEIS_HORAS,
                nombre = "Invitado",
                telefono = "3000000000",
                metodoPago = MetodoPago.BILLETERA,
                subtotal = habitacion.precioPara(Duracion.SEIS_HORAS),
                tarifaServicio = 7500,
                estado = EstadoReserva.COMPLETADA,
            )
        )
    }
}
