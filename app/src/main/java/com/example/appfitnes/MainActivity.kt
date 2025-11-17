package com.example.appfitnes

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.appfitnes.data.database.AppDatabase
import com.example.appfitnes.ui.diet.DietFragment
import com.example.appfitnes.ui.main.MainScreenFragment
import com.example.appfitnes.ui.onboarding.OnboardingActivity
import com.example.appfitnes.ui.profile.ProfileFragment // ¡IMPORTAMOS EL FRAGMENTO DE PERFIL!
import com.example.appfitnes.ui.report.ReportFragment
import com.example.appfitnes.ui.routine.RoutineFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycleScope.launch {
            val user = AppDatabase.getDatabase(this@MainActivity).userDao().getUser()
            if (user == null) {
                val intent = Intent(this@MainActivity, OnboardingActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                setupMainActivity()
            }
        }
    }

    private fun setupMainActivity() {
        setContentView(R.layout.activity_main)

        val bottomNavView = findViewById<BottomNavigationView>(R.id.bottom_nav_view)

        bottomNavView.setOnItemSelectedListener { item ->
            var selectedFragment: Fragment? = null
            when (item.itemId) {
                R.id.navigation_main -> selectedFragment = MainScreenFragment()
                R.id.navigation_routine -> selectedFragment = RoutineFragment()
                R.id.navigation_diet -> selectedFragment = DietFragment()
                R.id.navigation_report -> selectedFragment = ReportFragment()
                // ¡CAMBIO CLAVE! La pestaña de Ajustes ahora muestra el Perfil.
                R.id.navigation_settings -> selectedFragment = ProfileFragment()
            }

            if (selectedFragment != null) {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, selectedFragment)
                    .commit()
            }
            true
        }

        bottomNavView.selectedItemId = R.id.navigation_main
    }
}
