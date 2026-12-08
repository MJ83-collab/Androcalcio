package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContrastoTest {
    private val pesante = Duelli.Atleta(ag = 80, ve = 70, peso = 90.0, altezza = 190)
    private val leggero = Duelli.Atleta(ag = 40, ve = 40, peso = 64.0, altezza = 170)
    private val medio = Duelli.Atleta()

    @Test fun impattoSegueMassaEVelocita() {
        val forte = Contrasto.impatto(Duelli.Tipo.SPALLA, pesante, leggero)
        val debole = Contrasto.impatto(Duelli.Tipo.SPALLA, leggero, pesante)
        assertTrue("$forte > $debole", forte > 1.2f && debole < 1.0f && forte > debole + 0.5f)
        // pari: la spallata pesa più della scivolata, che pesa più del piede
        assertTrue(Contrasto.impatto(Duelli.Tipo.SPALLA, medio, medio) > Contrasto.impatto(Duelli.Tipo.SCIVOLATA, medio, medio))
        assertTrue(Contrasto.impatto(Duelli.Tipo.SCIVOLATA, medio, medio) > Contrasto.impatto(Duelli.Tipo.PIEDE, medio, medio))
        // più veloce a parità di massa = più urto
        assertTrue(Contrasto.impatto(Duelli.Tipo.PIEDE, medio.copy(ve = 90), medio) > Contrasto.impatto(Duelli.Tipo.PIEDE, medio.copy(ve = 30), medio))
        for (t in Duelli.Tipo.values()) for (a in listOf(pesante, leggero, medio)) for (b in listOf(pesante, leggero, medio))
            assertTrue(Contrasto.impatto(t, a, b) in 0.4f..1.7f)
    }

    @Test fun spintaEntroILimiti() {
        for (t in Duelli.Tipo.values()) for (i in 0..20) {
            val s = Contrasto.spinta(0.4f + i * 0.065f, t)
            assertTrue(s in 0.003f..0.03f)
        }
        assertTrue(Contrasto.spinta(1.5f, Duelli.Tipo.SPALLA) > Contrasto.spinta(1.5f, Duelli.Tipo.PIEDE))
    }

    @Test fun nonCeFalloSeIlDifensorePrendeLaPallaOInAria() {
        for (t in Duelli.Tipo.values()) assertEquals(0f, Contrasto.pFallo(t, pesante, leggero, Duelli.Esito.RUBATA), 0f)
        assertEquals(0f, Contrasto.pFallo(Duelli.Tipo.AEREO, pesante, leggero, Duelli.Esito.SALTATO), 0f)
    }

    @Test fun falloPiuProbabileSeSaltatoEAggressivo() {
        val s = Contrasto.pFallo(Duelli.Tipo.SCIVOLATA, medio, medio, Duelli.Esito.SALTATO)
        val c = Contrasto.pFallo(Duelli.Tipo.SCIVOLATA, medio, medio, Duelli.Esito.CONTESA)
        assertTrue(s > c)
        assertTrue(Contrasto.pFallo(Duelli.Tipo.PIEDE, medio.copy(ag = 90), medio, Duelli.Esito.CONTESA) >
            Contrasto.pFallo(Duelli.Tipo.PIEDE, medio.copy(ag = 10), medio, Duelli.Esito.CONTESA))
        assertTrue(Contrasto.pFallo(Duelli.Tipo.SCIVOLATA, medio, medio, Duelli.Esito.SALTATO) >
            Contrasto.pFallo(Duelli.Tipo.PIEDE, medio, medio, Duelli.Esito.SALTATO))
        for (t in Duelli.Tipo.values()) for (e in Duelli.Esito.values())
            assertTrue(Contrasto.pFallo(t, pesante, leggero, e) in 0f..0.6f)
    }

    private fun quanti(sev: Int, cap: Int, imp: Float, v: Contrasto.Verdetto): Int {
        var n = 0
        for (i in 0 until 100) for (j in 0 until 10) if (Contrasto.verdetto(sev, cap, imp, i / 100f, j / 10f) == v) n++
        return n
    }

    @Test fun arbitroSeveroFischiaDiPiuETuttiEIVerdettiEsistono() {
        assertTrue(quanti(3, 2, 1f, Contrasto.Verdetto.FISCHIA) > quanti(1, 2, 1f, Contrasto.Verdetto.FISCHIA))
        assertTrue(quanti(2, 3, 1f, Contrasto.Verdetto.FISCHIA) > quanti(2, 1, 1f, Contrasto.Verdetto.FISCHIA))
        assertTrue(quanti(2, 2, 1.5f, Contrasto.Verdetto.FISCHIA) > quanti(2, 2, 0.6f, Contrasto.Verdetto.FISCHIA))
        for (sev in 1..3) for (cap in 1..3) {
            assertTrue(quanti(sev, cap, 1f, Contrasto.Verdetto.VANTAGGIO) > 0)
            assertTrue(quanti(sev, cap, 1f, Contrasto.Verdetto.CORRE) > 0)
            // non si fischia sempre e non si fischia mai (da 20% a 95%)
            val f = quanti(sev, cap, 1f, Contrasto.Verdetto.FISCHIA)
            assertTrue("fischi $f", f in 200..950)
        }
    }

    @Test fun cadutePerTipo() {
        assertEquals(Contrasto.Caduta.BARCOLLA, Contrasto.caduta(Duelli.Tipo.AEREO, 1.5f, 0.1f))
        assertEquals(Contrasto.Caduta.LUNGA, Contrasto.caduta(Duelli.Tipo.SCIVOLATA, 1.2f, 0.1f))
        assertEquals(Contrasto.Caduta.CORTA, Contrasto.caduta(Duelli.Tipo.SCIVOLATA, 1.2f, 0.9f))
        assertEquals(Contrasto.Caduta.BARCOLLA, Contrasto.caduta(Duelli.Tipo.SPALLA, 1.0f, 0.5f))
        assertEquals(Contrasto.Caduta.CORTA, Contrasto.caduta(Duelli.Tipo.SPALLA, 1.5f, 0.5f))
        assertTrue(Contrasto.Caduta.LUNGA.durata > Contrasto.Caduta.CORTA.durata)
    }

    @Test fun fallisVeriCadonoSempreESonoFissi() {
        for (seme in 1..200) {
            assertTrue(Contrasto.cadutaFallo(true, seme) != Contrasto.Caduta.BARCOLLA)
            assertTrue(Contrasto.cadutaFallo(true, seme) != Contrasto.Caduta.NESSUNA)
            assertTrue(Contrasto.cadutaFallo(false, seme) != Contrasto.Caduta.NESSUNA)
            assertEquals(Contrasto.cadutaFallo(false, seme), Contrasto.cadutaFallo(false, seme))
        }
    }
}
