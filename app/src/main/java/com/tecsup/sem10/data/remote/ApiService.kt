package com.tecsup.sem10.data.remote


import com.tecsup.sem10.data.model.User
import retrofit2.http.GET // [cite: 168]

/**
 * Interfaz que define los endpoints de la API [cite: 170]
 * Retrofit implementará automáticamente esta interfaz [cite: 171]
 */
interface ApiService { // [cite: 173]

    /**
     * Obtiene la lista completa de usuarios [cite: 175]
     * @GET indica que es una petición GET [cite: 176]
     * "users" es el endpoint relativo a la baseUrl [cite: 177]
     * suspend permite que sea llamada desde una corrutina [cite: 178]
     */
    @GET("users") // [cite: 180]
    suspend fun getUsers(): List<User> // [cite: 181]
}