package it.androcalcio.data

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** v0.9: Sud America e MLS (squadre_america.json): numero di squadre reale, nomi e sigle unici. */
class SquadreAmericaTest {
    private data class Riga(val nazione: String, val campionato: String, val squadra: String, val sigla: String, val c1: String, val c2: String)

    private fun leggi(file: String): List<Riga> {
        val testo = File("src/main/assets/$file").readText()
        val regex = Regex("\"nazione\": \"([^\"]*)\",\\s*\"campionato\": \"([^\"]*)\",\\s*\"squadra\": \"([^\"]*)\",\\s*" +
            "\"sigla\": \"([^\"]*)\",\\s*\"colore1\": \"([^\"]*)\",\\s*\"colore2\": \"([^\"]*)\"")
        val r = regex.findAll(testo).map { Riga(it.groupValues[1], it.groupValues[2], it.groupValues[3], it.groupValues[4],
            it.groupValues[5], it.groupValues[6]) }.toList()
        assertEquals("Il regex deve leggere tutte le squadre di $file", testo.split("\"squadra\":").size - 1, r.size)
        return r
    }

    private val america by lazy { leggi("squadre_america.json") }
    private val altre by lazy {
        listOf("squadre.json", "squadre_europa.json", "squadre_europa2.json", "squadre_giappone.json").flatMap { leggi(it) }
    }

    @Test fun squadrePerCampionato() {
        val attese = mapOf("Uruguay|Liga AUF" to 16, "Cile|Liga de Primera" to 16, "Colombia|Liga BetPlay" to 20,
            "Paraguay|Division de Honor" to 12, "Perù|Liga 1" to 18, "Ecuador|LigaPro" to 16,
            "Stati Uniti|MLS Est" to 15, "Stati Uniti|MLS Ovest" to 15)
        assertEquals(attese, america.groupingBy { it.nazione + "|" + it.campionato }.eachCount())
        assertEquals(128, america.size)
    }

    @Test fun nomiESigleUnici() {
        assertEquals(america.size, america.map { it.squadra }.toSet().size)
        assertEquals(america.size, america.map { it.sigla }.toSet().size)
        val nomiAltri = altre.map { it.squadra }.toSet()
        val sigleAltre = altre.map { it.sigla }.toSet()
        assertTrue(america.none { it.squadra in nomiAltri })
        assertTrue(america.none { it.sigla in sigleAltre })
    }

    /** v0.9: le 4 squadre storiche dei 7 paesi esistono nel file, nel loro paese. */
    @Test fun storicheDeiPaesiNuovi() {
        america.map { it.nazione }.distinct().forEach { n ->
            val st = it.androcalcio.engine.StiliAi.STORICHE[n]
            assertEquals(n, 4, st?.size)
            val dellaNazione = america.filter { it.nazione == n }.map { it.squadra }.toSet()
            assertTrue(n, st!!.all { it in dellaNazione })
        }
    }

    /** v0.9: ogni paese ha i premi della prima (stima) e la bandiera. */
    @Test fun premiEBandiere() {
        america.map { it.nazione }.distinct().forEach { n ->
            assertTrue(n, n in it.androcalcio.engine.Economia.PREMI_ESTERI)
            assertTrue(n, it.androcalcio.ui.flagOf(n) != "⚽")
        }
    }

    @Test fun coloriESigleValidi() {
        val hex = Regex("#[0-9A-Fa-f]{6}")
        assertTrue(america.all { hex.matches(it.c1) && hex.matches(it.c2) })
        assertTrue(america.all { it.sigla.length in 2..3 && it.sigla == it.sigla.uppercase() })
    }
}
