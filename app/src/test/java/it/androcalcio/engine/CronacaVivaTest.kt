package it.androcalcio.engine

import it.androcalcio.ui.Traduzioni
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CronacaVivaTest {
    @Test fun almenoCentoFrasi() = assertTrue("frasi: ${CronacaViva.TOTALE}", CronacaViva.TOTALE >= 100)

    @Test fun ogniEpisodioHaLaSuaFrase() {
        val r = Random(3)
        for (t in listOf(EventType.GOAL, EventType.SAVE, EventType.MISS, EventType.YELLOW, EventType.RED,
                EventType.OFFSIDE, EventType.VAR, EventType.INJURY, EventType.SUB)) {
            val f = CronacaViva.reazione(MatchEvent(30, t, true, "x", 0.5f, 0.5f), "Rossi", "Valce", r)
            assertTrue("$t", f != null && !f.contains("{"))
        }
        val gialli = (1..50).map { CronacaViva.reazione(MatchEvent(30, EventType.YELLOW, true, "x", 0.5f, 0.5f), "Rossi", "Valce", Random(it))!! }
        assertTrue(gialli.all { "giallo" in it.lowercase() || "ammoni" in it.lowercase() || "cartellino" in it.lowercase() })
    }

    @Test fun azioneVariaESenzaSegnaposto() {
        val frasi = (1..300).map { CronacaViva.azione("Valce", "Rossi", "Bianchi", 20, 55, Random(it)) }.toSet()
        assertTrue("varietà: ${frasi.size}", frasi.size > 40)
        assertFalse(frasi.any { it.contains("{") })
    }

    @Test fun traduzioneInglese() {
        assertEquals("Ottavio Ferrandi: Flag up: Rossi went too early.",
            Traduzioni.en("Ottavio Ferrandi: Bandierina alzata: Rossi era partito in anticipo."))
        assertEquals("Ottavio Ferrandi: A late challenge by Rossi: the referee shows yellow.",
            Traduzioni.en("Ottavio Ferrandi: Intervento in ritardo di Rossi: l'arbitro estrae il giallo."))
    }
}
