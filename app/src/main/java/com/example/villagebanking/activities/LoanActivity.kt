package com.example.villagebanking.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.models.Loan
import com.example.villagebanking.R
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.database.FirebaseDatabase

class LoanActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_loan)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val memberIdEditText = findViewById<TextInputEditText>(R.id.loanMemberIdEditText)
        val amountEditText = findViewById<TextInputEditText>(R.id.loanAmountEditText)
        val interestEditText = findViewById<TextInputEditText>(R.id.interestEditText)
        val saveLoanButton = findViewById<MaterialButton>(R.id.saveLoanButton)

        saveLoanButton.setOnClickListener {
            val memberId = memberIdEditText.text.toString().trim()
            val amountStr = amountEditText.text.toString().trim()
            val interestStr = interestEditText.text.toString().trim()

            if (memberId.isEmpty() || amountStr.isEmpty() || interestStr.isEmpty()) {
                Toast.makeText(this, "Enter valid loan details", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amount = amountStr.toDoubleOrNull()
            val interest = interestStr.toDoubleOrNull()

            if (amount == null || interest == null) {
                Toast.makeText(this, "Invalid numbers", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val database = FirebaseDatabase.getInstance().reference
            val loanId = database.child("loans").push().key ?: return@setOnClickListener

            val totalBalance = amount + (amount * interest / 100)

            val loan = Loan(
                loanId = loanId,
                memberId = memberId,
                amount = amount,
                interest = interest,
                balance = totalBalance
            )

            database.child("loans").child(loanId).setValue(loan)
                .addOnSuccessListener {
                    Toast.makeText(this, "Loan Disbursed Successfully", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to save loan", Toast.LENGTH_SHORT).show()
                }
        }
    }
}