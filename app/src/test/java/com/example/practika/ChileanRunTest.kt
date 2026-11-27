package com.example.practika

import com.example.practika.core.validation.ChileanRun
import com.example.practika.core.validation.UserMessageException
import org.junit.Assert.assertEquals
import org.junit.Test

class ChileanRunTest {
    @Test
    fun leeUnRunConPuntosYGuion() {
        val run = ChileanRun.parse("12.345.678-5")

        assertEquals(12345678, run.number)
    }

    @Test(expected = UserMessageException::class)
    fun rechazaUnRunConDigitoIncorrecto() {
        ChileanRun.parse("12.345.678-9")
    }

}
