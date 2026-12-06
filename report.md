Androcalcio — report (aggiornato 04/12/2026: versione 0.9.20 / 29; lavori 1-20 finiti, build verdi su main e feat/psicologo; tutto da provare sul telefono). Lavori vecchi (dal 14 in giù): `report_archivio.md`.

Repo: https://github.com/MJ83-collab/Androcalcio. **Dal 02/12 `main` = `feat/psicologo`** (merge deciso da Marco prima della prova, decisione 123): si lavora su `main`, `feat/psicologo` tenuto uguale. Release **v0.9.0** pubblicata (da `169a69b`).
Versione **0.9.20 / 29** (la release parte da sola al push su main quando la versione è nuova). Contiene lavori 11-20 (verificare la build della 0.9.20). Database: **versione 27**.

## COMANDO PER RIPARTIRE (da incollare nella nuova chat insieme a questo file, modello **Sonnet**; Opus solo per tarare il motore)
> Riparti da questo report.md. Leggi prima "Lavoro 22", "Lavoro 21", "Lavoro 20" e "Lavoro 19". Controlla che l'ultima build su GitHub Actions di `main` sia verde (se rossa, correggi; "adb: Broken pipe" = guasto GitHub, rilancia). Clona https://github.com/MJ83-collab/Androcalcio, ramo `main` (accesso in scrittura; tieni `feat/psicologo` uguale con `git push origin HEAD:main HEAD:feat/psicologo`). Chiedi a Marco com'è andata la prova della 0.9.21 sul telefono a velocità ×1, prima di tutto la vista 3D stile ISS Deluxe (telecamera, giocatori, tabellone, radar, suoni, telecronaca italiana), poi: contrasti e intercetti, fischi (fuorigioco, fallo, infortunio), VAR, recupero 45+N, colpo leggero e barella, velocità di corsa, movimenti secondo la tattica, coreografie dei tifosi, volti nel 2D. Poi i ritocchi che chiede. Regole: closeSeason non va toccata (nemmeno una riga); verifica sempre la build; chiedi a Marco prima di cambiare; dì quale modello serve; "sono al N di M lavori". Modello: Sonnet; Opus solo per tarare il motore.

## Lavoro 17 ✔ (04/12, Opus; tutto da provare sul telefono)
• Taratura: HOME_BONUS 1,24→1,18, HOME_FINISH 1,0 (neutro), GOL_TIRO 0,089→0,093, in LiveMatch.live() chi pareggia dopo l'82' e non parte offensivo diventa difensivo. Risultato CI: Serie A gol 2,59, casa 37,6%, pareggi 29,6%, trasferta 32,8%; divisioni 1-3: casa 40,7/42,7/41,3%, pareggi 26,8/24,6/26,5%. TaraturaMotoreTest: casa ora 38-49% (era 41-49).
• Commento vocale: engine/CommentoVocale.kt (gol con nome e risultato, rosso, VAR, intervallo, fine), letto con la sintesi vocale del telefono in LiveMatchScreen se i suoni sono accesi e velocità < ×20. Test CommentoVocaleTest. ATTENZIONE: esiste già engine/Telecronaca.kt (telecronisti scritti): non sovrascriverlo.
• Zoom 3D: Prospettiva.zoom va piano a 1,3 quando la palla è vicino all'area (bx < 0,2 o > 0,8), torna a 1 altrove. Test zoomVicinoAllArea.
• 0.9.7: trascinamento in Tattica FM ora chiama vm.spostaInZona (posizione libera + ruolo della zona sul giocatore riletto dal DB, avviso "X: ora gioca da R"); prima il ruolo non cambiava (causa non trovata leggendo il codice: se l'avviso non compare, il trascinamento non arriva a onDragEnd). La Formazione ufficiale della Classica ora usa le posizioni libere. Da fare se serve: anche il mini-campo con i numeri.
• 0.9.8 (decisione di Marco 04/12): tolta la vista Classica. Resta solo Stile FM; il tasto "Altre impostazioni" apre TatticaScreen con soloExtra = true (senza moduli, campi e intesa: restano rigoristi, premio, cambi programmati e con condizioni, formazioni salvate, consigli del vice, trappola, ecc.).
• 0.9.9 (decisioni di Marco 04/12): l'intro resta su "TOCCA PER GIOCARE" finché non si tocca (prima andava avanti da sola); scritta "by Marco Jannino" sotto il titolo; dopo l'intro ui/MenuIniziale.kt con solo NUOVA CARRIERA (conferma se c'è una carriera; se esiste custom.json chiede personalizzati/predefiniti, poi chooseStartup(1)) e CARICA CARRIERA (ultima carriera + slot pieni). Tolta la domanda automatica all'avvio. Dopo il caricamento di uno slot l'app si riapre senza intro né menu (prefs dopo_caricamento).
• 0.9.10 (richiesta di Marco 04/12): Staff ha il tasto "Corso di formazione a tutto lo staff" (faiCorsiATutti: salta chi lo ha già fatto in stagione, in ordine di abilità, finché il budget regge; avviso con totale e chi è saltato) e l'interruttore "Rinnovo automatico" (stato rinnovo_auto_staff): a fine contratto rinnova per 3 anni a ingaggio calcolato da Annunci.nuovoIngaggio. DA CONFERMARE con Marco: durata 3 anni è una scelta mia.
• 0.9.11: in Opzioni (ui/Aggiornamento.kt, AggiornamentoSezione) il tasto "⬇ Scarica l'ultima versione di Androcalcio" controlla, scarica e apre l'installazione in un tocco (prima servivano 2 tocchi e il tasto si chiamava "Controlla aggiornamenti").
• 0.9.12: tablet a schermo intero (MainActivity.schermoIntero: decorFitsSystemWindows=false, cutout short edges, nasconde anche navigationBars) per togliere la barra grigia in basso. Non provato: se la barra delle app del tablet (Samsung) resta, chiedere a Marco di guardare Impostazioni > Display > Barra delle app e di dire il modello.
• 0.9.13 (proposte accettate da Marco 04/12): (6) linee di intesa sempre visibili sul campo di Stile FM (verdi 70+/50-69, gialle 30-49, tratteggiate sotto 30, numero a metà linea; Intesa.collegamenti); (9) tasto "Allenamento di intesa" in Tattica FM (+3 alle coppie di vicini dell'undici, ogni 7 giorni di gioco; vm.allenaIntesa); pallone a sfera con 12 pentagoni che ruota mentre rotola (ui/components/Pallone.kt, usato in 2D e 3D), arancione con neve o tempo nevoso. (7) cambi suggeriti: esistevano già (AssistenteLive + AssistenteBubble con Applica), non rifatti. 0.9.14: (1) passaggi: il ricevitore marcato stretto (avversario < 0,06) vale meno (PallonePista.passa); (2) tiri: il portiere si tuffa verso il punto del tiro (PallonePista.tiroVerso, usato in Manga dopo Cervello.applica). DA FARE (meglio Opus): (3) contrasti/intercetti veri durante il volo del passaggio, (4) fallo, fuorigioco e rimessa mostrati con il gioco che si ferma e i giocatori che si riposizionano; velocità di corsa legata a VE e fatica.
• 0.9.16 (revisione bug): il rinnovo automatico dello staff aveva aggiunto 6 righe in closeSeason (regola violata nella 0.9.10): spostato in staffAFineStagione, closeSeason di nuovo 508 righe come a inizio sessione. Menu iniziale: la conferma di "Nuova carriera" ora usa prefs team_id (vm.carrieraInCorso), prima poteva saltare se il database non era ancora caricato e cancellare la carriera senza chiedere. Schermo intero: padding solo per il foro della fotocamera (WindowInsets.displayCutout) in MainActivity. Build rosse 0.9.13-0.9.14: import assertNull mancante nel test (corretto in 0.9.15); 8840b3b feat: guasto adb dell'emulatore GitHub.
## Lavoro 22 (06/12, Opus; 0.9.22 / 31; da provare sul telefono)
- Crash del 04/12 `IllegalStateException: Couldn't read row 908 ... CursorWindow` nel Mercato: `market()` con ruolo "%" leggeva tutti i giocatori (più di 2 MB) mentre il gioco scriveva sulla tabella.
- Correzione: `@Transaction` su `market`, `matches`, `goals`, `albo`, `teams`, `allPlayersFlow`; Mercato limitato ai migliori 400 (`LIMIT 400`).
- Nuovo `Flow.sicuro()` nel ViewModel prima di ogni `stateIn`: riprova 3 volte, poi salva l'errore e mostra un avviso invece di chiudere l'app. Ogni nuovo `stateIn` va scritto come `.sicuro().stateIn(...)`.
- Controllo crash del resto del codice (`!!`, liste vuote, `nextInt(0)`): nessun altro crash certo.

## Lavoro 21 (06/12, Opus; 0.9.21 / 30; da provare sul telefono)
Richiesta di Marco: 3D al 99% come International Superstar Soccer Deluxe (SNES), grafica, sonoro e animazioni. Decisioni: vista ISS **sostituisce** la 3D di prima; telecamera vicina (pochi giocatori grandi); telefono in orizzontale; telecronista in italiano. Niente grafica o suoni Konami: tutto disegnato e sintetizzato da noi.
• Telecamera (engine/Prospettiva.kt): alta (~47°), vicina (vistaMetri 18), segue la palla anche in largo; `taglio` -0,62 inclina le linee trasversali come in ISS. ZOOM_PERICOLO 1,15. Test lineeTrasversaliInclinate.
• Prato (Pitch3D.kt): 20 strisce trasversali (escono in diagonale), verdi brillanti, grana di puntini fissi sul terreno (`grana`), linee più spesse.
• Giocatori (Atleta3D.kt, Animazioni.kt): ombra netta più grande; anello arancione solo sotto chi ha la palla; corsa in profondità vista di schiena (numero) o di faccia (`Stato.frontale`, `atletaFronte`); gesti nuovi PASSAGGIO (palla < 19 m/s) e TESTA (palla a 1,6-3,2 m); CALCIO = tiro. Tolto il nome sopra la testa. Test in AnimazioniTest.
• Scritte (Pitch3D.kt, Scritte3D): bandiere con il nome sotto, punteggio grande bianco bordato viola (`TestoIss`), icona del tempo 1/2 che si riempie e minuto; in basso fasce azzurre con il giocatore più vicino alla palla per squadra (nome, POR/DIF/CEN/ATT, numero, cartellino); radar azzurro al centro con linee a puntini, quadratini blu e rossi.
• Sonoro: `python3 tools/genera_musica.py effetti` crea res/raw/sfx_* (fischietto con trillo, fischio breve, triplice fischio finale, tocco, tiro, parata, rete, palo). Riproduttore usa SoundPool al posto dei beep di sistema. Tocco di palla a ogni passaggio/tiro nel 3D (`Suoni.campo`, impostato da LiveMatchScreen). In partita niente musica (come ISS): folla, cori, fischietto, tocchi.
• Telecronaca italiana breve (CommentoVocale): in più "Si parte!", "Che parata!", "Fuori!", "Ammonito X!", "Fuorigioco!", "Rigore!", "Giocatore a terra."; le frasi minori si saltano se la voce sta ancora parlando (`importante`). Voce più veloce (1,2) e un po' più alta.
• Da decidere dopo la prova: distanza telecamera (vistaMetri), inclinazione (taglio), velocità della voce, volume dei tocchi. Il 2D non è cambiato.

## Lavoro 20 (04/12, Sonnet; 0.9.20; da provare sul telefono)
• Lavoro mentale individuale a 500 euro.
• Migliorie nuove (engine/Migliorie.kt): LCD, secondo maxischermo, museo interattivo, tunnel VIP, 4 al centro, aree Squadra e Giovanili.
• Eventi (engine/Iniziative.kt, scheda "Eventi" in Strutture): beneficenza, spot, scuole; uno per categoria ogni 4 giornate. Importi scelti da Claude.
• Cartelloni LCD: 3 sponsor per settore, ognuno 80% del valore; in partita (ui/ScenaEsultanza.kt) in casa i tuoi sponsor, fissi o a rotazione.
• 16 esultanze nuove (totale 66) con oggetti, mister, arbitro, scritta grande, stile anni '90.

## Lavoro 19 (04/12, Sonnet; 0.9.19; da provare sul telefono)
• Gol: engine/ScenaTiro.kt (calcio del tiratore, tuffo del portiere, rete gonfia) in 2D, 3D, dal vivo e nel replay.
• Delega staff: engine/Delega.kt + eseguiDeleghe() nel ViewModel (chiamata da salvaGiorni; closeSeason non toccata). Spende finché c'è budget. Giovanili e analista non hanno azioni delegabili. Limiti scelti da Claude: lavoro mentale 1 a settimana, operazione solo con stop da 4 turni, 1 test fisico per giorno salvato.
• Seduta psicologo 500 euro (il lavoro mentale individuale costa ancora 40.000 + abilità*800: da decidere).
• Curva: sempre attiva, cambia ogni 4 minuti, olé e figura generata, più grande, anche nel replay; cori ripetuti secondo l'umore.
• Richieste nuove di Marco, da concordare: miglioramenti di squadra, stadio, centro allenamento e giovanili; cartelloni in partita coerenti con gli sponsor, normali e LCD; esultanze più divertenti e varie.

## Lavoro 18 ✔ (04/12, Opus; versioni 0.9.17 e 0.9.18; tutto da provare sul telefono)
• 0.9.17 (richieste di Marco 04/12):
  ◦ Contrasti e intercetti veri (ui/Manga.kt PallonePista: contrasti attivi solo nei minuti senza episodio, così i gol del motore non cambiano; scritta CONTRASTO/INTERCETTO; l'azione si interrompe con sim.persa).
  ◦ Fischio: FUORIGIOCO, FALLO · GIALLO/ROSSO, INFORTUNIO, VAR fermano palla e giocatori (sim.ferma), poi punizione all'altra squadra. VAR: 6,5 s, l'arbitro va al monitor a bordo campo (2D e 3D).
  ◦ Recupero primo tempo (LiveMatch.recuperoPrimo, solo dal vivo): VAR + infortuni/colpi del primo tempo, 0-4 minuti giocati restando al 45' (orologio 45+N, m.etichetta). Il recupero del secondo tempo contava già VAR e infortuni.
  ◦ Velocità di corsa dalla VE (0,8-1,25).
  ◦ Colpi leggeri (LiveMatch.colpo, COMMENTO che inizia con COLPO, flusso rngI): a terra 3 s, poi zoppica 6 s, poi riprende. Infortunio grave: barella con due medici (2D e 3D), il cambio lo faceva già il motore. Frequenza infortuni veri non toccata.
  ◦ Cervello.Tattica: pressing, linea, ampiezza, mentalità di ogni squadra guidano i movimenti (blocco che sale/scende, linea alta/bassa, squadra larga/stretta, difensori che accompagnano l'azione, attaccanti alti senza palla).
  ◦ Pubblico.Coreo: 30 coreografie (umore min..max), tutte con i colori sociali: mosaici (strisce, scacchi, diagonale, onde, cuore, stella, cerchi), scritte a mosaico FORZA / SIAMO NOI / OLE (font 3x5 in Spalti.kt), olé, coriandoli, cartoncini, bandiera gigante, battimani, bandierine, fumogeni e torce, striscioni di sostegno, contestazione e silenzio con umore basso.
• Volti nel 2D (decisione 131, ok di Marco 04/12): testina sopra ogni pallino con pelle, capelli, occhi, barba e fascia (Manga.kt, pallino).
• 0.9.18 (correzione build): la 0.9.17 non compilava perché dentro una lambda `it` era l'evento, non il package. Riferimenti a `EventType` sostituiti con un import. Build verde, nessun cambio di gioco.

## Lavoro 16 ✔ (04/12, tutto da provare sul telefono; nulla visto girare dall'autore)
• Intro del rigore ✔ (decisioni di Marco: stile pixel ok, 10-12 s, portiere giallo, palla all'incrocio, musica dopo il bagliore): 70 fotogrammi in res/drawable-nodpi (strumenti/intro_ps1/rigore.py), ui/IntroScena.kt li mostra a 8 al secondo; battito, fischio, tiro, rete, bagliore, GOL, titolo, musica rock da 9,1 s (tools/genera_musica.py modo rigore).
• Predefiniti: tutto in una transazione, stato cambiato solo dopo il commit, finestra "Caricamento dei dati…", errori di sfondo non chiudono più l'app (gestoreErrori su ogni launch). Causa vera mai vista.
• Tattica: trascinare un giocatore in un punto libero ora cambia posizione e ruolo della zona (TatticaFm.kt).
• Velocità: ×½ (8 s a minuto), ×1 = 4 s a minuto, ×2, ×4, ×20.
• Rivedi: il replay riparte davvero; chip "Rivedi tutti i gol" a fine partita.
• Pubblico: 6 suoni nuovi (boato, ooh, sospiro, fischi, coro, tensione) scelti dall'evento; volume della folla segue la situazione (Suoni.intensitaSituazione).
• Cervello dei giocatori (engine/Cervello.kt, usato in ui/Manga.kt): chi attacca cerca spazio e rispetta il fuorigioco, i terzini si sovrappongono; chi difende pressa col più vicino, copre, marca, tiene la linea; portiere tra palla e porta. Test CervelloTest. Parametro pressione non collegato (fisso 0,5).
• Partita: righe Falli/Angoli/Fuorigioco. Giocatori 3D più robusti. Tolta la vecchia funzione omino().
• Taratura dopo bonus casa 1,02: gol 2,56, casa 44,5% (obiettivo 40), pareggi 25,8% (28), trasferta 29,7% (32). **Resta da tarare** (Opus).
• Già esistenti e non rifatte: energia nei cambi, consiglio del vice con Applica, radar. Non fatte: commento vocale, zoom camera 3D.
• Decisioni aperte: dubbio sull'ampiezza dei centrocampisti nel 3-5-2.

