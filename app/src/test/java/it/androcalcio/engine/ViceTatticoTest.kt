package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ViceTatticoTest {
    private fun g(id: Long, role: String, pos: String, ve: Int = 60, en: Int = 60, pa: Int = 60, dr: Int = 60, fi: Int = 60, ti: Int = 60, qu: Int = 60, re: Int = 60, ag: Int = 60,
                  ruolo: String = "", sec2: String = "", aff2: Int = 0) =
        Player(id = id, teamId = 1, name = "G$id", role = role, age = 25, overall = 70, morale = 70, salary = 0, nationality = "IT",
            pos = pos, ve = ve, en = en, pa = pa, dr = dr, fi = fi, ti = ti, qu = qu, re = re, ag = ag, ruoloPartita = ruolo, sec2 = sec2, aff2 = aff2)

    @Test fun scambiaDueGiocatoriMessiAlContrario() {
        // Un difensore naturale schierato da punta e una punta schierata da difensore
        val dif = g(1, "D", "DC", en = 85, ruolo = "CA", sec2 = "CA", aff2 = 50)
        val att = g(2, "A", "CA", fi = 85, ti = 80, en = 30, ruolo = "DC", sec2 = "DC", aff2 = 50)
        val c = ViceTattico.ruoli(listOf(dif, att), emptyList())
        assertTrue(c.isNotEmpty())
        assertEquals(mapOf(1L to "DC", 2L to "CA"), c.first().mossa?.ruoli)
    }

    @Test fun nessunoScambioSeTuttoAPosto() {
        assertTrue(ViceTattico.ruoli(listOf(g(1, "D", "DC", en = 80), g(2, "A", "CA", fi = 80)), emptyList()).isEmpty())
    }

    @Test fun aliVelociControTerziniLenti() {
        val ala = g(1, "A", "AS", ve = 90)
        val terz = Player(id = 9, teamId = 2, name = "Lento", role = "D", age = 30, overall = 70, morale = 70, salary = 0, nationality = "IT", pos = "TD", ve = 60)
        val c = ViceTattico.controAvversario(listOf(ala), listOf(terz))
        assertTrue(c.any { it.mossa?.libera?.first == 1L })
    }

    @Test fun puntaVeloceFaCoprireIlCentrale() {
        val dc = g(1, "D", "DC", ve = 55)
        val punta = Player(id = 9, teamId = 2, name = "Razzo", role = "A", age = 25, overall = 80, morale = 70, salary = 0, nationality = "IT", pos = "CA", ve = 92, fi = 70)
        val c = ViceTattico.controAvversario(listOf(dc), listOf(punta))
        assertEquals("difensore_centrale_che_copre", c.first().mossa?.compiti?.get(1L))
    }

    @Test fun compitoAdattoAlRegistaConFiato() {
        assertEquals("regista_tutto_campo", ViceTattico.compitoAdatto(g(1, "C", "REG", re = 80), "REG")?.first)
    }
}
