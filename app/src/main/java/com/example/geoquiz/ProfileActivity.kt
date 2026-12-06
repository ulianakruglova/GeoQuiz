package com.example.geoquiz

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.geoquiz.databinding.ActivityProfileBinding

class ProfileActivity : AppCompatActivity() {
    private var _binding: ActivityProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = getSharedPreferences("GeoQuizPrefs", MODE_PRIVATE)
        val userId = prefs.getInt("USER_ID", -1)
        val currentLevel = prefs.getInt("CURRENT_LEVEL", 1)

        if (userId != -1) {
            // --- АВТОРИЗОВАННЫЙ ПОЛЬЗОВАТЕЛЬ ---
            binding.tvProfileNick.visibility = android.view.View.VISIBLE
            binding.btnExit.visibility = android.view.View.VISIBLE
            binding.btnLogin.visibility = android.view.View.GONE

            val dbHelper = DatabaseHelper(this)
            val profile = dbHelper.getUserProfile(userId)

            binding.tvProfileNick.text = "Ник: ${profile[0]}"
            binding.tvProfileScore.text = "Общие очки: ${profile[2]}"

            if (profile[3].isNotEmpty()) {
                binding.tvCurrentLevel.text = "Статус: Игра полностью пройдена!"
                binding.tvFinishDate.text = "Дата завершения: ${profile[3]}"
            } else {
                binding.tvCurrentLevel.text = "Текущий уровень: $currentLevel"
                binding.tvFinishDate.text = "Дата завершения: нет"
            }

            binding.btnExit.setOnClickListener {
                prefs.edit().clear().apply()
                startActivity(Intent(this, MainActivity::class.java))
                finishAffinity()
            }

        } else {
            // --- ГОСТЬ ---
            binding.tvProfileNick.visibility = android.view.View.GONE
            binding.btnExit.visibility = android.view.View.GONE
            binding.btnLogin.visibility = android.view.View.VISIBLE

            binding.tvProfileScore.text = "Вы играете в режиме гостя"
            binding.tvCurrentLevel.text = "Текущий уровень: $currentLevel"
            binding.tvFinishDate.text = "Дата завершения: нет"

            binding.btnLogin.setOnClickListener {
                startActivity(Intent(this, RegisterActivity::class.java))
                finish()
            }
        }

        binding.btnBack.setOnClickListener { finish() }

        binding.btnReset.setOnClickListener {
            prefs.edit().putInt("CURRENT_LEVEL", 1).apply()
            if (userId != -1) {
                DatabaseHelper(this).resetUserProgress(userId)
            }
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}