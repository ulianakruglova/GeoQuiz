package com.example.geoquiz

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.geoquiz.databinding.ActivityAuthorBinding

class AuthorActivity : AppCompatActivity() {

    private var _binding: ActivityAuthorBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityAuthorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Кнопка "Назад" (Пункт 12 ТЗ - вызов finish()) одно из обязательных требований !
        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}