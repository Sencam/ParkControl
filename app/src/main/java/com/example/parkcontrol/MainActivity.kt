package com.example.parkcontrol

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.parkcontrol.data.ParkingMode
import com.example.parkcontrol.ui.components.EditIpDialog
import com.example.parkcontrol.ui.screens.LoginScreen
import com.example.parkcontrol.ui.screens.ParkingAutoScreen
import com.example.parkcontrol.ui.screens.ParkingManualScreen
import com.example.parkcontrol.ui.screens.RegisterScreen
import com.example.parkcontrol.ui.theme.ParkControlTheme
import com.example.parkcontrol.viewmodel.AuthState
import com.example.parkcontrol.viewmodel.AuthViewModel
import com.example.parkcontrol.viewmodel.ParkingViewModel

enum class ScreenRoute {
    LOGIN,
    REGISTER,
    MAIN_PARKING
}

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()
    private val parkingViewModel: ParkingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val systemDark = isSystemInDarkTheme()
            val manualDark by parkingViewModel.isDarkThemeManual.collectAsState()
            val effectiveDark = manualDark ?: systemDark

            ParkControlTheme(darkTheme = effectiveDark) {
                ParkControlApp(
                    authViewModel = authViewModel,
                    parkingViewModel = parkingViewModel,
                    isDarkTheme = effectiveDark,
                    onToggleDarkTheme = { parkingViewModel.toggleDarkTheme(effectiveDark) }
                )
            }
        }
    }
}

@Composable
fun ParkControlApp(
    authViewModel: AuthViewModel,
    parkingViewModel: ParkingViewModel,
    isDarkTheme: Boolean,
    onToggleDarkTheme: () -> Unit
) {
    val authState by authViewModel.authState.collectAsState()
    val parkingState by parkingViewModel.parkingState.collectAsState()
    val showIpDialog by parkingViewModel.showIpDialog.collectAsState()
    val currentArduinoIp by parkingViewModel.currentArduinoIp.collectAsState()

    var currentRoute by remember { mutableStateOf(ScreenRoute.LOGIN) }

    // Lifecycle observer para polling automatico en ON_RESUME y detener en ON_STOP
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, authState) {
        val observer = LifecycleEventObserver { _, event ->
            if (authState is AuthState.Authenticated) {
                when (event) {
                    Lifecycle.Event.ON_RESUME -> parkingViewModel.startPolling()
                    Lifecycle.Event.ON_STOP -> parkingViewModel.stopPolling()
                    else -> {}
                }
            } else {
                parkingViewModel.stopPolling()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            parkingViewModel.stopPolling()
        }
    }

    // Gestion de sesion y navegacion
    val authenticatedState = authState as? AuthState.Authenticated
    if (authenticatedState != null) {
        parkingViewModel.setUserEmail(authenticatedState.email)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            authenticatedState != null -> {
                // Si el usuario esta autenticado, mostrar pantalla segun el modo activo (Auto u 03 vs Manual u 04)
                if (parkingState.mode == ParkingMode.AUTOMATICO) {
                    ParkingAutoScreen(
                        parkingState = parkingState,
                        onActivateManual = { parkingViewModel.activateManualMode() },
                        onModeSelected = { mode -> parkingViewModel.selectMode(mode) },
                        onLogoutClick = { authViewModel.logout() },
                        onFooterClick = { parkingViewModel.openIpDialog() },
                        isDarkTheme = isDarkTheme,
                        onToggleDarkTheme = onToggleDarkTheme
                    )
                } else {
                    ParkingManualScreen(
                        parkingState = parkingState,
                        onDeactivateManual = { parkingViewModel.activateAutoMode() },
                        onModeSelected = { mode -> parkingViewModel.selectMode(mode) },
                        onLogoutClick = { authViewModel.logout() },
                        onFooterClick = { parkingViewModel.openIpDialog() },
                        isDarkTheme = isDarkTheme,
                        onToggleDarkTheme = onToggleDarkTheme
                    )
                }
            }
            currentRoute == ScreenRoute.REGISTER -> {
                RegisterScreen(
                    authViewModel = authViewModel,
                    onNavigateToLogin = { currentRoute = ScreenRoute.LOGIN },
                    onFooterClick = { parkingViewModel.openIpDialog() },
                    isDarkTheme = isDarkTheme,
                    onToggleDarkTheme = onToggleDarkTheme
                )
            }
            else -> {
                LoginScreen(
                    authViewModel = authViewModel,
                    onNavigateToRegister = { currentRoute = ScreenRoute.REGISTER },
                    onFooterClick = { parkingViewModel.openIpDialog() },
                    isDarkTheme = isDarkTheme,
                    onToggleDarkTheme = onToggleDarkTheme
                )
            }
        }

        // Dialogo para configuracion IP de Arduino
        if (showIpDialog) {
            EditIpDialog(
                currentIp = currentArduinoIp,
                onDismiss = { parkingViewModel.closeIpDialog() },
                onConfirm = { newIp -> parkingViewModel.updateArduinoIp(newIp) }
            )
        }
    }
}
