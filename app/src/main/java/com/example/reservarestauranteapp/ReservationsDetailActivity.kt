package com.example.reservarestauranteapp
//formulario crear reserva
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.reservarestauranteapp.databinding.ActivityReservationsDetailBinding
import com.example.reservarestauranteapp.viewmodels.ReservationViewModel
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// 🚨 NUEVOS IMPORTS NECESARIOS para el manejo robusto de la zona horaria
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class ReservationsDetailActivity : AppCompatActivity() {

    private val viewModel: ReservationViewModel by viewModels()
    private lateinit var binding: ActivityReservationsDetailBinding
    private var restaurantId: Long = 0L
    private lateinit var firebaseUid: String

    // Instancia de Calendar para manejar la fecha y hora seleccionadas
    private val calendar: Calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityReservationsDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        getDataFromIntentAndAuth()
        setupListeners()

        applyWindowInsets()
    }

    private fun getDataFromIntentAndAuth() {
        val fetchedUid = FirebaseAuth.getInstance().currentUser?.uid
        if (fetchedUid != null) {
            firebaseUid = fetchedUid
        }

        // Ya hemos confirmado que la clave "restaurant_id" funciona
        val fetchedRestaurantId = intent.getLongExtra("restaurant_id", 0L)
        restaurantId = if (fetchedRestaurantId == 0L) {
            1L // Fallback
        } else {
            fetchedRestaurantId
        }
        Log.d("FINAL_DATA", "ID Restaurante USADO: $restaurantId, UID Firebase USADO: $firebaseUid")
    }

    private fun setupListeners() {
        binding.etDate.setOnClickListener {
            showDatePickerDialog()
        }

        binding.etTime.setOnClickListener {
            showTimePickerDialog()
        }

        binding.btnConfirmReservation.setOnClickListener {
            Log.d("ReservaUI", "Botón Confirmar pulsado. Iniciando validación.")
            if (validateFields()) {
                processReservation()
            }
        }
    }

    // --- DIÁLOGOS DE FECHA Y HORA se mantienen igual ---

    private fun showDatePickerDialog() {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                calendar.set(selectedYear, selectedMonth, selectedDay)
                updateDateLabel()
            },
            year,
            month,
            day
        )
        datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000
        datePickerDialog.show()
    }

    private fun showTimePickerDialog() {
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        val timePickerDialog = TimePickerDialog(
            this,
            { _, selectedHour, selectedMinute ->
                calendar.set(Calendar.HOUR_OF_DAY, selectedHour)
                calendar.set(Calendar.MINUTE, selectedMinute)
                updateTimeLabel()
            },
            hour,
            minute,
            true // 24-hour format
        )
        timePickerDialog.show()
    }

    private fun updateDateLabel() {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        binding.etDate.setText(dateFormat.format(calendar.time))
    }

    private fun updateTimeLabel() {
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        binding.etTime.setText(timeFormat.format(calendar.time))
    }

    // --- VALIDACIÓN se mantiene igual ---

    private fun validateFields(): Boolean {
        val date = binding.etDate.text.toString()
        val time = binding.etTime.text.toString()
        val guests = binding.etGuests.text.toString()

        if (date.isEmpty() || time.isEmpty() || guests.isEmpty()) {
            Toast.makeText(this, "Por favor, selecciona la fecha, hora y número de personas.", Toast.LENGTH_SHORT).show()
            return false
        }
        if (guests.toIntOrNull() == null || guests.toInt() <= 0) {
            Toast.makeText(this, "El número de personas debe ser un valor válido (> 0).", Toast.LENGTH_SHORT).show()
            return false
        }
        if (calendar.timeInMillis < System.currentTimeMillis()) {
            Toast.makeText(this, "No puedes reservar en el pasado.", Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }

    // ----------------------------------------------------
    // 🚨 FUNCIÓN CRÍTICA CORREGIDA: ENVÍO EN FORMATO UTC
    // ----------------------------------------------------
    private fun processReservation() {

        val guestsInt: Int
        try {
            guestsInt = binding.etGuests.text.toString().toInt()
        } catch (e: NumberFormatException) {
            Toast.makeText(this, "Error de datos: El número de invitados es incorrecto.", Toast.LENGTH_LONG).show()
            return
        }

        // 🚨 MODIFICACIÓN CLAVE: Usamos java.time para garantizar la zona horaria UTC

        // 1. Convertir el objeto Calendar (hora local del dispositivo) a un Instant (punto absoluto en el tiempo).
        val instant = calendar.toInstant()

        // 2. Formatear el Instant al estándar ISO 8601 con la etiqueta 'Z' (Zulu/UTC).
        // Este formato (YYYY-MM-DDTHH:MM:SSZ) es universal y Spring Boot lo interpretará correctamente.
        val reservationDateTimeIso: String
        try {
            val zonedDateTime = instant.atZone(ZoneId.of("UTC"))
            reservationDateTimeIso = zonedDateTime.format(DateTimeFormatter.ISO_INSTANT)
        } catch (e: Exception) {
            Log.e("ReservaAPI", "Error de conversión de zona horaria: ${e.message}", e)
            Toast.makeText(this, "Error: No se pudo formatear la hora (Zona horaria).", Toast.LENGTH_LONG).show()
            return
        }

        Log.d("ReservaUI", "Llamando al VM con Fecha/Hora ISO (FINAL Z): $reservationDateTimeIso") // Ej: 2025-12-16T19:00:00Z

        viewModel.makeReservation(
            dateIso = reservationDateTimeIso,
            guests = guestsInt,
            restaurantId = this.restaurantId,
            userId = this.firebaseUid,
            onSuccess = {
                Toast.makeText(this, "¡Reserva confirmada!", Toast.LENGTH_LONG).show()
                val intent = Intent(this, ConfirmationActivity::class.java)
                startActivity(intent)
                finish()
            },
            onError = { errorMsg ->
                Toast.makeText(this, "Fallo al crear reserva: $errorMsg", Toast.LENGTH_LONG).show()
                Log.e("ReservaAPI", "Fallo al crear: $errorMsg")
            }
        )
    }

    private fun applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}