package com.example.geoquiz

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import com.example.geoquiz.databinding.ActivityRegisterBinding

class RegisterActivity : AppCompatActivity() {
    private var _binding: ActivityRegisterBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper
    private var isRegistrationMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        dbHelper = DatabaseHelper(this)

        binding.etNick.visibility = View.GONE
        binding.btnRegister.text = "Зарегистрироваться"

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnGuest.setOnClickListener {
            val prefs = getSharedPreferences("GeoQuizPrefs", MODE_PRIVATE)
            prefs.edit {
                putInt("USER_ID", -1)
                putInt("CURRENT_LEVEL", 1)
            }
            Toast.makeText(this, "Вы вошли как гость", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        binding.btnLogin.setOnClickListener {
            val login = binding.etLogin.text.toString()
            val pass = binding.etPass.text.toString()
            if (login.isNotEmpty() && pass.isNotEmpty()) {
                val userId = dbHelper.loginUser(login, pass)
                if (userId != -1) {
                    Toast.makeText(this, "Вход выполнен!", Toast.LENGTH_SHORT).show()
                    saveUserAndGo(userId)
                } else {
                    Toast.makeText(this, "Неверный логин или пароль", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Заполните логин и пароль", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnRegister.setOnClickListener {
            if (!isRegistrationMode) {
                isRegistrationMode = true
                binding.etNick.visibility = View.VISIBLE
                binding.btnRegister.text = "Создать аккаунт"
                Toast.makeText(this, "Придумайте Никнейм", Toast.LENGTH_SHORT).show()
            } else {
                val login = binding.etLogin.text.toString()
                val pass = binding.etPass.text.toString()
                val nick = binding.etNick.text.toString()
                if (login.isNotEmpty() && pass.isNotEmpty() && nick.isNotEmpty()) {
                    val newId = dbHelper.registerUser(login, pass, nick)
                    if (newId != -1L) {
                        Toast.makeText(this, "Аккаунт создан!", Toast.LENGTH_LONG).show()
                        saveUserAndGo(newId.toInt())
                    } else {
                        Toast.makeText(this, "Этот логин уже занят", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun saveUserAndGo(userId: Int) {
        val prefs = getSharedPreferences("GeoQuizPrefs", MODE_PRIVATE)
        prefs.edit {
            putInt("USER_ID", userId)
            putInt("CURRENT_LEVEL", 1)
        }
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}