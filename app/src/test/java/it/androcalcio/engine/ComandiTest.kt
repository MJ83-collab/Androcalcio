package it.androcalcio.engine

import it.androcalcio.data.Player
import it.androcalcio.engine.Comandi.Azione
import it.androcalcio.engine.Comandi.Combo
import it.androcalcio.engine.Comandi.Tasto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

class ComandiTest {
    @Test fun diPartenzaComeFC27() {
        val m = Comandi.FC27
        assertEquals(Combo(Tasto.A), m[Azione.PASSAGGIO]); assertEquals(Combo(Tasto.B), m[Azione.TIRO]); assertEquals(Combo(Tasto.X), m[Azione.CROSS]); assertEquals(Combo(Tasto.Y), m[Azione.FILTRANTE])
        assertEquals(Combo(Tasto.RT), m[Azione.SCATTO]); assertEquals(Combo(Tasto.B, Tasto.RB), m[Azione.TIRO_GIRO]); assertEquals(Combo(Tasto.B, Tasto.LB), m[Azione.PALLONETTO])
        assertEquals(Combo(Tasto.B), m[Azione.CONTRASTO]); assertEquals(Combo(Tasto.X), m[Azione.SCIVOLATA]); assertEquals(Combo(Tasto.LB), m[Azione.CAMBIA]); assertEquals(Combo(Tasto.LT), m[Azione.TEMPOREGGIA])
        for (f in Comandi.Fase.values()) { val l = Azione.values().filter { it.fase == f }.map { it.base }; assertEquals(l.size, l.toSet().size) }
    }

    @Test fun cambiareScambiaESiSalva() {
        val m = Comandi.cambia(Comandi.FC27, Azione.TIRO, Combo(Tasto.X))
        assertEquals(Combo(Tasto.X), m[Azione.TIRO]); assertEquals(Combo(Tasto.B), m[Azione.CROSS]); assertEquals("la difesa non cambia", Combo(Tasto.X), m[Azione.SCIVOLATA])
        assertEquals(m, Comandi.decode(Comandi.encode(m))); assertEquals(Comandi.FC27, Comandi.decode(null)); assertEquals(Comandi.FC27, Comandi.decode("TIRO=ZZ;boh;=;PASSAGGIO=B"))
    }

    @Test fun leCombinazioniVincono() {
        val v = ArrayList<String>(); val l = Comandi.Lettore({ Comandi.FC27 }, { Comandi.Fase.ATTACCO }) { a, g -> v += a.name + if (g) "+" else "-" }
        l.evento(Tasto.B, true); l.evento(Tasto.B, true); l.evento(Tasto.B, false)
        l.evento(Tasto.RB, true); l.evento(Tasto.B, true); l.evento(Tasto.RB, false); l.evento(Tasto.B, false)
        assertEquals(listOf("TIRO+", "TIRO-", "CONTROLLATA+", "TIRO_GIRO+", "CONTROLLATA-", "TIRO_GIRO-"), v)
        assertEquals(0f to 0f, Comandi.leva(0.1f, 0.1f)); assertEquals(1f, Comandi.leva(1f, 0f).first, 0.001f); assertTrue(hypot(Comandi.leva(1f, 1f).first, Comandi.leva(1f, 1f).second) <= 1.001f)
    }

    private fun rosa(id: Long) = Formation.F433.repartiPosti().mapIndexed { i, r -> Player(id = id * 100 + i, teamId = id, name = "G", role = r, age = 25, overall = 70, morale = 70, salary = 1, nationality = "Italia") }
    private fun nuova(tu: Boolean, s: Int) = rosa(1).let { Giocata(true, tu, it[9], it, rosa(2), 0.3, 0.5f, kotlin.random.Random(s)) }

    /** Ogni azione del controller funziona e l'azione finisce sempre, anche premendo a caso. */
    @Test fun tuttiITastiFunzionano() {
        for (a in listOf(Azione.PASSAGGIO, Azione.TESO, Azione.CROSS, Azione.FILTRANTE, Azione.FILTRANTE_ALTO)) { val g = nuova(true, 2); g.levaX = -0.5f; g.levaY = 0.8f; g.azione(a, true); repeat(12) { g.passo(1 / 60f) }; if (g.fine == null) { g.azione(a, false); assertEquals(a.name, -1, g.possesso) } }
        for (a in listOf(Azione.TIRO, Azione.TIRO_GIRO, Azione.PALLONETTO)) { val g = nuova(true, 2); g.azione(a, true); repeat(6) { g.passo(1 / 60f) }; g.azione(a, false); repeat(12) { g.passo(1 / 60f) }; assertTrue(a.name, g.tiro != null)
            assertEquals(when (a) { Azione.PALLONETTO -> TipoGol.Tipo.PALLONETTO; Azione.TIRO_GIRO -> TipoGol.Tipo.A_GIRO; else -> TipoGol.Tipo.RASOTERRA }, g.tiro!!.tipo) }
        val veloce = nuova(true, 1).let { g -> g.levaX = -1f; repeat(40) { g.passo(1 / 60f) }; g.uomini[g.scelto].v }; val piano = nuova(true, 1).let { g -> g.azione(Azione.PROTEGGI, true); g.levaX = -1f; repeat(40) { g.passo(1 / 60f) }; g.uomini[g.scelto].v }
        assertTrue("$piano $veloce", piano < veloce * 0.7f)
        val d = nuova(false, 1); val prima = d.scelto; d.azione(Azione.CAMBIA, true); assertTrue(d.scelto != prima && d.scelto in 12..21)
        val u = nuova(false, 1); u.azione(Azione.PORTIERE, true); val x0 = u.portiere.x; repeat(60) { u.passo(1 / 60f) }; assertTrue(u.portiere.x < x0 - 2f)
        for (tu in listOf(true, false)) for (s in 0 until 150) { val g = nuova(tu, s); val r = kotlin.random.Random(s); var t = 0f; val fase = if (tu) Comandi.Fase.ATTACCO else Comandi.Fase.DIFESA
            val l = Comandi.Lettore({ Comandi.FC27 }, { fase }) { a, giu -> g.azione(a, giu) }
            while (!g.chiusa) { if (r.nextFloat() < 0.1f) l.evento(Tasto.values().random(r), r.nextBoolean()); if (r.nextFloat() < 0.05f) { g.levaX = r.nextFloat() * 2 - 1; g.levaY = r.nextFloat() * 2 - 1; g.scegliVerso(g.levaX, g.levaY) }
                g.passo(1 / 60f); t += 1 / 60f; assertTrue("infinita $tu $s", t < 26f) } }
    }
}
