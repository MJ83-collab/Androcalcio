package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class EsultanzaTest {
    private val pos = (1..10).associate { it to Esultanza.Pt(0.3f + 0.05f * it, 0.1f + 0.08f * it) }

    @Test
    fun ognunoHaUnBersaglioDentroIlCampo() {
        for (tipo in Esultanza.Tipo.values()) for (casa in listOf(true, false)) {
            val b = Esultanza.bersagli(tipo, casa, 10, pos)
            assertEquals("$tipo $casa", pos.keys, b.keys)
            b.values.forEach { assertTrue("$tipo $it", it.x in 0f..1f && it.y in 0f..1f) }
        }
    }

    @Test
    fun marcatoreSconosciutoUsaIlPiuAvanzato() {
        val b = Esultanza.bersagli(Esultanza.Tipo.ABBRACCIO, true, 99, pos)
        assertEquals(pos.getValue(10), b.getValue(10))           // il più avanzato (x più grande) resta dov'è e gli altri lo circondano
        val o = Esultanza.bersagli(Esultanza.Tipo.ABBRACCIO, false, 99, pos)
        assertEquals(pos.getValue(1), o.getValue(1))             // gli ospiti attaccano a sinistra
    }

    @Test
    fun corsaAllaBandierinaVaVersoLaPortaGiusta() {
        val casa = Esultanza.bersagli(Esultanza.Tipo.BANDIERINA, true, 10, pos).getValue(10)
        val ospiti = Esultanza.bersagli(Esultanza.Tipo.BANDIERINA, false, 1, pos).getValue(1)
        assertTrue(casa.x > 0.9f); assertTrue(ospiti.x < 0.1f)
    }

    @Test
    fun scegliDaTutteEVuotoSeNessuno() {
        val viste = (1..5000).map { Esultanza.scegli(Random(it)) }.toSet()
        assertEquals(Esultanza.Tipo.values().toSet(), viste)
        assertTrue(Esultanza.bersagli(Esultanza.Tipo.TRENINO, true, 1, emptyMap()).isEmpty())
    }
}

class EsultanzeCinquantaTest {
    @Test fun cinquantaEsultanzeConNomiDiversi() {
        val t = Esultanza.Tipo.values()
        assertEquals(71, t.size)   // 66 + 5 esultanze ISS (07/12)
        assertEquals(71, t.map { it.nome }.toSet().size)
    }

    @Test fun gestiSiMuovonoESiFermano() {
        assertEquals(Esultanza.Pose.FERMA, Esultanza.pose(Esultanza.Gesto.NESSUNO, 1f))
        assertTrue(Esultanza.pose(Esultanza.Gesto.SALTO, 0.19f).dy > 0.3f)
        val mezza = Esultanza.pose(Esultanza.Gesto.CAPRIOLA, 0.9f)
        assertTrue(mezza.rot in 150f..210f && mezza.dy > 0.5f)
        assertTrue(Esultanza.pose(Esultanza.Gesto.SDRAIATO, 2f).rot > 80f)
        assertTrue(Esultanza.pose(Esultanza.Gesto.GINOCCHIA, 2f).sy < 0.8f)
    }
}

/** Lavoro 107: esultanza in tre fasi, gruppo compatto, avversari fermi. */
class EsultanzaFasiTest {
    private val pos = (1..10).associate { it to Esultanza.Pt(0.3f + 0.05f * it, 0.1f + 0.08f * it) }

    @Test fun treFasiInOttoSecondi() {
        assertEquals(8000, Esultanza.DURATA_MS)
        assertEquals(Esultanza.Fase.CORSA, Esultanza.fase(1f))
        assertEquals(Esultanza.Fase.ARRIVO, Esultanza.fase(3f))
        assertEquals(Esultanza.Fase.FINALE, Esultanza.fase(6f))
        assertTrue(Esultanza.zoom(0f) < Esultanza.zoom(7f))
    }

    @Test fun soloIPiuViciniRaggiungonoIlMarcatore() {
        for (tipo in Esultanza.Tipo.values()) {
            val p = Esultanza.piano(tipo, true, 10, pos)
            assertEquals(pos.keys, p.keys)
            val gruppo = p.filterValues { it.partecipa }.keys
            if (tipo.schema == Esultanza.Schema.DISTANZA) assertEquals(setOf(10), gruppo)
            else assertEquals("$tipo", setOf(10, 9, 8, 7, 6, 5, 4), gruppo)   // i 6 più vicini al 10
            p.filterValues { !it.partecipa }.forEach { (i, q) -> assertEquals(pos.getValue(i), q.dove) }   // gli altri restano lì
            p.values.forEach { q -> assertTrue("$tipo", q.dove.x in 0f..1f && q.dove.y in 0f..1f && q.parte < Esultanza.FINE_CORSA) }
        }
    }

    @Test fun compagniPartonoUnoDopoLAltro() {
        val p = Esultanza.piano(Esultanza.Tipo.ABBRACCIO, true, 10, pos)
        assertEquals(0f, p.getValue(10).parte, 0f)
        assertTrue(p.getValue(9).parte < p.getValue(4).parte)
    }

    @Test fun gestiPerFase() {
        // il marcatore corre a braccia alzate, poi fa il suo gesto
        assertEquals(Esultanza.pose(Esultanza.Gesto.BRACCIA, 1f), Esultanza.poseMarcatoreFasi(Esultanza.Tipo.CAPRIOLA, 1f))
        // i compagni del gruppo non saltano mentre corrono
        assertEquals(Esultanza.Pose.FERMA, Esultanza.poseCompagnoFasi(Esultanza.Tipo.SALTI_CERCHIO, 3f, 2, true))
        assertTrue(Esultanza.poseCompagnoFasi(Esultanza.Tipo.SALTI_CERCHIO, 5.2f, 0, true).dy > 0f)
        assertTrue(Esultanza.DELUSO.sy < 1f)
    }
}
