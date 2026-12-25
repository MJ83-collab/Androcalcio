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
        val d = ArrayList<Float>(); var punizioni = 0
        for (k in 1L..40L) {
            val m = LiveMatch(squadra(k), rosa(k), squadra(k + 100), rosa(k + 100), Formation.F442, Formation.F433, 60, 60, null, null, null, null, rng = kotlin.random.Random(k), immersivo = true)
            var g = 0; while (!m.finished && g++ < 200) m.step()
            for (e in m.events.filter { it.percorso.size >= 2 && it.type in listOf(EventType.GOAL, EventType.SAVE, EventType.MISS) }) {
                val da = if (e.text.contains("Punizione")) { punizioni++; e.percorso.first() } else e.percorso.last()
                if (e.text.contains("igore") || e.text.contains("angolo")) continue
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

    @Test fun daVicinoNonCambiaNulla() { val t = tiro(ScenaTiro.Esito.PARATA, 0.45f, 0.54f, 3); assertFalse(Portieri.attende(t.copy(t = 0.1f))) }
}
