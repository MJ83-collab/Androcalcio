package it.androcalcio.engine

import it.androcalcio.engine.IdeeStaff.Eff
import it.androcalcio.engine.IdeeStaff.Idea
import it.androcalcio.engine.IdeeStaff.Opzione
import it.androcalcio.engine.IdeeStaff.Ruolo
import it.androcalcio.engine.IdeeStaff.Tipo

/**
 * Le 160 idee nuove (approvate da Marco il 14/12, elenco in idee_staff_nuove.md): 20 per 8 ruoli.
 * Il ruolo viene dal prefisso dell'id. Soldi per uno stadio da 25.000 posti.
 */
object IdeeStaffNuove {
    private fun ruolo(id: String) = when (id.take(2)) {
        "AL" -> Ruolo.ALLENATORE; "VI" -> Ruolo.VICE; "GI" -> Ruolo.GIOVANILI; "PR" -> Ruolo.PREPARATORE
        "AN" -> Ruolo.ANALISTA; "PS" -> Ruolo.PSICOLOGO; "FO" -> Ruolo.FONDAMENTALI; else -> Ruolo.OSSERVATORI
    }
    /** servizio: costo mensile */
    private fun s(id: String, nome: String, descr: String, mese: Long, e: Eff) = Idea(id, ruolo(id), Tipo.SERVIZIO, nome, descr, mese, e)
    /** struttura: una volta per sempre */
    private fun t(id: String, nome: String, descr: String, costo: Long, e: Eff) = Idea(id, ruolo(id), Tipo.STRUTTURA, nome, descr, costo, e)
    /** azione: una a stagione */
    private fun a(id: String, nome: String, descr: String, costo: Long, e: Eff) = Idea(id, ruolo(id), Tipo.AZIONE, nome, descr, costo, e)
    /** scelta: la prima opzione è neutra */
    private fun c(id: String, nome: String, descr: String, vararg o: Opzione) = Idea(id, ruolo(id), Tipo.SCELTA, nome, descr, opzioni = o.toList())
    /** scheda informativa */
    private fun i(id: String, nome: String, descr: String) = Idea(id, ruolo(id), Tipo.INFO, nome, descr)
    private fun o(nome: String, mese: Long = 0, e: Eff = Eff()) = Opzione(nome, mese, e)
    private fun att(vararg p: Pair<String, Int>) = Eff(attr = mapOf(*p))

    val LISTA: List<Idea> = listOf(
        // ---------------- Allenatore ----------------
        c("AL1", "Discorso prima della partita", "Che tono usi nello spogliatoio.", o("Nessuno"),
            o("Calma", 0, Eff(def = 2)), o("Carica", 0, Eff(atk = 2)), o("Sfida", 0, Eff(atk = 4, def = -2))),
        t("AL2", "Capitano scelto dallo spogliatoio", "I compagni votano: il gruppo si unisce.", 1_000, Eff(clima = 3, morale = 2)),
        t("AL3", "Vice capitano e gerarchie", "Ruoli chiari, meno liti.", 1_000, Eff(clima = 2)),
        c("AL4", "Regolamento interno", "Multe per chi sgarra.", o("Nessuno"),
            o("Morbido", 0, Eff(cart = 8)), o("Severo", 0, Eff(cart = 20, clima = -1))),
        s("AL5", "Cena di squadra mensile", "Una sera tutti insieme.", 3_000, Eff(clima = 1, morale = 1)),
        s("AL6", "Allenamento a porte aperte", "I tifosi guardano.", 1_000, Eff(tifosi = 2)),
        c("AL7", "Allenamento a porte chiuse", "Nessuno spia gli schemi, i tifosi ci restano male.", o("No"),
            o("Sì", 0, Eff(atk = 2, def = 2, tifosi = -1))),
        s("AL8", "Turnover programmato", "Riposo a rotazione.", 0, Eff(rischio = 6, fatica = 3)),
        c("AL9", "Fedeltà all'undici", "Giocano quasi sempre gli stessi.", o("No"), o("Sì", 0, Eff(intesa = 1, morale = -1))),
        a("AL10", "Patto salvezza o promozione", "La squadra si dà un obiettivo.", 0, Eff(morale = 6, atk = 1)),
        s("AL11", "Colloqui a quattr'occhi", "Parli con chi è giù.", 0, att("morale" to 35)),
        c("AL12", "Chi arriva tardi", "Come reagisci ai ritardi.", o("Lascia correre"),
            o("Richiamo", 0, Eff(cart = 5)), o("Panchina", 0, Eff(cart = 12, morale = -1))),
        c("AL13", "Premio partita promesso", "Soldi ai giocatori se si impegnano.", o("Nessuno"),
            o("Piccolo", 5_000, Eff(atk = 2)), o("Grande", 15_000, Eff(atk = 4, morale = 1))),
        t("AL14", "Lavagna tattica in spogliatoio", "Tutti vedono i movimenti.", 8_000, Eff(intesa = 1)),
        c("AL15", "Conferenza da duro", "Il club apprezza il carattere.", o("No"), o("Sì", 0, Eff(fiducia = 1, clima = -1))),
        c("AL16", "Conferenza da pompiere", "Spegni le polemiche.", o("No"), o("Sì", 0, Eff(clima = 1, tifosi = -1))),
        a("AL17", "Giornata con le famiglie", "Mogli, figli e genitori al campo.", 10_000, Eff(clima = 4, morale = 3)),
        s("AL18", "Sfida interna con premio", "Chi vince la gara della settimana prende un premio.", 3_000, Eff(forma = 1)),
        i("AL19", "Diario del mister", "Le tue ultime partite."),
        c("AL20", "Silenzio stampa", "Concentrazione massima, tifosi delusi.", o("No"), o("Sì", 0, Eff(def = 3, tifosi = -2))),

        // ---------------- Vice allenatore ----------------
        i("VI1", "Rapporto sullo spogliatoio", "Clima e giocatori più giù."),
        i("VI2", "Semaforo della forma", "Chi far giocare."),
        s("VI3", "Partitella titolari contro riserve", "Ci si conosce giocando.", 1_000, Eff(intesa = 1)),
        s("VI4", "Torello quotidiano", "Passaggi e risate.", 1_000, att("pa" to 4)),
        s("VI5", "Seduta extra per le riserve", "Chi gioca poco resta in forma.", 3_000, att("riserve" to 100)),
        t("VI6", "Tutor per i nuovi arrivati", "Ambientamento più rapido.", 10_000, Eff(intesa = 1, clima = 1)),
        s("VI7", "Corso di lingua per stranieri", "In campo ci si capisce.", 2_000, Eff(intesa = 1)),
        t("VI8", "Mediazione nelle liti", "Il vice fa da paciere.", 15_000, Eff(clima = 3)),
        s("VI9", "Schemi su calci d'angolo", "Blocchi e inserimenti.", 2_000, Eff(ang = 15)),
        s("VI10", "Schemi su punizioni", "Finte e tiri studiati.", 2_000, Eff(pun = 15)),
        s("VI11", "Difesa sulle palle inattive", "Marcature assegnate.", 2_000, Eff(difp = 15)),
        t("VI12", "Lista rigoristi aggiornata", "Si sa sempre chi tira.", 2_000, Eff(rig = 4)),
        i("VI13", "Allarme diffidati", "Chi rischia la squalifica."),
        i("VI14", "Allarme contratti in scadenza", "Chi sta per liberarsi."),
        a("VI15", "Gioco di squadra a sorpresa", "Un pomeriggio diverso.", 5_000, Eff(morale = 5)),
        s("VI16", "Pagelle dell'allenamento", "Voti ogni settimana: si impegnano di più.", 1_000, Eff(cresc = 10)),
        i("VI17", "Gestione dei cambi consigliata", "Chi sostituire per primo."),
        s("VI18", "Riunione dei leader", "I più esperti tengono il gruppo.", 0, Eff(clima = 1)),
        c("VI19", "Video dei nostri errori", "Meno errori, ma brucia.", o("No"),
            o("Sì", 0, Eff(def = 3, morale = -1))),
        c("VI20", "Il vice in conferenza", "Meno pressione sul mister.", o("No"), o("Sì", 0, Eff(morale = 1, fiducia = -1))),

        // ---------------- Responsabile giovanili ----------------
        a("GI1", "Provini aperti", "Chiunque può provare: la prossima leva è migliore.", 20_000, Eff(vivaio = 2, tifosi = 1)),
        a("GI2", "Torneo giovanile di casa", "La città viene a vedere.", 15_000, Eff(pop = 3, tifosi = 2)),
        t("GI3", "Convitto per i ragazzi", "Vivono vicino al campo.", 300_000, Eff(attr = mapOf("giov" to 6))),
        s("GI4", "Borsa di studio", "Il club aiuta chi studia.", 3_000, Eff(fiducia = 1, tifosi = 1)),
        c("GI5", "Controllo dei voti a scuola", "Chi va male a scuola non gioca.", o("No"),
            o("Sì", 1_000, Eff(cart = 8, fiducia = 1))),
        s("GI6", "Allenamento con la prima squadra", "I ragazzi imparano dai grandi.", 2_000, Eff(cresc = 12, attr = mapOf("giov" to 3))),
        s("GI7", "Primavera contro titolari", "Un test vero a settimana.", 2_000, Eff(forma = 1)),
        s("GI8", "Mentore veterano", "Un anziano segue i ragazzi.", 4_000, Eff(cresc = 15)),
        t("GI9", "Campo dedicato ai giovani", "Un prato tutto loro.", 250_000, Eff(cresc = 10, attr = mapOf("giov" to 4))),
        s("GI10", "Pulmino del vivaio", "Arrivano ragazzi anche da lontano.", 3_000, Eff(vivaio = 2)),
        s("GI11", "Scuola portieri", "Un corso solo per loro.", 4_000, att("giovP" to 15, "gm" to 3)),
        s("GI12", "Scuola attaccanti", "Tiri su tiri.", 4_000, att("giovA" to 15, "fi" to 3)),
        a("GI13", "Tournée all'estero", "Si cresce giocando contro altri.", 80_000, Eff(attr = mapOf("giov" to 40), pop = 1)),
        a("GI14", "Giornata dei genitori", "Le famiglie allo stadio.", 5_000, Eff(tifosi = 3)),
        t("GI15", "Carta del vivaio", "Regole scritte e firmate.", 2_000, Eff(cart = 6)),
        s("GI16", "Cuoco per i ragazzi", "Si mangia bene, ci si fa meno male.", 4_000, Eff(rischio = 4)),
        s("GI17", "Osservatore di quartiere", "Talenti della zona.", 3_000, Eff(vivaio = 2)),
        a("GI18", "Festa di fine anno", "Si festeggia il vivaio.", 12_000, Eff(pop = 3, clima = 1)),
        a("GI19", "Premio al miglior giovane", "Una targa davanti a tutti.", 3_000, Eff(morale = 3, tifosi = 1)),
        i("GI20", "Scheda promesse", "Come cresce ognuno."),

        // ---------------- Preparatore ----------------
        a("PR1", "Ritiro in montagna", "Aria buona e tanta corsa.", 120_000, Eff(forma = 8, attr = mapOf("re" to 30))),
        a("PR2", "Ritiro al mare", "Si lavora e si sta insieme.", 100_000, Eff(forma = 4, clima = 4, morale = 4)),
        t("PR3", "Palestra di forza", "Muscoli più resistenti.", 150_000, Eff(rischio = 6)),
        c("PR4", "Corsa a ripetute", "Più fiato, più rischio.", o("No"), o("Sì", 1_000, Eff(fatica = 8, rischio = -5, attr = mapOf("re" to 4)))),
        s("PR5", "Yoga e allungamento", "Si recupera prima.", 2_000, Eff(rec = 5, rischio = 2)),
        t("PR6", "Piscina di scarico", "Recupero in acqua.", 180_000, Eff(rec = 7, fatica = 2)),
        t("PR7", "Gilet GPS", "Carichi misurati per tutti.", 60_000, Eff(rischio = 5)),
        s("PR8", "Dieta su misura", "Ognuno ha il suo piano.", 4_000, Eff(fatica = 4, forma = 1)),
        s("PR9", "Cuoco al centro sportivo", "Pasti giusti dopo il campo.", 5_000, Eff(rec = 5, fatica = 2)),
        s("PR10", "Controllo del sonno", "Chi dorme bene recupera.", 2_000, Eff(rec = 4)),
        s("PR11", "Riscaldamento prolungato", "Si entra pronti.", 0, Eff(rischio = 5)),
        s("PR12", "Defaticamento dopo gara", "Dieci minuti che valgono.", 1_000, Eff(fatica = 3)),
        t("PR13", "Camera fredda", "Recupero rapidissimo, costa caro.", 350_000, Eff(rec = 12, fatica = 4)),
        i("PR14", "Test fisici mensili", "Velocità, resistenza e condizione."),
        a("PR15", "Programma per le vacanze", "Nessuno torna appesantito.", 8_000, Eff(forma = 6, rischio = 2)),
        c("PR16", "Doppia seduta", "Più lavoro, più stanchezza.", o("No"), o("Sì", 2_000, Eff(forma = 2, fatica = -6, morale = -1))),
        a("PR17", "Settimana di scarico", "Tutti al massimo dopo.", 2_000, Eff(forma = 4, morale = 4)),
        s("PR18", "Allenamento sulla sabbia", "Gambe potenti.", 2_000, att("ve" to 4)),
        a("PR19", "Preparazione invernale al caldo", "Una settimana al sole a gennaio.", 90_000, Eff(forma = 7, clima = 2)),
        s("PR20", "Piano per gli over 32", "I vecchi durano di più.", 3_000, Eff(anziani = 12)),

        // ---------------- Analista video ----------------
        t("AN1", "Drone sugli allenamenti", "Le distanze viste dall'alto.", 40_000, Eff(intesa = 1)),
        t("AN2", "Telecamera tattica allo stadio", "Report più precisi.", 80_000, Eff(analisi = 6)),
        s("AN3", "Dossier sul portiere avversario", "Dove si butta.", 2_000, Eff(rig = 4, pun = 6)),
        s("AN4", "Dossier sui rigoristi", "Dove calciano.", 2_000, Eff(par = 15)),
        i("AN5", "Punti deboli sulle fasce", "Chi soffre nel prossimo avversario."),
        s("AN6", "Punti deboli sui corner", "Dove colpirli.", 1_000, Eff(ang = 12)),
        s("AN7", "Studio dell'arbitro", "Si sa cosa non tollera.", 1_000, Eff(cart = 10)),
        s("AN8", "Clip personali", "Ognuno rivede le sue giocate.", 3_000, Eff(cresc = 10)),
        t("AN9", "Sala video", "Lezioni di gruppo.", 100_000, Eff(intesa = 1, def = 1)),
        s("AN10", "Programma statistico", "Numeri affidabili.", 4_000, Eff(analisi = 8)),
        i("AN11", "Mappa dei tiri", "Da dove tiri nelle ultime partite."),
        i("AN12", "Mappa dei palloni persi", "Dove si fermano le tue azioni."),
        s("AN13", "Analisi all'intervallo", "Correzioni per la ripresa.", 2_000, Eff(ripresa = 3)),
        s("AN14", "Secondo analista", "Due teste sono meglio.", 7_000, Eff(analisi = 10)),
        i("AN15", "Archivio dei precedenti", "Le sfide col prossimo avversario."),
        a("AN16", "Video motivazionale", "Musica alta e lacrime.", 3_000, Eff(morale = 6)),
        i("AN17", "Formazione avversaria prevista", "Il loro probabile undici."),
        i("AN18", "Studio dei loro cambi", "Chi hanno in panchina."),
        s("AN19", "Confronto prima e dopo", "Si vedono i progressi.", 2_000, Eff(cresc = 8)),
        s("AN20", "Video dei gol per i social", "I tifosi condividono.", 2_000, Eff(tifosi = 1, pop = 1)),

        // ---------------- Psicologo ----------------
        s("PS1", "Colloqui individuali", "Si parla uno a uno.", 2_000, att("morale" to 30)),
        s("PS2", "Sedute di gruppo", "Si dicono le cose in faccia.", 2_000, Eff(clima = 1)),
        s("PS3", "Ansia da rigore", "Respiro e freddezza dal dischetto.", 2_000, Eff(rig = 5)),
        s("PS4", "Sostegno agli infortunati", "Si rientra più sereni.", 2_000, Eff(rec = 5)),
        s("PS5", "Sostegno a chi sta in panchina", "Meno musi lunghi.", 2_000, att("panca" to 50)),
        s("PS6", "Esercizi di concentrazione", "Meno distrazioni dietro.", 1_000, Eff(def = 2)),
        s("PS7", "Respirazione prima della gara", "Calma sotto porta.", 1_000, Eff(atk = 1, def = 1)),
        s("PS8", "Gestione della rabbia", "Meno cartellini.", 2_000, Eff(cart = 15)),
        a("PS9", "Giornata di team building", "Zattere, corde e risate.", 20_000, Eff(clima = 6, morale = 3)),
        s("PS10", "Cena senza telefoni", "Si parla davvero.", 1_000, Eff(clima = 1)),
        t("PS11", "Aiuto alle famiglie trasferite", "Casa e scuola trovate in fretta.", 30_000, Eff(clima = 2, morale = 2)),
        t("PS12", "Regole sui social", "Meno polemiche.", 1_000, Eff(clima = 1, fiducia = 1)),
        s("PS13", "Preparazione ai fischi", "In trasferta non si trema.", 2_000, Eff(trasf = 3)),
        s("PS14", "Dopo una sconfitta pesante", "Si riparte subito.", 1_000, Eff(ko = 6)),
        s("PS15", "Dopo tre vittorie", "Piedi per terra e si continua.", 1_000, Eff(serie = 3)),
        a("PS16", "Obiettivi personali", "Ognuno ha il suo traguardo.", 4_000, Eff(morale = 3, cresc = 8)),
        s("PS17", "Sportello per i ragazzi", "Il vivaio vive sereno.", 2_000, att("giov" to 3)),
        i("PS18", "Questionario sul clima", "Cosa pensa lo spogliatoio."),
        s("PS19", "Mental coach del capitano", "Un capitano più forte aiuta tutti.", 3_000, Eff(clima = 1, atk = 1)),
        t("PS20", "Sala relax", "Poltrone e silenzio.", 50_000, Eff(rec = 3, morale = 2)),

        // ---------------- Allenatori dei fondamentali ----------------
        t("FO1", "Muro dei passaggi", "Rimbalzo infinito.", 15_000, att("pa" to 5)),
        t("FO2", "Sagome per punizioni", "La barriera finta.", 8_000, Eff(pun = 12)),
        t("FO3", "Macchina spara palloni", "I portieri non riposano.", 30_000, att("gm" to 8)),
        t("FO4", "Gabbia del controllo", "Stop e tocco in poco spazio.", 40_000, att("dr" to 4, "qu" to 3)),
        s("FO5", "Sfida dei tiri", "Chi segna di più vince.", 1_000, att("ti" to 5)),
        s("FO6", "Cross a ripetizione", "Cross fino al buio.", 1_000, Eff(atk = 1, attr = mapOf("pa" to 3))),
        t("FO7", "Pallone sospeso", "Si allena il colpo di testa.", 6_000, Eff(ang = 10)),
        s("FO8", "Uno contro uno", "Saltare l'uomo.", 1_000, att("dr" to 5)),
        s("FO9", "Contrasto pulito", "Si ruba palla senza fallo.", 1_000, Eff(cart = 10, attr = mapOf("en" to 4))),
        s("FO10", "Piede debole", "Si usano tutti e due.", 1_000, att("qu" to 4)),
        s("FO11", "Rinvii del portiere", "Si riparte da dietro.", 1_000, Eff(atk = 1, attr = mapOf("gm" to 3))),
        s("FO12", "Uscite alte", "La palla è del portiere.", 1_000, Eff(difp = 8, attr = mapOf("gm" to 3))),
        s("FO13", "Rigori a fine seduta", "Si tira con le gambe stanche.", 0, Eff(rig = 3, attr = mapOf("ri" to 5))),
        s("FO14", "Rimessa lunga", "Un'arma in più.", 1_000, Eff(atk = 2)),
        s("FO15", "Partite a campo ridotto", "Gambe e testa veloci.", 1_000, att("ve" to 4)),
        s("FO16", "Tocco di prima", "Ci si trova a occhi chiusi.", 2_000, Eff(intesa = 1)),
        a("FO17", "Lezioni del campione ospite", "Un mito al campo.", 40_000, Eff(morale = 7, tifosi = 2)),
        s("FO18", "Classifica tecnica interna", "Nessuno vuole essere ultimo.", 1_000, Eff(cresc = 8)),
        c("FO19", "Lavoro extra volontario", "Più crescita, più stanchezza.", o("No"), o("Sì", 0, Eff(cresc = 12, fatica = -4))),
        s("FO20", "Video del gesto tecnico", "Si copia dai migliori.", 1_000, Eff(cresc = 8)),

        // ---------------- Osservatori ----------------
        s("OS1", "Rete in Sud America", "Missioni migliori in Sud America.", 6_000, att("sudam" to 8, "brasile" to 8)),
        s("OS2", "Rete in Africa", "Missioni migliori in Africa.", 4_000, att("africa" to 8)),
        s("OS3", "Rete nel Nord Europa", "Missioni migliori in Europa.", 5_000, att("europa" to 8)),
        s("OS4", "Rete nei dilettanti", "Affari a poco.", 3_000, Eff(affari = 4)),
        s("OS5", "Tour dei tornei giovanili", "Promesse più forti dalle missioni.", 4_000, Eff(vivaio = 1, attr = mapOf("prom" to 8))),
        i("OS6", "Lista svincolati", "Le occasioni senza cartellino."),
        i("OS7", "Lista scadenze di contratto", "Chi si libera presto."),
        s("OS8", "Banca dati a pagamento", "Schede più precise.", 5_000, Eff(scout = 12)),
        s("OS9", "Informatore di zona", "Talenti locali.", 2_000, Eff(vivaio = 1)),
        s("OS10", "Secondo parere sui nomi", "Meno bidoni.", 2_000, Eff(scout = 8)),
        t("OS11", "Fondo per i viaggi dal vivo", "Si guarda di persona.", 60_000, Eff(scout = 10)),
        s("OS12", "Controllo del carattere", "Meno teste calde.", 2_000, Eff(cart = 6, clima = 1)),
        s("OS13", "Controllo infortuni passati", "Meno rischi.", 2_000, Eff(rischio = 3)),
        t("OS14", "Lista dei desideri", "Si arriva prima degli altri.", 10_000, Eff(affari = 3)),
        i("OS15", "Sosia economico di un campione", "Stile simile, prezzo basso."),
        s("OS16", "Club satellite", "I ragazzi giocano in prestito.", 6_000, att("giov" to 8)),
        s("OS17", "Fiuto per i ruoli nuovi", "Si scoprono doti nascoste.", 2_000, att("qu" to 3)),
        s("OS18", "Rapporto con gli agenti", "Trattative migliori.", 5_000, Eff(affari = 6)),
        i("OS19", "Scheda della prossima estate", "I reparti da rinforzare."),
        c("OS20", "Scommessa dell'osservatore", "Si punta su ragazzi sconosciuti.", o("No"),
            o("Prudente", 3_000, Eff(vivaio = 2)), o("Azzardo", 8_000, Eff(vivaio = 4, fiducia = -1)))
    )
}
