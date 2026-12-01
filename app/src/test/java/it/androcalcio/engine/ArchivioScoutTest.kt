package it.androcalcio.engine

import it.androcalcio.data.Player
import it.androcalcio.data.Team
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArchivioScoutTest {
    private val squadra = Team(id = 5, name = "Club", shortName = "CLU", colorPrimary = 0, colorSecondary = 0, budget = 0,
        stadiumCapacity = 10_000, ticketPrice = 20, sponsor = "", nazione = "Italia", campionato = "Serie A")

    private fun g(id: Long, ov: Int = 70, eta: Int = 24, ruolo: String = "C", piede: String = "D", team: Long = 5,
                  contratto: Int = 3, stipendio: Long = 500_000) =
        Player(id = id, teamId = team, name = "Giocatore $id", role = ruolo, age = eta, overall = ov, morale = 70,
            salary = stipendio, nationality = "Italia", potential = 85, contract = contratto, foot = piede)

    private fun v(p: Player, oss: Int = 3, prestiti: Set<Long> = emptySet()) =
        ArchivioScout.voce(p, if (p.teamId == Market.SVINCOLATO_ID) null else squadra, oss, 60, prestiti)

    @Test
    fun filtroSpentoPassaTutto() {
        val l = listOf(v(g(1)), v(g(2, team = 0)), v(g(3), oss = 0))
        assertEquals(3, ArchivioScout.filtra(l, ArchivioScout.Filtro()).size)
    }

    @Test
    fun filtriBase() {
        val f = ArchivioScout.Filtro(ruolo = "A", etaMax = 21, piede = "S", abilitaMin = 65, campionato = "Serie A")
        assertTrue(ArchivioScout.passa(v(g(1, ov = 66, eta = 20, ruolo = "A", piede = "S")), f))
        assertFalse(ArchivioScout.passa(v(g(2, ov = 66, eta = 22, ruolo = "A", piede = "S")), f))   // età
        assertFalse(ArchivioScout.passa(v(g(3, ov = 64, eta = 20, ruolo = "A", piede = "S")), f))   // abilità
        assertFalse(ArchivioScout.passa(v(g(4, ov = 66, eta = 20, ruolo = "A", piede = "D")), f))   // piede
        assertFalse(ArchivioScout.passa(v(g(5, ov = 66, eta = 20, ruolo = "A", piede = "S", team = 0)), f))   // svincolato: niente campionato
    }

    @Test
    fun potenzialeECarattereSconosciutiEsclusi() {
        val ignoto = v(g(1), oss = 0)
        assertNull(ignoto.forbice)
        assertNull(ignoto.carattere)
        assertFalse(ArchivioScout.passa(ignoto, ArchivioScout.Filtro(potenzialeMin = 50)))
        assertFalse(ArchivioScout.passa(ignoto, ArchivioScout.Filtro(carattere = Personalita.Tipo.LEADER.nome)))
        val noto = v(g(2), oss = 5)
        assertTrue(ArchivioScout.passa(noto, ArchivioScout.Filtro(potenzialeMin = 50)))
        assertTrue(ArchivioScout.passa(noto, ArchivioScout.Filtro(carattere = Personalita.tipo(noto.p).nome)))
    }

    @Test
    fun filtriDecisione103() {
        val svinc = v(g(1, team = 0))
        assertEquals(0L, svinc.prezzo)
        assertTrue(ArchivioScout.passa(svinc, ArchivioScout.Filtro(soloSvincolati = true)))
        assertFalse(ArchivioScout.passa(v(g(2)), ArchivioScout.Filtro(soloSvincolati = true)))
        assertTrue(ArchivioScout.passa(v(g(3), prestiti = setOf(3L)), ArchivioScout.Filtro(soloPrestito = true)))
        assertFalse(ArchivioScout.passa(v(g(4)), ArchivioScout.Filtro(soloPrestito = true)))
        assertFalse(ArchivioScout.passa(v(g(5, contratto = 3)), ArchivioScout.Filtro(contrattoMax = 1)))
        assertTrue(ArchivioScout.passa(v(g(6, contratto = 1)), ArchivioScout.Filtro(contrattoMax = 1)))
        assertFalse(ArchivioScout.passa(v(g(7, stipendio = 2_000_000)), ArchivioScout.Filtro(stipendioMax = 1_000_000)))
        val caro = v(g(8, ov = 85))
        assertFalse(ArchivioScout.passa(caro, ArchivioScout.Filtro(prezzoMax = caro.prezzo - 1)))
    }

    @Test
    fun ordinamento() {
        val l = listOf(v(g(1, ov = 60)), v(g(2, ov = 80)), v(g(3, ov = 70)), v(g(4), oss = 0))
        assertEquals(listOf(2L, 3L, 4L, 1L), ArchivioScout.ordina(l, ArchivioScout.Ordine.ABILITA).map { it.p.id })
        assertEquals(listOf(1L, 3L, 4L, 2L), ArchivioScout.ordina(l, ArchivioScout.Ordine.ABILITA, false).map { it.p.id })
        // Potenziale sconosciuto sempre in fondo, in entrambi i versi
        assertEquals(4L, ArchivioScout.ordina(l, ArchivioScout.Ordine.POTENZIALE).last().p.id)
        assertEquals(4L, ArchivioScout.ordina(l, ArchivioScout.Ordine.POTENZIALE, false).last().p.id)
    }

    @Test
    fun codificaERitornaUguale() {
        val f = ArchivioScout.Filtro(ruolo = "A", etaMax = 21, nazione = "Côte d'Ivoire; test=1", campionato = "Serie A", abilitaMin = 65,
            potenzialeMin = 80, prezzoMax = 5_000_000L, piede = "S", contrattoMax = 1, carattere = "Leader",
            stipendioMax = 1_000_000L, soloSvincolati = true, soloPrestito = false)
        val s = ArchivioScout.codifica(f)
        assertTrue(ArchivioScout.eMirata(s))
        assertEquals(f, ArchivioScout.decodifica(s))
        assertEquals(ArchivioScout.Filtro(), ArchivioScout.decodifica("Africa"))
        assertEquals("ricerca mirata", ArchivioScout.nomeArea(s))
        assertEquals("Africa", ArchivioScout.nomeArea("Africa"))
    }

    @Test
    fun ricercaMiratatrovaSoloChiCombacia() {
        val cand = (1L..40L).map { ArchivioScout.voceVera(g(it, ov = 50 + it.toInt(), eta = 18 + (it % 10).toInt(), ruolo = if (it % 2 == 0L) "A" else "D"), squadra, emptySet()) }
        val f = ArchivioScout.Filtro(ruolo = "A", abilitaMin = 70)
        val rng = kotlin.random.Random(1)
        val r = ArchivioScout.cerca(f, 55, cand, rng)
        assertTrue(r.size in 3..5)
        assertTrue(r.all { it.role == "A" && it.overall >= 70 })
        assertEquals(r.size, r.map { it.id }.distinct().size)
        // Nessuno combacia: lista vuota
        assertTrue(ArchivioScout.cerca(ArchivioScout.Filtro(abilitaMin = 99), 55, cand, rng).isEmpty())
    }

    @Test
    fun scoutBravoPescaTraIMigliori() {
        val cand = (1L..60L).map { ArchivioScout.voceVera(g(it, ov = 40 + it.toInt()), squadra, emptySet()) }
        val f = ArchivioScout.Filtro(abilitaMin = 41)
        val bravo = (1..30).flatMap { ArchivioScout.cerca(f, 100, cand, kotlin.random.Random(it)) }.map { it.overall }.average()
        val scarso = (1..30).flatMap { ArchivioScout.cerca(f, 0, cand, kotlin.random.Random(it)) }.map { it.overall }.average()
        assertTrue("bravo $bravo scarso $scarso", bravo > scarso)
    }

    @Test
    fun costoScoutingInProporzioneAllaSerie() {
        val alta = Scouting.cost(50)
        assertEquals(100_000L, alta)                                   // massima serie: nessuno sconto
        assertEquals(alta, Scouting.cost(50, 1.0))
        val serieC = Scouting.cost(50, 0.4)
        assertEquals(40_000L, serieC)
        assertTrue(serieC < Scouting.cost(50, 0.6) && Scouting.cost(50, 0.6) < alta)
        assertEquals(20_000L, Scouting.followCost(1.0))
        assertEquals(8_000L, Scouting.followCost(0.4))
        // La scala viene dalla forza media della rosa: rosa forte = 1, rosa debole = 0,3..0,5
        val forte = (1L..11L).map { g(it, ov = 80) }
        val debole = (1L..11L).map { g(it, ov = 52) }
        assertEquals(1.0, Scouting.scala(forte), 0.001)
        assertTrue(Scouting.scala(debole) < 0.5)
        assertEquals(1.0, Scouting.scala(emptyList()) + 0.0 - Scouting.scala(emptyList()) + 1.0, 0.001)
    }
}
