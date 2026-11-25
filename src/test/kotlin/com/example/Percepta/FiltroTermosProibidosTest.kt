package com.example.Percepta.task.service

import com.example.Percepta.task.service.FiltroTermosProibidos
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class FiltroTermosProibidosTest {

    @Test
    fun devePermitirTextoLimpo() {
        assertFalse(
            FiltroTermosProibidos.contemTermoProibido(
                "A pessoa possui boa comunicação."
            )
        )
    }

    @Test
    fun deveDetectarTermoProibido() {
        assertTrue(
            FiltroTermosProibidos.contemTermoProibido(
                "A pessoa é feio."
            )
        )
    }

    @Test
    fun deveDetectarTermoMaiusculo() {
        assertTrue(
            FiltroTermosProibidos.contemTermoProibido(
                "A pessoa é FEIO."
            )
        )
    }

    @Test
    fun deveDetectarTermoComAcento() {
        assertTrue(
            FiltroTermosProibidos.contemTermoProibido(
                "A pessoa pertence a uma ETNÍA inferior."
            )
        )
    }
}