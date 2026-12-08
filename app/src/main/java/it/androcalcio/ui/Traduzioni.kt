package it.androcalcio.ui

/**
 * Dizionario italiano → inglese (07/12). Cerca la frase uguale; se non c'è, prova il modello con i numeri
 * sostituiti da {} (es. "Giornata {}" → "Matchday {}"). Se manca, il testo resta in italiano.
 * Si completa a blocchi: le voci stanno in ui/TraduzioniEn*.kt.
 */
object Traduzioni {
    private val mappa: Map<String, String> by lazy {
        HashMap<String, String>(4096).also { m -> TUTTE.forEach { m.putAll(it) } }
    }
    private val numeri = Regex("\\d+")

    private val cache = java.util.concurrent.ConcurrentHashMap<String, String>()

    /** Modelli con {} = qualunque testo (nomi, ruoli, cifre): "Ruolo di {}" → "Role of {}". I più lunghi per primi. */
    private val modelli: List<Pair<Regex, String>> by lazy {
        mappa.entries.filter { it.key.contains("{}") }.sortedByDescending { it.key.length }.map { e ->
            Regex("^" + e.key.split("{}").joinToString("(.+?)") { p -> Regex.escape(p) } + "$", RegexOption.DOT_MATCHES_ALL) to e.value
        }
    }

    fun en(it: String): String {
        if (it.isEmpty()) return it
        cache[it]?.let { return it }
        val r = traduci(it, 0)
        if (cache.size > 6000) cache.clear()
        cache[it] = r
        return r
    }

    private fun traduci(it: String, livello: Int): String {
        mappa[it]?.let { return it }
        val nudo = it.trim()
        if (nudo.isNotEmpty() && nudo != it) return it.substringBefore(nudo) + traduci(nudo, livello) + it.substringAfterLast(nudo)
        val trovati = numeri.findAll(it).map { m -> m.value }.toList()
        if (trovati.isNotEmpty() && trovati.size <= 6) {
            val v = mappa[numeri.replace(it, "{}")]
            if (v != null) {
                var k = 0
                return Regex("\\{}").replace(v) { trovati.getOrElse(k++) { "" } }
            }
        }
        if (livello > 1 || it.length > 400) return it
        for ((rx, v) in modelli) {
            val m = rx.find(it) ?: continue
            var k = 1
            return Regex("\\{}").replace(v) { _ -> traduci(m.groupValues.getOrElse(k++) { "" }, livello + 1) }
        }
        // Più frasi di seguito (commenti composti): si traduce una frase alla volta
        if (it.length > 24) {
            val parti = it.split(Regex("(?<=[.!?])\\s+"))
            if (parti.size > 1) {
                val t = parti.map { p -> traduci(p, livello + 1) }
                if (t != parti) return t.joinToString(" ")
            }
        }
        return it
    }

    private val TUTTE: List<Map<String, String>> = listOf(EN_MENU, EN_OPZIONI, EN_NUOVE, EN_UI1, EN_UI2, EN_UI3, EN_UI4, EN_UI5, EN_MODELLI, EN_TELE, EN_LIVE, EN_METEO, EN_GIORNALE, EN_EVENTI, EN_PRO, EN_MERCATO, EN_TIPOGOL, EN_AVVISI)
}
