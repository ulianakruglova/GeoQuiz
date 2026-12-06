package com.example.geoquiz

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.geoquiz.databinding.ActivityResultBinding
import java.util.Locale

class ResultActivity : AppCompatActivity() {

    private var _binding: ActivityResultBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val score = intent.getDoubleExtra("SCORE", 0.0)
        val total = intent.getIntExtra("TOTAL", 7)
        val time = intent.getDoubleExtra("TIME", 0.0)
        val level = intent.getIntExtra("LEVEL", 1)

        val prefs: SharedPreferences = getSharedPreferences("GeoQuizPrefs", MODE_PRIVATE)

        binding.tvResultScore.text = "Ваш результат: ${String.format(Locale.getDefault(), "%.1f", score)} из $total"
        binding.tvResultTime.text = String.format(Locale.getDefault(), "Затраченное время: %.1f сек.", time)

        // СПИСОК СЛУЧАЙНЫХ ФАКТОВ (РЕЗЕРВНЫЙ ВАРИАНТ)
        val facts = listOf(
            "Флаг Непала — единственный в мире государственный флаг непрямоугольной формы.",
            "На флаге Мозамбика изображен автомат Калашникова.",
            "Флаг Филиппин меняет цвета: в мирное время синяя полоса сверху, а в военное — красная.",
            "На флаге Бутана изображен белый дракон, который держит в лапах драгоценные камни.",
            "Флаг Дании считается самым старым действующим государственным флагом в мире."
        )

        // 1. СРАЗУ ПОКАЗЫВАЕМ РЕЗЕРВНЫЙ ФАКТ (ЧТОБЫ НЕ БЫЛО ПУСТО)
        binding.tvFact.text = "Интересный факт: ${facts.random()}"

        // 2. СКРЫВАЕМ КРУТИЛКУ, ПОКА НЕТ ЗАПРОСА
        binding.progressBarFact.isVisible = true
        binding.tvFact.isVisible = false

        // 3. ЗАПУСКАЕМ ЗАПРОС К API В ФОНЕ
        Thread {
            try {
                val url = java.net.URL("https://restcountries.com/v3.1/name/russia?fields=name,capital,population")
                val connection = url.openConnection() as java.net.HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 3000
                connection.readTimeout = 3000

                if (connection.responseCode == 200) {
                    val inputStream = connection.inputStream
                    val response = inputStream.bufferedReader().use { it.readText() }

                    if (response.contains("\"Moscow\"")) {
                        runOnUiThread {
                            binding.tvFact.text = "Столица России: Москва"
                            binding.progressBarFact.isVisible = false // Скрываем крутилку
                            binding.tvFact.isVisible = true // Показываем текст
                        }
                    } else {
                        showFallbackFact(facts)
                    }
                } else {
                    showFallbackFact(facts)
                }
                connection.disconnect()
            } catch (e: Exception) {
                showFallbackFact(facts)
            }
        }.start()

        // ЛОГИКА КНОПОК
        if (level >= 4) {
            binding.tvResultTitle.text = "Вы прошли все уровни! 🎉"
            binding.btnRestart.text = "Пройти заново"
            binding.btnRestart.setOnClickListener {
                prefs.edit().putInt("CURRENT_LEVEL", 1).apply()
                val userId = prefs.getInt("USER_ID", -1)
                if (userId != -1) {
                    DatabaseHelper(this).resetUserProgress(userId)
                }
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                finish()
            }
        } else if (level < 3) {
            binding.tvResultTitle.text = "Уровень $level пройден!"
            binding.btnRestart.text = "Перейти на уровень ${level + 1}"
            binding.btnRestart.setOnClickListener {
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                finish()
            }
        } else {
            binding.tvResultTitle.text = "Уровень 3 пройден!"
            binding.btnRestart.text = "Посмотреть финал"
            binding.btnRestart.setOnClickListener {
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                finish()
            }
        }

        binding.btnMenu.setOnClickListener {
            finish()
        }

        // ПОКАЗЫВАЕМ PUSH-УВЕДОМЛЕНИЕ
        val notificationHelper = NotificationHelper(this)
        val roundedScore = String.format(Locale.getDefault(), "%.1f", score)

        if (level < 4) {
            notificationHelper.showNotification("Уровень $level пройден!", "Ваш результат: $roundedScore очков. Переходите на уровень ${level + 1}!")
        } else {
            notificationHelper.showNotification("Вы прошли игру!", "Ваш финальный результат: $roundedScore очков!")
        }
    }

    private fun showFallbackFact(facts: List<String>) {
        runOnUiThread {
            binding.tvFact.text = "Интересный факт: ${facts.random()}"
            binding.progressBarFact.isVisible = false
            binding.tvFact.isVisible = true
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}