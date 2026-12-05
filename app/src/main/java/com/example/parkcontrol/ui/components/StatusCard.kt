package com.example.parkcontrol.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.parkcontrol.data.ParkingMode
import com.example.parkcontrol.ui.theme.ParkControlTheme

@Composable
fun StatusCard(
    mode: ParkingMode,
    sensorDetectsVehicle: Boolean,
    distanceCm: Double,
    modifier: Modifier = Modifier
) {
    val isOccupied = (mode == ParkingMode.MANUAL) || sensorDetectsVehicle

    val cardBg = if (isOccupied) ParkControlTheme.colors.cardOccupiedBackground else ParkControlTheme.colors.cardAvailableBackground
    val cardBorder = if (isOccupied) ParkControlTheme.colors.cardOccupiedBorder else ParkControlTheme.colors.cardAvailableBorder
    val dotColor = if (isOccupied) ParkControlTheme.colors.cardOccupiedDot else ParkControlTheme.colors.primaryGreen
    val statusText = if (isOccupied) "Ocupado" else "Disponible"
    val statusTextColor = if (isOccupied) ParkControlTheme.colors.cardOccupiedText else ParkControlTheme.colors.cardAvailableText
    val subText = if (isOccupied) "Led Rojo" else "Sin vehículo · LED verde"

    val sensorReadingText = if (sensorDetectsVehicle) {
        "$distanceCm cm · Vehículo detectado"
    } else {
        "$distanceCm cm · Sin vehículo"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(cardBg)
            .border(
                width = 1.dp,
                color = cardBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .padding(18.dp)
    ) {
        // Top Row: ESTACIONAMIENTO 01 & Dot
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ESTACIONAMIENTO 01",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = ParkControlTheme.colors.textSecondary
            )
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Big Status Title
        Text(
            text = statusText,
            fontSize = 28.sp,
            fontWeight = FontWeight.SemiBold,
            color = statusTextColor
        )

        Spacer(modifier = Modifier.height(2.dp))

        // Subtext
        Text(
            text = subText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            color = if (isOccupied) statusTextColor else ParkControlTheme.colors.textPrimary
        )

        Spacer(modifier = Modifier.height(16.dp))

        HorizontalDivider(
            thickness = 1.dp,
            color = if (isOccupied) cardBorder else ParkControlTheme.colors.divider
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Sensor Reading Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Lectura del sensor",
                fontSize = 12.sp,
                color = ParkControlTheme.colors.textSecondary
            )
            Text(
                text = sensorReadingText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = ParkControlTheme.colors.textPrimary
            )
        }
    }
}
