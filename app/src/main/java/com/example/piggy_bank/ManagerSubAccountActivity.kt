package com.example.piggy_bank

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import java.util.Calendar

class ManagerSubAccountActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private var childUserId: Int = -1
    private var currentMonth: Int = Calendar.getInstance().get(Calendar.MONTH) + 1
    private var currentYear: Int  = Calendar.getInstance().get(Calendar.YEAR)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_sub_account)

        db = DatabaseHelper(this)

        // Ánh xạ view
        val btnBack       = findViewById<ImageView>(R.id.btnBackSub)
        val edtName       = findViewById<EditText>(R.id.edtSubName)
        val edtPass       = findViewById<EditText>(R.id.edtSubPass)
        val btnConfirm    = findViewById<AppCompatButton>(R.id.btnConfirmSub)
        val layoutSummary = findViewById<LinearLayout>(R.id.layoutSummary)
        val tvMonth       = findViewById<TextView>(R.id.tvMonthSub)
        val tvIncome      = findViewById<TextView>(R.id.tvSubIncome)
        val tvExpense     = findViewById<TextView>(R.id.tvSubExpense)
        val tvNet         = findViewById<TextView>(R.id.tvSubNet)
        val btnPrev       = findViewById<ImageButton>(R.id.btnPrevMonthSub)
        val btnNext       = findViewById<ImageButton>(R.id.btnNextMonthSub)
        val lvHistory     = findViewById<ListView>(R.id.lvSubTransactions)


        btnBack.setOnClickListener { finish() }


        btnConfirm.setOnClickListener {
            val username = edtName.text.toString().trim()
            val password = edtPass.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }


            val userId = db.loginChild(
                username = username,
                password = password,
                parentId = SessionManager.currentUserId
            )

            if (userId == -1) {
                Toast.makeText(this, "Tên hoặc mật khẩu không đúng!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }


            childUserId = userId
            layoutSummary.visibility = View.VISIBLE
            updateSummary(tvMonth, tvIncome, tvExpense, tvNet)
            loadHistory(lvHistory)
        }


        btnPrev.setOnClickListener {
            if (currentMonth == 1) { currentMonth = 12; currentYear-- }
            else currentMonth--
            updateSummary(tvMonth, tvIncome, tvExpense, tvNet)
            loadHistory(lvHistory)
        }


        btnNext.setOnClickListener {
            if (currentMonth == 12) { currentMonth = 1; currentYear++ }
            else currentMonth++
            updateSummary(tvMonth, tvIncome, tvExpense, tvNet)
            loadHistory(lvHistory)
        }
    }


    private fun updateSummary(
        tvMonth: TextView,
        tvIncome: TextView,
        tvExpense: TextView,
        tvNet: TextView
    ) {
        tvMonth.text = "Tháng $currentMonth/$currentYear"

        val income  = db.getTotalIncomeByMonth(childUserId, currentMonth, currentYear)
        val expense = db.getTotalExpenseByMonth(childUserId, currentMonth, currentYear)
        val net     = income - expense

        tvIncome.text  = "+%,.0fđ".format(income)
        tvExpense.text = "-%,.0fđ".format(expense)
        tvNet.text     = "%,.0fđ".format(net)
    }


    private fun loadHistory(lvHistory: ListView) {
        val transactions = db.getTransactionsByMonth(
            userId = childUserId,
            type   = 0, // Lấy cả thu lẫn chi
            month  = currentMonth,
            year   = currentYear
        )

        if (transactions.isEmpty()) {
            lvHistory.visibility = View.GONE
            return
        }

        lvHistory.visibility = View.VISIBLE

        val adapter = object : android.widget.ArrayAdapter<String>(
            this,
            android.R.layout.simple_list_item_2,
            android.R.id.text1,
            transactions.map { it.first }
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                val item = transactions[position]
                view.findViewById<TextView>(android.R.id.text1).text = item.first
                view.findViewById<TextView>(android.R.id.text2).text =
                    "%,.0fđ".format(item.second)
                return view
            }
        }
        lvHistory.adapter = adapter
    }
}