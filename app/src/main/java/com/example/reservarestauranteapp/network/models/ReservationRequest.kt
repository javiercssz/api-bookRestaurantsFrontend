package com.example.reservarestauranteapp.network.models
//comunicacion con el backend
import com.google.gson.annotations.SerializedName

data class ReservationRequest(
    // CAMBIAR: snake_case a camelCase para coincidir con el backend
    @SerializedName("reservationDateTime") // <-- ¡CORREGIDO!
    val reservationDateTime: String,

    @SerializedName("numberOfGuests") // <-- ¡CORREGIDO!
    val numberOfGuests: Int,

    @SerializedName("restaurantId") // <-- ¡CORREGIDO!
    val restaurantId: Long,

    @SerializedName("firebaseUid") // <-- ¡CORREGIDO!
    val firebaseUid: String
)