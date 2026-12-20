package com.example.ruangkarya.karya

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.ruangkarya.data.api.RetrofitClient
import com.example.ruangkarya.data.model.Pengrajin
import com.example.ruangkarya.databinding.ActivityKaryaFormBinding
import kotlinx.coroutines.launch

class KaryaFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKaryaFormBinding

    private val daftarPengrajin = mutableListOf<Pengrajin>()

    private var karyaId: Long? = null
    private var pengrajinIdLama: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityKaryaFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Memeriksa mode tambah atau edit
        karyaId = if (intent.hasExtra("karya_id")) {
            intent.getLongExtra("karya_id", -1L)
                .takeIf { it > 0L }
        } else {
            null
        }

        pengrajinIdLama =
            intent.getLongExtra("pengrajin_id", -1L)

        // Mengatur tampilan form
        if (karyaId != null) {
            binding.toolbar.title = "Edit Karya"
            binding.btnSimpanKarya.text = "Simpan Perubahan"
            isiFormEdit()
        } else {
            binding.toolbar.title = "Tambah Karya"
            binding.btnSimpanKarya.text = "Simpan Karya"
        }

        binding.btnSimpanKarya.isEnabled = false

        // Mengambil daftar pengrajin
        muatPengrajin()

        // Tombol simpan
        binding.btnSimpanKarya.setOnClickListener {
            simpanKarya()
        }
    }

    // Mengisi form berdasarkan data yang dipilih
    private fun isiFormEdit() {
        binding.etNamaKarya.setText(
            intent.getStringExtra("nama_karya") ?: ""
        )

        binding.etKategori.setText(
            intent.getStringExtra("kategori") ?: ""
        )

        val harga = intent.getDoubleExtra("harga", 0.0)
        binding.etHarga.setText(
            if (harga > 0) harga.toLong().toString() else ""
        )

        binding.etDeskripsi.setText(
            intent.getStringExtra("deskripsi") ?: ""
        )
    }

    // GET: Mengambil data pengrajin dari Supabase
    private fun muatPengrajin() {
        lifecycleScope.launch {
            try {
                val data = RetrofitClient.pengrajinService.getPengrajin(
                    apiKey = RetrofitClient.API_KEY,
                    authorization = "Bearer ${RetrofitClient.API_KEY}"
                )

                daftarPengrajin.clear()
                daftarPengrajin.addAll(data)

                if (data.isEmpty()) {
                    Toast.makeText(
                        this@KaryaFormActivity,
                        "Belum ada data pengrajin",
                        Toast.LENGTH_LONG
                    ).show()
                    return@launch
                }

                val namaPengrajin = data.map { it.nama }

                val adapter = ArrayAdapter(
                    this@KaryaFormActivity,
                    android.R.layout.simple_spinner_item,
                    namaPengrajin
                )

                adapter.setDropDownViewResource(
                    android.R.layout.simple_spinner_dropdown_item
                )

                binding.spPengrajin.adapter = adapter

                // Memilih pengrajin lama ketika mode edit
                if (karyaId != null) {
                    val index = data.indexOfFirst {
                        it.id == pengrajinIdLama
                    }

                    if (index >= 0) {
                        binding.spPengrajin.setSelection(index)
                    }
                }

                binding.btnSimpanKarya.isEnabled = true

            } catch (e: Exception) {
                Toast.makeText(
                    this@KaryaFormActivity,
                    "Gagal mengambil pengrajin: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // POST atau PATCH
    private fun simpanKarya() {

        val nama = binding.etNamaKarya.text.toString().trim()
        val kategori = binding.etKategori.text.toString().trim()
        val hargaText = binding.etHarga.text.toString().trim()
        val deskripsi = binding.etDeskripsi.text.toString().trim()

        if (
            nama.isBlank() ||
            kategori.isBlank() ||
            hargaText.isBlank() ||
            deskripsi.isBlank()
        ) {
            Toast.makeText(
                this,
                "Lengkapi semua kolom!",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val harga = hargaText.toDoubleOrNull()

        if (harga == null || harga < 0) {
            Toast.makeText(
                this,
                "Harga tidak valid",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (daftarPengrajin.isEmpty()) {
            Toast.makeText(
                this,
                "Pilih pengrajin terlebih dahulu",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val posisi = binding.spPengrajin.selectedItemPosition

        if (posisi !in daftarPengrajin.indices) {
            Toast.makeText(
                this,
                "Pilihan pengrajin tidak valid",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val pengrajin = daftarPengrajin[posisi]

        val body = mapOf<String, Any>(
            "nama_karya" to nama,
            "kategori" to kategori,
            "harga" to harga,
            "deskripsi" to deskripsi,
            "pengrajin_id" to pengrajin.id
        )

        binding.btnSimpanKarya.isEnabled = false

        lifecycleScope.launch {
            try {
                val response = if (karyaId == null) {

                    // POST: Tambah karya
                    RetrofitClient.karyaService.addKarya(
                        apiKey = RetrofitClient.API_KEY,
                        authorization = "Bearer ${RetrofitClient.API_KEY}",
                        body = body
                    )

                } else {

                    // PATCH: Edit karya
                    RetrofitClient.karyaService.editKarya(
                        apiKey = RetrofitClient.API_KEY,
                        authorization = "Bearer ${RetrofitClient.API_KEY}",
                        idFilter = "eq.$karyaId",
                        body = body
                    )
                }

                if (response.isSuccessful) {

                    val pesan = if (karyaId == null) {
                        "Karya berhasil ditambahkan"
                    } else {
                        "Karya berhasil diperbarui"
                    }

                    Toast.makeText(
                        this@KaryaFormActivity,
                        pesan,
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()

                } else {
                    binding.btnSimpanKarya.isEnabled = true

                    Toast.makeText(
                        this@KaryaFormActivity,
                        "Gagal menyimpan: HTTP ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {
                binding.btnSimpanKarya.isEnabled = true

                Toast.makeText(
                    this@KaryaFormActivity,
                    "Kesalahan: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
