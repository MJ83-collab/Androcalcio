"""Intro di Androcalcio in stile PS1: piccolo motore 3D software (numpy + PIL).

Scena originale: giocatore di spalle col piede sulla palla, stadio con tetto a travi.
Risoluzione interna bassa, colori a 15 bit con retinatura ordinata, ingrandita senza smussare.

Uso: python3 render.py prova  -> prova.png (un fotogramma)
     python3 render.py tutto  -> fotogrammi in ../../app/src/main/res/raw (vedi fondo)
"""
import math
import sys
import numpy as np
from PIL import Image

W, H = 240, 520  # verticale, come il telefono

# ---------------------------------------------------------------- vettori
def v(*a):
    return np.array(a, dtype=float)

def norm(a):
    n = np.linalg.norm(a)
    return a / n if n > 1e-9 else a

def look_at(eye, target, up=v(0, 1, 0)):
    f = norm(target - eye)
    r = norm(np.cross(f, up))
    u = np.cross(r, f)
    return r, u, f

# ---------------------------------------------------------------- geometria
class Mesh:
    def __init__(self):
        self.tri = []  # (p0,p1,p2, uv0,uv1,uv2, materiale)

    def add(self, p, uv, mat):
        self.tri.append((p[0], p[1], p[2], uv[0], uv[1], uv[2], mat))

    def quad(self, a, b, c, d, mat, uva=(0, 0), uvb=(1, 0), uvc=(1, 1), uvd=(0, 1)):
        a, b, c, d = map(np.asarray, (a, b, c, d))
        uva, uvb, uvc, uvd = (v(*x, 0) for x in (uva, uvb, uvc, uvd))
        self.add((a, b, c), (uva, uvb, uvc), mat)
        self.add((a, c, d), (uva, uvc, uvd), mat)


def segmento(m, p0, p1, r0, r1, mat, lati=8, schiaccia=1.0, tappi=True, ruota=0.0):
    """Arto a tronco di cono tra p0 e p1 (sezione ellittica: schiaccia sull'asse z locale)."""
    p0, p1 = np.asarray(p0, float), np.asarray(p1, float)
    asse = norm(p1 - p0)
    rif = v(0, 0, 1) if abs(asse[2]) < 0.9 else v(1, 0, 0)
    a = norm(np.cross(asse, rif))
    b = np.cross(asse, a)
    # a ~ asse x del corpo, b ~ asse z (davanti/dietro)
    anelli = []
    for p, r in ((p0, r0), (p1, r1)):
        anello = []
        for i in range(lati):
            t = 2 * math.pi * i / lati + ruota
            anello.append(p + a * math.cos(t) * r + b * math.sin(t) * r * schiaccia)
        anelli.append(anello)
    for i in range(lati):
        j = (i + 1) % lati
        u0, u1 = i / lati, (i + 1) / lati
        m.quad(anelli[0][i], anelli[0][j], anelli[1][j], anelli[1][i], mat,
               (u0, 0), (u1, 0), (u1, 1), (u0, 1))
    if tappi:
        for k, p in ((0, p0), (1, p1)):
            for i in range(lati):
                j = (i + 1) % lati
                tri = (p, anelli[k][j], anelli[k][i]) if k == 0 else (p, anelli[k][i], anelli[k][j])
                m.add(tri, (v(.5, k, 0),) * 3, mat)


def sfera(m, c, r, mat, lat=6, lon=10, sy=1.0):
    c = np.asarray(c, float)
    def pt(i, j):
        th = math.pi * i / lat
        ph = 2 * math.pi * j / lon
        return c + v(math.sin(th) * math.cos(ph) * r, math.cos(th) * r * sy, math.sin(th) * math.sin(ph) * r)
    for i in range(lat):
        for j in range(lon):
            a, b2, cc, d = pt(i, j), pt(i, j + 1), pt(i + 1, j + 1), pt(i + 1, j)
            uv = lambda ii, jj: (jj / lon, ii / lat)
            if i == 0:
                m.add((a, cc, d), (v(*uv(i, j), 0), v(*uv(i + 1, j + 1), 0), v(*uv(i + 1, j), 0)), mat)
            elif i == lat - 1:
                m.add((a, b2, d), (v(*uv(i, j), 0), v(*uv(i, j + 1), 0), v(*uv(i + 1, j), 0)), mat)
            else:
                m.quad(a, b2, cc, d, mat, uv(i, j), uv(i, j + 1), uv(i + 1, j + 1), uv(i + 1, j))


def trave(m, p0, p1, s, mat):
    segmento(m, p0, p1, s, s, mat, lati=4, tappi=False, ruota=math.pi / 4)

# ---------------------------------------------------------------- stadio
CAMPO_L, CAMPO_W = 105.0, 68.0  # z lungo, x largo

def stadio(m):
    hx, hz = CAMPO_W / 2 + 6, CAMPO_L / 2 + 6
    # prato (un grande rettangolo, clip sul piano vicino)
    m.quad(v(-hx - 2, 0, -hz - 2), v(hx + 2, 0, -hz - 2), v(hx + 2, 0, hz + 2), v(-hx - 2, 0, hz + 2), 'prato')
    # cartelloni a bordo campo
    bx, bz = CAMPO_W / 2 + 3, CAMPO_L / 2 + 3
    for a, b in (((-bx, bz), (bx, bz)), ((bx, -bz), (-bx, -bz)), ((bx, bz), (bx, -bz)), ((-bx, -bz), (-bx, bz))):
        m.quad(v(a[0], 0, a[1]), v(b[0], 0, b[1]), v(b[0], 1.0, b[1]), v(a[0], 1.0, a[1]), 'cartellone',
               (0, 0), (abs(b[0] - a[0]) + abs(b[1] - a[1]), 0), (abs(b[0] - a[0]) + abs(b[1] - a[1]), 1), (0, 1))
    # spalti: due anelli a gradoni
    for (d0, h0, d1, h1, mat) in ((0.0, 1.5, 18.0, 14.0, 'folla'), (21.0, 17.0, 40.0, 33.0, 'folla2')):
        for lato in range(4):
            def bordo(d, h):
                x, z = hx + d, hz + d
                return [v(-x, h, z), v(x, h, z), v(x, h, -z), v(-x, h, -z), v(-x, h, z)][lato:lato + 2]
            a0, b0 = bordo(d0, h0)
            a1, b1 = bordo(d1, h1)
            lung = np.linalg.norm(b0 - a0)
            m.quad(a0, b0, b1, a1, mat, (0, 0), (lung, 0), (lung, d1 - d0), (0, d1 - d0))
        # balaustra tra gli anelli
        if mat == 'folla':
            for lato in range(4):
                x, z = hx + d1, hz + d1
                pts = [v(-x, 0, z), v(x, 0, z), v(x, 0, -z), v(-x, 0, -z), v(-x, 0, z)][lato:lato + 2]
                a, b = pts
                m.quad(a + v(0, h1, 0), b + v(0, h1, 0), b + v(0, 17.0, 0) + (b - a) * 0 , a + v(0, 17.0, 0), 'muro')
                # anello intermedio: fascia di cemento orizzontale
                a2 = a * (hx + 21.0) / (hx + d1) if False else None
    # tetto: copertura con travi reticolari
    xi, zi = hx + 14, hz + 14  # bordo interno del tetto
    xo, zo = hx + 44, hz + 44
    ht = 40.0
    for lato in range(4):
        ins = [v(-xi, ht, zi), v(xi, ht, zi), v(xi, ht, -zi), v(-xi, ht, -zi), v(-xi, ht, zi)][lato:lato + 2]
        out = [v(-xo, ht + 4, zo), v(xo, ht + 4, zo), v(xo, ht + 4, -zo), v(-xo, ht + 4, -zo), v(-xo, ht + 4, zo)][lato:lato + 2]
        m.quad(out[0], out[1], ins[1], ins[0], 'tetto')
        # travi: correnti lungo il bordo e diagonali
        lung = np.linalg.norm(ins[1] - ins[0])
        n = int(lung / 6)
        sotto = v(0, -2.6, 0)
        trave(m, ins[0], ins[1], 0.35, 'trave')
        trave(m, ins[0] + sotto, ins[1] + sotto, 0.3, 'trave')
        for k in range(n + 1):
            t = k / n
            p = ins[0] + (ins[1] - ins[0]) * t
            q = out[0] + (out[1] - out[0]) * t
            trave(m, p, p + sotto, 0.2, 'trave')
            trave(m, p + sotto, q, 0.25, 'trave')
            if k < n:
                p2 = ins[0] + (ins[1] - ins[0]) * ((k + 1) / n)
                trave(m, p, p2 + sotto, 0.15, 'trave')

# ---------------------------------------------------------------- giocatore
def giocatore(m, pose):
    j = pose
    P = lambda k: v(*j[k])
    # gambe
    for lato in ('s', 'd'):
        anca, gin, cav, punta = P('anca_' + lato), P('gin_' + lato), P('cav_' + lato), P('punta_' + lato)
        metà = anca + (gin - anca) * 0.45
        segmento(m, anca, metà, 0.095, 0.085, 'pantaloncini')
        segmento(m, metà, gin, 0.075, 0.055, 'pelle')
        sottogin = gin + (cav - gin) * 0.12
        segmento(m, gin, sottogin, 0.055, 0.056, 'pelle')
        segmento(m, sottogin, cav, 0.056, 0.038, 'calzettone')
        segmento(m, cav + v(0, -0.02, -0.03), punta, 0.045, 0.035, 'scarpa', lati=6, schiaccia=0.6)
    # bacino e busto
    segmento(m, v(0, 0.80, 0), P('bacino'), 0.16, 0.17, 'pantaloncini', schiaccia=0.7)
    segmento(m, P('bacino'), P('vita'), 0.165, 0.15, 'maglia', schiaccia=0.68)
    segmento(m, P('vita'), P('petto'), 0.15, 0.19, 'maglia_n', schiaccia=0.62)
    segmento(m, P('petto'), P('collo'), 0.19, 0.08, 'maglia', schiaccia=0.6)
    segmento(m, P('collo'), P('collo') + v(0, 0.09, 0.0), 0.055, 0.05, 'pelle', lati=6)
    # braccia
    for lato in ('s', 'd'):
        sp, go, po = P('spalla_' + lato), P('gomito_' + lato), P('polso_' + lato)
        manica = sp + (go - sp) * 0.5
        segmento(m, sp, manica, 0.065, 0.058, 'maglia')
        segmento(m, manica, go, 0.045, 0.042, 'pelle')
        segmento(m, go, po, 0.042, 0.032, 'pelle')
        sfera(m, po + norm(po - go) * 0.05, 0.045, 'pelle', lat=4, lon=6)
    # testa: capelli sopra e dietro
    sfera(m, P('testa'), 0.11, 'testa', lat=6, lon=10, sy=1.12)
    for lato in (1, -1):
        sfera(m, P('testa') + v(0.11 * lato, -0.01, 0.0), 0.025, 'pelle', lat=3, lon=5)


POSA_BASE = {
    'bacino': (0, 0.98, 0), 'vita': (0, 1.15, 0.01), 'petto': (0, 1.33, 0.02), 'collo': (0, 1.50, 0.03),
    'testa': (0.0, 1.67, 0.04),
    'anca_s': (0.10, 0.93, 0), 'gin_s': (0.12, 0.50, 0.03), 'cav_s': (0.13, 0.09, -0.01), 'punta_s': (0.15, 0.03, 0.17),
    'anca_d': (-0.10, 0.93, 0), 'gin_d': (-0.16, 0.58, 0.24), 'cav_d': (-0.18, 0.30, 0.26), 'punta_d': (-0.19, 0.24, 0.44),
    'spalla_s': (0.22, 1.43, 0.02), 'gomito_s': (0.31, 1.18, -0.04), 'polso_s': (0.34, 0.96, 0.02),
    'spalla_d': (-0.22, 1.43, 0.02), 'gomito_d': (-0.31, 1.18, -0.03), 'polso_d': (-0.33, 0.97, 0.06),
}
PALLA_BASE = (-0.19, 0.11, 0.36)


def palla(m, c):
    sfera(m, c, 0.11, 'palla', lat=6, lon=10)

# ---------------------------------------------------------------- materiali (colore per pixel)
def hash2(a, b):
    x = np.sin(a * 12.9898 + b * 78.233) * 43758.5453
    return x - np.floor(x)

FOLLA_COLORI = np.array([
    (40, 44, 60), (28, 30, 42), (180, 40, 40), (30, 60, 150), (210, 210, 220), (200, 160, 120),
    (60, 60, 70), (230, 200, 60), (20, 20, 26), (150, 110, 80), (90, 100, 130), (30, 90, 160)], float)

def colore(mat, P, UV, N, t):
    """P posizioni mondo (k,3), UV (k,3), N normale della faccia. Ritorna (k,3) colori 0..255."""
    k = len(P)
    if mat == 'prato':
        x, z = P[:, 0], P[:, 2]
        striscia = (np.floor((z + 200) / 5.25) % 2)
        base = np.where(striscia[:, None] > 0, [[62, 128, 52]], [[50, 110, 44]]).astype(float)
        rumore = hash2(np.floor(x * 6), np.floor(z * 6))[:, None]
        base = base * (0.9 + 0.2 * rumore)
        # linee bianche: centrocampo, cerchio, aree, bordi
        bianco = (np.abs(z) < 0.07) | (np.abs(np.hypot(x, z) - 9.15) < 0.07) \
            | (np.abs(np.abs(x) - CAMPO_W / 2) < 0.07) & (np.abs(z) < CAMPO_L / 2) \
            | (np.abs(np.abs(z) - CAMPO_L / 2) < 0.07) & (np.abs(x) < CAMPO_W / 2) \
            | (np.abs(np.abs(z) - (CAMPO_L / 2 - 16.5)) < 0.07) & (np.abs(x) < 20.16) \
            | (np.abs(np.abs(x) - 20.16) < 0.07) & (np.abs(z) > CAMPO_L / 2 - 16.5) & (np.abs(z) < CAMPO_L / 2)
        base[bianco] = (225, 230, 225)
        return base
    if mat in ('folla', 'folla2'):
        u, w = UV[:, 0], UV[:, 1]
        fila = np.floor(w / 0.8)
        posto = np.floor(u / 0.55)
        h = hash2(posto, fila + (0 if mat == 'folla' else 500))
        idx = np.floor(h * len(FOLLA_COLORI)).astype(int) % len(FOLLA_COLORI)
        c = FOLLA_COLORI[idx].copy()
        # teste: puntino chiaro in alto nel posto; gradino scuro tra le file
        fu, fw = (u / 0.55) % 1.0, (w / 0.8) % 1.0
        testa = (fw > 0.62) & (fw < 0.85) & (np.abs(fu - 0.5) < 0.22)
        c[testa] = (205, 160, 125)
        c[fw < 0.18] = (70, 72, 80)
        vuoto = hash2(posto + 7, fila * 3) > 0.93
        c[vuoto & ~testa] = (110, 112, 120)
        # in movimento: braccia alzate a ondate
        su = (np.sin(posto * 0.35 + t * 4.0 + fila * 0.2) > 0.85) & (fw > 0.85)
        c[su] = (205, 160, 125)
        return c
    if mat == 'cartellone':
        u, w = UV[:, 0], UV[:, 1]
        pann = np.floor(u / 8.0)
        tinte = np.array([(200, 30, 40), (20, 60, 170), (240, 200, 30), (20, 20, 30), (240, 240, 240), (30, 140, 70)], float)
        c = tinte[(pann.astype(int) * 7 + 3) % len(tinte)].copy()
        fu = (u / 8.0) % 1.0
        scritta = (np.abs(w - 0.5) < 0.16) & (fu > 0.15) & (fu < 0.85) & (((fu * 14) % 1.0) < 0.6)
        c[scritta] = 255 - c[scritta] * 0.8
        return c
    if mat == 'muro':
        return np.tile([[120, 122, 128]], (k, 1)).astype(float)
    if mat == 'tetto':
        return np.tile([[200, 205, 212]], (k, 1)).astype(float)
    if mat == 'trave':
        return np.tile([[225, 228, 232]], (k, 1)).astype(float)
    if mat == 'pelle':
        return np.tile([[196, 140, 100]], (k, 1)).astype(float)
    if mat == 'testa':
        # capelli castani dappertutto tranne la faccia (verso +z, in basso)
        c = np.tile([[52, 34, 22]], (k, 1)).astype(float)
        faccia = (N[2] > 0.35) and (N[1] < 0.5)
        if faccia:
            c[:] = (196, 140, 100)
        return c
    if mat in ('maglia', 'maglia_n'):
        c = np.tile([[34, 52, 150]], (k, 1)).astype(float)
        u, w = UV[:, 0], UV[:, 1]
        # righe sottili più chiare (disegno originale)
        c[((u * 16) % 1.0) < 0.12] = (52, 78, 190)
        if mat == 'maglia_n':
            # numero 10 sulla schiena: la schiena è verso -z, cioè u intorno a 0.75
            du = (u - 0.25) / 0.14   # -1..1 sulla schiena
            dw = (w - 0.55) / 0.35
            dentro = (np.abs(du) < 1) & (np.abs(dw) < 1)
            cifra = numero10(du, dw) & dentro
            c[cifra] = (235, 235, 240)
        return c
    if mat == 'pantaloncini':
        return np.tile([[235, 235, 238]], (k, 1)).astype(float)
    if mat == 'calzettone':
        c = np.tile([[34, 52, 150]], (k, 1)).astype(float)
        c[np.abs(UV[:, 1] - 0.25) < 0.06] = (235, 235, 238)
        return c
    if mat == 'scarpa':
        c = np.tile([[24, 24, 28]], (k, 1)).astype(float)
        c[UV[:, 1] > 0.75] = (230, 230, 235)
        return c
    if mat == 'palla':
        u, w = UV[:, 0], UV[:, 1]
        c = np.tile([[238, 238, 238]], (k, 1)).astype(float)
        nero = ((np.floor(u * 5) + np.floor(w * 3)) % 2 == 0) & (((u * 5) % 1 > 0.3) & ((u * 5) % 1 < 0.7)) & (((w * 3) % 1 > 0.25) & ((w * 3) % 1 < 0.75))
        c[nero] = (25, 25, 30)
        return c
    return np.tile([[255, 0, 255]], (k, 1)).astype(float)


FONT = {  # 3x5
    '1': ['010', '110', '010', '010', '111'],
    '0': ['111', '101', '101', '101', '111'],
}

def numero10(du, dw):
    # du -1..1 (sinistra->destra guardando la schiena), dw -1..1 (basso->alto)
    # guardando da dietro, u cresce verso destra o sinistra: lo specchiamo a mano
    x = (du + 1) / 2 * 7.6   # 0..7.6 colonne: '1' 0-3, spazio, '0' 4-7
    y = (1 - (dw + 1) / 2) * 5
    out = np.zeros_like(du, dtype=bool)
    for idx, ch in enumerate('10'):
        x0 = idx * 4.3
        cx = np.floor(x - x0).astype(int)
        cy = np.floor(y).astype(int)
        ok = (cx >= 0) & (cx < 3) & (cy >= 0) & (cy < 5)
        g = np.array([[c == '1' for c in r] for r in FONT[ch]])
        hit = np.zeros_like(out)
        hit[ok] = g[cy[ok], cx[ok]]
        out |= hit
    return out

# ---------------------------------------------------------------- rasterizzatore
LUCE = norm(v(0.5, 0.9, -0.35))
CIELO_A, CIELO_B = np.array([110, 160, 215.]), np.array([200, 222, 240.])

def render(tris, eye, target, t, fov=58.0):
    r, u, f = look_at(eye, target)
    img = np.zeros((H, W, 3))
    yy = np.linspace(0, 1, H)[:, None, None]
    img[:] = CIELO_A * (1 - yy) + CIELO_B * yy
    zb = np.full((H, W), np.inf)
    fy = 1 / math.tan(math.radians(fov) / 2)
    fx = fy * H / W
    near = 0.08
    for (p0, p1, p2, a0, a1, a2, mat) in tris:
        P = np.array([p0, p1, p2])
        n = np.cross(P[1] - P[0], P[2] - P[0])
        if np.linalg.norm(n) < 1e-12:
            continue
        n = norm(n)
        # niente scarto delle facce posteriori: alcune superfici sono a una sola faccia
        rel = P - eye
        cam = np.stack([rel @ r, rel @ u, rel @ f], axis=1)
        UV = np.array([a0, a1, a2])
        poly = clip_near(cam, P, UV, near)
        if len(poly) < 3:
            continue
        # luce piatta per faccia
        nn = n if np.dot(n, eye - P[0]) > 0 else -n
        luce = 0.5 + 0.55 * max(0.0, float(np.dot(nn, LUCE)))
        if mat in ('folla', 'folla2', 'cartellone'):
            luce = 0.95
        if mat == 'tetto' or mat == 'trave':
            luce = 0.75 + 0.3 * max(0.0, float(np.dot(nn, LUCE)))
        for i in range(1, len(poly) - 1):
            disegna(img, zb, (poly[0], poly[i], poly[i + 1]), fx, fy, mat, nn, luce, t)
    return img


def clip_near(cam, P, UV, near):
    pts = [(cam[i], P[i], UV[i]) for i in range(3)]
    out = []
    for i in range(3):
        a, b = pts[i], pts[(i + 1) % 3]
        ina, inb = a[0][2] >= near, b[0][2] >= near
        if ina:
            out.append(a)
        if ina != inb:
            s = (near - a[0][2]) / (b[0][2] - a[0][2])
            out.append(tuple(a[k] + (b[k] - a[k]) * s for k in range(3)))
    return out


def disegna(img, zb, tri, fx, fy, mat, n, luce, t):
    c = np.array([p[0] for p in tri])
    z = c[:, 2]
    sx = (c[:, 0] / z * fx * 0.5 + 0.5) * W
    sy = (0.5 - c[:, 1] / z * fy * 0.5) * H
    x0, x1 = int(max(0, math.floor(sx.min()))), int(min(W - 1, math.ceil(sx.max())))
    y0, y1 = int(max(0, math.floor(sy.min()))), int(min(H - 1, math.ceil(sy.max())))
    if x0 > x1 or y0 > y1:
        return
    area = (sx[1] - sx[0]) * (sy[2] - sy[0]) - (sx[2] - sx[0]) * (sy[1] - sy[0])
    if abs(area) < 1e-9:
        return
    gx, gy = np.meshgrid(np.arange(x0, x1 + 1) + 0.5, np.arange(y0, y1 + 1) + 0.5)
    w0 = ((sx[1] - gx) * (sy[2] - gy) - (sx[2] - gx) * (sy[1] - gy)) / area
    w1 = ((sx[2] - gx) * (sy[0] - gy) - (sx[0] - gx) * (sy[2] - gy)) / area
    w2 = 1 - w0 - w1
    dentro = (w0 >= -1e-6) & (w1 >= -1e-6) & (w2 >= -1e-6)
    if not dentro.any():
        return
    iz = w0 / z[0] + w1 / z[1] + w2 / z[2]
    zz = 1 / iz
    sub = zb[y0:y1 + 1, x0:x1 + 1]
    vince = dentro & (zz < sub)
    if not vince.any():
        return
    # interpolazione corretta in prospettiva
    k0, k1, k2 = (w0 / z[0])[vince] * zz[vince], (w1 / z[1])[vince] * zz[vince], (w2 / z[2])[vince] * zz[vince]
    Pw = np.array([p[1] for p in tri])
    UVw = np.array([p[2] for p in tri])
    P = k0[:, None] * Pw[0] + k1[:, None] * Pw[1] + k2[:, None] * Pw[2]
    UV = k0[:, None] * UVw[0] + k1[:, None] * UVw[1] + k2[:, None] * UVw[2]
    col = colore(mat, P, UV, n, t) * luce
    # foschia leggera con la distanza (profondità dello stadio)
    nebbia = np.clip((zz[vince] - 30) / 160, 0, 0.35)[:, None]
    col = col * (1 - nebbia) + np.array([175, 195, 215.]) * nebbia
    sub[vince] = zz[vince]
    blocco = img[y0:y1 + 1, x0:x1 + 1]
    blocco[vince] = col


BAYER = np.array([[0, 8, 2, 10], [12, 4, 14, 6], [3, 11, 1, 9], [15, 7, 13, 5]]) / 16.0 - 0.5

def ps1(img, scala=4):
    """Colori a 15 bit (32 livelli per canale) con retinatura ordinata, poi ingrandimento a quadretti."""
    d = np.tile(BAYER, (H // 4 + 1, W // 4 + 1))[:H, :W][:, :, None] * 8.0
    q = np.clip(np.floor((img + d) / 8.0) * 8.0 + 4, 0, 255).astype(np.uint8)
    im = Image.fromarray(q, 'RGB')
    return im.resize((W * scala, H * scala), Image.NEAREST)


def scena(t=0.0):
    m = Mesh()
    stadio(m)
    giocatore(m, POSA_BASE)
    palla(m, v(*PALLA_BASE))
    return m.tri


if __name__ == '__main__':
    tris = scena()
    eye = v(0.85, 0.6, -2.3)
    target = v(-0.12, 1.25, 1.2)
    img = render(tris, eye, target, 0.0, fov=62)
    ps1(img).save(sys.argv[2] if len(sys.argv) > 2 else 'prova.png')
