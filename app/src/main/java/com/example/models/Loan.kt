package com.example.models

data class Loan(

    var loanId: String = "",
    var memberId: String = "",
    var amount: Double = 0.0,
    var interest: Double = 0.0,
    var balance: Double = 0.0

)