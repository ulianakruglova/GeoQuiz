package com.example.geoquiz

import android.annotation.SuppressLint
import android.content.Intent
import android.content.SharedPreferences
import android.database.sqlite.SQLiteDatabase
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.geoquiz.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private var _binding: ActivityMainBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var prefs: SharedPreferences
    private var questionsList = mutableListOf<Question>()
    private var currentQuestionIndex = 0

    private var currentLevel = 1
    private var userId = -1

    private var score = 0.0
    private var answeredQuestions = mutableSetOf<Int>()
    private var isAnswered = false
    private var startTime: Long = 0

    private var questionStatus = mutableMapOf<Int, Boolean>()
    private var wrongButtonsForCurrentQuestion = mutableSetOf<Int>()

    // ПЕРЕМЕННАЯ ДЛЯ ФИКСАЦИИ ПОДСКАЗКИ
    private var isHintUsed = false

    private val handler = Handler(Looper.getMainLooper())
    private var autoNextRunnable: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ЗАПРОС РАЗРЕШЕНИЯ НА УВЕДОМЛЕНИЯ (Android 13+)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        prefs = getSharedPreferences("GeoQuizPrefs", MODE_PRIVATE)
        userId = prefs.getInt("USER_ID", -1)
        currentLevel = prefs.getInt("CURRENT_LEVEL", 1)

        // Если это гость,  не сбрасываем уровень принудительно.
        // Если он перезапустит игру, он продолжит с того места, где остановился (благодаря SharedPreferences).

        dbHelper = DatabaseHelper(this)

        // Проверка на завершение игры (для всех, включая гостя)
        if (currentLevel > 3) {
            val intent = Intent(this, ResultActivity::class.java)
            intent.putExtra("SCORE", 0.0)
            intent.putExtra("TOTAL", 5)
            intent.putExtra("TIME", 0.0)
            intent.putExtra("LEVEL", 4)
            startActivity(intent)
            finish()
            return
        }

        startTime = SystemClock.elapsedRealtime()

        if (savedInstanceState != null) {
            score = savedInstanceState.getDouble("SCORE", 0.0)
            currentQuestionIndex = savedInstanceState.getInt("INDEX", 0)
            val answeredArray = savedInstanceState.getIntegerArrayList("ANSWERED")
            if (answeredArray != null) {
                answeredQuestions.addAll(answeredArray)
            }
            val statusKeys = savedInstanceState.getIntegerArrayList("STATUS_KEYS")
            val statusValues = savedInstanceState.getBooleanArray("STATUS_VALUES")
            if (statusKeys != null && statusValues != null) {
                for (i in statusKeys.indices) {
                    questionStatus[statusKeys[i]] = statusValues[i]
                }
            }
        }

        loadQuestionsFromDatabase()

        if (questionsList.isNotEmpty()) {
            loadQuestion()
        }

        binding.btnProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        binding.btnLeaderboard.setOnClickListener {
            startActivity(Intent(this, LeaderboardActivity::class.java))
        }

        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        binding.btnExitLevel.setOnClickListener {
            if (userId != -1) dbHelper.addScoreToUser(userId, score)
            val intent = Intent(this, ResultActivity::class.java)
            intent.putExtra("SCORE", score)
            intent.putExtra("TOTAL", questionsList.size)
            intent.putExtra("TIME", (SystemClock.elapsedRealtime() - startTime) / 1000.0)
            intent.putExtra("LEVEL", currentLevel)
            startActivity(intent)
            finish()
        }

        binding.btnAuthor.setOnClickListener {
            startActivity(Intent(this, AuthorActivity::class.java))
        }

        binding.btnAnswer1.setOnClickListener { checkAnswer(0) }
        binding.btnAnswer2.setOnClickListener { checkAnswer(1) }
        binding.btnAnswer3.setOnClickListener { checkAnswer(2) }
        binding.btnAnswer4.setOnClickListener { checkAnswer(3) }

        // ЛОГИКА ПОДСКАЗКИ С ФИКСАЦИЕЙ
        binding.btnHint.setOnClickListener {
            val q = questionsList[currentQuestionIndex]
            val correctIdx = q.correctAnswerIndex
            val correctBtn = getButtonByIndex(correctIdx)

            correctBtn.setBackgroundResource(R.drawable.bg_button_green)
            correctBtn.setTextColor(Color.WHITE)
            isHintUsed = true // ЗАПОМИНАЕМ, ЧТО ПОДСКАЗКА ИСПОЛЬЗОВАНА

            if (!answeredQuestions.contains(q.id)) {
                answeredQuestions.add(q.id)
                questionStatus[q.id] = false
                score -= 0.2
                binding.tvScore.text = "Очки: ${String.format(Locale.getDefault(), "%.1f", score)}"
            }

            binding.btnHint.isVisible = false
            binding.btnNext.isVisible = true
            binding.btnNext.text = "Следующий вопрос"

            val progressValue = (answeredQuestions.size.toFloat() / questionsList.size * 100).toInt()
            binding.progressBar.progress = progressValue
        }

        binding.btnNext.setOnClickListener {
            autoNextRunnable?.let { handler.removeCallbacks(it) }
            goToNextQuestion()
        }

        binding.btnPrevLevel.setOnClickListener {
            if (currentQuestionIndex > 0) {
                autoNextRunnable?.let { handler.removeCallbacks(it) }
                currentQuestionIndex--
                loadQuestion()
            }
        }

        binding.btnNextLevel.setOnClickListener {
            if (currentQuestionIndex < questionsList.size - 1) {
                autoNextRunnable?.let { handler.removeCallbacks(it) }
                currentQuestionIndex++
                loadQuestion()
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putDouble("SCORE", score)
        outState.putInt("INDEX", currentQuestionIndex)
        outState.putIntegerArrayList("ANSWERED", ArrayList(answeredQuestions))

        val statusKeys = questionStatus.keys.toIntArray()
        val statusValues = questionStatus.values.toBooleanArray()
        outState.putIntegerArrayList("STATUS_KEYS", ArrayList(statusKeys.toList()))
        outState.putBooleanArray("STATUS_VALUES", statusValues)
    }

    @SuppressLint("Range")
    private fun loadQuestionsFromDatabase() {
        val db: SQLiteDatabase = dbHelper.readableDatabase
        val cursor = db.query(
            DatabaseHelper.TABLE_QUESTIONS,
            null,
            "${DatabaseHelper.COL_Q_LEVEL} = ?",
            arrayOf(currentLevel.toString()),
            null, null, null
        )

        questionsList.clear()
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndex(DatabaseHelper.COL_Q_ID))
                val flag = cursor.getInt(cursor.getColumnIndex(DatabaseHelper.COL_Q_FLAG))
                val qText = cursor.getString(cursor.getColumnIndex(DatabaseHelper.COL_Q_TEXT))
                val a1 = cursor.getString(cursor.getColumnIndex(DatabaseHelper.COL_Q_ANS_1))
                val a2 = cursor.getString(cursor.getColumnIndex(DatabaseHelper.COL_Q_ANS_2))
                val a3 = cursor.getString(cursor.getColumnIndex(DatabaseHelper.COL_Q_ANS_3))
                val a4 = cursor.getString(cursor.getColumnIndex(DatabaseHelper.COL_Q_ANS_4))
                val correct = cursor.getInt(cursor.getColumnIndex(DatabaseHelper.COL_Q_CORRECT))

                questionsList.add(Question(id, flag, qText, listOf(a1, a2, a3, a4), correct))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
    }

    private fun loadQuestion() {
        isAnswered = false
        isHintUsed = false // СБРАСЫВАЕМ ФЛАГ ПРИ НОВОМ ВОПРОСЕ
        wrongButtonsForCurrentQuestion.clear()
        val q = questionsList[currentQuestionIndex]

        resetButtons()

        binding.imageFlag.setImageResource(q.flagResId)
        binding.textQuestion.text = q.questionText

        val shuffledAnswers = q.answers.shuffled()
        val correctAnswerText = q.answers[q.correctAnswerIndex]

        binding.btnAnswer1.text = shuffledAnswers[0]
        binding.btnAnswer2.text = shuffledAnswers[1]
        binding.btnAnswer3.text = shuffledAnswers[2]
        binding.btnAnswer4.text = shuffledAnswers[3]

        val newCorrectIndex = shuffledAnswers.indexOf(correctAnswerText)
        questionsList[currentQuestionIndex] = q.copy(
            answers = shuffledAnswers,
            correctAnswerIndex = newCorrectIndex
        )

        binding.tvLevelCounter.text = "Уровень $currentLevel: ${currentQuestionIndex + 1} / ${questionsList.size}"
        binding.tvScore.text = "Очки: ${String.format(Locale.getDefault(), "%.1f", score)}"

        val progressValue = (answeredQuestions.size.toFloat() / questionsList.size * 100).toInt()
        binding.progressBar.progress = progressValue

        binding.tvResult.isVisible = false
        binding.btnNext.isVisible = false
        binding.btnHint.isVisible = false

        if (answeredQuestions.contains(q.id) && questionStatus[q.id] == false) {
            binding.btnHint.isVisible = true
            binding.btnNext.isVisible = true
            binding.btnNext.text = "Следующий вопрос"
            binding.tvResult.text = "Вопрос пройден с ошибкой"
            binding.tvResult.setTextColor(Color.parseColor("#C62828"))
            binding.tvResult.isVisible = true
        } else if (answeredQuestions.contains(q.id) && questionStatus[q.id] == true) {
            binding.btnNext.isVisible = true
            binding.btnNext.text = "Следующий вопрос"
            binding.tvResult.text = "Вы уже ответили верно!"
            binding.tvResult.setTextColor(Color.parseColor("#2E7D32"))
            binding.tvResult.isVisible = true
        }

        binding.btnPrevLevel.isEnabled = currentQuestionIndex > 0
        binding.btnNextLevel.isEnabled = currentQuestionIndex < questionsList.size - 1

        val slideIn = AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left)
        binding.btnAnswer1.startAnimation(slideIn)
        binding.btnAnswer2.startAnimation(slideIn)
        binding.btnAnswer3.startAnimation(slideIn)
        binding.btnAnswer4.startAnimation(slideIn)
    }

    private fun checkAnswer(selectedIndex: Int) {
        val q = questionsList[currentQuestionIndex]
        if (isAnswered || answeredQuestions.contains(q.id)) return

        val selectedBtn = getButtonByIndex(selectedIndex)

        if (selectedIndex == q.correctAnswerIndex) {
            isAnswered = true
            answeredQuestions.add(q.id)
            questionStatus[q.id] = true

            selectedBtn.setBackgroundResource(R.drawable.bg_button_green)
            selectedBtn.setTextColor(Color.WHITE)

            binding.tvResult.text = "Правильно!"
            binding.tvResult.setTextColor(Color.parseColor("#2E7D32"))
            binding.tvResult.isVisible = true

            score += 1.0
            binding.tvScore.text = "Очки: ${String.format(Locale.getDefault(), "%.1f", score)}"

            binding.btnNext.isVisible = false
            binding.btnHint.isVisible = false

            disableAllButtons()
            autoNextRunnable = Runnable { goToNextQuestion() }
            handler.postDelayed(autoNextRunnable!!, 1500)

        } else {
            score -= 0.2
            binding.tvScore.text = "Очки: ${String.format(Locale.getDefault(), "%.1f", score)}"

            wrongButtonsForCurrentQuestion.add(selectedIndex)

            selectedBtn.setBackgroundResource(R.drawable.bg_button_wrong)
            selectedBtn.setTextColor(Color.WHITE)
            binding.tvResult.text = "Неправильно!"
            binding.tvResult.setTextColor(Color.parseColor("#C62828"))
            binding.tvResult.isVisible = true

            disableAllButtons()
            binding.btnHint.isVisible = true

            handler.postDelayed({
                resetButtons()
                isAnswered = false
            }, 1500)
        }
    }

    private fun disableAllButtons() {
        binding.btnAnswer1.isEnabled = false
        binding.btnAnswer2.isEnabled = false
        binding.btnAnswer3.isEnabled = false
        binding.btnAnswer4.isEnabled = false
    }

    private fun goToNextQuestion() {
        val nextUnansweredIndex = questionsList.indexOfFirst { !answeredQuestions.contains(it.id) }

        if (nextUnansweredIndex != -1) {
            currentQuestionIndex = nextUnansweredIndex
            loadQuestion()
        } else {
            val endTime = SystemClock.elapsedRealtime()
            val timeElapsed = (endTime - startTime) / 1000.0

            if (userId != -1) {
                dbHelper.addScoreToUser(userId, score)

                // ЗАМЕНЕННЫЙ БЛОК: ОТПРАВЛЯЕМ В FIREBASE
                val profile = dbHelper.getUserProfile(userId)
                val nick = profile[0] // Ник находится на 0-й позиции в списке
                dbHelper.syncWithFirebase(userId, nick, score)
            }

            if (currentLevel == 3) {
                if (userId != -1) {
                    prefs.edit().putInt("CURRENT_LEVEL", 4).apply()
                    val dateFormat = java.text.SimpleDateFormat("dd.MM.yyyy HH:mm", java.util.Locale.getDefault())
                    val currentDate = dateFormat.format(java.util.Date())
                    dbHelper.finishGame(userId, score, currentDate)
                } else {
                    prefs.edit().putInt("CURRENT_LEVEL", 1).apply() // Гость прошел все 3 уровня - начинаем заново
                }
            } else {
                // ПЕРЕХОД НА СЛЕДУЮЩИЙ УРОВЕНЬ ДЛЯ ВСЕХ (ВКЛЮЧАЯ ГОСТЯ)
                prefs.edit().putInt("CURRENT_LEVEL", currentLevel + 1).apply()
            }

            val intent = Intent(this, ResultActivity::class.java)
            intent.putExtra("SCORE", score)
            intent.putExtra("TOTAL", questionsList.size)
            intent.putExtra("TIME", timeElapsed)
            intent.putExtra("LEVEL", if (currentLevel == 3) 4 else currentLevel)
            startActivity(intent)
            finish()
        }
    }

    private fun resetButtons() {
        binding.btnAnswer1.isEnabled = true
        binding.btnAnswer2.isEnabled = true
        binding.btnAnswer3.isEnabled = true
        binding.btnAnswer4.isEnabled = true

        binding.btnAnswer1.setBackgroundResource(R.drawable.bg_button_rounded)
        binding.btnAnswer1.setTextColor(Color.parseColor("#1565C0"))
        binding.btnAnswer2.setBackgroundResource(R.drawable.bg_button_rounded)
        binding.btnAnswer2.setTextColor(Color.parseColor("#1565C0"))
        binding.btnAnswer3.setBackgroundResource(R.drawable.bg_button_rounded)
        binding.btnAnswer3.setTextColor(Color.parseColor("#1565C0"))
        binding.btnAnswer4.setBackgroundResource(R.drawable.bg_button_rounded)
        binding.btnAnswer4.setTextColor(Color.parseColor("#1565C0"))

        for (index in wrongButtonsForCurrentQuestion) {
            val btn = getButtonByIndex(index)
            btn.isEnabled = false
            btn.setBackgroundResource(R.drawable.bg_button_wrong)
            btn.setTextColor(Color.WHITE)
        }

        // ФИКСАЦИЯ ПОДСКАЗКИ (ЕСЛИ ОНА БЫЛА ИСПОЛЬЗОВАНА)
        if (isHintUsed) {
            val correctIdx = questionsList[currentQuestionIndex].correctAnswerIndex
            val correctBtn = getButtonByIndex(correctIdx)
            correctBtn.setBackgroundResource(R.drawable.bg_button_green)
            correctBtn.setTextColor(Color.WHITE)
        }
    }

    private fun getButtonByIndex(index: Int): android.widget.Button = when(index) {
        0 -> binding.btnAnswer1
        1 -> binding.btnAnswer2
        2 -> binding.btnAnswer3
        else -> binding.btnAnswer4
    }

    override fun onDestroy() {
        super.onDestroy()
        autoNextRunnable?.let { handler.removeCallbacks(it) }
        _binding = null
        if (::dbHelper.isInitialized) {
            dbHelper.close()
        }
    }
}