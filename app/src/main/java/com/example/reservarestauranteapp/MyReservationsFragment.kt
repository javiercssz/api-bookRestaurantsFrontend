package com.example.reservarestauranteapp
//ver mis reservas
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.reservarestauranteapp.adapters.MyReservationsAdapter // Import necesario
import com.example.reservarestauranteapp.databinding.FragmentMyReservationsBinding // Import del Binding
import com.example.reservarestauranteapp.network.models.Reservation // Import del modelo de datos
import com.example.reservarestauranteapp.viewmodels.ReservationViewModel // Import del ViewModel
import com.google.firebase.auth.FirebaseAuth // Necesario para obtener el UID

class MyReservationsFragment : Fragment() {

    // 1. Inicialización del ViewModel (Contiene la lógica de carga y cancelación)
    private val viewModel: ReservationViewModel by viewModels(ownerProducer = { requireActivity() })

    // 2. Variable para el Adaptador
    private lateinit var reservationsAdapter: MyReservationsAdapter

    // 3. Configuración de Binding: Uso seguro y limpio
    private var _binding: FragmentMyReservationsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyReservationsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        setupRecyclerView(userId) // Configura el RecyclerView y el Adaptador
        setupViewModelObservers(userId) // Conecta el ViewModel a la UI

        // PASO CLAVE: Forzamos la carga de datos al abrir la pestaña
        if (userId.isNotEmpty()) {
            binding.tvMyReservationsTitle.text = "Cargando tus reservas..."
            viewModel.fetchUserReservations(userId)
        } else {
            binding.tvMyReservationsTitle.text = "Inicia sesión para ver tus reservas"
        }
    }

    // --- Configuración del RecyclerView ---
    private fun setupRecyclerView(userId: String) {

        // Inicializamos el adaptador con el callback para CANCELAR la reserva
        reservationsAdapter = MyReservationsAdapter(listOf()) { reservation ->
            // Cuando el usuario pulsa 'Cancelar' en un ítem
            confirmCancellation(reservation, userId)
        }

        // CORRECCIÓN: Usamos el ID correcto de tu XML (reservations_recycler_view)
        binding.reservationsRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = reservationsAdapter
        }
    }

    // --- Observación del ViewModel ---
    private fun setupViewModelObservers(userId: String) {

        // 🚨 Observa la lista de reservas
        viewModel.userReservations.observe(viewLifecycleOwner) { reservations ->

            // 🚨 SOLUCIÓN: Actualizamos el adaptador con la lista que viene del servidor
            reservationsAdapter.updateList(reservations)

            // 🚨 Lógica de Visibilidad
            if (reservations.isEmpty()) {
                binding.tvMyReservationsTitle.text = "No tienes reservas activas."
                binding.reservationsRecyclerView.visibility = View.GONE
                binding.tvEmptyState.visibility = View.VISIBLE // Muestra el mensaje de estado vacío
            } else {
                binding.tvMyReservationsTitle.text = "Tus Reservas Activas (${reservations.size})"
                binding.reservationsRecyclerView.visibility = View.VISIBLE
                binding.tvEmptyState.visibility = View.GONE
            }
        }

        // Observa los errores (por si falla la carga o la cancelación)
        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(context, "Error de carga: $message", Toast.LENGTH_LONG).show()
                binding.tvEmptyState.text = "Error al conectar: $message"
                binding.tvEmptyState.visibility = View.VISIBLE
            }
        }
    }

    // --- Lógica de Cancelación ---
    private fun confirmCancellation(reservation: Reservation, userId: String) {

        // Llama a la función DELETE del ViewModel
        viewModel.deleteReservation(reservation.id,
            onSuccess = {
                Toast.makeText(context, "Reserva #${reservation.id} cancelada.", Toast.LENGTH_SHORT).show()
                // Recarga la lista inmediatamente después de borrar para que desaparezca de la UI
                viewModel.fetchUserReservations(userId)
            },
            onError = { error ->
                Toast.makeText(context, "Fallo al cancelar: $error", Toast.LENGTH_LONG).show()
            }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // 4. Limpieza obligatoria de la referencia al binding
        _binding = null
    }
}