package com.example.villagebanking.activities

data class Repayment(
    var repaymentId: String = "",
    var loanId: String = "",
    var memberId: String = "",
    var amountPaid: Double = 0.0,
    var paymentDate: String = ""
)