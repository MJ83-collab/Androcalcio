package it.androcalcio.engine

import it.androcalcio.data.Player

/**
 * Raccomandazione dell'osservatore come Football Manager (Marco 07/12): un voto (A+ … D) e un giudizio
 * su cosa sarebbe il giocatore nella TUA rosa, confrontato con i giocatori che hai nello stesso ruolo.
 */
object Raccomandazione {
    data class Giudizio(val voto: String, val testo: String, val peso: Int)   // peso: per ordinare (più alto = meglio)

    /** Quanti titolari per ruolo contano come "undici tipo". */
    private fun titolari(ruolo: String) = when (ruolo) { "P" -> 1; "D" -> 4; "C" -> 4; else -> 2 }

    fun valuta(p: Player, forbice: IntRange?, rosa: List<Player>): Giudizio {
        val stessi = rosa.filter { it.role == p.role && it.id != p.id }.map { it.overall }.sortedDescending()
        val n = titolari(p.role)
        val migliore = stessi.firstOrNull() ?: 0
        val sogliaTit = stessi.getOrNull(n - 1) ?: 0
        val sogliaPan = stessi.getOrNull(2 * n - 1) ?: 0
        val futuro = if (forbice != null && p.age <= 23) maxOf(p.overall, (forbice.first + forbice.last) / 2) else p.overall
        return when {
            p.overall >= migliore + 3 -> Giudizio("A+", "Giocatore chiave: il migliore nel suo ruolo", 6)
            p.overall >= sogliaTit -> Giudizio("A", "Titolare subito", 5)
            futuro >= sogliaTit && p.age <= 23 -> Giudizio("B+", "Giovane che può diventare titolare", 4)
            p.overall >= sogliaPan -> Giudizio("B", "Utile per la rotazione", 3)
            futuro >= sogliaPan && p.age <= 23 -> Giudizio("C", "Prospetto da far crescere", 2)
            else -> Giudizio("D", "Non migliora la rosa", 1)
        }
    }
}
