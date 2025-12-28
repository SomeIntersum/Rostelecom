package com.example.rostelecom

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import dagger.hilt.android.AndroidEntryPoint
import androidx.navigation.fragment.NavHostFragment
import android.view.View

/**
 * Единственный Activity-хост для фрагментов и навигации.
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Устанавливаем layout с NavHostFragment и BottomNavigationView
        setContentView(R.layout.activity_main)

        // Находим BottomNavigationView
        val navView: BottomNavigationView = findViewById(R.id.nav_view)

        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        navView.setupWithNavController(navController)
        navController.addOnDestinationChangedListener { _, destination, _ ->
            val hideBottomBar = destination.id == R.id.loginFragment || destination.id == R.id.splashFragment
            navView.visibility = if (hideBottomBar) View.GONE else View.VISIBLE
        }

    }
}
