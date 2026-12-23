package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.random.Random

/** Le dodici migliorie del 22/12: panchine, spot, coreografie speciali, cori ospiti, arbitro che non calcia. */
class Migliorie22Test {
    @Test fun allaPanchinaIlGolCambiaLUmore() {
        assertEquals(Panchina.Umore.ESULTA, Panchina.umore(50f, true, 2f, true, false, 30))
        assertEquals(Panchina.Umore.DISPERATO, Panchina.umore(50f, false, 2f, false, false, 30))
        assertTrue((0..200).map { Panchina.umore(it.toFloat(), true, 99f, false, false, 30) }.toSet().size >= 3)
        for (i in 0..300) assertTrue(abs(Panchina.passo(i * 0.1f, true)) <= Panchina.AREA)
        assertFalse(Panchina.inPiedi(0, 2f, false))
    }

    @Test fun gliSpotSceltiSiSalvanoEIRovinatiSiIgnorano() {
        val m = mapOf("Pizzeria Vesuvio" to SpotMarketing.Scelta(3, SpotMarketing.Stile.ZOOM), "Bar" to SpotMarketing.Scelta(0, SpotMarketing.Stile.SCORRE))
        assertEquals(m, SpotMarketing.decode(SpotMarketing.encode(m)))
        assertTrue(SpotMarketing.decode("a|99|0;b|1|9;c|x|0;;|1|1").isEmpty())
        assertEquals(SpotMarketing.predefinita("Bar"), SpotMarketing.di(emptyMap(), "Bar"))
    }

    @Test fun leCoreografieSpecialiEsconoSoloNelleGareSpeciali() {
        val speciali = setOf(Pubblico.Coreo.SCRITTA_DERBY, Pubblico.Coreo.SCRITTA_FINALE)
        repeat(500) { s -> assertFalse(Pubblico.scegli(s % 101, false, Random(s)) in speciali) }
        assertEquals(Pubblico.Coreo.SCRITTA_DERBY, Pubblico.inCorso(1, 5L, 60, true, null, Pubblico.Coreo.SCRITTA_DERBY))
        assertEquals(Pubblico.inCorso(1, 5L, 60, false, null), Pubblico.inCorso(1, 5L, 60, false, null, null))
    }

    @Test fun iTifosiOspitiHannoIlLoroCoro() {
        val m = Tifo.momentoCoroOspiti("Lecco", 0, 1)
        assertTrue(m.scritta!!.contains("LECCO"))
        assertEquals(Tifo.Gesto.NORMALE, m.casa); assertNotEquals(Tifo.Gesto.NORMALE, m.ospiti)
    }

    @Test fun arbitroGuardalineeEPanchineNonCalcianoLaPalla() {
        val m = Animazioni.Memoria()
        val g = listOf(Animazioni.Giocatore(1, 12f, 0f, true, false), Animazioni.Giocatore(-999, 10f, 0f, false, false, attivo = false))
        Animazioni.aggiorna(m, g, 10.5f, 0f, 0f); Animazioni.aggiorna(m, g, 10.5f, 0f, 1f / 30f); Animazioni.aggiorna(m, g, 11.5f, 0f, 1f / 30f)
        assertEquals(Animazioni.Gesto.NESSUNO, m.st[-999]!!.gesto)
        assertEquals(Animazioni.Gesto.CALCIO, m.st[1]!!.gesto)
    }
}
