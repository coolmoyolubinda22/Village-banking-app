package com.example.villagebanking.activities

data class Savings(
    var transactionId: String = "",
    var memberId: String = "",
    var amount: Double = 0.0,
    var date: String = ""
)