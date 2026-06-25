package com.example.models

data class Member(
    var memberId: String = "",
    var name: String = "",
    var phone: String = "",
    var savingsBalance: Double = 0.0,
    var loanBalance: Double = 0.0
)