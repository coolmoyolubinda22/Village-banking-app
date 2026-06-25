package com.example.villagebanking.activities

data class Member(
    var memberId: String = "",
    var name: String = "",
    var phone: String = "",
    var nationalId: String = "",
    var groupId: String = "",
    var savingsBalance: Double = 0.0
)