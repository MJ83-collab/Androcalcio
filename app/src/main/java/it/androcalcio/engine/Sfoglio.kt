package it.androcalcio.engine

/** Sfogliare le linguette col dito (26/12): solo il conto di quale viene dopo. */
object Sfoglio {
    /** [strada] = di quanto si è mosso il dito (negativo = verso sinistra); sotto [soglia] non cambia niente. */
    fun dopo(ordine: List<Int>, scelta: Int, strada: Float, soglia: Float): Int {
        val i = ordine.indexOf(scelta)
        if (i < 0 || kotlin.math.abs(strada) < soglia) return scelta
        return ordine[(i + if (strada < 0f) 1 else -1).coerceIn(0, ordine.size - 1)]
    }
}
