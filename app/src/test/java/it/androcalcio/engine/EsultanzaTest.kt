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
