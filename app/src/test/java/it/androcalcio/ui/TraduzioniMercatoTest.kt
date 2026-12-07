package it.androcalcio.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class TraduzioniMercatoTest {
    private fun t(s: String) = Traduzioni.en(s)

    @Test fun trattativa() {
        assertEquals("The wage bill can't cope: you need room for €2M. Young player: with 3 years or more he asks for 10% less.",
            t("Il monte ingaggi non regge: serve spazio per €2M. Giovane: con 3 anni o più chiede il 10% in meno. "))
        assertEquals("Offer no longer available.", t("Offerta non più disponibile."))
        assertEquals("3 teammates dislike the wage of €2M (morale -2)", t("3 compagni non gradiscono l'ingaggio di €2M (morale -2)"))
    }

    @Test fun staffEAnnunci() {
        assertEquals("Mario hired as assistant coach. Replaces Gino. Salary €200k a year, paid at the end of the season.",
            t("Mario ingaggiato come allenatore in seconda. Sostituisce Gino. Stipendio €200k l'anno, pagato a fine stagione."))
        assertEquals("Advert published: 2 replies for coach.", t("Annuncio pubblicato: 2 risposte per allenatore."))
        assertEquals("Advert published: 1 reply for coach.", t("Annuncio pubblicato: 1 risposta per allenatore."))
    }

    @Test fun giovanili() {
        assertEquals("The youth academy has 12 players aged 15 to 18.", t("Il settore giovanile ha 12 ragazzi dai 15 ai 18 anni."))
        assertEquals("A year ago: 58 · +3 · good growth", t("Un anno fa: 58 · +3 · buona crescita"))
        assertEquals("Ready for an appearance in the first team.", t("Pronto per un'apparizione in prima squadra."))
    }

    @Test fun fairPlay() {
        assertEquals("Financial fair play: loss of €5M over three years, above the threshold of €3M. Fine €1M and incoming transfers blocked for the new season.",
            t("Fair play finanziario: perdita di €5M in tre anni, oltre la soglia di €3M. Multa €1M e mercato in entrata bloccato per la nuova stagione."))
    }
}
