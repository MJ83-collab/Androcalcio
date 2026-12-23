package it.androcalcio.engine

import it.androcalcio.data.Player

/**
 * Interazione in partita (lavoro 12 di Marco, 09/12): urla dalla panchina e parole ai singoli giocatori.
 * Effetti piccoli e a tempo, solo per la squadra che li usa (la tua): nessun numero casuale in più,
 * quindi le partite del computer restano identiche.
 */
object Urli {
    /** Minuti tra un urlo e l'altro. */
    const val PAUSA = 10
    /** Minuti di effetto di un urlo. */
    const val DURATA = 6
    /** Minuti di effetto di una parola al singolo (carica o calo sul tiro). */
    const val DURATA_PAROLA = 15

    /**
     * attacco: occasioni create; subito: occasioni concesse (sotto 1 = meno); possesso; fatica (sopra 1 = si stancano di più).
     */
    enum class Urlo(val nome: String, val grido: String, val spiega: String,
                    val attacco: Double, val subito: Double, val possesso: Double, val fatica: Double) {
        ATTACCATE("Attaccate!", "Tutti avanti, attaccate!", "Più occasioni per noi, ma ne concediamo qualcuna in più.", 1.12, 1.06, 1.0, 1.05),
        DIFENDETE("Tutti dietro!", "Stringete, tutti dietro!", "Concediamo meno, ma attacchiamo meno.", 0.90, 0.88, 0.97, 1.0),
        PALLA("Teniamo palla", "Calma, fate girare la palla!", "Più possesso e meno fatica, un po' meno pericolosi.", 0.97, 0.96, 1.10, 0.95),
        PRESSATE("Pressate!", "Pressate, aggrediteli!", "Più palloni recuperati, ma si stancano di più.", 1.04, 0.97, 1.08, 1.20),
        CONCENTRATI("Concentrazione!", "Concentrati, non regaliamo niente!", "Meno occasioni concesse, il resto uguale.", 1.0, 0.93, 1.0, 1.0),
        REAGITE("Su la testa, reagite!", "Su la testa! Non è finita!", "Dopo un gol subito scuote la squadra: più era abbattuta, più serve. Altrimenti una piccola carica.", 1.03, 1.0, 1.01, 1.03)
    }

    enum class Parola(val nome: String, val spiega: String) {
        BRAVO("👏 Complimenti", "Funziona se sta giocando bene (voto 6,5 o più)."),
        SVEGLIA("😠 Svegliati!", "Se gioca male e ha il morale alto si accende; con il morale basso si abbatte."),
        CALMA("🤚 Calmati", "Se è ammonito o aggressivo rischia meno cartellini."),
        TIRA("🎯 Tira di più", "Cercherà la porta più spesso."),
        PASSA("🔁 Passala di più", "Tirerà meno e cercherà i compagni.")
    }

    /** Esito di una parola: testo, variazione del morale, fattore sul suo tiro in porta, peso nella scelta di chi tira. */
    data class Esito(val testo: String, val morale: Int, val gol: Double = 1.0, val pesoTiro: Double? = null, val calmo: Boolean = false)

    fun esito(p: Parola, g: Player, voto: Double, gialli: Int): Esito = when (p) {
        Parola.BRAVO -> if (voto >= 6.5) Esito("${g.name} apprezza i complimenti: gioca ancora più sicuro.", 3, 1.08)
            else Esito("${g.name} non capisce i complimenti: sa di giocare male.", 0)
        Parola.SVEGLIA -> when {
            voto >= 6.5 -> Esito("${g.name} si offende: stava giocando bene.", -3, 0.95)
            g.morale >= 50 -> Esito("${g.name} reagisce e si accende.", 1, 1.10)
            else -> Esito("${g.name} si abbatte ancora di più.", -3, 0.92)
        }
        Parola.CALMA -> if (gialli >= 1 || g.ag >= 70) Esito("${g.name} abbassa i toni: rischia meno cartellini.", 0, calmo = true)
            else Esito("${g.name} era già tranquillo.", 0)
        Parola.TIRA -> Esito("${g.name} cercherà di più la porta.", 0, pesoTiro = 1.6)
        Parola.PASSA -> Esito("${g.name} cercherà di più i compagni.", 0, pesoTiro = 0.5)
    }
}
