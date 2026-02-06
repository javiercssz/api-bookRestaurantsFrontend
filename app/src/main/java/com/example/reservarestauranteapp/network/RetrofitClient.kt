package com.example.reservarestauranteapp.network
//comunicacion con el backend
import android.util.Log
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit // 🚨 IMPORT NECESARIO PARA TIMEOUTS

object RetrofitClient {

    private const val BASE_URL = "http://10.0.2.2:8090/"

    // ----------------------------------------------------
    // INTERCEPTOR DE SEGURIDAD (MANTENIDO, PERO ANULADO)
    // ----------------------------------------------------
    private val authInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val idToken = runBlocking {
            getIdTokenBlocking()
        }

        if (idToken != null) {
            val newRequest = originalRequest.newBuilder()
                .header("Authorization", "Bearer $idToken")
                .build()
            Log.d("RetrofitClient", "Token añadido al encabezado.")
            chain.proceed(newRequest)
        } else {
            Log.w("RetrofitClient", "No se encontró token de Firebase. Enviando solicitud sin Auth.")
            chain.proceed(originalRequest)
        }
    }


    // ----------------------------------------------------
    // CLIENTE HTTP CON LOGGING Y TIMEOUTS AUMENTADOS
    // ----------------------------------------------------

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        setLevel(HttpLoggingInterceptor.Level.BODY)
    }

    // 🚨 MODIFICACIÓN CLAVE: Se añaden timeouts de 30 segundos.
    private val okHttpClient = OkHttpClient.Builder()
        //.addInterceptor(authInterceptor) // Lo ignoramos para evitar el bloqueo del hilo
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS) // Tiempo máximo para establecer la conexión
        .readTimeout(30, TimeUnit.SECONDS)    // Tiempo máximo para leer la respuesta
        .build()


    // 3. Obtiene el ID Token de Firebase usando la librería Tasks (bloqueante)
    private suspend fun getIdTokenBlocking(): String? {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            return null
        }

        return try {
            val tokenResult = Tasks.await(user.getIdToken(false))
            tokenResult.token
        } catch (e: Exception) {
            Log.e("RetrofitClient", "Error al obtener ID Token: ${e.message}", e)
            null
        }
    }


    // ----------------------------------------------------
    // INICIALIZACIÓN DE RETROFIT
    // ----------------------------------------------------

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}