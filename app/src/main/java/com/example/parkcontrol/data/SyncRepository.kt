package com.example.parkcontrol.data

import android.content.Context
import android.content.SharedPreferences
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class SyncRepository(context: Context) {

    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    private val prefs: SharedPreferences = context.getSharedPreferences("offline_history_cache", Context.MODE_PRIVATE)

    suspend fun logEvent(event: ParkingLogEvent) = withContext(Dispatchers.IO) {
        val eventMap = mapOf(
            "distanciaCm" to event.distanciaCm,
            "ocupado" to event.ocupado,
            "modo" to event.modo,
            "usuarioEmail" to event.usuarioEmail,
            "timestamp" to event.timestamp
        )

        try {
            db.collection(COLLECTION_HISTORIAL)
                .add(eventMap)
                .addOnSuccessListener {
                    // Si habia cola offline acumulada, intentar sincronizarla
                    syncOfflineQueue()
                }
                .addOnFailureListener {
                    // Si falla por falta de conexion u otro motivo, guardar en cola local
                    enqueueOfflineEvent(event)
                }
        } catch (e: Exception) {
            enqueueOfflineEvent(event)
        }
    }

    private fun enqueueOfflineEvent(event: ParkingLogEvent) {
        try {
            val currentQueueStr = prefs.getString(KEY_OFFLINE_QUEUE, "[]") ?: "[]"
            val jsonArray = JSONArray(currentQueueStr)
            val jsonObject = JSONObject().apply {
                put("distanciaCm", event.distanciaCm)
                put("ocupado", event.ocupado)
                put("modo", event.modo)
                put("usuarioEmail", event.usuarioEmail)
                put("timestamp", event.timestamp)
            }
            jsonArray.put(jsonObject)
            prefs.edit().putString(KEY_OFFLINE_QUEUE, jsonArray.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun syncOfflineQueue() {
        val currentQueueStr = prefs.getString(KEY_OFFLINE_QUEUE, "[]") ?: "[]"
        if (currentQueueStr == "[]") return

        try {
            val jsonArray = JSONArray(currentQueueStr)
            val remainingArray = JSONArray()

            for (i in 0 until jsonArray.length()) {
                val item = jsonArray.getJSONObject(i)
                val eventMap = mapOf(
                    "distanciaCm" to item.getDouble("distanciaCm"),
                    "ocupado" to item.getBoolean("ocupado"),
                    "modo" to item.getString("modo"),
                    "usuarioEmail" to item.getString("usuarioEmail"),
                    "timestamp" to item.getLong("timestamp")
                )

                db.collection(COLLECTION_HISTORIAL)
                    .add(eventMap)
                    .addOnFailureListener {
                        enqueueOfflineEvent(
                            ParkingLogEvent(
                                distanciaCm = item.getDouble("distanciaCm"),
                                ocupado = item.getBoolean("ocupado"),
                                modo = item.getString("modo"),
                                usuarioEmail = item.getString("usuarioEmail"),
                                timestamp = item.getLong("timestamp")
                            )
                        )
                    }
            }

            // Limpiar la cola procesada
            prefs.edit().putString(KEY_OFFLINE_QUEUE, "[]").apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    companion object {
        private const val COLLECTION_HISTORIAL = "historial_estacionamiento"
        private const val KEY_OFFLINE_QUEUE = "pending_events_queue"
    }
}
