package com.example.geoquiz

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.google.firebase.firestore.FirebaseFirestore

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "Quiz.db"
        private const val DATABASE_VERSION = 65

        const val TABLE_USERS = "users"
        const val TABLE_QUESTIONS = "questions"

        const val COL_USER_ID = "id"
        const val COL_USER_LOGIN = "login"
        const val COL_USER_PASS = "password"
        const val COL_USER_NICK = "nickname"
        const val COL_USER_SCORE = "total_score"
        const val COL_USER_DATE = "finish_date"

        const val COL_Q_ID = "id"
        const val COL_Q_FLAG = "flag_res_id"
        const val COL_Q_TEXT = "question_text"
        const val COL_Q_ANS_1 = "ans_1"
        const val COL_Q_ANS_2 = "ans_2"
        const val COL_Q_ANS_3 = "ans_3"
        const val COL_Q_ANS_4 = "ans_4"
        const val COL_Q_CORRECT = "correct_answer"
        const val COL_Q_LEVEL = "level"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createUsersQuery = """
            CREATE TABLE $TABLE_USERS (
                $COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_LOGIN TEXT UNIQUE,
                $COL_USER_PASS TEXT,
                $COL_USER_NICK TEXT,
                $COL_USER_SCORE REAL DEFAULT 0,
                $COL_USER_DATE TEXT DEFAULT ''
            )
        """.trimIndent()
        db?.execSQL(createUsersQuery)

        val createQuestionsQuery = """
            CREATE TABLE $TABLE_QUESTIONS (
                $COL_Q_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_Q_FLAG INTEGER,
                $COL_Q_TEXT TEXT,
                $COL_Q_ANS_1 TEXT,
                $COL_Q_ANS_2 TEXT,
                $COL_Q_ANS_3 TEXT,
                $COL_Q_ANS_4 TEXT,
                $COL_Q_CORRECT INTEGER,
                $COL_Q_LEVEL INTEGER
            )
        """.trimIndent()
        db?.execSQL(createQuestionsQuery)

        insertInitialData(db)

        // Добавляем ботов для красоты рейтинга
        val botValues1 = ContentValues().apply {
            put(COL_USER_LOGIN, "bot_ivan")
            put(COL_USER_PASS, "123")
            put(COL_USER_NICK, "Иван (Бот)")
            put(COL_USER_SCORE, 15.5)
        }
        db?.insert(TABLE_USERS, null, botValues1)

        val botValues2 = ContentValues().apply {
            put(COL_USER_LOGIN, "bot_anna")
            put(COL_USER_PASS, "123")
            put(COL_USER_NICK, "Анна (Бот)")
            put(COL_USER_SCORE, 12.0)
        }
        db?.insert(TABLE_USERS, null, botValues2)

        val botValues3 = ContentValues().apply {
            put(COL_USER_LOGIN, "bot_max")
            put(COL_USER_PASS, "123")
            put(COL_USER_NICK, "Макс (Бот)")
            put(COL_USER_SCORE, 8.5)
        }
        db?.insert(TABLE_USERS, null, botValues3)
    }

    private fun insertInitialData(db: SQLiteDatabase?) {
        val dbInsert = db ?: return

        insertQuestion(dbInsert, R.drawable.ic_flag_italy, "Какой стране принадлежит этот флаг?", "Франция", "Италия", "Германия", "Испания", 1, 1)
        insertQuestion(dbInsert, R.drawable.ic_flag_france, "Флаг какого государства перед вами?", "Германия", "Бельгия", "Франция", "Нидерланды", 2, 1)
        insertQuestion(dbInsert, R.drawable.ic_flag_germany, "Узнайте страну по флагу:", "Германия", "Австрия", "Швейцария", "Бельгия", 0, 1)
        insertQuestion(dbInsert, R.drawable.ic_flag_spain, "Чей это государственный флаг?", "Португалия", "Испания", "Италия", "Греция", 1, 1)
        insertQuestion(dbInsert, R.drawable.ic_flag_russia, "Выберите правильный вариант:", "Болгария", "Словакия", "Россия", "Сербия", 2, 1)
        insertQuestion(dbInsert, R.drawable.ic_flag_japan, "Этот флаг принадлежит...", "Южная Корея", "Китай", "Вьетнам", "Япония", 3, 1)
        insertQuestion(dbInsert, R.drawable.ic_flag_uk, "Какую страну представляет этот флаг?", "Великобритания", "Австралия", "Новая Зеландия", "Ирландия", 0, 1)

        insertQuestion(dbInsert, R.drawable.ic_flag_burundi, "На флаге этой страны изображены три звезды и барабан:", "Бурунди", "Руанда", "Кения", "Танзания", 0, 2)
        insertQuestion(dbInsert, R.drawable.ic_flag_eritrea, "Флаг с красным треугольником и оливковой ветвью:", "Эритрея", "Эфиопия", "Джибути", "Сомали", 0, 2)
        insertQuestion(dbInsert, R.drawable.ic_flag_gambia, "Какой стране принадлежит флаг с синими, красными и зелеными полосами?", "Гана", "Гамбия", "Сенегал", "Камерун", 1, 2)
        insertQuestion(dbInsert, R.drawable.ic_flag_guadeloupe, "На этом флаге изображено солнце и тростник:", "Мартиника", "Гваделупа", "Реюньон", "Майотта", 1, 2)
        insertQuestion(dbInsert, R.drawable.ic_flag_guyana, "Флаг с желтой стрелой на зеленом фоне:", "Гайана", "Суринам", "Венесуэла", "Колумбия", 0, 2)

        insertQuestion(dbInsert, R.drawable.ic_flag_bhutan, "На этом флаге изображен белый дракон. Какая это страна?", "Китай", "Бутан", "Непал", "Шри-Ланка", 1, 3)
        insertQuestion(dbInsert, R.drawable.ic_flag_jamica, "Узнайте страну по желтому кресту на зеленом и черном фоне:", "Багамы", "Ямайка", "Барбадос", "Тринидад и Тобаго", 1, 3)
        insertQuestion(dbInsert, R.drawable.ic_flag_malawi, "На флаге этой страны изображено восходящее солнце:", "Замбия", "Малави", "Мозамбик", "Танзания", 1, 3)
        insertQuestion(dbInsert, R.drawable.ic_flag_qatar, "Этот флаг с бело-бордовым зигзагом принадлежит:", "Бахрейн", "Катар", "Кувейт", "ОАЭ", 1, 3)
        insertQuestion(dbInsert, R.drawable.ic_flag_srilanka, "На флаге этой страны изображен лев с мечом:", "Индия", "Шри-Ланка", "Бангладеш", "Мальдивы", 1, 3)
    }

    private fun insertQuestion(
        db: SQLiteDatabase, flagResId: Int, qText: String,
        a1: String, a2: String, a3: String, a4: String,
        correct: Int, level: Int
    ) {
        val values = ContentValues().apply {
            put(COL_Q_FLAG, flagResId)
            put(COL_Q_TEXT, qText)
            put(COL_Q_ANS_1, a1); put(COL_Q_ANS_2, a2)
            put(COL_Q_ANS_3, a3); put(COL_Q_ANS_4, a4)
            put(COL_Q_CORRECT, correct)
            put(COL_Q_LEVEL, level)
        }
        db.insert(TABLE_QUESTIONS, null, values)
    }

    fun registerUser(login: String, pass: String, nick: String): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_USER_LOGIN, login)
            put(COL_USER_PASS, pass)
            put(COL_USER_NICK, nick)
        }
        return db.insert(TABLE_USERS, null, values)
    }

    fun loginUser(login: String, pass: String): Int {
        val db = this.readableDatabase
        val cursor = db.query(TABLE_USERS, arrayOf(COL_USER_ID), "$COL_USER_LOGIN = ? AND $COL_USER_PASS = ?", arrayOf(login, pass), null, null, null)
        val userId = if (cursor.moveToFirst()) cursor.getInt(0) else -1
        cursor.close()
        return userId
    }

    fun addScoreToUser(userId: Int, earnedScore: Double) {
        val db = this.writableDatabase
        db.execSQL("UPDATE $TABLE_USERS SET $COL_USER_SCORE = $COL_USER_SCORE + $earnedScore WHERE $COL_USER_ID = $userId")
    }

    fun finishGame(userId: Int, finalScore: Double, date: String) {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_USER_SCORE, finalScore)
            put(COL_USER_DATE, date)
        }
        db.update(TABLE_USERS, values, "$COL_USER_ID = ?", arrayOf(userId.toString()))
    }

    fun resetUserProgress(userId: Int) {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_USER_SCORE, 0.0)
            put(COL_USER_DATE, "")
        }
        db.update(TABLE_USERS, values, "$COL_USER_ID = ?", arrayOf(userId.toString()))
    }

    fun getUserProfile(userId: Int): List<String> {
        val db = this.readableDatabase
        val cursor = db.query(TABLE_USERS, arrayOf(COL_USER_NICK, COL_USER_LOGIN, COL_USER_SCORE, COL_USER_DATE), "$COL_USER_ID = ?", arrayOf(userId.toString()), null, null, null)
        var nick = ""; var login = ""; var score = "0.0"; var date = ""
        if (cursor.moveToFirst()) {
            nick = cursor.getString(0)
            login = cursor.getString(1)
            score = String.format(java.util.Locale.getDefault(), "%.1f", cursor.getDouble(2))
            date = cursor.getString(3)
        }
        cursor.close()
        return listOf(nick, login, score, date)
    }

    fun getAllUsers(): List<List<String>> {
        val db = this.readableDatabase
        val cursor = db.query(TABLE_USERS, arrayOf(COL_USER_NICK, COL_USER_SCORE), null, null, null, null, "$COL_USER_SCORE DESC")
        val usersList = mutableListOf<List<String>>()
        if (cursor.moveToFirst()) {
            do {
                val nick = cursor.getString(0)
                val score = String.format(java.util.Locale.getDefault(), "%.1f", cursor.getDouble(1))
                usersList.add(listOf(nick, score))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return usersList
    }

    // СТАРЫЙ МЕТОД (ОСТАВЛЕН ДЛЯ ИСТОРИИ проекта, так как изначально планировалось использовать его)
    fun syncWithServer(userId: Int, score: Double) {
        Thread {
            try {
                val url = java.net.URL("https://jsonplaceholder.typicode.com/posts")
                val connection = url.openConnection() as java.net.HttpURLConnection
                connection.requestMethod = "POST"
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json")

                val jsonInputString = """{"userId": $userId, "score": $score, "action": "update_score"}"""
                connection.outputStream.use { os ->
                    val input = jsonInputString.toByteArray(charset("utf-8"))
                    os.write(input, 0, input.size)
                }

                val responseCode = connection.responseCode
                if (responseCode == 201) {
                    println("SERVER SYNC SUCCESS: Данные отправлены на сервер!")
                }
                connection.disconnect()
            } catch (e: Exception) {
                println("SERVER SYNC ERROR: ${e.message}")
            }
        }.start()
    }

    //  МЕТОД ДЛЯ FIREBASE
    fun syncWithFirebase(userId: Int, nick: String, score: Double) {
        val db = FirebaseFirestore.getInstance()
        val userData = hashMapOf(
            "nickname" to nick,
            "score" to score,
            "lastUpdate" to System.currentTimeMillis()
        )
        db.collection("leaderboard").document(userId.toString())
            .set(userData)
            .addOnSuccessListener { println("FIREBASE SUCCESS: Данные отправлены!") }
            .addOnFailureListener { e -> println("FIREBASE ERROR: ${e.message}") }
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_QUESTIONS")
        onCreate(db)
    }
}