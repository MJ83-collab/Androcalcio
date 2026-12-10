package it.androcalcio.engine

import it.androcalcio.data.Player
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GestionaleProTest {
    private fun p(id: Long, role: String = "C", age: Int = 25, overall: Int = 70, salary: Long = 1_000_000L, potential: Int = 80) =
        Player(id = id, teamId = 1, name = "G$id", role = role, age = age, overall = overall, morale = 70, salary = salary,
            nationality = "Italia", potential = potential)

    @Test fun xgCresceConLePresenze() {
        val a = GestionalePro.avanzati(p(1, "A"), 10, 3)
        val b = GestionalePro.avanzati(p(1, "A"), 30, 3)
        assertTrue(b.xg > a.xg)
        assertTrue(a.tiri >= 3)
    }

    @Test fun fascePerIlTetto() {
        val rosa = listOf(p(1, salary = 5_000_000L), p(2, salary = 5_000_000L))
        assertEquals(GestionalePro.Fascia.VERDE, GestionalePro.ffp(rosa, 12_000_000L).fascia)
        assertEquals(GestionalePro.Fascia.GIALLA, GestionalePro.ffp(rosa, 10_000_000L).fascia)
        val rossa = GestionalePro.ffp(rosa, 8_000_000L)
        assertEquals(GestionalePro.Fascia.ROSSA, rossa.fascia)
        assertEquals(2_000_000L, rossa.daTagliare)
        assertEquals(1_000_000L, rossa.multa)
    }

    @Test fun caricoIntensoRischiaDiPiu() {
        val g = p(1)
        assertTrue(GestionalePro.rischio(g, GestionalePro.Carico.INTENSO) > GestionalePro.rischio(g, GestionalePro.Carico.LEGGERO))
    }

    @Test fun mentoreEGiovani() {
        val giovane = p(1, "D", 18, 60, potential = 80)
        val veterano = p(2, "D", 32, 75)
        val altro = p(3, "A", 33, 80)
        assertNotNull(GestionalePro.mentore(giovane, listOf(giovane, veterano, altro)))
        assertEquals(2L, GestionalePro.mentore(giovane, listOf(giovane, veterano, altro))?.id)
        assertNull(GestionalePro.mentore(giovane, listOf(giovane, altro)))
        assertEquals(listOf(giovane), GestionalePro.giovani(listOf(giovane, veterano)))
        assertTrue(GestionalePro.probCrescita(giovane, true, true) > GestionalePro.probCrescita(giovane, false, false))
        assertEquals(0.0, GestionalePro.probCrescita(p(9, overall = 80, potential = 80), true, true), 0.0)
        // cresce anche senza mentore e senza piano; il mentore accelera del 25%
        assertEquals(4.0, GestionalePro.probCrescita(giovane, false, false), 0.0)
        assertEquals(5.0, GestionalePro.probCrescita(giovane, false, true), 0.0)
        assertEquals(8.75, GestionalePro.probCrescita(giovane, true, true), 0.0)
        assertEquals("8,8", GestionalePro.percento(8.75))
        assertEquals("5", GestionalePro.percento(5.0))
    }

    @Test fun discorsoSecondoIlPunteggio() {
        val perdendo = GestionalePro.effettoDiscorso(GestionalePro.Discorso.DURO, 0, 2, Random(1))
        val vincendo = GestionalePro.effettoDiscorso(GestionalePro.Discorso.DURO, 2, 0, Random(1))
        assertTrue(perdendo > vincendo)
    }

    @Test fun promesseSiVerificanoEDiventanoTesto() {
        val l = listOf(GestionalePro.Promessa(1, "Top 5", 5, 12), GestionalePro.Promessa(2, "Top 10", 10, 8))
        assertEquals(l, GestionalePro.decodePromesse(GestionalePro.encodePromesse(l)))
        val v = GestionalePro.verifica(l, 10, 7)
        assertTrue(v[0].aperta)             // scade alla 12
        assertEquals(1, v[1].stato)         // 7º entro il 10º posto
        assertEquals(2, GestionalePro.verifica(l, 13, 9)[0].stato)
    }

    @Test fun nazionaliEEventi() {
        assertTrue(GestionalePro.interesseNazionali(30, 0, 0).isEmpty())
        assertEquals(3, GestionalePro.interesseNazionali(80, 5, 5).size)
        assertTrue(GestionalePro.utileEvento(GestionalePro.Evento.CONCERTO, 30_000, 70) > 0)
        assertTrue(!GestionalePro.disponibile(GestionalePro.Evento.CONCERTO, 8_000))
    }

    @Test fun puntiDeboliDellAvversario() {
        val lenti = (1L..4L).map { p(it, "D").copy(ve = 40) }
        assertTrue(GestionalePro.puntiDeboli(lenti).any { it.startsWith("Difesa lenta") })
        assertTrue(GestionalePro.puntiDeboli(emptyList()).isEmpty())
    }
}
