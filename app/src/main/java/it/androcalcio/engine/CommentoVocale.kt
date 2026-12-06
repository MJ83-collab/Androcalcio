package it.androcalcio.engine

/**
 * Commento vocale in italiano (letto dalla sintesi vocale del telefono), a frasi brevi e gridate come in ISS:
 * i momenti importanti sempre, quelli minori (parate, tiri fuori, gialli, fuorigioco) solo se la voce è libera.
 */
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
            EventType.KICKOFF -> if (e.minute <= 1) "Si parte!" else "Si riprende!"
            EventType.SAVE -> listOf("Che parata!", "Para il portiere!", "Respinge il portiere!")[Math.floorMod(e.minute, 3)]
            EventType.MISS -> listOf("Fuori!", "Di poco a lato!", "Alto sopra la traversa!", "Tiro! Fuori!")[Math.floorMod(e.minute, 4)]
            EventType.YELLOW -> tra(e.text, "Ammonito ", " (")?.let { "Ammonito $it!" } ?: "Cartellino giallo!"
            EventType.OFFSIDE -> "Fuorigioco!"
            EventType.INJURY -> "Giocatore a terra."
            EventType.COMMENTO -> if (e.text.contains("rigore", ignoreCase = true) && !e.text.startsWith(COLPO)) "Rigore!" else null
            else -> null
        }
    }

    /** Frasi che si leggono sempre (in coda); le altre solo se la voce non sta già parlando. */
    fun importante(e: MatchEvent) = e.type in setOf(EventType.GOAL, EventType.RED, EventType.VAR, EventType.HALFTIME, EventType.FULLTIME)
}
