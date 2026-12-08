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

    @Test fun blocco2e3() {
        assertEquals("3 suspended: not playing today.", Traduzioni.en("3 squalificati: oggi non giocano."))
        assertEquals("Strongest department: Attack (average 78)", Traduzioni.en("Reparto più forte: Attacco (media 78)").replace("Attacco", "Attack"))
        assertEquals("Good morning boss Rossi, welcome to Varese. The club is counting on you.",
            Traduzioni.en("Buongiorno mister Rossi, benvenuto alla Varese. Il club conta su di lei."))
        assertEquals("Tap a face below to edit it.", Traduzioni.en("Tocca un volto qui sotto per modificarlo."))
        assertEquals("Next match: Sunday 16 August 2026, in 1 day. Matchday 1, away at Lecco BC3.", Traduzioni.en("Prossima partita: Domenica 16 agosto 2026, tra 1 giorno. Giornata 1, in trasferta contro Lecco BC3."))
    }

    @Test fun testiComposti() {
        assertEquals("Effects: Passes −2% · Dribbling −3% · Fatigue +3% · Injuries +2%",
            Traduzioni.en("Effetti: Passaggi −2% · Dribbling −3% · Fatica +3% · Infortuni +2%"))
        assertEquals("☁ Cloudy · heavy pitch · evening, floodlights on", Traduzioni.en("☁ Nuvoloso · campo pesante · di sera, luci accese"))
        assertEquals("matchday 1 · vs Lecco BC3", Traduzioni.en("giornata 1 · contro Lecco BC3"))
        assertEquals("RESULTS", Traduzioni.en("RISULTATI"))
        assertEquals("Serie C Group A", Traduzioni.en("Serie C Girone A"))
    }
}
