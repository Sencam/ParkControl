package com.example.parkcontrol.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.parkcontrol.data.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Authenticated(val email: String, val name: String) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        checkCurrentUser()
    }

    fun checkCurrentUser() {
        val user = auth.currentUser
        if (user != null) {
            _authState.value = AuthState.Authenticated(
                email = user.email ?: "",
                name = user.displayName ?: "Usuario"
            )
        } else {
            _authState.value = AuthState.Idle
        }
    }

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _authState.value = AuthState.Error("Por favor completa todos los campos.")
            return
        }

        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                auth.signInWithEmailAndPassword(email.trim(), pass.trim())
                    .addOnSuccessListener { result ->
                        val u = result.user
                        _authState.value = AuthState.Authenticated(
                            email = u?.email ?: email,
                            name = u?.displayName ?: "Usuario"
                        )
                    }
                    .addOnFailureListener { exception ->
                        val msg = mapFirebaseError(exception.message)
                        _authState.value = AuthState.Error(msg)
                    }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(mapFirebaseError(e.message))
            }
        }
    }

    fun register(nombre: String, email: String, pass: String, confirmPass: String) {
        if (nombre.isBlank() || email.isBlank() || pass.isBlank() || confirmPass.isBlank()) {
            _authState.value = AuthState.Error("Por favor completa todos los campos.")
            return
        }

        if (pass.length < 8) {
            _authState.value = AuthState.Error("La contraseña debe tener al menos 8 caracteres.")
            return
        }

        if (pass != confirmPass) {
            _authState.value = AuthState.Error("Las contraseñas no coinciden.")
            return
        }

        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                auth.createUserWithEmailAndPassword(email.trim(), pass.trim())
                    .addOnSuccessListener { result ->
                        val u = result.user
                        if (u != null) {
                            // Actualizar nombre de usuario en Auth Profile
                            val profileUpdates = userProfileChangeRequest {
                                displayName = nombre.trim()
                            }
                            u.updateProfile(profileUpdates)

                            // Guardar perfil en Firestore coleccion "usuarios"
                            val userProfile = UserProfile(
                                uid = u.uid,
                                nombre = nombre.trim(),
                                email = email.trim()
                            )
                            firestore.collection("usuarios")
                                .document(u.uid)
                                .set(userProfile)

                            _authState.value = AuthState.Authenticated(
                                email = u.email ?: email,
                                name = nombre.trim()
                            )
                        } else {
                            _authState.value = AuthState.Authenticated(email = email, name = nombre)
                        }
                    }
                    .addOnFailureListener { exception ->
                        val msg = mapFirebaseError(exception.message)
                        _authState.value = AuthState.Error(msg)
                    }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(mapFirebaseError(e.message))
            }
        }
    }

    fun logout() {
        try {
            auth.signOut()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        _authState.value = AuthState.Idle
    }

    fun clearError() {
        if (_authState.value is AuthState.Error) {
            _authState.value = AuthState.Idle
        }
    }

    private fun mapFirebaseError(errorMsg: String?): String {
        if (errorMsg == null) return "Ocurrió un error inesperado."
        return when {
            errorMsg.contains("badly formatted", ignoreCase = true) -> "El formato del correo electrónico no es válido."
            errorMsg.contains("invalid-credential", ignoreCase = true) || errorMsg.contains("wrong-password", ignoreCase = true) || errorMsg.contains("user-not-found", ignoreCase = true) -> "Credenciales inválidas. Verifica tu correo y contraseña."
            errorMsg.contains("email-already-in-use", ignoreCase = true) -> "Este correo electrónico ya está registrado."
            errorMsg.contains("network error", ignoreCase = true) || errorMsg.contains("UNAVAILABLE", ignoreCase = true) -> "Error de conexión de red."
            else -> errorMsg
        }
    }
}
