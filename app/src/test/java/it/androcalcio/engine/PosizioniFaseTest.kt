package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PosizioniFaseTest {
    private val f = Formation.F442
    private val t = Cervello.Tattica.NORMALE
    private fun base(fase: Lavagna.Fase) = Lavagna.posizioni(f, t, fase)

    @Test fun senzaSpostamentiNienteCambia() {
        assertEquals(PosizioniFase.Effetto.NEUTRO, PosizioniFase.effetto(PosizioniFase.Piano(), f, t))
        assertNull(PosizioniFase.spostamenti(PosizioniFase.Piano(), f, t))
        val x = FloatArray(22) { 0.5f }; val y = FloatArray(22) { 0.5f }
        PosizioniFase.applica(x, y, null, true, 0.7f, 1f)
        assertTrue(x.all { it == 0.5f })
    }

    @Test fun ogniFaseHaLaSuaPosizione() {
        val b = base(Lavagna.Fase.ATTACCO)
        val p = PosizioniFase.Piano().sposta(f, Lavagna.Fase.ATTACCO, 2, b[2].first + 0.2f, b[2].second)
        assertEquals(b[2].first + 0.2f, Lavagna.posizioni(f, t, Lavagna.Fase.ATTACCO, p)[2].first, 1e-4f)
        assertEquals(base(Lavagna.Fase.DIFESA)[2], Lavagna.posizioni(f, t, Lavagna.Fase.DIFESA, p)[2])
        // un altro modulo non cambia
        assertTrue(p.vuoto(Formation.F433))
    }

    @Test fun ripristinaSoloLaFase() {
        val p = PosizioniFase.Piano()
            .sposta(f, Lavagna.Fase.ATTACCO, 3, 0.7f, 0.2f)
            .sposta(f, Lavagna.Fase.DIFESA, 3, 0.2f, 0.4f)
            .ripristina(f, Lavagna.Fase.ATTACCO)
        assertTrue(p.di(f, Lavagna.Fase.ATTACCO).isEmpty())
        assertEquals(1, p.di(f, Lavagna.Fase.DIFESA).size)
    }

    @Test fun salvataggioERilettura() {
        val p = PosizioniFase.Piano().sposta(f, Lavagna.Fase.PRESSING, 5, 0.61f, 0.33f).sposta(Formation.F433, Lavagna.Fase.COSTRUZIONE, 1, 0.3f, 0.1f)
        val r = PosizioniFase.Piano.decodifica(p.codifica())
        assertEquals(0.61f, r.di(f, Lavagna.Fase.PRESSING)[5]!!.first, 1e-3f)
        assertEquals(0.1f, r.di(Formation.F433, Lavagna.Fase.COSTRUZIONE)[1]!!.second, 1e-3f)
        assertEquals(PosizioniFase.Piano(), PosizioniFase.Piano.decodifica("roba;rotta,1"))
    }

    @Test fun piuUominiAvantiPiuOccasioniEPiuRischi() {
        var p = PosizioniFase.Piano()
        val b = base(Lavagna.Fase.ATTACCO)
        for (i in 1..4) p = p.sposta(f, Lavagna.Fase.ATTACCO, i, b[i].first + 0.12f, b[i].second)
        val e = PosizioniFase.effetto(p, f, t)
        assertTrue(e.attacco > 1.0); assertTrue(e.subito > 1.0)
    }

    @Test fun difesaBassaEStrettaSubisciMeno() {
        var p = PosizioniFase.Piano()
        val b = base(Lavagna.Fase.DIFESA)
        for (i in 1..4) p = p.sposta(f, Lavagna.Fase.DIFESA, i, b[i].first - 0.08f, 0.5f + (b[i].second - 0.5f) * 0.7f)
        val e = PosizioniFase.effetto(p, f, t)
        assertTrue(e.subito < 1.0)
    }

    @Test fun tettoRispettato() {
        var p = PosizioniFase.Piano()
        for (fase in Lavagna.Fase.values()) for (i in 1..10) p = p.sposta(f, fase, i, 0.97f, if (i % 2 == 0) 0.03f else 0.97f)
        val e = PosizioniFase.effetto(p, f, t)
        for (v in listOf(e.attacco, e.subito, e.possesso)) assertTrue("$e", v in (1 - PosizioniFase.TETTO - 1e-9)..(1 + PosizioniFase.TETTO + 1e-9))
    }

    @Test fun inPartitaGliOspitiSonoGirati() {
        val b = base(Lavagna.Fase.ATTACCO)
        val p = PosizioniFase.Piano().sposta(f, Lavagna.Fase.ATTACCO, 2, b[2].first + 0.1f, b[2].second)
        val s = PosizioniFase.spostamenti(p, f, t)
        // casa in attacco a destra con la palla avanti
        val x = FloatArray(22) { 0.5f }; val y = FloatArray(22) { 0.5f }
        PosizioniFase.applica(x, y, s, true, 0.8f, 1f)
        assertEquals(0.6f, x[2], 1e-3f)
        // ospiti in attacco a sinistra: si spostano verso sinistra
        val x2 = FloatArray(22) { 0.5f }; val y2 = FloatArray(22) { 0.5f }
        PosizioniFase.applica(x2, y2, s, false, 0.2f, -1f)
        assertEquals(0.4f, x2[13], 1e-3f)
        // gioco fermo: niente
        val x3 = FloatArray(22) { 0.5f }
        PosizioniFase.applica(x3, FloatArray(22) { 0.5f }, s, true, 0.8f, 0f)
        assertEquals(0.5f, x3[2], 1e-6f)
    }

    @Test fun faseInPartita() {
        assertEquals(Lavagna.Fase.COSTRUZIONE, PosizioniFase.faseInPartita(true, 0.3f, 1f))
        assertEquals(Lavagna.Fase.ATTACCO, PosizioniFase.faseInPartita(true, 0.7f, 1f))
        assertEquals(Lavagna.Fase.DIFESA, PosizioniFase.faseInPartita(true, 0.3f, -1f))
        assertEquals(Lavagna.Fase.PRESSING, PosizioniFase.faseInPartita(false, 0.3f, 1f))
    }

    @Test fun cerchiDellaLavagnaNonSiCoprono() {
        for (mod in Formation.values()) for (fase in Lavagna.Fase.values()) {
            val l = Lavagna.posizioni(mod, t, fase)
            for (a in 0 until 11) for (b in a + 1 until 11)
                assertTrue("$mod $fase $a-$b", kotlin.math.hypot(l[a].first - l[b].first, (l[a].second - l[b].second) / 1.5f) > 0.04f)
        }
    }
}
