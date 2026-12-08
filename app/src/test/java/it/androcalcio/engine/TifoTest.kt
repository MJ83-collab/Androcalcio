package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TifoTest {
    private fun e(tipo: EventType, casa: Boolean = true, testo: String = "", minuto: Int = 30, id: Long = 0L) =
        MatchEvent(minuto, tipo, casa, testo, 0.5f, 0.5f, id)

    @Test fun golDellaCasaFaSaltareLaCurvaEZittireGliOspiti() {
        val m = Tifo.momenti(e(EventType.GOAL, true, "Gol di Rossi")).single()
        assertEquals(Tifo.Gesto.SALTANO, m.casa)
        assertEquals(Tifo.Gesto.ZITTI, m.ospiti)
        assertEquals(Suoni.Effetto.FOLLA_BOATO, m.suono)
        val o = Tifo.momenti(e(EventType.GOAL, false)).single()
        assertEquals(Tifo.Gesto.ZITTI, o.casa)
        assertEquals(Tifo.Gesto.SALTANO, o.ospiti)
    }

    @Test fun occasioneDellaCasaFaOooh() {
        val m = Tifo.momenti(e(EventType.MISS, true, "Tiro fuori")).single()
        assertEquals(Tifo.Gesto.MANI_IN_TESTA, m.casa)
        assertEquals("OOOH!", m.scritta)
        assertEquals(Tifo.Gesto.APPLAUDONO, Tifo.momenti(e(EventType.SAVE, false)).single().casa)   // parata del nostro portiere
    }

    @Test fun arbitroFischiPerNoiFuoriPerLoro() {
        assertEquals(Tifo.Gesto.FISCHIANO, Tifo.momenti(e(EventType.YELLOW, true)).single().casa)
        val r = Tifo.momenti(e(EventType.RED, false)).single()
        assertEquals("FUORI! FUORI!", r.scritta)
        assertTrue(r.forza > Tifo.momenti(e(EventType.YELLOW, false)).single().forza)
        assertEquals(Tifo.Gesto.FISCHIANO, Tifo.momenti(e(EventType.OFFSIDE, true)).single().casa)
    }

    @Test fun varPrimaSilenzioPoiEsito() {
        val v = Tifo.momenti(e(EventType.VAR, true, "VAR: controllo in corso... gol annullato a Rossi (Varese)"))
        assertEquals(2, v.size)
        assertEquals(Tifo.Gesto.TESI, v[0].casa)
        assertEquals(Tifo.VAR_ATTESA, v[1].ritardo, 0.001f)
        assertEquals(Tifo.Gesto.FISCHIANO, v[1].casa)
        val ok = Tifo.momenti(e(EventType.VAR, false, "VAR: l'arbitro aveva annullato, ma il gol di Bianchi (Como) è valido!"))
        assertEquals(Tifo.Gesto.SALTANO, ok[1].ospiti)   // "valido" vince su "annullato"
    }

    @Test fun barellaApplausoDopoLeCure() {
        val m = Tifo.momenti(e(EventType.INJURY, true))
        assertEquals(Tifo.Gesto.APPLAUDONO, m.last().casa)
        assertEquals(Soccorsi.CURE, m.last().ritardo, 0.001f)
        assertEquals(Suoni.Effetto.FOLLA_APPLAUSI, m.last().suono)
    }

    @Test fun sembraGraveAvversarioRientraTraIFischi() {
        // cerca un colpo "sembra grave" (1 su 3, fisso per evento)
        val (min, id) = (1..90).flatMap { mm -> (1L..5L).map { mm to it } }.first { (mm, i) -> Soccorsi.sembraGrave(mm, i) }
        val m = Tifo.momenti(e(EventType.COMMENTO, false, "$COLPO a terra", min, id))
        assertEquals(Tifo.Gesto.FISCHIANO, m.last().casa)
        assertEquals(Soccorsi.RIENTRO, m.last().ritardo, 0.001f)
        val leggero = (1..90).first { mm -> !Soccorsi.sembraGrave(mm, 1L) }
        assertTrue(Tifo.momenti(e(EventType.COMMENTO, false, "$COLPO a terra", leggero, 1L)).isEmpty())
    }

    @Test fun piazzatoAFavoreBattimaniPoiEsito() {
        val m = Tifo.momenti(e(EventType.GOAL, true, "Rigore di Rossi: gol!"))
        assertEquals(2, m.size)
        assertEquals(Tifo.Gesto.BATTIMANI, m[0].casa)
        assertEquals(Suoni.Effetto.FOLLA_BATTIMANI, m[0].suono)
        assertEquals(2.4f, m[1].ritardo, 0.001f)
        assertEquals(Tifo.Gesto.FISCHIANO, Tifo.momenti(e(EventType.SAVE, false, "Rigore di Bianchi, para il portiere"))[0].casa)
        assertEquals(Barriera.DURATA, Tifo.momenti(e(EventType.MISS, true, "Punizione di Verdi, fuori"))[1].ritardo, 0.001f)
    }

    @Test fun finaleApplausiOFischi() {
        assertEquals(Tifo.Gesto.APPLAUDONO, Tifo.finale(2, 1).casa)
        assertEquals(Tifo.Gesto.FISCHIANO, Tifo.finale(0, 2).casa)
        assertEquals(Tifo.Gesto.FISCHIANO, Tifo.momenti(e(EventType.FULLTIME), 1, 3).single().casa)
    }

    @Test fun stadioSiSvuotaSoloSeSiPerdeDiDueDopoL80() {
        assertEquals(1f, Tifo.presenzaCasa(85, 0, 1), 0.001f)
        assertEquals(1f, Tifo.presenzaCasa(70, 0, 3), 0.001f)
        assertEquals(1f, Tifo.presenzaCasa(80, 0, 2), 0.001f)
        assertEquals(0.65f, Tifo.presenzaCasa(90, 0, 2), 0.001f)
        assertEquals(0.5f, Tifo.presenzaCasa(95, 0, 4), 0.001f)
    }

    @Test fun olaNelFinaleVinto() {
        assertTrue(Tifo.olaPossibile(75, 3, 1))
        assertFalse(Tifo.olaPossibile(60, 3, 0))
        assertFalse(Tifo.olaPossibile(85, 2, 1))
        // l'onda gira: a tempi diversi il punto più alto è in posti diversi
        val a = (0..20).maxByOrNull { Tifo.onda(it / 20f, 0.6f) }!!
        val b = (0..20).maxByOrNull { Tifo.onda(it / 20f, 1.6f) }!!
        assertTrue(b > a)
    }

    @Test fun coriColNomeDellaSquadra() {
        val n = Tifo.nomeCoro("Varese", "VAR")
        assertEquals("VARESE", n)
        assertEquals("PRO", Tifo.nomeCoro("Pro Valceresio Calcio", "Pro"))
        val c = (0L..10L).map { Tifo.coro(n, 0, 0, it) }.toSet()
        assertTrue(c.any { it.contains("VARESE") })
        assertTrue((0L..10L).map { Tifo.coro(n, 0, 2, it) }.contains("TIRATE IN PORTA!"))
    }

    @Test fun momentoPiuDeboleNonCopreQuelloInCorso() {
        val gol = Tifo.momenti(e(EventType.GOAL)).single()
        assertFalse(Tifo.copre(Tifo.momentoCoro("ALÉ!"), gol, 1f))
        assertTrue(Tifo.copre(Tifo.momentoCoro("ALÉ!"), gol, gol.durata + 0.1f))
    }

    @Test fun gestiSiSpengonoAllaFine() {
        val g = Tifo.Gesto.SALTANO
        assertTrue((0..30).map { Tifo.salto(g, it / 10f, 7f, 3) }.maxOrNull()!! > 0.5f)
        assertTrue(Tifo.salto(g, 7.5f, 7f, 3) < 0.1f)
        assertEquals(0.5f, Tifo.luce(Tifo.Gesto.ZITTI, 1f, 7f), 0.001f)
        assertEquals(1f, Tifo.luce(Tifo.Gesto.ZITTI, 8f, 7f), 0.001f)
    }
}
