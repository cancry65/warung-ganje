package com.example.aplikasibuaatarumahmakan

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class VoucherAdapter(
    private var voucherList: List<Voucher>
) : RecyclerView.Adapter<VoucherAdapter.VoucherViewHolder>() {

    class VoucherViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvVoucherTitle)
        val tvDiscount: TextView = itemView.findViewById(R.id.tvVoucherDiscount)
        val tvStatus: TextView = itemView.findViewById(R.id.tvVoucherStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VoucherViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_voucher, parent, false)
        return VoucherViewHolder(view)
    }

    override fun onBindViewHolder(holder: VoucherViewHolder, position: Int) {
        val voucher = voucherList[position]
        holder.tvTitle.text = voucher.title
        holder.tvDiscount.text = "Potongan ${voucher.getFormattedDiscount()}"

        if (!voucher.isUsed) {
            holder.tvStatus.text = "Tersedia"
            val drawable = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 10f
                setColor(Color.parseColor("#4CAF50")) // Green
            }
            holder.tvStatus.background = drawable
        } else {
            holder.tvStatus.text = "Terpakai"
            val drawable = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 10f
                setColor(Color.parseColor("#9E9E9E")) // Grey
            }
            holder.tvStatus.background = drawable
        }
    }

    override fun getItemCount(): Int = voucherList.size

    fun updateData(newList: List<Voucher>) {
        voucherList = newList
        notifyDataSetChanged()
    }
}