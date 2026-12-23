"""Intro di Androcalcio: il rigore (anime anni '80, pixel leggeri).

Scaletta (decisione 167): 1) primo piano del portiere con la goccia di sudore (battito di cuore),
2) rincorsa del rigorista, 3) tiro al rallentatore, 4) il pallone vola e si infila all'incrocio.
Bagliore e titolo li disegna l'app sopra l'ultimo fotogramma.

Personaggi inventati: rigorista maglia rossa n. 9, portiere in giallo con capelli neri.

Uso: python3 rigore.py provaN file.png      (un fotogramma di prova: N = 1..4)
     python3 rigore.py tutto cartella       (tutti i fotogrammi, intro_f000.png ...)
"""
import math
import os
import sys
import numpy as np
from PIL import Image
import manga
from manga import stadio, giocatore, shader_pixel
from render import Mesh, sfera, v, CAMPO_L

G = CAMPO_L / 2            # linea di porta (la porta è a z = +G)
RIGORE = G - 11.0          # dischetto
FPS = 8
LW, LH = 160, 346


# ---------------------------------------------------------------- scheletro (cinematica semplice)
def _dir(a):  # direzione verso il basso ruotata in avanti di a (rad)
    return v(0, -math.cos(a), math.sin(a))


def posa(gd, gs, bd, bs, lean=0.1, roll=0.0, su=0.0):
    """Posa a corpo rivolto verso +z, piedi a terra.
    gd, gs: gamba destra/sinistra (anca, ginocchio) in rad: l'anca è l'angolo della coscia in avanti,
            il ginocchio è quanto si piega all'indietro. bd, bs: braccio (avanti, lato, avambraccio avanti).
    roll: inclinazione laterale del corpo (tuffo); su: sollevamento da terra (salto)."""
    J = {}
    bac = v(0, 0, 0)
    alto = v(0, math.cos(lean), math.sin(lean))
    J['bacino'] = bac; J['vita'] = bac + alto * 0.17; J['petto'] = bac + alto * 0.34
    J['collo'] = bac + alto * 0.49; J['testa'] = bac + alto * 0.66
    for lato, sx, (a, k) in (('d', -1, gd), ('s', 1, gs)):
        anca = bac + v(0.1 * sx, -0.04, 0)
        gin = anca + _dir(a) * 0.43
        b = a - k
        cav = gin + _dir(b) * 0.42
        s = _dir(b)
        f = norm_(v(0, -s[2], -s[1]) + v(0, -0.12, 0))
        J['anca_' + lato] = anca; J['gin_' + lato] = gin; J['cav_' + lato] = cav; J['punta_' + lato] = cav + f * 0.17
    for lato, sx, (al, be, a2) in (('d', -1, bd), ('s', 1, bs)):
        sp = J['petto'] + v(0.23 * sx, 0.07, 0)
        u = v(math.sin(be) * sx, -math.cos(al) * math.cos(be), math.sin(al) * math.cos(be))
        go = sp + u * 0.28
        pol = go + v(math.sin(be) * sx * 0.6, -math.cos(a2), math.sin(a2)) * 0.27
        J['spalla_' + lato] = sp; J['gomito_' + lato] = go; J['polso_' + lato] = pol
    # a terra: il punto più basso dei piedi sta a 0,05
    if roll:
        c, s_ = math.cos(roll), math.sin(roll)
        for k_, p in J.items():
            J[k_] = v(p[0] * c - p[1] * s_, p[0] * s_ + p[1] * c, p[2])
    basso = min(J['punta_d'][1], J['punta_s'][1], J['cav_d'][1], J['cav_s'][1]) if not roll else min(p[1] for p in J.values()) - 0.1
    for k_, p in J.items():
        J[k_] = v(p[0], p[1] - basso + 0.05 + su, p[2])
    return J


def norm_(a):
    n = np.linalg.norm(a)
    return a / n if n > 1e-9 else a


def lerp_p(a, b, t):
    return {k: a[k] * (1 - t) + b[k] * t for k in a}


def muovi(J, d):
    return {k: p + v(*d) for k, p in J.items()}


def ruota_y(tris, ang, centro):
    """Ruota i triangoli attorno a un asse verticale (il portiere guarda verso -z)."""
    c, s = math.cos(ang), math.sin(ang)
    cx = np.asarray(centro, float)

    def r(p):
        q = p - cx
        return v(q[0] * c + q[2] * s, q[1], -q[0] * s + q[2] * c) + cx
    return [(r(t[0]), r(t[1]), r(t[2]), t[3], t[4], t[5], t[6]) for t in tris]


# ---------------------------------------------------------------- pose
P_ATTESA = posa((0, 0.05), (0, 0.05), (0.05, 0.12, 0.2), (0.05, 0.12, 0.2), lean=0.05)
CORSA_A = posa((0.75, 0.45), (-0.55, 1.5), (-0.6, 0.2, 0.3), (0.8, 0.25, 1.3), lean=0.24)
CORSA_B = posa((-0.55, 1.5), (0.75, 0.45), (0.8, 0.25, 1.3), (-0.6, 0.2, 0.3), lean=0.24)
CARICA = posa((-0.6, 1.7), (0.18, 0.12), (-0.3, 0.7, -0.2), (0.45, 0.9, 0.9), lean=0.08)
IMPATTO = posa((0.95, 0.12), (0.1, 0.25), (0.3, 0.9, 0.5), (-0.4, 0.9, -0.2), lean=0.2)
SEGUITO = posa((1.25, 0.7), (0.05, 0.3), (0.5, 0.8, 0.7), (-0.5, 1.0, -0.3), lean=0.32, su=0.1)

G_PRONTO = posa((0.55, 0.65), (0.55, 0.65), (0.3, 0.95, 0.5), (0.3, 0.95, 0.5), lean=0.16)
G_TUFFO = posa((0.2, 0.15), (0.1, 0.1), (3.0, 0.15, 2.9), (3.0, 0.15, 2.9), lean=0.0, roll=-1.25)


def mesh_scena(rig, gk, palla=None, sudore=None, rete=None, gk_pos=(0, 0, G - 0.35), gk_rot=math.pi):
    """Stadio + rigorista + portiere (+ pallone). rig: (posa, (x, z)) ; gk: posa del portiere (locale, verso +z)."""
    m = Mesh()
    stadio(m)
    if rig is not None:
        J, (x, z) = rig
        giocatore(m, muovi(J, (x, 0, z)))
    mg = Mesh()
    giocatore(mg, gk, 'portiere', 'pantaloncini_p', 'calzettone_p', 'testa_p', 'capelli_p')
    m.tri += ruota_y(muovi_tris(mg.tri, gk_pos), gk_rot, gk_pos)
    if palla is not None:
        sfera(m, v(*palla), 0.11, 'palla', lat=8, lon=12)
    if sudore is not None:
        sfera(m, v(*sudore), 0.026, 'sudore', lat=6, lon=8, sy=1.5)
    return m.tri


def muovi_tris(tris, d):
    d = v(*d)
    return [(t[0] + d, t[1] + d, t[2] + d, t[3], t[4], t[5], t[6]) for t in tris]


def disegna(tris, eye, target, fov, centro=(0.5, 0.45)):
    return shader_pixel(tris, v(*eye), v(*target), 0.0, fov, lw=LW, lh=LH, ss=3, centro=centro)


def salva(img, path):
    Image.fromarray(np.clip(img, 0, 255).astype(np.uint8)).save(path)


# ---------------------------------------------------------------- inquadrature
def e1_sudore(i, n):
    """Primo piano del portiere: respira, una goccia di sudore scende sulla guancia."""
    t = i / max(1, n - 1)
    # il portiere (rotazione di 180 gradi): il suo viso guarda -z; testa del portiere
    pos = (0, 0, G - 0.35)
    gk = G_PRONTO
    # il portiere è girato di 180 gradi: x e z locali cambiano segno
    testa = v(pos[0] - gk['testa'][0], gk['testa'][1] + pos[1], pos[2] - gk['testa'][2])
    battito = 0.5 + 0.5 * math.sin(2 * math.pi * t * 2.6) ** 3
    dist = 0.78 - 0.26 * t - 0.01 * battito
    eye = (testa[0] + 0.02, testa[1] - 0.01, testa[2] - dist)
    # goccia sulla guancia sinistra del portiere (lato +x del mondo, visto da davanti)
    p = 0.05 + 0.88 * t
    dy = 0.045 - 0.17 * p
    dx = -0.075 - 0.01 * p
    # posizione sulla superficie della testa (raggio 0,125; sy 1,08), davanti = -z
    zz = -math.sqrt(max(0.0, 0.125 ** 2 - dx ** 2 - (dy / 1.08) ** 2)) - 0.014
    sud = (testa[0] + dx, testa[1] + dy, testa[2] + zz)
    tris = mesh_scena(None, gk, sudore=sud)
    return disegna(tris, eye, (testa[0] + 0.0, testa[1] - 0.005, testa[2]), 62 - 3 * battito, centro=(0.5, 0.5))


def e2_rincorsa(i, n):
    """Rincorsa: dalla distanza al dischetto, camera dietro e a lato del rigorista."""
    t = i / max(1, n - 1)
    z = RIGORE - 6.5 + 6.2 * t
    passo = int(t * 5)                         # 5 appoggi
    J = [CORSA_A, CORSA_B][passo % 2]
    if t < 0.12:
        J = lerp_p(P_ATTESA, CORSA_A, t / 0.12)
    x = -0.6 + 0.6 * t
    # il pallone è sul dischetto
    tris = mesh_scena((J, (x, z)), G_PRONTO, palla=(0, 0.11, RIGORE))
    eye = (2.3 - 0.5 * t, 1.35, z - 3.6 + 0.6 * t)
    return disegna(tris, eye, (x - 0.2, 1.0, z + 2.0), 58, centro=(0.5, 0.5))


def e3_tiro(i, n):
    """Tiro al rallentatore: camera bassa di lato."""
    t = i / max(1, n - 1)
    if t < 0.45:
        J = lerp_p(CARICA, IMPATTO, (t / 0.45) ** 1.5)
    else:
        J = lerp_p(IMPATTO, SEGUITO, min(1.0, (t - 0.45) / 0.4))
    palla = (0, 0.11, RIGORE) if t < 0.45 else (0, 0.11 + 0.6 * (t - 0.45), RIGORE + 0.8 * (t - 0.45) / 0.55 * 1.5)
    tris = mesh_scena((J, (0.0, RIGORE - 0.55)), G_PRONTO, palla=palla)
    eye = (3.3, 0.55 + 0.25 * t, RIGORE - 1.6 + 0.8 * t)
    return disegna(tris, eye, (0.0, 1.0, RIGORE + 0.1), 58, centro=(0.5, 0.45))


def e4_volo(i, n):
    """La palla vola verso l'incrocio; il portiere si tuffa troppo tardi."""
    t = i / max(1, n - 1)
    ease = t ** 0.8
    bersaglio = (-3.2, 2.25, G + 0.15)
    pa = v(0, 0.11, RIGORE); pb = v(*bersaglio)
    p = pa * (1 - ease) + pb * ease
    p[1] += 0.5 * math.sin(math.pi * ease)
    # tuffo del portiere verso lo stesso angolo ma in ritardo
    tt = min(1.0, max(0.0, (t - 0.12) / 0.78))
    gk = lerp_p(G_PRONTO, G_TUFFO, min(1.0, tt * 1.4))
    gpos = (-2.1 * tt, 0.9 * math.sin(math.pi * 0.5 * tt) , G - 0.35)
    tris = mesh_scena(None, gk, palla=tuple(p), gk_pos=gpos)
    # camera dietro il pallone, sale seguendolo
    eye = (0.0 + 1.0 * (1 - ease), 1.4 + 0.8 * ease, RIGORE - 2.4 + 8.5 * ease)
    return disegna(tris, eye, (p[0] * 0.8, p[1] * 0.9 + 0.2, p[2] + 2.0), 58, centro=(0.5, 0.45))


SCENE = [(e1_sudore, 20), (e2_rincorsa, 15), (e3_tiro, 16), (e4_volo, 19)]


if __name__ == '__main__':
    modo = sys.argv[1] if len(sys.argv) > 1 else 'prova1'
    if modo.startswith('prova'):
        k = int(modo[5:] or 1)
        f, n = SCENE[k - 1]
        for j, frac in enumerate((0.0, 0.5, 1.0)):
            img = f(int(frac * (n - 1)), n)
            salva(np.kron(img, np.ones((4, 4, 1))), (sys.argv[2] if len(sys.argv) > 2 else '/tmp/r') + '_%d_%d.png' % (k, j))
    elif modo == 'tutto':
        out = sys.argv[2]
        os.makedirs(out, exist_ok=True)
        idx = 0
        for f, n in SCENE:
            for i in range(n):
                salva(f(i, n), os.path.join(out, 'intro_f%03d.png' % idx)); idx += 1
        print(idx, 'fotogrammi')
