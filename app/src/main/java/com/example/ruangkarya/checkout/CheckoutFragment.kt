package com.example.ruangkarya.checkout

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.ruangkarya.data.AppDatabase
import com.example.ruangkarya.data.entity.OrderEntity
import com.example.ruangkarya.data.entity.OrderItemEntity
import com.example.ruangkarya.databinding.FragmentCheckoutBinding
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class CheckoutFragment : Fragment() {

    private var _binding: FragmentCheckoutBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: AppDatabase

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCheckoutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        db = AppDatabase.getInstance(requireContext())

        // Isi otomatis nama & nomor WA penerima dari sesi/preferensi
        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val savedName = sharedPref.getString("username", "") ?: ""
        val savedPhone = sharedPref.getString("phone", "") ?: ""
        if (savedName.isNotBlank() && binding.etRecipientName.text.isNullOrBlank()) {
            binding.etRecipientName.setText(savedName)
        }
        if (savedPhone.isNotBlank() && binding.etRecipientPhone.text.isNullOrBlank()) {
            binding.etRecipientPhone.setText(savedPhone)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            val items = db.cartDao().getAll()
            val total = db.cartDao().getTotal()

            binding.tvCheckoutItems.text = if (items.isEmpty()) {
                "Belum ada produk di keranjang."
            } else {
                items.joinToString("\n") {
                    "• ${it.namaKarya} x${it.jumlah} = ${rupiah(it.harga * it.jumlah)}"
                }
            }

            binding.tvCheckoutTotal.text = rupiah(total)
        }

        binding.btnConfirmOrder.setOnClickListener {
            confirmOrder()
        }
    }

    private fun confirmOrder() {
        val nama = binding.etRecipientName.text.toString().trim()
        val phone = binding.etRecipientPhone.text.toString().trim()
        val alamat = binding.etRecipientAddress.text.toString().trim()

        binding.tilRecipientName.error = null
        binding.tilRecipientPhone.error = null
        binding.tilRecipientAddress.error = null

        var valid = true
        if (nama.isEmpty()) {
            binding.tilRecipientName.error = "Nama penerima wajib diisi"
            valid = false
        }
        if (phone.length < 9) {
            binding.tilRecipientPhone.error = "Masukkan nomor HP / WhatsApp yang valid"
            valid = false
        }
        if (alamat.length < 8) {
            binding.tilRecipientAddress.error = "Alamat pengiriman minimal 8 karakter"
            valid = false
        }
        if (!valid) return

        val metode = if (binding.rbTransfer.isChecked) {
            "Transfer Bank Manual"
        } else {
            "COD (Bayar di Tempat)"
        }

        viewLifecycleOwner.lifecycleScope.launch {
            val items = db.cartDao().getAll()

            if (items.isEmpty()) {
                Toast.makeText(requireContext(), "Keranjang kosong", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val total = items.sumOf { it.harga * it.jumlah }

            val orderId = db.orderDao().insert(
                OrderEntity(totalHarga = total)
            )

            val orderItems = items.map {
                OrderItemEntity(
                    orderId = orderId,
                    productId = it.productId,
                    namaKarya = it.namaKarya,
                    harga = it.harga,
                    jumlah = it.jumlah
                )
            }

            db.orderItemDao().insertAll(orderItems)
            db.cartDao().clear()

            AlertDialog.Builder(requireContext())
                .setTitle("Pesanan Berhasil Dibuat! (#$orderId)")
                .setMessage(
                    "Penerima: $nama\n" +
                        "No. HP: $phone\n" +
                        "Alamat: $alamat\n" +
                        "Metode: $metode\n\n" +
                        "Total: ${rupiah(total)}\n\n" +
                        "Pesanan dicatat secara lokal. Tidak ada pembayaran online otomatis pada versi ini."
                )
                .setCancelable(false)
                .setPositiveButton("Selesai") { _, _ ->
                    parentFragmentManager.popBackStack()
                }
                .show()
        }
    }

    private fun rupiah(value: Double): String {
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
            .format(value).replace(",00", "")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
