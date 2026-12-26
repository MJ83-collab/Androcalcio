import re,base64
nome=None;b=''
for r in open('/tmp/log.txt',errors='ignore'):
    x=r.rstrip('\n').split('Z ',1)[-1].strip()
    if x.startswith('SCHERMATA '):nome=x.split('/')[-1];b='';continue
    if x=='FINE SCHERMATA' and nome:
        try:open('/tmp/sch/'+nome,'wb').write(base64.b64decode(b));print(nome,len(b))
        except Exception as e:print(nome,e)
        nome=None;continue
    if nome and re.fullmatch(r'[A-Za-z0-9+/=]+',x):b+=x
