// src/main/java/com/example/reservarestauranteapp/adapters/RestaurantAdapter.kt
//coge la lista de restaurantes y a cada uno les coge los datos y los convierte en algo visible para el usuario
package com.example.reservarestauranteapp.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.reservarestauranteapp.R
import com.example.reservarestauranteapp.network.models.Restaurant

class RestaurantAdapter(
    private var restaurants: List<Restaurant>,
    // Callback para manejar el clic en el botón de reserva
    private val onReserveClicked: (Restaurant) -> Unit
) : RecyclerView.Adapter<RestaurantAdapter.RestaurantViewHolder>() {

    // 1. ViewHolder: Enlaza los datos con el layout (item_restaurant.xml)
    inner class RestaurantViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // Los IDs que coinciden con item_restaurant.xml
        val tvName: TextView = itemView.findViewById(R.id.tv_item_name)
        val tvCuisine: TextView = itemView.findViewById(R.id.tv_item_cuisine)
        val tvAddress: TextView = itemView.findViewById(R.id.tv_item_address)
        val tvCapacity: TextView = itemView.findViewById(R.id.tv_item_capacity)
        val tvHours: TextView = itemView.findViewById(R.id.tv_item_hours)
        val btnReserve: Button = itemView.findViewById(R.id.btn_item_reserve)

        fun bind(restaurant: Restaurant) {
            tvName.text = restaurant.name
            tvCuisine.text = restaurant.cuisineType
            tvAddress.text = restaurant.address
            tvCapacity.text = "Capacidad: ${restaurant.capacity}"
            tvHours.text = "Horario: ${restaurant.openingHours}"

            // Define el clic del botón de reserva para iniciar el formulario
            btnReserve.setOnClickListener {
                onReserveClicked(restaurant)
            }
        }
    }

    // 2. Inflar el layout del ítem
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RestaurantViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_restaurant, parent, false)
        return RestaurantViewHolder(view)
    }

    // 3. Enlazar los datos en cada posición
    override fun onBindViewHolder(holder: RestaurantViewHolder, position: Int) {
        holder.bind(restaurants[position])
    }

    // 4. Obtener el tamaño de la lista
    override fun getItemCount(): Int = restaurants.size

    // Función que llama el ViewModel para actualizar la lista
    fun updateList(newList: List<Restaurant>) {
        restaurants = newList
        notifyDataSetChanged()
    }
}