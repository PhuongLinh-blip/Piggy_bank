package com.example.piggy_bank

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class IncomeCategoryAdapter(
    private val list: List<IncomeCategory>,
    private val onItemClick: (IncomeCategory) -> Unit

) : RecyclerView.Adapter<IncomeCategoryAdapter.ViewHolder>()
{
    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgIcon: ImageView = view.findViewById(R.id.imgIcon)
        val txtName: TextView = view.findViewById(R.id.txtName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_income_category, parent, false)
        return ViewHolder(view)
    }
    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.txtName.text = item.Name
        holder.imgIcon.setImageResource(item.icon)

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }



}