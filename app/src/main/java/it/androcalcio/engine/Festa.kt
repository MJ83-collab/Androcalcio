package it.androcalcio.engine

import kotlin.math.floor

/** Giro di campo dei campioni (22/12): posizioni della fila e chi alza le braccia. Solo scena. */
object Festa {
    data class Punto(val x: Float, val y: Float)
    private const val X0 = 0.16f; private const val X1 = 0.84f; private const val Y0 = 0.70f; private const val Y1 = 0.90f
    private const val LUNGO = (X1 - X0) * Falso3D.LUNGHEZZA; private const val CORTO = (Y1 - Y0) * Falso3D.LARGHEZZA
    const val PERIMETRO = 2 * (LUNGO + CORTO)
    const val VELOCITA = 4.6f

    /** Il giocatore [i] al secondo [t]: tutti in fila sullo stesso anello, il capitano davanti, con un po' di disordine. */
    fun giro(t: Float, i: Int): Punto {
        val m = 25f + t * VELOCITA - i * 1.9f
        val s = m - floor(m / PERIMETRO) * PERIMETRO
        val (x, y) = when {                                  // sotto la curva da sinistra a destra, poi si torna
            s < LUNGO -> X0 * Falso3D.LUNGHEZZA + s to Y1 * Falso3D.LARGHEZZA
            s < LUNGO + CORTO -> X1 * Falso3D.LUNGHEZZA to Y1 * Falso3D.LARGHEZZA - (s - LUNGO)
            s < 2 * LUNGO + CORTO -> X1 * Falso3D.LUNGHEZZA - (s - LUNGO - CORTO) to Y0 * Falso3D.LARGHEZZA
            else -> X0 * Falso3D.LUNGHEZZA to Y0 * Falso3D.LARGHEZZA + (s - 2 * LUNGO - CORTO)
        }
        return Punto(x / Falso3D.LUNGHEZZA, (y + ((i * 5) % 3 - 1) * 0.8f) / Falso3D.LARGHEZZA)
    }
    fun braccia(t: Float, i: Int): Boolean = i == 0 || ((t / 1.7f).toInt() + i) % 3 != 0
    fun salta(t: Float, i: Int): Boolean = ((t / 2.3f).toInt() + i) % 4 == 0
}
