package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** Cartelloni: offerte per settore, accettazione, scadenza e incasso a partita. */
class CartelloniTest {

    @Test fun offerteDaUnoAQuattroPerSettore() {
        repeat(20) { seed ->
            val d = Cartelloni.nuoveOfferte(Cartelloni.Dati(emptyList(), emptyList()), 2026, 2_000_000L, Random(seed))
            Cartelloni.SETTORI.forEach { s ->
                val n = d.offerte.count { it.settore == s.id }
                assertTrue(n in 1..4)
            }
            assertTrue(d.offerte.all { it.anni in 1..3 && it.anno == 2026 })
            assertEquals(d.offerte.size, d.offerte.map { it.societa }.toSet().size)
        }
    }

    @Test fun importoVicinoAlCinquePerCento() {
        val est = Cartelloni.settore("E")!!   // settore medio: peso 1
        assertEquals(100_000L, Cartelloni.importo(2_000_000L, est, 2, 1.0))
        assertTrue(Cartelloni.importo(2_000_000L, Cartelloni.settore("O")!!, 2, 1.0) > Cartelloni.importo(2_000_000L, est, 2, 1.0))
    }

    @Test fun accettaScadeEIncassa() {
        var d = Cartelloni.nuoveOfferte(Cartelloni.Dati(emptyList(), emptyList()), 2026, 2_000_000L, Random(3))
        val o = d.offerte.first { it.settore == "N" }
        d = Cartelloni.accetta(d, o, 2026)!!
        assertTrue(d.offerte.none { it.settore == "N" })
        assertNull(Cartelloni.accetta(d, o, 2026))
        assertEquals(d, Cartelloni.decode(Cartelloni.encode(d)))
        val ultima = 2026 + o.anni - 1
        assertEquals(o.annuo / 19, Cartelloni.incassoPartita(d, ultima, 19))
        assertEquals(0L, Cartelloni.incassoPartita(d, ultima + 1, 19))
        // nuova stagione: il settore scaduto torna libero e riceve offerte
        assertTrue(Cartelloni.servonoOfferte(d, ultima + 1))
        assertFalse(Cartelloni.servonoOfferte(d, 2026))
        val nuovo = Cartelloni.nuoveOfferte(d, ultima + 1, 2_000_000L, Random(4))
        assertTrue(nuovo.offerte.any { it.settore == "N" })
    }

    @Test fun conGliLcdTreSponsorPerSettore() {
        var d = Cartelloni.nuoveOfferte(Cartelloni.Dati(emptyList(), emptyList()), 2026, 2_000_000L, Random(7), Cartelloni.MAX_LCD)
        repeat(3) {
            val o = d.offerte.first { it.settore == "N" }
            d = Cartelloni.accetta(d, o, 2026, Cartelloni.MAX_LCD)!!
        }
        assertTrue(d.contratti.count { it.settore == "N" } == 3)
        assertTrue(d.offerte.none { it.settore == "N" })
    }

    @Test fun iNormaliSonoFissiGliLcdRuotano() {
        val n = listOf("a", "b")
        assertTrue(Cartelloni.visibile(n, 0, 100, false) == "a")
        assertTrue(Cartelloni.visibile(n, 0, 4, true) == "b")
        assertTrue(Cartelloni.visibile(emptyList(), 3, 0, true) == "SPAZIO LIBERO")
    }

    @Test fun datiRottiIgnorati() {
        val d = Cartelloni.decode("C|X|a|1|1|2026;O|N|b|zz|1|2026;;rotto")
        assertTrue(d.contratti.isEmpty() && d.offerte.isEmpty())
    }
}
