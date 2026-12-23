package it.androcalcio.engine

import it.androcalcio.data.Player

/**
 * Lo staff parla nei momenti importanti (lavoro 13, richiesta di Marco): il fisioterapista per un infortunio grave
 * di un titolare, l'osservatore quando rientra con giocatori nuovi. Solo dati e testi: nessun effetto sul gioco.
 * Ogni notizia compare una volta sola (chiavi in `stato`, [KEY_VISTI], separate da `|`).
 */
object StaffMomenti {
    const val KEY_VISTI = "staff_visti"
    /** Messaggio dell'osservatore in attesa: "nome|area|quanti". */
    const val KEY_SCOUT = "staff_scout_msg"
    /** Dalle 6 settimane di stop (42 giorni) in su l'infortunio è "grave" (menisco, frattura, crociato, strappo lungo...). */
    const val STOP_GRAVE = 42

    enum class Chi(val titolo: String) { MEDICO("Notizia dall'infermeria"), OSSERVATORE("L'osservatore è tornato") }

    data class Messaggio(val chi: Chi, val chiave: String, val nome: String, val ruolo: String, val testo: String)

    private fun cognome(p: Player) = p.name.substringAfterLast(' ')

    /** Il primo titolare con un infortunio grave non ancora comunicato in questa stagione, con tipo e durata. */
    fun infortunioGrave(titolari: List<Player>, stagione: String, visti: Set<String>): Triple<Player, Infortuni.Tipo?, Int>? {
        for (p in titolari.sortedByDescending { it.injuredRounds }) {
            if (!p.starter || p.injuredRounds < STOP_GRAVE) continue
            val i = Infortuni.info(p) ?: continue
            val k = chiaveInfortunio(p, stagione, i.durata)
            if (k !in visti) return Triple(p, i.tipo, i.durata)
        }
        return null
    }

    fun chiaveInfortunio(p: Player, stagione: String, durata: Int) = "INF@$stagione@${p.id}@$durata"

    fun messaggioInfortunio(p: Player, tipo: Infortuni.Tipo?, durata: Int, stagione: String, nomeMedico: String): Messaggio {
        val cosa = tipo?.nome?.lowercase() ?: "un infortunio"
        val testo = when {
            durata >= 140 -> "Mister, brutta notizia: ${cognome(p)} ha subito $cosa. Serve una lunga riabilitazione: circa $durata giorni. Lo seguirò passo passo."
            durata >= 70 -> "Mister, ${cognome(p)} ha $cosa. Starà fuori circa $durata giorni: meglio pensare a un sostituto."
            else -> "Mister, ${cognome(p)} si è fermato per $cosa. Servono circa $durata giorni di stop, poi un po' di prudenza."
        }
        return Messaggio(Chi.MEDICO, chiaveInfortunio(p, stagione, durata), nomeMedico, "Fisioterapista", testo)
    }

    /** "nome|area|quanti" → messaggio; null se il testo è vuoto o rovinato. */
    fun messaggioScout(codice: String?): Messaggio? {
        val parti = codice.orEmpty().split("|")
        if (parti.size < 3) return null
        val n = parti[2].toIntOrNull() ?: return null
        val dove = parti[1].ifBlank { "la ricerca" }
        val testo = if (n == 1) "Capo, sono tornato da $dove: ho trovato un giocatore interessante. Lo trovi nel mercato."
            else "Capo, sono tornato da $dove: ho trovato $n giocatori interessanti. Li trovi nel mercato."
        return Messaggio(Chi.OSSERVATORE, "SCOUT@${parti[0]}@${parti[1]}@$n", parti[0], "Osservatore", testo)
    }

    fun codificaScout(nome: String, area: String, quanti: Int) = "${nome.replace('|', ' ')}|${area.replace('|', ' ')}|$quanti"
    fun codificaVisti(s: Set<String>): String = s.joinToString("|")
    fun decodificaVisti(t: String?): Set<String> = t.orEmpty().split('|').filter { it.isNotBlank() }.toSet()
}
