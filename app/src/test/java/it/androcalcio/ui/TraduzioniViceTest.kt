package it.androcalcio.ui

import org.junit.Assert.assertEquals
import org.junit.Test

/** Pareri del vice, urla e parole, scheda nazionale (lavori 72-76). */
class TraduzioniViceTest {
    @Test fun rosa() {
        assertEquals("To rest: Rossi (form 55), Bianchi (form 60). Below 60 they perform worse and get injured more.",
            Traduzioni.en("Da far riposare: Rossi (forma 55), Bianchi (forma 60). Sotto 60 rendono meno e si infortunano di più."))
        assertEquals("Short-staffed unit: you only have 1 defenders available out of a minimum of 6. Find one on the market or promote a youngster.",
            Traduzioni.en("Reparto scoperto: hai solo 1 difensori disponibili su un minimo di 6. Cercane uno sul mercato o promuovi un giovane."))
        assertEquals("Contract expiring and 34 years old: Verdi (overall 80). Still useful: short renewal (1 year).",
            Traduzioni.en("Contratto in scadenza e 34 anni: Verdi (overall 80). Ancora utile: rinnovo breve (1 anno)."))
    }

    @Test fun formazione() {
        assertEquals("Play Neri (overall 78, form 90) instead of Gialli (overall 70, form 60).",
            Traduzioni.en("Metti Neri (overall 78, forma 90) al posto di Gialli (overall 70, forma 60)."))
    }

    @Test fun allenamentoEMercato() {
        assertEquals("Average form 60: lower the intensity (now high) or rest them, otherwise injuries go up.",
            Traduzioni.en("Forma media 60: abbassa l'intensità (ora alta) o fai riposare, altrimenti salgono gli infortuni."))
        assertEquals("You are missing a defender: you have 4 out of 6. Look there first.",
            Traduzioni.en("Ti manca un difensore: ne hai 4 su 6. Cerca prima lì."))
        assertEquals("Available budget: 12.5M. Do not spend it all: keep a reserve for wages.",
            Traduzioni.en("Budget disponibile: 12.5M. Non spenderlo tutto: tieni una riserva per gli stipendi."))
    }

    @Test fun partita() {
        assertEquals("We are ahead (2-1) at 60': nothing to change, keep it up.",
            Traduzioni.en("Siamo avanti (2-1) al 60': niente da cambiare, continua così."))
    }

    @Test fun urliEParole() {
        assertEquals("Attack!", Traduzioni.en("Attaccate!"))
        assertEquals("You can shout again in 4 minutes.", Traduzioni.en("Potrai urlare di nuovo tra 4 minuti."))
        assertEquals("Rossi reacts and fires up.", Traduzioni.en("Rossi reagisce e si accende."))
        assertEquals("🗣️ Talk to Rossi", Traduzioni.en("🗣️ Parla con Rossi"))
    }

    @Test fun nazionale() {
        assertEquals("Titles: none", Traduzioni.en("Titoli: nessuno"))
        assertEquals("Chances +5% · Goals conceded -3% · Possession +2%",
            Traduzioni.en("Occasioni +5% · Gol subiti -3% · Possesso +2%"))
    }
}
