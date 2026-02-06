package com.example.reservarestauranteapp.adapters
//coge la lista de reservas y a cada uno les coge los datos y los convierte en algo visible para el usuario
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.reservarestauranteapp.R
import com.example.reservarestauranteapp.network.models.Reservation
import java.text.SimpleDateFormat
import java.util.Locale

class MyReservationsAdapter(
    private var reservations: List<Reservation>,
    private val onCancelClicked: (Reservation) -> Unit
) : RecyclerView.Adapter<MyReservationsAdapter.ReservationViewHolder>() {

    inner class ReservationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val tvRestaurantName: TextView = itemView.findViewById(R.id.tv_reservation_restaurant_name)
        val tvDateTime: TextView = itemView.findViewById(R.id.tv_reservation_datetime)
        val tvGuests: TextView = itemView.findViewById(R.id.tv_reservation_guests)
        val btnCancel: Button = itemView.findViewById(R.id.btn_cancel_reservation)

        // Formateador para mostrar la hora legiblemente
        private val displayFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

        fun bind(reservation: Reservation) {

            // 🚨 CORRECCIÓN CLAVE: Usamos el campo restaurantName para la interfaz
            tvRestaurantName.text = reservation.restaurantName

            // Intentamos parsear la fecha ISO para mostrarla legible
            try {
                // Si Spring Boot garantiza 'YYYY-MM-DDTHH:MM:SS', este formato es correcto.
                // Si incluye milisegundos '.sss' hay que añadirlo al formato: "yyyy-MM-dd'T'HH:mm:ss.SSS"
                val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
                val date = isoFormat.parse(reservation.reservationDateTime)
                tvDateTime.text = "Fecha/Hora: ${displayFormat.format(date)}"
            } catch (e: Exception) {
                // En caso de fallo de formato, mostramos el dato crudo
                tvDateTime.text = "Fecha no válida: ${reservation.reservationDateTime}"
            }

            tvGuests.text = "Personas: ${reservation.numberOfGuests}"

            btnCancel.setOnClickListener {
                onCancelClicked(reservation)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReservationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_reservation_card, parent, false)
        return ReservationViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReservationViewHolder, position: Int) {
        holder.bind(reservations[position])
    }

    override fun getItemCount(): Int = reservations.size

    fun updateList(newList: List<Reservation>) {
        reservations = newList
        notifyDataSetChanged()
    }
}