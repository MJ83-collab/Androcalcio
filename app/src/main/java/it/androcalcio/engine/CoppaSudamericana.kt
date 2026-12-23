package it.androcalcio.engine

import it.androcalcio.data.Team
import it.androcalcio.engine.CoppeEuropee.Coppa

/**
 * v0.9: Coppa dei Campioni del Sud America (32 squadre, 8 gironi da 4, poi come la Coppa dei Campioni).
 * Si gioca solo nelle carriere con i sei paesi sudamericani nuovi; MLS esclusa.
 * Europa e Sud America sono divise: le squadre dei due continenti non si incontrano mai nelle coppe.
 * Sorteggi, gironi, rigori e premi sono quelli di [CoppeEuropee] (voce [Coppa.SUD]).
 */
object CoppaSudamericana {
    const val KEY = "SUDAMERICA|CAMPIONI"
    fun isSudamericana(league: String) = league.startsWith("SUDAMERICA|")

    /** Prima divisione dei paesi partecipanti (MLS esclusa). */
    val PRIME = mapOf(
        "Brasile" to "Serie A", "Argentina" to "Primera", "Uruguay" to "Liga AUF", "Cile" to "Liga de Primera",
        "Colombia" to "Liga BetPlay", "Paraguay" to "Division de Honor", "Perù" to "Liga 1", "Ecuador" to "LigaPro"
    )
    /** Paesi sudamericani nuovi (v0.9): se ce n'è uno nella carriera la coppa si gioca. */
    val PAESI_NUOVI = setOf("Uruguay", "Cile", "Colombia", "Paraguay", "Perù", "Ecuador")
    /** Posti: Brasile 7, Argentina 7, gli altri 3; 32 in tutto. Solo la classifica, nessun posto per la coppa nazionale. */
    val POSTI = mapOf("Brasile" to 7, "Argentina" to 7) + PAESI_NUOVI.associateWith { 3 }

    /** Qualificate di una nazione: le prime della [classifica] (vuota se il paese non partecipa). */
    fun qualificate(nazione: String, classifica: List<Long>): Map<Long, Coppa> =
        classifica.take(POSTI[nazione] ?: 0).associateWith { Coppa.SUD }

    /** La coppa si gioca solo nelle carriere con i paesi sudamericani nuovi. */
    fun siGioca(squadre: List<Team>) = squadre.any { it.nazione in PAESI_NUOVI }
    fun siGiocaNazioni(nazioni: Collection<String>) = nazioni.any { it in PAESI_NUOVI }

    /** Qualificate della prima stagione: le più forti di ogni prima divisione; vuoto nelle carriere vecchie. */
    fun qualificateIniziali(squadre: List<Team>, forza: Map<Long, Double>): Map<Long, Coppa> {
        if (!siGioca(squadre)) return emptyMap()
        val out = LinkedHashMap<Long, Coppa>()
        PRIME.forEach { (nazione, campionato) ->
            val classifica = squadre.filter { it.nazione == nazione && it.campionato == campionato }
                .sortedByDescending { forza[it.id] ?: 0.0 }.map { it.id }
            out.putAll(qualificate(nazione, classifica))
        }
        return out
    }
}
