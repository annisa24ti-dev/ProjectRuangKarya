package com.example.ruangkarya.home.tutorial

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.ruangkarya.R
import com.example.ruangkarya.data.AppDatabase
import com.example.ruangkarya.databinding.ActivityNinthBinding
import com.example.ruangkarya.home.webview.WebViewActivity
import com.example.ruangkarya.message.SimpleListActivity
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NinthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNinthBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNinthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.tvToolbarTitle.text = "Preferensi & Akses"

        val sharedPref = getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val savedName = sharedPref.getString("username", "") ?: ""
        val savedPhone = sharedPref.getString("phone", "") ?: ""
        val savedCat = sharedPref.getString("preferred_category", "Kriya") ?: "Kriya"

        binding.etName.setText(savedName)
        binding.etPhone.setText(savedPhone)

        // Tandai kategori favorit tersimpan
        val chips = listOf(binding.chipBaju, binding.chipCelana, binding.chipAksesoris)
        chips.forEach { chip ->
            chip.isChecked = chip.text.toString().equals(savedCat, ignoreCase = true)
        }
        updateChipStyles(chips)

        // Simpan nama & nomor WhatsApp nyata ke SharedPreferences
        binding.btnLogin.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            if (name.isEmpty()) {
                binding.textInputLayout.error = "Nama belum diisi"
                return@setOnClickListener
            }
            binding.textInputLayout.error = null
            sharedPref.edit()
                .putString("username", name)
                .putString("phone", phone)
                .apply()

            Toast.makeText(this, "Data kontak tersimpan!", Toast.LENGTH_SHORT).show()
        }

        // Simpan minat kategori favorit ke SharedPreferences
        binding.chipGroupFilter.setOnCheckedStateChangeListener { group, checkedIds ->
            updateChipStyles(chips)
            if (checkedIds.isNotEmpty()) {
                val selectedChip = group.findViewById<Chip>(checkedIds.first())
                val category = selectedChip.text.toString()
                sharedPref.edit().putString("preferred_category", category).apply()
                Toast.makeText(
                    this,
                    "Kategori favorit: $category",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Akses cepat nyata untuk seluruh fitur RuangKarya
        binding.btnMenu1.setOnClickListener { finish() } // Katalog (Beranda)
        binding.btnMenu2.setOnClickListener {
            startActivity(Intent(this, SimpleListActivity::class.java)) // Kategori Karya
        }
        binding.btnMenu3.setOnClickListener { showOrderSummary() } // Pesanan (Room)
        binding.btnMenu4.setOnClickListener {
            startActivity(Intent(this, WebViewActivity::class.java)) // Web Ekraf
        }
        binding.btnMenu5.setOnClickListener {
            startActivity(Intent(this, TutorialActivity::class.java)) // Tutorial
        }
        binding.btnMenu6.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Bantuan RuangKarya")
                .setMessage(
                    "1. Pilih produk di Beranda atau cari lewat kolom pencarian.\n" +
                        "2. Ketuk Tambah ke Keranjang di halaman Detail.\n" +
                        "3. Buka tab Keranjang untuk mengatur jumlah & Checkout.\n" +
                        "4. Pembeli yang sudah Checkout dapat memberi rating & ulasan."
                )
                .setPositiveButton("Mengerti", null)
                .show()
        }
    }

    private fun updateChipStyles(chips: List<Chip>) {
        val activeBg = ContextCompat.getColor(this, R.color.terracotta)
        val idleBg = ContextCompat.getColor(this, R.color.beige)
        val activeTxt = ContextCompat.getColor(this, R.color.cream)
        val idleTxt = ContextCompat.getColor(this, R.color.charcoal)

        chips.forEach { chip ->
            chip.chipBackgroundColor = ColorStateList.valueOf(if (chip.isChecked) activeBg else idleBg)
            chip.setTextColor(if (chip.isChecked) activeTxt else idleTxt)
        }
    }

    private fun showOrderSummary() {
        val db = AppDatabase.getInstance(this)
        lifecycleScope.launch {
            val orders = db.orderDao().getAll()
            val message = if (orders.isEmpty()) {
                "Belum ada pesanan tersimpan."
            } else {
                val df = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
                val rp = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
                orders.joinToString("\n\n") {
                    "Pesanan #${it.id}\nTanggal: ${df.format(Date(it.tanggal))}\nTotal: ${rp.format(it.totalHarga).replace(",00", "")}"
                }
            }
            AlertDialog.Builder(this@NinthActivity)
                .setTitle("Riwayat Pesanan")
                .setMessage(message)
                .setPositiveButton("Tutup", null)
                .show()
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
