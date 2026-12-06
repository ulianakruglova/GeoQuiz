package com.example.geoquiz

data class Question(
    val id: Int,
    val flagResId: Int,
    val questionText: String,
    val answers: List<String>,
    val correctAnswerIndex: Int
)