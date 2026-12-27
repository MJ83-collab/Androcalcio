package it.androcalcio.engine

import it.androcalcio.data.RoseFisse
import it.androcalcio.data.Team
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class IconeTest {
    private fun club(n: Int) = (1L..n).map { Team(id = it, name = "S$it", shortName = "S", colorPrimary = 0, colorSecondary = 0, budget = 0, stadiumCapacity = 1000, ticketPrice = 10, sponsor = "") }

    @Test fun centoIconeCoerenti() {
        assertEquals(132, Icone.TUTTE.size); assertEquals(132, Icone.TUTTE.map { it.nome }.toSet().size)
        val r = Random(3); val chiavi = setOf("ve", "re", "ag", "qu", "gm", "en", "pa", "dr", "fi", "ti", "ri")
        for (v in Icone.TUTTE) {
            assertTrue(v.nome, v.nazione in RoseFisse.codes && v.pos in Attr.POS_NAMES && v.piede in Attr.FOOT_NAMES && v.forti.all { it in chiavi } && v.picco in 85..99)
            val p = Icone.giovane(v, 1, r)
            assertEquals(v.nazione, p.nationality); assertEquals(v.picco, p.potential); assertEquals(v.pos, p.pos); assertEquals(v.piede, p.foot)
            assertTrue("${v.nome} ${p.age} ${p.overall}", p.age == 10 && p.overall in v.picco - 44..v.picco - 40 && p.salary > 0)
        }
        assertTrue(AllStar.DECENNI.flatMap { it.rosa }.none { Icone.di(it.nome) != null })
    }

    @Test fun ognunaInUnaSquadraDiversaESenzaDoppioni() {
        val t = club(200) + AllStar.squadra(AllStar.DECENNI[0]).copy(id = 999)
        val a = Icone.arrivano(t, emptySet(), emptySet(), 132, Random(1))
        assertEquals(132, a.size); assertEquals(132, a.map { it.teamId }.toSet().size); assertTrue(a.none { it.teamId == 999L })
        var viste = emptySet<String>(); var stagioni = 0
        while (viste.size < 130) { val n = Icone.arrivano(t, Icone.decode(Icone.encode(viste)), emptySet(), Icone.PER_STAGIONE, Random(stagioni + 5L)); assertEquals(10, n.size); assertTrue(n.none { it.name in viste }); viste = viste + n.map { it.name }; stagioni++ }
        assertEquals(13, stagioni); assertTrue(Icone.arrivano(t, Icone.TUTTE.map { it.nome }.toSet(), emptySet(), 10, Random(1)).isEmpty())
    }

    @Test fun cresconoVersoIlLoroMassimo() {
        val r = Random(9); val scarti = Icone.TUTTE.map { v -> var p = Icone.giovane(v, 1, r); var m = 0; while (p.age < 28) { p = Progression.advance(p, r, 70); m = maxOf(m, p.overall) }; v.picco - m }
        println("scarto medio dal massimo a 28 anni: ${scarti.average()}"); assertTrue("${scarti.average()}", scarti.average() < 6.0); assertTrue(scarti.all { it >= 0 })
    }
}
