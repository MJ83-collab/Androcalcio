package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PiazzatiPersonaliTest {
    private fun p(id: Long, role: String = "A", qu: Int = 60, fi: Int = 60, pa: Int = 60, ti: Int = 60, nome: String = "G$id") =
        Player(id = id, teamId = 1, name = nome, role = role, age = 27, overall = 70, morale = 70, salary = 1L, nationality = "Italia",
            qu = qu, fi = fi, pa = pa, ti = ti)

    @Test fun codificaEDecodifica() {
        val x = PiazzatiPersonali.Piano(PiazzatiPersonali.Angolo.SECONDO_PALO, 42L, PiazzatiPersonali.Punizione.CROSS)
        assertEquals(x, PiazzatiPersonali.Piano.decodifica(x.codifica()))
        assertEquals(null, PiazzatiPersonali.Piano.decodifica(null))
    }

    @Test fun riferimentoAutomaticoEScelto() {
        val xi = listOf(p(1, "P"), p(2, qu = 90, fi = 90), p(3, qu = 40, fi = 40))
        assertEquals(2L, PiazzatiPersonali.riferimento(PiazzatiPersonali.Piano(), xi, null)!!.id)
        assertEquals(3L, PiazzatiPersonali.riferimento(PiazzatiPersonali.Piano(riferimentoId = 3L), xi, null)!!.id)
        assertEquals(2L, PiazzatiPersonali.riferimento(PiazzatiPersonali.Piano(riferimentoId = 1L), xi, null)!!.id)   // il portiere no
    }

    @Test fun loSchemaAdattoAiutaQuelloSbagliatoNo() {
        val batt = p(9, pa = 80)
        val bravo = p(2, qu = 90, fi = 90); val scarso = p(3, qu = 35, fi = 35)
        val piano = PiazzatiPersonali.Piano(PiazzatiPersonali.Angolo.CENTRO)
        val a = PiazzatiPersonali.fattore(piano, true, batt, bravo)
        val b = PiazzatiPersonali.fattore(piano, true, batt, scarso)
        assertTrue(a > 1.0 && b < a && a <= 1.15 && b >= 0.85)
    }

    @Test fun golAlRiferimentoSulCross() {
        val batt = p(9); val rif = p(2)
        assertEquals(rif, PiazzatiPersonali.marcatore(PiazzatiPersonali.Piano(), true, batt, rif))
        assertEquals(batt, PiazzatiPersonali.marcatore(PiazzatiPersonali.Piano(punizione = PiazzatiPersonali.Punizione.DIRETTA), false, batt, rif))
    }
}
