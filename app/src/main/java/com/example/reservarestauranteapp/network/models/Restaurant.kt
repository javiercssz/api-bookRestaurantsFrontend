//comunicacion con el backend
package com.example.reservarestauranteapp.network.models

// Usa la anotación @SerializedName si el nombre del campo en Kotlin no coincide con el JSON
data class Restaurant(
    val id: Long,
    val name: String,
    val address: String,
    val cuisineType: String,
    val capacity: Int,
    val openingHours: String
)