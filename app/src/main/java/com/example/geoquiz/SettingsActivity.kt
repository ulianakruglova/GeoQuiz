package com.example.geoquiz

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.geoquiz.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {
    private var _binding: ActivitySettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = getSharedPreferences("GeoQuizPrefs", MODE_PRIVATE)

        // Проверяем текущую тему
        val currentNightMode = resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK
        binding.switchTheme.isChecked = currentNightMode == android.content.res.Configuration.UI_MODE_NIGHT_YES

        binding.switchTheme.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }

        binding.btnBack.setOnClickListener { finish() }

        binding.btnResetProgress.setOnClickListener {
            val userId = prefs.getInt("USER_ID", -1)
            if (userId != -1) {
                val dbHelper = DatabaseHelper(this)
                dbHelper.resetUserProgress(userId)
            }
            prefs.edit().putInt("CURRENT_LEVEL", 1).apply()
            Toast.makeText(this, "Прогресс сброшен", Toast.LENGTH_SHORT).show()
        }

        binding.btnAbout.setOnClickListener {
            startActivity(Intent(this, AuthorActivity::class.java))
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}