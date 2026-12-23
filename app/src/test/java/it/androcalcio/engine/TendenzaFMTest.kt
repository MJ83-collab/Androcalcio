package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.Assert.assertEquals
import org.junit.Test

class TendenzaFMTest {
    private fun g(cond: Int, fo: Int, morale: Int) =
        Player(id = 1, teamId = 1, name = "G", role = "C", age = 25, overall = 70, morale = morale, salary = 0, nationality = "IT", condition = cond, fo = fo)

    @Test fun senzaValoriSalvatiNessunaFreccia() {
        assertEquals(TendenzaFM.Tendenza(), TendenzaFM.calcola(g(80, 80, 70), null))
        assertEquals(TendenzaFM.Tendenza(), TendenzaFM.calcola(g(80, 80, 70), "rotto"))
    }

    @Test fun saleScendeEStabile() {
        val t = TendenzaFM.calcola(g(90, 80, 60), "80,81,70")
        assertEquals(1, t.forma)
        assertEquals(0, t.sf)       // differenza di 1: sotto la soglia
        assertEquals(-1, t.morale)
    }

    @Test fun codificaEDecodifica() {
        val t = TendenzaFM.Tendenza(1, 0, -1)
        assertEquals(t, TendenzaFM.decodifica(TendenzaFM.codifica(t)))
        assertEquals(TendenzaFM.Tendenza(), TendenzaFM.decodifica(null))
    }

    @Test fun scrivi() = assertEquals("90,80,60", TendenzaFM.scrivi(g(90, 80, 60)))
}

class NazionaliTurnoTest {
    @org.junit.Test fun turnoLeggibile() {
        org.junit.Assert.assertEquals("sosta di dom 23 ago · partita 1 di 2", Nazionali.descriviTurno(Nazionali.chiave(2, 0), 2026))
        org.junit.Assert.assertEquals("sosta di dom 23 ago · partita 2 di 2", Nazionali.descriviTurno(Nazionali.chiave(2, 1), 2026))
        org.junit.Assert.assertEquals("sosta di " + DateGiornate.breve(DateGiornate.data(2026, 7).minusWeeks(1)), Nazionali.descriviTurno(Nazionali.chiaveU21(7), 2026))
    }
}
