package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Presidente: quando compare, una volta sola per momento, e testi per ogni tipo di proprietà. */
class PresidenteMomentiTest {
    private fun ctx(giornata: Int = 1, inv: Boolean = false, fid: Int = 70, trofeo: String? = null, ob: String = "Zona alta") =
        PresidenteMomenti.Contesto("2026/27", giornata, inv, fid, soglia = 20, trofeo = trofeo, obiettivo = ob)

    @Test fun inizioStagioneConObiettivo() {
        assertEquals(PresidenteMomenti.Momento.INIZIO, PresidenteMomenti.momento(ctx(), emptySet())?.first)
    }

    @Test fun senzaObiettivoNonCompare() {
        assertNull(PresidenteMomenti.momento(ctx(ob = ""), emptySet()))
    }

    @Test fun trofeoPrimaDiInizioStagioneEPoiOgniMomentoUnaVolta() {
        val c = ctx(trofeo = "Campionato Serie A")
        val (m1, k1) = PresidenteMomenti.momento(c, emptySet())!!
        assertEquals(PresidenteMomenti.Momento.TROFEO, m1)
        val (m2, k2) = PresidenteMomenti.momento(c, setOf(k1))!!
        assertEquals(PresidenteMomenti.Momento.INIZIO, m2)
        assertNull(PresidenteMomenti.momento(c, setOf(k1, k2)))
    }

    @Test fun mercatoInvernaleUnaVoltaPerStagione() {
        val c = ctx(giornata = 18, inv = true)
        val (m, k) = PresidenteMomenti.momento(c, emptySet())!!
        assertEquals(PresidenteMomenti.Momento.MERCATO, m)
        assertNull(PresidenteMomenti.momento(c, setOf(k)))
    }

    @Test fun fiduciaBassaUnaVoltaOgniDieciGiornate() {
        val c = ctx(giornata = 12, fid = 25)
        val (m, k) = PresidenteMomenti.momento(c, emptySet())!!
        assertEquals(PresidenteMomenti.Momento.FIDUCIA, m)
        assertNull(PresidenteMomenti.momento(c, setOf(k)))
        assertNotNull(PresidenteMomenti.momento(c.copy(giornata = 22), setOf(k)))
        assertNull(PresidenteMomenti.momento(ctx(giornata = 12, fid = 60), emptySet()))
    }

    @Test fun testoPerOgniTipoEMomento() {
        for (m in PresidenteMomenti.Momento.values()) for (t in Proprieta.Tipo.values())
            assertTrue("$m $t", PresidenteMomenti.testo(m, t, ctx(trofeo = "Coppa")).length > 20)
    }

    @Test fun visitatiSiSalvanoESiRileggono() {
        val s = setOf("INIZIO@2026/27", "MERCATO@2026/27")
        assertEquals(s, PresidenteMomenti.decodificaVisti(PresidenteMomenti.codificaVisti(s)))
        assertEquals(emptySet<String>(), PresidenteMomenti.decodificaVisti(null))
    }

    @Test fun disegnoDodiciPerDiciassette() {
        assertEquals(34, PresidenteMomenti.DISEGNO.size)
        PresidenteMomenti.DISEGNO.forEach { assertEquals(24, it.length) }
    }

    @Test fun giocatoreDelGiornaleHd() {
        assertEquals(34, DisegniHd.GIOCATORE.size)
        DisegniHd.GIOCATORE.forEach { assertEquals(24, it.length) }
    }
}
