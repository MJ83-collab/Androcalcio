package it.androcalcio.engine

import it.androcalcio.data.Player
import it.androcalcio.data.Staff
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** Allenatori dei fondamentali: posti per stelle, assegnazioni valide, crescita in più sul parametro. */
class FondamentaliTest {

    private fun all(spec: String, skill: Int) =
        Staff(teamId = 1, role = Staffing.TECNICO, specialita = spec, name = "T", skill = skill, salary = 0, contract = 1)

    @Test fun postiPerStelle() {
        assertEquals(4, Fondamentali.posti(80))
        assertEquals(5, Fondamentali.posti(99))
        assertEquals(0, Fondamentali.posti(10))
    }

    @Test fun codificaERilettura() {
        val m = mapOf("PA" to listOf(12L, 34L), "DR" to listOf(56L))
        assertEquals(m, Fondamentali.decode(Fondamentali.encode(m)))
        assertTrue(Fondamentali.decode("XX=1;;rotto").isEmpty())
    }

    @Test fun validiRispettaAllenatoreRosaEPosti() {
        val ass = mapOf("PA" to listOf(1L, 2L, 3L, 9L), "TI" to listOf(1L, 4L), "DR" to listOf(5L))
        val v = Fondamentali.validi(ass, listOf(all("PA", 40), all("TI", 60)), setOf(1L, 2L, 3L, 4L, 5L))
        // PA: 2 stelle = 2 giocatori; TI: il giocatore 1 segue già PA; DR: nessun allenatore
        assertEquals(mapOf(1L to "pa", 2L to "pa", 4L to "ti"), v)
    }

    @Test fun ilGiocatoreAssegnatoCresceDiPiu() {
        fun stagione(conAllenatore: Boolean): Int {
            val rng = Random(11)
            var ps = (1..40).map {
                Attr.fill(Player(id = it.toLong(), teamId = 1, name = "G$it", role = "C", age = 20, overall = 70, morale = 70,
                    salary = 0, nationality = "ITA", potential = 80, contract = 2), Random(it))
            }
            val start = ps.sumOf { it.pa }
            Fondamentali.attivi = if (conAllenatore) ps.associate { it.id to "pa" } else emptyMap()
            val plan = TrainingPlan(TrainFocus.FISICO, TrainIntensity.MEDIA)
            repeat(38) { ps = ps.map { Training.apply(it, plan, Staffing.NEUTRAL, rng) } }
            Fondamentali.attivi = emptyMap()
            return ps.sumOf { it.pa } - start
        }
        assertEquals(0, stagione(false))
        assertTrue(stagione(true) > 0)
    }
}
