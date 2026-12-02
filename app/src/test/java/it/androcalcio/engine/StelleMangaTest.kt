package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StelleMangaTest {
    private fun p(nome: String, ruolo: String, ov: Int) =
        Player(teamId = 1, name = nome, role = ruolo, age = 27, overall = ov, morale = 60, salary = 1000, nationality = "Giappone")

    private val rosa = listOf(p("a", "P", 55), p("b", "P", 50), p("c", "D", 58), p("d", "C", 57), p("e", "C", 61), p("f", "A", 56), p("g", "A", 59))

    @Test
    fun trasformaIlMiglioreDiOgniRuolo() {
        val r = StelleManga.applica(rosa)
        assertEquals(rosa.size, r.size)
        assertEquals("S. Tetsukabe", r[0].name)   // il portiere migliore (55)
        assertEquals("b", r[1].name)
        assertEquals("K. Mikazuki", r[4].name)    // il centrocampista migliore (61)
        assertEquals("R. Kaminari", r[6].name)    // l'attaccante migliore (59)
        assertEquals(listOf("c", "d", "f"), listOf(r[2].name, r[3].name, r[5].name))
    }

    @Test
    fun giovaniConPotenzialeAltissimo() {
        StelleManga.applica(rosa).filter { StelleManga.di(it.name) != null }.also { assertEquals(3, it.size) }.forEach {
            assertTrue(it.age <= 19); assertTrue(it.potential >= 90); assertTrue(it.overall < 70)
        }
    }

    @Test
    fun descrizioneSoloPerLeStelle() {
        assertNotNull(StelleManga.di("R. Kaminari")); assertNull(StelleManga.di("Mario Rossi"))
        assertEquals(3, StelleManga.ELENCO.map { it.nome }.toSet().size)
    }
}
