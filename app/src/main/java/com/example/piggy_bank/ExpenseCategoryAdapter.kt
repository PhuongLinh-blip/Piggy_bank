package com.example.piggy_bank

import android.icu.util.ULocale
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ExpenseCategoryAdapter(
    private val list: List<ExpenseCategory>,
    private val onItemClick: (ExpenseCategory) -> Unit
)
    : RecyclerView.Adapter<ExpenseCategoryAdapter.CategoryViewHolder>(){

    inner class CategoryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgIcon: ImageView = view.findViewById(R.id.imgIcon)
        val txtName: TextView = view.findViewById(R.id.txtName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_expense_category, parent, false)
        return CategoryViewHolder(view)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val item = list[position]
        holder.txtName.text = item.name
        holder.imgIcon.setImageResource(item.icon)
        holder.imgIcon.setColorFilter(item.color)

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

}
