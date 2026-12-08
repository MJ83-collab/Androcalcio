# Androcalcio: riepilogo per una nuova chat (08/12/2026)

## 1. Istruzioni per Claude
- Allegato come primo messaggio. Leggi questo file, poi `report.md` nel repo (storico completo, lavori 1-54).
- Marco **non è un programmatore**. Rispondi in italiano, con frasi brevi e un'idea per frase, passo passo.
- Prima di modificare chiedi sempre, salvo delega per quella sessione. Scrivi quale modello serve (Sonnet di default, Opus per grafica 3D, animazioni e motore) e "sono al N di M lavori".
- Dopo circa 5 domande aggiorna `report.md` nel repo e proponi una chat nuova. Usa meno token possibile.

## 2. Contesto
- Gioco Android gestionale di calcio, ispirato a PC Calcio e a ISS Deluxe (Konami, 1995). Firmato "by Marco Jannino".
- Repo GitHub: `MJ83-collab/Androcalcio`. Rami `main` e `feat/psicologo`, tenuti uguali.
- Kotlin con Jetpack Compose e database Room (v27).
- Il Gradle locale non funziona (niente rete). Le build si controllano su GitHub Actions:
  - `Build APK`: test e APK.
  - `Release`: crea l'APK pubblicato quando la versione è nuova.
- Telefono di Marco: Honor Magic 6 Pro. Marco prova gli APK e manda screenshot e log di crash.

## 3. Cartelle principali (`app/src/main/java/it/androcalcio/`)
| Cartella / file | A cosa serve |
|---|---|
| `AndrocalcioViewModel.kt` | Logica di gioco e avvisi (`_notice`). **`closeSeason` non va mai toccata.** |
| `engine/` | Motore: LiveMatch, TipoGol, Arbitri, Animazioni, ScenaTiro, Esultanza, DateGiornate, Nazionali, ClipScout, Lavagna, PiazzatiPersonali, Duelli |
| `ui/` | Schermate: AndrocalcioApp (menu), IntroScena, LiveMatchScreen, Manga (2D, PallonePista), Tattica, Calendario… |
| `ui/components/` | Pitch3D (Campo3D, Hud3D), AtletaHD (pose), Tr.kt (`Text` che traduce) |
| `ui/Traduzioni.kt` e `ui/TraduzioniEn*.kt` | Dizionario dall'italiano all'inglese |
| `res/raw/` | Suoni; `folla_loop.ogg` = rumore dello stadio, dall'mp3 di Marco |
| `app/src/test/` | Test JUnit (girano sulla CI) |

## 4. Regole tecniche
- **Traduzioni**: ogni testo italiano nuovo va aggiunto a una mappa `EN_*` registrata in `TUTTE` (Traduzioni.kt).
  - I segnaposto si scrivono `{}`.
  - Un `{}` alla fine del modello "mangia" le frasi che seguono: scrivi modelli che coprono il messaggio intero.
  - Non usare `Regex("\\{}")`: su Android manda in crash l'app. C'è `riempi()`.
- **Kotlin**: niente `vararg` di `Color` (è una value class): usa `List<Color>`.
- **Motore**: `rng` decide il risultato, `rngI` decide solo la scena. Gli effetti visivi non devono cambiare i risultati.
- **Gol**: TipoGol decide il tipo di gol. Scena, replay, telecronaca e scritta GOAL leggono lo stesso valore.
- **Push**: `git pull --rebase` e poi `git push origin HEAD:main HEAD:feat/psicologo`.
- **Versione**: alzarla in `app/build.gradle.kts` a ogni rilascio. Attuale: **0.9.70 (code 79)**.
- **Controllo build**: `gh run list --repo MJ83-collab/Androcalcio --branch main`.
  - Rosso: leggi il log con `gh run view <id> --log-failed`.
  - "adb Broken pipe" o HTTP 500: `gh run rerun <id> --failed`.
  - Push che non fa partire le build: `gh workflow run build-apk.yml --ref main`.

## 5. Ultimi lavori (08/12)
| Versione | Cosa | Build |
|---|---|---|
| 0.9.67 | Avvisi del ViewModel tradotti (`TraduzioniEnAvvisi.kt` e il suo test) | verde |
| 0.9.68 | Crash in inglese corretto (`riempi`). Intro: portiere che resta a terra, corsa più lenta, tribuna con bandiere, lettere a bandiere, titolo con © | rossa (vararg) |
| 0.9.69 | Correzione della 0.9.68 e intro dinamica: azione a caso (`Copione`: rigore, punizione, contropiede, cross e testa, rovesciata), gara e minuto a caso, telecamera che segue la palla, folla dell'mp3 sotto | verde |
| 0.9.70 | Menu laterale in ordine alfabetico in italiano e inglese (`inOrdineAlfabetico`, Home in cima) | **da verificare** |

## 6. Regole decise da Marco
- Mai toccare `closeSeason`.
- Intro: si devono vedere il portiere e tutta la porta. Deve essere "dinamica", cioè:
  - diversa a ogni avvio;
  - con più movimento e più azioni;
  - con un titolo calcistico e i cori dello stadio dal suo mp3.
- Lo stadio usa come base l'audio dell'mp3 di Marco.
- La telecronaca segue il tipo di gol.
- L'arbitro e i guardalinee devono vedersi bene.
- Calendario: si parte a metà agosto. Soste per le nazionali prima delle giornate 2, 7, 12 e 30.

## 7. Richiesta nuova da fare (Opus, un pezzo alla volta, chiedere a Marco da dove partire)
Testo di Marco: *"Il motore del gioco sul campo, dei giocatori sia miei che avversari e dell'arbitro e guardalinee deve essere all'avanguardia e realistico con comportamenti coerenti all'azione. La fisica dei corpi e dei palloni e dei giocatori come impatti e traiettorie deve essere all'avanguardia. Il pubblico deve essere vivo e deve esaltarsi o protestare. Se un giocatore ha un infortunio che sembra grave o è grave entra la barella con i medici. Poi se non è grave può rientrare da bordo campo. Le punizioni: l'arbitro deve fare rispettare la distanza."*

Proposta di pezzi da confermare con Marco:
1. Comportamenti coerenti con l'azione: smarcamenti, coperture, pressing, linea del fuorigioco, arbitro che segue l'azione e guardalinee sulla linea.
2. Fisica:
   - palla con effetto, rimbalzi, attrito del prato e vento;
   - contrasti con massa e velocità, cadute.
3. Pubblico vivo: esultanze, proteste e fischi legati agli eventi, nella grafica e nell'audio.
4. Infortuni: barella con i medici se l'infortunio è grave o sembra grave. Se non è grave, il giocatore rientra da bordo campo dopo un cenno dell'arbitro.
5. Punizioni: l'arbitro misura i passi, la barriera indietreggia a 9,15 m e c'è la bomboletta.

Ogni pezzo deve avere build verde. Gli effetti solo visivi devono usare `rngI`.

## 8. Punti aperti e cose non verificate
- **Niente è stato provato sul telefono dalla 0.9.55 in poi.** Da controllare:
  - intro nuova: le 5 azioni, la tribuna, le lettere, il volume della folla;
  - menu in ordine alfabetico;
  - pose acrobatiche;
  - telecamere Alta e Dietro;
  - clip e lavagna sugli schermi piccoli;
  - date di una carriera già iniziata.
- Intro, cose da verificare:
  - nella CONTROPIEDE le scivolate potrebbero sembrare strane;
  - la rovesciata va vista sul telefono;
  - le lettere a bandiere a 72 sp potrebbero uscire dallo schermo.
- Traduzioni: restano in italiano gli avvisi fuori dal ViewModel e alcuni messaggi con pezzi condizionali.
- Prezzi dei macchinari del giardiniere: scelti da Claude, da confermare.
- Cloud e sfide online: servono un server e la configurazione Google. Da decidere con Marco.

## 9. Come ridare a Claude la situazione
- Allegare questo file e scrivere cosa si vuole fare.
- Claude clona il repo (con `add_repo`) e legge `report.md`.
- Per un crash: incollare il testo dell'errore (come quello di `PatternSyntaxException` dell'08/12).
- Per la grafica: mandare screenshot o video.

## 10. Comando per ripartire
- Opus: `/model claude-opus-5-5`, poi scrivere: *"Leggi il riepilogo allegato e report.md. Controlla la build della 0.9.70. Chiedimi da quale pezzo del motore partire (punto 7) e fallo con build verde."*
- Sonnet (lavori piccoli: traduzioni, testi, ritocchi di volume e tempi): `/model claude-sonnet-5-5`.
