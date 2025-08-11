package com.example.investchartapp.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.investchartapp.R
import com.example.investchartapp.ui.MainActivity
import com.google.android.gms.auth.api.identity.GetSignInIntentRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        val credential = Identity.getSignInClient(this).getSignInCredentialFromIntent(result.data)
        val idToken = credential.googleIdToken

        if (idToken != null) {
            firebaseAuthWithGoogle(idToken)
        } else {
            Toast.makeText(this, "Google Sign-In failed", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        findViewById<Button>(R.id.sign_in).setOnClickListener {
            val email = findViewById<EditText>(R.id.email).text.toString()
            val password = findViewById<EditText>(R.id.password).text.toString()

            if (email.isBlank() || password.isBlank()) {
                Toast.makeText(this, "Email or password is empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, password).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    startMainActivity()
                } else {
                    val errorMessage = task.exception?.localizedMessage ?: "Unknown error"
                    Toast.makeText(this, "Sign in failed: $errorMessage", Toast.LENGTH_SHORT).show()
                }
            }
        }

        findViewById<Button>(R.id.sign_up).setOnClickListener {
            val email = findViewById<EditText>(R.id.email).text.toString()
            val password = findViewById<EditText>(R.id.password).text.toString()

            if (email.isBlank() || password.isBlank()) {
                Toast.makeText(this, "Email or password is empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    startMainActivity()
                } else {
                    val errorMessage = task.exception?.localizedMessage ?: "Unknown error"
                    Toast.makeText(this, "Sign up failed: $errorMessage", Toast.LENGTH_SHORT).show()
                }
            }
        }

        findViewById<Button>(R.id.google_sign_in).setOnClickListener {
            val request = GetSignInIntentRequest.builder()
                .setServerClientId(getString(R.string.default_web_client_id)).build()

            Identity.getSignInClient(this).getSignInIntent(request).addOnSuccessListener { result ->
                val intentSenderRequest =
                    IntentSenderRequest.Builder(result.intentSender).build()
                googleSignInLauncher.launch(intentSenderRequest)
            }.addOnFailureListener {
                Toast.makeText(
                    this,
                    "Google Sign-In Intent failed: ${it.localizedMessage}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                startMainActivity()
            } else {
                val errorMessage = task.exception?.localizedMessage ?: "Unknown error"
                Toast.makeText(this, "Firebase sign in failed: $errorMessage", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }

    private fun startMainActivity() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
