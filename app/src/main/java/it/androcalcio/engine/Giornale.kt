package it.androcalcio.engine

import kotlin.random.Random

/**
 * Giornale sportivo: titoli e pagelle della tua ultima partita.
 * Lavoro 109 (Marco 14/12: "stampa più varia, aggressiva e ironica"): quattro testate con un tono ciascuna,
 * tanti titoli per ogni risultato, occhiello, editoriale firmato e pagelle con commenti pungenti (il peggiore nel mirino).
 */
object Giornale {
    data class Edizione(
        val titolo: String, val sommario: String, val pagelle: List<Pagella>,
        val testata: String = TESTATE[0].nome, val occhiello: String = "", val editoriale: String = "", val firma: String = "",
        /** 21/12: foto della prima pagina (vedi [Scena]) e articolo di spalla "TITOLO|testo" (mercato, bomber, curiosità). */
        val scena: String = Scena.ESULTANZA.name, val spalla: String = ""
    )

    /** Foto della prima pagina, scelta in base a risultato e notizie. */
    enum class Scena { ESULTANZA, TIRO, PARATA, DISPERAZIONE, STRETTA, CARTELLINO, ACQUISTO, CESSIONE, ABBRACCIO, PANCHINA }

    /** Sceglie la foto: notizie di mercato (a volte), poi risultato ed espulsioni. */
    fun scena(gf: Int, gs: Int, espulsi: Int, acquisti: List<String>, cessioni: List<String>, rng: Random): Scena = when {
        acquisti.isNotEmpty() && rng.nextInt(100) < 45 -> Scena.ACQUISTO
        cessioni.isNotEmpty() && rng.nextInt(100) < 45 -> Scena.CESSIONE
        espulsi > 0 && rng.nextInt(100) < 50 -> Scena.CARTELLINO
        gf > gs -> listOf(Scena.ESULTANZA, Scena.TIRO, Scena.ABBRACCIO, Scena.TIRO).random(rng)
        gf == gs -> listOf(Scena.STRETTA, Scena.PARATA, Scena.PANCHINA).random(rng)
        else -> listOf(Scena.DISPERAZIONE, Scena.PARATA, Scena.PANCHINA, Scena.DISPERAZIONE).random(rng)
    }

    /** Articolo di spalla: mercato prima di tutto, poi il bomber del giorno, altrimenti una curiosità ironica. */
    fun spalla(mia: String, marcatori: List<String>, acquisti: List<String>, cessioni: List<String>, rng: Random): String {
        acquisti.firstOrNull()?.let { n -> return "MERCATO|" + listOf(
            "Colpo $mia: arriva $n. Il presidente giura che \"è un investimento\", il commercialista sviene.",
            "$n è un nuovo giocatore di $mia. Prima dichiarazione: \"Ho sempre tifato per questa maglia\". Da ieri.",
            "Benvenuto $n: visite mediche superate, ora la parte difficile, imparare il nome dei compagni.").random(rng) }
        cessioni.firstOrNull()?.let { n -> return "MERCATO|" + listOf(
            "Addio $n: la piazza si divide tra chi piange e chi ha già cambiato la foto profilo.",
            "Ceduto $n. Il comunicato ringrazia \"per la professionalità\", che nel calcio vuol dire \"arrivederci\".",
            "$n fa le valigie: plusvalenza per il club, magliette invendute per lo store.").random(rng) }
        val g = marcatori.groupingBy { it }.eachCount().maxByOrNull { it.value }
        if (g != null) return "IL BOMBER|" + (if (g.value >= 2) listOf(
            "${g.key} firma una doppietta e chiede il pallone a fine gara. Il magazziniere dice di no.",
            "Doppietta di ${g.key}: i social impazziscono, il procuratore pure.")
            else listOf("${g.key} segna e corre sotto la curva. Il resto della squadra lo raggiunge con calma.",
            "Gol di ${g.key}: esultanza preparata da settimane, finalmente usata.",
            "${g.key} timbra il cartellino. Il fantacalcio ringrazia.")).random(rng)
        return "CURIOSITÀ|" + listOf(
            "Al bar dello stadio finiti i panini al 30': record stagionale.",
            "Il mascotte di $mia ha chiesto un rinnovo di contratto. Trattativa in corso.",
            "Allenamento a porte chiuse: dentro, dicono, si è visto addirittura un passaggio filtrante.",
            "Sondaggio dei tifosi: il 60% vorrebbe più gol, il 40% più parcheggi.",
            "Il magazziniere svela: \"Le maglie più sudate? Quelle della panchina, per il riscaldamento\".").random(rng)
    }

    data class Pagella(val nome: String, val voto: Double, val commento: String)

    enum class Tono { CLASSICO, FEROCE, IRONICO, TIFOSO }
    data class Testata(val nome: String, val sottotitolo: String, val tono: Tono, val firme: List<String>)
    val TESTATE = listOf(
        Testata("IL CORRIERE DEL PALLONE", "Quotidiano sportivo · edizione del dopo partita", Tono.CLASSICO, listOf("Gianni Brerazzi", "Mario Sconcerti Jr.")),
        Testata("LA GAZZETTA FEROCE", "Il giornale che non perdona", Tono.FEROCE, listOf("Tito Stroncatore", "Furio Bastonate")),
        Testata("IL FATTO CALCISTICO", "Satira, gol e altre disgrazie", Tono.IRONICO, listOf("Ugo Sarcasmi", "Lella Battutina")),
        Testata("LA VOCE DELLA CURVA", "Scritto dai tifosi, per i tifosi", Tono.TIFOSO, listOf("Er Capo Ultrà", "Il Bandierone"))
    )

    /** Testata del giorno: dopo una sconfitta escono più spesso quelle cattive. */
    fun testata(gf: Int, gs: Int, rng: Random): Testata {
        val pesi = when { gf < gs -> intArrayOf(2, 4, 3, 2); gf > gs -> intArrayOf(3, 1, 2, 4); else -> intArrayOf(3, 2, 3, 2) }
        var r = rng.nextInt(pesi.sum())
        for (i in TESTATE.indices) { r -= pesi[i]; if (r < 0) return TESTATE[i] }
        return TESTATE[0]
    }

    // Pagelle: tre commenti per fascia e per tono (si sceglie a caso)
    private val PAGELLE = mapOf(
        Tono.CLASSICO to listOf(listOf("Disastroso", "Da dimenticare", "Non pervenuto"), listOf("Opaco", "Sottotono", "Impreciso"),
            listOf("Sufficiente", "Ordinato", "Senza acuti"), listOf("Buono", "Concreto", "Affidabile"), listOf("Ottimo", "Brillante", "Trascinatore"),
            listOf("Immenso", "Fuoriclasse", "Da copertina")),
        Tono.FEROCE to listOf(listOf("Imbarazzante", "Restituisca lo stipendio", "Un pericolo pubblico"), listOf("Svogliato", "Turista in campo", "Lento come la burocrazia"),
            listOf("Il minimo sindacale", "Si è limitato a esserci", "Né carne né pesce"), listOf("Finalmente sveglio", "Si salva", "Uno dei pochi"),
            listOf("Ha trascinato i compagni", "Gli altri imparino", "Gigante tra i nani"), listOf("Un mostro", "Ha fatto tutto lui", "Da statua in piazza")),
        Tono.IRONICO to listOf(listOf("Ha visto la partita da vicino", "Cercasi dal 1' minuto", "Il pallone lo cerca ancora"),
            listOf("Presente, purtroppo", "Più selfie che tackle", "In campo col pilota automatico"), listOf("Sei politico", "Ha corso, almeno", "Comparsa di lusso"),
            listOf("Sorprendentemente utile", "Ha letto il copione", "Uno che ci crede"), listOf("Sta per chiedere l'aumento", "Show da prima serata", "Il procuratore ringrazia"),
            listOf("Già pronto il murale", "Anche la mamma dell'avversario applaude", "Da Pallone d'Oro (di cioccolato)")),
        Tono.TIFOSO to listOf(listOf("Vergogna!", "Togliti quella maglia", "Ma chi l'ha comprato?"), listOf("Così non va", "Più cuore!", "Svegliaaa"),
            listOf("Ci ha messo l'anima, poco altro", "Lottatore", "Passabile"), listOf("Uno di noi", "Maglia sudata", "Grinta vera"),
            listOf("Idolo", "Applausi dalla curva", "Lo vogliamo a vita"), listOf("LEGGENDA", "Coro dedicato", "Statua subito"))
    )
    private fun fascia(v: Double) = when { v >= 8.0 -> 5; v >= 7.0 -> 4; v >= 6.5 -> 3; v >= 6.0 -> 2; v >= 5.0 -> 1; else -> 0 }

    fun commento(v: Double, tono: Tono = Tono.CLASSICO, rng: Random? = null): String {
        val l = PAGELLE.getValue(tono)[fascia(v)]
        return if (rng == null) l[0] else l.random(rng)
    }

    // ---------- Titoli: 6+ varianti per situazione e per tono ----------
    private fun titoli(t: Tono, m: String, a: String, gf: Int, gs: Int, derby: Boolean): List<String> {
        val r = "$gf-$gs"; val ri = "$gs-$gf"
        return when {
            derby && gf > gs -> when (t) {
                Tono.FEROCE -> listOf("$a umiliato nel derby: $m padrone della città", "Derby senza storia, $a in ginocchio ($r)")
                Tono.IRONICO -> listOf("Derby: in casa $a cercano già un nuovo hobby", "$m vince il derby, $a vince il premio simpatia")
                Tono.TIFOSO -> listOf("LA CITTÀ È NOSTRA!", "Derby vinto, sfottò autorizzato per un anno")
                else -> listOf("Derby nostro! $m batte $a $r", "Il derby si tinge dei colori di $m")
            }
            derby && gf < gs -> when (t) {
                Tono.FEROCE -> listOf("Vergogna nel derby: $m si arrende a $a ($ri)", "Derby perso senza combattere: notte nera per $m")
                Tono.IRONICO -> listOf("Derby: $m regala la città ad $a, con il fiocco", "Per $m il derby era solo una partita, dicono")
                Tono.TIFOSO -> listOf("DERBY PERSO: NON CI FATE USCIRE DI CASA", "Chiediamo scusa alla città")
                else -> listOf("Derby amaro: $a piega $m $ri", "Il derby sorride ad $a")
            }
            gf - gs >= 3 -> when (t) {
                Tono.FEROCE -> listOf("$a asfaltato: $r e tanti saluti", "Massacro sportivo: $m non fa prigionieri ($r)")
                Tono.IRONICO -> listOf("$a chiede la sospensione per pietà: $r", "Ad $a resta il ricordo del calcio d'inizio")
                Tono.TIFOSO -> listOf("$r!!! CHE SPETTACOLO!", "Show in campo, festa in curva: $r")
                else -> listOf("Tris e oltre: $m travolge $a ($r)", "Goleada: $m dilaga contro $a")
            }
            gf > gs -> when (t) {
                Tono.FEROCE -> listOf("$m vince, ma che fatica contro $a ($r)", "Tre punti rubati? $m passa $r", "Vittoria sporca, ma vittoria: $r")
                Tono.IRONICO -> listOf("$m vince e nessuno sa bene come ($r)", "Miracolo laico: $m batte $a $r", "$m vince: l'allenatore tira un sospiro (e una sigaretta)")
                Tono.TIFOSO -> listOf("TRE PUNTI E TUTTI A CASA FELICI", "$m c'è! $r e avanti così", "Vinciamo noi: $r")
                else -> listOf("$m piega $a, $r", "Tre punti d'oro per $m ($r)", "$m supera $a")
            }
            gf == gs && gf == 0 -> when (t) {
                Tono.FEROCE -> listOf("Zero tiri, zero idee: 0-0 da denuncia", "Noia mortale: rimborsate il biglietto")
                Tono.IRONICO -> listOf("0-0: grande serata per chi dormiva in tribuna", "$m-$a: i portieri si annoiano, i tifosi pure")
                Tono.TIFOSO -> listOf("Zero a zero e zero emozioni", "Almeno non abbiamo perso")
                else -> listOf("Noia a reti bianche: $m-$a 0-0", "Pari senza gol tra $m e $a")
            }
            gf == gs -> when (t) {
                Tono.FEROCE -> listOf("Pareggio che non serve a nessuno: $r", "$m si accontenta: $r e poca ambizione")
                Tono.IRONICO -> listOf("$m-$a $r: tutti contenti, nessuno felice", "Pari e patta, come al bar")
                Tono.TIFOSO -> listOf("Un punto, ma potevamo vincerla", "$r: si poteva fare di più")
                else -> listOf("$m-$a $r: pari e patta", "Un punto a testa tra $m e $a")
            }
            gs - gf >= 3 -> when (t) {
                Tono.FEROCE -> listOf("DISFATTA. $a ne fa $gs a un $m senz'anima", "Crollo totale: qualcuno deve pagare", "Notte horror: $ri e nessuna scusa")
                Tono.IRONICO -> listOf("$m prova il calcio a porte aperte: $ri", "Il portiere di $m chiede il trasferimento in pallavolo", "$a ringrazia per l'ospitalità: $ri")
                Tono.TIFOSO -> listOf("VERGOGNATEVI", "Domani tutti al campo a chiedere spiegazioni", "$ri: non è la nostra squadra")
                else -> listOf("Crollo: $a travolge $m ($ri)", "Serata da incubo per $m")
            }
            else -> when (t) {
                Tono.FEROCE -> listOf("$m senza idee: $a vince $ri", "Altra sconfitta, altra figuraccia", "$m spento, $a ringrazia")
                Tono.IRONICO -> listOf("$m ci prova, $a ci riesce", "Sconfitta di misura, delusione su misura", "$m perde: tutto secondo i piani (degli altri)")
                Tono.TIFOSO -> listOf("Così non si va da nessuna parte", "Sconfitta. Ora tirate fuori gli attributi", "Ci vuole più grinta!")
                else -> listOf("$a batte $m $ri", "Stop per $m contro $a")
            }
        }
    }

    /** Titolo (compatibile con le schermate che chiamano senza testata: tono classico). */
    fun titolo(mia: String, avversario: String, gf: Int, gs: Int, derby: Boolean, tono: Tono = Tono.CLASSICO, rng: Random? = null): String {
        val l = titoli(tono, mia, avversario, gf, gs, derby)
        return if (rng == null) l[0] else l.random(rng)
    }

    private fun occhiello(t: Tono, gf: Int, gs: Int, rng: Random): String = when (t) {
        Tono.FEROCE -> if (gf < gs) listOf("ALLARME ROSSO", "PROCESSO ALLA SQUADRA", "SPOGLIATOIO SOTTO ACCUSA") else listOf("BENE, MA NON BASTA", "ATTENZIONE A ESALTARSI")
        Tono.IRONICO -> listOf("CRONACHE DAL PIANETA PALLONE", "NOTIZIE CHE NON VOLEVATE", "SPECIALE: IL CALCIO SPIEGATO MALE")
        Tono.TIFOSO -> if (gf >= gs) listOf("FORZA RAGAZZI", "LA CURVA HA PARLATO") else listOf("LA CURVA CHIEDE RISPETTO", "BASTA CHIACCHIERE")
        else -> listOf("LA PARTITA", "IL PUNTO", "CAMPIONATO")
    }.random(rng)

    private fun editoriale(t: Tono, m: String, gf: Int, gs: Int, migliore: Pagella?, peggiore: Pagella?, rng: Random): String {
        val top = migliore?.nome ?: "qualcuno"; val flop = peggiore?.nome ?: "qualcuno"
        return when (t) {
            Tono.FEROCE -> if (gf < gs) listOf(
                "Non è più tempo di alibi. $flop ha giocato come se avesse il parcheggio in doppia fila e l'allenatore guardava. Il presidente batta un colpo.",
                "Una squadra senza carattere, un allenatore senza idee, una difesa senza difensori. Il resto è contorno. $flop il simbolo della serata.",
                "Si parla di progetto, ma il progetto è perdere con stile. Oggi neanche lo stile. Qualcuno spieghi ai tifosi cosa sta succedendo.")
                else listOf("Vittoria, d'accordo. Ma se $m pensa di essere arrivato, si sbaglia di grosso. $flop è ancora un mistero.",
                "Tre punti che nascondono troppe crepe. $top ha tenuto in piedi la baracca, gli altri ringrazino.")
            Tono.IRONICO -> (if (gf > gs) listOf(
                "Vittoria di $m. Gli esperti in tv spiegano perché era prevedibile: peccato che ieri dicessero il contrario.",
                "$top in stato di grazia: l'allenatore lo ha già paragonato a un campione del passato. Quale, non si è capito.",
                "Tre punti e nessuna polemica. In redazione siamo preoccupati: di cosa scriviamo domani?",
                "Il presidente festeggia annunciando un nuovo progetto. Nessuno sa quale, ma tutti applaudono.")
                else if (gf < gs) listOf(
                "Il calcio è uno sport semplice: ventidue persone rincorrono un pallone e alla fine qualcuno dà la colpa all'arbitro. Oggi è toccato a $flop, che l'arbitro non era.",
                "Sconfitta di $m: l'allenatore parla di \"crescita\". Se cresce così, a maggio siamo in Promozione.",
                "Analisi tattica: $m ha scelto di difendere lo zero a zero. Purtroppo dal secondo minuto.")
                else listOf(
                "Pareggio: il risultato che mette d'accordo tutti, soprattutto chi voleva andare a casa presto.",
                "Un punto a testa. $top ci ha provato, $flop ci ha pensato.")) + listOf(
                "$top ha giocato così bene che il suo procuratore ha già chiamato tre volte. $flop invece ha chiamato un taxi al 60'.",
                "Fonti vicine allo spogliatoio rivelano che l'allenatore ha preparato la partita con la lavagnetta. Purtroppo era quella della spesa.",
                "Momento VAR della settimana: l'unica immagine nitida era quella dei tifosi che sbadigliavano.")
            Tono.TIFOSO -> if (gf >= gs) listOf("Noi ci siamo sempre, in casa e in trasferta. Oggi la squadra ci ha ripagato. $top, questo coro è per te!",
                "Avanti così ragazzi! La curva c'è, voi metteteci le gambe e il cuore.")
                else listOf("Abbiamo fatto chilometri per vedere questo? $flop, la maglia si suda. Domenica vogliamo vedere un'altra squadra.",
                "Siamo stanchi di scuse. Il tifo non si compra, il rispetto nemmeno. Fuori gli attributi!")
            else -> listOf("Partita ${if (gf > gs) "ben interpretata" else if (gf == gs) "equilibrata" else "da rivedere"}: $top il migliore, $flop sotto tono. Ora testa alla prossima.",
                "Il risultato ($gf-$gs) racconta bene la gara. Da $top segnali importanti, da $flop si attende di più.")
        }.random(rng)
    }

    fun sommario(gf: Int, gs: Int, migliore: Pagella?): String =
        (if (gf > gs) "Tre punti pesanti. " else if (gf == gs) "Un punto a testa. " else "Serata da dimenticare. ") +
            (migliore?.let { "Il migliore: ${it.nome} (${"%.1f".format(it.voto)})." } ?: "")

    private fun sommarioTono(t: Tono, gf: Int, gs: Int, migliore: Pagella?, peggiore: Pagella?, rng: Random): String {
        val base = sommario(gf, gs, migliore)
        val punta = peggiore?.takeIf { it.voto < 6.0 }?.let { p -> when (t) {
            Tono.FEROCE -> listOf(" Bocciato senza appello: ${p.nome}.", " ${p.nome} da mettere fuori rosa (o quasi).")
            Tono.IRONICO -> listOf(" ${p.nome} disperso: chi l'ha visto?", " ${p.nome} ha giocato in un'altra partita, forse.")
            Tono.TIFOSO -> listOf(" ${p.nome}, la curva ti aspetta al campo.", " ${p.nome}: così non si fa.")
            else -> listOf(" Il peggiore: ${p.nome} (${"%.1f".format(p.voto)}).")
        }.random(rng) } ?: ""
        return base + punta
    }

    fun crea(mia: String, avversario: String, gf: Int, gs: Int, derby: Boolean, voti: List<Pair<String, Double>>, rng: Random = Random.Default,
             marcatori: List<String> = emptyList(), acquisti: List<String> = emptyList(), cessioni: List<String> = emptyList(), espulsi: Int = 0): Edizione {
        val ts = testata(gf, gs, rng)
        val pagelle = voti.sortedByDescending { it.second }.map { Pagella(it.first, it.second, commento(it.second, ts.tono, rng)) }
        val migliore = pagelle.firstOrNull(); val peggiore = pagelle.lastOrNull()?.takeIf { pagelle.size > 1 }
        return Edizione(titolo(mia, avversario, gf, gs, derby, ts.tono, rng), sommarioTono(ts.tono, gf, gs, migliore, peggiore, rng), pagelle,
            ts.nome, occhiello(ts.tono, gf, gs, rng), editoriale(ts.tono, mia, gf, gs, migliore, peggiore, rng), ts.firme.random(rng),
            scena(gf, gs, espulsi, acquisti, cessioni, rng).name, spalla(mia, marcatori, acquisti, cessioni, rng))
    }

    fun sottotitolo(testata: String) = TESTATE.firstOrNull { it.nome == testata }?.sottotitolo ?: TESTATE[0].sottotitolo

    fun encode(e: Edizione): String = listOf(e.titolo, e.sommario,
        e.pagelle.joinToString(";") { "${it.nome}|${it.voto}|${it.commento}" }, e.testata, e.occhiello, e.editoriale, e.firma, e.scena, e.spalla)
        .joinToString("§") { it.replace("§", " ") }

    /** Compatibile con i salvataggi vecchi (3 parti). */
    fun decode(s: String?): Edizione? {
        val p = s.orEmpty().split("§")
        if (p.size != 3 && p.size != 7 && p.size != 9) return null
        val pag = p[2].split(";").mapNotNull {
            val q = it.split("|")
            if (q.size == 3) Pagella(q[0], q[1].toDoubleOrNull() ?: return@mapNotNull null, q[2]) else null
        }
        return when (p.size) {
            9 -> Edizione(p[0], p[1], pag, p[3], p[4], p[5], p[6], p[7], p[8])
            7 -> Edizione(p[0], p[1], pag, p[3], p[4], p[5], p[6])
            else -> Edizione(p[0], p[1], pag)
        }
    }
}
