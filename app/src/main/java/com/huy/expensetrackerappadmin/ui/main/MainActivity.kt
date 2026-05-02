package com.huy.expensetrackerappadmin.ui.main

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.huy.expensetrackerappadmin.R
import com.huy.expensetrackerappadmin.databinding.ActivityMainBinding
import com.huy.expensetrackerappadmin.ui.home.HomeFragment
import com.huy.expensetrackerappadmin.ui.project.ProjectListFragment
import com.huy.expensetrackerappadmin.ui.sync.SyncFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            showHome()
        }

        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    showHome()
                    true
                }
                R.id.nav_project -> {
                    showProjects()
                    true
                }
                R.id.nav_sync -> {
                    showSync()
                    true
                }
                else -> false
            }
        }
    }

    private fun showHome() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, HomeFragment())
            .commit()
        if (binding.bottomNavigationView.selectedItemId != R.id.nav_home) {
            binding.bottomNavigationView.menu.findItem(R.id.nav_home).isChecked = true
        }
    }

    private fun showProjects() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, ProjectListFragment())
            .commit()
    }

    private fun showSync() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, SyncFragment())
            .commit()
    }
}
