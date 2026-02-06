
package com.example.reservarestauranteapp.viewmodels
//pide la lista de restaurantes y se la pasa al frontend
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.reservarestauranteapp.network.RetrofitClient
import com.example.reservarestauranteapp.network.models.Restaurant
import kotlinx.coroutines.launch
class RestaurantViewModel : ViewModel() {

    private val _restaurants = MutableLiveData<List<Restaurant>>()
    val restaurants: LiveData<List<Restaurant>> = _restaurants

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    fun fetchRestaurants() {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.getRestaurants()
                if (response.isSuccessful) {
                    _restaurants.value = response.body()
                } else {
                    // Manejo de error HTTP (ej: 404, 500)
                    _errorMessage.value = "Error: ${response.code()} ${response.message()}"
                }
            } catch (e: Exception) {
                // Manejo de errores de conexión (ej: servidor apagado, URL incorrecta)
                _errorMessage.value = "Fallo de conexión: ${e.message}"
            }
        }
    }
}