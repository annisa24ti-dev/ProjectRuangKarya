package com.example.ruangkarya.message

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import com.bumptech.glide.Glide
import com.example.ruangkarya.databinding.ItemMessageBinding
import com.google.android.material.snackbar.Snackbar

class MessageAdapter(
    context: Context,
    private val messages: List<MessageModel>
) : ArrayAdapter<MessageModel>(context, 0, messages) {

    private val avatarColors = listOf(
        Color.parseColor("#A05230"), // terracotta
        Color.parseColor("#688F71"), // sage
        Color.parseColor("#7D4E57"), // muted rose
        Color.parseColor("#4F6D7A"), // slate teal
        Color.parseColor("#8C6A4A"), // warm bronze
        Color.parseColor("#5C6B57")  // olive sage
    )

    override fun getView(
        position: Int,
        convertView: View?,
        parent: ViewGroup
    ): View {

        val binding: ItemMessageBinding
        val view: View

        if (convertView == null) {
            binding = ItemMessageBinding.inflate(
                LayoutInflater.from(context),
                parent,
                false
            )
            view = binding.root
            view.tag = binding
        } else {
            view = convertView
            binding = view.tag as ItemMessageBinding
        }

        val data = messages[position]

        binding.textSender.text = data.senderName
        binding.textMessage.text = data.messageText

        // Selalu tampilkan avatar inisial berwarna berbentuk lingkaran sebagai fallback yang rapi
        val initial = data.senderName.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
        val bgColor = avatarColors[position % avatarColors.size]
        binding.tvAvatarInitial.text = initial
        binding.tvAvatarInitial.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(bgColor)
        }

        // Jika URL avatar berhasil dimuat, otomatis menimpa inisial; jika gagal tetap tampil inisial
        binding.avatarImg.setImageDrawable(null)
        if (data.avatarUrl.isNotBlank()) {
            Glide.with(context)
                .load(data.avatarUrl)
                .circleCrop()
                .into(binding.avatarImg)
        }

        view.setOnClickListener {
            Snackbar.make(
                parent,
                "Pesan dari ${data.senderName}: ${data.messageText}",
                Snackbar.LENGTH_SHORT
            ).show()
        }

        return view
    }
}
