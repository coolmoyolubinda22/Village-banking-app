package com.example.villagebanking.activities

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.villagebanking.R
import com.example.models.Member
import com.google.android.material.appbar.MaterialToolbar
import com.google.firebase.database.*

class MemberListActivity : AppCompatActivity() {

    private val members = ArrayList<Member>()
    private lateinit var adapter: MemberAdapter
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_member_list)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        val recyclerView = findViewById<RecyclerView>(R.id.membersRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = MemberAdapter(members)
        recyclerView.adapter = adapter

        database = FirebaseDatabase.getInstance().reference.child("members")

        database.addValueEventListener(object : ValueEventListener {
            @SuppressLint("NotifyDataSetChanged")
            override fun onDataChange(snapshot: DataSnapshot) {
                members.clear()

                for (memberSnapshot in snapshot.children) {
                    val member = memberSnapshot.getValue(Member::class.java)
                    if (member != null) {
                        members.add(member)
                    }
                }

                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}