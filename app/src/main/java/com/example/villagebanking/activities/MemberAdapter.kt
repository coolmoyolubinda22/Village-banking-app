package com.example.villagebanking.activities

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.villagebanking.R
import com.example.models.Member

class MemberAdapter(private val members: List<Member>) :
    RecyclerView.Adapter<MemberAdapter.MemberViewHolder>() {

    class MemberViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nameTextView: TextView = itemView.findViewById(R.id.memberNameTextView)
        val phoneTextView: TextView = itemView.findViewById(R.id.memberPhoneTextView)
        val balanceTextView: TextView = itemView.findViewById(R.id.memberBalanceTextView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemberViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.activity_item_member, parent, false)
        return MemberViewHolder(view)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: MemberViewHolder, position: Int) {
        val member = members[position]
        holder.nameTextView.text = member.name
        holder.phoneTextView.text = member.phone
        holder.balanceTextView.text = "Savings: K${member.savingsBalance}"
    }

    override fun getItemCount(): Int = members.size
}