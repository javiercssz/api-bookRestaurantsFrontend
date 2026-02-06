// HomeFragment.kt - CÓDIGO CORREGIDO

package com.example.reservarestauranteapp
//pantalla de bienvenida, te redirige a las demas pestañas, cuando inicias sesion.
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflamos tu diseño bonito (el naranja)
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners(view)
    }

    /**
     * Configura los Listeners para navegar a otros Fragmentos.
     */
    private fun setupListeners(view: View) {
        val btnStartReservation = view.findViewById<Button>(R.id.btn_start_reservation)
        val btnMyReservations = view.findViewById<Button>(R.id.btn_my_reservations)

        // ***************************************************************
        // BOTÓN 1: BUSCAR/RESERVAR (Lleva a la lista de restaurantes)
        // ***************************************************************
        btnStartReservation.setOnClickListener {

            // 1. Obtener la referencia a la barra de navegación en la Activity
            val bottomNav = requireActivity().findViewById<BottomNavigationView>(R.id.bottom_navigation)

            // 2. Seleccionar el ítem 'nav_restaurants' en la barra inferior
            // Esto dispara la lógica de loadFragment en tu HomeActivity.kt
            bottomNav.selectedItemId = R.id.nav_restaurants

            // NOTA: Si no usas BottomNavigationView en HomeActivity, descomenta esto:
            /*
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, RestaurantsFragment())
                .addToBackStack(null)
                .commit()
            */
        }

        // ***************************************************************
        // BOTÓN 2: VER MIS RESERVAS (Lleva a la lista de reservas del usuario)
        // ***************************************************************
        btnMyReservations.setOnClickListener {
            // Reemplaza el fragmento actual con la vista de reservas.
            // Asumiendo que has creado MyReservationsFragment
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, MyReservationsFragment())
                .addToBackStack(null) // Para que el botón de volver funcione
                .commit()
        }
    }
}