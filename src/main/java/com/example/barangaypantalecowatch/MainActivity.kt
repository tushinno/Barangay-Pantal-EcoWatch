package com.example.barangaypantalecowatch

import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bottomNav = findViewById(R.id.bottom_nav)

        // 1. Load HomeFragment by default
        if (savedInstanceState == null) {
            loadFragment(HomeFragment())
        }

        // 2. Updated Bottom Navigation Logic
        bottomNav.setOnItemSelectedListener { item ->
            val fragment = when (item.itemId) {
                R.id.nav_home -> HomeFragment()
                // REPLACED nav_report with nav_my_reports
                R.id.nav_my_reports -> MyReportsFragment()
                R.id.nav_notice -> NoticeFragment()
                else -> null
            }

            fragment?.let {
                loadFragment(it)
                true
            } ?: false
        }

        // 3. Profile/Account Icon Logic
        val profileBtn = findViewById<ImageView>(R.id.btn_profile_settings)
        profileBtn.setOnClickListener {
            // Uncheck bottom nav items to indicate we are in a sub-setting page
            uncheckBottomNav()

            // Open ProfileFragment
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, ProfileFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    /**
     * Helper function to handle fragment transactions smoothly
     */
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    /**
     * Public function so HomeFragment can call it when the FAB is clicked
     */
    fun uncheckBottomNav() {
        bottomNav.menu.setGroupCheckable(0, true, false)
        for (i in 0 until bottomNav.menu.size()) {
            bottomNav.menu.getItem(i).isChecked = false
        }
        bottomNav.menu.setGroupCheckable(0, true, true)
    }
}