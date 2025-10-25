package com.tecsup.sem10.data.repository



import com.tecsup.sem10.data.model.User
import com.tecsup.sem10.data.remote.ApiService

import retrofit2.Retrofit // [cite: 186]
import retrofit2.converter.gson.GsonConverterFactory // [cite: 187]

/**
 * Repositorio que maneja la fuente de datos de usuarios [cite: 189]
 * Encapsula la lógica de acceso a datos y configuración de Retrofit [cite: 190]
 */
class UserRepository { // [cite: 191]

    // Configuración de Retrofit [cite: 192]
    private val retrofit = Retrofit.Builder() // [cite: 193]
        .baseUrl("https://jsonplaceholder.typicode.com/") // URL base de la API [cite: 194]
        .addConverterFactory(GsonConverterFactory.create()) // Conversor JSON a objetos Kotlin [cite: 195]
        .build() // [cite: 195]

    // Crear instancia del servicio API [cite: 196]
    private val apiService = retrofit.create(ApiService::class.java) // [cite: 197]

    /**
     * Función suspendida que obtiene la lista de usuarios [cite: 200]
     * Puede lanzar excepciones de red que deben ser manejadas [cite: 201]
     */
    suspend fun getUsers(): List<User> { // [cite: 202]
        return apiService.getUsers() // [cite: 203]

    }
    }



