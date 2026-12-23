# Partita 3D vera (prova del 23/12, stile richiesto da Marco con le foto di un gioco 3D moderno)
Copiare la cartella in `/home/claude/prova3d`. `python3 pieghe.py; python3 corpo.py` crea stoffa e corpi; `python3 t2.py` le tre immagini; `python3 film.py 0 2` e `python3 film.py 1 2` i fotogrammi in `fot/`.
- `corpo.py`: corpo, divisa, scarpe e capelli da superfici matematiche, con pesi per 17 ossa. Due livelli: vicino e lontano.
- `scheletro.py`: dalle pose di `../giocatori_hd/pose.py` alle ossa. `film.py`: corsa con accelerazione, sguardo alla palla, corpi che non si attraversano.
- `motore.js`, `scena.js`: OpenGL ES 3.0 (WebGL2). Gli shader si riusano su Android con GLSurfaceView.
- NON ancora nell'app. Velocità sul telefono da misurare.
- `cane.py`: Biagio (scheletro, pose, pelo a strati). `t3.py` provini, `ritratto.py` ritratto, `biagio_figure.py` figure retroHD (circa 25 minuti), `film2.py` la sua scenetta.
