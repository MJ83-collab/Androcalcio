"""Intro di Androcalcio in stile anime anni '80 (pixel leggeri).

Stesso piccolo motore 3D di render.py, ma disegnato "a cartone": ombre a due toni,
contorni neri, colori pieni, folla a macchie, linee di velocità.
Personaggio originale (maglia rossa n. 9, capelli castani): nessun personaggio esistente.

Uso: python3 manga.py prova [file.png]
"""
import math
import sys
import numpy as np
from PIL import Image
from render import Mesh, segmento, sfera, trave, look_at, clip_near, norm, v, hash2, CAMPO_L, CAMPO_W

W, H = 240, 520

# ---------------------------------------------------------------- scena
def stadio(m):
    hx, hz = CAMPO_W / 2 + 6, CAMPO_L / 2 + 6
    m.quad(v(-hx - 2, 0, -hz - 2), v(hx + 2, 0, -hz - 2), v(hx + 2, 0, hz + 2), v(-hx - 2, 0, hz + 2), 'prato')
    bx, bz = CAMPO_W / 2 + 3, CAMPO_L / 2 + 3
    for a, b in (((-bx, bz), (bx, bz)), ((bx, -bz), (-bx, -bz)), ((bx, bz), (bx, -bz)), ((-bx, -bz), (-bx, bz))):
        L = abs(b[0] - a[0]) + abs(b[1] - a[1])
        m.quad(v(a[0], 0, a[1]), v(b[0], 0, b[1]), v(b[0], 1.2, b[1]), v(a[0], 1.2, a[1]), 'recinto',
               (0, 0), (L, 0), (L, 1), (0, 1))
    for lato in range(4):
        def bordo(d, h):
            x, z = hx + d, hz + d
            return [v(-x, h, z), v(x, h, z), v(x, h, -z), v(-x, h, -z), v(-x, h, z)][lato:lato + 2]
        a0, b0 = bordo(0, 1.2)
        a1, b1 = bordo(30, 24)
        lung = np.linalg.norm(b0 - a0)
        m.quad(a0, b0, b1, a1, 'folla', (0, 0), (lung, 0), (lung, 30), (0, 30))
        # bandiere sul bordo alto
        n = int(lung / 22)
        for k in range(1, n):
            p = a1 + (b1 - a1) * (k / n)
            trave(m, p, p + v(0, 6, 0), 0.12, 'asta')
            dirz = norm(b1 - a1)
            m.quad(p + v(0, 6, 0), p + v(0, 6, 0) + dirz * 2.4, p + v(0, 4.6, 0) + dirz * 2.4, p + v(0, 4.6, 0),
                   'bandiera_%d' % ((k + lato) % 4))
    # porte
    for zs in (-1, 1):
        z = zs * CAMPO_L / 2
        for x in (-3.66, 3.66):
            trave(m, v(x, 0, z), v(x, 2.44, z), 0.07, 'palo')
        trave(m, v(-3.66, 2.44, z), v(3.66, 2.44, z), 0.07, 'palo')
        m.quad(v(-3.66, 2.44, z), v(3.66, 2.44, z), v(3.66, 0, z + zs * 2), v(-3.66, 0, z + zs * 2), 'rete',
               (0, 0), (7.3, 0), (7.3, 3), (0, 3))


def giocatore(m, j, mat_maglia='maglia', mat_pant='pantaloncini', mat_calz='calzettone', mat_testa='testa', mat_capelli='capelli'):
    P = lambda k: v(*j[k])
    for lato in ('s', 'd'):
        anca, gin, cav, punta = P('anca_' + lato), P('gin_' + lato), P('cav_' + lato), P('punta_' + lato)
        meta = anca + (gin - anca) * 0.4
        segmento(m, anca, meta, 0.10, 0.092, mat_pant, lati=12)
        segmento(m, meta, gin, 0.082, 0.058, 'pelle', lati=12)
        sg = gin + (cav - gin) * 0.1
        segmento(m, gin, sg, 0.058, 0.06, 'pelle', lati=12)
        segmento(m, sg, cav, 0.062, 0.04, mat_calz, lati=12)
        segmento(m, cav, punta, 0.05, 0.04, 'scarpa', lati=8, schiaccia=0.65)
    segmento(m, P('bacino') + (P('bacino') - P('vita')) * 0.9, P('bacino'), 0.16, 0.17, mat_pant, lati=12, schiaccia=0.72)
    segmento(m, P('bacino'), P('vita'), 0.165, 0.152, mat_maglia, lati=12, schiaccia=0.7)
    segmento(m, P('vita'), P('petto'), 0.152, 0.19, mat_maglia + '_n', lati=12, schiaccia=0.65)
    segmento(m, P('petto'), P('collo'), 0.19, 0.085, mat_maglia, lati=12, schiaccia=0.62)
    segmento(m, P('collo'), P('collo') + norm(P('testa') - P('collo')) * 0.09, 0.055, 0.05, 'pelle', lati=8)
    for lato in ('s', 'd'):
        sp, go, po = P('spalla_' + lato), P('gomito_' + lato), P('polso_' + lato)
        manica = sp + (go - sp) * 0.55
        segmento(m, sp, manica, 0.07, 0.064, mat_maglia, lati=10)
        segmento(m, manica, go, 0.047, 0.043, 'pelle', lati=10)
        segmento(m, go, po, 0.043, 0.034, 'pelle', lati=10)
        sfera(m, po + norm(po - go) * 0.055, 0.055, 'pelle', lat=5, lon=8)
    # articolazioni: niente buchi tra i pezzi
    for k, r, mt in (('spalla_s', .07, mat_maglia), ('spalla_d', .07, mat_maglia), ('gomito_s', .045, 'pelle'),
                     ('gomito_d', .045, 'pelle'), ('gin_s', .06, 'pelle'), ('gin_d', .06, 'pelle'),
                     ('anca_s', .1, mat_pant), ('anca_d', .1, mat_pant), ('cav_s', .045, mat_calz), ('cav_d', .045, mat_calz)):
        sfera(m, P(k), r, mt, lat=5, lon=8)
    # testa grande (proporzioni da anime) con capelli a ciuffi
    c = P('testa')
    sfera(m, c, 0.125, mat_testa, lat=12, lon=18, sy=1.08)
    up = norm(c - P('collo'))
    rng = np.random.default_rng(9)
    for k in range(16):
        th = rng.uniform(0.2, 1.4)
        ph = rng.uniform(math.pi * 0.85, math.pi * 2.15)  # sopra e dietro, non sulla faccia
        d = norm(v(math.sin(th) * math.cos(ph), math.cos(th), math.sin(th) * math.sin(ph)) * 0.6 + up * 0.4)
        base = c + d * 0.1
        punta = base + norm(d + v(0, -0.25, -0.35)) * rng.uniform(0.09, 0.15)
        segmento(m, base, punta, 0.05, 0.004, mat_capelli, lati=5, tappi=False)
    # frangia
    for k in range(5):
        x = -0.07 + k * 0.035
        base = c + v(x, 0.09, 0.07)
        segmento(m, base, base + v(x * 0.4, -0.06, 0.06), 0.035, 0.004, mat_capelli, lati=5, tappi=False)


VOLO = {  # tiro al volo, corpo verso +z
    'bacino': (0, 1.02, 0), 'vita': (0, 1.18, -0.06), 'petto': (0, 1.34, -0.14), 'collo': (0.0, 1.49, -0.2),
    'testa': (0.0, 1.66, -0.2),
    'anca_d': (-0.1, 0.98, 0.02), 'gin_d': (-0.12, 1.12, 0.42), 'cav_d': (-0.13, 1.28, 0.82), 'punta_d': (-0.13, 1.42, 0.95),
    'anca_s': (0.1, 0.98, -0.02), 'gin_s': (0.14, 0.62, 0.12), 'cav_s': (0.16, 0.6, -0.32), 'punta_s': (0.17, 0.48, -0.4),
    'spalla_s': (0.23, 1.42, -0.16), 'gomito_s': (0.48, 1.56, -0.25), 'polso_s': (0.7, 1.68, -0.3),
    'spalla_d': (-0.23, 1.42, -0.14), 'gomito_d': (-0.36, 1.26, 0.02), 'polso_d': (-0.27, 1.36, 0.17),
}

# ---------------------------------------------------------------- colori (anime: pieni, pochi toni)
PIENI = {
    'pelle': (246, 186, 140), 'pantaloncini': (250, 250, 252), 'scarpa': (30, 30, 36), 'capelli': (110, 62, 34),
    'palo': (252, 252, 252), 'asta': (230, 230, 235), 'recinto': (40, 60, 150), 'palla': (250, 250, 250),
    'pantaloncini_p': (28, 28, 36), 'capelli_p': (30, 26, 34), 'sudore': (150, 205, 255), 'portiere': (250, 214, 40),
    'portiere_n': (250, 214, 40), 'sangue_freddo': (255, 255, 255),
    'bandiera_0': (230, 50, 50), 'bandiera_1': (250, 210, 40), 'bandiera_2': (40, 160, 90), 'bandiera_3': (60, 110, 230),
}
OMBRA_TINTA = np.array([0.72, 0.68, 0.86])  # ombre fredde, tipiche dei cel anni '80

MACCHIE = np.array([(120, 170, 240), (250, 160, 170), (250, 180, 90), (250, 230, 120), (170, 140, 230),
                    (120, 200, 230), (240, 120, 90)], float)

FONT = {'9': ['111', '101', '111', '001', '111']}

def colore(mat, P, UV, t):
    k = len(P)
    if mat in PIENI:
        c = np.tile([PIENI[mat]], (k, 1)).astype(float)
        if mat == 'scarpa':
            c[UV[:, 1] > 0.8] = (240, 240, 240)
        if mat == 'palla':
            u, w = UV[:, 0], UV[:, 1]
            nero = (((u * 5) % 1 - 0.5) ** 2 + ((w * 3) % 1 - 0.5) ** 2 < 0.06) & ((np.floor(u * 5) + np.floor(w * 3)) % 2 == 0)
            c[nero] = (30, 30, 36)
        return c
    if mat == 'prato':
        z = P[:, 2]
        c = np.where(((np.floor((z + 200) / 5.25) % 2) > 0)[:, None], [[90, 200, 70]], [[70, 180, 60]]).astype(float)
        x = P[:, 0]
        bianco = (np.abs(z) < 0.08) | (np.abs(np.hypot(x, z) - 9.15) < 0.08) \
            | (np.abs(np.abs(z) - CAMPO_L / 2) < 0.08) & (np.abs(x) < CAMPO_W / 2) \
            | (np.abs(np.abs(z) - (CAMPO_L / 2 - 16.5)) < 0.08) & (np.abs(x) < 20.16) \
            | (np.abs(np.abs(x) - 20.16) < 0.08) & (np.abs(z) > CAMPO_L / 2 - 16.5) & (np.abs(z) < CAMPO_L / 2)
        c[bianco] = (255, 255, 255)
        return c
    if mat == 'folla':
        # fondo bianco con macchie di colore, come gli spalti dipinti a mano
        u, w = UV[:, 0], UV[:, 1]
        c = np.tile([[245, 245, 250]], (k, 1)).astype(float)
        cu, cw = np.floor(u / 1.6), np.floor(w / 1.3)
        h = hash2(cu, cw)
        fu, fw = (u / 1.6) % 1.0 - 0.5, (w / 1.3) % 1.0 - 0.5
        ox, oy = (hash2(cu + 3, cw) - 0.5) * 0.4, (hash2(cu, cw + 5) - 0.5) * 0.4
        macchia = ((fu - ox) ** 2 * 1.6 + (fw - oy) ** 2) < (0.06 + 0.06 * hash2(cu + 1, cw + 1))
        tinta = MACCHIE[(h * len(MACCHIE)).astype(int) % len(MACCHIE)]
        salta = np.sin(cu * 0.7 + t * 6) > 0.6  # la folla si muove
        c[macchia & ~(salta & (fw > 0.2))] = tinta[macchia & ~(salta & (fw > 0.2))]
        return c
    if mat == 'rete':
        u, w = UV[:, 0], UV[:, 1]
        c = np.tile([[255, 255, 255]], (k, 1)).astype(float)
        buco = ((u * 4) % 1 > 0.18) & ((w * 4) % 1 > 0.18)
        c[buco] = (-1, -1, -1)  # trasparente
        return c
    if mat == 'testa':
        return faccia(UV, k)
    if mat == 'testa_p':
        return faccia_portiere(UV, k)
    if mat == 'calzettone_p':
        c = np.tile([[30, 30, 40]], (k, 1)).astype(float)
        c[np.abs(UV[:, 1] - 0.2) < 0.07] = (250, 214, 40)
        return c
    if mat.startswith('maglia'):
        c = np.tile([[220, 40, 45]], (k, 1)).astype(float)
        u, w = UV[:, 0], UV[:, 1]
        # banda bianca diagonale (disegno originale della squadra)
        if mat.endswith('_n'):
            # numero 9 sul petto (u 0.75 = davanti) e sulla schiena (u 0.25)
            g = np.array([[ch == '1' for ch in r] for r in FONT['9']])
            num = np.zeros(k, bool)
            for centro, verso in ((0.75, 1), (0.25, -1)):
                du, dw = (u - centro) / 0.14, (w - 0.5) / 0.36
                x = np.floor((1 - verso * du) / 2 * 3).astype(int)
                y = np.floor((1 - (dw + 1) / 2) * 5).astype(int)
                ok = (x >= 0) & (x < 3) & (y >= 0) & (y < 5)
                num[ok] |= g[y[ok], x[ok]]
            c[num] = (255, 255, 255)
        return c
    if mat == 'calzettone':
        c = np.tile([[220, 40, 45]], (k, 1)).astype(float)
        c[np.abs(UV[:, 1] - 0.2) < 0.07] = (255, 255, 255)
        return c
    return np.tile([[255, 0, 255]], (k, 1)).astype(float)


def faccia(UV, k):
    """Testa: capelli dappertutto tranne la faccia; occhi grandi da anime, bocca aperta che grida."""
    u, w = UV[:, 0], UV[:, 1]
    c = np.tile([[110, 62, 34]], (k, 1)).astype(float)
    du = (u - 0.25)  # davanti = +z = u 0.25
    du = (du + 0.5) % 1.0 - 0.5
    viso = (np.abs(du) < 0.19) & (w > 0.33)
    c[viso] = (246, 186, 140)
    for sx in (-1, 1):
        ex, ey = 0.075 * sx, 0.52
        dx, dy = (du - ex) / 0.045, (w - ey) / 0.085
        r2 = dx * dx + dy * dy
        occhio = r2 < 1
        c[occhio & viso] = (255, 255, 255)
        iride = ((du - ex - 0.008 * sx) / 0.03) ** 2 + ((w - ey - 0.01) / 0.06) ** 2 < 1
        c[iride & viso] = (70, 40, 25)
        luce = ((du - ex - 0.018 * sx) / 0.012) ** 2 + ((w - ey + 0.025) / 0.018) ** 2 < 1
        c[luce & viso] = (255, 255, 255)
        bordo = (r2 >= 1) & (r2 < 1.5) & (dy < 0.3)
        c[bordo & viso] = (40, 25, 20)
        sopr = (np.abs(dy + 1.45 - 0.3 * dx * sx) < 0.3) & (np.abs(dx) < 1.2)
        c[sopr & viso] = (60, 32, 20)
    for sx in (-1, 1):
        guancia = (((du - 0.11 * sx) / 0.03) ** 2 + ((w - 0.64) / 0.025) ** 2) < 1
        c[guancia & viso] = (250, 150, 140)
    bocca = ((du / 0.05) ** 2 + ((w - 0.72) / 0.045) ** 2) < 1
    c[bocca & viso] = (170, 40, 50)
    denti = bocca & (w < 0.705)
    c[denti & viso] = (255, 255, 255)
    return c

def faccia_portiere(UV, k, sguardo=0.0):
    """Portiere teso: capelli neri, occhi sbarrati con pupille piccole, sopracciglia alzate all'interno, bocca stretta."""
    u, w = UV[:, 0], UV[:, 1]
    c = np.tile([[30, 26, 34]], (k, 1)).astype(float)
    du = ((u - 0.25) + 0.5) % 1.0 - 0.5
    viso = (np.abs(du) < 0.19) & (w > 0.33)
    c[viso] = (246, 186, 140)
    for sx in (-1, 1):
        ex, ey = 0.075 * sx, 0.52
        dx, dy = (du - ex) / 0.05, (w - ey) / 0.095
        r2 = dx * dx + dy * dy
        c[(r2 < 1) & viso] = (255, 255, 255)
        iride = ((du - ex - sguardo * 0.01) / 0.018) ** 2 + ((w - ey) / 0.032) ** 2 < 1
        c[iride & viso] = (40, 25, 20)
        c[(((du - ex - 0.008 * sx) / 0.008) ** 2 + ((w - ey + 0.012) / 0.012) ** 2 < 1) & viso] = (255, 255, 255)
        c[(r2 >= 1) & (r2 < 1.45) & viso] = (40, 25, 20)
        # sopracciglio sopra l'occhio (w minore = più in alto); l'estremità interna è più alta: aria preoccupata
        wb = ey - 0.125 + 0.55 * (np.abs(du) - abs(ex))
        c[(np.abs(w - wb) < 0.011) & (np.abs(du - ex) < 0.045) & viso] = (30, 26, 34)
    for sx in (-1, 1):
        c[((((du - 0.11 * sx) / 0.03) ** 2 + ((w - 0.64) / 0.025) ** 2) < 1) & viso] = (250, 160, 150)
    bocca = (np.abs(du) < 0.035) & (np.abs(w - 0.74) < 0.008)
    c[bocca & viso] = (150, 40, 50)
    return c

# ---------------------------------------------------------------- disegno
LUCE = norm(v(-0.4, 0.8, 0.6))

def render(tris, eye, target, t, fov=60.0):
    r, u, f = look_at(eye, target)
    img = np.zeros((H, W, 3))
    yy = np.linspace(0, 1, H)[:, None, None]
    img[:] = np.array([30, 80, 210.]) * (1 - yy) + np.array([110, 170, 245.]) * yy
    zb = np.full((H, W), np.inf)
    idb = np.zeros((H, W), int)
    fy = 1 / math.tan(math.radians(fov) / 2)
    fx = fy * H / W
    ids = {}
    for (p0, p1, p2, a0, a1, a2, mat) in tris:
        Pw = np.array([p0, p1, p2])
        n = np.cross(Pw[1] - Pw[0], Pw[2] - Pw[0])
        if np.linalg.norm(n) < 1e-12:
            continue
        n = norm(n)
        cam = np.stack([(Pw - eye) @ r, (Pw - eye) @ u, (Pw - eye) @ f], axis=1)
        poly = clip_near(cam, Pw, np.array([a0, a1, a2]), 0.08)
        if len(poly) < 3:
            continue
        nn = n if np.dot(n, eye - Pw[0]) > 0 else -n
        ombra = float(np.dot(nn, LUCE)) < 0.05 and mat not in ('folla', 'prato', 'recinto', 'rete')
        gruppo = ids.setdefault(mat.split('_')[0] if not mat.startswith('bandiera') else mat, len(ids) + 1)
        for i in range(1, len(poly) - 1):
            tri(img, zb, idb, (poly[0], poly[i], poly[i + 1]), fx, fy, mat, ombra, gruppo, t)
    return img, zb, idb


def tri(img, zb, idb, tr, fx, fy, mat, ombra, gruppo, t):
    c = np.array([p[0] for p in tr])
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
    zz = 1 / (w0 / z[0] + w1 / z[1] + w2 / z[2])
    sub = zb[y0:y1 + 1, x0:x1 + 1]
    vince = dentro & (zz < sub)
    if not vince.any():
        return
    k0, k1, k2 = ((w0 / z[0]) * zz)[vince], ((w1 / z[1]) * zz)[vince], ((w2 / z[2]) * zz)[vince]
    Pw = np.array([p[1] for p in tr])
    UVw = np.array([p[2] for p in tr])
    P = k0[:, None] * Pw[0] + k1[:, None] * Pw[1] + k2[:, None] * Pw[2]
    UV = k0[:, None] * UVw[0] + k1[:, None] * UVw[1] + k2[:, None] * UVw[2]
    col = colore(mat, P, UV, t)
    trasp = col[:, 0] < 0
    if ombra:
        col = col * OMBRA_TINTA
    idx_y, idx_x = np.nonzero(vince)
    keep = ~trasp
    sub[idx_y[keep], idx_x[keep]] = zz[vince][keep]
    blocco = img[y0:y1 + 1, x0:x1 + 1]
    blocco[idx_y[keep], idx_x[keep]] = col[keep]
    idb[y0:y1 + 1, x0:x1 + 1][idx_y[keep], idx_x[keep]] = gruppo


def contorni(img, zb, idb, primo_piano=4.0):
    """Contorno nero dove cambia l'oggetto o la profondità salta (solo vicino: lo sfondo resta morbido)."""
    out = img.copy()
    zc = np.where(np.isinf(zb), 1e4, zb)
    bordo = np.zeros(idb.shape, bool)
    for dy, dx in ((0, 1), (1, 0)):
        a_id, b_id = idb[:H - dy, :W - dx], idb[dy:, dx:]
        a_z, b_z = zc[:H - dy, :W - dx], zc[dy:, dx:]
        vicino = np.minimum(a_z, b_z) < primo_piano
        diverso = ((a_id != b_id) | (np.abs(a_z - b_z) > 0.25 * np.minimum(a_z, b_z))) & vicino
        bordo[:H - dy, :W - dx] |= diverso & (a_z <= b_z)
        bordo[dy:, dx:] |= diverso & (b_z < a_z)
    out[bordo] = (25, 20, 30)
    return out


def linee_velocita(img, zb, centro, t, forza=1.0):
    """Linee di velocità bianche a raggiera, solo sullo sfondo."""
    yy, xx = np.mgrid[0:H, 0:W]
    dx, dy = xx - centro[0], yy - centro[1]
    ang = np.arctan2(dy, dx)
    r = np.hypot(dx, dy)
    fascia = np.floor((ang + math.pi) / (2 * math.pi) * 90)
    h = hash2(fascia, np.floor(t * 8))
    sfondo = zb > 8
    linea = (h > 1 - 0.28 * forza) & (r > 60 + 50 * hash2(fascia, 3.0)) & sfondo
    img[linea] = img[linea] * 0.25 + 255 * 0.75
    return img


def finale(img, scala=4):
    q = np.clip(img, 0, 255).astype(np.uint8)
    return Image.fromarray(q, 'RGB').resize((W * scala, H * scala), Image.NEAREST)


def scena_volo(t=0.0):
    m = Mesh()
    stadio(m)
    giocatore(m, VOLO)
    sfera(m, v(-0.14, 1.47, 1.12), 0.11, 'palla', lat=8, lon=12)
    return m.tri


if __name__ == '__main__' and sys.argv[1] == 'prova':
    tris = scena_volo()
    eye = v(1.45, 0.55, 2.35)
    target = v(0.22, 1.22, 0.42)
    img, zb, idb = render(tris, eye, target, 0.0, fov=66)
    r, u, f = look_at(eye, target)
    img = linee_velocita(img, zb, (W * 0.5, H * 0.42), 0.0)
    img = contorni(img, zb, idb)
    finale(img).save(sys.argv[2] if len(sys.argv) > 2 else 'manga_prova.png')


def shader_pixel(tris, eye, target, t, fov, lw=160, lh=346, ss=3, centro=(0.5, 0.42)):
    """Shader pixel: calcolo in alta risoluzione, campionamento al centro di ogni quadretto,
    tavolozza fissa, contorni di 1 pixel sulla griglia bassa."""
    global W, H
    W, H = lw * ss, lh * ss
    img, zb, idb = render(tris, eye, target, t, fov)
    img = linee_velocita(img, zb, (W * centro[0], H * centro[1]), t)
    c = ss // 2
    img, zb, idb = img[c::ss, c::ss][:lh, :lw], zb[c::ss, c::ss][:lh, :lw], idb[c::ss, c::ss][:lh, :lw]
    W, H = lw, lh
    img = tavolozza(img)
    img = contorni(img, zb, idb, primo_piano=6.0)
    return img


def _tav():
    base = [(30, 80, 210), (55, 110, 225), (85, 140, 235), (110, 170, 245), (200, 215, 245), (255, 255, 255),
            (245, 245, 250), (90, 200, 70), (70, 180, 60), (40, 60, 150), (25, 20, 30), (230, 230, 235)]
    for col in list(PIENI.values()) + [(220, 40, 45), (110, 62, 34), (60, 32, 20), (70, 40, 25), (170, 40, 50),
                                       (250, 150, 140), (40, 25, 20)] + [tuple(x) for x in MACCHIE]:
        base.append(col)
        base.append(tuple(int(a * b) for a, b in zip(col, OMBRA_TINTA)))
    return np.array(sorted(set(base)), float)

TAVOLOZZA = _tav()

def tavolozza(img):
    flat = img.reshape(-1, 3)
    d = ((flat[:, None, :] - TAVOLOZZA[None, :, :]) ** 2).sum(-1)
    return TAVOLOZZA[d.argmin(1)].reshape(img.shape)


if __name__ == '__main__' and len(sys.argv) > 1 and sys.argv[1] == 'shader':
    tris = scena_volo()
    img = shader_pixel(tris, v(1.5, 0.5, 2.5), v(0.12, 1.25, 0.45), 0.0, fov=70)
    Image.fromarray(np.clip(img, 0, 255).astype(np.uint8)).resize((160 * 6, 346 * 6), Image.NEAREST).save(sys.argv[2])
