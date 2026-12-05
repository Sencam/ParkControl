package com.example.parkcontrol.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.parkcontrol.ui.theme.ParkControlTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditIpDialog(
    currentIp: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var ipText by remember { mutableStateOf(currentIp) }

    BasicAlertDialog(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ParkControlTheme.colors.screenBackground)
                .border(
                    width = 1.dp,
                    color = ParkControlTheme.colors.fieldBorder,
                    shape = RoundedCornerShape(14.dp)
                )
                .padding(20.dp)
        ) {
            Text(
                text = "Configuración Arduino R4",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = ParkControlTheme.colors.textPrimary
            )

            Spacer(modifier = Modifier.height(14.dp))

            CustomTextField(
                label = "Dirección IP del Arduino",
                value = ipText,
                onValueChange = { ipText = it },
                placeholder = "10.223.135.100",
                keyboardType = KeyboardType.Number
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                SecondaryButton(
                    text = "Cancelar",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(12.dp))

                PrimaryButton(
                    text = "Guardar",
                    onClick = {
                        onConfirm(ipText.trim())
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
