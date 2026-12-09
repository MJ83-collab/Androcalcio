package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RicercaEditorTest {
    private fun g(id: Long, nome: String, ov: Int, pot: Int, age: Int = 20, club: Long = 1) =
        Player(id = id, teamId = club, name = nome, role = "C", age = age, overall = ov, potential = pot, morale = 70, salary = 0, nationality = "IT")

    private val tutti = listOf(g(1, "Mario Rossi", 70, 75), g(2, "Luca Rossi", 60, 90), g(3, "Anna Bianchi", 80, 82),
        g(4, "Paolo Rossini", 65, 88, club = 1), g(5, "Fantasma Rossi", 50, 99, club = 9))

    @Test fun senzaNomeNeOrdineNienteRisultati() {
        assertTrue(RicercaEditor.cerca(tutti, setOf(1L), "", false).isEmpty())
        assertTrue(RicercaEditor.cerca(tutti, setOf(1L), "R", false).isEmpty())
    }

    @Test fun perNomeOrdinaPerValore() {
        assertEquals(listOf(1L, 4L, 2L), RicercaEditor.cerca(tutti, setOf(1L), "rossi", false).map { it.id })
    }

    @Test fun perPotenzialeMetteInCimaIPiuPromettenti() {
        assertEquals(listOf(2L, 4L, 3L, 1L), RicercaEditor.cerca(tutti, setOf(1L), "", true).map { it.id })
        assertEquals(listOf(2L, 4L, 1L), RicercaEditor.cerca(tutti, setOf(1L), "ross", true).map { it.id })
    }

    @Test fun escludeIClubNonValidiEIlMassimo() {
        assertTrue(RicercaEditor.cerca(tutti, setOf(1L), "", true).none { it.teamId == 9L })
        val tanti = (1L..100L).map { g(it, "G$it", 50, 60) }
        assertEquals(RicercaEditor.MAX, RicercaEditor.cerca(tanti, setOf(1L), "", true).size)
    }
}
