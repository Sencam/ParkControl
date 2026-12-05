package com.example.parkcontrol.data

enum class ParkingMode {
    AUTOMATICO,
    MANUAL
}

data class ParkingState(
    val mode: ParkingMode = ParkingMode.AUTOMATICO,
    val sensorDetectsVehicle: Boolean = false,
    val distanceCm: Double = 45.1,
    val led: Int = 0,
    val isConnected: Boolean = true,
    val lastResponseTime: Long = System.currentTimeMillis()
)

data class ParkingLogEvent(
    val distanciaCm: Double,
    val ocupado: Boolean,
    val modo: String,
    val usuarioEmail: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class UserProfile(
    val uid: String = "",
    val nombre: String = "",
    val email: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
