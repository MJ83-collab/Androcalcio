package it.androcalcio.engine

import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

class GiravolteTest {
    /** Un uomo che va avanti a scatti intorno a 1 m/s, con la palla alle spalle: non deve girarsi su se stesso. */
    @Test fun nienteGiravolteSuSeStesso() {
        val m = Animazioni.Memoria(); var x = 50f; var prima = 0f; var girato = 0f
        for (i in 0 until 600) {
            x += if (i % 2 == 0) 0.018f else 0f          // 1,08 m/s medi, a fotogrammi alterni
            Animazioni.aggiorna(m, listOf(Animazioni.Giocatore(1L, x, 30f, true, false)), 30f, 30f, 1f / 60f)
            val a = m.st[1L]!!.ang
            if (i > 60) girato += abs(atan2(sin(a - prima), cos(a - prima)))
            prima = a
        }
        assertTrue("gira di $girato rad", girato < 1f)
    }
}
