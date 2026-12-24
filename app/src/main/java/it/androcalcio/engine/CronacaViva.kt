package it.androcalcio.engine

import kotlin.random.Random

/**
 * Telecronaca viva (09/12, Marco: "almeno 100 frasi coerenti con le azioni, più varia").
 * - [reazione]: frase sull'episodio appena successo (gol, parata, tiro fuori, cartellino, fuorigioco, VAR, infortunio, cambio).
 * - [azione]: racconto del gioco quando non succede niente di grosso, con chi ha la palla e dove.
 * Solo testo: usa il flusso rngI, non cambia mai i risultati.
 * {g} = protagonista, {s} = squadra, {c} = compagno, {m} = minuto.
 */
object CronacaViva {
    private fun <T> Random.uno(l: List<T>): T = l[nextInt(l.size)]
    private fun riempi(t: String, g: String, s: String, c: String, m: Int) =
        t.replace("{g}", g).replace("{s}", s).replace("{c}", c).replace("{m}", m.toString())

    val GOL = listOf(
        "{g} non perdona: pallone in fondo al sacco!",
        "Rete di {g}! Lo stadio viene giù!",
        "{g} la mette dentro con una freddezza impressionante.",
        "Gol! {g} trova l'angolino, imprendibile.",
        "{g} si libera in un fazzoletto e fulmina il portiere.",
        "Che rete di {g}! Il portiere resta immobile.",
        "{g} raccoglie e insacca: la difesa guarda.",
        "Il {s} esulta: firma {g}, gol meritato!",
        "{g} di prepotenza, il pallone si insacca sotto la traversa.",
        "Palla nell'angolo, {g} corre sotto la curva!",
        "{g} chiude l'azione corale del {s}: un gol da manuale.",
        "Tocco morbido di {g}, il pallone scavalca tutti e entra.",
        "{g} si fa trovare pronto sul secondo palo: gol facile facile.",
        "Il {s} passa con {g}: azione bellissima, conclusione perfetta.",
        "Esplode la panchina del {s}: {g} ha segnato!",
        "Al minuto {m} {g} lascia il segno: la partita cambia."
    )
    val PARATA = listOf(
        "Il portiere si allunga e toglie il pallone a {g}!",
        "{g} ci prova, ma il portiere è attento e blocca.",
        "Gran riflesso del portiere sul tiro di {g}!",
        "Respinta a mano aperta, {g} si mette le mani nei capelli.",
        "{g} calcia forte e centrale: il portiere fa sua la palla.",
        "Il portiere esce coi tempi giusti e chiude lo specchio a {g}.",
        "Colpo di reni del portiere, {g} non ci crede!",
        "{g} trova il portiere sulla sua strada: parata in due tempi.",
        "Il portiere devia in angolo il tiro di {g}.",
        "Tiro velenoso di {g}, il portiere ci arriva con la punta delle dita!",
        "Il portiere si tuffa sul palo giusto e ferma {g}.",
        "{g} prova la conclusione sul primo palo: il portiere non si fa sorprendere."
    )
    val FUORI = listOf(
        "{g} calcia alto, sopra la traversa.",
        "Tiro di {g} che sfila sul fondo, di poco a lato.",
        "{g} ci prova da lontano: troppo centrale e troppo alto.",
        "Che occasione per {g}! Il pallone esce a fil di palo.",
        "{g} colpisce male, la palla finisce in curva.",
        "{g} spara a lato: il {s} ci aveva creduto.",
        "Conclusione affrettata di {g}, nessun pericolo.",
        "{g} di testa, ma la palla esce di poco sopra la traversa.",
        "Il tiro di {g} si spegne sull'esterno della rete: qualcuno aveva già esultato.",
        "{g} solo davanti al portiere... e la manda fuori! Incredibile.",
        "Tentativo di {g} col piatto: la palla rotola a lato.",
        "{g} cerca il giro sul secondo palo, la palla non rientra."
    )
    val GIALLO = listOf(
        "Intervento in ritardo di {g}: l'arbitro estrae il giallo.",
        "{g} trattiene la maglia dell'avversario: ammonito.",
        "Giallo per {g}, entrata troppo decisa a centrocampo.",
        "{g} ferma il contropiede con un fallo tattico: cartellino giallo.",
        "{g} protesta troppo e l'arbitro lo ammonisce.",
        "Scivolata dura di {g}: giallo inevitabile.",
        "{g} entra con il piede alto: l'arbitro non ha dubbi, giallo.",
        "Ammonizione per {g}, ora dovrà stare attento.",
        "{g} perde la pazienza e si prende il giallo.",
        "Fallo da dietro di {g}: l'arbitro fischia e mostra il cartellino.",
        "{g} spende il giallo per fermare l'azione: fallo intelligente, ma costa caro.",
        "Gomitata involontaria di {g}? L'arbitro dice di no: giallo."
    )
    val ROSSO = listOf(
        "Rosso diretto per {g}! Il {s} resta in dieci.",
        "{g} va sotto la doccia: entrata da espulsione.",
        "Secondo giallo per {g}, l'arbitro indica gli spogliatoi.",
        "Espulso {g}: fallo da ultimo uomo, decisione netta.",
        "{g} esce a testa bassa, il {s} dovrà soffrire."
    )
    val FUORIGIOCO = listOf(
        "Bandierina alzata: {g} era partito in anticipo.",
        "{g} scatta oltre la linea, ma è in fuorigioco.",
        "Fuorigioco di {g}, la difesa era salita benissimo.",
        "Il guardalinee ferma tutto: {g} in posizione irregolare.",
        "{g} oltre l'ultimo difensore di un soffio: fuorigioco.",
        "La trappola del fuorigioco funziona ancora: fermato {g}."
    )
    val VAR = listOf(
        "L'arbitro va al monitor: si rivede l'azione.",
        "Silenzio sugli spalti, il VAR sta controllando.",
        "Check del VAR: c'è qualcosa da verificare in area.",
        "L'arbitro disegna il rettangolo con le mani: si va al VAR.",
        "Momenti di attesa: la sala VAR rivede le immagini."
    )
    val INFORTUNIO = listOf(
        "{g} resta a terra, entrano i medici.",
        "Brutto colpo per {g}, si tocca la caviglia.",
        "{g} chiede il cambio, non riesce a continuare.",
        "Gioco fermo: {g} è dolorante, entra la barella.",
        "Si ferma {g}, sembra un problema muscolare.",
        "Applausi del pubblico per {g} che lascia il campo."
    )
    val CAMBIO = listOf(
        "Cambio per il {s}: dentro forze fresche.",
        "L'allenatore del {s} prova a cambiare qualcosa.",
        "Sostituzione nel {s}: chi entra dovrà dare la scossa.",
        "Il {s} pesca dalla panchina, si cambia volto alla squadra.",
        "Mossa dalla panchina del {s}: vedremo se funziona."
    )

    // Gioco in corso, per zona e fase
    val COSTRUZIONE = listOf(
        "{s} costruisce dal basso, {g} chiede palla ai difensori.",
        "Giro palla paziente del {s}, {g} cerca il varco.",
        "{g} si abbassa a prendere il pallone e detta i tempi.",
        "Il {s} fa girare la palla da una fascia all'altra.",
        "{g} scarica su {c}, si ricomincia da dietro.",
        "Possesso prolungato del {s}, gli avversari aspettano.",
        "{g} alza la testa e cerca il lancio, ma nessuno si smarca.",
        "{s} prova a uscire palla al piede dalla propria metà campo.",
        "{g} temporeggia, poi appoggia corto su {c}.",
        "Il portiere del {s} gioca coi piedi, {g} riceve."
    )
    val CENTROCAMPO = listOf(
        "Battaglia a centrocampo, {g} vince il contrasto.",
        "{g} recupera palla e riparte di corsa.",
        "{g} si gira in mezzo a due avversari: che controllo!",
        "Duello fisico tra {g} e il suo marcatore, l'arbitro lascia correre.",
        "{g} verticalizza per {c}, ma il passaggio è lungo.",
        "Il {s} pressa alto, {g} è costretto a sbagliare.",
        "{g} smista il pallone come un regista navigato.",
        "Palla contesa, la prende {g} con il ginocchio.",
        "{g} cambia gioco con un lancio di cinquanta metri.",
        "Il {s} prova a guadagnare metri con {g}.",
        "{g} sbaglia l'appoggio, palla agli avversari.",
        "Ritmo alto: {g} e {c} si scambiano il pallone di prima."
    )
    val FASCIA = listOf(
        "{g} parte sulla fascia, salta l'uomo e arriva sul fondo.",
        "Cross di {g}, la difesa allontana di testa.",
        "{g} accelera sulla corsia, {c} lo segue in sovrapposizione.",
        "{g} prova il traversone, ma è troppo sul portiere.",
        "Il {s} spinge sulla destra: {g} vuole il cross.",
        "{g} rientra sul sinistro e cerca il secondo palo.",
        "Uno-due sulla fascia tra {g} e {c}: bella giocata.",
        "{g} si ferma, guarda in mezzo e torna indietro.",
        "Cross basso di {g}, nessuno arriva all'appuntamento.",
        "Il terzino chiude {g} in angolo: rimessa laterale."
    )
    val ATTACCO = listOf(
        "Il {s} si affaccia in area: {g} cerca lo spazio per il tiro.",
        "{g} punta il difensore, finta e controfinta!",
        "Pressione alta, {s}: gli avversari sono chiusi nella loro area.",
        "{g} entra in area palla al piede, poi il contrasto lo ferma.",
        "Palla filtrante per {g}, il difensore la intercetta all'ultimo.",
        "{g} prova la sponda per {c}: c'è un mischione in area!",
        "Calcio d'angolo per il {s}: {g} va a saltare.",
        "{g} cerca il dribbling al limite dell'area: c'è fallo!",
        "Punizione dal limite per il {s}: {g} sistema il pallone.",
        "Il {s} ci prova con insistenza, il gol sembra nell'aria.",
        "{g} difende palla spalle alla porta e aspetta i compagni.",
        "Contropiede del {s}! {g} corre verso l'area con {c} al fianco."
    )
    val DIFESA = listOf(
        "Chiusura perfetta di {g} in scivolata.",
        "{g} anticipa l'attaccante e spazza via.",
        "Il {s} si difende con ordine, le linee sono strette.",
        "{g} legge il passaggio e intercetta.",
        "Diagonale di {g}: il pericolo è sventato.",
        "{g} vince il duello aereo in area.",
        "Il {s} raddoppia sull'attaccante, {g} ruba palla.",
        "{g} la butta in fallo laterale: meglio non rischiare."
    )
    val PUBBLICO = listOf(
        "Il pubblico del {s} canta senza sosta.",
        "Fischi dagli spalti: i tifosi chiedono di più.",
        "Applausi per {g} dopo un recupero generoso.",
        "La curva accende la partita con un coro che fa tremare lo stadio.",
        "Brusio sugli spalti: si attende una giocata.",
        "Ola sugli spalti, l'atmosfera è da grande partita."
    )

    /** Frase sull'episodio; null se l'evento non si racconta. */
    fun reazione(e: MatchEvent, g: String, squadra: String, rng: Random): String? {
        val pool = when (e.type) {
            EventType.GOAL -> GOL
            EventType.SAVE -> PARATA
            EventType.MISS -> FUORI
            EventType.YELLOW -> GIALLO
            EventType.RED -> ROSSO
            EventType.OFFSIDE -> FUORIGIOCO
            EventType.VAR -> VAR
            EventType.INJURY -> INFORTUNIO
            EventType.SUB -> CAMBIO
            else -> return null
        }
        return riempi(rng.uno(pool), g, squadra, "", e.minute)
    }

    /**
     * Racconto del gioco in corso. [zona]: 0 propria metà, 1 centrocampo, 2 fascia, 3 attacco; -1 = sceglie da solo
     * secondo il possesso (chi tiene più palla attacca di più).
     */
    fun azione(squadra: String, g: String, c: String, minuto: Int, possesso: Int, rng: Random, zona: Int = -1): String {
        val z = if (zona >= 0) zona else {
            val r = rng.nextInt(100)
            when {
                r < 8 -> 5
                r < 22 -> 4
                r < 40 -> 0
                r < 65 -> 1
                r < 80 + (possesso - 50) / 5 -> 2
                else -> 3
            }
        }
        val pool = when (z) { 0 -> COSTRUZIONE; 1 -> CENTROCAMPO; 2 -> FASCIA; 3 -> ATTACCO; 4 -> DIFESA; else -> PUBBLICO }
        return riempi(rng.uno(pool), g, squadra, c, minuto)
    }

    /** Quante frasi ci sono in tutto (per il test). */
    val TOTALE: Int get() = listOf(GOL, PARATA, FUORI, GIALLO, ROSSO, FUORIGIOCO, VAR, INFORTUNIO, CAMBIO,
        COSTRUZIONE, CENTROCAMPO, FASCIA, ATTACCO, DIFESA, PUBBLICO).sumOf { it.size }
}
