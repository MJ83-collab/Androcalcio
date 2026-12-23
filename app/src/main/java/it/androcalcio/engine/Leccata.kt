package it.androcalcio.engine

import kotlin.random.Random

/** Biagio lecca lo schermo (23/12 sera): tempi del finale della scenetta dopo l'intro. Figure da strumenti/partita_3d/leccata.py. */
object Leccata {
    const val COLONNE = 6
    const val FIGURE = 30
    const val AL_SECONDO = 12f
    /** Secondi: la lingua tocca il vetro, il finale è finito (la bava resta un attimo e svanisce). */
    const val TOCCO = 1.05f
    const val DURATA = 3.6f

    fun figura(t: Float): Int = (t * AL_SECONDO).toInt().coerceIn(0, FIGURE - 1)
    fun visibile(t: Float): Float = ((DURATA - t) / 0.7f).coerceIn(0f, 1f)

    /** Indice in [BiagioScenette.TUTTE], diverso da [ultima]. */
    fun scegli(ultima: Int, r: Random): Int {
        val n = BiagioScenette.TUTTE.size
        val k = r.nextInt(n - (if (ultima in 0 until n) 1 else 0))
        return if (ultima in 0 until n && k >= ultima) k + 1 else k
    }
}
