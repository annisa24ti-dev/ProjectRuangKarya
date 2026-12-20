package com.example.ruangkarya.karya

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ruangkarya.data.api.RetrofitClient
import com.example.ruangkarya.data.model.Karya
import com.example.ruangkarya.databinding.FragmentKaryaBinding
import kotlinx.coroutines.launch

class KaryaFragment : Fragment() {

    private var _binding: FragmentKaryaBinding? = null
    private val binding get() = _binding!!

    private val supabaseKaryaList = mutableListOf<Karya>()

    private lateinit var supabaseAdapter: KaryaSupabaseAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKaryaBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupButtonTambah()

        muatKaryaDariSupabase()
    }

    private fun setupRecyclerView() {
        supabaseAdapter = KaryaSupabaseAdapter(
            karyaList = supabaseKaryaList,

            onDelete = { karya ->
                hapusKaryaDariSupabase(karya)
            },

            onEdit = { karya ->
                bukaFormEdit(karya)
            }
        )

        binding.rvKarya.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = supabaseAdapter
        }
    }

    private fun setupButtonTambah() {
        binding.fabTambahKarya.setOnClickListener {
            val intent = Intent(
                requireContext(),
                KaryaFormActivity::class.java
            )

            startActivity(intent)
        }
    }

    // GET: Mengambil data karya dari Supabase
    private fun muatKaryaDariSupabase() {
        viewLifecycleOwner.lifecycleScope.launch {

            binding.tvKaryaInfo.text = "Memuat data karya..."

            try {
                val data = RetrofitClient.karyaService.getKarya(
                    apiKey = RetrofitClient.API_KEY,
                    authorization = "Bearer ${RetrofitClient.API_KEY}"
                )

                supabaseAdapter.updateData(data)

                binding.tvKaryaInfo.text =
                    "Total karya dari Supabase: ${data.size}"

            } catch (e: Exception) {
                binding.tvKaryaInfo.text =
                    "Gagal mengambil data: ${e.localizedMessage}"
            }
        }
    }

    // EDIT: Membuka form edit
    private fun bukaFormEdit(karya: Karya) {
        val intent = Intent(
            requireContext(),
            KaryaFormActivity::class.java
        ).apply {
            putExtra("karya_id", karya.id)
            putExtra("nama_karya", karya.namaKarya)
            putExtra("kategori", karya.kategori)
            putExtra("harga", karya.harga)
            putExtra("deskripsi", karya.deskripsi)
            putExtra("pengrajin_id", karya.pengrajinId)
        }

        startActivity(intent)
    }

    // DELETE: Menghapus karya dari Supabase
    private fun hapusKaryaDariSupabase(karya: Karya) {
        viewLifecycleOwner.lifecycleScope.launch {

            binding.tvKaryaInfo.text = "Menghapus karya..."

            try {
                RetrofitClient.karyaService.deleteKarya(
                apiKey = RetrofitClient.API_KEY,
                authorization = "Bearer ${RetrofitClient.API_KEY}",
                idFilter = "eq.${karya.id}"
            )

                binding.tvKaryaInfo.text =
                    "Karya berhasil dihapus."

                muatKaryaDariSupabase()

            } catch (e: Exception) {
                binding.tvKaryaInfo.text =
                    "Gagal menghapus karya: ${e.localizedMessage}"
            }
        }
    }

    override fun onResume() {
        super.onResume()

        if (_binding != null && ::supabaseAdapter.isInitialized) {
            muatKaryaDariSupabase()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
