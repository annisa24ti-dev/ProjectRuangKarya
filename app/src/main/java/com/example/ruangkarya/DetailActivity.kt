package com.example.ruangkarya

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.ruangkarya.data.AppDatabase
import com.example.ruangkarya.data.entity.CartEntity
import com.example.ruangkarya.data.entity.ReviewEntity
import com.example.ruangkarya.databinding.DetailactivityBinding
import com.example.ruangkarya.review.ReviewAdapter
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.util.Locale

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: DetailactivityBinding
    private lateinit var db: AppDatabase
    private lateinit var reviewAdapter: ReviewAdapter
    private var currentProductId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = DetailactivityBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getInstance(applicationContext)
        currentProductId = intent.getLongExtra("karya_id", -1L)

        val judul = intent.getStringExtra("judul")
        val deskripsi = intent.getStringExtra("deskripsi")
        val gambarUrl = intent.getStringExtra("gambar_url")

        binding.txtJudul.text = judul ?: ""
        binding.txtDeskripsi.text = deskripsi ?: ""

        if (!gambarUrl.isNullOrBlank()) {
            Glide.with(this)
                .load(gambarUrl)
                .placeholder(R.drawable.fotobaju)
                .error(R.drawable.fotobaju)
                .centerCrop()
                .into(binding.imgProject)
        }

        binding.btnKembali.setOnClickListener {
            finish()
        }

        setupAddToCart()
        setupReviews()
    }

    override fun onResume() {
        super.onResume()
        if (currentProductId >= 0L) {
            updateReviewFormAccess(currentProductId)
            loadReviews(currentProductId)
        }
    }

    private fun setupAddToCart() {
        val id = currentProductId
        val name = intent.getStringExtra("judul") ?: ""
        val category = intent.getStringExtra("kategori") ?: ""
        val price = intent.getDoubleExtra("harga", 0.0)

        binding.btnAddToCart.setOnClickListener {
            if (id < 0L) {
                Toast.makeText(
                    this,
                    "Data produk tidak valid",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val existing = db.cartDao().getById(id)

                if (existing == null) {
                    db.cartDao().insert(
                        CartEntity(
                            productId = id,
                            namaKarya = name,
                            kategori = category,
                            harga = price,
                            jumlah = 1
                        )
                    )
                } else {
                    db.cartDao().insert(
                        existing.copy(
                            namaKarya = name,
                            kategori = category,
                            harga = price,
                            jumlah = existing.jumlah + 1
                        )
                    )
                }

                Snackbar.make(
                    binding.root,
                    "Produk ditambahkan ke keranjang",
                    Snackbar.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun setupReviews() {
        val productId = currentProductId

        reviewAdapter = ReviewAdapter(emptyList())
        binding.recyclerReviews.apply {
            layoutManager = LinearLayoutManager(this@DetailActivity)
            adapter = reviewAdapter
        }

        if (productId < 0L) return

        updateReviewFormAccess(productId)
        loadReviews(productId)

        binding.btnSubmitReview.setOnClickListener {
            lifecycleScope.launch {
                // Validasi di sisi logika: hanya pembeli yang sudah checkout yang bisa memberi ulasan
                val sudahBeli = db.orderItemDao().hasPurchased(productId)
                if (!sudahBeli) {
                    Toast.makeText(
                        this@DetailActivity,
                        "Beli produk ini terlebih dahulu untuk memberi ulasan",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@launch
                }

                val rating = binding.ratingBar.rating.toInt().coerceIn(1, 5)
                val komentar = binding.etReview.text.toString().trim()

                if (komentar.isEmpty()) {
                    Toast.makeText(
                        this@DetailActivity,
                        "Tulis ulasan terlebih dahulu",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@launch
                }

                val sharedPref = getSharedPreferences("user_pref", Context.MODE_PRIVATE)
                val username = sharedPref.getString("username", "Pengguna") ?: "Pengguna"

                db.reviewDao().insert(
                    ReviewEntity(
                        productId = productId,
                        namaPengguna = username,
                        rating = rating,
                        komentar = komentar
                    )
                )

                binding.etReview.text?.clear()
                binding.ratingBar.rating = 5f
                loadReviews(productId)

                Snackbar.make(
                    binding.root,
                    "Ulasan berhasil dikirim",
                    Snackbar.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun updateReviewFormAccess(productId: Long) {
        lifecycleScope.launch {
            val sudahBeli = db.orderItemDao().hasPurchased(productId)
            val formVisibility = if (sudahBeli) View.VISIBLE else View.GONE
            binding.ratingBar.visibility = formVisibility
            binding.etReview.visibility = formVisibility
            binding.btnSubmitReview.visibility = formVisibility
            binding.tvReviewLockInfo.visibility = View.GONE
        }
    }

    private fun loadReviews(productId: Long) {
        lifecycleScope.launch {
            var reviews = db.reviewDao().getByProduct(productId)

            // Isi ulasan contoh otomatis jika produk belum memiliki ulasan sama sekali
            if (reviews.isEmpty()) {
                val category = intent.getStringExtra("kategori") ?: ""
                seedSampleReviews(productId, category)
                reviews = db.reviewDao().getByProduct(productId)
            }

            val avg = db.reviewDao().getAverageRating(productId) ?: 0.0
            val count = db.reviewDao().getReviewCount(productId)

            binding.tvRatingSummary.text = if (count == 0) {
                "Belum ada ulasan"
            } else {
                String.format(
                    Locale.forLanguageTag("id-ID"),
                    "★ %.1f / 5,0 (%d ulasan)",
                    avg,
                    count
                )
            }

            reviewAdapter.updateData(reviews)
        }
    }

    private suspend fun seedSampleReviews(productId: Long, category: String) {
        val now = System.currentTimeMillis()
        val samples = when (category.lowercase(Locale.ROOT)) {
            "kuliner" -> listOf(
                ReviewEntity(
                    productId = productId,
                    reviewId = 1001L,
                    namaPengguna = "Rina Sari",
                    rating = 5,
                    komentar = "Rasanya enak dan gurih, kemasan rapi serta masih segar saat diterima. Pasti pesan lagi!",
                    tanggal = now - 86_400_000L * 5
                ),
                ReviewEntity(
                    productId = productId,
                    reviewId = 1002L,
                    namaPengguna = "Dimas Pratama",
                    rating = 4,
                    komentar = "Citarasa khas lokalnya terasa banget, cocok buat camilan atau oleh-oleh.",
                    tanggal = now - 86_400_000L * 3
                ),
                ReviewEntity(
                    productId = productId,
                    reviewId = 1003L,
                    namaPengguna = "Nadia Putri",
                    rating = 5,
                    komentar = "Harga terjangkau untuk kualitas sebaik ini. Pelayanan cepat dan ramah.",
                    tanggal = now - 86_400_000L * 1
                )
            )
            "fashion" -> listOf(
                ReviewEntity(
                    productId = productId,
                    reviewId = 1001L,
                    namaPengguna = "Rina Sari",
                    rating = 5,
                    komentar = "Bahannya nyaman dipakai, jahitan rapi, dan warnanya sesuai dengan foto produk.",
                    tanggal = now - 86_400_000L * 6
                ),
                ReviewEntity(
                    productId = productId,
                    reviewId = 1002L,
                    namaPengguna = "Dimas Pratama",
                    rating = 4,
                    komentar = "Modelnya unik dan modern, bangga banget pakai produk lokal sekeren ini.",
                    tanggal = now - 86_400_000L * 4
                ),
                ReviewEntity(
                    productId = productId,
                    reviewId = 1003L,
                    namaPengguna = "Nadia Putri",
                    rating = 5,
                    komentar = "Cocok dipakai sehari-hari maupun acara santai. Pengemasannya juga aman.",
                    tanggal = now - 86_400_000L * 2
                )
            )
            else -> listOf(
                ReviewEntity(
                    productId = productId,
                    reviewId = 1001L,
                    namaPengguna = "Rina Sari",
                    rating = 5,
                    komentar = "Kualitas pengerjaannya rapi dan detailnya halus, sesuai foto. Pengemasan sangat aman!",
                    tanggal = now - 86_400_000L * 5
                ),
                ReviewEntity(
                    productId = productId,
                    reviewId = 1002L,
                    namaPengguna = "Dimas Pratama",
                    rating = 4,
                    komentar = "Karya lokal yang unik dan bernilai seni, cocok untuk hadiah atau koleksi pribadi.",
                    tanggal = now - 86_400_000L * 3
                ),
                ReviewEntity(
                    productId = productId,
                    reviewId = 1003L,
                    namaPengguna = "Nadia Putri",
                    rating = 5,
                    komentar = "Sangat memuaskan! Harganya sepadan dengan kualitas dan keaslian produknya.",
                    tanggal = now - 86_400_000L * 1
                )
            )
        }
        samples.forEach { db.reviewDao().insert(it) }
    }
}
