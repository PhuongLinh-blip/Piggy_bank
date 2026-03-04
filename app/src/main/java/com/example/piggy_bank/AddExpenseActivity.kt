package com.example.piggy_bank

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.commit

class AddExpenseActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_expense)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val tabExpense = findViewById<TextView>(R.id.tabExpense)
        val tabIncome = findViewById<TextView>(R.id.tabIncome)

        btnBack.setOnClickListener {
            finish()
        }

        if (savedInstanceState == null) {
            supportFragmentManager.commit {
                replace(R.id.fragmentContainer, ExpenseFragment())
            }
        }
        tabExpense.setOnClickListener {
            supportFragmentManager.commit {
                replace(R.id.fragmentContainer, ExpenseFragment())
            }
        }

        tabIncome.setOnClickListener {
            supportFragmentManager.commit {
                replace(R.id.fragmentContainer, IncomeFragment())
            }
        }
    }
}


