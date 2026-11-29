package com.example.ruangkarya.message

import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.ruangkarya.databinding.ActivitySimpleListBinding

class SimpleListActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySimpleListBinding

    private val daftarKategori = listOf(
        "Kriya",
        "Fashion",
        "Kuliner",
        "Aksesoris",
        "Dekorasi",
        "Kerajinan Kayu",
        "Kerajinan Rajut",
        "Produk Daur Ulang"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySimpleListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        supportActionBar?.title = "Kategori Karya"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            daftarKategori
        )

        binding.listSimple.adapter = adapter
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
