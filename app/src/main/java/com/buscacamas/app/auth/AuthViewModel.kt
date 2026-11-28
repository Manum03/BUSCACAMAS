package com.buscacamas.app.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Autenticación básica con Firebase (correo y contraseña).
 *
 * Expone el usuario actual como estado de Compose para que las pantallas se
 * redibujen solas al iniciar o cerrar sesión, y traduce los errores de
 * Firebase a mensajes en español.
 */
class AuthViewModel : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    /** Usuario con sesión iniciada, o null si no hay sesión. */
    var usuario by mutableStateOf<FirebaseUser?>(auth.currentUser)
        private set

    /** Nombre visible. Se guarda aparte porque cambiar el perfil no notifica a Compose. */
    var nombre by mutableStateOf(auth.currentUser?.displayName.orEmpty())
        private set

    /** true mientras hay una llamada a Firebase en curso (para mostrar el indicador de carga). */
    var cargando by mutableStateOf(false)
        private set

    /** Último error en español, listo para mostrar. */
    var error by mutableStateOf<String?>(null)
        private set

    /** Mensaje informativo (por ejemplo, "te enviamos un correo"). */
    var mensaje by mutableStateOf<String?>(null)
        private set

    val sesionIniciada: Boolean get() = usuario != null
    val correo: String get() = usuario?.email.orEmpty()

    fun iniciarSesion(correo: String, clave: String, onExito: () -> Unit) = ejecutar {
        auth.signInWithEmailAndPassword(correo.trim(), clave).esperar()
        refrescar()
        onExito()
    }

    fun registrar(nombre: String, correo: String, clave: String, onExito: () -> Unit) = ejecutar {
        val resultado = auth.createUserWithEmailAndPassword(correo.trim(), clave).esperar()
        val cambios = UserProfileChangeRequest.Builder()
            .setDisplayName(nombre.trim())
            .build()
        resultado.user?.updateProfile(cambios)?.esperar()
        refrescar(nombreNuevo = nombre.trim())
        onExito()
    }

    fun recuperarClave(correo: String) = ejecutar {
        auth.sendPasswordResetEmail(correo.trim()).esperar()
        mensaje = "Te enviamos un correo a ${correo.trim()} para restablecer tu contraseña."
    }

    fun cerrarSesion() {
        auth.signOut()
        usuario = null
        nombre = ""
        limpiarMensajes()
    }

    fun limpiarMensajes() {
        error = null
        mensaje = null
    }

    private fun refrescar(nombreNuevo: String? = null) {
        usuario = auth.currentUser
        nombre = nombreNuevo ?: auth.currentUser?.displayName.orEmpty()
    }

    /** Ejecuta una operación de Firebase manejando el estado de carga y los errores. */
    private fun ejecutar(bloque: suspend () -> Unit) {
        if (cargando) return
        cargando = true
        limpiarMensajes()
        viewModelScope.launch {
            try {
                bloque()
            } catch (e: Exception) {
                error = traducirError(e)
            } finally {
                cargando = false
            }
        }
    }

    private fun traducirError(e: Exception): String = when (e) {
        // WeakPassword hereda de InvalidCredentials, por eso va primero.
        is FirebaseAuthWeakPasswordException -> "La contraseña es muy débil: usa al menos 6 caracteres."
        is FirebaseAuthUserCollisionException -> "Ya existe una cuenta con ese correo."
        is FirebaseAuthInvalidUserException -> "No encontramos una cuenta activa con ese correo."
        is FirebaseAuthInvalidCredentialsException -> "Correo o contraseña incorrectos."
        is FirebaseNetworkException -> "Sin conexión. Revisa tu internet e intenta de nuevo."
        is FirebaseTooManyRequestsException -> "Demasiados intentos. Espera unos minutos e intenta de nuevo."
        is FirebaseAuthException ->
            if (e.errorCode == "ERROR_OPERATION_NOT_ALLOWED") {
                "El inicio de sesión con correo no está activado en la consola de Firebase."
            } else {
                "No se pudo completar la operación (${e.errorCode})."
            }
        else -> "Ocurrió un error inesperado. Intenta de nuevo."
    }
}

/** Convierte una Task de Firebase en una función suspendida (sin dependencias extra). */
private suspend fun <T> Task<T>.esperar(): T = suspendCancellableCoroutine { continuacion ->
    addOnCompleteListener { tarea ->
        val excepcion = tarea.exception
        when {
            excepcion != null -> continuacion.resumeWithException(excepcion)
            tarea.isCanceled -> continuacion.cancel()
            else -> continuacion.resume(tarea.result)
        }
    }
}
