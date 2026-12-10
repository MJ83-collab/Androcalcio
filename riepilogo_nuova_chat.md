# Androcalcio: riepilogo per una nuova chat (10/12/2026)

## 1. Istruzioni per Claude
- Allegato come primo messaggio. Leggi questo file, poi `report.md` nel repo (storico completo, lavori fino all'87).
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
- **Versione**: alzarla in `app/build.gradle.kts` a ogni rilascio. Attuale: **0.9.124 (code 133)**.
- **Controllo build**: `gh run list --repo MJ83-collab/Androcalcio --branch main`.
  - Rosso: leggi il log con `gh run view <id> --log-failed`.
  - "adb Broken pipe" o HTTP 500: `gh run rerun <id> --failed`.
  - Push che non fa partire le build: `gh workflow run build-apk.yml --ref main`.

## 5. Ultimi lavori (10/12), build e release verdi
- 90-91: Fisioterapisti (una riga per giocatore) e Carichi con il recupero.
- 92: i giovani crescono anche senza mentore (mentore +25%). Percentuali confermate da Marco.
- 93: 47 trofei, ognuno con un bonus. Valori confermati da Marco.
- 94: nomi degli sponsor sui cartelloni 3D diagonale e sulla pianta dello stadio.
- 95: nuovi attrezzi, squadre di cantiere (fino a 8 cantieri) e 17 migliorie. Costi ed effetti da confermare.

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

## 7. Da fare
- Punto 7 (ultimo): Analista video più utile. Dove calciano i rigoristi avversari e dove si buttano i portieri; comunicazioni ai giocatori sul prossimo avversario e su dove migliorare; lo staff ne tiene conto. Chiedere ok. Se tocca il motore, serve Opus.
- Marco prova la 0.9.124 sul telefono. In particolare: cartelloni 3D diagonale e pianta dello stadio (grafica mai vista a schermo).

## 8. Come ripartire
- Allegare questo file. Claude clona il repo e legge `report.md`.
- Per un crash: incollare il testo dell'errore. Per la grafica: screenshot o video.
- Modello: Sonnet. Opus solo per motore, grafica 3D e animazioni.
