package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class MacchinariTest {
    @Test fun senzaMacchinariNienteCambia() {
        assertEquals(10, Macchinari.durata(10, emptySet()))
        assertEquals(0, Macchinari.bonusPrato(emptySet()))
    }
    @Test fun cantieriPiuCortiMaAlMassimo40() {
        assertEquals(9, Macchinari.durata(10, setOf("escavatore")))   // 8,5 -> 9
        assertEquals(6, Macchinari.durata(10, Macchinari.TUTTI.map { it.id }.toSet()))
        assertEquals(1, Macchinari.durata(1, Macchinari.TUTTI.map { it.id }.toSet()))
    }
    @Test fun codificaERiletturaCoincidono() {
        val s = setOf("gru", "lampade")
        assertEquals(s, Macchinari.decode(Macchinari.encode(s)))
        assertEquals(2, Macchinari.bonusPrato(s))   // lampade 2, la gru non tocca il prato
    }

    @Test fun leSquadreApronoPiuCantieri() {
        assertEquals(Migliorie.MAX_CANTIERI, Macchinari.maxCantieri(setOf("gru")))
        assertEquals(Migliorie.MAX_CANTIERI + 3, Macchinari.maxCantieri(Macchinari.TUTTI.map { it.id }.toSet()))
        val pieni = Migliorie.TUTTE.take(Migliorie.MAX_CANTIERI).associate { it.id to 2 }
        val yoga = Migliorie.trova("yoga")!!
        org.junit.Assert.assertNotNull(Migliorie.avviabile(yoga, emptySet(), pieni, 99_000_000))
        org.junit.Assert.assertNull(Migliorie.avviabile(yoga, emptySet(), pieni, 99_000_000, Migliorie.MAX_CANTIERI + 1))
    }
}
