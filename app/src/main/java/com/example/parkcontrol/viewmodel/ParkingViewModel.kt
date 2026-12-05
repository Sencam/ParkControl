package com.example.parkcontrol.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.parkcontrol.data.ArduinoRepository
import com.example.parkcontrol.data.ParkingLogEvent
import com.example.parkcontrol.data.ParkingMode
import com.example.parkcontrol.data.ParkingState
import com.example.parkcontrol.data.SecurityManager
import com.example.parkcontrol.data.SyncRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class ParkingViewModel(application: Application) : AndroidViewModel(application) {

    private val securityManager = SecurityManager(application)
    private val arduinoRepository = ArduinoRepository(securityManager)
    private val syncRepository = SyncRepository(application)

    private val _parkingState = MutableStateFlow(ParkingState())
    val parkingState: StateFlow<ParkingState> = _parkingState.asStateFlow()

    private val _isDarkThemeManual = MutableStateFlow<Boolean?>(null) // null = seguir sistema
    val isDarkThemeManual: StateFlow<Boolean?> = _isDarkThemeManual.asStateFlow()

    private val _showIpDialog = MutableStateFlow(false)
    val showIpDialog: StateFlow<Boolean> = _showIpDialog.asStateFlow()

    private val _currentArduinoIp = MutableStateFlow(securityManager.getArduinoIp())
    val currentArduinoIp: StateFlow<String> = _currentArduinoIp.asStateFlow()

    private var pollingJob: Job? = null
    private var currentUserEmail: String = "usuario@parkcontrol.com"

    fun setUserEmail(email: String) {
        if (email.isNotBlank()) {
            currentUserEmail = email
        }
    }

    fun startPolling() {
        if (pollingJob?.isActive == true) return
        pollingJob = viewModelScope.launch {
            while (isActive) {
                fetchLatestStatus()
                delay(2000) // Poll cada 2 segundos
            }
        }
    }

    fun stopPolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    private suspend fun fetchLatestStatus() {
        val previousState = _parkingState.value
        val newState = arduinoRepository.getEstado(previousState)
        _parkingState.value = newState

        // Si cambio el estado o deteccion del vehiculo, registrar en historial
        if (previousState.sensorDetectsVehicle != newState.sensorDetectsVehicle || previousState.mode != newState.mode) {
            logHistoryEvent(newState)
        }
    }

    fun activateManualMode() {
        viewModelScope.launch {
            val newState = arduinoRepository.setOn(_parkingState.value)
            _parkingState.value = newState
            logHistoryEvent(newState)
        }
    }

    fun activateAutoMode() {
        viewModelScope.launch {
            val newState = arduinoRepository.setAuto(_parkingState.value)
            _parkingState.value = newState
            logHistoryEvent(newState)
        }
    }

    fun turnOffManualMode() {
        viewModelScope.launch {
            val newState = arduinoRepository.setOff(_parkingState.value)
            _parkingState.value = newState
            logHistoryEvent(newState)
        }
    }

    fun selectMode(mode: ParkingMode) {
        if (mode == ParkingMode.MANUAL) {
            activateManualMode()
        } else {
            activateAutoMode()
        }
    }

    private fun logHistoryEvent(state: ParkingState) {
        viewModelScope.launch {
            val event = ParkingLogEvent(
                distanciaCm = state.distanceCm,
                ocupado = (state.mode == ParkingMode.MANUAL) || state.sensorDetectsVehicle,
                modo = state.mode.name,
                usuarioEmail = currentUserEmail,
                timestamp = System.currentTimeMillis()
            )
            syncRepository.logEvent(event)
        }
    }

    fun toggleDarkTheme(currentIsDark: Boolean) {
        _isDarkThemeManual.value = !currentIsDark
    }

    fun openIpDialog() {
        _currentArduinoIp.value = securityManager.getArduinoIp()
        _showIpDialog.value = true
    }

    fun closeIpDialog() {
        _showIpDialog.value = false
    }

    fun updateArduinoIp(newIp: String) {
        if (newIp.isNotBlank()) {
            securityManager.setArduinoIp(newIp)
            _currentArduinoIp.value = newIp
            closeIpDialog()
            // Re-intentar polling inmediatamente
            viewModelScope.launch {
                fetchLatestStatus()
            }
        }
    }
}
