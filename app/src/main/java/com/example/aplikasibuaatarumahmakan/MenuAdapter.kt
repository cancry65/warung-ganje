package com.example.aplikasibuaatarumahmakan

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class MenuAdapter(
    private var itemList: List<MenuItem>,
    private val onAddToCartClick: (MenuItem) -> Unit
) : RecyclerView.Adapter<MenuAdapter.MenuViewHolder>() {

    class MenuViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgPhoto: ImageView = itemView.findViewById(R.id.imgItemPhoto)
        val tvName: TextView = itemView.findViewById(R.id.tvItemName)
        val tvTag: TextView = itemView.findViewById(R.id.tvItemTag)
        val tvDescription: TextView = itemView.findViewById(R.id.tvItemDescription)
        val tvPrice: TextView = itemView.findViewById(R.id.tvItemPrice)
        val btnAddToCart: MaterialButton = itemView.findViewById(R.id.btnAddToCart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_menu, parent, false)
        return MenuViewHolder(view)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        val item = itemList[position]
        holder.tvName.text = item.name
        holder.tvDescription.text = item.description
        holder.tvPrice.text = item.getFormattedPrice()

        // Set category icon placeholder inside white CardView
        val iconRes = when (item.category) {
            "makanan" -> R.drawable.ic_makanan
            "minuman" -> R.drawable.ic_minuman
            "manisan" -> R.drawable.ic_manisan
            "spesial" -> R.drawable.ic_spesial
            "diskon" -> R.drawable.ic_diskon
            else -> R.drawable.ic_fastfood
        }
        holder.imgPhoto.setImageResource(iconRes)

        if (!item.tag.isNullOrEmpty()) {
            holder.tvTag.visibility = View.VISIBLE
            holder.tvTag.text = item.tag

            // Apply custom tag color dynamically
            val drawable = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 12f
                setColor(Color.parseColor(item.badgeColorHex))
            }
            holder.tvTag.background = drawable
        } else {
            holder.tvTag.visibility = View.GONE
        }

        holder.btnAddToCart.setOnClickListener {
            onAddToCartClick(item)
        }
    }

    override fun getItemCount(): Int = itemList.size

    fun updateData(newList: List<MenuItem>) {
        itemList = newList
        notifyDataSetChanged()
    }
}