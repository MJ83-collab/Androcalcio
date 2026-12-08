package it.androcalcio.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class TraduzioniRevTest {
    @Test fun titoliEPulsantiMaiuscoli() {
        assertEquals("PITCH CONDITION", Traduzioni.en("STATO DEL CAMPO"))
        assertEquals("WORKS (0)", Traduzioni.en("CANTIERI (0)"))
        assertEquals("GO TO THE STAFF", Traduzioni.en("VAI ALLO STAFF"))
        assertEquals("EXPAND STADIUM", Traduzioni.en("AMPLIA STADIO"))
        assertEquals("UPGRADE · € 2,0 M", Traduzioni.en("MIGLIORA · € 2,0 M"))
    }

    @Test fun nomiMaiuscoliRestanoCosi() {
        assertEquals("T. RAIMONDI", Traduzioni.en("T. RAIMONDI"))
        assertEquals("ANDROCALCIO", Traduzioni.en("ANDROCALCIO"))
    }

    @Test fun dateInInglese() {
        assertEquals("Wednesday 1 July 2026", Traduzioni.en("Mercoledì 1 luglio 2026"))
        assertEquals("Matchday 1 of 38 · Sun 16 Aug 2026", Traduzioni.en("Matchday 1 of 38 · dom 16 ago 2026"))
        assertEquals("Next match: Sunday 16 August 2026, in 46 days. Matchday 1, away at Lecco BC3.",
            Traduzioni.en("Prossima partita: Domenica 16 agosto 2026, tra 46 giorni. Giornata 1, in trasferta contro Lecco BC3."))
    }

    @Test fun frasiConNumeriENomi() {
        assertEquals("Current rival: Varese (intensity 100)", Traduzioni.en("Rivale attuale: Varese (intensità 100)"))
        assertEquals("Maximum now: € 8,0 M. One request per type and per season.", Traduzioni.en("Massimo ora: € 8,0 M. Una richiesta per tipo e per stagione."))
        assertEquals("SKIP TO THE MATCH (46 AUTOMATIC DAYS)", Traduzioni.en("SALTA ALLA PARTITA (46 GIORNI AUTOMATICI)"))
    }
}
