package com.example.villagebanking.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.villagebanking.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()

        val nameEditText = findViewById<TextInputEditText>(R.id.fullNameEditText)
        val emailEditText = findViewById<TextInputEditText>(R.id.registerEmailEditText)
        val passwordEditText = findViewById<TextInputEditText>(R.id.registerPasswordEditText)
        val registerButton = findViewById<MaterialButton>(R.id.registerButton)
        val backToLoginButton = findViewById<MaterialButton>(R.id.backToLoginButton)

        registerButton.setOnClickListener {
            val name = nameEditText.text.toString().trim()
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    val userId = auth.currentUser?.uid ?: ""

                    val user = mapOf(
                        "fullName" to name,
                        "email" to email,
                        "role" to "Administrator"
                    )

                    FirebaseDatabase.getInstance().reference
                        .child("users")
                        .child(userId)
                        .setValue(user)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Account Created Successfully", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this, LoginActivity::class.java))
                            finish()
                        }
                }
                .addOnFailureListener {
                    Toast.makeText(this, it.message, Toast.LENGTH_LONG).show()
                }
        }

        backToLoginButton.setOnClickListener {
            finish()
        }
    }
}