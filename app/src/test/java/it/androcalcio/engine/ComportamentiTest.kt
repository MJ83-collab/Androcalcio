package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.hypot

class ComportamentiTest {
    private val rep = Cervello.reparti(listOf(4, 3, 3)) + Cervello.reparti(listOf(4, 3, 3))

    private fun campo(): Pair<FloatArray, FloatArray> {
        val x = FloatArray(22); val y = FloatArray(22)
        Formation.F433.coords().forEachIndexed { i, (d, w) -> x[i] = d; y[i] = w; x[11 + i] = 1f - d; y[11 + i] = w }
        return x to y
    }

    /** Cervello e poi Comportamenti, come nel campo. */
    private fun gioca(bx: Float, by: Float, spinta: Float, az: Comportamenti.Azione,
                      res: FloatArray? = null, tc: Cervello.Tattica = Cervello.Tattica.NORMALE,
                      to: Cervello.Tattica = Cervello.Tattica.NORMALE): Pair<FloatArray, FloatArray> {
        val (x, y) = campo()
        val px = x.copyOf(); val py = y.copyOf()
        Cervello.applica(x, y, rep, bx, by, spinta, tatCasa = tc, tatOspiti = to)
        Comportamenti.applica(x, y, px, py, rep, bx, by, spinta, az, res, tc, to)
        return x to y
    }

    /** Un ciclo senza difensore distratto per entrambe le squadre. */
    private val cicloTranquillo = (0..200).first {
        Comportamenti.distratto(it, true, rep) < 0 && Comportamenti.distratto(it, false, rep) < 0 && it % 4 == 0
    }

    @Test fun fiatoCalaNelFinale() {
        assertEquals(1f, Comportamenti.fiato(30, 0.5f), 1e-4f)
        assertTrue(Comportamenti.fiato(90, 0.5f) < Comportamenti.fiato(70, 0.5f))
        assertTrue(Comportamenti.fiato(90, 0.9f) > Comportamenti.fiato(90, 0.1f))
        assertTrue(Comportamenti.fiato(90, 0f) >= 0.64f)
    }

    @Test fun distrattoUnaVoltaSuQuattro() {
        val n = (0 until 3000 step 3).count { Comportamenti.distratto(it, true, rep) >= 0 }
        assertTrue("circa 1 su 4: $n su 1000", n in 170..330)
        for (c in 0 until 300) {
            val d = Comportamenti.distratto(c, false, rep)
            assertTrue(d == -1 || rep[d] == Cervello.DIF && d in 11..21)
            assertEquals(d, Comportamenti.distratto(c, false, rep))   // sempre lo stesso per lo stesso ciclo
        }
    }

    @Test fun restanoInCampo() {
        for (sp in listOf(-1f, 0f, 1f)) for (bx in listOf(0.1f, 0.5f, 0.9f)) {
            val (x, y) = gioca(bx, 0.3f, sp, Comportamenti.Azione(possessore = if (sp >= 0f) 9 else 19, minuto = 88, ciclo = 7))
            for (i in 0 until 22) assertTrue(x[i] in 0.03f..0.97f && y[i] in 0.03f..0.97f && !x[i].isNaN() && !y[i].isNaN())
        }
    }

    @Test fun lineaSaleSulPassaggioIndietro() {
        // gli ospiti attaccano verso x = 0 e passano all'indietro: la difesa di casa sale
        val fermo = gioca(0.35f, 0.5f, -1f, Comportamenti.Azione(possessore = 17, ciclo = cicloTranquillo))
        val indietro = gioca(0.35f, 0.5f, -1f, Comportamenti.Azione(ricevente = 15, miraX = 0.5f, passaggioIndietro = true, ciclo = cicloTranquillo))
        assertTrue((1..4).map { indietro.first[it] }.average() > (1..4).map { fermo.first[it] }.average())
    }

    @Test fun lineaScappaSuPallaLibera() {
        val fermo = gioca(0.4f, 0.5f, -1f, Comportamenti.Azione(possessore = 17, ciclo = cicloTranquillo))
        val libera = gioca(0.4f, 0.5f, -1f, Comportamenti.Azione(pallaLibera = true, ciclo = cicloTranquillo))
        assertTrue((1..4).map { libera.first[it] }.average() < (1..4).map { fermo.first[it] }.average())
    }

    @Test fun distrattoTieneInGioco() {
        val c = (0..400).first { Comportamenti.distratto(it, true, rep) >= 0 }
        val d = Comportamenti.distratto(c, true, rep)
        val (x, _) = gioca(0.35f, 0.5f, -1f, Comportamenti.Azione(possessore = 17, ciclo = c))
        val altri = (1..4).filter { it != d }.map { x[it] }.average().toFloat()
        assertTrue("il distratto resta più vicino alla sua porta", x[d] < altri - 0.01f)
    }

    @Test fun puntePrimaAspettanoPoiScattano() {
        // la casa attacca verso destra: finché non parte il passaggio nessuna punta oltre l'ultimo difensore
        val (x, _) = gioca(0.6f, 0.5f, 1f, Comportamenti.Azione(possessore = 6, ciclo = cicloTranquillo))
        val ultimo = (12..21).maxOf { x[it] }
        for (i in 8..10) assertTrue("punta $i in fuorigioco", x[i] <= ultimo + 0.003f)
        // passaggio in avanti partito (verso la punta 10): le altre scattano alle spalle
        val (x2, _) = gioca(0.6f, 0.5f, 1f, Comportamenti.Azione(ricevente = 10, miraX = 0.85f, ciclo = cicloTranquillo))
        val ultimo2 = (12..21).maxOf { x2[it] }
        assertTrue((8..9).any { x2[it] > ultimo2 })
    }

    @Test fun unaPuntaVieneIncontro() {
        val (x, _) = gioca(0.55f, 0.5f, 1f, Comportamenti.Azione(possessore = 6, ciclo = cicloTranquillo))
        val punte = (8..10).map { x[it] }.sorted()
        assertTrue("una viene incontro, l'altra resta alta", punte.last() - punte.first() > 0.04f)
    }

    @Test fun ilTerzinoLontanoStringe() {
        // palla agli ospiti sulla fascia alta (y piccola): il terzino di casa dall'altra parte (y grande) stringe
        val (x0, y0) = campo()
        val terzino = (1..4).maxByOrNull { y0[it] }!!
        val px = x0.copyOf(); val py = y0.copyOf()
        val x = x0.copyOf(); val y = y0.copyOf()
        Cervello.applica(x, y, rep, 0.3f, 0.12f, -1f)
        val primaDi = y[terzino]
        Comportamenti.applica(x, y, px, py, rep, 0.3f, 0.12f, -1f, Comportamenti.Azione(possessore = 19, ciclo = cicloTranquillo))
        assertTrue(y[terzino] < primaDi)
    }

    @Test fun ilMedianoChiudeIlBuco() {
        // palla vicinissima a un difensore centrale di casa: esce lui, il mediano scende verso il suo posto
        val (x0, y0) = campo()
        val centrale = (1..4).minByOrNull { abs(y0[it] - 0.45f) }!!
        val bx = x0[centrale] + 0.01f; val by = y0[centrale]
        val px = x0.copyOf(); val py = y0.copyOf()
        val x = x0.copyOf(); val y = y0.copyOf()
        Cervello.applica(x, y, rep, bx, by, -1f)
        val mediano = (5..7).minByOrNull { px[it] }!!
        val prima = hypot(x[mediano] - px[centrale], y[mediano] - py[centrale])
        Comportamenti.applica(x, y, px, py, rep, bx, by, -1f, Comportamenti.Azione(possessore = 20, ciclo = cicloTranquillo))
        assertTrue(hypot(x[mediano] - px[centrale], y[mediano] - py[centrale]) < prima)
    }

    @Test fun pressingAltoChiudePiuLineeEDCalaConLaStanchezza() {
        fun vicinanza(tat: Cervello.Tattica, minuto: Int, re: Float): Float {
            val (x, y) = gioca(0.6f, 0.5f, -1f, Comportamenti.Azione(possessore = 19, minuto = minuto, ciclo = cicloTranquillo),
                FloatArray(22) { re }, tc = tat)
            // distanza media dalla palla dei tre giocatori di casa più vicini
            return (1..10).map { hypot(x[it] - 0.6f, y[it] - 0.5f) }.sorted().take(3).average().toFloat()
        }
        val alto = Cervello.Tattica(pressing = 1f)
        assertTrue(vicinanza(alto, 20, 0.5f) < vicinanza(Cervello.Tattica(pressing = -1f), 20, 0.5f))
        assertTrue(vicinanza(alto, 20, 0.2f) < vicinanza(alto, 90, 0.2f))
    }

    @Test fun arbitroInDiagonaleA15_20Metri() {
        // metà destra (guardalinee a y ≈ 1): l'arbitro sta dalla parte di y piccola; metà sinistra il contrario
        val (rx, ry) = Arbitri.miraDiagonale(0.8f, 0.5f, true)
        assertTrue(ry < 0.5f)
        val (lx, ly) = Arbitri.miraDiagonale(0.2f, 0.5f, false)
        assertTrue(ly > 0.5f)
        for ((bx, by) in listOf(0.5f to 0.5f, 0.3f to 0.4f, 0.7f to 0.6f)) {
            val (ax, ay) = Arbitri.miraDiagonale(bx, by, true)
            val d = hypot((ax - bx) * 105f, (ay - by) * 68f)
            assertTrue("distanza $d", d in 14.5f..20.5f)
        }
        assertTrue(rx < 0.8f && lx > 0.2f)   // dietro l'azione
    }

    @Test fun arbitroFuoriDalleLineeDiPassaggio() {
        val libero = Arbitri.miraDiagonale(0.5f, 0.5f, true)
        // un compagno proprio oltre l'arbitro: la linea di passaggio gli passa sopra
        val c = (0.5f + (libero.first - 0.5f) * 2f) to (0.5f + (libero.second - 0.5f) * 2f)
        val (ax, ay) = Arbitri.miraDiagonale(0.5f, 0.5f, true, listOf(c))
        val vx = (c.first - 0.5f) * 105f; val vy = (c.second - 0.5f) * 68f
        val qx = (ax - 0.5f) * 105f; val qy = (ay - 0.5f) * 68f
        val t = ((qx * vx + qy * vy) / (vx * vx + vy * vy)).coerceIn(0f, 1f)
        assertTrue(hypot(qx - vx * t, qy - vy * t) >= 3.9f)
    }

    @Test fun guardalineeCorronoAVelocitaVera() {
        val dopo = Arbitri.corsaGuardalinee(0.6f, 0.9f, 0.1f)
        assertTrue((dopo - 0.6f) * 105f <= 0.651f)       // al massimo 6,5 m/s
        var g = 0.6f
        repeat(160) { g = Arbitri.corsaGuardalinee(g, 0.9f, 0.05f) }   // 8 s: ci arriva
        assertEquals(0.9f, g, 0.002f)
    }
}
