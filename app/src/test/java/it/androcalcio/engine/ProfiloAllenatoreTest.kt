package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfiloAllenatoreTest {
    private fun pl(n: String, r: String, o: Int) = Player(teamId = 1, name = n, role = r, age = 25, overall = o, morale = 50, salary = 1, nationality = "Italia")

    @Test fun carrieraSiCodificaESiAggiornaSenzaDoppioni() {
        val s = ProfiloAllenatore.Stagione("2026/27", "Varese", "Serie C", 3, 20, listOf("Coppa"))
        val l = ProfiloAllenatore.aggiungi(ProfiloAllenatore.aggiungi(emptyList(), s), s.copy(posizione = 2))
        assertEquals(1, l.size)
        assertEquals(l, ProfiloAllenatore.decodeCarriera(ProfiloAllenatore.encodeCarriera(l)))
    }

    @Test fun miglioreUndiciRispettaIl442() {
        val gioc = listOf("P" to 2, "D" to 6, "C" to 6, "A" to 3).flatMap { (r, n) -> (1..n).map { Triple(pl("$r$it", r, 60 + it), 20, 1) } }
        val m = ProfiloAllenatore.aggiornaStorico(emptyMap(), gioc)
        val xi = ProfiloAllenatore.miglioreUndici(ProfiloAllenatore.decodeUndici(ProfiloAllenatore.encodeUndici(m)))
        assertEquals(11, xi.size)
        assertEquals(listOf(1, 4, 4, 2), listOf("P", "D", "C", "A").map { r -> xi.count { it.ruolo == r } })
        assertEquals("P2", xi.first().nome)
    }

    @Test fun pocheParteNonEntranoNelloStorico() {
        assertTrue(ProfiloAllenatore.aggiornaStorico(emptyMap(), listOf(Triple(pl("X", "A", 80), 9, 5))).isEmpty())
    }

    @Test fun sicurezzaDelPosto() {
        assertEquals(ProfiloAllenatore.Posto.LIBERO, ProfiloAllenatore.sicurezza(false, 5, 5, 20, 30, 10))
        assertEquals(ProfiloAllenatore.Posto.A_RISCHIO, ProfiloAllenatore.sicurezza(true, 19, 4, 20, 30, 10))
        assertEquals(ProfiloAllenatore.Posto.SICURO, ProfiloAllenatore.sicurezza(true, 2, 8, 20, 30, 10))
        assertEquals(ProfiloAllenatore.Posto.STABILE, ProfiloAllenatore.sicurezza(true, 19, 4, 20, 30, 2))
    }

    @Test fun candidaturaPiuFacileConReputazioneAlta() {
        val bassa = ProfiloAllenatore.probabilitaCandidatura(20, 0, 100, ProfiloAllenatore.Posto.IN_BILICO)
        val alta = ProfiloAllenatore.probabilitaCandidatura(95, 0, 100, ProfiloAllenatore.Posto.IN_BILICO)
        assertTrue(alta > bassa)
        assertTrue(bassa >= 0.03 && alta <= 0.9)
    }

    @Test fun xgECitazione() {
        assertEquals(0.35 + 0.15 + 0.07 + 0.08, ProfiloAllenatore.xg(1, 1, 1, 5), 1e-9)
        assertTrue(ProfiloAllenatore.citazione(3, 0, "Varese", 7).isNotBlank())
    }
}
