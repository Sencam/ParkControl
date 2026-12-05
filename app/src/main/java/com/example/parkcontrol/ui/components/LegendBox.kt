package com.example.parkcontrol.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.parkcontrol.ui.theme.ParkControlTheme

@Composable
fun LegendBox(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(ParkControlTheme.colors.fieldBackground)
            .border(
                width = 1.dp,
                color = ParkControlTheme.colors.fieldBorder,
                shape = RoundedCornerShape(10.dp)
            )
            .padding(vertical = 12.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Dot verde + "Libre"
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(ParkControlTheme.colors.primaryGreen)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Libre",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = ParkControlTheme.colors.primaryGreen
            )
        }

        // Dot rojo + "Ocupado"
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(ParkControlTheme.colors.redLegend)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Ocupado",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = ParkControlTheme.colors.redLegend
            )
        }
    }
}
