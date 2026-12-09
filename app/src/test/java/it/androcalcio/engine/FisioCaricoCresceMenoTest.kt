package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** Carico leggero (Marco 09/12): la propensione agli infortuni scende, ma il giocatore cresce meno. */
class FisioCaricoCresceMenoTest {
    @After fun pulisci() = Fisio.caricoLeggero.clear()

    private fun rosa(rng: Random) = (1..60).map {
        Attr.fill(Player(id = it.toLong(), teamId = 1, name = "G$it", role = listOf("D", "C", "A")[it % 3],
            age = 21, overall = 65, morale = 70, salary = 0, nationality = "ITA", potential = 80, contract = 2), rng)
    }

    private fun somma(ps: List<Player>) = ps.sumOf { it.ve + it.re + it.ag + it.qu + it.gm + it.en + it.pa + it.dr + it.ti }

    private fun crescita(): Int {
        val rng = Random(11)
        val start = rosa(rng)
        var ps = start
        val plan = TrainingPlan(TrainFocus.TECNICA, TrainIntensity.MEDIA)
        repeat(38) { ps = ps.map { Training.apply(it, plan, Staffing.NEUTRAL, rng) } }
        return somma(ps) - somma(start)
    }

    @Test fun senzaCaricoIlFattoreEUno() {
        assertEquals(1.0, Fisio.fattoreCrescita(5), 0.0001)
        Fisio.caricoLeggero.add(5)
        assertEquals(Fisio.CRESCITA_CARICO, Fisio.fattoreCrescita(5), 0.0001)
        assertEquals(1.0, Fisio.fattoreCrescita(6), 0.0001)
    }

    @Test fun conCaricoLeggeroCresceMeno() {
        val normale = crescita()
        Fisio.caricoLeggero.addAll((1L..60L).toList())
        val leggero = crescita()
        assertTrue("normale=$normale leggero=$leggero", leggero < normale)
        assertTrue("normale=$normale", normale > 0)
    }
}
