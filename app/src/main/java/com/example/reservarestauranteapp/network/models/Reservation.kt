package com.example.reservarestauranteapp.network.models
//comunicacion con el backend
// Este modelo representa la respuesta exitosa del servidor (ReservationResponse DTO).
data class Reservation(
    val id: Long, // ID de la reserva

    // 🚨 CAMBIO 1: Este campo ahora recibe el nombre del restaurante (String)
    val restaurantName: String,

    val reservationDateTime: String, // Coincide con el formato ISO-8601
    val numberOfGuests: Int,
    // NOTA: firebaseUid se omite o se deja si es estrictamente necesario,
    // pero el servidor ya no debería enviarlo en la lista. Lo hago opcional.
    val firebaseUid: String? = null
)