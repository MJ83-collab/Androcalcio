#!/usr/bin/env python3
"""Genera la colonna sonora chiptune di Androcalcio (originale, stile anni '90) con la sola libreria standard.
Uso: python3 tools/genera_musica.py   -> scrive app/src/main/res/raw/*.wav
Melodie scritte qui: nessun brano esistente. WAV 8 bit mono 11025 Hz (piccoli)."""
import math, random, struct, wave, os

SR = 11025
OUT = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "res", "raw")

def freq(nota):   # nota MIDI -> Hz
    return 440.0 * 2 ** ((nota - 69) / 12)

def onda(tipo, fase):
    f = fase % 1.0
    if tipo == "quadra": return 1.0 if f < 0.5 else -1.0
    if tipo == "impulso": return 1.0 if f < 0.25 else -1.0
    if tipo == "triangolo": return 4 * abs(f - 0.5) - 1
    return 0.0

def nota(buf, inizio, durata, midi, vol, tipo):
    n0 = int(inizio * SR); n = int(durata * SR); f = freq(midi)
    for i in range(n):
        if n0 + i >= len(buf): break
        env = min(1.0, i / (0.01 * SR)) * max(0.0, 1.0 - i / n) ** 0.6
        buf[n0 + i] += onda(tipo, f * i / SR) * vol * env

def percussione(buf, inizio, kind):
    n0 = int(inizio * SR); r = random.Random(int(inizio * 1000))
    n = int((0.09 if kind == "hat" else 0.14) * SR)
    for i in range(n):
        if n0 + i >= len(buf): break
        env = (1 - i / n) ** 2
        if kind == "cassa": v = math.sin(2 * math.pi * (110 - 70 * i / n) * i / SR)
        else: v = r.uniform(-1, 1)
        buf[n0 + i] += v * env * (0.45 if kind == "cassa" else 0.2)

def salva(nome, buf):
    m = max(1e-9, max(abs(x) for x in buf))
    dati = bytes(int(128 + 120 * x / max(m, 1.0)) & 0xFF for x in buf)
    with wave.open(os.path.join(OUT, nome + ".wav"), "wb") as w:
        w.setnchannels(1); w.setsampwidth(1); w.setframerate(SR); w.writeframes(dati)

def colonna_partita():
    """Tema brillante in La minore, 8 battute a 128 bpm, in loop."""
    bpm = 128; q = 60 / bpm; battute = 8
    buf = [0.0] * int(battute * 4 * q * SR)
    # Accordi: Am F C G, due volte (radice, terza, quinta)
    accordi = [(57, 60, 64), (53, 57, 60), (60, 64, 67), (55, 59, 62)] * 2
    melodia = [  # (battuta, tempo, durata in quarti, nota)
        (0, 0, 1, 76), (0, 1, 1, 72), (0, 2, 2, 69),
        (1, 0, 1, 72), (1, 1, 1, 69), (1, 2, 2, 65),
        (2, 0, 1, 72), (2, 1, 1, 76), (2, 2, 2, 79),
        (3, 0, 1, 77), (3, 1, 1, 74), (3, 2, 2, 71),
        (4, 0, 1, 76), (4, 1, 0.5, 79), (4, 1.5, 0.5, 76), (4, 2, 2, 72),
        (5, 0, 1, 72), (5, 1, 1, 69), (5, 2, 2, 77),
        (6, 0, 1, 76), (6, 1, 1, 72), (6, 2, 1, 79), (6, 3, 1, 76),
        (7, 0, 2, 74), (7, 2, 2, 71),
    ]
    for b, (r, t, qn) in enumerate(accordi):
        t0 = b * 4 * q
        for k in range(8):                       # arpeggio veloce
            nota(buf, t0 + k * q / 2, q / 2 * 0.9, (r, t, qn)[k % 3] + 12, 0.10, "impulso")
        nota(buf, t0, 2 * q, r - 12, 0.28, "triangolo")      # basso
        nota(buf, t0 + 2 * q, 2 * q, r - 12, 0.28, "triangolo")
        for k in range(4):
            percussione(buf, t0 + k * q, "cassa" if k % 2 == 0 else "hat")
            percussione(buf, t0 + k * q + q / 2, "hat")
    for b, t, d, m in melodia:
        nota(buf, (b * 4 + t) * q, d * q * 0.95, m, 0.22, "quadra")
    return buf

def folla():
    """Brusio di folla in loop: rumore filtrato con onde lente."""
    r = random.Random(7); n = 4 * SR; buf = []; y = 0.0
    for i in range(n):
        y += 0.18 * (r.uniform(-1, 1) - y)
        buf.append(y * (0.6 + 0.4 * math.sin(2 * math.pi * i / n * 2)))
    return buf

def inno(spartito, bpm, vol=0.3):
    """Spartito = lista (nota MIDI o None, durata in quarti). Suono pieno: melodia + basso triangolo."""
    q = 60 / bpm; tot = sum(d for _, d in spartito) * q + 0.4
    buf = [0.0] * int(tot * SR); t = 0.0
    for m, d in spartito:
        if m is not None:
            nota(buf, t, d * q * 0.95, m, vol, "quadra")
            nota(buf, t, d * q * 0.95, m - 12, vol * 0.7, "triangolo")
        t += d * q
    return buf

def fischio(buf, inizio, durata=0.5):
    """Fischio dell'arbitro: tono acuto con trillo."""
    n0 = int(inizio * SR); n = int(durata * SR)
    for i in range(n):
        if n0 + i >= len(buf): break
        f = 2900 + 180 * math.sin(2 * math.pi * 28 * i / SR)
        env = min(1.0, i / (0.01 * SR)) * (1 if i < n * 0.8 else (n - i) / (n * 0.2))
        buf[n0 + i] += math.sin(2 * math.pi * f * i / SR) * 0.35 * env

def calcio(buf, inizio, forza=0.6):
    """Tocco di palla: colpo sordo breve."""
    n0 = int(inizio * SR); n = int(0.08 * SR); r = random.Random(int(inizio * 977))
    for i in range(n):
        if n0 + i >= len(buf): break
        env = (1 - i / n) ** 3
        buf[n0 + i] += (math.sin(2 * math.pi * (180 - 120 * i / n) * i / SR) * 0.8 + r.uniform(-1, 1) * 0.3) * env * forza

def boato(buf, inizio, durata):
    """Boato della folla al gol: rumore filtrato che sale e scende."""
    n0 = int(inizio * SR); n = int(durata * SR); r = random.Random(11); y = 0.0
    for i in range(n):
        if n0 + i >= len(buf): break
        y += 0.25 * (r.uniform(-1, 1) - y)
        k = i / n
        env = min(1.0, k / 0.08) * (1 - k) ** 0.7
        buf[n0 + i] += y * 1.6 * env

def intro():
    """Intro di 10 secondi (tempi uguali a engine/Intro.kt): tema veloce in Re maggiore, fischio, tocchi, tiro,
    boato del gol, poi accordo finale del titolo. Melodia originale."""
    bpm = 150; q = 60 / bpm; tot = 10.0
    buf = [0.0] * int(tot * SR)
    accordi = [(62, 66, 69), (59, 62, 66), (55, 59, 62), (57, 61, 64)] * 2   # D Bm G A
    melodia = [(0, 1, 74), (1, .5, 78), (1.5, .5, 81), (2, 2, 78), (4, 1, 76), (5, .5, 74), (5.5, .5, 76), (6, 2, 71),
               (8, 1, 74), (9, .5, 79), (9.5, .5, 83), (10, 2, 79), (12, 1, 81), (13, 1, 78), (14, 2, 76),
               (16, 1, 78), (17, 1, 81), (18, 2, 86)]
    for b, (r, t, qn) in enumerate(accordi[:4]):          # 4 battute = 6,4 s di azione
        t0 = b * 4 * q
        for k in range(8):
            nota(buf, t0 + k * q / 2, q / 2 * 0.9, (r, t, qn)[k % 3] + 12, 0.09, "impulso")
        nota(buf, t0, 2 * q, r - 12, 0.26, "triangolo"); nota(buf, t0 + 2 * q, 2 * q, r - 5, 0.26, "triangolo")
        for k in range(4):
            percussione(buf, t0 + k * q, "cassa" if k % 2 == 0 else "hat"); percussione(buf, t0 + k * q + q / 2, "hat")
    for t, d, m in melodia:
        if t * q < 6.6: nota(buf, t * q, d * q * 0.95, m, 0.2, "quadra")
    fischio(buf, 0.15)
    for t in (1.1, 1.8, 3.2): calcio(buf, t)
    calcio(buf, 4.3, 1.0)                                   # tiro
    boato(buf, 4.9, 3.6)
    # Titolo: accordo pieno a 7,0 s, rullata e ultimo accordo che sfuma
    for k in range(6): percussione(buf, 6.6 + k * 0.066, "cassa")
    for m in (62, 66, 69, 74, 78):
        nota(buf, 7.0, 0.5, m, 0.16, "quadra")
        nota(buf, 7.55, 2.3, m, 0.14, "quadra")
    nota(buf, 7.0, 2.8, 50, 0.3, "triangolo")
    return buf

# Melodie di pubblico dominio (semplificate, prime frasi). In Do maggiore. 60 = Do centrale.
GOD_SAVE = [(60,1),(60,1),(62,1),(59,1.5),(60,.5),(62,1),(64,1),(64,1),(65,1),(64,1.5),(62,.5),(60,1),(62,1),(60,1),(59,1),(60,3)]
MARSIGLIESE = [(62,.5),(67,1.5),(67,.5),(67,1),(71,1),(72,1.5),(72,.5),(72,1),(69,1),(71,1.5),(71,.5),(71,1),(67,1),(67,3)]
# Inno originale generico (fanfara) per tutte le altre squadre
FANFARA = [(60,.5),(64,.5),(67,1),(67,.5),(72,.5),(71,1),(67,1),(64,1),(65,.5),(69,.5),(72,1),(71,1),(67,1),(72,3)]

if __name__ == "__main__":
    import sys
    os.makedirs(OUT, exist_ok=True)
    random.seed(1)
    if sys.argv[1:] == ["intro"]:            # solo l'intro: gli altri file restano come sono
        salva("intro", intro()); print("fatto"); sys.exit(0)
    salva("musica_partita", colonna_partita())
    salva("folla_loop", folla())
    salva("inno_inghilterra", inno(GOD_SAVE, 140))
    salva("inno_francia", inno(MARSIGLIESE, 150))
    salva("inno_generico", inno(FANFARA, 140))
    print("fatto")
