package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.Assert.*
import org.junit.Test

class PreferenzeTest {
    private fun g(id: Long, n: String) = Player(id = id, teamId = 1, name = n, role = "C", age = 25, overall = 70, morale = 50,
        salary = 1, nationality = "Italia")
    private val club = listOf("Roma", "Napoli", "Torino", "Inter", "Lazio", "Genoa")
    private val allen = listOf("Rossi", "Bianchi", "Verdi")
    private val rosa = (1L..12L).map { g(it, "Pippo Nome$it") }

    @Test fun semprelestessePreferenze() {
        val p = rosa[3]
        assertEquals(Preferenze.squadra(p, club), Preferenze.squadra(p, club.reversed()))
        assertEquals(Preferenze.compagni(p, rosa).map { it.id }, Preferenze.compagni(p, rosa.reversed()).map { it.id })
    }

    @Test fun compagniDiversiDaSeStessoEUnoSullAltro() {
        for (p in rosa) { val c = Preferenze.compagni(p, rosa); if (c.isNotEmpty()) { assertEquals(2, c.size); assertTrue(c.none { it.id == p.id }); assertNotEquals(c[0].id, c[1].id) } }
    }

    @Test fun alcuniSonoIndifferenti() {
        val senza = (1L..200L).map { g(it, "Tizio Num$it") }.count { Preferenze.squadra(it, club) == null }
        assertTrue("indifferenti: $senza", senza in 15..70)
    }

    @Test fun bonusMoraleLimitato() {
        for (p in rosa) {
            val b = Preferenze.bonusMorale(p, club[0], allen[0], club, allen, rosa.map { it.copy(starter = true) })
            assertTrue(b in 0..4)
        }
        val p = rosa.first { Preferenze.squadra(it, club) != null }
        assertEquals(15 + 0, Preferenze.vogliaDiFirmare(p, Preferenze.squadra(p, club)!!, null, club, allen))
    }

    @Test fun testoNonVuoto() { assertTrue(Preferenze.testo(rosa[0], club, allen, rosa).isNotBlank()) }
}
