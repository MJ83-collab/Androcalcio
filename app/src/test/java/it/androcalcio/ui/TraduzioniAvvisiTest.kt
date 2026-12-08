package it.androcalcio.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class TraduzioniAvvisiTest {
    private fun t(s: String) = Traduzioni.en(s)

    @Test fun salvataggi() {
        assertEquals("Game saved in slot 2.", t("Partita salvata nello slot 2."))
        assertEquals("Save failed: disk full", t("Salvataggio non riuscito: disk full"))
        assertEquals("Imported 12 teams.", t("Importate 12 squadre."))
    }

    @Test fun mercato() {
        assertEquals("Rossi arrives on loan from Milan (A). Buy-out: €2M.", t("Rossi arriva in prestito da Milan (A). Riscatto: €2M."))
        assertEquals("Insufficient budget (€3M needed).", t("Budget insufficiente (servono €3M)."))
        assertEquals("Rossi renewed for 3 years at €1M a year, with a double goal bonus and a release clause.",
            t("Rossi ha rinnovato per 3 anni a €1M l'anno, con bonus gol doppio e clausola rescissoria."))
        assertEquals("Rossi renews for 1 year: €1M a year.", t("Rossi rinnova per 1 anno: €1M l'anno."))
    }

    @Test fun partite() {
        assertEquals("Penalties: 4-3.", t("Rigori: 4-3."))
        assertEquals("Simulated 5 matchdays.", t("Simulate 5 giornate."))
        assertEquals("Rossi leaves for Brazil: back in 3 matchdays.", t("Rossi parte per Brazil: rientro tra 3 giornate."))
        assertEquals("1 suspended: not playing today.", t("1 squalificato: oggi non gioca."))
        assertEquals("Teamwork training already done: repeat in 2 days.", t("Allenamento di intesa già fatto: ripeti tra 2 giorni."))
    }

    @Test fun candidatiStaff() {
        assertEquals("Candidates: Assistant coach (10)", t("Candidati: Allenatore in seconda (10)"))
        assertEquals("CLOSE", t("CHIUDI"))
    }
}
