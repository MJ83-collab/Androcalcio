package it.androcalcio.ui

import it.androcalcio.engine.Biagio
import it.androcalcio.engine.Imprevisti
import org.junit.Assert.assertEquals
import org.junit.Test

/** Guai e consigli di Biagio: nessuna frase deve restare in italiano. */
class TraduzioniBiagioTest {
    private fun nomi(t: String) = Imprevisti.testo(t, "Rossi", "Bianchi", "Varese")

    @Test fun guaiTuttiTradotti() {
        val testi = Biagio.GUAI.flatMap { g ->
            val i = g.imp
            listOf(i.titolo, i.testo) + i.opz.flatMap { o -> listOfNotNull(o.label, o.esito, o.medio?.testo, o.lungo?.testo) }
        }.map { nomi(it) }
        assertEquals(emptyList<String>(), testi.filter { Traduzioni.en(it) == it })
    }

    @Test fun consigliTuttiTradotti() {
        assertEquals(emptyList<String>(), Biagio.CONSIGLI.filter { Traduzioni.en(it) == it })
    }

    @Test fun battuteTradotteETutteDiverse() {
        val b = it.androcalcio.engine.BiagioBattute
        assertEquals(emptyList<String>(), b.TUTTE.filter { t -> Traduzioni.en(t) == t })
        assertEquals(b.TUTTE.size, b.TUTTE.toSet().size)
        org.junit.Assert.assertTrue("${b.TUTTE.size}", b.TUTTE.size >= 300)
        val m = it.androcalcio.engine.BiagioBattute.Mazzo(kotlin.random.Random(3)); assertEquals(b.TUTTE.toSet(), List(b.TUTTE.size) { m.pesca() }.toSet())
    }

    @Test fun urgenzeConNumeri() {
        assertEquals("You have 6 players out. The medical room has run out of beds: check the training loads.",
            Traduzioni.en(Biagio.urgente(80, 80, 80, 0, 6, 10L)!!))
    }

    @Test fun exInCampoTradotti() {
        val x = it.androcalcio.engine.ExInCampo
        val e = x.trova(x.daStatistiche(7L, listOf(Triple(1L, 62, 9), Triple(2L, 10, 0))), listOf(1L to "Marco Rossi", 2L to "Ugo Neri"), false)
        val f = e.map { x.riga(it) } + x.FRASI.map { it.replace("{a}", "Rossi") } + x.messaggio(e[0], 1) + x.messaggio(e[0], -1) +
            (0 until 40).flatMap { n -> val r = kotlin.random.Random(n); listOf(x.titolo(e[0], "Varese", r), x.spalla(e[0], n % 2 == 0, n % 4 < 2, r).substringAfter("|")) }
        assertEquals(emptyList<String>(), f.distinct().filter { t -> Traduzioni.en(t).let { it == t || !it.contains("Rossi") && !it.contains("Neri") } })
    }
}
