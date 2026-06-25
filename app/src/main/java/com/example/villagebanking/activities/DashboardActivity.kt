package com.example.villagebanking.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.villagebanking.R
import com.google.android.material.card.MaterialCardView

class DashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        findViewById<MaterialCardView>(R.id.addMemberCard).setOnClickListener {
            startActivity(Intent(this, AddMemberActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.savingsCard).setOnClickListener {
            startActivity(Intent(this, SavingsActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.loanCard).setOnClickListener {
            startActivity(Intent(this, LoanActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.reportsCard).setOnClickListener {
            startActivity(Intent(this, ReportsActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.memberListCard).setOnClickListener {
            startActivity(Intent(this, MemberListActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.repaymentCard).setOnClickListener {
            startActivity(Intent(this, RepaymentActivity::class.java))
        }
    }
}