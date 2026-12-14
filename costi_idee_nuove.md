# Costi ed effetti delle 160 idee (scelti da Claude, da confermare)

Soldi per uno stadio da 25.000 posti, prima del bonus bravura. Effetti scritti con le sigle del codice: atk/def occasioni fatte/concesse, pun/ang gol su punizione/angolo, difp piazzati avversari, rig/par rigori segnati/parati, cart cartellini in meno, fatica in meno, rischio infortuni in meno, rec guarigione, cresc crescita, scout precisione osservatori, affari sconto mercato, attr crescita mensile per parametro o gruppo.

| Id | Idea | Tipo | Costo € | Effetto |
|---|---|---|---|---|
| AL1 | Discorso prima della partita | scelta al mese | - | o("Nessuno"), o("Calma", 0, (def = 2)), o("Carica", 0, (atk = 2)), o("Sfida", 0, (atk = 4, def = -2)) |
| AL2 | Capitano scelto dallo spogliatoio | una volta | 1.000 | (clima = 3, morale = 2) |
| AL3 | Vice capitano e gerarchie | una volta | 1.000 | (clima = 2) |
| AL4 | Regolamento interno | scelta al mese | - | o("Nessuno"), o("Morbido", 0, (cart = 8)), o("Severo", 0, (cart = 20, clima = -1)) |
| AL5 | Cena di squadra mensile | al mese | 3.000 | (clima = 1, morale = 1) |
| AL6 | Allenamento a porte aperte | al mese | 1.000 | (tifosi = 2) |
| AL7 | Allenamento a porte chiuse | scelta al mese | - | o("No"), o("Sì", 0, (atk = 2, def = 2, tifosi = -1)) |
| AL8 | Turnover programmato | al mese | 0 | (rischio = 6, fatica = 3) |
| AL9 | Fedeltà all'undici | scelta al mese | - | o("No"), o("Sì", 0, (intesa = 1, morale = -1)) |
| AL10 | Patto salvezza o promozione | a stagione | 0 | (morale = 6, atk = 1) |
| AL11 | Colloqui a quattr'occhi | al mese | 0 | att("morale" to 35) |
| AL12 | Chi arriva tardi | scelta al mese | - | o("Lascia correre"), o("Richiamo", 0, (cart = 5)), o("Panchina", 0, (cart = 12, morale = -1)) |
| AL13 | Premio partita promesso | scelta al mese | - | o("Nessuno"), o("Piccolo", 5.000, (atk = 2)), o("Grande", 15.000, (atk = 4, morale = 1)) |
| AL14 | Lavagna tattica in spogliatoio | una volta | 8.000 | (intesa = 1) |
| AL15 | Conferenza da duro | scelta al mese | - | o("No"), o("Sì", 0, (fiducia = 1, clima = -1)) |
| AL16 | Conferenza da pompiere | scelta al mese | - | o("No"), o("Sì", 0, (clima = 1, tifosi = -1)) |
| AL17 | Giornata con le famiglie | a stagione | 10.000 | (clima = 4, morale = 3) |
| AL18 | Sfida interna con premio | al mese | 3.000 | (forma = 1) |
| AL19 | Diario del mister | scheda | - | informazioni |
| AL20 | Silenzio stampa | scelta al mese | - | o("No"), o("Sì", 0, (def = 3, tifosi = -2)) |
| VI1 | Rapporto sullo spogliatoio | scheda | - | informazioni |
| VI2 | Semaforo della forma | scheda | - | informazioni |
| VI3 | Partitella titolari contro riserve | al mese | 1.000 | (intesa = 1) |
| VI4 | Torello quotidiano | al mese | 1.000 | att("pa" to 4) |
| VI5 | Seduta extra per le riserve | al mese | 3.000 | att("riserve" to 100) |
| VI6 | Tutor per i nuovi arrivati | una volta | 10.000 | (intesa = 1, clima = 1) |
| VI7 | Corso di lingua per stranieri | al mese | 2.000 | (intesa = 1) |
| VI8 | Mediazione nelle liti | una volta | 15.000 | (clima = 3) |
| VI9 | Schemi su calci d'angolo | al mese | 2.000 | (ang = 15) |
| VI10 | Schemi su punizioni | al mese | 2.000 | (pun = 15) |
| VI11 | Difesa sulle palle inattive | al mese | 2.000 | (difp = 15) |
| VI12 | Lista rigoristi aggiornata | una volta | 2.000 | (rig = 4) |
| VI13 | Allarme diffidati | scheda | - | informazioni |
| VI14 | Allarme contratti in scadenza | scheda | - | informazioni |
| VI15 | Gioco di squadra a sorpresa | a stagione | 5.000 | (morale = 5) |
| VI16 | Pagelle dell'allenamento | al mese | 1.000 | (cresc = 10) |
| VI17 | Gestione dei cambi consigliata | scheda | - | informazioni |
| VI18 | Riunione dei leader | al mese | 0 | (clima = 1) |
| VI19 | Video dei nostri errori | scelta al mese | - | o("No"), o("Sì", 0, (def = 3, morale = -1)) |
| VI20 | Il vice in conferenza | scelta al mese | - | o("No"), o("Sì", 0, (morale = 1, fiducia = -1)) |
| GI1 | Provini aperti | a stagione | 20.000 | (vivaio = 2, tifosi = 1) |
| GI2 | Torneo giovanile di casa | a stagione | 15.000 | (pop = 3, tifosi = 2) |
| GI3 | Convitto per i ragazzi | una volta | 300.000 | attr(("giov" to 6)) |
| GI4 | Borsa di studio | al mese | 3.000 | (fiducia = 1, tifosi = 1) |
| GI5 | Controllo dei voti a scuola | scelta al mese | - | o("No"), o("Sì", 1.000, (cart = 8, fiducia = 1)) |
| GI6 | Allenamento con la prima squadra | al mese | 2.000 | (cresc = 12, attr = ("giov" to 3)) |
| GI7 | Primavera contro titolari | al mese | 2.000 | (forma = 1) |
| GI8 | Mentore veterano | al mese | 4.000 | (cresc = 15) |
| GI9 | Campo dedicato ai giovani | una volta | 250.000 | (cresc = 10, attr = ("giov" to 4)) |
| GI10 | Pulmino del vivaio | al mese | 3.000 | (vivaio = 2) |
| GI11 | Scuola portieri | al mese | 4.000 | att("giovP" to 15, "gm" to 3) |
| GI12 | Scuola attaccanti | al mese | 4.000 | att("giovA" to 15, "fi" to 3) |
| GI13 | Tournée all'estero | a stagione | 80.000 | attr(("giov" to 40), pop = 1) |
| GI14 | Giornata dei genitori | a stagione | 5.000 | (tifosi = 3) |
| GI15 | Carta del vivaio | una volta | 2.000 | (cart = 6) |
| GI16 | Cuoco per i ragazzi | al mese | 4.000 | (rischio = 4) |
| GI17 | Osservatore di quartiere | al mese | 3.000 | (vivaio = 2) |
| GI18 | Festa di fine anno | a stagione | 12.000 | (pop = 3, clima = 1) |
| GI19 | Premio al miglior giovane | a stagione | 3.000 | (morale = 3, tifosi = 1) |
| GI20 | Scheda promesse | scheda | - | informazioni |
| PR1 | Ritiro in montagna | a stagione | 120.000 | (forma = 8, attr = ("re" to 30)) |
| PR2 | Ritiro al mare | a stagione | 100.000 | (forma = 4, clima = 4, morale = 4) |
| PR3 | Palestra di forza | una volta | 150.000 | (rischio = 6) |
| PR4 | Corsa a ripetute | scelta al mese | - | o("No"), o("Sì", 1.000, (fatica = 8, rischio = -5, attr = ("re" to 4))) |
| PR5 | Yoga e allungamento | al mese | 2.000 | (rec = 5, rischio = 2) |
| PR6 | Piscina di scarico | una volta | 180.000 | (rec = 7, fatica = 2) |
| PR7 | Gilet GPS | una volta | 60.000 | (rischio = 5) |
| PR8 | Dieta su misura | al mese | 4.000 | (fatica = 4, forma = 1) |
| PR9 | Cuoco al centro sportivo | al mese | 5.000 | (rec = 5, fatica = 2) |
| PR10 | Controllo del sonno | al mese | 2.000 | (rec = 4) |
| PR11 | Riscaldamento prolungato | al mese | 0 | (rischio = 5) |
| PR12 | Defaticamento dopo gara | al mese | 1.000 | (fatica = 3) |
| PR13 | Camera fredda | una volta | 350.000 | (rec = 12, fatica = 4) |
| PR14 | Test fisici mensili | scheda | - | informazioni |
| PR15 | Programma per le vacanze | a stagione | 8.000 | (forma = 6, rischio = 2) |
| PR16 | Doppia seduta | scelta al mese | - | o("No"), o("Sì", 2.000, (forma = 2, fatica = -6, morale = -1)) |
| PR17 | Settimana di scarico | a stagione | 2.000 | (forma = 4, morale = 4) |
| PR18 | Allenamento sulla sabbia | al mese | 2.000 | att("ve" to 4) |
| PR19 | Preparazione invernale al caldo | a stagione | 90.000 | (forma = 7, clima = 2) |
| PR20 | Piano per gli over 32 | al mese | 3.000 | (anziani = 12) |
| AN1 | Drone sugli allenamenti | una volta | 40.000 | (intesa = 1) |
| AN2 | Telecamera tattica allo stadio | una volta | 80.000 | (analisi = 6) |
| AN3 | Dossier sul portiere avversario | al mese | 2.000 | (rig = 4, pun = 6) |
| AN4 | Dossier sui rigoristi | al mese | 2.000 | (par = 15) |
| AN5 | Punti deboli sulle fasce | scheda | - | informazioni |
| AN6 | Punti deboli sui corner | al mese | 1.000 | (ang = 12) |
| AN7 | Studio dell'arbitro | al mese | 1.000 | (cart = 10) |
| AN8 | Clip personali | al mese | 3.000 | (cresc = 10) |
| AN9 | Sala video | una volta | 100.000 | (intesa = 1, def = 1) |
| AN10 | Programma statistico | al mese | 4.000 | (analisi = 8) |
| AN11 | Mappa dei tiri | scheda | - | informazioni |
| AN12 | Mappa dei palloni persi | scheda | - | informazioni |
| AN13 | Analisi all'intervallo | al mese | 2.000 | (ripresa = 3) |
| AN14 | Secondo analista | al mese | 7.000 | (analisi = 10) |
| AN15 | Archivio dei precedenti | scheda | - | informazioni |
| AN16 | Video motivazionale | a stagione | 3.000 | (morale = 6) |
| AN17 | Formazione avversaria prevista | scheda | - | informazioni |
| AN18 | Studio dei loro cambi | scheda | - | informazioni |
| AN19 | Confronto prima e dopo | al mese | 2.000 | (cresc = 8) |
| AN20 | Video dei gol per i social | al mese | 2.000 | (tifosi = 1, pop = 1) |
| PS1 | Colloqui individuali | al mese | 2.000 | att("morale" to 30) |
| PS2 | Sedute di gruppo | al mese | 2.000 | (clima = 1) |
| PS3 | Ansia da rigore | al mese | 2.000 | (rig = 5) |
| PS4 | Sostegno agli infortunati | al mese | 2.000 | (rec = 5) |
| PS5 | Sostegno a chi sta in panchina | al mese | 2.000 | att("panca" to 50) |
| PS6 | Esercizi di concentrazione | al mese | 1.000 | (def = 2) |
| PS7 | Respirazione prima della gara | al mese | 1.000 | (atk = 1, def = 1) |
| PS8 | Gestione della rabbia | al mese | 2.000 | (cart = 15) |
| PS9 | Giornata di team building | a stagione | 20.000 | (clima = 6, morale = 3) |
| PS10 | Cena senza telefoni | al mese | 1.000 | (clima = 1) |
| PS11 | Aiuto alle famiglie trasferite | una volta | 30.000 | (clima = 2, morale = 2) |
| PS12 | Regole sui social | una volta | 1.000 | (clima = 1, fiducia = 1) |
| PS13 | Preparazione ai fischi | al mese | 2.000 | (trasf = 3) |
| PS14 | Dopo una sconfitta pesante | al mese | 1.000 | (ko = 6) |
| PS15 | Dopo tre vittorie | al mese | 1.000 | (serie = 3) |
| PS16 | Obiettivi personali | a stagione | 4.000 | (morale = 3, cresc = 8) |
| PS17 | Sportello per i ragazzi | al mese | 2.000 | att("giov" to 3) |
| PS18 | Questionario sul clima | scheda | - | informazioni |
| PS19 | Mental coach del capitano | al mese | 3.000 | (clima = 1, atk = 1) |
| PS20 | Sala relax | una volta | 50.000 | (rec = 3, morale = 2) |
| FO1 | Muro dei passaggi | una volta | 15.000 | att("pa" to 5) |
| FO2 | Sagome per punizioni | una volta | 8.000 | (pun = 12) |
| FO3 | Macchina spara palloni | una volta | 30.000 | att("gm" to 8) |
| FO4 | Gabbia del controllo | una volta | 40.000 | att("dr" to 4, "qu" to 3) |
| FO5 | Sfida dei tiri | al mese | 1.000 | att("ti" to 5) |
| FO6 | Cross a ripetizione | al mese | 1.000 | (atk = 1, attr = ("pa" to 3)) |
| FO7 | Pallone sospeso | una volta | 6.000 | (ang = 10) |
| FO8 | Uno contro uno | al mese | 1.000 | att("dr" to 5) |
| FO9 | Contrasto pulito | al mese | 1.000 | (cart = 10, attr = ("en" to 4)) |
| FO10 | Piede debole | al mese | 1.000 | att("qu" to 4) |
| FO11 | Rinvii del portiere | al mese | 1.000 | (atk = 1, attr = ("gm" to 3)) |
| FO12 | Uscite alte | al mese | 1.000 | (difp = 8, attr = ("gm" to 3)) |
| FO13 | Rigori a fine seduta | al mese | 0 | (rig = 3, attr = ("ri" to 5)) |
| FO14 | Rimessa lunga | al mese | 1.000 | (atk = 2) |
| FO15 | Partite a campo ridotto | al mese | 1.000 | att("ve" to 4) |
| FO16 | Tocco di prima | al mese | 2.000 | (intesa = 1) |
| FO17 | Lezioni del campione ospite | a stagione | 40.000 | (morale = 7, tifosi = 2) |
| FO18 | Classifica tecnica interna | al mese | 1.000 | (cresc = 8) |
| FO19 | Lavoro extra volontario | scelta al mese | - | o("No"), o("Sì", 0, (cresc = 12, fatica = -4)) |
| FO20 | Video del gesto tecnico | al mese | 1.000 | (cresc = 8) |
| OS1 | Rete in Sud America | al mese | 6.000 | att("sudam" to 8, "brasile" to 8) |
| OS2 | Rete in Africa | al mese | 4.000 | att("africa" to 8) |
| OS3 | Rete nel Nord Europa | al mese | 5.000 | att("europa" to 8) |
| OS4 | Rete nei dilettanti | al mese | 3.000 | (affari = 4) |
| OS5 | Tour dei tornei giovanili | al mese | 4.000 | (vivaio = 1, attr = ("prom" to 8)) |
| OS6 | Lista svincolati | scheda | - | informazioni |
| OS7 | Lista scadenze di contratto | scheda | - | informazioni |
| OS8 | Banca dati a pagamento | al mese | 5.000 | (scout = 12) |
| OS9 | Informatore di zona | al mese | 2.000 | (vivaio = 1) |
| OS10 | Secondo parere sui nomi | al mese | 2.000 | (scout = 8) |
| OS11 | Fondo per i viaggi dal vivo | una volta | 60.000 | (scout = 10) |
| OS12 | Controllo del carattere | al mese | 2.000 | (cart = 6, clima = 1) |
| OS13 | Controllo infortuni passati | al mese | 2.000 | (rischio = 3) |
| OS14 | Lista dei desideri | una volta | 10.000 | (affari = 3) |
| OS15 | Sosia economico di un campione | scheda | - | informazioni |
| OS16 | Club satellite | al mese | 6.000 | att("giov" to 8) |
| OS17 | Fiuto per i ruoli nuovi | al mese | 2.000 | att("qu" to 3) |
| OS18 | Rapporto con gli agenti | al mese | 5.000 | (affari = 6) |
| OS19 | Scheda della prossima estate | scheda | - | informazioni |
| OS20 | Scommessa dell'osservatore | scelta al mese | - | o("No"), o("Prudente", 3.000, (vivaio = 2)), o("Azzardo", 8.000, (vivaio = 4, fiducia = -1)) |
