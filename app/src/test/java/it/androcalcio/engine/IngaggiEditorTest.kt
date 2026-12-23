package it.androcalcio.engine

import it.androcalcio.data.Player
import it.androcalcio.data.Staff
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IngaggiEditorTest {
    private fun g(id: Long, sal: Long) = Player(id = id, teamId = 1, name = "G$id", role = "C", age = 25, overall = 70, morale = 70, salary = sal, nationality = "IT")

    @Test fun giocatoriAUnoSoloSeServe() {
        val r = IngaggiEditor.giocatori(listOf(g(1, 50_000), g(2, 1), g(3, 900_000)))
        assertEquals(listOf(1L, 3L), r.map { it.id })
        assertTrue(r.all { it.salary == 1L })
    }

    @Test fun staffAUno() {
        val r = IngaggiEditor.staff(listOf(Staff(id = 5, teamId = 1, role = "ALL", name = "A", skill = 60, salary = 120_000, contract = 2)))
        assertEquals(1L, r.single().salary)
        assertEquals(60, r.single().skill)
    }
}
