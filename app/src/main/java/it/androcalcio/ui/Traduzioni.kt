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

    fun en(it: String): String {
        if (it.isEmpty()) return it
        mappa[it]?.let { return it }
        val trovati = numeri.findAll(it).map { m -> m.value }.toList()
        if (trovati.isEmpty() || trovati.size > 6) return it
        val modello = numeri.replace(it, "{}")
        val v = mappa[modello] ?: return it
        var k = 0
        return Regex("\\{}").replace(v) { trovati.getOrElse(k++) { "" } }
    }

    private val TUTTE: List<Map<String, String>> = listOf(EN_MENU, EN_OPZIONI, EN_NUOVE, EN_UI1, EN_UI2, EN_UI3, EN_UI4, EN_UI5)
}
