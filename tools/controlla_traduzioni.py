#!/usr/bin/env python3
"""Elenca le scritte italiane del codice che non hanno traduzione inglese (08/12).
Uso: python3 tools/controlla_traduzioni.py [--file nome] [--tutti]   (dalla cartella principale del repo)
Stima: può includere nomi propri o testi che arrivano da altre strade."""
import re, glob, sys, collections
B = 'app/src/main/java/it/androcalcio/'
keys = set()
for f in glob.glob(B + 'ui/TraduzioniEn*.kt'):
    for m in re.finditer(r'^\s*"((?:[^"\\]|\\.)*)"\s+to\s+"', open(f, encoding='utf8').read(), re.M):
        keys.add(m.group(1).replace('\\"', '"').replace('\\n', '\n').replace('\\$', '$'))
low = {k.lower() for k in keys}
pats = [re.compile('^' + '.+?'.join(re.escape(p) for p in k.split('{}')) + '$', re.S | re.I) for k in keys if '{}' in k]
def coperto(t):
    for c in (t, t.strip(), t.lower(), t.strip().lower()):
        if c in keys or c in low: return True
    n = re.sub(r'\d+', '{}', t)
    if n in keys or n.lower() in low: return True
    return any(p.match(t) for p in pats)
ita = re.compile(r"\b(il|la|le|lo|di|del|della|che|per|con|non|una|un|gli|dei|delle|è|hai|sono|più|già|puoi|stai|tuo|tua|tutti|giocatore|giocatori|squadra|stagione|partita|gol|campo|mercato|anno|anni|mese|nessun|nessuna|scegli|tocca|costa|serve|solo|oltre|prima|dopo)\b|[àèéìòù]", re.I)
solo = sys.argv[sys.argv.index('--file') + 1] if '--file' in sys.argv else None
res = collections.defaultdict(list)
for f in glob.glob(B + 'ui/**/*.kt', recursive=True) + glob.glob(B + 'engine/*.kt') + glob.glob(B + '*.kt'):
    if 'Traduzioni' in f or (solo and solo not in f): continue
    for ln, l in enumerate(open(f, encoding='utf8'), 1):
        s = l.strip()
        if s.startswith(('//', '*', '/*')): continue
        l2 = l
        for _ in range(3): l2 = re.sub(r'\$\{(?:[^{}]|\{[^{}]*\})*\}', '\x00', l2)
        l2 = re.sub(r'\$[A-Za-z_]\w*', '\x00', l2)
        for m in re.finditer(r'"((?:[^"\\]|\\.)+)"', l2):
            t = m.group(1).replace('\x00', '{}')
            t = re.sub(r'%(?:\.\d)?[sdf]', '{}', t)
            if '--corto' in sys.argv:
                if len(t) < 4 or not re.match(r"[A-ZÀ-Ù][a-zà-ù]", t) or re.search(r'[_./:=<>]', t): continue
            elif len(t) < 6 or ' ' not in t or not ita.search(t): continue
            if not coperto(t): res[f.replace(B, '')].append((ln, t))
tot = sum(len(v) for v in res.values())
print('mancanti circa', tot, 'in', len(res), 'file')
for f, v in sorted(res.items(), key=lambda x: -len(x[1])):
    print(f'\n== {f} ({len(v)})')
    for ln, t in (v if '--tutti' in sys.argv or solo else v[:3]): print(f'  {ln}: {t}')
