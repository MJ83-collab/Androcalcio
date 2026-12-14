package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.Assert.*
import org.junit.Test

class StaffMomentiTest {
    private var id = 0L
    private fun gioc(stop: Int, codice: String = "", titolare: Boolean = true) = Player(id = ++id, teamId = 1, name = "Mario Rossi", role = "D",
        age = 25, overall = 70, morale = 50, salary = 1, nationality = "Italia", injuredRounds = stop, infortunio = codice, starter = titolare)

    @Test fun soloInfortuniGraviDeiTitolari() {
        assertNull(StaffMomenti.infortunioGrave(listOf(gioc(21, "STI:21")), "2026", emptySet()))
        assertNull(StaffMomenti.infortunioGrave(listOf(gioc(84, "FRA:84", titolare = false)), "2026", emptySet()))
        val g = StaffMomenti.infortunioGrave(listOf(gioc(14), gioc(84, "FRA:84")), "2026", emptySet())!!
        assertEquals(Infortuni.Tipo.FRATTURA, g.second); assertEquals(84, g.third)
    }

    @Test fun unaVoltaSola() {
        val p = gioc(56, "MEN:56")
        val m = StaffMomenti.messaggioInfortunio(p, Infortuni.Tipo.MENISCO, 56, "2026", "Dott. Bianchi")
        assertNull(StaffMomenti.infortunioGrave(listOf(p), "2026", setOf(m.chiave)))
        assertNotNull(StaffMomenti.infortunioGrave(listOf(p), "2027", setOf(m.chiave)))
        assertTrue(m.testo.contains("Rossi"))
    }

    @Test fun osservatore() {
        val c = StaffMomenti.codificaScout("Gino", "Sud America", 3)
        val m = StaffMomenti.messaggioScout(c)!!
        assertEquals(StaffMomenti.Chi.OSSERVATORE, m.chi); assertTrue(m.testo.contains("3 giocatori"))
        assertNull(StaffMomenti.messaggioScout("")); assertNull(StaffMomenti.messaggioScout("a|b|x"))
        assertTrue(StaffMomenti.messaggioScout(StaffMomenti.codificaScout("G", "X", 1))!!.testo.contains("un giocatore"))
    }
}
