package it.androcalcio.engine

/**
 * Modulo "vero" in campo (lavoro 13): conta i difensori, i centrocampisti e gli attaccanti dai ruoli con cui i titolari
 * scendono in campo (non dal modulo scelto). Se le linee coincidono con un modulo noto si usa il suo nome,
 * altrimenti la squadra è "Personalizzata". Solo etichetta: il motore continua a usare il modulo scelto.
 */
object ModuloEffettivo {
    private val DIFESA = setOf("TD", "TS", "DC", "CS", "CD")
    private val ATTACCO = setOf("ES", "CA", "AD", "AS")

    /** Linea di un ruolo di campo: 'D', 'C', 'A' (il portiere e i codici vuoti non contano). */
    fun linea(codice: String): Char? = when {
        codice == "POR" || codice.isEmpty() -> null
        codice in DIFESA -> 'D'
        codice in ATTACCO -> 'A'
        else -> 'C'
    }

    /** (difensori, centrocampisti, attaccanti) dei ruoli dati. */
    fun conta(ruoli: List<String>): Triple<Int, Int, Int> {
        val l = ruoli.mapNotNull { linea(it) }
        return Triple(l.count { it == 'D' }, l.count { it == 'C' }, l.count { it == 'A' })
    }

    /** Modulo che ha queste linee, o null. Fra più moduli con le stesse linee vince [scelto]. */
    fun trova(linee: Triple<Int, Int, Int>, scelto: Formation): Formation? {
        fun uguale(f: Formation) = Triple(f.lines.first(), f.lines.sum() - f.lines.first() - f.lines.last(), f.lines.last()) == linee
        return if (uguale(scelto)) scelto else Formation.values().firstOrNull { uguale(it) }
    }

    /** Nome da mostrare: il modulo se coincide con uno noto, altrimenti "Personalizzata d-c-a". */
    fun nome(ruoli: List<String>, scelto: Formation): String {
        val l = conta(ruoli)
        if (l.first + l.second + l.third < 10) return scelto.label      // undici incompleto: niente da dire
        return trova(l, scelto)?.label ?: "Personalizzata ${l.first}-${l.second}-${l.third}"
    }
}
