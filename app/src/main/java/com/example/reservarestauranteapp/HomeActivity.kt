package com.example.reservarestauranteapp
// La barra de navegación
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.reservarestauranteapp.databinding.ActivityHomeBinding // <--- IMPORTANTE: El Binding generado
import com.example.reservarestauranteapp.HomeFragment
import com.example.reservarestauranteapp.RestaurantsFragment
import com.example.reservarestauranteapp.ContactFragment
import com.example.reservarestauranteapp.MyReservationsFragment

class HomeActivity : AppCompatActivity() {

    // 1. Declaramos la variable de Binding
    private lateinit var binding: ActivityHomeBinding

    private val fragmentMap: Map<Int, Fragment> = mapOf(
        R.id.nav_home to HomeFragment(),
        R.id.nav_restaurants to RestaurantsFragment(),
        R.id.nav_contact to ContactFragment(),
        R.id.nav_my_reservations to MyReservationsFragment()
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 2. Inflamos la vista usando Binding (Adiós a setContentView(R.layout...))
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyWindowInsets()
        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        // 3. Accedemos al menú directamente sin findViewById
        val bottomNav = binding.bottomNavigation

        // Cargar home por defecto
        loadFragment(fragmentMap[R.id.nav_home] ?: HomeFragment())

        bottomNav.setOnItemSelectedListener { item ->
            val fragment = fragmentMap[item.itemId]
            if (fragment != null) {
                loadFragment(fragment)
                true
            } else {
                false
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        val transaction = supportFragmentManager.beginTransaction()
        // Asegúrate de que en tu XML el FrameLayout tenga id 'fragment_container'
        transaction.replace(R.id.fragment_container, fragment)
        transaction.commit()
    }

    private fun applyWindowInsets() {
        // 4. Accedemos a la vista raíz (main) con binding
        // Nota: Asegúrate de que tu activity_home.xml tenga el id: android:id="@+id/main" en el layout padre
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }
    }
}