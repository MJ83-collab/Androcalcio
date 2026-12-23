package it.androcalcio.engine

import it.androcalcio.data.Player
import it.androcalcio.data.Team
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MercatoMondoTest {
    private fun gioc(id: Long, ov: Int, eta: Int = 26, team: Long = 1, ruolo: String = "C", inf: Int = 0) =
        Player(id = id, teamId = team, name = "G$id", role = ruolo, age = eta, overall = ov, morale = 60,
            salary = 500_000, nationality = "ITA", injuredRounds = inf)
    private fun club(id: Long, budget: Long) = Team(id = id, name = "C$id", shortName = "C$id", colorPrimary = 0, colorSecondary = 0,
        budget = budget, stadiumCapacity = 20_000, ticketPrice = 20, sponsor = "")

    @Test fun offerteAndataERitorno() {
        val o = MercatoMondo.Offerta(7, 3, 9, 12_000_000, listOf(4, 5), 14_000_000, 20_100, MercatoMondo.Fase.CONTRO, 13_000_000, 1, true, "ok")
        assertEquals(listOf(o), MercatoMondo.decode(MercatoMondo.encode(listOf(o))))
        assertEquals(emptyList<MercatoMondo.Offerta>(), MercatoMondo.decode(null))
        val l = mapOf(3L to 5_000_000L, 8L to 700_000L)
        assertEquals(l, MercatoMondo.decodeLista(MercatoMondo.encodeLista(l)))
    }

    @Test fun offertaNelBudgetEConMassimo() {
        val rng = Random(1)
        val rosa = (10L..30L).map { gioc(it, 70, team = 9) }
        repeat(200) { i ->
            val o = MercatoMondo.crea(i.toLong(), gioc(3, 78), club(9, 60_000_000), rosa, null, 100, rng)
            assertNotNull(o); o!!
            assertTrue(o.soldi <= 60_000_000 && o.massimo >= o.soldi && o.massimo <= 60_000_000)
            assertTrue(o.contropartite.size <= MercatoMondo.MAX_CONTROPARTITE)
            assertEquals(100L + MercatoMondo.GIORNI_VALIDITA, o.scade)
        }
    }

    @Test fun controproposta() {
        val o = MercatoMondo.Offerta(1, 3, 9, 10_000_000, emptyList(), 11_000_000, 0, richiesta = 10_500_000)
        assertTrue(MercatoMondo.rispondi(o, Random(1)) is MercatoMondo.Risposta.Accetta)
        assertTrue(MercatoMondo.rispondi(o.copy(richiesta = 30_000_000), Random(1)) is MercatoMondo.Risposta.Ritira)
    }

    @Test fun visiteMediche() {
        val sano = gioc(3, 75)
        val infortunato = gioc(4, 75, inf = 20)
        assertTrue((1..100).all { MercatoMondo.visitaSuperata(sano, 1.0, Random(it)) })
        assertTrue((1..100).none { MercatoMondo.visitaSuperata(infortunato, 1.0, Random(it)) })
        assertTrue(MercatoMondo.probScoperta(99) > MercatoMondo.probScoperta(20))
        assertTrue(MercatoMondo.probScoperta(-1) < MercatoMondo.probScoperta(1))
    }

    @Test fun pocheOfferte() {
        assertTrue(MercatoMondo.probGiorno(0) * 7 in 1.0..2.0)   // circa 1-2 a settimana
        assertTrue(MercatoMondo.probGiorno(10) <= 0.5)
    }

    @Test fun delusioneSoloASvolte() {
        assertEquals(0.0, MercatoMondo.probDelusione(gioc(3, 75), 75, 76), 0.0)
        val pr = MercatoMondo.probDelusione(gioc(3, 75, eta = 22), 70, 85)
        assertTrue(pr > 0.0 && pr <= 0.6)
    }
}
