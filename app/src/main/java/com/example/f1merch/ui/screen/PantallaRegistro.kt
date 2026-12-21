package com.example.f1merch.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.f1merch.ui.viewmodel.UsuarioViewModel
import kotlinx.coroutines.launch
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import com.example.f1merch.R
import com.example.f1merch.ui.theme.F1Rojo

@Composable
fun PantallaRegistro(
    viewModel: UsuarioViewModel = hiltViewModel(),
    navegarALogin: () -> Unit
){
    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMensaje by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ){  innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ){
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ){
                Image(
                    painter = painterResource(id = R.drawable.logof1merch),
                    contentDescription = "Logo de F1Merch",
                    modifier = Modifier
                        .size(150.dp)
                        .padding(bottom = 16.dp)
                )
                Text(
                    text = "Crear cuenta",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.headlineMedium
                )

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre completo") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                        focusedLabelColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        focusedBorderColor = F1Rojo,
                        unfocusedBorderColor = Color.Gray
                    ),
                    modifier = Modifier.fillMaxWidth()
                )


                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Correo Electrónico") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onBackground,        // Texto al escribir (enfocado)
                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground,      // Texto al escribir
                        focusedLabelColor = MaterialTheme.colorScheme.onBackground,       // Etiqueta arriba
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant, // Etiqueta reposo
                        focusedBorderColor = F1Rojo,           // Borde rojo al seleccionar
                        unfocusedBorderColor = Color.Gray      // Borde gris en reposo
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Contraseña") },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onBackground,        // Texto al escribir (enfocado)
                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground,      // Texto al escribir
                        focusedLabelColor = MaterialTheme.colorScheme.onBackground,       // Etiqueta arriba
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant, // Etiqueta reposo
                        focusedBorderColor = F1Rojo,           // Borde rojo al seleccionar
                        unfocusedBorderColor = Color.Gray      // Borde gris en reposo
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Confirmar contraseña") },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onBackground,        // Texto al escribir (enfocado)
                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground,      // Texto al escribir
                        focusedLabelColor = MaterialTheme.colorScheme.onBackground,       // Etiqueta arriba
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant, // Etiqueta reposo
                        focusedBorderColor = F1Rojo,           // Borde rojo al seleccionar
                        unfocusedBorderColor = Color.Gray      // Borde gris en reposo
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                errorMensaje?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error)
                }
                Button(
                    onClick = {
                        if (password != confirmPassword) {
                            errorMensaje = "Las contraseñas no coinciden"
                        } else {
                            errorMensaje = null
                            viewModel.registrarUsuario(nombre, email, password) { exito, mensaje ->
                                scope.launch { snackbarHostState.showSnackbar(mensaje) }
                                if (exito) navegarALogin()
                            }
                        }
                    },
                    enabled = nombre.isNotBlank() && email.isNotBlank() && password.isNotBlank() && confirmPassword.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Registrarse")
                }
                TextButton(onClick = navegarALogin) {
                    Text(
                        text = "¿Ya tienes cuenta? Inicia sesión",
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}