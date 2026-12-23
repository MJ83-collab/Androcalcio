package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class VentoTest {
    private fun cond(t: Meteo.Tempo) = Meteo.Condizioni(t, Meteo.Campo.BUONO)

    @Test fun stessaPartitaStessoVento() {
        val c = cond(Meteo.Tempo.VENTO)
        val k = Vento.chiave(3, 7, c)
        assertEquals(Vento.alMinuto(c, k, 10), Vento.alMinuto(c, Vento.chiave(3, 7, c), 10))
    }

    @Test fun ventoForteSoloColTempoVento() {
        for (i in 1L..200L) {
            assertEquals(2, Vento.di(Meteo.Tempo.VENTO, i).forza)
            assertTrue(Vento.di(Meteo.Tempo.SOLE, i).forza <= 1)
            assertEquals(0, Vento.di(Meteo.Tempo.NEBBIA, i).forza)
        }
    }

    @Test fun brezzaQualcheVoltaNonSempre() {
        val brezze = (1L..1000L).count { Vento.di(Meteo.Tempo.SOLE, it).forza == 1 }
        assertTrue("brezze: $brezze", brezze in 300..500)
    }

    @Test fun siGiraNelSecondoTempo() {
        val c = cond(Meteo.Tempo.VENTO)
        val k = Vento.chiave(1, 2, c)
        val primo = Vento.alMinuto(c, k, 30); val secondo = Vento.alMinuto(c, k, 60)
        assertEquals(-primo.lungo, secondo.lungo, 1e-6f)
        assertEquals(-primo.largo, secondo.largo, 1e-6f)
        assertEquals(Vento.bonus(primo, true), Vento.bonus(secondo, false), 1e-9)
    }

    @Test fun effettoPiccoloESpecchiato() {
        for (i in 1L..300L) for (t in listOf(Meteo.Tempo.VENTO, Meteo.Tempo.SOLE)) {
            val v = Vento.di(t, i)
            val bc = Vento.bonus(v, true); val bo = Vento.bonus(v, false)
            assertTrue(abs(bc) <= Vento.BONUS_FORTE + 1e-9)
            if (v.forza == 1) assertTrue(abs(bc) <= Vento.BONUS_BREZZA + 1e-9)
            assertEquals(-bc, bo, 1e-12)
        }
        assertEquals(0.0, Vento.bonus(Vento.CALMO, true), 0.0)
    }

    @Test fun conVentoToccaSoloTiriECross() {
        val e = Meteo.effetti(Meteo.Tempo.VENTO, Meteo.Campo.BUONO)
        val f = Vento.conVento(e, 0.03)
        assertEquals(e.tiriLontani + 0.03, f.tiriLontani, 1e-12)
        assertEquals(e.cross + 0.03, f.cross, 1e-12)
        assertEquals(e.passaggi, f.passaggi, 0.0)
        assertEquals(e, Vento.conVento(e, 0.0))
    }

    @Test fun palloVolaPiuLungoColVentoAlleSpalle() {
        val te = PallaFisica.NORMALE
        assertTrue(PallaFisica.caduta(te, 0.2f) > PallaFisica.caduta(te))
        assertTrue(PallaFisica.caduta(te, -0.2f) < PallaFisica.caduta(te))
        // Con qualsiasi spinta la palla arriva a terra sul ricevitore e non vola sottoterra
        for (sp in listOf(-0.22f, -0.08f, 0f, 0.08f, 0.22f)) {
            assertEquals(0f, PallaFisica.quota(1f, 1f, te, sp), 0.02f)
            for (k in 0..100) assertTrue(PallaFisica.quota(k / 100f, 1f, te, sp) >= 0f)
        }
        // Senza vento resta tutto come nel passo 1
        assertEquals(PallaFisica.quota(0.5f, 1f, te), PallaFisica.quota(0.5f, 1f, te, 0f), 1e-6f)
    }

    @Test fun spintaSegueLaDirezione() {
        val v = Vento.Stato(2, 1f, 0f)
        assertTrue(Vento.spintaVolo(v, 0.3f, 0f) > 0f)
        assertTrue(Vento.spintaVolo(v, -0.3f, 0f) < 0f)
        assertEquals(0f, Vento.spintaVolo(v, 0f, 0.3f), 1e-6f)
        assertEquals("→→", Vento.freccia(v))
        assertEquals("←", Vento.freccia(Vento.Stato(1, -1f, 0f)))
        assertEquals("", Vento.freccia(Vento.CALMO))
    }
}
