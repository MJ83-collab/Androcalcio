package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** Lavoro 96: abitudini sui rigori e Analista video. */
class AbitudiniRigoriTest {
    private fun gioc(id: Long, role: String = "A") =
        Player(id = id, teamId = 1, name = "Giocatore $id", role = role, age = 25, overall = 70, morale = 50,
            salary = 0, nationality = "ITA")

    @Test fun ilComputerUsaIlLatoPreferito60Su100() {
        val rnd = Random(3)
        val n = 20000
        val pref = (0 until n).count { AbitudiniRigori.scelta(1, rnd.nextDouble()) == 1 }
        assertEquals(0.60, pref / n.toDouble(), 0.02)
        // anche gli altri due lati escono
        val lati = (0 until 2000).map { AbitudiniRigori.scelta(0, rnd.nextDouble()) }.toSet()
        assertEquals(setOf(0, 1, 2), lati)
    }

    @Test fun latiPreferitiVariEFissi() {
        val tiri = (1L..3000L).map { AbitudiniRigori.latoTiro(gioc(it)) }
        for (l in 0..2) assertTrue("lato $l", tiri.count { it == l } > 200)
        assertEquals(AbitudiniRigori.latoTiro(gioc(7)), AbitudiniRigori.latoTiro(gioc(7)))
        // id 0 (test): si usa il nome
        assertEquals(AbitudiniRigori.latoTiro(gioc(0)), AbitudiniRigori.latoTiro(gioc(0)))
    }

    @Test fun precisioneDellAnalista() {
        assertNull(AbitudiniRigori.precisione(-1))
        assertEquals(55, AbitudiniRigori.precisione(0))
        assertEquals(95, AbitudiniRigori.precisione(99))
        // Il bravo ci prende più spesso dello scarso, vicino alla precisione dichiarata
        fun giuste(skill: Int) = (1L..3000L).count { val p = gioc(it); AbitudiniRigori.tiroLetto(p, skill) == AbitudiniRigori.latoTiro(p) } / 3000.0
        assertEquals(0.95, giuste(99), 0.04)
        assertEquals(0.55, giuste(0), 0.05)
        assertNull(AbitudiniRigori.tiroLetto(gioc(1), -1))
    }

    @Test fun sceltaMiaSenzaAnalistaNonEstraeNumeri() {
        var estratti = 0
        val l = AbitudiniRigori.sceltaMia(null, { estratti++; 0.0 }) { 2 }
        assertEquals(2, l); assertEquals(0, estratti)
        assertEquals(0, AbitudiniRigori.sceltaMia(0, { 0.1 }) { 2 })
        assertEquals(2, AbitudiniRigori.sceltaMia(0, { 0.9 }) { 2 })
    }

    @Test fun aiutoSoloConAnalista() {
        val casa = listOf(gioc(1), gioc(2, "P")); val ospiti = listOf(gioc(3), gioc(4, "P"))
        val senza = SerieRigori(true, Random(1), casa, ospiti)
        assertNull(senza.aiuto())
        val con = SerieRigori(true, Random(1), casa, ospiti, analista = 70)
        assertTrue(con.aiuto()!!.contains("portiere Giocatore 4"))   // tocca a te: il loro portiere
        con.scegli(0)
        assertTrue(con.aiuto()!!.contains("Giocatore 3"))            // tira l'avversario
        assertTrue(AbitudiniRigori.righeReport(ospiti, -1).isEmpty())
        assertEquals(2, AbitudiniRigori.righeReport(ospiti, 50).size)
        assertNotNull(AbitudiniRigori.consiglioVice(ospiti, 50))
        assertNull(AbitudiniRigori.consiglioVice(ospiti, -1))
    }
}
