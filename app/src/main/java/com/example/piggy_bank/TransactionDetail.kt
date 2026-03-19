package com.example.piggy_bank

data class TransactionDetail(
    val transId: Int,
    val catName: String,
    val note: String,
    val amount: Double,
    val type: Int
)