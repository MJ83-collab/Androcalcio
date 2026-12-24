package it.androcalcio.engine

import kotlin.math.sin

/** Chi è lontano dalla palla non resta piantato: si muove intorno al suo posto (frazioni di campo, pochi metri), camminando. */
object Vivacita {
    fun scarto(i: Int, t: Float): Pair<Float, Float> {
        // 24/12: prima andava avanti e indietro a 4-5 m/s senza motivo (sembrava galleggiare); ora è un passo da 1 m/s circa
        val a = 0.34f + (i * 7 % 11) * 0.022f          // rad/s diversi: nessuno si muove insieme a un altro
        val f = i * 2.4f
        val x = (sin(t * a + f) + 0.4f * sin(t * a * 0.53f + f * 1.7f)) * 2.2f / Falso3D.LUNGHEZZA
        val y = (sin(t * a * 0.81f + f * 0.6f)) * 1.8f / Falso3D.LARGHEZZA
        return x to y
    }
}
