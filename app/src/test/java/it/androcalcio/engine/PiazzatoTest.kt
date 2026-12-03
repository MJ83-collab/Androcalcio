package it.androcalcio.engine

import org.junit.Assert.*
import org.junit.Test

class PiazzatoTest {
    private fun ev(t: EventType, testo: String) = MatchEvent(30, t, true, testo, 0.5f, 0.5f)

    @Test fun riconoscePiazzati() {
        assertEquals(Piazzato.Tipo.RIGORE, Piazzato.piano(ev(EventType.GOAL, "Rigore! Gol di Rossi"))!!.tipo)
        assertEquals(Piazzato.Tipo.PUNIZIONE, Piazzato.piano(ev(EventType.MISS, "Punizione di Rossi, fuori"))!!.tipo)
        assertNull(Piazzato.piano(ev(EventType.GOAL, "Gol di Rossi")))
    }

    @Test fun esitiGiusti() {
        assertEquals(Piazzato.Esito.GOL, Piazzato.piano(ev(EventType.GOAL, "Gol su punizione"))!!.esito)
        assertEquals(Piazzato.Esito.PARATO, Piazzato.piano(ev(EventType.SAVE, "Rigore parato"))!!.esito)
        assertEquals(Piazzato.Esito.FUORI, Piazzato.piano(ev(EventType.MISS, "Rigore sbagliato"))!!.esito)
        assertEquals(Piazzato.Esito.PALO, Piazzato.piano(ev(EventType.MISS, "Punizione, palo!"))!!.esito)
    }

    @Test fun pallonePartitoDalDischettoEFinisceDoveDeve() {
        for (i in 0 until 40) {
            val p = Piazzato.piano(ev(EventType.GOAL, "Rigore $i"))!!
            assertEquals(Triple(0f, 0f, 0f), Piazzato.palla(p, 0.1f))
            val fine = Piazzato.palla(p, 1f)
            assertTrue("dentro la porta ${fine}", Math.abs(fine.first) < 1f && fine.second in 0f..1f && fine.third >= 1f)
        }
        val fuori = Piazzato.piano(ev(EventType.MISS, "Rigore sbagliato"))!!
        val f = Piazzato.palla(fuori, 1f)
        assertTrue(Math.abs(f.first) > 1f || f.second > 1f)
    }

    @Test fun barrieraSoloSullePunizioni() {
        assertEquals(0, Piazzato.piano(ev(EventType.GOAL, "Rigore"))!!.muro)
        assertTrue(Piazzato.piano(ev(EventType.GOAL, "Gol su punizione"))!!.muro in 3..5)
    }
}
