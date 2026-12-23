package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SceneTest {
    private fun e(t: EventType, testo: String, min: Int = 10) = MatchEvent(min, t, true, testo, 0.5f, 0.5f)

    @Test
    fun scenePerOgniEvento() {
        assertEquals(Scene.Tipo.GOL, Scene.da(e(EventType.GOAL, "Gol! Rossi"))!!.tipo)
        assertEquals(Scene.Tipo.GOL_RIGORE, Scene.da(e(EventType.GOAL, "Gol su Rigore! Rossi (ROM)"))!!.tipo)
        assertEquals(Scene.Tipo.GOL_PUNIZIONE, Scene.da(e(EventType.GOAL, "Gol su Punizione! Rossi"))!!.tipo)
        assertEquals(Scene.Tipo.GOL_ANGOLO, Scene.da(e(EventType.GOAL, "Gol su Calcio d'angolo! Rossi"))!!.tipo)
        assertEquals(Scene.Tipo.RIGORE_PARATO, Scene.da(e(EventType.SAVE, "Rigore di Rossi, para il portiere"))!!.tipo)
        assertEquals(Scene.Tipo.RIGORE_SBAGLIATO, Scene.da(e(EventType.MISS, "Rigore di Rossi, fuori"))!!.tipo)
        assertEquals(Scene.Tipo.PUNIZIONE, Scene.da(e(EventType.MISS, "Punizione di Rossi, fuori"))!!.tipo)
        assertEquals(Scene.Tipo.ANGOLO, Scene.da(e(EventType.SAVE, "Calcio d'angolo di Rossi, para il portiere"))!!.tipo)
        assertEquals(1, Scene.da(e(EventType.YELLOW, "Ammonito Rossi (ROM)"))!!.cartellino)
        assertEquals(2, Scene.da(e(EventType.RED, "Espulso Rossi (ROM): fallo"))!!.cartellino)
        assertEquals(Scene.Tipo.INFORTUNIO, Scene.da(e(EventType.INJURY, "Infortunio per Rossi"))!!.tipo)
        assertNull(Scene.da(e(EventType.SAVE, "Para il portiere su tiro di Rossi")))
        assertNull(Scene.da(e(EventType.COMMENTO, "Bel passaggio")))
        assertNull(Scene.da(e(EventType.SUB, "Cambio")))
    }

    @Test
    fun varEcartelloRecupero() {
        val ann = Scene.da(e(EventType.VAR, "Gol annullato dall'arbitro: Rossi (ROM) era in posizione irregolare"))!!
        assertEquals(Scene.Tipo.GOL_ANNULLATO, ann.tipo); assertTrue(ann.scenaVar)
        assertEquals(Scene.Tipo.GOL_VALIDO, Scene.da(e(EventType.VAR, "VAR: l'arbitro aveva annullato, ma il gol di Rossi è valido!"))!!.tipo)
        assertEquals(Scene.Tipo.VAR, Scene.da(e(EventType.VAR, "Controllo in corso"))!!.tipo)
        val r = Scene.da(e(EventType.COMMENTO, "Recupero: 4 minuti", 90))!!
        assertEquals(4, r.minutiRecupero); assertEquals("RECUPERO +4", r.titolo); assertFalse(r.maggiore)
    }

    @Test
    fun scegliDaPriorita() {
        val gol = e(EventType.GOAL, "Gol! Rossi", 30)
        val giallo = e(EventType.YELLOW, "Ammonito Bianchi", 30)
        val v = e(EventType.VAR, "Controllo in corso", 30)
        assertEquals(gol, Scene.scegli(listOf(giallo, gol), null)!!.first)          // la maggiore batte la minore
        assertEquals(v, Scene.scegli(listOf(gol, v, giallo), null)!!.first)          // la VAR batte tutto
        assertEquals(giallo, Scene.scegli(listOf(giallo), null)!!.first)
    }

    @Test
    fun minoriRadeMaMaiLeMaggiori() {
        val giallo = e(EventType.YELLOW, "Ammonito Bianchi", 30)
        assertNull(Scene.scegli(listOf(giallo), 25))                                 // 5 minuti dall'ultima: troppo presto
        assertEquals(giallo, Scene.scegli(listOf(giallo), 20)!!.first)               // 10 minuti: va bene
        assertEquals(giallo, Scene.scegli(listOf(giallo), 80)!!.first)               // altra partita (minuto più basso): va bene
        assertTrue(Scene.scegli(listOf(e(EventType.GOAL, "Gol!", 31)), 30) != null)  // la maggiore passa sempre
        assertTrue(Scene.scegli(listOf(e(EventType.COMMENTO, "Recupero: 3 minuti", 90)), 88) != null)
    }

    @Test
    fun scenaPerOgniCambioDiTempo() {
        Meteo.Tempo.values().forEach { t ->
            val s = Scene.da(e(EventType.COMMENTO, Meteo.testoCambio(Meteo.Cambio(50, t, Meteo.Campo.BUONO))))!!
            assertEquals(Scene.Tipo.METEO, s.tipo)
            assertEquals(t.icona, s.icona)
        }
        val pioggia = e(EventType.COMMENTO, "Meteo: comincia a piovere, il campo si appesantisce", 50)
        val giallo = e(EventType.YELLOW, "Ammonito Bianchi", 50)
        assertEquals(pioggia, Scene.scegli(listOf(pioggia, giallo), 45)!!.first)
    }
}
