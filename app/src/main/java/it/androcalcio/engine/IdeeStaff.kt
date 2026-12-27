package it.androcalcio.engine

import kotlin.random.Random

/**
 * Le 100 idee per giardiniere, fisioterapisti e marketing (approvate da Marco il 14/12, elenco in idee_staff.md).
 * Ogni idea è di un tipo:
 * - SERVIZIO: si accende e si spegne, costa ogni mese, effetti mensili e continui finché è acceso;
 * - STRUTTURA: si compra una volta, effetti per sempre;
 * - AZIONE: una volta a stagione, effetto subito (e quelli continui fino a fine stagione);
 * - SCELTA: un'opzione tra più, con costo mensile ed effetti come un servizio;
 * - EVENTO: capita a caso (al cambio di mese) e chiede una risposta;
 * - INFO: schede informative e regole (premi, penali, diario, report).
 * I soldi sono per uno stadio da 25.000 posti: si scalano con la capienza (Serie C mai in passivo).
 * Gli effetti positivi crescono con la bravura del collaboratore.
 */
object IdeeStaff {
    enum class Ruolo(val nome: String, val vai: String) {
        GIARDINIERE("Giardiniere", "GIARDINIERE"), FISIO("Fisioterapisti", "FISIO"), MARKETING("Marketing", "COMMERCIALE"),
        ALLENATORE("Allenatore", "STAFF"), VICE("Vice allenatore", "STAFF"), GIOVANILI("Giovanili", "STAFF"), PREPARATORE("Preparatori", "STAFF"),
        ANALISTA("Analista video", "STAFF"), PSICOLOGO("Psicologo", "STAFF"), FONDAMENTALI("Fondamentali", "STAFF"), OSSERVATORI("Osservatori", "STAFF")
    }
    enum class Tipo(val nome: String) {
        SERVIZIO("Servizi (costo mensile)"), STRUTTURA("Strutture (una volta per sempre)"), AZIONE("Azioni (una a stagione)"),
        SCELTA("Scelte"), EVENTO("Eventi"), INFO("Schede e regole")
    }

    /**
     * Effetti. Una tantum o mensili: tifosi, fiducia, clima, prato, popolarità (punti 0..100), soldi (€ a 25.000 posti),
     * skill (bravura del collaboratore), guarisci (settimane tolte al più infortunato, ×7 giorni), infortuna (% che un giocatore si fermi).
     * Continui: inc (% incasso stadio), ric (% ricavi commerciali), rischio (% infortuni in meno), rec (% al giorno di guarire un giorno prima),
     * casa (punti di atmosfera nelle partite in casa).
     */
    data class Eff(
        val tifosi: Int = 0, val fiducia: Int = 0, val clima: Int = 0, val prato: Int = 0, val pop: Int = 0, val soldi: Long = 0,
        val skill: Int = 0, val guarisci: Int = 0, val infortuna: Int = 0,
        val inc: Int = 0, val ric: Int = 0, val rischio: Int = 0, val rec: Int = 0, val casa: Int = 0,
        // idee nuove: subito o a fine mese (morale e forma a tutti, sedute di intesa, % di crescita per parametro o gruppo)
        val morale: Int = 0, val forma: Int = 0, val intesa: Int = 0, val attr: Map<String, Int> = emptyMap(),
        // idee nuove, continui: % occasioni fatte e concesse, % gol su punizione, angolo e rigore, % in meno sui loro piazzati e rigori,
        // % cartellini e fatica in meno, % crescita, potenziale del vivaio, bravura scout, % sconto sul mercato, bravura analista,
        // morale dopo una sconfitta pesante, % occasioni in trasferta, nella ripresa, dopo tre vittorie, % fatica in meno per gli over 32
        val atk: Int = 0, val def: Int = 0, val pun: Int = 0, val ang: Int = 0, val difp: Int = 0, val rig: Int = 0, val par: Int = 0,
        val cart: Int = 0, val fatica: Int = 0, val cresc: Int = 0, val vivaio: Int = 0, val scout: Int = 0, val affari: Int = 0,
        val analisi: Int = 0, val ko: Int = 0, val trasf: Int = 0, val ripresa: Int = 0, val serie: Int = 0, val anziani: Int = 0
    ) {
        operator fun plus(o: Eff) = Eff(tifosi + o.tifosi, fiducia + o.fiducia, clima + o.clima, prato + o.prato, pop + o.pop, soldi + o.soldi,
            skill + o.skill, guarisci + o.guarisci, infortuna + o.infortuna, inc + o.inc, ric + o.ric, rischio + o.rischio, rec + o.rec, casa + o.casa,
            morale + o.morale, forma + o.forma, intesa + o.intesa,
            (attr.keys + o.attr.keys).associateWith { (attr[it] ?: 0) + (o.attr[it] ?: 0) },
            atk + o.atk, def + o.def, pun + o.pun, ang + o.ang, difp + o.difp, rig + o.rig, par + o.par, cart + o.cart, fatica + o.fatica,
            cresc + o.cresc, vivaio + o.vivaio, scout + o.scout, affari + o.affari, analisi + o.analisi, ko + o.ko, trasf + o.trasf,
            ripresa + o.ripresa, serie + o.serie, anziani + o.anziani)
        /** Solo la parte continua (quella che resta attiva). */
        val continuo get() = Eff(inc = inc, ric = ric, rischio = rischio, rec = rec, casa = casa, atk = atk, def = def, pun = pun, ang = ang,
            difp = difp, rig = rig, par = par, cart = cart, fatica = fatica, cresc = cresc, vivaio = vivaio, scout = scout, affari = affari,
            analisi = analisi, ko = ko, trasf = trasf, ripresa = ripresa, serie = serie, anziani = anziani)
        val vuoto get() = this == Eff()
    }
    /** La prima opzione di ogni SCELTA è quella neutra (nessun effetto): è la scelta di partenza. */
    data class Opzione(val nome: String, val costoMese: Long = 0, val eff: Eff = Eff())
    data class Idea(
        val id: String, val ruolo: Ruolo, val tipo: Tipo, val nome: String, val descr: String,
        val costo: Long = 0, val eff: Eff = Eff(), val opzioni: List<Opzione> = emptyList(),
        /** marchio inventato (sponsor, testimonial...) di cui si disegna il logo */
        val marchio: String? = null, val serveInfortunato: Boolean = false
    )

    private val G = Ruolo.GIARDINIERE; private val F = Ruolo.FISIO; private val M = Ruolo.MARKETING
    private fun srv(id: String, r: Ruolo, nome: String, descr: String, costoMese: Long, eff: Eff, marchio: String? = null) =
        Idea(id, r, Tipo.SERVIZIO, nome, descr, costoMese, eff, marchio = marchio)
    private fun str(id: String, r: Ruolo, nome: String, descr: String, costo: Long, eff: Eff) = Idea(id, r, Tipo.STRUTTURA, nome, descr, costo, eff)
    private fun az(id: String, r: Ruolo, nome: String, descr: String, costo: Long, eff: Eff, marchio: String? = null) =
        Idea(id, r, Tipo.AZIONE, nome, descr, costo, eff, marchio = marchio)
    private fun sc(id: String, r: Ruolo, nome: String, descr: String, vararg o: Opzione) = Idea(id, r, Tipo.SCELTA, nome, descr, opzioni = o.toList())
    private fun ev(id: String, r: Ruolo, nome: String, descr: String, vararg o: Opzione, marchio: String? = null, inf: Boolean = false) =
        Idea(id, r, Tipo.EVENTO, nome, descr, opzioni = o.toList(), marchio = marchio, serveInfortunato = inf)
    private fun info(id: String, r: Ruolo, nome: String, descr: String) = Idea(id, r, Tipo.INFO, nome, descr)

    private val PRIME: List<Idea> = listOf(
        // ---------------- Giardiniere (34) ----------------
        sc("G1", G, "Taglio del prato", "Il disegno dell'erba piace ai tifosi e finisce nelle foto.",
            Opzione("Normale"), Opzione("A strisce", 2_000, Eff(tifosi = 1)), Opzione("A scacchi", 3_000, Eff(tifosi = 1, pop = 1)),
            Opzione("Con lo stemma", 8_000, Eff(tifosi = 2, pop = 1))),
        sc("G2", G, "Altezza dell'erba", "Bassa: palla veloce, si gioca meglio in casa. Alta: frena l'avversario, il prato regge di più.",
            Opzione("Media"), Opzione("Bassa", 1_000, Eff(casa = 2, prato = -1)), Opzione("Alta", 0, Eff(casa = 1, prato = 1))),
        srv("G3", G, "Irrigazione prima della partita", "Palla più veloce sul tuo campo.", 4_000, Eff(casa = 2)),
        str("G4", G, "Teli antipioggia", "Niente pozzanghere: il prato soffre meno la pioggia.", 60_000, Eff(prato = 1)),
        str("G5", G, "Riscaldamento del terreno", "Contro neve e ghiaccio: il prato regge l'inverno.", 250_000, Eff(prato = 2)),
        srv("G6", G, "Spalaneve e volontari", "I tifosi volontari spalano la neve: il club piace.", 3_000, Eff(tifosi = 1, prato = 1)),
        str("G7", G, "Lampade per l'erba", "L'erba cresce anche d'inverno, nelle zone d'ombra.", 180_000, Eff(prato = 3)),
        sc("G8", G, "Scelta del seme", "Il seme decide quanto il prato regge e quanto costa.",
            Opzione("Normale"), Opzione("Economico", 0, Eff(prato = -1, soldi = 1_000)), Opzione("Resistente", 3_000, Eff(prato = 2)), Opzione("Veloce", 4_000, Eff(prato = 1, casa = 1))),
        str("G9", G, "Prato ibrido con fibre", "Erba naturale cucita a fibre sintetiche: regge tutto, meno infortuni.", 400_000, Eff(prato = 4, rischio = 4)),
        az("G10", G, "Rizollatura delle aree di porta", "Zolle nuove davanti alle porte, dove il prato si rovina prima.", 40_000, Eff(prato = 15)),
        str("G11", G, "Drenaggio migliorato", "L'acqua scende subito: meno partite su un pantano.", 150_000, Eff(prato = 2)),
        srv("G12", G, "Analisi del terreno", "Ogni mese un laboratorio controlla il terreno.", 2_000, Eff(prato = 1)),
        ev("G13", G, "Funghi nel prato", "Macchie gialle a centrocampo: è un fungo.",
            Opzione("Trattamento subito", 0, Eff(soldi = -30_000)), Opzione("Aspetta che passi", 0, Eff(prato = -15))),
        ev("G14", G, "Talpe in campo!", "Tre talpe hanno scavato gallerie nell'area piccola. La stampa ride.",
            Opzione("Chiama l'esperto", 0, Eff(soldi = -10_000)), Opzione("Adottale come mascotte", 0, Eff(tifosi = 3, pop = 2, prato = -8))),
        ev("G15", G, "Piccioni e gabbiani", "Si mangiano i semi appena piantati.",
            Opzione("Chiama un falconiere", 0, Eff(soldi = -15_000, tifosi = 1)), Opzione("Spaventapasseri con la maglia del rivale", 0, Eff(prato = -5, pop = 1))),
        ev("G16", G, "Concerto allo stadio", "Un cantante famoso vuole il tuo stadio. Pagano bene, ma il prato...",
            Opzione("Accetta", 0, Eff(soldi = 300_000, prato = -25, tifosi = -2)), Opzione("Rifiuta", 0, Eff(fiducia = -1, tifosi = 1))),
        str("G17", G, "Robot tagliaerba", "Taglia di notte, da solo: si risparmia.", 90_000, Eff(prato = 1, soldi = 2_000)),
        ev("G18", G, "La linea storta", "La linea di fondo è venuta storta. Sui social è già un meme.",
            Opzione("Rifai tutto", 0, Eff(soldi = -5_000)), Opzione("Lasciala così", 0, Eff(pop = 1, fiducia = -1))),
        srv("G19", G, "Manutenzione reti e porte", "Reti nuove e porte controllate: niente figuracce.", 2_000, Eff(fiducia = 1)),
        ev("G20", G, "Ospiti senza acqua calda", "Nello spogliatoio ospiti non c'è acqua calda. Rischio multa.",
            Opzione("Ripara subito", 0, Eff(soldi = -20_000)), Opzione("Lascia così (multa)", 0, Eff(soldi = -40_000, tifosi = 1))),
        az("G21", G, "Riparazione dei seggiolini", "Seggiolini rotti cambiati in tutti i settori.", 30_000, Eff(tifosi = 3)),
        ev("G22", G, "Riflettori guasti", "Due torri faro spente a una settimana dalla partita serale.",
            Opzione("Riparazione urgente", 0, Eff(soldi = -35_000)), Opzione("Rimanda la riparazione", 0, Eff(fiducia = -3, tifosi = -2))),
        srv("G23", G, "Lavaggio maglie in proprio", "Lavatrici al centro sportivo: si risparmia sulla lavanderia.", 1_000, Eff(soldi = 4_000)),
        srv("G24", G, "Orto del giardiniere", "Verdure fresche per la cucina: la squadra mangia meglio.", 1_000, Eff(clima = 1)),
        srv("G25", G, "Mascotte animale", "Un caprone (o un falco) curato dal giardiniere: i bambini lo adorano.", 3_000, Eff(tifosi = 1, pop = 1)),
        srv("G26", G, "Aiutante apprendista", "Un ragazzo che impara il mestiere: il prato è curato meglio.", 5_000, Eff(prato = 2)),
        az("G27", G, "Corso di agronomia", "Il giardiniere migliora (+2 di bravura).", 25_000, Eff(skill = 2)),
        info("G28", G, "Premio «Prato dell'anno»", "A maggio, con il prato a 90 o più: premio in denaro e popolarità."),
        info("G29", G, "Previsioni meteo", "Il giardiniere legge il meteo e consiglia cosa fare."),
        info("G30", G, "Stato del campo per zone", "Il prato zona per zona: le aree di porta si rovinano prima."),
        srv("G31", G, "Campi di allenamento a rotazione", "Si allena sempre su un campo riposato: meno infortuni.", 4_000, Eff(rischio = 2)),
        srv("G32", G, "Affitto del campo agli amatori", "Le squadre amatoriali pagano per giocare il lunedì sera.", 0, Eff(soldi = 6_000, prato = -1)),
        str("G33", G, "Pannelli e acqua piovana", "Pannelli solari e cisterne: bollette più basse.", 120_000, Eff(soldi = 5_000)),
        info("G34", G, "Il diario del giardiniere", "Ogni mese due righe (con qualche brontolio) nel report."),

        // ---------------- Fisioterapisti (33) ----------------
        str("F1", F, "Stanza del ghiaccio", "Bagni freddi dopo la partita.", 50_000, Eff(rec = 3)),
        str("F2", F, "Vasca calda e fredda", "Alternare caldo e freddo scioglie i muscoli.", 80_000, Eff(rec = 3, rischio = 1)),
        srv("F3", F, "Massaggi programmati", "Un massaggio a settimana per tutti.", 6_000, Eff(rischio = 2, clima = 1)),
        str("F4", F, "Piscina per il recupero", "Corsa in acqua: si torna prima.", 300_000, Eff(rec = 6)),
        str("F5", F, "Camera iperbarica", "Ossigeno sotto pressione per guarire prima.", 220_000, Eff(rec = 6)),
        str("F6", F, "Elettrostimolazione", "Muscoli tenuti attivi anche da fermi.", 40_000, Eff(rec = 2)),
        str("F7", F, "Laser e tecarterapia", "Terapie fisiche per tendini e muscoli.", 90_000, Eff(rec = 4)),
        str("F8", F, "Palestra di rieducazione", "Il rientro è graduale e sicuro.", 160_000, Eff(rec = 4, rischio = 1)),
        sc("F9", F, "Riabilitazione in tre fasi", "Cura, ripresa, rientro in gruppo: scegli quanto spingere.",
            Opzione("Standard"), Opzione("Prudente", 0, Eff(rec = -3, rischio = 2)), Opzione("Spinta", 3_000, Eff(rec = 6, rischio = -3))),
        sc("F10", F, "Rientro anticipato", "Rientrare prima del previsto: si guadagna tempo ma si rischia la ricaduta.",
            Opzione("No"), Opzione("Sì", 0, Eff(rec = 5, rischio = -4))),
        info("F11", F, "Semaforo di rischio", "Verde, giallo o rosso per ogni giocatore, dalla sua fragilità."),
        info("F12", F, "Storico infortuni", "Quanti infortuni e quante giornate perse, giocatore per giocatore."),
        info("F13", F, "Sagoma del corpo", "Le zone del corpo con un infortunio in corso."),
        srv("F14", F, "Visite mediche agli acquisti", "Chi arriva passa le visite: niente sorprese.", 2_000, Eff(rischio = 1)),
        az("F15", F, "Test di forza", "Test a inizio stagione: si allena meglio chi è debole.", 20_000, Eff(rischio = 3, clima = 1)),
        srv("F16", F, "Controllo del sonno", "Braccialetti che misurano il sonno.", 3_000, Eff(rec = 2, clima = 1)),
        srv("F17", F, "Piano alimentare con il cuoco", "Si mangia giusto: muscoli più forti.", 8_000, Eff(rischio = 2, rec = 2)),
        srv("F18", F, "Idratazione", "Sali e borracce nelle partite calde.", 1_000, Eff(rischio = 1)),
        srv("F19", F, "Riscaldamento personalizzato", "Ognuno si scalda come serve a lui.", 3_000, Eff(rischio = 2)),
        sc("F20", F, "Defaticamento", "Dopo la partita: obbligatorio (meno infortuni, qualche mugugno) o facoltativo.",
            Opzione("Facoltativo"), Opzione("Obbligatorio", 0, Eff(rischio = 2, clima = -1))),
        srv("F21", F, "Gestione dei viaggi lunghi", "Voli comodi e calze a compressione.", 5_000, Eff(rec = 2, clima = 1)),
        az("F22", F, "Plantari e scarpe su misura", "Per tutta la rosa, per questa stagione.", 30_000, Eff(rischio = 3)),
        az("F23", F, "Protezioni", "Parastinchi nuovi e maschere protettive.", 10_000, Eff(rischio = 1)),
        ev("F24", F, "Secondo parere", "Un infortunio lungo: chiedere a uno specialista?",
            Opzione("Paga lo specialista", 0, Eff(soldi = -25_000, guarisci = 2)), Opzione("Fidati del tuo fisio", 0, Eff(clima = 1)), inf = true),
        ev("F25", F, "Operazione o terapia?", "Operare costa e ferma il giocatore, ma è più sicuro.",
            Opzione("Opera", 0, Eff(soldi = -60_000, guarisci = 3)), Opzione("Terapia conservativa", 0, Eff(guarisci = 1, infortuna = 25)), inf = true),
        ev("F26", F, "Le nazionali chiamano", "La federazione vuole i tuoi giocatori in ritiro, anche quelli acciaccati.",
            Opzione("Concorda un carico ridotto", 0, Eff(clima = 1)), Opzione("Opponiti", 0, Eff(fiducia = -2, clima = 2))),
        ev("F27", F, "Il giocatore che finge", "Un giocatore dice di avere male per saltare l'allenamento.",
            Opzione("Smascheralo", 0, Eff(clima = -2, fiducia = 1)), Opzione("Lascia correre", 0, Eff(clima = 1, fiducia = -1))),
        ev("F28", F, "Nasconde il dolore", "Uno dei tuoi zoppica ma giura di stare bene.",
            Opzione("Fermalo per precauzione", 0, Eff(clima = -1)), Opzione("Fallo giocare", 0, Eff(clima = 1, infortuna = 50))),
        srv("F29", F, "Bollettino medico", "Comunicati chiari alla stampa: tifosi più tranquilli.", 0, Eff(tifosi = 1)),
        sc("F30", F, "Specialità del fisio", "Su cosa si concentra il fisioterapista.",
            Opzione("Generale"), Opzione("Muscoli", 0, Eff(rischio = 2)), Opzione("Ginocchia", 0, Eff(rec = 3)), Opzione("Testa", 0, Eff(clima = 1))),
        info("F31", F, "Fiducia tra giocatore e fisio", "Più il fisio è bravo e meno infortuni ha avuto il giocatore, più si fida."),
        az("F32", F, "Corsi di aggiornamento", "I fisioterapisti migliorano (+2 di bravura).", 30_000, Eff(skill = 2)),
        info("F33", F, "Premio «Infermeria vuota»", "A fine mese, senza infortunati: clima e fiducia salgono."),

        // ---------------- Marketing (33) ----------------
        sc("M1", M, "Slogan della campagna abbonamenti", "La frase sui manifesti in città.",
            Opzione("Nessuna campagna"), Opzione("«Uniti si vince»", 5_000, Eff(tifosi = 1)),
            Opzione("«Il sogno continua»", 5_000, Eff(inc = 2)), Opzione("«Prezzi giù, cuori su»", 5_000, Eff(inc = 3, tifosi = 1))),
        srv("M2", M, "Abbonamento famiglia e studenti", "Prezzi bassi per famiglie e ragazzi: stadio più pieno.", 0, Eff(inc = 3, tifosi = 1)),
        az("M3", M, "Presentazione in piazza", "La squadra sul palco davanti alla città.", 40_000, Eff(tifosi = 5, pop = 2)),
        az("M4", M, "Tournée estiva", "Amichevoli pagate all'estero. Si guadagna, ma si viaggia tanto.", 0, Eff(soldi = 150_000, clima = -2, rischio = -1)),
        srv("M5", M, "Profili social", "Un addetto che pubblica tutti i giorni.", 5_000, Eff(pop = 1, ric = 1)),
        srv("M6", M, "Video virali", "Sfide e scherzi dei giocatori: milioni di visualizzazioni.", 8_000, Eff(pop = 2)),
        ev("M7", M, "Gaffe social", "Il profilo del club ha pubblicato per sbaglio un meme sul presidente.",
            Opzione("Scuse ufficiali", 0, Eff(pop = -1, fiducia = 1)), Opzione("Rispondi con ironia", 0, Eff(pop = 2, fiducia = -2))),
        az("M8", M, "Giocatore testimonial", "Il tuo capitano diventa il volto di una marca. Qualcuno è geloso.", 0,
            Eff(soldi = 80_000, pop = 2, clima = -1), marchio = "Gel Fulmine"),
        az("M9", M, "Autografi e foto", "Pomeriggio con i tifosi al centro sportivo.", 5_000, Eff(tifosi = 3)),
        az("M10", M, "Visite nelle scuole", "I giocatori nelle scuole della città.", 5_000, Eff(tifosi = 2, pop = 2)),
        az("M11", M, "Partita di beneficenza", "Incasso a un ospedale, tutti contenti.", 20_000, Eff(tifosi = 3, fiducia = 2, pop = 3)),
        az("M12", M, "Maglia celebrativa", "Maglia speciale per un anniversario.", 30_000, Eff(soldi = 120_000, tifosi = 1)),
        az("M13", M, "Terza maglia votata dai tifosi", "I tifosi scelgono il disegno: si vende di più.", 20_000, Eff(tifosi = 4, ric = 2)),
        az("M14", M, "Edizione limitata del derby", "Sciarpe e maglie numerate per il derby.", 15_000, Eff(soldi = 60_000)),
        az("M15", M, "Lancio del nuovo acquisto", "Presentazione con fumogeni e giornalisti.", 10_000, Eff(pop = 2, ric = 1)),
        az("M16", M, "Contest per la mascotte", "I bambini disegnano la mascotte nuova.", 10_000, Eff(tifosi = 3, pop = 1)),
        az("M17", M, "Coro ufficiale", "Un coro nuovo, registrato con la curva: in casa si sente.", 15_000, Eff(tifosi = 3, casa = 1)),
        str("M18", M, "Museo del club", "Coppe, maglie storiche, biglietto d'ingresso.", 400_000, Eff(soldi = 15_000, pop = 1)),
        srv("M19", M, "Tour dello stadio", "Visite guidate a spogliatoi e tribuna.", 2_000, Eff(soldi = 8_000)),
        str("M20", M, "TV del club", "Un canale tutto tuo: diritti e pubblicità.", 250_000, Eff(soldi = 12_000, pop = 1)),
        srv("M21", M, "Podcast dello spogliatoio", "I giocatori raccontano la settimana.", 2_000, Eff(pop = 1, clima = 1)),
        az("M22", M, "Figurine della squadra", "Album con le figurine di tutta la rosa.", 20_000, Eff(soldi = 70_000, tifosi = 2)),
        az("M23", M, "Videogioco ufficiale", "Un gioco per telefono. Grafica discutibile, ma fa ridere tutti.", 100_000,
            Eff(soldi = 140_000, pop = 3), marchio = "PixelPallone"),
        ev("M24", M, "Il nome dello stadio", "Una marca vuole dare il suo nome allo stadio.",
            Opzione("Accetta", 0, Eff(soldi = 500_000, tifosi = -6)), Opzione("Rifiuta", 0, Eff(tifosi = 2)), marchio = "MegaMobili"),
        srv("M25", M, "Sponsor di manica e allenamento", "Un marchio sulla manica e sulle tute.", 0, Eff(soldi = 20_000), marchio = "Caffè Turbo"),
        ev("M26", M, "Sponsor strano", "Un'azienda insolita vuole il suo nome sulle maglie.",
            Opzione("Accetta", 0, Eff(soldi = 150_000, pop = 2, fiducia = -1)), Opzione("Rifiuta", 0, Eff(fiducia = 1))),
        info("M27", M, "Obiettivi degli sponsor", "A fine mese, con i tifosi a 70 o più: premio degli sponsor."),
        info("M28", M, "Penali sull'immagine", "A fine mese, con la popolarità sotto 25: gli sponsor applicano una penale."),
        info("M29", M, "Indice di popolarità", "Quanto si parla del club: alza i ricavi commerciali."),
        info("M30", M, "Mappa dei tifosi", "Dove vivono i tuoi tifosi."),
        srv("M31", M, "Mercati esteri", "Un ufficio in Giappone: maglie vendute dall'altra parte del mondo.", 10_000, Eff(pop = 1, ric = 3)),
        sc("M32", M, "Prezzi dinamici", "Biglietti più cari nelle partite importanti. Qualcuno si lamenta.",
            Opzione("No"), Opzione("Sì", 0, Eff(inc = 5, tifosi = -1))),
        info("M33", M, "Report mensile", "Cosa ha funzionato e cosa no, ogni mese.")
    )

    /** Le 100 di giardiniere, fisio e marketing più le 160 degli altri otto ruoli. */
    val TUTTE: List<Idea> by lazy { PRIME + IdeeStaffNuove.LISTA }

    fun trova(id: String): Idea? = TUTTE.firstOrNull { it.id == id }
    fun di(r: Ruolo): List<Idea> = TUTTE.filter { it.ruolo == r }

    /** Sponsor strani (M26): marchi inventati. */
    val SPONSOR_STRANI = listOf("Salumificio Ciccio", "Onoranze Funebri Riposo Sereno", "Pompe Idrauliche Getto", "Cantina Vino Rosso Forte",
        "Agenzia Matrimoni Cuori", "Tartufi del Bosco", "Scuola Guida Prudenza", "Lavanderia Bolla", "Formaggi Puzzolenti", "Materassi Russare")

    // ---------------- Stato (nelle chiavi Stato) ----------------
    const val KEY_SERVIZI = "ini_servizi"     // id accesi
    const val KEY_STRUTTURE = "ini_strutture" // id comprati
    const val KEY_SCELTE = "ini_scelte"       // id=indice
    const val KEY_AZIONI = "ini_azioni"       // id@stagione
    const val KEY_EVENTI = "ini_eventi"       // ruolo=id[|marchio]
    const val KEY_PROVATE = "ini_provate"     // id usati almeno una volta (AlberoIdee)
    const val KEY_REPORT = "ini_report"
    const val KEY_SKILL = "ini_skill"         // ruolo=bonus di bravura dai corsi
    const val KEY_POP = "popolarita"
    const val KEY_MAPPA = "ini_mappa"        // ultimi tuoi tiri e azioni fermate: "T12" o "P01" (colonna distanza, riga fascia)

    /** Zona di un evento vista da chi attacca: distanza 0 area, 1 limite, 2 lontano; fascia 0 sinistra, 1 centro, 2 destra. */
    private fun zonaDi(e: MatchEvent): String {
        val d = if (e.home) 1f - e.x else e.x
        val y = if (e.home) e.y else 1f - e.y
        return "${if (d < 0.14f) 0 else if (d < 0.25f) 1 else 2}${if (y < 0.37f) 0 else if (y <= 0.63f) 1 else 2}"
    }
    /** Aggiunge alla mappa i tuoi tiri (T) e le azioni fermate (P); restano le ultime 120. */
    fun aggiungiMappa(salvata: String?, mioHome: Boolean, eventi: List<MatchEvent>): String {
        val nuovi = eventi.filter { it.home == mioHome }.flatMap { e -> when (e.type) {
            EventType.GOAL -> listOf("T" + zonaDi(e))
            EventType.SAVE, EventType.MISS -> listOf("T" + zonaDi(e), "P" + zonaDi(e))
            EventType.OFFSIDE -> listOf("P" + zonaDi(e))
            else -> emptyList()
        } }
        return (salvata.orEmpty().split(",").filter { it.isNotBlank() } + nuovi).takeLast(120).joinToString(",")
    }
    fun righeMappa(salvata: String?, persi: Boolean): List<String> {
        val v = salvata.orEmpty().split(",").filter { it.length == 3 && it[0] == if (persi) 'P' else 'T' }
        if (v.isEmpty()) return listOf("Ancora nessun dato: gioca una partita.")
        val dist = listOf("In area", "Al limite", "Da lontano")
        val fasce = listOf("a sinistra", "al centro", "a destra")
        return v.groupingBy { it.drop(1) }.eachCount().entries.sortedByDescending { it.value }.map { (z, n) ->
            "${dist[z[0] - '0']} ${fasce[z[1] - '0']}: $n (${n * 100 / v.size}%)" }
    }
    const val POP_BASE = 40

    data class Stato(
        val servizi: Set<String> = emptySet(), val strutture: Set<String> = emptySet(), val scelte: Map<String, Int> = emptyMap(),
        val azioni: Map<String, String> = emptyMap(), val eventi: Map<Ruolo, Pair<String, String?>> = emptyMap(),
        val skillBonus: Map<Ruolo, Int> = emptyMap(),
        /** idee usate almeno una volta ([AlberoIdee]) */
        val provate: Set<String> = emptySet()
    ) {
        fun azioneFatta(id: String, stagione: String) = azioni[id] == stagione
        fun scelta(id: String) = scelte[id] ?: 0
    }

    fun encodeSet(s: Set<String>) = s.sorted().joinToString(",")
    fun decodeSet(s: String?) = s.orEmpty().split(",").filter { it.isNotBlank() }.toSet()
    fun encodeMap(m: Map<String, String>) = m.entries.joinToString(";") { "${it.key}=${it.value}" }
    fun decodeMap(s: String?): Map<String, String> = s.orEmpty().split(";").mapNotNull {
        val i = it.indexOf('='); if (i <= 0) null else it.substring(0, i) to it.substring(i + 1)
    }.toMap()
    fun encodeEventi(m: Map<Ruolo, Pair<String, String?>>) = encodeMap(m.entries.associate { it.key.name to (it.value.first + (it.value.second?.let { b -> "|$b" } ?: "")) })
    fun decodeEventi(s: String?): Map<Ruolo, Pair<String, String?>> = decodeMap(s).mapNotNull { (k, v) ->
        val r = Ruolo.values().firstOrNull { it.name == k } ?: return@mapNotNull null
        r to (v.substringBefore("|") to v.substringAfter("|", "").ifBlank { null })
    }.toMap()

    // ---------------- Conti ----------------
    /** Scala dei soldi: stadio da 25.000 posti = 1 (da 0,25 a 2,5). */
    fun scala(capienza: Int): Double = (capienza / 25_000.0).coerceIn(0.25, 2.5)
    fun euro(base: Long, scala: Double): Long = (base * scala / 1_000).toLong() * 1_000
    /** Moltiplicatore degli effetti positivi dalla bravura (0..99): 40 = ×1, 80 = ×1,4. */
    fun fattore(skill: Int): Double = 0.6 + skill.coerceIn(0, 99) / 100.0

    /** Effetto con la bravura applicata ai soli punti positivi (i soldi restano quelli). */
    fun conBravura(e: Eff, skill: Int): Eff {
        val f = fattore(skill)
        fun p(v: Int) = if (v > 0) Math.round(v * f).toInt().coerceAtLeast(1) else v
        return e.copy(tifosi = p(e.tifosi), fiducia = p(e.fiducia), clima = p(e.clima), prato = p(e.prato), pop = p(e.pop),
            inc = p(e.inc), ric = p(e.ric), rischio = p(e.rischio), rec = p(e.rec), casa = p(e.casa),
            morale = p(e.morale), forma = p(e.forma), attr = e.attr.mapValues { p(it.value) },
            atk = p(e.atk), def = p(e.def), pun = p(e.pun), ang = p(e.ang), difp = p(e.difp), rig = p(e.rig), par = p(e.par),
            cart = p(e.cart), fatica = p(e.fatica), cresc = p(e.cresc), vivaio = p(e.vivaio), scout = p(e.scout), affari = p(e.affari),
            analisi = p(e.analisi), ko = p(e.ko), trasf = p(e.trasf), ripresa = p(e.ripresa), serie = p(e.serie), anziani = p(e.anziani))
    }

    /** Idee attive con il loro effetto (servizi accesi, strutture, opzioni scelte, azioni di questa stagione). */
    fun attive(s: Stato, stagione: String): List<Pair<Idea, Eff>> = TUTTE.mapNotNull { i ->
        when (i.tipo) {
            Tipo.SERVIZIO -> if (i.id in s.servizi) i to i.eff else null
            Tipo.STRUTTURA -> if (i.id in s.strutture) i to i.eff else null
            Tipo.SCELTA -> i.opzioni.getOrNull(s.scelta(i.id))?.takeIf { !it.eff.vuoto || it.costoMese > 0 }?.let { i to it.eff }
            Tipo.AZIONE -> if (s.azioneFatta(i.id, stagione) && !i.eff.continuo.vuoto) i to i.eff.continuo else null
            else -> null
        }
    }

    /** Costo mensile (€ a 25.000 posti) di un'idea attiva. */
    fun costoMese(i: Idea, s: Stato): Long = when (i.tipo) {
        Tipo.SERVIZIO -> i.costo
        Tipo.SCELTA -> i.opzioni.getOrNull(s.scelta(i.id))?.costoMese ?: 0
        else -> 0
    }

    /** Effetti continui sommati, con la bravura di ogni ruolo e i tetti. */
    data class Mod(
        val inc: Int = 0, val ric: Int = 0, val rischio: Int = 0, val rec: Int = 0, val casa: Int = 0,
        val atk: Int = 0, val def: Int = 0, val pun: Int = 0, val ang: Int = 0, val difp: Int = 0, val rig: Int = 0, val par: Int = 0,
        val cart: Int = 0, val fatica: Int = 0, val cresc: Int = 0, val vivaio: Int = 0, val scout: Int = 0, val affari: Int = 0,
        val analisi: Int = 0, val ko: Int = 0, val trasf: Int = 0, val ripresa: Int = 0, val serie: Int = 0, val anziani: Int = 0,
        /** bonus delle missioni per area (chiavi sudam, brasile, africa, europa, prom) */
        val aree: Map<String, Int> = emptyMap()
    )
    fun mod(s: Stato, stagione: String, skill: (Ruolo) -> Int): Mod {
        val att = attive(s, stagione)
        val t = att.fold(Eff()) { a, (i, e) -> a + conBravura(e.continuo, skill(i.ruolo)) }
        val aree = att.fold(Eff()) { a, (i, e) -> a + Eff(attr = conBravura(Eff(attr = e.attr.filterKeys { it in AREE }), skill(i.ruolo)).attr) }.attr
        return Mod(t.inc.coerceIn(-10, 20), t.ric.coerceIn(-10, 20), t.rischio.coerceIn(-15, 30), t.rec.coerceIn(-10, 35), t.casa.coerceIn(-5, 10),
            t.atk.coerceIn(-6, 8), t.def.coerceIn(-6, 8), t.pun.coerceIn(0, 30), t.ang.coerceIn(0, 30), t.difp.coerceIn(0, 30),
            t.rig.coerceIn(0, 10), t.par.coerceIn(0, 25), t.cart.coerceIn(0, 30), t.fatica.coerceIn(-12, 12), t.cresc.coerceIn(0, 40),
            t.vivaio.coerceIn(0, 8), t.scout.coerceIn(0, 25), t.affari.coerceIn(0, 15), t.analisi.coerceIn(0, 25), t.ko.coerceIn(0, 10),
            t.trasf.coerceIn(0, 5), t.ripresa.coerceIn(0, 5), t.serie.coerceIn(0, 5), t.anziani.coerceIn(0, 20), aree)
    }
    val AREE = setOf("sudam", "brasile", "africa", "europa", "prom")

    /** Effetti mensili sommati (tifosi, fiducia, clima, prato, popolarità, soldi). */
    fun mensili(s: Stato, stagione: String, skill: (Ruolo) -> Int): Eff =
        attive(s, stagione).filter { it.first.tipo != Tipo.AZIONE }.fold(Eff()) { a, (i, e) ->
            val b = conBravura(e, skill(i.ruolo))
            a + Eff(b.tifosi, b.fiducia, b.clima, b.prato, b.pop, b.soldi,
                morale = b.morale, forma = b.forma, intesa = b.intesa, attr = b.attr.filterKeys { it !in AREE })
        }

    fun costiMensili(s: Stato, stagione: String): Long = attive(s, stagione).sumOf { costoMese(it.first, s) }

    // ---------------- Modificatori usati dal motore (solo per la tua squadra) ----------------
    @Volatile var squadra: Long = -1L
    @Volatile var attuale: Mod = Mod()

    /** Fattore sulla probabilità di infortuni della tua squadra. */
    fun fattoreInfortuni(teamId: Long): Double = if (teamId == squadra) 1.0 - attuale.rischio / 100.0 else 1.0
    /** Lavoro 111: probabilità (%) al giorno di guarire un giorno in più (vedi [Infortuni.scala]); solo la tua squadra. */
    fun extraGuarigione(teamId: Long): Int = if (teamId == squadra) attuale.rec.coerceAtLeast(0) else 0

    /** Partite di fila vinte (per "Dopo tre vittorie"). */
    @Volatile var vinteDiFila: Int = 0
    private fun mio(teamId: Long) = teamId == squadra

    /** Moltiplicatore delle occasioni: [attacca] = chi crea l'azione, [difende] = chi la subisce. */
    fun fattoreAzione(attacca: Long, difende: Long, inTrasferta: Boolean, minuto: Int): Double = when {
        mio(attacca) -> 1.0 + (attuale.atk + (if (inTrasferta) attuale.trasf else 0) + (if (minuto > 45) attuale.ripresa else 0) +
            (if (vinteDiFila >= 3) attuale.serie else 0)) / 100.0
        mio(difende) -> 1.0 - attuale.def / 100.0
        else -> 1.0
    }
    /** Moltiplicatore della probabilità di gol su punizione, angolo o rigore. */
    fun fattorePiazzato(tira: Long, subisce: Long, rigore: Boolean, angolo: Boolean): Double = when {
        mio(tira) -> 1.0 + (if (rigore) attuale.rig else if (angolo) attuale.ang else attuale.pun) / 100.0
        mio(subisce) -> 1.0 - (if (rigore) attuale.par else attuale.difp) / 100.0
        else -> 1.0
    }
    /** Probabilità che un tuo giallo venga evitato. */
    fun cartellinoEvitato(teamId: Long): Double = if (mio(teamId)) attuale.cart / 100.0 else 0.0
    fun fattoreFatica(teamId: Long, eta: Int): Double =
        if (mio(teamId)) 1.0 - (attuale.fatica + if (eta >= 32) attuale.anziani else 0) / 100.0 else 1.0
    fun fattoreCrescita(teamId: Long): Double = if (mio(teamId)) 1.0 + attuale.cresc / 100.0 else 1.0
    fun bonusVivaio(teamId: Long): Int = if (mio(teamId)) attuale.vivaio else 0
    /** Sconto sulla richiesta del club (compri solo tu). */
    fun fattoreAffari(): Double = 1.0 - attuale.affari / 100.0
    /** Bonus di bravura della missione in quest'area. */
    fun bonusArea(nome: String): Int = attuale.aree.entries.filter { (k, _) -> when (k) {
        "sudam" -> nome == "Sud America" || nome == "Promesse: Argentina"
        "brasile" -> nome == "Promesse: Brasile"
        "africa" -> nome == "Africa" || nome == "Promesse: Nigeria"
        "europa" -> nome.startsWith("Europa") || nome == "Promesse: Francia" || nome == "Promesse: Polonia"
        else -> nome.startsWith("Promesse")
    } }.sumOf { it.value }

    // ---------------- Eventi ----------------
    /** Ogni mese, per ogni ruolo con il collaboratore, 40% di probabilità di un evento (non uno già visto di recente). */
    fun estraiEvento(r: Ruolo, visti: Set<String>, infortunati: Boolean, rng: Random): Pair<String, String?>? {
        if (rng.nextInt(100) >= 40) return null
        val cand = di(r).filter { it.tipo == Tipo.EVENTO && (infortunati || !it.serveInfortunato) }
        val nuovi = cand.filter { it.id !in visti }.ifEmpty { cand }
        val e = nuovi.randomOrNull(rng) ?: return null
        val marchio = e.marchio ?: if (e.id == "M26") SPONSOR_STRANI.random(rng) else null
        return e.id to marchio
    }
    /** Risposta automatica se il mese finisce senza scelta: l'ultima opzione (lasciare correre). */
    fun rispostaDiDefault(i: Idea) = (i.opzioni.size - 1).coerceAtLeast(0)

    // ---------------- Regole mensili (premi e penali) ----------------
    data class Regola(val testo: String, val eff: Eff)
    fun regole(mese: Int, prato: Int, infortunati: Int, tifosi: Int, pop: Int, haGiardiniere: Boolean, haFisio: Boolean, haMarketing: Boolean): List<Regola> =
        buildList {
            if (haGiardiniere && mese == 5 && prato >= 90) add(Regola("🏆 Premio «Prato dell'anno»", Eff(soldi = 50_000, pop = 2)))
            if (haFisio && infortunati == 0) add(Regola("🏆 Premio «Infermeria vuota»: nessun infortunato", Eff(clima = 1, fiducia = 1)))
            if (haMarketing && tifosi >= 70) add(Regola("🎯 Obiettivo sponsor raggiunto (tifosi a $tifosi)", Eff(soldi = 30_000)))
            if (haMarketing && pop < 25) add(Regola("⚠ Penale degli sponsor: popolarità a $pop", Eff(soldi = -30_000)))
        }

    // ---------------- Schede informative ----------------
    /** G29: consiglio del giardiniere secondo il mese. */
    fun consiglioMeteo(mese: Int): String = when (mese) {
        12, 1, 2 -> "Gelate in arrivo: teli e riscaldamento del terreno aiutano. Erba un po' più alta."
        3, 4 -> "Pioggia di primavera: drenaggio e analisi del terreno. Buon momento per seminare."
        5, 6 -> "Caldo in arrivo: irrigazione la sera, attenti ai funghi."
        7, 8 -> "Estate: il prato si rifà. Il momento giusto per la rizollatura."
        else -> "Foglie e prime piogge: pulire spesso e controllare le pozzanghere."
    }

    /** G30: stato del prato zona per zona (le aree di porta e il centro si rovinano prima). */
    fun zone(prato: Int, seme: Long): List<Pair<String, Int>> {
        val r = Random(seme)
        return listOf("Area di porta nord" to -12, "Fascia sinistra" to 4, "Cerchio di centrocampo" to -6, "Fascia destra" to 4, "Area di porta sud" to -12)
            .map { (n, d) -> n to (prato + d + r.nextInt(-3, 4)).coerceIn(5, 100) }
    }

    /** F11: semaforo dalla fragilità (0..100). */
    fun semaforo(fragilita: Int): String = when { fragilita >= 60 -> "🔴"; fragilita >= 35 -> "🟡"; else -> "🟢" }

    /** F31: fiducia del giocatore nel fisio (0..100). */
    fun fiduciaFisio(skillFisio: Int, infortuni: Int, idSeme: Long): Int =
        (40 + skillFisio / 2 - infortuni * 6 + ((idSeme * 31) % 11).toInt() - 5).coerceIn(5, 100)

    /** M30: dove vivono i tifosi: la città del club e le altre della lega (percentuali che sommano 100). */
    fun mappaTifosi(citta: String, altre: List<String>, pop: Int, seme: Long): List<Pair<String, Int>> {
        val r = Random(seme)
        val lontani = (5 + pop / 4).coerceIn(5, 30)
        val altri = altre.shuffled(r).take(4)
        val quote = altri.map { 1 + r.nextInt(4) }
        val tot = quote.sum().coerceAtLeast(1)
        val parti = altri.zip(quote).map { (c, q) -> c to lontani * q / tot }
        return listOf(citta to (100 - parti.sumOf { it.second } - 3)) + parti + ("Estero" to 3)
    }

    /** M29: ricavi commerciali in più (o in meno) dalla popolarità: ±1% ogni 4 punti dal 40. */
    fun ricaviDaPopolarita(pop: Int): Int = (pop - POP_BASE) / 4

    /** G34: il diario del giardiniere, con brontolii. */
    private val BRONTOLII = listOf(
        "Il centravanti ha fatto la doccia con gli scarpini sul mio prato. Di nuovo.",
        "Un piccione mi guarda male da tre giorni. So che trama qualcosa.",
        "L'allenatore vuole l'erba più corta. L'anno scorso la voleva più lunga.",
        "Hanno parcheggiato il pullman sulla fascia destra. Sulla FASCIA DESTRA.",
        "Il magazziniere mi ha preso il rastrello buono. Lo so che è stato lui.",
        "Pioggia, sole, pioggia. Il meteo fa quello che vuole, come il mercato.",
        "Il presidente ha detto che il prato è bello. Me lo segno sul calendario.",
        "Qualcuno ha disegnato un cuore con la vernice delle linee. Sospetto il terzino.")
    fun diario(prato: Int, rng: Random): String =
        "Diario del giardiniere: prato ${Prato.etichetta(prato).lowercase()} ($prato). «${BRONTOLII.random(rng)}»"
}
