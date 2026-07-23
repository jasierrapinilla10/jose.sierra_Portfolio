package com.nexo.app

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var btnTogglePassword: ImageButton
    private lateinit var tvForgotPassword: TextView
    private lateinit var tvRegister: TextView
    private var isPasswordVisible = false
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var googleSignInClient: GoogleSignInClient

    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            firebaseAuthWithGoogle(account.idToken!!)
        } catch (e: ApiException) {
            Toast.makeText(this, "Error con Google: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        btnTogglePassword = findViewById(R.id.btnTogglePassword)
        tvForgotPassword = findViewById(R.id.tvForgotPassword)
        tvRegister = findViewById(R.id.tvRegister)

        btnTogglePassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                etPassword.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            } else {
                etPassword.inputType = InputType.TYPE_CLASS_TEXT or
                        InputType.TYPE_TEXT_VARIATION_PASSWORD
            }
            etPassword.setSelection(etPassword.text.length)
        }

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
            val passwordRegex = Regex("^(?=.*[A-Z])(?=.*[!@#\$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]).{6,}$")

            when {
                email.isEmpty() -> {
                    etEmail.error = "Ingresa tu correo"
                    Toast.makeText(this, "El correo no puede estar vacío", Toast.LENGTH_SHORT).show()
                }
                !emailRegex.matches(email) -> {
                    etEmail.error = "Formato de correo inválido"
                    Toast.makeText(this, "Ingresa un correo válido", Toast.LENGTH_SHORT).show()
                }
                password.isEmpty() -> {
                    etPassword.error = "Ingresa tu contraseña"
                    Toast.makeText(this, "La contraseña no puede estar vacía", Toast.LENGTH_SHORT).show()
                }
                !passwordRegex.matches(password) -> {
                    etPassword.error = "Debe tener al menos 1 mayúscula y 1 símbolo"
                    Toast.makeText(this, "La contraseña debe tener al menos 1 mayúscula y 1 símbolo", Toast.LENGTH_LONG).show()
                }
                else -> {
                    btnLogin.isEnabled = false
                    btnLogin.text = "Iniciando sesión..."
                    auth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                verificarRolEnFirestore(email)
                            } else {
                                btnLogin.isEnabled = true
                                btnLogin.text = "Iniciar sesión"
                                Toast.makeText(
                                    this,
                                    "Error: correo o contraseña incorrectos",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                }
            }
        }

        tvForgotPassword.setOnClickListener {
            Toast.makeText(this, "Función en desarrollo", Toast.LENGTH_SHORT).show()
        }

        tvRegister.setOnClickListener {
            Toast.makeText(this, "Función en desarrollo", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnGoogle).setOnClickListener {
            signInWithGoogle()
        }
    }

    private fun verificarRolEnFirestore(email: String) {
        db.collection("admins")
            .whereEqualTo("correo", email)
            .get()
            .addOnSuccessListener { adminDocs ->
                if (!adminDocs.isEmpty) {
                    Toast.makeText(this, "Bienvenido, Administrador", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, AdminHomeActivity::class.java)
                    intent.putExtra("email", email)
                    startActivity(intent)
                    finish()
                } else {
                    db.collection("users")
                        .whereEqualTo("correo", email)
                        .get()
                        .addOnSuccessListener { userDocs ->
                            btnLogin.isEnabled = true
                            btnLogin.text = "Iniciar sesión"
                            if (!userDocs.isEmpty) {
                                val nombre = userDocs.documents[0].getString("nombre") ?: email
                                Toast.makeText(this, "Bienvenido, $nombre", Toast.LENGTH_SHORT).show()
                                val intent = Intent(this, ResidenteHomeActivity::class.java)
                                intent.putExtra("email", email)
                                startActivity(intent)
                                finish()
                            } else {
                                Toast.makeText(
                                    this,
                                    "Usuario no encontrado. Verifica tu cuenta.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                        .addOnFailureListener {
                            btnLogin.isEnabled = true
                            btnLogin.text = "Iniciar sesión"
                            Toast.makeText(this, "Error al verificar usuario", Toast.LENGTH_SHORT).show()
                        }
                }
            }
            .addOnFailureListener {
                btnLogin.isEnabled = true
                btnLogin.text = "Iniciar sesión"
                Toast.makeText(this, "Error al verificar rol", Toast.LENGTH_SHORT).show()
            }
    }

    private fun signInWithGoogle() {
        val signInIntent = googleSignInClient.signInIntent
        googleSignInLauncher.launch(signInIntent)
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val email = auth.currentUser?.email ?: ""
                    verificarRolEnFirestore(email)
                } else {
                    Toast.makeText(this, "Error de autenticación", Toast.LENGTH_SHORT).show()
                }
            }
    }
}