package com.example.piggy_bank

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import java.util.*

class SpendingLimitActivity : AppCompatActivity() {
    private lateinit var db: DatabaseHelper
    private var selectedMonth: Int = 0
    private var selectedYear: Int = 0
    private lateinit var cardCurrentLimit: androidx.cardview.widget.CardView
    private lateinit var tvCurrentMonth: TextView
    private lateinit var tvCurrentLimit: TextView
    private lateinit var tvCurrentExpense: TextView
    private lateinit var tvCurrentRemaining: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_spending_limit)

        db = DatabaseHelper(this)

        // Ánh xạ view
        val btnBack        = findViewById<ImageView>(R.id.btnBackLimit)
        val edtSelectMonth = findViewById<EditText>(R.id.edtSelectMonth)
        val edtAmountLimit = findViewById<EditText>(R.id.edtAmountLimit)
        val btnSaveLimit   = findViewById<AppCompatButton>(R.id.btnSaveLimit)

        cardCurrentLimit   = findViewById(R.id.cardCurrentLimit)
        tvCurrentMonth     = findViewById(R.id.tvCurrentMonth)
        tvCurrentLimit     = findViewById(R.id.tvCurrentLimit)
        tvCurrentExpense   = findViewById(R.id.tvCurrentExpense)
        tvCurrentRemaining = findViewById(R.id.tvCurrentRemaining)

        loadCurrentMonthBudget()


        val calendar = Calendar.getInstance()
        selectedMonth = calendar.get(Calendar.MONTH) + 1
        selectedYear  = calendar.get(Calendar.YEAR)
        edtSelectMonth.setText("Tháng %02d/%d".format(selectedMonth, selectedYear))



        btnBack?.setOnClickListener {
            finish()
        }


        edtSelectMonth.setOnClickListener {
            DatePickerDialog(
                this,
                { _, year, month, _ ->
                    selectedMonth = month + 1
                    selectedYear  = year
                    edtSelectMonth.setText("Tháng %02d/%d".format(selectedMonth, selectedYear))
                },
                selectedYear,
                selectedMonth - 1,
                1
            ).show()
        }


        edtAmountLimit.addTextChangedListener(object : TextWatcher {
            private var current = ""
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (s.toString() != current) {
                    edtAmountLimit.removeTextChangedListener(this)
                    val cleanString = s.toString().replace(".", "")
                    if (cleanString.isNotEmpty()) {
                        try {
                            val formatted = String.format("%,.0f", cleanString.toDouble()).replace(",", ".")
                            current = formatted
                            edtAmountLimit.setText(formatted)
                            edtAmountLimit.setSelection(formatted.length)
                        } catch (e: Exception) { e.printStackTrace() }
                    }
                    edtAmountLimit.addTextChangedListener(this)
                }
            }
        })

        btnSaveLimit.setOnClickListener {
            val amountStr = edtAmountLimit.text.toString().replace(".", "")

            if (amountStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập số tiền hạn mức!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amount = amountStr.toDouble()

            // Lưu vào DB
            db.saveBudget(
                userId      = SessionManager.currentUserId,
                amountLimit = amount,
                month       = selectedMonth,
                year        = selectedYear
            )

            Toast.makeText(this, "Đã thiết lập hạn mức tháng $selectedMonth/$selectedYear!", Toast.LENGTH_SHORT).show()
            loadCurrentMonthBudget()
        }
    }
    // Thêm hàm này
    private fun loadCurrentMonthBudget() {
        val cardCurrentLimit   = findViewById<androidx.cardview.widget.CardView>(R.id.cardCurrentLimit)
        val tvCurrentLimit     = findViewById<TextView>(R.id.tvCurrentLimit)
        val tvCurrentExpense   = findViewById<TextView>(R.id.tvCurrentExpense)
        val tvCurrentRemaining = findViewById<TextView>(R.id.tvCurrentRemaining)

        val calendar = Calendar.getInstance()
        val month    = calendar.get(Calendar.MONTH) + 1
        val year     = calendar.get(Calendar.YEAR)
        val userId   = SessionManager.currentUserId

        val budget = db.getBudget(userId, month, year)

        // Nếu chưa đặt hạn mức tháng này thì ẩn card
        if (budget == 0.0) {
            cardCurrentLimit.visibility = View.GONE
            return
        }


        fun formatMoney(amount: Double) =
            String.format("%,.0f", amount).replace(",", ".") + "đ"

        val totalExpense = db.getTotalExpenseByMonth(userId, month, year)
        val remaining    = budget - totalExpense

        cardCurrentLimit.visibility  = View.VISIBLE
        tvCurrentMonth.text = "Tháng %02d/%d".format(month, year)
        tvCurrentLimit.text          = formatMoney(budget)
        tvCurrentExpense.text        = formatMoney(totalExpense)
        tvCurrentRemaining.text      = formatMoney(remaining)
        tvCurrentRemaining.setTextColor(
            if (remaining >= 0)
                android.graphics.Color.parseColor("#43A047")
            else
                android.graphics.Color.parseColor("#E53935")
        )
    }
}