package com.example.ruangkarya.profile

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.ruangkarya.LoginActivity
import com.example.ruangkarya.data.AppDatabase
import com.example.ruangkarya.databinding.FragmentMoreBinding
import com.example.ruangkarya.home.tutorial.TutorialActivity
import com.example.ruangkarya.home.webview.WebViewActivity
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MoreFragment : Fragment() {

    private var _binding: FragmentMoreBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sharedPref = requireContext().getSharedPreferences(
            "user_pref",
            Context.MODE_PRIVATE
        )

        val username = sharedPref.getString("username", "Pengguna") ?: "Pengguna"
        val email = sharedPref.getString("email", "Email belum tersedia") ?: "Email belum tersedia"

        binding.tvProfileName.text = username
        binding.tvProfileEmail.text = email
        binding.tvProfileInitial.text = username.firstOrNull()?.uppercaseChar()?.toString() ?: "R"

        binding.cardProfileInfo.setOnClickListener {
            showProfileInfoDialog(username, email)
        }

        binding.cardOrderHistory.setOnClickListener {
            showOrderHistoryDialog()
        }

        binding.cardCraftPortal.setOnClickListener {
            startActivity(Intent(requireContext(), WebViewActivity::class.java))
        }

        binding.cardHelpSettings.setOnClickListener {
            showHelpSettingsDialog()
        }

        binding.btnLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun showProfileInfoDialog(username: String, email: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Informasi Profil")
            .setMessage(
                "Nama Pengguna : $username\n" +
                    "Email         : $email\n" +
                    "Status Sesi   : Aktif (SharedPreferences)\n" +
                    "Aplikasi      : RuangKarya v1.0"
            )
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun showOrderHistoryDialog() {
        val db = AppDatabase.getInstance(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            val orders = db.orderDao().getAll()
            val message = if (orders.isEmpty()) {
                "Belum ada pesanan yang tersimpan. Silakan tambahkan produk ke keranjang dan lakukan checkout."
            } else {
                val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
                val rupiah = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
                orders.joinToString("\n\n") { order ->
                    val tgl = dateFormat.format(Date(order.tanggal))
                    val totalStr = rupiah.format(order.totalHarga).replace(",00", "")
                    "Pesanan #${order.id}\nTanggal: $tgl\nTotal: $totalStr"
                }
            }

            AlertDialog.Builder(requireContext())
                .setTitle("Riwayat Pesanan")
                .setMessage(message)
                .setPositiveButton("Tutup", null)
                .show()
        }
    }

    private fun showHelpSettingsDialog() {
        val options = arrayOf(
            "Tutorial Penggunaan Aplikasi",
            "Buka Portal Kerajinan Indonesia",
            "Tentang RuangKarya"
        )

        AlertDialog.Builder(requireContext())
            .setTitle("Bantuan dan Pengaturan")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> startActivity(Intent(requireContext(), TutorialActivity::class.java))
                    1 -> startActivity(Intent(requireContext(), WebViewActivity::class.java))
                    2 -> AlertDialog.Builder(requireContext())
                        .setTitle("Tentang RuangKarya")
                        .setMessage(
                            "RuangKarya adalah marketplace produk kreatif lokal (Kriya, Fashion, dan Kuliner) " +
                                "berbasis Android Kotlin dengan Room Database dan Supabase REST API.\n\n" +
                                "Versi 1.0"
                        )
                        .setPositiveButton("OK", null)
                        .show()
                }
            }
            .setNegativeButton("Tutup", null)
            .show()
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Keluar Akun")
            .setMessage("Apakah kamu yakin ingin keluar dari akun?")
            .setPositiveButton("Ya") { _, _ ->
                requireContext().getSharedPreferences(
                    "user_pref",
                    Context.MODE_PRIVATE
                ).edit().clear().apply()

                val intent = Intent(requireContext(), LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            .setNegativeButton("Tidak", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
