package it.androcalcio.engine

import it.androcalcio.data.Staff

/**
 * Allenatori dei fondamentali (stile PC Calcio 7): sei posti, uno per fondamentale.
 * Ogni allenatore segue tanti giocatori quante sono le sue stelle intere (0..5).
 * Il giocatore assegnato ha ogni settimana un tiro di crescita in più su quel fondamentale,
 * a metà della probabilità normale, qualunque sia il focus della squadra (non a riposo, non da infortunato).
 * Solo la tua squadra: le squadre del computer non hanno questi allenatori.
 * Assegnazioni salvate nella chiave [KEY] di `stato`: `PA=12,34;DR=56`.
 */
object Fondamentali {
    const val KEY = "allen_fond"
    const val EXTRA = 0.5

    /** Un fondamentale: specialità dello staff, parametro del giocatore, nome e sigla. */
    data class Fond(val spec: String, val attr: String, val nome: String, val sigla: String)

    val LISTA = listOf(
        Fond("GM", "gm", "gioco di mani", "GM"),
        Fond("PA", "pa", "passaggio", "PA"),
        Fond("DR", "dr", "dribbling", "DR"),
        Fond("FI", "fi", "rifinitura", "FI"),
        Fond("EN", "en", "entrate", "EN"),
        Fond("TI", "ti", "tiro", "TI")
    )

    fun perSpec(spec: String): Fond? = LISTA.firstOrNull { it.spec == spec }

    /** Assegnazioni valide della tua squadra: id giocatore -> parametro. Letto da Training.apply. */
    @Volatile var attivi: Map<Long, String> = emptyMap()

    /** Giocatori seguibili: stelle intere dell'allenatore (abilità 80 = 4 stelle = 4 giocatori). */
    fun posti(skill: Int): Int = Staffing.mezzeStelle(skill) / 2

    fun encode(m: Map<String, List<Long>>): String =
        m.filterValues { it.isNotEmpty() }.entries.joinToString(";") { "${it.key}=${it.value.joinToString(",")}" }

    fun decode(s: String?): Map<String, List<Long>> = s.orEmpty().split(";").mapNotNull { voce ->
        val k = voce.substringBefore("=", "")
        if (perSpec(k) == null) return@mapNotNull null
        k to voce.substringAfter("=").split(",").mapNotNull { it.toLongOrNull() }.distinct()
    }.toMap()

    /**
     * Tiene solo le assegnazioni con l'allenatore in carica, dei giocatori in rosa, entro i posti.
     * Un giocatore segue un solo fondamentale: vale il primo nell'ordine di [LISTA].
     */
    fun validi(ass: Map<String, List<Long>>, staff: List<Staff>, rosa: Set<Long>): Map<Long, String> {
        val out = LinkedHashMap<Long, String>()
        LISTA.forEach { f ->
            val all = staff.firstOrNull { it.role == Staffing.TECNICO && it.specialita == f.spec } ?: return@forEach
            ass[f.spec].orEmpty().filter { it in rosa && it !in out }.take(posti(all.skill)).forEach { out[it] = f.attr }
        }
        return out
    }
}
