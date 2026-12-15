package com.example.aplikasibuaatarumahmakan

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CartAdapter(
    private var cartList: List<CartItem>,
    private val onIncreaseClick: (CartItem) -> Unit,
    private val onDecreaseClick: (CartItem) -> Unit,
    private val onDeleteClick: (CartItem) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgPhoto: ImageView = itemView.findViewById(R.id.imgCartItemPhoto)
        val tvName: TextView = itemView.findViewById(R.id.tvCartItemName)
        val tvUnitPrice: TextView = itemView.findViewById(R.id.tvCartUnitPrice)
        val tvQuantity: TextView = itemView.findViewById(R.id.tvCartQuantity)
        val tvSubtotal: TextView = itemView.findViewById(R.id.tvCartSubtotal)
        val btnIncrease: ImageButton = itemView.findViewById(R.id.btnIncrease)
        val btnDecrease: ImageButton = itemView.findViewById(R.id.btnDecrease)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val cartItem = cartList[position]
        holder.tvName.text = cartItem.menuItem.name
        holder.tvUnitPrice.text = "${cartItem.menuItem.getFormattedPrice()} / porsi"
        holder.tvQuantity.text = cartItem.quantity.toString()
        holder.tvSubtotal.text = "Subtotal: ${cartItem.getFormattedSubtotal()}"

        val iconRes = when (cartItem.menuItem.category) {
            "makanan" -> R.drawable.ic_makanan
            "minuman" -> R.drawable.ic_minuman
            "manisan" -> R.drawable.ic_manisan
            "spesial" -> R.drawable.ic_spesial
            "diskon" -> R.drawable.ic_diskon
            else -> R.drawable.ic_fastfood
        }
        holder.imgPhoto.setImageResource(iconRes)

        holder.btnIncrease.setOnClickListener { onIncreaseClick(cartItem) }
        holder.btnDecrease.setOnClickListener { onDecreaseClick(cartItem) }
        holder.btnDelete.setOnClickListener { onDeleteClick(cartItem) }
    }

    override fun getItemCount(): Int = cartList.size

    fun updateData(newList: List<CartItem>) {
        cartList = newList
        notifyDataSetChanged()
    }
}