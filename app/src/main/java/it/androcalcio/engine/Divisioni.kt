package it.androcalcio.engine

/**
 * Livelli dei campionati di una nazione (v0.9).
 * I campionati paralleli (MLS Est e MLS Ovest) sono lo stesso livello: nessuna promozione
 * o retrocessione tra loro, stessi premi, nessuna zona promozione/retrocessione in Classifica.
 * La Serie C (gironi) resta fuori dalla catena, come prima.
 */
object Divisioni {
    /** Gruppo del campionato: i campionati paralleli hanno lo stesso gruppo. */
    fun gruppo(campionato: String): String = if (campionato.startsWith("MLS")) "MLS" else campionato

    private fun serieC(k: Pair<String, String>) = k.second.startsWith("Serie C")

    /**
     * Catena A → B di una nazione ([keys] = nazione to campionato), ordinata con [ordine]
     * (Serie C esclusa). Dei campionati paralleli resta solo il primo.
     */
    fun catena(keys: Collection<Pair<String, String>>, ordine: (Pair<String, String>) -> Long): List<Pair<String, String>> =
        keys.filter { !serieC(it) }.sortedBy(ordine).distinctBy { gruppo(it.second) }

    /** Livello del campionato [k] nella [catena] (0 = massima serie); Serie C = 3. */
    fun livello(k: Pair<String, String>, catena: List<Pair<String, String>>): Int =
        if (serieC(k)) 3 else catena.indexOfFirst { gruppo(it.second) == gruppo(k.second) }
}
