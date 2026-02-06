package com.example.reservarestauranteapp
//lista de restaurantes
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.reservarestauranteapp.ReservationsDetailActivity
import com.example.reservarestauranteapp.databinding.FragmentRestaurantsBinding
import com.example.reservarestauranteapp.adapters.RestaurantAdapter
import com.example.reservarestauranteapp.network.models.Restaurant
import com.example.reservarestauranteapp.viewmodels.RestaurantViewModel

class RestaurantsFragment : Fragment() {

    private val viewModel: RestaurantViewModel by viewModels()
    private lateinit var adapter: RestaurantAdapter

    private var _binding: FragmentRestaurantsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRestaurantsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupViewModelObservers()

        viewModel.fetchRestaurants()
    }

    private fun setupRecyclerView() {
        // El callback '::navigateToReservationDetails' se pasa correctamente
        adapter = RestaurantAdapter(listOf(), ::navigateToReservationDetails)

        binding.restaurantRecyclerView.layoutManager = LinearLayoutManager(context)
        binding.restaurantRecyclerView.adapter = adapter
    }

    private fun setupViewModelObservers() {
        viewModel.restaurants.observe(viewLifecycleOwner) { restaurantList ->
            if (restaurantList != null && restaurantList.isNotEmpty()) {
                adapter.updateList(restaurantList)

                binding.tvStatus.visibility = View.GONE
                binding.restaurantRecyclerView.visibility = View.VISIBLE

            } else if (restaurantList?.isEmpty() == true) {
                binding.tvStatus.visibility = View.VISIBLE
                binding.tvStatus.text = "No se encontraron restaurantes. La lista está vacía."
                binding.restaurantRecyclerView.visibility = View.GONE
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (message.isNotEmpty()) {
                binding.tvStatus.visibility = View.VISIBLE
                binding.tvStatus.text = "ERROR: $message"
                binding.restaurantRecyclerView.visibility = View.GONE
                Toast.makeText(context, "Error de Conexión: $message", Toast.LENGTH_LONG).show()
            }
        }

        binding.tvStatus.text = "Cargando restaurantes desde el servidor..."
        binding.restaurantRecyclerView.visibility = View.GONE
    }

    private fun navigateToReservationDetails(restaurant: Restaurant) {
        val intent = Intent(requireContext(), ReservationsDetailActivity::class.java).apply {

            // 🚨 CORRECCIÓN CLAVE: Pasamos el ID como Long (restaurant.id)
            // Esto coincide con la forma en que ReservationsDetailActivity.kt espera recibirlo (getLongExtra).
            putExtra("restaurant_id", restaurant.id)

            putExtra("restaurant_name", restaurant.name)
        }
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}