package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class PostiTest {
    @Test fun scambioSpostaPostoMarcaturaEPosizione() {
        val d = Istruzioni.Dati(marca = mapOf(1L to 50L), libera = mapOf(1L to (1 to 0)))
        val n = Istruzioni.scambia(d, listOf(1L, 2L, 3L), 1, 3)
        assertEquals(mapOf(3L to 0, 2L to 1, 1L to 2), n.posti)
        assertEquals(mapOf(3L to 50L), n.marca)
        assertEquals(mapOf(3L to (1 to 0)), n.libera)
        assertEquals(n, Istruzioni.decodifica(Istruzioni.codifica(n)))
    }

    @Test fun cambioDallaPanchina() {
        val n = Istruzioni.scambia(Istruzioni.Dati(), listOf(1L, 2L), 2, 9)
        assertEquals(mapOf(1L to 0, 9L to 1), n.posti)
    }
}
