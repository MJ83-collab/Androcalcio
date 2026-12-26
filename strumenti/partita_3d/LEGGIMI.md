# Partita 3D vera (prova del 23/12, stile richiesto da Marco con le foto di un gioco 3D moderno)
Copiare la cartella in `/home/claude/prova3d`, più `motore.js` e `scena.js` da `app/src/main/assets/k83` (unica copia, la stessa dell'app). `python3 pieghe.py; python3 corpo.py` crea stoffa e corpi; `python3 t2.py` le tre immagini; `python3 film.py 0 2` e `python3 film.py 1 2` i fotogrammi in `fot/`.
- `corpo.py`: corpo, divisa, scarpe e capelli da superfici matematiche, con pesi per 17 ossa. Due livelli: vicino e lontano.
- `scheletro.py`: dalle pose di `../giocatori_hd/pose.py` alle ossa. `film.py`: corsa con accelerazione, sguardo alla palla, corpi che non si attraversano.
- `motore.js`, `scena.js`: OpenGL ES 3.0 (WebGL2). Gli shader si riusano su Android con GLSurfaceView.
- **Nell'app (0.9.172)**: `assets/k83` (pagina.html, motore.js, scena.js, partita.js, corpi, pose), `ui/components/Campo83K.kt` (vista e regista), `engine/Scena83K.kt` (messaggi, +test). Gira in una WebView con soli file dell'app, mai internet. Velocità sul telefono da misurare (si legge in campo e in Opzioni).
- `pose_app.py`: scrive `assets/k83/pose.bin` e `pose.json` (tutte le mosse, anche tuffo, scivolata, caduta, testa...). Una mossa nuova va aggiunta anche a `Scena83K.MOSSE`, stesso ordine.
- `prova_app.py`: provini dello stile come nell'app, senza telefono (circa 10 secondi). Guardarli a ogni modifica.
- `cappello.py`: cappellino di Biagio in stoffa, a sei spicchi, visiera dietro. In `assets/k83/cane.bin` c'è una versione con meno punti (`maglia_cane(.0135)` e griglie ridotte in `cappello.py`).
- `cane.py`: Biagio (scheletro, pose, pelo a strati). `t3.py` provini, `ritratto.py` ritratto, `biagio_figure.py` figure retroHD (circa 25 minuti), `film2.py` la sua scenetta.
- **Movimento con contatti veri (23/12, richiesta di Marco):** `fisica.py` (passi con piede piantato, inerzia del busto, palla che striscia, rotola, rimbalza e gira), `gioco.py` (palla libera: il copione dice chi e che tocco, la fisica decide dove e quando; `python3 gioco.py` stampa contatti e scivolamento), `film4.py` (`fai`, poi `rendi 0 2` e `rendi 1 2`). Sostituisce il movimento di `film.py`.
- `difesa.py`: tabelle di angoli per difensori, portieri, arbitro, reazioni e mani di Biagio; il contatto con l'erba si calcola da solo. Dopo una modifica: `pose_app.py`.
- `leccata.py`: finale delle scenette (30 figure, due stili). Scrive da solo i due webp in `drawable-nodpi`; guardarli prima di fare commit.

- Dopo `corpo.py` lanciare una volta `python3 liscia.py <cartella con corpo1.bin>` (liscia capelli e divisa; non va lanciato due volte).

- Testa: dal 24/12 viene dal modello base di MakeHuman (CC0). Dopo `corpo.py` e `liscia.py`: `python3 testa_mh.py <makehuman/data> <cartella con corpo1.bin>` (repo makehumancommunity/makehuman; il programma AGPL non va mai copiato).

- Ordine dopo `corpo.py`: `liscia.py` (una volta sola), `testa_mh.py`, `manica.py` (maniche strette e mezza spalla; si puo' ripetere).
- `strisce/`: strisce di fotogrammi del codice vero dell'app. `dump.sh` + `strisce.py` per infortunio, parata, intro e rovesciata; `dumpfx.sh` + `fx.py fuoco razzo ...` per gli effetti. Copiarle in `/home/claude/lav`.
- **26/12**, in `strisce/`: `primo.py` primi piani; `contatti.py` piede sul pallone e mano addosso; `compen.py dump.json giocata.json` misura i corpi che si attraversano (deve dare 0); `costo.py` millisecondi per passo; `dumppre.sh` poi `pre.py v` e `pre.py o` per stelle e allenatori. Gli script usano `/opt/gradle/lib`.
- **Modelli del 26/12**: `viso.py` (volto, capelli, colletto) parte sempre dal corpo1 della 0.9.191; `cane_app.py` rifa' Biagio per l'app e riprende il cappellino da un cane.bin gia' fatto. Se cambia `TESTA` in `cane.py`, cambiare lo stesso numero in `motore.js` (FS_C). Provini: `strisce/volti.py`, `strisce/can.py`.
