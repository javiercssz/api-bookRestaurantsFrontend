package com.example.reservarestauranteapp.viewmodels
//maneja todas las reservas. y pide la lista de ellas para mandarsela al frontend
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.reservarestauranteapp.network.RetrofitClient
import com.example.reservarestauranteapp.network.models.Reservation
import com.example.reservarestauranteapp.network.models.ReservationRequest
import kotlinx.coroutines.launch

class ReservationViewModel : ViewModel() {

    private val _userReservations = MutableLiveData<List<Reservation>>()
    val userReservations: LiveData<List<Reservation>> = _userReservations

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage


    // ----------------------------------------------------
    // 1. CARGA DE RESERVAS DEL USUARIO (LISTAR)
    // ----------------------------------------------------
    fun fetchUserReservations(userId: String) {
        Log.d("ReservaListFlow", "1. Iniciando carga de reservas para UID: $userId")

        if (userId.isEmpty()) {
            _userReservations.value = emptyList()
            _errorMessage.value = "UID de usuario no válido. Inicia sesión."
            Log.e("ReservaListFlow", "Carga cancelada: UID es vacío.")
            return
        }

        viewModelScope.launch {
            try {
                // 🚨 LLAMADA A LA API: Usa el endpoint correcto de Retrofit
                val response = RetrofitClient.apiService.getUserReservations(userId)

                Log.d("ReservaListFlow", "2. Respuesta recibida. Código: ${response.code()}")

                if (response.isSuccessful) {
                    val reservations = response.body() ?: emptyList()
                    _userReservations.value = reservations // Actualiza el LiveData que el Fragmento observa
                    Log.d("ReservaListFlow", "3. Carga exitosa. Reservas encontradas: ${reservations.size}")
                    _errorMessage.value = "" // Limpiamos cualquier error previo

                } else {
                    val errorBody = response.errorBody()?.string() ?: response.message()
                    val errorMsg = "Error HTTP ${response.code()}: $errorBody"
                    _errorMessage.value = errorMsg
                    Log.e("ReservaListFlow", "3. Fallo HTTP al cargar: $errorMsg")
                    _userReservations.value = emptyList()
                }
            } catch (e: Exception) {
                val errorMsg = "Fallo de red al cargar reservas: ${e.message}"
                _errorMessage.value = errorMsg
                Log.e("ReservaListFlow", "4. ERROR FATAL de red: $errorMsg", e)
                _userReservations.value = emptyList()
            }
        }
    }


    // ----------------------------------------------------
    // 2. CREACIÓN DE RESERVAS (CON LOGS DE DEPURACIÓN)
    // ----------------------------------------------------
    fun makeReservation(
        dateIso: String,
        guests: Int,
        restaurantId: Long,
        userId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        Log.d("ReservaFlow", "1. makeReservation llamada. UID: $userId")

        viewModelScope.launch {
            try {
                Log.d("ReservaFlow", "2. Coroutine iniciada. Preparando request.")

                val request = ReservationRequest(
                    reservationDateTime = dateIso,
                    numberOfGuests = guests,
                    restaurantId = restaurantId,
                    firebaseUid = userId
                )

                Log.d("ReservaFlow", "3. Request data (Fecha: $dateIso, Invitados: $guests)")

                val response = RetrofitClient.apiService.createReservation(request)

                Log.d("ReservaFlow", "4. Respuesta recibida. Código: ${response.code()}")

                if (response.isSuccessful) {
                    onSuccess()
                    Log.d("ReservaFlow", "5. Éxito, recargando lista.")
                    fetchUserReservations(userId) // Recarga la lista tras el éxito
                } else {
                    val errorMsg = "Error: ${response.code()} - ${response.message()}"
                    Log.e("ReservaFlow", "5. Fallo HTTP al crear: $errorMsg")
                    onError(errorMsg)
                }
            } catch (e: Exception) {
                Log.e("ReservaFlow", "ERROR FATAL en Coroutine/Creación: ${e.message}", e)
                onError("Fallo inesperado: ${e.message}")
            }
        }
    }


    // ----------------------------------------------------
    // 3. CANCELACIÓN DE RESERVAS (DELETE)
    // ----------------------------------------------------
    fun deleteReservation(
        reservationId: Long,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        Log.d("ReservaFlow", "Iniciando cancelación de reserva ID: $reservationId")

        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.deleteReservation(reservationId)

                if (response.isSuccessful) {
                    Log.d("ReservaFlow", "Cancelación exitosa (204 No Content).")
                    onSuccess() // Llama al callback para recargar la lista en el Fragmento
                } else {
                    val errorMsg = "Fallo al cancelar: ${response.code()} - ${response.message()}"
                    Log.e("ReservaFlow", errorMsg)
                    onError(errorMsg)
                }
            } catch (e: Exception) {
                val errorMsg = "Fallo de red al cancelar: ${e.message}"
                Log.e("ReservaFlow", errorMsg, e)
                onError(errorMsg)
            }
        }
    }
}