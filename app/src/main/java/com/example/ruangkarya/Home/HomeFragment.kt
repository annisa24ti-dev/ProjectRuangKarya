package com.example.ruangkarya.home

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.text.Editable
import android.text.TextWatcher
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ruangkarya.DetailActivity
import com.example.ruangkarya.data.api.RetrofitClient
import com.example.ruangkarya.data.model.Karya
import com.example.ruangkarya.databinding.FragmentHomeBinding
import com.example.ruangkarya.home.tutorial.NinthActivity
import com.example.ruangkarya.home.webview.WebViewActivity
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.text.NumberFormat
import java.util.Locale

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var productAdapter: ProductAdapter

    private var allProducts = listOf<ProductModel>()
    private var selectedCategory = "Semua"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(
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

        setupGreeting()
        setupRecyclerView()
        setupTabLayout()
        setupSearch()

        binding.btnOpenWebView.setOnClickListener {
            startActivity(
                Intent(requireContext(), WebViewActivity::class.java)
            )
        }

        binding.btnExploreComponents.setOnClickListener {
            startActivity(
                Intent(requireContext(), NinthActivity::class.java)
            )
        }

        loadProductsFromSupabase()
    }

    private fun setupGreeting() {
        val sharedPref = requireContext().getSharedPreferences(
            "user_pref",
            Context.MODE_PRIVATE
        )

        val username = sharedPref.getString("username", "Pengguna")
        binding.tvGreeting.text = "Selamat datang, $username!"
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdapter(emptyList()) { product ->

            val intent = Intent(
                requireContext(),
                DetailActivity::class.java
            ).apply {
                putExtra("karya_id", product.id)
                putExtra("judul", product.name)
                putExtra("kategori", product.category)
                putExtra("harga", product.priceValue)
                putExtra("gambar_url", product.gambarUrl)
                putExtra(
                    "deskripsi",
                    "Kategori: ${product.category}\n" +
                            "Harga: ${product.price}\n\n" +
                            (product.description
                                ?: "Produk ini merupakan salah satu karya lokal di RuangKarya.")
                )
            }

            startActivity(intent)
        }

        binding.recyclerProducts.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = productAdapter
            setHasFixedSize(true)
        }
    }

    private fun setupTabLayout() {
        val categories = listOf(
            "Semua",
            "Kriya",
            "Fashion",
            "Kuliner"
        )

        categories.forEach { category ->
            binding.tabLayoutCategory.addTab(
                binding.tabLayoutCategory.newTab().setText(category)
            )
        }

        binding.tabLayoutCategory.addOnTabSelectedListener(
            object : com.google.android.material.tabs.TabLayout
            .OnTabSelectedListener {

                override fun onTabSelected(
                    tab: com.google.android.material.tabs.TabLayout.Tab?
                ) {
                    selectedCategory = tab?.text?.toString() ?: "Semua"
                    filterProducts()
                }

                override fun onTabUnselected(
                    tab: com.google.android.material.tabs.TabLayout.Tab?
                ) {}

                override fun onTabReselected(
                    tab: com.google.android.material.tabs.TabLayout.Tab?
                ) {}
            }
        )
    }

    private fun setupSearch() {
        binding.etSearchProduct.addTextChangedListener(
            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}
                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    filterProducts()
                }
                override fun afterTextChanged(s: Editable?) {}
            }
        )
    }

    private fun loadProductsFromSupabase() {
        viewLifecycleOwner.lifecycleScope.launch {
            showStatus("Memuat produk dari Supabase...")

            try {
                val data = RetrofitClient.karyaService.getKarya(
                    apiKey = RetrofitClient.API_KEY,
                    authorization = "Bearer ${RetrofitClient.API_KEY}"
                )

                allProducts = data.map { karya ->
                    karyaToProduct(karya)
                }

                filterProducts()

                if (allProducts.isEmpty()) {
                    showStatus("Belum ada produk yang tersedia.")
                } else {
                    binding.tvHomeStatus.visibility = View.GONE
                }

                Log.d(
                    "SUPABASE",
                    "Berhasil mengambil ${data.size} produk"
                )

            } catch (e: Exception) {
                Log.e("SUPABASE", "Gagal mengambil produk", e)

                val errorMessage = when (e) {
                    is HttpException -> {
                        "HTTP ${e.code()}: ${
                            e.response()?.errorBody()?.string()
                        }"
                    }

                    else -> {
                        e.localizedMessage ?: "Kesalahan tidak diketahui"
                    }
                }

                showStatus("Gagal mengambil produk:\n$errorMessage")
            }
        }
    }

    private fun karyaToProduct(karya: Karya): ProductModel {
        val formatter = NumberFormat.getCurrencyInstance(
            Locale.forLanguageTag("id-ID")
        )

        val formattedPrice = formatter
            .format(karya.harga)
            .replace(",00", "")

        val emoji = when (karya.kategori.lowercase(Locale.ROOT)) {
            "kriya" -> "🏺"
            "fashion" -> "👜"
            "kuliner" -> "🍪"
            else -> "🛍️"
        }

        return ProductModel(
            id = karya.id,
            name = karya.namaKarya,
            category = karya.kategori,
            price = formattedPrice,
            emoji = emoji,
            description = karya.deskripsi,
            gambarUrl = karya.gambarUrl,
            priceValue = karya.harga
        )
    }

    private fun filterProducts() {
        val keyword = binding.etSearchProduct.text
            .toString()
            .trim()

        val filtered = allProducts.filter { product ->

            val matchesCategory =
                selectedCategory == "Semua" ||
                        product.category.equals(
                            selectedCategory,
                            ignoreCase = true
                        )

            val matchesKeyword =
                product.name.contains(
                    keyword,
                    ignoreCase = true
                ) ||
                        product.category.contains(
                            keyword,
                            ignoreCase = true
                        )

            matchesCategory && matchesKeyword
        }

        productAdapter.updateData(filtered)

        if (allProducts.isNotEmpty()) {
            if (filtered.isEmpty()) {
                showStatus("Produk tidak ditemukan.")
            } else {
                binding.tvHomeStatus.visibility = View.GONE
            }
        }
    }

    private fun showStatus(message: String) {
        binding.tvHomeStatus.text = message
        binding.tvHomeStatus.visibility = View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
