from playwright.sync_api import sync_playwright
def campo(lines,w,h,nomi=None,r=5):
    n=len(lines);o=f'<svg width="{w}" height="{h}" viewBox="0 0 {w} {h}"><rect width="{w}" height="{h}" rx="6" fill="#17623A"/>'
    for i in range(0,6,2):o+=f'<rect y="{i*h/6}" width="{w}" height="{h/6}" fill="#1A6D40"/>'
    o+=f'<g stroke="#ffffff66" fill="none" stroke-width="{1 if h<150 else 1.5}"><line x1="0" x2="{w}" y1="{h*.06}" y2="{h*.06}" opacity="0"/><rect x="{w*.27}" y="0" width="{w*.46}" height="{h*.15}"/><rect x="{w*.27}" y="{h*.85}" width="{w*.46}" height="{h*.15}"/><line x1="0" x2="{w}" y1="{h/2}" y2="{h/2}"/><circle cx="{w/2}" cy="{h/2}" r="{w*.13}"/></g>'
    P=[(w/2,h*.93,'#D9822B')];k=0
    for li,c in enumerate(lines):
        y=h*(.76-.63*li/(n-1));col='#1D8C8A' if li==0 else '#8E3BB5' if li==n-1 else '#3E9E4F'
        for j in range(c):P.append((w*(j+1)/(c+1) if c>2 else w*(.5+(j-(c-1)/2)*.30),y,col))
    for i,(x,y,c) in enumerate(P):
        o+=f'<circle cx="{x}" cy="{y}" r="{r}" fill="{c}" stroke="#fff" stroke-width="{1 if r<8 else 2}"/>'
        if nomi:o+=f'<text x="{x}" y="{y+4}" fill="#fff" font-size="11" font-weight="800" text-anchor="middle">{nomi[i][0]}</text><rect x="{x-28}" y="{y+r+3}" width="56" height="15" rx="4" fill="#0C161Bcc"/><text x="{x}" y="{y+r+14}" fill="#E9F1F4" font-size="10" font-weight="700" text-anchor="middle">{nomi[i][1]}</text>'
    return o+'</svg>'
def st(v):return ''.join(f'<svg width="15" height="15" viewBox="0 0 24 24"><defs><linearGradient id="m"><stop offset="50%" stop-color="#FFC94A"/><stop offset="50%" stop-color="#2C4A57"/></linearGradient></defs><path d="M12 2l3 7 7 .6-5.300 4.700 1.700 7.100L12 17.600 5.600 21.400l1.700-7.100L2 9.600 9 9z" fill="{"#FFC94A" if v>=i+1 else "url(#m)" if v>=i+.5 else "#2C4A57"}"/></svg>' for i in range(5))
CSS='''*{box-sizing:border-box;margin:0}body{background:#05090b;font-family:Roboto,"Noto Sans",Arial,sans-serif;color:#E9F1F4;display:flex;gap:22px;padding:22px;width:1290px}
.t{width:400px;height:880px;background:#0C161B;border-radius:26px;border:2px solid #2C4A57;padding:16px 14px;display:flex;flex-direction:column;gap:11px;overflow:hidden}
h1{font-size:19px;font-weight:800}.p{display:flex;gap:5px}.p i{flex:1;height:5px;border-radius:3px;background:#1C3340}.p .o{background:#38B26B}.d{color:#8CA3AD;font-size:12.5px;line-height:1.35}
.c{background:#14242B;border:1px solid #2C4A57;border-radius:11px;padding:10px 12px}.s{border:2px solid #38B26B;background:#1C3340}.r{display:flex;align-items:center;gap:9px}.g{flex:1}
b{font-size:15px}.tag{font-size:10.5px;font-weight:800;padding:2px 7px;border-radius:9px;background:#38B26B;color:#06120b}.b{margin-top:auto;display:flex;gap:9px}.b div{flex:1;text-align:center;padding:13px;border-radius:10px;font-weight:800;font-size:15px;background:#1C3340}.b .v{background:#38B26B;color:#06120b}
.f{display:flex;gap:6px}.f div{flex:1;text-align:center;padding:9px 0;border-radius:9px;background:#14242B;border:1px solid #2C4A57;font-weight:700;font-size:13px}.f .a{background:#38B26B;color:#06120b}
.gr{display:grid;grid-template-columns:1fr 1fr 1fr;gap:9px}.gr .c{padding:8px;text-align:center}.gr b{font-size:13px;display:block;margin:5px 0 2px}.bar{height:9px;border-radius:5px;background:linear-gradient(90deg,#E5534B,#FFC94A 50%,#4a90d9);position:relative}.bar u{position:absolute;top:-4px;width:17px;height:17px;border-radius:9px;background:#fff;border:4px solid #0C161B;left:17%}
.ok{color:#38B26B;font-weight:900}.no{color:#FFC94A;font-weight:900}li{list-style:none;font-size:12.5px;line-height:1.45;display:flex;gap:7px}'''
stili=[('Gegenpress','Riaggressione subito dopo la palla persa',4.5,1),('Tiki-Taka verticale','Uno-due rapidi in spazi stretti',4,0),('Controllo del possesso','Passaggi corti e pazienza',3.5,0),('Gioco sulle fasce','Ali larghe e cross',3,0),('Contropiede fluido','Difesa ordinata, poi si riparte',2.5,0),('Catenaccio','Linea bassa e ripartenze lunghe',1.5,0)]
a='<div class=t><h1>Crea tattica · 1 di 3 · Stile</h1><div class=p><i class=o></i><i></i><i></i></div><div class=d>Come vuoi giocare? Dal più proattivo al più reattivo.</div><div class="c"><div class=r style="font-size:11.5px;font-weight:800"><span class=g>PROATTIVO</span><span>REATTIVO</span></div><div style="height:9px"></div><div class=bar><u></u></div></div>'
for n,d,v,x in stili:a+=f'<div class="c {"s" if x else ""}"><div class=r><b class=g>{n}</b>{"<span class=tag>CONSIGLIATO</span>" if x else ""}</div><div class=r style="margin-top:4px"><span class="d g">{d}</span><span style="white-space:nowrap">{st(v)}</span></div></div>'
a+='<div class=d>Le stelle dicono quanto lo stile è adatto alla tua rosa di oggi.</div><div class=b><div>Annulla</div><div class=v>Avanti</div></div></div>'
mod=[('4-3-3 ali',[4,3,3],4.5,1),('4-2-3-1 ali',[4,2,3,1],4,0),('4-4-2 diamante',[4,1,2,1,2],4,0),('4-3-2-1',[4,3,2,1],3.5,0),('4-2-2-2',[4,2,2,2],3,0),('4-4-2',[4,4,2],2.5,0)]
b='<div class=t><h1>Crea tattica · 2 di 3 · Modulo</h1><div class=p><i class=o></i><i class=o></i><i></i></div><div class=d>Stile scelto: <span style="color:#fff;font-weight:700">Gegenpress</span>. Quanti difensori vuoi?</div><div class=f><div>Difesa a 3</div><div class=a>Difesa a 4</div><div>Difesa a 5</div></div><div class=gr>'
for n,l,v,x in mod:b+=f'<div class="c {"s" if x else ""}">{campo(l,96,132)}<b>{n}</b><span>{st(v)}</span></div>'
b+='</div><div class="c"><b>Perché 4-3-3 ali</b><div style="height:5px"></div><li><span class=ok>✓</span>Hai due ali di ruolo: Moretti e Sala.</li><li><span class=ok>✓</span>Tre centrocampisti con resistenza sopra 75.</li><li><span class=no>!</span>Un solo terzino sinistro in rosa.</li></div><div class=b><div>Indietro</div><div class=v>Avanti</div></div></div>'
N=[('1','Selva'),('3','Riva'),('5','Conti'),('6','Neri'),('2','Lodi'),('8','Vitali'),('4','Baldi'),('10','Serra'),('11','Sala'),('9','Gallo'),('7','Moretti')]
c=f'<div class=t><h1>Crea tattica · 3 di 3 · Riepilogo</h1><div class=p><i class=o></i><i class=o></i><i class=o></i></div><div class=r><b class=g>Gegenpress · 4-3-3 ali</b><span>{st(4.5)}</span></div><div style="text-align:center">{campo([4,3,3],368,400,N,14)}</div><div class=c><b>Come giocherà la squadra</b><div style="height:5px"></div><li><span class=ok>●</span>Pressing alto e linea difensiva alta.</li><li><span class=ok>●</span>Dopo la palla persa si riaggredisce subito.</li><li><span class=no>●</span>Costa fatica: servono cambi nel secondo tempo.</li></div><div class=c><div class=r><span class="g d">Interpretazione prevista</span><b style="color:#38B26B">71%</b></div></div><div class=b><div>Indietro</div><div>Salva</div><div class=v>Usa</div></div></div>'
open('a.html','w').write(f'<meta charset=utf8><style>{CSS}</style>{a}{b}{c}')
with sync_playwright() as p:
    B=p.chromium.launch();g=B.new_page(viewport=dict(width=1290,height=926),device_scale_factor=1.6);g.goto('file:///home/claude/anteprima/a.html');g.screenshot(path='Anteprima crea tattica.png');B.close()
