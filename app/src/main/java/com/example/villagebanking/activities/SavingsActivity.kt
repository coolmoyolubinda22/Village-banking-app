package com.example.villagebanking.activities

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.models.Member
import com.example.models.Savings
import com.example.villagebanking.R
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SavingsActivity : AppCompatActivity() {

    private val membersList = mutableListOf<Member>()
    private var selectedMember: Member? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_savings)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val memberAutoComplete = findViewById<AutoCompleteTextView>(R.id.memberAutoComplete)
        val amountEditText = findViewById<TextInputEditText>(R.id.amountEditText)
        val saveButton = findViewById<MaterialButton>(R.id.saveSavingsButton)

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

                val adapter = ArrayAdapter(this@SavingsActivity, android.R.layout.simple_dropdown_item_1line, memberNames)
                memberAutoComplete.setAdapter(adapter)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@SavingsActivity, "Failed to load members", Toast.LENGTH_SHORT).show()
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

            val amountStr = amountEditText.text.toString().trim()
            if (amountStr.isEmpty()) {
                Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amount = amountStr.toDoubleOrNull()
            if (amount == null || amount <= 0) {
                Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val transactionId = database.child("savings").push().key ?: return@setOnClickListener

            val savings = Savings(
                transactionId,
                member.memberId,
                amount,
                SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
            )

            // Save deposit and update balance
            database.child("savings").child(transactionId).setValue(savings)
                .addOnSuccessListener {
                    val memberRef = database.child("members").child(member.memberId)
                    memberRef.child("savingsBalance").setValue(member.savingsBalance + amount)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Savings Recorded Successfully", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                }.addOnFailureListener {
                    Toast.makeText(this, "Failed to record savings", Toast.LENGTH_SHORT).show()
                }
        }
    }
}