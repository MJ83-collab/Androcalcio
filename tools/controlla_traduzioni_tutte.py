import re,glob,collections,sys
B='app/src/main/java/it/androcalcio/'
keys=set()
for f in glob.glob(B+'ui/TraduzioniEn*.kt'):
    for m in re.finditer(r'"((?:[^"\\]|\\.)*)"\s+to\s+"', open(f,encoding='utf8').read()):
        keys.add(m.group(1).replace('\\"','"').replace('\\n','\n').replace('\\$','$'))
low={k.lower() for k in keys}
pats=[re.compile('^'+'(.+?)'.join(re.escape(p) for p in k.split('{}'))+'$',re.S|re.I) for k in keys if '{}' in k]
def cov(t,d=0):
    s=t.strip()
    if not s or not re.search(r'[A-Za-zÀ-ù]',s): return True
    for c in (s,s.lower()):
        if c in keys or c in low: return True
    n=re.sub(r'\d+','{}',s)
    if n in keys or n.lower() in low: return True
    if d<2:
        for p in pats:
            m=p.match(s)
            if m and all(cov(g,d+1) for g in m.groups()): return True
        for sep in (' · ',': ',' ▶ ',', '):
            if sep in s:
                return all(cov(x,d+1) for x in s.split(sep))
        if s[0].islower() and cov(s[0].upper()+s[1:],d+1): return True
    return False
skipf=('Traduzioni','Nomi','AllStar','Stemmi','AvatarGen','NomiStaff','Squadre','Dati')
res=collections.defaultdict(list)
for f in glob.glob(B+'**/*.kt',recursive=True):
    if any(k in f for k in skipf): continue
    for ln,l in enumerate(open(f,encoding='utf8'),1):
        s=l.strip()
        if s.startswith(('//','*','/*','import','package','@')) or 'Log.' in l or 'getString' in l or 'putString' in l: continue
        l2=l
        for _ in range(3): l2=re.sub(r'\$\{(?:[^{}]|\{[^{}]*\})*\}','\x00',l2)
        l2=re.sub(r'\$[A-Za-z_]\w*','\x00',l2)
        for m in re.finditer(r'"((?:[^"\\]|\\.)+)"',l2):
            t=m.group(1).replace('\x00','{}')
            if len(t)<3 or not re.match(r"[A-ZÀ-Ù]",t.strip('{} ')) : continue
            if re.fullmatch(r'[A-Z0-9_]+',t) and len(t)<=4: continue   # sigle
            if re.search(r'[_/=<>#\\]|\.kt|\.json|https?',t): continue
            if not re.search(r'[a-zà-ù]{2}',t): continue
            if not cov(t): res[f.replace(B,'')].append((ln,t))
tot=sum(len(v) for v in res.values())
print('mancanti',tot,'in',len(res),'file')
for f,v in sorted(res.items(),key=lambda x:-len(x[1])):
    print(f'== {f} ({len(v)})')
    if '-v' in sys.argv:
        for ln,t in v: print('  ',ln,t)
