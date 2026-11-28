package com.buscacamas.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.buscacamas.app.AppViewModel
import com.buscacamas.app.auth.AuthViewModel
import com.buscacamas.app.ui.screens.BienvenidaScreen
import com.buscacamas.app.ui.screens.ConfirmacionScreen
import com.buscacamas.app.ui.screens.DetalleScreen
import com.buscacamas.app.ui.screens.ExplorarScreen
import com.buscacamas.app.ui.screens.FavoritosScreen
import com.buscacamas.app.ui.screens.LoginScreen
import com.buscacamas.app.ui.screens.MisReservasScreen
import com.buscacamas.app.ui.screens.PerfilScreen
import com.buscacamas.app.ui.screens.PublicarScreen
import com.buscacamas.app.ui.screens.RegistroScreen
import com.buscacamas.app.ui.screens.ReservaScreen
import com.buscacamas.app.ui.screens.ResultadosScreen

/**
 * Todas las rutas de la app en un solo lugar.
 * Coinciden 1 a 1 con el diagrama de navegación del documento.
 */
object Rutas {
    const val BIENVENIDA = "bienvenida"

    // Autenticación (Firebase)
    const val LOGIN = "login"
    const val REGISTRO = "registro"

    // Pestañas del menú inferior
    const val EXPLORAR = "explorar"
    const val RESERVAS = "reservas"
    const val FAVORITOS = "favoritos"
    const val PERFIL = "perfil"

    // Flujo de búsqueda y reserva
    const val RESULTADOS = "resultados"
    const val DETALLE = "detalle/{motelId}"
    const val RESERVA = "reserva/{motelId}/{habitacionId}"
    const val CONFIRMACION = "confirmacion/{codigo}/{nueva}"

    // Para dueños de moteles
    const val PUBLICAR = "publicar"

    fun detalle(motelId: String) = "detalle/$motelId"
    fun reserva(motelId: String, habitacionId: String) = "reserva/$motelId/$habitacionId"
    fun confirmacion(codigo: String, nueva: Boolean) = "confirmacion/$codigo/$nueva"
}

/** Entra a la app y borra de la pila todo lo anterior (bienvenida, login, registro). */
fun NavController.entrarALaApp() {
    navigate(Rutas.EXPLORAR) {
        popUpTo(graph.id) { inclusive = true }
    }
}

/** Cambia de pestaña sin apilar pantallas repetidas. */
fun NavController.irATab(ruta: String) {
    navigate(ruta) {
        popUpTo(Rutas.EXPLORAR)
        launchSingleTop = true
    }
}

@Composable
fun BuscaCamasNavHost(vm: AppViewModel, authVm: AuthViewModel) {
    val nav = rememberNavController()
    // Si ya hay sesión guardada (Firebase la recuerda), se entra directo a Explorar.
    // Se calcula una sola vez: el destino inicial no debe cambiar después.
    val inicio = remember { if (authVm.sesionIniciada) Rutas.EXPLORAR else Rutas.BIENVENIDA }

    NavHost(navController = nav, startDestination = inicio) {

        composable(Rutas.BIENVENIDA) {
            BienvenidaScreen(
                onComenzar = {
                    if (authVm.sesionIniciada) nav.entrarALaApp() else nav.navigate(Rutas.LOGIN)
                },
                onPublicar = { nav.navigate(Rutas.PUBLICAR) },
            )
        }

        composable(Rutas.LOGIN) {
            LoginScreen(
                authVm = authVm,
                onEntrar = { nav.entrarALaApp() },
                onCrearCuenta = { nav.navigate(Rutas.REGISTRO) },
            )
        }

        composable(Rutas.REGISTRO) {
            RegistroScreen(
                authVm = authVm,
                onRegistrado = { nav.entrarALaApp() },
                onVolver = { nav.popBackStack() },
            )
        }

        composable(Rutas.EXPLORAR) { ExplorarScreen(vm, nav) }
        composable(Rutas.RESERVAS) { MisReservasScreen(vm, nav) }
        composable(Rutas.FAVORITOS) { FavoritosScreen(vm, nav) }
        composable(Rutas.PERFIL) {
            PerfilScreen(
                vm = vm,
                nav = nav,
                nombre = authVm.nombre,
                correo = authVm.correo,
                onCerrarSesion = {
                    authVm.cerrarSesion()
                    vm.reiniciar() // el siguiente usuario no ve las reservas del anterior
                    nav.navigate(Rutas.LOGIN) {
                        popUpTo(nav.graph.id) { inclusive = true }
                    }
                },
            )
        }

        composable(Rutas.RESULTADOS) { ResultadosScreen(vm, nav) }

        composable(
            Rutas.DETALLE,
            arguments = listOf(navArgument("motelId") { type = NavType.StringType }),
        ) { entrada ->
            DetalleScreen(vm, nav, entrada.arguments?.getString("motelId").orEmpty())
        }

        composable(
            Rutas.RESERVA,
            arguments = listOf(
                navArgument("motelId") { type = NavType.StringType },
                navArgument("habitacionId") { type = NavType.StringType },
            ),
        ) { entrada ->
            ReservaScreen(
                vm = vm,
                nav = nav,
                motelId = entrada.arguments?.getString("motelId").orEmpty(),
                habitacionId = entrada.arguments?.getString("habitacionId").orEmpty(),
                nombreInicial = authVm.nombre,
            )
        }

        composable(
            Rutas.CONFIRMACION,
            arguments = listOf(
                navArgument("codigo") { type = NavType.StringType },
                navArgument("nueva") { type = NavType.BoolType },
            ),
        ) { entrada ->
            ConfirmacionScreen(
                vm = vm,
                nav = nav,
                codigo = entrada.arguments?.getString("codigo").orEmpty(),
                esNueva = entrada.arguments?.getBoolean("nueva") ?: false,
            )
        }

        composable(Rutas.PUBLICAR) { PublicarScreen(nav) }
    }
}
