package com.example.villagebanking.activities

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.models.Loan
import com.example.models.Member
import com.example.villagebanking.R
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class LoanActivity : AppCompatActivity() {

    private val membersList = mutableListOf<Member>()
    private var selectedMember: Member? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_loan)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val memberAutoComplete = findViewById<AutoCompleteTextView>(R.id.memberAutoComplete)
        val amountEditText = findViewById<TextInputEditText>(R.id.loanAmountEditText)
        val interestEditText = findViewById<TextInputEditText>(R.id.interestEditText)
        val saveLoanButton = findViewById<MaterialButton>(R.id.saveLoanButton)

        val database = FirebaseDatabase.getInstance().reference

        // Load members list for dropdown selection
        database.child("members").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                membersList.clear()
                val memberNames = mutableListOf<String>()

                for (child in snapshot.children) {
                    val member = child.getValue(Member::class.java)
                    member?.let {
                        membersList.add(it)
                        memberNames.add("${it.name} (${it.phone})")
                    }
                }

                val adapter = ArrayAdapter(this@LoanActivity, android.R.layout.simple_dropdown_item_1line, memberNames)
                memberAutoComplete.setAdapter(adapter)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@LoanActivity, "Failed to load members", Toast.LENGTH_SHORT).show()
            }
        })

        memberAutoComplete.setOnItemClickListener { _, _, position, _ ->
            selectedMember = membersList[position]
        }

        saveLoanButton.setOnClickListener {
            val member = selectedMember
            if (member == null) {
                Toast.makeText(this, "Please select a member", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amountStr = amountEditText.text.toString().trim()
            val interestStr = interestEditText.text.toString().trim()

            if (amountStr.isEmpty() || interestStr.isEmpty()) {
                Toast.makeText(this, "Enter valid loan details", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amount = amountStr.toDoubleOrNull()
            val interest = interestStr.toDoubleOrNull()

            if (amount == null || interest == null || amount <= 0) {
                Toast.makeText(this, "Invalid numbers", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val loanId = database.child("loans").push().key ?: return@setOnClickListener
            val totalBalance = amount + (amount * interest / 100)

            val loan = Loan(
                loanId = loanId,
                memberId = member.memberId,
                amount = amount,
                interest = interest,
                balance = totalBalance
            )

            // Save Loan Record and update Member Loan Balance
            database.child("loans").child(loanId).setValue(loan)
                .addOnSuccessListener {
                    database.child("members").child(member.memberId).child("loanBalance")
                        .setValue(member.loanBalance + totalBalance)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Loan Disbursed Successfully", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to save loan", Toast.LENGTH_SHORT).show()
                }
        }
    }
}