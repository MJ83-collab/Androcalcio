package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.hypot

class InterpretazioneTest {
    private fun uomo(id: Long, ruolo: String, v: Int) = Player(id = id, teamId = 1, name = "G$id", role = ruolo, age = 25, overall = v, morale = 60, salary = 0, nationality = "Italia",
        ve = v, re = v, ag = v, qu = v, gm = v, en = v, pa = v, dr = v, fi = v, ti = v)
    private fun undici(v: Int) = listOf("P", "D", "D", "D", "D", "C", "C", "C", "C", "A", "A").mapIndexed { i, r -> uomo(i + 1L, r, v) }
    private fun legami(xi: List<Player>, v: Int) = xi.flatMap { a -> xi.filter { it.id > a.id }.map { b -> Intesa.coppia(a.id, b.id) to v } }.toMap()
    private val f = Formation.values().first { it.lines == listOf(4, 4, 2) }
    private fun squadra(s: StileTattico, g: Float) = Interpretazione.Squadra(Interpretazione.idee(s.pianoCompleto(), s.pressing, s.linea, s.ampiezza, s.fasce, s.ritmo, Mentality.EQUILIBRATA,
        s.piano.transizione == Transizione.CONTROPIEDE), FloatArray(11) { g })

    @Test fun bravuraEIntesaContanoDavvero() {
        val s = StileTattico.TIKI_TAKA; val forti = undici(85); val scarsi = undici(55)
        fun p(xi: List<Player>, i: Int) = Interpretazione.percento(s, xi, f, legami(xi, i))
        println("Tiki-Taka: forti affiatati ${p(forti, 90)}, forti estranei ${p(forti, 5)}, scarsi affiatati ${p(scarsi, 90)}, scarsi estranei ${p(scarsi, 5)}")
        assertTrue(p(forti, 90) > p(forti, 5) + 15); assertTrue(p(forti, 90) > p(scarsi, 90) + 15); assertTrue(p(scarsi, 90) > p(scarsi, 5) + 15)
        assertTrue("lo stile facile viene meglio", Interpretazione.percento(StileTattico.EQUILIBRIO, scarsi, f, legami(scarsi, 40)) > p(scarsi, 40))
    }

    @Test fun chiGiocaFuoriPostoFatica() {
        val ala = uomo(1, "A", 80)
        assertTrue(Interpretazione.grado(null, ala, 50, Cervello.DIF) < Interpretazione.grado(null, ala, 50, Cervello.ATT) - 0.12f)
    }

    @Test fun ilRisultatoCambiaPoco() {
        val xi = undici(99); val s = StileTattico.EQUILIBRIO.pianoCompleto()
        assertTrue(Interpretazione.effetto(s, xi, f, legami(xi, 100)) in 1.01..1.02)
        val giu = undici(40); assertTrue(Interpretazione.effetto(s, giu, f, legami(giu, 1)) in 0.98..0.99)
        assertEquals(1.0, Interpretazione.effetto(StileTattico.TABULA_RASA.pianoCompleto(), xi, f, legami(xi, 100)), 0.0)
        assertEquals("amichevole", 1.0, Interpretazione.effetto(s, xi, f, emptyMap()), 0.0)
    }

    /** Media dei passaggi e quota di quelli finiti sulle fasce. */
    private fun giocate(s: Interpretazione.Squadra?, g: Float): FloatArray {
        val r = java.util.Random(5); var m = 0f; var fascia = 0; var avanti = 0f; var porta = 0f; val n = 6000
        repeat(n) { val x = 0.3f + r.nextFloat() * 0.4f; val y = 0.2f + r.nextFloat() * 0.6f; val c = Interpretazione.scelta(r, x, y, true, s, g, false)
            m += hypot((c.miraX - x) * 105f, (c.miraY - y) * 68f); if (abs(c.miraY - 0.5f) > 0.32f) fascia++; avanti += c.miraX - x; porta += c.durata
            assertTrue(c.miraX in 0.10f..0.80f && c.miraY in 0.08f..0.92f) }
        return floatArrayOf(m / n, fascia.toFloat() / n, avanti / n * 105f, porta / n)
    }

    @Test fun ogniStileSiRiconosce() {
        StileTattico.values().forEach { s -> println("%-26s passaggio %4.1f m  fasce %2.0f%%  avanti %4.1f m  palla al piede %.2f s".format(s.nome, *giocate(squadra(s, 0.9f), 0.9f).let { arrayOf(it[0], it[1] * 100, it[2], it[3]) })) }
        val base = giocate(null, 0.5f); val tiki = giocate(squadra(StileTattico.TIKI_TAKA, 1f), 1f); val lunga = giocate(squadra(StileTattico.PALLA_LUNGA, 1f), 1f); val fasce = giocate(squadra(StileTattico.GIOCO_SULLE_FASCE, 1f), 1f)
        assertTrue(tiki[0] < base[0] * 0.8f); assertTrue(lunga[0] > base[0] * 1.3f); assertTrue(lunga[2] > tiki[2] * 2f); assertTrue(fasce[1] > base[1] * 2f)
        // la stessa idea, interpretata male, si riconosce meno
        val male = giocate(squadra(StileTattico.TIKI_TAKA, 0.2f), 0.2f); assertTrue(male[0] > tiki[0] + 1.5f && male[0] < base[0] + 1f)
    }

    private fun campo(): Triple<FloatArray, FloatArray, IntArray> {
        val rep = IntArray(22); Cervello.reparti(f.lines).forEachIndexed { i, v -> rep[i] = v; rep[11 + i] = v }
        val c = f.coords(); return Triple(FloatArray(22) { i -> c[i % 11].first.let { if (i < 11) it + 0.15f else 1f - it } }, FloatArray(22) { i -> c[i % 11].second.let { if (i < 11) it else 1f - it } }, rep)
    }

    @Test fun iMovimentiSeguonoLoStile() {
        fun muovi(s: StileTattico, g: Float, bx: Float, by: Float, sp: Float): Triple<FloatArray, FloatArray, IntArray> { val q = campo(); Interpretazione.applica(q.first, q.second, q.third, bx, by, sp, squadra(s, g), null, 3f); return q }
        val q = campo(); val bx = 0.45f; val by = 0.5f
        fun vicini(c: Triple<FloatArray, FloatArray, IntArray>) = (1..10).map { hypot((c.first[it] - bx) * 105f, (c.second[it] - by) * 68f) }.sorted().drop(1).take(4).average()
        println("vicini alla palla: prima ${vicini(q)}, Tiki-Taka ${vicini(muovi(StileTattico.TIKI_TAKA, 0.95f, bx, by, 1f))}")
        assertTrue("Tiki-Taka: vengono incontro", vicini(muovi(StileTattico.TIKI_TAKA, 0.95f, bx, by, 1f)) < vicini(q) - 1.5)
        val ala = muovi(StileTattico.GIOCO_SULLE_FASCE, 0.95f, 0.5f, 0.8f, 1f); val t = (1..4).maxByOrNull { q.second[it] }!!
        assertTrue("fasce: il terzino sale", ala.first[t] > q.first[t] + 0.07f)
        val bus = muovi(StileTattico.PARCHEGGIA_AUTOBUS, 0.95f, 0.4f, 0.5f, -1f); fun largo(c: Triple<FloatArray, FloatArray, IntArray>) = (1..8).map { abs(c.second[it] - 0.5f) }.average()
        assertTrue("autobus: chiusi", largo(bus) < largo(q) * 0.9)
        // chi interpreta male si sposta meno verso l'idea del mister
        assertTrue(muovi(StileTattico.GIOCO_SULLE_FASCE, 0.2f, 0.5f, 0.8f, 1f).first[t] < ala.first[t] - 0.05f)
        for (s in StileTattico.values()) for (g in listOf(0.1f, 1f)) for (sp in listOf(1f, -1f)) for (b in listOf(0.1f, 0.5f, 0.9f)) { val z = muovi(s, g, b, 0.3f, sp)
            assertTrue((0..21).all { z.first[it] in 0f..1f && z.second[it] in 0f..1f }) }
    }
}
