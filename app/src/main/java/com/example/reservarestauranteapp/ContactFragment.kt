package com.example.reservarestauranteapp // Tu paquete

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class ContactFragment : Fragment() {

    // Método 1: Crear la vista visual
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_contact, container, false)
    }

    // Método 2: Cuando la vista ya está creada, cargamos el mapa
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Buscamos el fragmento del mapa que pusimos en el XML
        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment?

        // Iniciamos el mapa asíncronamente
        mapFragment?.getMapAsync { googleMap ->

            // 1. Definir coordenadas (Latitud, Longitud) - Ejemplo: Puerta del Sol, Madrid
            val ubicacionRestaurante = LatLng(40.416775, -3.703790)

            // 2. Añadir marcador rojo
            googleMap.addMarker(
                MarkerOptions()
                    .position(ubicacionRestaurante)
                    .title("Restaurante Delicioso")
                    .snippet("¡Te esperamos aquí!")
            )

            // 3. Mover la cámara a esa posición con zoom
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(ubicacionRestaurante, 15f))
        }
    }
}