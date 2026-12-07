package it.androcalcio.engine

import it.androcalcio.data.Player

/**
 * Calci piazzati personalizzati (miglioria 7, 07/12): per la tua squadra scegli dove va il cross dell'angolo,
 * l'uomo di riferimento in area e come si batte la punizione. Lo schema conta davvero, ma con misura:
 * il fattore (0,85-1,15) dipende da quanto i giocatori scelti sono adatti, così uno schema sbagliato fa danni
 * e uno ben fatto aiuta, senza stravolgere la taratura. Con un cross il gol va a chi colpisce, non a chi batte.
 */
object PiazzatiPersonali {
    enum class Angolo(val nome: String, val spiega: String, val aereo: Boolean) {
        PRIMO_PALO("Primo palo", "Cross teso sul primo palo per una deviazione: serve uno rapido e coraggioso.", true),
        SECONDO_PALO("Secondo palo", "Palla alta sul secondo palo: serve uno alto e forte di testa.", true),
        CENTRO("Centro dell'area", "Cross al dischetto dove si buttano in tanti: serve il miglior colpitore di testa.", true),
        CORTO("Schema corto", "Passaggio corto e cross da posizione migliore: serve un battitore che sa passare.", false),
        LIMITE("Al limite", "Palla rasoterra fuori area per il tiro al volo: serve un buon tiratore.", false)
    }

    enum class Punizione(val nome: String, val spiega: String) {
        DIRETTA("Tiro diretto", "Il battitore calcia in porta sopra la barriera."),
        CROSS("Cross in area", "Palla alta in area per l'uomo di riferimento."),
        DUE_TOCCHI("Due tocchi", "Tocco laterale e tiro del compagno: la barriera resta spiazzata.")
    }

    data class Piano(val angolo: Angolo = Angolo.CENTRO, val riferimentoId: Long = 0L, val punizione: Punizione = Punizione.DIRETTA) {
        fun codifica() = "${angolo.name}|$riferimentoId|${punizione.name}"
        companion object {
            fun decodifica(s: String?): Piano? {
                val c = s?.split("|") ?: return null
                if (c.size < 3) return null
                return Piano(Angolo.values().firstOrNull { it.name == c[0] } ?: Angolo.CENTRO, c[1].toLongOrNull() ?: 0L,
                    Punizione.values().firstOrNull { it.name == c[2] } ?: Punizione.DIRETTA)
            }
        }
    }

    /** Bravura di testa 1..99: qualità più altezza (un metro e novanta vale tanto). */
    fun testa(p: Player): Int = ((p.qu + p.fi) / 2 + (Fisico.altezza(p) - 180) * 2).coerceIn(1, 99)

    /** L'uomo di riferimento: quello scelto se è in campo, altrimenti il migliore di testa (portiere escluso, battitore escluso). */
    fun riferimento(piano: Piano, xi: List<Player>, battitore: Player?): Player? =
        xi.firstOrNull { it.id == piano.riferimentoId && it.id != battitore?.id && it.role != "P" }
            ?: xi.filter { it.role != "P" && it.id != battitore?.id }.maxByOrNull { testa(it) }

    private fun adatto(v: Int) = ((v - 60) / 100.0)   // 40 → -0,2 ; 80 → +0,2

    /** Fattore sulla probabilità di gol del piazzato (0,85..1,15). */
    fun fattore(piano: Piano, angolo: Boolean, battitore: Player, rif: Player?): Double {
        val v = if (angolo) when (piano.angolo) {
            Angolo.PRIMO_PALO -> adatto(((rif?.ve ?: 50) + (rif?.ag ?: 50)) / 2) * 0.5 + adatto(battitore.pa) * 0.4
            Angolo.SECONDO_PALO -> adatto(rif?.let { testa(it) } ?: 50) * 0.6 + adatto(battitore.pa) * 0.3
            Angolo.CENTRO -> adatto(rif?.let { testa(it) } ?: 50) * 0.7 + adatto(battitore.pa) * 0.2
            Angolo.CORTO -> adatto(battitore.pa) * 0.6 + adatto(rif?.let { testa(it) } ?: 50) * 0.3
            Angolo.LIMITE -> adatto(rif?.ti ?: 50) * 0.8
        } else when (piano.punizione) {
            Punizione.DIRETTA -> adatto(battitore.ti) * 0.5
            Punizione.CROSS -> adatto(rif?.let { testa(it) } ?: 50) * 0.6 + adatto(battitore.pa) * 0.3
            Punizione.DUE_TOCCHI -> adatto(rif?.ti ?: 50) * 0.5 + adatto(battitore.pa) * 0.3
        }
        return (1.0 + v * 0.75).coerceIn(0.85, 1.15)
    }

    /** Chi segna se è gol: con il cross o lo schema a due, l'uomo di riferimento; col tiro diretto, il battitore. */
    fun marcatore(piano: Piano, angolo: Boolean, battitore: Player, rif: Player?): Player =
        if (angolo || piano.punizione != Punizione.DIRETTA) rif ?: battitore else battitore

    /** Punto dove arriva il pallone nella scena (prima del tiro), per chi attacca verso destra se [casa]. */
    fun puntoCross(piano: Piano, angolo: Boolean, casa: Boolean, yBandierina: Float): Pair<Float, Float> {
        val vicino = if (yBandierina < 0.5f) 0.42f else 0.58f   // primo palo: dalla parte della bandierina
        val lontano = 1f - vicino
        val (x, y) = if (angolo) when (piano.angolo) {
            Angolo.PRIMO_PALO -> 0.96f to vicino
            Angolo.SECONDO_PALO -> 0.955f to lontano
            Angolo.CENTRO -> 0.9f to 0.5f
            Angolo.CORTO -> 0.9f to (if (yBandierina < 0.5f) 0.2f else 0.8f)
            Angolo.LIMITE -> 0.82f to 0.5f
        } else when (piano.punizione) {
            Punizione.CROSS -> 0.93f to 0.5f
            else -> 0.0f to 0.0f
        }
        return (if (casa) x else 1f - x) to y
    }
}
