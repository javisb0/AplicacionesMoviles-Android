package com.example.f1merch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.f1merch.ui.screen.PantallaLogin
import com.example.f1merch.ui.screen.PantallaRegistro
import com.example.f1merch.ui.theme.F1MerchTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            F1MerchTheme {
                AppNavigation() //Navegar con NavHost
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ){
        //Login
        composable("login"){
            PantallaLogin(
                navegarARegistro = {
                    navController.navigate("registro")
                },
                loginExitoso = { email ->
                    // Navegar a la pantalla principal (Home) borrando el historial de login
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        //Registro
        composable("registro") {
            PantallaRegistro(
                navegarALogin = {
                    navController.popBackStack() // Regresa a la pantalla anterior
                }
            )
        }

        //Home
        composable("home"){

        }
        
    }
}