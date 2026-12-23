package it.androcalcio.engine

import it.androcalcio.data.Player
import it.androcalcio.data.StoricoGiocatore

/** Storico di abilità e potenziale: una riga solo quando uno dei due valori cambia. */
object StoricoValori {
    /** Riga da scrivere per [p] al [giorno], o null se i valori sono uguali all'ultima registrata [ultima]. */
    fun nuovaRiga(ultima: StoricoGiocatore?, p: Player, giorno: Long): StoricoGiocatore? =
        if (ultima != null && ultima.overall == p.overall && ultima.potential == p.potential) null
        else StoricoGiocatore(p.id, giorno, p.overall, p.potential)

    /** Un punto del grafico: giorno, abilità e potenziale stimato (null = nessuna stima). */
    data class Punto(val giorno: Long, val overall: Int, val potenzialeStimato: Int?)

    /**
     * Punti del grafico: lo storico più il valore di oggi se diverso dall'ultimo. Il potenziale vero non esce mai:
     * ogni punto usa la forbice dello staff ([conoscenza], null = nessuna valutazione) con l'errore fisso del giocatore.
     */
    fun punti(storico: List<StoricoGiocatore>, p: Player, oggi: Long, conoscenza: Int?): List<Punto> {
        val righe = storico.sortedBy { it.giorno }.toMutableList()
        if (righe.isEmpty() || righe.last().overall != p.overall || righe.last().potential != p.potential)
            righe += StoricoGiocatore(p.id, maxOf(oggi, righe.lastOrNull()?.giorno ?: oggi), p.overall, p.potential)
        return righe.map { r ->
            val f = conoscenza?.let { Conoscenza.forbice(r.potential, r.overall, it, p.id) }
            Punto(r.giorno, r.overall, f?.let { (it.first + it.last) / 2 })
        }
    }
}
