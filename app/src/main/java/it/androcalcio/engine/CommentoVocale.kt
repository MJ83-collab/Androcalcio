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

    /** Versione inglese (voce inglese quando la lingua del gioco è l'inglese). */
    fun fraseEn(e: MatchEvent, casa: String, ospiti: String, hg: Int, ag: Int): String? {
        val ris = "$casa $hg, $ospiti $ag."
        return when (e.type) {
            EventType.GOAL -> {
                val chi = tra(e.text, "! ", " (")
                val apri = listOf("Gooooal!", "He scores!", "It's a goal!")[Math.floorMod(e.minute, 3)]
                val mio = if (e.home) hg else ag; val suo = if (e.home) ag else hg
                val ctx = when {
                    e.minute >= 88 -> "At the very last breath!"
                    hg + ag == 1 -> "The match is unlocked!"
                    mio == suo -> "It's the equaliser!"
                    mio - suo >= 3 -> "The match is in the bag."
                    mio - suo == 1 -> "They take the lead!"
                    e.minute <= 5 -> "An early goal!"
                    else -> ""
                }
                val tipo = TipoGol.di(e)?.let { TipoGol.gridoGol(it, true) }?.let { "$it " } ?: ""
                (if (chi != null) "$apri $tipo$chi scores! " else "$apri $tipo") + (if (ctx.isNotEmpty()) "$ctx " else "") + ris
            }
            EventType.RED -> tra(e.text, "Espulso ", " (")?.let { "Red card! $it is sent off." } ?: "Red card!"
            EventType.VAR -> "Attention, the referee goes to review it on VAR."
            EventType.HALFTIME -> "Half time. $ris"
            EventType.FULLTIME -> "It's over! $ris"
            EventType.KICKOFF -> if (e.minute <= 1) "Here we go!" else "We're back underway!"
            EventType.SAVE -> (TipoGol.di(e)?.let { TipoGol.gridoTiro(it, false, true) }?.let { "$it " } ?: "") + listOf("What a save!", "The goalkeeper saves!", "Parried by the goalkeeper!", "A miracle from the goalkeeper!", "Cleared off the line!")[Math.floorMod(e.minute, 5)]
            EventType.MISS -> (TipoGol.di(e)?.let { TipoGol.gridoTiro(it, false, true) }?.let { "$it " } ?: "") + listOf("Wide!", "Just wide!", "Over the bar!", "A shot! Wide!", "What a wasted chance!", "It needed more precision!")[Math.floorMod(e.minute, 6)]
            EventType.YELLOW -> tra(e.text, "Ammonito ", " (")?.let { "$it is booked!" } ?: "Yellow card!"
            EventType.OFFSIDE -> "Offside!"
            EventType.INJURY -> "A player is down."
            EventType.COMMENTO -> if (e.text.contains("rigore", ignoreCase = true) && !e.text.startsWith(COLPO)) "Penalty!" else null
            else -> null
        }
    }

    /** Frase da leggere per l'evento, null se l'evento non si commenta. hg e ag = risultato dopo l'evento. */
    fun frase(e: MatchEvent, casa: String, ospiti: String, hg: Int, ag: Int): String? {
        val ris = "$casa $hg, $ospiti $ag."
        return when (e.type) {
            EventType.GOAL -> {
                val chi = tra(e.text, "! ", " (")
                val apri = listOf("Gooool!", "Rete!", "È gol!")[Math.floorMod(e.minute, 3)]
                // Frase di contesto: dipende dal momento e dal risultato (07/12, telecronaca più ricca)
                val mio = if (e.home) hg else ag; val suo = if (e.home) ag else hg
                val ctx = when {
                    e.minute >= 88 -> "All'ultimo respiro!"
                    hg + ag == 1 -> "Si sblocca la partita!"
                    mio == suo -> "È il pareggio!"
                    mio - suo >= 3 -> "Partita in cassaforte."
                    mio - suo == 1 -> "Passa in vantaggio!"
                    e.minute <= 5 -> "Subito in rete!"
                    else -> ""
                }
                val tipo = TipoGol.di(e)?.let { TipoGol.gridoGol(it) }?.let { "$it " } ?: ""
                (if (chi != null) "$apri ${tipo}Segna $chi! " else "$apri $tipo") + (if (ctx.isNotEmpty()) "$ctx " else "") + ris
            }
            EventType.RED -> tra(e.text, "Espulso ", " (")?.let { "Cartellino rosso! $it lascia il campo." } ?: "Cartellino rosso!"
            EventType.VAR -> "Attenzione, l'arbitro va a rivedere al VAR."
            EventType.HALFTIME -> "Fine primo tempo. $ris"
            EventType.FULLTIME -> "Finisce qui! $ris"
            EventType.KICKOFF -> if (e.minute <= 1) "Si parte!" else "Si riprende!"
            EventType.SAVE -> (TipoGol.di(e)?.let { TipoGol.gridoTiro(it, false) }?.let { "$it " } ?: "") + listOf("Che parata!", "Para il portiere!", "Respinge il portiere!", "Miracolo del portiere!", "Si salva sulla linea!")[Math.floorMod(e.minute, 5)]
            EventType.MISS -> (TipoGol.di(e)?.let { TipoGol.gridoTiro(it, false) }?.let { "$it " } ?: "") + listOf("Fuori!", "Di poco a lato!", "Alto sopra la traversa!", "Tiro! Fuori!", "Che occasione sprecata!", "Ci voleva più precisione!")[Math.floorMod(e.minute, 6)]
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
