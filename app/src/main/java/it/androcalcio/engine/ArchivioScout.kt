package it.androcalcio.engine

import it.androcalcio.data.Player
import it.androcalcio.data.Team

/**
 * Archivio degli osservatori: tutti i giocatori con un rapporto (tabella scout_reports), filtrabili e ordinabili.
 * Il potenziale e il carattere sono quelli stimati dallo staff (mai i valori veri): se non sono noti,
 * un filtro su di essi esclude il giocatore.
 */
object ArchivioScout {
    data class Voce(
        val p: Player,
        val squadra: Team?,          // null = svincolato o squadra non trovata
        val osservazioni: Int,
        val conoscenza: Int,
        val forbice: IntRange?,      // potenziale stimato, null = sconosciuto
        val carattere: String?,      // null = sconosciuto
        val prezzo: Long,            // 0 per gli svincolati
        val inPrestito: Boolean
    ) {
        val svincolato: Boolean get() = p.teamId == Market.SVINCOLATO_ID
        /** Centro della forbice, null se il potenziale non è stimato. */
        val potenzialeStimato: Int? get() = forbice?.let { (it.first + it.last) / 2 }
    }

    /** Filtri: null / false / 0 = filtro spento. */
    data class Filtro(
        val ruolo: String? = null,           // P, D, C, A
        val etaMin: Int? = null,
        val etaMax: Int? = null,
        val nazione: String? = null,         // nazionalità del giocatore
        val campionato: String? = null,      // campionato della squadra
        val abilitaMin: Int = 0,
        val potenzialeMin: Int = 0,          // sul potenziale stimato
        val prezzoMax: Long? = null,
        val piede: String? = null,           // D, S, A
        val contrattoMax: Int? = null,       // anni di contratto rimasti, al massimo
        val carattere: String? = null,       // nome di Personalita.Tipo
        val stipendioMax: Long? = null,
        val soloSvincolati: Boolean = false,
        val soloPrestito: Boolean = false
    )

    enum class Ordine(val nome: String) {
        ABILITA("Abilità"), POTENZIALE("Potenziale"), PREZZO("Prezzo"), ETA("Età"),
        STIPENDIO("Stipendio"), OSSERVAZIONI("Osservazioni"), NOME("Nome")
    }

    /** Costruisce una voce dell'archivio: conoscenza e stime come nel resto del gioco (Conoscenza). */
    fun voce(p: Player, squadra: Team?, osservazioni: Int, scoutSkill: Int, prestiti: Set<Long>): Voce {
        val c = Conoscenza.daScout(osservazioni, scoutSkill)
        val st = Conoscenza.stima(p, "Scout", c)
        val prezzo = if (p.teamId == Market.SVINCOLATO_ID) 0L else Market.value(p)
        return Voce(p, squadra, osservazioni, c, st.forbice, st.carattere, prezzo, p.id in prestiti)
    }

    fun passa(v: Voce, f: Filtro): Boolean {
        val p = v.p
        if (f.ruolo != null && p.role != f.ruolo) return false
        if (f.etaMin != null && p.age < f.etaMin) return false
        if (f.etaMax != null && p.age > f.etaMax) return false
        if (f.nazione != null && p.nationality != f.nazione) return false
        if (f.campionato != null && v.squadra?.campionato != f.campionato) return false
        if (p.overall < f.abilitaMin) return false
        if (f.potenzialeMin > 0 && (v.potenzialeStimato ?: return false) < f.potenzialeMin) return false
        if (f.prezzoMax != null && v.prezzo > f.prezzoMax) return false
        if (f.piede != null && p.foot != f.piede) return false
        if (f.contrattoMax != null && p.contract > f.contrattoMax) return false
        if (f.carattere != null && v.carattere != f.carattere) return false
        if (f.stipendioMax != null && p.salary > f.stipendioMax) return false
        if (f.soloSvincolati && !v.svincolato) return false
        if (f.soloPrestito && !v.inPrestito) return false
        return true
    }

    fun filtra(l: List<Voce>, f: Filtro): List<Voce> = l.filter { passa(it, f) }

    /** Ordina: [decrescente] vale per i numeri; il nome va sempre dalla A alla Z. Potenziale sconosciuto in fondo. */
    fun ordina(l: List<Voce>, o: Ordine, decrescente: Boolean = true): List<Voce> {
        val sel: (Voce) -> Long = when (o) {
            Ordine.ABILITA -> { v -> v.p.overall.toLong() }
            Ordine.POTENZIALE -> { v -> v.potenzialeStimato?.toLong() ?: -1L }
            Ordine.PREZZO -> { v -> v.prezzo }
            Ordine.ETA -> { v -> v.p.age.toLong() }
            Ordine.STIPENDIO -> { v -> v.p.salary }
            Ordine.OSSERVAZIONI -> { v -> v.osservazioni.toLong() }
            Ordine.NOME -> return l.sortedBy { it.p.name.lowercase() }
        }
        val base = if (decrescente) l.sortedByDescending(sel) else l.sortedBy(sel)
        // Sconosciuti sempre in fondo, anche in ordine crescente
        return if (o == Ordine.POTENZIALE) base.partition { it.forbice != null }.let { it.first + it.second } else base
    }
}
