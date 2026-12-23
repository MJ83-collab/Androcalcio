package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** Lavoro 108: le 100 idee di giardiniere, fisioterapisti e marketing. */
class IdeeStaffTest {
    @Test fun centoIdeeConIdUnici() {
        assertEquals(260, IdeeStaff.TUTTE.size)
        assertEquals(260, IdeeStaff.TUTTE.map { it.id }.toSet().size)
        assertEquals(34, IdeeStaff.di(IdeeStaff.Ruolo.GIARDINIERE).size)
        assertEquals(33, IdeeStaff.di(IdeeStaff.Ruolo.FISIO).size)
        assertEquals(33, IdeeStaff.di(IdeeStaff.Ruolo.MARKETING).size)
        IdeeStaff.TUTTE.filter { it.tipo == IdeeStaff.Tipo.SCELTA || it.tipo == IdeeStaff.Tipo.EVENTO }
            .forEach { assertTrue(it.id, it.opzioni.size >= 2) }
        IdeeStaff.TUTTE.filter { it.tipo == IdeeStaff.Tipo.SCELTA }.forEach { assertTrue(it.id, it.opzioni[0].eff.vuoto && it.opzioni[0].costoMese == 0L) }
    }

    @Test fun ventiIdeePerOgniRuoloNuovo() {
        IdeeStaff.Ruolo.values().drop(3).forEach { assertEquals(it.nome, 20, IdeeStaff.di(it).size) }
    }

    @Test fun effettiNuoviSoloPerLaTuaSquadra() {
        IdeeStaff.squadra = 7; IdeeStaff.attuale = IdeeStaff.Mod(atk = 5, def = 4, pun = 20, par = 10)
        assertEquals(1.05, IdeeStaff.fattoreAzione(7, 8, false, 10), 1e-9)
        assertEquals(0.96, IdeeStaff.fattoreAzione(8, 7, true, 10), 1e-9)
        assertEquals(1.0, IdeeStaff.fattoreAzione(8, 9, true, 10), 1e-9)
        assertEquals(1.2, IdeeStaff.fattorePiazzato(7, 8, false, false), 1e-9)
        assertEquals(0.9, IdeeStaff.fattorePiazzato(8, 7, true, false), 1e-9)
        IdeeStaff.squadra = -1; IdeeStaff.attuale = IdeeStaff.Mod()
    }

    @Test fun missioniEMappa() {
        val m = IdeeStaff.mod(IdeeStaff.Stato(servizi = setOf("OS2")), "2026", { 40 })
        assertEquals(mapOf("africa" to 8), m.aree)
        assertTrue(IdeeStaff.righeMappa("T01,T01,P22", false).first().contains("100%"))
    }

    @Test fun serviziEScelteSommano() {
        val st = IdeeStaff.Stato(servizi = setOf("G3", "F3"), strutture = setOf("F4"), scelte = mapOf("G2" to 1))
        val m = IdeeStaff.mod(st, "2026", { 40 })
        assertEquals(4, m.casa)        // G3 +2, G2 bassa +2
        assertEquals(6, m.rec)         // piscina
        assertEquals(2, m.rischio)     // massaggi
        assertEquals(4_000L + 6_000L + 1_000L, IdeeStaff.costiMensili(st, "2026"))
    }

    @Test fun bravuraAlzaSoloIPositivi() {
        val e = IdeeStaff.conBravura(IdeeStaff.Eff(tifosi = 2, prato = -1), 80)
        assertEquals(3, e.tifosi); assertEquals(-1, e.prato)
    }

    @Test fun azioniValgonoSoloNellaStagione() {
        val st = IdeeStaff.Stato(azioni = mapOf("F22" to "2026"))
        assertEquals(3, IdeeStaff.mod(st, "2026", { 40 }).rischio)
        assertEquals(0, IdeeStaff.mod(st, "2027", { 40 }).rischio)
    }

    @Test fun eventiECodifica() {
        val e = (1..200).mapNotNull { IdeeStaff.estraiEvento(IdeeStaff.Ruolo.MARKETING, emptySet(), false, Random(it)) }
        assertTrue(e.isNotEmpty())
        assertTrue(e.filter { it.first == "M26" }.all { it.second != null })
        val m = mapOf(IdeeStaff.Ruolo.FISIO to ("F24" to null), IdeeStaff.Ruolo.MARKETING to ("M26" to "Salumificio Ciccio"))
        assertEquals(m, IdeeStaff.decodeEventi(IdeeStaff.encodeEventi(m)))
        assertTrue((1..200).mapNotNull { IdeeStaff.estraiEvento(IdeeStaff.Ruolo.FISIO, emptySet(), false, Random(it)) }.none {
            IdeeStaff.trova(it.first)!!.serveInfortunato })
    }

    @Test fun infortuniSoloPerLaTuaSquadra() {
        IdeeStaff.squadra = 7; IdeeStaff.attuale = IdeeStaff.Mod(rischio = 20)
        assertEquals(0.8, IdeeStaff.fattoreInfortuni(7), 1e-9)
        assertEquals(1.0, IdeeStaff.fattoreInfortuni(8), 1e-9)
        IdeeStaff.squadra = -1; IdeeStaff.attuale = IdeeStaff.Mod()
    }

    @Test fun schedeInfo() {
        assertEquals(100, IdeeStaff.mappaTifosi("Varese", listOf("Como", "Lecco", "Monza", "Pro Patria", "Legnano"), 50, 3).sumOf { it.second })
        assertEquals(5, IdeeStaff.zone(80, 1).size)
        assertNotNull(IdeeStaff.regole(5, 92, 0, 75, 20, true, true, true).size.takeIf { it == 4 })
    }
}
