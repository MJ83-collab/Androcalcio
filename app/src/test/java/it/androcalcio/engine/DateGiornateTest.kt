package it.androcalcio.engine

import java.time.DayOfWeek
import org.junit.Assert.*
import org.junit.Test

class DateGiornateTest {
    @Test fun domenicheCrescentiConSoste() {
        var prima = DateGiornate.data(2026, 1)
        assertEquals(DayOfWeek.SUNDAY, prima.dayOfWeek)
        assertEquals(8, prima.monthValue)
        assertTrue(prima.dayOfMonth in 10..17)   // si parte a metà agosto (miglioria 18)
        for (g in 2..38) {
            val d = DateGiornate.data(2026, g)
            assertEquals(DayOfWeek.SUNDAY, d.dayOfWeek)
            assertTrue(d.isAfter(prima))
            // prima di una sosta (o di Natale) passano due settimane, altrimenti una
            val settimane = java.time.temporal.ChronoUnit.WEEKS.between(prima, d)
            assertEquals("giornata $g", if (g in DateGiornate.SOSTE || g == DateGiornate.NATALE) 2L else 1L, settimane)
            assertFalse("giornata $g a Natale", d.monthValue == 12 && d.dayOfMonth in 24..31)
            prima = d
        }
        assertTrue(DateGiornate.data(2026, 38).isBefore(java.time.LocalDate.of(2027, 6, 15)))
        assertEquals(2026, DateGiornate.anno("2026/27"))
        assertTrue(DateGiornate.testo(2026, 1).startsWith("dom "))
    }

    @Test fun sostaPrimaDellaGiornata() {
        assertEquals(DateGiornate.data(2026, 7).minusWeeks(1), DateGiornate.dataSosta(2026, 7))
        assertNull(DateGiornate.dataSosta(2026, 5))
        assertEquals(DateGiornate.SOSTE, Nazionali.DATE)
    }

    @Test fun rientroDallaSosta() {
        val p = it.androcalcio.data.Player(id = 1, teamId = 1, name = "Rossi", role = "A", age = 22, overall = 70, morale = 60,
            salary = 1L, nationality = "Brasile", potential = 85, condition = 95)
        var stanchi = 0; var infortunati = 0; var morale = 0
        for (s in 1..500) {
            val (q, _) = Nazionali.rientro(p, Nazionali.lontano("Brasile", "Italia"), kotlin.random.Random(s))
            if (q.condition < 85) stanchi++
            if (q.injuredRounds > 0) infortunati++
            if (q.morale > p.morale) morale++
        }
        assertTrue(stanchi > 400); assertTrue(infortunati in 5..45); assertEquals(500, morale)
        assertTrue(Nazionali.lontano("Brasile", "Italia")); assertFalse(Nazionali.lontano("Francia", "Italia"))
    }
}
