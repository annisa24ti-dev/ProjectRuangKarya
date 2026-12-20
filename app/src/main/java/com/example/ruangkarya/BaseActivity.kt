package com.example.ruangkarya

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.ruangkarya.cart.CartFragment
import com.example.ruangkarya.databinding.ActivityBaseBinding
import com.example.ruangkarya.home.HomeFragment
import com.example.ruangkarya.karya.KaryaFragment
import com.example.ruangkarya.message.MessageFragment
import com.example.ruangkarya.profile.MoreFragment

class BaseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBaseBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityBaseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.mainToolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        binding.tvToolbarTitle.text = "RuangKarya"

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )
            // Pastikan area status bar di atas toolbar berwarna terracotta menyatu
            binding.root.setBackgroundColor(getColor(R.color.terracotta))
            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                0
            )
            insets
        }

        if (savedInstanceState == null) {
            replaceFragment(HomeFragment())
            binding.bottomNavView.selectedItemId = R.id.home
        }

        binding.bottomNavView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.home -> {
                    binding.tvToolbarTitle.text = "RuangKarya"
                    replaceFragment(HomeFragment())
                    true
                }

                R.id.message -> {
                    binding.tvToolbarTitle.text = "Pesan"
                    replaceFragment(MessageFragment())
                    true
                }

                R.id.karya -> {
                    binding.tvToolbarTitle.text = "Karya Saya"
                    replaceFragment(KaryaFragment())
                    true
                }

                R.id.cart -> {
                    binding.tvToolbarTitle.text = "Keranjang"
                    replaceFragment(CartFragment())
                    true
                }

                R.id.more -> {
                    binding.tvToolbarTitle.text = "Profil"
                    replaceFragment(MoreFragment())
                    true
                }

                else -> false
            }
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(binding.fragmentContainer.id, fragment)
            .commit()
    }
}
