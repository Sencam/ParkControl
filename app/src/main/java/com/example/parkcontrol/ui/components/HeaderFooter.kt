package com.example.parkcontrol.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.parkcontrol.ui.theme.ParkControlTheme

@Composable
fun AppHeader(
    onLogoutClick: (() -> Unit)? = null,
    isDarkTheme: Boolean = false,
    onToggleDarkTheme: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ParkControlTheme.colors.screenBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "ParkControl",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = ParkControlTheme.colors.primaryGreen
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onToggleDarkTheme != null) {
                    Text(
                        text = if (isDarkTheme) "☀️" else "🌙",
                        fontSize = 14.sp,
                        modifier = Modifier
                            .clickable { onToggleDarkTheme() }
                            .padding(end = 12.dp)
                    )
                }

                if (onLogoutClick != null) {
                    Text(
                        text = "Cerrar sesión",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = ParkControlTheme.colors.textSecondary,
                        modifier = Modifier.clickable { onLogoutClick() }
                    )
                }
            }
        }
        HorizontalDivider(
            thickness = 1.dp,
            color = ParkControlTheme.colors.divider
        )
    }
}

@Composable
fun AppFooter(
    onFooterClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Control de estacionamiento",
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
            color = ParkControlTheme.colors.textSecondary,
            modifier = Modifier.clickable { onFooterClick() }
        )
    }
}
