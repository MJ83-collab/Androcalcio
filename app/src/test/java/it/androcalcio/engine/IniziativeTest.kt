package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** Lavoro 108: le 100 idee di giardiniere, fisioterapisti e marketing. */
class IniziativeTest {
    @Test fun centoIdeeConIdUnici() {
        assertEquals(100, Iniziative.TUTTE.size)
        assertEquals(100, Iniziative.TUTTE.map { it.id }.toSet().size)
        assertEquals(34, Iniziative.di(Iniziative.Ruolo.GIARDINIERE).size)
        assertEquals(33, Iniziative.di(Iniziative.Ruolo.FISIO).size)
        assertEquals(33, Iniziative.di(Iniziative.Ruolo.MARKETING).size)
        Iniziative.TUTTE.filter { it.tipo == Iniziative.Tipo.SCELTA || it.tipo == Iniziative.Tipo.EVENTO }
            .forEach { assertTrue(it.id, it.opzioni.size >= 2) }
    }

    @Test fun serviziEScelteSommano() {
        val st = Iniziative.Stato(servizi = setOf("G3", "F3"), strutture = setOf("F4"), scelte = mapOf("G2" to 1))
        val m = Iniziative.mod(st, "2026", { 40 })
        assertEquals(4, m.casa)        // G3 +2, G2 bassa +2
        assertEquals(6, m.rec)         // piscina
        assertEquals(2, m.rischio)     // massaggi
        assertEquals(4_000L + 6_000L + 1_000L, Iniziative.costiMensili(st, "2026"))
    }

    @Test fun bravuraAlzaSoloIPositivi() {
        val e = Iniziative.conBravura(Iniziative.Eff(tifosi = 2, prato = -1), 80)
        assertEquals(3, e.tifosi); assertEquals(-1, e.prato)
    }

    @Test fun azioniValgonoSoloNellaStagione() {
        val st = Iniziative.Stato(azioni = mapOf("F22" to "2026"))
        assertEquals(3, Iniziative.mod(st, "2026", { 40 }).rischio)
        assertEquals(0, Iniziative.mod(st, "2027", { 40 }).rischio)
    }

    @Test fun eventiECodifica() {
        val e = (1..200).mapNotNull { Iniziative.estraiEvento(Iniziative.Ruolo.MARKETING, emptySet(), false, Random(it)) }
        assertTrue(e.isNotEmpty())
        assertTrue(e.filter { it.first == "M26" }.all { it.second != null })
        val m = mapOf(Iniziative.Ruolo.FISIO to ("F24" to null), Iniziative.Ruolo.MARKETING to ("M26" to "Salumificio Ciccio"))
        assertEquals(m, Iniziative.decodeEventi(Iniziative.encodeEventi(m)))
        assertTrue((1..200).mapNotNull { Iniziative.estraiEvento(Iniziative.Ruolo.FISIO, emptySet(), false, Random(it)) }.none {
            Iniziative.trova(it.first)!!.serveInfortunato })
    }

    @Test fun infortuniSoloPerLaTuaSquadra() {
        Iniziative.squadra = 7; Iniziative.attuale = Iniziative.Mod(rischio = 20)
        assertEquals(0.8, Iniziative.fattoreInfortuni(7), 1e-9)
        assertEquals(1.0, Iniziative.fattoreInfortuni(8), 1e-9)
        Iniziative.squadra = -1; Iniziative.attuale = Iniziative.Mod()
    }

    @Test fun schedeInfo() {
        assertEquals(100, Iniziative.mappaTifosi("Varese", listOf("Como", "Lecco", "Monza", "Pro Patria", "Legnano"), 50, 3).sumOf { it.second })
        assertEquals(5, Iniziative.zone(80, 1).size)
        assertNotNull(Iniziative.regole(5, 92, 0, 75, 20, true, true, true).size.takeIf { it == 4 })
    }
}
