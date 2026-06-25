package com.example.villagebanking.activities

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.models.Member
import com.example.models.Repayment
import com.example.villagebanking.R
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.google.firebase.database.ValueEventListener

class RepaymentActivity : AppCompatActivity() {

    private val membersList = mutableListOf<Member>()
    private var selectedMember: Member? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_repayment)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val memberAutoComplete = findViewById<AutoCompleteTextView>(R.id.memberAutoComplete)
        val loanIdEditText = findViewById<TextInputEditText>(R.id.repaymentLoanIdEditText)
        val amountEditText = findViewById<TextInputEditText>(R.id.repaymentAmountEditText)
        val saveButton = findViewById<MaterialButton>(R.id.saveRepaymentButton)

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

                val adapter = ArrayAdapter(this@RepaymentActivity, android.R.layout.simple_dropdown_item_1line, memberNames)
                memberAutoComplete.setAdapter(adapter)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@RepaymentActivity, "Failed to load members", Toast.LENGTH_SHORT).show()
            }
        })

        memberAutoComplete.setOnItemClickListener { _, _, position, _ ->
            selectedMember = membersList[position]
        }

        saveButton.setOnClickListener {
            val member = selectedMember
            if (member == null) {
                Toast.makeText(this, "Please select a member", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val loanId = loanIdEditText.text.toString().trim()
            val amountStr = amountEditText.text.toString().trim()

            if (loanId.isEmpty() || amountStr.isEmpty()) {
                Toast.makeText(this, "Enter valid repayment details", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amountPaid = amountStr.toDoubleOrNull()
            if (amountPaid == null || amountPaid <= 0) {
                Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val repaymentId = database.child("repayments").push().key ?: return@setOnClickListener

            val repayment = Repayment(
                repaymentId = repaymentId,
                loanId = loanId,
                memberId = member.memberId,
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

                    // Deduct from overall member loan balance
                    val memberRef = database.child("members").child(member.memberId)
                    memberRef.child("loanBalance").setValue(member.loanBalance - amountPaid)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Repayment Recorded Successfully", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to record repayment", Toast.LENGTH_SHORT).show()
                }
        }
    }
}