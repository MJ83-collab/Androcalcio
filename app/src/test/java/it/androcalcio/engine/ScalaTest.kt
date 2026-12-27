package it.androcalcio.engine

import it.androcalcio.data.Player
import it.androcalcio.data.RoseFisse
import it.androcalcio.data.Team
import it.androcalcio.data.Youth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class ScalaTest {
    private val rose by lazy {
        val f = listOf("src/main/assets/rose_fisse.csv", "app/src/main/assets/rose_fisse.csv").map { File(it) }.first { it.exists() }
        RoseFisse.fromCsv(f.readText()).mapIndexed { i, r -> r.giocatore.copy(id = i + 1L) }
    }

    @Test fun tuttiQuindiciInMenoTranneIconeEGabriele() {
        for (p in rose) {
            val q = Scala.giocatore(p)
            if (p.name == Scala.GABRIELE) { assertEquals(p, q); continue }
            assertEquals(p.overall - 15, q.overall); assertTrue("${p.potential} ${q.potential}", q.potential in q.overall..maxOf(q.overall, p.potential - 15))
            if (p.ti >= 25) assertEquals(p.ti - 15, q.ti)
            if (p.role != "P") assertEquals(p.gm, q.gm)
        }
        assertTrue(rose.any { it.name == Scala.GABRIELE })
        val v = Icone.TUTTE.first(); val i = Icone.giovane(v, 1, Random(1)); assertEquals(i, Scala.giocatore(i))
    }

    @Test fun leIconeSonoLePiuForti() {
        val normali = rose.map { Scala.giocatore(it) }.filter { it.name != Scala.GABRIELE }
        val migliore = maxOf(normali.maxOf { it.overall }, Scala.TETTO); assertEquals(Scala.TETTO, normali.maxOf { it.overall })
        assertTrue(Icone.TUTTE.all { it.picco > normali.maxOf { p -> p.potential } + 8 })
        val r = Random(4); val adulte = Icone.TUTTE.map { v -> var p = Icone.giovane(v, 1, r); while (p.age < 22) p = Progression.advance(p, r, 60); p.overall }
        println("icone a 22 anni: media ${adulte.average()}, minima ${adulte.minOrNull()}"); assertTrue("$migliore $adulte", adulte.count { it > migliore } > adulte.size * 9 / 10)
    }

    @Test fun gemmeRareComeInFM() {
        val giovani = rose.map { Scala.giocatore(it) }.filter { it.age <= 21 && it.name != Scala.GABRIELE }
        val prima = rose.count { it.age <= 21 && it.potential >= 85 }; val ora = giovani.count { it.potential >= 70 }
        println("giovani: gemme prima $prima, ora $ora su ${giovani.size}"); assertTrue("$ora", ora in 3..25)
        // vivai: una rosa intera per 60 club grandi e 60 piccoli
        fun vivaio(soldi: Long) = (1L..60L).flatMap { t -> Giovanili.iniziale(Team(id = t, name = "S$t", shortName = "S", colorPrimary = 0, colorSecondary = 0, budget = soldi, stadiumCapacity = 1000, ticketPrice = 10, sponsor = ""), "2026", Random(t)) }
        for ((n, l) in listOf("grandi" to vivaio(80_000_000), "piccoli" to vivaio(1_000_000))) {
            println("vivai $n: potenziale medio ${l.map { it.potential }.average()}, massimo ${l.maxOf { it.potential }}, >=67: ${l.count { it.potential >= 67 }} su ${l.size}, livello medio ${l.map { it.overall }.average()}")
            assertTrue(l.count { it.potential >= 67 } < l.size * 3 / 100); assertTrue(l.all { it.potential <= Scala.POT_GEMMA })
        }
    }

    @Test fun vivaioVecchioConvertito() {
        val l = (1L..800L).map { Youth(id = it, teamId = 1, season = "2026", name = "Y$it", role = "C", age = 14, overall = 60, potential = 70 + (it % 23).toInt(), nationality = "Italia") }.map { Scala.ragazzo(it) }
        assertTrue(l.all { it.overall == 45 }); assertTrue(l.count { it.potential >= 67 } in 10..70); assertEquals(Youth(teamId = 1, season = "", name = Scala.GABRIELE, role = "C", age = 10, overall = 40, potential = 96, nationality = "Italia").let { Scala.ragazzo(it) }.potential, 96)
    }

    @Test fun prezziInvariatiPerIGiocatoriNormali() {
        for (l in 40..91) assertEquals(4_000_000.0 * Math.pow(1.2, l - 70.0), Market.valueAt(l - 15), 1.0 + Market.valueAt(l - 15) * 1e-9)
        assertTrue(Market.valueAt(99) in 300e6..900e6); var p = 0.0; for (l in 15..99) { assertTrue(Market.valueAt(l) > p); p = Market.valueAt(l) }
    }

    @Test fun iconaTornaBambina() {
        val v = Icone.TUTTE[5]; val p = Icone.giovane(v, 7, Random(1)).copy(id = 9, age = 15, overall = 70, numero = 10)
        val q = Scala.icona(p, Random(2))!!; assertEquals(10, q.age); assertEquals(9L, q.id); assertEquals(10, q.numero); assertEquals(v.picco, q.potential)
        assertEquals(null, Scala.icona(p.copy(age = 17), Random(1))); assertEquals(null, Scala.icona(p.copy(name = "Altro"), Random(1)))
    }
}
