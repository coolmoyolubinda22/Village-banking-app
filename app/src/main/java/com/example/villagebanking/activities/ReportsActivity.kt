package com.example.villagebanking.activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.models.Member
import com.example.models.Savings
import com.example.models.Loan
import com.example.villagebanking.R
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.io.OutputStreamWriter

class ReportsActivity : AppCompatActivity() {

    private lateinit var totalMembersText: TextView
    private lateinit var totalSavingsText: TextView
    private lateinit var totalLoansText: TextView
    
    private val membersList = mutableListOf<Member>()
    private val savingsList = mutableListOf<Savings>()
    private val loansList = mutableListOf<Loan>()

    private val createDocumentLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        uri?.let { exportDataToCsv(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reports)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        totalMembersText = findViewById(R.id.totalMembersText)
        totalSavingsText = findViewById(R.id.totalSavingsText)
        totalLoansText = findViewById(R.id.totalLoansText)

        findViewById<MaterialButton>(R.id.exportExcelButton).setOnClickListener {
            createDocumentLauncher.launch("VillageBanking_Report_${System.currentTimeMillis()}.csv")
        }

        fetchData()
    }

    private fun fetchData() {
        val database = FirebaseDatabase.getInstance().reference

        // Fetch Members
        database.child("members").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                membersList.clear()
                var totalSavings = 0.0
                for (child in snapshot.children) {
                    val member = child.getValue(Member::class.java)
                    member?.let { 
                        membersList.add(it)
                        totalSavings += it.savingsBalance
                    }
                }
                totalMembersText.text = membersList.size.toString()
                totalSavingsText.text = "$${String.format("%.2f", totalSavings)}"
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        // Fetch Loans
        database.child("loans").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                loansList.clear()
                var totalOwed = 0.0
                for (child in snapshot.children) {
                    val loan = child.getValue(Loan::class.java)
                    loan?.let { 
                        loansList.add(it)
                        totalOwed += it.balance
                    }
                }
                totalLoansText.text = "$${String.format("%.2f", totalOwed)}"
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        // Fetch Savings for Detailed Report
        database.child("savings").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                savingsList.clear()
                for (child in snapshot.children) {
                    val saving = child.getValue(Savings::class.java)
                    saving?.let { savingsList.add(it) }
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun exportDataToCsv(uri: Uri) {
        try {
            contentResolver.openOutputStream(uri)?.use { outputStream ->
                OutputStreamWriter(outputStream).use { writer ->
                    // Write Members Header
                    writer.write("MEMBERS REPORT\n")
                    writer.write("ID,Name,Phone,Balance\n")
                    for (m in membersList) {
                        writer.write("${m.memberId},${m.name},${m.phone},${m.savingsBalance}\n")
                    }
                    
                    writer.write("\nSAVINGS TRANSACTIONS\n")
                    writer.write("TransactionID,MemberID,Amount,Date\n")
                    for (s in savingsList) {
                        writer.write("${s.transactionId},${s.memberId},${s.amount},${s.date}\n")
                    }

                    writer.write("\nLOANS REPORT\n")
                    writer.write("LoanID,MemberID,Amount,Interest,Balance\n")
                    for (l in loansList) {
                        writer.write("${l.loanId},${l.memberId},${l.amount},${l.interest},${l.balance}\n")
                    }
                    
                    writer.flush()
                }
            }
            Toast.makeText(this, "Report Exported Successfully", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to export: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}