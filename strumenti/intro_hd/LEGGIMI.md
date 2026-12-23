# Intro in pixel art HD
Copiare la cartella in `/home/claude/prova` e lavorare lì. Prima volta:
```
gcc -O3 -march=native -ffast-math -fopenmp -shared -fPIC rm.c -o rm.so -lm
gcc -O3 -ffast-math -shared -fPIC svf.c -o svf.so -lm
python3 musica98.py          # 3 temi × 2 finali (wav e mp3)
```
- Provini: `python3 filmato.py gol foglio 1,3,4.4,8` crea `prov_gol.png` (anche `fuori`).
- Filmato: `OMP_NUM_THREADS=1 python3 filmato.py gol 0 1` (e `fuori` in parallelo): 24 fotogrammi al secondo, circa 20 minuti.
- Montaggio: `ffmpeg -framerate 24 -i fot_gol/%04d.png -i 1_rock_gol.wav -vf scale=1280:720:flags=neighbor -c:v libx264 -crf 20 -pix_fmt yuv420p -c:a aac -shortest intro_gol.mp4`
- `FILM` in `filmato.py` elenca le scene con i tempi, agganciati ai tagli della musica.
