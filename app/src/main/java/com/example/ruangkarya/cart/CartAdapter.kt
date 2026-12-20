package com.example.ruangkarya.cart

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ruangkarya.data.entity.CartEntity
import com.example.ruangkarya.databinding.ItemCartBinding
import java.text.NumberFormat
import java.util.Locale

class CartAdapter(
    private var items: List<CartEntity>,
    private val onPlus: (CartEntity) -> Unit,
    private val onMinus: (CartEntity) -> Unit,
    private val onDelete: (CartEntity) -> Unit
) : RecyclerView.Adapter<CartAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemCartBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCartBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val b = holder.binding

        b.tvCartName.text = item.namaKarya
        b.tvCartCategory.text = item.kategori
        b.tvCartQuantity.text = item.jumlah.toString()
        b.tvCartPrice.text = rupiah(item.harga * item.jumlah)

        b.btnPlus.setOnClickListener { onPlus(item) }
        b.btnMinus.setOnClickListener { onMinus(item) }
        b.btnDeleteCart.setOnClickListener { onDelete(item) }
    }

    override fun getItemCount() = items.size

    fun updateData(newItems: List<CartEntity>) {
        items = newItems
        notifyDataSetChanged()
    }

    private fun rupiah(value: Double): String {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
            .format(value).replace(",00", "")
    }
}
