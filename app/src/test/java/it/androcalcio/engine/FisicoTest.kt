package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** Altezza, peso forma, effetti del peso e tipi di infortunio (lavoro 11, passo 2). */
class FisicoTest {
    private fun g(nome: String = "Rossi", role: String = "D", pos: String = "DC", eta: Int = 27, delta: Int = 0,
                  inf: Int = 0, tipo: String = "") =
        Player(teamId = 1, name = nome, role = role, age = eta, overall = 70, morale = 70, salary = 1, nationality = "IT",
            pos = pos, pesoDelta = delta, injuredRounds = inf, infortunio = tipo)

    @Test fun altezzaVicinaAllaMediaDelRuoloEFissa() {
        val nomi = (1..300).map { "Giocatore$it" }
        val portieri = nomi.map { Fisico.altezzaDaNome(it, "P", "POR") }
        val ali = nomi.map { Fisico.altezzaDaNome(it, "A", "ES") }
        assertEquals(189.0, portieri.average(), 1.5)
        assertEquals(176.0, ali.average(), 1.5)
        assertTrue(portieri.all { it in 177..201 })
        assertEquals(Fisico.altezzaDaNome("Bianchi", "C", "MED"), Fisico.altezzaDaNome("Bianchi", "C", "MED"))
    }

    @Test fun cresceFinoA25AnniPoiSiFerma() {
        assertTrue(Fisico.altezza(180, 10) < Fisico.altezza(180, 15))
        assertTrue(Fisico.altezza(180, 15) < Fisico.altezza(180, 20))
        assertEquals(180, Fisico.altezza(180, 25))
        assertEquals(180, Fisico.altezza(180, 33))
        assertEquals(180, Fisico.adultaDa(Fisico.altezza(180, 16), 16))
    }

    @Test fun pesoFormaDallAltezza() {
        assertEquals(74.5, Fisico.pesoForma(180, 27), 0.1)   // 23 × 1,8²
        assertTrue(Fisico.pesoForma(150, 12) < 45)
        assertEquals(Fisico.pesoForma(g()) + 5.0, Fisico.peso(g(delta = 50)), 0.11)
    }

    @Test fun effettiSoloOltre4KgEPieniA10() {
        assertEquals(Fisico.Effetti(), Fisico.effetti(3.9))
        assertEquals(Fisico.Effetti(), Fisico.effetti(-4.0))
        val pesante = Fisico.effetti(10.0)
        assertEquals(0.95, pesante.velocita, 1e-9); assertEquals(1.05, pesante.fatica, 1e-9)
        assertEquals(1.25, pesante.rischioGambe, 1e-9); assertEquals(1.0, pesante.potenza, 1e-9)
        assertEquals(pesante, Fisico.effetti(15.0))
        val magro = Fisico.effetti(-10.0)
        assertEquals(1.05, magro.velocita, 1e-9); assertEquals(0.95, magro.potenza, 1e-9)
        assertEquals(1.25, magro.rischioCostole, 1e-9)
        assertEquals(0.975, Fisico.effetti(7.0).velocita, 1e-9)
        assertEquals(2, Fisico.corporatura(g(delta = 60))); assertEquals(0, Fisico.corporatura(g(delta = -60)))
        assertEquals(1, Fisico.corporatura(g()))
    }

    @Test fun pesoAltoAlzaIlRischioDiGinocchioECaviglia() {
        assertEquals(1.0, Infortuni.fattoreRischio(g()), 1e-9)
        assertTrue(Infortuni.fattoreRischio(g(delta = 100)) > 1.0)
        assertTrue(Infortuni.fattoreRischio(g(delta = -100)) > 1.0)
        val rng = Random(3)
        val casi = (1..4000).map { Infortuni.info(Infortuni.inPartita(g(), rng))!!.tipo!! }
        assertTrue(casi.none { it.malattia })
        assertTrue(casi.count { it == Infortuni.Tipo.CROCIATO } < casi.count { it == Infortuni.Tipo.BOTTA } / 5)
    }

    @Test fun leggermenteInfortunatoConvocabile() {
        // lavoro 111: stop in giorni; fase leggera negli ultimi 3 giorni di uno stop di almeno 10
        val cav = g(inf = 3, tipo = "CAV:21")
        assertTrue(Infortuni.leggero(cav)); assertTrue(Infortuni.convocabile(cav))
        assertFalse(Infortuni.convocabile(g(inf = 4, tipo = "CAV:21")))
        assertFalse(Infortuni.leggero(g(inf = 1, tipo = "FEB:4")))        // malattia: niente fase leggera
        assertFalse(Infortuni.leggero(g(inf = 1, tipo = "BOT:7")))        // stop breve (meno di 10 giorni)
        assertFalse(Infortuni.leggero(g(inf = 1)))                        // salvataggio vecchio, tipo sconosciuto
        assertTrue(Infortuni.convocabile(g()))
        val r = Infortuni.ricaduta(cav, Random(1))
        assertEquals(Infortuni.Tipo.CAVIGLIA, Infortuni.info(r)!!.tipo)
        assertTrue(r.injuredRounds in 5..23)
        assertTrue(Infortuni.stato(g(inf = 2, tipo = "GAS:2")).startsWith("MALATO"))
        assertEquals("DISPONIBILE", Infortuni.stato(g()))
    }

    @Test fun pesoCambiaIlContributoInCampo() {
        assertEquals(1.0, Fisico.fattoreGioco(g()), 1e-9)
        assertEquals(0.98, Fisico.fattoreGioco(g(delta = 100)), 1e-9)          // difensore pesante: velocità −5%
        assertEquals(0.99, Fisico.fattoreGioco(g(delta = -100)), 1e-9)         // difensore magro: +5% velocità, −5% potenza
        assertTrue(Infortuni.pesoScelta(g(inf = 1, tipo = "CAV:21")) > Infortuni.pesoScelta(g(inf = 0)) * 1.9)
    }

    @Test fun pesoTornaVersoLaFormaEInfortunatoIngrassa() {
        val rng = Random(5)
        var p = g(delta = 60)
        repeat(20) { p = Fisico.settimana(p, Staffing.NEUTRAL, rng) }
        assertTrue(p.pesoDelta < 30)
        val inf = Fisico.settimana(g(inf = 3, tipo = "STR:6"), Staffing.NEUTRAL, Random(1))
        assertTrue(inf.pesoDelta > 0)
        assertTrue(Fisico.vacanze(g(), Random(2)).pesoDelta >= 5)
    }
}
