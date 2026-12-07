package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ArbitriTest {
    @Test fun arbitroDietroEDiLatoAllAzione() {
        val (x, y) = Arbitri.mira(0.7f, 0.3f, true)
        assertTrue(x < 0.7f)                     // dietro a chi attacca verso destra
        assertTrue(y > 0.3f)                     // verso il centro del campo
        val d = kotlin.math.hypot((x - 0.7f) * Falso3D.LUNGHEZZA, (y - 0.3f) * Falso3D.LARGHEZZA)
        assertTrue("distanza $d", d in 6f..14f)  // vicino, dentro l'inquadratura
    }

    @Test fun corsaNonTeletrasporta() {
        val n = Arbitri.segui(0.2f to 0.5f, 0.8f to 0.5f, 0.05f)
        assertTrue((n.first - 0.2f) * Falso3D.LUNGHEZZA <= 0.36f)
    }

    @Test fun lineaSulPenultimoDifensore() {
        val ospiti = listOf(0.98f, 0.8f, 0.78f, 0.75f, 0.7f, 0.6f, 0.6f, 0.55f, 0.5f, 0.45f, 0.4f)
        assertEquals(0.8f, Arbitri.linea(ospiti, 0.6f, true), 0.001f)
        assertEquals(0.9f, Arbitri.linea(ospiti, 0.9f, true), 0.001f)   // palla oltre la difesa: segue la palla
        assertTrue(abs(Arbitri.linea(listOf(0.02f, 0.2f, 0.3f), 0.4f, false) - 0.2f) < 0.001f)
    }

    @Test fun gesti() {
        assertEquals(Arbitri.Gesto.GIALLO, Arbitri.gesto("FALLO · GIALLO"))
        assertEquals(Arbitri.Gesto.ROSSO, Arbitri.gesto("FALLO · ROSSO"))
        assertEquals(Arbitri.Gesto.VAR, Arbitri.gesto("VAR · L'ARBITRO RIVEDE AL MONITOR"))
        assertEquals(Arbitri.Gesto.PUNIZIONE, Arbitri.gesto("FUORIGIOCO"))
        assertEquals(Arbitri.Gesto.NESSUNO, Arbitri.gesto(null))
    }
}
