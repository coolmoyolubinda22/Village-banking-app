package com.example.villagebanking.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.villagebanking.R
import com.example.models.Member
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.database.FirebaseDatabase

class AddMemberActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_member)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val nameEditText = findViewById<TextInputEditText>(R.id.nameEditText)
        val phoneEditText = findViewById<TextInputEditText>(R.id.phoneEditText)
        val saveButton = findViewById<MaterialButton>(R.id.saveButton)

        saveButton.setOnClickListener {
            val name = nameEditText.text.toString().trim()
            val phone = phoneEditText.text.toString().trim()

            if (name.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "Please enter name and phone", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val database = FirebaseDatabase.getInstance().reference
            val memberId = database.child("members").push().key ?: return@setOnClickListener

            val member = Member(
                memberId,
                name,
                phone,
                0.0
            )

            database.child("members").child(memberId).setValue(member)
                .addOnSuccessListener {
                    Toast.makeText(this, "Member Added successfully", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to add member", Toast.LENGTH_SHORT).show()
                }
        }
    }
}