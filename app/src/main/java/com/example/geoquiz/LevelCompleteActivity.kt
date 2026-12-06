package com.example.geoquiz

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.geoquiz.databinding.ActivityLevelCompleteBinding

class LevelCompleteActivity : AppCompatActivity() {

    private var _binding: ActivityLevelCompleteBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityLevelCompleteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val levelScore = intent.getDoubleExtra("LEVEL_SCORE", 0.0)
        val currentLevel = intent.getIntExtra("CURRENT_LEVEL", 1)
        val userId = getSharedPreferences("GeoQuizPrefs", Context.MODE_PRIVATE).getInt("USER_ID", -1)

        binding.tvLevelScore.text = "Вы набрали: ${String.format("%.1f", levelScore)} очков"

        binding.btnNextLevel.setOnClickListener {
            if (currentLevel < 3) {
                // Если не последний уровень, переходим на MainActivity и передаем следующий уровень
                val intent = Intent(this, MainActivity::class.java)
                intent.putExtra("LEVEL", currentLevel + 1)
                startActivity(intent)
                finish()
            } else {
                // Если это был 3-й уровень, игра полностью пройдена
                val intent = Intent(this, ResultActivity::class.java)
                // Для итогового экрана возьмем общий счет из профиля
                val dbHelper = DatabaseHelper(this)
                val (_, _, totalScore) = dbHelper.getUserProfile(userId)
                intent.putExtra("SCORE", totalScore)
                intent.putExtra("TOTAL", 17) // Всего вопросов
                startActivity(intent)
                finish()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}