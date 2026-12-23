package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ScuoleCalcioTest {
    private val cat = ScuoleCalcio.catalogo(7L, 1.0)

    @Test fun catalogoFissoPerClub() {
        assertEquals(20, cat.size)
        assertEquals(20, cat.map { it.nome }.toSet().size)   // nomi tutti diversi
        assertEquals(cat, ScuoleCalcio.catalogo(7L, 1.0))
        assertTrue(cat.all { it.qualita in 1..5 && it.costo > 0 })
    }

    @Test fun limiteSegueLaReputazione() {
        assertEquals(3, ScuoleCalcio.limite(0))
        assertEquals(5, ScuoleCalcio.limite(30))
        assertEquals(10, ScuoleCalcio.limite(100))
        assertEquals(10, ScuoleCalcio.limite(250))
        assertEquals(3, ScuoleCalcio.limite(-5))
        assertTrue((0..100).map { ScuoleCalcio.limite(it) }.zipWithNext().all { (a, b) -> b >= a })
    }

    @Test fun primeSeiScuoleComePrima() {
        // I salvataggi vecchi ricordano solo l'id: le scuole 0-5 devono restare quelle di prima (stesso nome, qualita e ruolo)
        val vecchie = run {
            val r = kotlin.random.Random(7L * 7_919 + 11)
            val nomi = listOf(
                "Scuola Calcio Stella Azzurra", "ASD Piccoli Campioni", "Accademia Pulcini d'Oro", "Junior Club Aurora",
                "Polisportiva San Giorgio", "Oratorio Don Bosco", "Real Cortile", "Atletico Periferia",
                "Sporting Quartiere", "Dinamo Parrocchia", "Football Academy Bar Sport", "Virtus Campetto")
            val spec = listOf("", "P", "D", "C", "A")
            nomi.indices.shuffled(r).take(6).mapIndexed { i, n ->
                val q = r.nextInt(1, 6)
                ScuoleCalcio.Scuola(i, nomi[n], q, spec[r.nextInt(spec.size)], ScuoleCalcio.costo(q, 1.0))
            }
        }
        val nuove = cat.filter { it.id < 6 }.sortedBy { it.id }
        assertEquals(vecchie, nuove)
    }

    @Test fun segnalatiTraSetteENoveAnni() {
        val l = ScuoleCalcio.segnala(cat.first(), "Italia", 1, Random(3))
        assertTrue(l.size in 2..3)
        assertTrue(l.all { it.eta in 7..9 && it.anni == 1 && it.livello <= it.potenziale })
    }

    @Test fun encodeDecode() {
        val st = ScuoleCalcio.Stato(7L, listOf(cat[0].id, cat[1].id), ScuoleCalcio.segnala(cat[0], "Italia", 1, Random(1)), 4)
        assertEquals(st, ScuoleCalcio.decode(ScuoleCalcio.encode(st), 7L))
        // Altra squadra: si riparte da zero
        assertTrue(ScuoleCalcio.decode(ScuoleCalcio.encode(st), 8L).bambini.isEmpty())
    }

    @Test fun dopoCinqueAnniVanno() {
        var st = ScuoleCalcio.Stato(7L, emptyList(), ScuoleCalcio.segnala(cat[0], "Italia", 1, Random(2)), 10)
        val n = st.bambini.size
        repeat(ScuoleCalcio.MAX_ANNI - 1) { st = ScuoleCalcio.fineStagione(st, cat, 0, "Italia", Random(it)).stato }
        assertEquals(n, st.bambini.size)
        assertTrue(st.bambini.all { ScuoleCalcio.ultimoAnno(it) && ScuoleCalcio.puoEntrareNelVivaio(it) })
        val f = ScuoleCalcio.fineStagione(st, cat, 0, "Italia", Random(9))
        assertTrue(f.stato.bambini.isEmpty())
        assertEquals(n, f.via.size)
    }

    @Test fun rinnovoSoloSeIlBudgetBasta() {
        val st = ScuoleCalcio.Stato(7L, cat.take(2).map { it.id }, emptyList(), 1)
        val ricco = ScuoleCalcio.fineStagione(st, cat, 100_000_000, "Italia", Random(1))
        assertEquals(2, ricco.stato.affiliate.size)
        assertTrue(ricco.nuovi >= 4 && ricco.costo == cat.take(2).sumOf { it.costo })
        val povero = ScuoleCalcio.fineStagione(st, cat, 0, "Italia", Random(1))
        assertTrue(povero.stato.affiliate.isEmpty() && povero.disdette.size == 2 && povero.costo == 0L)
    }
}
