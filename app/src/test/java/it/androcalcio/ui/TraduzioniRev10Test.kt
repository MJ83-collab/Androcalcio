package it.androcalcio.ui

import org.junit.Assert.assertEquals
import org.junit.Test

/** Scritte rimaste in italiano negli screenshot di Marco (0.9.79, 08/12). */
class TraduzioniRev10Test {
    @Test fun allenamento() {
        assertEquals("GM vacant", Traduzioni.en("GM vacante"))
        assertEquals("EN, PA (goalkeepers: GM)", Traduzioni.en("EN, PA (portieri: GM)"))
        assertEquals("Each coach follows one player per star: that skill grows 50% faster. Tap a vacant spot to hire from the Staff.",
            Traduzioni.en("Ogni allenatore segue un giocatore per stella: quel fondamentale cresce il 50% in più. Tocca un posto vacante per assumere dallo Staff."))
    }

    @Test fun trofei() {
        assertEquals("TROPHIES UNLOCKED 0/29", Traduzioni.en("TROFEI SBLOCCATI 0/29"))
        assertEquals("Here we go", Traduzioni.en("Si comincia"))
        assertEquals("10 career wins", Traduzioni.en("10 vittorie in carriera"))
        assertEquals("Win 3 leagues", Traduzioni.en("Vinci 3 campionati"))
        assertEquals("Climber", Traduzioni.en("Scalatore"))
    }

    @Test fun mentalitaEDifficolta() {
        assertEquals("DEFENSIVE", Traduzioni.en("DIFENSIVA"))
        assertEquals("BALANCED", Traduzioni.en("EQUILIBRATA"))
        assertEquals("ATTACKING", Traduzioni.en("OFFENSIVA"))
        assertEquals("Beginner", Traduzioni.en("Principiante"))
        assertEquals("Easy", Traduzioni.en("Facile"))
        assertEquals("Hard", Traduzioni.en("Difficile"))
        assertEquals("Budget 100% · income 100% · injuries 100% · board 100%",
            Traduzioni.en("Budget 100% · incassi 100% · infortuni 100% · dirigenza 100%"))
    }

    @Test fun etichetteConDuePunti() {
        assertEquals("Works completed: Big screen", Traduzioni.en("Lavori finiti: Maxischermo"))
        assertEquals("Fine for Rossi.", Traduzioni.en("Multa a Rossi."))
    }
}
