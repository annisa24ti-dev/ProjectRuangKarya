package com.example.ruangkarya.cart

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ruangkarya.checkout.CheckoutFragment
import com.example.ruangkarya.data.AppDatabase
import com.example.ruangkarya.data.entity.CartEntity
import com.example.ruangkarya.databinding.FragmentCartBinding
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: AppDatabase
    private lateinit var adapter: CartAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        db = AppDatabase.getInstance(requireContext())

        adapter = CartAdapter(
            emptyList(),
            onPlus = { updateQuantity(it, it.jumlah + 1) },
            onMinus = {
                if (it.jumlah > 1) updateQuantity(it, it.jumlah - 1)
            },
            onDelete = {
                viewLifecycleOwner.lifecycleScope.launch {
                    db.cartDao().delete(it.productId)
                    loadCart()
                }
            }
        )

        binding.recyclerCart.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerCart.adapter = adapter

        binding.btnGoCheckout.setOnClickListener {
            if (adapter.itemCount == 0) {
                Toast.makeText(requireContext(), "Keranjang masih kosong", Toast.LENGTH_SHORT).show()
            } else {
                val fragment = CheckoutFragment()
                parentFragmentManager.beginTransaction()
                    .replace(com.example.ruangkarya.R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit()
            }
        }

        loadCart()
    }

    private fun updateQuantity(item: CartEntity, quantity: Int) {
        viewLifecycleOwner.lifecycleScope.launch {
            db.cartDao().insert(item.copy(jumlah = quantity))
            loadCart()
        }
    }

    private fun loadCart() {
        viewLifecycleOwner.lifecycleScope.launch {
            val items = db.cartDao().getAll()
            adapter.updateData(items)

            binding.tvCartEmpty.visibility =
                if (items.isEmpty()) View.VISIBLE else View.GONE

            binding.tvCartTotal.text = rupiah(db.cartDao().getTotal())
        }
    }

    private fun rupiah(value: Double): String {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
            .format(value).replace(",00", "")
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) loadCart()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
