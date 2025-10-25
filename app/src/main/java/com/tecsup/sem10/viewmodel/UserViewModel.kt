package com.tecsup.sem10.viewmodel

import androidx.lifecycle.ViewModel // [cite: 207]
import androidx.lifecycle.viewModelScope // [cite: 208]

import com.tecsup.sem10.data.model.User
import com.tecsup.sem10.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow // [cite: 211]
import kotlinx.coroutines.flow.StateFlow // [cite: 212]
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch // [cite: 212]

/**
 * Estados posibles de la UI [cite: 214]
 * Sealed class asegura que solo existen estos 3 estados [cite: 215]
 */
sealed class UserUiState { // [cite: 217]
    object Loading : UserUiState() // Cargando datos [cite: 218, 219]
    data class Success(val users: List<User>) : UserUiState() // Datos cargados exitosamente [cite: 220]
    data class Error(val message: String) : UserUiState() // Error al cargar [cite: 221]
}

/**
 * ViewModel que maneja la lógica de negocio y el estado de la UI [cite: 224]
 * Sobrevive a cambios de configuración (rotación de pantalla) [cite: 226]
 */
class UserViewModel : ViewModel() { // [cite: 227]

    // Repositorio para obtener los datos [cite: 228]
    private val repository = UserRepository() // [cite: 229]

    // 1. Estado para almacenar TODOS los usuarios cargados
    private val _allUsers = MutableStateFlow<List<User>>(emptyList())

    // 2. StateFlow privado y mutable para el texto de búsqueda (Reto)
    private val _searchQuery = MutableStateFlow("") // [cite: 28]
    val searchQuery: StateFlow<String> = _searchQuery // Estado público de la query

    // 3. StateFlow privado y mutable (solo el ViewModel puede modificarlo)
    private val _uiState = MutableStateFlow<UserUiState>(UserUiState.Loading) // [cite: 231]

    // 4. StateFlow público e inmutable (la UI solo puede observarlo). Combina la lista de usuarios y el query de búsqueda.
    val uiState: StateFlow<UserUiState> = _uiState

    init { // [cite: 234]
        loadUsers() // Cargar usuarios automáticamente al crear el ViewModel [cite: 236]

        // Combina los cambios en _allUsers y _searchQuery para producir un nuevo _uiState filtrado
        viewModelScope.launch {
            _allUsers.combine(_searchQuery) { users, query ->
                if (query.isBlank()) {
                    users
                } else {
                    users.filter { user ->
                        user.name.contains(query, ignoreCase = true) ||
                                user.email.contains(query, ignoreCase = true)
                    }
                }
            }.collect { filteredUsers ->
                // Actualiza el uiState solo si ya estaba en Success o si la lista es la inicial
                if (_uiState.value is UserUiState.Success || filteredUsers.isNotEmpty()) {
                    _uiState.value = UserUiState.Success(filteredUsers)
                }
            }
        }
    }

    /**
     * Función pública para cargar o recargar usuarios [cite: 240]
     * Maneja los diferentes estados: Loading, Success, Error [cite: 241]
     */
    fun loadUsers() { // [cite: 243]
        // viewModelScope se cancela automáticamente cuando el ViewModel se destruye [cite: 244]
        viewModelScope.launch { // [cite: 244]
            // Solo establecer en Loading si la lista de todos los usuarios está vacía
            if (_allUsers.value.isEmpty()) {
                _uiState.value = UserUiState.Loading // [cite: 245]
            }

            try { // [cite: 246]
                // Intentar obtener usuarios del repositorio [cite: 247]
                val users = repository.getUsers() // [cite: 248]
                _allUsers.value = users // Almacena todos los usuarios cargados
                // Actualizar el estado con la lista completa o filtrada (manejo por el combine)
                if (_searchQuery.value.isBlank()) {
                    _uiState.value = UserUiState.Success(users) // [cite: 249]
                }
            } catch (e: Exception) { // [cite: 250]
                // Capturar cualquier error (red, parseo, etc.) [cite: 252]
                val errorMessage = e.message ?: "Error desconocido al cargar usuarios" // [cite: 254]
                _uiState.value = UserUiState.Error(errorMessage) // [cite: 252, 253]
            } // [cite: 251]
        }
    }

    /**
     * Función para actualizar el texto de búsqueda (Reto) [cite: 29]
     */
    fun updateSearchQuery(newQuery: String) {
        _searchQuery.value = newQuery
    }
}