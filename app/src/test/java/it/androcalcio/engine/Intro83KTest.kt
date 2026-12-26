package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

class Intro83KTest {
    @Test fun formazioneSempreUguale() {
        for (gol in listOf(true, false)) { var t = 0f
            while (t < 30f) { val q = Intro83K.quadro(t, gol)
                assertEquals("$t", (0..10).toList() + Intro83K.MISTER, q.attori.map { it.chi }.sorted())
                q.attori.forEach { assertTrue("$t ${it.mossa} ${it.k}", it.mossa in Scena83K.MOSSE && it.k in 0f..1f) }
                assertEquals(7, q.cine.size); assertTrue(q.palla.all { !it.isNaN() })
                t += 0.05f } }
        assertNotNull(Intro83K.quadro(20f, true).biagio)
    }

    /** La palla del gol entra davvero, quella fuori passa sopra. */
    @Test fun golEFuori() {
        val g = Intro83K.quadro(Intro83K.tocco(true) + 0.56f, true).palla
        assertTrue(g[0] >= 52.5f && g[1] < 2.44f && g[2] in -3.66f..3.66f)
        assertTrue(Intro83K.quadro(Intro83K.tocco(false) + 0.60f, false).palla[1] > 2.6f)
    }

    /** All'ingresso nessuno passa addosso a un altro e alla fine tutti sono al loro posto. */
    @Test fun ingressoOrdinato() {
        var t = 0f
        while (t < Intro83K.INGRESSO) { val p = (0..21).map { Intro83K.schieramento(it % 11, it < 11, t) }
            for (i in p.indices) for (j in i + 1 until p.size) assertTrue("$t: $i e $j", hypot(p[i][0] - p[j][0], p[i][1] - p[j][1]) > 0.5f)
            t += 0.1f }
        for (i in 0..21) assertEquals("$i", 0f, Intro83K.schieramento(i % 11, i < 11, Intro83K.INGRESSO)[4], 0f)
    }

    /** La pallina di Biagio non resta a mezz'aria: tocca l'erba e la mano. */
    @Test fun pallinaRimbalza() {
        val v = (0..200).map { BiagioScenette.rimbalzo(it / 60f) }
        assertTrue(v.min() < 0.05f && v.max() > 0.95f)
        for (s in BiagioScenette.TUTTE) { var t = 0f
            while (t < s.durata) { BiagioScenette.attimo(s, t)!!.oggetti.forEach { o -> if (o.palleggio) assertTrue(o.mano >= 0 && o.z in 0f..1f) }; t += 0.1f } }
    }
}

class FotoEPremioTest {
    @Test fun nessunoSovrappostoNellaFoto() {
        for (seme in 0 until 400) for (casa in listOf(true, false)) {
            val p = FotoSquadra.posti(seme, casa)
            assertEquals((0..10).toList(), p.map { it.chi })
            for (i in p.indices) for (j in i + 1 until p.size) assertTrue("$seme $i $j", hypot(p[i].x - p[j].x, p[i].z - p[j].z) > 0.6f)
            assertTrue(p.all { it.mossa in Scena83K.MOSSE && it.mossa.startsWith("foto_") })
            assertTrue("il portiere sta a un lato", p[10].x == p.subList(5, 11).minOf { it.x } || p[10].x == p.subList(5, 11).maxOf { it.x })
        }
    }

    @Test fun fotoSempreDiverse() {
        assertEquals(FotoSquadra.Schema.values().toSet(), (0 until 200).map { FotoSquadra.schema(it) }.toSet())
        for (seme in 0 until 300) assertNotEquals("$seme", FotoSquadra.schema(seme, true), FotoSquadra.schema(seme, false))
    }

    @Test fun migliorePerVotoPoiGol() {
        fun sq(id: Long) = it.androcalcio.data.Team(id = id, name = "S$id", shortName = "S$id", colorPrimary = 0, colorSecondary = 0, budget = 0, stadiumCapacity = 0, ticketPrice = 0, sponsor = "")
        val a = sq(1); val b = sq(2)
        fun g(id: Long, sq: Long) = it.androcalcio.data.Player(id = id, teamId = sq, name = "G$id", role = "C", age = 25, overall = 70, morale = 50, salary = 1, nationality = "Italia")
        val r = MatchReport(a, b, 1, 0, 5, 5, 50, listOf(MatchEvent(10, EventType.GOAL, true, "", 1f, 0.5f, playerId = 2)), homePlayed = setOf(1, 2), awayPlayed = setOf(3),
            playedPlayers = listOf(g(1, 1), g(2, 1), g(3, 2)), playerRatings = mapOf(1L to 7.5, 2L to 7.5, 3L to 7.0))
        val m = Migliore.di(r)!!
        assertEquals(2L, m.giocatore.id); assertEquals(1, m.gol); assertTrue(m.casa)
    }

    @Test fun ilMisterNonRipeteSempreLoStessoGesto() {
        for (gol in listOf(true, false)) {
            val v = (0 until 1200).map { Intro83K.mister(it / 20f, gol) }; val fila = ArrayList<String>()
            v.forEach { assertTrue(it.second in 0f..1f && it.first in Scena83K.MOSSE); if (fila.lastOrNull() != it.first) fila += it.first }
            assertTrue("$fila", fila.toSet().size >= 6); val g = fila.filterIndexed { i, _ -> i % 2 == 0 }
            assertTrue("$g", g.zipWithNext().all { it.first != it.second })
            assertTrue("quasi sempre calmo", v.count { it.first in listOf("indica", "fianchi", "vigile") } > v.size * 0.6)
        }
    }

    @Test fun chiAbbracciaHaUnVicino() {
        // chi allunga il braccio (S = a destra di chi guarda, D = a sinistra) ha accanto un compagno in piedi o in ginocchio come lui
        for (seme in 0 until 400) { val p = FotoSquadra.posti(seme)
            for (fila in listOf(p.subList(0, 5), p.subList(5, 11).sortedBy { it.x })) {
                assertTrue(fila.zipWithNext().all { it.second.x - it.first.x in 0.60f..0.80f })
                assertFalse("$seme", fila.first().mossa in listOf("foto_abb", "foto_abbS", "foto_ginA", "foto_ginAS", "foto_giu", "foto_giuS"))
                assertFalse("$seme", fila.last().mossa in listOf("foto_abb", "foto_abbD", "foto_ginA", "foto_ginAD", "foto_giu", "foto_giuD"))
            } }
    }

    @Test fun nienteBracciaConserte() {
        for (gol in listOf(true, false)) for (t in 0 until 900) {
            assertNotEquals("conserte", Intro83K.mister(t / 20f, gol).first)
            Intro83K.quadro(t / 30f, gol).attori.forEach { assertNotEquals("conserte", it.mossa) }
        }
        for (c in listOf(true, false)) for (t in 0..70) { assertNotEquals("conserte", PrimaDelFischio.gesto(c, t / 10f)); assertTrue(PrimaDelFischio.gestoAllenatore(c, t / 10f) in Scena83K.MOSSE) }
        assertEquals("indica", PrimaDelFischio.gestoAllenatore(true, 0f)); assertEquals("indica", PrimaDelFischio.gestoAllenatore(false, 0f))
    }
}
