package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Intesa di coppia: vicini, crescita, calo mensile, pulizia e testo salvato. */
class IntesaTest {

    @Test fun viciniStessoRepartoOConfinante() {
        assertTrue(Intesa.vicini("D", "D"))
        assertTrue(Intesa.vicini("P", "D"))
        assertTrue(Intesa.vicini("C", "A"))
        assertFalse(Intesa.vicini("P", "C"))
        assertFalse(Intesa.vicini("D", "A"))
        assertFalse(Intesa.vicini("X", "D"))
    }

    @Test fun cresceDiCinqueSoloTraVicini() {
        val g = listOf(1L to "P", 2L to "D", 3L to "C", 4L to "A")
        val m = Intesa.dopoPartita(emptyMap(), g, 100)
        assertEquals(5, Intesa.di(m, 1, 2, 100))
        assertEquals(5, Intesa.di(m, 3, 2, 100))
        assertEquals(5, Intesa.di(m, 3, 4, 100))
        assertEquals(0, Intesa.di(m, 1, 3, 100))
        assertEquals(0, Intesa.di(m, 2, 4, 100))
        val m2 = Intesa.dopoPartita(m, g, 107)
        assertEquals(10, Intesa.di(m2, 2, 1, 107))
    }

    @Test fun massimoCento() {
        var m: Map<Pair<Long, Long>, Intesa.Voce> = emptyMap()
        repeat(30) { m = Intesa.dopoPartita(m, listOf(1L to "D", 2L to "D"), 100L + it) }
        assertEquals(100, Intesa.di(m, 1, 2, 129))
    }

    @Test fun calaDiUnoAlMeseSenzaGiocareInsieme() {
        val m = mapOf(Intesa.coppia(1, 2) to Intesa.Voce(50, 100))
        assertEquals(50, Intesa.di(m, 1, 2, 129))
        assertEquals(49, Intesa.di(m, 1, 2, 130))
        assertEquals(47, Intesa.di(m, 1, 2, 190))
        // giocando di nuovo riparte dal valore calato
        val m2 = Intesa.dopoPartita(m, listOf(1L to "C", 2L to "C"), 190)
        assertEquals(52, Intesa.di(m2, 1, 2, 190))
    }

    @Test fun cedutoAzzeraLaCoppia() {
        val m = mapOf(Intesa.coppia(1, 2) to Intesa.Voce(40, 100), Intesa.coppia(2, 3) to Intesa.Voce(30, 100),
            Intesa.coppia(3, 4) to Intesa.Voce(1, 0))
        val p = Intesa.pulisci(m, setOf(2, 3, 4), 100)
        assertEquals(setOf(Intesa.coppia(2, 3)), p.keys)   // 1 ceduto; 3-4 calata a 0
    }

    @Test fun testoAndataERitorno() {
        val m = mapOf(Intesa.coppia(7, 3) to Intesa.Voce(55, 20123), Intesa.coppia(4, 9) to Intesa.Voce(100, 20100))
        val s = Intesa.encode(m)
        assertEquals("3-7=55@20123;4-9=100@20100", s)
        assertEquals(m, Intesa.decode(s))
        assertTrue(Intesa.decode("").isEmpty())
        assertEquals(1, Intesa.decode("1-2=10@5;rotto;3-3=9@1;4-5=x@1").size)
    }

    @Test fun rimappaGliIdAllImport() {
        val m = mapOf(Intesa.coppia(1, 2) to Intesa.Voce(40, 10), Intesa.coppia(2, 3) to Intesa.Voce(20, 10))
        val r = Intesa.rimappa(m, mapOf(1L to 50L, 2L to 20L))
        assertEquals(mapOf(Intesa.coppia(20, 50) to Intesa.Voce(40, 10)), r)
        assertEquals("intesa_7", Intesa.chiave(7))
    }

    @Test fun bonusFinoAlTrePerCento() {
        val xi = listOf(1L to "D", 2L to "D", 3L to "A")   // vicini: solo 1-2
        assertEquals(1.0, Intesa.bonus(xi, emptyMap()), 1e-9)
        assertEquals(1.03, Intesa.bonus(xi, mapOf(Intesa.coppia(1, 2) to 100)), 1e-9)
        assertEquals(1.015, Intesa.bonus(xi, mapOf(Intesa.coppia(1, 2) to 50, Intesa.coppia(1, 3) to 100)), 1e-9)
        // due coppie di vicini, una a 100 e una senza dati: media 50
        val xi2 = listOf(1L to "P", 2L to "D", 3L to "C")   // vicini: 1-2 e 2-3
        assertEquals(1.015, Intesa.bonus(xi2, mapOf(Intesa.coppia(1, 2) to 100)), 1e-9)
    }

    @Test fun lineeSoloTraIPiuVicini() {
        // difesa a 4 in fila: ognuno ha 3 vicini più prossimi, ma il portiere è vicino solo ai difensori
        val p = listOf(Intesa.Punto(1, "P", 0.5f, 0.9f),
            Intesa.Punto(2, "D", 0.1f, 0.7f), Intesa.Punto(3, "D", 0.4f, 0.7f), Intesa.Punto(4, "D", 0.6f, 0.7f), Intesa.Punto(5, "D", 0.9f, 0.7f),
            Intesa.Punto(6, "A", 0.5f, 0.1f))
        val tutte = (1L..6L).flatMap { a -> (a + 1..6L).map { b -> Intesa.coppia(a, b) to 80 } }.toMap()
        val l = Intesa.linee(p, tutte, quanti = 1)
        assertTrue(l.none { it.first == 6L || it.second == 6L })     // attaccante: nessun vicino di reparto
        assertTrue(l.all { it.third == 80 })
        assertTrue(Triple(3L, 4L, 80) in l)
        // sotto la soglia di 30 nessuna linea
        assertTrue(Intesa.linee(p, tutte.mapValues { 29 }).isEmpty())
    }

    @Test fun collegamentiTengonoAncheLeCoppieDeboli() {
        val p = listOf(Intesa.Punto(1, "D", 0.2f, 0.7f), Intesa.Punto(2, "D", 0.5f, 0.7f), Intesa.Punto(3, "C", 0.5f, 0.5f))
        val c = Intesa.collegamenti(p, emptyMap())
        assertTrue(c.isNotEmpty())
        assertTrue(c.all { it.third == 0 })            // mai giocato insieme: valore 0 ma la linea c'è (tratteggiata)
        assertTrue(Intesa.linee(p, emptyMap()).isEmpty())
    }

    @Test fun allenamentoDaPuntiAiVicini() {
        val g = listOf(1L to "D", 2L to "D", 3L to "A")
        val m = Intesa.allenamento(emptyMap(), g, oggi = 100L)
        assertEquals(Intesa.PASSO_ALLENAMENTO, m[Intesa.coppia(1, 2)]?.valore)
        assertNull(m[Intesa.coppia(1, 3)])             // difensore e attaccante non sono vicini
        val dopo = Intesa.allenamento(m, g, oggi = 100L)
        assertEquals(2 * Intesa.PASSO_ALLENAMENTO, dopo[Intesa.coppia(1, 2)]?.valore)
    }
}
