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

    @Test fun urgenzeConNumeri() {
        assertEquals("You have 6 players out. The medical room has run out of beds: check the training loads.",
            Traduzioni.en(Biagio.urgente(80, 80, 80, 0, 6, 10L)!!))
    }
}
