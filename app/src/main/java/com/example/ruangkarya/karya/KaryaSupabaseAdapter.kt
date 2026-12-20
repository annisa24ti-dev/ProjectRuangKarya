package com.example.ruangkarya.karya

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ruangkarya.data.model.Karya
import com.example.ruangkarya.databinding.ItemKaryaBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.NumberFormat
import java.util.Locale

class KaryaSupabaseAdapter(
    private val karyaList: MutableList<Karya>,
    private val onDelete: (Karya) -> Unit,
    private val onEdit: (Karya) -> Unit
) : RecyclerView.Adapter<KaryaSupabaseAdapter.KaryaViewHolder>() {

    class KaryaViewHolder(
        val binding: ItemKaryaBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): KaryaViewHolder {
        val binding = ItemKaryaBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return KaryaViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: KaryaViewHolder,
        position: Int
    ) {
        val karya = karyaList[position]
        val binding = holder.binding

        val formatRupiah = NumberFormat.getCurrencyInstance(
            Locale("id", "ID")
        )

        binding.tvNamaKarya.text = karya.namaKarya
        binding.tvKategori.text = karya.kategori
        binding.tvHarga.text = formatRupiah.format(karya.harga)
        binding.tvDeskripsi.text = karya.deskripsi ?: "-"

        // Klik kartu untuk mengedit
        holder.itemView.setOnClickListener {
            onEdit(karya)
        }

        // Tombol hapus
        binding.btnHapusKarya.setOnClickListener {
            MaterialAlertDialogBuilder(holder.itemView.context)
                .setTitle("Hapus Karya")
                .setMessage(
                    "Apakah kamu yakin ingin menghapus ${karya.namaKarya}?"
                )
                .setPositiveButton("Ya") { _, _ ->
                    onDelete(karya)
                }
                .setNegativeButton("Tidak", null)
                .show()
        }
    }

    override fun getItemCount(): Int = karyaList.size

    fun updateData(data: List<Karya>) {
        karyaList.clear()
        karyaList.addAll(data)
        notifyDataSetChanged()
    }
}
