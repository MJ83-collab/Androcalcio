package it.androcalcio.engine

import kotlin.math.sin

/** Chi è lontano dalla palla non resta piantato: si muove intorno al suo posto (frazioni di campo, pochi metri). */
object Vivacita {
    fun scarto(i: Int, t: Float): Pair<Float, Float> {
        val a = 1.3f + (i * 7 % 11) * 0.09f          // rad/s diversi: nessuno si muove insieme a un altro
        val f = i * 2.4f
        val x = (sin(t * a + f) + 0.4f * sin(t * a * 0.53f + f * 1.7f)) * 2.2f / Falso3D.LUNGHEZZA
        val y = (sin(t * a * 0.81f + f * 0.6f)) * 1.8f / Falso3D.LARGHEZZA
        return x to y
    }
}
