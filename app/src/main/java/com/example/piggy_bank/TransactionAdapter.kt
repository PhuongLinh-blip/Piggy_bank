package com.example.piggy_bank

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.appcompat.app.AlertDialog

class TransactionAdapter(
    context: Context,
    private val list: MutableList<TransactionDetail>,
    private val db: DatabaseHelper,
    private val onDeleted: () -> Unit // Callback để cập nhật lại UI sau khi xóa
) : ArrayAdapter<TransactionDetail>(context, 0, list) {

    private fun formatMoney(amount: Double): String {
        return String.format("%,.0f", amount).replace(",", ".") + "đ"
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_transaction, parent, false)

        val item = list[position]

        val tvCatName = view.findViewById<TextView>(R.id.tvTransCatName)
        val tvNote    = view.findViewById<TextView>(R.id.tvTransNote)
        val tvAmount  = view.findViewById<TextView>(R.id.tvTransAmount)

        tvCatName.text = item.catName

        //Hiển thị tên ghi chú nếu có
        if (item.note.isNullOrEmpty()) {
            tvNote.visibility = View.GONE
        } else {
            tvNote.visibility = View.VISIBLE
            tvNote.text = item.note
        }

        if (item.type == 0) {
            tvAmount.text = "-${formatMoney(item.amount)}"
            tvAmount.setTextColor(Color.parseColor("#E53935"))
        } else {
            tvAmount.text = "+${formatMoney(item.amount)}"
            tvAmount.setTextColor(Color.parseColor("#43A047"))
        }

        // Nhấn giữ để xóa
        view.setOnLongClickListener {
            val typeText = if (item.type == 0) "khoản chi" else "khoản thu"
            AlertDialog.Builder(context)
                .setTitle("Xác nhận xóa")
                .setMessage(
                    "Bạn có chắc muốn xóa $typeText\n" +
                            "\"${item.catName}\" - ${formatMoney(item.amount)} này không?"
                )
                .setPositiveButton("Xóa") { _, _ ->
                    db.deleteTransaction(item.transId)
                    list.removeAt(position)
                    notifyDataSetChanged()
                    onDeleted()
                }
                .setNegativeButton("Hủy") { dialog, _ -> dialog.dismiss() }
                .show()
            true
        }

        return view
    }
}