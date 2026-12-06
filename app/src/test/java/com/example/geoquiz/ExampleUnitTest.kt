package com.example.geoquiz

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class ExampleUnitTest {

    private val gameLogic = GameLogic()

    // Тест 1: Проверяем начисление баллов за правильный ответ
    @Test
    fun testScoreIncreaseForCorrectAnswer() {
        val initialScore = 0.0
        val newScore = gameLogic.calculateScore(initialScore, isCorrect = true)

        // Ожидаем, что счет станет 1.0
        assertEquals(1.0, newScore, 0.0)
    }

    // Тест 2: Проверяем штраф за неправильный ответ
    @Test
    fun testScoreDecreaseForWrongAnswer() {
        val initialScore = 2.0
        val newScore = gameLogic.calculateScore(initialScore, isCorrect = false)

        // Ожидаем, что счет уменьшится на 0.2 (2.0 - 0.2 = 1.8)
        assertEquals(1.8, newScore, 0.0)
    }

    // Тест 3: Проверяем, что правильный индекс распознается верно
    @Test
    fun testIsAnswerCorrect() {
        val selectedIndex = 2
        val correctIndex = 2

        assertTrue(gameLogic.isAnswerCorrect(selectedIndex, correctIndex))
    }

    // Тест 4: Проверяем, что неправильный индекс не засчитывается
    @Test
    fun testIsAnswerWrong() {
        val selectedIndex = 1
        val correctIndex = 2

        assertFalse(gameLogic.isAnswerCorrect(selectedIndex, correctIndex))
    }
}