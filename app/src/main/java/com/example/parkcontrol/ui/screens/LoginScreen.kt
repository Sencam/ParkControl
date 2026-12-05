package com.example.parkcontrol.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.parkcontrol.ui.components.AppFooter
import com.example.parkcontrol.ui.components.AppHeader
import com.example.parkcontrol.ui.components.CustomTextField
import com.example.parkcontrol.ui.components.PrimaryButton
import com.example.parkcontrol.ui.theme.ParkControlTheme
import com.example.parkcontrol.viewmodel.AuthState
import com.example.parkcontrol.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onNavigateToRegister: () -> Unit,
    onFooterClick: () -> Unit = {},
    isDarkTheme: Boolean = false,
    onToggleDarkTheme: (() -> Unit)? = null
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val authState by authViewModel.authState.collectAsState()
    val errorMessage = (authState as? AuthState.Error)?.message
    val isLoading = authState is AuthState.Loading

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ParkControlTheme.colors.screenBackground)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            AppHeader(
                onLogoutClick = null,
                isDarkTheme = isDarkTheme,
                onToggleDarkTheme = onToggleDarkTheme
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
            ) {
                // Gran espacio vacio entre cabecera y titulo (~56dp)
                Spacer(modifier = Modifier.height(56.dp))

                // Titulo y Subtitulo
                Text(
                    text = "Inicia sesión",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ParkControlTheme.colors.textPrimary
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Ingresa para controlar tu estacionamiento.",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    color = ParkControlTheme.colors.textSecondary
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Campo Correo electronico
                CustomTextField(
                    label = "Correo electrónico",
                    value = email,
                    onValueChange = {
                        email = it
                        authViewModel.clearError()
                    },
                    placeholder = "tu@correo.com"
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Campo Contrasena
                CustomTextField(
                    label = "Contraseña",
                    value = password,
                    onValueChange = {
                        password = it
                        authViewModel.clearError()
                    },
                    placeholder = "••••••••",
                    isPassword = true,
                    errorText = errorMessage
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Boton Iniciar sesion
                PrimaryButton(
                    text = if (isLoading) "Iniciando sesión..." else "Iniciar sesión",
                    onClick = {
                        authViewModel.login(email, password)
                    },
                    enabled = !isLoading
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Enlaces centrados al pie
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "¿Aún no tienes cuenta?",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = ParkControlTheme.colors.textSecondary
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Crear una cuenta",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = ParkControlTheme.colors.primaryGreen,
                        modifier = Modifier.clickable { onNavigateToRegister() }
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
            }

            AppFooter(onFooterClick = onFooterClick)
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
fun LoginScreenPreview() {
    ParkControlTheme(darkTheme = false) {
        LoginScreen(
            authViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
            onNavigateToRegister = {}
        )
    }
}

