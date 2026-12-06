package com.example.geoquiz

class GameLogic {
    // Функция для проверки правильного ответа
    fun calculateScore(currentScore: Double, isCorrect: Boolean): Double {
        return if (isCorrect) {
            currentScore + 1.0 // Правильный ответ: +1.0
        } else {
            currentScore - 0.2 // Неправильный ответ: -0.2
        }
    }

    // Функция для проверки, что ответ выбран верно
    fun isAnswerCorrect(selectedIndex: Int, correctIndex: Int): Boolean {
        return selectedIndex == correctIndex
    }
}