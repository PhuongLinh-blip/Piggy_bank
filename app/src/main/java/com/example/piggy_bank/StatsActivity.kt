package com.example.piggy_bank

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class StatsActivity : AppCompatActivity() {
    private lateinit var statsFragment: StatsFragment

    private lateinit var tvTotalIncome: TextView
    private lateinit var tvTotalExpenseMain: TextView
    private lateinit var tvMonthYear: TextView

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_stats)


        val btnBackHome = findViewById<ImageView>(R.id.btnBackHome)
        btnBackHome.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
        }

        tvTotalIncome = findViewById(R.id.tvTotalIncome)
        tvTotalExpenseMain = findViewById(R.id.tvTotalExpenseMain)
        tvMonthYear = findViewById(R.id.tvMonthYear)


        statsFragment = StatsFragment()
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, statsFragment)
            .commit()

        findViewById<Button>(R.id.btnWeek).setOnClickListener {
            statsFragment.showIncome()
        }
        findViewById<Button>(R.id.btnMonth).setOnClickListener {
            statsFragment.showExpense()
        }

        findViewById<ImageButton>(R.id.btnPrevMonth).setOnClickListener {
            statsFragment.prevMonth()
        }
        findViewById<ImageButton>(R.id.btnNextMonth).setOnClickListener {
            statsFragment.nextMonth()
        }
    }

    //Fragment gọi hàm này để cập nhật số tiền lên Activity
    fun updateTotals(income: Long, expense: Long) {
        tvTotalIncome.text = "%,dđ".format(income)
        tvTotalExpenseMain.text = "%,dđ".format(expense)
    }
    // Fragment gọi hàm này để cập nhật label tháng
    fun updateMonthLabel(label: String) {
        tvMonthYear.text = label
    }
}