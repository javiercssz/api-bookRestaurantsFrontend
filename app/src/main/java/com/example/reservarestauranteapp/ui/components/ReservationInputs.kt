package com.example.reservarestauranteapp.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.DatePicker
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun ReservationInputs(
    onDateTimeSelected: (String) -> Unit
) {
    val context = LocalContext.current

    // Variables de estado para mostrar texto en las cajas
    var selectedDateStr by remember { mutableStateOf("") }
    var selectedTimeStr by remember { mutableStateOf("") }

    // Usamos 'Calendar' que funciona en todas las versiones de Android
    val dateCalendar = remember { Calendar.getInstance() }
    val timeCalendar = remember { Calendar.getInstance() }

    // Formateadores compatibles (Clásicos)
    val displayDateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val displayTimeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    // Este es el formato que pide tu Backend: 2025-12-30T20:30:00
    val apiFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())

    // Función para combinar fecha + hora y enviar
    fun trySubmit() {
        if (selectedDateStr.isNotEmpty() && selectedTimeStr.isNotEmpty()) {
            val finalCalendar = Calendar.getInstance()
            finalCalendar.set(
                dateCalendar.get(Calendar.YEAR),
                dateCalendar.get(Calendar.MONTH),
                dateCalendar.get(Calendar.DAY_OF_MONTH),
                timeCalendar.get(Calendar.HOUR_OF_DAY),
                timeCalendar.get(Calendar.MINUTE),
                0 // Segundos a 0
            )
            // Enviamos el string final
            onDateTimeSelected(apiFormat.format(finalCalendar.time))
        }
    }

    // --- CONFIGURACIÓN DEL CALENDARIO ---
    val datePickerDialog = DatePickerDialog(
        context,
        { _: DatePicker, year: Int, month: Int, day: Int ->
            dateCalendar.set(year, month, day)
            selectedDateStr = displayDateFormat.format(dateCalendar.time)
            trySubmit()
        },
        dateCalendar.get(Calendar.YEAR),
        dateCalendar.get(Calendar.MONTH),
        dateCalendar.get(Calendar.DAY_OF_MONTH)
    )

    // --- CONFIGURACIÓN DEL RELOJ ---
    val timePickerDialog = TimePickerDialog(
        context,
        { _, hour, minute ->
            timeCalendar.set(Calendar.HOUR_OF_DAY, hour)
            timeCalendar.set(Calendar.MINUTE, minute)
            selectedTimeStr = displayTimeFormat.format(timeCalendar.time)
            trySubmit()
        },
        timeCalendar.get(Calendar.HOUR_OF_DAY),
        timeCalendar.get(Calendar.MINUTE),
        true // true = formato 24 horas
    )

    // --- PANTALLA ---
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Campo Fecha
        OutlinedTextField(
            value = selectedDateStr,
            onValueChange = { },
            label = { Text("Fecha") },
            placeholder = { Text("Selecciona día") },
            trailingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { datePickerDialog.show() },
            enabled = false
        )

        // Campo Hora
        OutlinedTextField(
            value = selectedTimeStr,
            onValueChange = { },
            label = { Text("Hora") },
            placeholder = { Text("Selecciona hora") },
            trailingIcon = { Icon(Icons.Default.AccessTime, contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { timePickerDialog.show() },
            enabled = false
        )
    }
}