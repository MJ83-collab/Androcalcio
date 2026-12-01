import math, random
O="#111111"; R=random.Random(7)
s=[]
# cielo notturno / tribuna
s.append('<rect width="108" height="108" fill="#2B2F3A"/>')
# pubblico: file di teste e spalle
for row,y in enumerate(range(16,44,4)):
    for i in range(40):
        x=8+i*2.6+(row%2)*1.3+R.uniform(-0.4,0.4)
        g=R.choice(["#3A3F4C","#4A505E","#5A6070","#6B7180"])
        c=R.choice([g,g,g,"#8E2430","#C9C9C9","#24406E"])
        s.append(f'<path d="M{x-1.5:.1f},{y+3} Q{x:.1f},{y+0.8} {x+1.5:.1f},{y+3}z" fill="{c}"/>')
        s.append(f'<circle cx="{x:.1f}" cy="{y+0.2:.1f}" r="0.95" fill="{R.choice(["#C99A7A","#8A5E45","#E2B999","#5A3B2A"])}"/>')
# flash dei telefoni
for i in range(14): s.append(f'<circle cx="{R.uniform(15,95):.1f}" cy="{R.uniform(17,40):.1f}" r="0.35" fill="#FFFFFF"/>')
# cartelloni
s.append('<rect x="0" y="43" width="108" height="3.2" fill="#1B1B1B"/><rect x="0" y="43.6" width="108" height="2" fill="#C8102E" opacity="0.8"/>')
for x in range(4,108,14): s.append(f'<rect x="{x}" y="44" width="8" height="1.2" fill="#FFFFFF" opacity="0.7"/>')
# campo con strisce
s.append('<rect x="0" y="46.2" width="108" height="62" fill="#4E8B4A"/>')
for y,h in [(50,5),(60,7),(74,10),(94,14)]: s.append(f'<rect x="0" y="{y}" width="108" height="{h}" fill="#5D9A58"/>')
# area di rigore (linee bianche in prospettiva)
s.append('<path d="M14,60 L94,60 M14,60 L4,84 M94,60 L104,84" stroke="#EDEDED" stroke-width="0.8" fill="none"/>')
s.append('<path d="M34,52 L74,52" stroke="#EDEDED" stroke-width="0.6"/>')
# porta: rete
gx0,gx1,gt,gb=33,75,37.5,52
s.append(f'<rect x="{gx0}" y="{gt}" width="{gx1-gx0}" height="{gb-gt}" fill="#DADADA" opacity="0.18"/>')
for x in range(gx0,gx1+1,2): s.append(f'<path d="M{x},{gt} L{x},{gb}" stroke="#E8E8E8" stroke-width="0.25"/>')
for y in [gt+2*k for k in range(8)]: s.append(f'<path d="M{gx0},{y:.1f} L{gx1},{y:.1f}" stroke="#E8E8E8" stroke-width="0.25"/>')
s.append(f'<path d="M{gx0},{gb} L{gx0},{gt} L{gx1},{gt} L{gx1},{gb}" stroke="{O}" stroke-width="1.6" fill="none"/>')
s.append(f'<path d="M{gx0},{gb} L{gx0},{gt} L{gx1},{gt} L{gx1},{gb}" stroke="#FFFFFF" stroke-width="0.9" fill="none"/>')
# portiere: accovacciato, braccia larghe
k=f'stroke="{O}" stroke-width="0.6" stroke-linejoin="round"'
s.append(f'<path d="M50.5,42.5 L57.5,42.5 L58,47 L50,47z" fill="#F2B705" {k}/>')            # maglia
s.append(f'<path d="M50.5,43 L45,45.5 L43.8,44.6 M57.5,43 L63,45.5 L64.2,44.6" stroke="#F2B705" stroke-width="1.6" stroke-linecap="round" fill="none"/>')
s.append(f'<circle cx="43.6" cy="44.4" r="0.9" fill="#FFFFFF" {k}/><circle cx="64.4" cy="44.4" r="0.9" fill="#FFFFFF" {k}/>')  # guanti
s.append(f'<path d="M50.4,47 L49,50.5 L48,51.5 M57.6,47 L59,50.5 L60,51.5" stroke="#1E1E1E" stroke-width="1.7" stroke-linecap="round" fill="none"/>')
s.append(f'<circle cx="54" cy="41" r="1.6" fill="#C99A7A" {k}/><path d="M52.5,40.4 Q54,38.6 55.5,40.4z" fill="{O}"/>')
# dischetto e pallone
s.append('<ellipse cx="63" cy="66.4" rx="2" ry="0.6" fill="#2F5A2C"/>')
s.append(f'<circle cx="63" cy="64.4" r="2.2" fill="#FFFFFF" stroke="{O}" stroke-width="0.6"/>')
s.append(f'<path d="M63,63.4 l0.9,0.65 -0.35,1.05 h-1.1 l-0.35,-1.05z" fill="{O}"/>')
s.append(f'<path d="M61.4,65.6 Q63,66.8 64.6,65.6" stroke="#9A9A9A" stroke-width="0.4" fill="none"/>')
# rigorista di spalle, mani sui fianchi
JER="#C8102E"; SKIN="#D9A47E"
s.append('<g transform="translate(41,75) scale(0.88) translate(-45,-83)">')
# ombra
s.append('<ellipse cx="45" cy="104" rx="16" ry="3" fill="#2F5A2C" opacity="0.6"/>')
# braccia (dietro la maglia per le spalle)
arm=f'fill="{SKIN}" stroke="{O}" stroke-width="0.9" stroke-linejoin="round"'
s.append(f'<path d="M32,72 L24.5,82 L33,91 L36,88.5 L29.5,82.5 L35,76z" {arm}/>')
s.append(f'<path d="M58,72 L65.5,82 L57,91 L54,88.5 L60.5,82.5 L55,76z" {arm}/>')
# busto
s.append(f'<path d="M31,70.5 Q45,65 59,70.5 L57,78 L55,93 L35,93 L33,78z" fill="{JER}" stroke="{O}" stroke-width="1.1" stroke-linejoin="round"/>')
# maniche
s.append(f'<path d="M31,70.5 L27.5,77 L33.5,79.5 L34.5,74z" fill="{JER}" stroke="{O}" stroke-width="0.9"/>')
s.append(f'<path d="M59,70.5 L62.5,77 L56.5,79.5 L55.5,74z" fill="{JER}" stroke="{O}" stroke-width="0.9"/>')
# ombre a tratteggio sul fianco destro e pieghe
for i in range(7): s.append(f'<path d="M{51+i*0.9:.1f},{74+i*0.3:.1f} L{49.5+i*0.9:.1f},{92:.1f}" stroke="{O}" stroke-width="0.3" opacity="0.55"/>')
s.append(f'<path d="M38,84 Q41,82 43,86 M47,87 Q49,84 52,86 M36,78 Q38,80 37,83" stroke="{O}" stroke-width="0.5" fill="none" opacity="0.8"/>')
# numero 10 sulla schiena
s.append(f'<text x="45" y="85" text-anchor="middle" font-family="DejaVu Sans" font-weight="bold" font-size="10" fill="#FFFFFF" stroke="{O}" stroke-width="0.5">10</text>')
s.append(f'<text x="45" y="75" text-anchor="middle" font-family="DejaVu Sans" font-weight="bold" font-size="3" fill="#FFFFFF">ANDRO</text>')
# collo e testa (nuca)
s.append(f'<path d="M41.5,66 L48.5,66 L48,69.5 L42,69.5z" fill="{SKIN}" stroke="{O}" stroke-width="0.8"/>')
s.append(f'<path d="M41,67.5 Q45,69 49,67.5 L49,69 Q45,70.8 41,69z" fill="{JER}" stroke="{O}" stroke-width="0.7"/>')
s.append(f'<ellipse cx="45" cy="60" rx="5.2" ry="6.2" fill="{SKIN}" stroke="{O}" stroke-width="0.9"/>')
s.append(f'<ellipse cx="39.9" cy="61" rx="0.9" ry="1.6" fill="{SKIN}" stroke="{O}" stroke-width="0.6"/><ellipse cx="50.1" cy="61" rx="0.9" ry="1.6" fill="{SKIN}" stroke="{O}" stroke-width="0.6"/>')
# capelli manga a ciocche
s.append(f'<path d="M39.4,61 Q38.6,52.6 45,52.6 Q51.4,52.6 50.6,61 L50.2,64 L48.8,62.6 L47.6,65.3 L46.2,63.2 L45,65.8 L43.8,63.2 L42.4,65.3 L41.2,62.6 L39.8,64z" fill="{O}"/>')
s.append(f'<path d="M42,55 Q43.5,58 43,61.5 M45.5,54 Q46.5,58 46,62 M48.5,56 Q49.3,59 48.8,61.5" stroke="#555" stroke-width="0.4" fill="none"/>')
s.append('</g>')
# vignettatura manga
s.append('<defs><radialGradient id="v" cx="0.5" cy="0.5" r="0.5"><stop offset="0.7" stop-color="#000" stop-opacity="0"/><stop offset="1" stop-color="#000" stop-opacity="0.45"/></radialGradient></defs><rect x="18" y="18" width="72" height="72" fill="url(#v)"/>')
body="".join(s)
open("rigore_full.svg","w").write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 108 108">{body}</svg>')
open("rigore_tondo.svg","w").write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="18 18 72 72" width="400" height="400"><defs><clipPath id="m"><circle cx="54" cy="54" r="36"/></clipPath></defs><g clip-path="url(#m)">{body}</g></svg>')
