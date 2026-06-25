package com.example.villagebanking.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.models.Repayment
import com.example.villagebanking.R
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RepaymentActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_repayment)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val loanIdEditText = findViewById<TextInputEditText>(R.id.repaymentLoanIdEditText)
        val memberIdEditText = findViewById<TextInputEditText>(R.id.repaymentMemberIdEditText)
        val amountEditText = findViewById<TextInputEditText>(R.id.repaymentAmountEditText)
        val saveButton = findViewById<MaterialButton>(R.id.saveRepaymentButton)

        saveButton.setOnClickListener {
            val loanId = loanIdEditText.text.toString().trim()
            val memberId = memberIdEditText.text.toString().trim()
            val amountStr = amountEditText.text.toString().trim()

            if (loanId.isEmpty() || memberId.isEmpty() || amountStr.isEmpty()) {
                Toast.makeText(this, "Enter valid repayment details", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amountPaid = amountStr.toDoubleOrNull()
            if (amountPaid == null) {
                Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val database = FirebaseDatabase.getInstance().reference
            val repaymentId = database.child("repayments").push().key ?: return@setOnClickListener

            val repayment = Repayment(
                repaymentId = repaymentId,
                loanId = loanId,
                memberId = memberId,
                amountPaid = amountPaid,
                paymentDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
            )

            database.child("repayments").child(repaymentId).setValue(repayment)
                .addOnSuccessListener {
                    val loanRef = database.child("loans").child(loanId).child("balance")

                    loanRef.get().addOnSuccessListener { snapshot ->
                        val currentBalance = snapshot.getValue(Double::class.java) ?: 0.0
                        val newBalance = currentBalance - amountPaid
                        loanRef.setValue(newBalance)
                    }

                    Toast.makeText(this, "Repayment Recorded Successfully", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to record repayment", Toast.LENGTH_SHORT).show()
                }
        }
    }
}