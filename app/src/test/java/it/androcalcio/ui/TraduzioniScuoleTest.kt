package it.androcalcio.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class TraduzioniScuoleTest {
    private fun t(s: String) = Traduzioni.en(s)

    @Test fun scuole() {
        assertEquals("Year 2/5", t("Anno 2/5"))
        assertEquals("Rossi joins your academy.", t("Rossi entra nel tuo vivaio."))
        assertEquals("Maximum 3 affiliated schools: cancel one first.", t("Massimo 3 scuole affiliate: disdici prima una scuola."))
    }
}
