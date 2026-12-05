package com.example.parkcontrol.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.parkcontrol.data.ParkingMode
import com.example.parkcontrol.ui.theme.ParkControlTheme

@Composable
fun SegmentedControl(
    selectedMode: ParkingMode,
    onModeSelected: (ParkingMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(ParkControlTheme.colors.segmentedContainer)
            .border(
                width = 1.dp,
                color = ParkControlTheme.colors.fieldBorder,
                shape = RoundedCornerShape(10.dp)
            )
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Option 1: Automático
        val isAutoSelected = selectedMode == ParkingMode.AUTOMATICO
        SegmentedOption(
            text = "Automático",
            isSelected = isAutoSelected,
            onClick = { onModeSelected(ParkingMode.AUTOMATICO) },
            modifier = Modifier.weight(1f)
        )

        // Option 2: Manual
        val isManualSelected = selectedMode == ParkingMode.MANUAL
        SegmentedOption(
            text = "Manual",
            isSelected = isManualSelected,
            onClick = { onModeSelected(ParkingMode.MANUAL) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SegmentedOption(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pillBg by animateColorAsState(
        targetValue = if (isSelected) ParkControlTheme.colors.buttonSecondaryBackground else ParkControlTheme.colors.segmentedContainer,
        label = "SegmentedOptionBg"
    )

    val textColor by animateColorAsState(
        targetValue = if (isSelected) ParkControlTheme.colors.textPrimary else ParkControlTheme.colors.textSecondary,
        label = "SegmentedOptionText"
    )

    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(8.dp))
            .background(pillBg)
            .then(
                if (isSelected) {
                    Modifier.border(
                        width = 1.dp,
                        color = ParkControlTheme.colors.fieldBorder,
                        shape = RoundedCornerShape(8.dp)
                    )
                } else Modifier
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = textColor
        )
    }
}
