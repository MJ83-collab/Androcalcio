import json, random, sys
P = {
("Uruguay","Liga AUF"): "Montevideo Sole|Montevideo Tricolore|Montevideo Rambla|Montevideo Viola|Maldonado Gabbiano|Montevideo Porto|Montevideo Collina|Colonia Faro|Paysandu Fiume|Salto Cascata|Rivera Confine|Florida Prato|Durazno Toro|Melo Gaucho|Canelones Vigna|Las Piedras Pietra",
("Cile","Liga de Primera"): "Santiago Cacicco|Santiago Gufo|Santiago Croce|Coquimbo Pirata|Valparaiso Porto|Concepcion Acciaio|Antofagasta Rame|Calama Miniera|Rancagua Capo|Talca Vigna|La Serena Faro|Temuco Araucaria|Iquique Dragone|Puerto Montt Vela|Limache Collina|Chillan Gallo",
("Colombia","Liga BetPlay"): "Medellin Verde|Bogota Blu|Barranquilla Carnevale|Bogota Leone|Cali Zucchero|Medellin Rosso|Cali Salsa|Bucaramanga Formica|Ibague Musica|Pereira Matto|Manizales Bianco|Pasto Vulcano|Tunja Scacchi|Rionegro Orchidea|Monteria Giaguaro|Cucuta Confine|Envigado Arancio|Santa Marta Banana|Villavicencio Pianura|Bogota Fortezza",
("Paraguay","Division de Honor"): "Asuncion Arpa|Asuncion Tempesta|Luque Fortino|Itaugua Pizzo|Capiata Tramonto|Ciudad del Este Diga|Encarnacion Fiume|Villarrica Torre|Pedro Juan Frontiera|Fernando Mora Rana|Lambare Collina|Concepcion Vapore",
("Perù","Liga 1"): "Lima Ateneo|Lima Barrio|Lima Celeste|Cusco Inca|Arequipa Vulcano|Trujillo Marinera|Huancayo Ande|Cajamarca Torre|Chiclayo Sole|Piura Deserto|Andahuaylas Condor|Moquegua Vigna|Callao Porto|Juliaca Altopiano|Tarma Fiore|Chimbote Acciaio|Huanuco Ponte|Iquitos Giungla",
("Ecuador","LigaPro"): "Quito Bianco|Sangolqui Valle|Guayaquil Malecon|Guayaquil Faro|Quito Aquila|Cuenca Fiume|Machala Banana|Manta Tonno|Portoviejo Sole|Ambato Fiore|Loja Collina|Riobamba Vulcano|Ibarra Lago|Esmeraldas Smeraldo|Latacunga Cotopaxi|Quito Leone",
("Stati Uniti","MLS Est"): "Miami Fenicottero|Nashville Chitarra|Cincinnati Fiume|Columbus Pioniere|Filadelfia Campana|New York Ponte|Charlotte Corona|Orlando Agrume|Toronto Acero|New England Faro|Atlanta Fenice|Washington Aquila|Chicago Vento|Montreal Monte|New Jersey Toro",
("Stati Uniti","MLS Ovest"): "Los Angeles Stella|Vancouver Orca|San Diego Onda|Seattle Pioggia|San Jose Valle|Minneapolis Lago|Salt Lake Sale|Portland Rosa|Austin Quercia|Houston Razzo|Denver Montagna|Dallas Ranch|Kansas City Prateria|Saint Louis Arco|Los Angeles Oceano",
}
SPONSOR = "Banca|Telecom|Energia|Assicura|Trasporti|Birra|Costruzioni|Acciai|Logistica|Alimenti|Farmacia|Motori|Elettrica|Gas|Cantieri|Tessile|Viaggi|Digital".split("|")
COL = ["#E63946","#0B3D91","#D62828","#F9C74F","#00B4D8","#1D3557","#2A9D8F","#6A0DAD","#FF7F11","#2B9348","#9D0208","#FFD60A","#003566","#8D99AE","#C1121F","#4895EF"]
rnd = random.Random(2027)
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
