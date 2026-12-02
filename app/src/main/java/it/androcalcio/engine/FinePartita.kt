package it.androcalcio.engine

/**
 * Lavoro 9b-c: testi della schermata di fine partita (esito, giudizio dei tifosi, consiglio del vice)
 * e conferenza stampa (domande con tre risposte, effetto su morale della squadra e umore della curva).
 * Solo calcoli, nessuna grafica.
 */
object FinePartita {
    enum class Esito(val scritta: String) { VITTORIA("VITTORIA"), PAREGGIO("PAREGGIO"), SCONFITTA("SCONFITTA") }

    fun esito(gf: Int, gs: Int): Esito = when {
        gf > gs -> Esito.VITTORIA
        gf == gs -> Esito.PAREGGIO
        else -> Esito.SCONFITTA
    }

    /** Giudizio dei tifosi: dipende da risultato, scarto, derby e umore della curva (0..100). */
    fun giudizioTifosi(gf: Int, gs: Int, derby: Boolean, umore: Int): String {
        val diff = gf - gs
        return when {
            derby && diff > 0 -> "La curva canta fino a notte: il derby è nostro!"
            derby && diff < 0 -> "Derby perso: la curva gira le spalle alla squadra."
            diff >= 3 -> "Spettacolo! I tifosi chiedono la foto con tutta la squadra."
            diff > 0 && umore < 35 -> "Vittoria, ma la curva resta fredda: servono altri risultati."
            diff > 0 -> "Applausi convinti: i tifosi tornano a casa contenti."
            diff == 0 && gf == 0 -> "Qualche fischio: poche emozioni e zero gol."
            diff == 0 -> "Un punto a testa: i tifosi si dividono."
            diff <= -3 -> "Contestazione: cori duri contro squadra e allenatore."
            umore >= 70 -> "Sconfitta, ma la curva incoraggia: \"Rialziamoci!\""
            else -> "Mugugni sugli spalti: i tifosi si aspettano di più."
        }
    }

    /** Consiglio del vice per la prossima partita, dai numeri della partita (tiri, possesso, gol subiti, reparto peggiore). */
    fun consiglio(gf: Int, gs: Int, tiriFatti: Int, tiriSubiti: Int, possesso: Int, repartoPeggiore: String?): String = when {
        gs >= 3 -> "Abbiamo preso troppi gol: proviamo una mentalità più difensiva o un difensore in più."
        tiriFatti <= 4 -> "Tiriamo troppo poco: serve un attaccante in più o una mentalità più offensiva."
        possesso < 40 -> "Abbiamo lasciato il pallone agli altri: rinforziamo il centrocampo."
        tiriSubiti >= tiriFatti + 6 -> "Rischiamo troppo: alziamo il pressing o abbassiamo la linea."
        gf > gs && repartoPeggiore == null -> "Squadra in forma: squadra che vince non si cambia."
        repartoPeggiore != null -> "Il reparto più in difficoltà è $repartoPeggiore: valuta un cambio nella formazione."
        else -> "Partita equilibrata: lavoriamo sulla condizione in settimana."
    }

    /** Reparto con la media voti più bassa (sotto 5,8), oppure null. Ruoli P, D, C, A. */
    fun repartoPeggiore(voti: List<Pair<String, Double>>): String? = voti.groupBy({ it.first }, { it.second })
        .mapValues { (_, v) -> v.average() }.filter { it.value < 5.8 }.minByOrNull { it.value }?.key?.let {
            when (it) { "P" -> "la porta"; "D" -> "la difesa"; "C" -> "il centrocampo"; else -> "l'attacco" }
        }

    // ---- Conferenza stampa ----

    data class Risposta(val testo: String, val morale: Int, val tifosi: Int)
    data class Domanda(val giornalista: String, val testo: String, val risposte: List<Risposta>)

    /** Due o tre domande in base al risultato; tre risposte ciascuna (calma, grinta, critica). */
    fun domande(mia: String, avversario: String, gf: Int, gs: Int, derby: Boolean, migliore: String?): List<Domanda> {
        val e = esito(gf, gs)
        val l = mutableListOf<Domanda>()
        l += when (e) {
            Esito.VITTORIA -> Domanda("Gazzetta", "Mister, vittoria contro $avversario. Che partita è stata?", listOf(
                Risposta("Meritata: i ragazzi hanno dato tutto.", 3, 1),
                Risposta("Bene, ma restiamo con i piedi per terra.", 1, 0),
                Risposta("Abbiamo sofferto troppo, non sono contento.", -2, -1)))
            Esito.PAREGGIO -> Domanda("Corriere", "Un pareggio con $avversario: bicchiere mezzo pieno o mezzo vuoto?", listOf(
                Risposta("Mezzo pieno: punto prezioso.", 2, 0),
                Risposta("Potevamo vincerla, peccato.", 0, 1),
                Risposta("Mezzo vuoto: così non basta.", -2, -1)))
            Esito.SCONFITTA -> Domanda("Tuttosport", "Sconfitta contro $avversario. Cosa non ha funzionato?", listOf(
                Risposta("La colpa è mia, i ragazzi hanno dato tutto.", 2, 1),
                Risposta("Episodi sfortunati, ripartiamo subito.", 1, 0),
                Risposta("Qualcuno non era concentrato, ne parleremo.", -3, 1)))
        }
        if (derby) l += Domanda("Radio locale", "Che cosa significa questo derby per la città?", listOf(
            Risposta("È la partita dei tifosi: la dedico a loro.", 1, 3),
            Risposta("Vale tre punti come le altre.", 0, -2),
            Risposta("Ci sono partite più importanti.", -1, -3)))
        if (migliore != null) l += Domanda("TV", "$migliore è stato il migliore in campo. Un giudizio?", listOf(
            Risposta("Un campione: merita la Nazionale.", 2, 1),
            Risposta("Bravo, ma deve continuare così.", 1, 0),
            Risposta("Ha fatto il suo dovere, niente di più.", -1, 0)))
        else l += Domanda("Web", "Prossima partita: come la prepara?", listOf(
            Risposta("Con fiducia: siamo sulla strada giusta.", 1, 1),
            Risposta("Lavoreremo in silenzio.", 0, 0),
            Risposta("Cambierò qualcosa in squadra.", -1, 0)))
        return l
    }

    /** Somma degli effetti delle risposte scelte, limitata (morale -5..+5, tifosi -5..+5). */
    fun effetto(scelte: List<Risposta>): Pair<Int, Int> =
        scelte.sumOf { it.morale }.coerceIn(-5, 5) to scelte.sumOf { it.tifosi }.coerceIn(-5, 5)
}
