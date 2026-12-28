# Biagio: un solo modello per tutti i giochi (28/12)
Richiesta di Marco: stesso modello e stesse movenze in Androcalcio, Canestro Furia e La stanza in piu'. SI CORREGGE QUI, poi si riporta negli altri.
Aspetto dalla foto del vero Biagio (28/12). La foto NON va nelle repo.

Per lavorarci: copiare questa cartella in `/home/claude/bia`, con dentro `motore.js` (= `motore_originale.js`), `cane.json`, `cane_pose.bin` (da `app/src/main/assets/k83`).
1. `foto.py`: forma (occhi, naso, muso, lingua). Parte da `cane_orig.bin`, scrive `cane.bin`. Copiarlo in `assets/k83/`.
2. `pagina.py`: elenco dei ritocchi a colori e pelo, piu' la scena con la torcia. `comune.py motore.js <motore dell'app>` scrive lo shader nell'app e `shader_comune.js`. ATTENZIONE: riscrive `motore.js` a partire dall'originale: se il motore dell'app e' cambiato nel frattempo, sostituire a mano solo `FS_C` e `VS_C`.
3. `figure.py figure|ritratto|leccata`: rifa' `biagio.bin`, `biagio_ritratto.webp`, `leccata_*.webp`. `leggi_figure.py` per guardarle.
4. Canestro Furia: `porta_canestro.py` (maglie e pose). `porta_canestro_shader.py` ha gia' fatto il passaggio di shader e passo: rilanciarlo solo sul file vecchio (0.23.0).
5. Unity: `glb.py` scrive `Biagio.glb`, `leggi.py` lo controlla.
Movimenti (7): fermo, trotta, galoppa, pipi, seduto, gioca, annusa. Si creano in `partita_3d/atleta/cane2.py`.
Vestiti: cappellino rosso e pettorina azzurra in Androcalcio e Canestro Furia; niente nella Stanza in piu' (1871).
