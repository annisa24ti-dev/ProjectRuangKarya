package com.example.ruangkarya.message

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import com.example.ruangkarya.home.tutorial.TutorialActivity
import com.example.ruangkarya.R
import com.example.ruangkarya.databinding.FragmentMessageBinding
class MessageFragment : Fragment() {

    private var _binding: FragmentMessageBinding? = null
    private val binding get() = _binding!!

    private val messageList = listOf(
        MessageModel("Admin RuangKarya", "Selamat datang! Ada pertanyaan seputar pesanan atau karya lokal?", ""),
        MessageModel("Studio Kriya Alya", "Vas keramik motif daun masih ready 4 pcs, siap kirim hari ini.", ""),
        MessageModel("Batik & Tenun Budi", "Ukuran M dan L tersedia, boleh request bungkus kado gratis.", ""),
        MessageModel("Dapur Rasa Citra", "Paket kue kering lokal sudah dikemas rapi dengan bubble wrap.", ""),
        MessageModel("Kayu Ukir Dika", "Custom grafir nama pada talenan kayu butuh proses 2 hari kerja.", ""),
        MessageModel("Rajut Cantik Eka", "Tas rajut warna terracotta sedang promo minggu ini!", ""),
        MessageModel("Galeri Fajar", "Terima kasih sudah memesan di RuangKarya, paket segera diantar.", ""),
        MessageModel("Aksesoris Gita", "Kalung manik etnik cocok dipadukan dengan busana kasual.", ""),
        MessageModel("Kriya Alam Hana", "Produk daur ulang kami menggunakan bahan ramah lingkungan.", ""),
        MessageModel("Kuliner Irfan", "Stok keripik rempah khas daerah baru saja diperbarui.", "")
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMessageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Pasang Menu Info via MenuProvider pada toolbar utama BaseActivity
        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_message, menu)
            }


            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {

                    R.id.action_info -> {
                        startActivity(
                            Intent(requireContext(), TutorialActivity::class.java)
                        )
                        true
                    }

                    R.id.action_simple_list -> {
                        startActivity(
                            Intent(requireContext(), SimpleListActivity::class.java)
                        )
                        true
                    }

                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)

        val adapter = MessageAdapter(requireContext(), messageList)
        binding.listMessageItems.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}