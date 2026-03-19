package com.example.piggy_bank

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CategoryAdapter(
    private val list: List<Category>,
    private val onItemClick: (Category) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.ViewHolder>() {

    private var selectedPosition = -1

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgIcon: ImageView = view.findViewById(R.id.imgIcon)
        val txtName: TextView  = view.findViewById(R.id.txtName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_expense_category, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[holder.adapterPosition]
        holder.txtName.text = item.catName


        val iconRes = when (item.catIcon) {
            "ic_food"          -> android.R.drawable.ic_menu_compass
            "ic_transport"     -> android.R.drawable.ic_menu_directions
            "ic_clothes"       -> android.R.drawable.ic_menu_crop
            "ic_beauty"        -> android.R.drawable.ic_menu_camera
            "ic_education"     -> android.R.drawable.ic_menu_info_details
            "ic_house"         -> android.R.drawable.ic_menu_myplaces
            "ic_health"        -> android.R.drawable.ic_menu_add
            "ic_entertainment" -> android.R.drawable.ic_menu_agenda
            "ic_snack"         -> android.R.drawable.ic_menu_compass
            "ic_phone"         -> android.R.drawable.ic_menu_call
            "ic_electric"      -> android.R.drawable.ic_menu_manage
            "ic_salary"        -> android.R.drawable.ic_menu_manage
            "ic_bonus"         -> android.R.drawable.ic_menu_agenda
            "ic_freelance"     -> android.R.drawable.ic_menu_edit
            "ic_shop"          -> android.R.drawable.ic_menu_share
            "ic_invest"        -> android.R.drawable.ic_menu_sort_by_size
            "ic_gift"          -> android.R.drawable.ic_menu_send
            "ic_rent"          -> android.R.drawable.ic_menu_myplaces
            "ic_scholarship"   -> android.R.drawable.ic_menu_info_details
            "ic_refund"        -> android.R.drawable.ic_menu_revert
            else               -> android.R.drawable.ic_menu_help
        }

        holder.imgIcon.setImageResource(iconRes)

        holder.itemView.alpha = if (position == selectedPosition) 1f else 0.5f

        holder.itemView.setOnClickListener {
            selectedPosition = holder.adapterPosition
            notifyDataSetChanged()
            onItemClick(item)
        }
    }
}
