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

def salva(nome, buf, alta=False):
    """alta = 16 bit (per l'intro); altrimenti 8 bit piccoli."""
    m = max(1e-9, max(abs(x) for x in buf))
    with wave.open(os.path.join(OUT, nome + ".wav"), "wb") as w:
        w.setnchannels(1); w.setframerate(SR)
        if alta:
            w.setsampwidth(2); w.writeframes(b"".join(struct.pack("<h", int(30000 * x / max(m, 1.0))) for x in buf))
        else:
            w.setsampwidth(1); w.writeframes(bytes(int(128 + 120 * x / max(m, 1.0)) & 0xFF for x in buf))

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


def _voce_folla(buf, inizio, durata, f0, f1, vol, vib=5.0, seme=1, rumore=0.5, picco=0.3):
    """Voce collettiva: molte voci leggermente stonate che scivolano da f0 a f1, con rumore di fondo."""
    n0 = int(inizio * SR); n = int(durata * SR); r = random.Random(seme)
    voci = [(r.uniform(0.94, 1.06), r.uniform(0, 6.28), r.uniform(3.5, 6.5)) for _ in range(14)]
    y = 0.0
    for i in range(n):
        if n0 + i >= len(buf): break
        k = i / n
        f = f0 + (f1 - f0) * k
        env = min(1.0, k / picco) * min(1.0, (1 - k) / 0.25)
        v = 0.0
        for (d, ph, vb) in voci:
            v += math.sin(2 * math.pi * f * d * i / SR + ph + 0.4 * math.sin(2 * math.pi * vb * i / SR))
        y += 0.3 * (r.uniform(-1, 1) - y)
        buf[n0 + i] += (v / 14 + y * rumore) * env * vol

def folla_boato():
    """Gol: boato lungo che esplode e si spegne."""
    buf = [0.0] * (4 * SR)
    boato(buf, 0, 4.0)
    _voce_folla(buf, 0.0, 3.6, 330, 420, 0.7, seme=3, rumore=0.2, picco=0.12)
    return buf

def folla_ooh():
    """Occasione mancata, parata o palo: 'uuuh' che sale e poi cade."""
    buf = [0.0] * int(2.2 * SR)
    _voce_folla(buf, 0.0, 1.0, 260, 430, 0.8, seme=5, rumore=0.15, picco=0.7)
    _voce_folla(buf, 1.0, 1.2, 430, 220, 0.7, seme=6, rumore=0.15, picco=0.05)
    return buf

def folla_sospiro():
    """Gol subito in casa: 'aaah' di delusione che scende."""
    buf = [0.0] * int(1.8 * SR)
    _voce_folla(buf, 0.0, 1.8, 330, 170, 0.7, seme=8, rumore=0.2, picco=0.1)
    return buf

def folla_fischi():
    """Fischi e 'buuu' per falli, cartellini e arbitro."""
    buf = [0.0] * (3 * SR); r = random.Random(13)
    _voce_folla(buf, 0.0, 3.0, 130, 110, 0.5, seme=9, rumore=0.3, picco=0.2)
    for _ in range(22):
        t = r.uniform(0.0, 2.4); d = r.uniform(0.4, 0.9); f = r.uniform(2300, 3300); n0 = int(t * SR); n = int(d * SR)
        for i in range(n):
            if n0 + i >= len(buf): break
            k = i / n
            buf[n0 + i] += 0.07 * math.sin(2 * math.pi * f * i / SR + 6 * math.sin(2 * math.pi * 28 * i / SR)) * min(1.0, k / 0.1) * (1 - k)
    return buf

def folla_coro():
    """Incitamento: battimani e coro a tre note, ritmico."""
    buf = [0.0] * (4 * SR); r = random.Random(17)
    for b in range(8):                                   # 2 battiti al secondo
        t = b * 0.5; n0 = int(t * SR); n = int(0.09 * SR); y = 0.0
        for i in range(n):
            if n0 + i >= len(buf): break
            y += 0.6 * (r.uniform(-1, 1) - y)
            buf[n0 + i] += y * (1 - i / n) ** 2 * 0.9
    for k, (f, t) in enumerate([(247, 0.0), (247, 1.0), (294, 2.0), (330, 3.0)]):
        _voce_folla(buf, t, 0.9, f, f * 0.98, 0.45, seme=20 + k, rumore=0.1, picco=0.2)
    return buf

def folla_tensione():
    """Prima di un rigore: brusio basso che sale piano."""
    buf = [0.0] * (3 * SR)
    _voce_folla(buf, 0.0, 3.0, 150, 190, 0.35, seme=30, rumore=0.5, picco=0.9)
    return buf


def _applauso(buf, inizio, durata, densita, vol, seme):
    """Tanti battimani sparsi: brevi colpi di rumore filtrato, a caso nel tempo."""
    r = random.Random(seme); n0 = int(inizio * SR); n = int(durata * SR)
    for _ in range(int(densita * durata)):
        t = r.uniform(0, durata); c0 = n0 + int(t * SR); lung = int(r.uniform(0.012, 0.03) * SR); y = 0.0
        k = t / durata; env = min(1.0, k / 0.1) * min(1.0, (1 - k) / 0.35)
        a = vol * env * r.uniform(0.4, 1.0)
        for i in range(lung):
            if c0 + i >= len(buf): break
            y += 0.7 * (r.uniform(-1, 1) - y)
            buf[c0 + i] += y * (1 - i / lung) ** 3 * a

def folla_applausi():
    """Applauso dello stadio (barella, vittoria): battimani fitti che si spengono piano."""
    buf = [0.0] * int(4.5 * SR)
    _applauso(buf, 0.0, 4.5, 900, 0.9, 41)
    _voce_folla(buf, 0.0, 4.0, 200, 180, 0.12, seme=42, rumore=0.3, picco=0.3)
    return buf

def folla_battimani():
    """Piazzato a favore: battimani all'unisono che accelerano, brusio che sale."""
    buf = [0.0] * int(4.0 * SR); r = random.Random(43); t = 0.0; passo = 0.62
    while t < 3.8:
        for _ in range(40):                               # 40 mani quasi insieme
            c0 = int((t + r.uniform(0, 0.025)) * SR); lung = int(0.02 * SR); y = 0.0; a = 0.05 * (0.6 + 0.4 * t / 3.8)
            for i in range(lung):
                if c0 + i >= len(buf): break
                y += 0.7 * (r.uniform(-1, 1) - y); buf[c0 + i] += y * (1 - i / lung) ** 3 * a
        t += passo; passo = max(0.26, passo * 0.9)
    _voce_folla(buf, 0.0, 4.0, 150, 240, 0.3, seme=44, rumore=0.4, picco=0.95)
    return buf

def folla_ola():
    """Ola: un 'uuuooo' che gira per lo stadio (sale, si allarga, scende) due volte."""
    buf = [0.0] * int(5.0 * SR)
    for g in range(2):
        _voce_folla(buf, g * 2.4, 2.4, 240, 380, 0.6, seme=45 + g, rumore=0.25, picco=0.55)
        _applauso(buf, g * 2.4 + 1.0, 1.4, 300, 0.4, 47 + g)
    return buf

def sega(fase):
    f = fase % 1.0
    return 2 * f - 1

def chitarra(buf, inizio, durata, radice, vol, muta=False):
    """Accordo di potenza distorto (radice, quinta, ottava): due onde a dente di sega scordate, tagliate dolcemente."""
    n0 = int(inizio * SR); n = int(durata * SR)
    quinta = radice + 7
    for i in range(n):
        if n0 + i >= len(buf): break
        t = i / SR
        v = 0.0
        for m, g in ((radice, 1.0), (quinta, 0.8), (radice + 12, 0.7)):
            f = freq(m)
            v += g * (sega(f * t) + sega(f * 1.006 * t + 0.3))
        env = min(1.0, i / (0.004 * SR)) * (math.exp(-i / (0.07 * SR)) * 0.6 + 0.4 if muta else max(0.0, 1.0 - i / n) ** 0.35)
        buf[n0 + i] += math.tanh(v * 0.55) * vol * env

def basso(buf, inizio, durata, midi, vol):
    n0 = int(inizio * SR); n = int(durata * SR); f = freq(midi); y = 0.0
    for i in range(n):
        if n0 + i >= len(buf): break
        y += 0.18 * (sega(f * i / SR) + 0.5 * onda("quadra", f * i / SR) - y)    # passa-basso: suono pieno
        env = min(1.0, i / (0.005 * SR)) * max(0.0, 1.0 - i / n) ** 0.5
        buf[n0 + i] += y * vol * env

def solista(buf, inizio, durata, midi, vol):
    """Voce principale: dente di sega con vibrato e un'ottava sotto, suono da chitarra solista."""
    n0 = int(inizio * SR); n = int(durata * SR); f = freq(midi); ph = 0.0; y = 0.0
    for i in range(n):
        if n0 + i >= len(buf): break
        t = i / SR
        ph += f * (1 + 0.006 * math.sin(2 * math.pi * 5.5 * t) * min(1.0, t / 0.25)) / SR
        y += 0.45 * (math.tanh(2.2 * (sega(ph) + 0.5 * sega(ph * 0.5))) - y)
        env = min(1.0, i / (0.01 * SR)) * max(0.0, 1.0 - i / n) ** 0.3
        buf[n0 + i] += y * vol * env

def rullante(buf, inizio, forza=1.0):
    n0 = int(inizio * SR); r = random.Random(int(inizio * 1319)); n = int(0.18 * SR)
    for i in range(n):
        if n0 + i >= len(buf): break
        env = (1 - i / n) ** 2.2
        buf[n0 + i] += (r.uniform(-1, 1) * 0.7 + math.sin(2 * math.pi * 190 * i / SR) * 0.5) * env * 0.5 * forza

def tom(buf, inizio, midi):
    n0 = int(inizio * SR); n = int(0.22 * SR); f = freq(midi)
    for i in range(n):
        if n0 + i >= len(buf): break
        env = (1 - i / n) ** 1.6
        buf[n0 + i] += math.sin(2 * math.pi * (f - 25 * i / n) * i / SR) * env * 0.55

def piatto(buf, inizio, durata, vol=0.3):
    """Crash: rumore con coda lunga."""
    n0 = int(inizio * SR); n = int(durata * SR); r = random.Random(int(inizio * 733) + 5); y = 0.0
    for i in range(n):
        if n0 + i >= len(buf): break
        x = r.uniform(-1, 1); y = x - 0.6 * y     # un po' di acuto
        buf[n0 + i] += y * vol * (1 - i / n) ** 1.8

def intro():
    """Intro di 10 secondi (tempi uguali a engine/Intro.kt): rock da stadio in Mi minore con batteria, basso,
    chitarre distorte e chitarra solista; fischio, tocchi, tiro, boato del gol, poi l'accordo pieno del titolo.
    Brano originale: nessuna melodia esistente."""
    bpm = 150; q = 60 / bpm; tot = 10.0
    buf = [0.0] * int(tot * SR)
    giro = [40, 36, 43, 38]                    # Mi, Do, Sol, Re (radici di basso, MIDI): Em C G D
    for b, r in enumerate(giro):               # 4 battute = 6,4 s di azione
        t0 = b * 4 * q
        for k in range(8):                     # chitarra a ottavi (le prime due battute smorzate, poi aperte)
            chitarra(buf, t0 + k * q / 2, q / 2 * (0.95 if b < 2 else 0.9), r + 12, 0.16 if b < 2 else 0.19, muta=b < 2)
            basso(buf, t0 + k * q / 2, q / 2 * 0.9, r, 0.34)
        for k in range(4):
            if k in (0, 2): percussione(buf, t0 + k * q, "cassa")
            else: rullante(buf, t0 + k * q)
            percussione(buf, t0 + k * q, "hat"); percussione(buf, t0 + k * q + q / 2, "hat")
        percussione(buf, t0 + 2.5 * q, "cassa")                    # sincope
        if b == 0: piatto(buf, 0.0, 1.2, 0.22)
    melodia = [(2, .5, 76), (2.5, .5, 79), (3, 1, 83), (4, 1.5, 81), (5.5, .5, 79), (6, 2, 76),      # battute 1-2
               (8, .5, 79), (8.5, .5, 83), (9, 1, 86), (10, 1.5, 83), (11.5, .5, 81), (12, 2, 79),     # battute 3-4
               (14, .5, 83), (14.5, .5, 86), (15, 1, 88)]
    for t, d, m in melodia:
        if t * q < 6.6: solista(buf, t * q, d * q * 0.95, m, 0.22)
    fischio(buf, 0.15)
    for t in (1.1, 1.8, 3.2): calcio(buf, t)
    calcio(buf, 4.3, 1.0)                                   # tiro
    boato(buf, 4.9, 3.6)
    # Titolo: rullata di tom, crash e accordo di potenza pieno a 7,0 s che sfuma
    for k, m in enumerate((55, 52, 48, 45, 43, 40)): tom(buf, 6.45 + k * 0.09, m)
    piatto(buf, 7.0, 2.8, 0.38)
    for r in (40, 52, 64):
        chitarra(buf, 7.0, 2.9, r, 0.2)
    solista(buf, 7.0, 2.8, 88, 0.2); basso(buf, 7.0, 2.8, 28, 0.5)
    percussione(buf, 7.0, "cassa")
    return buf


def tonfo(buf, inizio, f0, durata, vol):
    """Colpo sordo (battito di cuore, tonfo): seno grave che scende e si spegne."""
    n0 = int(inizio * SR); n = int(durata * SR)
    for i in range(n):
        if n0 + i >= len(buf): break
        k = i / n
        buf[n0 + i] += math.sin(2 * math.pi * (f0 * (1 - 0.45 * k)) * i / SR) * (1 - k) ** 2.2 * vol * min(1.0, i / (0.004 * SR))

def fruscio(buf, inizio, durata, vol, sale=True):
    """Palla che fende l'aria: rumore filtrato che sale (o scende) di tono."""
    n0 = int(inizio * SR); n = int(durata * SR); r = random.Random(23); y = 0.0
    for i in range(n):
        if n0 + i >= len(buf): break
        k = i / n
        a = (0.05 + 0.30 * (k if sale else 1 - k))
        y += a * (r.uniform(-1, 1) - y)
        buf[n0 + i] += y * vol * math.sin(math.pi * k) ** 0.8

def intro_rigore():
    """Intro del rigore (12 s). 0-2,5 battito di cuore e brusio teso; 2,5-4,4 fischio e passi della rincorsa;
    5,3 tiro; 8,75 palla in rete e bagliore; dal bagliore parte il brano rock e il titolo. Tutto originale."""
    tot = 12.0
    buf = [0.0] * int(tot * SR)
    # 1) battito di cuore che accelera (60 -> 100 battiti al minuto), con brusio di folla basso
    t = 0.1; bpm = 60.0
    while t < 2.6:
        tonfo(buf, t, 62, 0.22, 0.95); tonfo(buf, t + 0.17, 52, 0.26, 0.7)
        t += 60.0 / bpm; bpm += 9
    _voce_folla(buf, 0.0, 2.8, 150, 175, 0.16, seme=40, rumore=0.6, picco=0.5)
    # 2) fischio dell'arbitro e silenzio teso, passi della rincorsa
    fischio(buf, 2.45, 0.45)
    for k in range(5):
        tonfo(buf, 2.9 + k * 0.38, 95, 0.09, 0.35)
    _voce_folla(buf, 2.5, 3.0, 140, 160, 0.10, seme=41, rumore=0.6, picco=0.6)
    # 3) tiro al rallentatore: colpo, poi fruscio della palla in volo
    calcio(buf, 5.28, 1.0)
    tonfo(buf, 5.28, 80, 0.5, 0.6)
    fruscio(buf, 5.35, 3.35, 0.32)
    # tuffo del portiere (6,9) e palla in rete (8,7)
    fruscio(buf, 7.0, 1.0, 0.12, sale=False)
    tonfo(buf, 8.72, 70, 0.35, 0.9)
    fruscio(buf, 8.7, 0.35, 0.5, sale=False)
    # 4) bagliore: boato e crash, tom, poi il brano rock sul titolo
    boato(buf, 8.75, 3.2)
    _voce_folla(buf, 8.75, 3.0, 320, 400, 0.45, seme=42, rumore=0.2, picco=0.1)
    piatto(buf, 8.75, 3.0, 0.40)
    for k, m in enumerate((55, 52, 48, 45)): tom(buf, 8.78 + k * 0.08, m)
    q = 60 / 150
    giro = [40, 36, 43, 38]
    base = 9.1
    for b in range(2):                                   # due battute piene sul titolo
        t0 = base + b * 4 * q
        for k in range(8):
            chitarra(buf, t0 + k * q / 2, q / 2 * 0.9, giro[b] + 12, 0.18)
            basso(buf, t0 + k * q / 2, q / 2 * 0.9, giro[b], 0.32)
        for k in range(4):
            percussione(buf, t0 + k * q, "cassa" if k in (0, 2) else "hat")
            if k in (1, 3): rullante(buf, t0 + k * q)
    for tt, d, m in ((0, 1.0, 76), (1.0, 0.5, 79), (1.5, 0.5, 83), (2.0, 2.0, 86)):
        solista(buf, base + tt * q * 1.3, d * q, m, 0.22)
    return buf

# Melodie di pubblico dominio (semplificate, prime frasi). In Do maggiore. 60 = Do centrale.
GOD_SAVE = [(60,1),(60,1),(62,1),(59,1.5),(60,.5),(62,1),(64,1),(64,1),(65,1),(64,1.5),(62,.5),(60,1),(62,1),(60,1),(59,1),(60,3)]
MARSIGLIESE = [(62,.5),(67,1.5),(67,.5),(67,1),(71,1),(72,1.5),(72,.5),(72,1),(69,1),(71,1.5),(71,.5),(71,1),(67,1),(67,3)]
# Inno originale generico (fanfara) per tutte le altre squadre
FANFARA = [(60,.5),(64,.5),(67,1),(67,.5),(72,.5),(71,1),(67,1),(64,1),(65,.5),(69,.5),(72,1),(71,1),(67,1),(72,3)]

# --- Effetti di campo stile console anni '90 (lavoro 19): tutti originali, sintetizzati qui ---
def _vuoto(sec): return [0.0] * int(sec * SR)

def fischietto(buf, inizio, durata, vol=0.8):
    """Fischietto vero: due toni vicini col trillo della pallina (battimento) e un filo d'aria."""
    n0 = int(inizio * SR); n = int(durata * SR); r = random.Random(int(inizio * 31 + 7))
    for i in range(n):
        if n0 + i >= len(buf): break
        t = i / SR
        trillo = 0.55 + 0.45 * math.sin(2 * math.pi * 34 * t)
        f = 2750 + 60 * math.sin(2 * math.pi * 34 * t)
        env = min(1.0, i / (0.012 * SR)) * min(1.0, (n - i) / (0.03 * SR))
        v = (math.sin(2 * math.pi * f * t) + 0.35 * math.sin(2 * math.pi * f * 1.012 * t)) * trillo + r.uniform(-1, 1) * 0.12
        buf[n0 + i] += v * env * vol

def sfx_fischio():
    b = _vuoto(0.75); fischietto(b, 0.0, 0.7); return b
def sfx_fischio_breve():
    b = _vuoto(0.35); fischietto(b, 0.0, 0.28); return b
def sfx_fischio_finale():
    b = _vuoto(2.2); fischietto(b, 0.0, 0.35); fischietto(b, 0.5, 0.35); fischietto(b, 1.0, 1.1); return b
def sfx_tocco():
    b = _vuoto(0.14); tonfo(b, 0.0, 210, 0.11, 0.9); fruscio(b, 0.0, 0.06, 0.4, sale=False); return b
def sfx_tiro():
    b = _vuoto(0.45); tonfo(b, 0.0, 150, 0.16, 1.0); fruscio(b, 0.03, 0.4, 0.8); return b
def sfx_parata():
    b = _vuoto(0.3)
    tonfo(b, 0.0, 120, 0.2, 1.0); fruscio(b, 0.0, 0.12, 0.6, sale=False); return b
def sfx_rete():
    """Palla che entra: tiro, poi la rete che frusta."""
    b = _vuoto(0.9); tonfo(b, 0.0, 150, 0.15, 0.9); fruscio(b, 0.05, 0.3, 0.6)
    n0 = int(0.32 * SR); r = random.Random(5); y = 0.0
    for i in range(int(0.5 * SR)):
        k = i / (0.5 * SR); y += 0.5 * (r.uniform(-1, 1) - y)
        b[n0 + i] += y * (1 - k) ** 1.5 * 0.9
    return b
def sfx_palo():
    """Palla sul palo: colpo metallico che vibra."""
    b = _vuoto(0.8); n = len(b)
    for i in range(n):
        t = i / SR; e = math.exp(-t * 7)
        b[i] += (math.sin(2 * math.pi * 820 * t) + 0.6 * math.sin(2 * math.pi * 1370 * t) + 0.3 * math.sin(2 * math.pi * 2210 * t)) * e * 0.5
    tonfo(b, 0.0, 180, 0.1, 0.8); return b


if __name__ == "__main__":
    import sys
    os.makedirs(OUT, exist_ok=True)
    random.seed(1)
    if sys.argv[1:] == ["intro"]:            # solo l'intro: gli altri file restano come sono
        SR = 22050                           # più nitido per la chitarra e i piatti
        salva("intro", intro(), alta=True); print("fatto"); sys.exit(0)
    if sys.argv[1:] == ["rigore"]:           # solo l'intro del rigore: sostituisce intro.wav
        SR = 22050
        salva("intro", intro_rigore(), alta=True); print("fatto"); sys.exit(0)
    if sys.argv[1:] == ["effetti"]:          # solo gli effetti di campo (lavoro 19)
        SR = 22050
        for nome, f in [("sfx_fischio", sfx_fischio), ("sfx_fischio_breve", sfx_fischio_breve), ("sfx_fischio_finale", sfx_fischio_finale),
                        ("sfx_tocco", sfx_tocco), ("sfx_tiro", sfx_tiro), ("sfx_parata", sfx_parata), ("sfx_rete", sfx_rete), ("sfx_palo", sfx_palo)]:
            salva(nome, f(), alta=True)
        print("fatto"); sys.exit(0)
    if sys.argv[1:] == ["pubblico"]:         # solo le voci del pubblico: gli altri file restano come sono
        for nome, f in [("folla_boato", folla_boato), ("folla_ooh", folla_ooh), ("folla_sospiro", folla_sospiro),
                        ("folla_fischi", folla_fischi), ("folla_coro", folla_coro), ("folla_tensione", folla_tensione)]:
            salva(nome, f(), alta=True)
        print("fatto"); sys.exit(0)
    if sys.argv[1:] == ["tifo"]:             # pezzo 3, pubblico vivo: applausi, battimani, ola
        for nome, f in [("folla_applausi", folla_applausi), ("folla_battimani", folla_battimani), ("folla_ola", folla_ola)]:
            salva(nome, f(), alta=True)
        print("fatto"); sys.exit(0)
    salva("musica_partita", colonna_partita())
    # folla_loop ora è la registrazione vera dello stadio (res/raw/folla_loop.ogg, mp3 di Marco 07/12): non rigenerarla
    # salva("folla_loop", folla())
    salva("inno_inghilterra", inno(GOD_SAVE, 140))
    salva("inno_francia", inno(MARSIGLIESE, 150))
    salva("inno_generico", inno(FANFARA, 140))
    print("fatto")
