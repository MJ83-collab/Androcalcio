package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TipoGolTest {
    private fun gol(min: Int, x: Float, y: Float = 0.5f, testo: String = "Gol! Rossi (ROM)", percorso: List<Pair<Float, Float>> = emptyList(), tipo: EventType = EventType.GOAL) =
        MatchEvent(min, tipo, true, testo, x, y, 7L, 0L, percorso)

    @Test fun sempreUgualePerLoStessoEvento() {
        val e = gol(33, 0.9f, 0.45f)
        assertEquals(TipoGol.di(e), TipoGol.di(e.copy()))
    }

    @Test fun piazzati() {
        assertTrue(TipoGol.di(gol(10, 0.9f, testo = "Gol su Rigore! Rossi (ROM)")) in setOf(TipoGol.Tipo.RIGORE, TipoGol.Tipo.CUCCHIAIO))
        assertEquals(TipoGol.Tipo.PUNIZIONE, TipoGol.di(gol(10, 0.78f, testo = "Gol su Punizione! Rossi (ROM)")))
    }

    @Test fun daLontanoSoloTiriDaFuori() {
        for (m in 1..90) {
            val t = TipoGol.di(gol(m, 0.7f))!!
            assertTrue("$t", t in setOf(TipoGol.Tipo.DA_FUORI, TipoGol.Tipo.A_GIRO, TipoGol.Tipo.PALLONETTO))
        }
    }

    @Test fun dopoUnCrossSoprattuttoGolAerei() {
        val p = listOf(0.5f to 0.5f, 0.9f to 0.12f, 0.92f to 0.5f)
        val aerei = (1..90).count { TipoGol.di(gol(it, 0.92f, 0.5f, percorso = p))!!.aereo }
        assertTrue("aerei $aerei", aerei > 55)
    }

    @Test fun nonTiriSenzaTipo() {
        assertNull(TipoGol.di(gol(5, 0.9f, tipo = EventType.YELLOW)))
    }

    @Test fun telecronacaNelMerito() {
        // Cerca un gol in rovesciata e controlla che voce e telecronisti lo dicano
        val e = (1..400).map { gol(it % 90 + 1, 0.92f, 0.3f + (it % 7) * 0.05f, percorso = listOf(0.5f to 0.5f, 0.9f to 0.12f, 0.92f to 0.5f)) }
            .first { TipoGol.di(it) == TipoGol.Tipo.ROVESCIATA }
        val voce = CommentoVocale.frase(e, "Roma", "Lazio", 1, 0)!!
        assertTrue(voce, voce.contains("rovesciata", ignoreCase = true))
        val scritto = Telecronaca.reazione(e, kotlin.random.Random(1))!!
        assertTrue(scritto, scritto.contains("rovesciata", ignoreCase = true) || scritto.contains("Rovesciata"))
        assertNotNull(TipoGol.gridoGol(TipoGol.Tipo.ROVESCIATA, true))
    }

    @Test fun ogniTipoSpecialeHaFrasi() {
        TipoGol.Tipo.values().filter { it.speciale }.forEach {
            assertNotNull("$it", TipoGol.gridoGol(it)); assertNotNull("$it", TipoGol.gridoGol(it, true))
            assertNotNull("$it", TipoGol.racconto(it, "Rossi", kotlin.random.Random(2)))
        }
    }
}
