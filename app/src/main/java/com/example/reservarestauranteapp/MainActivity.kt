package com.example.reservarestauranteapp
//Log in
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import com.example.reservarestauranteapp.databinding.ActivityMainBinding
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.AuthResult
import com.google.android.gms.tasks.Task // Necesario para Task<AuthResult>

// Esta actividad maneja el login y el registro del usuario.
class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var binding: ActivityMainBinding
    private lateinit var googleSignInClient: GoogleSignInClient

    companion object {
        private const val RC_SIGN_IN = 9001
        private const val TAG = "AUTH_FLOW"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        setupGoogleSignIn()
        setupListeners()
    }

    override fun onStart() {
        super.onStart()
        // Si activas la redirección, el código funcionará con la sesión ya cargada
    }

    // --- Configuración Inicial ---

    private fun setupGoogleSignIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)
    }

    private fun setupListeners() {
        binding.btnGoogleSignIn.setOnClickListener {
            signInWithGoogle()
        }

        binding.btnRegister.setOnClickListener {
            registerUserWithEmail()
        }

        binding.btnLogin.setOnClickListener {
            loginUserWithEmail()
        }
    }

    // --- Funciones de Autenticación con Recarga de Sesión (CORRECCIÓN) ---

    /**
     * Función auxiliar para manejar la recarga y navegación.
     * 🚨 CLAVE: Solo navegamos si la recarga es exitosa.
     */
    private fun handleSuccessfulAuth(task: Task<AuthResult>, message: String) {
        val user = auth.currentUser

        // Si el usuario existe, forzamos la recarga de la sesión
        user?.reload()?.addOnCompleteListener { reloadTask ->
            if (reloadTask.isSuccessful) {
                Log.d(TAG, "$message y recarga de sesión OK: ${user.uid}")
                Toast.makeText(baseContext, message, Toast.LENGTH_SHORT).show()
                navigateToHome() // Navegación segura
            } else {
                Log.e(TAG, "$message, pero recarga fallida.", reloadTask.exception)
                Toast.makeText(baseContext, "Fallo al cargar sesión. Inténtelo de nuevo.", Toast.LENGTH_LONG).show()
            }
        } ?: run {
            // Esto puede ocurrir si task.isSuccessful fue true, pero currentUser es nulo (caso raro)
            Log.e(TAG, "$message, pero currentUser es nulo.")
            Toast.makeText(baseContext, "Fallo de sincronización de usuario. Reintente.", Toast.LENGTH_LONG).show()
        }
    }

    // -------------------------------------------------------------------------
    // 1. Google Sign-In
    // -------------------------------------------------------------------------

    private fun signInWithGoogle() {
        Log.d(TAG, "Iniciando flujo de Google Sign-In.")
        val signInIntent = googleSignInClient.signInIntent
        startActivityForResult(signInIntent, RC_SIGN_IN)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == RC_SIGN_IN) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(ApiException::class.java)!!
                firebaseAuthWithGoogle(account.idToken!!)
            } catch (e: ApiException) {
                val errorMsg = e.message ?: "Cancelado por el usuario o error desconocido."
                Toast.makeText(baseContext, "Fallo en la autenticación con Google: $errorMsg", Toast.LENGTH_LONG).show()
                Log.e(TAG, "Google sign in failed (Code: ${e.statusCode})", e)
            }
        }
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential).addOnCompleteListener(this) { task ->
            if (task.isSuccessful) {
                // 🚨 CORRECCIÓN: Llama al manejador que fuerza la recarga
                handleSuccessfulAuth(task as Task<AuthResult>, "Inicio de sesión con Google exitoso.")
            } else {
                Log.e(TAG, "Auth de Firebase fallida.", task.exception)
                Toast.makeText(baseContext, "Autenticación de Firebase fallida. Inténtelo de nuevo.", Toast.LENGTH_LONG).show()
            }
        }
    }

    // -------------------------------------------------------------------------
    // 2. Registro con Correo/Contraseña
    // -------------------------------------------------------------------------

    private fun registerUserWithEmail() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (!validateInput(email, password)) return

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // 🚨 CORRECCIÓN: Llama al manejador que fuerza la recarga
                    handleSuccessfulAuth(task, "Registro exitoso.")
                } else {
                    Log.w(TAG, "createUserWithEmail:failure", task.exception)
                    val errorMsg = task.exception?.message ?: "Error desconocido en el registro."
                    Toast.makeText(baseContext, "Fallo en el registro: $errorMsg", Toast.LENGTH_LONG).show()
                }
            }
    }

    // -------------------------------------------------------------------------
    // 3. Login con Correo/Contraseña
    // -------------------------------------------------------------------------

    private fun loginUserWithEmail() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (!validateInput(email, password)) return

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // 🚨 CORRECCIÓN: Llama al manejador que fuerza la recarga
                    handleSuccessfulAuth(task, "Inicio de sesión exitoso.")
                } else {
                    Log.w(TAG, "signInWithEmail:failure", task.exception)
                    val errorMsg = task.exception?.message ?: "Usuario o contraseña incorrectos."
                    Toast.makeText(baseContext, "Fallo en el inicio de sesión: $errorMsg", Toast.LENGTH_LONG).show()
                }
            }
    }

    // --- Utilidades ---

    private fun validateInput(email: String, password: String): Boolean {
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Por favor, complete todos los campos.", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun navigateToHome() {
        val intent = Intent(this, HomeActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }
}