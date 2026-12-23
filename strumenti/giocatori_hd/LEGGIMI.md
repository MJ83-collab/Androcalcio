# Giocatori nuovi (corsa, tiro, passaggio, esultanza)
Le figure nascono dal motore dell'intro (`../intro_hd`). Il gioco le legge da `app/src/main/assets/giocatori.bin`.
```
(cd ../intro_hd && gcc -O3 -march=native -ffast-math -fopenmp -shared -fPIC rm.c -o rm.so -lm)
gcc -O3 -march=native -ffast-math -shared -fPIC orto.c -o orto.so -lm
python3 prova1.py     # provini colorati in /tmp/a.png, b.png, c.png
python3 atlante.py    # rifa giocatori.bin (circa 4 minuti)
```
- `pose.py`: una funzione per movimento. Per aggiungere un gesto: funzione, voce in `POSE`, nome in `TUTTE` di `atlante.py` se serve anche dall'alto.
- `figura.py`: disegna indici (materiale e tono), non colori. L'ordine di `MATI` deve restare uguale a `engine/FigureHD.kt`.
- Nel gioco: `FigureHD.mossa` sceglie il movimento, `ui/components/GiocatoreNuovo.kt` lo disegna.
- Gesti non ancora fatti (controllo, testa, tuffo, scivolata, contrasti, panchina): li disegna `AtletaHD.kt`.
- Banco: `bash prova.sh partita festa film spesa` (dopo `tutto.sh`).
