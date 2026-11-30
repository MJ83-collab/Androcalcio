package it.androcalcio.engine

/**
 * Ruoli oltre il quarto (v25): colonna `ruoliExtra` del giocatore, formato "TS=80;AS=70" (ruolo=affinità in %).
 * sec2..sec4 restano come prima; qui ci sono solo i ruoli in più, senza limite di numero.
 */
object RuoliExtra {
    /** Affinità data ai ruoli extra che non ne avevano una (vecchi ruoli dell'editor, file senza "=" ). */
    const val AFF_DEFAULT = 70

    /** Ruolo -> affinità, nell'ordine in cui sono scritti. Voci vuote o doppie vengono scartate. */
    fun decode(s: String?): LinkedHashMap<String, Int> {
        val m = LinkedHashMap<String, Int>()
        s.orEmpty().split(";").forEach { voce ->
            val kv = voce.split("=")
            val r = kv[0].trim().uppercase()
            if (r.isEmpty() || r in m) return@forEach
            m[r] = (kv.getOrNull(1)?.trim()?.toIntOrNull() ?: AFF_DEFAULT).coerceIn(0, 100)
        }
        return m
    }

    fun encode(m: Map<String, Int>): String =
        m.entries.filter { it.key.isNotBlank() }.joinToString(";") { "${it.key}=${it.value.coerceIn(0, 100)}" }

    /** Nuova lista di ruoli (dall'editor): chi c'era già tiene la sua affinità, i nuovi partono da AFF_DEFAULT. */
    fun conRuoli(attuale: String?, ruoli: List<String>): String {
        val vecchi = decode(attuale)
        return encode(LinkedHashMap<String, Int>().apply {
            ruoli.map { it.trim().uppercase() }.filter { it.isNotEmpty() }.forEach { r -> if (r !in this) this[r] = vecchi[r] ?: AFF_DEFAULT }
        })
    }

    /** Ruoli come lista di testo "TS=80" (per i file dell'editor e del salvataggio). */
    fun lista(s: String?): List<String> = decode(s).map { "${it.key}=${it.value}" }
}
