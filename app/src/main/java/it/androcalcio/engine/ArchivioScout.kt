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

    // ---- Ricerca mirata: il filtro viaggia dentro la missione (stringa `MIRATA|chiave=valore;...`), nessun dato nuovo ----

    const val PREFISSO = "MIRATA|"

    fun eMirata(area: String) = area.startsWith(PREFISSO)

    /** Nome da mostrare al posto del codice della missione. */
    fun nomeArea(area: String) = if (eMirata(area)) "ricerca mirata" else area

    fun attivo(f: Filtro) = f != Filtro()

    private fun enc(v: String) = java.net.URLEncoder.encode(v, "UTF-8")
    private fun dec(v: String) = java.net.URLDecoder.decode(v, "UTF-8")

    fun codifica(f: Filtro): String = PREFISSO + listOfNotNull(
        f.ruolo?.let { "ruolo=${enc(it)}" }, f.etaMin?.let { "etaMin=$it" }, f.etaMax?.let { "etaMax=$it" },
        f.nazione?.let { "nazione=${enc(it)}" }, f.campionato?.let { "campionato=${enc(it)}" },
        if (f.abilitaMin > 0) "abilitaMin=${f.abilitaMin}" else null,
        if (f.potenzialeMin > 0) "potenzialeMin=${f.potenzialeMin}" else null,
        f.prezzoMax?.let { "prezzoMax=$it" }, f.piede?.let { "piede=${enc(it)}" }, f.contrattoMax?.let { "contrattoMax=$it" },
        f.carattere?.let { "carattere=${enc(it)}" }, f.stipendioMax?.let { "stipendioMax=$it" },
        if (f.soloSvincolati) "svincolati=1" else null, if (f.soloPrestito) "prestito=1" else null
    ).joinToString(";")

    fun decodifica(area: String): Filtro {
        if (!eMirata(area)) return Filtro()
        val m = area.removePrefix(PREFISSO).split(";").mapNotNull {
            val i = it.indexOf('='); if (i <= 0) null else it.substring(0, i) to dec(it.substring(i + 1))
        }.toMap()
        return Filtro(
            ruolo = m["ruolo"], etaMin = m["etaMin"]?.toIntOrNull(), etaMax = m["etaMax"]?.toIntOrNull(),
            nazione = m["nazione"], campionato = m["campionato"],
            abilitaMin = m["abilitaMin"]?.toIntOrNull() ?: 0, potenzialeMin = m["potenzialeMin"]?.toIntOrNull() ?: 0,
            prezzoMax = m["prezzoMax"]?.toLongOrNull(), piede = m["piede"], contrattoMax = m["contrattoMax"]?.toIntOrNull(),
            carattere = m["carattere"], stipendioMax = m["stipendioMax"]?.toLongOrNull(),
            soloSvincolati = m["svincolati"] == "1", soloPrestito = m["prestito"] == "1"
        )
    }

    /** Giorni di viaggio: una giornata in più di una missione normale (cerca qualcosa di preciso). */
    fun durata(skill: Int): Int = Missioni.durata(skill) + 1

    /** Quanti giocatori porta: da 3 a 5, di più con uno scout bravo. */
    fun quanti(skill: Int, rng: kotlin.random.Random): Int = (3 + skill / 50 + rng.nextInt(0, 2)).coerceIn(3, 5)

    /**
     * Sceglie i giocatori che rispettano il filtro tra [candidati] (già senza i tuoi e senza quelli già in archivio).
     * Lo scout vede i valori veri. Più è bravo, più sceglie tra i migliori; uno scarso pesca a caso tra tutti quelli che combaciano.
     */
    fun cerca(f: Filtro, skill: Int, candidati: List<Voce>, rng: kotlin.random.Random): List<Player> {
        val buoni = candidati.filter { passa(it, f) }.sortedByDescending { it.p.overall }
        if (buoni.isEmpty()) return emptyList()
        val n = quanti(skill, rng).coerceAtMost(buoni.size)
        val finestra = (buoni.size * (130 - skill.coerceIn(0, 100)) / 100).coerceIn(n, buoni.size)
        return buoni.take(finestra).shuffled(rng).take(n).map { it.p }
    }

    /** Voce con i valori veri (conoscenza 100), usata solo dalla ricerca. */
    fun voceVera(p: Player, squadra: Team?, prestiti: Set<Long>) = Voce(
        p, squadra, 0, 100, p.potential..p.potential, Personalita.tipo(p).nome,
        if (p.teamId == Market.SVINCOLATO_ID) 0L else Market.value(p), p.id in prestiti
    )
}

