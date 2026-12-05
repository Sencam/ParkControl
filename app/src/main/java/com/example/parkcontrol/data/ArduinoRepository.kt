package com.example.parkcontrol.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class ArduinoRepository(private val securityManager: SecurityManager) {

    /**
     * Endpoint GET /
     * Retorna JSON con: {"distancia": 15.2, "valida": true, "ocupado": true, "modo": "AUTOMATICO", "led": 1}
     */
    suspend fun getEstado(currentState: ParkingState): ParkingState = withContext(Dispatchers.IO) {
        val ip = securityManager.getArduinoIp()
        val apiKey = securityManager.getApiKey()

        // Intentar primero GET / y si retorna nulo probar GET /estado
        val primaryUrl = "http://$ip/"
        val secondaryUrl = "http://$ip/estado"

        var responseJson = performHttpGet(primaryUrl, apiKey)
        if (responseJson == null) {
            responseJson = performHttpGet(secondaryUrl, apiKey)
        }

        try {
            if (responseJson != null) {
                val json = JSONObject(responseJson)
                val distancia = json.optDouble("distancia", currentState.distanceCm)
                val ocupado = json.optBoolean("ocupado", currentState.sensorDetectsVehicle)
                val modoStr = json.optString("modo", currentState.mode.name)
                val ledVal = json.optInt("led", currentState.led)
                val modo = if (modoStr.equals("MANUAL", ignoreCase = true)) ParkingMode.MANUAL else ParkingMode.AUTOMATICO

                return@withContext currentState.copy(
                    mode = modo,
                    sensorDetectsVehicle = ocupado,
                    distanceCm = (Math.round(distancia * 10.0) / 10.0),
                    led = ledVal,
                    isConnected = true,
                    lastResponseTime = System.currentTimeMillis()
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return@withContext currentState.copy(
            isConnected = false
        )
    }

    /**
     * Endpoint GET /on
     */
    suspend fun setOn(currentState: ParkingState): ParkingState = withContext(Dispatchers.IO) {
        val ip = securityManager.getArduinoIp()
        val apiKey = securityManager.getApiKey()
        val urlString = "http://$ip/on"

        try {
            val responseJson = performHttpGet(urlString, apiKey)
            if (responseJson != null) {
                val json = JSONObject(responseJson)
                val distancia = json.optDouble("distancia", currentState.distanceCm)
                val ocupado = json.optBoolean("ocupado", true)
                val ledVal = json.optInt("led", 1)
                return@withContext currentState.copy(
                    mode = ParkingMode.MANUAL,
                    sensorDetectsVehicle = ocupado,
                    distanceCm = (Math.round(distancia * 10.0) / 10.0),
                    led = ledVal,
                    isConnected = true,
                    lastResponseTime = System.currentTimeMillis()
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return@withContext currentState.copy(
            mode = ParkingMode.MANUAL,
            sensorDetectsVehicle = true,
            led = 1,
            isConnected = false
        )
    }

    /**
     * Endpoint GET /off
     */
    suspend fun setOff(currentState: ParkingState): ParkingState = withContext(Dispatchers.IO) {
        val ip = securityManager.getArduinoIp()
        val apiKey = securityManager.getApiKey()
        val urlString = "http://$ip/off"

        try {
            val responseJson = performHttpGet(urlString, apiKey)
            if (responseJson != null) {
                val json = JSONObject(responseJson)
                val distancia = json.optDouble("distancia", currentState.distanceCm)
                val ocupado = json.optBoolean("ocupado", false)
                val ledVal = json.optInt("led", 0)
                return@withContext currentState.copy(
                    mode = ParkingMode.AUTOMATICO,
                    sensorDetectsVehicle = ocupado,
                    distanceCm = (Math.round(distancia * 10.0) / 10.0),
                    led = ledVal,
                    isConnected = true,
                    lastResponseTime = System.currentTimeMillis()
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return@withContext currentState.copy(
            mode = ParkingMode.AUTOMATICO,
            sensorDetectsVehicle = false,
            led = 0,
            isConnected = false
        )
    }

    /**
     * Endpoint GET /auto
     */
    suspend fun setAuto(currentState: ParkingState): ParkingState = withContext(Dispatchers.IO) {
        val ip = securityManager.getArduinoIp()
        val apiKey = securityManager.getApiKey()
        val urlString = "http://$ip/auto"

        try {
            val responseJson = performHttpGet(urlString, apiKey)
            if (responseJson != null) {
                val json = JSONObject(responseJson)
                val distancia = json.optDouble("distancia", currentState.distanceCm)
                val ocupado = json.optBoolean("ocupado", false)
                val ledVal = json.optInt("led", 0)
                return@withContext currentState.copy(
                    mode = ParkingMode.AUTOMATICO,
                    sensorDetectsVehicle = ocupado,
                    distanceCm = (Math.round(distancia * 10.0) / 10.0),
                    led = ledVal,
                    isConnected = true,
                    lastResponseTime = System.currentTimeMillis()
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return@withContext currentState.copy(
            mode = ParkingMode.AUTOMATICO,
            sensorDetectsVehicle = false,
            led = 0,
            isConnected = false
        )
    }

    private fun performHttpGet(urlString: String, apiKey: String): String? {
        var connection: HttpURLConnection? = null
        return try {
            val url = URL(urlString)
            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 1500
            connection.readTimeout = 1500
            connection.setRequestProperty("X-API-KEY", apiKey)
            connection.setRequestProperty("Accept", "application/json")

            val responseCode = connection.responseCode
            if (responseCode in 200..299) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }
}
