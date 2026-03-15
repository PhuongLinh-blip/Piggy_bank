package com.example.piggy_bank

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import java.util.*

class SpendingLimitActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_spending_limit)

        // 1. Ánh xạ View
        val btnBack = findViewById<ImageView>(R.id.btnBackLimit)
        val edtSelectMonth = findViewById<EditText>(R.id.edtSelectMonth)
        val edtAmountLimit = findViewById<EditText>(R.id.edtAmountLimit) // Ánh xạ ô nhập tiền

        // 2. Xử lý nút quay lại
        btnBack?.setOnClickListener {
            finish()
        }

        // 3. Xử lý hiện lịch chọn tháng
        edtSelectMonth?.setOnClickListener {
            showMonthYearPicker(edtSelectMonth)
        }

        // 4. Xử lý tự động thêm dấu chấm ngăn cách khi nhập tiền
        edtAmountLimit?.addTextChangedListener(object : TextWatcher {
            private var current = ""

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                if (s.toString() != current) {
                    edtAmountLimit.removeTextChangedListener(this)

                    // Xóa hết dấu chấm cũ để định dạng lại
                    val cleanString = s.toString().replace(".", "")

                    if (cleanString.isNotEmpty()) {
                        try {
                            val parsed = cleanString.toDouble()
                            // Định dạng theo kiểu 1.000.000
                            val formatted = String.format("%,.0f", parsed).replace(",", ".")

                            current = formatted
                            edtAmountLimit.setText(formatted)
                            edtAmountLimit.setSelection(formatted.length) // Đưa con trỏ xuống cuối
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    edtAmountLimit.addTextChangedListener(this)
                }
            }
        })
    }

    private fun showMonthYearPicker(editText: EditText) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, _ ->
                val formattedDate = String.format("Tháng %02d/%d", selectedMonth + 1, selectedYear)
                editText.setText(formattedDate)
            },
            year,
            month,
            day
        )
        datePickerDialog.setTitle("Chọn tháng đặt hạn mức")
        datePickerDialog.show()
    }
}