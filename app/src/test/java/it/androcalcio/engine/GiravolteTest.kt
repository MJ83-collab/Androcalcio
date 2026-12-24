package it.androcalcio.engine

import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

class GiravolteTest {
    @Test fun biagioNonAttraversaLePersone() {
        for (s in Biagio.Scena.values()) if (s != Biagio.Scena.LA_SCARPA) {
            var t = 0f
            while (true) {
                val a = BiagioScenette.attimo(s, t) ?: break
                if (a.uomini.size == 1) assertTrue("$s a $t", abs(a.x - a.uomini[0].x) >= 0.4f || abs(a.y - a.uomini[0].y) >= 0.3f)
                t += 0.05f
            }
        }
    }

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
