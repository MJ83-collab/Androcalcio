package it.androcalcio.engine

/**
 * PresidenteMomenti (lavoro 9, passo 3, decisione 117): compare solo nei momenti chiave e parla secondo la Proprietà
 * (tipo e parametri del lavoro 7). Solo dati e testi: nessun effetto sul gioco.
 * I momenti già mostrati stanno in `stato`, chiave [KEY_VISTI], voci separate da `|`.
 */
object PresidenteMomenti {
    const val KEY_VISTI = "presidente_visti"

    enum class Momento(val titolo: String) {
        TROFEO("Complimenti!"), INIZIO("Inizio stagione"), MERCATO("Mercato di gennaio"), FIDUCIA("Il presidente vuole parlarti")
    }

    /** Tutto ciò che serve per decidere e per scrivere il messaggio. */
    data class Contesto(
        val stagione: String, val giornata: Int, val finestraInvernale: Boolean,
        val fiducia: Int, val soglia: Int,
        val trofeo: String? = null,        // competizione vinta la stagione scorsa dalla tua squadra
        val obiettivo: String = "",        // es. "Zona alta: entro il 5º posto"
        val budget: String = ""
    )

    data class Messaggio(val momento: Momento, val chiave: String, val testo: String)

    /** Giornate di campionato giocate = giornata - 1: a 1 la stagione non è ancora partita. */
    private fun inizioStagione(c: Contesto) = c.giornata <= 1

    /** Il primo momento non ancora visto, in ordine: trofeo, inizio stagione, mercato, fiducia bassa. */
    fun momento(c: Contesto, visti: Set<String>): Pair<Momento, String>? {
        if (c.trofeo != null && inizioStagione(c)) {
            val k = "TROFEO@${c.stagione}"; if (k !in visti) return Momento.TROFEO to k
        }
        if (inizioStagione(c) && c.obiettivo.isNotBlank()) {
            val k = "INIZIO@${c.stagione}"; if (k !in visti) return Momento.INIZIO to k
        }
        if (c.finestraInvernale) {
            val k = "MERCATO@${c.stagione}"; if (k !in visti) return Momento.MERCATO to k
        }
        if (c.fiducia < c.soglia + 12) {
            val k = "FIDUCIA@${c.stagione}@${c.giornata / 10}"; if (k !in visti) return Momento.FIDUCIA to k
        }
        return null
    }

    fun messaggio(c: Contesto, p: Proprieta.Dati, visti: Set<String>): Messaggio? {
        val (m, k) = momento(c, visti) ?: return null
        return Messaggio(m, k, testo(m, p.tipo, c))
    }

    fun testo(m: Momento, t: Proprieta.Tipo, c: Contesto): String {
        val ob = c.obiettivo.ifBlank { "fate bene" }
        val tr = c.trofeo ?: "il titolo"
        return when (m) {
            Momento.TROFEO -> when (t) {
                Proprieta.Tipo.SUGAR_DADDY -> "$tr! Bravo. Ora però si vince ancora: non ho speso tutto questo per fermarmi qui."
                Proprieta.Tipo.FUFFAGURU -> "$tr! L'avevo annunciato a tutti. Adesso prepariamo il tour mondiale del club."
                Proprieta.Tipo.FONDO -> "$tr: il valore del marchio sale. Il consiglio è soddisfatto, continuiamo con i conti in ordine."
                Proprieta.Tipo.FAMIGLIA -> "$tr! Mio padre sarebbe orgoglioso. Il club ha una storia: oggi l'hai arricchita."
                Proprieta.Tipo.AZIONARIATO -> "$tr! I soci sono in festa in tutta la città. Questo è il premio di tutti, non solo nostro."
                Proprieta.Tipo.IMPRENDITORE -> "$tr! In paese non si parla d'altro. Offro io la cena alla squadra."
            }
            Momento.INIZIO -> when (t) {
                Proprieta.Tipo.SUGAR_DADDY -> "Ho messo i soldi, ora voglio i risultati. L'obiettivo è chiaro: $ob. Niente scuse."
                Proprieta.Tipo.FUFFAGURU -> "Quest'anno cambierà tutto, fidati! Per ora l'obiettivo è $ob, poi vedremo cosa si inventa il marketing."
                Proprieta.Tipo.FONDO -> "Il piano dell'anno è approvato. Obiettivo sportivo: $ob. Bilancio sotto controllo, grazie."
                Proprieta.Tipo.FAMIGLIA -> "Siamo qui da sempre e ci saremo ancora. Quest'anno ci chiediamo: $ob. Con calma e con orgoglio."
                Proprieta.Tipo.AZIONARIATO -> "I soci ti ringraziano per la fiducia. Cosa speriamo: $ob. E guarda anche ai ragazzi del vivaio."
                Proprieta.Tipo.IMPRENDITORE -> "Ho investito quel che potevo. L'obiettivo realistico è $ob. Poi si vede, come sempre sul campo."
            }
            Momento.MERCATO -> when (t) {
                Proprieta.Tipo.SUGAR_DADDY -> "Se serve un rinforzo, dimmelo. Il portafoglio è aperto, ma voglio un nome importante."
                Proprieta.Tipo.FUFFAGURU -> "Ho sentito un procuratore... un grande nome in arrivo! Forse. Tu intanto guarda le tue strade."
                Proprieta.Tipo.FONDO -> "Mercato di riparazione: operazioni solo se migliorano il valore della rosa. Attenzione agli ingaggi."
                Proprieta.Tipo.FAMIGLIA -> "Se manca qualcosa, parliamone. Ma non buttiamo via soldi: le fondamenta sono buone."
                Proprieta.Tipo.AZIONARIATO -> "Pochi soldi in cassa: meglio un talento giovane che una vecchia gloria. Pensa al vivaio."
                Proprieta.Tipo.IMPRENDITORE -> "Ho un budget limitato, ma un'occasione si valuta sempre. Cerca l'affare giusto, non il nome famoso."
            }
            Momento.FIDUCIA -> when (t) {
                Proprieta.Tipo.SUGAR_DADDY -> "Mi sto spazientendo. Ti ho dato tutto: se i risultati non arrivano, cambio allenatore."
                Proprieta.Tipo.FUFFAGURU -> "Sui giornali si parla male di noi. Fa' qualcosa, o dovrò dire che è colpa tua."
                Proprieta.Tipo.FONDO -> "Gli investitori sono preoccupati. Servono segnali concreti nelle prossime partite."
                Proprieta.Tipo.FAMIGLIA -> "Non ti nascondo che sono in pena. Ho fiducia in te, ma la gente comincia a chiedere."
                Proprieta.Tipo.AZIONARIATO -> "I soci si fanno sentire in assemblea. Parla con la squadra: serve una reazione."
                Proprieta.Tipo.IMPRENDITORE -> "Al bar non si parla d'altro. Io ti difendo, ma ho bisogno di punti."
            }
        }
    }

    fun codificaVisti(s: Set<String>): String = s.joinToString("|")
    fun decodificaVisti(t: String?): Set<String> = t.orEmpty().split('|').filter { it.isNotBlank() }.toSet()

    /** Disegno in pixel 12x17 del presidente. Lettere: H capelli, S pelle, A giacca, W camicia, T cravatta, K scarpe, . vuoto. */
    val DISEGNO: List<String> = listOf(
        "....HHHH....",
        "...HHHHHH...",
        "...HSSSSH...",
        "...SSSSSS...",
        "....SSSS....",
        "...AWWWWA...",
        ".AAAAWTWAAA.",
        ".AAAAATAAAA.",
        ".SAAAATAAAAS",
        ".AAAAATAAAA.",
        "..AAAAAAAA..",
        "..AAAAAAAA..",
        "...AAAAAA...",
        "...AA..AA...",
        "...AA..AA...",
        "...KK..KK...",
        "..KKK..KKK.."
    )
}
