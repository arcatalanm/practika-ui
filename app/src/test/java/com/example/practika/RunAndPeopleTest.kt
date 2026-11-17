package com.example.practika

import com.example.practika.core.validation.ChileanRun
import com.example.practika.ui.screens.staff.personMatches
import com.google.gson.JsonParser
import org.junit.Assert.*
import org.junit.Test

class RunAndPeopleTest {
    @Test fun acceptsTheSameCompleteRunWithDotsHyphenOrCompactDigits() {
        listOf("11111111-1","11.111.111-1","111111111"," 11 111 111 - 1 ").forEach {
            assertEquals(ChileanRun(11111111,'1'),ChileanRun.parse(it))
        }
    }
    @Test fun acceptsKAndZeroCheckDigits() {
        assertEquals(ChileanRun(6,'K'),ChileanRun.parse("6-k"))
        assertEquals(ChileanRun(14,'0'),ChileanRun.parse("140"))
    }
    @Test fun rejectsWrongCheckDigitsInvalidCharactersAndEmptyRuns() {
        listOf("11111111-2","abc11111111-1","0-0","11-111111-1","11111111--1","", "11111111111").forEach {
            assertTrue("Debe rechazar $it",runCatching { ChileanRun.parse(it) }.isFailure)
        }
    }
    private val person=JsonParser.parseString("""{"run":11111111,"dv":"1","nombreCompleto":"Benjamín Pino Leiva","email":"benjamin.pino@example.org"}""").asJsonObject
    @Test fun findsPeopleByNameIgnoringAccentsAndByEmail() {
        listOf("benjamin", "PINO benjamín","LEIVA","BENJAMIN.PINO@EXAMPLE.ORG","").forEach { assertTrue(personMatches(person,it)) }
        assertFalse(personMatches(person,"Camila"));assertFalse(personMatches(person,"@missing.org"))
    }
    @Test fun searchRunAcceptsEveryDisplayedFormatAndDoesNotMatchArbitraryPunctuation() {
        listOf("11111111","11.111.111-1","111111111").forEach { assertTrue(personMatches(person,it)) }
        assertFalse(personMatches(person,"9999999"));assertFalse(personMatches(person,"---"))
    }
}
