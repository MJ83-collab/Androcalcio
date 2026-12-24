package it.androcalcio.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class MenuTemiTest {
    @Test fun ogniSchermataStaInUnSoloTema() {
        assertEquals(emptyList<Screen>(), Tema.senzaTema)
        val tutte = Tema.values().flatMap { it.voci }
        assertEquals(tutte.size, tutte.toSet().size)
        assertEquals(Screen.values().size - 1, tutte.size)
    }

    @Test fun vociInOrdineAlfabetico() {
        assertEquals(listOf(Screen.ALLENAMENTO, Screen.ROSA, Screen.TATTICA), inOrdineAlfabetico(Tema.SQUADRA.voci))
        assertEquals(listOf(Screen.AVVERSARIO, Screen.CALENDARIO, Screen.CAMPIONATI, Screen.EUROPA, Screen.SUDAMERICA, Screen.NAZIONALI, Screen.PARTITA), inOrdineAlfabetico(Tema.PARTITE.voci))
    }

    @Test fun temiTradotti() {
        assertEquals(listOf("Team", "Matches", "Market and youth", "Staff", "Club", "News", "Game"), Tema.values().map { Traduzioni.en(it.label) })
    }
}
