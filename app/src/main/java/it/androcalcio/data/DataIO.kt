package it.androcalcio.data

import it.androcalcio.engine.Attr
import it.androcalcio.engine.Mente
import it.androcalcio.engine.Intesa
import it.androcalcio.engine.Proprieta
import it.androcalcio.engine.RuoliExtra
import it.androcalcio.engine.Staffing
import it.androcalcio.engine.Stile
import kotlin.random.Random
import org.json.JSONArray
import org.json.JSONObject

/** Esportazione/importazione dei dati modificabili (squadre e rose) in JSON. */
object DataIO {
    private const val FORMAT = "androcalcio-dati"
    private const val FORMAT_EDITOR = "androcalcio-editor"

    /** Chiavi di stato semplici (senza id di giocatori/squadre) che fanno parte della carriera. */
    /** Carriera dell'allenatore e del club: sopravvivono a "Nuovo campionato" (fama, titoli, storia, stadio, allenamento). */
    val CHIAVI_CARRIERA = listOf("reputazione", "achievement", "c_stagioni", "c_titoli", "c_coppe", "c_prom", "c_vittorie",
        "c_gol", "c_derby", "storia_rec", "storia_hall", "migliorie_fatte", "migliorie_cantieri", "liv_allenamento", "liv_vivaio", "carriera_all", "undici_storico")
    val CHIAVI_STATO = listOf("icone", "biagio_amicizia", "biagio_visti", "biagio_ultimo", "spot_scelte", "carriera_all", "undici_storico", "incarico_inizio", "candidature", "fiducia", "tifosi", "reputazione", "clima", "liv_allenamento", "liv_vivaio",
        "stipendio_allenatore", "esonero", "sponsor",
        "migliorie_fatte", "migliorie_cantieri", "psicologo", "marketing", "prezzi", "obiettivo", "obiettivo_s", "obiettivo_pos",
        "prestiti", "achievement", "avanzate", "giornale", "premi", "conf_g", "giornata_mercato",
        "c_stagioni", "c_titoli", "c_coppe", "c_prom", "c_vittorie", "c_gol", "c_derby", "c_obiettivi", "c_giovani",
        "c_colloqui", "c_conferenze", "c_prestiti", "c_partite", "apparizioni", "avatar",
        "scontri", "storia_rec", "storia_hall", "ffp_perdite", "ffp_blocco", "auto_ultimo", "mutui", "rate_mercato", "capitano", "preferiti", "allen_ind", "allen_fond", "cartelloni", "tratti",
        "proprietario", "salvataggi", "cartellini", "rivendite", "crediti_mercato", "plusvalenze", "nuovo_stadio", "prato", "prato_cura",
        "minuti", "minuti_partite", "voti", "storia_inf", "formazioni_salvate", "vicecapitano", "premio_partita", "fedelta", "sfide_offerte", "sfide_serie", "sfida",
        "inf_giorni", "tv_contratti", "tv_offerte", "tv_chiusura", "popolarita", "stadio_nome", "stadio_colore", "maglie", "maglie_stagione", "maglie_novita", "maglie_proposte", "maglie_prezzo",
        // idee dello staff (giardiniere, fisioterapisti, marketing)
        "ini_servizi", "ini_strutture", "ini_scelte", "ini_azioni", "ini_eventi", "ini_report", "ini_skill", "ini_mappa", "ini_serie", "ini_visti",
        // C5: imprevisti (effetti in sospeso, già visti, ultimo giorno)
        "imp_sospesi", "imp_visti", "imp_ultimo",
        // Lavoro 5: mercato mondiale (lista vendite e offerte ricevute)
        "mm_lista", "mm_offerte",
        // 16/12: studio grafico delle maglie e memoria dei trofei
        "maglie_studio", "trofei_memoria",
        // 24/12: memoria degli ex (engine/ExInCampo)
        "ex_rosa",
        // 26/12: gemellaggi fra tifoserie
        "gemellaggi", "gemellaggi_no",
        // 27/12: abilita' gia' sulla scala nuova (engine/Scala); idee dello staff gia' provate
        it.androcalcio.engine.Scala.CHIAVE, "ini_provate")

    /** Stato che appartiene ai dati dell'editor (non alla carriera). */
    private val CHIAVI_DATI = listOf("avatar", "maglie", "tratti", "mente", "stadio_nome", "stadio_colore",
        it.androcalcio.engine.Scala.CHIAVE, "inf_giorni")   // dice che gli infortuni sono già in giorni: senza, verrebbero moltiplicati di nuovo

    /** Toglie da un file completo tutto ciò che è carriera: restano squadre, giocatori, staff e modifiche dell'editor. */
    fun soloDati(text: String): String {
        val j = JSONObject(text)
        listOf("statistiche", "clausole", "convocazioni", "rosaNazionale", "nazionaleStats", "tiri", "missioni", "nazioneAllenata").forEach { j.remove(it) }
        val vecchio = j.optJSONObject("stato")
        val nuovo = JSONObject()
        CHIAVI_DATI.forEach { k -> if (vecchio != null && vecchio.has(k)) nuovo.put(k, vecchio.getString(k)) }
        return j.put("stato", nuovo).toString()
    }

    suspend fun wipe(dao: AndrocalcioDao) {
        dao.clearMatches(); dao.clearYouths(); dao.clearReports()
        dao.clearStaff(); dao.clearGoals(); dao.clearStats(); dao.clearClausole(); dao.clearMissions(); dao.clearConvocazioni(); dao.clearNazionaleStats(); dao.clearRosaNazionale(); dao.clearPlayers(); dao.clearTeams(); dao.clearMovimenti(); dao.clearStato(); it.androcalcio.engine.Market.formaMedia.clear(); it.androcalcio.engine.Market.formaVoti.clear(); dao.clearAlbo()
        // le scelte tenute in memoria appartengono alla carriera cancellata
        it.androcalcio.engine.Tratti.decode(null); it.androcalcio.engine.Training.individuali = emptyMap()
        it.androcalcio.engine.Fondamentali.attivi = emptyMap()
    }

    /**
     * Database per l'editor: tutte le serie (nazione, campionato, squadre), tutte le squadre con staff e giocatori,
     * compresi parametri, mentalità e ruoli extra. Non sostituisce il salvataggio: è un file a parte da modificare.
     */
    suspend fun exportEditor(dao: AndrocalcioDao): String {
        val mente = Mente.decode(dao.stato(Mente.KEY))
        val teams = dao.allTeams()
        val players = dao.allPlayersRaw().groupBy { it.teamId }
        val staff = dao.allStaff().groupBy { it.teamId }
        val serie = JSONArray()
        teams.groupBy { it.nazione to it.campionato }.toSortedMap(compareBy<Pair<String, String>>({ it.first }, { it.second })).forEach { (chiave, lista) ->
            serie.put(JSONObject().put("nazione", chiave.first).put("campionato", chiave.second)
                .put("squadre", JSONArray(lista.sortedBy { it.name }.map { it.name })))
        }
        val squadre = JSONArray()
        teams.sortedBy { it.name }.forEach { t ->
            val ga = JSONArray()
            (players[t.id] ?: emptyList()).sortedBy { it.name }.forEach { p ->
                val v = Mente.valori(p, mente)
                val mj = JSONObject()
                Mente.Attr.values().forEach { a -> mj.put(a.sigla, v[a.ordinal]) }
                val extra = RuoliExtra.lista(p.ruoliExtra)
                ga.put(JSONObject()
                    .put("id", p.id).put("name", p.name).put("role", p.role).put("pos", p.pos)
                    .put("age", p.age).put("overall", p.overall).put("potential", p.potential)
                    .put("morale", p.morale).put("salary", p.salary).put("contract", p.contract)
                    .put("nationality", p.nationality).put("foot", p.foot).put("numero", p.numero)
                    .put("condition", p.condition).put("injuredRounds", p.injuredRounds)
                    .put("ve", p.ve).put("re", p.re).put("ag", p.ag).put("qu", p.qu).put("fo", p.fo)
                    .put("gm", p.gm).put("en", p.en).put("pa", p.pa).put("dr", p.dr).put("fi", p.fi)
                    .put("ti", p.ti).put("ri", p.ri)
                    .put("sec2", p.sec2).put("aff2", p.aff2).put("sec3", p.sec3).put("aff3", p.aff3)
                    .put("sec4", p.sec4).put("aff4", p.aff4)
                    .put("ruoliExtra", JSONArray(extra)).put("mentalita", mj)
                    .put("infortunio", p.infortunio).put("altezzaAdulta", p.altezzaAdulta).put("pesoDelta", p.pesoDelta))
            }
            val sa = JSONArray()
            (staff[t.id] ?: emptyList()).sortedBy { it.role }.forEach { st ->
                sa.put(JSONObject().put("id", st.id).put("role", st.role).put("name", st.name).put("skill", st.skill)
                    .put("salary", st.salary).put("contract", st.contract).put("stile", st.stile).put("specialita", st.specialita))
            }
            squadre.put(JSONObject()
                .put("id", t.id).put("name", t.name).put("shortName", t.shortName)
                .put("nazione", t.nazione).put("campionato", t.campionato)
                .put("colorPrimary", t.colorPrimary).put("colorSecondary", t.colorSecondary)
                .put("budget", t.budget).put("wageBudget", t.wageBudget).put("stadiumCapacity", t.stadiumCapacity)
                .put("ticketPrice", t.ticketPrice).put("sponsor", t.sponsor)
                .put("youthCoachSkill", t.youthCoachSkill).put("scoutSkill", t.scoutSkill)
                .put("giocatori", ga).put("staff", sa))
        }
        return JSONObject().put("formato", FORMAT_EDITOR).put("scala", 15).put("versione", 1)
            .put("serie", serie).put("squadre", squadre).toString(1)
    }

    suspend fun export(dao: AndrocalcioDao): String {
        val players = dao.allPlayersRaw().groupBy { it.teamId }
        val staff = dao.allStaff().groupBy { it.teamId }
        val arr = JSONArray()
        dao.allTeams().forEach { t ->
            val ga = JSONArray()
            (players[t.id] ?: emptyList()).forEach { p ->
                ga.put(JSONObject()
                    .put("id", p.id).put("name", p.name).put("role", p.role).put("age", p.age)
                    .put("overall", p.overall).put("morale", p.morale)
                    .put("salary", p.salary).put("nationality", p.nationality)
                    .put("potential", p.potential).put("contract", p.contract)
                    .put("ve", p.ve).put("re", p.re).put("ag", p.ag).put("qu", p.qu).put("fo", p.fo)
                    .put("gm", p.gm).put("en", p.en).put("pa", p.pa).put("dr", p.dr).put("fi", p.fi)
                    .put("ti", p.ti).put("ri", p.ri).put("foot", p.foot).put("pos", p.pos)
                    .put("ruoloPartita", p.ruoloPartita).put("compito", p.compito).put("sec2", p.sec2).put("aff2", p.aff2)
                    .put("sec3", p.sec3).put("aff3", p.aff3).put("sec4", p.sec4).put("aff4", p.aff4).put("numero", p.numero)
                    .put("ruoliExtra", JSONArray(RuoliExtra.lista(p.ruoliExtra)))
                    .put("tutorId", p.tutorId).put("tutorRuolo", p.tutorRuolo).put("tutorPartite", p.tutorPartite)
                    .put("injuredRounds", p.injuredRounds).put("infortunio", p.infortunio)
                    .put("altezzaAdulta", p.altezzaAdulta).put("pesoDelta", p.pesoDelta))
            }
            val sa = JSONArray()
            (staff[t.id] ?: emptyList()).forEach { s ->
                sa.put(JSONObject()
                    .put("id", s.id).put("role", s.role).put("specialita", s.specialita).put("name", s.name).put("skill", s.skill).put("stile", s.stile)
                    .put("salary", s.salary).put("contract", s.contract))
            }
            arr.put(JSONObject()
                .put("id", t.id).put("name", t.name).put("shortName", t.shortName)
                .put("colorPrimary", t.colorPrimary).put("colorSecondary", t.colorSecondary)
                .put("budget", t.budget).put("stadiumCapacity", t.stadiumCapacity)
                .put("ticketPrice", t.ticketPrice).put("sponsor", t.sponsor)
                .put("nazione", t.nazione).put("campionato", t.campionato)
                .put("youthCoachSkill", t.youthCoachSkill).put("scoutSkill", t.scoutSkill)
                .put("youthClaimed", t.youthClaimed).put("wageBudget", t.wageBudget).put("giocatori", ga).put("staff", sa))
        }
        val statJ = JSONArray()
        dao.allStats().forEach { st ->
            statJ.put(JSONObject().put("season", st.season).put("playerId", st.playerId).put("teamId", st.teamId)
                .put("presenze", st.presenze).put("gol", st.gol))
        }
        val clJ = JSONArray()
        dao.clausoleOnce().forEach { c ->
            clJ.put(JSONObject().put("playerId", c.playerId).put("teamId", c.teamId).put("bonusPresenze", c.bonusPresenze)
                .put("bonusGol", c.bonusGol).put("bonusCampionato", c.bonusCampionato).put("bonusCoppa", c.bonusCoppa))
        }
        val miJ = JSONArray()
        dao.missionsOnce().forEach { m ->
            miJ.put(JSONObject().put("teamId", m.teamId).put("staffId", m.staffId).put("area", m.area).put("giornate", m.giornate))
        }
        val nzJ = JSONArray()
        dao.allNazionaleStats().forEach { n ->
            nzJ.put(JSONObject().put("season", n.season).put("playerId", n.playerId).put("nazione", n.nazione)
                .put("presenze", n.presenze).put("gol", n.gol))
        }
        val cvJ = JSONArray()
        dao.allConvocazioni().forEach { c ->
            cvJ.put(JSONObject().put("season", c.season).put("competizione", c.competizione).put("round", c.round)
                .put("playerId", c.playerId).put("nazione", c.nazione).put("risultato", c.risultato))
        }
        val tiriJ = JSONArray()
        dao.allTeams().forEach { t ->
            val chiavi = listOf("rig_", "pun_", "ang_", "cap_").associateWith { dao.stato(it + t.id) }
            if (chiavi.values.any { !it.isNullOrEmpty() }) tiriJ.put(JSONObject().put("teamId", t.id)
                .put("rig", chiavi["rig_"].orEmpty()).put("pun", chiavi["pun_"].orEmpty())
                .put("ang", chiavi["ang_"].orEmpty()).put("cap", chiavi["cap_"].orEmpty()))
        }
        // Intesa di coppia: una chiave per squadra (gli id si rimappano all'import)
        val intJ = JSONArray()
        dao.allTeams().forEach { t ->
            dao.stato(Intesa.chiave(t.id))?.takeIf { it.isNotEmpty() }?.let { intJ.put(JSONObject().put("teamId", t.id).put("dati", it)) }
        }
        // Proprietà della società: una chiave per squadra (gli id delle squadre si rimappano all'import)
        val propJ = JSONArray()
        dao.allTeams().forEach { t ->
            dao.stato(Proprieta.chiave(t.id))?.takeIf { it.isNotEmpty() }?.let { propJ.put(JSONObject().put("teamId", t.id).put("dati", it)) }
        }
        val rnJ = JSONArray()
        dao.rosaNazionale().forEach { r -> rnJ.put(JSONObject().put("playerId", r.playerId).put("nazione", r.nazione)) }
        val stJ = JSONObject()
        CHIAVI_STATO.forEach { k -> dao.stato(k)?.let { stJ.put(k, it) } }
        return JSONObject().put("formato", FORMAT).put("versione", 3).put("stato", stJ).put("convocazioni", cvJ).put("nazionaleStats", nzJ)
            .put("rosaNazionale", rnJ).put("nazioneAllenata", dao.stato("nazione_allenata").orEmpty()).put("tiri", tiriJ).put("intesa", intJ).put("proprieta", propJ)
            .put("squadre", arr).put("statistiche", statJ).put("clausole", clJ).put("missioni", miJ).toString(1)
    }

    /** Valida tutto prima di toccare il database; in caso di errore non cambia nulla. */
    private fun squadraDa(o: JSONObject, old: Team?): Team = Team(
        id = old?.id ?: 0L,
        name = o.optString("name", old?.name ?: "Squadra"),
        shortName = o.optString("shortName", old?.shortName ?: "SQ"),
        colorPrimary = o.optLong("colorPrimary", old?.colorPrimary ?: 0xFF1E88E5L),
        colorSecondary = o.optLong("colorSecondary", old?.colorSecondary ?: 0xFFFFFFFFL),
        budget = o.optLong("budget", old?.budget ?: 0L),
        stadiumCapacity = o.optInt("stadiumCapacity", old?.stadiumCapacity ?: 10000),
        ticketPrice = o.optInt("ticketPrice", old?.ticketPrice ?: 20),
        sponsor = o.optString("sponsor", old?.sponsor ?: ""),
        nazione = o.optString("nazione", old?.nazione ?: ""),
        campionato = o.optString("campionato", old?.campionato ?: ""),
        youthCoachSkill = o.optInt("youthCoachSkill", old?.youthCoachSkill ?: 55),
        scoutSkill = o.optInt("scoutSkill", old?.scoutSkill ?: 55),
        youthClaimed = o.optString("youthClaimed", old?.youthClaimed ?: ""),
        wageBudget = o.optLong("wageBudget", old?.wageBudget ?: 0L)
    )

    /** Un giocatore scritto con la scala vecchia (engine/Scala): si abbassano solo i valori presenti nel file. */
    private fun allaScalaNuova(g: JSONObject) {
        val S = it.androcalcio.engine.Scala
        if (S.intoccabile(g.optString("name"))) return
        for (k in listOf("overall", "potential", "ve", "re", "ag", "qu", "en", "pa", "dr", "fi", "ti", "ri") + (if (g.optString("role") == "P") listOf("gm") else emptyList()))
            if (g.has(k)) g.put(k, (g.getInt(k) - S.PUNTI).coerceAtLeast(10))
    }

    private fun giocatoreDa(o: JSONObject, teamId: Long, old: Player?): Player = Player(
        id = old?.id ?: 0L, teamId = teamId,
        name = o.optString("name", old?.name ?: "Giocatore"),
        role = o.optString("role", old?.role ?: "C"),
        age = o.optInt("age", old?.age ?: 24),
        overall = o.optInt("overall", old?.overall ?: 50),
        morale = o.optInt("morale", old?.morale ?: 60),
        salary = o.optLong("salary", old?.salary ?: 100000L),
        nationality = o.optString("nationality", old?.nationality ?: "IT"),
        potential = o.optInt("potential", old?.potential ?: 60),
        contract = o.optInt("contract", old?.contract ?: 3),
        injuredRounds = o.optInt("injuredRounds", old?.injuredRounds ?: 0),
        ve = o.optInt("ve", old?.ve ?: 50), re = o.optInt("re", old?.re ?: 50),
        ag = o.optInt("ag", old?.ag ?: 50), qu = o.optInt("qu", old?.qu ?: 50),
        fo = o.optInt("fo", old?.fo ?: 80), gm = o.optInt("gm", old?.gm ?: 20),
        en = o.optInt("en", old?.en ?: 50), pa = o.optInt("pa", old?.pa ?: 50),
        dr = o.optInt("dr", old?.dr ?: 50), fi = o.optInt("fi", old?.fi ?: 50),
        ti = o.optInt("ti", old?.ti ?: 50), ri = o.optInt("ri", old?.ri ?: 50),
        foot = o.optString("foot", old?.foot ?: "D"),
        pos = o.optString("pos", old?.pos ?: ""),
        starter = old?.starter ?: false,
        condition = o.optInt("condition", old?.condition ?: 100),
        ruoloPartita = old?.ruoloPartita ?: "",
        compito = old?.compito ?: "",
        sec2 = o.optString("sec2", old?.sec2 ?: ""), aff2 = o.optInt("aff2", old?.aff2 ?: 0),
        sec3 = o.optString("sec3", old?.sec3 ?: ""), aff3 = o.optInt("aff3", old?.aff3 ?: 0),
        sec4 = o.optString("sec4", old?.sec4 ?: ""), aff4 = o.optInt("aff4", old?.aff4 ?: 0),
        numero = o.optInt("numero", old?.numero ?: 0),
        ruoliExtra = ruoliExtraDa(o, old?.ruoliExtra ?: ""),
        // il tutor non sta nel file dell'editor: resta quello che c'era
        tutorId = old?.tutorId ?: 0L, tutorRuolo = old?.tutorRuolo ?: "", tutorPartite = old?.tutorPartite ?: 0,
        // fisico (v27): assente nei file vecchi = resta quello che c'era
        altezzaAdulta = o.optInt("altezzaAdulta", old?.altezzaAdulta ?: 0),
        pesoDelta = o.optInt("pesoDelta", old?.pesoDelta ?: 0),
        infortunio = o.optString("infortunio", old?.infortunio ?: "")
    )

    /** "ruoliExtra" del file: lista di "TS=80" (o solo "TS", vecchi file: affinità di base). Assente = resta [vecchio]. */
    private fun ruoliExtraDa(o: JSONObject, vecchio: String): String {
        val ra = o.optJSONArray("ruoliExtra") ?: return vecchio
        return RuoliExtra.encode(RuoliExtra.decode((0 until ra.length()).joinToString(";") { ra.optString(it) }))
    }

    private fun staffDa(o: JSONObject, teamId: Long, old: Staff?): Staff = Staff(
        id = old?.id ?: 0L, teamId = teamId,
        role = o.optString("role", old?.role ?: "PRE"),
        name = o.optString("name", old?.name ?: "Staff"),
        skill = o.optInt("skill", old?.skill ?: 50),
        salary = o.optLong("salary", old?.salary ?: 0L),
        contract = o.optInt("contract", old?.contract ?: 3),
        stile = o.optString("stile", old?.stile ?: "DIFESA"),
        specialita = o.optString("specialita", old?.specialita ?: "")
    )

    /**
     * Importa il file dell'editor. Squadre, giocatori e staff con lo stesso id vengono aggiornati;
     * quelli nuovi vengono creati. Ciò che non è nel file resta invariato: non cancello nulla.
     * La mentalità va nello stato; i ruoli extra nella colonna del giocatore (v25). Le serie non si importano: sono ricavate dalle squadre.
     */
    suspend fun importEditor(dao: AndrocalcioDao, text: String): Int {
        val root = JSONObject(text)
        require(root.optString("formato") == FORMAT_EDITOR) { "formato sconosciuto" }
        val scalaVecchia = root.optInt("scala", 0) == 0   // file dell'editor salvato prima del 27/12
        val arr = root.getJSONArray("squadre")
        val squadreEsist = dao.allTeams().associateBy { it.id }
        val giocatoriEsist = dao.allPlayersRaw().associateBy { it.id }
        val staffEsist = dao.allStaff().associateBy { it.id }
        val attr = Mente.Attr.values()

        // 1. Squadre
        val mappaSquadre = HashMap<Long, Long>()
        val squadreAgg = ArrayList<Team>()
        val squadreNuove = ArrayList<Pair<Long, Team>>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val vecchio = o.optLong("id", 0L)
            val esist = squadreEsist[vecchio]
            if (esist != null) { squadreAgg += squadraDa(o, esist); mappaSquadre[vecchio] = vecchio }
            else squadreNuove += vecchio to squadraDa(o, null)
        }
        if (squadreAgg.isNotEmpty()) dao.updateTeams(squadreAgg)
        if (squadreNuove.isNotEmpty()) {
            val ids = dao.insertTeams(squadreNuove.map { it.second })
            squadreNuove.forEachIndexed { k, (vecchio, _) -> mappaSquadre[vecchio] = ids[k] }
        }

        // 2. Giocatori e staff (id reale per gli esistenti, 0 per i nuovi)
        val giocatori = ArrayList<Pair<Player, JSONObject>>()
        val staffAgg = ArrayList<Staff>()
        val staffNuovi = ArrayList<Staff>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val squadra = mappaSquadre[o.optLong("id", 0L)] ?: continue
            o.optJSONArray("giocatori")?.let { ga ->
                for (j in 0 until ga.length()) {
                    val g = ga.getJSONObject(j)
                    if (scalaVecchia) allaScalaNuova(g)
                    val esist = giocatoriEsist[g.optLong("id", 0L)]
                    giocatori += giocatoreDa(g, squadra, esist) to g
                }
            }
            o.optJSONArray("staff")?.let { sa ->
                for (j in 0 until sa.length()) {
                    val s = sa.getJSONObject(j)
                    val esist = staffEsist[s.optLong("id", 0L)]
                    if (esist != null) staffAgg += staffDa(s, squadra, esist) else staffNuovi += staffDa(s, squadra, null)
                }
            }
        }
        val giocAgg = giocatori.filter { it.first.id != 0L }.map { it.first }
        if (giocAgg.isNotEmpty()) dao.updatePlayers(giocAgg)
        val giocNuovi = giocatori.indices.filter { giocatori[it].first.id == 0L }
        if (giocNuovi.isNotEmpty()) {
            val ids = dao.insertPlayers(giocNuovi.map { giocatori[it].first })
            giocNuovi.forEachIndexed { k, idx -> giocatori[idx] = giocatori[idx].first.copy(id = ids[k]) to giocatori[idx].second }
        }
        if (staffAgg.isNotEmpty()) dao.updateStaffs(staffAgg)
        if (staffNuovi.isNotEmpty()) dao.insertStaffs(staffNuovi)

        // 3. Mentalità
        val mente = Mente.decode(dao.stato(Mente.KEY)).toMutableMap()
        for ((p, g) in giocatori) {
            g.optJSONObject("mentalita")?.let { mj ->
                val base = Mente.base(p)
                mente[p.id] = IntArray(attr.size) { k -> mj.optInt(attr[k].sigla, base[k]) - base[k] }
            }
        }
        dao.setStato(Stato(Mente.KEY, Mente.encode(mente)))
        return arr.length()
    }

    suspend fun import(dao: AndrocalcioDao, text: String): Int {
        val root = JSONObject(text)
        require(root.optString("formato") == FORMAT) { "formato sconosciuto" }
        val arr = root.getJSONArray("squadre")
        // Gli id del file si mantengono (squadre, giocatori, staff) se sono validi e non si ripetono: così il file si può
        // modificare a mano e reimportare senza che cambi nulla. Id mancanti (0) o doppi: li assegna il database.
        fun idUnici(ids: List<Long>): Set<Long> = ids.filter { it > 0 }.groupingBy { it }.eachCount().filter { it.value == 1 }.keys
        val idSquadreOk = idUnici((0 until arr.length()).map { arr.getJSONObject(it).optLong("id", 0L) })
        val tuttiG = ArrayList<Long>(); val tuttiS = ArrayList<Long>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            o.optJSONArray("giocatori")?.let { a -> for (j in 0 until a.length()) tuttiG += a.getJSONObject(j).optLong("id", 0L) }
            o.optJSONArray("staff")?.let { a -> for (j in 0 until a.length()) tuttiS += a.getJSONObject(j).optLong("id", 0L) }
        }
        val idGiocatoriOk = idUnici(tuttiG); val idStaffOk = idUnici(tuttiS)
        val teams = ArrayList<Team>()
        val squads = ArrayList<List<Player>>()
        val staffs = ArrayList<List<Staff>>()
        val oldTeamIds = ArrayList<Long>()
        val oldPlayerIds = ArrayList<List<Long>>()
        val oldStaffIds = ArrayList<List<Long>>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            oldTeamIds += o.optLong("id", 0L)
            teams += Team(
                id = o.optLong("id", 0L).takeIf { it in idSquadreOk } ?: 0L,
                name = o.getString("name"), shortName = o.getString("shortName"),
                colorPrimary = o.getLong("colorPrimary"), colorSecondary = o.getLong("colorSecondary"),
                budget = o.getLong("budget"), stadiumCapacity = o.getInt("stadiumCapacity"),
                ticketPrice = o.getInt("ticketPrice"), sponsor = o.getString("sponsor"),
                nazione = o.getString("nazione"), campionato = o.getString("campionato"),
                youthCoachSkill = o.optInt("youthCoachSkill", 55),
                scoutSkill = o.optInt("scoutSkill", 55),
                youthClaimed = o.optString("youthClaimed", ""),
                wageBudget = o.optLong("wageBudget", 0)
            )
            val ga = o.getJSONArray("giocatori")
            oldPlayerIds += (0 until ga.length()).map { ga.getJSONObject(it).optLong("id", 0L) }
            squads += (0 until ga.length()).map { j ->
                val g = ga.getJSONObject(j)
                val base = Player(
                    id = g.optLong("id", 0L).takeIf { it in idGiocatoriOk } ?: 0L,
                    teamId = 0, name = g.getString("name"),
                    role = g.getString("role").takeIf { it in listOf("P", "D", "C", "A") } ?: "C",
                    age = g.getInt("age"), overall = g.getInt("overall").coerceIn(1, 99),
                    morale = g.getInt("morale").coerceIn(0, 100), salary = g.getLong("salary"),
                    nationality = g.getString("nationality"),
                    potential = g.optInt("potential", g.getInt("overall")).coerceIn(1, 99),
                    contract = g.optInt("contract", 3)
                )
                // file senza parametri (versioni precedenti): li ricavo dal livello
                if (!g.has("ve")) Attr.fill(base, Random(j + base.name.hashCode())) else base.copy(
                    ve = g.getInt("ve"), re = g.getInt("re"), ag = g.getInt("ag"), qu = g.getInt("qu"),
                    fo = g.optInt("fo", 80), gm = g.getInt("gm"), en = g.getInt("en"), pa = g.getInt("pa"),
                    dr = g.getInt("dr"), fi = g.getInt("fi"), ti = g.getInt("ti"), ri = g.getInt("ri"),
                    foot = g.optString("foot", "D"), pos = g.optString("pos", ""),
                    ruoloPartita = g.optString("ruoloPartita", ""),
                    compito = g.optString("compito", ""),
                    numero = g.optInt("numero", 0),
                    sec2 = g.optString("sec2", it.androcalcio.engine.TacticalRoles.affine(g.optString("pos", ""), 0).first),
                    aff2 = g.optInt("aff2", it.androcalcio.engine.TacticalRoles.affine(g.optString("pos", ""), 0).second),
                    sec3 = g.optString("sec3", it.androcalcio.engine.TacticalRoles.affine(g.optString("pos", ""), 1).first),
                    aff3 = g.optInt("aff3", it.androcalcio.engine.TacticalRoles.affine(g.optString("pos", ""), 1).second),
                    sec4 = g.optString("sec4", ""), aff4 = g.optInt("aff4", 0),
                    ruoliExtra = ruoliExtraDa(g, ""),
                    // il tutor resta solo se il suo id viene mantenuto
                    tutorId = g.optLong("tutorId", 0L).takeIf { it in idGiocatoriOk } ?: 0L,
                    tutorRuolo = if (g.optLong("tutorId", 0L) in idGiocatoriOk) g.optString("tutorRuolo", "") else "",
                    tutorPartite = if (g.optLong("tutorId", 0L) in idGiocatoriOk) g.optInt("tutorPartite", 0) else 0,
                    injuredRounds = g.optInt("injuredRounds", 0), infortunio = g.optString("infortunio", ""),
                    altezzaAdulta = g.optInt("altezzaAdulta", 0), pesoDelta = g.optInt("pesoDelta", 0)
                )
            }
            // "staff" manca nei file precedenti: in quel caso la squadra parte senza staff
            val sa = o.optJSONArray("staff")
            oldStaffIds += (0 until (sa?.length() ?: 0)).map { sa!!.getJSONObject(it).optLong("id", 0L) }
            staffs += if (sa == null) emptyList() else (0 until sa.length()).map { k ->
                val s = sa.getJSONObject(k)
                Staff(
                    id = s.optLong("id", 0L).takeIf { it in idStaffOk } ?: 0L,
                    teamId = 0,
                    role = s.getString("role").takeIf { it in Staffing.ROLES } ?: Staffing.ALLENATORE,
                    name = s.getString("name"),
                    skill = s.getInt("skill").coerceIn(1, 99),
                    salary = s.getLong("salary"),
                    contract = s.getInt("contract").coerceIn(1, 5),
                    specialita = s.optString("specialita", ""), stile = s.optString("stile", "DIFESA").takeIf { st -> Stile.values().any { it.name == st } } ?: "DIFESA"
                )
            }
        }
        require(teams.isNotEmpty()) { "nessuna squadra" }
        wipe(dao)
        val ids = dao.insertTeams(teams)
        val tMap = oldTeamIds.zip(ids).toMap()
        // Prima chi ha un id esplicito, poi chi lo riceve dal database: così non ci sono scontri di numeri
        val gioc = squads.flatMapIndexed { i, l -> l.map { it.copy(teamId = ids[i]) } }.zip(oldPlayerIds.flatten()).sortedBy { if (it.first.id > 0) 0 else 1 }
        val pIds = dao.insertPlayers(gioc.map { it.first })
        val pMap = gioc.map { it.second }.zip(pIds).toMap()
        val stf = staffs.flatMapIndexed { i, l -> l.map { it.copy(teamId = ids[i]) } }.zip(oldStaffIds.flatten()).sortedBy { if (it.first.id > 0) 0 else 1 }
        val sIds = dao.insertStaffs(stf.map { it.first })
        val sMap = stf.map { it.second }.zip(sIds).toMap()
        // Statistiche, clausole e missioni: i riferimenti vecchi vengono rimappati sui nuovi id
        root.optJSONArray("statistiche")?.let { a ->
            dao.upsertStats((0 until a.length()).mapNotNull { k ->
                val o = a.getJSONObject(k)
                val pid = pMap[o.getLong("playerId")] ?: return@mapNotNull null
                PlayerStat(o.getString("season"), pid, tMap[o.getLong("teamId")] ?: 0L,
                    o.getInt("presenze"), o.getInt("gol"))
            })
        }
        root.optJSONArray("clausole")?.let { a ->
            dao.upsertClausole((0 until a.length()).mapNotNull { k ->
                val o = a.getJSONObject(k)
                val pid = pMap[o.getLong("playerId")] ?: return@mapNotNull null
                Clausola(pid, tMap[o.getLong("teamId")] ?: return@mapNotNull null,
                    o.getLong("bonusPresenze"), o.getLong("bonusGol"), o.getLong("bonusCampionato"), o.getLong("bonusCoppa"))
            })
        }
        root.optJSONArray("convocazioni")?.let { a ->
            dao.insertConvocazioni((0 until a.length()).mapNotNull { k ->
                val o = a.getJSONObject(k)
                val pid = pMap[o.getLong("playerId")] ?: return@mapNotNull null
                Convocazione(season = o.getString("season"), competizione = o.getString("competizione"),
                    round = o.getInt("round"), playerId = pid, nazione = o.getString("nazione"),
                    risultato = o.getString("risultato"))
            })
        }
        root.optJSONArray("rosaNazionale")?.let { a ->
            dao.clearRosaNazionale()
            (0 until a.length()).forEach { k ->
                val o = a.getJSONObject(k)
                pMap[o.getLong("playerId")]?.let { pid -> dao.insertRosaNazionale(RosaNazionale(pid, o.getString("nazione"))) }
            }
        }
        root.optJSONArray("tiri")?.let { a ->
            fun mappa(s: String) = s.split(",").mapNotNull { it.toLongOrNull()?.let { id -> pMap[id] } }.joinToString(",")
            for (k in 0 until a.length()) {
                val o = a.getJSONObject(k)
                val tid = tMap[o.getLong("teamId")] ?: continue
                dao.setStato(Stato("rig_$tid", mappa(o.optString("rig"))))
                dao.setStato(Stato("pun_$tid", mappa(o.optString("pun"))))
                dao.setStato(Stato("ang_$tid", mappa(o.optString("ang"))))
                dao.setStato(Stato("cap_$tid", pMap[o.optString("cap").toLongOrNull() ?: -1L]?.toString().orEmpty()))
            }
        }
        root.optJSONArray("intesa")?.let { a ->
            for (k in 0 until a.length()) {
                val o = a.getJSONObject(k)
                val tid = tMap[o.getLong("teamId")] ?: continue
                val m = Intesa.rimappa(Intesa.decode(o.optString("dati")), pMap)
                if (m.isNotEmpty()) dao.setStato(Stato(Intesa.chiave(tid), Intesa.encode(m)))
            }
        }
        root.optJSONArray("proprieta")?.let { a ->
            for (k in 0 until a.length()) {
                val o = a.getJSONObject(k)
                val tid = tMap[o.getLong("teamId")] ?: continue
                Proprieta.decodifica(o.optString("dati"))?.let { dao.setStato(Stato(Proprieta.chiave(tid), Proprieta.codifica(it))) }
            }
        }
        root.optJSONObject("stato")?.let { o ->
            CHIAVI_STATO.forEach { k -> if (o.has(k)) dao.setStato(Stato(k, o.optString(k))) }
        }
        it.androcalcio.engine.Tratti.decode(dao.stato("tratti"))
        it.androcalcio.engine.Training.individuali = it.androcalcio.engine.Training.decodeInd(dao.stato("allen_ind"))
        root.optString("nazioneAllenata", "").takeIf { it.isNotEmpty() }?.let { dao.setStato(Stato("nazione_allenata", it)) }
        root.optJSONArray("nazionaleStats")?.let { a ->
            dao.upsertNazionaleStats((0 until a.length()).mapNotNull { k ->
                val o = a.getJSONObject(k)
                val pid = pMap[o.getLong("playerId")] ?: return@mapNotNull null
                NazionaleStat(o.getString("season"), pid, o.getString("nazione"), o.getInt("presenze"), o.getInt("gol"))
            })
        }
        root.optJSONArray("missioni")?.let { a ->
            dao.saveMissions((0 until a.length()).mapNotNull { k ->
                val o = a.getJSONObject(k)
                val sid = sMap[o.getLong("staffId")] ?: return@mapNotNull null
                ScoutMission(teamId = tMap[o.getLong("teamId")] ?: return@mapNotNull null, staffId = sid,
                    area = o.getString("area"), giornate = o.getInt("giornate"))
            })
        }
        return teams.size
    }
}
