package it.androcalcio.data

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Controlli sui sei campionati nuovi (v0.7): squadre inventate, dati completi, rose generate sensate. */
class SquadreEuropaTest {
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

    private val europa by lazy { leggi("squadre_europa.json") }
    private val europa2 by lazy { leggi("squadre_europa2.json") }
    /** Tutte le squadre dei campionati generati (v0.7 + v0.9). */
    private val nuove by lazy { europa + europa2 }

    @Test fun squadrePerCampionato() {
        val attese = mapOf("Olanda" to 18, "Portogallo" to 18, "Belgio" to 18, "Scozia" to 10, "Turchia" to 18, "Grecia" to 14)
        assertEquals(attese, europa.groupingBy { it.nazione }.eachCount())
        // un solo campionato per nazione: solo massima serie
        assertTrue(nuove.groupBy { it.nazione }.values.all { v -> v.map { it.campionato }.distinct().size == 1 })
    }

    /** v0.9: dieci campionati nuovi, numero di squadre reale (andata e ritorno). */
    @Test fun squadrePerCampionatoNuovi() {
        val attese = mapOf("Rep. Ceca" to 16, "Polonia" to 18, "Norvegia" to 16, "Danimarca" to 12, "Svizzera" to 12,
            "Austria" to 12, "Croazia" to 10, "Svezia" to 16, "Ucraina" to 16, "Serbia" to 16)
        assertEquals(attese, europa2.groupingBy { it.nazione }.eachCount())
        assertTrue(europa2.groupBy { it.nazione }.values.all { v -> v.map { it.campionato }.distinct().size == 1 })
        assertTrue(europa2.none { it.nazione in europa.map { e -> e.nazione } })
    }

    /** v0.9: le squadre storiche dei paesi nuovi esistono nel file. */
    @Test fun storicheDeiPaesiNuovi() {
        val nomi = europa2.map { it.squadra }.toSet()
        europa2.map { it.nazione }.distinct().forEach { n ->
            val st = it.androcalcio.engine.StiliAi.STORICHE[n]
            assertEquals(n, 4, st?.size)
            assertTrue(n, st!!.all { it in nomi })
        }
    }

    @Test fun nomiUniciEDiversiDalleAltreSquadre() {
        val vecchi = (leggi("squadre.json") + leggi("squadre_giappone.json")).map { it.squadra }.toSet()
        assertEquals(nuove.size, nuove.map { it.squadra }.toSet().size)
        assertTrue(nuove.none { it.squadra in vecchi })
    }

    @Test fun colorieSigleValidi() {
        val hex = Regex("#[0-9A-Fa-f]{6}")
        assertTrue(nuove.all { hex.matches(it.c1) && hex.matches(it.c2) && it.c1 != it.c2 })
        assertTrue(nuove.all { it.sigla.length in 2..3 && it.sigla == it.sigla.uppercase() })
    }

    @Test fun roseGenerateComplete() {
        val squadre = nuove.map { RoseFisse.Squadra(it.nazione, it.campionato, it.squadra) }
        val righe = RoseFisse.genera(squadre).filter { it.squadra.isNotEmpty() }.groupBy { it.squadra }
        assertEquals(nuove.size, righe.size)
        righe.values.forEach { rosa ->
            val ruoli = rosa.groupingBy { it.giocatore.role }.eachCount()
            assertTrue(rosa.size >= 16)
            assertTrue((ruoli["P"] ?: 0) >= 2 && (ruoli["D"] ?: 0) >= 5 && (ruoli["C"] ?: 0) >= 5 && (ruoli["A"] ?: 0) >= 3)
        }
    }

    @Test fun primaPiuForteDellUltima() {
        val squadre = nuove.map { RoseFisse.Squadra(it.nazione, it.campionato, it.squadra) }
        val righe = RoseFisse.genera(squadre).filter { it.squadra.isNotEmpty() }.groupBy { it.squadra }
        val forza = { nome: String -> righe.getValue(nome).map { it.giocatore.overall }.sortedDescending().take(11).average() }
        nuove.groupBy { it.nazione }.values.forEach { l -> assertTrue(forza(l.first().squadra) > forza(l.last().squadra)) }
    }
}
