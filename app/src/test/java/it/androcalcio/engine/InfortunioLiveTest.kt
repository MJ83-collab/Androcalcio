package it.androcalcio.engine

import it.androcalcio.data.Player
import it.androcalcio.data.Team
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class InfortunioLiveTest {
    private fun team(i: Long) = Team(id = i, name = "S$i", shortName = "S$i", colorPrimary = 0xFF0000FFL, colorSecondary = 0xFFFFFFFFL, budget = 0, stadiumCapacity = 1000, ticketPrice = 10, sponsor = "")
    private fun rosa(base: Long, t: Long) = (listOf("P") + List(4) { "D" } + List(4) { "C" } + List(2) { "A" }).mapIndexed { i, r ->
        Player(id = base + i, teamId = t, name = "$t-$i", role = r, age = 25, overall = 70, morale = 70, salary = 1000, nationality = "IT") }

    private fun partita(seme: Int, scelta: Boolean = true) = LiveMatch(team(1), rosa(1, 1), team(2), rosa(101, 2), Formation.F442, Formation.F442, 50, 50, null, null,
        rosa(51, 1), rosa(151, 2), Random(seme), manualHome = true, immersivo = true).also { it.infortuniAScelta = scelta }

    /** Prima partita in cui si fa male uno dei miei, ferma in attesa della scelta. */
    private fun ferma(dopo: Int = 0, va: (InfortunioLive.Referto) -> Boolean = { true }): LiveMatch {
        for (s in dopo + 1..60000) { val m = partita(s); while (!m.finished) { m.step(); val a = m.infortunioInAttesa; if (a != null) { if (va(a.referto)) return m else break } } }
        error("nessun infortunio trovato")
    }

    @Test fun nessunCambioDaSolo() {
        val m = ferma(); val a = m.infortunioInAttesa!!
        assertTrue(a.casa); assertEquals(0, m.subsH); assertTrue(m.xiH.any { it.id == a.giocatore.id })
        val minuto = m.minute; repeat(5) { m.step() }
        assertEquals("la partita aspetta la scelta", minuto, m.minute); assertFalse(m.finished)
        assertTrue(a.referto.giorni > 0)
    }

    @Test fun sostituito() {
        val m = ferma(); val a = m.infortunioInAttesa!!; val entra = m.benchH.first { it.role == a.giocatore.role }
        assertTrue(m.risolviInfortunio(entra))
        assertEquals(1, m.subsH); assertTrue(m.xiH.none { it.id == a.giocatore.id }); assertTrue(m.xiH.any { it.id == entra.id })
        assertTrue(m.events.any { it.type == EventType.INJURY && it.playerId == a.giocatore.id })
        m.runToEnd(); val r = m.report()
        assertTrue(a.giocatore.id in r.infortunati); assertEquals(a.referto.tipo, r.referti[a.giocatore.id]!!.tipo)
    }

    @Test fun tenutoInCampo() {
        val m = ferma { it.resta && it.gravita == InfortunioLive.Gravita.MEDIA }; val a = m.infortunioInAttesa!!; val prima = m.energyOf(m.xiH.first { it.id == a.giocatore.id })
        assertTrue(m.risolviInfortunio(tieni = true))
        assertTrue("rende meno", m.energyOf(m.xiH.first { it.id == a.giocatore.id }) < prima)
        assertEquals(0, m.subsH); assertNotNull(m.referto(a.giocatore.id))
        m.runToEnd(); assertTrue(m.finished)
        assertTrue("sta fuori almeno quanto previsto", m.report().referti[a.giocatore.id]!!.giorni >= a.referto.giorni)
    }

    @Test fun fratturaNonResta() {
        val r = InfortunioLive.Referto(Infortuni.Tipo.FRATTURA, 80)
        assertFalse(r.resta); assertEquals(InfortunioLive.Gravita.GRAVISSIMA, r.gravita)
        assertTrue(InfortunioLive.Referto(Infortuni.Tipo.BOTTA, 6).resta)
        assertFalse(InfortunioLive.peggiora(InfortunioLive.Referto(Infortuni.Tipo.BOTTA, 6)).resta)
        assertEquals(18, InfortunioLive.dopoAverGiocato(InfortunioLive.Referto(Infortuni.Tipo.CONTRATTURA, 10), 90).giorni)
    }

    /** Peggiorano prima della fine, e la partita automatica non si blocca mai. */
    @Test fun nessunBlocco() {
        var peggiorati = 0
        for (s in 1..3000) { val m = partita(s); var passi = 0
            while (!m.finished && passi++ < 400) { m.step(); m.infortunioInAttesa?.let { a -> if (a.referto.peggiorato) { peggiorati++; m.risolviInfortunio() } else if (!m.risolviInfortunio(tieni = true)) m.risolviInfortunio() } }
            assertTrue("seme $s", m.finished)
            if (s % 3 == 0) { val n = partita(s); repeat(30) { n.step() }; n.runToEnd(); assertTrue(n.finished) } }
        println("Infortuni peggiorati in 3000 partite: $peggiorati")
    }

    @Test fun primaDelFischio() {
        val xi = rosa(1, 1).mapIndexed { i, p -> p.copy(overall = if (i == 0) 72 else if (i == 9) 71 else 60) }
        assertEquals("il portiere solo se nettamente migliore", 10L, PrimaDelFischio.stella(xi)!!.id)
        assertEquals(2.5f, PrimaDelFischio.stelleFama(50), 0f); assertEquals(5f, PrimaDelFischio.stelleFama(100), 0f)
        for (c in listOf(true, false)) for (d in listOf(true, false)) for (t in 0..60) {
            assertEquals(7, PrimaDelFischio.cineAllenatore(c, t / 10f, d).size); assertTrue(PrimaDelFischio.gesto(c, t / 10f) in Scena83K.MOSSE) }
    }
}
