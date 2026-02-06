package com.example.reservarestauranteapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.reservarestauranteapp.databinding.ActivityRestaurantListBinding
import com.example.reservarestauranteapp.viewmodels.RestaurantViewModel
import com.example.reservarestauranteapp.network.models.Restaurant // Necesario para la lista

class RestaurantListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRestaurantListBinding
    private val viewModel: RestaurantViewModel by viewModels()


    private var currentRestaurantList: List<Restaurant> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityRestaurantListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViewModelObservers()
        setupListeners()

        viewModel.fetchRestaurants()

        // Implementación de la función auxiliar applyWindowInsets() que te daba error de compilación
        applyWindowInsets()
    }

    private fun setupViewModelObservers() {
        viewModel.restaurants.observe(this) { restaurantList ->
            if (restaurantList != null && restaurantList.isNotEmpty()) {

                currentRestaurantList = restaurantList

                val names = restaurantList.joinToString(separator = "\n") { "${it.id}: ${it.name}" }
                binding.tvHeader.text = "Restaurantes disponibles:\n$names"

                // Habilita el botón si hay restaurantes (asumimos que selecciona el primero por defecto)
                binding.btnSelectRestaurant.isEnabled = true

            } else if (restaurantList?.isEmpty() == true) {
                binding.tvHeader.text = "No se encontraron restaurantes."
                binding.btnSelectRestaurant.isEnabled = false
            }
        }

        viewModel.errorMessage.observe(this) { message ->
            if (message.isNotEmpty()) {
                binding.tvHeader.text = "ERROR: $message"
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                binding.btnSelectRestaurant.isEnabled = false
            }
        }

        binding.tvHeader.text = "Cargando restaurantes desde el servidor..."
        binding.btnSelectRestaurant.isEnabled = false
    }

    private fun setupListeners() {
        binding.btnSelectRestaurant.setOnClickListener {

            val idToPass = currentRestaurantList.firstOrNull()?.id

            if (idToPass != null && idToPass != 0L) {
                navigateToReservationDetails(idToPass)
            } else {
                // Si la lista está vacía o el ID es 0, muestra el error
                Toast.makeText(this, "Error: No se pudo obtener el ID del restaurante.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun navigateToReservationDetails(id: Long) {
        val intent = Intent(this, ReservationsDetailActivity::class.java).apply {
            putExtra("restaurant_id", id)
        }
        startActivity(intent)
    }
    private fun applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets -> // Usar binding.root para evitar la referencia 'binding.main' si no existe
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}