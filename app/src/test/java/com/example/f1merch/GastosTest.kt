package com.example.f1merch

import com.example.f1merch.ui.screen.proporcionGasto
import org.junit.Assert.assertEquals
import org.junit.Test

class GastosTest {
    @Test
    fun barrasRepresentanParteDelTotal() {
        assertEquals(0.25f, proporcionGasto(999, 3996), 0.0001f)
        assertEquals(1f, proporcionGasto(999, 999), 0f)
    }

    @Test
    fun compraGratuitaNoDividePorCero() {
        assertEquals(0f, proporcionGasto(0, 0), 0f)
    }
}
