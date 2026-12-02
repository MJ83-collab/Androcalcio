package it.androcalcio.engine

import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class NomiTest {
    @Test fun leNazioniGrandiHannoMoltiCognomi() {
        for (n in listOf("Italia", "Spagna", "Inghilterra", "Germania", "Francia", "Brasile", "Argentina", "Portogallo"))
            assertTrue("$n: ${Nomi.numeroCognomi(n)}", Nomi.numeroCognomi(n) >= 90)
    }

    @Test fun lePiccoleHannoAlmenoQuarantacinqueCognomi() {
        for (n in listOf("Giappone", "Turchia", "Grecia", "Cina", "Russia", "Nigeria", "Messico", "Cile"))
            assertTrue("$n: ${Nomi.numeroCognomi(n)}", Nomi.numeroCognomi(n) >= 45)
    }

    @Test fun cognomiComposti() {
        val visti = (0 until 3000).map { Nomi.genera(Random(it), "Brasile") }
        assertTrue(visti.any { it.contains(" Da ") || it.contains(" Dos ") || it.contains(" De ") })
    }

    @Test fun moltiNomiDiversiPerNazione() {
        val v = (0 until 5000).map { Nomi.genera(Random(it), "Italia") }.toSet()
        assertTrue("${v.size}", v.size > 1800)
    }
}
