package com.example.parkcontrol.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.parkcontrol.data.ParkingMode
import com.example.parkcontrol.data.ParkingState
import com.example.parkcontrol.ui.components.AppFooter
import com.example.parkcontrol.ui.components.AppHeader
import com.example.parkcontrol.ui.components.SecondaryButton
import com.example.parkcontrol.ui.components.SegmentedControl
import com.example.parkcontrol.ui.components.StatusCard
import com.example.parkcontrol.ui.components.WarningBox
import com.example.parkcontrol.ui.theme.ParkControlTheme

@Composable
fun ParkingManualScreen(
    parkingState: ParkingState,
    onDeactivateManual: () -> Unit,
    onModeSelected: (ParkingMode) -> Unit,
    onLogoutClick: () -> Unit,
    onFooterClick: () -> Unit = {},
    isDarkTheme: Boolean = false,
    onToggleDarkTheme: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ParkControlTheme.colors.screenBackground)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            AppHeader(
                onLogoutClick = onLogoutClick,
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
                Spacer(modifier = Modifier.height(28.dp))

                // Titulo y Subtitulo
                Text(
                    text = "Mi estacionamiento",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ParkControlTheme.colors.textPrimary
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Un lugar. Todo bajo control.",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    color = ParkControlTheme.colors.textSecondary
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Tarjeta de estado (Ocupado - Rosa / Borde amarillo)
                StatusCard(
                    mode = ParkingMode.MANUAL,
                    sensorDetectsVehicle = parkingState.sensorDetectsVehicle,
                    distanceCm = parkingState.distanceCm
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Subtitulo de seccion "Modo de control"
                Text(
                    text = "Modo de control",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ParkControlTheme.colors.textPrimary
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Control segmentado ("Manual" seleccionado)
                SegmentedControl(
                    selectedMode = ParkingMode.MANUAL,
                    onModeSelected = onModeSelected
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Texto descriptivo modo manual
                Text(
                    text = "El estado se fuerza a ocupado, sin importar si el sensor detecta un vehículo.",
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = ParkControlTheme.colors.textSecondary
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Caja de aviso amarilla
                WarningBox()

                Spacer(modifier = Modifier.height(20.dp))

                // Boton secundario "Finalizar"
                SecondaryButton(
                    text = "Finalizar",
                    onClick = onDeactivateManual
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Texto auxiliar debajo del boton
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Al finalizar, vuelve al modo automático.",
                        fontSize = 11.sp,
                        color = ParkControlTheme.colors.textSecondary
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))
            }

            AppFooter(onFooterClick = onFooterClick)
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
fun ParkingManualScreenPreview() {
    ParkControlTheme(darkTheme = false) {
        ParkingManualScreen(
            parkingState = ParkingState(
                mode = ParkingMode.MANUAL,
                sensorDetectsVehicle = true,
                distanceCm = 15.2
            ),
            onDeactivateManual = {},
            onModeSelected = {},
            onLogoutClick = {}
        )
    }
}

