package com.buscacamas.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.buscacamas.app.auth.AuthViewModel
import com.buscacamas.app.navigation.BuscaCamasNavHost
import com.buscacamas.app.ui.theme.BuscaCamasTheme

class MainActivity : ComponentActivity() {

    private val vm: AppViewModel by viewModels()
    private val authVm: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // La app usa fondo claro, así que los íconos de la barra de estado van oscuros.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            BuscaCamasTheme {
                BuscaCamasNavHost(vm, authVm)
            }
        }
    }
}
