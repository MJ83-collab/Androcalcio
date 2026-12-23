package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

/** Lavoro 111: gli stop si contano in giorni veri di calendario. */
class InfortuniGiorniTest {
    private fun g(id: Long = 1, inf: Int = 0, tipo: String = "", teamId: Long = 1) = Player(id = id, teamId = teamId,
        name = "P$id", role = "C", age = 26, overall = 70, morale = 50, salary = 1, nationality = "Italia",
        injuredRounds = inf, infortunio = tipo)

    @Test fun durateInGiorni() {
        val rng = Random(7)
        repeat(2000) {
            for (t in Infortuni.Tipo.values()) {
                val d = Infortuni.durata(t, rng)
                if (t.malattia) assertTrue("${t.name} $d", d in 2..6)
                else assertTrue("${t.name} $d", d in (t.min * 7 - 2).coerceAtLeast(1)..t.max * 7 + 2)
            }
        }
        val p = Infortuni.inPartita(g(), rng)
        assertEquals(p.injuredRounds, Infortuni.info(p)!!.durata)
    }

    @Test fun scalaGiorni() {
        val p = g(inf = 10, tipo = "STI:14")
        assertEquals(7, Infortuni.scala(p, 3, Random(1)).injuredRounds)
        val sano = Infortuni.scala(p, 12, Random(1))
        assertEquals(0, sano.injuredRounds); assertEquals("", sano.infortunio)
        assertSame(p, Infortuni.scala(p, 0, Random(1)))
        // con le strutture del fisio (extra 100%) guarisce un giorno in più al giorno, solo oltre le 2 settimane
        assertEquals(20, Infortuni.scala(g(inf = 30, tipo = "MEN:56"), 5, Random(1), 100).injuredRounds)
        assertEquals(7, Infortuni.scala(g(inf = 10, tipo = "STI:14"), 3, Random(1), 100).injuredRounds)
    }

    @Test fun conversioneSalvataggiVecchi() {
        val v = Infortuni.inGiorni(g(inf = 3, tipo = "CAV:4"))
        assertEquals(21, v.injuredRounds); assertEquals("CAV:28", v.infortunio)
        assertEquals(14, Infortuni.inGiorni(g(inf = 2)).injuredRounds)       // tipo sconosciuto
        assertEquals(0, Infortuni.inGiorni(g()).injuredRounds)
    }

    @Test fun giorniDaUltimaVolta() {
        val m = HashMap<Long, Long>()
        assertEquals(7, Infortuni.giorniDa(m, 5, 1000))         // mai visto: una settimana
        assertEquals(3, Infortuni.giorniDa(m, 5, 1003))          // coppa a metà settimana
        assertEquals(0, Infortuni.giorniDa(m, 5, 1003))          // stesso giorno: niente
        assertEquals(0, Infortuni.giorniDa(m, 5, 1001))          // poco prima: niente, il segno resta
        assertEquals(1003L, m[5])
        assertEquals(0, Infortuni.giorniDa(m, 5, 500))           // nuova carriera più indietro: riparte da lì
        assertEquals(500L, m[5])
        assertEquals(Infortuni.MAX_SALTO, Infortuni.giorniDa(m, 5, 5000))
        assertEquals(m, Infortuni.leggiUltimo(Infortuni.scriviUltimo(m)))
        assertTrue(Infortuni.leggiUltimo("x;3:;:4").isEmpty())
    }

    @Test fun faseLeggeraUltimiTreGiorni() {
        assertTrue(Infortuni.leggero(g(inf = 3, tipo = "STI:16")))
        assertFalse(Infortuni.leggero(g(inf = 4, tipo = "STI:16")))
        assertFalse(Infortuni.leggero(g(inf = 2, tipo = "BOT:7")))
        assertEquals("1 giorno", Infortuni.testoGiorni(1)); assertEquals("5 giorni", Infortuni.testoGiorni(5))
    }

    /**
     * Più stagioni di fila: le altre squadre scalano 7 giorni a giornata (e 3-4 con le coppe), la tua uno al giorno.
     * Nessuno resta fermo per sempre, nessuno stop negativo, e i due modi danno numeri simili.
     */
    @Test fun piuStagioniDiFila() {
        val n = Staffing.NEUTRAL
        val cura = Staffing.Cura(n, n, n, n, emptyMap())
        fun stagioni(perGiorno: Boolean, seed: Int): Pair<Int, Int> {
            val rng = Random(seed)
            var rosa = (1L..24L).map { g(id = it) }
            var giorniFermi = 0; var infortuni = 0
            repeat(3 * 38) {
                if (perGiorno) rosa = (1..7).fold(rosa) { acc, _ -> acc.map { Infortuni.scala(it, 1, rng) } }
                val giocano = rosa.filter { it.injuredRounds == 0 }.take(11).map { it.id }.toSet()
                val prima = rosa.associate { it.id to it.injuredRounds }
                // tua squadra: i 7 giorni passano uno alla volta prima della partita (che scala 0); le altre: 7 dentro la partita
                rosa = Medical.afterMatch(rosa, giocano, cura, rng, giorni = if (perGiorno) 0 else 7)
                infortuni += rosa.count { (prima[it.id] ?: 0) == 0 && it.injuredRounds > 0 }
                rosa.forEach { assertTrue(it.injuredRounds >= 0); if (it.injuredRounds == 0) assertEquals("", it.infortunio) }
                giorniFermi += rosa.sumOf { it.injuredRounds }
            }
            // fine: tre mesi di pausa senza partite, tutti guariscono (crociato al massimo 212 giorni... dopo 400 sì)
            val dopo = rosa.map { Infortuni.scala(it, Infortuni.MAX_SALTO, rng) }
            assertTrue(dopo.all { it.injuredRounds == 0 })
            return infortuni to giorniFermi
        }
        val (infA, fermiA) = (1..6).map { stagioni(false, it) }.fold(0 to 0) { a, b -> (a.first + b.first) to (a.second + b.second) }
        val (infB, fermiB) = (1..6).map { stagioni(true, it) }.fold(0 to 0) { a, b -> (a.first + b.first) to (a.second + b.second) }
        assertTrue("infortuni $infA", infA > 20)
        assertTrue("infortuni $infB", infB > 20)
        // giorni di stop totali: stesso ordine di grandezza nei due modi
        val rapporto = fermiA.toDouble() / fermiB.coerceAtLeast(1)
        assertTrue("rapporto $rapporto ($fermiA / $fermiB)", rapporto in 0.6..1.6)
    }
}
