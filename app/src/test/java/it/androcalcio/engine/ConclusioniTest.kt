package it.androcalcio.engine

import it.androcalcio.data.Player
import it.androcalcio.data.Team
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ConclusioniTest {
    private fun squadra(id: Long) = Team(id = id, name = "S$id", shortName = "S$id", colorPrimary = 0, colorSecondary = 0, budget = 0, stadiumCapacity = 1000, ticketPrice = 10, sponsor = "")
    private fun rosa(id: Long) = Formation.F442.repartiPosti().mapIndexed { i, r -> Player(id = id * 100 + i, teamId = id, name = "G$id$i", role = r, age = 25, overall = 70, morale = 70, salary = 1, nationality = "Italia") }

    /** Partite vere raccontate: nessun tiro da lontanissimo, l'ultimo passaggio arriva vicino a chi tira, si costruisce. */
    @Test fun nessunoTiraDaCentrocampo() {
        val d = ArrayList<Float>(); var punizioni = 0; var lontanissimi = 0
        for (k in 1L..160L) {
            val m = LiveMatch(squadra(k), rosa(k), squadra(k + 100), rosa(k + 100), Formation.F442, Formation.F433, 60, 60, null, null, null, null, rng = kotlin.random.Random(k), immersivo = true)
            var g = 0; while (!m.finished && g++ < 200) m.step()
            for (e in m.events.filter { it.percorso.size >= 2 && it.type in listOf(EventType.GOAL, EventType.SAVE, EventType.MISS) }) {
                val da = if (e.text.contains("Punizione")) { punizioni++; e.percorso.first() } else e.percorso.last()
                if (e.text.contains("igore") || e.text.contains("angolo")) continue
                if (TipoGol.di(e) == TipoGol.Tipo.DA_CENTROCAMPO) { assertEquals(EventType.GOAL, e.type); lontanissimi++; continue }
                val dist = if (e.home) 1f - da.first else da.first
                assertTrue("${e.text} da ${dist * 105} metri", dist <= Conclusioni.MASSIMA + 1e-3f); d += dist
                if (!e.text.contains("Punizione")) {
                    assertTrue(e.percorso.size >= 4)
                    val p = e.percorso[e.percorso.size - 2]; assertTrue(abs(p.first - e.percorso.last().first) * 105f < 11f)
                    if (dist > 0.19f) assertTrue("palla larga e poi tiro da fuori", abs(p.second - e.percorso.last().second) < 0.25f)
                }
            }
        }
        assertTrue(d.size > 200 && punizioni > 5)
        assertTrue("gol da centrocampo: $lontanissimi in 160 partite", lontanissimi in 1..25)
        val inArea = d.count { it < 0.157f } / d.size.toFloat()
        assertTrue("tiri in area $inArea", inArea in 0.45f..0.75f)
    }

    private fun tiro(esito: ScenaTiro.Esito, volo: Float, aY: Float, id: Long) =
        ScenaTiro.Tiro(true, esito, 0.72f, 0.45f, if (esito == ScenaTiro.Esito.PARATA) 0.945f else 1.012f, aY, 0f, volo, id, portiere = Portieri.Dati(75, 75))

    @Test fun suiTiriLunghiIlPortiereAspettaESiTuffaAllUltimo() {
        for (e in listOf(ScenaTiro.Esito.GOL, ScenaTiro.Esito.PARATA)) for (volo in listOf(0.9f, 1.2f, 1.6f)) for (y in listOf(0.45f, 0.47f, 0.54f, 0.55f)) for (id in 1L..12L) {
            val t0 = tiro(e, volo, y, id)
            assertTrue(Portieri.attende(t0.copy(t = volo * 0.4f)))
            assertFalse(Portieri.attende(t0.copy(t = volo)))
            assertTrue("a terra prima della palla", Portieri.secondi(t0.copy(t = volo))!! <= Portieri.mossa(t0).tocco + 0.01f)
            var p = Portieri.posizione(t0); var t = 0f
            while (t < ScenaTiro.DURATA) { val q = Portieri.posizione(t0.copy(t = t)); assertTrue("$e $volo $y $id a $t", abs(q.second - p.second) * Falso3D.LARGHEZZA * 60f < 13f); p = q; t += 1 / 60f }
            val m = Portieri.mossa(t0)
            if (e == ScenaTiro.Esito.PARATA && m.lati && Portieri.lontano(t0) > m.reach)
                assertEquals(y, Portieri.posizione(t0.copy(t = volo)).second + Portieri.lato(t0) * m.reach / Falso3D.LARGHEZZA, 0.004f)
        }
    }

    @Test fun scavalcatoCorreIndietroSenzaSalti() {
        for (casa in listOf(true, false)) {
            val t0 = ScenaTiro.Tiro(casa, ScenaTiro.Esito.GOL, if (casa) 0.52f else 0.48f, 0.5f, if (casa) 1.012f else -0.012f, 0.47f, 0f, 2.2f, 5L, true, TipoGol.Tipo.DA_CENTROCAMPO,
                gkX = if (casa) 0.84f else 0.16f)
            assertTrue(Portieri.scavalcato(t0)); var p = Portieri.posizione(t0); var t = 0f
            while (t < ScenaTiro.DURATA) { val q = Portieri.posizione(t0.copy(t = t)); assertTrue(abs(q.first - p.first) * 105f * 60f < 6.6f); assertTrue(q.first in 0.03f..0.97f); p = q; t += 1 / 60f }
            assertTrue(abs(p.first - t0.gkX) * 105f > 6f)
        }
    }

    @Test fun iModuliNuoviLiUsaAncheIlComputer() {
        val s = (1L..600L).map { schemaAbituale(it) }
        for (f in listOf(Formation.F442D, Formation.F4222, Formation.F4321, Formation.F5212)) assertTrue(f.label, s.count { it == f } in 8..50)
    }

    /** Da qualunque posto: la parata è raggiungibile, le mani arrivano sulla palla e il corpo non corre mai più di un uomo vero. */
    @Test fun nessunPortiereSiTeletrasporta() {
        for (gy in listOf(0.44f, 0.462f, 0.48f, 0.5f, 0.52f, 0.538f, 0.56f)) for (volo in listOf(0.3f, 0.45f, 0.7f, 1.1f, 1.6f)) for (y in listOf(0.44f, 0.46f, 0.5f, 0.53f, 0.56f)) for (alto in listOf(false, true)) for (id in 1L..8L) {
            val a = ScenaTiro.Tiro(true, ScenaTiro.Esito.PARATA, 0.8f, 0.4f, 0.945f, y, 0f, volo, id, alto, gkX = 0.945f, gkY = gy, portiere = Portieri.Dati(70, 70))
            val t0 = a.copy(aY = Portieri.raggiungibile(a)); assertTrue(t0.aY in 0.45f..0.55f)
            var p = Portieri.posizione(t0); var t = 0f
            while (t < ScenaTiro.DURATA) { val q = Portieri.posizione(t0.copy(t = t)); val v = abs(q.second - p.second) * 68f * 60f; assertTrue("$gy $volo $y a $t: $v m/s", v < 9.5f); p = q; t += 1 / 60f }
            val m = Portieri.mossa(t0)
            if (m.lati && Portieri.lontano(t0) > m.reach) assertEquals(t0.aY, Portieri.posizione(t0.copy(t = volo)).second + Portieri.lato(t0) * m.reach / 68f, 0.006f)
        }
    }

    @Test fun daVicinoNonCambiaNulla() { val t = tiro(ScenaTiro.Esito.PARATA, 0.45f, 0.54f, 3); assertFalse(Portieri.attende(t.copy(t = 0.1f))) }
}
