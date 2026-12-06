package com.example.geoquiz

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*

@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        // Контекст целевого приложения
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        // Проверяем, что пакет совпадает
        assertEquals("com.example.geoquiz", appContext.packageName)
    }
}