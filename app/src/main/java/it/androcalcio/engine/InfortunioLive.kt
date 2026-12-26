package it.androcalcio.engine

import it.androcalcio.data.Player

/**
 * Infortunio di un tuo giocatore durante la partita dal vivo (26/12, richiesta di Marco): il gioco si ferma, si vede quanto è grave
 * e decide il mister se cambiarlo o tenerlo in campo. Chi resta rende meno, può peggiorare e starà fuori di più.
 */
object InfortunioLive {
    enum class Gravita(val nome: String, val tacche: Int, val energia: Double, val rischioMinuto: Double) {
        LIEVE("Lieve", 1, 0.85, 0.005),
        MEDIA("Media", 2, 0.68, 0.014),
        GRAVE("Grave", 3, 0.50, 0.035),
        GRAVISSIMA("Gravissima", 4, 0.40, 1.0)
    }

    /** [giorni] di stop previsti adesso; [resta] = il mister può tenerlo in campo; [peggiorato] = era già in campo da infortunato. */
    data class Referto(val tipo: Infortuni.Tipo, val giorni: Int, val peggiorato: Boolean = false) {
        val gravita: Gravita get() = gravita(tipo, giorni)
        val resta: Boolean get() = !peggiorato && gravita != Gravita.GRAVISSIMA && tipo !in FERMI
        val testo: String get() = "${tipo.nome} · ${Infortuni.testoGiorni(giorni)}"
    }

    /** Con questi non ci si regge in piedi, o è pericoloso continuare. */
    private val FERMI = setOf(Infortuni.Tipo.FRATTURA, Infortuni.Tipo.CROCIATO, Infortuni.Tipo.TRAUMA_CRANICO, Infortuni.Tipo.SPALLA)

    fun gravita(t: Infortuni.Tipo, giorni: Int): Gravita = when {
        t == Infortuni.Tipo.FRATTURA || t == Infortuni.Tipo.CROCIATO || giorni > 60 -> Gravita.GRAVISSIMA
        giorni > 28 -> Gravita.GRAVE
        giorni > 9 -> Gravita.MEDIA
        else -> Gravita.LIEVE
    }

    /** Il referto dal giocatore come esce da [Infortuni.inPartita]. */
    fun referto(p: Player): Referto = Referto(Infortuni.info(p)?.tipo ?: Infortuni.Tipo.BOTTA, p.injuredRounds.coerceAtLeast(1))

    /** Giorni di stop se è rimasto in campo [minuti] minuti: fino all'80% in più in una partita intera. */
    fun dopoAverGiocato(r: Referto, minuti: Int): Referto = r.copy(giorni = Math.round(r.giorni * (1.0 + 0.8 * minuti.coerceIn(0, 90) / 90.0)).toInt().coerceAtLeast(1))

    /** Non ce la fa più: lo stesso infortunio, ma più lungo della metà. */
    fun peggiora(r: Referto): Referto = r.copy(giorni = (r.giorni * 3 + 1) / 2, peggiorato = true)
}
