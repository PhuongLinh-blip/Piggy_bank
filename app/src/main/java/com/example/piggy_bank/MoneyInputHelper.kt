package com.example.piggy_bank

import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText

fun setupMoneyInput(editText: EditText) {
    editText.addTextChangedListener(object : TextWatcher {
        private var current = ""
        private var isFormatting = false

        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

        override fun afterTextChanged(s: Editable?) {
            if (isFormatting) return
            isFormatting = true

            val input = s.toString().replace(".", "")
            if (input.isNotEmpty()) {
                try {
                    val formatted = String.format("%,.0f", input.toDouble()).replace(",", ".")
                    if (formatted != current) {
                        current = formatted
                        editText.setText(formatted)
                        editText.setSelection(formatted.length)
                    }
                } catch (e: Exception) { e.printStackTrace() }
            } else {
                current = ""
            }
            isFormatting = false
        }
    })
}