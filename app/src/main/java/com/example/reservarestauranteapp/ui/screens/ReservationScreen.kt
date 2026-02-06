package com.example.reservarestauranteapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reservarestauranteapp.ui.components.ReservationInputs // Tu componente de fecha
import com.example.reservarestauranteapp.viewmodels.ReservationViewModel

@Composable
fun ReservationScreen(
    restaurantId: Long, // ID del restaurante que viene de la pantalla anterior
    userId: String      // ID del usuario autenticado (Firebase UID)
) {
    val context = LocalContext.current
    val viewModel: ReservationViewModel = viewModel() // Instancia automática del ViewModel

    // Estados del formulario
    var fechaSeleccionada by remember { mutableStateOf("") }
    var numPersonasStr by remember { mutableStateOf("2") } // Por defecto 2 personas
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "Confirmar Reserva",
            style = MaterialTheme.typography.headlineMedium
        )

        // 1. TU COMPONENTE DE FECHA Y HORA (El que arreglamos antes)
        ReservationInputs(
            onDateTimeSelected = { isoString ->
                fechaSeleccionada = isoString // Guardamos "2025-12-30T20:30:00"
            }
        )

        // 2. CAMPO PARA NÚMERO DE PERSONAS
        OutlinedTextField(
            value = numPersonasStr,
            onValueChange = { numPersonasStr = it },
            label = { Text("Número de personas") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 3. BOTÓN DE CONFIRMAR
        Button(
            onClick = {
                val personas = numPersonasStr.toIntOrNull() ?: 1

                if (fechaSeleccionada.isNotEmpty()) {
                    isLoading = true

                    viewModel.makeReservation(
                        dateIso = fechaSeleccionada,
                        guests = personas,
                        restaurantId = restaurantId,
                        userId = userId,
                        onSuccess = {
                            isLoading = false
                            Toast.makeText(context, "¡Reserva Creada con Éxito!", Toast.LENGTH_LONG).show()
                            // Aquí podrías navegar atrás o a "Mis Reservas"
                        },
                        onError = { errorMsg ->
                            isLoading = false
                            Toast.makeText(context, "Error: $errorMsg", Toast.LENGTH_LONG).show()
                        }
                    )
                } else {
                    Toast.makeText(context, "Por favor selecciona fecha y hora", Toast.LENGTH_SHORT).show()
                }
            },
            enabled = !isLoading, // Desactivar botón mientras carga
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
            } else {
                Text("FINALIZAR RESERVA")
            }
        }
    }
}