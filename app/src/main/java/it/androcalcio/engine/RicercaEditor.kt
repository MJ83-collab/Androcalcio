package it.androcalcio.engine

import it.androcalcio.data.Player

/**
 * Ricerca giocatori nell'Editor (Marco 09/12): per nome su tutto il gioco, con l'ordine "Più potenziale".
 * Senza nome e senza l'ordine per potenziale non mostra niente (sarebbero migliaia di righe).
 */
object RicercaEditor {
    const val MAX = 40
    const val MIN_LETTERE = 2

    /** Più potenziale in cima; a parità, il valore più alto e poi il più giovane. */
    private val perPotenziale = compareByDescending<Player> { it.potential }.thenByDescending { it.overall }.thenBy { it.age }
    private val perValore = compareByDescending<Player> { it.overall }.thenByDescending { it.potential }

    fun cerca(tutti: List<Player>, clubValidi: Set<Long>, nome: String, potenziale: Boolean): List<Player> {
        val q = nome.trim()
        if (q.length < MIN_LETTERE && !potenziale) return emptyList()
        return tutti.asSequence()
            .filter { it.teamId in clubValidi }
            .filter { q.length < MIN_LETTERE || it.name.contains(q, ignoreCase = true) }
            .sortedWith(if (potenziale) perPotenziale else perValore)
            .take(MAX).toList()
    }
}
