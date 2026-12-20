package com.example.ruangkarya.message

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.ruangkarya.databinding.ActivitySimpleListBinding
import com.example.ruangkarya.home.webview.WebViewActivity

class SimpleListActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySimpleListBinding

    private val kategoriInfo = listOf(
        "Kriya" to "Kerajinan tangan khas lokal seperti keramik, anyaman, dan suvenir artistik.",
        "Fashion" to "Busana, kain motif, dan tas kreatif hasil karya perajin daerah.",
        "Kuliner" to "Makanan ringan, camilan, dan oleh-oleh khas buatan UMKM lokal.",
        "Aksesoris" to "Kalung, gelang, bros, dan pelengkap gaya buatan tangan.",
        "Dekorasi" to "Hiasan dinding, vas, dan pernak-pernik rumah bernuansa tradisional modern.",
        "Kerajinan Kayu" to "Produk ukir, talenan, dan pajangan dari bahan kayu pilihan.",
        "Kerajinan Rajut" to "Tas, dompet, dan boneka rajut dengan detail buatan tangan.",
        "Produk Daur Ulang" to "Karya kreatif ramah lingkungan dari bahan olahan ulang."
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySimpleListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.tvToolbarTitle.text = "Kategori Karya"

        val names = kategoriInfo.map { it.first }
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            names
        )

        binding.listSimple.adapter = adapter
        binding.listSimple.setOnItemClickListener { _, _, position, _ ->
            val (nama, deskripsi) = kategoriInfo[position]
            AlertDialog.Builder(this)
                .setTitle(nama)
                .setMessage(deskripsi)
                .setPositiveButton("Portal Ekraf") { _, _ ->
                    startActivity(Intent(this, WebViewActivity::class.java))
                }
                .setNegativeButton("Tutup", null)
                .show()
        }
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
