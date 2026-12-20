package com.example.f1merch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.f1merch.ui.screen.PantallaLogin
import com.example.f1merch.ui.screen.PantallaRegistro
import com.example.f1merch.ui.screen.PantallaInicio
import com.example.f1merch.ui.screen.PantallaBusqueda
import com.example.f1merch.ui.screen.PantallaDetalle
import com.example.f1merch.ui.screen.PantallaAdmin
import com.example.f1merch.ui.screen.accionAgregar
import com.example.f1merch.ui.screen.compras
import com.example.f1merch.ui.theme.F1MerchTheme
import com.example.f1merch.ui.viewmodel.UsuarioViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            F1MerchTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    var emailActivo by rememberSaveable { mutableStateOf("") }
    val usuarioViewModel: UsuarioViewModel = hiltViewModel()
    val usuarios by usuarioViewModel.usuarios.collectAsState()
    val esAdmin = usuarios.any { it.email == emailActivo && it.esAdmin }

    val usuarioId by rememberUpdatedState(usuarios.firstOrNull { it.email == emailActivo }?.id)
    fun abrirCarrito() = navController.navigate("carrito") { launchSingleTop = true }

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            PantallaLogin(
                navegarARegistro = { navController.navigate("registro") },
                loginExitoso = { email ->
                    emailActivo = email
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable("registro") {
            PantallaRegistro(navegarALogin = { navController.popBackStack() })
        }
        composable("home") {
            PantallaInicio(
                navegarADetalle = { navController.navigate("detalle/$it") },
                navegarABusqueda = { navController.navigate("busqueda") },
                navegarAAdmin = { navController.navigate("admin") },
                navegarACarrito = ::abrirCarrito,
                esAdmin = esAdmin
            )
        }
        composable("busqueda") {
            PantallaBusqueda(
                volver = { navController.popBackStack() },
                navegarADetalle = { navController.navigate("detalle/$it") }
            )
        }
        composable(
            route = "detalle/{productoId}",
            arguments = listOf(navArgument("productoId") { type = NavType.IntType })
        ) { entrada ->
            val productoId = entrada.arguments?.getInt("productoId") ?: 0
            PantallaDetalle(
                productoId = productoId,
                agregarAlCarrito = accionAgregar(usuarioId, ::abrirCarrito),
                volver = { navController.popBackStack() }
            )
        }
        compras(navController) { usuarioId }
        composable("admin") {
            if (esAdmin) {
                PantallaAdmin(volver = { navController.popBackStack() })
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().safeDrawingPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("No tienes permisos de administrador")
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { navController.popBackStack() }) { Text("Volver") }
                }
            }
        }
    }
}
