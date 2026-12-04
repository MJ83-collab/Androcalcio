package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.hypot

class CervelloTest {
    private val rep = Cervello.reparti(listOf(4, 3, 3)) + Cervello.reparti(listOf(4, 3, 3))

    /** Due squadre 4-3-3 messe in campo con i posti del modulo (casa a sinistra, ospiti a destra). */
    private fun campo(): Pair<FloatArray, FloatArray> {
        val x = FloatArray(22); val y = FloatArray(22)
        val coords = Formation.F433.coords()
        coords.forEachIndexed { i, (d, w) -> x[i] = d; y[i] = w; x[11 + i] = 1f - d; y[11 + i] = w }
        return x to y
    }

    @Test
    fun repartiDelModulo() {
        val r = Cervello.reparti(listOf(4, 3, 3))
        assertEquals(Cervello.POR, r[0]); assertEquals(Cervello.DIF, r[1]); assertEquals(Cervello.DIF, r[4])
        assertEquals(Cervello.CEN, r[5]); assertEquals(Cervello.ATT, r[10])
    }

    @Test
    fun resteNelCampoSenzaNumeriStrani() {
        val (x, y) = campo()
        Cervello.applica(x, y, rep, 0.8f, 0.2f, 1f)
        for (i in 0 until 22) assertTrue(x[i] in 0.03f..0.97f && y[i] in 0.03f..0.97f && !x[i].isNaN() && !y[i].isNaN())
    }

    @Test
    fun chiDifendeVaSulPortatore() {
        val (x, y) = campo()
        val px = 0.30f; val py = 0.30f           // palla in mano agli ospiti, vicino alla difesa di casa
        val prima = (1..10).minOf { hypot(x[it] - px, y[it] - py) }
        Cervello.applica(x, y, rep, px, py, -1f)
        val dopo = (1..10).minOf { hypot(x[it] - px, y[it] - py) }
        assertTrue("il pressing avvicina qualcuno alla palla", dopo < prima)
    }

    @Test
    fun attaccantiNonVannoInFuorigioco() {
        val (x, y) = campo()
        val ultimo = (12..21).maxOf { x[it] }      // ultimo difensore ospite (porta a destra): il più avanzato verso destra tra i 10
        Cervello.applica(x, y, rep, 0.6f, 0.5f, 1f)
        for (i in 8..10) if (i != 0) assertTrue("attaccante oltre la linea", x[i] <= ultimo + 0.03f)
    }

    @Test
    fun portiereTraPallaEPorta() {
        val (x, y) = campo()
        Cervello.applica(x, y, rep, 0.15f, 0.8f, -1f)
        assertTrue(x[0] < 0.15f)                   // resta vicino alla porta quando la palla è nell'area
        assertTrue(y[0] > 0.5f)                    // si sposta dal lato della palla
        Cervello.applica(x, y, rep, 0.9f, 0.5f, 1f)
        assertTrue(x[0] > 0.05f)                   // con la palla lontana esce un po'
    }

    @Test
    fun nessunoSovrapposto() {
        val (x, y) = campo()
        Cervello.applica(x, y, rep, 0.5f, 0.5f, 0f)
        var minD = 9f
        for (a in 0 until 22) for (b in a + 1 until 22) minD = minOf(minD, hypot(x[a] - x[b], (y[a] - y[b]) * 0.7f))
        assertTrue(minD > 0.015f)
    }

    @Test fun lineaAltaTieneLaDifesaPiuSu() {
        fun difesaCasa(linea: Float): Float {
            val x = FloatArray(22) { if (it < 11) 0.3f else 0.6f }; val y = FloatArray(22) { 0.2f + (it % 11) * 0.06f }
            val rep = IntArray(22) { when (it % 11) { 0 -> 0; in 1..4 -> 1; in 5..8 -> 2; else -> 3 } }
            Cervello.applica(x, y, rep, 0.7f, 0.5f, -1f, tatCasa = Cervello.Tattica(linea = linea))
            return (1..4).map { x[it] }.average().toFloat()
        }
        assertTrue(difesaCasa(1f) > difesaCasa(-1f))
    }
}

