package it.androcalcio.engine

/**
 * C6 (15/12): testo della GUIDA del gioco (schermata "Guida" nel menu).
 *
 * REGOLA DI MARCO (15/12): la guida deve restare sempre aggiornata. Ogni lavoro che aggiunge o cambia una funzione
 * deve aggiornare qui la voce della sezione giusta (testo + data in [Voce.agg]) e [VERSIONE_GUIDA],
 * e scriverlo nel comando per ripartire di report.md. Un solo file, una voce per sezione.
 */
object GuidaGioco {
    /** Data dell'ultimo aggiornamento di qualunque voce. */
    const val VERSIONE_GUIDA = "24/12/2026"

    /** Una sezione della guida: titolo, a cosa serve (una riga), punti da leggere, data dell'ultima modifica. */
    data class Voce(val titolo: String, val serve: String, val punti: List<String>, val agg: String)

    val VOCI: List<Voce> = listOf(
        Voce("Come si gioca", "Il giro di una stagione, in breve.",
            listOf(
                "Scegli una squadra e ogni giorno decidi cosa fare: allenamento, riposo, amichevole o rifinitura.",
                "Il tasto CONTINUA è sempre visibile: passa al giorno dopo e si ferma da solo al prossimo evento (partita, messaggio, imprevisto, mercato).",
                "Il tempo scorre in giorni veri di calendario: infortuni, cantieri e scadenze si contano in giorni. Le squalifiche invece si contano in partite.",
                "La casella Messaggi raccoglie avvisi e conseguenze: controllala quando CONTINUA si ferma.",
                "A fine stagione ci sono promozioni, retrocessioni, playoff e playout (giocabili dal vivo solo se c'è la tua squadra), premi e albo d'oro."),
            "15/12/2026"),
        Voce("Partita", "Come giocare o simulare le tue partite.",
            listOf(
                "Il giorno della partita scegli: Simula partita (cronaca veloce a testo con «salta al risultato»), Simula in 2D oppure gioca dal vivo in 3D.",
                "Puoi decidere ogni volta se giocare dal vivo o simulare, anche per le coppe europee. Le altre squadre sono simulate dal motore.",
                "Prima delle partite dal vivo (2D e 3D), come in PC Calcio 6: le formazioni delle due squadre (titolari, panchina, allenatore e modulo, arbitro, stadio, meteo), poi le squadre in campo con numero, media e barra della condizione. Il pulsante Salta porta subito alla monetina.",
                "Durante la partita puoi cambiare giocatori e tattica; vedi voti e condizione. Dopo il fischio finale c'è il resoconto come in Football Manager.",
                "Centro pre-partita (schermata Avversario): giocatore chiave e punti forti e deboli dei loro reparti contro i tuoi. Centro post-partita: nel resoconto anche gli xG stimati e la citazione della stampa.",
                "Gol e occasioni hanno replay con cambio telecamera automatico e un pulsante 🎥 manuale, con pubblico, panchine e megaschermi. L'esultanza dura circa 8 secondi, si vede dal basso con le tribune alle spalle e si può saltare.",
                "Giocatori nuovi in 3D: corsa, camminata, attesa, tiro, passaggio ed esultanze hanno figure disegnate una per una, con la maglia vera, il numero sulla schiena, i capelli e la barba della scheda del giocatore. Con la grafica leggera restano i giocatori di prima.",
                "Due stili per la partita 3D, da Opzioni › Stile della partita 3D: retroHD (pixel art) e 83Kfake (3D moderno). La partita è la stessa, cambia solo il disegno. Se il telefono non regge 83Kfake si torna da soli a retroHD.",
                "La palla è libera: ha peso, giro e attrito, rimbalza e rotola finché l'erba la ferma. Chi riceve le corre incontro. Con piedi poco precisi il passaggio arriva lungo, corto o di lato. Prato, pioggia, neve e vento la cambiano. Chi segna lo decide sempre la forza delle squadre.",
                "Nello stile 83Kfake i giocatori con tecnica alta provano doppi passi e giri su se stessi quando hanno un avversario addosso. Rovesciate, colpi di tacco e pallonetti li tenta più spesso chi ha piedi buoni. Cambia lo spettacolo, non il risultato.",
                "Le maglie si vedono come sono davvero: strisce, bande e terzo colore scelti nell'editor o nel Marketing sono addosso ai giocatori nel 3D.",
                "Arbitri più o meno capaci, VAR e meteo cambiano la partita. L'assistente ti dà consigli (livelli: Attivo, Discreto, Muto).",
                "Allo stadio la curva fa spettacolo: fumogeni, bandieroni, coreografie coi cartoncini e due megaschermi con il risultato e gli spot dei tuoi sponsor. Dopo un gol la telecamera stacca sulla curva in festa.",
                "Con la palla sulla fascia lontana la telecamera ISS alza lo sguardo e mostra gli spalti. Se il telefono è lento, abbassa la qualità della grafica: fumo e bandiere diminuiscono o si spengono.",
                "Parate a due mani, a una mano, di pugno e di piede; chi subisce un contrasto rotola, cade seduto o si salva. Con la pioggia le maglie si sporcano di fango; di sera ogni giocatore ha quattro ombre.",
                "Le panchine sono vive: il Mister cammina, urla ed esulta, le riserve saltano in piedi al gol. Durante l'esultanza il megaschermo fa rivedere l'azione.",
                "Derby e finali hanno coreografie proprie, e cantano anche i tifosi ospiti. Prima delle partite in 3D le squadre entrano in campo (si salta con un tocco).",
                "I difensori sono svegli: chi pressa sta fra il portatore e la tua porta, poi entra col piede, scivola, allunga la gamba, fa muro sul tiro o salta. Entrate alte e aggressività li fanno stare più addosso ed entrare più spesso; troppa aggressività porta più falli.",
                "I portieri hanno Parata e Riflessi nella scheda del giocatore. I riflessi decidono quanto in fretta partono, la parata se trattengono il pallone o lo respingono. Dopo il tuffo cadono, strisciano e si rialzano passando dal ginocchio.",
                "Dodici arbitri, sempre gli stessi: severità, capacità, fiato, dialogo e vantaggio. Chi ha poco fiato resta lontano dall'azione e vede peggio; chi ama il vantaggio lascia giocare. La scheda è nel riquadro della partita.",
                "Gol subito: ogni giocatore reagisce secondo carattere, determinazione, freddezza e morale. Per circa 12 minuti la squadra può essere furiosa (attacca meglio) o smarrita (concede di più). Contano anche l'allenatore e il vice. Dalle urla in panchina scegli «Su la testa, reagite!» per scuoterla.",
                "In campo nessuno resta piantato: chi è lontano dalla palla si muove intorno al suo posto. Il replay usa lo stile 3D scelto in Opzioni. La scenetta di Biagio all'avvio si salta col tasto SALTA.",
                "I giocatori appoggiano davvero i piedi sull'erba, si piegano quando scattano o frenano e non si attraversano più: chi si scontra viene spostato e sente il colpo.",
                "Intro, titolo, ingresso in campo, partita e replay usano tutti lo stile scelto in Opzioni. Lo stile di partenza è 83Kfake.",
                "Prima del fischio, nello stile 83Kfake, le due squadre posano per la foto (un tocco passa alla scena dopo).",
                "A fine partita dal vivo si premia il migliore in campo: voto più alto, a parità chi ha segnato di più. Un tocco porta ai voti."),
            "24/12/2026"),
        Voce("Tattica e formazione", "Undici, moduli e istruzioni.",
            listOf(
                "Trascina i giocatori sul campo; un giocatore ha un ruolo diverso con e senza palla.",
                "Ci sono 11 stili tattici (Gegenpress, Tiki-Taka, Catenaccio...) e puoi salvare tattiche personali. Le squadre del computer li usano in base all'allenatore.",
                "Il vice allenatore consiglia undici e tattica, ma applichi tu: i consigli non cambiano nulla da soli.",
                "Contano anche ruoli secondari, piede e affinità: un giocatore migliora i ruoli con l'allenamento.",
                "Chi entra prende il ruolo del posto (mai un ruolo di un'altra linea); chi va in panchina torna al suo ruolo naturale. Lo stesso vale per i cambi in partita.",
                "Toccando la casella di un modulo la squadra si rimette in ordine: ogni titolare nel ruolo del suo posto, senza spostamenti liberi vecchi.",
                "Tocca il nome di un giocatore (ⓘ) per aprire la sua scheda completa."),
            "20/12/2026"),
        Voce("Profilo allenatore e cerca lavoro", "La tua carriera, come in Football Manager.",
            listOf(
                "Nel menu, Profilo allenatore mostra reputazione a stelle, stile preferito (l'ultimo stile tattico applicato), modulo, mentalità, pressing, linea difensiva e filosofia, anni sulla panchina, titoli, carriera per anno e il miglior undici di sempre (4-4-2, chi ha giocato almeno 10 partite in una stagione con te).",
                "Ogni nome di allenatore con ⓘ si tocca: formazioni prima della partita, classifica allenatori nell'Albo, scheda della squadra. La scheda mostra bravura, fama, stile e se il posto è sicuro, stabile, in bilico o a rischio.",
                "Cerca lavoro elenca le panchine libere, a rischio e in bilico con la possibilità di risposta. Puoi candidarti una volta per club a stagione: se il club risponde, l'offerta arriva in Dirigenza."),
            "21/12/2026"),
        Voce("Mercato e trattative", "Comprare, vendere e scambiare.",
            listOf(
                "Offri dalla scheda del giocatore o da Squadre: offerta, controproposta e, se serve, scambi con altri giocatori.",
                "Si può trattare in qualsiasi momento: il giocatore arriva al primo giorno di mercato aperto e si paga all'arrivo. Senza soldi l'affare salta.",
                "Gli svincolati partono subito in trattativa col giocatore. Alla terza risposta negativa l'affare salta e il giocatore resta deluso per un po'.",
                "Nell'offerta al club puoi aggiungere fino a 2 tuoi giocatori oltre ai soldi: il club li conta circa al 90% del valore (meno se anziani o infortunati).",
                "Vendere: Mercato › Vendite, tocca un giocatore e mettilo in vendita col tuo prezzo. Non c'è più la vendita immediata.",
                "Offerte ricevute (Mercato › Offerte): arrivano solo a mercato aperto, da club di tutto il mondo, circa 1-2 a settimana (di più per chi è in vendita), anche per chi non è in vendita. A volte con 1-2 giocatori più soldi.",
                "Se rifiuti l'offerta di un club più forte per un giocatore non in vendita, a volte (non sempre) lui ci resta male: morale -8. Succede più spesso con i giovani.",
                "Scambi (Società › Scambi, scheda squadra o scheda giocatore): sono la trattativa normale, con soldi e fino a 2 tuoi giocatori.",
                "Ogni offerta vale 3 giorni. Accetti, chiedi di più (massimo 2 volte: il club risponde il giorno dopo) o rifiuti. Se accetti, il club tratta con il giocatore (che può dire no) e poi fa le visite mediche.",
                "Visite mediche: chi è infortunato o molto fragile può non superarle e l'affare salta. Quando compri, più è bravo il tuo fisioterapista più scopre i problemi; dopo una bocciatura quel giocatore non si tratta per 60 giorni.",
                "I filtri del Mercato cercano per età, ruolo, media e contratto. Arrivi e partenze cambiano il clima di spogliatoio."),
            "15/12/2026"),
        Voce("Campionati e coppe", "Classifiche, risultati e tabelloni di tutto il mondo.",
            listOf(
                "Menu › Campionati e coppe: scegli la nazione e la divisione (si parte dalla tua).",
                "Classifica con zone promozione, play-off e retrocessione, totale/casa/trasferta e forma delle ultime 5 partite.",
                "Risultati giornata per giornata e classifica dei marcatori (i primi 20).",
                "🏆 Coppa: tabellone della coppa nazionale turno per turno. Le coppe europee e sudamericane hanno la loro schermata.",
                "Gli altri campionati si giocano negli stessi giorni dei tuoi con il motore vero: le giornate dopo la tua ultima si completano a fine stagione."),
            "16/12/2026"),
        Voce("Cerca", "Trovare giocatori, squadre, club e nazionali.",
            listOf(
                "La ricerca (Cerca, dal menu o dall'icona) apre una ricerca unica: giocatori, squadre, club e nazionali.",
                "Toccando un risultato si apre la sua scheda. Nomi, bandiere e squadre sono collegati tra loro in tutto il gioco."),
            "15/12/2026"),
        Voce("Staff e collaboratori", "Chi lavora per te.",
            listOf(
                "Allenatore, allenatore in seconda (vice), allenatore giovanili, preparatori, fisioterapisti, psicologo, analista video e giardiniere.",
                "Il valore va da 1 a 5 stelle (con mezze stelle): da 3,5 stelle in su c'è un bonus, tra 2,5 e 3 l'effetto è nullo, sotto 2,5 c'è un malus (un posto vacante conta come un malus). Nella scheda trovi la Legenda dei bonus e malus.",
                "Nuovo staff = annunci a cui rispondono i professionisti interessati (almeno tre), rinnovati ogni mese. Gli stipendi dipendono dalla serie.",
                "Il capo dei preparatori assegna ogni giorno un'attività a ogni giocatore in base al suo stato. L'analista video prepara l'avversario."),
            "15/12/2026"),
        Voce("Vivaio e giovani", "Scoprire e far crescere i talenti.",
            listOf(
                "Ogni squadra ha un vivaio con circa 10 giovani a stagione: confermi o scarti. Il parere dell'allenatore giovanili è in giudizi sintetici, più preciso se è bravo.",
                "Gli scout seguono un campionato a tua scelta: costano in base a durata e livello.",
                "I giovani crescono anche senza mentore; un mentore accelera la crescita del 25%.",
                "Scuole calcio: 20 disponibili, al massimo 10 affiliate, con un limite legato alla reputazione. Squadra B e squadra satellite hanno regole proprie."),
            "15/12/2026"),
        Voce("Stadio e strutture", "Migliorie, cantieri e parcheggi.",
            listOf(
                "Dalla schermata Stadio e centro scegli le migliorie: ognuna ha costo, tempo di lavoro e ritorno. I cantieri sono lavori a giorni.",
                "Parcheggi sotterranei: 3 livelli, uno dopo l'altro. Serve il livello precedente e il parcheggio di superficie; ogni livello costa e dura di più ma rende più incassi e tifosi.",
                "Prezzi dei settori in percentuale e posti per settore si regolano nella schermata Stadio. L'atmosfera dà un piccolo vantaggio in casa.",
                "Stadio e centro di allenamento appartengono al club: se cambi squadra ripartono da zero.",
                "Il giardiniere segue campo e cantieri: nella sua scheda vedi lo stato del prato e i lavori in corso."),
            "15/12/2026"),
        Voce("Soldi, sponsor e maglie", "Entrate, uscite e bilancio.",
            listOf(
                "Spot sui megaschermi: per ogni sponsor scegli slogan e animazione, con l'anteprima.",
                "Finanze › Fondi (come in FM): fondo stipendi, ingaggi di giocatori e staff, margine libero, entrate e uscite di mercato della stagione e spesa netta.",
                "La cassa si muove con biglietti, sponsor, maglie, merchandising e diritti, e con stipendi, staff, cantieri e tasse.",
                "Sponsor tecnico e sponsor di maglia hanno contratti; le maglie (casa, trasferta, terza) si cambiano negli anni e il merchandising dipende dal prezzo scelto.",
                "Se la società va in bancarotta viene salvata da un nuovo proprietario. La Serie C non va mai in passivo.",
                "Nel Marketing trovi sponsor e iniziative; il Giornale riassume pagelle, meteo ed xG.",
                "Tra gli sponsor e i cartelloni arrivano anche aziende per cani, tutte inventate: le riconosci dalla zampa nel logo. In partita le vedi a bordo campo e sui megaschermi, ognuna con il suo slogan.",
                "Sulla maglia si vedono la scritta dello sponsor principale e il logo dello sponsor tecnico.",
                "All'inizio la bellezza delle maglie è bassa (1-2 stelle): sale pagando lo studio grafico (Marketing › Studio grafico), con uno sponsor tecnico più prestigioso e con un addetto marketing più bravo. Più sono belle, più si vendono."),
            "16/12/2026"),
        Voce("Spogliatoio e capitano", "Clima di squadra e problemi con i giocatori.",
            listOf(
                "Il clima dipende da risultati, minutaggio, ingaggi, compagni e arrivi/partenze (un 84+ alza il morale, un 90+ rende contenti anche tifosi e sponsor).",
                "Una volta al mese in Società → Spogliatoio puoi premere «Chiedi al capitano/vice»: ti dicono se c'è un problema (mela marcia, gelosia, panchina, ingaggio...) e propongono almeno 3 soluzioni con esiti buoni o cattivi.",
                "L'affidabilità dipende da leader e personalità di capitano e vice: un capitano debole può sbagliare o coprire un amico. Se non c'è nessun problema lo dicono."),
            "15/12/2026"),
        Voce("Imprevisti", "Piccoli guai e colpi di fortuna, a sorpresa.",
            listOf(
                "Ogni giorno c'è una piccola probabilità che accada un imprevisto spiritoso (stadio, tifosi, stampa, giocatori, staff, sponsor, dirigenza, meteo, animali, calcio moderno). Mai più di uno al giorno.",
                "Sono 100 e non si ripetono finché non sono usciti tutti. Ogni imprevisto ha 3 scelte.",
                "Ogni scelta ha un effetto subito (soldi, morale, clima, fiducia, tifosi, condizione, prato, reputazione, popolarità, una botta a un giocatore) e a volte conseguenze dopo 1-3 settimane o dopo 1-3 mesi.",
                "Le conseguenze arrivano nei Messaggi, con il riepilogo di cosa è cambiato, e fermano CONTINUA. I soldi sono in scala con la grandezza del club e un costo non supera mai il budget."),
            "15/12/2026"),
        Voce("Biagio", "Il barboncino del club: mezza guida, mezzo guaio.",
            listOf(
                "In Home Biagio ti dà un consiglio al giorno. Se c'è qualcosa di urgente (cassa, infortuni, spogliatoio, dirigenza) parla prima di quello.",
                "Ogni tanto combina un guaio e tocca a te scegliere. Le scelte cambiano fama, tifosi, spogliatoio, popolarità, soldi o condizione. Molti effetti sono temporanei: dopo qualche giorno arriva la seconda parte.",
                "Biagio si ricorda di come lo tratti. Con amicizia da 65 in su le conseguenze brutte si dimezzano, sotto 30 aumentano.",
                "Le sue 30 scenette si vedono solo all'avvio, mai in partita: scappa dall'addetto col guinzaglio arancione e soprattutto difende la sua pallina da tennis, il suo unico punto debole.",
                "Dopo l'intro e il titolo parte una scenetta di Biagio a caso, nello stile scelto in Opzioni. Alla fine corre verso lo schermo e gli dà una leccata. Un tocco la salta."),
            "24/12/2026"),
        Voce("Tifosi, stampa e dirigenza", "Il mondo intorno alla squadra.",
            listOf(
                "All'avvio parte il filmato dell'intro (circa 20 secondi), con gol o tiro fuori a caso. Un tocco salta al titolo.",
                "Il portiere ha il gesto del rinvio, il campo 3D non si ricarica a metà partita e Biagio non attraversa più le persone.",
                "Nello stile 83Kfake i calciatori e il Mister hanno teste nuove, con naso, orecchie e mascella più veri.",
                "Nello stile 83Kfake le panchine sono coperte, con le riserve sedute e il Mister in tuta.",
                "Il giornale dopo ogni partita cambia testata, tono e foto (tiro, parata, esultanza, abbraccio, cartellino, panchina, presentazione di un acquisto o addio di una cessione) e ha un articolo di spalla: mercato, bomber del giorno o curiosità.",
                "La dirigenza ha fiducia in te in base a risultati e obiettivi; chiede e concede fondi in base al tipo di club.",
                "Le tifoserie hanno rivalità e derby che pesano su tifosi e dirigenza; una curva può anche scioperare.",
                "La Stampa fa domande in conferenza: risposte diverse cambiano reputazione e popolarità.",
                "I trofei vinti restano nella memoria del club per 3 stagioni (il ricordo cala piano): a ogni fine stagione alzano fiducia della dirigenza, umore dei tifosi, clima dello spogliatoio e morale dei giocatori, e lo staff rinnova chiedendo meno. Scudetto e coppe europee contano di più."),
            "24/12/2026"),
        Voce("Campionati, coppe e nazionali", "Dove si gioca.",
            listOf(
                "Se vinci la massima serie, a fine stagione la squadra fa il giro di campo sotto la curva.",
                "Italia (dalla A alla D), Spagna, Inghilterra, Germania e altre massime serie (Olanda, Portogallo, Belgio, Scozia, Turchia, Grecia e altri). Tutti i campionati sono simulati ogni giornata.",
                "Coppe europee giocabili solo per i paesi europei; Coppe sudamericane e coppe nazionali. Playoff e playout con regole reali.",
                "Nazionali: convocazioni e tornei (Europei, Mondiali), con Under 21. Le squadre All Star servono solo per le amichevoli e non sono ingaggiabili."),
            "15/12/2026"),
        Voce("Editor, salvataggi e opzioni", "Modificare i dati e conservare la partita.",
            listOf(
                "Musica nei menu: tre brani originali. Si spegne da Opzioni › Musica nei menu; in partita tace sempre.",
                "L'Editor modifica squadre, giocatori e storico; esporta e importa tutto in JSON con gli id.",
                "Salvataggi: più slot, con esportazione e importazione. Gli imprevisti in corso sono dentro il salvataggio.",
                "Ogni slot conserva anche nome dell'allenatore, modulo e tattica. «Salva ed esci» non sovrascrive i tuoi slot: se sono pieni usa l'autosalvataggio.",
                "Allo stadio il pubblico di casa applaude di sollievo quando gli ospiti sbagliano il tiro.",
                "Condividi (in Salvataggi) manda la carriera con WhatsApp, email o Drive. Chi la riceve salva il file e lo apre con Importa in uno slot libero.",
                "Editor maglie: cambi stile, colori, colletto e bordino delle maglie di tutte le squadre. Qui è gratis per le altre squadre; la tua squadra si disegna in Marketing › Studio grafico, a pagamento. In partita (2D e 3D) le squadre vestono queste maglie: la casa la prima, gli ospiti la prima che si distingue.",
                "Editor in carriera (menu): come l'editor in gioco di Football Manager, cambia subito morale, cure e svincoli di qualsiasi giocatore, livello di centro allenamento e vivaio e la tua reputazione. Cambia l'equilibrio: usalo con giudizio.",
                "Opzioni: difficoltà, velocità, tema (anche scuro), suoni e tutorial. L'app si aggiorna con un clic dalle release.")
            , "21/12/2026")
    )
}
