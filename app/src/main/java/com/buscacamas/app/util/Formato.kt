package com.buscacamas.app.util

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

private val dias = listOf("lun", "mar", "mié", "jue", "vie", "sáb", "dom")
private val diasLargos = listOf("lunes", "martes", "miércoles", "jueves", "viernes", "sábado", "domingo")
private val meses = listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic")

/** 85000 -> "$85.000" */
fun formatoCOP(valor: Int): String {
    val s = valor.toString()
    val sb = StringBuilder()
    for (i in s.indices) {
        val restantes = s.length - i
        sb.append(s[i])
        if (restantes > 1 && restantes % 3 == 1) sb.append('.')
    }
    return "\$" + sb.toString()
}

/** "Hoy", "Mañana" o "sáb 7 nov" */
fun formatoFecha(f: LocalDate): String {
    val hoy = LocalDate.now()
    return when (f) {
        hoy -> "Hoy"
        hoy.plusDays(1) -> "Mañana"
        else -> "${dias[f.dayOfWeek.value - 1]} ${f.dayOfMonth} ${meses[f.monthValue - 1]}"
    }
}

/** "sábado 7 de nov" */
fun formatoFechaLarga(f: LocalDate): String =
    "${diasLargos[f.dayOfWeek.value - 1]} ${f.dayOfMonth} de ${meses[f.monthValue - 1]}"

/** "8:30 p. m." */
fun formatoHora(t: LocalTime): String {
    val h12 = if (t.hour % 12 == 0) 12 else t.hour % 12
    val mm = t.minute.toString().padStart(2, '0')
    val sufijo = if (t.hour < 12) "a. m." else "p. m."
    return "$h12:$mm $sufijo"
}

fun formatoHora(f: LocalDateTime): String = formatoHora(f.toLocalTime())

fun formatoDistancia(km: Double): String =
    if (km < 1) "${(km * 1000).toInt()} m" else String.format("%.1f km", km).replace('.', ',')

fun formatoCalificacion(valor: Double): String = String.format("%.1f", valor).replace('.', ',')

/** Abre el calendario nativo de Android (respeta el idioma del teléfono). */
fun mostrarCalendario(context: Context, inicial: LocalDate, onElegir: (LocalDate) -> Unit) {
    val dialogo = DatePickerDialog(
        context,
        { _, anio, mes, dia -> onElegir(LocalDate.of(anio, mes + 1, dia)) },
        inicial.year,
        inicial.monthValue - 1,
        inicial.dayOfMonth,
    )
    val inicioHoy = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    dialogo.datePicker.minDate = inicioHoy
    dialogo.datePicker.maxDate = inicioHoy + 60L * 24 * 60 * 60 * 1000
    dialogo.show()
}

/** Abre el selector de hora nativo de Android. */
fun mostrarReloj(context: Context, inicial: LocalTime, onElegir: (LocalTime) -> Unit) {
    TimePickerDialog(
        context,
        { _, hora, minuto -> onElegir(LocalTime.of(hora, minuto)) },
        inicial.hour,
        inicial.minute,
        false,
    ).show()
}
