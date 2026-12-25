package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

class GiocataTest {
    private fun rosa(id: Long) = Formation.F433.repartiPosti().mapIndexed { i, r -> Player(id = id * 100 + i, teamId = id, name = "G$id$i", role = r, age = 25, overall = 70, morale = 70, salary = 1, nationality = "Italia", ve = 65, en = 65, dr = 65) }
    private fun nuova(tu: Boolean, s: Int, casa: Boolean = true) = rosa(1).let { Giocata(casa, tu, it[9], it, rosa(2), 0.30, 0.5f, Random(s)) }

    @Test fun laLevaRispondeSubito() {
        for (tu in listOf(true, false)) { val g = nuova(tu, 1); val u = g.uomini[g.scelto]
            g.levaX = -g.dir; var t = 0f; while (u.v < u.passo * 0.8f && t < 1f) { g.passo(1 / 60f); t += 1 / 60f }
            assertTrue("in corsa dopo $t s", t < 0.26f)
            g.levaX = g.dir; t = 0f; while (u.vx * g.dir < u.passo * 0.5f && t < 1f) { g.passo(1 / 60f); t += 1 / 60f }
            assertTrue("inversione in $t s", t < 0.45f)
            if (tu) { g.levaX = 0f; g.levaY = 1f; g.premi('P'); g.passo(1 / 60f); g.lascia('P'); assertEquals("il passaggio parte subito", -1, g.possesso) } }
    }

    /** Tante azioni, attacco e difesa: finiscono sempre, nessuno si teletrasporta, la palla nemmeno, e il gol non diventa regalato. */
    @Test fun azioniIntere() {
        for (tu in listOf(true, false)) for (casa in listOf(true, false)) {
            val esiti = IntArray(4); val n = 250; var passaggi = 0; val come = java.util.TreeMap<String, Int>(); var dist = 0f; var durata = 0f
            for (s in 0 until n) {
                val g = nuova(tu, s, casa); val r = Random(s + 900); var t = 0f
                var px = g.px; var py = g.py; var pos = g.uomini.map { it.x to it.y }
                while (!g.chiusa) {
                    if (tu) { g.levaX = g.dir * 0.9f; g.levaY = 0.7f * sin(t * 1.5f + s); g.scatta = s % 3 == 0
                        if (g.tasto == 'P') g.lascia('P') else if (g.possesso in 0..10 && g.uomini.drop(12).any { hypot(it.x - g.px, it.y - g.py) < 1.8f } && r.nextFloat() < 0.10f) {
                            val o = g.uomini[g.possesso]; val a = (5..10).filter { it != g.possesso }.maxByOrNull { j -> g.uomini.drop(12).minOf { hypot(it.x - g.uomini[j].x, it.y - g.uomini[j].y) } + 0.25f * g.dir * g.uomini[j].x - 0.15f * hypot(o.x - g.uomini[j].x, o.y - g.uomini[j].y) }!!
                            val l = hypot(g.uomini[a].x - o.x, g.uomini[a].y - o.y); g.levaX = (g.uomini[a].x - o.x) / l; g.levaY = (g.uomini[a].y - o.y) / l; g.premi('P'); g.lascia('P'); passaggi++ }
                        if (abs(g.porta - g.px) < 17f && g.tasto == ' ') g.premi('T'); if (g.tasto == 'T' && g.carica > 0.5f) g.lascia('T') }
                    else { val u = g.uomini[g.scelto]; val l = hypot(g.px - u.x, g.py - u.y).coerceAtLeast(0.1f); g.levaX = (g.px - u.x) / l; g.levaY = (g.py - u.y) / l
                        if (l < 1.6f && r.nextFloat() < 0.08f) g.premi('P'); if (l > 9f) g.premi('F') }
                    g.passo(1 / 60f); t += 1 / 60f; assertTrue("infinita", t < 26f)
                    assertTrue("palla: ${hypot(g.px - px, g.py - py) * 60} m/s", hypot(g.px - px, g.py - py) * 60f < 45f); px = g.px; py = g.py
                    pos.forEachIndexed { i, q -> val v = hypot(g.uomini[i].x - q.first, g.uomini[i].y - q.second) * 60f; assertTrue("uomo $i a $v m/s", v < if (i == 11) 14f else 12f) }
                    pos = g.uomini.map { it.x to it.y }
                }
                assertTrue(g.esito in 0..3); esiti[g.esito]++; come.merge(g.fine ?: "-", 1, Int::plus); dist += abs(g.porta - g.px); durata += t
            }
            println("passaggi $passaggi tu=$tu casa=$casa gol ${esiti[0]} parate ${esiti[1]} fuori ${esiti[2]} perse ${esiti[3]} su $n $come dist ${dist / n} durata ${durata / n}")
            assertTrue("$tu ${esiti.toList()}", esiti[0] in n * 4 / 100..n * 45 / 100 && esiti[3] in n * 8 / 100..n * 80 / 100)
        }
    }
}
