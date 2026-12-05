package com.example.parkcontrol.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SecurityManager(context: Context) {

    private val sharedPreferences: SharedPreferences by lazy {
        try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            EncryptedSharedPreferences.create(
                context,
                "secure_parkcontrol_prefs",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            context.getSharedPreferences("fallback_parkcontrol_prefs", Context.MODE_PRIVATE)
        }
    }

    fun getArduinoIp(): String {
        return sharedPreferences.getString(KEY_ARDUINO_IP, DEFAULT_IP) ?: DEFAULT_IP
    }

    fun setArduinoIp(ip: String) {
        sharedPreferences.edit().putString(KEY_ARDUINO_IP, ip).apply()
    }

    fun getApiKey(): String {
        return sharedPreferences.getString(KEY_API_KEY, DEFAULT_API_KEY) ?: DEFAULT_API_KEY
    }

    fun setApiKey(apiKey: String) {
        sharedPreferences.edit().putString(KEY_API_KEY, apiKey).apply()
    }

    companion object {
        private const val KEY_ARDUINO_IP = "arduino_ip"
        private const val KEY_API_KEY = "arduino_api_key"
        const val DEFAULT_IP = "10.226.251.184"
        const val DEFAULT_API_KEY = "ParkControl2026"
    }
}
