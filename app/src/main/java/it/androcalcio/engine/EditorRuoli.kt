package it.androcalcio.engine

/**
 * Campo ruoli dell'editor: tocco a giro sui pallini.
 * Giro: vuoto → 100 → 80 → 70 → 50 → vuoto. Un valore fuori dal giro (es. 90) passa al gradino sotto.
 * Caselle stabili: i ruoli già presenti restano dove sono; un ruolo nuovo riempie la prima casella 2-4 libera,
 * poi va negli extra. Il ruolo principale non si tocca da qui.
 */
object EditorRuoli {
    val GIRO = listOf(100, 80, 70, 50)

    /** [caselle] = ruoli 2, 3, 4 (codice vuoto = casella libera); [extra] = ruoli in più, anche personalizzati. */
    data class Ruoli(val caselle: List<Pair<String, Int>>, val extra: List<Pair<String, Int>>) {
        fun affinita(r: String): Int? = (caselle + extra).firstOrNull { it.first == r }?.second
    }

    /** Affinità dopo un tocco: null = ruolo tolto. */
    fun prossima(attuale: Int?): Int? = if (attuale == null) GIRO.first() else GIRO.firstOrNull { it < attuale }

    fun tocca(s: Ruoli, ruolo: String, principale: String): Ruoli {
        if (ruolo.isEmpty() || ruolo == principale) return s
        val nuova = prossima(s.affinita(ruolo))
        val iCasella = s.caselle.indexOfFirst { it.first == ruolo }
        if (iCasella >= 0) {
            val c = s.caselle.toMutableList()
            c[iCasella] = if (nuova == null) "" to 0 else ruolo to nuova
            return s.copy(caselle = c)
        }
        if (s.extra.any { it.first == ruolo }) {
            return s.copy(extra = s.extra.mapNotNull { if (it.first != ruolo) it else nuova?.let { a -> ruolo to a } })
        }
        // ruolo nuovo (nuova = 100): prima casella libera, altrimenti negli extra
        val libera = s.caselle.indexOfFirst { it.first.isEmpty() }
        if (libera >= 0) {
            val c = s.caselle.toMutableList(); c[libera] = ruolo to nuova!!
            return s.copy(caselle = c)
        }
        return s.copy(extra = s.extra + (ruolo to nuova!!))
    }
}
