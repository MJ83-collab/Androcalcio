package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GemellaggiTest {
    @Test fun valceConPotenzaEVenezia() {
        assertEquals(listOf("Potenza", "Venezia AN"), Gemellaggi.di("Valce"))
        assertEquals(listOf("Valce"), Gemellaggi.di("Potenza")); assertEquals("Valce", Gemellaggi.di("Venezia AN").first())
        assertFalse(Gemellaggi.gemellate("Potenza", "Venezia AN")); assertFalse(Gemellaggi.gemellate("Valce", "Valce"))
    }

    @Test fun iNomiEsistonoDavvero() {
        val dir = listOf("src/main/assets", "app/src/main/assets").map { java.io.File(it) }.firstOrNull { java.io.File(it, "squadre.json").exists() } ?: return
        val nomi = dir.listFiles()!!.filter { it.name.startsWith("squadre") && it.name.endsWith(".json") }
            .flatMap { f -> Regex("\"squadra\"\\s*:\\s*\"([^\"]+)\"").findAll(f.readText()).map { it.groupValues[1] }.toList() }.toSet()
        val coppie = Gemellaggi.elenco().flatMap { (a, l) -> l.map { a to it } }
        for ((a, b) in coppie) { assertTrue(a, a in nomi); assertTrue(b, b in nomi); assertFalse("$a $b", Rivalita.isDerby(a, b)); assertTrue(Gemellaggi.gemellate(b, a)) }
        assertEquals("coppie ripetute", coppie.size, coppie.map { setOf(it.first, it.second) }.toSet().size)
        assertEquals(coppie.size, Gemellaggi.quantiStorici); assertTrue("${coppie.size}", coppie.size > 60)
    }

    @Test fun ilLimiteValeSoloPerINuovi() {
        assertTrue(Gemellaggi.di("Vicenza").size > Gemellaggi.MAX); assertEquals(0, Gemellaggi.nuoviDi("Vicenza", Gemellaggi.Stato()))
        assertEquals(1, Gemellaggi.nuoviDi("Vicenza", Gemellaggi.aggiungi(Gemellaggi.Stato(), "Vicenza", "Padova")))
        assertFalse("Pescara" in Gemellaggi.di("Vicenza", Gemellaggi.togli(Gemellaggi.Stato(), "Vicenza", "Pescara")))
    }

    @Test fun siAggiungonoSiSciolgonoESiSalvano() {
        var s = Gemellaggi.Stato()
        s = Gemellaggi.aggiungi(s, "Valce", "Lecco; ~100%")
        assertTrue(Gemellaggi.gemellate("Lecco; ~100%", "Valce", s))
        s = Gemellaggi.togli(s, "Potenza", "Valce")
        assertEquals(s, Gemellaggi.decode(Gemellaggi.encode(s)))
        assertEquals(listOf("Venezia AN", "Lecco; ~100%"), Gemellaggi.di("Valce", s))
        s = Gemellaggi.aggiungi(s, "Valce", "Potenza")          // quello storico torna com'era
        s = Gemellaggi.togli(s, "Valce", "Lecco; ~100%")
        assertEquals(Gemellaggi.Stato(), s); assertEquals("", Gemellaggi.encode(s)); assertEquals(s, Gemellaggi.decode(null))
    }

    @Test fun conLaRivaleNonSeNeParla() {
        assertEquals(0, Gemellaggi.probabilita("Valce", "Varese", 100, 0, true))
        assertEquals(0, Gemellaggi.probabilita("Valce", "Potenza", 100, 0, true))
        val calma = Gemellaggi.probabilita("Valce", "Padova", 60, 0, true); val tesa = Gemellaggi.probabilita("Valce", "Padova", 60, 60, true)
        assertTrue("$calma $tesa", calma > tesa && tesa in 5..90 && calma in 5..90)
        assertTrue(Gemellaggi.probabilita("Valce", "Padova", 90, 0, true) > Gemellaggi.probabilita("Valce", "Padova", 10, 0, true))
    }

    @Test fun dopoUnNoSiAspetta() {
        val no = Gemellaggi.decodeNo(Gemellaggi.encodeNo(mapOf("Padova" to 20_000L)))
        assertEquals(Gemellaggi.ATTESA, Gemellaggi.attesa(no, "Padova", 20_000L)); assertEquals(0, Gemellaggi.attesa(no, "Padova", 20_000L + Gemellaggi.ATTESA)); assertEquals(0, Gemellaggi.attesa(no, "Cesena", 20_000L))
    }

    @Test fun conGliAmiciNienteMultaENienteRivalita() {
        repeat(50) { val c = Gemellaggi.coreografia("Fossa VAL", 60, Random(it)); assertEquals(0L, c.multa); assertEquals(0, c.pressioneOspiti); assertTrue(c.moraleCasa >= 2) }
        assertEquals(null, Tifoserie.rivale("Padova", mapOf("Cesena" to 80), listOf("Cesena")))
        assertEquals("Cesena", Tifoserie.rivale("Padova", mapOf("Cesena" to 80))?.first)
    }

    @Test fun sfogliareLePagine() {
        val o = listOf(0, 1, 3, 2)
        assertEquals(3, Sfoglio.dopo(o, 1, -200f, 100f)); assertEquals(0, Sfoglio.dopo(o, 1, 200f, 100f)); assertEquals(1, Sfoglio.dopo(o, 1, 50f, 100f))
        assertEquals(2, Sfoglio.dopo(o, 2, -200f, 100f)); assertEquals(0, Sfoglio.dopo(o, 0, 200f, 100f))
    }
}
