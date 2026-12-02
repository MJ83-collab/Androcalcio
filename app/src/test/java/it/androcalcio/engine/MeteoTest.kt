package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** Meteo stile FM: clima per zona, cambio in partita, sera, effetti entro il tetto. */
class MeteoTest {

    private fun conta(mese: Int, zona: Meteo.Zona, t: Meteo.Tempo): Int {
        val rng = Random(7)
        return (1..4000).count { Meteo.tempo(mese, zona, rng) == t }
    }

    @Test fun zoneDelleNazioni() {
        assertEquals(Meteo.Zona.MEDITERRANEA, Meteo.zona("Italia"))
        assertEquals(Meteo.Zona.ATLANTICA, Meteo.zona("Inghilterra"))
        assertEquals(Meteo.Zona.FREDDA, Meteo.zona("Norvegia"))
        assertEquals(Meteo.Zona.SUD, Meteo.zona("Argentina"))
        assertEquals(Meteo.Zona.TROPICALE, Meteo.zona("Perù"))
        assertEquals(Meteo.Zona.TEMPERATA, Meteo.zona("Germania"))
    }

    @Test fun neveSoprattuttoAlNordDInverno() {
        assertTrue(conta(1, Meteo.Zona.FREDDA, Meteo.Tempo.NEVE) > 3 * conta(1, Meteo.Zona.MEDITERRANEA, Meteo.Tempo.NEVE))
        assertEquals(0, conta(1, Meteo.Zona.TROPICALE, Meteo.Tempo.NEVE))
        assertEquals(0, conta(7, Meteo.Zona.FREDDA, Meteo.Tempo.NEVE))
    }

    @Test fun emisferoSudHaLeStagioniRovesciate() {
        // a gennaio in Argentina fa caldo, a luglio no
        assertTrue(conta(1, Meteo.Zona.SUD, Meteo.Tempo.CALDO) > 500)
        assertEquals(0, conta(7, Meteo.Zona.SUD, Meteo.Tempo.CALDO))
    }

    @Test fun cambioInPartitaCirca20PerCentoTra25e80() {
        val rng = Random(3)
        val cambi = (1..5000).mapNotNull { Meteo.cambio(Meteo.Tempo.NUVOLOSO, Meteo.Campo.BUONO, rng) }
        assertTrue(cambi.size in 850..1150)
        assertTrue(cambi.all { it.minuto in 25..80 && it.tempo != Meteo.Tempo.NUVOLOSO })
        // con la pioggia nuova il campo peggiora di un gradino
        cambi.filter { it.tempo == Meteo.Tempo.PIOGGIA }.forEach { assertEquals(Meteo.Campo.DISCRETO, it.campo) }
    }

    @Test fun alMinutoUsaIlTempoNuovoDopoIlCambio() {
        val c = Meteo.Condizioni(Meteo.Tempo.SOLE, Meteo.Campo.BUONO, cambio = Meteo.Cambio(60, Meteo.Tempo.PIOGGIA, Meteo.Campo.DISCRETO))
        assertEquals(Meteo.Tempo.SOLE, Meteo.alMinuto(c, 59).first)
        assertEquals(Meteo.Tempo.PIOGGIA to Meteo.Campo.DISCRETO, Meteo.alMinuto(c, 60))
    }

    @Test fun peggioreSiFermaAPessimo() = assertEquals(Meteo.Campo.PESSIMO, Meteo.peggiore(Meteo.Campo.PESSIMO))

    @Test fun seraCoppeSempreAltreUnaSuTre() {
        assertTrue(Meteo.sera("2026/27", 5, 12, coppaContinentale = true))
        val sere = (1..38).flatMap { g -> (1L..20L).map { Meteo.sera("2026/27", g, it, false) } }.count { it }
        assertTrue(sere in 200..306)   // circa 1 su 3 di 760
        assertEquals(Meteo.sera("2026/27", 9, 4, false), Meteo.sera("2026/27", 9, 4, false))
    }

    @Test fun effettiMaiOltreIlTetto() {
        val max = Meteo.MAX_EFFETTO + 1e-9
        Meteo.Tempo.values().forEach { t -> Meteo.Campo.values().forEach { k ->
            val e = Meteo.effetti(t, k)
            listOf(e.passaggi, e.dribbling, e.tiriLontani, e.cross, e.portiere, e.fatica, e.infortuni)
                .forEach { assertTrue("$t $k", kotlin.math.abs(it - 1) <= max) }
        } }
        assertEquals(Meteo.Effetti(), Meteo.effetti(Meteo.Tempo.SOLE, Meteo.Campo.BUONO))
    }

    @Test fun effettiGiusti() {
        assertTrue(Meteo.effetti(Meteo.Tempo.VENTO, Meteo.Campo.BUONO).tiriLontani < 1.0)
        assertTrue(Meteo.effetti(Meteo.Tempo.NEBBIA, Meteo.Campo.BUONO).portiere < 1.0)
        assertTrue(Meteo.effetti(Meteo.Tempo.CALDO, Meteo.Campo.BUONO).fatica > 1.0)
        val neve = Meteo.effetti(Meteo.Tempo.NEVE, Meteo.Campo.PESSIMO)
        assertEquals(1 - Meteo.MAX_EFFETTO, neve.passaggi, 1e-9)
        assertEquals(1 + Meteo.MAX_EFFETTO, neve.fatica, 1e-9)
        assertFalse(neve.infortuni <= 1.0)
    }

    @Test fun usuraCresceColTempoENelFango() {
        assertEquals(0f, Meteo.usura(Meteo.Campo.BUONO, Meteo.Tempo.SOLE, 0), 0f)
        assertTrue(Meteo.usura(Meteo.Campo.PESSIMO, Meteo.Tempo.PIOGGIA, 90) > Meteo.usura(Meteo.Campo.BUONO, Meteo.Tempo.SOLE, 90))
        assertNotNull(Meteo.usura(Meteo.Campo.PESSIMO, Meteo.Tempo.PIOGGIA, 120))
    }

    private fun g(id: Long, dr: Int = 60, ti: Int = 60, role: String = "C") =
        Player(id = id, teamId = 1, name = "G$id", role = role, age = 25, overall = 70, morale = 70,
            salary = 1000, nationality = "IT", dr = dr, ti = ti)

    @Test fun pesoPiuForteSuChiDribblaEVaSulleFasce() {
        val e = Meteo.effetti(Meteo.Tempo.PIOGGIA, Meteo.Campo.BUONO)   // sotto il tetto: si vede la differenza
        val dribblatori = (1L..10L).map { g(it, dr = 90) }
        val passatori = (1L..10L).map { g(it, dr = 40) }
        assertTrue(Meteo.peso(e, dribblatori, Fasce.MISTO).centrocampo < Meteo.peso(e, passatori, Fasce.MISTO).centrocampo)
        val v = Meteo.effetti(Meteo.Tempo.VENTO, Meteo.Campo.BUONO)
        assertTrue(Meteo.peso(v, passatori, Fasce.LATERALE).attacco < Meteo.peso(v, passatori, Fasce.CENTRALE).attacco)
    }

    @Test fun pesoMaiOltreIlTettoENeutroColBelTempo() {
        val xi = (1L..10L).map { g(it, dr = 99, ti = 99) } + g(11, role = "P")
        val max = Meteo.MAX_EFFETTO + 1e-9
        Meteo.Tempo.values().forEach { t -> Meteo.Campo.values().forEach { k -> Fasce.values().forEach { f ->
            val p = Meteo.peso(Meteo.effetti(t, k), xi, f)
            listOf(p.centrocampo, p.attacco, p.portiere, p.fatica, p.infortuni).forEach { assertTrue("$t $k $f", kotlin.math.abs(it - 1) <= max) }
        } } }
        assertEquals(Meteo.Peso(), Meteo.peso(Meteo.effetti(Meteo.Tempo.SOLE, Meteo.Campo.BUONO), xi, Fasce.LATERALE))
    }

    @Test fun testoDelCambioComeIlRecupero() =
        assertTrue(Meteo.testoCambio(Meteo.Cambio(50, Meteo.Tempo.NEVE, Meteo.Campo.PESANTE)).startsWith("Meteo:"))

    @Test fun previsioniEConsiglio() {
        val c = Meteo.Condizioni(Meteo.Tempo.VENTO, Meteo.Campo.BUONO, sera = true, cambio = Meteo.Cambio(70, Meteo.Tempo.PIOGGIA, Meteo.Campo.DISCRETO))
        assertTrue(Meteo.titoloPrevisione(c).contains("di sera"))
        assertTrue(Meteo.previsioneCambio(c)!!.contains("secondo tempo"))
        assertTrue(Meteo.consiglio(c).contains("vie centrali") && Meteo.consiglio(c).contains("secondo tempo"))
        assertTrue(Meteo.effettiInBreve(Meteo.effetti(c.tempo, c.campo)).contains("Tiri da lontano −6%"))
        val bello = Meteo.Condizioni(Meteo.Tempo.SOLE, Meteo.Campo.BUONO)
        assertEquals(null, Meteo.previsioneCambio(bello))
        assertTrue(Meteo.effettiInBreve(Meteo.effetti(bello.tempo, bello.campo)).isEmpty())
        assertTrue(Meteo.consiglio(bello).startsWith("Tempo buono"))
    }

    @Test fun leCoppeUsanoIlMeseDelTurnoNonSempreMaggio() {
        // Primo turno di coppa nazionale: inizio stagione
        val g = Turni.giornataMeteo(Cup.BASE, "", 38)
        assertEquals(Turni.giornata(Turni.chiave(Cup.BASE, "")), g)
        assertTrue(Meteo.meseDellaGiornata(g, 38) != 5)
        // Campionato invariato
        assertEquals(7, Turni.giornataMeteo(7, "", 38))
    }

    @Test fun campoCheSiRovinaEPozzanghere() {
        val c = Meteo.Condizioni(Meteo.Tempo.SOLE, Meteo.Campo.BUONO, cambio = Meteo.Cambio(40, Meteo.Tempo.PIOGGIA, Meteo.Campo.DISCRETO))
        val usure = (0..95).map { Meteo.usuraPartita(c, it) }
        assertTrue(usure.zipWithNext().all { (a, b) -> b >= a - 0.0001f })
        assertEquals(0, Meteo.pozzanghere(c, 40))
        assertTrue(Meteo.pozzanghere(c, 90) >= 3)
        // Se smette di piovere le pozzanghere restano
        val smette = Meteo.Condizioni(Meteo.Tempo.PIOGGIA, Meteo.Campo.PESANTE, cambio = Meteo.Cambio(50, Meteo.Tempo.NUVOLOSO, Meteo.Campo.PESANTE))
        assertEquals(Meteo.pozzanghere(smette, 50), Meteo.pozzanghere(smette, 90))
        assertEquals(0f, Meteo.neveATerra(c, 90), 0f)
        assertTrue(Meteo.neveATerra(Meteo.Condizioni(Meteo.Tempo.NEVE, Meteo.Campo.PESANTE), 90) > 0.9f)
    }

    @Test fun laProssimaPartitaPuoEssereDiCoppa() {
        fun gara(id: Long, round: Int, league: String = "") =
            it.androcalcio.data.MatchResult(id = id, season = "s", round = round, homeTeamId = 1, awayTeamId = 2,
                homeGoals = 0, awayGoals = 0, played = false, league = league)
        val campionato = gara(1, 9)
        val coppa = gara(2, Cup.BASE)
        assertEquals(2L, Turni.prossima(listOf(campionato, coppa), 1)?.id)
        assertEquals(1L, Turni.prossima(listOf(campionato, gara(3, Cup.BASE, "super")), 1, "super")?.id)
    }
}
