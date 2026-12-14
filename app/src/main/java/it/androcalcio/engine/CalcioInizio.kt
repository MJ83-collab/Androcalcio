package it.androcalcio.engine

/**
 * Lavoro 100: dopo il gol tutti tornano nella propria metà, in formazione; poi batte chi ha subito.
 * Coordinate del campo 0..1: x = lunghezza (casa difende x = 0), y = larghezza.
 */
object CalcioInizio {
    const val TESTO = "CALCIO D'INIZIO"
    /** Cerchio di centrocampo (9,15 m) in coordinate del campo 105 × 68. */
    private const val RAGGIO_X = 9.15f / 105f
    private const val RAGGIO_Y = 9.15f / 68f

    /**
     * Posti dei 22 per il calcio d'inizio. [casa] e [ospiti] sono le coordinate della formazione
     * (profondità dalla propria porta 0..0,5 e larghezza), portiere per primo, come Formation.coords().
     */
    fun schieramento(casa: List<Pair<Float, Float>>, ospiti: List<Pair<Float, Float>>, batteCasa: Boolean): List<Pair<Float, Float>> {
        fun squadra(c: List<Pair<Float, Float>>, perCasa: Boolean): List<Pair<Float, Float>> {
            val s = if (perCasa) 1f else -1f            // verso dove attacca
            val metaPropria = { d: Float -> if (perCasa) d else 1f - d }
            val posti = c.take(11).map { (d, w) -> metaPropria(d.coerceIn(0.02f, 0.46f)) to w }.toMutableList()
            if (perCasa == batteCasa) {
                // i due più avanti vanno sul pallone: uno lo batte, l'altro gli sta accanto
                val avanti = (1 until posti.size).sortedWith(compareByDescending<Int> { c[it].first }.thenBy { kotlin.math.abs(c[it].second - 0.5f) })
                avanti.getOrNull(0)?.let { posti[it] = (0.5f - s * 0.012f) to 0.5f }
                avanti.getOrNull(1)?.let { posti[it] = (0.5f - s * 0.035f) to (if (c[it].second >= 0.5f) 0.60f else 0.40f) }
            } else {
                // chi non batte resta fuori dal cerchio di centrocampo
                for (i in posti.indices) {
                    val (x, y) = posti[i]
                    val dx = (x - 0.5f) / RAGGIO_X; val dy = (y - 0.5f) / RAGGIO_Y
                    if (dx * dx + dy * dy < 1.1f) posti[i] = (0.5f - s * (RAGGIO_X + 0.01f)) to y
                }
            }
            return posti
        }
        return squadra(casa, true) + squadra(ospiti, false)
    }
}
