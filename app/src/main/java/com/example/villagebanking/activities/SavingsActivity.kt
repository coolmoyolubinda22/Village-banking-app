package com.example.villagebanking.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.models.Savings
import com.example.villagebanking.R
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SavingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_savings)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val memberIdEditText = findViewById<TextInputEditText>(R.id.memberIdEditText)
        val amountEditText = findViewById<TextInputEditText>(R.id.amountEditText)
        val saveButton = findViewById<MaterialButton>(R.id.saveSavingsButton)

        saveButton.setOnClickListener {
            val memberId = memberIdEditText.text.toString().trim()
            val amountStr = amountEditText.text.toString().trim()

            if (memberId.isEmpty() || amountStr.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amount = amountStr.toDoubleOrNull()
            if (amount == null) {
                Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val database = FirebaseDatabase.getInstance().reference
            val transactionId = database.child("savings").push().key ?: return@setOnClickListener

            val savings = Savings(
                transactionId,
                memberId,
                amount,
                SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
            )

            // Update both savings record and member's balance
            database.child("savings").child(transactionId).setValue(savings)
                .addOnSuccessListener {
                    updateMemberBalance(memberId, amount)
                }.addOnFailureListener {
                    Toast.makeText(this, "Failed to record savings", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun updateMemberBalance(memberId: String, amount: Double) {
        val memberRef = FirebaseDatabase.getInstance().reference.child("members").child(memberId)
        memberRef.get().addOnSuccessListener { snapshot ->
            val currentBalance = snapshot.child("savingsBalance").getValue(Double::class.java) ?: 0.0
            memberRef.child("savingsBalance").setValue(currentBalance + amount)
                .addOnSuccessListener {
                    Toast.makeText(this, "Savings Recorded Successfully", Toast.LENGTH_SHORT).show()
                    finish()
                }
        }
    }
}