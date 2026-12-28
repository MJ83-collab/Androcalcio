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
    private val fineFrase = Regex("[.!?]\\s+\\p{Lu}")
    /** Stesse voci con la chiave tutta minuscola e i modelli senza distinzione di maiuscole: per i testi MAIUSCOLI. */
    private val mappaBassa: Map<String, String> by lazy {
        HashMap<String, String>(4096).also { m -> mappa.forEach { (k, v) -> m.putIfAbsent(k.lowercase(java.util.Locale.ITALY), v) } }
    }

    private val cache = java.util.concurrent.ConcurrentHashMap<String, String>()

    /** Modelli con {} = qualunque testo (nomi, ruoli, cifre): "Ruolo di {}" → "Role of {}". I più lunghi per primi. */
    private val modelli: List<Pair<Regex, String>> by lazy {
        mappa.entries.filter { it.key.contains("{}") }.sortedByDescending { it.key.length }.map { e ->
            Regex("^" + e.key.split("{}").joinToString("(.+?)") { p -> Regex.escape(p) } + "$", RegexOption.DOT_MATCHES_ALL) to e.value
        }
    }

    private val modelliBassi: List<Pair<Regex, String>> by lazy {
        mappaBassa.entries.filter { it.key.contains("{}") }.sortedByDescending { it.key.length }.map { e ->
            Regex("^" + e.key.split("{}").joinToString("(.+?)") { p -> Regex.escape(p) } + "$", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)) to e.value
        }
    }

    private val giorniIt = listOf("lunedì" to "Monday", "martedì" to "Tuesday", "mercoledì" to "Wednesday", "giovedì" to "Thursday",
        "venerdì" to "Friday", "sabato" to "Saturday", "domenica" to "Sunday")
    private val mesiIt = listOf("gennaio" to "January", "febbraio" to "February", "marzo" to "March", "aprile" to "April", "maggio" to "May",
        "giugno" to "June", "luglio" to "July", "agosto" to "August", "settembre" to "September", "ottobre" to "October",
        "novembre" to "November", "dicembre" to "December")
    private val giorniBrevi = listOf("lun" to "Mon", "mar" to "Tue", "mer" to "Wed", "gio" to "Thu", "ven" to "Fri", "sab" to "Sat", "dom" to "Sun")
    private val mesiBrevi = listOf("gen" to "Jan", "feb" to "Feb", "mar" to "Mar", "apr" to "Apr", "mag" to "May", "giu" to "Jun",
        "lug" to "Jul", "ago" to "Aug", "set" to "Sep", "ott" to "Oct", "nov" to "Nov", "dic" to "Dec")
    private val dataLunga = Regex("(?:\\b(" + giorniIt.joinToString("|") { it.first } + ")\\s+)?\\b(\\d{1,2})\\s+(" +
        mesiIt.joinToString("|") { it.first } + ")\\b(?:\\s+(\\d{4}))?", RegexOption.IGNORE_CASE)
    private val dataBreve = Regex("\\b(" + giorniBrevi.joinToString("|") { it.first } + ")\\s+(\\d{1,2})\\s+(" +
        mesiBrevi.joinToString("|") { it.first } + ")\\b(?:\\s+(\\d{4}))?")

    /** Date scritte in italiano ("Mercoledì 1 luglio 2026", "dom 16 ago 2026") → inglese ("Wednesday 1 July 2026"). */
    fun date(it: String): String {
        if (it.none { c -> c.isDigit() }) return it
        var r = dataLunga.replace(it) { m ->
            val g = m.groupValues[1].lowercase(java.util.Locale.ITALY)
            val mese = mesiIt.first { p -> p.first == m.groupValues[3].lowercase(java.util.Locale.ITALY) }.second
            (if (g.isNotEmpty()) giorniIt.first { p -> p.first == g }.second + " " else "") + m.groupValues[2] + " " + mese +
                (if (m.groupValues[4].isNotEmpty()) " " + m.groupValues[4] else "")
        }
        r = dataBreve.replace(r) { m ->
            giorniBrevi.first { p -> p.first == m.groupValues[1] }.second + " " + m.groupValues[2] + " " +
                mesiBrevi.first { p -> p.first == m.groupValues[3] }.second + (if (m.groupValues[4].isNotEmpty()) " " + m.groupValues[4] else "")
        }
        return r
    }

    fun en(it: String): String {
        if (it.isEmpty()) return it
        cache[it]?.let { return it }
        val r = rifiniture(traduci(date(it), 0))
        if (cache.size > 6000) cache.clear()
        cache[it] = r
        return r
    }

    private val rifiniture = listOf(
        Regex("\\(forma (\\d+)\\)") to "(form $1)",
        Regex("\\(overall (\\d+), forma (\\d+)\\)") to "(overall $1, form $2)",
        Regex("\\((\\d+) anni, overall (\\d+)\\)") to "($1 years old, overall $2)",
        Regex("\\((\\d+) anni, forma (\\d+)\\)") to "($1 years old, form $2)",
        Regex("\\((\\d+) turni\\)") to "($1 rounds)"
    )

    /** Pezzi ripetuti dentro elenchi di nomi ("Rossi (forma 55), Bianchi (forma 60)"), che il dizionario non vede uno per uno. */
    private fun rifiniture(t: String): String {
        if (!t.contains('(')) return t
        var r = t
        for ((rx, v) in rifiniture) r = rx.replace(r, v)
        return r
    }

    /**
     * Testo tutto MAIUSCOLO (pulsanti e titoli di sezione lo mettono così prima di tradurre): si cerca la stessa frase
     * senza distinguere le maiuscole ("STATO DEL CAMPO" → "Stato del campo") e il risultato torna maiuscolo.
     */
    private fun daMaiuscolo(it: String, livello: Int): String? {
        if (livello > 1 || it.length < 3 || it.none { c -> c.isLetter() } || it != it.uppercase(java.util.Locale.ITALY)) return null
        val basso = it.lowercase(java.util.Locale.ITALY)
        val r = traduci(basso, livello + 1, true)
        return if (r != basso) r.uppercase(java.util.Locale.ENGLISH) else null
    }

    private fun traduci(it: String, livello: Int, bassa: Boolean = false): String {
        val mp = if (bassa) mappaBassa else mappa
        val md = if (bassa) modelliBassi else modelli
        mp[it]?.let { return it }
        val nudo = it.trim()
        if (nudo.isNotEmpty() && nudo != it) return it.substringBefore(nudo) + traduci(nudo, livello, bassa) + it.substringAfterLast(nudo)
        if (!bassa) daMaiuscolo(it, livello)?.let { return it }
        val trovati = numeri.findAll(it).map { m -> m.value }.toList()
        if (trovati.isNotEmpty() && trovati.size <= 6) {
            val v = mp[numeri.replace(it, "{}")]
            if (v != null) {
                var k = 0
                return riempi(v) { trovati.getOrElse(k++) { "" } }
            }
        }
        if (livello <= 1 && it.length <= 400) for ((rx, v) in md) {
            val m = rx.find(it) ?: continue
            // Un {} non deve inghiottire un'altra frase ("Benvenuto alla Varese. Il club conta su di lei."): si traduce frase per frase
            if (m.groupValues.drop(1).any { g -> fineFrase.containsMatchIn(g) }) continue
            var k = 1
            return riempi(v) { traduci(m.groupValues.getOrElse(k++) { "" }, livello + 1, bassa) }
        }
        dividi(it, livello, bassa)?.let { return it }
        if (livello > 1 || it.length > 400) return it
        // Parola o frase che inizia minuscola dentro un testo composto ("campo pesante", "giornata 1"): si cerca con l'iniziale maiuscola
        if (!bassa && it.first().isLowerCase()) {
            val su = it.replaceFirstChar { c -> c.uppercase() }
            val r = traduci(su, livello + 1, false)
            if (r != su) return r.replaceFirstChar { c -> c.lowercase() }
        }
        // Più frasi di seguito (commenti composti): si traduce una frase alla volta
        if (it.length > 24) {
            val parti = it.split(Regex("(?<=[.!?])\\s+"))
            if (parti.size > 1) {
                val t = parti.map { p -> traduci(p, livello + 1, bassa) }
                if (t != parti) return t.joinToString(" ")
            }
        }
        return it
    }

    private val etichetta = Regex("^([^:·]{2,30}):\\s+(.+)$", RegexOption.DOT_MATCHES_ALL)

    /**
     * Testi composti senza una voce intera nel dizionario (revisione 08/12): "A · B · C" si traduce pezzo per pezzo,
     * "Etichetta: resto" separa l'etichetta dal resto. I pezzi sono più corti, quindi la ricorsione finisce.
     */
    private fun dividi(it: String, livello: Int, bassa: Boolean): String? {
        if (it.length > 400) return null
        if (it.contains(" · ")) {
            val parti = it.split(" · ")
            val t = parti.map { p -> if (p.isBlank()) p else traduci(p, livello, bassa) }
            if (t != parti) return t.joinToString(" · ")
        }
        etichetta.find(it)?.let { m ->
            val testa = m.groupValues[1]; val coda = m.groupValues[2]
            val a = traduci(testa, livello, bassa); val b = traduci(coda, livello, bassa)
            if (a != testa || b != coda) return a + ": " + b
        }
        return null
    }

    /** Sostituisce ogni {} senza regex (08/12: su Android "\\{}" non compila e l'app si chiudeva). */
    private inline fun riempi(v: String, valore: () -> String): String {
        val sb = StringBuilder(); var i = 0
        while (true) {
            val j = v.indexOf("{}", i)
            if (j < 0) { sb.append(v, i, v.length); return sb.toString() }
            sb.append(v, i, j).append(valore()); i = j + 2
        }
    }

    private val TUTTE: List<Map<String, String>> = listOf(EN_REV10, EN_VICE, EN_REV1, EN_REV2, EN_REV3, EN_REV4, EN_REV5, EN_REV6, EN_REV7, EN_REV9, EN_REV8, EN_MENU, EN_OPZIONI, EN_NUOVE, EN_UI1, EN_UI2, EN_UI3, EN_UI4, EN_UI5, EN_MODELLI, EN_TELE, EN_LIVE, EN_METEO, EN_GIORNALE, EN_EVENTI, EN_PRO, EN_MERCATO, EN_TIPOGOL, EN_AVVISI, EN_LEGENDA, EN_CRONACA, EN_PIAZZATI, EN_SCUOLE, EN_REV20, EN_REV21, EN_REV22, EN_REV23, EN_REV24, EN_REV25, EN_REV26, EN_REV27, EN_REV28, EN_REV29, EN_REV30, EN_REV31, EN_REV32, EN_REV33, it.androcalcio.engine.BiagioBattute.COPPIE.toMap())
}
