package com.example.ruangkarya.review

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.ruangkarya.data.entity.ReviewEntity
import com.example.ruangkarya.databinding.ItemReviewBinding

class ReviewAdapter(
    private var reviews: List<ReviewEntity>
) : RecyclerView.Adapter<ReviewAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemReviewBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemReviewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val review = reviews[position]

        holder.binding.tvReviewer.text = review.namaPengguna
        holder.binding.tvReviewRating.text = "★".repeat(review.rating)
        holder.binding.tvReviewComment.text = review.komentar
    }

    override fun getItemCount() = reviews.size

    fun updateData(data: List<ReviewEntity>) {
        reviews = data
        notifyDataSetChanged()
    }
}
