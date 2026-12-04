Androcalcio — report (aggiornato 04/12/2026: lavori 15, 16 e 17 finiti, build verdi su main e feat/psicologo; versione 0.9.6 / 15; tutto da provare sul telefono)

Repo: https://github.com/MJ83-collab/Androcalcio. **Dal 02/12 `main` = `feat/psicologo`** (merge deciso da Marco prima della prova, decisione 123): si lavora su `main`, `feat/psicologo` tenuto uguale. Release **v0.9.0** pubblicata (da `169a69b`).
Versione **0.9.18 / 27** (release v0.9.5 parte da sola al push su main). Contiene lavori 11-17. Build verdi su `main` e `feat/psicologo` (ebb0810). Database: **versione 27**.

## COMANDO PER RIPARTIRE (da incollare nella nuova chat insieme a questo file, modello **Sonnet**; Opus solo per tarare il motore)
> Riparti da questo report.md. Leggi prima "Lavoro 17" e "Lavoro 16". Controlla che l'ultima build su GitHub Actions di `main` sia verde (se rossa, correggi; "adb: Broken pipe" = guasto GitHub, rilancia). Clona https://github.com/MJ83-collab/Androcalcio, ramo `main` (accesso in scrittura; tieni `feat/psicologo` uguale con `git push origin HEAD:main HEAD:feat/psicologo`). Chiedi a Marco com'è andata la prova dell'APK 0.9.6 (commento vocale, zoom 3D vicino all'area, testine nel 2D, risultati più realistici) e: intro del rigore, crash "Predefiniti" (se l'app si chiude, fatti incollare il testo della finestra con "Copia"), trascinamento in Tattica, velocità ×½/×1/×2/×4/×20, tasto Rivedi, suono del pubblico, movimento dei giocatori (Cervello). Poi i ritocchi che chiede. Regole: closeSeason non va toccata (nemmeno una riga); verifica sempre la build; chiedi a Marco prima di cambiare; dì quale modello serve; "sono al N di M lavori".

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
• 0.9.17 (Lavoro 18, richieste di Marco 04/12, Opus):
  ◦ Contrasti e intercetti veri (ui/Manga.kt PallonePista: contrasti attivi solo nei minuti senza episodio, così i gol del motore non cambiano; scritta CONTRASTO/INTERCETTO; l'azione si interrompe con sim.persa).
  ◦ Fischio: FUORIGIOCO, FALLO · GIALLO/ROSSO, INFORTUNIO, VAR fermano palla e giocatori (sim.ferma), poi punizione all'altra squadra. VAR: 6,5 s, l'arbitro va al monitor a bordo campo (2D e 3D).
  ◦ Recupero primo tempo (LiveMatch.recuperoPrimo, solo dal vivo): VAR + infortuni/colpi del primo tempo, 0-4 minuti giocati restando al 45' (orologio 45+N, m.etichetta). Il recupero del secondo tempo contava già VAR e infortuni.
  ◦ Velocità di corsa dalla VE (0,8-1,25).
  ◦ Colpi leggeri (LiveMatch.colpo, COMMENTO che inizia con COLPO, flusso rngI): a terra 3 s, poi zoppica 6 s, poi riprende. Infortunio grave: barella con due medici (2D e 3D), il cambio lo faceva già il motore. Frequenza infortuni veri non toccata.
  ◦ Cervello.Tattica: pressing, linea, ampiezza, mentalità di ogni squadra guidano i movimenti (blocco che sale/scende, linea alta/bassa, squadra larga/stretta, difensori che accompagnano l'azione, attaccanti alti senza palla).
  ◦ Pubblico.Coreo: 30 coreografie (umore min..max), tutte con i colori sociali: mosaici (strisce, scacchi, diagonale, onde, cuore, stella, cerchi), scritte a mosaico FORZA / SIAMO NOI / OLE (font 3x5 in Spalti.kt), olé, coriandoli, cartoncini, bandiera gigante, battimani, bandierine, fumogeni e torce, striscioni di sostegno, contestazione e silenzio con umore basso.
• Volti nel 2D (decisione 131, ok di Marco 04/12): testina sopra ogni pallino con pelle, capelli, occhi, barba e fascia (Manga.kt, pallino).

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

## Lavoro 14 ✔ (03/12, tutto da provare sul telefono; nulla visto girare dall'autore)
- **Intro manga** (`ui/StadioIntro.kt`, chiamata da `IntroScena.kt`): stile Sakamoto Days, inchiostro nero, retino, linee di velocità; portiere in porta, bandiere che sventolano, pallone con cuciture, posa a gambe larghe prima del tiro. Tempi: posa 0-2,3 s, rincorsa 2,3-3,4, tiro 3,4, gol 4,9 (flash).
- **14a Motore tarato** (Opus): `engine/Taratura.kt` (costanti), `LiveMatch` le usa; contatori solo-statistica con un generatore a parte (`rngS`) così i risultati non cambiano; `engine/StatExtra.kt` (falli, angoli, fuorigioco, `Conteggi`), `MatchReport.contaCasa/contaOspiti`. Test `CalibrazioneSerieATest`: 1000 partite a ogni build, stampa righe `CALIBRAZIONE` nel log CI. `CinicoTaraturaTest` allargato a 2,2-3,0 gol.
  | Per partita | Gioco | Serie A |
  |---|---|---|
  | Gol | 2,55 | 2,56 |
  | Tiri | 25,6 | ~25 |
  | In porta | 8,8 | ~8,5 |
  | Falli | 23,0 | ~24 |
  | Angoli | 9,6 | ~9,5 |
  | Fuorigioco | 3,6 | ~3,5 |
  | Gialli | 3,71 | 3,8 |
  | Rossi | 0,18 | 0,21 |
  | Rigori | 0,30 | ~0,3 |
  | Passaggi/squadra | 491 (83%) | ~470 (83%) |
  Valori finali: `AZIONI_MINUTO` 0,59; `GOL_TIRO` 0,089 (0,03-0,20); `PARATE` 0,265; `GIALLI_MINUTO` 0,042; `ROSSO_DIRETTO_MINUTO` 0,0002; `AMMONITO_PRUDENTE` 0,5; `FALLI_MINUTO` 0,091; `ANGOLI_AZIONE` 0,175; `FUORIGIOCO_AZIONE` 0,066; `PASSAGGI_MINUTO` 8,5; `PASSAGGI_BASE` 0,64; `PASSAGGI_PA` 0,26. Solo gol, gialli e rossi vengono da fonti precise; il resto è stima.
  - **Difetto aperto:** vittorie in casa 45,4% (obiettivo 40%), pareggi 24,5% (28%).
  - Falli, angoli e fuorigioco sono contati ma **non ancora mostrati** nelle schermate STAT.
- **Forze da classifica Sofascore del 03/12/2026**: Serie A, Serie B, Premier e Liga già con le squadre giuste; cambiato solo l'ordine in `assets/squadre.json` (media tra ordine vecchio e classifica di oggi). `assets/rose_fisse.csv` rigenerato (`06fce0c`): vale solo per le carriere nuove. Promozioni e retrocessioni reali non applicate.
- **14b Giocatori 3D articolati** (`engine/Animazioni.kt`, `ui/components/Atleta3D.kt`, `Pitch3D.kt`): corpo snodato 1,83 m con proporzioni PES; corsa (passo dalla velocità, `PASSO_M` 2,2), calcio (0,45 s), scivolata (0,8 s, quando si ruba palla), tuffo del portiere (0,9 s); posa di esultanza da `o.pose`. Test `AnimazioniTest`. La vecchia `omino()` in `Pitch3D.kt` non è più usata (da togliere).
- Ultimo commit `dbf7746`, build verdi su `main` e `feat/psicologo`.

## Lavoro 13 ✔ (03/12, tutto da provare sul telefono; nulla è stato visto girare dall'autore)
- Vivaio scorre (`VivaioScreen`); GIOCA IN 2D/3D su due righe se stretto (`PartitaScreen`); 3D senza uscire dal riquadro.
- Forza: grandi club 86-88 (`RoseFisse.BONUS_CLUB`, regola stella ≥85), Inter Miami = "Miami Fenicottero" ~75 con vecchia stella inventata (`slotMiami`). CSV congelato rigenerato dal log CI (`a59d9a3`); test economici allargati (A mediana ≥ 4,0M, minimo > -20M): da tarare dopo la prova.
- Tattica: `engine/ModuloEffettivo.kt`: nome "4-3-3" o "Personalizzata d-c-a" sotto i moduli (`TatticaFm`). **Dal motore** (Opus): `MatchEngine.top/ratings/shooter` usano la linea in cui il giocatore è schierato (`lineaPartita`); bonus del modulo riconosciuto o calcolati dalle linee (`calcola`, limiti 0,85-1,15); con meno di 11 resta il modulo scelto. Test in `ModuloEffettivoTest`.
- Musica di partita tolta (restano cori e fischi); intro con brano rock originale (`tools/genera_musica.py intro`) e nuova apertura stile Virtua Striker (`ui/StadioIntro.kt`: stadio di notte, giocatore di spalle, tiro, GOL!).
- 50 esultanze (`engine/Esultanza.kt`, gesti nel 3D e nel 2D); replay automatico del gol sempre saltabile.
- Rigori e punizioni da dietro il battitore: `engine/Piazzato.kt` + `ui/CalcioPiazzato.kt` (porta, barriera, portiere, esito GOL/PARATO/FUORI/PALO); `Scene.PUNIZIONE` ora sempre scena maggiore. Disegno a blocchi, da ritoccare dopo la prova.
- 3D in prospettiva stile PES (`engine/Prospettiva.kt`, `Pitch3D.kt`): telecamera laterale che scorre, giocatori lontani più piccoli, tribuna con flash, cartelloni, nome sopra chi ha la palla. `Falso3D` resta per l'omino e per l'intro del vecchio modo.
- 6b presidente e 6c giocatore del giornale in pixel HD 24x34 (`engine/DisegniHd.kt`; `PresidenteMomenti.DISEGNO` ora li legge da lì).
- Staff in scena (`engine/StaffMomenti.kt`, `ui/StaffScena.kt`, Home): fisioterapista per infortunio grave di un titolare (≥6 giornate), osservatore al rientro con giocatori trovati; una volta sola, mai insieme al presidente. **L'allenatore in seconda NON c'è** (Marco ha scelto solo medico e osservatore): da chiedere se lo vuole e con quali notizie. Stessa sagoma del presidente con colori diversi.

## Lavoro 12 ✔ (03/12, da provare)
- 12a `engine/NottiBrave.kt` + `provaNotteBrava` nel ViewModel: ogni ≥3 partite, 30%, esce chi ha PR < 50. Effetti subito (condizione -10/-20, +0,5 kg); evento con richiamo, multa 10%/25% (detratta dal budget), fuori rosa, capitano che parla, lascio correre; reazioni per carattere ed età; alla 3ª recidiva (PR<40) richiesta di cessione. `Scelta` ha i campi `multaPct` e `fuoriRosa`. Recidive in `stato` (`notti_recidive`).
- 12b `engine/Preferenze.kt`: squadra, allenatore e 2 compagni preferiti (da nome e nazionalità, nulla salvato, 1 su 5 indifferente); +morale a ogni partita (`dopoMiaPartita`), riga "Preferenze" nella scheda.
- **Mancano:** fuori rosa dura una partita sola (puoi rimettere il giocatore); notti brave delle altre squadre come notizie; rischio infortunio più alto dopo la notte (decisione 148); voglia di firmare per club/allenatore preferito calcolata (`vogliaDiFirmare`) ma non collegata a rinnovi e mercato.

## (vecchio) Lavoro 12: piano originale
1. **Notti brave**: chi ha poca professionalità esce la sera; il giornale lo racconta; arriva tardi o salta l'allenamento. Tu puoi parlargli o multarlo/sospenderlo. Reazioni diverse per carattere, età ed esperienza. Puoi chiedere a capitano e vice di parlargli; le "mele marce" non cambiano e dopo un po' spogliatoio, tifosi e dirigenza chiedono la cessione.
2. **Preferenze in stile FM**: per ogni giocatore squadra preferita, allenatore preferito, giocatori preferiti.
Basi già presenti: `Mente` (professionalità PR, autocontrollo AU, leadership, spirito di squadra), `Personalita` (6 tipi), `Leadership` (capitano, vice), `Psicologo`, `Giornale`, `Relazioni`, `Tifoserie` (`ultras`), `Proprieta`. Probabilmente senza database nuovo (chiavi in `stato`). Modello: Sonnet; Opus solo se serve `closeSeason`. Numeri e sanzioni: decisioni 146-150.

**Come si lavora (note pratiche):** la build locale non funziona (niente rete): si controlla solo su GitHub Actions dopo il push (circa 10 minuti; `gh run list`). Il tester dell'app è Marco, sul telefono. Ogni release richiede di alzare `versionName` e `versionCode` in `app/build.gradle.kts` (ora 0.9.2 / 11): la release parte da sola al push su `main`; due push ravvicinati con la stessa versione fanno fallire il secondo giro (tag già esistente), senza danni. L'app controlla le release da sola e propone "Aggiorna ora".

**Meteo (lavoro 10): finito** (6 passi su 6), resta la prova sul telefono.

**Modello consigliato:** Sonnet per passo 3, 6b, 6c, lavoro 12 e lavoro 8.

## Piano campionati e nazionali (sono al 7 di 7: finiti)
1. **Bug annunci staff** ✔ (resta la prova sul telefono): ogni pubblicazione porta persone nuove (`Annunci.risposte` con `rng` casuale); chi è già nel tuo staff non compare. Il cambio di inizio mese resta fisso nel mese.
2. **Nazioni da 16 a 42** ✔ (resta la prova): `RoseFisse.codes` (26 nuove), cognomi in `Nomi.kt`, maglie in `Nazionali.KIT`, `EUROPA` +7. Mondiali 32, Europei e U21 16 (`Nazionali.partecipanti` = potenza di 2). Il generatore delle rose fisse usa ancora le 16 nazioni di prima (`CODES_GENERATORE`), altrimenti cambia il file congelato (test `rosaCoincideConIlFileCongelato`).
3. **10 campionati europei** ✔ (resta la prova sul telefono; dettagli nella sessione 01/12): nuovo `squadre_europa2.json`, solo carriere nuove, numero di squadre reale (andata e ritorno): Rep. Ceca 16, Polonia 18, Norvegia 16, Danimarca 12, Svizzera 12, Austria 12, Croazia 10, Svezia 16, Ucraina 16, Serbia 16. Forza secondo il ranking UEFA di novembre 2026: Rep. Ceca 71→59, Polonia 70→59, Norvegia 70→58, Danimarca 70→58, Svizzera 69→58, Austria 69→58, Croazia 68→56 (due grandi), Svezia 67→57, Ucraina 67→56, Serbia 66→55 (due grandi). Scozia 67→57 con due grandi (era 70→60). "Grandi" = prime N squadre +3 sulla scala: Turchia 3, Grecia 4, Croazia 2, Serbia 2, Scozia 2 (parametro per paese). Grecia da 18 a 14 squadre (tolte le 4 più deboli da `squadre_europa.json`, solo carriere nuove), forza 71→61 invariata; Turchia resta 18 squadre, 74→62. Stranieri ~1 su 4 da tutte le 42 nazioni. Aggiungere ovunque la nazione: bandiera (`PlayerSheet.kt` ~50, anche le 26 nazionalità), colori (`CalendarioScreen.kt` ~383, `Trofei.kt` ~190, `Components.kt` ~563), derby (`Stili.kt` ~440), economia (`Economia.kt` ~42), `FATTORE_STADIO`, `COGNOMI` in `SeedData`. `leagueRange` si usa solo alla creazione: la modifica della Scozia non tocca i salvataggi né il file congelato.
4. **Sud America + MLS** ✔ (resta la prova sul telefono; bug MLS corretto in `cbf596a`, vedi sessione 01/12 terza parte): nazioni 44 (Cina, Russia), nuovo `squadre_america.json` con 128 squadre inventate, solo carriere nuove. Squadre e forza (Opta Power Rankings nov. 2026, prima→ultima): Colombia 20 squadre 70→58; Ecuador 16 69→57; Paraguay 12 68→56 (2 grandi); Cile 16 66→55 (2 grandi); Perù 18 65→54 (3 grandi); Uruguay 16 65→54 (2 grandi); MLS 30 squadre in due Conference da 15 ("MLS Est" e "MLS Ovest", stesso livello) 70→58, nazionalità dei giocatori miste (a caso tra le 44). Regole sudamericane (`RoseFisse.SUDAMERICA`: titolare da esportazione, più talenti, niente stelle europee, biglietti al 60%) per Brasile, Argentina e i 6 paesi nuovi, MLS esclusa. Russia agli Europei e U21.
5. **Coppe europee** ✔ (resta la prova sul telefono):
   1. ✔ `e1cf329` + `6b6e872` Motore (`CoppeEuropee.kt`): nelle carriere con i paesi nuovi Coppa Europa e Coppa delle Coppe a 32 squadre, dai sedicesimi (`STAGE_SEDICESIMI` = 209). Posti: 5 grandi 2+2, Olanda/Portogallo/Belgio/Turchia/Scozia/Grecia da 1 a 2, 10 paesi nuovi 1 in Coppa Europa e 1 in Coppa delle Coppe (`PAESI_NUOVI`, prime divisioni aggiunte a `PRIME_DIVISIONI`), Coppa dei Campioni invariata. Parametro `allargate` in `qualificate` (vero se nella carriera c'è un paese nuovo). Carriere vecchie: tutto come prima (16). `primoTurno` tiene le più forti fino a 4/8/16/32. Supplementari e rigori anche nei sedicesimi (`finalizza` usa `inGironi`). Premio dei sedicesimi: solo la partecipazione. Test `CoppeEuropeeTest`; `StagioniDiFilaTest` limitato a una carriera vecchia.
   2. ✔ `4b0c7ad` Sedicesimi dopo le giornate 15 (andata) e 17 (ritorno) (`Turni.EU_SEDICESIMI`), banner "Sedicesimi", schermata Europa col numero vero di squadre (16 o 32: prima diceva sempre 32). I nomi del turno nelle schermate c'erano già (`nomeTurno`). Test `TurniTest.sedicesimiNelleGiornateDeiGironiPrimaDegliOttavi`.
   3. ✔ Test e build verdi su GitHub Actions.
5b. **Coppa dei Campioni del Sud America (giocata)** ✔ (resta la prova sul telefono): 32 squadre, Brasile 7, Argentina 7, Uruguay, Cile, Colombia, Paraguay, Perù, Ecuador 3 ciascuno; MLS esclusa. 8 gironi da 4, poi come la Coppa dei Campioni. Quarta voce di `CoppeEuropee.Coppa`. Sostituisce la scritta "Copa Sudamericana" (`Sudamericana` in `Societa.kt`, usata in `qualificateEuropee` ~585).
   - **Date (tabella fissa, decisa da Marco):** gironi dopo le giornate 31, 32, 33, 34, 37, 38 (14 apr – 2 giu; reali 7 apr – 27 mag); ottavi 39/40, quarti 41/42, semifinali 43/44, finale 45 (21 lug). Mercoledì. Giornate 30, 35, 36 = nazionali, evitate. 32 e 34 sono della Coppa nazionale solo nelle coppe con 7 turni (es. Italia con Serie C): controllare con un test che Brasile e Argentina non le usino. `GIORNATA_MAX_DATA` (43) va alzato; controllare che la chiusura stagione aspetti la finale (se serve toccare `closeSeason`: Opus, avvisare prima).
   - **Premi:** 40% della Coppa dei Campioni. **Trofeo:** nuovo `TipoTrofeo`, disegno della Coppa dei Campioni in oro e verde. **Schermata:** Europa con un quarto pulsante "Sud America"; per le squadre sudamericane si apre su questa coppa.
   - ✔ Passo 1 `be055c4` + `0e72edc`: `Coppa.SUD` in `CoppeEuropee.kt`, league `SUDAMERICA|CAMPIONI` (`KEY_SUD`, `isSudamericana`, `coppaDi`; `isEuropea` vale anche per SUD = "coppa continentale"), `PRIME_SUD`, `PAESI_SUD_NUOVI`, `POSTI_SUD`, `qualificateSud`, `qualificateSudIniziali` (vuoto nelle carriere vecchie: `conSudamericana`), premi 40% esatti. Non ancora chiamata dal ViewModel. Trofeo provvisorio = Campioni (EuropaScreen, HomePc). Calendario e HomePc usano `isEuropea`/`coppaDi` invece di "EUROPA|". `StagioniDiFilaTest` limitato alle 3 coppe europee.
   - ✔ Passo 2 `00f9110`: date in `Turni.kt` (`sudamericano`, `SUD_*`), `GIORNATA_MAX_DATA` 46 (Supercoppa 28 luglio in tutte le carriere, scelta di Marco), banner "Sud America". Coppe nazionali sudamericane finiscono entro la giornata 26 (test). `closeSeason` non toccata: il pulsante "Chiudi stagione" aspetta le tue partite di coppa (`cupMatches` include tutte le `Coppa.values()`), le altre le simula `simulaEuropa`.
   - ✔ Passo 3 `fb480be`: nuovo file `engine/CoppaSudamericana.kt` (`KEY`, `isSudamericana`, `PRIME`, `PAESI_NUOVI`, `POSTI`, `qualificate`, `siGioca`, `siGiocaNazioni`, `qualificateIniziali`); in `CoppeEuropee.kt` resta solo `Coppa.SUD` (sorteggi, rigori, premi in comune). ViewModel: qualificate iniziali in `assicuraCoppeEuropee`; in `qualificateEuropee` (fuori da `closeSeason`) carriere nuove = posti dalla classifica, vecchie = "Copa Sudamericana" come prima. Build e test verdi.
   - ✔ Passo 4 `5e58be6`: `Screen.SUDAMERICA` "Coppe sudamericane" (voce nel menu laterale solo se `CoppaSudamericana.siGioca`), `EuropaScreen(sud = true)`; Europa torna a 3 pulsanti. Trofeo `TipoTrofeo.SUD` (Coppa dei Campioni d'oro, anse e piedistallo verdi) in schermata, Home (`HomePc`) e `trofeoDa` (Albo). Test `TrofeiTest`. Build e test verdi.
   - ✔ Passo 4b `954de0a` (Opus): Albo delle coppe continentali spostato fuori da `closeSeason` in `CoppeEuropee.albo` (5 righe tolte, 1 aggiunta); zona "Sud America" per la coppa sudamericana, "Europa" invariata. Test `alboZonaSudAmericaSeparataDallEuropa`. Build e test verdi.
   - Note del passo 3 (fatte): `assicuraCoppeEuropee` (~494) e `avanzaEuropa`/`simulaEuropa` girano già su tutte le coppe: basta aggiungere `qualificateSudIniziali` a ~496 e, in `qualificateEuropee` (~574), `PRIME_SUD` al posto di Brasile/Argentina (oggi solo loro, con `Sudamericana.assegna`; carriere vecchie invariate). Albo: dentro `closeSeason` (~4132) la zona è fissa "Europa".
   - Passi: 1. Motore ✔. 2. Date ✔. 3. File proprio + collegamento nel ViewModel ✔. 4. Schermata a parte, menu, trofeo ✔. 4b. Albo "Sud America" ✔. 5. Test e build ✔ (`10b0053`).
6. **Test e build finali** ✔: nessun bug certo, nessuna modifica al codice (vedi sessione 01/12 nona parte).
7. **Partita in falso 3D** ✔ (resta la prova sul telefono, mai vista girare): opzione in più accanto al 2D, stesso motore di partita. Il prototipo HTML non c'era: omini e colori disegnati da me.
   - ✔ Passo 1 `b48971a`: `engine/Falso3D.kt` (`proj`: campo ruotato 40°, schiacciato al 60%; `Telecamera`: segue la palla, `INSEGUIMENTO` 0,12, non esce dal campo) + `Falso3DTest`.
   - ✔ Passo 2 `e1d09cf`: `ui/components/Pitch3D.kt` (`Campo3D`, `Omino3D`): prato a strisce, linee in misure reali, porte, omini pixel 12x17 (disegni in `Falso3D.PASSI`) con ombra e 2 passi, anelli blu (casa) e arancio (ospiti), palla con ombra. `MangaPitch(vista3D, hud3D)`: stessi movimenti del 2D. Vista di 52 m di larghezza (`VISTA_METRI`).
   - ✔ Passo 3 `7b9c240`: `Hud3D`: tabellone (bandiere, sigle, punteggio, icona del tempo, minuto), pannello di chi è più vicino alla palla (numero, cognome, ruolo, cartellino), radar, scritte GOL! / FALLO / AMMONITO / ESPULSO per 2,5 s. FALLO compare anche su punizioni e rigori (non c'è un evento fallo).
   - ✔ Passo 4 `d65cf1e`: pulsanti "GIOCA IN 2D" / "GIOCA IN 3D" (schermata Partita) e "2D" / "3D" / "Simula" (finestra del Calendario); tasti "Vista 2D" / "Vista 3D" durante la partita; scelta ricordata (`ui/Vista3D.kt`, chiave `vista_3d`); replay dei gol in 3D (senza tabellone e radar).
   - ✔ Passo 5: test e build verdi su GitHub Actions.

Icona dell'app fatta (`b8bce6f`): rigorista di spalle in stile manga, adattiva, script in `strumenti/icona/`.

Forza reale di oggi (media 11 migliori): Premier 77, Serie A 76, Ligue 1 73, Brasile/Argentina 69, Serie B 63, Serie C 55. Generati lineari: Olanda 77→64, Grecia 71→61, Scozia 70→60.

## Piano dopo la prova (sono al 3 di 3: finiti)
1. ✔ `9be2cf5` **Classifica a pieno schermo**: nella scheda Campionato del Calendario non ci sono più il riquadro del giorno ("COSA FAI OGGI?") e i pulsanti di gioco, che schiacciavano la classifica in fondo (sembrava la Home).
2. ✔ `9d36141` **Staff**: nome intero e cognome da elenchi propri (`engine/NomiStaff.kt`, 124 nomi x 311 cognomi; nomi dei giocatori e file congelato invariati). Chi è stato nel tuo staff (anche licenziato o sostituito) non ricompare tra candidati e risposte agli annunci: chiave `staff_storico_<squadra>` in `stato` (nomi separati da `|`, non esportata da DataIO), `senzaGiaVisti` nel ViewModel dà un nome nuovo a chi coincide.
3. ✔ `9be2cf5` **Schermo intero**: barre di sistema nascoste (in alto e in basso), si vedono trascinando dal bordo (`MainActivity.schermoIntero`).

## Piano richieste nuove (sono a 8 di 10: lavori 1-7 e 10 finiti, lavoro 9 al passo 5 di 6, lavoro 8 da fare)
Ordine deciso da Marco (decisione 91). Chiedere l'ok a ogni passo.
1. ✔ **Stelle = abilità e potenziale** (resta la prova sul telefono). Fatto: `f137a83` stelle nelle liste Mercato, Rosa, Allenamento (`StelleGiocatore`, `LocalPotenzialeStimato` fornito dalla radice, `Conoscenza.potenzialeMezze`; senza stima solo stelle piene; scala unica abilità ÷ 10, anche in Allenamento). `3a83a1a` + import: database 26, tabella `storico_giocatore` (playerId, giorno, abilità, potenziale veri), registrata in `salvaGiorni` (`registraStorico`: tuoi e osservati, solo se cambiano); grafico `GraficoStorico` nella scheda (sezione ANDAMENTO) col potenziale solo come stimato dallo staff; test `StoricoValoriTest`. Non esportato da DataIO (si perde con l'import). Dopo la chiusura stagione il cambio si registra al primo giorno vissuto. Testo originale: nelle liste (Mercato `MarketTable` ~325, Rosa, Allenamento) stelle piene = abilità attuale (`overall`), stelle vuote fino al potenziale, oltre niente. **Il potenziale è nascosto**: si vede solo quello stimato dagli osservatori (decisione 98); senza rapporto niente stelle vuote (o "?"). Anche i tuoi giocatori mostrano il potenziale stimato dal tuo staff (decisione 102). Nella scheda giocatore: **grafico con lo storico** di abilità e potenziale stimato nel tempo (serve salvare i valori a ogni cambiamento: chiave in `stato` o database 26, da valutare).
2. ✔ **Osservatori: archivio e ricerche mirate** (resta la prova sul telefono). Fatto, build verde:
   - `fd01c87` Motore `engine/ArchivioScout.kt`: `Voce`, `Filtro`, `passa`, `filtra`, `ordina`. I rapporti stanno già in `scout_reports` (teamId, playerId, osservazioni) e non si perdono: nessun database nuovo. Filtri: ruolo, età (da/a), nazione, campionato, abilità minima, potenziale minimo (stimato), prezzo massimo, piede (`foot`), contratto (anni rimasti), carattere (solo se noto, conoscenza ≥ 50), stipendio massimo, solo svincolati, solo in prestito. Potenziale e carattere sono sempre quelli stimati dallo staff: se non noti, il filtro esclude il giocatore. Ordine: abilità, potenziale (sconosciuto in fondo), prezzo, età, stipendio, osservazioni, nome. Test `ArchivioScoutTest`.
   - Schermata `ui/ArchivioScreen.kt` (`Screen.ARCHIVIO`, nel menu e col pulsante "Archivio osservatori" in Staff, sezione Osservatori): filtri a scomparsa ("Più filtri" per piede, contratto, stipendio, carattere, nazione, campionato), riquadri per l'ordine (tocco ripetuto = inverte), lista con stelle, potenziale stimato, prezzo, squadra; tocco = scheda giocatore.
   - Ricerca mirata: pulsante nell'Archivio, sceglie l'osservatore libero. Il filtro viaggia nella missione (`ScoutMission.area` = `MIRATA|chiave=valore;...`, `ArchivioScout.codifica/decodifica`), nessun dato nuovo. Dura 1 giornata più di una missione normale. Al rientro (`rientroMirata` nel ViewModel, chiamata da `processaMissioni`): 3-5 giocatori veri (`ArchivioScout.cerca`, valori veri) di altri club o svincolati, non tuoi e non già in archivio, con una osservazione. Scout bravo = più giocatori e scelti tra i migliori. Nello Staff compare "ricerca mirata".
   - **Costo (decisione 108):** ricerca mirata a pagamento (`Scouting.cost` con l'abilità dell'osservatore inviato). Tutto lo scouting è in proporzione alla serie: `Scouting.cost(skill, scala)`, `Scouting.followCost(scala)`, `Scouting.scala(rosa)` = `Staffing.scalaCategoria` della forza media della rosa (1 in massima serie, ~0,4 in Serie C). Vale per missione vivaio, osservazione di un club, "Invia scout", "Osserva ancora" e ricerca mirata. Le schermate leggono la scala da `LocalScalaScouting` (fornita dalla radice). Il filtro **altezza non c'è**: l'altezza non esiste nei dati (vedi Decisioni aperte 5).
3. ✔ **Animazioni manga in partita, 2D e 3D** (resta la prova sul telefono). Fatto, 6 passi, build verde:
   - `engine/Scene.kt`: scene a tutto schermo (gol, rigore, punizione, angolo, gol annullato, VAR, rosso, giallo, infortunio, rigore parato o sbagliato, cartello del recupero). I maggiori hanno sempre la scena, i minori (giallo, punizione, angolo) al massimo una ogni 10 minuti. Corretto un bug vecchio: "aveva annullato, ma il gol è valido" era letto come annullato. `MomentoChiave` in `ui/Manga.kt`.
   - Monetina prima del fischio (`MonetinaScena`, `ui/ScenePrePartita.kt`): solo scena, nessun effetto sul gioco (decisione 110).
   - Esultanze dopo il gol (`engine/Esultanza.kt`): abbraccio, bandierina, panchina, scivolata, trenino, corsa sotto la curva; partita ferma 4,5 secondi; stesse posizioni per 2D e 3D.
   - Pubblico visibile (`engine/Pubblico.kt`, `ui/Spalti.kt`): spalti animati con 9 coreografie (onda, bandiere, mosaico, fumogeni, striscione, torce, palloni, salti, sciarpe), reazioni (festa, ospiti, fischi, "oooh"), settore ospiti. Densità e umore dalle Tifoserie (`ultras`, `tifo_squadre`), coreografia preferita dall'ultima di `coreo_storico`, derby più caldo.
   - Presentazione con inni (`engine/Presentazione.kt`, `PresentazioneScena`): finali di Coppa nazionale, delle tre coppe europee e della Coppa del Sud America, Supercoppa. Solo visiva (audio = lavoro 4); dura 7 secondi o tocco su AVANTI; poi la monetina. Test `PresentazioneTest`.
   - Non si vedono a velocità x20 (decisione 111). Nessuna opzione nuova.
   - Controllo bug a fine lavoro: riletti gli stati di `LiveMatchScreen` (monetina, presentazione, scena, esultanza, replay, consiglio): nessun bug certo.
   Testo originale: riquadri a tutto schermo in stile manga (linee cinetiche, scritte grandi) per gol, falli, cartellini, punizioni, rigori, cartello del recupero, monetina testa o croce con scelta del campo, esultanze dopo i gol; nelle finali e nelle competizioni importanti presentazione con gli inni. **Pubblico visibile**: spalti animati, "olé", bandiere, coreografie divertenti e molto varie (decisione 100; collegare a umore `ultras` e `coreo_storico` delle Tifoserie).
4. ✔ **Suoni e musica** (resta la prova sul telefono). Fatto, build verde: `engine/Suoni.kt` (quale effetto per ogni evento, sorgente intercambiabile `Suoni.Sorgente`, volume folla da umore e derby; test `SuoniTest`); `audio/Riproduttore.kt` (effetti con i suoni di sistema ToneGenerator, musica e folla in loop con MediaPlayer, pausa con la partita); `tools/genera_musica.py` (solo libreria standard Python) genera in `res/raw`: `musica_partita.wav` (tema chiptune originale), `folla_loop.wav`, `inno_inghilterra.wav` (God Save the King, prima frase), `inno_francia.wav` (Marsigliese, prima frase, **approssimata a memoria: da controllare a orecchio**), `inno_generico.wav` (fanfara originale per tutte le altre nazioni). Interruttore "Suoni e musica in partita" nelle Opzioni (chiave `suoni_on`, acceso di default). Silenzio a x20. Gli inni suonano nella presentazione (casa poi ospiti). Per cambiare sorgente: sostituire i .wav o scrivere un'altra `Suoni.Sorgente`. Non fatti: inni italiano, tedesco, brasiliano (servono spartiti affidabili), MIDI (usati WAV generati). Testo originale: (medio, Sonnet): effetti (fischio, folla, tiro, palo, gol) e colonna sonora originale in stile ISS 64 (chiptune, generata da script). Inni: melodie di pochi secondi in MIDI, solo inni di pubblico dominio (es. Italia, Francia, Inghilterra, Germania, Brasile); per quelli ancora protetti una melodia originale.
5. ✔ **Squadra manga in J2** (resta la prova sul telefono). Decisioni di Marco (112): la squadra va nella J2 che c'è già, al posto della più debole (nessuna J3 nuova, nessuna lega in più); giocatori-simbolo giovani con abilità bassa e potenziale altissimo; solo etichetta e storia nella scheda giocatore (nessuna scena speciale). Fatto, build verde: "Kagoshima Vulcano" sostituita da **Hoshizora Ryu** (sigla HSR, blu e oro) in `assets/squadre_giappone.json`; `engine/StelleManga.kt` trasforma i tre migliori della rosa per ruolo in **R. Kaminari** (bomber dal tiro-tuono, 18 anni, abilità 62, potenziale 94), **S. Tetsukabe** (portiere prodigio, 17, 60/93), **K. Mikazuki** (capitano geniale, 19, 63/92), nomi e storie inventati; applicato in `SeedData.insertGiappone`; riquadro giallo con titolo e storia in `PlayerSheet`. Solo carriere nuove (o salvataggi senza Giappone): chi ha già il Giappone tiene Kagoshima. Test `StelleMangaTest`. Testo originale: (medio, Sonnet): nuova J2 con squadre e giocatori originali (nessun personaggio o nome di Holly e Benji): bomber dal tiro potente, portiere prodigio, capitano geniale, nomi e aspetto inventati. Solo carriere nuove.
6. ✔ **Bilanciamento 2026/27** (resta la prova sul telefono, solo carriere nuove). Decisioni di Marco (113): rigenerare il file delle rose; mettere le squadre nelle serie come nella realtà 2026/27 (chi esce dalla seconda serie esce dal gioco, le nuove hanno nomi inventati); scala di ricchezza 0,6-2,0; prezzi dei giocatori legati a voti, infortuni e contratto; molti più cognomi; bilanciamento alla FM (pochi fenomeni). Fatto, build verde:
   - Passo 1 Italia: Serie A, B e C come nel 2026/27 (dati Transfermarkt), nomi inventati per le nuove; `RoseFisse.RICCHEZZA` + `ricchezza(nome)` al posto di RICH_CLUBS (budget e monte ingaggi in `SeedData`).
   - Passo 2 estero: Spagna, Inghilterra, Germania e Francia con le serie 2026/27; 19 squadre nuove inventate (Espanyolo, Ipswitch, Derbi County, Dresda, Le Mans, ecc.), 19 uscite; stemmi aggiornati; Brasile e Argentina invariati (anno solare). **L'ordine di forza dei campionati esteri è in parte una stima mia** (solo l'Italia aveva i valori di Transfermarkt); le ricchezze estere sono approssimate.
   - Passo 3 prezzi: `Market.value` = valore per livello ed età × forma (media ultimi 5 voti: da -20% a +20%) × contratto (1 anno -35%, 2 anni -15%) × infortunio (-25%). `Market.formaVoti/formaMedia` in memoria, caricati all'avvio (`caricaFormaPrezzi`), aggiornati dopo ogni partita di **tutte** le squadre (`registraVoto`, scritti a fine giornata con `setStati`). Vale anche per le carriere vecchie. Test `MarketPrezziTest`.
   - Passo 4 nomi: `engine/NomiExtra.kt` (cognomi in più, ogni nazione almeno doppia; composti Da/Dos/De La per Spagna, Portogallo, Brasile, Argentina); `NomiTest`.
   - Passo 5 bilancio FM (`RoseFisse`): stelle 85-91 più rare (squadre di forza 83+: 70%, 81+: 35%, 79+: 10%); wonderkid 10% delle squadre (20% Sud America), potenziale 82-88 (89-91 solo 5%); chi non è stella o wonderkid non supera 87 di abilità né 88 di potenziale (`OV_MAX_NORMALE`, `POT_MAX_NORMALE`); vivai e osservatori con potenziale massimo 92. Risultato sul file nuovo (6017 giocatori): abilità 88+ = 2, potenziale 90+ = 5 (0,08%), giovani con potenziale 85+ = 62. Test `talentiEStelleSonoRari`.
   - Passo 6: `assets/rose_fisse.csv` rigenerato dalla CI (il test scrive `app/build/rose_fisse.csv`; il workflow lo stampa nel registro compresso con marcatori `CSV_INIZIO`/`CSV_FINE`, l'artifact non è scaricabile da qui). Per rigenerarlo ancora: push, leggere il registro, decomprimere (gzip+base64), salvare, push.
   - Ritaratura: `EconomiaV06Test` portato a A 4,5-9 M, B 3-7 M (con meno stelle gli ingaggi scendono: A mediana +8,0 M, B +6,2 M, C +1,8 M). Da guardare sul telefono: se l'economia è troppo facile, alzare ingaggi o abbassare incassi. Sigle uniche per Espanyolo e Sassuolo.
   - Le carriere già iniziate NON cambiano squadre né rose (solo i prezzi cambiano).
7. ✔ **Dirigenza / proprietà** (resta la prova sul telefono; build verde, `closeSeason` NON toccata). Decisioni di Marco (114): proprietà anche alle carriere vecchie (derivata dalla ricchezza); effetti solo sulla tua squadra; conti e vivaio per dopo.
   - Passo 1 `437cf10`: `engine/Proprieta.kt`: 6 tipi (`Tipo`: sugar daddy, fuffaguru, fondo d'investimento, famiglia storica, azionariato popolare, imprenditore locale), 6 parametri 0..100 (`Dati`: ricchezza, pazienza, ambizione, conti, vivaio, affidabilità). `iniziale(teamId, ricchezzaClub)` sempre uguale per la stessa squadra (tipo dalla ricchezza del club + caso con seme fisso). Testo `TIPO;r;p;a;c;v;f` in `stato`, chiave `proprieta_<id squadra>` (`chiave`, `codifica`, `decodifica`). Test `ProprietaTest`.
   - Passo 2 `bbe477e`: ViewModel `proprieta(team)` (legge o crea e salva al primo uso, anche nelle carriere vecchie), `salvaProprieta`, `applicaProprieta`; la bancarotta (`salvaDallaBancarotta`) assegna un nuovo tipo con `Proprieta.nuovo`. DataIO: array `proprieta` (teamId rimappato all'import; un file vecchio senza array funziona).
   - Passo 3 `7c436da`: effetti sulla tua squadra. Obiettivo (`fissaObiettivo`): `posizioneObiettivo` sposta la posizione attesa di fino a ±15% delle squadre con l'ambizione; `fattoreBonus` 0,7-1,3 dalla ricchezza. Fondi (`requestFunds`, `Club.maxFunds`): `fattoreFondi` 0,4-1,6 dalla ricchezza; `quotaPagata`: con affidabilità sotto 40 arriva il 50-90% (avviso). Esonero: `sogliaEsonero` = 20 + (50 − pazienza) × 0,3 (da 5 a 35). Per non toccare `closeSeason`: `Club.sogliaEsonero`, `Club.fattoreFondi`, `Club.quotaFondi` sono variabili aggiornate dal ViewModel (`applicaProprieta`, chiamata da `refreshClub` e da `salvaProprieta`); `Club.shouldFire` e `fiduciaLabel` le leggono.
   - Passo 4 `ca9a557`: finestra "Proprietà" (`ui/ProprietaEditor.kt`, `ProprietaEditDialog`): tipo, sei cursori con l'effetto sotto, "Valori di partenza". Si apre da Editor dati (tua squadra) e da Editor di tutte le società (ogni club). `salvaProprietaEd` nel ViewModel.
   - Passo 5 `386361e`: scheda "Proprietà" in Dirigenza (sola lettura): tipo, nome del proprietario, sei barre, obiettivo, soglia di esonero, fondi. `ClubState` ha 3 campi in più (`proprieta`, `proprietario`, `obiettivoTesto`).
   - Passo 6: controllo bug, nessun bug certo. Note: conti e vivaio salvati ma senza effetto ("non ancora attivo" nella finestra); le squadre del computer hanno la proprietà ma nessun effetto.
   Testo originale: ogni società ha una proprietà con un tipo e vari parametri, modificabili dall'editor (decisione 99); effetti su budget, esonero, obiettivi (decisione 104).
8. **Test e build finali.**
9. **Schermate dalle foto di FCM26 e FM26 (mobile)** (in corso, passi 1-5 fatti, resta il 6; Sonnet). Grafica nostra, senza loghi né marchi. Dettagli decisi da Marco (decisioni 115-122). Ordine:
   1. ✔ `0f3a2e5` **Fine partita + conferenza stampa** (build verde): `engine/FinePartita.kt` (`esito`, `giudizioTifosi` da risultato, derby e umore curva, `consiglio` del vice da tiri/possesso/gol subiti/reparto peggiore, `repartoPeggiore`, `domande` della conferenza: 2-3 domande con 3 risposte, `effetto` limitato a -5..+5); test `FinePartitaTest`. In `FinePartitaScreen` riquadro `EsitoPanel` in alto: VITTORIA/PAREGGIO/SCONFITTA colorato, titolo del giornale, migliore in campo, giudizio dei tifosi, consiglio, pulsante "Conferenza stampa" (attivo dopo il salvataggio, una volta per partita, si può saltare). `vm.applicaConferenza`: morale di tutta la rosa e umore della curva (`ultras`), frase scelta salvata in `conferenza` (fuori da `closeSeason`). Le pagelle c'erano già. Nota: resta anche la "domanda del giorno" della stampa (Relazioni, chiave `conf_g`), separata.
   2. ✔ `37d2071` **Giornale** (build da controllare): `ui/PrimaPagina.kt` al posto del riquadro del giornale in `GiornaleScreen`: testata inventata "IL CORRIERE DEL PALLONE", titolo grosso, foto disegnata (stadio di sera con i colori della squadra, porta, palla in rete, giocatore che esulta), sommario, frase della conferenza, pagelle, mini classifica (prime 5 + tua posizione). Pulsante "Condividi la prima pagina": immagine PNG (`rememberGraphicsLayer`) mandata con `FileProvider` (manifest, `res/xml/file_paths.xml`, autorità `<pacchetto>.files`). `ExtraStato.conferenza`; la frase si azzera a ogni nuova partita. Esce dopo ogni tua partita.
   3. ✔ `639344d` **Presidente e Home più ricca** (build verde, resta la prova sul telefono). `engine/PresidenteMomenti.kt` (nome diverso: `Presidente` in `Societa.kt` è il benvenuto di inizio carriera, lasciato com'è): momenti TROFEO (albo della stagione scorsa), INIZIO (con obiettivo), MERCATO (solo invernale), FIDUCIA (sotto soglia esonero + 12, una volta ogni 10 giornate); uno alla volta, ognuno una sola volta per stagione (chiave `presidente_visti` in `stato`, non esportata); 24 frasi (4 momenti x 6 tipi di Proprietà); disegno 12x17 in `PresidenteMomenti.DISEGNO` con cravatta del colore della squadra; test `PresidenteMomentiTest`. `ui/PresidenteScena.kt`: finestra a comparsa (`PresidenteMomentoDialog`), non compare insieme al benvenuto. ViewModel: `momentoPresidente`, `controllaMomentoPresidente`, `chiudiMomentoPresidente`. `ui/HomeRicca.kt` in `HomePc` sotto l'intestazione: forma ultime 5, ultimi 3 risultati, classifica corta (5 righe intorno alla tua), centro medico (infortunati). Nota: il nome del presidente è "Il presidente" (il nome vero del proprietario non è usato). Testo originale: presidente (disegno in pixel HD) che compare solo nei momenti chiave (inizio stagione con l'obiettivo, mercato, fiducia bassa, trofei), con un messaggio legato alla Proprietà (lavoro 7); Home con prossima partita, forma ultime 5, centro medico (infortunati), classifica corta, ultimi risultati. File: `ui/HomePc.kt`, `ui/HomeExtra.kt`.
   4. ✔ `82c1777` **Scheda giocatore** (build verde, resta la prova): in `PlayerSheet.kt` stelle abilità/potenziale grandi in alto (`StelleGiocatore`), attributi in tre colonne TECNICI / FISICI / MENTALI con valore in riquadro colorato come FM (`AttributiFm`, `coloreAttributo`); tolti il blocco nero con le stelle per fondamentale e la colonna Param (la funzione `Param` resta inutilizzata); campo posizioni invariato. Testo originale: stelle, dati, campo posizioni (c'è già `CampoRuoli`), attributi in colonne come FM. File: `ui/PlayerSheet.kt`.
   5. ✔ **Tattiche e istruzioni ai giocatori** (build verde, resta la prova). Le istruzioni base c'erano già (`IstrGiocatore`, `DialogRuolo`). `120c165`: marcatura a uomo e posizione libera: `engine/Istruzioni.kt` (chiave `istruzioni_<squadra>` in `stato`, test `IstruzioniTest`), ViewModel `istruzioni`, `avversariIstr` (migliori 11 del prossimo avversario di campionato), `caricaIstruzioni` (all'apertura di Tattiche), `setMarcatura`, `setLibera`; in `DialogRuolo` sezioni "Marcatura a uomo" (al massimo 2 marcatori) e "Posizione libera" (griglia 5x3, non per il portiere); sul campo pallino spostato e segni M, ▲, ▼. `53453e3`: effetto in partita (`Istruzioni.effetto`, `Istruzioni.attacco`): marcatura fino a -2% di attacco avversario per marcatore (più con entrate e aggressività alte e marcato forte), -0,6% di attacco a chi marca; posizione libera ±1% attacco/difesa per passo avanti/indietro (sinistra/destra solo grafica); tutto entro ±5%; solo la tua squadra, anche in amichevole. Non fatta la "lista rosa con ruolo attuale" del testo originale.
   6. **Pixel HD 24x34**: omini del falso 3D e personaggi (presidente, allenatore, giornale) a 24x34 invece di 12x17 (`Falso3D.PASSI`, `Pitch3D.kt`). Controllare che la partita 3D resti fluida.
   Ora: passo 6, poi lavoro 8 (test e build finali).
10. ✔ **Meteo stile FM 27** (finito, resta la prova; decisioni 126-129). Nessuna modifica a `closeSeason` né al database.
   1. ✔ `d7bd4b1` Motore (`engine/Meteo.kt`): `Zona` (mediterranea, temperata, atlantica, fredda, sud con stagioni rovesciate, tropicale) da `zona(nazione)`; `tempo(mese, zona, rng)`; `Cambio` (20%, tra il 25' e l'80', pioggia e neve nuove peggiorano il campo di un gradino); `sera` (coppe continentali sempre, altre 1 su 3 fisse per giornata e campo); `Effetti` (passaggi, dribbling, tiri da lontano, cross, portiere, fatica, infortuni) entro ±8%; `usura` del prato. Test `MeteoTest`.
   2. ✔ `976bb55` + `33e388a` Partita: `condizioni` usa il clima della nazione di casa, sera e cambio. `LiveMatch(meteo = ...)` e `MatchEngine.simulate(meteo = ...)`: `Meteo.peso` per squadra (pesa di più su chi dribbla, tira da lontano o gioca sulle fasce): centrocampo, attacco, portiere, fatica (calo di energia), infortuni; ricalcolato a ogni `refresh` e al cambio di tempo (riga "Meteo: ..." in telecronaca). Vale per le partite dal vivo e per il giro delle partite simulate; coppe simulate da `simulaEuropa` e simili senza meteo (solo `meteoGol` come prima). Il vecchio `Meteo.tempo(mese, rng)` resta ma non si usa più nel ViewModel.
   3. ✔ `f069ab3` + `76a585c` Previsioni e consiglio del vice (Home, Avversario, Giornale), sulla vera prossima partita; coppe e spareggi col clima del periodo giusto. `23be8ba`: Home e analisi avversario scelgono la partita come "gioca" (`Turni.prossima`, coppe comprese, Supercoppa esclusa).
   4. ✔ `23be8ba` + `7e86de6` + `9db9cb3` Grafica 2D e replay: sera con luci, chiazze di terra, pozzanghere, neve a terra, tempo che cambia (resta la prova sul telefono).
   5. ✔ `1a036b3` Grafica 3D (`Pitch3D.kt`): cielo, sera con aloni, chiazze, pozzanghere, neve a terra, campo pesante. `ZONE_USURA` e `POSTI_POZZE` in comune col 2D.
   6. ✔ `b005c8b` Scena manga al cambio di tempo (`Scene.Tipo.METEO`, icona e colori del cielo): passa davanti alle altre scene minori; se nello stesso minuto c'è una maggiore si mostra subito dopo (`meteoPendente`); non a x20. Test in `SceneTest`.

## Sessione 03/12 (quarta parte): cosa è stato fatto
- Ricontrollata la repo. Bug certo corretto (`466882d`): il leggermente infortunato era indisponibile in Tattiche "Classica" e "non può giocare" nei consigli del vice.
- Marco ha approvato le proposte del lavoro 12 (decisioni 146-150).
- Lavoro 11 passo 3 nel 3D (`ae97cce`).

## Sessione 03/12 (terza parte): cosa è stato fatto
- Ricontrollata la repo: build verdi, nessun bug certo nel passo 1.
- Domande 15-16 chiuse; decise anche squadre del computer e durate (decisioni 137-143).
- Lavoro 11 passo 2 (Opus): `cde950a`, `4d3cda4`. Build verdi (`cde950a` su `main` fallita solo per un guasto dell'emulatore di GitHub, "adb: Broken pipe"; verde su `feat/psicologo`).
- Marco ha chiesto due cose nuove: notti brave e preferenze FM (lavoro 12, decisioni 144-145).

## Sessione 03/12 (seconda parte): cosa è stato fatto
- Ricontrollata la repo: build verdi, nessun bug certo nel 6a.
- Domande 9-14 chiuse, immagini di prova approvate, tagli dei campioni aggiunti (anche Beckham).
- Lavoro 11 passo 1 (`ebe32a7`), build verde.

## Sessione 03/12: cosa è stato fatto
- Ricontrollata la repo: build verdi, nessun bug certo nel passo 4 del Meteo.
- Meteo passi 5 (`1a036b3`) e 6 (`b005c8b`), build verdi. Release v0.9.2.
- La grafica nuova non è stata vista girare: la prova la fa Marco.

## Sessione 02/12 (quinta parte): cosa è stato fatto
- Ricontrollata la repo: `9012463` verde; `Istruzioni.kt` era già nel repo (il report diceva di no).
- Lavoro 9 passo 5 finito (`120c165`, `53453e3`), build verdi.
- Marco ha chiesto il meteo stile FM 27 (decisioni 126-128): lavoro 10, passi 1-2 fatti. Una build rossa per un test sbagliato (con pioggia e campo pesante tutte le squadre toccano il tetto): corretto in `33e388a`.
- Nota: per Opus nessun motivo in questi passi; basta Sonnet.

## Sessione 02/12 (quarta parte): cosa è stato fatto
- Lavoro 9, passi 3 e 4 (vedi piano). Build verdi.
- `169a69b` **Versione 0.9.0 e aggiornamento con un clic**: `engine/Aggiornamento.kt` (confronto versioni, lettura di `releases/latest`; test `AggiornamentoTest`), `ui/Aggiornamento.kt` (controllo all'avvio ogni 12 ore e in Opzioni "Versione e aggiornamenti", scarica l'APK nella cache e apre l'installazione; permessi INTERNET e REQUEST_INSTALL_PACKAGES, cartella `aggiornamenti/` in `file_paths.xml`). Funziona solo con release su `main` più nuove di quella installata.
- **Merge su `main`** (fast-forward, decisione 123): release v0.9.0 creata. Il secondo giro della Release (`e987e4d`) è fallito solo perché il tag esisteva già (due push ravvicinati): nessun problema nel codice. Per la prossima release alzare `versionName` (0.9.1) e `versionCode` (10).
- Controllo bug: `e987e4d` il presidente non ricompare se si rientra subito nella Home (momenti chiusi tenuti anche in memoria).
- `92646eb` **Intro all'avvio** (decisione 124): `engine/Intro.kt` (azione scritta a mano: passaggio, dribbling, cross, tiro al volo, gol ed esultanza; titolo da 7 s, annuncio a 7,6 s, 10 s in tutto; test `IntroTest`), `ui/IntroScena.kt` (campo `Campo3D`, maglie blu e rosse, scritta GOL!, titolo ANDROCALCIO inclinato oro→rosso con bordo blu e fasce tricolori, "TOCCA PER GIOCARE", voce del telefono "Androcalcio!" con `TextToSpeech` in italiano). Musica `res/raw/intro.wav` da `python3 tools/genera_musica.py intro` (tema originale, fischio, tocchi, tiro, boato, accordo finale; gli altri .wav non rigenerati). Un tocco salta; a ogni avvio (non dopo una rotazione); suono e voce solo con "Suoni e musica" acceso. Collegata in cima a `AndrocalcioApp`.
- Lavoro 9 passo 5 iniziato: `engine/Istruzioni.kt` (marcatura a uomo, posizione libera, chiave `istruzioni_<squadra>`) scritto ma **non ancora nel repo** (era solo nella cartella locale: da riscrivere alla ripartenza). Decisioni: due commit (dati e schermata, poi motore), effetto massimo ±5%.

## Sessione 02/12 (terza parte): cosa è stato fatto
- Ricontrollata la repo: dopo `285095b` nessun commit; build verdi.
- Marco ha deciso i dettagli del lavoro 9 (decisioni 115-122) e il lavoro 9 prima della prova sul telefono.
- Lavoro 9, passi 1 e 2 (vedi piano). Build del passo 1 verde; quella del passo 2 (`37d2071`) era ancora in corso: controllarla alla ripartenza.

## Sessione 02/12 (seconda parte): cosa è stato fatto
- Il report allegato in chat era vecchio (diceva 0 di 8): la repo era già al lavoro 6 finito. Si è ripartiti dalla repo, lavoro 7.
- Controllo bug sul lavoro 6 (`Market.kt`, `RoseFisse.kt`, `registraVoto`): nessun bug certo.
- Lavoro 7, passi 1-6 (vedi piano). Build e test verdi a ogni passo. Nota: con "Nuovo campionato" le chiavi `proprieta_<id>` restano (stessi club), mentre il nome del proprietario (`proprietario`) si azzera; tenere d'occhio in prova.

## Sessione 02/12 (prima parte): cosa è stato fatto
- Ricontrollata la repo: dopo `64b0425` solo commit di report, nessun bug.
- Lavoro 2 osservatori, passi 1-4 (vedi piano). Build e test verdi a ogni passo. Marco ha deciso: piede e carattere esistono già (nessun database); altezza rinviata; opzione A (filtri e archivio senza altezza); costo della ricerca mirata e di tutto lo scouting in proporzione alla serie.
- Chiarito con Marco: le missioni normali degli osservatori (`Missioni.trova`) sono ancora gratis; solo la ricerca mirata e lo scouting dei vivai/club costano.

## Sessione 01/12 (tredicesima parte): cosa è stato fatto
- Ricontrollata la repo: dopo `9d36141` solo commit di report, nessun bug.
- Lavoro 1 (stelle) finito, build verde (vedi piano). Marco ha scelto: senza rapporto solo stelle piene; storico nel database 26.
- Marco ha mandato 10 foto (FCM26 e FM26 mobile): nuovo lavoro 9 (decisione 105), da fare dopo il lavoro 2.
- Nota: la scala delle stelle in Allenamento era diversa dalle altre liste; ora è unica.

## Sessione 01/12 (dodicesima parte): cosa è stato fatto
- Marco ha risposto alle domande sulle richieste nuove (decisioni 91-104, piano richieste nuove).
- Prima prova di Marco (telefono e tablet). Il tablet ha ancora la v0.8.0 di `main`: lì "Gioca in 2D" da solo, età dell'editor limitata a 15-45 (un 10 diventa 15) e annunci staff vecchi. Nella versione nuova l'età va da 10 a 50 e c'è "GIOCA IN 3D": nessuna correzione necessaria, va installato l'APK nuovo.
- Lavori 1-3 del "Piano dopo la prova". Build verde (`9d36141`).

## Sessione 01/12 (undicesima parte): cosa è stato fatto
- Ricontrollata la repo: dopo `d65cf1e` solo `ffb4439` (report), nessun commit di codice. Riletti `Falso3D.kt` e `Vista3D.kt`: nessun bug certo. Nota minore: `Telecamera.blocca` ricalcola `limiti()` a ogni fotogramma (spreco piccolo, da correggere solo se il 3D è lento in prova).
- Nessuna modifica al codice. Si aspetta la prova di Marco sul telefono (falso 3D compreso).

## Sessione 01/12 (decima parte): cosa è stato fatto
- Ricontrollata la repo: nessun commit di codice nuovo dopo `10b0053`, nessun bug.
- Lavoro 7 falso 3D, passi 1-5 (vedi piano). Build e test verdi a ogni passo. Marco ha deciso: 3D anche nel Calendario, replay in 3D, cambio 2D/3D in partita (decisioni 85-87).

## Sessione 01/12 (nona parte): cosa è stato fatto
- Ricontrollato `10b0053`: solo un commento, nessun bug.
- Marco ha chiuso la decisione aperta 6 (decisione 84).
- Lavoro 6, controllo finale: nessun "provvisorio" o TODO rimasto (solo le note "da tarare" già in Cosa manca); carriere vecchie invariate (coppe europee a 16 con `allargate` falso, "Copa Sudamericana" con `Sudamericana.assegna`, voce del menu nascosta); nessun `"EUROPA|"` scritto a mano fuori da `CoppeEuropee` salvo i trofei di `HomePc` (giusti); qualificate vecchie senza SUD si leggono bene (`decodeQualificate`). Build e test verdi. Nessuna modifica al codice.

## Sessione 01/12 (ottava parte): cosa è stato fatto
- Ricontrollati `fb480be`, `5e58be6`, `954de0a`: nessun bug certo (Albo legge la zona dai dati: "Sud America" compare senza altre modifiche).
- Passo 5 del 5b: `10b0053` commento di `finale()` rimesso al suo posto (nessun cambio di comportamento). Build e test verdi. Lavoro 5b finito.

## Sessione 01/12 (settima parte): cosa è stato fatto
- Passo 4b del 5b (vedi piano). Build e test verdi.
- Marco ha chiesto una partita in falso 3D (foto di International Superstar Soccer): fatto il prototipo HTML dell'HUD e del campo (`hud_calcio_arcade.html`, mandato in chat, non nella repo). Lavoro 7.

## Sessione 01/12 (sesta parte): cosa è stato fatto
- Ricontrollati `be055c4`, `0e72edc`, `00f9110`: nessun bug certo (nomi delle prime divisioni giusti).
- Marco ha chiuso la decisione aperta 5 (decisioni 80-82).
- Lavoro 5b, passi 3 e 4 (vedi piano). Build e test verdi. Nota: la build locale non funziona (niente rete), si controlla solo su GitHub Actions.

## Sessione 01/12 (quinta parte): cosa è stato fatto
- Ricontrollato `4b0c7ad`: nessun bug certo (sedicesimi 15/17 come i gironi 5-6 della Coppa dei Campioni: nessun conflitto, una squadra gioca una sola coppa; "0 squadre" impossibile, prima del sorteggio c'è il messaggio).
- Lavoro 5b, passi 1 e 2 (vedi piano). Build e test verdi.
- Corretta una mia segnalazione sbagliata: "Copa Sudamericana" va solo a Brasile e Argentina, non alla MLS.
- Marco: coppe europee e americane divise in tutto, si incontrano solo ai Mondiali (decisione 79). Restano 3 domande (decisione aperta 5).

## Sessione 01/12 (quarta parte): cosa è stato fatto
- Ricontrollati `cbf596a`, `e1cf329`, `6b6e872`: nessun bug certo. Trovato un difetto di grafica (schermata Europa: "32 squadre" anche nelle carriere vecchie), corretto in `4b0c7ad`.
- Lavoro 5, passi 2 e 3 (vedi piano). Build e test verdi.
- Decise date, premi, trofeo e schermata del 5b (vedi piano). Date reali della Libertadores 2026: gironi 7 apr – 28 mag, ottavi dall'11 ago, quarti 8–17 set, finale 28 nov a Montevideo; nel gioco la stagione va da agosto a maggio, quindi gironi nel periodo reale ed eliminazione diretta a giugno-luglio.
- Valutato lo spostamento automatico delle partite che coincidono (idea di Marco): oggi le partite non hanno una data propria (data dalla tabella di `Turni`, 20 punti del codice); servirebbero database 26 e modifiche ovunque. Rinviato a un lavoro a parte dopo la prova.
- Nota: nel commit `4b0c7ad` il link della sessione è quello della sessione precedente (errore di copia, nessun effetto sul codice).

## Sessione 01/12 (terza parte): cosa è stato fatto
- Ricontrollati i commit del lavoro 4 (`90fd7b3`…`263b216`) e l'icona `b8bce6f`: nessun bug certo. Trovato un 4° punto del bug MLS: le zone PROMOSSA/RETROCESSA in Classifica.
- `cbf596a` **Bug MLS corretto** (scelta (a), gruppi paralleli): nuovo `engine/Divisioni.kt` (`gruppo`, `catena`, `livello`). In `closeSeason` 2 righe sostituite, nessuna aggiunta (catena e livello): nessuna promozione tra MLS Est e Ovest, premi da massima serie a entrambe. Sistemati anche `divisioneDi`, `div` del nuovo proprietario e Classifica. Test `DivisioniTest`. Altre nazioni invariate.
- Lavoro 5 coppe, passo 1 (vedi piano). Build verde.

## Sessione 01/12 (seconda parte): cosa è stato fatto
- Ricontrollati i 6 commit del lavoro 3: nessun bug certo.
- Lavoro 4 **Sud America + MLS**, passi 1-6 (build verde e test verdi a ogni passo):
  1. `90fd7b3` Nazioni da 42 a 44: Cina (CHN) e Russia (RUS) in coda a `RoseFisse.codes` (file congelato invariato), cognomi, maglie, bandiere. (Gli Stati Uniti c'erano già tra le 16 di partenza.)
  2. `6558321` Motore: forza dei 7 paesi in `leagueRange`, `GRANDI` (Paraguay 2, Cile 2, Perù 3, Uruguay 2), `SUDAMERICA`, `NAZIONALITA_MISTE` (MLS), "MLS Est/Ovest" stesso livello in `livelli`, Russia in `Nazionali.EUROPA`. Test `AmericaTest`.
  3. `5c3999f` Dati: `squadre_america.json` (128 squadre inventate: Uruguay 16, Cile 16, Colombia 20, Paraguay 12, Perù 18, Ecuador 16, MLS Est 15, MLS Ovest 15), script `strumenti/squadre_america.py`, test `SquadreAmericaTest`.
  4. `f6a80ba` Caricamento: `FILE_EUROPA` legge anche `squadre_america.json`; `FATTORE_STADIO` (MLS e Ecuador 0,50; Colombia 0,60; Cile e Perù 0,55; Uruguay e Paraguay 0,45).
  5. `75cfb76` Nazione ovunque: colori (Classifica, Trofei, `FlagBox`), `STORICHE` (prime 4 del file; MLS: prime 2 per Conference), `PREMI_ESTERI` (stima, da tarare: Colombia e MLS 9 M, Ecuador e Cile 8 M, Perù, Paraguay e Uruguay 7 M; premio della prima 1,6 M). Derby: nessuna tabella da riempire.
  6. `263b216` Biglietti al 60% per tutti i sudamericani (MLS esclusa).
- **Bug certo trovato (corretto il 01/12, terza parte):** `closeSeason` tratta due campionati della stessa nazione come serie A e B. Con MLS Est e MLS Ovest ogni anno 3 squadre salgono e 3 scendono tra le due Conference, e la MLS Ovest riceve premi da seconda serie. Stesso problema (minore) in `divisioneDi` (~862, maglie) e nel calcolo `div` del nuovo proprietario (~5787). Serve una modifica dentro `closeSeason` (limite Java: prima spostare fuori un blocco, Opus).
- Icona dell'app (`b8bce6f`): rigorista di spalle, stile manga, adattiva (PNG per tutte le densità); script in `strumenti/icona/`.
- Restano: coppe (`CoppeEuropee.kt`, lavoro 5), nessun posto europeo per i paesi nuovi finché non si fa.

## Sessione 01/12 (prima parte): cosa è stato fatto
- Ricontrollata la repo (commit annunci e nazioni): nessun bug certo.
- Lavoro 3 **10 campionati europei**, 5 passi su 5 (build verde e test verdi a ogni passo):
  1. `65ce65a` Motore (`RoseFisse.kt`): forza dei 10 paesi in `leagueRange`, Scozia 67→57. Nuova `forzaBase` (scala lineare + "grandi": `GRANDI`, `BONUS_GRANDI` = 3). `genera(squadre, stranieri)`: di default le 16 nazioni di prima (file congelato invariato); i campionati generati passano tutte le 42 (scelta di Marco: vale anche per i 6 campionati di prima, solo carriere nuove). Test `CampionatiNuoviTest`.
  2. `10cf171` Dati: `squadre_europa2.json`, 144 squadre inventate (nomi di club veri evitati, sigle uniche su tutti i file), in ordine di forza. Nomi dei campionati reali anche se doppi (Bundesliga, Super League): Chance Liga, Ekstraklasa, Eliteserien, Superliga, Super League, Bundesliga, HNL, Allsvenskan, Premier Liha, SuperLiga. Grecia 14 (tolte Chania Faro, Katerini Olimpo, Kalamata Seta, Xanthi Ponte). Script `strumenti/squadre_europa2.py`.
  3. `c16c32c` + `fc2cf25` Caricamento (`SeedData.insertEuropa`): legge i due file (`FILE_EUROPA`), budget con `forzaBase`, stranieri da 42 nazioni, `FATTORE_STADIO` dei paesi nuovi (Polonia 0,70; Ucraina 0,65; Rep. Ceca, Svizzera, Austria, Svezia, Danimarca, Serbia 0,55; Croazia, Norvegia 0,50). Cognomi: già da `Nomi.kt` (nessuna modifica). `insertGiappone` invariato (una sostituzione l'aveva toccato per errore: corretto in `fc2cf25`).
  4. `f8ccfc6` + `0f9fe02` Nazione ovunque: emoji di tutte le 42 nazioni (`flagOf`), colori dei 10 paesi in Classifica, Trofei e `FlagBox` (croci disegnate per Svizzera, Danimarca, Svezia, Norvegia), squadre storiche (`StiliAi.STORICHE`, prime 4 del file), economia `PREMI_ESTERI` (stima: Croazia 12 M; Danimarca, Svizzera, Austria 11 M; Rep. Ceca, Norvegia, Svezia, Ucraina, Serbia 10 M; Polonia 9 M; premio della prima 1,6 M).
  5. Controllo finale: nessun bug certo. Restano solo le coppe (`CoppeEuropee.kt`, lavoro 5).

## Sessione 30/11 (dodicesima parte): cosa è stato fatto
- Bug segnalato da Marco: ripubblicando l'annuncio per l'allenatore in seconda tornavano le stesse persone (anche T. Dupont già assunto). Corretto (`8931a60`, build verde).
- Lavoro 2 nazioni (build verde dopo una correzione del generatore).

## Sessione 30/11 (undicesima parte): cosa è stato fatto
- Ricontrollata la repo (lavoro 4 Intesa): nessun bug certo, build verde. Nessuna modifica al codice.
- Marco ha chiuso le decisioni aperte (45 e 46).

## Sessione 30/11 (decima parte): cosa è stato fatto
- Ricontrollata la repo (lavoro 3 Campo ruoli nell'editor): nessun bug certo. Dubbio chiuso e corretto: `fa38e97` salvando nell'editor il ruolo di partita resta anche se è un ruolo extra (prima tornava al ruolo naturale).
- Lavoro 4 **Intesa di coppia + linee in Tattiche**, 4 passi su 4 (build verde e test verdi a ogni passo):
  1. `55d5fe2` Motore: nuovo file `engine/Intesa.kt` + `IntesaTest`. Vicini = stesso reparto o reparti confinanti (P-D, D-C, C-A). +5 a partita insieme, max 100. Calo "pigro": −1 ogni 30 giorni dalla data dell'ultima partita insieme (nessun controllo mensile). Coppia tolta se uno lascia la squadra o se torna a 0. Testo: `id1-id2=valore@giorno;...` (giorno = epochDay).
  2. `ad33031` Crescita dopo ogni partita, tutte le squadre (`aggiornaIntesa` nel giro delle partite simulate e in `finishLive`). Conta chi è sceso in campo (subentrati compresi). Data = giornata di campionato (`DateGiornate`), per coppe ed Europa oggi. Chiave per squadra `intesa_<id squadra>`. DataIO: array `intesa` (teamId + dati), id dei giocatori rimappati all'import. `closeSeason` non toccato.
  3. `75e585a` Effetto in partita: `LiveMatch` riceve `homeIntesa`/`awayIntesa`; bonus = 1 + 3% × media dell'intesa delle coppie di vicini dell'undici (coppie senza dati = 0) su attacco, centrocampo, difesa; ricalcolato a ogni cambio. Campionato, coppe, Europa, dal vivo; non amichevoli.
  4. `ddf16d7` Tattiche (Stile FM, scheda Disposizione, e Classica): pulsante **"Linee di intesa"** che apre un campo in più (`ui/components/CampoIntesa.kt`, `SezioneIntesa`). Linee solo verso i 3 compagni vicini più prossimi sul campo (`Intesa.linee`). 70+ verde scuro spessa, 50-69 verde chiaro, 30-49 giallo sottile, sotto 30 niente. Legenda sotto. Dati caricati all'apertura di Tattiche (`vm.caricaIntesa`).

## Sessione 30/11 (nona parte): cosa è stato fatto
- Ricontrollata la repo (lavoro 4 Cartelloni): nessun bug certo. Dubbio chiuso: cambiando squadra i cartelloni restano validi, come gli sponsor (decisione 37).
- Lavoro 3 **Campo ruoli nell'editor**, 4 passi su 4 (build verde e test verdi a ogni passo):
  1. `a85a13f` Motore: nuovo file `engine/EditorRuoli.kt` (`Ruoli` = caselle 2-4 + extra, `prossima`, `tocca`). Giro vuoto → 100 → 80 → 70 → 50 → vuoto; un valore fuori giro (es. 90) scende al gradino sotto. Caselle stabili: ruolo nuovo nella prima casella 2-4 libera, poi negli extra; ruolo tolto = casella libera, gli altri non si spostano. Principale non toccabile. Test `EditorRuoliTest`.
  2. `590080f` Componente `CampoRuoliEditor` in `ui/components/CampoRuoli.kt`: 16 pallini toccabili (vuoti grigi con la sigla), principale bordato di bianco; accanto principale e altri ruoli con %. Colori del tema scuro. Disegno del campo in comune con la scheda (`CampoVerde`).
  3. `3348749` Editor, scheda Ruoli: tolte le caselle Ruolo 2/3/4 e la lista extra; al loro posto il campo. Sotto: ruoli personalizzati (codici fuori campo, nelle caselle o negli extra) con affinità, Togli e "Aggiungi ruolo". Salvataggio invariato (sec2-4 + colonna `ruoliExtra`). Il campo appare dopo il caricamento degli extra.
  4. Test e build su GitHub Actions: verdi.

## Sessione 30/11 (ottava parte): cosa è stato fatto
- Ricontrollata la repo (lavoro 3 Allenamento): nessun bug.
- Lavoro 4 **Stadio e cartelloni**, 4 passi su 4 (build verde e test verdi a ogni passo):
  1. `7963926` Motore: nuovo file `engine/Cartelloni.kt`. Settori N (curva nord), S (curva sud), E (distinti), O (tribuna); peso per posti (N e S 17,5%, E 25%, O 40%). Offerte 1–4 per settore libero, 1–3 anni, società diverse; importo = 5% dello sponsor di maglia × peso del settore × durata (come gli sponsor) × caso ±15%. Contratto valido dalla stagione di firma per gli anni previsti. Chiave `cartelloni` di `stato`: `C|N|società|annuo|anni|anno;O|...` (C = contratto, anno = ultima stagione valida; O = offerta, anno = stagione di arrivo). Test `CartelloniTest`.
  2. `d9c5905` Incasso: in `registraPartita`, a ogni partita di campionato in casa entra annuo ÷ partite in casa (`incassoCartelloni`, voce "Cartelloni pubblicitari"). Paga anche con lo sciopero ultrà. `closeSeason` non toccato. Chiave `cartelloni` in DataIO.
  3. `735dd86` Schermata Stadio: pianta toccabile (N a sinistra, S a destra, E in alto, O in basso), settore scelto bordato di bianco, striscia gialla se c'è un cartellone. Sezione "Cartelloni pubblicitari": riepilogo dei 4 settori e totale annuo; tocco = contratto in corso (società, importo, scadenza) oppure offerte con **Accetta**. Offerte create all'apertura dello Stadio, una volta per stagione (`preparaCartelloni`); base = sponsor di maglia firmato, altrimenti valore stimato (`Sponsors.annual`, 3 anni).
  4. Test e build su GitHub Actions: verdi.

## Sessione 30/11 (settima parte): cosa è stato fatto
- Lavoro 3 **Allenamento**, 4 passi su 4 (build verde e test verdi a ogni passo):
  1. `7840d43` Motore: nuovo ruolo staff `TEC` (allenatore dei fondamentali), specialità GM, PA, DR, FI (rifinitura = finalizzare), EN, TI. Nuovo file `engine/Fondamentali.kt`. Fuori da `POSTI` (`POSTI_FONDAMENTALI`): solo la tua squadra. Giocatori seguiti = stelle intere (`mezzeStelle/2`). Ogni settimana tiro extra di crescita sul fondamentale, a metà della probabilità normale, con qualunque focus (non a riposo, non da infortunato). Assegnazioni nella chiave `allen_fond` di `stato` (`PA=12,34;DR=56`), esportata da DataIO. Valide solo con allenatore in carica e giocatore in rosa (`avvio7` nel ViewModel). Test `FondamentaliTest`.
  2. `77b683b` Staff: sezione "Allenatori dei fondamentali (6)" con riquadri, Assumere (annuncio), Rinnova, Licenzia; candidati e annunci funzionano già. Ingaggio come un preparatore (`wage`).
  3. `860816b` Nuova schermata **Allenamento** (`ui/AllenamentoScreen.kt`, `Screen.ALLENAMENTO`, anche nel menu laterale). Si apre dal pulsante "Apri Allenamento" nella Rosa. Focus e intensità in alto; posti dei fondamentali (es. "PA 2/4", vacante = va allo Staff); rosa per reparto con stelle, SF, ME, GA; tocco sul giocatore = parametri con stelle e scelta dell'allenatore (pulsanti spenti se vacante o pieno).
  4. Test e build su GitHub Actions: verdi.
- Corretto: "Licenzia" dalla scheda di dettaglio dello staff ora chiede conferma (commit `7840d43`).

## Sessione 30/11 (sesta parte): cosa è stato fatto
- `a1897f5` (build verde): scheda giocatore, sezione POSIZIONI. Campo verde verticale con un pallino per ruolo (verde ≥95, verde chiaro ≥80, giallo ≥65, arancio sotto), ruolo principale bordato di bianco; accanto ruolo principale e lista ruoli con %. Nuovo file `ui/components/CampoRuoli.kt` (`CampoRuoli.POSTI`, `ruoli(p)`, `CampoRuoliScheda`, `MiniCampoRuolo`).
- Marco ha mandato foto di PC Calcio 7 (stadio e cartelloni, tesseramento, classifica, allenamento, personale del club): "prendi spunto", grafica fresca e attuale, anche funzioni nuove.
- `3e00a86` (build verde): Classifica con etichette PROMOSSA / PLAY-OFF / RETROCESSA, colonne colorate, PT arancio, tua riga più forte. Mercato: mini-campo RUO con pallino giallo.
- `a502cc2` (build verde): Staff in riquadri a 2 colonne (fascia blu col ruolo, avatar, nome, stelle, ingaggio, anni). Pulsanti ASSUMERE (posto vacante, apre l'annuncio), RINNOVA, LICENZIA (con conferma). Osservatori e annunci invariati.

## Piano PC Calcio 7 (sono al 4 di 4: finito)
1. **Classifica e mercato** ✔ (resta la prova sul telefono)
2. **Personale del club** ✔ (resta la prova sul telefono)
3. **Allenamento** ✔ (resta la prova sul telefono): rosa per reparto (Portieri, Difensori, Mediani, Attaccanti) con stelle, SF, ME; a destra parametri del giocatore scelto con stelle. Nuovo: 6 allenatori per fondamentale (gioco mani, passaggio, dribbling, rifinitura, entrate, tiro); ognuno allena 1 giocatore per stella (colonna GA); il giocatore assegnato cresce +50% in quel fondamentale. Ingaggio come un preparatore.
4. **Stadio e cartelloni** ✔ (resta la prova sul telefono): pianta con settori Nord, Sud, Est, Ovest; tocchi un settore e vedi le offerte (società, anni, importo), pulsante Accetta. 1–4 offerte per settore, importo ~5% degli sponsor di maglia per settore (in base a capienza e divisione), durata 1–3 anni. Offerte create all'apertura della schermata (non in `closeSeason`). Dati in nuova chiave `cartelloni` di `stato`, nessuna nuova versione del database. Incasso a ogni partita in casa.

File utili: `ui/StaffScreen.kt`, `engine/Staffing.kt` (POSTI, roleName), `engine/Training.kt` (TrainFocus), `engine/Fondamentali.kt`, `ui/AllenamentoScreen.kt`, `ui/StadioScreen.kt` (`Pianta`), `engine/Cartelloni.kt`, `engine/Sponsors.kt`, `ui/CalendarioScreen.kt` (classifica riga ~255), `ui/MercatoScreen.kt` (`MarketTable`).

## Sessione 30/11 (quinta parte): cosa è stato fatto
- Marco ha provato l'app e ha chiesto 3 cose (foto in chat): ruoli in stile FM, linee di intesa in Tattiche stile FM27, bug Classifica.
- `86a1eb2` (build verde): il pulsante **Classifica** della Home ora apre il Calendario sulla scheda **Campionato** (prima apriva la scheda Calendario). Oggetto `CalendarioApertura` in `CalendarioScreen.kt`.

## Nuovo piano grafico (sono al 4 di 4: finito)
1. **Bug Classifica** ✔ (resta la prova sul telefono)
2. **Campo ruoli nella scheda giocatore** ✔ `a1897f5` (solo da vedere): campo verde con un pallino per ogni posizione, colorato per affinità, come "Positional abilities" di Football Manager. Accanto: ruolo principale e lista dei ruoli con il pallino.
3. **Campo ruoli nell'editor** ✔ (resta la prova sul telefono): sostituisce la scheda "Ruoli" di oggi (caselle Ruolo 2/3/4 + affinità). **Tocco a giro** su un pallino: verde 100 → verde chiaro 80 → giallo 70 → arancio 50 → vuoto. Il ruolo principale non si tocca da qui.
4. **Intesa di coppia + linee in Tattiche** ✔ (resta la prova sul telefono): nuovo dato, l'intesa tra due giocatori cresce con le partite giocate vicini. Nel campo di Tattiche linee tra i compagni vicini, più verdi e spesse quanto più c'è intesa (stile FM27 "Partnership lines"). Il campo con le linee **si aggiunge** con un pulsante: il campo di oggi resta.

File utili: `ui/EditorScreen.kt` (scheda Ruoli), `engine/EditorRuoli.kt`, `ui/PlayerSheet.kt`, `ui/TatticaScreen.kt` (`roleSpot` = posizioni sul campo, `TacticPitch`, `FormationBoard`), `ui/TatticaFm.kt`, `engine/RuoliExtra.kt`, `ui/components/RuoloChip.kt`.

## Sessione 30/11 (quarta parte): cosa è stato fatto
- Ricontrollato `bd68f7d`: nessun bug (il blocco si toglie anche se la chiusura si ferma per errore).
- Ricavo maglie di fine stagione: **uguale a `main`** (stesso calcolo, stesso punto della chiusura). Voce chiusa.
- `461d72f` (build verde):
  - "Vivi giorno", "Continua" e "Salta alla partita" bloccati durante la chiusura stagione, con lo stesso avviso dell'editor. Il giorno di partita automatico (prima di giocare) non è bloccato.
  - Dati Tifoserie (`tifo_squadre` e rivali): i nomi squadra con `;`, `=` o `%` vengono salvati in forma protetta e riletti uguali. I vecchi dati restano validi.
- Marco non ha ancora provato nulla sul telefono.

## Sessione 30/11 (terza parte): cosa è stato fatto
- `06628b7` Tutoraggio: la scheda scrive "in pausa" anche se il tutor non fa più il ruolo all'80%.
- `bd68f7d` Lavoro 3, **protezione chiusura stagione** (opzione 1 scelta da Marco): mentre la stagione si chiude, editor (salva/aggiungi/cancella giocatore, salva squadra) e "salva copia personalizzata" sono bloccati con l'avviso "Chiusura stagione in corso". Non si può più chiudere la stagione due volte di seguito. Il corpo di `closeSeason` è invariato: righe aggiunte solo fuori dal blocco.
- Perché non `scriviGiocatori`: rilegge dal database età, valori e contratto, che la chiusura cambia (invecchiamento, crescita, scadenze). Usarla avrebbe annullato l'invecchiamento.

## Sessione 30/11 (seconda parte): cosa è stato fatto
- Lavoro 2, **Ruoli oltre 4**, 4 passi su 4 (build verde a ogni passo):
  1. `b0d26ac` Database 25: colonne `ruoliExtra` (testo `TS=80;AS=70`), `tutorId`, `tutorRuolo`, `tutorPartite`. I vecchi ruoli extra dell'editor (stato `ruoli_ID`) passano nella colonna e le vecchie chiavi vengono cancellate. DataIO esporta e importa i nuovi campi.
  2. `a7f8408` Il motore legge i ruoli extra: efficacia in campo, stili, scelta ruolo, partita live, filtro mercato, confidenza tattica, allenamento, apprendimento giocando.
  3. `1c1d147` Editor: ruoli extra senza limite, affinità modificabile per ciascuno (nuovo ruolo = 70%).
  4. `3daf916` Tutoraggio nella scheda giocatore (nuovo file `engine/Tutoraggio.kt`).
- Nuovo file `engine/RuoliExtra.kt` (lettura e scrittura della colonna).

## Regole del tutoraggio (stile FM, decise da Marco)
- Conta solo il tempo: **90 giorni** di calendario (circa mezza stagione), non le partite giocate insieme.
- Il tutor è un compagno che fa il ruolo almeno all'80%. Si sceglie nella scheda giocatore (solo i tuoi), sezione TUTORAGGIO.
- Si impara **un solo ruolo extra**: non si può avere un tutor se si ha già un ruolo extra.
- Se il tutor è ceduto, infortunato o non fa più il ruolo: il conteggio **si ferma e resta salvato**. Riparte col tutor tornato o con un altro tutor per lo stesso ruolo. Cambiando ruolo si riparte da 0.
- A 90 giorni il ruolo entra tra gli extra con affinità **50%**; poi cresce giocando, con l'allenamento e con la confidenza tattica.
- I giorni avanzano in `salvaGiorni` (per ogni giorno che passa, anche saltando i giorni fino alla partita). Nei giorni di partita non avanzano.

## Regole Tifoserie in vigore
(invariate rispetto al report precedente: umore `ultras`, partita +4/0/−5, derby ±3, prezzi, mercato, contestazione sotto 30, sciopero sotto 15, cori, squadre del computer a fine stagione con chiave `tifo_squadre`; chiavi `ultras`, `sciopero`, `tifo_serie`, `coreo_storico`, `tifo_squadre`, `tifo_eventi`.)

## Decisioni prese da Marco
1. Scritture massive: proteggere la chiusura stagione bloccando editor e salvataggio copia durante la chiusura (non con `scriviGiocatori`).
2. Ruoli oltre 4: sì, editor senza limite; nel gioco si impara un solo ruolo in più, solo con un tutor.
3. Schermata Tifoserie approfondita (fatta).
4. Sciopero: fino a 5 giornate in casa, incasso −50%, niente spinta.
5. Tifoserie anche per le squadre del computer (sciopero = −50% incasso, semplificato).
6. Ordine: Tifoserie, poi Ruoli, poi protezione chiusura stagione.
7. Nessuna autonomia: chiedere l'ok a ogni passo.
8. Umore della curva = `ultras`; bandiera = 5+ stagioni; prezzo di riferimento = media biglietti della divisione.
9. Squadre del computer: chiave `nome=umore;...`, aggiornate solo a fine stagione.
10. Limite Java: si spostano blocchi fuori da `closeSeason`, a comportamento invariato.
11. Registro eventi `tifo_eventi`; soglia contestazione 30 anche nel Giornale.
12. Ruoli: dati del tutor in nuove colonne del giocatore (non in `stato`).
13. (30/11) Salvataggi esistenti: nessuna esportazione necessaria, si procede.
14. (30/11) Tutoraggio: conta solo il periodo (non le partite insieme); se il tutor esce il conteggio si ferma e non si azzera.
15. (30/11) Affinità di partenza dei ruoli extra: 70% (editor e migrati); ruolo imparato col tutor: 50%.
16. (30/11) Protezione chiusura stagione: opzione 1, blocco dell'editor durante la chiusura.
17. (30/11) Umore delle squadre del computer: valori confermati (titolo +10, primo terzo +5, centro 0, ultimo terzo −8, ultime 3 −12, ritorno verso 60 di 1/5).
18. (30/11) Anche il passaggio dei giorni è bloccato durante la chiusura stagione (fatto).
19. (30/11) Tutoraggio: 90 giorni confermati; un solo ruolo imparato col tutor confermato.
20. (30/11) Nomi squadra con `;` o `=`: protetti nei dati Tifoserie (fatto).
21. (30/11) Ruoli in grafica stile FM (campo con pallini), sia nell'editor sia nella scheda giocatore.
22. (30/11) Editor ruoli: tocco a giro sui pallini (100, 80, 70, 50, vuoto).
23. (30/11) Tattiche: intesa di coppia nuova, che cresce con le partite giocate vicini; linee stile FM27.
24. (30/11) Il campo con le linee si aggiunge con un pulsante, non sostituisce quello di oggi.
25. (30/11) Classifica dalla Home apre la scheda Campionato (fatto).
26. (30/11) Piano PC Calcio 7: rifare in stile PC Calcio 7 (grafica fresca e attuale) Classifica/tesseramento, Personale del club, Allenamento, Stadio e cartelloni; anche funzioni nuove. Ordine 1→4, poi si torna al Nuovo piano grafico.
27. (30/11) Allenatori per fondamentale: 6 posti, ingaggio come un preparatore, +50% di crescita nel fondamentale, 1 giocatore per stella.
28. (30/11) Cartelloni: 1–4 offerte per settore, ~5% degli sponsor di maglia per settore, 1–3 anni.
29. (30/11) Rifinitura = parametro FI (finalizzare).
30. (30/11) Crescita +50%: tiro extra ogni settimana, anche se il focus della squadra è un altro.
31. (30/11) La schermata Allenamento si apre con un pulsante nella Rosa.
32. (30/11) Cartelloni: incasso a ogni partita di campionato in casa (annuo ÷ partite in casa), fuori da `closeSeason`.
33. (30/11) Settori della pianta: Nord = curva nord, Sud = curva sud, Est = distinti, Ovest = tribuna.
34. (30/11) Cartelloni senza sponsor di maglia: base = valore stimato di uno sponsor di maglia.
35. (30/11) Editor ruoli: caselle stabili (ruolo nuovo nella prima casella 2-4 libera, poi negli extra; nessun riordino).
36. (30/11) Ruoli personalizzati (codici fuori campo): restano in una lista sotto il campo, con affinità e Togli.
37. (30/11) Cambio squadra: i cartelloni restano validi (come gli sponsor).
38. (30/11) Intesa: dati in `stato`, una chiave per squadra `intesa_<id>` (nessun database 26).
39. (30/11) Intesa: +5 a partita giocata vicini, −1 al mese senza giocare insieme, 0..100, azzerata se uno è ceduto.
40. (30/11) Intesa in partita: fino a +3% per la squadra (tutte le coppie a 100); non nelle amichevoli.
41. (30/11) Intesa calcolata anche per le squadre del computer.
42. (30/11) Linee: 70+ verde scuro, 50-69 verde chiaro, 30-49 giallo, sotto 30 niente.
43. (30/11) Linee disegnate solo verso i 3 compagni vicini più prossimi (il bonus conta tutte le coppie).
44. (30/11) Editor: il ruolo di partita resta se è un ruolo extra (corretto).
45. (30/11) Prossimo passo: prova sul telefono di tutto, prima di aggiungere altro.
46. (30/11) Dopo la prova, se va bene: merge su `main` e nuova release (regola 6).
47. (30/11) Annunci staff: persone nuove a ogni pubblicazione, mai chi è già nel tuo staff.
48. (30/11) Squadre nuove con nomi inventati, rose generate, solo carriere nuove, 16 squadre (MLS 18).
49. (30/11) Campionati: Svizzera, Austria, Danimarca, Svezia, Norvegia, Polonia, Rep. Ceca, Croazia, Serbia, Ucraina; Uruguay, Cile, Colombia, Paraguay, Perù, Ecuador; MLS.
50. (30/11) Nazioni extra: Messico, Senegal, Nigeria, Camerun, Costa d'Avorio, Ghana, Egitto, Algeria, Corea del Sud, Australia (42 in tutto). Mondiali 32, Europei e U21 16.
51. (30/11) Coppe: pochi posti (1-2) per i paesi nuovi.
52. (30/11) "Due grandi" per Croazia, Serbia, Scozia.
53. (30/11) Campionati nuovi "più o meno come oggi al 30/11/2026": numero di squadre reale, solo andata e ritorno (sostituisce "16 a campionato" della 48).
54. (30/11) Forza dei 10 europei secondo il ranking UEFA reale (tabella nel piano, sostituisce quella di prima).
55. (30/11) Scozia 67→57 con due grandi (solo carriere nuove).
56. (30/11) Sud America e MLS: squadre e forza reali di oggi.
57. (30/11) Grecia 14 squadre come nella realtà (solo carriere nuove).
58. (30/11) "Grandi" in testa per paese: Turchia 3, Grecia 4, Croazia 2, Serbia 2, Scozia 2.
59. (01/12) Stranieri da tutte le 42 nazioni in tutti i campionati generati (i 6 di prima e i 10 nuovi), solo carriere nuove.
60. (01/12) Nomi dei campionati reali anche se doppi (Bundesliga in Austria, Super League in Svizzera).
61. (01/12) Stadi e diritti TV dei paesi nuovi come proposti (diritti TV da tarare dopo la prova).
62. (01/12) MLS = due campionati da 15 squadre (MLS Est, MLS Ovest), 28 giornate ciascuno; Paraguay a 12 squadre.
63. (01/12) Regole sudamericane (titolare da esportazione, più talenti) per tutti e 6 i paesi nuovi, MLS esclusa.
64. (01/12) Grandi: Paraguay 2, Cile 2, Perù 3, Uruguay 2; forza come da tabella Opta nel piano.
65. (01/12) MLS con nazionalità miste; nazioni 44: aggiunte Cina e Russia (Marco ha scelto Russia come 44ª).
66. (01/12) Russia gioca Europei e U21.
67. (01/12) Biglietti al 60% per i 6 paesi sudamericani (MLS esclusa), come Brasile e Argentina.
68. (01/12) Icona dell'app: rigorista di spalle con mani sui fianchi, porta, portiere e pubblico, stile manga realistico.
69. (01/12) Bug MLS: Est e Ovest come gruppi paralleli (nessuna promozione tra loro, premi da massima serie).
70. (01/12) Coppe europee: Coppa Europa e Coppa delle Coppe allargate a 32 (sedicesimi); nessun posto tolto a chi lo aveva.
71. (01/12) Coppa sudamericana giocata, nome "Coppa dei Campioni del Sud America", 32 squadre (Brasile 7, Argentina 7, altri 6 paesi 3), MLS esclusa.
72. (01/12) Sedicesimi di Coppa Europa e Coppa delle Coppe dopo le giornate 15 e 17 (fatto).
73. (01/12) Coppa sudamericana: gironi nelle settimane reali (aprile-maggio), eliminazione diretta a giugno-luglio, tabella fissa (date nel piano, 5b).
74. (01/12) Coppa sudamericana: premi al 40% della Coppa dei Campioni; trofeo come la Coppa dei Campioni in oro e verde; quarto pulsante "Sud America" nella schermata Europa.
76. (01/12) Coppa sudamericana: etichetta separata `SUDAMERICA|CAMPIONI` (non `EUROPA|...`).
77. (01/12) Coppa sudamericana: carriere vecchie invariate (non si gioca, resta "Copa Sudamericana"); posti solo dalla classifica; trofeo diverso da quello europeo.
78. (01/12) Limite delle date a 46: Supercoppa dopo la finale sudamericana, in tutte le carriere.
79. (01/12) Coppe europee e coppe americane/sudamericane divise in tutto: l'unico incontro tra squadre dei due continenti è ai Mondiali.
80. (01/12) Coppa sudamericana in una schermata a parte "Coppe sudamericane" con voce nel menu (solo carriere nuove); Europa con 3 pulsanti (fatto).
81. (01/12) Albo: zona "Sud America" scritta in `closeSeason` (con Opus, passo 4b).
82. (01/12) Codice della coppa sudamericana in un file suo `CoppaSudamericana.kt` (fatto).
83. (01/12) Partita in falso 3D come opzione in più (stile delle foto mandate), lavoro 7 dopo il 6.
84. (01/12) Falso 3D: pulsante "GIOCA IN 3D" accanto a "GIOCA IN 2D"; scritte in italiano.
85. (01/12) Falso 3D anche nella finestra del Calendario e nel replay dei gol.
86. (01/12) Falso 3D cambiabile durante la partita (tasti Vista 2D/3D); la scelta si ricorda.
87. (01/12) Il prototipo HTML non c'è: omini e HUD disegnati da Claude.
91. (01/12) Ordine dei lavori nuovi: stelle, osservatori, animazioni, suoni, J2 manga, bilanciamento (vedi piano).
92. (01/12) Animazioni manga sia in 2D sia in 3D.
93. (01/12) Inni di pochi secondi in MIDI (solo pubblico dominio, gli altri melodia originale).
94. (01/12) Squadre manga giapponesi = nuova serie inferiore giapponese (J2), personaggi originali.
95. (01/12) Bilanciamento 2026/27 con nomi inventati, forza e budget reali.
96. (01/12) Osservatori: giocatori osservati salvati in un archivio della squadra; ricerche mirate e filtrabili.
97. (01/12) Stelle: piene = abilità attuale, vuote = potenziale.
98. (01/12) Potenziale nascosto: le stelle vuote mostrano il potenziale stimato dagli osservatori.
99. (01/12) Dirigenza con un tipo (sugar daddy, fuffaguru, fondo d'investimento, ecc.) e parametri modificabili dall'editor.
100. (01/12) In partita anche pubblico, olé, bandiere e coreografie divertenti e varie.
101. (01/12) Osservatori: servono più filtri di quelli proposti.
102. (01/12) Tuoi giocatori: potenziale stimato dal tuo staff; grafico con lo storico dei cambiamenti.
103. (01/12) Filtri osservatori in più: scadenza contratto, altezza, carattere, stipendio massimo, solo svincolati, solo in prestito.
104. (01/12) Dirigenza: tipi e parametri proposti confermati; effetti su budget del mercato, esonero, obiettivi.
105. (01/12) Schermate ispirate alle foto FCM26/FM26: giornale, fine partita, conferenza stampa, presidente + Home, Tattiche, scheda giocatore; pixel in HD per tutto (lavoro 9, dopo il 2).
106. (01/12) Stelle senza rapporto: solo stelle piene. Storico di abilità e potenziale nel database 26 (fatto).
107. (02/12) Osservatori: filtri e archivio senza altezza (opzione A); piede e carattere esistono già. Altezza = lavoro a parte (Opus, database 27).
114. (02/12) Lavoro 7: proprietà anche alle carriere vecchie (derivata dalla ricchezza); effetti solo sulla tua squadra (le altre hanno il dato ma nessun effetto); obiettivo da ambizione e ricchezza, fondi da ricchezza e affidabilità, esonero da pazienza; conti e vivaio rinviati; finestra nell'editor e scheda in Dirigenza.
113. (02/12) Lavoro 6: serie come nel 2026/27 (chi esce dalla seconda serie esce dal gioco; nuove squadre con nomi inventati); ricchezza 0,6-2,0; prezzi legati a voti (di tutti i giocatori), contratto e infortunio; molti più cognomi; bilanciamento alla FM; file rose rigenerato (solo carriere nuove).
112. (02/12) Lavoro 5: la squadra manga (Hoshizora Ryu) sta nella J2 al posto della più debole; nessuna J3; giocatori giovani con potenziale altissimo; solo etichetta e storia nella scheda.
110. (02/12) Monetina solo scena, nessun effetto sul gioco. Presentazione con inni per finali di coppe nazionali ed europee/sudamericana e Supercoppa (Mondiali/Europei dai quarti: non possibile, oggi si simulano senza partita dal vivo).
111. (02/12) Nessuna opzione per le scene: a velocità x20 restano nascoste.
108. (02/12) Ricerca mirata a pagamento; tutti i costi di scouting in proporzione alla serie del club (alberghi, ristoranti e mezzi più economici nelle serie minori).
109. (02/12) Ricerca mirata: l'osservatore porta 3-5 giocatori veri nuovi (altri club o svincolati) nell'archivio; dura 1 giornata più di una missione normale.
115. (02/12) Lavoro 9 prima della prova sul telefono; ordine: fine partita + conferenza, giornale, Home e presidente, scheda giocatore, Tattiche.
116. (02/12) Conferenza stampa: scegli tra 3 risposte, effetto piccolo su morale e curva.
117. (02/12) Presidente solo nei momenti chiave (inizio stagione, mercato, fiducia bassa, trofei).
118. (02/12) Istruzioni ai giocatori: base, marcatura a uomo, posizione libera.
119. (02/12) Pixel HD: omini e personaggi 24x34 (doppio di oggi).
120. (02/12) Giornale: Condividi manda l'immagine della pagina.
121. (02/12) Giornale: prima pagina nuova dopo ogni tua partita.
123. (02/12) Merge su `main` subito, prima della prova; versione 0.9.0; aggiornamento con un clic dalle release di GitHub.
124. (02/12) Intro a ogni avvio, 10 s, saltabile; tema chiptune nuovo; azione scritta a mano in falso 3D; titolo stile ISS64 con annuncio a voce del nome.
125. (02/12) Passo 5 Tattiche: due commit; istruzioni con effetto massimo ±5%.
122. (02/12) Fine partita con pagelle di tutti i giocatori (c'erano già).
126. (02/12) Meteo stile FM 27 (lavoro 10), dopo il passo 5 e prima del passo 6: effetti su gioco e giocatori, fatica e infortuni, tempo che cambia in partita, previsioni e consiglio, impatto visivo sul campo; grafica anche nel 3D, partite di sera, pozzanghere e campo rovinato, scena manga; clima diverso per zona.
127. (02/12) Meteo: effetto massimo 8% per ogni aspetto.
128. (02/12) Partite di sera: coppe continentali sempre, campionato e coppa nazionale 1 su 3.
129. (03/12) Meteo passi 5 e 6 approvati; release 0.9.2.
88. (01/12) Classifica: la scheda Campionato mostra solo la classifica (fatto).
89. (01/12) Staff: nome intero e cognome, liste nuove solo per lo staff; mai chi è stato nel tuo staff (fatto).
90. (01/12) App a schermo intero, barre in alto e in basso nascoste (fatto).
75. (01/12) Spostamento automatico delle partite coincidenti alla prima data utile: da fare dopo, come lavoro a parte (database 26).

130. (03/12) Passo 6: 6a, 6b, 6c; allenatore saltato; versione 0.9.3 alla fine.
131. (03/12) Giocatori in campo come nella scheda: prima 3D, poi (dopo averlo visto) 2D.
132. (03/12) Più varianti e combinazioni anche nell'editor; colore scarpini, maglia portiere, guanti/caschetto; peso e peso forma come parametri.
133. (03/12) Volti non modificati da Marco: si rimescolano (scelta A).

134. (03/12) Peso: effetto in partita (±5%, infortuni +25%, soglia 4-10 kg, tipi di infortunio); cambia nel tempo; aggiunta anche l'altezza.
135. (03/12) Maglia portiere un colore per squadra; solo guanti, niente caschetto; lavoro 11 prima di 6b e 6c.
136. (03/12) Molte varianti, tutte nell'editor, comprese capigliature ispirate ai campioni del passato (nel gioco senza nomi veri). Avvisare sempre quale modello serve.
137. (03/12) Versione 0.9.3 solo a fine lavoro 11.
138. (03/12) Corporatura in campo ricavata dal peso (snello/normale/robusto).
139. (03/12) Effetti di peso e nuovi infortuni per tutte le squadre.
140. (03/12) Infortuni con durate diverse e molte varianti realistiche, anche malattie (febbre, gastroenterite, influenza) e botte (tabella in `Infortuni.kt`).
141. (03/12) Altezza = media dei giocatori veri per ruolo; cresce fino a 25 anni.
142. (03/12) Scheda: infortunato = indisponibile, non convocabile; leggermente infortunato = convocabile con più rischio di infortunio o ricaduta; poi disponibile.
143. (03/12) Peso che cambia con allenamento, infortuni, vacanze, preparatore (fatto come in Lavoro 11).
144. (03/12) Lavoro 12: notti brave, giornale, ritardi e assenze in allenamento, colloquio o sanzioni, capitano e vice che parlano al giocatore, reazioni per carattere/età/esperienza, richiesta di cessione delle mele marce da spogliatoio, tifosi e dirigenza.
145. (03/12) Lavoro 12: squadra, allenatore e giocatori preferiti per ogni giocatore, stile FM.
146. (03/12) Notti brave: 1-2 al mese nella tua rosa; le altre squadre solo come notizie.
147. (03/12) Sanzioni: richiamo, multa 10% o 25% dello stipendio mensile, fuori rosa 1-2 partite; effetti su morale, spogliatoio e tifosi secondo il carattere.
148. (03/12) Effetto di una notte brava: condizione −10/−20, +0,5 kg, rischio infortunio un po' più alto alla partita successiva.
149. (03/12) Preferenze FM: cambiano morale, voglia di firmare per la squadra o l'allenatore preferito, intesa più alta con i compagni preferiti.
150. (03/12) Lavoro 12 dopo 6b e 6c.
151. (03/12) Lavoro 13: grafica PES "via di mezzo" in pixel HD (non vero 3D); grandi club 86-88; Inter Miami forte con vecchia stella inventata.
152. (03/12) Musica di partita tolta (restano effetti); intro con brano originale rock; 50 esultanze scelte da me; replay sempre saltabile.
153. (03/12) Rigori e punizioni da dietro il battitore.
154. (03/12) Schieramento personalizzato guida il motore (Opus, alla fine di tutto).
155. (03/12) Staff in scena: solo fisioterapista (infortunio grave) e osservatore (rientro).
156. (03/12) Versione 0.9.3 (12) dopo i lavori 11, 12 e 13.
157. (03/12) Intro in stile manga (Sakamoto Days), con portiere, bandiere, pallone con cuciture, linee di velocità, posa prima del tiro.
158. (03/12) Giocatori 3D a figure articolate con proporzioni PES; animazioni corsa, passaggio, tiro, scivolata, tuffo.
159. (03/12) Prima il motore, tarato su medie reali Serie A (simulate 1000 partite).
160. (03/12) Aggiornare leghe e forze con le classifiche di oggi (ordine = media vecchio e reale).
161. (03/12) Nuovo report.md e nuova chat dopo più di 5 domande sull'argomento.
162. (03/12) Versione 0.9.4 (13) solo dopo la prova di Marco sul telefono. (Superata: Marco ha chiesto la release subito, v0.9.4 pubblicata.)
163. (03/12) Intro: stile anime anni '80 (foto Captain Tsubasa come riferimento di stile), personaggio inventato.
164. (03/12) Pixel leggeri, poi "shader pixel" (bassa risoluzione, tavolozza, contorni di 1 pixel).
165. (03/12) Azione dell'intro: tiro al volo in corsa, gol, titolo.
166. (03/12) Lo stile vale per tutto il gioco: prima l'intro, poi la partita 3D.
167. (03/12) Intro = rigore: battito di cuore e goccia di sudore del portiere, rincorsa, tiro al rallentatore, palla in porta, bagliore, titolo.

## Piano dei lavori (sono al 5 di 5: finiti)
1. **Tifoserie** ✔ (resta la prova sul telefono)
2. **Ruoli oltre 4** ✔ (resta la prova sul telefono)
3. **Protezione chiusura stagione** ✔ (resta la prova sul telefono)
4. **Giorni bloccati durante la chiusura** ✔ (resta la prova sul telefono)
5. **Nomi squadra protetti nei dati Tifoserie** ✔

## Cosa manca (oltre al piano)
- **Prova dei volti in 3D** (APK da Actions → Build APK su `main` → Artifacts, o dalla 0.9.3; prima esportare i salvataggi): partita in 3D, tagli, barbe, accessori, corporatura, scarpini, guanti, maglie dei portieri; fluidità. Poi decidere il 2D.
- **Prova del lavoro 11 passo 2** (dopo la 0.9.3; prima esportare i salvataggi): aprire un salvataggio vecchio (migrazione 26→27, giocatori presenti); scheda giocatore con altezza, peso e stato; editor scheda Fisico (cambiare altezza e peso, salvare, riaprire); giocare qualche partita: infortuni con nomi diversi nel centro medico, malattie, "leggermente infortunato" schierabile in Tattiche, ricadute; peso che sale dopo l'estate e scende giocando.
- **Aggiornare l'app a v0.9.2** ("Aggiorna ora", prima esportare i salvataggi): contiene Tattiche (marcatura, posizione libera) e meteo completo.
- Prova sul telefono del passo 5: Tattiche (Stile FM) → tocco su un giocatore → "Marcatura a uomo" (al massimo 2) e "Posizione libera"; sul campo segni M/▲/▼ e pallino spostato; uscire e rientrare: le scelte restano.
- Prova del meteo: Nuova partita in Norvegia d'inverno (neve), in Argentina a gennaio (caldo), in Inghilterra (pioggia e vento); vista 2D e 3D, replay, coppe di sera; al cambio di tempo scena manga e riga "Meteo: ...". Tarature possibili: probabilità per zona (`Meteo.PESI`), cambio 20% (`PROB_CAMBIO`), tetto 8%, intensità di pioggia/nebbia/buio nel 3D.
- Prova sul telefono del lavoro 6 (Nuova partita): Serie A 2026/27 (Como ricchissimo, Venezia/Frosinone/Monza/Lecce poveri), serie estere con le squadre nuove, rose senza troppi fenomeni, prezzi che salgono e scendono con i voti nel Mercato, nomi vari. Possibili tarature: ordine di forza estero, ricchezza dei club esteri, economia (troppo facile?), numero di stelle (ora molto poche: solo 2 giocatori con 88+ nel mondo; se sembrano troppo rare alzare le probabilità in `RoseFisse`).
- Prova sul telefono della squadra manga: Nuova partita, Giappone → J2 League, squadra Hoshizora Ryu (ultima nella lista), aprire la scheda di R. Kaminari, S. Tetsukabe, K. Mikazuki (riquadro giallo con la storia); vedere se crescono giocando. Tarare abilità e potenziale se troppo forti o deboli.
- Prova sul telefono dei suoni: effetti (fischio, gol, tiro, cartellino), musica e folla in partita, pausa, interruttore nelle Opzioni, inni nella presentazione di una finale. Tarature possibili: volumi (musica 0,35, folla da `Suoni.volumeFolla`), gusto della musica. Inno francese da verificare; inni di Italia, Germania, Brasile da aggiungere se Marco fornisce uno spartito.
- Prova sul telefono delle animazioni (lavoro 3): giocare una partita a velocità normale: monetina, scene di giallo, rosso, VAR, recupero, esultanza dopo il gol (2D e 3D), spalti con coreografie e reazioni, derby; una finale di coppa o la Supercoppa per la presentazione. A x20 non deve comparire nulla. Taratura possibile: frequenza scene minori (10 minuti), durata esultanza (4,5 s), densità del pubblico.
- Mondiali ed Europei: oggi simulati senza partita dal vivo, quindi senza presentazione né scene (andrebbe fatto un lavoro a parte).
- Prova sul telefono degli osservatori: Staff → "Archivio osservatori" (osservare qualche giocatore dal Mercato prima), filtri e ordine, scheda al tocco, "Ricerca mirata con questi filtri" (costo diverso per una squadra forte e per una di Serie C; dopo 2-3 giornate l'osservatore rientra e compaiono 3-5 giocatori nuovi); costi di "Osserva ancora", "Invia scout" e missione vivaio in proporzione alla serie. Missione normale invariata e gratis.
- **Installare la v0.9.0 dalla release di GitHub** (una volta a mano, poi l'aggiornamento con un clic). Provare l'intro (musica, voce, salto con un tocco) e "Controlla aggiornamenti" in Opzioni.
- **Installare sul tablet l'APK nuovo** (Actions → Build APK di `feat/psicologo` → Artifacts; prima esportare i salvataggi). Poi provare: GIOCA IN 3D, età 10 nell'editor, annunci staff con nomi interi, Classifica a pieno schermo, schermo intero.
- Prova sul telefono delle stelle (Mercato, Rosa, Allenamento) e del grafico ANDAMENTO nella scheda giocatore (servono alcuni giorni di gioco per avere 2 punti). Migrazione 25→26: aprire un salvataggio vecchio e controllare che i giocatori ci siano.
- Prova sul telefono del falso 3D: partita in 3D dal pulsante e dal Calendario, cambio 2D/3D in partita, replay, tabellone, pannello, radar, scritte (GOL!, FALLO, AMMONITO, ESPULSO). Tarature possibili (decide Marco): dimensione degli omini, zoom (`VISTA_METRI`) e velocità (`INSEGUIMENTO`) della telecamera.
- Prova sul telefono della coppa sudamericana (carriera nuova): voce "Coppe sudamericane" nel menu, sorteggio di 32 squadre (Brasile 7, Argentina 7, altri 3), gironi da aprile, finale a luglio, banner "Sud America", trofeo oro e verde; in una carriera vecchia la voce non c'è e resta "Copa Sudamericana".
- Prova sul telefono dei paesi nuovi: Nuova partita con i 7 paesi, MLS Est/Ovest con 15 squadre (a fine stagione nessuna sale o scende, Classifica senza zone), nazionalità miste, bandiere e colori, stadi e premi, icona dell'app. Coppe: in una carriera nuova Coppa Europa e Coppa delle Coppe a 32 con i sedicesimi (metà settimana dopo le giornate 15 e 17, banner "Sedicesimi"); in una vecchia a 16 (la schermata Europa dice 16).
- Prova sul telefono, nell'ordine:
  - **Campionati nuovi (solo carriera nuova):** nella Nuova partita ci sono i 10 paesi; numero di squadre giusto; Grecia 14; bandiere e colori (Classifica, Trofei, scheda giocatore); le "grandi" in testa; stranieri di nazioni nuove; conti di una squadra debole a fine stagione.
  - **Nazionali:** Mondiali a 32 (turno "Sedicesimi"), Europei e U21 a 16; annunci staff con persone nuove a ogni pubblicazione.
  - **Intesa:** giocare 2-3 partite, aprire Tattiche → "Linee di intesa": le linee compaiono (dopo 6 partite insieme = 30, gialle). Controllare Stile FM e Classica. Esportare e reimportare i dati: le linee restano. Editor: giocatore in un ruolo extra in Tattiche, salvarlo nell'editor: il ruolo resta.
  - **Editor ruoli:** scheda Ruoli, toccare i pallini (100, 80, 70, 50, vuoto), il principale non cambia, aggiungere/togliere un ruolo personalizzato, salvare e riaprire.
  - **Grafica nuova:** scheda giocatore (POSIZIONI), Classifica (etichette e colori), Mercato (mini-campo), Staff (riquadri, Licenzia con conferma anche dal dettaglio).
  - **Cartelloni:** aprire lo Stadio, toccare i settori sulla pianta, accettare un'offerta (le altre del settore spariscono, striscia gialla sulla pianta), giocare in casa e vedere "Cartelloni pubblicitari" nei movimenti; la stagione dopo, i contratti scaduti tornano liberi con offerte nuove.
  - **Allenamento:** assumere un allenatore dei fondamentali, aprire Allenamento dalla Rosa, assegnare giocatori (pieno = pulsante spento), dopo qualche partita il fondamentale cresce.
  - **Ruoli:** la migrazione 24→25 (i giocatori ci sono ancora, i vecchi ruoli extra sono nell'editor), editor con affinità, partita con un ruolo extra, tutoraggio (assegnare, vedere la percentuale, tutor infortunato = pausa, riassegnare).
  - **Chiusura stagione:** durante la chiusura aprire l'editor e salvare, oppure premere "Vivi giorno": deve comparire l'avviso; dopo, i giocatori sono invecchiati e i contratti scalati come prima.
  - **Tifoserie:** umore, cori, contestazione, sciopero, incasso, mercato, posta sugli scioperi del computer.
- **Prova sul telefono del lavoro 7:** Editor dati → "Proprietà" (tua squadra) e Editor di tutte le società → "Proprietà": cambiare tipo e cursori, salvare, riaprire; Dirigenza: scheda "Proprietà" (tipo, barre, obiettivo, esonero, fondi); chiedere fondi con affidabilità bassa (arriva il 50-90%, avviso); pazienza bassa = esonero con fiducia più alta; carriera vecchia: la scheda compare senza altre azioni; esportare e reimportare il salvataggio: la proprietà resta.
- Taratura delle Tifoserie, dei cartelloni (~5%), dell'intesa (+5/−1, +3%) e dei diritti TV dei paesi nuovi dopo la prova (decide Marco).
- Crash CursorWindow (riga ~1444): probabilmente corretto, da tenere d'occhio.
- Prova di `feat/psicologo` e `feat/profondita-fm27`: psicologo, tattica, fisioterapia, staff.
- Ritocchi grafici dopo la prova (decide Marco).
- Merge su `main` e nuova release: solo dopo la prova di Marco.

## Decisioni aperte
34. Correggere vittorie in casa (45% → 40%) e pareggi (24,5% → 28%)? (Opus se tocca il motore.)
35. Mostrare falli, angoli, fuorigioco nelle schermate STAT (Sonnet).
36. Applicare promozioni e retrocessioni reali dalla classifica? Oggi no.
37. Togliere la vecchia `omino()` inutilizzata in `Pitch3D.kt`.
30. Allenatore in seconda in scena (con quali notizie)? Sagome diverse per i membri dello staff?
31. Portare i nuovi volti nel 2D (Marco: nel 3D "troppo piccoli"); decidere dopo la prova.
32. Tarare dopo la prova: grandi club 86-88 e Miami, limiti economici, notti brave (30%/3 partite), bonus morale preferenze, limiti del modulo libero 0,85-1,15.
33. Completare i punti mancanti del lavoro 12 (vedi sopra).
22. Taratura dopo la prova: ricaduta 15%, malattie 0,4% a partita, ritorno al peso forma 0,5 kg a partita, vacanze +0,5-3 kg.
8. Tattiche → "Marcatura a uomo": l'elenco avversari è ancora quello del prossimo di campionato (`caricaIstruzioni`), anche se prima c'è una coppa. Allinearlo?
7. Proprietà: dare un effetto a "attenzione ai conti" (es. legato al fair play) e "spinta sul vivaio" (es. richiesta di giovani in rosa)? E le squadre del computer devono usare la proprietà (esoneri, budget)? Oggi no.
5. Altezza dei giocatori: ora esiste (database 27). Aggiungere il filtro altezza nell'Archivio osservatori (decisione 103)? Lavoro piccolo, Sonnet.
6. Le missioni normali degli osservatori (aree del mondo) sono gratis: farle pagare in proporzione alla serie come il resto dello scouting?
1. Spostamento automatico delle partite coincidenti (decisione 75): quando farlo e per quali coppe.
4. Missioni degli osservatori (`Scouting.kt`, `Missioni.AREE`): aggiungere aree per i paesi nuovi (es. Scandinavia, Ucraina e Rep. Ceca in Europa orientale)? Oggi non serve per funzionare.
2. Quali problemi trovati nella prova correggere (dopo la prova).
3. Taratura di Tifoserie, cartelloni e intesa (dopo la prova).

## Regole permanenti (valgono per ogni report futuro)
1. Ricontrollare la repo e cercare bug a ogni ripartenza; correggere i bug certi, chiedere per i dubbi.
2. Le decisioni di progetto le prende Marco: in caso di dubbio chiedere sempre.
3. Aggiornare Marco con lo stato dei compiti ("sono al N di M"), sia durante il lavoro sia nel report.
4. Italiano educato e preciso, poche parole; dire se basta un modello più piccolo.
5. Dopo 5 domande su un argomento: nuovo report.md e nuova chat. Il report deve sempre avere: comando di ripartenza, cosa manca, decisioni aperte.
6. Merge su `main` e release: Marco ha scelto di farli già il 02/12 (decisione 123). D'ora in poi si lavora su `main`; prima di installare esportare i salvataggi. Ogni nuova release richiede di alzare la versione.
7. `closeSeason` è al limite di dimensione Java: non aggiungere nemmeno una riga dentro senza prima spostare fuori un blocco esistente. Verificare sempre la build su GitHub Actions dopo il push.

## Modello
- 03/12: 2D dei volti, 6b, 6c, lavoro 12: **Sonnet**. Database 27 fatto con Opus.
- Lavoro 9 (passo 6), lavoro 8, prove, grafica, merge e ritocchi: **Sonnet**. **Opus** solo per `closeSeason`, altezza dei giocatori (database 27) e spostamento automatico delle partite (database nuovo).
