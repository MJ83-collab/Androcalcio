# TRASLOCO E CHIAVE NUOVA (23/12) - VALE QUESTO per firma e repository
- 23/12 ore 18: v0.9.173 pubblicata, prova su emulatore Android 14 superata (dati conservati, vecchia chiave rifiutata). Da provare sul telefono di Marco.
- Repository nuova e pulita. La vecchia è Androcalcio-vecchia (privata): eliminarla solo dopo un paio di aggiornamenti riusciti.
- Chiavi solo nei Secrets (NUOVA_/VECCHIA_CHIAVE_BASE64 e _PASSWORD). Mai nel repository.
- La release firma con `.github/firma.sh` (rotazione, da Android 9) e si pubblica solo se `.github/prova_chiave.sh` passa.
- Non togliere la vecchia chiave dalla firma: serve a chi aggiorna dalla versione firmata solo con quella.

Androcalcio — report (aggiornato 27/12/2026: 0.9.194 / 203). Lavori vecchi (dal 14 in giù): `report_archivio.md`.

## COMANDO PER RIPARTIRE (28/12 mattina, VALE QUESTO)
> Riparti da report.md del repo Androcalcio: leggi "0.9.195". Chiedi l'esito della prova sul telefono (0.9.194 e 0.9.195), poi blocco 2 della tattica (Crea tattica): basta Sonnet.

## 0.9.195 (28/12, Opus): Biagio nuovo, con e senza cappellino
- Marco ha detto si' alla release e ha voluto Biagio anche senza cappellino.
- Opzioni, pagina Grafica: "Cappellino di Biagio" Sempre / A volte / Mai. Di partenza A volte: un avvio si' e uno no (`ui/Cappellino.kt`). Vale per 83Kfake, retroHD, ritratto e leccata.
- 83Kfake: `Scena83K.Cane.cappello`; senza cappello la mossa viaggia con +10000 e `partita.js` mette `s.nudo`.
- retroHD: `biagio_b.bin`, `biagio_ritratto_b`, `leccata_hd_b`, `leccata_px_b`. Si rifanno con `strumenti/biagio/figure.py <cosa> senza`.
- **Provato**: banco 862 test (fallisce solo quello noto), provini con e senza cappellino nel motore vero. **NON provato**: telefono.

## Biagio unico (28/12, Opus): stesso cane in tutti i giochi - uscito con la 0.9.195
- Richiesta di Marco: modello corretto sulla foto vera, uguale in Androcalcio, Canestro Furia e La stanza in piu', con le stesse movenze. Cartella madre: `strumenti/biagio/` (leggere LEGGIMI.md). La foto non e' nel repo.
- **83Kfake**: `k83/cane.bin` (occhi piccoli e infossati, muso piu' largo e lungo, naso basso e scuro), `motore.js` (`FS_C` riccioli e colori, `VS_C` lunghezza del pelo per zona). Movimenti invariati: erano gia' quelli di riferimento.
- **retroHD**: `biagio.bin`, ritratto e leccata rifatti dallo STESSO modello (prima erano del cane vecchio).
- **Provato**: banco 862 test (fallisce solo quello noto); provini 3D di tutte e 7 le mosse, figure, ritratto, leccata.
- **NON provato**: telefono, scenette e intro dal vivo, velocita' (il pelo costa un po' di piu' di prima).

## COMANDO PER RIPARTIRE (27/12 ore 3, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "0.9.194". Chiedi l'esito della prova sul telefono (elenco "NON provato"): albero delle idee, abilita' nuove nella carriera vecchia, Simulazione col rigore, velocita' del 3D. Poi blocco 2 della tattica (Crea tattica, anteprima gia' approvata): basta Sonnet. Per ritocchi ai modelli 3D serve Opus.

## 0.9.194 / 203 (27/12 notte, Opus): idee ad albero, abilita' -15, 132 icone da 10 anni, blocco della Simulazione
- **Blocco "L'app non risponde" in Simulazione** (foto di Marco): nella cronaca a testo un rigore tuo restava in attesa di una scelta impossibile, e un consiglio urgente del vice metteva in pausa. Con "Salta al risultato" il ciclo girava a vuoto (delay 0) sul thread principale. Ora `LiveMatch.senzaScelte()`, niente assistente in modalita' testo, attesa mai a 0. Test: `ParateGiocabiliTest.cronacaATestoNonSiFermaMai`.
- **Idee ad albero** (richiesta di Marco): `engine/AlberoIdee.kt` (rami, regole, disposizione), chiave `ini_provate`. Un'idea provata una volta apre quelle sotto; cio' che era attivo resta attivo; gli eventi stanno a parte. Schermata `ui/IdeeStaffScreen.kt` (`AlberoDelRuolo`).
- **Un disegno per ogni idea**: 260, uno diverso per ciascuna, due segni insieme. `engine/DisegniIdee.kt` (dati), `ui/DisegnoIdea.kt` (disegno), provini `strumenti/idee_staff/provini.py`.
- **Abilita' -15** (Marco aveva scritto -20, poi ha scelto -15): `engine/Scala.kt`. Tutti i giocatori, abilita' e potenziale; escluse icone e Gabriele Jannino. Conversione una volta sola (chiave `scala15`) in carriere nuove, vecchie, caricate e importate; prima, copia nello slot 5 "Copia prima delle abilita' nuove". Prezzi, ingaggi e gol restano quelli: le formule leggono la scala piena (`Scala.piena`, `Scala.motore`).
- **Gemme rare come in FM27**: giovani (fino a 21 anni) con potenziale 70+ da 967 a circa 25 su 13.605. Massimo dei normali 76.
- **Icone**: 132 (erano 100), nascono a 10 anni, potenziale minimo 89. Quelle arrivate a 15 anni tornano a 10, tranne quelle gia' nella tua squadra.
- **Provato**: banco 862 test (fallisce solo quello noto), 34 traduzioni; su emulatore Android 14: carriera sulla scala vecchia riaperta e convertita, alberi di allenatore, vice, giardiniere e marketing, scheda di un'idea, otto minuti dal vivo in 2D, sei giornate con "Salta al risultato" senza blocchi (nessun rigore capitato: quel caso e' provato solo sul banco).
- **NON provato**: telefono; caricamento di uno slot vecchio vero; una stagione intera con le abilita' nuove; tutti gli altri alberi (visti solo i dati).
- **Limiti noti**: ricaricando la copia dello slot 5 le abilita' si abbassano di nuovo (serve a recuperare la carriera, non a tornare alla scala vecchia). Anche le stelle dei manga e L. Bomberino sono scesi di 15.
- `feat/prova-pagine`: ramo temporaneo di prova, non unire.

## COMANDO PER RIPARTIRE (26/12 ore 20, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "0.9.193". Chiedi l'esito della prova sul telefono (elenco "NON provato"), soprattutto velocita' del 3D coi giocatori nuovi e fuorigioco in 2D. Poi blocco 2 della tattica (Crea tattica, anteprima gia' approvata): basta Sonnet. Per ritocchi ai modelli 3D serve Opus.

## 0.9.193 / 202 (26/12 sera, Opus): difesa e fuorigioco, modelli nuovi, gemellaggi veri, icone nelle carriere vecchie
- **Difesa avversaria sulla linea di fondo** (foto di Marco): le correzioni si sommavano (blocco, linea bassa, marcatura, distratto). Nuovo `engine/Assetto.kt` (+test), chiamato in `Manga.kt` dopo `marcaAUomo` e prima di `PosizioniFase`: linea a distanza vera dalla porta secondo la palla, modulo riconoscibile, attaccanti in linea. Solo movimento, i risultati non cambiano.
- **Fuorigioco in 2D**: la linea era sul giocatore piu' avanzato. Ora `Arbitri.linea` (penultimo difensore o palla): gialla quando attacchi tu, rossa quando attaccano loro; chi e' oltre ha anello rosso e scritta.
- **Piedi degli allenatori**: posa `indica` rifatta in `difesa.py`; in `partita.js` `piedi()` da fermi rimette i piedi a posto con un passettino (prima restavano storti fino a 31 gradi dalla posa di prima). Rifatta anche `fianchi`.
- **Modelli MakeHuman e Biagio nell'app**: `assets/k83/atleta.js`, `corpo1.*`, `cane*`, `viso_*.webp`. Versioni leggere `_b` e `_c` per chi e' lontano (`atleta/lod.py`): 63 mila, 19 mila e 6 mila triangoli. Il Mister ha baffoni e pancia. Biagio ritoccato dalla foto del cane vero (la foto non e' nel repo): pelo, orecchie lunghe, occhi ambra, pettorina azzurra. `Campo83K` ora serve anche i `.webp`. Come rigenerare: `strumenti/partita_3d/atleta/LEGGIMI.md`. ATTENZIONE: le pose si generano con `atleta/pose_n.py`, non piu' con `pose_app.py`.
- **Gemellaggi**: 82 coppie in `Gemellaggi.STORICI` (Rincon del Curvero 2014, Wikipedia, hellas1903, sky.de, joyn.de). Fuori quelli finiti o senza squadra nel gioco; Spagna, Inghilterra e Francia fra loro: nessun elenco affidabile trovato. Il limite di 4 vale solo per i nuovi. Elenco completo nella pagina Gemellaggi.
- **Icone** (richiesta di Marco): arrivano tutte e 100 anche nelle carriere gia' iniziate, nei salvataggi caricati e nelle partite importate (`iconeSubito`, all'avvio e dopo ogni importazione), con un messaggio in posta. Cerca ha il filtro "Icone".
- **Pagine**: Finanze (6), Opzioni (6), Editor (4), Guida (indice e una pagina per voce).
- **Provato**: banco 852 test (fallisce solo quello noto), 34 traduzioni; provini 3D di foto, allenatori, partita, Biagio; su emulatore Android 14: tutte le pagine nuove, elenco gemellaggi, carriera senza icone riaperta con 100 icone, scena degli allenatori coi modelli nuovi; una partita 2D dal vivo (otto minuti): difesa in linea, fuorigioco segnalato. Dopo quella prova corretto un punto: solo chi riceve il passaggio scatta oltre la linea (provato solo sul banco).
- **NON provato**: telefono; velocita' del 3D coi modelli nuovi su un telefono vero; caricamento di uno slot vecchio vero; una partita intera in 2D.
- **Difetti noti**: Biagio e i giocatori retroHD (pixel art) sono ancora quelli vecchi (`biagio_figure.py`, `ritratto.py`); sponsor poco leggibile da lontano; piccoli punti di pelle sul bordo del colletto da vicinissimo.
- `feat/prova-pagine`: ramo temporaneo di prova, non unire.

## COMANDO PER RIPARTIRE (26/12 ore 15, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "0.9.192" e "Modelli rifatti". Chiedi l'esito della prova sul telefono (elenco "NON provato" di 0.9.192 e 0.9.191) e il si' di Marco sull'immagine `strumenti/anteprime/modelli_atleta.jpg` (ramo `feat/atleta`). Dopo il si': portare i modelli nell'app (elenco "Manca"), serve Opus. In alternativa blocco 2 della tattica (Crea tattica, anteprima gia' approvata), basta Sonnet.

## 0.9.192 / 201 (26/12 pomeriggio, Opus): pose, pagine da sfogliare, gemellaggi, amichevoli dal vivo
- **Richieste di Marco** (con foto): niente braccia conserte, meglio l'allenatore che indica; pagine da sfogliare a sinistra e a destra invece di una sola che scorre; gemellaggi (Valce con Potenza e Venezia); foto di squadra con pose a caso. Domande: imprevisti stile Theme Hospital (ci sono gia': 100 in `ImprevistiCatalogo1..4`), amichevoli con le stelle (c'erano, solo simulate).
- **Braccia conserte tolte** da allenatori, Mister sul titolo, stelle e migliore in campo. `PrimaDelFischio.gestoAllenatore` = "indica". La posa resta in `pose.bin` ma nessuno la usa: non rimetterla.
- **Foto di squadra**: `engine/FotoSquadra.kt`, 7 schemi (inginocchiati, in ginocchio abbracciati, accosciati, piegati abbracciati, mani sulle spalle, festa, mista), portiere a destra o a sinistra, mai lo stesso schema per le due squadre. 14 pose nuove `foto_*` in `strumenti/partita_3d/pose_foto.py`. Il nome deve iniziare per `foto_`: `partita.js` non sposta chi e' in posa. Provini: `strisce/dump.sh` + `foto.py`; immagine `strumenti/anteprime/foto_squadra.jpg`.
- **Pagine**: `ui/components/Pagine.kt` (`Pagine` con linguette e puntini, `PaginaScorrevole`, `Modifier.sfoglia` per le schermate con linguette gia' loro), `engine/Sfoglio.kt`. Pagine vere: Tattica (7), Tifoserie, Stadio, Dirigenza, Staff, Allenamento, Societa', Centro Pro, Profilo. Sfogliabili col dito: Mercato, Vivaio, Statistiche, Calendario, Campionati. "Altre impostazioni" della tattica e' l'ultima pagina, "Capitano e altro". Non ancora a pagine: Finanze, Strutture, Commerciale, Relazioni, Editor, Opzioni, Guida.
- **Gemellaggi**: `engine/Gemellaggi.kt` (+test), chiavi `gemellaggi` e `gemellaggi_no` (in `CHIAVI_STATO`). Storici: Valce-Potenza, Valce-Venezia AN, e scelti da Claude Inter NA-Lazio BC, Genova BL-Parma CR, Firenze VI-Torino GT, Firenze VI-Verona GB. Massimo 4 a squadra; proposta con probabilita', dopo un no 90 giorni. Effetti: coro insieme (morale), rivalita' ferma, sconfitta meno pesante, amichevole sempre accettata con +25% d'incasso, 5% in meno sul mercato. Vale anche nelle carriere gia' iniziate. Schermata: Dirigenza > Tifoserie > Gemellaggi.
- **Amichevoli dal vivo**: `giocaAmichevoleLive` / `chiudiAmichevole`. Prima si potevano solo simulare. Nella schermata Amichevoli: pulsante Gioca, "Sfida le All Star", "Festa con ...".
- **Provato**: banco 846 test (fallisce solo quello noto), 34 test traduzioni, provini 3D di tutte le foto e degli allenatori; su emulatore Android 14 una carriera vera: gemellaggi proposti, accettati, rifiutati, sciolti; amichevole con Venezia e con All Star giocate dal vivo e salvate; schermate a pagine sfogliate, trascinamento dei giocatori in Tattica senza cambiare pagina.
- **NON provato**: telefono; la partita di campionato contro una gemellata (coro, umore); lo sconto sul mercato; foto e allenatori in 83Kfake nell'app; pagine col telefono steso e col controller; Societa', Centro Pro e Stadio a pagine (compilano, non viste).
- **Unendo `feat/atleta`**: `pose.bin`, `pose.json`, `Scena83K.MOSSE` e `partita.js` sono cambiati qui. Rilanciare `pose_foto.py` dopo l'unione e riguardare le foto.
- `feat/prova-pagine`: ramo temporaneo di prova, non unire.
- **Decisioni aperte**: 1) si' ai modelli di `feat/atleta`; 2) i quattro gemellaggi scelti da Claude vanno bene?; 3) quali altre schermate mettere a pagine.

## COMANDO PER RIPARTIRE (26/12 pomeriggio, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "Modelli rifatti" e "0.9.191". Chiedi il si' di Marco sull'immagine `strumenti/anteprime/modelli_atleta.jpg` (ramo `feat/atleta`) e l'esito della prova sul telefono della 0.9.191. Dopo il si': portare i modelli nell'app (elenco "Manca"). Serve Opus.

## Modelli rifatti (26/12, Opus): NELL'APP dalla 0.9.193 (il ramo `feat/atleta` non serve piu')
- **Marco ha bocciato i modelli di `feat/modelli`**: giocatori "assemblati", MakeHuman usato male, cane con pose impossibili. Aveva ragione: di MakeHuman c'era solo la testa. Quel ramo non va unito.
- **Giocatori**: corpo intero MakeHuman, otto volti inventati, divisa ritagliata dal corpo e simulata come stoffa, girocollo, capelli a strati, pelle nuova. Circa 50-60 mila triangoli a giocatore (prima 44 mila).
- **Biagio**: aggiunto il polso, ginocchio e garretto si piegano insieme, tutte le pose rifatte, limiti degli angoli controllati da `cane2.py`.
- Tutto in `strumenti/partita_3d/atleta/` (vedi LEGGIMI.md).
- **Provato**: solo immagini al banco e angoli di Biagio.
- **Manca, dopo il si'**: portiere (guanti), Mister, arbitro; applauso e compenetrazioni con le mani nuove; piedi che strisciano; fluidita' e peso (versioni leggere da lontano); `scena.js`; retroHD di Biagio; versione, guida, traduzioni, banco, release.
- **Difetti noti**: sponsor poco leggibile da lontano, capelli lunghi da rifinire dietro l'orecchio.

## COMANDO PER RIPARTIRE (26/12 mattina, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "0.9.191" e "Decisioni di Marco" nella 0.9.190. E' su `main` e `feat/psicologo`. Chiedi l'esito della prova sul telefono (elenchi "NON provato" di 0.9.191 e 0.9.190) e il si' sull'immagine dei modelli nuovi (Biagio, volti, divise), se non c'e' ancora. Poi corpi e divise, poi rigori, parate e punizioni nel campo 3D: serve Opus. In alternativa blocco 2 della tattica, basta Sonnet.

## 0.9.191 / 200 (26/12, Opus): niente piu' pattinate, applauso, Biagio, cento battute
- **Richiesta di Marco**: mani degli allenatori una dentro l'altra, giocatori che pattinano, fisica e grafica, Biagio (movenze e modello), 100 frasi nuove.
- **Pattinata**: la vecchia misura provava solo corse a velocita' costante e non la vedeva. Misura nuova su un'azione intera: `strisce/dumppar.sh` + `pattina.py`. Fotogrammi con un piede che striscia oltre 0,5 m/s: da 33% a circa 6%; media da 1,28 a 0,15 m/s. Cause e rimedi:
  - `engine/Passo.kt` (+test): spinta, frenata e curve umane, niente ritocchi di pochi centimetri. Prima da 0 a 10 m/s in due decimi. Usato in `ui/Manga.kt` per la corsa libera; scontri, cadute e tiro hanno i tempi di prima.
  - `partita.js`, `piedi`: appoggio deciso dal ciclo del passo (`andatura`), punta compresa; se il piede deve spostarsi si alza; il bacino scende se la gamba non ci arriva. Gira DOPO `corpi`.
  - Passaggi, stop e proteste in corsa (`IN_CORSA`): le gambe continuano a correre, il gesto lo fanno busto e gamba che calcia.
  - Posizioni mandate al decimo di centimetro (`Scena83K.fine`): col centimetro intero il passo tremava.
- **Applauso** (`difesa.py`, `APPLAUSO`): prima le mani erano sempre 2 cm una dentro l'altra e non si aprivano. Ora i palmi si toccano senza attraversarsi (`strisce/manimesh.py`). Chiave nuova `posaS/posaD` in `scheletro.py`: verso di dita e palmo.
- **Biagio** (`cane.py`, `cagnolino` in `partita.js`): trotto e galoppo nuovi, ciclo legato ai metri, orecchie, testa e coda a molla, sbatte gli occhi. Provini: `strisce/canecorre.py`, `can.py`. In retroHD le figure sono ancora quelle vecchie.
- **100 battute** IT/EN: `engine/BiagioBattuteNuove.kt`. Escono per prime.
- **Provato**: banco 837 test (fallisce solo quello noto), 34 test traduzioni, provini di corsa, ingresso, rovesciata, azione giocata.
- **Pubblicata**: build e release verdi il 26/12.
- **Modelli nuovi: IN ATTESA DEL SI' DI MARCO**, ramo `feat/modelli` (unire in `main` solo dopo). Foglio mostrato a Marco: `strumenti/anteprime/modelli_prima_dopo.jpg` nel ramo. Volto (naso, bocca, mascella), cinque capigliature rifatte, testa piu' grande del 6%, colletto a V vero, meno grinze su maglia e pantaloncini, Biagio con testa piu' grande, muso corto, occhi grandi, pompon. Dopo il si': alzare la versione, guida, banco, poi rifare le figure retroHD di Biagio e il ritratto (`biagio_figure.py`, circa 25 minuti; `ritratto.py`).
- **NON provato**: telefono; la corsa nuova dentro una partita vera (nel banco la palla e' simulata), soprattutto chi riceve i passaggi e chi pressa; fluidita'.

## COMANDO PER RIPARTIRE (26/12 notte, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "0.9.190" (anche "Decisioni di Marco"). E' su `main` e `feat/psicologo`, pubblicata. Chiedi prima l'esito della prova sul telefono (elenco "NON provato"). Ordine dei lavori: 1) volti e capelli, 2) corpi e divise, 3) rigori, parate e punizioni giocabili nel campo 3D. Per questi serve Opus. In alternativa il blocco 2 della tattica (anteprima `strumenti/anteprime/crea_tattica.png` gia' approvata), basta Sonnet.

**Norma di Marco (26/12): a fine lavoro la repo va sempre aggiornata, report.md compreso, cosi' si riparte da un'altra chat.**

## 0.9.190 / 199 (26/12 notte, Opus, in autonomia): infortuni, pausa, telefono steso, contatti, grafica, stelle e allenatori
- **Infortunio dei tuoi**: mai piu' cambio automatico. `engine/InfortunioLive.kt` (gravita', chi puo' restare, peggioramento), `LiveMatch.infortunioInAttesa` / `risolviInfortunio`, `ui/InfortunioDialog.kt`. In Cambi e' segnato col bordo colorato. Il referto vale anche a fine partita (`MatchReport.referti`). Acceso solo dal vivo (`infortuniAScelta`); simulazioni e squadre del computer come prima.
- **Consiglio di cambio**: non propone piu' chi ha il 98% di energia (soglia 85), prima gli infortunati.
- **Pausa vera**: `ui/PausaVera.kt`. Fermi giocatori, palla, pubblico; il 3D non disegna (`K83.pausa`), la telecamera si puo' cambiare. Bug collegato: dopo 7 secondi di pausa il gol si leggeva in anticipo.
- **Telefono steso**: `ui/SchermoBasso.kt` (`AdattaSchermo` rimpicciolisce tutto fino al 20%, `schermoBasso()`). Intestazione su una riga, in partita sparisce col menu; comandi in una fila; formazione col campo sdraiato (`campoSteso`).
- **Contatti** (`partita.js`): `corpi` (i corpi veri non si attraversano, in tutte le scene, intro compresa), `mani` (mano addosso all'avversario vicino), `palmi`, `tocco` (la scarpa arriva sul pallone e non ci entra). Palla ai piedi da fermo a 40 cm invece di 30.
- **Grafica**: due fari alle spalle, pelle e occhi, pieghe della stoffa, nitidezza finale; nelle scene ravvicinate fili d'erba veri e sfondo sfocato (`ravv`).
- **Risoluzione**: bug, un attimo di lentezza al caricamento la abbassava per sempre (le foto di Marco: 648p a 60 fps). Ora `K83.regola` scende dopo due misure lente e poi risale. Tetto 540/760/1000.
- **Batteria**: 60 immagini al secondo anche sugli schermi a 120 Hz (`PASSO_NS`, `Schermo60`), niente conti fini per chi e' fuori inquadratura.
- **Comandi dell'azione giocata**: leva a 36 m/s2 (era 26), giro piu' rapido.
- **Scene nuove** dopo ingresso e foto: `ui/ScenePresentazione.kt`, `PrimaDelFischio` in `engine/Intro83K.kt`. Le stelle a confronto, poi i due allenatori alla panchina: ultime 5 di campionato, posizione, fama (`LiveInfo.pre.casa/ospiti`).
- **Detto a Marco**: il livello di FC Mobile (volti scansionati, motion capture) non e' raggiungibile qui; ci si avvicina a passi. Limite piu' visibile: volti e corpi (`corpo.py`, `testa_mh.py`).
- **Provato**: banco 833 test (fallisce solo quello noto), 34 test traduzioni, compenetrazioni misurate a zero in 10 scene (`compen.py`), provini dei contatti e delle scene, schermate vere su emulatore Android 14 (`strumenti/prova_schermate`): formazioni, campo sdraiato con le carte, partita 2D, infortunio, menu iniziale, stelle anche in 83Kfake. Build e release verdi il 26/12.
- **NON provato, da chiedere a Marco**: fps e righe sul telefono (si leggono in alto in partita), calore e batteria; pausa in 83Kfake; infortunio in una partita vera; le schermate della carriera col telefono steso (Rosa, Mercato, Tattica...); la finestra Cambi col giocatore infortunato; allenatori in 83Kfake nell'app; comandi col dito e col controller.
- **Decisioni di Marco (26/12 ore 03:09)**:
  1. Grafica: PRIMA volti e capelli, POI corpi e divise. Serve Opus. Prima un'immagine da approvare, poi si mette nell'app. File: `testa_mh.py`, `corpo.py`, `liscia.py`, shader `FS_G` in `motore.js`; provini con `strisce/primo.py`.
  2. Rigori, parate e punizioni nel campo 3D: SI', ma solo se lui sceglie di giocarli (restano i pulsanti Entra, Parate, Piazzati; spenti = come adesso). Stesso campo e stessi comandi di `ui/AzioneGiocabile.kt`. Serve Opus.
  3. Rami di prova da cancellare: piu' avanti, li cancella lui. Non richiederlo a ogni chat.

## COMANDO PER RIPARTIRE (25/12 notte, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "0.9.189", "0.9.188" e "Tattica: blocchi che mancano". E' su `main` e `feat/psicologo`, pubblicata se la release e' verde. Chiedi prima l'esito della prova sul telefono (controller, corsa, portiere, azione giocata da lui). Poi il blocco 2 della tattica: anteprima `strumenti/anteprime/crea_tattica.png` gia' approvata, basta Sonnet. Per il gameplay serve Opus.

## 0.9.189 / 198 (25/12 notte, Opus): controller
- **Richiesta di Marco**: controller Luna e Xbox, guida ai comandi, tasti modificabili, di partenza quelli di FC 27 su Xbox (schema Classic, controllato su due guide).
- `engine/Comandi.kt`: azioni, combinazioni, scambio dei doppioni, salvataggio (`comandi_pad` nelle preferenze). `ui/Controller.kt`: tasti, grilletti (tasto o leva), leve, ascolto; `Controller.Finestra` serve nei Dialog, che ricevono da soli i comandi.
- Schermata nuova **Comandi** (Gioco): collegamento, prova tasti, modifica, ripristino.
- `Giocata.azione`: cross, passaggio teso, filtrante alto, tiro a giro, pallonetto, protezione, scatto controllato, inserimento; in difesa contieni, temporeggia, raddoppio, contrasto deciso, uscita del portiere, cambio con la leva destra.
- Menu: croce o leva, A sceglie, B indietro; bordo giallo sulla voce scelta (`BordoController`). In partita Menu = pausa, Vista = telecamera.
- Provato: test del motore e traduzioni, build. NON provato: nessun controller vero; menu col controller; scritte sui rigori, parate e punizioni (finestre a scelta).
- Non ci sono: mosse di abilita' sulla leva destra, tattiche sulla croce.

## 0.9.188 / 197 (25/12 notte, Opus): gameplay
- **Richiesta di Marco**: gameplay come FC 27. Detto a Marco che quel livello pieno non e' raggiungibile (niente motion capture); ci si avvicina a passi.
- **Corsa** (`partita.js`): le gambe seguono la direzione vera, il busto resta girato verso il gioco (`e.gy`, `torci`); prima chi correva guardando la palla strisciava fino a 10 m/s, ora circa 0,5. Stacco da terra da 15 a 6 cm (`basso`). Misura: `strumenti/partita_3d/prova_corsa.py`.
- **Portiere**: stava fino a 9 m dal centro della porta e poi volava. Ora sta fra palla e porta (`Cervello`), il tuffo ha una velocita' da uomo (`Portieri.slancio`) e la parata finisce dove arriva davvero (`Portieri.raggiungibile`).
- **Azione giocata da lui**: riscritta. `engine/Giocata.kt` (22 uomini in metri, leva pronta in un quarto di secondo, passaggi, filtranti, tiro caricato, contrasti) e `ui/AzioneGiocabile.kt` (stesso campo della partita: stile, telecamera, divise, stadio; leva libera, quattro tasti). La probabilita' di gol di partenza resta quella del motore.
- Provini: `strumenti/partita_3d/strisce/giocata.sh`.
- Provato: test del motore, misure della corsa, fotogrammi dell'azione. NON provato: telefono, comandi col dito, fluidita', camera "Dietro".
- Rigore, parata e punizione giocabili sono ancora finestre a scelta: da portare nel campo 3D se Marco vuole.

## 0.9.187 / 196 (25/12 sera, Opus): tre scelte di Marco
- **Icone a 15 anni** (`Icone.ETA`), valore = massimo meno 23 circa. Chi e' gia' arrivato con la 0.9.186 (16-18 anni) resta com'e'.
- **Gol da centrocampo**: raro (`Conclusioni.RARO`, un gol su 50 su azione, solo partita dal vivo), 46-54 metri, solo col portiere fuori dai pali. Tipo `DA_CENTROCAMPO` in `TipoGol`; il portiere sta 17 m avanti (`fuoriDaiPali` in `Manga.kt`), corre indietro e si dispera (`Portieri.scavalcato`). SE e' gol lo decide sempre il motore.
- **Moduli nuovi alle squadre del computer**: una su sei li usa di solito (`schemaAbituale`), le altre ogni tanto (`schemaInPartita`, ora fra tutti i moduli).
- Provato: banco 820 test (fallisce solo quello noto), 34 test traduzioni. NON provato: telefono; la scena del gol da centrocampo.
- Decisioni aperte: nessuna.

## 0.9.186 / 195 (25/12 pomeriggio, Opus): tiri, portiere, arbitro, icone, moduli
- **Tiri da centrocampo** (foto di Marco). Tre cause: distanza a caso fino a 37 m; "da fuori" e "a giro" partivano dall'ultimo passaggio, anche a meta' campo; le punizioni si battevano 19 m piu' indietro. Ora `engine/Conclusioni.kt`: massimo 29 m, quasi due tiri su tre in area, almeno due passaggi, ultimo passaggio a 5-10 m dal tiro. In `Manga.kt` se la palla e' ancora lontana si gioca un altro passaggio. SE e' gol lo decide sempre il motore.
- **Portiere che dormiva**: si buttava appena partiva la palla. Ora `Portieri.parte` / `attende`: guardia, passetti di lato, tuffo all'ultimo. Da vicino non cambia.
- **Guantoni** in 83Kfake: `tipo` 3 in `Scena83K.Aspetto`, `uGuanti` in `motore.js`, tre colori. In retroHD c'erano gia'.
- **Arbitro che zoppicava**: il bacino cadeva di 8 cm a ogni passo, in tutta la mossa `cammina`. Rifatta in `pose_app.py` (`cammina`, ciclo 1,36 m come `CICLO` in `partita.js`). Vale per tutti quelli che camminano.
- **100 icone da giovani** (richiesta di Marco): `engine/Icone.kt`. Nomi storpiati, nazionalita', ruolo, piede, punti forti; il valore da campione diventa il potenziale; 16-18 anni, squadre a caso. Carriera nuova: tutte subito. Carriera gia' iniziata: 10 a ogni fine stagione (`arrivanoIcone`, chiamata da `tifoSquadreFineStagione`). Chiave di stato `icone`. Segno "★ Icona" nella scheda. Volti generati, mai veri. Chi usa un database predefinito personale le riceve 10 a stagione.
- **Moduli nuovi** (Marco: tutti): 4-4-2 diamante, 4-2-2-2, 4-3-2-1, 5-2-1-2, in fondo a `Formation`. Le squadre del computer non li usano ancora.
- Strumenti: `dump.sh` trova da solo Gradle; scene nuove `lontano` e `lontano_gol` in `strisce.py`.
- Provato: banco 818 test (fallisce solo quello noto), 34 test traduzioni, fotogrammi di camminata, guantoni e tuffi da lontano.
- NON provato: telefono; tiri e portiere dentro una partita vera; icone dentro una carriera vera; moduli nuovi nelle schermate.
- Rami di prova da cancellare: Marco ha detto si', ma dalla sessione GitHub rifiuta (errore 403). Li cancella lui da GitHub, pagina Branches: `feat/prova-tattica`, `feat/prova-schermate`, `feat/diagnosi`.
- Decisioni prese da Marco (25/12): anteprima approvata, gol da lontanissimo si', moduli nuovi al computer si' (vedi 0.9.187).

## COMANDO PER RIPARTIRE (25/12 ore 12, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "0.9.185" e "Tattica: blocchi che mancano". Marco ha detto si' alla pubblicazione (25/12 ore 12:04): e' su `main` e `feat/psicologo`, pubblicata se la release e' verde. Chiedi l'esito della prova sul telefono, poi proponi il blocco 2. Chiedi prima di modificare.

## 0.9.185 / 194 (25/12, Opus): i giocatori seguono la tattica del mister
- **Regola di Marco**: in campo i giocatori devono cercare di seguire la tattica del mister.
- **Compiti in campo**: `engine/MovimentiRuolo.kt`. Ogni compito (60) ha il suo movimento con e senza palla; prima dava solo il +3%. Senza compito vale quello previsto dallo stile (`daStile`), anche per gli avversari. Lo applica `Interpretazione.applica`; quanto lo seguono dipende dal `grado`.
- **Istruzioni al singolo** visibili: sortite, posizione, pressing nei movimenti; dribbling e passaggi in `Interpretazione.scelta`.
- **Marcatura a uomo** vera: `MovimentiRuolo.marcaAUomo`, chiamata DOPO `Comportamenti.applica` (prima veniva annullata).
- **Compiti nuovi**: terzino di spinta, terzino a tutta fascia, esterno di centrocampo. FD, FS, AD, AS ora hanno compiti (prima nessuno).
- **Titolari fuori ruolo** (Parker in difesa, Santini in panchina): `Lineup.cambiProposti`. Dopo un cambio di stile o modulo il gioco CHIEDE (`DomandaCambi`); senza si' non cambia nessuno (scelta di Marco). Corretto anche `Lineup.perRuoli`: con un reparto scoperto faceva scalare tutti.
- **Tattica**: frecce sul campo (gialle con la palla, celesti senza) e riquadro "Come si muovono". **Lavagna**: usa lo stesso calcolo della partita, compreso lo stile.
- **Fine partita**: "Chi ha seguito la tattica" (`LiveMatch.tatticaSeguita`; le giocate viste dal vivo si contano in `giocate`).
- Banco di prova: trova da solo la versione di Gradle.
- Provato: banco (fallisce solo il test noto), 34 test traduzioni, schermate Tattica, domanda e Lavagna su Android 14 in emulatore.
- NON provato: telefono; i movimenti dentro una partita vera; il riquadro di fine partita; il "si'" dentro una carriera vera.
- `feat/prova-tattica` e `feat/prova-schermate`: rami temporanei di prova, mai unirli, si possono cancellare.

### Tattica: blocchi che mancano (piano visto con Marco il 25/12, riferimento FM27)
2. Crea tattica guidata: stile da proattivo a reattivo, poi modulo con difesa a 3, 4 o 5, stelle sui consigliati, mini campo, motivi dalla rosa. Moduli nuovi FATTI nella 0.9.186. Anteprima di 3 schermate fatta (`strumenti/anteprime/crea_tattica.png`), APPROVATA da Marco: ora si scrive la schermata. Sonnet.
3. Modulo diverso con e senza palla, sette mentalita', istruzioni mancanti (pazienza, tiri da fuori, cross, dribbling, sovrapposizioni, ricezione, trappola di pressing, difesa sui cross). Opus.
4. Tattica a schede (Formazione, Disposizione, Difesa, Attacco, Calci piazzati, Capitano), Rapporto squadra (pro e contro, undici suggerito, rosa, statistiche, dinamiche), record del club. Sonnet.

## COMANDO PER RIPARTIRE (24/12 sera, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "0.9.184". Marco ha detto si' alla pubblicazione (24/12 ore 18:06): e' su `main` e `feat/psicologo`, pubblicata se la release e' verde. Chiedi l'esito della prova sul telefono. Chiedi prima di modificare.

## 0.9.184 / 193 (24/12 sera, Opus): tattica in campo, carte, foto di squadra
- **Arbitro**: camminava piano e la direzione non si aggiornava (restava girato a destra). Ora `verso` e' fisso quando porta la palla (`Campo83K`). Presa rifatta: gomito in fuori, dita sotto il pallone (`inMano`, `braccio` con polo e dita in `partita.js`).
- **Mister sul titolo**: `Intro83K.mister`, quasi sempre calmo, ogni tanto un gesto, mai lo stesso due volte di fila.
- **Foto di squadra**: prima fila abbracciata (`foto_giu`, `foto_giuS`, `foto_giuD` in `pose_foto.py`), inquadratura che prende tutti e undici.
- **Foto, seconda versione** (Marco: "sembrano monchi"): braccia visibili, mano sulla spalla del vicino (`ditaS` in `scheletro.py`: verso delle dita), dietro braccia lungo i fianchi.
- **Menu laterale per temi**: `ui/MenuTemi.kt` (enum `Tema`): Squadra, Partite, Mercato e giovani, Staff, Club, Notizie, Gioco. Un tema aperto alla volta, voci in ordine alfabetico, ricorda l'ultimo. Una schermata nuova va messa in un tema (test `MenuTemiTest`).
- **Formazioni a carte**: `ui/CarteFormazione.kt`, casa e poi ospiti. Disegno nostro: niente marchi, niente volti veri.
- **Tattica in campo**: `engine/Interpretazione.kt`. `idee` (cosa vuole il mister), `grado` (bravura 50%, intesa 35%, posto e complessita'), `applica` (posizioni), `scelta` (giocata nel gioco continuo), `effetto` (+-2% sul risultato, neutro nelle amichevoli). `LiveMatch.percorso` segue lo stile anche nelle azioni da tiro. Vale per le due squadre.
- Tattica: "Interpretazione %" al posto di "Efficacia" e di "Adatto alla rosa" (che dava 100 a tutti con una rosa forte). `idoneita` resta nel motore.
- Provato: banco (fallisce solo il test noto), 34 test traduzioni, provini 3D, schermate delle carte su Android 14 in emulatore.
- NON provato: telefono; la tattica dentro una partita vera; foto e carte in orizzontale.
- `feat/prova-schermate` e' un ramo temporaneo con una schermata di prova: mai unirlo, si puo' cancellare.
- Decisioni aperte: nessuna.

## COMANDO PER RIPARTIRE (24/12 pomeriggio, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "0.9.183". Marco ha detto si' alla pubblicazione (24/12 ore 16:29): e' su `main` e `feat/psicologo`, pubblicata se la release e' verde. Chiedi l'esito della prova sul telefono. Chiedi prima di modificare.

## 0.9.183 / 192 (24/12 pomeriggio, Opus): animazioni, soccorsi, effetti, Testoni, Biagio
- **Barella e medici**: in 83Kfake la barella non esisteva e i medici attraversavano il campo in 2,6 secondi. Ora tempi secondo la distanza (`engine/Soccorsi.kt`), barella vera (`lettiga` in `partita.js`), ferito con la sua maglia e la sua faccia.
- **Portiere**: tuffo sempre lungo la linea, palla fra le mani, niente tuffo sui tiri larghi (`engine/Portieri.kt`).
- **Continuita'**: pose fuse fra loro, gamba che si carica prima del tocco, rovesciata con rincorsa e sguardo sulla palla, braccia rilassate, maniche rifatte (`manica.py`).
- **Intro**: la palla la porta l'arbitro; pose del titolo rifatte.
- **Voce della telecronaca tolta** (`CommentoVocale` cancellato). Resta quella scritta, una frase per azione. La voce dell'intro retroHD ("Androcalcio!") c'e' ancora.
- **Effetti speciali**: 41, solo visivi, due stili (`engine/EffettiSpeciali.kt`, `ui/components/EffettiVista.kt`). Opzione accesa di partenza.
- **Modalita' Testoni**: teste giganti e 11 assurdita'. Opzione spenta di partenza.
- **Biagio**: 201 battute IT/EN (`engine/BiagioBattute.kt`), un tocco ne dice un'altra; anche nel menu iniziale.
- **Salti della palla**: al fischio di un fallo la palla saltava fino a 4 m in un fotogramma. Corretto in `Manga.kt`. 14 prove di fila senza salti.
- **Ex in campo** (scelta B di Marco): `engine/ExInCampo.kt`, chiave di stato `ex_rosa` (presenze e gol di chi gioca con te; la prima volta si riempie da `player_stats`). Minimo 5 partite; da 60 applausi; ai rivali fischi. Si vede in Avversario, formazioni, telecronaca scritta, giornale, posta. Umore tifosi +-1, il motore della partita non cambia. Agganci nel ViewModel: `memoriaEx`, `exContro`, `conEx`.
- Avvio 83Kfake: gli effetti si preparano dopo lo stadio; attesa massima 35 secondi (era 20).
- Provato: banco 797 test (fallisce solo quello noto), 34 test traduzioni (`banco_prova/test_ui.sh`, nuovo), strisce di fotogrammi.
- NON provato: telefono; fluidita' degli effetti; retroHD solo nei provini.
- NON provato: gli ex dentro una carriera vera (solo test).
- Deciso da Marco (24/12): pubblicare; idea B; la voce dell'intro retroHD resta. Idee non scelte: A promesse ai giocatori, C album della stagione. Decisioni aperte: nessuna.

## COMANDO PER RIPARTIRE (24/12 ore 13:30, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "0.9.182". Marco ha detto si' alla pubblicazione (24/12 ore 14:11): e' su `main` e `feat/psicologo`, pubblicata se la release e' verde. Chiedi a Marco l'esito della prova sul telefono. Chiedi prima di modificare. Con Opus per la grafica 3D.

## 0.9.182 / 191 (24/12, Opus): intro 83Kfake, piedi piantati, foto, premio
- **Stile unico**: 83Kfake e' lo stile di partenza (chi ha scelto in Opzioni tiene la sua scelta). Intro, titolo, scenetta di Biagio, ingresso in campo e festa scudetto seguono lo stile. Intro 83Kfake dal vivo: copione in `engine/Intro83K.kt`, disegno in `ui/Intro83KScena.kt`, musica in `intro_*_audio.m4a`. In retroHD resta il filmato pixel art, fermo sul suo titolo.
- **Rettangoli volanti**: erano le panchine, disegnate con la rotazione della palla (`partita.js`). Corretto.
- **Giocatori che galleggiavano**: il ciclo del passo copriva meno metri di quelli fatti in campo. Ora l'andatura la decide `partita.js` coi metri veri (`CICLO`), e il piede d'appoggio resta piantato (`piedi`, `gamba`). Prova: `strumenti/partita_3d/prova_passi.py`. `Vivacita` rallentata a un passo d'uomo.
- **Contatti**: `engine/Corpi.kt` sposta chi si sovrappone (due stili); busto che si piega in scatto, frenata e urto (`piega`, `urti`). Il motore della partita non cambia.
- **Biagio**: mai in partita. Il guardalinee non gli finisce piu' addosso, la pallina sta nel muso o rimbalza dalla mano (`bocca`, `palleggio`).
- **Stadio gia' pronto**: `Officina83K` tiene da parte il motore e lo riusa; disegna solo la scena davanti.
- **Nuovo**: foto di squadra prima del fischio e migliore in campo a fine partita (`ui/Scene83K.kt`, `engine/Migliore.kt`, pose in `strumenti/partita_3d/pose_foto.py`).
- Provato: banco 790 test (fallisce solo quello noto), build GitHub verde, Android 14 in emulatore (vedi sotto), memoria costante.
- ATTENZIONE emulatore: con la grafica `swiftshader` l'emulatore si chiude da solo durante l'intro (4 volte su 5, anche con 4 GB; nessun errore dell'app ne' del sistema). Con `lavapipe` regge, ma e' troppo lento per vedere tutta l'intro (una sola prova con swiftshader e' arrivata al menu). Causa NON trovata. Salvagente: se l'app si chiude di colpo durante l'intro, l'avvio dopo usa quella retroHD (`intro_83k_aperta` in `IntroScena.kt`). Se sul telefono si blocca, partire da qui.
- NON provato: telefono; foto, premio, ingresso e contatti dentro una partita vera (visti solo nei provini).
- Non fatto: azione giocabile e scene di allenamento restano retroHD; foto di squadra solo in 83Kfake.
- Il ramo `feat/diagnosi` e' una prova temporanea: si puo' cancellare da GitHub.
- Deciso da Marco (24/12): gol subito, attacco fino a +-9% per 12 minuti: va bene cosi'. Decisioni aperte: nessuna.

## COMANDO PER RIPARTIRE (24/12 ore 12, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "0.9.181". E' pubblicata se la build e' verde. Chiedi a Marco l'esito della prova sul telefono. Con Opus per la grafica 3D. Chiedi prima di modificare.

## 0.9.181 / 190 e 0.9.180 / 189 (24/12 mattina, Sonnet)
- 0.9.180: unito 4bf5233 (rinvio del portiere, campo 3D che non si ricarica, Biagio non attraversa le persone). `main` e `feat/psicologo` di nuovo allineati.
- 0.9.181: teste 83Kfake dal modello base MakeHuman CC0 (`strumenti/partita_3d/testa_mh.py`), piegate sulle misure di prima: capelli, occhi, bocca e barba restano al posto. Corpo, braccia e gambe sono quelli di prima.
- Provato sul banco (volti, partita, avvio). NON provato sul telefono: aspetto delle teste, fluidita'.
- Da valutare: bocca un po' a punta vista da vicino; attaccatura dei capelli netta.
- Decisioni aperte: gol subito (attacco fino a +-9%, difesa +-6%, per 12 minuti) va bene?

## COMANDO PER RIPARTIRE (24/12 ore 04, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "0.9.179". E' pubblicata (build verdi). Chiedi a Marco l'esito della prova sul telefono e se unire il commit 4bf5233. Con Opus per la grafica 3D. Chiedi prima di modificare.

## 0.9.179 / 188 (24/12 notte, Sonnet, in autonomia)
- 83Kfake: volti diversi, capelli lisciati (`strumenti/partita_3d/liscia.py`), maglie con colletto; Mister con pancia, baffoni e tuta con riga rossa; panchine coperte con riserve sedute (posa `panchina`).
- Biagio: occhi piu' aperti e lingua tonda (83Kfake, figure retroHD, ritratto).
- Intro nuova in video (`res/raw/intro_gol.mp4`, `intro_fuori.mp4`, 640x360, circa 4 MB l'uno). Un tocco salta al titolo; se il video non parte resta l'intro di prima.
- Guai e consigli di Biagio in inglese (`TraduzioniEnRev24.kt`, test `TraduzioniBiagioTest`).
- retroHD: i fotografi oltre la porta non si disegnano piu' sopra la porta.
- MakeHuman: controllato, NON inserito. Modello base e forme CC0 (liberi); programma AGPL (mai nell'app); peso stimato 1-3 MB. Cambiare il corpo vuol dire rifare volti, pesi e pose: prima un'immagine da approvare.
- Provato sul banco: 779 test (fallisce solo quello noto), immagini 83Kfake, fotogrammi dei video. NON provato: tutto sul telefono; video e fotografi si vedono solo li'.
- ATTENZIONE: `feat/psicologo` ha il commit 4bf5233 (24/12 02:49, altra sessione: rinvio del portiere, campo 3D che non si ricarica, Biagio non attraversa le persone). NON e' su `main` ne' nella 0.9.179, e i due rami non sono piu' allineati. Unirlo solo col si' di Marco.
- Decisioni aperte: gol subito +-9% va bene? MakeHuman: faccio l'immagine di prova?

## COMANDO PER RIPARTIRE (24/12 ore 02, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "0.9.178". E' pubblicata, su `main`. Chiedi a Marco l'esito della prova sul telefono. Con Opus per la grafica 3D. Chiedi prima di modificare.

## 0.9.178 / 187 (24/12 notte, Sonnet): pubblicata
- Marco (01:41): scenetta a ogni avvio, migliorata e con tasto Salta; poi le cose non fatte; pubblicare.
- Giravolte: `Animazioni.kt`, velocita' mediata, due soglie, rotazione limitata (test `GiravolteTest`). Causa dedotta dal codice.
- Giocatori fermi: `engine/Vivacita.kt`, chi e' lontano dalla palla si muove. Causa NON riprodotta: da verificare.
- Replay nello stile scelto (anche 83Kfake) e aspetta il caricamento; portiere retroHD non piu' spezzato di lato; lettera A dei cartelloni; telecronaca sopra i nomi; "Pressione alta"; fumetti delle scenette in inglese; tasto SALTA.
- Provato: banco (779 test, fallisce solo quello noto), build verdi. NON provato sul telefono: tutto.
- NON fatto: grafica 83Kfake (volti, capelli, maglie: prima un'immagine da approvare); figura di Biagio (idem); Mister; intro nuova (serve il si' sul video); guai e consigli di Biagio in inglese; panchine 83Kfake; MakeHuman; fotografi sopra la porta in retroHD.
- Decisioni aperte: gol subito +-9% va bene?

## COMANDO PER RIPARTIRE (24/12, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "0.9.177" e "0.9.176". Stanno sul ramo `feat/83k-avvio`: controlla se sono gia' su `main`; si pubblicano solo col si' di Marco. Chiedi a Marco: 83Kfake parte? quanti fps? la palla e' naturale? Chiedi prima di pubblicare.

## 0.9.177 / 186 (23/12 notte, Opus): palla libera
- `engine/PallaVera.kt` (+test): palla in metri con peso, aria, giro, attrito (striscia e poi rotola), rimbalzi, rete, cartelloni, vento. `Lancio`: tempi, mira, errore del passaggio (qualita' `qu`), incontro, altezze dei tiri.
- Prima la palla seguiva una formula e inseguiva il ricevitore. Ora parte e basta: chi riceve corre dove gliela danno, poi dove passera' davvero (`PallonePista.avanzaVera`). Vale nei due stili 3D e nel 2D (stessa palla).
- Tiri: arrivano ad altezze diverse; la rete li ferma, i tiri fuori rotolano fino ai cartelloni, le respinte del portiere sono palla vera. Punizioni, pallonetti e cucchiai hanno il tempo di salire e scendere. Angoli e cross arrivano all'altezza della testa o del piede.
- Chi segna e chi para lo decide sempre il motore: risultati invariati (test di taratura verdi).
- A x20 resta il tragitto semplice di `PallaFisica`.
- Conduzione: tolti gli scatti (la palla si ribaltava quando chi la prendeva correva al contrario); ora e' uguale a 60 e 120 Hz.
- Prova nuova: `strumenti/banco_prova/palla/fai.sh` fa girare il codice vero con 22 giocatori. Esito: 2081 azioni, zero blocchi, scatto peggiore 6 cm. LANCIARLA a ogni modifica di `PallonePista`.
- NON provato sul telefono: naturalezza, ritmo dei passaggi (un po' piu' lenti di prima, circa 12-23 m/s).
- Da valutare dopo la prova: precisione dei passaggi, forza dei rimbalzi, velocita'.

## 0.9.176 / 185 (23/12 sera, Opus): 83Kfake parte davvero
- **Causa** (foto di Marco): `K83` era un `const` in `partita.js` e non sta in `window`; il gioco chiedeva `window.K83` e riceveva sempre vuoto. Dopo 20 secondi tornava a retroHD. Quindi 83Kfake non è MAI partito sul telefono nelle 0.9.172-0.9.175, e le foto con qualità bassa sono retroHD. Ora `window.K83=K83`, la domanda è `Scena83K.DOMANDA`, test `ilMotoreRispondeAlGioco`.
- Tolto `??=` dai file del motore (WebView vecchie).
- La partita, l'orologio e la palla aspettano finché lo stadio carica (`StilePartita.prepara`); non a x20 e non in Simula partita.
- Opzioni: le sei difficoltà vanno a capo (prima Leggenda e Personalizzata uscivano dallo schermo e lasciavano un vuoto); barra a tacche larga tutta la riga.
- Difesa dallo schermo nero (`motore.js` `scendi`/`luce`): se la scheda grafica non regge il formato migliore, o se l'immagine esce nera, si passa a formati piu' semplici; solo alla fine si torna a retroHD col motivo in Opzioni. Registro Android: etichetta `K83`.
- Prove nuove: `strumenti/partita_3d/prova_avvio.py` (browser) e `.github/prova_83k.sh` (lavoro `prova-83k`, Android 14, schermate anche nel registro). Su Android 14 (emulatore) il motore parte e l'immagine si vede.
- **Secondo difetto, trovato con questa prova**: su Android l'immagine usciva nera senza errori. Si perdeva in `blitFramebuffer` (copia colore + profondita' da `ms` a `t1`). Ora si copia solo il colore, e c'e' un ultimo livello (4) che disegna diretto, senza copia e con bordi meno morbidi. `Motore.diagnosi()` scrive nel registro dove si perde l'immagine.
- Lezione: `prova_app.py` chiamava `K83` direttamente e non passava dalla strada del gioco. Usare sempre anche `prova_avvio.py`.
- Visti nelle foto, NON corretti: la telecronaca copre i nomi in basso nel campo 3D; "Pressione del Alessandria" (articoli in `CronacaViva`); in retroHD il portiere in tuffo usa ancora la figura vecchia.

## Lingue
- LIS: chiesta e poi TOLTA da Marco (23/12 23:05). Non riproporla. Nell'app non era stato aggiunto nulla.
- Inglese: la scelta con le bandiere c'e' gia' (`ui/Lingua.kt`). Restano da tradurre fumetti, guai e consigli di Biagio.

## Riferimenti grafici di Marco (23/12 21:25)
- Il video di prova di 83Kfake (tecnica, cross, rovesciata, rallentatori) e' la qualita' che si aspetta in partita. Mandate anche foto di EA FC Mobile e un video sulle novita' di FC 27.
- Spunti fattibili dal video: replay con angoli nuovi e per i rigori, proteste durante le ammonizioni, espressioni di delusione, scenette del Mister, piu' esultanze con scheda del marcatore, foto di squadra, premiazione con la coppa, fumogeni. Niente volti, marchi o stemmi veri.
- Unity: chiesto da Marco. Risposta: per ora no (app pesante, campo da rifare, non usabile da qui; volti e movimenti dipendono dai modelli). Se gli fps sono bassi valutare Filament.

## COMANDO PER RIPARTIRE (23/12 ore 20:30, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "0.9.175" e "0.9.174". Con Opus. Controlla che l'ultima build di `main` sia verde. Chiedi a Marco: prova sul telefono dei due stili (difensori, portieri, scenetta dopo il titolo, fps di 83Kfake), poi quale dei punti di "Manca" fare. Chiedi prima di pubblicare.

## 0.9.175 / 184 (23/12 sera, Opus): difensori, portieri, arbitri, reazioni al gol, leccata
- Marco ha detto "Correggi e poi pubblica tutto quello fatto": pubblicate insieme 0.9.172 (83Kfake), 0.9.174 e 0.9.175.
- **Difensori** (`engine/Difesa.kt`, `Contrasto`): pressano, coprono, affondano, scivolano, fanno muro, spallata, stacco di testa. Contano tecnica, entrate, aggressività, velocità. Prima, nelle azioni da tiro, `contrasti=false` li spegneva: ora `recita` (entrano, ma l'azione decisa dal motore va avanti).
- **Portieri** (`engine/Portieri.kt`): parata e riflessi scelgono tuffo, tuffo alto, una mano, riflesso, pugni o presa, e i tempi. Il movimento innaturale: era spostato due volte (posizione + posa), girava verso la corsa e si rialzava di scatto. Ora vola, cade sul fianco, si raccoglie e si rialza. Parata e Riflessi si leggono nella scheda. Il motore dei risultati usava già la bravura del portiere: non è cambiato.
- **Arbitri** (`Disciplina.ARBITRI`, 12 fissi): severità, fiato, dialogo, vantaggio, carattere. Corrono, lasciano il vantaggio, mostrano il cartellino.
- **Gol subito** (`engine/ReazioneGol.kt`): carattere, determinazione e morale scelgono la reazione. Per 12 minuti la squadra cambia: attacco fino a ±9%, difesa fino a ±6%. QUESTO TOCCA I RISULTATI, poco. Mister e vice spronano; pulsante/urlo `REAGITE`.
- **Scenette di Biagio** (`engine/Mani.kt`, `BiagioScenette`): la pallina sta nella mano vera e segue il braccio fino al lancio, in tutti e due gli stili.
- **Dopo intro e titolo** (`ui/ScenettaBiagio.kt`): scenetta a caso (mai la stessa due volte di fila), nello stile scelto in Opzioni (retroHD o 83Kfake), poi leccata allo schermo (`engine/Leccata.kt`, `leccata_hd.webp`, `leccata_px.webp`, fatte da `strumenti/partita_3d/leccata.py`, 2-3 minuti). Un tocco salta. La figura è sempre alta quanto lo schermo: col telefono dritto Biagio riempie tutto (prima il cappellino restava tagliato a metà schermo).
- 25 mosse nuove in `pose.bin` (`strumenti/partita_3d/difesa.py`). Video di prova: `film/film6.py`. Nel video il copione è del video, le mosse sono quelle dell'app.
- La foto vera di Biagio NON sta nel repository: si legge parte di un numero di telefono. Usata solo per la forma della lingua.
- Provato: test del motore, provini dei due stili, build. NON visto girare: `ScenettaBiagio`, cartellino in mano in 83Kfake. NON provato sul telefono: tutto.
- Release: il primo tentativo si è fermato perché il compilatore finiva la memoria (non un errore del codice). Ora `release.yml` fa test, debug e release uno alla volta. Stessi controlli di prima, chiavi comprese.
- Manca: Mister rifatto; intro nuova nell'app; fumetti in inglese; panchine complete in 83Kfake; MakeHuman.
- Decisioni aperte: effetto del gol subito (±9% va bene?); scenetta a ogni avvio o solo ogni tanto.

## COMANDO PER RIPARTIRE (23/12 ore 20, sostituito)
> Riparti dal ramo `feat/83k-gesti`: 0.9.174 da approvare (poi pubblicata dentro la 0.9.175).

## 0.9.174 / 183 (23/12 sera, Opus): articolazioni, dribbling, tecnica, trenta scenette di Biagio
- Il ramo contiene tutto feat/83kfake (0.9.172) e main (0.9.173). `feat/fisica-biagio` è superato.
- **Articolazioni** (`strumenti/partita_3d/articola.py`): i gesti sono tabelle di angoli con limiti umani; `rotture()` conta le pose impossibili (ora zero nelle mosse nuove). Prima mani e piedi erano trascinati come punti: da lì i calci innaturali.
- **Mosse dell'app rifatte** (`pose_app.py` -> `assets/k83/pose.bin`): camminata, corsa, corsetta (nuova), tiro, passaggio, al volo (nuova), testa, rovesciata, doppio passo (nuovo), veronica (nuova). Non rifatte: tuffo, scivolata, caduta, contrasto, spallata, controllo, petto, tacco, tuffo di testa, esultanze.
- **Tecnica** (`engine/Tecnica.kt`, +test): dribbling 40%, qualità 30%, passaggio 15%, finalizzare 15%. Da 62 in su finte nell'uno contro uno, da 80 anche la veronica (solo 83Kfake). Rovesciate, tacchi, pallonetti e simili pesano secondo la tecnica (`TipoGol`). Cambia ciò che si vede, non i risultati.
- **Biagio** (`engine/BiagioScenette.kt`, +test): 10 scenette col guinzaglio arancione e 20 con la pallina da tennis, fumetti, vestiti diversi. In tutti e due gli stili; in 83Kfake guinzaglio, cose e fumetto li disegna `partita.js`.
- 83Kfake: ombra di contatto sotto le scarpe (solo da 500 righe in su), due addetti alla sicurezza a bordo campo, tolto il lembo di pelle tra maglia e pantaloncini.
- **Solo nel video** (`strumenti/partita_3d/film`): palla libera con attrito e rimbalzi, rincorsa, inerzia, urti, sombrero, filtranti e lanci imprecisi. NON sono nel motore della partita (`Simulazione`): è il prossimo passo.
- Provato: test del motore, provini dei due stili. NON provato sul telefono: fluidità, fumetti, finte.
- Manca: fumetti in inglese; intro nuova nell'app; Mister rifatto; MakeHuman (in attesa del sì).

## COMANDO PER RIPARTIRE (23/12 ore 11, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "0.9.172" e "Due stili". La 0.9.172 sta sul ramo `feat/83kfake` e NON è pubblicata finché Marco non dice sì: controlla se è già su `main`. Chiedi a Marco: prova di 83Kfake sul telefono (parte? quanti fps in alto al centro?), cappellino di Biagio, MakeHuman sì o no. Chiedi prima di pubblicare.

## 0.9.172 / 181 (23/12, Opus): 83Kfake nell'app, sponsor per cani, cappellino
- **Stile 83Kfake**: Opzioni › Stile della partita 3D (retroHD / 83Kfake, si parte da retroHD). Vale in partita e nei replay, vista 3D. Motore in `assets/k83` dentro una WebView (solo file dell'app, niente internet); `ui/components/Campo83K.kt` manda posizioni e mosse, `engine/Scena83K.kt` (+test) prepara i messaggi. Tabellone, radar, meteo e scritta GOAL sono quelli di prima.
- Se il motore dà errore o non parte in 20 secondi si torna da soli a retroHD; il motivo si legge in Opzioni. La risoluzione cala da sola se il telefono rallenta. Velocità scritta in alto al centro e in Opzioni.
- 41 mosse, comprese quelle che a retroHD mancano: tuffo, scivolata, caduta, testa, presa, contrasto, spallata, rovesciata, tuffo di testa, tacco, controllo, petto.
- **83Kfake: MANCA** panchine, fotografi, megaschermi, fumogeni e bandieroni, cartellino e bandierina in mano, barella, pozzanghere, neve e prato rovinato, volti veri, inquadratura lunga dei gol dal vivo da rifinire.
- **Sponsor per cani** (`engine/SponsorCane.kt`, +test): 12 marchi inventati, zampa nel logo, uno slogan ciascuno. Arrivano in contratti e cartelloni; si vedono a bordo campo in tutti e due gli stili, sui megaschermi (retroHD), sulla maglia (83Kfake e Marketing).
- **Bug corretto**: nel 3D i giocatori avevano la maglia a tinta unita; ora strisce, bande e terzo colore dell'editor/divisa sono addosso (`Maglie.kitInCampo`, `MaglieInCampo`), in tutti e due gli stili. Le squadre senza maglia salvata restano a tinta unita.
- **Cappellino di Biagio** (`strumenti/partita_3d/cappello.py`): stoffa a sei spicchi, pieghe, laccetto davanti, visiera dietro. Tolti i due cerchi bianchi e la fascia a quadretti. Rifatti `biagio.bin` e il ritratto.bin` e il ritratto.
- Provato: test del motore, provini dei due stili sul banco (`strumenti/partita_3d/prova_app.py`). NON provato sul telefono: avvio della WebView, velocità, memoria.
- **MakeHuman, controllo fatto**: modello base e forme CC0 (uso libero, anche modificati); il programma è AGPL e non entra nell'app. Progetto circa 140 MB; servirebbero il modello base (1,7 MB) e poche forme del viso. Nell'app stima 1-3 MB. In attesa del sì di Marco per usarlo.

## COMANDO PER RIPARTIRE (23/12 ore 10, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "Richieste del 23/12 ore 10", "0.9.171" e "Due stili". Con Opus. Controlla che l'ultima build di `main` sia verde. Procedi con i punti delle richieste e chiedi prima di pubblicare.

## Richieste del 23/12 ore 10 (2, 4 e 5 fatte nella 0.9.172; 3 controllata)
1. FATTO: 0.9.171 pubblicata, build verdi. Da provare sul telefono.
2. Motore 83Kfake nell'app con lo switch: sì, con Opus.
3. MakeHuman: si può scaricare. PRIMA controllare licenza e peso e dirglieli.
4. Cappellino di Biagio: renderlo più morbido (sembra un casco). Essendo al contrario, dietro deve vedersi anche la visiera. Vale per retroHD (rifare `biagio.bin` e ritratto) e 83Kfake.
5. Sponsor finti di aziende per cani, tono scherzoso: per il marketing "e il resto" (contratti, cartelloni, maglie). Marchi inventati. Devono vedersi in campo in tutti e due gli stili.

## COMANDO PER RIPARTIRE (23/12 mattina, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "0.9.171" e "Due stili". Controlla che l'ultima build di `main` sia verde. Chiedi a Marco: prova sul telefono di Biagio e dei giocatori nuovi. Poi fai il motore 83Kfake nell'app (passo 1), con Opus. Chiedi prima di pubblicare.

## Due stili di partita: decisione di Marco (23/12)
- Si tengono TUTTI E DUE i motori e gli stili, con lo switch in Opzioni: **retroHD** (pixel, nell'app) e **83Kfake** (3D moderno, solo prova).
- Regola: ogni modifica grafica (maglie, sponsor, cartelloni, stadio, aspetto dei giocatori) deve riflettersi in campo in entrambi.
- 83Kfake: strumenti in `strumenti/partita_3d` (`LEGGIMI.md`). Passi: 1) motore nell'app + switch + misura della velocità; 2) gesti mancanti; 3) comportamenti nel motore della partita; 4) volti.
- Lo switch si aggiunge insieme al motore: prima non farebbe nulla.
- MakeHuman: Marco ha detto sì (23/12). Prima controllare licenza e peso.

## 0.9.171 / 180 (23/12, Opus): Biagio, la mascotte
- Barboncino marrone di Marco (foto in chat): cappellino rosso al contrario, pettorina, lingua fuori, sguardo da canaglia. Carattere: Garfield, Brian, Rick e Morty. Guida sarcastica e combinaguai.
- `engine/Biagio.kt` (+test): 20 guai con 3 scelte (id 201-220, passano da `Imprevisti`), amicizia 0-100 (`biagio_amicizia`), 24 consigli e avvisi urgenti, 3 scene a bordo campo.
- `ui/components/BiagioCampo.kt` (campo e titolo dell'intro), `BiagioScheda.kt` (Home, Guida, finestra delle scelte). Figure: `assets/biagio.bin` da `strumenti/partita_3d/biagio_figure.py`.
- Titolo e menu: "by Marco & Biagio".
- Provato: test e provini sul banco. NON compilate le schermate (le controlla GitHub), NON provato sul telefono.
- Manca: traduzione inglese dei guai e dei consigli; comparsata nella vista 2D; Biagio dentro il video dell'intro in pixel art.

## 0.9.170 / 179 (23/12, Opus)
- Giocatori nuovi in 3D: fermo, attesa, camminata, corsa, tiro, passaggio, 13 movimenti di esultanza e due di delusione. 4512 figure, 16 direzioni in corsa, 3 inclinazioni di telecamera, 5 tagli di capelli.
- `assets/giocatori.bin` (11,2 MB) contiene indici; i colori li mette `engine/FigureHD` (+test) con maglia, numero, pelle, capelli, barba, fango. Disegno e memoria: `ui/components/GiocatoreNuovo.kt`. Strumenti: `strumenti/giocatori_hd` (leggere `LEGGIMI.md`).
- `Esultanza.Pose` porta anche gesto, secondi e aeroplano. In festa chi è fermo si gira verso la telecamera.
- Grafica leggera, panchine e file mancante: restano i giocatori di prima.
- LIMITE: testa, controllo, tuffo, parate, scivolata, contrasti, cadute, rovesciata e altri tiri speciali usano ancora le figure vecchie: durante il gesto il giocatore cambia aspetto. Prossimo passo consigliato: controllo, testa, scivolata.
- Provato sul banco (test, provini, filmato). NON provato sul telefono: fluidità, memoria, avvio.
- Decisioni aperte: ordine dei gesti mancanti; app più pesante di circa 11 MB.

## COMANDO PER RIPARTIRE (22/12 ore 3, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "0.9.169". Controlla che l'ultima build di `main` sia verde. Chiedi a Marco: prova sul telefono di replay, esultanza e pulsanti; giudizio sull'immagine dei giocatori nuovi (se ok, solo corsa ed esultanza, con Opus); ok ai video dell'intro. Chiedi prima di modificare.

## 0.9.169 / 178 (22/12)
- Replay: pubblico, panchine, fumogeni e megaschermi (`ReplayGol`, parametro `pubblico`).
- Telecamera bassa (`camFesta` in Pitch3D) in esultanza e primo piano del replay: tribune visibili.
- Partita: pulsanti in basso su due righe da quattro; riga Vista 2D/3D va a capo.
- Chiave di firma: Marco ha scelto A (resta com'è). Decisione chiusa.
- NON provato sul telefono.
- Segnalazione di Marco: in partita la qualità era molto sotto le immagini mostrate. Mostrare sempre immagini alle inquadrature vere del gioco.
- Giocatori nuovi: solo immagine di prova con figure del motore dell'intro (`strumenti/intro_hd`), non nel gioco. Figure da preparare per movimento e direzione, con colori di maglia, pelle e capelli.

## COMANDO PER RIPARTIRE (22/12 notte, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "22/12 notte". Controlla che l'ultima build di `main` sia verde (0.9.168). Chiedi a Marco: risultati della prova sul telefono; ok ai due video dell'intro; chiave di firma (A lasciare, B cambiarla). Poi le azioni e le reazioni mancanti dell'intro e l'inserimento nell'app.

## 22/12 notte (Opus; 0.9.168 / 177)
- 1 Parate (`ScenaTiro.stileParata`: due mani, una mano, pugno, piede). 2 Cadute (`Simulazione.inciampaStile`: avanti, rotola, si salva, seduto) e scivolata sul fianco. 3 Fango (`FangoPartita`, solo campo pesante o pioggia). 4 Quattro ombre di sera.
- 5 Panchine (`engine/Panchina`, `ui/components/PanchineCampo`): Mister e riserve. 6 Replay sul megaschermo nell'esultanza (`RegistroAzione`).
- 7 Coreografie DERBY e FINALE (`Pubblico.inCorso`, parametro speciale). 8 Coro degli ospiti (`Tifo.momentoCoroOspiti`, uno ogni tre).
- 9 Musica dei menu (`audio/MusicaMenu`, 3 brani ogg, Opzioni). 10 Ingresso in campo di 8 s prima delle partite in 3D (`IngressoInCampo`). 11 Festa scudetto (`ui/FestaScudetto`, `engine/Festa`): solo se primo nella prima divisione. 12 Spot in Marketing (`engine/SpotMarketing`, chiave `spot_scelte`).
- Bug: arbitro, guardalinee e fotografi potevano fare il gesto del calcio o della presa se la palla passava vicino (ora `Giocatore.attivo`).
- Test: `Migliorie22Test`. Banco di prova in un comando: `strumenti/banco_prova/tutto.sh`.
- NON provato sul telefono: volume della musica dei menu, durata dell'ingresso, fluidità con panchine e grafica Alta, festa scudetto.

## Intro nuova: stato
- Scene approvate da Marco. Pronti due video (`strumenti/intro_hd/filmato.py`): GOL = fuga, scivolata saltata, cross, rovesciata, rete, Mister in ginocchio, replay, titolo; FUORI = rigore, palla contro il megaschermo, giacca calpestata, magazziniere che sviene, titolo.
- Mancano: punizione e corner; reazioni balletto, abbraccio al magazziniere, corsa con l'arbitro, borraccia in testa, in ginocchio; il tema breakbeat montato.
- Per l'app: video H.264 a 640x360, una scena per file, scelte a caso, musica a parte; un tocco salta al titolo.


## COMANDO PER RIPARTIRE (22/12, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "22/12". Controlla che l'ultima build di `main` sia verde (0.9.167). Chiedi a Marco: risultati della prova; ok alle 4 scene dell'intro nuova; quali delle 12 migliorie; chiave di firma (A lasciare, B cambiarla). Poi intro completa in video da approvare, solo dopo nell'app.

## 22/12 (Opus; 0.9.167 / 176)
- Spalti del 3D: fumogeni, bandieroni, coreografie coi cartoncini (stesse di `Pubblico.Coreo`), telone, torce, coriandoli, 2 megaschermi (risultato, spot degli sponsor con slogan, FORZA, GOL). Logica `engine/Spettacolo.kt` (+test), disegno `ui/components/Spettacolo.kt`, dati in `TifoVista.spettacolo`. Livello grafica 0 = spento, 1 = metà.
- Telecamera ISS: con la palla sulla fascia lontana sale di 5 m e allarga (`mostraTribuna`), prima gli spalti non si vedevano mai. Stacco sulla curva nell'esultanza (5,4-7,6 s).
- Corsa: `engine/Andatura.kt` (+test), curve vere di anca, ginocchio e caviglia, passo che si allunga con la velocità. Giocatori a tre toni, contorno colorato.
- Bug: busto staccato dalle gambe in scivolata, caduta, contrasto (AtletaHD, `busto`); loghi rotondi degli sponsor disegnati a metà schermo (LogoSponsor); telecamera e animazioni più veloci sugli schermi a 90/120 Hz (ora legate al tempo).
- Ottimizzazione: grana del prato e tribuna calcolano solo ciò che si vede; pennelli riusati per cartelloni e loghi.
- `strumenti/banco_prova`: compila e disegna il campo senza Android, fa girare i test del motore.

## Suoni (21/12 22:10; 0.9.166 / 175)
- Applauso di sollievo quando gli ospiti tirano fuori o il portiere di casa para (pubblicato subito, scelta di Marco).
- In attesa: Marco scarica i suoni da Freesound e li allega (tiro fallito CC0 /s/189823, booing CC0 /s/264378, festa CC0 /s/397434, gol CC BY 4.0 /s/196461, ooh CC BY 3.0 /s/237684). Per i CC BY serve schermata Crediti.

## COMANDO PER RIPARTIRE (21/12 sera tardi, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "8 bug del 21/12". Controlla che l'ultima build di `main` sia verde (0.9.165). Chiedi a Marco: risultati della prova; chiave di firma (A lasciare, B cambiarla); ok alla nuova intro di 12 secondi (stile L'allenatore nel pallone + Theme Hospital); quali delle 30 idee. Chiedi prima di modificare.

## 8 bug del 21/12 (0.9.165 / 174; da provare sul telefono)
- Nuova carriera con dati personalizzati: ora riparte da zero (`DataIO.soloDati`, `applicaStatoReset`).
- Import (salvataggio ed editor): tutto o niente (`importaAtomico`).
- «Salva ed esci» con slot pieni: usa l'autosalvataggio, non lo slot 1.
- CONTINUA, Salta alla partita, giorno: niente doppio avanzamento (`avanzaGiorni`).
- Slot: salvano anche allenatore, modulo e tattica (`scelte` in slotN.json; gli slot vecchi non le hanno).
- Intro: audio e tempo fermi in sottofondo; tiro fuori senza boato e palla che ricade; tiro che entra tra i pali.
- APERTO: chiave di firma nella repo pubblica (decisione di Marco).

## Nuova intro proposta e 30 idee (in attesa)
- Intro 12 s: 0-3 sede dall'alto e magazziniere che insegue una capra; 3-6 lavagna addosso al Mister; 6-9 schema storto (palo, schiena dell'arbitro, gol); 9-12 presidente sviene, titolo. Finale diverso a ogni avvio, un tocco salta al titolo.
- Idee: 1 sede a stanze, 2 omini in fila, 3 malattie assurde, 4 macchinari, 5 altoparlante, 6 caffè, 7 ispezione, 8 visite VIP, 9 emergenze a tempo, 10 voto alla sede, 11 presidente vulcanico, 12 telefonate all'intervallo, 13 mercato in hotel, 14 bidone, 15 osservatore buongustaio, 16 moduli folli, 17 riti, 18 Mister al bar, 19 moviola in TV, 20 trasferte disastrose, 21 gesti in panchina, 22 discorso a frasi, 23 gol assurdi, 24 figurine, 25 film stagione, 26 sfide brevi, 27 rivale fisso, 28 premi ridicoli, 29 menu a 6 voci, 30 primi 7 giorni guidati. Consigliate: 3+4, 11+12, 29.

## Mister nell'intro e icona (21/12 sera; 0.9.164 / 173; build verde, da provare sul telefono)
- Marco voleva l'allenatore con il volto di un attore reale (personaggio di un film): NON si fa, né nell'intro né nell'icona. Creato un personaggio originale, "il Mister": capelli grigi ricci, baffoni neri, pancia, tuta blu con righe rosse, fischietto (`ui/AllenatoreIntro.kt`, `ScenaAllenatore`).
- Intro: il 35% delle volte il tiro va fuori (palla larga, "FUORI!", niente coriandoli/fuochi/urlo); da FLASH+2 s a FOLLA scena a bordo campo: gol → il marcatore corre dal Mister, che esulta (giacca roteata o scivolata in ginocchio, a caso) con nuvoletta; fuori → si strappa la giacca, la scaglia a terra e ci salta sopra.
- Icona nuova: tondo a strisce rosso-blu-crema, fari, tribuna, campo con pedine originali, pallone con alloro (script `strumenti`: generata con PIL, non nel repo). Sfondo adattivo #14213D.

## Correzioni del 21/12 notte (Opus; 0.9.163 / 172; build verde, da provare sul telefono)
- Giornale: 10 foto disegnate (`Giornale.Scena`: esultanza, tiro, parata, disperazione, stretta di mano, cartellino, acquisto, cessione, abbraccio, panchina) scelte da risultato, espulsi e mercato; didascalia; articolo di spalla (MERCATO / IL BOMBER / CURIOSITÀ) con acquisti e cessioni dall'ultima edizione (`giornale_mov`); editoriali ironici legati al risultato (prima davano la colpa anche dopo una vittoria); pagelle su 2 righe. Codice in `creaGiornale` (fuori da registraPartita). Edizione codificata in 9 parti, compatibile con 3 e 7.
- Profilo allenatore (tuo e degli altri): stile preferito, modulo preferito, mentalità, pressing, linea difensiva, filosofia.
- Editor in carriera: ricerca fissa in alto, la tastiera si chiude con Cerca, con ✕, toccando fuori o scorrendo; `imePadding`.

## Blocchi FM del 21/12 (Opus, in autonomia su richiesta di Marco; 0.9.162 / 171; build da verificare, da provare sul telefono)
- 1. Nomi degli allenatori cliccabili (ⓘ): formazioni prima della partita, classifica allenatori nell'Albo (`Allenatori.Riga.teamId`), scheda squadra ("Scheda dell'allenatore"), Cerca lavoro. `LocalApriAllenatore` + `AllenatoreDialog` (ui/ProfiloAllenatoreUi.kt). Altri allenatori: bravura a stelle, fama, stile tattico (StiliAi), posto (sicuro/stabile/in bilico/a rischio/libero), ingaggio e contratto.
- 2. Profilo allenatore (menu, `Screen.PROFILO`): reputazione a stelle, stile = ultimo stile tattico applicato (prefs `stile_preferito`), in panchina dal (`incarico_inizio`, scritto a nuova carriera e nuova panchina), titoli, carriera per anno (`carriera_all`), miglior undici 4-4-2 (`undici_storico`, per nome perché gli id dei ritirati si riusano; entra chi fa 10+ presenze). Scritti a fine stagione da `registraCarriera`.
- 3. Centro pre-partita in Avversario (`CentroPrePartita`: giocatore chiave, punti forti/deboli per reparto contro i tuoi). Centro post-partita: nel resoconto xG stimati dagli eventi (gol 0,35, parata 0,15, fuori 0,07, altri tiri 0,04) e citazione della stampa.
- 4. Finanze › Fondi (come in FM): fondo stipendi, ingaggi giocatori e staff, margine, entrate/uscite di mercato della stagione (etichette dei movimenti), spesa netta. Cerca lavoro (scheda nel Profilo): panchine libere, a rischio e in bilico, una candidatura per club a stagione (`candidature`), se il club risponde l'offerta va in Dirigenza (flusso `acceptOffer` già esistente).
- 5. Editor in carriera (menu, `Screen.EDITOR_CARRIERA`): reputazione, livelli centro allenamento e vivaio, ricerca giocatore → morale, cura, svincola (con conferma).
- Tecnica: `closeSeason` era al limite di dimensione del metodo JVM ("Method too large"): il blocco 1e (fiducia, tifosi, reputazione, esonero, offerte) è ora `fineStagioneAllenatore`. Se serve aggiungere codice a closeSeason, spostarlo sempre in funzioni separate.
- Test: `ProfiloAllenatoreTest`. Guida aggiornata (voce nuova "Profilo allenatore e cerca lavoro", Partita, Soldi, Editor), versione 21/12/2026. Traduzioni in `ui/TraduzioniEnRev21.kt`.
- Decisioni aperte: nessuna. Da valutare con Marco: probabilità di risposta alle candidature e soglie del posto "a rischio" dopo la prova.

## COMANDO PER RIPARTIRE (20/12 sera, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "Correzioni del 20/12". Controlla che l'ultima build di `main` sia verde (0.9.160). Chiedi a Marco: 1) i risultati della prova (Simula partita, cambi in Tattica e in partita, Studio grafico, nomi cliccabili); 2) ok al piano dei 4 blocchi FM (punto 3: Marco li ha scelti tutti e 4: profilo allenatore, centro pre/post partita, finanze e cerca lavoro, editor in carriera), Sonnet basta. Ogni funzione nuova va nella guida (`engine/GuidaGioco.kt`). Chiedi prima di modificare.

## Correzioni del 20/12 (Opus; 0.9.160 / 169; build da verificare, da provare sul telefono)
- 6. "Simula partita" bloccava l'app: dal lavoro 1 si giocano anche tutti gli altri campionati, calcolo lungo sul filo dello schermo. Ora `playNextRound`, `playNextRoundLive` e `simulaFino` girano in sottofondo (`lavoroLungo`, Dispatchers.Default) con finestra di attesa (`vm.attesa`) che blocca i doppi tocchi. Se resta lento: misurare il tempo di `giocaAltreCompetizioni`.
- 2. Tattica: causa = ruoli vecchi (`ruoloPartita`) rimasti sui giocatori. Ora `Lineup.ruoloDelPosto` (+test `RuoloDelPostoTest`): chi entra prende il ruolo del posto solo se della stessa linea, altrimenti quello del posto o il naturale. Chi va in panchina torna al ruolo naturale (`scambiaTitolare`, `toggleStarter`, `pulisciRuoliPanchina` all'apertura di Tattica e prima di ogni partita). In partita (`LiveMatch.doSub`) stessa regola. Tocco sulla casella di un modulo = `vm.cambiaModulo`: ruoli dei posti, via posizioni libere e ruoli senza palla. Il modulo automatico del trascinamento usa ancora `setFormation` (senza reset). Alternative nel dialogo: niente portieri per i giocatori di movimento.
- 1. Studio grafico spostato in Marketing (pulsante 🎨, `EditorMaglie(studio = true)`, solo la tua squadra). Nell'Editor maglie la tua squadra non c'è più (in carriera).
- 4. Mercato: schede in una riga scorrevole, "Trattative" non va più a capo. Causa del salto a Dirigenza trovata (0.9.161): i messaggi di mercato nella Posta (e nella striscia "LEGGI ▸") portavano a DIRIGENZA; ora portano a MERCATO (trattative, richieste ai club, offerte ricevute, arrivi, cessioni, delusione). I messaggi vecchi già salvati portano ancora a Dirigenza.
- 5. Nomi cliccabili (ⓘ) → scheda completa: dialogo ruolo in Tattica (nome e alternative), offerte ricevute (giocatore e contropartite), titolo della trattativa, formazioni prima della partita, voti in partita, vivaio, nazionale. Restano senza: chip in campo (aprono il dialogo ruolo), panchina di Tattica, righe che già fanno altro (allenamento, fisio).
- 3. Spunti dalle foto FM (da far scegliere a Marco): profilo allenatore (stile, reputazione, titoli, durata incarico, miglior undici di sempre), finanze con fondo stipendi/ingaggi/spesa netta, centro pre-partita (giocatore chiave, punti forti/deboli), centro post-partita (xG, pro/contro, citazione stampa), menu principale con arrivi/partenze e centro medico, carriera per anno, cerca lavoro (posti liberi e insicuri), editor in partita (morale, cura, svincola, strutture, reputazione).
- Guida aggiornata (Tattica e formazione; maglie in Marketing), versione 20/12/2026. Traduzioni in `ui/TraduzioniEnRev20.kt`.

## COMANDO PER RIPARTIRE (16/12 mattina, sostituito)
> Riparti da report.md del repo Androcalcio: leggi "Condivisione, maglie, trofei (fatto)". Controlla che l'ultima build di `main` sia verde (0.9.159). La coda è vuota: chiedi a Marco i risultati della prova sul telefono. Ogni funzione nuova va aggiunta alla guida (`engine/GuidaGioco.kt`). Chiedi prima di modificare.

## Condivisione, maglie, trofei (fatto, 16/12 mattina, Opus; 0.9.158 / 167; build da verificare, da provare sul telefono)
- Scelte di Marco: pulsante Condividi; editor maglie nell'Editor dati per tutte le squadre; bellezza che sale con studio grafico, sponsor tecnico e addetto marketing; bonus dei trofei che cala in 3 stagioni.
- Salvataggi: pulsante "Condividi" per slot (`vm.condividiSlot`): zip in cache/condivisi con nome `Androcalcio_<squadra>_<stagione>.zip`, menu di Android. Esporta usa lo stesso nome. Importa accetta anche file "*/*" (WhatsApp li salva così).
- Maglie: `disegnaMagliaKit(..., sponsor)` scrive lo sponsor principale (tipo "maglia", altrimenti il primo senza tipo) sul petto; il logo tecnico c'era già. Bellezza vera = `Maglie.bellezzaEffettiva(divisa, qualita)`: disegno × (0,35 + 0,65 × qualità). Qualità = 8 + studio grafico (0..60, +8 a salvataggio) + prestigio del marchio (8..25, 0 senza sponsor) + marketing (livello × 5). A inizio carriera ~1-2 stelle. Usata anche nelle vendite.
- Editor maglie (`ui/EditorMaglie.kt`, Editor › "Editor maglie"): tutte le squadre; stile, 3 colori (palette), colletto, bordino per casa/trasferta/terza. Interpretazione mia (da confermare con Marco): la sua squadra in carriera paga lo studio grafico (`Maglie.costoStudio`) e sale la qualità; le altre squadre gratis, salvate in `maglie_club` (non ancora usate altrove: partite e schede usano ancora i colori del club).
- Trofei: `engine/MemoriaTrofei.kt` (+ test). A fine stagione (`memoriaTrofei` in `chiudiStagioneSocieta`) i trofei della tua squadra (dall'albo) entrano in `trofei_memoria`; bonus 100/66/33% nelle 3 stagioni: fiducia, tifosi, clima, morale giocatori (con tetti) e sconto rinnovi staff fino al 15% (`trofei_sconto_staff` in `rinnovaStaff`). Messaggio in Posta.
- Guida aggiornata (Soldi sponsor e maglie; Tifosi stampa e dirigenza; Editor salvataggi e opzioni).
- Decisioni di Marco (16/12 mezzogiorno, 0.9.159): ok allo studio grafico a pagamento solo per la sua squadra; le maglie dell'editor si usano in partita 2D/3D (`Maglie.coloriInCampo` in `buildLive`: casa = prima maglia, ospiti = prima tra casa/trasferta/terza che si distingue; senza maglie salvate restano i colori del club). Schede squadra ancora con i colori del club.

## Lavoro 0 (fatto, 16/12 notte, Opus; 0.9.157 / 166; build da verificare, da provare sul telefono)
- Titoli tagliati ("Coppe europ…", "Coppe sudamerican"): `dimAdattiva` e `dimParola` in `ui/components/Tr.kt` rimpiccioliscono il testo quanto serve (mai sotto il 70%). Usate nella banda del titolo (PC7 e normale), nelle tessere del menu Home (PC7 e normale), nelle targhe di HomePc e nel menu laterale.
- "Fisioterapisti" a capo male nel menu laterale: la dimensione si regola sulla parola più lunga, così non si spezza a metà.
- "Chiedi al vice" copriva un giocatore: ora è un tondo piccolo 🧠 semitrasparente in basso a destra (`TastoVice` in `ui/ChiediVice.kt`).
- Sorteggi senza etichette: nei turni a eliminazione di Coppe europee/sudamericane e nel tabellone delle coppe nazionali ora c'è "Andata" / "Ritorno" (o "Gara unica").
- Non visti di persona (senza le foto originali): da controllare sul telefono.

## Campionati e coppe (fatto, 16/12 notte, Opus; 0.9.156 / 165; build da verificare, da provare sul telefono)
- Scelte di Marco: voce nuova nel menu laterale + tessera in Home; classifica (zone, totale/casa/trasferta, forma ultime 5), risultati per giornata, marcatori (primi 20); coppe nazionali con tabellone per turni; si parte dalla sua nazione e divisione.
- `ui/CampionatiScreen.kt` (`Screen.CAMPIONATI`), dati da `vm.vistaCampionato(nazione, campionato)` (partite + gol dalla tabella goals) e `vm.partiteCoppaNazione(nazione)`.
- La tabella della classifica del Calendario è ora un componente unico `TabellaClassifica` in `ui/CalendarioScreen.kt` (stesso aspetto, usata da tutte e due le schermate); `MatchLine` ora `internal`.
- Coppe europee e sudamericane: restano nelle loro schermate (non toccate).
- Guida: nuova sezione "Campionati e coppe".

## Lavoro 6 (fatto, 16/12, Opus; 0.9.155 / 164; build da verificare, da provare sul telefono)
- `ui/FormazioniPrePartita.kt`, mostrata in `LiveMatchScreen` prima della presentazione (finali) e della monetina; solo dal vivo 2D/3D (non con Simula partita, `info.testo`).
- Pagina 1 "FORMAZIONI" (colori blu/giallo stile PC Calcio 6): per ogni squadra titolari (numero come nel 2D, ruolo, nome, media), panchina, modulo, allenatore (tuo nome salvato o "Tu"; per le altre il loro allenatore e il suo stile); in alto stadio con capienza, arbitro, meteo. Dati nuovi in `LiveInfo.pre` (`PrePartita`, calcolati in `buildLive`).
- Pagina 2 "IN CAMPO": campo verticale dall'alto, casa in basso e ospiti in alto con le coordinate del modulo (`Formation.coords()`); ogni giocatore: pallino numerato, cognome, media e barra della condizione (verde 85+, giallo 70-84, rosso sotto 70).
- Pulsanti: "Salta" (sempre, va alla monetina), "In campo ▶", "Calcio d'inizio ▶". Scelte di Marco (16/12): mostrare titolari, panchina, allenatore e modulo, arbitro e stadio; campo 2D; solo dal vivo; solo pulsante Salta.
- Guida aggiornata (sezione Partita, versione 16/12/2026).

## Lavoro 5 (fatto, 15/12 sera, Opus; 0.9.153 / 162; build da verificare, da provare sul telefono)
- Motore puro: `engine/MercatoMondo.kt` (test `MercatoMondoTest`). Stato salvato: `mm_lista` (in vendita, id:prezzo), `mm_offerte` (offerte ricevute), `mm_contro_<id>` (contropartite offerte quando compri). `mm_lista` e `mm_offerte` sono nell'export.
- Scelte di Marco (15/12 sera): vendita immediata TOLTA (si vende solo con lista vendite e offerte); fino a 2 giocatori + soldi negli scambi; visite mediche anche in vendita; il fisioterapista conta; offerte valide 3 giorni, poche (circa 1-2 a settimana).
- Vendite: Mercato › Vendite, tocca un giocatore → metti in vendita col tuo prezzo (o cambialo/toglilo). Offerte da club di tutto il mondo (non All Star, budget sufficiente, giocatore adatto alla loro rosa), solo a mercato aperto, anche per chi non è in vendita (105-130% del valore; in vendita 80-105% del prezzo). 30% con 1-2 contropartite.
- Mercato › Offerte: Accetta / Chiedi di più (max 2, risposta il giorno dopo: accetta, ultima offerta o si ritira) / Rifiuta. Se accetti: il giorno dopo il club tratta col giocatore (`giocatoreAccetta`: forza e soldi del club, morale, titolare, età), poi visite mediche (60% di scoprire un problema), poi cessione con le regole di prima (rate, clausola di rivendita, plusvalenza, ricompra, effetti di spogliatoio). Le contropartite arrivano da te con il loro contratto. A mercato chiuso le offerte aperte decadono.
- Giorni: `giornoMercatoMondo` in `vivi1Giorno` e `portaAlGiornoPartita`; CONTINUA si ferma con "Novità di mercato" e messaggio in Posta.
- Acquisti: nella trattativa (Mercato e scheda giocatore) puoi aggiungere fino a 2 tuoi giocatori (`offerConContropartite`); il club li conta al 90% del valore (60% se 33+, 50% se infortunati). Passano al club alla firma.
- Visite mediche in acquisto (`firma`, anche svincolati e arrivi a mercato aperto): problema = infortunato o fragilità 70+; probabilità di scoprirlo 40-95% con il tuo fisioterapista (30% senza). Bocciato = affare saltato e quel giocatore non tratta per 60 giorni.
- Guida aggiornata (sezione Mercato).
- Decisioni di Marco (15/12 notte, fatte nella 0.9.154): 1) rifiuto dell'offerta di un club più forte per un giocatore non in vendita = delusione solo a volte (`MercatoMondo.probDelusione`: club 3+ punti più forte, 25-60%, più alta sotto i 27 anni; morale -8, messaggio in Posta); 2) vecchio scambio 1 contro 1 unito alla trattativa nuova (Società › Scambi: scegli club e giocatore, si apre la trattativa con contropartite; `proponiScambio` non più usato); 3) contropartite anche nella rosa di una squadra (`SquadraRosaScreen`).
- Da tarare dopo la prova: numero di offerte, prezzi, % di visite bocciate.

## COMANDO PER RIPARTIRE (15/12 pomeriggio, sostituito dal precedente; Sonnet per C1-C5, Opus per 5 e 6)
> Riparti da report.md del repo Androcalcio: leggi "Coda del 15/12 pomeriggio". C1-C6 fatti. Controlla che l'ultima build di `main` sia verde. Ora tocca ai lavori 5 e 6: fermati e avvisa Marco, vanno con **Opus**. Ogni funzione nuova va aggiunta alla guida (`engine/GuidaGioco.kt`). Se hai dubbi chiedi.

### Coda del 15/12 pomeriggio (in ordine; decisioni di Marco già prese)
- C1. ✔ FATTO 15/12 (Sonnet; build da verificare; da provare sul telefono: `SimulaTestoScreen` in PartitaScreen.kt, `LiveInfo.testo`, `vm.playNextRoundLive(true)`, `vm.saltaAlRisultato()`). Prossimo: C2. Testo originale: Pulsante **SIMULA PARTITA** in `ui/PartitaScreen.kt` accanto a "Gioca in 2D" / "Gioca in 3D". Scelta: tutte e due le modalità = cronaca veloce a testo (minuti che scorrono, gol e azioni scritte, come PC Calcio) con pulsante "Salta al risultato"; poi il resoconto dopo partita come le altre. Motore: lo stesso della partita vera.
- C2. ✔ FATTO 15/12 (Sonnet; `CercaContenuto` in ui/CercaDialog.kt, usato dal 🔍 e dal tab Cerca di Società; nazionali = nomi di nazione, aprono NazioneSchedaDialog; build da verificare). Prossimo: C3. Testo originale: **Cerca** in Società (tab "Cerca" di `ui/SocietaScreen.kt`, oggi solo "Nome del giocatore"): deve cercare anche squadre, club e nazionali. Riusare la ricerca unica del lavoro 2 (`ui/CercaDialog.kt`) e aggiungere le nazionali (anche alla 🔍 in basso).
- C3. ✔ FATTO 15/12 (Sonnet; ids `parcheggi_s1..s3` in engine/Migliorie.kt, lotti nella schermata Migliorie automatici; build da verificare; da aggiungere alla guida C6). Prossimo: C4. Testo originale: **Parcheggi sotterranei** in `engine/Migliorie.kt`: 3 livelli in sequenza (serve il livello prima e i "parcheggi" di superficie già esistenti); ognuno costa e dura di più e dà più incasso e tifosi. Vanno anche nella schermata Migliorie/lotti.
- C4. ✔ FATTO 15/12 (Sonnet; `ConsultaCapitano` in engine/Eventi.kt, `vm.chiediAlCapitano()`, bottone nel tab Spogliatoio di Società; una volta al mese; esiti buoni/cattivi a caso pesati sulla personalità; MANCA: esiti a medio termine (serve un 'in sospeso' salvato) e opzioni 'metterlo sul mercato/venderlo'; build da verificare; da aggiungere alla guida C6). Prossimo: C5. Testo originale: **Chiedi al capitano / al vice capitano** nella scheda Spogliatoio (`ui/SocietaScreen.kt`, `engine/Eventi.kt` / `Spogliatoio`): una volta al mese. Dicono se c'è un problema con un giocatore (mela marcia, gelosia, panchina, ingaggio...), la causa, e danno almeno 3 opzioni con varianti buone e cattive: parlarci a quattr'occhi, multa, fuori rosa, più minuti, aumento, affidarlo a un leader/psicologo, metterlo sul mercato, venderlo... Effetti su giocatore, compagni, dirigenza (fiducia), con esito a breve e a volte a medio termine: il giocatore si può recuperare o peggiorare. Affidabilità: dipende da capitano e vice (leader e personalità: un capitano debole può sbagliare o coprire un amico). Se non c'è nessun problema lo dicono.
- C5. ✔ FATTO 15/12 (Sonnet; `engine/Imprevisti.kt` + `ImprevistiCatalogo1..4.kt`: 100 imprevisti, 10 categorie, 3 scelte ciascuno; 143 effetti futuri; ramo `feat/c5-imprevisti`, build da verificare; da provare sul telefono; da aggiungere alla guida C6). Come funziona: ogni giorno vissuto (`vivi1Giorno`, e in blocco con `portaAlGiornoPartita`) 5,5% di probabilità, mai due nello stesso giorno (`imp_ultimo`), senza ripetizioni finché non sono usciti tutti (`imp_visti`). La scelta applica subito l'effetto (`applicaEffettoImprevisto`: soldi in scala con lo stadio e mai oltre il budget, morale, clima, fiducia, tifosi, condizione, prato, reputazione, popolarità, stop breve) e mette in sospeso (`imp_sospesi`) gli effetti a medio (7-21 giorni) e lungo termine (30-70 giorni): arrivano alla data giusta con un messaggio nella Posta e fermano CONTINUA. Le chiavi sono nell'export (`DataIO.CHIAVI_STATO`). Non toccati `Spogliatoio.imprevisto` ed `Iniziative`. Prossimo: C6 (guida). Testo originale: **100 imprevisti spiritosi stile Theme Hospital** (tono che prende in giro il calcio moderno): arrivano in modo **casuale** (Marco: "in modo casuale"; mai più di uno al giorno, nessuna frequenza fissa), di tutti i tipi (stadio, tifosi, stampa, giocatori, staff, sponsor, dirigenza, meteo, animali in campo...). Ogni imprevisto ha 2-4 scelte con conseguenze di peso diverso a breve, medio e lungo termine (soldi, morale, clima, fiducia, tifosi, popolarità, prato, infortuni, reputazione...). Elenco scritto direttamente da Claude (Marco non chiede di approvarlo prima). Esiste già `engine/Eventi.kt` (spogliatoio) e `engine/Iniziative.kt` (eventi del club): sono altre cose, non sovrascriverle. Effetti a medio/lungo termine = salvare l'imprevisto in sospeso e applicarlo alla data giusta (anche in export/import).
- C6. ✔ FATTO 15/12 sera (Sonnet; testo in `engine/GuidaGioco.kt` (14 sezioni, `VERSIONE_GUIDA`), schermata `ui/GuidaScreen.kt`, `Screen.GUIDA` nel menu laterale, nelle tessere Home e in HomePc; da provare sul telefono). **OGNI lavoro futuro aggiorna la voce giusta di GuidaGioco e VERSIONE_GUIDA.** Prossimo: lavoro 5 con **Opus** (fermarsi e avvisare). Testo originale: C6 (richiesta 15/12 15:09, Marco): **GUIDA DEL GIOCO dentro l'app** (schermata Guida nel menu, sezioni da aprire: Partita, Mercato, Staff, Stadio, ecc.). Da fare DOPO C5 (scelto da Marco), prima del lavoro 5. **REGOLA (Marco 15/12 15:28): la guida deve restare aggiornata.** Testo della guida in un solo file (es. `engine/GuidaGioco.kt`, una voce per sezione, con versione dell'ultimo aggiornamento); ogni lavoro futuro che aggiunge o cambia una funzione deve aggiornare la sua voce, e va scritto nel comando per ripartire. Le funzioni già fatte (C1 Simula partita, C2 Cerca, C3 parcheggi, C4 capitano, C5 imprevisti) vanno incluse da subito.
- Poi lavoro 5 (mercato, Opus) e lavoro 6 (formazioni prima della partita, Opus), come sotto.

## COMANDO PER RIPARTIRE (precedente; Opus per i lavori 5 e 6)
> Riparti da report.md del repo Androcalcio: leggi "Lavoro 1 (fatto)", "Lavoro 116 e coda" e "Decisioni del 15/12". Lavori 1, 2, 3 e 4 fatti e su `main` (0.9.152, build verdi, da provare sul telefono). Restano, in ordine, con **Opus**: 5 (mercato), 6 (formazioni prima della partita). Poi la schermata degli altri campionati. Se hai dubbi chiedi.

## Lavoro 1 (fatto, 15/12, Opus; 0.9.152 / 161; build verde, da provare sul telefono)
- `giocaAltreCompetizioni` nel ViewModel, chiamata da `runRounds` dopo le tue partite: fino al turno più lontano giocato in quel momento, gioca con il motore vero (`simChiusura`) tutti gli altri campionati (anche le altre divisioni della tua nazione), le coppe nazionali delle altre nazioni e le coppe continentali (europee e sudamericana) in cui non sei o non sei più. Crea i calendari mancanti (stessa `Fixtures.generate` e `Cup.firstStage` della chiusura), poi supplementari/rigori e sorteggi (`finalizeCup`, `Cup.nextStage`, `avanzaEuropa`), fino a 12 giri.
- Contano: infortuni a giorni (`Infortuni.giorniDa`), assicurazione, assenti per le nazionali, gol, statistiche, voti per il prezzo di mercato.
- Scelte di Marco (15/12): coppe delle altre nazioni nelle loro date; giornate in più degli altri campionati nelle loro date. Limite: il tempo avanza solo con le tue partite, quindi le giornate dopo la tua ultima le gioca la chiusura. `closeSeason` NON toccata: trova già giocate le partite e gioca solo le rimaste.
- Non fatto: test automatico (serve il database; la build verde comprende test e prova sull'emulatore). Da provare: tempo di attesa per giornata sul telefono.
- Prossimo collegato: schermata con scelta nazione, divisione o coppa, classifica, risultati per giornata e sorteggi.

## Lavoro 116 e coda (14/12 sera)
- Lavoro A scritto (0.9.145): 160 idee per 8 ruoli, sezione "Idee dello staff" nella schermata Staff. Build verde su `feat/psicologo`. Per portarlo su `main` serve l'ok di Marco. Da provare sul telefono.
- Costi ed effetti in `costi_idee_nuove.md`, da confermare.
- Scelte di Claude da confermare: l'allenatore sei tu (idee AL attive anche senza collaboratore, bravura 60); VI5 vale a fine mese; OS17 alza la qualità (non cambia ruolo).
- 116 su `main` (14/12, ok di Marco).
- Lavoro 117 (0.9.147), su `main` (14/12, ok di Marco): diritti TV e streaming (`engine/DirittiTv.kt`, Marketing). Scelte di Marco: tratti tu, una stagione, soldi+tifosi+popolarità+orari. Da confermare: TV 80% e streaming 20% della quota; "chiedi di più" 65% +10%, altrimenti ritirata; orario solo sulle tue gare di campionato in casa.
- Corretto (0.9.147): le chiavi `ini_*` delle idee staff ora sono nell'esportazione e importazione dei salvataggi.
- Lavoro B (15/12, Sonnet; 0.9.148 / 157; build da verificare su GitHub Actions, da provare sul telefono): `LogoInventato` ora in `ui/LogoSponsor.kt` con `DrawScope.disegnaLogo` (stesso sponsor = stesso logo, aspetto invariato). Logo in: contratti e offerte sponsor (Marketing e Dirigenza), contratti e offerte cartelloni (Stadio), strisce della pianta Stadio, cartelloni 2D/3D in partita (a sinistra della scritta, non su "SPAZIO LIBERO"), maglie (logo del marchio tecnico sul petto). Non fatto: logo dello sponsor di maglia sulla maglia (il dato non arriva alla schermata Maglie), scheda Squadra.
- Lavoro 2 (15/12, Sonnet; 0.9.149 / 158; build da verificare, da provare sul telefono): ricerca unica 🔍 nella barra in basso (accanto a ✉ e CONTINUA), da ogni schermata. Cerca squadre (max 8) e giocatori (max 20, per media) senza accenti né maiuscole, almeno 2 lettere; All Star esclusi, svincolati inclusi; il tocco apre la scheda (`ui/CercaDialog.kt`, `LocalApriCerca`, test `CercaTest`).
- Lavoro 3 (15/12, Sonnet; 0.9.150 / 159; build da verificare, da provare sul telefono): alla conferma della squadra in Nuova partita due scelte, "Lo scelgo io" (predefinita, come prima: nessun cambiamento) e "Già assunto" (`startGame(..., staffCompleto)` copre i posti vuoti con `Staffing.aiStaff`, come le squadre AI, abilità legata alla media della rosa; ingaggi a carico del club). Non cancella staff già presente (modificato in editor). Osservatori e tecnici dei fondamentali non inclusi. Scelta non salvata fra una carriera e l'altra.
- Lavoro 4 (15/12, Sonnet; 0.9.151 / 160; build da verificare, da provare sul telefono): scuole calcio 20 (prima 6), affiliabili da 3 (reputazione 0) a 10 (reputazione 100) in proporzione (`ScuoleCalcio.limite`; con reputazione 30 sono 5). La reputazione è quella già usata nel gioco (`StatoKeys.REPUTAZIONE`). Le scuole con id 0-5 restano le stesse dei salvataggi vecchi (test `primeSeiScuoleComePrima`); 8 nomi nuovi. Se la reputazione scende sotto il numero di scuole già affiliate, nessuna viene tolta: non se ne possono solo aggiungere. La scheda Scuole mostra affiliate/limite. Scelta di Claude da confermare: la formula lineare 3 + 7 x reputazione/100.
- Coda: i 6 lavori e il lavoro 0.

### Decisioni del 15/12 (Marco)
- Ordine dei 6 lavori confermato: 1, 2, 3, 4, 5, 6.
- Modello: Sonnet per 1-4; Opus per 5-6 (fermarsi e avvisare prima del 5).
- Lavoro 3: a ogni nuova carriera si sceglie tra "staff già assunto" (completo subito) e "lo scelgo io" (staff vuoto, assunzioni dagli annunci).
- Lavoro 4: 20 scuole calcio disponibili, massimo 10 affiliate, limite legato alla reputazione del club.
- Lavoro 1 (15/12, trovato leggendo il codice): oggi `runRounds` gioca solo il tuo campionato, la coppa della tua nazione e le tue coppe europee; gli altri campionati vengono generati e giocati tutti insieme solo in `chiudiStagione`. Quindi in stagione non esistono classifiche o risultati degli altri campionati. Scelta di Marco: SIMULAZIONE COMPLETA (ogni giornata anche gli altri campionati, con il motore vero). Rischi: tempo per giornata, nazionali/U21, infortuni e statistiche delle altre rose, `closeSeason` (non va toccata: deve solo trovare partite già giocate). Consigliato Opus. Schermata da fare dopo: scelta nazione, divisione o coppa, con classifica, risultati per giornata e sorteggi. NON ancora iniziato.
- Lavoro 5: giocatori + soldi sia in acquisto sia in vendita; visite mediche non superate = affare saltato; offerte delle altre squadre solo a mercato aperto, anche per giocatori non in vendita, sempre rifiutabili.

Repo: https://github.com/MJ83-collab/Androcalcio. Si lavora su `main`; `feat/psicologo` va tenuto uguale. La release parte da sola al push su main quando la versione è nuova. Database: **versione 27**.

## COMANDO PER RIPARTIRE (14/12 sera, VALE QUESTO; sostituisce i precedenti; modello Sonnet)
> Riparti da report.md del repo Androcalcio: leggi "Coda del 14/12 sera". Controlla che l'ultima build di `main` sia verde. Inizia dal lavoro A. Chiedi prima di modificare.

### Coda del 14/12 sera (in ordine)
- A. 160 idee staff, 20 per 8 ruoli: elenco approvato in `idee_staff_nuove.md`. Costi ed effetti li sceglie Claude (scala delle prime 100), da confermare. Sonnet.
- B. Logo inventato e generato per ogni sponsor (stesso sponsor = stesso logo; base `LogoInventato`): contratti, cartelloni 2D/3D, pianta Stadio, maglie. Sonnet; Opus solo se i cartelloni 3D vengono male.
- Poi i 6 lavori (ordine proposto, NON ancora confermato):
  1. Classifiche, risultati e sorteggi di altri campionati e coppe. Sonnet.
  2. Cerca squadra o giocatore. Sonnet.
  3. Staff iniziale sì/no a scelta. Sonnet.
  4. Scuole calcio e affiliazioni più numerose. Sonnet.
  5. Mercato tipo PC Calcio 7: vendite aperte a tutte le squadre del mondo, squadre interessate che trattano prima con Marco e poi col giocatore, visite mediche, offerte con giocatori più soldi. Opus.
  6. Prima della partita: formazioni stile PC Calcio 6, poi in campo con overall e condizione, saltabili. Opus.
- Da chiedere prima dei 6 lavori: ordine 1-6; staff "già assunto" o "lo scelgo io"; scuole 20 disponibili, max 10, limite con la reputazione; giocatori + soldi in acquisto e in vendita; visite non superate = affare saltato; offerte solo a mercato aperto, anche per non in vendita, rifiutabili.
- Difetti visti nelle foto (lavoro 0, da confermare): titoli tagliati "Coppe europ…" e "Coppe sudamerican"; "Fisioterapisti" va a capo male; "Chiedi al vice" copre un giocatore; nei sorteggi andata e ritorno senza etichette.
- Nota: i lavori 98-101 sono già fatti (la riga "DA FARE" in "Stato attuale" è vecchia).

## COMANDO PER RIPARTIRE (modello **Sonnet**; Opus solo per motore, grafica 3D e animazioni)
> Riparti da report.md del repo Androcalcio: leggi "Stato attuale" e i lavori 96-97. Controlla che l'ultima build di `main` sia verde. Prossimi: lavori 98-101 (grafica ISS, Opus). Chiedi prima di modificare.

## Stato attuale (13/12)
- Lavoro 96 (0.9.125, Opus): Analista video, abitudini sui rigori. `engine/AbitudiniRigori.kt` (+test): ogni rigorista ha un lato preferito di tiro e ogni portiere di tuffo (ricavato dal giocatore, niente campi nuovi); il computer lo usa 60 volte su 100 (scelta di Marco). L'analista lo scopre (attendibile dal 55% al 95% secondo la bravura): aiuto 💡 sulla schermata del rigore (in partita e serie), righe nel report sull'avversario, consiglio del vice. Con "Decide il computer" i tuoi seguono l'analista 35 volte su 100. Solo partite della tua squadra. Costi del lavoro 95 confermati da Marco.
- Lavoro 97 (0.9.126): Marco: "la Valce era prima in B nel 2027/28 ma non è salita" (l'Albo dice Padova). Causa non trovata (le partite vecchie non si esportano). `closeSeason` NON toccata: `vm.chiudiStagione()` fotografa le classifiche (stesso calcolo di closeSeason) in `classifica_finale_<stagione>`, chiama closeSeason, poi `controllaFineStagione` confronta con Albo e campionato: se eri 1º e qualcosa non torna compare un avviso con i dati ("manda uno screenshot a Claude"). `engine/ArchivioClassifiche.kt` (+test). Nota: i contatori di carriera (c_*) sopravvivono a "Nuovo campionato" (voluto). Giocatori di 10-13 anni nella rosa di Marco: voluti.
- DA FARE (Marco 13/12, ok dato, tutto Opus), confronto con screenshot di ISS Deluxe: 98 grafica 3D come ISS (scritte e radar a metà grandezza; tutto schermo orizzontale = campo più largo, scelta A; prato a strisce marcate con grana fine; giocatori con contorno scuro e colori vivi; intro con titolo "ANDROCALCIO" originale in pixel art, niente grafica Konami); 99 esultanza visibile (la fascia "0 - 1" copre chi esulta: telecamera vicina e fascia piccola in alto); 100 dopo il gol tutti tornano nella loro metà in formazione, batte chi ha subito; 101 intervallo: escono nel tunnel, spogliatoi, rientrano e si schierano.
- Lavori in coda (richiesta del 10/12, uno alla volta con il suo ok; ordine 1,2,3,6,5,4): [1 fatto] Fisio una riga per giocatore; [2 fatto] 2 Carichi: condizione prima→dopo, giorni al pieno recupero, come recupera (e testo "Medio/Intenso" sbagliato); [3 fatto] giovani crescono anche senza mentore (mentore +25%); [6 fatto] più obiettivi, ognuno con bonus (crescita, recupero, cantieri, fama, staff 4,5-5 stelle più probabile); [5 fatto] sponsor sui cartelloni (3D, 2D, Stadio); [4 fatto] più attrezzi/squadre cantieri e migliorie varie. 7 (dopo il 4) Analista video più utile: dove calciano i rigoristi e dove si buttano i portieri avversari; comunicazione ai giocatori sul prossimo avversario e su dove migliorare; lo staff tiene conto di queste informazioni.
- Lavoro 95 (0.9.124): 5 attrezzi nuovi, 4 squadre di cantiere (fino a 8 cantieri insieme; tetto velocità macchinari 40% invariato) e 17 migliorie nuove. Costi ed effetti scelti da Claude, da confermare. Da provare. Resta solo il punto 7 (Analista video).
- Lavoro 94 (0.9.123): nomi degli sponsor anche sui cartelloni della telecamera diagonale 3D (`cartellonePiano`) e sulla pianta dello Stadio; sponsor del club elencati sotto la pianta; la vista 3D di Stadio e centro usa i tuoi sponsor. 2D e 3D laterale li avevano già. Prospettiva non verificata a schermo: da provare.
- Lavoro 93 (0.9.122): 47 trofei (18 nuovi), ognuno con un bonus (`engine/BonusObiettivi.kt`): crescita +3% (max 25), recupero a riposo +5% (max 30), cantieri -4% (max 25), reputazione +3 una volta, staff da 5 stelle +4% (max 30). Valgono anche per i trofei già sbloccati. Valori scelti da Claude, da confermare. Da provare.
- Lavoro 92 (0.9.121): Centro Pro > Giovani: crescita per partita senza piano 4%, con piano 6% + carico (0/1/2); il mentore moltiplica per 1,25 (`GestionalePro.probCrescita`). Valori base scelti da Claude, da confermare. Il +1 di fine stagione (Mentori) e closeSeason invariati. Da provare.
- Lavoro 91 (0.9.120): Centro Pro > Carichi mostra per ogni giocatore rischio, condizione oggi → domani, attività e motivo, giorni al 100% con solo riposo; testo corretto per Leggero/Medio/Intenso. Da provare.
- Lavoro 90 (0.9.119): Fisioterapisti, riga compatta per giocatore; toccandola compaiono TEST, PREVENZIONE, CARICO LEGGERO. Da provare.
- Da provare sul telefono: nuovi moduli e stili, "Le mie tattiche", consigli del vice (anche in partita e sul mercato), rosa e offerte da Squadre, Editor ("Più potenziale", "Ingaggi a 1").
- Domande aperte: nessuna (crescita -30%, soglia frecce 2 punti e ripristino ingaggi restano come sono).
- Regole: `closeSeason` non va toccata; verifica la build; `git pull --rebase`, poi `git push origin HEAD:main HEAD:feat/psicologo`; "sono al N di M lavori".

## COMANDO PER RIPARTIRE (14/12, vale questo; modello Sonnet, Opus per replay ed esultanze)
> Riparti da report.md del repo Androcalcio: leggi "Coda del 14/12". Controlla che l'ultima build di `main` sia verde. Punto 11 finito (11a-11e). Prossimo: prova sul telefono e correzioni; poi le domande "Da chiedere" (modello Sonnet; Opus solo per motore, 3D e animazioni). Chiedi prima di modificare.

### Coda del 14/12 (in ordine)
1. ✔ 2D a tutto schermo (lavoro 102).
2. ✔ Voti e condizione in partita, due colonne come FM.
3. ✔ Lite: spiegata, effetti scritti su ogni scelta, solo nei giorni di allenamento.
4. ✔ Tattica come FM: scambi tra compagni, sostituzione dalla panchina, senza cambiare ruolo e compito da soli.
5. ✔ Resoconto dopo partita: pro, contro, crescita.
6. ✔ Replay a tutto schermo con telecamera (lavoro 107).
7. ✔ Esultanze: più lunghe, pulite, con "Salta" (lavoro 107).
8. ✔ Idee giardiniere, fisio, marketing (lavoro 108).
9. ✔ Stampa più varia, aggressiva e ironica (lavoro 109).
10. ✔ Telecronaca scritta sincronizzata con l'azione (lavoro 110).
11. Tempo in giorni veri di calendario. Scelte di Marco (14/12): tutto in giorni (infortuni e squalifiche, cantieri, attese e scadenze, date al posto di "giornata N"); il giorno della partita è un giorno come gli altri. Piano a blocchi, build verde per blocco:
   - 11a (Opus, delicato: 137 punti in 36 file): `Player.injuredRounds` diventa "giorni di stop" (niente migrazione DB). Conversione una tantum dei salvataggi ×7 (chiave `inf_giorni`). Durate alla nascita ×7 ±2 (malattie 2-6 giorni). Altre squadre: `Medical.afterMatch` scala i giorni passati dall'ultima giornata (DateGiornate). Tua squadra: si scala ogni giorno (vivi1Giorno e prima della partita, chiave `inf_ultimo`), quindi in afterMatch 0. "Leggermente infortunato" = ultimi 3 giorni. Tutte le scritte "turni" → "giorni". Test su più stagioni.
   - ✔ 11b (lavoro 112, 0.9.141): squalifiche contate in partite (confermato da Marco), con data di rientro in Società > Disciplina e negli avvisi. La data può cambiare se si aggiunge un turno di coppa. ✔ 11a fatto (lavoro 111). Da provare.
   - ✔ 11c (lavoro 113, 0.9.142): cantieri in giorni (settimane di lavoro ×7), avanzano ogni giorno, mostrano la data di fine; salvataggi vecchi convertiti da soli. Aggiunto `inf_giorni` all'esportazione (11a: senza, un file importato moltiplicava di nuovo gli stop). Da provare.
   - ✔ 11d (lavoro 114, 0.9.143): risposta del club il giorno dopo; giocatore deluso, missioni osservatori (durate ×7) ed eventi del club (28 giorni) in giorni; salvataggi vecchi convertiti da soli. Restano in partite: sciopero ultrà, squalifiche. Conferenza e colloqui: ancora uno per partita. Da provare.
   - ✔ 11e (lavoro 115, 0.9.144): date al posto di "giornata N" in Home, Calendario, banner partita, scheda del giorno, Nazionali, Statistiche, promesse alla stampa. Da provare.
- Da chiedere: quali altre schermate FM delle foto del 14/12 vuole (pre-partita, statistiche giocatori e squadra, referto fisio, personalità, istruzioni attacco/difesa).

## Lavori 108-110 (14/12, Opus; 0.9.139 / 148; build e test verdi, da provare sul telefono)
- 108, le 100 idee (`engine/IdeeStaff.kt` +test, `ui/IdeeStaffScreen.kt`, sezione "Idee e iniziative" in Giardiniere, Fisioterapisti e Marketing). Tipi: servizi (costo mensile), strutture (una volta), azioni (una a stagione), scelte (la prima è sempre neutra), eventi (al cambio mese, 40% per ruolo, risposta in scheda e messaggio in posta; senza risposta sceglie il collaboratore), schede info (meteo, zone del prato, semaforo, storico, sagoma, fiducia, popolarità, mappa tifosi, diario, report). Soldi scalati sulla capienza (25.000 posti = 1). Bravura: effetti positivi ×(0,6 + bravura/100). Effetti veri: % infortuni e guarigione (Staffing.afterMatch, solo la tua squadra), atmosfera in casa (partite dal vivo), incasso e ricavi (mensili), tifosi, fiducia, clima, prato, popolarità (chiave nuova `popolarita`). Loghi inventati disegnati (LogoInventato). Attenzione: esiste già `engine/Iniziative.kt` (eventi del club): è un'altra cosa.
- 109, stampa (`engine/Giornale.kt`): 4 testate (classica, Gazzetta Feroce, Fatto Calcistico satirico, Voce della Curva), titoli a caso per tono e risultato, occhiello, editoriale firmato, pagelle pungenti, il peggiore nel mirino. Vecchi salvataggi leggibili.
- 110, telecronaca (`engine/CronacaLive.kt` +test, `LiveMatchScreen.kt`, `LiveWidgets.kt`): durante l'azione frasi su chi ha la palla, passaggi, recuperi, zona e tiro (al massimo una ogni 0,8 s a ×1); l'esito arriva quando la palla arriva. Frase anche sul campo in basso a sinistra (si vede a tutto schermo).
- Valori scelti da Claude, da confermare: costi ed effetti delle 100 idee, probabilità eventi 40%.

## Lavoro 107 (14/12, Opus; 0.9.136 / 145; build e release verdi, da provare sul telefono)
- Replay (`ui/Replay.kt`, `engine/RegiaReplay.kt` +test): a tutto schermo in orizzontale, senza bande nere. Regia automatica: larga (TV) sull'azione, dietro chi tira quando parte il tiro, poi seconda visione da sola al rallentatore ×½, vicina, da 2,5 s prima del tiro ("MOVIOLA"). Pulsante 🎥: Auto → ISS → TV → Alta → Dietro → Vicina (solo per quel replay). Pulsante 2D/3D solo per il replay. Comandi in basso che si nascondono dopo 3,5 s (tocca il campo per rivederli); "Salta replay" sempre in alto a destra. Scelte di Marco: cambio automatico + pulsante manuale.
- Esultanza (`engine/Esultanza.kt` +test, `ui/Manga.kt`, `Pitch3D.kt`, `LiveMatchScreen.kt`): 8 s (scelta di Marco) in tre fasi. Corsa (0-2,5 s): corre il marcatore a braccia alzate, i 6 compagni più vicini partono uno dopo l'altro. Arrivo (2,5-5 s): gesto del marcatore e oggetti. Finale (5-8 s): gesto di gruppo e scritta. Gli altri compagni applaudono sul posto, gli avversari si fermano a testa bassa. Telecamera 3D sul marcatore: larga nella corsa, più vicina nel finale. Pulsante "Salta ⏭" in basso a destra: salta solo l'esultanza, il replay parte lo stesso (scelta di Marco). Corsa un po' più lenta (da 13 a circa 11,5 m/s).
- Valori scelti da Claude, da confermare: 6 compagni nel gruppo, partenze ogni 0,3 s, tempi delle fasi, zoom 1,6→2,3.

## Lavori 103-106 (14/12, Sonnet; 0.9.135 / 144; build e release verdi, da provare sul telefono)
- 103: pulsante "Voti e condizione" in partita, due colonne (ui/VotiLive.kt). Il voto cambia solo con gol, assist, cartellini e rigori.
- 104: lite solo nei giorni di allenamento (1,5% al giorno, 3% con clima sotto 45, pausa 30 giorni), con causa ed effetti scritti. La multa (5% di un mese a testa) ora toglie davvero i soldi: scelte mie, da confermare.
- 105: scambi e panchina in Tattica FM. Ruolo, compito, marcatura e posizione restano al posto in campo (Istruzioni.posti, Lineup.postiFissi). Cambiando modulo i posti si azzerano.
- 106: resoconto dopo partita con pro, contro e crescita (engine/Resoconto.kt).
- Prossimo: punti 6 e 7 con Opus, poi 8-11 con Sonnet. Delega di Marco valida solo per la sessione del 14/12 mattina.

## Lavoro 102 (14/12, Sonnet; 0.9.131 / 140; da provare)
- 2D a tutto schermo: telefono in orizzontale, solo campo, risultato nell'angolo, comandi in alto (pausa, 3D, ⤡).
- In coda, ok di Marco (ordine): voti e condizione in partita; lite spiegata con effetti, solo nei giorni di allenamento; tattica come FM (scambi, panchina); resoconto dopo partita (Sonnet); replay a tutto schermo; esultanze (Opus). Idee giardiniere/fisio/marketing: da approvare.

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
## Lavoro 42 (07/12, Opus; 0.9.45; da provare sul telefono)
- Fotografi (12, inginocchiati dietro le porte con macchina e flash) e due guardalinee con bandierina che seguono l'azione, nel Campo3D (non nel campo di allenamento).
- Stadio e centro (MigliorieScreen): pulsanti "Vista 2D" / "Vista 3D". Stadio3D: telecamera che scorre, migliorie disegnate in 3D (Pitch3D.struttureStadio: curve nord/sud, anello superiore, skybox, tribuna coperta e copertura totale, maxischermo, torri faro e LED) e gru gialle sui cantieri. Centro3D: slalom tra i coni, torello 5 contro 2, portiere se c'è il campo portieri, prato ottimo col sintetico.
- Campo3D: nuovi parametri strutture, cantieri, allenamento, coni.

## Lavoro 41 (07/12, Opus; 0.9.44; da provare sul telefono)
- Calcio sincronizzato: impatto del gesto HD a 0,6; calci rilevati dopo la partenza della palla si vedono dall'impatto (0,58→1); nella scena del tiro impatto a 0,43 riallineato. Intro: gesto da -0,6 s a +0,8 s rispetto alla partenza della palla.
- Intro: tiro a 1,2 m all'angolo che entra e finisce in fondo al sacco (x 1,016); rete che si gonfia di più (sacca più visibile).
- Proporzioni ISS (foto di Marco): pallone più piccolo (raggio 0,2 m), giocatori più pieni (arti ×1,25, spalle 0,24, testa 0,14), porta più grande come in ISS (alta 3,2 m, larga 7,8 m, profonda 2,8 m, pali spessi con ombra, rete più bianca).
- Sonoro intro: niente più intro.wav; battito del cuore (nuovo res/raw/sfx_cuore.wav, Suoni.Effetto.CUORE) sempre più veloce fino al tiro, tensione del pubblico, fischio, tiro, rete + boato + coro, urlo a caso del tiratore (sintesi vocale), poi "Androcalcio!".

## Lavoro 40 (07/12, Opus; 0.9.43; da provare sul telefono)
- 20 migliorie grafiche HD (scelte di Marco: colori NON limitati; animazione continua ≥30 fps; esultanze ISS in più).
- Campo: scacchi più netti, grana sempre, righe sottili (0,13 m, min 1,5 px), rete più fitta (28×9) che ondeggia sul gol. Cartelloni con scritta a pixel (monospace senza antialias).
- Giocatori: ombra ISS corta e scura in diagonale, contorno nero pieno, numero sulla schiena con font pixel 5×7 (ui/components/PixelFont.kt), 5 acconciature (corti, rasati, lunghi, ricci, cresta), polvere ed erba su scivolate e tiri.
- Palla: scia sui tiri forti (Animazioni.Memoria.bv > 13 m/s). Esultanze ISS: ISS_PUGNO, ISS_GINOCCHIA, ISS_CAPRIOLA, ISS_AEREO, ISS_SALTI.
- Scritte: TestoIss ora disegna il font pixel 5×7 con bordo viola (risultato, orologio, nomi); scritta GOAL gigante che attraversa lo schermo; "◉ REPLAY" lampeggiante nel replay; radar con puntini tondi; tendina a strisce nere su gol, intervallo e fine (LiveMatchScreen).

## Lavoro 39 (07/12, Opus; 0.9.42; da provare sul telefono)
- Intro 0.9.41 pessima (screenshot di Marco): telecamera troppo vicina, solo prato e righe, giocatori fuori schermo, notte scura.
- Campo3D ora ha sempre le proporzioni dello schermo ISS (256/224), centrato con bande nere a tutto schermo (BoxWithConstraints). Focale di nuovo sulla larghezza. Anche il riquadro della partita è 256/224 (prima 1,45).
- Intro: di giorno, zoom 1,0-1,1 (distanza ISS), con le scritte ISS (bandiere, risultato ITALIA-BRASILE, minuto 90'+4, nomi, radar).

## Lavoro 38 (07/12, Opus; 0.9.41)
- Marco: "pixel art, ma HD". Risoluzione della scena raddoppiata: circa 512×448 (prima 256×224), pixel netti ma più fini.

## Lavoro 37 (07/12, Opus; 0.9.40; da provare sul telefono)
- Marco: riferimento = foto di ISS Deluxe (SNES), non più il video in diagonale. Nota: il suo screenshot dell'intro era ancora della versione vecchia (stesso file di prima).
- Telecamera di nuovo ISS (yaw 0, taglio -0,62, vista 15 m, altezza 46, 8 m oltre la linea vicina).
- Proporzioni ISS: focale = max(larghezza, altezza × 256/224), così sul telefono in verticale il giocatore è alto circa 1/7 dello schermo come sullo SNES.
- Pixel art: Campo3D disegna la scena in un'immagine di circa 256×224 (CanvasDrawScope su ImageBitmap) e la ingrandisce con FilterQuality.None. Contorno dei giocatori di almeno 1 pixel. Tolti i fotografi-rettangolo. Zoom dell'intro ridotti.

## Lavoro 36 (07/12, Opus; 0.9.39; da provare sul telefono)
- Intro rifatta "spettacolare" (IntroScena.kt): finale di notte, 90'+4. Primo piano del rigorista che sistema la palla, battito rosso ai bordi, "RIGORE!", rincorsa, tiro al rallentatore con i flash dei fotografi, portiere che si tuffa dalla parte sbagliata, scossa al gol, bande cinema che si aprono, festa (compagni che corrono e saltano), coriandoli, fuochi e raggi di luce dietro il titolo. Stessi tempi dell'audio.
- Tuffo del portiere ora con il giocatore HD (rollio dello scheletro), così tutti i giocatori hanno lo stesso stile.
- Stadio 3D per la telecamera in diagonale (Pitch3D.stadio3D): tribune a gradoni con pubblico che salta e cartelloni, solo sui lati visti di fronte. Niente fotografi-rettangolo con questa telecamera.

## Lavoro 35 (07/12, Opus; 0.9.38; da provare sul telefono)
- Marco: giocatori "manichino", animazioni legnose. Base = suo video (gioco SNES con telecamera alta in diagonale), ma in HD e fluido.
- Nuovo giocatore ui/components/AtletaHD.kt: scheletro 3D vero proiettato dalla telecamera (anca, ginocchio, caviglia, punta; spalla, gomito, mano; busto inclinato; testa con viso e capelli secondo la direzione). Cilindri sfumati con luce dall'alto a sinistra, bordo morbido, ombra sfumata, numero sulla schiena quando dà le spalle. Piedi sempre a terra: il rimbalzo nasce dalle gambe. Gesti: calcio, passaggio, colpo di testa, scivolata, presa, attesa, marcatura. Il tuffo resta il vecchio disegno.
- Animazioni.Stato.ang: direzione del corpo che gira piano (7 rad/s, 14 nei gesti): niente viste a scatti.
- Telecamera (Prospettiva): yaw 0,6 rad (campo in diagonale), alta 44 m, 27 m indietro, 17 m di vista; prof() per l'ordine di disegno. Senza tribune con la telecamera ruotata; strisce solo trasversali.
- Grafica Bassa: colori pieni senza sfumature.

## Lavoro 34 (07/12, Opus; 0.9.37; da provare sul telefono)
- Azioni giocabili (lavori 9 e 10, scelta di Marco: occasioni giocabili, in attacco e in difesa).
- Motore: LiveMatch.azioniGiocabili; ogni occasione della partita dal vivo si ferma in azioneInAttesa; risolviAzione(esito, marcatore): 0 gol, 1 parata, 2 fuori, 3 palla persa/recuperata, -1 computer. finished e fischio finale aspettano le scelte in sospeso. runToEnd torna automatico.
- UI: ui/AzioneGiocabile.kt, 4 contro 4 più portiere sul Campo3D. Croce a sinistra; X tiro/scivolata, B passaggio, A pallonetto, Y corsa (tenere), R cambia difensore, L = decide il computer. 14 secondi.
- Menu pre-partita: "Gioca in 3D" attivo (ModoPartita.giocaTutto). "Simula in 3D": tasto 🎮 Entra/In campo nella barra della partita per entrare e uscire.
- Qualità del tiro: distanza, difensore davanti, mira con la croce; base = pGoal del motore.

## Lavoro 33 (07/12, Opus; 0.9.36; da provare sul telefono)
- Fisica della palla (lavoro 4, PallonePista in Manga.kt): attrito sui passaggi rasoterra (parte forte, rallenta), palla alta con rimbalzo basso prima del controllo, effetto laterale su lanci, cross e punizioni (deriva dx/dy disegnata, rientra sul punto d'arrivo). I tiri restano a velocità costante per i tempi del portiere.

## Lavoro 32 (07/12, Opus; 0.9.35; da provare sul telefono)
- Portiere (lavoro 6, Manga.kt): dopo una parata tiene la palla ("PRESA DEL PORTIERE") e rinvia, lungo o corto con le mani; dopo un tiro fuori c'è la rimessa dal fondo dall'area piccola.
- Calci piazzati (lavoro 7): rigore, angolo e punizione partono da palla ferma con la scritta. Angolo: cross alto in area poi tiro di testa. Punizione: barriera di 4 difensori a circa 9 m, tiro a giro sopra.
- Scritte del campo 2D tradotte in inglese. Solo scena: risultati invariati. closeSeason non toccato.
- Restano Opus: 4 fisica palla, 9 tasti a schermo, 10 modalità mista.

## Lavoro 31 (07/12, Sonnet; 0.9.34; da provare sul telefono)
- Voce del telecronista in inglese (CommentoVocale.fraseEn, TTS in inglese se la lingua è inglese).
- Opzioni > Obiettivi: sezione "La tua carriera" (stagioni, titoli, coppe, vittorie %, gol, derby) e "Album dei gol" (ultimi 40 gol della tua squadra, salvati in Stato album_gol).
- Delle 12 migliorie, 1 meteo, 5 rinnovi, 6 obiettivi giocatori, 7 leggende, 8 notte, 9 marcatori con volto, 11 tutorial, 12 sfide esistevano già. 4 (notifica) non fatta: la partita gira solo con l'app aperta.
- Restano Opus: 6 portiere completo, 7 angoli e punizioni, 4 fisica palla, 9 tasti a schermo, 10 modalità mista.

## Lavoro 30 (07/12, Opus; 0.9.33; da provare sul telefono)
- Rigori giocabili in partita (lavoro 11): nella partita dal vivo, a ogni rigore per o contro la tua squadra la partita si ferma (LiveMatch.rigoreInAttesa). Scegli Sinistra/Centro/Destra (tiro o tuffo) o "Decide il computer".
- Esito: fuori = 35% degli errori del rigorista; stesso lato = parato 60% (centro 80%). Media gol circa 72%.
- runToEnd rimette i rigori automatici. Dialogo: RigoreLiveDialog in RigoriUi.kt. closeSeason non toccato.
- Prossimi Opus: 6 portiere completo, 7 angoli e punizioni, 4 fisica palla, 9 tasti a schermo, 10 modalità mista.

## Lavoro 29 (07/12, Sonnet; 0.9.32; da provare sul telefono)
- Traduzione del motore: telecronisti (88), eventi partita (63), meteo (61), giornale e conferenza (70), eventi dello spogliatoio (204). File ui/TraduzioniEn{Tele,Live,Meteo,Giornale,Eventi}.kt.
- Traduci() ora: toglie gli spazi, traduce una frase alla volta, usa i modelli con {}.
- Restano: Annunci, Giovanili, Mercato (testi del motore), voce TTS (resta italiana).

## Lavoro 28 (07/12, Sonnet; 0.9.31; da provare sul telefono)
- Traduzione a modelli: Traduzioni.en ora capisce {} come "qualunque testo" (nomi, ruoli, cifre), con cache. File ui/TraduzioniEnModelli.kt: 218 frasi con nomi e numeri (es. "Ruolo di {}").
- Restano in italiano: testi del motore (cronache, notizie, commenti), testi composti con + e liste di nomi.

## Lavoro 27 (07/12, Sonnet; 0.9.30; da provare sul telefono)
- Grafica 3D Bassa/Media/Alta in Opzioni (Grafica in Vista3D.kt): bassa toglie grana, bandierine e fotografi; media toglie i fotografi.
- Salvataggio cloud: esporta/importa esistono già e permettono Google Drive dal selettore; aggiunto il testo di aiuto.
- Sala stampa (17) e scouting con rapporti (18) esistevano già: non rifatti.
- Decisione di Marco: rigori giocabili (11) con Opus, modifica al motore.
- Resta: traduzione inglese a blocchi (16); poi Opus: 4, 6, 7, 9, 10, 11.

## Lavoro 26 (07/12, Sonnet; 0.9.29; da provare sul telefono)
- Telecronaca più ricca (CommentoVocale.kt): più frasi per gol, parate, errori.
- Moviola nel replay del gol (Replay.kt): pausa, avanti/indietro di 1 s, velocità x1, x1/2, x1/4.
- Intro con rigore in 3D (IntroScena.kt, ScenaRigore3D); Campo3D ora accetta focus e zoom.
- Ingresso delle squadre in 3D (ScenePrePartita.kt, IngressoSquadre3D): le due squadre escono in fila e si schierano.
- Restano (Sonnet): 11 rigori giocabili (serve il motore), 17 sala stampa, 18 scouting, 19 grafica, 20 cloud, resto traduzione.
- Poi decidere con Marco gli Opus: 4, 6, 7, 9, 10.

## Lavoro 25 (07/12, Sonnet; 0.9.27 e 0.9.28; da provare sul telefono)
Marco ha chiesto: lingua IT/EN, menu prima della partita, tutte le migliorie Sonnet della lista di 20 (poi si decidono quelle Opus: 4 fisica palla, 6 portiere, 7 angoli, 9 giocare con i tasti, 10 modalita mista).
- 0.9.27 Lingua (ui/Lingua.kt, SceltaLingua.kt): scelta con bandiere la prima volta (prefs lingua, lingua_scelta), cambio in Opzioni (riga "Lingua"). TUTTI i file ora importano `it.androcalcio.ui.components.Text` (wrapper in ui/components/Tr.kt, 70 file): in inglese traduce con ui/Traduzioni.kt (frase uguale, oppure modello con numeri `{}`). Un testo nuovo va scritto in italiano e aggiunto in TraduzioniEnNuove.kt (EN_NUOVE). Build verde.
- 0.9.28 Dizionario: circa 1.230 frasi fisse (TraduzioniEnUi1-5.kt). NON tradotti: i testi con variabili ($) (circa 8.000), i testi generati dal motore (telecronaca, notizie, eventi), le frasi con virgolette o a capo dentro. Chiavi con \" non combaciano. Da fare a blocchi.
- Menu prima della partita (CalendarioScreen): Simula partita / Simula in 2D / Simula in 3D / Gioca in 3D (in arrivo, disattivato: Opus).
- Scene: telecamera che stringe sul marcatore dopo il gol (Prospettiva.zoomForzato), compagni a braccia alzate e salti, bandierine d'angolo e fotografi dietro le porte (Pitch3D), colpo di testa in due (Animazioni).

## Lavoro 24 (07/12, Opus; 0.9.26 / 35; da provare sul telefono)
Dalla prova della 0.9.25: pubblico troppo invadente (copriva campo e tabellone), palla non al centro dopo il gol, grafica da avvicinare a ISS Deluxe (video di 32 minuti mandato da Marco: il pubblico non si vede mai; dopo il gol rete, risultato grande, esultanza a braccia alzate, calcio d'inizio).
- Pubblico (LiveMatchScreen, stato `pubblico`): solo 3 secondi dopo il gol (scelta di Marco). Tolto dal replay.
- Calcio d'inizio (Manga.rememberPalla): dopo il gol, finita la pausa, `sim.ferma("CALCIO D'INIZIO", centro, 2 s)` e passaggio corto indietro della squadra che ha subito.
- Grafica 3D: prato verde piu' acceso a scacchi (strisce trasversali + fasce lungo il campo), grana piu' fitta; porta con rete bianca a quadretti e reti laterali; telecamera piu' vicina (vistaMetri 18 -> 15); giocatori piu' pieni (busto, gambe, braccia e testa piu' larghi, contorno piu' sottile, lato in ombra e riflesso sulla spalla); risultato grande "X - Y" su fascia azzurra nei primi 3 s dell'esultanza (3D).
- Richiesta nuova di Marco, DA FARE dopo la prova: intro in 3D prendendo spunto dal video (il video parte a partita in corso: chiedere a Marco cosa deve succedere nell'intro).
- I risultati non cambiano.

## Lavoro 23 (07/12, Opus; 0.9.24 / 33 e 0.9.25 / 34; da provare sul telefono)
Richiesta di Marco dopo la prova della 0.9.23: giocatori statici, portiere che "vola", poco realismo; modello ISS Deluxe (foto mandate da Marco). Piano in 5 passi deciso con Marco: 1) pubblico e tutto schermo, 2) giocatori reattivi, 3) portiere, 4) fisica della palla, 5) animazioni.
- 0.9.24: pubblico (Spalti) solo durante l'esultanza del gol e nel replay. Tasto "⛶ Tutto schermo" (SchermoPartita.intero): via barra in alto, tabellone, vice e cronaca; restano campo, 2D/3D, "⤡ Riduci", telecronaca, pannello aperto, velocità e tasti. Indietro = riduci. MangaPitch(riquadro), Campo3D(riempi).
- 0.9.25: gioco continuo nei minuti senza episodio (rememberPalla: conduzione + passaggio in ciclo finché cambia minuto; si ferma in pausa con inPausa; mai nell'area avversaria). La squadra col pallone è "in attacco" (prima spinta 0 = nessun pressing né smarcamento). Cervello usa la palla vera (bx, by), non quella ritardata.
- 3D (Atleta3D): busto avanti in corsa; da fermi respiro; guardano la palla; difensore vicino alla palla in posizione d'attesa; duello (Animazioni.marca/protegge): spalla e trattenuta, portatore che protegge; secondo anello blu sotto il difensore che va sul portatore.
- Portiere: attesa piegato con braccia avanti; PRESA al posto del tuffo automatico; tuffo della scena (ScenaTiro.STACCO/ATTERRA/REAZIONE/DURATA 3,2 s): stacco, volo basso lungo la linea di porta (direzione presa dalla prospettiva, almeno 55° di inclinazione), a terra, poi gol = in ginocchio con le mani in testa, parata = pugno al cielo, palla alta = salto (Tiro.alto). Anche nel 2D (volo con ombra, palla tra i guanti, mani in testa o pugno alzato).
- Dal manuale e dalle guide di ISS Deluxe (richiesta di Marco), da usare nei passi 4-5: contrasti = accompagnamento (gli cammini a fianco e lui perde palla), contrasto col piede da davanti (inciampa), scivolata (da dietro quasi sempre giallo), spallata/body check; passaggio rasoterra, pallonetto corto e lungo, tiri ad effetto, uno-due, filtrante; finta, tacco (pallonetto sopra la testa), rovesciata e tiro al volo solo dopo cross corti; portiere: presa alta e bassa, esce sui cross al centro, alza sopra la traversa, respinge di pugno, a volte si lascia sfuggire la palla (respinta); CPU: cross al centro e "hit and run" (tiro di lato, tuffo, respinta, ribattuta); sui calci d'angolo tutti fermi e marcati, chi colpisce va sul secondo palo o al centro dell'area piccola.
- I risultati non cambiano (solo disegno e movimenti). Prossimi: 0.9.26 fisica palla (velocità realistiche, rimbalzi, frecce su angoli e rimesse), 0.9.27 animazioni (colpo di testa in due, scritta CALCIO D'ANGOLO, fotografi, bandierina, cartelloni).

## Lavoro 22 (06/12, Opus; 0.9.22 / 31; da provare sul telefono)
- Crash del 04/12 `IllegalStateException: Couldn't read row 908 ... CursorWindow` nel Mercato: `market()` con ruolo "%" leggeva tutti i giocatori (più di 2 MB) mentre il gioco scriveva sulla tabella.
- Correzione: `@Transaction` su `market`, `matches`, `goals`, `albo`, `teams`, `allPlayersFlow`; Mercato limitato ai migliori 400 (`LIMIT 400`).
- Nuovo `Flow.sicuro()` nel ViewModel prima di ogni `stateIn`: riprova 3 volte, poi salva l'errore e mostra un avviso invece di chiudere l'app. Ogni nuovo `stateIn` va scritto come `.sicuro().stateIn(...)`.
- Controllo crash del resto del codice (`!!`, liste vuote, `nextInt(0)`): nessun altro crash certo.

## Lavoro 21 (06/12, Opus; 0.9.21, uscito con la 0.9.23 / 32; da provare sul telefono)
• 0.9.23: le release 0.9.21 e 0.9.22 non sono uscite: il compilatore Kotlin finiva la memoria (OutOfMemoryError) solo nel workflow Release. Alzata la memoria in gradle.properties (Gradle 4 GB, Kotlin 3 GB). Attenzione: due chat hanno lavorato insieme sul repo (Lavoro 21 e 22): prima di ogni push fare `git pull --rebase`.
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


## Lavoro 50 (07/12 notte, Sonnet; 0.9.56 / 65; da provare sul telefono)
- Traduzione inglese del Centro Pro: ui/TraduzioniEnPro.kt (EN_PRO, registrato in Traduzioni.TUTTE): schede, testi di GestionalePro (fasce, carichi, piani, punti deboli, consiglio del vice, promesse, nazionali, eventi, reazioni social), discorso all'intervallo, mappa di calore e avvisi del ViewModel. Test ui/TraduzioniProTest.
- 0.9.58-0.9.59 (0.9.58 rossa per un test sbagliato): ui/TraduzioniEnMercato.kt (EN_MERCATO): trattative, fair play, giovanili, scouting, staff, annunci, offerte (circa 100 frasi) + TraduzioniMercatoTest. Attenzione: un modello che finisce con {}. inghiotte anche le frasi dopo; per messaggi di più frasi scrivere il modello dell'intero messaggio.
- Ancora NON tradotti: circa 350 altri avvisi del ViewModel (AndrocalcioViewModel.kt, controllare con la lista dei testi non tradotti), i commenti social ex.social, il nome degli agenti.
- 0.9.57: zoom dell'intro ridotto (IntroScena, moltiplicatore 1,45 → 0,85) per vedere tutta la porta e il portiere (richiesta di Marco 07/12). Se è ancora troppo vicino/lontano, cambiare solo quel numero.
- closeSeason non toccata.

## Lavoro 52 (08/12 notte, Opus; 0.9.62-0.9.66 / 71-75; da provare sul telefono)
Le sei migliorie Opus rimaste, una per versione, tutte con build verde.
- 2 Clip 3D dell'osservatore (0.9.62): engine/ClipScout.kt (+test) sceglie il punto forte (tiro, freddezza, dribbling, filtrante, testa, velocità, contrasto, parata) e calcola 6 s di scena; ui/ClipScoutUi.kt con Campo3D. Tasto "▶ Clip" nei rapporti del Centro scouting (solo giocatori osservati).
- 6 Lavagna tattica (0.9.63): engine/Lavagna.kt (+test) usa Cervello.applica per 4 fasi (difesa bassa, pressing, costruzione, attacco) con modulo, pressing, linea, ampiezza; ui/LavagnaUi.kt: lavagna di ardesia, animata o ferma su una fase, frecce dei movimenti, disegno col dito. Tasto in Tattica FM. Mentalità fissa "equilibrata" (Tattica FM non la riceve).
- 7 Calci piazzati personalizzati (0.9.64): engine/PiazzatiPersonali.kt (+test): angolo (primo palo, secondo palo, centro, corto, al limite), punizione (diretta, cross, due tocchi), uomo di riferimento. Fattore 0,85-1,15 sulla probabilità secondo l'adattamento; con il cross segna il riferimento e l'assist va al battitore. Solo la tua squadra (LiveMatch homePiazzati/awayPiazzati; prefs "piazzati_personali"). Scena e TipoGol seguono lo schema. Tasto in Tattica FM.
- 11 Telecamere (0.9.65): ISS, TV, Alta, Dietro (alle spalle di chi attacca), Vicina; tasto 🎥 accanto a 2D/3D (Telecamera in Vista3D.kt, prefs "telecamera"). Rigori/punizioni, intro ed esultanza restano con la telecamera ISS.
- 14 Parate giocabili (0.9.65): LiveMatch.parataInAttesa sui tiri in porta degli avversari (numero del motore già estratto); 4 s per scegliere il tuffo con le frecce; indovinare dimezza il gol, sbagliare lo moltiplica per 1,25 (a caso la media non cambia: ParateGiocabiliTest). Tasto 🧤 "Parate" nella partita (prefs "parate_giocabili").
- 18 Soste per le nazionali (0.9.66, scelte di Marco): si parte a metà agosto, Natale 1 settimana, soste prima delle giornate 2, 7, 12, 30 (23 ago, 4 ott, 15 nov, 4 apr; scelte perché nessuna coppa giochi durante la sosta), fine verso il 6 giugno. Le nazionali giocano 2 partite nella sosta (registrate con turno 1000+, U21 2000+): i convocati NON saltano più il club. Al rientro (Nazionali.rientro): stanchezza (di più se viaggio intercontinentale), 4% infortunio, morale +, 8% +1 abilità sotto i 28 anni. Amichevole del club durante la sosta (tasto nel Calendario, una per sosta, con chi non è convocato). closeSeason non toccata (legge Nazionali.DATE, che ora vale DateGiornate.SOSTE). Aggiornati i test sulle date (TurniTest, StagioniDiFilaTest, ExtraTest, DateGiornateTest).
- Da verificare sul telefono: carriere già iniziate cambiano le date delle giornate future (il giorno salvato non torna indietro: CalendarioGiorni.oggi); telecamere Alta e Dietro (mai viste); clip e lavagna su schermi piccoli.

## Lavoro 51 (07/12 notte, Opus; 0.9.60-0.9.61 / 69-70; da provare sul telefono)
Da un video di ISS Deluxe (7 tipi di gol) e dalle richieste di Marco. Risultati del motore invariati (solo scena e racconto).
- engine/TipoGol.kt (+TipoGolTest): 17 tipi di conclusione (rasoterra, a giro, da fuori, pallonetto, testa, tuffo di testa, rovesciata, sforbiciata, al volo, tacco, ribattuta, tap-in, dribbling sul portiere, punizione, gol olimpico, rigore, cucchiaio). Scelto in modo fisso dall'evento (minuto, giocatore, punto): uguale in scena, replay, voce, telecronisti e scritta GOAL. Autogol NON fatto (il motore dà il gol a un giocatore preciso).
- Telecronaca nel merito: CommentoVocale (IT/EN), Telecronisti (reazione della prima voce), Telecronaca.reazione. Traduzioni in ui/TraduzioniEnTipoGol.kt.
- Scena (Manga.kt rememberPalla): cross dal fondo che arriva alto senza rimbalzo (passa(quotaArrivo)), tiro dall'aria (tira(z0)), ribattuta (prima parata poi tap-in), dribbling sul portiere, pallonetto, da fuori, gol olimpico dalla bandierina, cucchiaio. Gesti nuovi in Animazioni/AtletaHD: ROVESCIATA, SFORBICIATA, TUFFO_TESTA, VOLEE, TACCO (ScenaTiro.Tiro.tipo, gestoTipo, acrobazia). Nel 2D compare la scritta del tipo.
- Arbitro e guardalinee (engine/Arbitri.kt +ArbitriTest): arbitro che corre in diagonale 8-12 m dietro e di lato all'azione (prima stava 7 m verso lo schermo, spesso fuori inquadratura); braccio alzato al fischio, cartellino giallo/rosso mostrato, braccio teso sulla punizione. Guardalinee in linea col penultimo difensore, bandierina alzata sul fuorigioco. 2D e 3D.
- Grafica come il video: scritta GOAL su fascia azzurra con lettere che cambiano colore, nome del marcatore, "N GOAL" e tipo di gol, poi il risultato (Hud3D.gol); cerchio arancione dove cade la palla alta (PallonePista.caduta); neve a mucchietti sul prato; frecce blu per mirare nel rigore giocabile (RigoriUi.FrecceMira, si toccano).
- Audio: res/raw/folla_loop.ogg = 60 s presi dall'mp3 dello stadio di Marco (da 3:03), con dissolvenza per ripetersi senza stacchi; tolto folla_loop.wav; tools/genera_musica.py non lo rigenera più. Se il volume è troppo alto/basso: volumeFolla in LiveMatchScreen.
- Da verificare sul telefono: pose delle acrobazie (rovesciata e sforbiciata sono le più difficili), distanza dell'arbitro, densità della neve (prestazioni su Grafica Bassa).

## Lavoro 43 (07/12, da provare sul telefono)
• 0.9.46/0.9.47 "Centro Pro" (0.9.46 non compilava: manca import `items`, corretto in 0.9.47) (menu Home, tessera "Centro Pro"; engine/GestionalePro.kt, ui/CentroPro.kt, test GestionaleProTest). Dieci schede:
  1 Dati avanzati (stime di tiri, xG, passaggi chiave, recuperi; mappa dei tiri). 5 Fair play (monte ingaggi contro tetto, fasce, multa prevista, contratti da tagliare: solo avviso, nessuna multa applicata). 8 Carichi (Leggero/Medio/Intenso e rischio infortunio per giocatore). 9 Giovani (piano Tecnica/Fisico/Mentalità + mentore veterano: dopo ogni tua partita probabilità di +1 abilità; in AndrocalcioViewModel.proDopoPartita). 10 Avversario (punti deboli e consiglio del vice). 4 Contratti (recompra +25%, riscattabile da Centro Pro; la rivendita resta nel Mercato). 16 Stampa (promesse con scadenza: mantenute +fiducia/tifosi, tradite −). 15 Social (umore dei tifosi e commenti). 17 Carriera (titoli, offerte, interesse nazionali; apre Dirigenza e Nazionali). 19 Eventi stadio (concerto, festa, torneo, tour: una volta a stagione, incasso o perdita).
• 13 Discorso all'intervallo in partita (Carica/Calma/Duro/Fiducia): cambia il morale dei titolari, nel match e nel database.
• 12 Statistiche live: aggiunta la mappa di calore della squadra nel pannello "Stat".
• closeSeason non toccata. Non fatte (richiedono Opus): 2 scouting con video, 6 lavagna tattica, 7 calci piazzati personalizzati, 11 telecamere multiple, 14 parate giocabili, 18 calendario con soste nazionali. Testi nuovi non ancora tradotti in inglese.

## Lavoro 44 (07/12, Opus; 0.9.48; da provare sul telefono)
- Intro: due squadre a caso tra tutte quelle del gioco (assets/squadre.json), con i colori di maglia; stemmi (Crest) al posto delle bandiere (Hud3D.stemmi); risultato 1-0 dopo il gol.
- Gol dell'intro: la palla dentro la porta si disegna prima di pali, traversa e rete (Campo3D, pallaInPorta), così non sembra più sulla traversa; arriva al fondo della rete, la spinge mentre si gonfia, cade e rimbalza.
- Esultanza dell'intro a caso tra tutte quelle del gioco (Esultanza.Tipo, poseMarcatore/poseCompagno). Con focus dato, la festa non sposta più la telecamera.
- Valceresio → Valce (squadre.json, rose_fisse.csv, Rivalita, Stemmi, RoseFisse). Carriere salvate: Room Callback.onOpen aggiorna teams e albo. Lo stemma di Valce cambia disegno (deriva dal nome).

## Lavoro 45 (07/12, Opus; 0.9.49; da provare sul telefono)
- Intro con le proporzioni delle foto di ISS: giocatori 1,45 volte più grandi (zoom dell'intro), campo a tutto schermo senza bande nere (Campo3D proporzioniIss = false), scritte in alto più piccole (Hud3D.scala 0,6).
- Pallone più piccolo ovunque (raggio 0,15 m, circa 1/6 del giocatore). Pixel della scena calcolati sull'area (kPix), così anche un riquadro alto resta circa 512×448.
- Calendario: tutta la pagina scorre (prima la lista delle partite restava tagliata).
- Partita 3D: ora come l'intro (Marco 08/12, lavoro 69).

## Lavoro 46 (07/12, Opus; 0.9.50; da provare sul telefono)
- Velocità della partita dal vivo (scelta di Marco: ×1 come ISS, le altre in proporzione). MangaPitch(ritmo) e rememberPalla(scalaTempo): ×½ = 0,5, ×1 = 1, ×2 = 2, ×4 = 4 su corsa, palla, fischi e pause; esultanza a tempo vero; ×20 = veloce senza animazioni (prima ×4 era già "veloce").
- Velocità di base a ×1: corsa max ~10 m/s (vmax 0,095, prima 0,16 = 17 m/s), esultanza 0,13; passaggi 0,24 (~25 m/s, prima 1,1 = 115 m/s), passaggi corti/ripartenze 0,2, cross 0,2, tiri 0,35/0,33 (~35 m/s), rinvii 0,2.
- L'orologio aspetta la fine dell'azione (vm.azioneInCorso, scritto da rememberPalla; massimo 15 s). Risultati del motore invariati.

## Lavoro 47 (07/12, Opus; 0.9.51; da provare sul telefono)
- A fatto: il replay (Replay.kt) rigioca l'azione con PallonePista come dal vivo (rememberPalla con `partenza` = primo punto), con moduli, tattiche (Cervello.Tattica), ruoli senza palla e velocità dei giocatori. Durata vera dell'azione; finisce dopo la scena del tiro.
- La prima visione si registra (MangaPitch `registra`, FotoReplay); poi la moviola (pausa, ×1 ×½ ×¼, ±1 s, Rivedi) lavora sulla registrazione (MangaPitch `fotogramma`, PallonePista.ripristina). ±1 s e Rivedi attivi solo dopo la prima visione.
- Marco 07/12: A-D tutte "all'avanguardia", e devono rispecchiare moduli, tattiche e caratteristiche dei giocatori come nella realtà.
- Aperto: punto 2 (l'orologio che aspetta la fine dell'azione) a Marco non va bene: chiedere perché.

## Lavoro 48 (07/12, Opus; 0.9.52; da provare sul telefono)
- B fatto: duelli visibili nei minuti senza episodio (risultati invariati). engine/Duelli.kt (+DuelliTest): tipo (piede, scivolata, spallata, aereo) ed esito (rubata, contesa, saltato) da entrate, dribbling, aggressività, velocità, qualità, altezza e peso (Fisico); voglia di entrare cresce col pressing della tattica.
- PallonePista: duello (difensore che si attacca, contatto al 55%), palla contesa che schizza via e la prende il più veloce, attaccante saltato o che inciampa, duello aereo sui lanci alti (vince di testa chi è più alto/bravo). Scritte: CONTRASTO, SCIVOLATA, SPALLATA, DI TESTA, PALLA CONTESA, DRIBBLING.
- 3D: gesti nuovi CONTRASTO, SPALLATA, INCIAMPO (AtletaHD); tolta la scivolata automatica di Animazioni. 2D: polvere e stelline al contatto.
- Orologio (Marco: "sembra bloccato"): ora mostra i secondi (LiveMatchScreen `orologio`); se il minuto aspetta l'azione gli ultimi secondi rallentano; attesa massima 8 s (prima 15).
- Nota CI: a volte il push non fa partire le build: lanciarle con `gh workflow run build-apk.yml --ref main` e `release.yml`.

## Lavoro 49 (07/12 sera, Opus; 0.9.53-0.9.55; da provare sul telefono)
- C movimenti come ISS (video e foto di Marco): conduzione con la palla davanti ai piedi e tocchi ogni ~2,6 m (PallonePista, cond*); gesto CONTROLLO (piede o petto) in Animazioni; difensore in attesa basso a gambe larghe; corsa con ginocchia più alte; corpo piegato in curva (Stato.giro) e in partenza/frenata (Stato.acc).
- Tattica come FM: trascinando un giocatore il modulo si ricalcola da solo (engine/ModuloAuto.kt + test; TatticaFm onDragEnd → onFormation).
- Centro scouting stile FM (ArchivioScreen, tessera "Centro scouting"): schede Panoramica (osservatori, liberi o in missione, incarico per area), Rapporti (voto A+…D e giudizio sulla TUA rosa: engine/Raccomandazione.kt + test; "Per voto", "Solo consigliati"), Ricerca (filtri + osservatore mirato).
- Giardiniere: MAX_CANTIERI 3 → 5; macchinari (engine/Macchinari.kt + test, area "Macchinari" in Migliorie): tosaerba, carotatrice, irrigazione, lampade, riscaldamento (prato +N dopo ogni partita in casa), escavatore, gru, prefabbricati (cantieri fino a −40%). Prezzi confermati da Marco l'08/12 (ribassati: totale 2.800.000).
- D rigori e punizioni come ISS: telecamera bassa dietro il tiratore (Campo3D `piazzato`, camDx/camSx con yaw ±90°), barriera che salta, portiere sulla linea dalla parte del pallone. Non fatto: freccia per mirare nei piazzati giocabili.
- Da verificare sul telefono: la telecamera ruotata dei piazzati (stadio e porte con yaw ±90° mai visti).

## Richieste aperte di Marco (07/12 sera, dopo la 0.9.49; da fare con Opus, una alla volta)
A, B, C, D: fatti (lavori 47-49). Resta di D: freccia per mirare nei piazzati giocabili.

## Lavoro 53 (08/12, Sonnet; 0.9.67)
- Avvisi del ViewModel tradotti in inglese: ui/TraduzioniEnAvvisi.kt (modelli interi, parole sciolte giorno/anno/giornata), registrato in TUTTE. Test: TraduzioniAvvisiTest. Voci già presenti in EN_MERCATO/EN_UI2 lasciate com'erano.

## Lavoro 54 (08/12, Opus; 0.9.68)
- Crash in inglese (PatternSyntaxException "\\{}" su Android): Traduzioni ora sostituisce {} con `riempi` senza regex.
- Intro: portiere resta a terra dopo il tuffo (forzaT max 1,4; prima passava alla posa seduta girando); corsa della festa più lenta (~7 m/s, esultanza solo all'arrivo).
- Intro più lunga (foto ISS di Marco): dopo il gol tribuna con bandiere e sciarpe (Rig.FOLLA 15,5 s), ANDROCALCIO a lettere di bandiere (Rig.LETTERE 18,5 s), titolo su cielo e prato con pennellata rossa, due giocatori che saltano di testa e "© 2026 MARCO JANNINO" (Rig.TITOLO 22 s). Da vedere sul telefono.
- 0.9.68 rossa (vararg di Color non permesso) → corretta in 0.9.69.
- 0.9.69 intro dinamica (Marco: diversa a ogni avvio, più movimento, più azioni, cori dello stadio): `Copione` a caso tra RIGORE, PUNIZIONE (barriera che salta), CONTROPIEDE (due dribbling, scivolata e contrasto), CROSS_TESTA, ROVESCIATA; gara e minuto a caso; bandierina a caso; telecamera che segue la palla e si stringe sul rallentatore; tribuna con panoramica e zoom; lettere che volano dentro girando con bandiere a caso; sotto tutto folla_loop (mp3 di Marco) con volume che sale al gol; cori ripetuti sul titolo.
- 0.9.70: menu laterale in ordine alfabetico nella lingua scelta (Collator; Home in cima), AndrocalcioApp `inOrdineAlfabetico`.

## Lavoro 55 (08/12, Opus; 0.9.71; build verde; da provare sul telefono)
Motore, pezzo 5: punizioni. `engine/Barriera.kt` (+ test). Barriera a 6 m, l'arbitro conta 10 passi (scritta), barriera indietro a 9,15 m, bomboletta (linea + segno sul pallone, sparisce in 3,5 s), protesta "!?" una volta su due (gesto `PROTESTA` in AtletaHD/Atleta3D). Sosta 4,6 s. 2D e 3D (`Campo3D`: `schiuma`, `scrittaArbitro`).

## Lavoro 56 (08/12, Opus; 0.9.72; build verde; da provare sul telefono)
Motore, pezzo 4: soccorsi. `engine/Soccorsi.kt` (+ test). Grave (INJURY): fischio, arbitro chiama la panchina, 2 medici con barella dal lato panchine, cure, fuori in barella, non rientra. Sembra grave (1 colpo leggero su 3, scelta fissa per evento, solo grafica): stessa scena, poi aspetta oltre la linea e rientra al cenno dell'arbitro ("RIENTRA IN CAMPO", 15,5 s). Barella visibile nel 3D (`Campo3D`: `barella`). Fermo 8,4 s.
Ordine deciso da Marco per i pezzi restanti: 3 pubblico vivo, poi 1 comportamenti, poi 2 fisica (la più dettagliata e realistica).

## Lavoro 57 (08/12, Opus; 0.9.73; da provare sul telefono)
Motore, pezzo 3: pubblico vivo. `engine/Tifo.kt` (+ `TifoTest`), `ui/components/TifoVista.kt`. Un momento alla volta (gesto casa, gesto ospiti, scritta, suono, durata, ritardo, forza: il più forte copre il più debole).
- Gol (salta chi segna, l'altro zitto); OOOH su tiro/parata/palo; arbitro: fischi "BUUU!" contro di noi, "FUORI!" per loro; VAR: silenzio teso 3,5 s poi esito; barella: applauso dopo le cure; "sembra grave" avversario che rientra: "SCENEGGIATA!"; piazzati a favore: battimani ritmico fino al tiro; finale: applausi o "TUTTI A CASA!"; dopo l'80' sotto di 2+ la curva si svuota (fino a -35%/-50%); ola dal 70' sopra di 2+ (ogni 20-35 s); cori col nome della squadra.
- 2D: tribune di Manga.kt (settore ospiti in alto a destra). 3D: tribuna ISS e stadio in diagonale (ospiti oltre x 40 m). Scritta gialla sopra il campo (`ScrittaTifo`).
- Suoni nuovi generati: folla_applausi, folla_battimani, folla_ola (`tools/genera_musica.py tifo`). Le voci del pubblico ora passano da Tifo; `Suoni.pubblicoPerEvento` resta per gli eventi senza momento.
- Da fare con Sonnet dopo la prova: traduzioni inglesi delle scritte, volumi e tempi.
Prossimo: pezzo 1, comportamenti (Opus), poi pezzo 2, fisica.

## Lavoro 58 (08/12, Opus; 0.9.74; da provare sul telefono)
Motore, pezzo 1: comportamenti. `engine/Comportamenti.kt` (+ `ComportamentiTest`), dopo `Cervello.applica` in Manga.kt. Solo movimento, niente rng/rngI del motore (il distratto è un Random fisso sul ciclo).
- Smarcamenti a tempo: punte sul filo del fuorigioco, scattano alle spalle quando parte il passaggio in avanti; a turno una viene incontro e l'altra va in profondità; incroci tra le due punte (ciclo di 2,2 s).
- Coperture e scalate: se esce un difensore i compagni scalano verso il buco e il mediano lo chiude; se esce un centrocampista lo copre il compagno più vicino; il terzino lontano dalla palla stringe.
- Pressing di squadra: con pressing medio o alto il 2° e il 3° chiudono le linee di passaggio verso i 2 compagni più vicini del portatore (i centrali non escono). Cala dal 55' (fino a -35% al 90', meno con RE alta). `MangaPitch(minuto = …)`.
- Linea viva: sale sul passaggio indietro avversario, scappa su palla libera o lancio alle spalle; 1 volta su 4 un difensore distratto resta ~3 m indietro e tiene in gioco.
- Arbitro: `Arbitri.miraDiagonale` (diagonale da (0,15; 0,78) a (0,85; 0,22), 15-20 m dalla palla, 4 m fuori dalle linee di passaggio, in contropiede quasi alla pari e 8 m/s). Le punizioni usano ancora `miraArbitro`.
- Guardalinee (3D): `Arbitri.corsaGuardalinee`, corsa laterale max 6,5 m/s verso il penultimo difensore o la palla (prima si spostavano di colpo). Nel replay seguono il fotogramma.
Prossimo: pezzo 2, fisica (Opus).

## Lavoro 59 (08/12, Sonnet; 0.9.75; da provare sul telefono)
Revisione traduzioni, blocco 1 (Marco: "revisionare tutta l'app e le traduzioni"; procedere da solo, rilasci a blocchi).
- Causa principale delle scritte italiane in inglese: pulsanti e titoli di sezione (PcButton, SectionTitle, menu laterale) mettono il testo in MAIUSCOLO prima di tradurlo, quindi il dizionario non trovava la chiave. `Traduzioni.daMaiuscolo`: per un testo tutto maiuscolo cerca la frase senza distinguere le maiuscole (mappaBassa, modelliBassi) e rimette in maiuscolo.
- `Traduzioni.date`: date italiane ("Mercoledì 1 luglio 2026", "dom 16 ago 2026") in inglese, valgono ovunque.
- `ui/TraduzioniEnRev1.kt` (EN_REV1, primo nella lista: le voci già esistenti vincono): Tifoserie, Giardiniere e cantieri, Calendario, Dirigenza, Editor, Società, Salvataggi, Finanze, Psicologo, Vivaio, Archivio, Maglie e altre schermate.
- Opzioni: le file di pulsanti (velocità, suoni, testo, batteria) scorrono di lato: il "130%" non va più a capo in verticale.
- `tools/controlla_traduzioni.py` (`--corto` per le etichette brevi, `--file nome`, `--tutti`): elenca le scritte italiane senza traduzione (stima, ~1000 con la prima passata). Test: `TraduzioniRevTest`.
- Restano (blocchi 2..n): motore (Relazioni, Compiti, Stili, Esultanza, Psicologo, PresidenteMomenti, Telecronaca, Migliorie, Pubblico, Achievement, AssistantCoach…), AndrocalcioViewModel (~120 messaggi), nomi (NomiStaff, Stemmi, AvatarGen: probabilmente nomi propri, da controllare).

## Lavoro 60 (08/12, Sonnet; 0.9.76; da provare sul telefono)
Intro (richiesta di Marco): festa con zoom più largo (0,6 invece di 0,85, si vede tutta la scena); nella schermata del titolo i due giocatori che saltano sono sostituiti da un dribbling (l'attaccante fa le finte con il pallone al piede, il difensore lo segue e tenta l'intervento). File: `ui/IntroScena.kt` (`ScenaAzione3D`, `SfondoTitolo`).

## Lavoro 61 (08/12, Sonnet; 0.9.77; da provare sul telefono)
Revisione traduzioni, blocco 2: altri ~620 testi in `ui/TraduzioniEnRev2..7.kt` (nomi `EN_REV2..EN_REV7`, nella lista di `Traduzioni.TUTTE` dopo EN_REV1): messaggi del ViewModel (squalifiche, trattative, scioperi, bilancio, staff, derby, fair play), conferenze stampa, Compiti di ruolo e Stili di gioco, esultanze, Psicologo, Presidente, commento tattico, Migliorie, Pubblico, Achievement, assistente allenatore e live, Notti brave, Tifoserie, Staffing, Conoscenza, social, eventi, mutui, tipi di gol, report avversario, Sfide, Maglie, coppe e altro.
- Non tradotti di proposito: elenchi di cognomi (Nomi, NomiExtra), All Star con nomi di fantasia, stemmi.
- Restano: stringhe con testo costruito a pezzi (frammenti con `{}` in mezzo) e qualche voce della UI; riesegui `python3 tools/controlla_traduzioni.py --tutti` per l'elenco aggiornato.

## Lavoro 62 (08/12, Sonnet; 0.9.78; da provare sul telefono)
Revisione traduzioni, blocco 3 (ultimo): `EN_REV8` (benvenuto del presidente, testi dell'Editor, "Prossima partita", report mensile del preparatore) e correzione di un difetto: un `{}` di un modello non inghiotte più una frase intera ("...benvenuto alla Varese. Il club conta su di lei." restava metà italiano); ora il testo si traduce frase per frase. Menu: "Stadio e centro" ora è "Stadium & centre" (prima veniva tagliato). Le voci restanti dell'audit (~50) sono falsi positivi: cognomi, All Star, stemmi, virgolette e a capo nel codice.
Release: il flusso `release.yml` ora ha una coda (una alla volta) e ignora i push con soli `.md`/`tools`, così non rifallisce con "tag già esistente".

## Lavoro 63 (08/12, Opus; 0.9.79; da provare sul telefono)
Dagli screenshot di Marco (Home in inglese con molte voci italiane; probabilmente versione < 0.9.75 sul telefono, ma rimesso tutto in sicurezza):
- `maiuscolo()` (components/Tr.kt): pulsanti, menu, titoli e lettere in colonna (CAMPIONATO, MERCATO…) si traducono PRIMA del maiuscolo. Le lettere in colonna non passano più dal dizionario una per una.
- `Traduzioni.dividi`: testi composti senza voce intera ("A · B · C", "Etichetta: resto") tradotti pezzo per pezzo; parole minuscole dentro testi composti ("campo pesante", "giornata 1") cercate con l'iniziale maiuscola.
- `EN_REV9`: anteprima meteo (effetti con −/+, sera/giorno), "contro {}", "Serie C Girone {}", Fisioterapia, Campionato/Allenatore/Mercato/Finanze, voci del Trofeo in Home. Meteo: "heavy pitch" (prima "pitch heavy").
- Menu laterale: voci lunghe su due righe (prima "NATIONAL TEA…").
- Intro: nella festa la telecamera passa dalla rete al marcatore e stringe su di lui (zoom fino a 1,65×0,85).
Test: TraduzioniRevTest 7, Avvisi e Mercato verdi (13 in tutto).

## Lavoro 64 (08/12, Opus; 0.9.80; da provare sul telefono)
Motore, pezzo 2 (fisica), passo 1 di 4: palla vera. Scelte di Marco: A2 (vento con piccolo effetto sul risultato), B2 (cadute collegate ai falli), C2 (tutti e 4 i passi, uno alla volta, con il suo sì).
- `engine/PallaFisica.kt` (+ `PallaFisicaTest`): Terreno (attrito, rimbalzo, presa) da campo e tempo. Palla alta: parabola fino alla caduta, poi 2 rimbalzi (quota × rimbalzo², lunghezza × rimbalzo × presa) che finiscono sul ricevitore. Prato ottimo: cade prima e salta avanti; pesante/neve: cade e muore. Pioggia: il rasoterra scivola.
- Rasoterra frenato dall'attrito del prato. Dopo ogni rimbalzo la palla corre meno.
- Cerchio arancione (ISS): sul passaggio alto ora è il punto della prima caduta e sparisce dopo.
- `rememberPalla(terreno = …)` da LiveMatchScreen (tempo e campo del minuto). Tiri e cross al volo invariati (tempi della scena del portiere). Solo scena.
Prossimo: passo 2, vento (scena + piccolo effetto sul risultato, A2), dopo il sì di Marco.

## Lavoro 65 (08/12, Opus; 0.9.81; da provare sul telefono)
Traduzioni, blocco 5 (screenshot di Marco su 0.9.79: Allenamento, Obiettivi, Partita, Opzioni). Causa: il vecchio controllo saltava le scritte corte e leggeva solo la prima voce di ogni riga dei dizionari.
- `ui/TraduzioniEnRev10.kt` (EN_REV10, primo in `Traduzioni.TUTTE`: le voci già esistenti vincono): ~280 voci. Stili e istruzioni tattiche, mentalità, ruoli, trofei, difficoltà ("Budget · incassi · infortuni · dirigenza"), fondamentali ("{} vacante"), maglie, migliorie, esultanze, tifo, arbitri, infortuni, psicologo, staff, scouting, mercato, proprietà, bilancio, mutui, competizioni; etichette anche senza i due punti.
- `tools/controlla_traduzioni_tutte.py`: controllo completo (anche scritte corte). Restano ~700 voci, quasi tutte nomi propri (squadre, cognomi, sponsor, banche di fantasia), testi già in inglese, SQL e intestazioni CSV.
- Test: `TraduzioniRev10Test`.
- Gli screenshot della Home erano di una versione vecchia (menu "NATIONAL TEA" tagliato, già corretto nella 0.9.79).

## Lavoro 66 (08/12, Opus; 0.9.82; da provare sul telefono)
• Fisica, passo 2 di 4: il vento (decisione A2, sì di Marco 08/12: ±3% / ±1%, brezza sì, freccia sì). File nuovo `engine/Vento.kt`, test `VentoTest`.
• Forza: 2 (forte) solo con tempo VENTO; nebbia = calmo; altrimenti brezza (forza 1) nel 40% delle partite. Direzione e brezza da un numero fisso (squadre + meteo), NON da `rng`.
• Risultato: chi ha il vento alle spalle +3% su tiri da lontano e cross (brezza +1%), chi ce l'ha contro −3% (−1%), in proporzione alla parte "lunga" del vento. Si gira al 46' (cambio di campo; `refresh()` al 46' solo se c'è vento). L'effetto uguale per tutti del tempo VENTO resta.
• Scena: sul passaggio alto il vento sposta la prima caduta (più lunga a favore, più corta contro: `PallaFisica.caduta(te, spinta)`) e fa scivolare la palla di lato. Rasoterra e tiri non cambiano. Bandierine d'angolo che sventolano nel 2D (nuove) e nel 3D; freccia del vento nel 2D in alto al centro e accanto all'icona del meteo nel 3D (doppia = forte). Il replay resta senza vento.

## Lavoro 67 (08/12, Sonnet; 0.9.83; da provare sul telefono)
• Bandierine col vento (richiesta di Marco): nel 2D ora si ridisegnano a ogni fotogramma (prima restavano ferme se nulla si muoveva) e sventolano nel verso del vento, come la freccia; nel 3D il drappo è più lungo e la punta oscilla di lato.
• Fisica, passo 3 di 4: l'effetto. File nuovo `engine/Effetto.kt`, test `EffettoTest`. Solo scena (il risultato resta di `rng`). Scelta da un numero fisso dell'evento (`TipoGol.seme`, ora pubblico): stesso evento = stessa traiettoria, replay compreso.
• GIRO: la palla si apre di lato e rientra sul punto d'arrivo (picco al 57% del volo). Angoli 85% a giro, cross da punizione e lanci in area 35%, tiri da fuori area 35%, punizioni dirette da lontano 40%, da vicino 55%. Il gol olimpico e il "tiro a giro" ora girano davvero.
• FOGLIA MORTA: solo punizioni dirette da oltre ~17 m dalla porta (28%): la palla balla da una parte e dall'altra e a due terzi del volo cade di colpo. Scritta in campo "FOGLIA MORTA" (sempre) e "A GIRO" (solo sui gol); tradotte in EN_REV10.
• Rigori e tiri da vicino restano secchi. Scarto sempre entro il 7,5% del campo.
• Da provare: punizioni dal limite (2D e 3D), angoli, un tiro "a giro". Passo 4 (contrasti e cadute) ancora da proporre.

## Lavoro 68 (08/12, Sonnet; 0.9.84; da provare sul telefono)
• Fisica, passo 4 di 4: contrasti e cadute. File nuovo `engine/Contrasto.kt`, test `ContrastoTest`. Decisioni di Marco: Q1 solo scena; Q2 la caduta c'è solo sui falli, ma l'arbitro può non fischiare; Q3 la partita si ferma o no "come nella realtà".
• Urto (massa e velocità): `Contrasto.impatto` (peso × velocità dei due, la spallata pesa più della scivolata, che pesa più del piede). Chi subisce viene spinto via per 0,45 s (`spintaIdx`, da 0,3 a 3 m).
• Falli di scena: solo se il difensore NON prende la palla (esito contesa o saltato; mai nei duelli aerei). Più è aggressivo e più falla; chi è saltato falla di più (`pFallo`). L'arbitro decide (`verdetto`, dipende da severità, capacità e forza dell'urto): FISCHIA = gioco fermo 1,6-2,2 s con scritta "FALLO", chi ha subito cade e la palla resta a lui; VANTAGGIO = l'arbitro lascia correre, chi ha subito barcolla, scritta "VANTAGGIO"; CORRE = non vede, chi ha subito barcolla.
• Falli veri del motore: ammonizione ed espulsione (e punizione/rigore) fanno cadere chi li ha subiti (il più vicino al punto; sulla punizione il secondo più vicino, per non far cadere il battitore). Caduta fissa per evento (`TipoGol.seme`). Nessun sorteggio nuovo del motore.
• Cadute: BARCOLLA = inciampo (già esistente), CORTA = a terra 1,6 s, LUNGA = a terra 2,8 s, poi si rialza senza zoppicare (`aTerraFine`; i colpi leggeri restano a 3 s e poi zoppicano).
• I falli di scena NON entrano nelle statistiche (`extra.falli` resta del motore): sono solo scena.
• Fisica completa: 4 passi su 4 (palla vera, vento, effetto, contrasti e cadute). Da provare: contrasti in 2D e 3D, un fallo fischiato, un vantaggio, un cartellino (chi subisce cade).

## Lavoro 69 (08/12, Sonnet; 0.9.85; da provare sul telefono)
- Prezzi macchinari ribassati e confermati da Marco (Macchinari.kt, totale 2.800.000).
- Partita 3D a tutto schermo come l'intro: Manga.kt passa proporzioniIss = false al Campo3D (niente bande nere). Non provato sul telefono: se i giocatori risultano troppo grandi o il campo tagliato, rimettere true (o regolare vistaMetri).
- Tolta la voce cloud e sfide online.

## Lavoro 55 (08/12 sera, Sonnet; 0.9.86; da provare sul telefono)
- Staff: ASSUMERE su un posto vacante pubblica l'annuncio e mostra subito sotto il riquadro (a tutta larghezza) la lista dei candidati, i più bravi in cima; tocca un candidato per dettagli e "Ingaggia". Pulsanti "ALTRI 10 (25.000)" (nuova decina, costa un annuncio) e "CHIUDI".
- Candidati: ora 10 per volta (Annunci.PER_VOLTA), skill 28-100, con probabilità 18-58% (secondo il fascino del club) di un fuoriclasse da 5 stelle (skill 95-100). Test: StaffRifinituraTest.
- La sezione "Annunci e candidati" in fondo resta (risposte mensili).

## Lavoro 56 (09/12, Sonnet; 0.9.87)
- Staff: pulsante "📖 Legenda: bonus e malus di ogni ruolo" in cima alla schermata; apre LegendaStaffDialog (ui/LegendaStaff.kt) con regole sulle stelle e, per ogni ruolo, cosa influenza, bonus e malus. Testi coerenti con Staffing.effetti; traduzioni in TraduzioniEnLegenda.kt, test LegendaStaffTest. Se cambiano gli effetti in Staffing.effetti, aggiornare anche la legenda.

## Lavoro 57 (09/12, Sonnet; 0.9.88; da provare sul telefono)
- Titolo dell'intro: i due giocatori del dribbling ora indossano vere divise del gioco (Maglie.genera con marchio, stile, colletto e colori di due squadre a caso; la seconda sceglie tra casa e trasferta quella più diversa). Calzettoni del colore della maglia, calzoncini del terzo colore. MagliaKit ora usa `disegnaMagliaKit` (MaglieScreen.kt), riutilizzabile in un Canvas.
- Non toccato: nella scena 3D del rigore/azione gli omini hanno ancora maglia a tinta unita (Omino3D non supporta gli stili). Se Marco lo vuole: estendere AtletaHD con il disegno dello stile.

## Lavoro 58 (09/12, Opus; 0.9.90; da provare sul telefono)
- Divise del gioco anche nella scena 3D dell'intro: Omino3D ha `kit: Maglie.Kit?`; AtletaHD disegna il motivo (`motivoMaglia`: strisce, bande, cerchi, metà, banda, spalle, fascia, gessato, quarti, sfumato, chevron, croce) ritagliato sul busto, colletto del terzo colore, maniche a contrasto per MANICHE/SPALLE. Numero e calzoncini del terzo colore. Le divise sono le stesse del titolo (IntroScena `divise`). Il portiere resta con la sua maglia.
- Si può riusare in partita passando `kit` agli Omino3D (non fatto: in partita le squadre hanno già la divisa salvata in Maglie, da collegare se Marco lo chiede).

## Lavoro 59 (09/12, Opus; 0.9.91; da provare sul telefono)
- Bug giocatori fermi con il tempo che scorre: PallonePista.nuovo() annullava (cancel) il comando in corso; l'azione del motore moriva a metà con inAzione = true per sempre e il gioco continuo non ripartiva più. Ora il comando interrotto finisce normalmente (complete), l'azione ha try/finally, il gioco continuo è legato a (minuto, inAzione) e aspetta se il gioco è fermo (fischio, soccorsi). Stessa cosa in alPortiere.
- Telecronaca: engine/CronacaViva.kt con 137 frasi (gol, parate, tiri fuori, gialli, rossi, fuorigioco, VAR, infortuni, cambi; gioco in corso per zona: costruzione, centrocampo, fascia, attacco, difesa, pubblico) con nomi del giocatore, del compagno e della squadra. In partita quasi ogni minuto una frase su chi ha la palla; ogni episodio ha la sua frase. Il riquadro mostra il commento solo se è venuto dopo l'episodio (prima: frase sul gol sotto un'ammonizione). Traduzioni: TraduzioniEnCronaca.kt. Test: CronacaVivaTest.

## Lavoro 60 (09/12, Opus; 0.9.92; da provare sul telefono)
- Maglie: 32 trame (18 nuove: righine, banda centrale, fianchi, tre bande, tricolore, tre fasce, anello, fascia in vita, doppia fascia, banda inversa, doppia diagonale, scacchi, petto, croce di Sant'Andrea, V sul petto, bordi, freccia). Disegno comune `Maglie.motivo` (forme in coordinate 0..1, colori 2 e 3) usato dall'anteprima (stili nuovi) e dai giocatori 3D (tutti). Ogni marchio ha ora 8 trame. Test MaglieTrameTest.
- Giardiniere (Screen.GIARDINIERE): testa (chi è, stato del campo) + tutta MigliorieScreen (disegno 2D/3D, cantieri, lavori, eventi, macchinari). MigliorieScreen ha il parametro `testa`.
- Home: colonna staff con "‹" per chiuderla e striscia "›" per riaprirla; nuovo tasto MKT (Marketing: sponsor e offerte).

## Lavoro 61 (0.9.93)
- Mercato: pannello Filtri alto max 150dp (scorrevole) così la lista giocatori resta visibile e scorre.

## Richiesta di Marco (09/12; FATTA nel lavoro 70)
- Lavagna tattica (ui/LavagnaUi.kt, engine/Lavagna.kt): Marco vuole **selezionare un giocatore e trascinarlo col dito dove vuole** sulla lavagna.
- Risposte di Marco (09/12):
  1. Cambia anche la tattica vera.
  2. Ogni spostamento vale solo per la fase in cui lo fai (Difesa bassa, Pressing, Costruzione, Attacco). Stesso giocatore, fase diversa = posizione diversa.
  3. Le posizioni restano salvate. Aggiungere il tasto "Ripristina fase" (rimette solo la fase aperta).
  4. Si spostano solo i tuoi giocatori (cerchi), non gli avversari.
- Idea di lavoro: posizioni per fase salvate per squadra (4 fasi × 11 giocatori); Cervello.applica le usa in partita (2D, 3D, replay) al posto di quelle calcolate, quando la fase è quella.
- Risposta 5 (Marco 09/12): cambiano movimenti E risultati, "come nella realtà": le posizioni per fase influiscono sulla tattica, sull'andamento della partita e sull'avversario.
- Quindi nel motore (LiveMatch e simulazione) servono effetti delle posizioni per fase, per esempio: terzini alti in Attacco = più cross e occasioni, ma più spazio ai contropiedi avversari; linea bassa in Difesa bassa = meno gol subiti in profondità, più tiri da fuori avversari; giocatori ammassati = meno linee di passaggio. Effetti piccoli e bilanciati (guadagno e rischio).
- Dopo il lavoro: rifare la taratura (TaraturaMotoreTest: gol, casa, pareggi, trasferta) e controllare che le squadre del computer non cambino.
- closeSeason non va toccata.
- Nota dagli screenshot (3-5-2, Costruzione): alcuni giocatori si sovrappongono (2 sopra 8, 5 sopra 9). Da controllare insieme a questo lavoro.
- Modello: Opus (cambia la tattica vera).

## Lavoro 70 (09/12, Opus; 0.9.94 / 103; da provare sul telefono)
Lavagna tattica: giocatori trascinabili per fase (richiesta di Marco 09/12; risposte 1-5 sopra).
- `engine/PosizioniFase.kt` (+ `PosizioniFaseTest`): posizioni salvate per modulo e per fase (prefs "posizioni_fase", vm.posizioniFase / setPosizioniFase). Un altro modulo ha le sue posizioni.
- Lavagna (`ui/LavagnaUi.kt`): con una fase scelta si tocca un tuo giocatore (cerchio) e lo si trascina; vale solo per quella fase. Cerchio giallo = spostato. Tasto "↺ Ripristina fase". In "Animata" non si trascina. Sotto: "Effetto in partita: Occasioni · Gol subiti · Possesso".
- Partita (2D, 3D, replay): `PosizioniFase.applica` dopo Comportamenti in MangaPitch. Fase in partita: palla tua nella tua metà = Costruzione, oltre = Attacco; palla loro nella tua metà = Difesa bassa, oltre = Pressing. Si aggiunge lo spostamento rispetto alla lavagna.
- Motore (`LiveMatch.effettoPosizioni`): guadagno e rischio, tetto ±6%, nessun numero casuale in più. Uomini avanti in Attacco = più occasioni e più gol subiti; squadra larga = più possesso e occasioni, più buchi; pressing più alto = più possesso, più spazio dietro; linea più alta in Difesa = più rischio; difesa stretta = meno gol subiti; giocatori ammassati (< 4,5 m) = meno occasioni e possesso.
- Solo la tua squadra: senza spostamenti nulla cambia, quindi la taratura delle altre partite resta uguale (non rifatta).
- Lavagna: i cerchi non si sovrappongono più (2 sopra 8, 5 sopra 9 nel 3-5-2).
- Da provare: trascinamento sul telefono (precisione del dito), effetto visibile in partita, numeri dell'effetto.

## Lavoro 72 (09/12 sera, Sonnet; 0.9.96 / 105; build verde; da provare sul telefono)
Richieste di Marco dalle 11 foto (09/12). Fatte: 1, 3, 4, 5, 6, 7, 10 (parte overall/frecce). DA FARE (Opus, una alla volta): 2 vivaio con scuole calcio affiliate (valuta, tieni max 5 anni, promuovi o manda via), 8 cantieri e mezzi all'opera, 9 strisce gialle e nere sui cantieri, 11 migliorie visibili in 2D e 3D, 12 più interazione con giocatori e tattica in partita.
- 1 Fisio: PREVENZIONE (a pagamento, abbassa davvero la fragilità fino a −30; `Fisio.riduzioni`, prefs "prev_ID") e CARICO LEGGERO (gratis, −1 a settimana; in salvaGiorni). Solo i tuoi giocatori: motore delle altre squadre invariato. Test FisioPrevenzioneTest. Non fatto: "cresce meno" col carico leggero.
- 3 Tattica: un solo tasto "Consiglio allenatore in seconda" (finestra con note, Applica l'undici / Applica la tattica; senza vice: Undici automatico).
- 4 Piazzati personalizzati: elenco ridotto ai 5 migliori di testa con sigla colorata come in formazione, scritta che NON cambia ruoli né formazione. DA CONFERMARE con Marco se il problema era questo (nel codice non c'era alcun cambio di ruolo).
- 5 Tattica FM: pallino sulla carta (verde ≥80% o naturale, giallo 50-79%, rosso fuori ruolo/sconosciuto) secondo RuoliExtra.affinita. Manca la legenda.
- 6 Preparatori: riga "Lavoro: focus (assegnato a lui) · intensità · fondamentale".
- 10 Allenamento e Preparatori: colonna OVR per prima con ▲/▼ (vm.tendenze dallo storico, solo se l'overall è cambiato). Frecce su forma e morale NON fatte.
- 7 Nazionali: toccando il nome si apre la scheda (convocati attuali con club, forza, titoli, partite). Traduzioni inglesi dei testi nuovi non fatte.

## Lavoro 76 (09/12 sera, Opus; 0.9.100 / 109; da provare sul telefono)
Lavoro 12 di Marco: più interazione con giocatori e tattica in partita. Scelte di Claude (Marco ha detto "Falli tutti").
- `engine/Urli.kt`: 5 urla dalla panchina (Attaccate!, Tutti dietro!, Teniamo palla, Pressate!, Concentrazione!): effetto 6 minuti, una ogni 10 minuti; fattori su occasioni create/concesse, possesso, fatica. 5 parole ai singoli (Complimenti, Svegliati!, Calmati, Tira di più, Passala di più): morale ±1-3 (anche nel database), tiro in porta ±5-10% per 15 minuti, peso nella scelta di chi tira ×1,6/×0,5, "Calmati" = se è ammonito lascia il fallo a un compagno.
- `LiveMatch`: urla(), parla(), urloAttivo(), attesaUrlo(), votoLive(). Senza urla né parole tutti i fattori valgono 1: partite identiche a prima (test). closeSeason non toccata.
- UI: in partita, sotto "Chiedi al vice", chip "📣 Urla" e "🗣️ Parla a un giocatore" (`ui/InterazioneLive.kt`); la partita si ferma mentre il dialogo è aperto. Test `UrliTest`.
- Mancano le traduzioni inglesi dei testi nuovi (lavori 73-76).

## Lavoro 75 (09/12 sera, Opus; 0.9.99 / 108; da provare sul telefono)
Lavori 8, 9 e 11 di Marco: cantieri visibili e migliorie che cambiano la grafica.
- `ui/Cantieri.kt`: strisce gialle e nere, ruspa, camion, gru (2D dall'alto), cantiere completo, lotti della fascia esterna (vuoto tratteggiato, cantiere, edificio nel colore del club con icona).
- MigliorieScreen: StadioDisegno e CentroDisegno animati solo se ci sono cantieri; ogni cantiere va sulla sua zona (tribuna, curve, campo...); sotto c'è una fascia con un lotto per ogni miglioria senza posto nel disegno. Scheda "Cantieri aperti": nastro a strisce con ruspa e camion.
- Pitch3D: `cantieri3D` (terra, transenna a strisce, gru, camion, ruspa) nello stadio e nel centro sportivo; `edifici3D` (casette per le migliorie costruite, parcheggi con auto) dietro la tribuna e in fondo al centro; pannelli solari sul tetto della tribuna.
- Da controllare sul telefono: che le cose in 3D si vedano (posizioni scelte senza poterle provare).

## Lavoro 73 (09/12, Sonnet; 0.9.97 / 106; FATTO, da provare sul telefono)
Lavoro 13: "Chiedi al vice". `engine/ParereVice.kt` (formazione, rosa, allenamento, mercato, partita: 1-5 punti con nomi e motivi, solo testo) + `ui/ChiediVice.kt` (tasto 🧠 in basso a destra in Tattica, Rosa, Allenamento, Preparatori, Mercato; dialog con Applica undici/tattica). In partita: chip "🧠 Chiedi al vice" in colonna B, mette in pausa mentre è aperto; usa `AssistenteLive.tutti`. Senza vice in Staff il parere dice di assumerlo. Test `ParereViceTest`. Motore e closeSeason non toccati. Mancano le traduzioni inglesi dei testi nuovi; in partita i punti non hanno Applica (resta la bolla).

## Lavoro 74 (09/12 sera, Opus; 0.9.98 / 107; da provare sul telefono)
Punto 2 delle 11 foto: vivaio con scuole calcio affiliate. Marco ha delegato la sessione ("Sì, in autonomia"). Lettura scelta da Claude (DA CONFERMARE con Marco):
- Vivaio > nuova scheda **Scuole**. 6 scuole del territorio per club (nomi scherzosi, sempre le stesse), qualità 1-5 stelle, specialità di ruolo, quota annua = qualità × 25.000 × scala categoria (7.500-125.000 €).
- Massimo 3 scuole affiliate. Affiliando si paga la quota e la scuola segnala subito 2 bambini (3 se 4-5 stelle), di 7-9 anni.
- Ogni bambino si segue **al massimo 5 stagioni** ("Anno N/5"). Tasti: Valuta (l'allenatore delle giovanili, 1 volta a stagione, +8% di conoscenza; scheda con consiglio), Nel vivaio (da 10 anni, diventa un Youth vero), Manda via.
- Fine stagione: in `cresciGiovani` (NON in closeSeason, che resta intatta) → `scuoleFineStagione`: i bambini crescono (meno che nel vivaio, di più con scuola buona), chi supera 5 anni va via, quote rinnovate se il budget basta (altrimenti disdetta), nuove segnalazioni.
- Salvato nello stato "scuole_calcio" (nessun cambio di database). Cambiando squadra si riparte da zero. Solo la squadra di Marco: motore e altre squadre invariati.
- File: `engine/ScuoleCalcio.kt` (+ `ScuoleCalcioTest`), ViewModel (affiliaScuola, disdiciScuola, valutaBambino, promuoviBambino, mandaViaBambino), `ui/VivaioScreen.kt` (ScuoleTab), `ui/TraduzioniEnScuole.kt` (+ test).
- Domande per Marco: età 7-9 e 5 anni vanno bene? quote giuste? 3 scuole massimo?
- Restano da fare (Opus, una alla volta): 8 cantieri e mezzi all'opera, 9 strisce gialle e nere, 11 migliorie visibili in 2D e 3D, 12 più interazione in partita. Piccoli (Sonnet): traduzioni dei lavori 72-73, legenda pallini Tattica FM, frecce forma/morale, Applica nei pareri del vice in partita.

## Richiesta aperta di Marco (09/12 sera): lavoro 13, il vice che dà pareri
Il vice deve dare consigli più pragmatici e dettagliati e Marco deve poterlo interpellare sempre. Decisioni: argomenti = formazione e tattica, rosa e allenamento, mercato e contratti, in partita; tasto "Chiedi al vice" in ogni schermata importante (Tattica, Rosa, Allenamento, Mercato, partita), il parere riguarda il tema di quella schermata; ogni parere con nomi e motivi, 3-5 punti, con tasto Applica quando si può. Oggi esiste solo AssistantCoach (undici, tattica, avversario) e AssistenteLive (bolle in partita). Modello: Sonnet basta (testi e interfaccia, nessuna modifica al motore di partita). Il tasto "Consiglio allenatore in seconda" in Tattica (lavoro 72) è il punto di partenza.

## Lavoro 71 (09/12, Opus; 0.9.95 / 104; da provare sul telefono)
Piazzati giocabili con freccia (richiesta di Marco 09/12 pomeriggio). Scelte di Marco: indizio giusto 2 volte su 3; mira giusta ×1,5, sbagliata ×0,75; 8 secondi poi decide il computer; tasto 🎯 Piazzati in partita, acceso di default (prefs "piazzati_giocabili").
- `engine/PiazzatiGiocabili.kt` (+ `PiazzatiGiocabiliTest`): punto giusto, indizio e fattore dalle cifre del numero già estratto dal motore (nessun numero in più). Punizione: lato (×1,5/×0,75) e colpo a giro/secco (×1,1/×0,9); scelta = lato + 3 se secco. Angolo: 0 primo palo, 1 centro, 2 secondo palo. A caso la media non cambia.
- `LiveMatch.setPiece`: estrae subito gli stessi numeri di prima (r e parata/fuori), poi per punizioni DIRETTE e angoli della tua squadra (dal vivo) si ferma in `piazzatoInAttesa`; `risolviPiazzato(scelta)`, -1 = come prima. Punizioni a cross o due tocchi dello schema personale restano automatiche. runToEnd spegne tutto.
- Scena: l'angolo va sul punto scelto (puntoCross); la punizione va sul lato scelto e a giro o secca (Manga.kt, `PiazzatiGiocabili.daTesto` legge "(mira …)" nella scritta dell'evento).
- UI: `PiazzatoLiveDialog` e `MiraAngolo` in RigoriUi.kt (indizio 💡, conto alla rovescia, A giro / Tiro secco + frecce; angolo con tre bersagli). Traduzioni: TraduzioniEnPiazzati.kt. La scritta "(mira …)" nella cronaca resta in italiano.
- Partita non identica a prima con "Decide il computer" (il resto del minuto gira prima della scelta, come per il rigore), ma media uguale (test). Taratura delle altre partite invariata (solo la tua squadra dal vivo). closeSeason non toccata.
- Da provare: indizi, freccie, 8 secondi, tasto 🎯 (6 tasti nella riga: controllare che stiano).

## Richiesta di Marco (09/12 pomeriggio; FATTA nel lavoro 71)
Piazzati giocabili con freccia per mirare. Decisioni di Marco:
- Quali: punizioni dirette E calci d'angolo, solo della tua squadra (quelli avversari restano decisi dal computer).
- Effetto: anche il risultato (come nel rigore: mirare bene sposta la probabilità di gol), non solo la scena.
- Stato del codice: il rigore giocabile esiste già (LiveMatch.rigoreInAttesa / risolviRigore; RigoriUi.RigoreLiveDialog + FrecceMira con 3 frecce blu). Punizioni e angoli sono decisi da LiveMatch.setPiece (pGoal = 0,04 + 0,08 × TI/99, × schema, × PiazzatiPersonali.fattore) e non si fermano ad aspettare la scelta.
- Idea: stesso schema del rigore (`punizioneInAttesa` / `angoloInAttesa`, risolvi...(scelta)), frecce nuove: punizione = sinistra/centro/destra e a giro o secco; angolo = primo palo/centro/secondo palo (usare i punti di PiazzatiPersonali.puntoCross). La scelta sposta pGoal in modo piccolo e bilanciato (a caso la media non cambia, come in ParateGiocabiliTest); "Decide il computer" lascia tutto com'era. Scena e TipoGol seguono la scelta. runToEnd e simulazioni senza scelta restano uguali.
- Poi: controllare la taratura (TaraturaMotoreTest) e che closeSeason non sia toccata.
- Modello: Opus (cambia il motore).
- Comando per la nuova chat: `/model claude-opus-5-5` poi "Leggi report.md e fai la Richiesta aperta di Marco del 09/12 pomeriggio (piazzati giocabili con freccia per mirare)."

## Lavoro 77 (09/12 sera, Sonnet; 0.9.101 / 110; da provare sul telefono)
Marco ha confermato scuole calcio e piazzati personalizzati ("ok") e ha delegato i 5 lavori piccoli ("fai tutto").
- 1 Traduzioni inglesi dei lavori 72-76: `ui/TraduzioniEnVice.kt` (EN_VICE, registrato in `Traduzioni.TUTTE`): pareri del vice, urla e parole ai giocatori, scheda nazionale, lavagna, legenda, testo del Fisio. `Traduzioni.rifiniture` traduce "(forma N)", "(N anni, overall M)", "(N turni)" dentro gli elenchi di nomi. Test `TraduzioniViceTest`. Corretto "Ti manca un difensor" (singolare: `ParereVice.reparto1`). Restano in italiano i nomi delle scuole calcio (nomi propri).
- 2 Tattica FM: legenda dei pallini (verde 80+, giallo 50-79, rosso sotto 50) sotto le linee di intesa (`LegendaPallini` in TatticaFm.kt).
- 3 Frecce ▲/▼ su forma, SF e morale (Allenamento: SF e ME; Preparatori: Forma e Morale). `engine/TendenzaFM.kt`: a ogni giorno passato (`salvaGiorni`) si confronta con i valori del giorno prima (soglia 2 punti) e si salva "fm_tr_ID"; `vm.tendenzeFM`. Test `TendenzaFMTest`. La prima volta non c'è nessuna freccia (manca il confronto).
- 4 In partita, "Chiedi al vice": ogni punto con un'azione (mentalità, ritmo, contropiede, cambio) ha il tasto Applica (`ParereVice.Punto.live`, `onApplicaLive` in LiveMatchScreen). Il cambio apre la finestra dei cambi e la partita riparte come prima. Test in `ParereViceTest`.
- 5 Carico leggero: il giocatore cresce il 30% in meno (`Fisio.CRESCITA_CARICO` = 0,7, `Fisio.caricoLeggero`, usato da `Training.apply`; solo i tuoi giocatori; l'insieme si ricarica con `ricaricaCarico()` all'avvio, a ogni giorno, prima delle partite). Il testo del Fisio lo dice. Test `FisioCaricoCresceMenoTest`.
- closeSeason non toccata. Motore delle partite invariato.
- Da provare sul telefono: frecce (compaiono dopo il secondo giorno passato), legenda, tasto Applica del vice in partita (anche il cambio), testo del Fisio in inglese.
- Domande aperte: il 30% di crescita in meno col carico leggero va bene? Le soglie delle frecce (2 punti) vanno bene?
- Prossimo (Opus, uno alla volta): nessun lavoro in coda; chiedere a Marco com'è andata la prova della 0.9.100/0.9.101.

## Lavoro 78 (09/12 sera, Sonnet; 0.9.102 / 111; da provare sul telefono)
Richiesta di Marco: nell'Editor, cercando un giocatore, una lista/filtro con quelli con più potenziale. Scelte di Marco: ricerca su tutti i giocatori del gioco; tasto che ordina per potenziale.
- Editor, sezione "Cerca un giocatore (tutto il gioco)" sopra l'elenco della squadra: casella del nome (almeno 2 lettere) e tasto "Più potenziale" (anche senza nome: i 40 con più potenziale). Ogni riga: ruolo, nome, età · valore → potenziale · club; toccandola si apre la scheda di modifica. Esclusi gli All Star.
- Logica in `engine/RicercaEditor.kt` (+ `RicercaEditorTest`); traduzioni in EN_VICE.

## Lavoro 79 (09/12 sera, Sonnet; 0.9.103 / 112; da provare sul telefono)
Richiesta di Marco: nell'Editor, un'opzione che mette a 1 gli ingaggi dello staff e dei giocatori della squadra selezionata.
- Editor, tasto "Ingaggi di giocatori e staff a 1" sotto "Aggiungi giocatore", con conferma (i valori di prima non si recuperano). `vm.ingaggiAUno()`, `engine/IngaggiEditor.kt` (+ `IngaggiEditorTest`). Vale solo per la squadra aperta nell'Editor.
- Domanda aperta: serve anche un modo per rimettere gli ingaggi ai valori normali (oggi solo a mano dalla scheda del giocatore)?

## Lavoro 80 (09/12 sera, Sonnet; 0.9.104 / 113; da provare sul telefono)
Richiesta di Marco (con screenshot della Tattica FM, Combinata): portare Jannino dietro le punte da trequartista e Gatti in mezzo sopra la difesa, cioè trascinare i giocatori ovunque nel campo.
- Causa: il trascinamento era limitato a 2 passi in altezza e 1 in larghezza, e lasciando la carta a meno di 0,16 da un'altra i due si scambiavano.
- Ora: `Istruzioni.DY_MAX` 8 e `DX_MAX` 6 (passi da 0,08 e 0,12 di campo: ovunque); lo scambio avviene solo lasciando la carta proprio sopra un'altra (±0,08 in larghezza, ±0,05 in altezza); la griglia della scheda del giocatore resta di 5×3 (`DY_GRIGLIA`, `DX_GRIGLIA`). Il giocatore prende il ruolo della zona dove lo lasci (dietro le punte = MP, davanti alla difesa = MED o REG); il modulo si riconosce da solo come prima.
- L'effetto sulla partita resta entro ±5% (`Istruzioni.MAX_EFFETTO`). Test in `IstruzioniTest`.
- ANCORA DA FARE della richiesta tattiche di Marco (09/12): nuovi stili tattici, nuovi moduli, tattiche personali salvate (le ha chieste tutte). Motore: meglio Opus per stili e moduli; salvataggio delle tattiche personali va bene con Sonnet.
- NUOVA richiesta di Marco (09/12 20:34): "Vice allenatore molto più intelligente" (da chiarire).

## Lavoro 81 (09/12 sera, Opus; 0.9.106 / 115; da provare sul telefono)
Nazionali: "giornata 1004" (screenshot di Marco). Il turno delle partite delle nazionali è una chiave interna (1000 + giornata × 2 + partita; Under 21 2000 + giornata). Ora `Nazionali.descriviTurno` mostra "sosta prima della giornata 2 · partita 1 di 2". Test `NazionaliTurnoTest` (in TendenzaFMTest.kt).

## Lavoro 82 (09/12 sera, Opus; 0.9.106 / 115; da provare sul telefono)
Vice molto più intelligente, pezzo 1 di 4: ruoli e movimenti. Marco ha detto "Falli tutti" (4 pezzi: ruoli e movimenti, avversario e tattica, in partita, rosa e mercato); il vice resta solo consigliere.
- `engine/ViceTattico.kt` (+ `ViceTatticoTest`): idoneità a ogni ruolo dagli attributi (pesi per ruolo), rendimento = caratteristiche × affinità (ruolo mai provato = 45%) × condizione.
  - Scambi di ruolo tra titolari che fanno rendere di più (almeno +6%), con il perché (i due attributi migliori).
  - Titolare fuori ruolo (affinità < 60): panchinaro che rende di più, oppure "fagli imparare il ruolo".
  - Compiti adatti alle caratteristiche (es. centrale che imposta = costruttore; regista con fiato = tutto campo).
  - Contro l'avversario (undici previsto): duelli di velocità sulle fasce (terzino trattenuto o spinta), ali contro terzini lenti (restano alte), punta veloce contro i centrali (centrale che copre), punta letale (marcatura a uomo), il loro creatore di gioco (marcatura), la tua punta più veloce dei loro centrali.
- Ogni consiglio ha "Applica" (`ViceTattico.Mossa` → `vm.applicaMossa`: ruoli, compiti, cambio di titolare, marcatura, posizione libera). Parere "Formazione e tattica" fino a 8 punti.
- Prossimi pezzi: 2 avversario e tattica, 3 in partita, 4 rosa e mercato. Poi le tattiche nuove (stili, moduli, tattiche salvate).


## Lavoro 83 (09/12 sera, Sonnet; 0.9.116 / 125; da provare sul telefono)
- Squadre: toccando una squadra si apre la sua ROSA (non più solo la scheda). Toccando un giocatore si apre la trattativa d'acquisto (club, poi giocatore), la stessa del Mercato.
- Pulsante "Scheda club" per le finanze e i dati della squadra. "◀ Squadre" per tornare alla lista.
- La finestra di trattativa è stata spostata in `TrattativaDialog` (MercatoScreen.kt) e riusata. Il Mercato funziona come prima.
- Sulla tua squadra si vede la rosa ma non si fanno offerte.
- 0.9.109: nella rosa di un'altra squadra toccare il NOME apre la trattativa (prima apriva la scheda e non c'era modo di offrire). Nella trattativa c'è il pulsante "Scheda".

## Lavoro 84 (10/12, Sonnet; 0.9.116 / 125; da provare sul telefono)
- Vice pezzo 2 "avversario e tattica": nuovo engine/ViceAvversario.kt. Nel parere "Formazione e tattica" il vice consiglia il MODULO migliore contro lo schema abituale dell'avversario (se dà almeno +3% di forza) e lo STILE tattico (Controllo possesso, Gegenpress, Contropiede, Catenaccio, Parcheggia autobus...), con il motivo.
- Il tasto "Applica" cambia modulo + undici, oppure applica lo stile. Solo consigli: decidi tu.
- Nessun numero casuale. Il motore delle partite non è toccato.
- 0.9.111: un consiglio del vice già applicato non si ripropone più (controllo `ViceTattico.giaApplicata` su ruoli, compiti, marcature, posizioni libere, cambi, modulo, stile). Prima tornava sempre in lista.

## Lavoro 85 (10/12, Sonnet; 0.9.116 / 125; da provare sul telefono)
- Vice pezzo 3 "consigli in partita": ora legge l'andamento vero (occasioni degli ultimi 15 minuti). Se ci schiacciano consiglia di coprirsi; se comandiamo ma non segniamo consiglia ritmo veloce; se un loro giocatore ha fatto doppietta consiglia di raddoppiare la marcatura. Nei cambi indica anche chi entra (miglior panchinaro dello stesso ruolo).
- Solo consigli, con "Applica" dove c'è un'azione. Il motore non è toccato.

## Lavoro 86 (10/12, Sonnet; 0.9.116 / 125; da provare sul telefono)
- Vice pezzo 4 "rosa e mercato": nel parere Mercato ora dice quale RUOLO PRECISO manca (terzino, difensore centrale, mediano, centravanti), chiede l'ERede dei titolari over 32, segnala gli ESUBERI per reparto con i nomi da vendere, e le PROMESSE da non vendere.
- Questo chiude i 4 pezzi del vice (ruoli e movimenti, avversario e tattica, consigli in partita, rosa e mercato).

## Lavoro 87 (10/12, Sonnet; 0.9.116 / 125; da provare sul telefono)
- TATTICHE (tre cose richieste da Marco):
  1. NUOVI MODULI (in fondo alla lista, i salvataggi restano validi): 4-1-4-1, 4-3-1-2, 4-4-1-1, 3-4-1-2, 5-4-1, 4-2-4. Le squadre AI non li usano: la taratura non cambia.
  2. NUOVI STILI: Calcio totale, Gioco stretto, Equilibrio, Tutti all'attacco (ora 15 stili).
  3. LE MIE TATTICHE: in Tattica, pulsante "Le mie tattiche": salvi con un nome (max 12) modulo, mentalità, pressing, linea, ampiezza, fasce, piazzati, piano/stile, marcature, posizioni libere, titolari e ruolo/compito di ognuno. Carica e Elimina (con conferma). Stesso nome = sostituisce.
- Il "trascinare ovunque" in Tattica era già stato fatto (0.9.104/105).
- Risposte di Marco: "1 ok, 2 ok" = si va avanti con le tattiche; le domande aperte (crescita -30%, soglia frecce 2 punti, ripristino ingaggi) restano come sono.

## Lavoro 88 (10/12, Sonnet; 0.9.117 / 126; da provare sul telefono)
- Scheda del giocatore: sotto AZIONI c'è "Fai un'offerta" (giocatori di altri club e svincolati; non All Star, non i tuoi). Apre la solita trattativa (prima il club, poi il giocatore). Scelta A di Marco. Il motore e closeSeason non sono toccati.

## Lavoro 89 (10/12, Sonnet; 0.9.118 / 127; da provare sul telefono)
- Offerte in ogni momento. A mercato chiuso il giocatore firma e arriva il primo giorno di mercato aperto. Svincolati: subito.
- Scelta B di Marco: si paga all'arrivo; senza soldi l'affare salta. Salta anche se il giocatore ha cambiato squadra, si è ritirato, la rosa è piena o c'è il blocco fair play.
- `engine/AccordiMercato.kt` (+test), `arriviConcordati` nel ViewModel (chiamata da caricaExtra). closeSeason non toccata. Prestiti e scambi restano solo a mercato aperto.

## Lavoro 98 (14/12, Opus; 0.9.127 / 136; da provare sul telefono)
- Grafica 3D come le foto di ISS Deluxe di Marco.
- Scritte, bandiere e radar a metà grandezza (Pitch3D: `META` 0,5 e `QUOTA_RADAR` 0,15). Intro: Hud3D scala 1 (= metà, come in partita).
- Tutto schermo in 3D = telefono in orizzontale (SENSOR_LANDSCAPE), barre di sistema nascoste, campo su tutto lo schermo, comandi piccoli in alto (pausa, 🎥, 2D, ⤡). "⤡" o Indietro tornano alla vista normale.
- Scelta A: `Prospettiva.schermo(w, h, largo)`: su schermo largo i giocatori restano grandi come nel riquadro ISS e si vede più campo ai lati (Campo3D `largo`, passato da Manga quando c'è il riquadro). Test `schermoLargoStessaGrandezza`.
- Prato: solo strisce diagonali, più marcate (niente scacchi); grana di 1 pixel ogni 0,55 m.
- Giocatori: sagoma scura intorno a tutto il corpo (passata `sagoma` in AtletaHD), colori di maglia, calzoncini e guanti più vivi (`vivo()`), ombre più leggere.
- Intro: titolo ANDROCALCIO nuovo e originale (`TitoloPixel`): lettere a quadretti in rilievo, giallo→rosso, bordo blu, la "O" di ANDRO è un pallone, riflesso che scorre.
- Motore, risultati e closeSeason non toccati.

## Lavoro 99 (14/12, Opus; 0.9.128 / 137; da provare)
- Esultanza visibile. Le fasce "GOAL" e "0 - 1" ora sono piccole, in alto sotto il tabellone (Pitch3D).
- Telecamera più vicina al marcatore: `ZOOM_ESULTANZA` 2,1 (era 1,45); lo zoom forzato arriva più in fretta (Prospettiva, 0,07 per fotogramma).
- La scritta dell'esultanza è più piccola e in basso, sopra il radar (ScenaEsultanza, vale anche nel 2D).

## Lavoro 100 (14/12, Opus; 0.9.129 / 138; da provare)
- Dopo il gol tutti tornano nella propria metà, nei posti della formazione (engine/CalcioInizio.kt, test CalcioInizioTest).
- Chi ha subito batte: i suoi due più avanzati vanno sul pallone; gli avversari restano fuori dal cerchio di centrocampo.
- Nel fermo "CALCIO D'INIZIO" si corre (RIENTRO 0,075 ≈ 8 m/s), non si cammina. Il fermo dura il tempo del rientro (2-9 s), poi si batte.
- PallonePista: schieramentoCasa/Ospiti, batteCasa, tempoRientro(). Risultati del motore non toccati.

## Lavoro 101 (14/12, Opus; 0.9.130 / 139; da provare)
- Intervallo: fischio, i giocatori camminano in fila verso il tunnel (oltre la linea laterale vicina alla telecamera, TUNNEL_Y -0,06) per 7 s.
- Poi spogliatoi: il discorso all'intervallo (dialogo già esistente).
- Dopo il discorso: escono dal tunnel e corrono ai posti del calcio d'inizio (CalcioInizio), batte la squadra ospite; poi si gioca.
- PallonePista: intervallo(), secondoTempo(), fermo "INTERVALLO" (tradotto HALF-TIME). LiveMatchScreen: stato `spogliatoi`.
- Con velocità ×20 (veloce) niente camminata: solo il discorso, come prima.
