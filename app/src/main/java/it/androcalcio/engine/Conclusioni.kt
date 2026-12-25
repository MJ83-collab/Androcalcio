package it.androcalcio.engine

import kotlin.math.pow

/**
 * Da dove si tira (25/12, Marco: "invece di costruire l'azione tira da centrocampo"). Prima ogni distanza fino a 37 metri era ugualmente
 * probabile e il tiro da fuori partiva dall'ultimo passaggio, a volte a metà campo. Ora quasi tutti i tiri nascono in area o al limite,
 * nessuno oltre i 29 metri, e l'ultimo passaggio arriva vicino al punto del tiro. Il motore decide sempre SE è gol: i risultati non cambiano.
 */
object Conclusioni {
    /** Oltre questa distanza dalla porta (parte del campo, 0,28 = 29 metri) non si tira: si gioca ancora. */
    const val MASSIMA = 0.28f
    private const val MINIMA = 0.055f

    /** Punto del tiro su azione dati due numeri a caso 0..1: distanza dalla porta e posizione in larghezza (vicino alla porta si sta più centrali). */
    fun posto(a: Float, b: Float): Pair<Float, Float> {
        val d = MINIMA + (MASSIMA - MINIMA) * a.pow(1.6f)
        return d to 0.5f + (b - 0.5f) * (0.24f + 0.36f * d / MASSIMA)
    }

    /** Gol da centrocampo (25/12, Marco: raro, solo col portiere fuori dai pali): un gol su [RARO] su azione, da 46 a 54 metri. */
    const val RARO = 50
    const val LONTANISSIMO = 0.40f
    /** Dove sta il portiere fuori dai pali, in parte del campo dalla sua linea (circa 17 metri). */
    const val FUORI_DAI_PALI = 0.16f
    fun daCentrocampo(a: Float, b: Float): Pair<Float, Float> = (0.44f + 0.075f * a) to 0.5f + (b - 0.5f) * 0.4f

    /** Punto di una punizione da tiro: sempre fuori area. */
    fun punizione(a: Float, b: Float): Pair<Float, Float> = (0.175f + 0.10f * a) to 0.5f + (b - 0.5f) * 0.6f

    /** Da distanza dalla porta attaccata a coordinate del campo. */
    fun inCampo(p: Pair<Float, Float>, casa: Boolean): Pair<Float, Float> = (if (casa) 1f - p.first else p.first) to p.second

    /**
     * Tappe intermedie della palla da [sx] al tiro in [fine]. [ys] = altezze a caso (0,15-0,85), una per passaggio. L'ultima tappa è a pochi metri
     * dal tiro; se è larga resta larga solo quando il tiro è in area (è un cross), altrimenti si accentra.
     */
    fun tappe(casa: Boolean, sx: Float, fine: Pair<Float, Float>, ys: List<Float>): List<Pair<Float, Float>> {
        val av = if (casa) 1f else -1f; val d = if (casa) 1f - fine.first else fine.first
        val stacco = 0.05f + 0.05f * ((fine.second * 997f) % 1f)
        val ultima = fine.first - av * stacco
        return ys.mapIndexed { i, y ->
            val x = sx + (ultima - sx) * (i + 1f) / ys.size
            val cross = d <= 0.19f && (y < 0.27f || y > 0.73f)
            x to if (i < ys.lastIndex || cross) y else fine.second + (y - fine.second) * 0.35f
        }
    }
}
