package com.example.piggy_bank

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Calendar
import android.widget.CalendarView

class HomeActivity : AppCompatActivity() {
    var selectedDate = System.currentTimeMillis()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnAddExpense = findViewById<LinearLayout>(R.id.btnAddExpense)
        val btnAccount = findViewById<LinearLayout>(R.id.btnAccount)
        val btnSummary = findViewById<LinearLayout>(R.id.btnSummary)


        btnAddExpense.setOnClickListener {
            val intent = Intent(this, AddExpenseActivity::class.java)
            startActivity(intent)
        }


        btnSummary.setOnClickListener {
            val intent = Intent(this, StatsActivity::class.java)
            startActivity(intent)
        }

        btnAccount.setOnClickListener {
            val intent = Intent( this, AccountActivity::class.java )
            startActivity(intent)
        }


        val calendarView = findViewById<CalendarView>(R.id.calendarView)
        //Bộ nhớ xử lý ngày
        val calendar = java.util.Calendar.getInstance()

        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->

            calendar.set(year, month, dayOfMonth)

            selectedDate = calendar.timeInMillis

            updateUI()
        }

    }
    override fun onResume() {
        super.onResume()
        if (!DataManager.isLoggedIn) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }
        updateUI()
    }
    fun updateUI() {
        val tvTotalExpense = findViewById<TextView>(R.id.tvTotalExpense)
        val tvTotalIncome  = findViewById<TextView>(R.id.tvTotalIncome)
        val tvTotalNet     = findViewById<TextView>(R.id.tvTotalNet)

        tvTotalExpense.text = "%,d".format(DataManager.totalExpenseByDate(selectedDate))
        tvTotalIncome.text  = "%,d".format(DataManager.totalIncomeByDate(selectedDate))
        tvTotalNet.text     = "%,d".format(DataManager.totalNetByDate(selectedDate))
    }

}