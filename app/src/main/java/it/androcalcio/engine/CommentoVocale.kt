package it.androcalcio.engine

/** Commento vocale (letto dalla sintesi vocale del telefono): solo i momenti importanti. */
object CommentoVocale {
    private fun tra(s: String, a: String, b: String): String? {
        val i = s.indexOf(a); if (i < 0) return null
        val j = s.indexOf(b, i + a.length); if (j < 0) return null
        return s.substring(i + a.length, j).trim().ifEmpty { null }
    }

    /** Frase da leggere per l'evento, null se l'evento non si commenta. hg e ag = risultato dopo l'evento. */
    fun frase(e: MatchEvent, casa: String, ospiti: String, hg: Int, ag: Int): String? {
        val ris = "$casa $hg, $ospiti $ag."
        return when (e.type) {
            EventType.GOAL -> {
                val chi = tra(e.text, "! ", " (")
                val apri = listOf("Gooool!", "Rete!", "È gol!")[Math.floorMod(e.minute, 3)]
                (if (chi != null) "$apri Segna $chi! " else "$apri ") + ris
            }
            EventType.RED -> tra(e.text, "Espulso ", " (")?.let { "Cartellino rosso! $it lascia il campo." } ?: "Cartellino rosso!"
            EventType.VAR -> "Attenzione, l'arbitro va a rivedere al VAR."
            EventType.HALFTIME -> "Fine primo tempo. $ris"
            EventType.FULLTIME -> "Finisce qui! $ris"
            else -> null
        }
    }
}
