// src/main/java/com/example/reservarestauranteapp/ConfirmationActivity.kt - MÁXIMA COMPATIBILIDAD

package com.example.reservarestauranteapp
//confirma la reserva
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
// Importación clave para el MaterialButton, si existe

class ConfirmationActivity : AppCompatActivity() {

    // Cambiamos a lateinit var para que sea más claro el tipo, pero solo si la inicialización funciona.
    // Volvamos a la versión más segura: nulable
    private var btnGoHome: Button? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_confirmation)

        // CRÍTICO: Usamos el tipo explícito BUTTON y lo inicializamos después de setContentView
        // Si el compilador falla aquí, es por un error de dependencia.
        btnGoHome = findViewById<Button>(R.id.btn_go_home)

        setupListeners()
        applyWindowInsets()
    }

    private fun setupListeners() {
        btnGoHome?.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(intent)
            finish()
        }
    }

    private fun applyWindowInsets() {
        val mainView = findViewById<View>(R.id.main) // Usamos View genérico para la vista raíz

        ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}