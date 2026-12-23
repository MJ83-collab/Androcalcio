package it.androcalcio

import it.androcalcio.data.Player
import it.androcalcio.engine.Spogliatoio
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class LiteTest {
    private val rosa = (1L..6L).map {
        Player(id = it, teamId = 1, name = "G$it", role = "C", age = 25, overall = 70, morale = 70, salary = 100_000, nationality = "ITA")
    }

    @Test fun liteConCausaEdEffetti() {
        val rng = Random(7)
        val liti = (1..2000).mapNotNull { Spogliatoio.lite(rosa, 60, rng) }
        assertTrue(liti.isNotEmpty())
        liti.forEach {
            assertTrue(it.testo.contains("Motivo:"))
            assertEquals(2, it.giocatori.size)
            assertTrue(it.mostraEffetti)
        }
    }
}
