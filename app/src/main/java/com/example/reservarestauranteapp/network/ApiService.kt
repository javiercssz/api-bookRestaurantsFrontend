// src/main/java/com/example/reservarestauranteapp/network/ApiService.kt
//comunicacion con el backend
package com.example.reservarestauranteapp.network

import com.example.reservarestauranteapp.network.models.Restaurant
import com.example.reservarestauranteapp.network.models.ReservationRequest
import com.example.reservarestauranteapp.network.models.Reservation
import retrofit2.Response
import retrofit2.http.* // Importamos todo para DELETE, PUT, Path, etc.

interface ApiService {

    // 1. Obtener lista de restaurantes
    @GET("api/restaurants")
    suspend fun getRestaurants(): Response<List<Restaurant>>

    // 2. CREAR una reserva
    @POST("api/reservations")
    suspend fun createReservation(@Body request: ReservationRequest): Response<Reservation>

    // 3. LISTAR "Mis Reservas" (Faltaba esto)
    // Coincide con tu Controller: @GetMapping("/user/{firebaseUid}")
    @GET("api/reservations/user/{firebaseUid}")
    suspend fun getUserReservations(@Path("firebaseUid") firebaseUid: String): Response<List<Reservation>>

    // 4. BORRAR reserva (Para cumplir rúbrica)
    @DELETE("api/reservations/{id}")
    suspend fun deleteReservation(@Path("id") id: Long): Response<Void>

    // 5. ACTUALIZAR reserva (Para cumplir rúbrica)
    @PUT("api/reservations/{id}")
    suspend fun updateReservation(@Path("id") id: Long, @Body request: ReservationRequest): Response<Reservation>
}