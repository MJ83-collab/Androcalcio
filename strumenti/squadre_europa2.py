import json, random, sys
P = {
("Rep. Ceca","Chance Liga"): "Praga Leone|Praga Stella|Plzen Birra|Ostrava Acciaio|Olomouc Torre|Liberec Picco|Brno Drago|Jablonec Vetro|Mlada Ponte|Teplice Fonte|Karvina Miniera|Zlin Scarpa|Pardubice Zenzero|Hradec Lupo|Bohemia Orso|Ceske Corona",
("Polonia","Ekstraklasa"): "Varsavia Grifone|Poznan Capra|Cracovia Drago|Danzica Gru|Stettino Faro|Bialystok Bisonte|Lodz Telaio|Breslavia Ponte|Lublino Croce|Katowice Carbone|Chorzow Fornace|Radom Lancia|Kielce Collina|Plock Raffineria|Gliwice Ferro|Cracovia Torre|Lubino Rame|Zabrze Pozzo",
("Norvegia","Eliteserien"): "Bodo Aurora|Bergen Fiordo|Trondheim Rosa|Oslo Vichingo|Molde Rocca|Stavanger Vela|Tromso Renna|Kristiansand Scoglio|Sarpsborg Cascata|Haugesund Aringa|Drammen Fiume|Fredrikstad Ancora|Lillestrom Canna|Sandefjord Balena|Aalesund Mare|Hamar Lago",
("Danimarca","Superliga"): "Copenaghen Leone|Herning Lupo|Aarhus Faro|Glostrup Quercia|Odense Cigno|Randers Gufo|Silkeborg Bosco|Viborg Ponte|Aalborg Cometa|Kongens Betulla|Haderslev Vento|Vejle Duna",
("Svizzera","Super League"): "Basilea Reno|Berna Orso|Zurigo Lago|Ginevra Getto|Lugano Ceresio|San Gallo Abbazia|Lucerna Ponte|Sion Rocca|Thun Castello|Winterthur Treno|Losanna Torre|Zurigo Cielo",
("Austria","Bundesliga"): "Salisburgo Toro|Vienna Aquila|Graz Puma|Linz Acciaio|Vienna Verde|Klagenfurt Drago|Wolfsberg Lupo|Hartberg Vigna|Altach Monte|Tirolo Picco|Ried Quercia|Steyr Fiume",
("Croazia","HNL"): "Zagabria Cometa|Spalato Vela|Fiume Onda|Osijek Drava|Varazdin Torre|Velika Croce|Istria Faro|Zara Binario|Koprivnica Riva|Sebenico Scoglio",
("Svezia","Allsvenskan"): "Malmo Cielo|Stoccolma Corona|Goteborg Porto|Solna Aquila|Norrkoping Fiume|Boras Sentiero|Hisingen Pino|Mjallby Baia|Uppsala Stella|Kalmar Castello|Halmstad Duna|Varnamo Bosco|Bromma Prato|Degerfors Fornace|Vasteras Isola|Orebro Torre",
("Ucraina","Premier Liha"): "Kiev Castagno|Donetsk Minatore|Kiev Steppa|Leopoli Leone|Dnipro Fiume|Charkiv Metallo|Odessa Mare|Poltava Spiga|Kryvyi Ferro|Oleksandria Grano|Zhytomyr Foresta|Kovalivka Covone|Rivne Brughiera|Cernihiv Desna|Lutsk Volinia|Uzhhorod Monte",
("Serbia","SuperLiga"): "Belgrado Stella|Belgrado Bianconero|Backa Palude|Novi Sad Ponte|Cukarica Collina|Subotica Torre|Kragujevac Officina|Nis Fortezza|Sremska Grano|Cacak Pino|Novi Pazar Fonte|Pancevo Binario|Krusevac Croce|Lucani Giovane|Ivanjica Acero|Smederevo Fortezza",
}
SPONSOR = "Banca|Telecom|Energia|Assicura|Trasporti|Birra|Costruzioni|Acciai|Logistica|Alimenti|Farmacia|Motori|Elettrica|Gas|Cantieri|Tessile|Viaggi|Digital".split("|")
COL = ["#E63946","#0B3D91","#D62828","#F9C74F","#00B4D8","#1D3557","#2A9D8F","#6A0DAD","#FF7F11","#2B9348","#9D0208","#FFD60A","#003566","#8D99AE","#C1121F","#4895EF"]
rnd = random.Random(2026)
out=[]; nomi=set()
sig=set()
for f in sys.argv[2:]: sig|={x.get("sigla") for x in json.load(open(f))}
for (naz,camp),s in P.items():
    for nome in s.split("|"):
        assert nome not in nomi, nome; nomi.add(nome)
        parole = nome.replace("-"," ").split()
        base = (parole[0][:2]+parole[-1][0]).upper()
        k=0; cand=base
        while cand in sig: k+=1; cand=(parole[0][:1]+parole[-1][:2]).upper() if k==1 else (parole[0][0]+parole[-1][0]+chr(64+k)).upper()
        sig.add(cand)
        c1=rnd.choice(COL); c2=rnd.choice(["#FFFFFF","#111111","#F1FAEE"])
        out.append(dict(nazione=naz,campionato=camp,squadra=nome,sigla=cand,colore1=c1,colore2=c2,
                        sponsor=f"{parole[-1]} {rnd.choice(SPONSOR)}"))
json.dump(out, open(sys.argv[1],"w"), ensure_ascii=False, indent=1)
print(len(out))
