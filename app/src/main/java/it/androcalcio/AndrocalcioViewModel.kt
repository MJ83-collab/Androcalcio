package it.androcalcio

import androidx.room.withTransaction
import it.androcalcio.engine.TendenzaFM
import it.androcalcio.engine.ViceTattico
import it.androcalcio.engine.AbitudiniRigori
import it.androcalcio.engine.ArchivioClassifiche
import it.androcalcio.engine.IngaggiEditor
import it.androcalcio.engine.Macchinari
import it.androcalcio.engine.Infortuni
import it.androcalcio.engine.StoricoValori
import it.androcalcio.engine.AvatarGen
import it.androcalcio.engine.CoppaSudamericana
import it.androcalcio.engine.CoppeEuropee
import it.androcalcio.engine.Divisioni
import it.androcalcio.engine.PianoTattico
import it.androcalcio.engine.PreparatoreCapo
import it.androcalcio.engine.StileTattico
import it.androcalcio.engine.TattichePersonali
import it.androcalcio.engine.ViceAvversario
import it.androcalcio.engine.StiliAi
import it.androcalcio.engine.SquadraB
import it.androcalcio.engine.Difficolta
import it.androcalcio.engine.EffettiMiglioria
import it.androcalcio.engine.Posta
import it.androcalcio.engine.AnalistaPartita
import it.androcalcio.engine.Iniziative
import it.androcalcio.engine.IdeeStaff
import it.androcalcio.engine.DirittiTv
import it.androcalcio.engine.Migliorie
import it.androcalcio.engine.Maglie
import it.androcalcio.engine.Abbonamenti
import it.androcalcio.engine.StadioPersonale
import it.androcalcio.engine.Achievement
import it.androcalcio.engine.BonusObiettivi
import it.androcalcio.engine.Agenti
import it.androcalcio.engine.AccordiMercato
import it.androcalcio.engine.AllStar
import it.androcalcio.engine.Avanzate
import it.androcalcio.engine.Finestre
import it.androcalcio.engine.Giovanili
import it.androcalcio.engine.ScuoleCalcio
import it.androcalcio.engine.ScoutingGiovani
import it.androcalcio.engine.Disciplina
import it.androcalcio.engine.ArchivioScout
import it.androcalcio.engine.Personalita
import it.androcalcio.engine.Pubblico
import it.androcalcio.engine.Scambi
import it.androcalcio.engine.MercatoMondo
import it.androcalcio.engine.MemoriaTrofei
import it.androcalcio.engine.FairPlay
import it.androcalcio.engine.Storia
import it.androcalcio.engine.Mutui
import it.androcalcio.engine.NuovoProprietario
import it.androcalcio.engine.Proprieta
import it.androcalcio.data.RoseFisse
import it.androcalcio.engine.Cartellini
import it.androcalcio.engine.NuovoStadio
import it.androcalcio.engine.Prato
import it.androcalcio.engine.Minutaggio
import it.androcalcio.engine.PremioPartita
import it.androcalcio.engine.StoricoInfortuni
import it.androcalcio.engine.FormazioniSalvate
import it.androcalcio.engine.Spareggi
import it.androcalcio.engine.Analisi
import it.androcalcio.engine.Leadership
import it.androcalcio.engine.NottiBrave
import it.androcalcio.engine.Preferenze
import it.androcalcio.engine.Bilancio
import it.androcalcio.engine.Ampiezza
import it.androcalcio.ui.theme.AC
import it.androcalcio.engine.ExInCampo
import it.androcalcio.engine.Giornale
import it.androcalcio.engine.Meteo
import it.androcalcio.engine.Obiettivi
import it.androcalcio.engine.Premi
import it.androcalcio.engine.Prestiti
import it.androcalcio.engine.Relazioni
import it.androcalcio.engine.fattore
import it.androcalcio.engine.DefLine
import it.androcalcio.engine.DivisioneFine
import it.androcalcio.engine.Allenatori
import it.androcalcio.engine.ProfiloAllenatore
import it.androcalcio.engine.Europa
import it.androcalcio.engine.FineStagione
import it.androcalcio.engine.Presidente
import it.androcalcio.engine.PresidenteMomenti
import it.androcalcio.engine.RigaFine
import it.androcalcio.engine.Sudamericana
import it.androcalcio.engine.Pressing
import it.androcalcio.engine.ShirtNumbers
import it.androcalcio.engine.Stadium
import it.androcalcio.engine.Insurance
import it.androcalcio.engine.Sponsorship
import it.androcalcio.engine.Evento
import it.androcalcio.engine.ConsultaCapitano
import it.androcalcio.engine.Imprevisti
import it.androcalcio.engine.Scelta
import it.androcalcio.engine.Spogliatoio
import it.androcalcio.engine.TrainFocus
import it.androcalcio.engine.Tratti
import it.androcalcio.engine.Training
import it.androcalcio.engine.TrainIntensity
import it.androcalcio.engine.TrainingPlan
import it.androcalcio.engine.Fondamentali
import it.androcalcio.engine.Cartelloni
import android.app.Application
import android.content.Intent
import android.net.Uri
import it.androcalcio.data.SaveSlots
import it.androcalcio.data.SlotInfo
import it.androcalcio.data.DataIO
import it.androcalcio.data.allPlayers
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import it.androcalcio.data.AndrocalcioDatabase
import it.androcalcio.data.Player
import it.androcalcio.data.SeedData
import it.androcalcio.data.Goal
import it.androcalcio.data.Movimento
import it.androcalcio.data.Staff
import it.androcalcio.engine.Attr
import it.androcalcio.engine.EventType
import it.androcalcio.data.Team
import it.androcalcio.data.MatchResult
import it.androcalcio.engine.Fixtures
import it.androcalcio.engine.Cup
import it.androcalcio.engine.Turni
import it.androcalcio.engine.Intesa
import it.androcalcio.engine.Istruzioni
import it.androcalcio.engine.DateGiornate
import it.androcalcio.engine.Friendlies
import it.androcalcio.data.AlboEntry
import it.androcalcio.data.Stato
import it.androcalcio.data.StatoKeys
import it.androcalcio.data.setStatoInt
import it.androcalcio.data.statoInt
import it.androcalcio.engine.Club
import it.androcalcio.engine.ClubRequests
import it.androcalcio.engine.ClubOffer
import it.androcalcio.engine.GestionalePro
import it.androcalcio.engine.SetPieces
import it.androcalcio.engine.TacticalRoles
import it.androcalcio.engine.ClubOffers
import it.androcalcio.engine.SponsorDeal
import it.androcalcio.engine.Sponsors
import it.androcalcio.engine.Strutture
import it.androcalcio.engine.Economia
import it.androcalcio.engine.Formation
import it.androcalcio.engine.Forma
import it.androcalcio.engine.Conoscenza
import it.androcalcio.engine.Fisio
import it.androcalcio.engine.RuoliExtra
import it.androcalcio.engine.Tifoserie
import it.androcalcio.engine.Tutoraggio
import it.androcalcio.engine.Nomi
import it.androcalcio.engine.Psicologo
import it.androcalcio.engine.Delega
import it.androcalcio.engine.Mente
import it.androcalcio.engine.VivaioClub
import it.androcalcio.engine.Mentori
import it.androcalcio.engine.Ritmo
import it.androcalcio.engine.Atmosfera
import it.androcalcio.engine.Fedelta
import it.androcalcio.engine.Fasce
import it.androcalcio.engine.SchemaPiazzati
import it.androcalcio.engine.CalendarioGiorni
import it.androcalcio.engine.AssistenteLive
import it.androcalcio.engine.Medical
import it.androcalcio.engine.StaffMomenti
import it.androcalcio.engine.Staffing
import it.androcalcio.engine.Annunci
import it.androcalcio.engine.Social
import it.androcalcio.engine.Sfide
import it.androcalcio.engine.Mentality
import it.androcalcio.engine.Lineup
import it.androcalcio.engine.LiveMatch
import it.androcalcio.data.ScoutReport
import it.androcalcio.data.Youth
import it.androcalcio.engine.MatchEngine
import it.androcalcio.engine.Progression
import it.androcalcio.engine.standings
import it.androcalcio.engine.Scouting
import it.androcalcio.engine.Youths
import it.androcalcio.engine.Market
import it.androcalcio.engine.OfferResult
import it.androcalcio.engine.InfoSquadra
import it.androcalcio.engine.Gemellaggi
import it.androcalcio.engine.Rivalita
import it.androcalcio.engine.Missioni
import it.androcalcio.data.PlayerStat
import it.androcalcio.data.Clausola
import it.androcalcio.data.ScoutMission
import it.androcalcio.data.Convocazione
import it.androcalcio.data.NazionaleStat
import it.androcalcio.data.RosaNazionale
import it.androcalcio.data.DettaglioGiocatore
import it.androcalcio.engine.Nazionali
import it.androcalcio.engine.SquadraInfo
import it.androcalcio.ui.components.money
import it.androcalcio.engine.MatchReport
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.channels.awaitClose
import androidx.room.InvalidationTracker
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.delay
import it.androcalcio.engine.AssistantCoach
import it.androcalcio.engine.schemaAbituale
import it.androcalcio.engine.schemaInPartita
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
/** Partite in un ruolo diverso dal naturale per impararlo (rendimento 100%). */
private const val PARTITE_PER_RUOLO = 10

class AndrocalcioViewModel(app: Application) : AndroidViewModel(app) {

    private val ctx: Application = app

    /** Un errore in una coroutine di sfondo non chiude più l'app: viene registrato e mostrato come avviso. */
    /**
     * Protegge i flussi del database: un errore di lettura (es. CursorWindow) riprova 3 volte,
     * poi mostra un avviso invece di chiudere l'app.
     */
    private fun <T> Flow<T>.sicuro(): Flow<T> = this
        .retryWhen { e, tentativo ->
            if (e is kotlinx.coroutines.CancellationException) false
            else if (tentativo < 3) { kotlinx.coroutines.delay(300); true } else false
        }
        .catch { e ->
            if (e is kotlinx.coroutines.CancellationException) throw e
            it.androcalcio.ui.UltimoErrore.salva(ctx, e)
            _notice.value = "Errore di lettura: ${e.javaClass.simpleName}. Riapri la schermata.".take(300)
        }

    private val gestoreErrori = kotlinx.coroutines.CoroutineExceptionHandler { _, e ->
        it.androcalcio.ui.UltimoErrore.salva(ctx, e)
        caricamentoDati.value = false
        _notice.value = "Errore: ${e.javaClass.simpleName} ${e.message ?: ""}".take(300)
    }

    /** Vero mentre si caricano o si ripristinano i dati: la schermata si blocca finché il database non è pronto. */
    val caricamentoDati = MutableStateFlow(false)
    private val db = AndrocalcioDatabase.create(app)
    private val dao = db.dao()
    private val customFile = File(app.filesDir, "custom.json")

    val teams: StateFlow<List<Team>> =
        dao.teams().sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // La squadra scelta viene ricordata anche dopo la chiusura dell'app
    private val selectedId = MutableStateFlow<Long?>(
        app.getSharedPreferences("androcalcio", 0).getLong("team_id", -1L).takeIf { it > 0 }
    )

    val selectedTeam: StateFlow<Team?> =
        combine(teams, selectedId) { list, id ->
            list.firstOrNull { it.id == id } ?: list.firstOrNull()
        }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val players: StateFlow<List<Player>> =
        selectedTeam
            .flatMapLatest { t -> if (t == null) flowOf(emptyList()) else dao.playersOf(t.id) }
            .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private fun avvio1() {
        viewModelScope.launch(gestoreErrori) {
            val primoAvvio = dao.teamCount() == 0
            if (primoAvvio) SeedData.insertInto(ctx, dao)
            if (dao.allTeams().none { it.nazione == "Giappone" }) SeedData.insertGiappone(ctx, dao)
            if (primoAvvio) SeedData.insertEuropa(ctx, dao)   // v0.7: solo carriere nuove, non i salvataggi esistenti
            iconeSubito(avvisa = !primoAvvio)                 // 26/12 sera: le icone ci sono anche nelle carriere e nei salvataggi vecchi (dopo Carica l'app riparte e passa di qui)
            withContext(Dispatchers.IO) { assicuraAllStar(); scalaNuova(carrieraVecchia = !primoAvvio) }   // 27/12: abilita' -15
            caricaFormaPrezzi()
        }
    }

    /** Rimette in memoria la media voti recenti di ogni giocatore, usata dal prezzo di mercato. */
    /**
     * Proprietà di una squadra (lavoro 7): quella salvata, oppure i valori di partenza dalla ricchezza del club,
     * salvati al primo uso (vale anche per le carriere già iniziate).
     */
    suspend fun proprieta(team: Team): Proprieta.Dati {
        Proprieta.decodifica(dao.stato(Proprieta.chiave(team.id)))?.let { return it }
        val d = Proprieta.iniziale(team.id, RoseFisse.ricchezza(team.name))
        dao.setStato(Stato(Proprieta.chiave(team.id), Proprieta.codifica(d)))
        return d
    }

    /** Salva la proprietà di una squadra (editor e nuovo proprietario). */
    suspend fun salvaProprieta(teamId: Long, d: Proprieta.Dati) {
        dao.setStato(Stato(Proprieta.chiave(teamId), Proprieta.codifica(d)))
        if (teamId == selectedTeam.value?.id) applicaProprieta(d)
    }

    /** Salvataggio dall'editor (finestra Proprietà), senza bloccare la schermata. */
    fun salvaProprietaEd(teamId: Long, d: Proprieta.Dati) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) { salvaProprieta(teamId, d) }
    }

    /** Porta le regole della proprietà della tua squadra in `Club` (soglia di esonero, fondi). */
    private fun applicaProprieta(d: Proprieta.Dati) {
        Club.sogliaEsonero = Proprieta.sogliaEsonero(d.pazienza)
        Club.fattoreFondi = Proprieta.fattoreFondi(d.ricchezza)
        Club.quotaFondi = Proprieta.quotaPagata(d.affidabilita)
    }

    private suspend fun caricaFormaPrezzi() {
        Market.formaMedia.clear(); Market.formaVoti.clear()
        for (s in dao.formeSalvate()) {
            val id = s.chiave.removePrefix("forma_").toLongOrNull() ?: continue
            Market.formaVoti[id] = s.valore
            Forma.media(Forma.leggi(s.valore))?.let { Market.formaMedia[id] = it }
        }
    }

    private val prefs = ctx.getSharedPreferences("androcalcio", 0)
    private fun seasonName(y: Int) = "$y/${((y + 1) % 100).toString().padStart(2, '0')}"
    // Mentalità della tua squadra, ricordata tra una sessione e l'altra
    private val _mentality = MutableStateFlow(
        Mentality.values()[prefs.getInt("mentalita", Mentality.EQUILIBRATA.ordinal)])
    val mentality: StateFlow<Mentality> = _mentality
    // Modulo e formazione titolare della tua squadra
    private val _formation = MutableStateFlow(
        Formation.values()[prefs.getInt("modulo", Formation.F442.ordinal).coerceIn(0, Formation.values().size - 1)])
    val formation: StateFlow<Formation> = _formation
    /** Torna alla disposizione decisa dai ruoli (cambio di modulo o undici proposto dallo staff). */
    private fun liberaPosti() {
        if (_istruzioni.value.posti.isNotEmpty()) salvaIstruzioni(_istruzioni.value.copy(posti = emptyMap()))
        else Lineup.postiFissi = emptyMap()
    }

    fun setFormation(f: Formation) {
        if (f != _formation.value) liberaPosti()
        _formation.value = f
        prefs.edit().putInt("modulo", f.ordinal).apply()
    }

    /**
     * Modulo scelto toccando la sua casella in Tattica (Marco 20/12): squadra rimessa in ordine nel modulo nuovo.
     * Ogni titolare prende il ruolo del suo posto, spariscono le posizioni libere e i ruoli senza palla vecchi;
     * chi è in panchina torna al ruolo naturale. Il cambio automatico dal trascinamento usa ancora [setFormation].
     */
    fun cambiaModulo(f: Formation) {
        setFormation(f)
        viewModelScope.launch(gestoreErrori) {
            val t = selectedTeam.value ?: return@launch
            val rosa = dao.playersOnce(t.id).map { it.copy(ruoloPartita = "") }
            val xi = Lineup.perPosti(Lineup.resolve(rosa, f).xi, f)
            val ruoli = xi.take(11).mapIndexed { i, p -> p.id to Lineup.ruoloDelPosto(f, i, null, p) }.toMap()
            val vecchi = dao.playersOnce(t.id).associateBy { it.id }
            val cambiati = rosa.mapNotNull { p ->
                val r = ruoli[p.id] ?: ""
                val prima = vecchi[p.id] ?: return@mapNotNull null
                if (prima.ruoloPartita == r) null else p.copy(ruoloPartita = r, compito = "")
            }
            if (cambiati.isNotEmpty()) dao.updatePlayers(cambiati)
            val ist = _istruzioni.value
            if (ist.libera.isNotEmpty()) salvaIstruzioni(ist.copy(libera = emptyMap()))
            if (_piano.value.ruoliNonPoss.isNotEmpty()) setPiano(_piano.value.copy(ruoliNonPoss = emptyMap()))
            _notice.value = "Modulo ${f.label}: giocatori rimessi nei loro posti."
            chiediCambi()
        }
    }

    /** Cambi di titolari proposti dopo un cambio di stile o modulo (25/12): si fanno solo se il mister dice sì. */
    private val _cambiProposti = MutableStateFlow<List<Lineup.Cambio>>(emptyList())
    val cambiProposti: StateFlow<List<Lineup.Cambio>> = _cambiProposti
    private suspend fun chiediCambi() {
        val t = selectedTeam.value ?: return
        _cambiProposti.value = Lineup.cambiProposti(dao.playersOnce(t.id), _formation.value)
    }
    fun rispondiCambi(si: Boolean) {
        val cambi = _cambiProposti.value; _cambiProposti.value = emptyList()
        if (!si || cambi.isEmpty()) return
        viewModelScope.launch(gestoreErrori) {
            val t = selectedTeam.value ?: return@launch
            cambi.forEach { c ->
                // l'undici si rilegge a ogni cambio: il posto di chi esce passa a chi entra
                val undici = Lineup.perPosti(Lineup.resolve(dao.playersOnce(t.id), _formation.value).xi, _formation.value).take(11).map { it.id }
                if (c.esce.id in undici && c.entra.id !in undici) faiScambio(undici, c.esce, c.entra)
            }
            _notice.value = "Titolari cambiati: " + cambi.joinToString(", ") { "${it.entra.name} per ${it.esce.name}" } + "."
        }
    }

    fun pulisciPanchina() { viewModelScope.launch(gestoreErrori) { selectedTeam.value?.let { pulisciRuoliPanchina(it.id) } } }

    /** Chi non è titolare torna al ruolo naturale (Marco 20/12: niente ruoli vecchi quando un panchinaro rientra). */
    private suspend fun pulisciRuoliPanchina(teamId: Long) {
        val rosa = dao.playersOnce(teamId)
        if (rosa.none { it.starter }) return   // nessuna formazione scelta: decide l'allenatore
        val sporchi = rosa.filter { !it.starter && (it.ruoloPartita.isNotEmpty() || it.compito.isNotEmpty()) }
        if (sporchi.isNotEmpty()) dao.updatePlayers(sporchi.map { it.copy(ruoloPartita = "", compito = "") })
    }

    fun toggleStarter(p: Player) {
        viewModelScope.launch(gestoreErrori) {
            val mine = dao.playersOnce(p.teamId)
            if (!p.starter && mine.count { it.starter } >= 11) {
                _notice.value = "Hai già 11 titolari: togline uno prima di aggiungere ${p.name}."
                return@launch
            }
            dao.updatePlayer(if (p.starter) p.copy(starter = false, ruoloPartita = "", compito = "") else p.copy(starter = true))
        }
    }

    /** Applica l'undici consigliato dall'allenatore in seconda. */
    /** Applica lo stile consigliato dall'allenatore in seconda: mentalità, pressing e linea. */
    fun applyAssistantTattica() {
        val s = assistantAdvice.value?.tattica
        if (s == null) {
            _notice.value = "Nessuna tattica consigliata: serve un allenatore in seconda e una prossima partita."
            return
        }
        setMentality(s.mentalita)
        setPressing(s.pressing)
        setLine(s.linea)
        _notice.value = "Tattica ${s.label.lowercase()} applicata: mentalità ${s.mentalita.label.lowercase()}, pressing ${s.pressing.label.lowercase()}, linea ${s.linea.label.lowercase()}."
    }

    fun applyAssistantXI() {
        viewModelScope.launch(gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val xi = assistantAdvice.value?.xi?.map { it.id }?.toSet()
            if (xi.isNullOrEmpty()) {
                _notice.value = "Non c'è un allenatore in seconda: nessun undici da applicare."
                return@launch
            }
            val ps = dao.playersOnce(me.id)
            liberaPosti()
            dao.updatePlayers(ps.map { it.copy(starter = it.id in xi) })
            _notice.value = "Applicato l'undici consigliato dall'allenatore in seconda."
        }
    }

    /** L'allenatore propone gli 11 migliori disponibili per il modulo scelto. */
    fun coachLineup() {
        viewModelScope.launch(gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val ps = dao.playersOnce(me.id)
            liberaPosti()
            val xi = Lineup.coachPick(ps, _formation.value).associateBy { it.id }
            // I titolari prendono anche il ruolo in campo scelto dall'allenatore (fasce e ali compresi)
            dao.updatePlayers(ps.map { p -> xi[p.id]?.let { p.copy(starter = true, ruoloPartita = it.ruoloPartita, compito = it.compito) } ?: p.copy(starter = false) })
            _notice.value = "L'allenatore ha scelto gli 11 titolari per il ${_formation.value.label}."
        }
    }

    // Pressing e linea difensiva della tua squadra
    private val _pressing = MutableStateFlow(Pressing.values()[prefs.getInt("pressing", 1).coerceIn(0, 2)])
    val pressing: StateFlow<Pressing> = _pressing
    fun setPressing(p: Pressing) { _pressing.value = p; prefs.edit().putInt("pressing", p.ordinal).apply() }
    private val _line = MutableStateFlow(DefLine.values()[prefs.getInt("linea", 1).coerceIn(0, 2)])
    val line: StateFlow<DefLine> = _line
    private val _training = MutableStateFlow(TrainingPlan(
        TrainFocus.values()[prefs.getInt("allen_focus", 0).coerceIn(0, TrainFocus.values().size - 1)],
        TrainIntensity.values()[prefs.getInt("allen_int", 1).coerceIn(0, 2)]))
    val training: StateFlow<TrainingPlan> = _training
    fun setTraining(t: TrainingPlan) {
        _training.value = t
        prefs.edit().putInt("allen_focus", t.focus.ordinal).putInt("allen_int", t.intensity.ordinal).apply()
    }
    /** Piano di allenamento solo per la squadra dell'utente; le AI non si allenano in modo speciale. */
    private fun planFor(id: Long, userId: Long?) = if (id == userId) _training.value else null

    /** Movimenti di cassa: registrati solo per la squadra dell'utente. */
    val movimenti: StateFlow<List<Movimento>> =
        selectedTeam.flatMapLatest { t -> t?.let { dao.movimenti(it.id) } ?: flowOf(emptyList()) }
            .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private suspend fun registra(teamId: Long, label: String, importo: Long, saldo: Long) {
        if (teamId != selectedTeam.value?.id) return
        dao.insertMovimento(Movimento(teamId = teamId, season = _season.value, label = label, importo = importo, saldo = saldo))
    }

    private val _ampiezza = MutableStateFlow(Ampiezza.values()[prefs.getInt("ampiezza", 1).coerceIn(0, 2)])
    val ampiezza: StateFlow<Ampiezza> = _ampiezza
    fun setAmpiezza(a: Ampiezza) { _ampiezza.value = a; prefs.edit().putInt("ampiezza", a.ordinal).apply() }

    /** Gioco sulle fasce o al centro, e schema sui calci piazzati: solo per la tua squadra, in partita dal vivo. */
    /** Piano tattico a due fasi (stile, istruzioni nuove, ruoli senza palla): vedi engine/Stili.kt. */
    private val _piano = MutableStateFlow(PianoTattico.decodifica(prefs.getString("piano_tattico", "")))
    val piano: StateFlow<PianoTattico> = _piano
    fun setPiano(p: PianoTattico) { _piano.value = p; prefs.edit().putString("piano_tattico", p.codifica()).apply() }
    /** Sceglie uno stile: imposta pressing, linea, ampiezza, fasce, schema e le istruzioni nuove; i ruoli senza palla restano. */
    fun applicaStile(s: StileTattico, chiedi: Boolean = true) {
        prefs.edit().putString("stile_preferito", s.name).apply()   // 21/12: mostrato nel profilo allenatore
        setPressing(s.pressing); setLine(s.linea); setAmpiezza(s.ampiezza)
        if (s != StileTattico.TABULA_RASA) { setFasce(s.fasce); setSchemaPiazzati(s.schema) }
        setPiano(s.pianoCompleto(_piano.value.ruoliNonPoss))
        if (chiedi) viewModelScope.launch(gestoreErrori) { chiediCambi() }
    }
    /** Istruzione per singolo giocatore: accende o spegne (toglie le altre dello stesso gruppo). */
    fun setIstrGiocatore(p: Player, i: it.androcalcio.engine.IstrGiocatore) { setPiano(_piano.value.conIstruzione(p.id, i)) }

    /** Le 4 squadre più storiche e forti di ogni nazione (vedi StiliAi.grandi), lette una volta. */
    @Volatile private var grandiSquadre: Set<Long>? = null
    private suspend fun grandi(): Set<Long> = grandiSquadre ?: StiliAi.grandi(dao.allTeams()).also { grandiSquadre = it }
    /** Piano tattico di una squadra AI: uno degli 11 stili classici, scelto dallo stile dell'allenatore e dalla rosa. */
    private fun pianoAi(t: Team, rosa: List<Player>, staffBy: Map<Long, List<it.androcalcio.data.Staff>>, gr: Set<Long>): PianoTattico =
        StiliAi.scegli(t.id, Staffing.stile(staffBy, t.id), rosa, t.id in gr).pianoCompleto()

    /** Ruolo senza palla di un giocatore ("" = come in possesso). */
    fun setRuoloSenzaPalla(p: Player, ruolo: String) { setPiano(_piano.value.conRuoloSenzaPalla(p.id, ruolo.ifEmpty { null })) }

    private val _fasce = MutableStateFlow(Fasce.values()[prefs.getInt("fasce", Fasce.MISTO.ordinal).coerceIn(0, Fasce.values().size - 1)])
    val fasce: StateFlow<Fasce> = _fasce
    fun setFasce(f: Fasce) { _fasce.value = f; prefs.edit().putInt("fasce", f.ordinal).apply() }
    private val _schemaPiazzati = MutableStateFlow(SchemaPiazzati.values()[prefs.getInt("schema_piazzati", 0).coerceIn(0, SchemaPiazzati.values().size - 1)])
    val schemaPiazzati: StateFlow<SchemaPiazzati> = _schemaPiazzati
    fun setSchemaPiazzati(s: SchemaPiazzati) { _schemaPiazzati.value = s; prefs.edit().putInt("schema_piazzati", s.ordinal).apply() }
    /** Calci piazzati personalizzati (miglioria 7): null = non usati. */
    private val _piazzati = MutableStateFlow(it.androcalcio.engine.PiazzatiPersonali.Piano.decodifica(prefs.getString("piazzati_personali", null)))
    val piazzati: StateFlow<it.androcalcio.engine.PiazzatiPersonali.Piano?> = _piazzati
    fun setPiazzati(p: it.androcalcio.engine.PiazzatiPersonali.Piano?) {
        _piazzati.value = p; prefs.edit().putString("piazzati_personali", p?.codifica()).apply()
    }
    /** Posizioni per fase trascinate sulla lavagna tattica (Marco 09/12): contano in partita e nel motore. */
    private val _posizioniFase = MutableStateFlow(it.androcalcio.engine.PosizioniFase.Piano.decodifica(prefs.getString("posizioni_fase", null)))
    val posizioniFase: StateFlow<it.androcalcio.engine.PosizioniFase.Piano> = _posizioniFase
    fun setPosizioniFase(p: it.androcalcio.engine.PosizioniFase.Piano) {
        _posizioniFase.value = p; prefs.edit().putString("posizioni_fase", p.codifica()).apply()
    }
    fun liveAmpiezza(a: Ampiezza) { val i = _live.value ?: return; i.m.setAmpiezza(i.userHome, a); bump() }

    /** Cambio programmato: 0 = spento, altrimenti il minuto (60, 70, 80) in cui scatta un cambio automatico. */
    private val _cambioPronto = MutableStateFlow(prefs.getInt("cambio_pronto", 0))
    val cambioPronto: StateFlow<Int> = _cambioPronto
    fun setCambioPronto(m: Int) { _cambioPronto.value = m; prefs.edit().putInt("cambio_pronto", m).apply() }

    /** Cambi con condizioni (stanco, ammonito, sotto, sopra): maschera di bit di CambiCondizioni, 0 = spento. */
    private val _cambioCond = MutableStateFlow(prefs.getInt("cambio_cond", 0))
    val cambioCond: StateFlow<Int> = _cambioCond
    fun setCambioCond(c: Int) { _cambioCond.value = c; prefs.edit().putInt("cambio_cond", c).apply() }

    private val _temaNero = MutableStateFlow(prefs.getInt("tema_scelto", if (prefs.getBoolean("tema_nero", false)) 1 else AC.PREFERENZA_PREDEFINITA))
    /** 0 = blu, 1 = nero, 2 = chiaro. */
    val temaNero: StateFlow<Int> = _temaNero
    /** Tema nero: sfondo nero puro, sugli schermi OLED consuma meno batteria. */
    fun setTemaNero(v: Int) { prefs.edit().putInt("tema_scelto", v).putBoolean("tema_nero", v == 1).apply(); _temaNero.value = v; AC.tema = AC.daPreferenza(v) }

    fun setLine(l: DefLine) { _line.value = l; prefs.edit().putInt("linea", l.ordinal).apply() }
    private val _trappola = MutableStateFlow(prefs.getBoolean("trappola", false))
    /** Trappola del fuorigioco: vale solo con la linea alta. */
    val trappola: StateFlow<Boolean> = _trappola
    fun setTrappola(b: Boolean) { _trappola.value = b; prefs.edit().putBoolean("trappola", b).apply() }

    fun setMentality(m: Mentality) {
        _mentality.value = m
        prefs.edit().putInt("mentalita", m.ordinal).apply()
    }

    private val _season = MutableStateFlow(seasonName(prefs.getInt("season_year", 2026)))
    val season: StateFlow<String> = _season

    /** Movimenti della stagione in corso della tua squadra (per il bilancio di stagione). */
    val movimentiStagione: StateFlow<List<Movimento>> =
        combine(selectedTeam, _season) { t, s -> t to s }
            .flatMapLatest { (t, s) -> if (t == null) flowOf(emptyList()) else dao.movimentiStagione(t.id, s) }
            .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    private fun key(t: Team) = "${t.nazione}|${t.campionato}"

    /** Consigli dell'allenatore in seconda: undici in forma e notizie sul prossimo avversario. */
    val assistantAdvice: StateFlow<AssistantCoach.Advice?> by lazy {
        combine(selectedTeam, matches, cupMatches, players) { t, ms, coppe, _ -> t to (ms + coppe) }
            .map { (t, ms) -> if (t == null) null else buildAssistantAdvice(t, ms) }
            .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    }

    private suspend fun buildAssistantAdvice(me: Team, ms: List<MatchResult>): AssistantCoach.Advice {
        val vice = dao.staffOnce(me.id).firstOrNull { it.role == Staffing.ASSISTENTE }
        val mine = dao.playersOnce(me.id)
        val f = _formation.value
        val xi = AssistantCoach.startingXI(mine, f)
        val prossima = Turni.prossima(ms, me.id, Cup.superKey(me.nazione))
        val opp = prossima?.let { m -> dao.team(if (m.homeTeamId == me.id) m.awayTeamId else m.homeTeamId) }
        val notes = if (opp == null) emptyList() else AssistantCoach.opponentNotes(
            opp, dao.playersOnce(opp.id), mine,
            dao.staffOnce(opp.id).firstOrNull { it.role == Staffing.ALLENATORE }?.skill ?: Staffing.NEUTRAL,
            dao.staffOnce(me.id).firstOrNull { it.role == Staffing.ALLENATORE }?.skill ?: Staffing.NEUTRAL,
            f
        )
        val oppSchema = opp?.let { schemaAbituale(it.id) }
        val oppXI = if (opp == null || oppSchema == null) emptyList()
            else AssistantCoach.startingXI(dao.playersOnce(opp.id), oppSchema)
        val miaStile = Staffing.stile(mapOf(me.id to dao.staffOnce(me.id)), me.id)
        val consiglio = if (opp == null) null else AssistantCoach.tattica(
            dao.playersOnce(opp.id), mine, opp.id,
            dao.staffOnce(opp.id).firstOrNull { it.role == Staffing.ALLENATORE }?.skill ?: Staffing.NEUTRAL,
            dao.staffOnce(me.id).firstOrNull { it.role == Staffing.ALLENATORE }?.skill ?: Staffing.NEUTRAL,
            f, miaStile
        )
        return AssistantCoach.Advice(
            assistantName = vice?.name,
            xi = if (vice == null) emptyList() else xi,
            xiNotes = if (vice == null) emptyList() else AssistantCoach.xiNotes(mine, xi),
            opponent = opp?.name,
            opponentNotes = if (vice == null) emptyList() else notes,
            tattica = if (vice == null) null else consiglio?.first,
            tatticaNota = if (vice == null) null else consiglio?.second,
            opponentXI = oppXI,
            opponentSchema = oppSchema,
            ex = if (opp == null) emptyList() else exContro(me, opp, dao.playersOnce(opp.id)),
            opponentMedia = if (oppXI.isEmpty()) 0 else oppXI.map { it.overall }.average().toInt(),
            studioAvversario = if (vice == null || opp == null || oppSchema == null) emptyList() else ViceAvversario.tutti(
                mine, dao.playersOnce(opp.id), oppSchema, f,
                dao.staffOnce(me.id).firstOrNull { it.role == Staffing.ALLENATORE }?.skill ?: Staffing.NEUTRAL,
                dao.staffOnce(opp.id).firstOrNull { it.role == Staffing.ALLENATORE }?.skill ?: Staffing.NEUTRAL) +
                listOfNotNull(AbitudiniRigori.consiglioVice(oppXI.ifEmpty { dao.playersOnce(opp.id) },
                    dao.staffOnce(me.id).firstOrNull { it.role == Staffing.ANALISTA }?.skill ?: -1)
                    ?.let { ViceTattico.Consiglio(it, 1, null) })   // lavoro 96: rigori dall'analista
        )
    }

    val matches: StateFlow<List<MatchResult>> =
        combine(selectedTeam, _season) { t, s -> t to s }
            .flatMapLatest { (t, s) ->
                if (t == null) flowOf(emptyList()) else dao.matches(key(t), s)
            }
            .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Amichevoli di precampionato della tua squadra (stagione corrente). */
    val friendlyMatches: StateFlow<List<MatchResult>> =
        combine(selectedTeam, _season) { t, s -> t to s }
            .flatMapLatest { (t, s) ->
                if (t == null) flowOf(emptyList()) else dao.matches(Friendlies.key(t.id), s)
            }
            .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Coppa nazionale della tua squadra (tutte le divisioni della nazione). */
    val cupMatches: StateFlow<List<MatchResult>> =
        combine(selectedTeam, _season) { t, s -> t to s }
            .flatMapLatest { (t, s) ->
                if (t == null) flowOf(emptyList())
                else combine(listOf(dao.matches(Cup.key(t.nazione), s), dao.matches(Cup.superKey(t.nazione), s)) +
                    CoppeEuropee.Coppa.values().map { dao.matches(CoppeEuropee.key(it), s) }) { v ->
                    v[0] + v[1] + v.drop(2).flatMap { l -> l.filter { it.homeTeamId == t.id || it.awayTeamId == t.id } }
                }
            }
            .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private fun avvio2() {
        viewModelScope.launch(gestoreErrori) {
            combine(selectedTeam.filterNotNull(), _season) { t, s -> t to s }.collect { (t, s) ->
                val k = key(t)
                if (dao.fixtureCount(k, s) == 0) {
                    val ids = dao.teamsOfLeague(t.nazione, t.campionato).map { it.id }
                    dao.insertMatches(Fixtures.generate(ids, s, k))
                }
                val ck = Cup.key(t.nazione)
                if (dao.fixtureCount(ck, s) == 0) {
                    val nation = dao.allTeams().filter { it.nazione == t.nazione }.map { it.id }
                    dao.insertMatches(Cup.firstStage(nation, s, ck, kotlin.random.Random.Default, t.nazione))
                }
                assicuraCoppeEuropee(s)
            }
        }
    }

    // ---- Coppe europee ----------------------------------------------------------------------------

    /** Qualificate e sorteggi della stagione: se mancano, li crea (alla prima stagione per forza delle squadre). */
    private suspend fun assicuraCoppeEuropee(s: String) {
        val teams = dao.allTeams().filter { !AllStar.isAllStar(it) }
        val forza = strengthOf()
        var q = dao.stato("eu_q_$s")
        if (q == null) {
            // v0.9: le sudamericane (solo carriere nuove) si aggiungono alle europee
            q = CoppeEuropee.encodeQualificate(CoppeEuropee.qualificateIniziali(teams, forza) +
                CoppaSudamericana.qualificateIniziali(teams, forza))
            dao.setStato(Stato("eu_q_$s", q))
        }
        val dec = CoppeEuropee.decodeQualificate(q)
        val byId = teams.associateBy { it.id }
        val naz = teams.associate { it.id to it.nazione }
        val rng = kotlin.random.Random.Default
        CoppeEuropee.Coppa.values().forEach { c ->
            val key = CoppeEuropee.key(c)
            if (dao.fixtureCount(key, s) != 0) return@forEach
            val ids = dec[c].orEmpty().filter { it in byId }
            if (ids.size < 4) return@forEach
            if (c.conGironi) {
                val g = CoppeEuropee.sorteggiaGironi(ids, naz, forza, rng)
                dao.setStato(Stato("eu_gironi_${s}_${c.sigla}", CoppeEuropee.encodeGironi(g)))
                dao.insertMatches(CoppeEuropee.partiteGironi(g, s, key))
            } else dao.insertMatches(CoppeEuropee.primoTurno(ids, forza, s, key, rng))
        }
    }

    /** Supplementari e rigori dei turni a eliminazione, poi sorteggia il turno successivo. */
    private suspend fun avanzaEuropa(s: String) {
        val teams = dao.allTeams().associateBy { it.id }
        val forza = strengthOf()
        val rng = kotlin.random.Random.Default
        CoppeEuropee.Coppa.values().forEach { c ->
            val key = CoppeEuropee.key(c)
            var tutte = dao.matchesOnce(key, s)
            if (tutte.isEmpty()) return@forEach
            val cin = ciniciRigori(tutte.filter { it.played && it.homePens < 0 })
            val ch = tutte.filter { it.played && it.homePens < 0 }.mapNotNull { m ->
                CoppeEuropee.finalizza(m, tutte, rng, cin).takeIf { it != m }
            }
            if (ch.isNotEmpty()) { dao.updateMatches(ch); tutte = dao.matchesOnce(key, s) }
            val gironi = CoppeEuropee.decodeGironi(dao.stato("eu_gironi_${s}_${c.sigla}"))
            val nx = CoppeEuropee.prossimoTurno(c, tutte, gironi, teams, forza, s, rng)
            if (nx.isNotEmpty()) dao.insertMatches(nx)
        }
    }

    private class EsitoEuropa(val partite: Map<CoppeEuropee.Coppa, List<MatchResult>>, val premio: Long, val fase: String?)

    /** Chiusura stagione: gioca tutte le partite europee rimaste e calcola premio e fase della tua squadra. */
    private suspend fun simulaEuropa(
        s: String, teamsNow: List<Team>, me: Team, cache: HashMap<Long, List<Player>>,
        staffBy: Map<Long, List<Staff>>, rng: kotlin.random.Random, statAcc: HashMap<Long, PlayerStat>,
        strength: Map<Long, Double>
    ): EsitoEuropa {
        assicuraCoppeEuropee(s)
        val byTeam = teamsNow.associateBy { it.id }
        for (giro in 0 until 40) {
            val pending = CoppeEuropee.Coppa.values().flatMap { c -> dao.matchesOnce(CoppeEuropee.key(c), s) }
                .filter { !it.played }.sortedBy { it.round }
            if (pending.isEmpty()) break
            val done = pending.mapNotNull { m ->
                val h = byTeam[m.homeTeamId] ?: return@mapNotNull null
                val a = byTeam[m.awayTeamId] ?: return@mapNotNull null
                val r = simCupMatch(h, a, me, cache, staffBy, rng)
                accumulaStat(statAcc, s, h.id, a.id, r)
                m.copy(homeGoals = r.homeGoals, awayGoals = r.awayGoals, played = true)
            }
            if (done.isEmpty()) break
            dao.updateMatches(done)
            avanzaEuropa(s)
        }
        val partite = CoppeEuropee.Coppa.values().associateWith { dao.matchesOnce(CoppeEuropee.key(it), s) }
        val premio = partite.entries.sumOf { (c, p) -> CoppeEuropee.premio(c, p, me.id, strength) }
        val fase = partite.entries.firstNotNullOfOrNull { (c, p) ->
            CoppeEuropee.faseRaggiunta(p, me.id, strength).takeIf { it.isNotEmpty() }?.let { "${c.nome}: $it" }
        }
        return EsitoEuropa(partite, premio, fase)
    }

    /** Qualificate della stagione successiva: etichette per la classifica finale e Stato per i sorteggi. */
    private suspend fun qualificateEuropee(
        s: String, finals: Map<Pair<String, String>, List<it.androcalcio.engine.StandingRow>>,
        strength: Map<Long, Double>, europei: HashMap<Long, String>
    ) {
        // v0.9: nelle carriere con i paesi sudamericani nuovi si gioca la Coppa dei Campioni del Sud America
        val conSud = CoppaSudamericana.siGiocaNazioni(finals.keys.map { it.first })
        val primeDivisioni = CoppeEuropee.PRIME_DIVISIONI +
            (if (conSud) CoppaSudamericana.PRIME else mapOf("Brasile" to "Serie A", "Argentina" to "Primera"))
        val euQ = LinkedHashMap<Long, CoppeEuropee.Coppa>()
        primeDivisioni.forEach { (nazione, camp) ->
            val st = finals[nazione to camp] ?: return@forEach
            val ids = st.map { it.team.id }
            if (nazione in CoppeEuropee.PRIME_DIVISIONI) {
                val fin = Cup.finalMatch(dao.matchesOnce(Cup.key(nazione), s))
                val vinc = fin?.let { Cup.winnerOfTie(listOf(it), strength) }
                val perso = fin?.let { if (vinc == it.homeTeamId) it.awayTeamId else it.homeTeamId }
                euQ.putAll(CoppeEuropee.qualificate(nazione, ids, vinc, perso, finals.keys.any { it.first in CoppeEuropee.PAESI_NUOVI }))
            } else if (conSud) {
                euQ.putAll(CoppaSudamericana.qualificate(nazione, ids))
            } else {
                europei.putAll(Sudamericana.assegna(ids))
            }
        }
        europei.putAll(euQ.mapValues { it.value.nome })
        dao.setStato(Stato("eu_q_${seasonName(prefs.getInt("season_year", 2026) + 1)}", CoppeEuropee.encodeQualificate(euQ)))
    }

    /** Partite della coppa europea della tua squadra, finché ne ha ancora da giocare (altrimenti vuoto). */
    private suspend fun europaMia(t: Team, s: String): List<MatchResult> {
        val q = CoppeEuropee.decodeQualificate(dao.stato("eu_q_$s"))
        val c = CoppeEuropee.Coppa.values().firstOrNull { t.id in q[it].orEmpty() } ?: return emptyList()
        val tutte = dao.matchesOnce(CoppeEuropee.key(c), s)
        return if (tutte.any { !it.played && (it.homeTeamId == t.id || it.awayTeamId == t.id) }) tutte else emptyList()
    }

    /** Le squadre della tua nazione più gli avversari europei delle partite indicate. */
    private suspend fun squadreInGioco(t: Team, ms: List<MatchResult>): Map<Long, Team> {
        val ids = ms.flatMap { listOf(it.homeTeamId, it.awayTeamId) }.toSet()
        return dao.allTeams().filter { it.nazione == t.nazione || it.id in ids }.associateBy { it.id }
    }

    /** Forza di ogni squadra: media dei valori dei giocatori (usata solo per le parità di coppa). */
    private suspend fun strengthOf(): Map<Long, Double> =
        dao.allPlayers().groupBy { it.teamId }
            .mapValues { (_, ps) -> if (ps.isEmpty()) 0.0 else ps.map { it.overall }.average() }

    /** Squadre AI senza allenatore o preparatore: ne ricevono uno casuale (anche per i salvataggi esistenti). */
    private suspend fun ensureAiStaff(meId: Long) {
        // Vecchio psicologo "a livelli": diventa una figura dello staff con abilità pari al livello
        val livPsi = dao.statoInt("psicologo")
        if (livPsi > 0 && dao.staffOnce(meId).none { it.role == Staffing.PSICOLOGO }) {
            val sk = intArrayOf(0, 45, 65, 85)[livPsi.coerceIn(0, 3)]
            dao.insertStaffs(listOf(Staff(teamId = meId, role = Staffing.PSICOLOGO, name = it.androcalcio.engine.NomiStaff.genera(kotlin.random.Random.Default),
                skill = sk, salary = Relazioni.costoPsicologo(livPsi), contract = 2)))
            dao.setStatoInt("psicologo", 0, 0, 3)
        }
        val have = dao.allStaff().groupBy { it.teamId }
        val players = dao.allPlayers().groupBy { it.teamId }
        val rng = kotlin.random.Random.Default
        val add = dao.allTeams().filter { it.id != meId }.flatMap { t ->
            val attuale = have[t.id].orEmpty()
            val missing = Staffing.POSTI.filter { p -> attuale.none { Staffing.stessoPosto(it, p) } }
            val ps = players[t.id].orEmpty()
            if (missing.isEmpty() || ps.isEmpty()) emptyList()
            else Staffing.aiStaff(t.id, ps.map { it.overall }.average(), missing, rng)
        }
        if (add.isNotEmpty()) dao.insertStaffs(add)
    }

    private fun playRounds(all: Boolean) {
        lavoroLungo { runRounds(all, null); autoSalva() }
    }

    /** Testo della finestra "attendi" mentre si simula (null = nessuna attesa). */
    val attesa = MutableStateFlow<String?>(null)

    /**
     * Marco 20/12: "Simula partita" bloccava l'app. Dal lavoro 1 si giocano anche tutti gli altri campionati del mondo:
     * calcolo lungo che girava sul filo dello schermo (Android lo blocca). Ora gira in sottofondo, con una finestra
     * di attesa che impedisce di toccare due volte.
     */
    private fun lavoroLungo(testo: String = "Simulazione in corso…", blocco: suspend () -> Unit) {
        if (attesa.value != null) return
        attesa.value = testo
        viewModelScope.launch(Dispatchers.Default + gestoreErrori) {
            try { blocco() } finally { attesa.value = null }
        }
    }

    /** Gioca la prossima giornata (o tutte); skipId = la tua partita, giocata a parte dal vivo. */
    private suspend fun runRounds(all: Boolean, skipId: Long?, eventi: Boolean = !all, fino: Int? = null) {
        risolviMercato()
        run {
            val t = selectedTeam.value ?: return
            ensureAiStaff(t.id)
            val ms = dao.matchesOnce(key(t), _season.value) + dao.matchesOnce(Cup.key(t.nazione), _season.value) +
                europaMia(t, _season.value)
            val teamsById = squadreInGioco(t, ms)
            val staffBy = dao.allStaff().groupBy { it.teamId }
            var playedNow = 0
            val cache = HashMap<Long, List<Player>>()   // rose complete, aggiornate dopo ogni partita
            val lineupNotes = mutableListOf<String>()
            val formations = Formation.values()
            val rng = kotlin.random.Random.Default
            val goalsAcc = ArrayList<Goal>()
            val statAcc = HashMap<Long, PlayerStat>()
            val fatteMie = Migliorie.decodeFatte(dao.stato("migliorie_fatte"))
            val totaliLega = ms.filter { !Cup.isCup(it.round) }.maxOfOrNull { it.round } ?: 38
            val pratoMio = dao.statoInt(Prato.KEY)
            val oggiIntesa = oggiEpoch()
            val ultimoInf = Infortuni.leggiUltimo(dao.stato(Infortuni.KEY_ULTIMO))   // lavoro 111
            // Turni in ordine di calendario: giornata di campionato (domenica) o turno di coppa a metà settimana.
            // Senza "tutto" si gioca fino alla tua prossima partita compresa: i turni in cui non giochi passano da soli.
            val miaProssima = ms.filter { !it.played && (it.homeTeamId == t.id || it.awayTeamId == t.id) }.minOfOrNull { Turni.chiave(it) }
            val limite = if (all) Int.MAX_VALUE else (fino ?: miaProssima ?: Int.MAX_VALUE)
            val turni = ms.filter { !it.played }.map { Turni.chiave(it) }.distinct().sorted().filter { it <= limite }
            val rounds = ms.filter { !it.played && !Cup.isCup(it.round) && Turni.chiave(it) in turni }.map { it.round }.distinct()
            rounds.forEach { giocaDataU21(_season.value, it); giocaDataNazionali(_season.value, it) }   // U21 prima: il rientro vale per tutti
            val assentiPerTurno: Map<Int, Set<Long>> = rounds.associateWith { r ->
                dao.convocazioniData(_season.value, r).map { it.playerId }.toSet()
            }
            val votiNuovi = HashSet<Long>()
            for (m in ms.filter { !it.played && Turni.chiave(it) in turni && it.id != skipId }.sortedBy { Turni.chiave(it) }) {
                val h = teamsById[m.homeTeamId] ?: continue
                val a = teamsById[m.awayTeamId] ?: continue
                val hp = cache.getOrPut(h.id) { dao.playersOnce(h.id) }
                val ap = cache.getOrPut(a.id) { dao.playersOnce(a.id) }
                val assenti = if (Cup.isCup(m.round)) emptySet() else assentiPerTurno[m.round].orEmpty()
                val squalMie = Disciplina.decode(dao.stato("squal")).keys
                val hpD = hp.filter { it.id !in assenti && !(h.id == t.id && it.id in squalMie) }.let { if (h.id == t.id) conPremio(it) else it }
                val apD = ap.filter { it.id !in assenti && !(a.id == t.id && it.id in squalMie) }.let { if (a.id == t.id) conPremio(it) else it }
                if (h.id == t.id && hp.any { it.id in squalMie }) lineupNotes += "${hp.count { it.id in squalMie }} squalificati: oggi non giocano."
                if (a.id == t.id && ap.any { it.id in squalMie }) lineupNotes += "${ap.count { it.id in squalMie }} squalificati: oggi non giocano."

                if (h.id == t.id && hp.any { it.id in assenti }) lineupNotes += "${hp.count { it.id in assenti }} convocati in nazionale: oggi non giocano."
                if (a.id == t.id && ap.any { it.id in assenti }) lineupNotes += "${ap.count { it.id in assenti }} convocati in nazionale: oggi non giocano."
                val hL = if (h.id == t.id) Lineup.resolve(hpD, _formation.value) else null
                val aL = if (a.id == t.id) Lineup.resolve(apD, _formation.value) else null
                lineupNotes += hL?.notes.orEmpty() + aL?.notes.orEmpty()
                val condMeteo = condizioni(m.round, totaliLega, h, h.id == t.id, fatteMie, m.league)
                val r = MatchEngine.simulate(
                    h, hL?.xi ?: Medical.available(hpD), a, aL?.xi ?: Medical.available(apD),
                    if (hL != null) _formation.value else schemaInPartita(h.id, kotlin.random.Random.Default),
                    if (aL != null) _formation.value else schemaInPartita(a.id, kotlin.random.Random.Default),
                    Staffing.skill(staffBy, h.id, Staffing.ALLENATORE),
                    Staffing.skill(staffBy, a.id, Staffing.ALLENATORE),
                    homeMent = if (h.id == t.id) _mentality.value else null,
                    awayMent = if (a.id == t.id) _mentality.value else null,
                    homeBench = hL?.let { l -> val dentro = l.xi.map { it.id }.toSet(); Medical.available(hpD).filter { it.id !in dentro } },
                    awayBench = aL?.let { l -> val dentro = l.xi.map { it.id }.toSet(); Medical.available(apD).filter { it.id !in dentro } },
                    homePress = if (h.id == t.id) _pressing.value else null,
                    awayPress = if (a.id == t.id) _pressing.value else null,
                    homeLine = if (h.id == t.id) _line.value else null,
                    awayLine = if (a.id == t.id) _line.value else null,
                    homeAmp = if (h.id == t.id) _ampiezza.value else Ampiezza.NORMALE,
                    awayAmp = if (a.id == t.id) _ampiezza.value else Ampiezza.NORMALE,
                    homeStile = if (h.id == t.id) null else Staffing.stile(staffBy, h.id),
                    awayStile = if (a.id == t.id) null else Staffing.stile(staffBy, a.id),
                    meteoGol = condMeteo.fattoreGol() * (if (h.id == t.id) Prato.fattore(pratoMio) else 1.0),
                    meteo = condMeteo,
                    homeTrap = h.id == t.id && _trappola.value, awayTrap = a.id == t.id && _trappola.value,
                    homePiano = if (h.id == t.id) _piano.value else pianoAi(h, hL?.xi ?: Medical.available(hpD), staffBy, grandi()),
                    awayPiano = if (a.id == t.id) _piano.value else pianoAi(a, aL?.xi ?: Medical.available(apD), staffBy, grandi()),
                    homeIntesa = intesaOggi(h.id, oggiIntesa), awayIntesa = intesaOggi(a.id, oggiIntesa),
                    homeIstr = if (h.id == t.id) istruzioniDi(t.id) else Istruzioni.Dati(),
                    awayIstr = if (a.id == t.id) istruzioniDi(t.id) else Istruzioni.Dati()
                )
                dao.updateMatch(m.copy(homeGoals = r.homeGoals, awayGoals = r.awayGoals, played = true))
                // Voti di tutti i giocatori scesi in campo: servono al prezzo di mercato (forma recente)
                for (g in hp + ap) if (g.id in r.homePlayed || g.id in r.awayPlayed) {
                    Market.registraVoto(g.id, r.playerRatings[g.id] ?: 6.0); votiNuovi += g.id
                }
                if (h.id == t.id || a.id == t.id) registraPartita(t, if (h.id == t.id) a else h, h.id == t.id, r)
                val giornoIntesa = if (Turni.eCampionato(Turni.chiave(m))) DateGiornate.data(DateGiornate.anno(_season.value), m.round).toEpochDay() else oggiIntesa
                aggiornaIntesa(h.id, r, r.homePlayed, hp, giornoIntesa)
                aggiornaIntesa(a.id, r, r.awayPlayed, ap, giornoIntesa)
                playedNow++
                accumulaStat(statAcc, _season.value, h.id, a.id, r)
                goalsAcc += r.events.filter { it.type == EventType.GOAL && it.playerId != 0L }.map {
                    Goal(season = _season.value, league = m.league, round = m.round,
                        teamId = if (it.home) m.homeTeamId else m.awayTeamId, playerId = it.playerId)
                }
                val prevenzione = Migliorie.effetti(fatteMie).infortuniPct + Difficolta.prevenzioneExtra(_opzioni.value.difficolta, profiloPersonalizzato()).coerceAtLeast(0)
                // lavoro 111: giorni di stop passati dall'ultima volta per ciascuna squadra (la tua li scala ogni giorno)
                val giornoM = Turni.data(DateGiornate.anno(_season.value), Turni.chiave(m)).toEpochDay()
                cache[h.id] = Medical.afterMatch(hp, r.homePlayed, Staffing.cura(staffBy, h.id), rng,
                    planFor(h.id, t.id), Staffing.skill(staffBy, h.id, Staffing.ALLENATORE), Infortuni.giorniDa(ultimoInf, h.id, giornoM))
                    .let { if (h.id == t.id) infortunioExtra(hp, Migliorie.prevenzione(hp, it, prevenzione, rng), r.homePlayed, rng) else it }.also { accrueInsurance(h.id, hp, it); registraInfortuni(h.id, hp, it) }
                cache[a.id] = Medical.afterMatch(ap, r.awayPlayed, Staffing.cura(staffBy, a.id), rng,
                    planFor(a.id, t.id), Staffing.skill(staffBy, a.id, Staffing.ALLENATORE), Infortuni.giorniDa(ultimoInf, a.id, giornoM))
                    .let { if (a.id == t.id) infortunioExtra(ap, Migliorie.prevenzione(ap, it, prevenzione, rng), r.awayPlayed, rng) else it }.also { accrueInsurance(a.id, ap, it); registraInfortuni(a.id, ap, it) }
            }
            // Lavoro 1: negli stessi giorni si giocano anche gli altri campionati e le altre coppe
            turni.maxOrNull()?.let { giocaAltreCompetizioni(t, it, cache, staffBy, ultimoInf, statAcc, goalsAcc, votiNuovi, rng) }
            scriviGiocatori(cache.values.flatten())
            dao.setStato(Stato(Infortuni.KEY_ULTIMO, Infortuni.scriviUltimo(ultimoInf)))
            dao.setStati(votiNuovi.mapNotNull { id -> Market.formaVoti[id]?.let { Stato(Forma.key(id), it) } })
            dao.insertGoals(goalsAcc)
            salvaStatistiche(_season.value, statAcc)
            turni.maxOfOrNull { Turni.data(DateGiornate.anno(_season.value), it).toEpochDay() }?.let {
                avanzaCantieri(it, t.id, turni.count { k -> Turni.eCampionato(k) } * 7)
            }
            ms.filter { !it.played && Turni.chiave(it) in turni && it.id != skipId && (it.homeTeamId == t.id || it.awayTeamId == t.id) }
                .forEach { m0 -> dao.match(m0.id)?.let { dopoMiaPartita(t.id, it, evento = eventi) } }
            if (lineupNotes.isNotEmpty()) _notice.value = lineupNotes.distinct().joinToString("\n")
            // Coppa: supplementari e rigori nelle parità, poi il turno successivo se è finito
            finalizeCup(t.nazione, _season.value, rng)
            val ck = Cup.key(t.nazione)
            dao.insertMatches(Cup.nextStage(dao.matchesOnce(ck, _season.value), teamsById.values.toList(),
                strengthOf(), _season.value, ck, t.nazione, kotlin.random.Random.Default))
            avanzaEuropa(_season.value)
            // I turni di coppa sorteggiati adesso possono cadere prima del limite: si continua finché c'è qualcosa da giocare
            if (playedNow > 0) runRounds(all, skipId, eventi, if (all) null else limite)
        }
    }

    /**
     * Lavoro 1 (Marco 15/12, "simulazione completa"): gioca con il motore vero, fino al turno [limite] compreso,
     * le partite di tutti gli altri campionati (anche le altre divisioni della tua nazione), delle coppe nazionali
     * delle altre nazioni e delle coppe continentali in cui non sei (o non sei più). Sorteggia i turni dopo.
     * Le giornate oltre l'ultima tua le gioca la chiusura, che trova già giocate tutte le altre. `closeSeason` non cambia.
     */
    private suspend fun giocaAltreCompetizioni(
        me: Team, limite: Int, cache: HashMap<Long, List<Player>>, staffBy: Map<Long, List<Staff>>,
        ultimoInf: MutableMap<Long, Long>, statAcc: HashMap<Long, PlayerStat>, goalsAcc: MutableList<Goal>,
        votiNuovi: MutableSet<Long>, rng: kotlin.random.Random
    ) {
        val s = _season.value
        val anno = DateGiornate.anno(s)
        val squadre = dao.allTeams().filter { !AllStar.isAllStar(it) }
        val byId = squadre.associateBy { it.id }
        val leghe = squadre.groupBy { it.nazione to it.campionato }.filterKeys { it != (me.nazione to me.campionato) }
        val nazioni = squadre.map { it.nazione }.distinct().filter { it != me.nazione }
        for ((nc, ts) in leghe) {
            val k = "${nc.first}|${nc.second}"
            if (dao.fixtureCount(k, s) == 0) dao.insertMatches(Fixtures.generate(ts.map { it.id }, s, k))
        }
        for (n in nazioni) {
            val ck = Cup.key(n)
            if (dao.fixtureCount(ck, s) == 0)
                dao.insertMatches(Cup.firstStage(squadre.filter { it.nazione == n }.map { it.id }, s, ck, rng, n))
        }
        val chiavi = leghe.keys.map { "${it.first}|${it.second}" } + nazioni.map { Cup.key(it) } +
            CoppeEuropee.Coppa.values().map { CoppeEuropee.key(it) }
        val forza = strengthOf()
        for (giro in 0 until 12) {   // nuovi turni di coppa sorteggiati possono cadere prima del limite
            val daGiocare = chiavi.flatMap { dao.matchesOnce(it, s) }
                .filter { !it.played && it.homeTeamId != me.id && it.awayTeamId != me.id && Turni.chiave(it) <= limite }
                .sortedBy { Turni.chiave(it) }
            if (daGiocare.isEmpty()) break
            val giornate = daGiocare.filter { !Cup.isCup(it.round) }.map { it.round }.distinct()
            giornate.forEach { giocaDataU21(s, it); giocaDataNazionali(s, it) }
            val assentiPer = giornate.associateWith { r -> dao.convocazioniData(s, r).map { it.playerId }.toSet() }
            val fatte = ArrayList<MatchResult>()
            for (m in daGiocare) {
                val h = byId[m.homeTeamId] ?: continue
                val a = byId[m.awayTeamId] ?: continue
                val hp = cache.getOrPut(h.id) { dao.playersOnce(h.id) }
                val ap = cache.getOrPut(a.id) { dao.playersOnce(a.id) }
                val assenti = if (Cup.isCup(m.round)) emptySet() else assentiPer[m.round].orEmpty()
                val hx = Medical.available(hp.filter { it.id !in assenti })
                val ax = Medical.available(ap.filter { it.id !in assenti })
                val r = simChiusura(h, a, me, hx, ax, null, null, staffBy)
                fatte += m.copy(homeGoals = r.homeGoals, awayGoals = r.awayGoals, played = true)
                for (g in hp + ap) if (g.id in r.homePlayed || g.id in r.awayPlayed) {
                    Market.registraVoto(g.id, r.playerRatings[g.id] ?: 6.0); votiNuovi += g.id
                }
                accumulaStat(statAcc, s, h.id, a.id, r)
                goalsAcc += r.events.filter { it.type == EventType.GOAL && it.playerId != 0L }.map {
                    Goal(season = s, league = m.league, round = m.round,
                        teamId = if (it.home) m.homeTeamId else m.awayTeamId, playerId = it.playerId)
                }
                val giornoM = Turni.data(anno, Turni.chiave(m)).toEpochDay()
                cache[h.id] = Medical.afterMatch(hp, r.homePlayed, Staffing.cura(staffBy, h.id), rng, null,
                    Staffing.skill(staffBy, h.id, Staffing.ALLENATORE), Infortuni.giorniDa(ultimoInf, h.id, giornoM))
                    .also { accrueInsurance(h.id, hp, it) }
                cache[a.id] = Medical.afterMatch(ap, r.awayPlayed, Staffing.cura(staffBy, a.id), rng, null,
                    Staffing.skill(staffBy, a.id, Staffing.ALLENATORE), Infortuni.giorniDa(ultimoInf, a.id, giornoM))
                    .also { accrueInsurance(a.id, ap, it) }
            }
            if (fatte.isEmpty()) break
            dao.updateMatches(fatte)
            for (n in nazioni) {
                finalizeCup(n, s, rng)
                val ck = Cup.key(n)
                dao.insertMatches(Cup.nextStage(dao.matchesOnce(ck, s), squadre.filter { it.nazione == n }, forza, s, ck, n, rng))
            }
            avanzaEuropa(s)
        }
    }

    fun playNextRound() { lavoroLungo { if (prontoPerLaPartita()) { runRounds(false, null); autoSalva() } } }

    /** Simula giornata per giornata fino al turno [fino] compreso (senza eventi a scelta lungo la strada). */
    fun simulaFino(fino: Int) {
        lavoroLungo {
            val t = selectedTeam.value ?: return@lavoroLungo
            var giocate = 0
            while (giocate < 60) {
                val ms = dao.matchesOnce(key(t), _season.value) + dao.matchesOnce(Cup.key(t.nazione), _season.value) +
                    europaMia(t, _season.value)
                val prossimo = ms.filter { !it.played && (it.homeTeamId == t.id || it.awayTeamId == t.id) }
                    .minOfOrNull { Turni.chiave(it) } ?: break
                if (prossimo > Turni.finoAGiornata(fino)) break
                runRounds(false, null, eventi = false); giocate++
            }
            autoSalva()
            _notice.value = listOfNotNull(_notice.value, "Simulate $giocate giornate.").joinToString("\n")
        }
    }

    // ---- Migliorie di stadio e centro sportivo ----
    data class MigliorieStato(val fatte: Set<String> = emptySet(), val cantieri: Map<String, Int> = emptyMap(),
                              val incassoStagione: Long = 0L, val incassoPerPosto: Double = 0.0,
                              val attesaEventi: Map<Iniziative.Categoria, Int> = emptyMap(),
                              val macchinari: Set<String> = emptySet(),
                              val oggi: Long = 0L)
    private val _migliorie = MutableStateFlow(MigliorieStato())
    val migliorie: StateFlow<MigliorieStato> = _migliorie

    private suspend fun caricaMigliorie() {
        val t = selectedTeam.value
        val stagione = if (t == null) 0L else Economia.incassoStadio(t.stadiumCapacity, t.ticketPrice, 0.5, 20)
        val perPosto = if (t == null || t.stadiumCapacity <= 0) 0.0 else stagione.toDouble() / t.stadiumCapacity
        _migliorie.value = MigliorieStato(Migliorie.decodeFatte(dao.stato("migliorie_fatte")),
            Migliorie.decodeCantieri(dao.stato("migliorie_cantieri")), stagione, perPosto,
            if (t == null) emptyMap() else attesaEventi(t), Macchinari.decode(dao.stato(Macchinari.KEY)), oggiEpoch())
    }

    /** Macchinari del giardiniere (Marco 07/12): si pagano una volta dal budget, migliorano il prato o accorciano i cantieri. */
    fun compraMacchinario(id: String) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val mc = Macchinari.trova(id) ?: return@launch
            val possedute = Macchinari.decode(dao.stato(Macchinari.KEY))
            if (id in possedute) { _notice.value = "${mc.nome}: ce l'hai già."; return@launch }
            val t = dao.team(me.id)
            if (t.budget < mc.costo) { _notice.value = "${mc.nome}: budget insufficiente."; return@launch }
            dao.updateTeam(t.copy(budget = t.budget - mc.costo))
            registra(t.id, "Macchinario: ${mc.nome}", -mc.costo, t.budget - mc.costo)
            dao.setStato(Stato(Macchinari.KEY, Macchinari.encode(possedute + id)))
            _notice.value = "Comprato: ${mc.nome}. ${mc.descr}."
            caricaMigliorie(); refreshClub()
        }
    }

    private suspend fun attesaEventi(t: Team): Map<Iniziative.Categoria, Int> {
        val ultime = Iniziative.decode(dao.stato(Iniziative.KEY))
        val oggi = oggiEpoch()
        return Iniziative.Categoria.values().associateWith { c -> Iniziative.attesa(ultime[c], oggi) }
    }

    /** Organizza un evento del club: costo o incasso subito, effetti su tifosi e morale. */
    fun organizzaEvento(id: String) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val e = Iniziative.trova(id) ?: return@launch
            val t = dao.team(me.id)
            val attesa = attesaEventi(t)[e.categoria] ?: 0
            if (attesa > 0) { _notice.value = "${e.categoria.nome}: riprova tra $attesa giorni."; return@launch }
            val soldi = Iniziative.soldi(e, Sponsors.fama(dao.statoInt(StatoKeys.TIFOSI), dao.statoInt(StatoKeys.REPUTAZIONE)))
            if (soldi < 0 && t.budget < -soldi) { _notice.value = "${e.nome}: budget insufficiente."; return@launch }
            dao.updateTeam(t.copy(budget = t.budget + soldi))
            registra(t.id, "Evento: ${e.nome}", soldi, t.budget + soldi)
            if (e.tifosi != 0) dao.setStatoInt(StatoKeys.TIFOSI, (dao.statoInt(StatoKeys.TIFOSI) + e.tifosi).coerceIn(0, 100))
            if (e.morale != 0) dao.updatePlayers(dao.playersOnce(t.id).map { p -> p.copy(morale = (p.morale + e.morale).coerceIn(0, 100)) })
            val ultime = Iniziative.decode(dao.stato(Iniziative.KEY))
            dao.setStato(Stato(Iniziative.KEY,
                Iniziative.encode(ultime + (e.categoria to oggiEpoch().toInt()))))
            _notice.value = "${e.nome}: fatto!"
            caricaMigliorie(); refreshClub()
        }
    }

    fun aggiornaMigliorie() { viewModelScope.launch(Dispatchers.IO + gestoreErrori) { caricaMigliorie() } }

    // ---- Stadio personale (v0.7) ----
    data class StadioStato(
        val nome: String = "", val colore: Int = 0, val capienza: Int = 0, val prezzoBase: Int = 0,
        val stime: List<StadioPersonale.StimaSettore> = emptyList(), val atmosfera: Int = 50,
        val bonusStrutture: Int = 0, val bonusCurva: Int = 0, val fatte: Set<String> = emptySet(),
        val cantieri: Map<String, Int> = emptyMap(), val manutenzioneAnno: Long = 0L, val abbonatiPct: Int = 0, val oggi: Long = 0L
    )
    /** Una coppa europea: gironi (solo Campioni) e tutte le partite finora sorteggiate. */
    data class EuropaCoppa(val coppa: CoppeEuropee.Coppa, val gironi: List<List<Long>>, val partite: List<MatchResult>)
    data class EuropaStato(val stagione: String = "", val coppe: List<EuropaCoppa> = emptyList(), val mia: CoppeEuropee.Coppa? = null)
    private val _europa = MutableStateFlow(EuropaStato())
    val europa: StateFlow<EuropaStato> = _europa

    fun aggiornaEuropa() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val t = selectedTeam.value ?: return@launch
            val s = _season.value
            assicuraCoppeEuropee(s)
            val q = CoppeEuropee.decodeQualificate(dao.stato("eu_q_$s"))
            _europa.value = EuropaStato(s, CoppeEuropee.Coppa.values().map { c ->
                EuropaCoppa(c, CoppeEuropee.decodeGironi(dao.stato("eu_gironi_${s}_${c.sigla}")),
                    dao.matchesOnce(CoppeEuropee.key(c), s))
            }, CoppeEuropee.Coppa.values().firstOrNull { t.id in q[it].orEmpty() })
        }
    }

    private val _stadio = MutableStateFlow(StadioStato())
    val stadio: StateFlow<StadioStato> = _stadio

    private suspend fun caricaStadio() {
        val t0 = selectedTeam.value ?: return
        val t = dao.team(t0.id)
        val fatte = Migliorie.decodeFatte(dao.stato("migliorie_fatte"))
        val prezzi = Abbonamenti.decode(dao.stato("prezzi"))
        val tifosi = dao.statoInt(StatoKeys.TIFOSI)
        val stime = StadioPersonale.stime(t.stadiumCapacity, t.ticketPrice, 0.5, tifosi, prezzi, fatte)
        val rc = stime.firstOrNull { it.settore.id == "curva" }?.riempimento ?: 0.7
        val base = Atmosfera.valore(tifosi, true, t.stadiumCapacity)
        _stadio.value = StadioStato(
            nome = dao.stato(StadioPersonale.KEY_NOME)?.takeIf { it.isNotBlank() } ?: StadioPersonale.nomePredefinito(t.name),
            colore = dao.statoInt(StadioPersonale.KEY_COLORE), capienza = t.stadiumCapacity, prezzoBase = t.ticketPrice,
            stime = stime, atmosfera = StadioPersonale.atmosfera(base, fatte, rc),
            bonusStrutture = StadioPersonale.bonusStrutture(fatte), bonusCurva = StadioPersonale.bonusCurva(rc),
            fatte = fatte, cantieri = Migliorie.decodeCantieri(dao.stato("migliorie_cantieri")),
            manutenzioneAnno = Migliorie.effetti(fatte.filter { Migliorie.trova(it)?.area == Migliorie.STADIO }.toSet()).manutenzione,
            abbonatiPct = Abbonamenti.abbonatiPct(tifosi, prezzi.values.average().toInt()), oggi = oggiEpoch()
        )
    }

    fun aggiornaStadio() { viewModelScope.launch(Dispatchers.IO + gestoreErrori) { caricaStadio() } }

    fun setNomeStadio(nome: String) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val n = StadioPersonale.nomeValido(nome)
            if (n == null) { _notice.value = "Il nome dello stadio deve avere da ${StadioPersonale.NOME_MIN} a ${StadioPersonale.NOME_MAX} caratteri."; return@launch }
            dao.setStato(Stato(StadioPersonale.KEY_NOME, n))
            _notice.value = "Lo stadio ora si chiama $n."
            caricaStadio()
        }
    }

    fun setColoreStadio(i: Int) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            dao.setStato(Stato(StadioPersonale.KEY_COLORE, i.coerceIn(0, StadioPersonale.COLORI.size - 1).toString()))
            caricaStadio()
        }
    }

    // ---- Maglie e merchandising (v0.7) ----
    data class MaglieStato(
        val marchio: Maglie.Marchio = Maglie.CLUB, val divisa: Maglie.Divisa? = null, val proposte: List<Maglie.Divisa> = emptyList(),
        val puoiCambiare: Boolean = false, val obbligo: Boolean = false, val novita: Boolean = false,
        val prezzo: Int = 0, val prezzoStandard: Int = 90, val divisione: Int = 0, val vendite: Maglie.Vendite? = null,
        /** 16/12: qualità della produzione (studio grafico + marchio + marketing) e sponsor principale scritto sulla maglia. */
        val qualita: Int = 30, val sponsor: String? = null, val studio: Int = 0, val costoStudio: Long = 0L
    )
    private val _maglie = MutableStateFlow(MaglieStato())
    val maglie: StateFlow<MaglieStato> = _maglie

    /** Divisione (0 = massima serie) della squadra: la Serie C conta come 3, come nei premi di fine stagione. */
    private suspend fun divisioneDi(t: Team): Int {
        if (t.campionato.startsWith("Serie C")) return 3
        val catena = dao.allTeams().filter { it.nazione == t.nazione && !it.campionato.startsWith("Serie C") }
            .groupBy { Divisioni.gruppo(it.campionato) }.entries.sortedBy { e -> e.value.minOf { it.id } }.map { it.key }
        return catena.indexOf(Divisioni.gruppo(t.campionato)).coerceAtLeast(0)
    }

    private suspend fun marchioAttuale(): Maglie.Marchio =
        Maglie.marchioDi(SponsorDeal.decode(dao.stato("sponsor")).firstOrNull { it.tipo == "tecnico" }?.name)

    /** Vendite di maglie della stagione: [frac] = posizione in classifica (1 = prima, 0 = ultima). */
    private suspend fun venditeMaglie(t: Team, frac: Double): Maglie.Vendite {
        val div = divisioneDi(t)
        val fatte = Migliorie.decodeFatte(dao.stato("migliorie_fatte"))
        val divisa = Maglie.Divisa.decode(dao.stato(Maglie.KEY))
        return Maglie.vendite(
            t.stadiumCapacity, div, dao.statoInt(Maglie.KEY_PREZZO), dao.statoInt(StatoKeys.TIFOSI), frac,
            dao.playersOnce(t.id).count { it.overall >= 69 }, dao.stato(Maglie.KEY_NOVITA) == _season.value,
            divisa?.let { Maglie.bellezzaEffettiva(it, qualitaMaglie()) } ?: 30, StadioPersonale.negozi(fatte), StadioPersonale.livelloSito(fatte)
        )
    }

    /** Qualità delle maglie: studio grafico pagato, prestigio del marchio tecnico, addetto marketing. */
    private suspend fun qualitaMaglie(): Int =
        Maglie.qualita(dao.statoInt(Maglie.KEY_STUDIO), marchioAttuale(), dao.statoInt("marketing"))

    /** Nome dello sponsor principale (scritta sul petto); null se non c'è. */
    private suspend fun sponsorMaglia(): String? =
        SponsorDeal.decode(dao.stato("sponsor")).let { l -> l.firstOrNull { it.tipo == "maglia" } ?: l.firstOrNull { it.tipo.isBlank() } }?.name

    // ---- 16/12: editor delle maglie (Editor dati), tutte le squadre ----
    data class MagliaEditor(val divisa: Maglie.Divisa, val mia: Boolean, val costo: Long, val sponsor: String?, val qualita: Int)

    suspend fun magliaPerEditor(t: Team): MagliaEditor = withContext(Dispatchers.IO) {
        val me = selectedTeam.value
        if (me != null && t.id == me.id) {
            val d = Maglie.Divisa.decode(dao.stato(Maglie.KEY))
                ?: Maglie.genera(marchioAttuale(), t.colorPrimary, t.colorSecondary, kotlin.random.Random(Maglie.seme(t.id, "inizio", marchioAttuale().nome)))
            MagliaEditor(d, true, Maglie.costoStudio(scalaDi(t), dao.statoInt(Maglie.KEY_STUDIO)), sponsorMaglia(), qualitaMaglie())
        } else {
            val d = Maglie.decodeClub(dao.stato(Maglie.KEY_CLUB))[t.id]
                ?: Maglie.genera(Maglie.marchioDi(null), t.colorPrimary, t.colorSecondary, kotlin.random.Random(Maglie.seme(t.id, "club", "editor")))
            MagliaEditor(d, false, 0L, t.sponsor.takeIf { it.isNotBlank() }, 40)
        }
    }

    /** Salva le maglie modificate. La tua squadra in carriera paga lo studio grafico (e la qualità sale); le altre sono gratis. */
    fun salvaMagliaEditor(t: Team, d: Maglie.Divisa) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value
            if (me != null && t.id == me.id) {
                val tt = dao.team(me.id)
                val studio = dao.statoInt(Maglie.KEY_STUDIO)
                val costo = Maglie.costoStudio(scalaDi(tt), studio)
                if (tt.budget < costo) { _notice.value = "Servono ${money(costo)} per lo studio grafico."; return@launch }
                dao.updateTeam(tt.copy(budget = tt.budget - costo))
                registra(tt.id, "Studio grafico maglie", -costo, tt.budget - costo)
                val nuovo = (studio + Maglie.STUDIO_PASSO).coerceAtMost(Maglie.STUDIO_MAX)
                dao.setStato(Stato(Maglie.KEY_STUDIO, nuovo.toString()))
                dao.setStato(Stato(Maglie.KEY, d.encode()))
                caricaMaglie()
                _notice.value = "Maglie aggiornate dallo studio grafico (${money(costo)}). Qualità produzione ${qualitaMaglie()}/100" +
                    (if (nuovo == studio) " (lo studio ha già dato il massimo)." else ".")
            } else {
                val m = Maglie.decodeClub(dao.stato(Maglie.KEY_CLUB)) + (t.id to d)
                dao.setStato(Stato(Maglie.KEY_CLUB, Maglie.encodeClub(m)))
                _notice.value = "Maglie di ${t.name} salvate."
            }
        }
    }

    private suspend fun caricaMaglie() {
        val t0 = selectedTeam.value ?: return
        val t = dao.team(t0.id)
        val s = _season.value
        val m = marchioAttuale()
        var divisa = Maglie.Divisa.decode(dao.stato(Maglie.KEY))
        if (divisa == null) {
            // Prima volta: maglie di partenza del marchio attuale, non contano come novità
            divisa = Maglie.genera(m, t.colorPrimary, t.colorSecondary, kotlin.random.Random(Maglie.seme(t.id, "inizio", m.nome)))
            dao.setStato(Stato(Maglie.KEY, divisa.encode()))
            dao.setStato(Stato(Maglie.KEY_STAGIONE, s))
        }
        val obbligo = divisa.marchio != m.nome
        val puoi = obbligo || dao.stato(Maglie.KEY_STAGIONE) != s
        val proposte = if (!puoi) emptyList() else {
            val salvate = Maglie.decodeProposte(dao.stato(Maglie.KEY_PROPOSTE)).filter { it.marchio == m.nome }
            salvate.takeIf { it.size == 3 } ?: Maglie.proposte(m, t.colorPrimary, t.colorSecondary, Maglie.seme(t.id, s, m.nome))
                .also { dao.setStato(Stato(Maglie.KEY_PROPOSTE, Maglie.encodeProposte(it))) }
        }
        val div = divisioneDi(t)
        val studio = dao.statoInt(Maglie.KEY_STUDIO)
        _maglie.value = MaglieStato(m, divisa, proposte, puoi, obbligo, dao.stato(Maglie.KEY_NOVITA) == s,
            dao.statoInt(Maglie.KEY_PREZZO), Maglie.prezzoStandard(div), div, venditeMaglie(t, 0.5),
            qualitaMaglie(), sponsorMaglia(), studio, Maglie.costoStudio(scalaDi(t), studio))
    }

    fun aggiornaMaglie() { viewModelScope.launch(Dispatchers.IO + gestoreErrori) { caricaMaglie() } }

    /** Tiene le maglie della stagione scorsa (non si può con un marchio nuovo). */
    fun tieniMaglie() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            if (_maglie.value.obbligo) { _notice.value = "Con un nuovo sponsor tecnico le maglie vanno cambiate."; return@launch }
            dao.setStato(Stato(Maglie.KEY_STAGIONE, _season.value))
            dao.setStato(Stato(Maglie.KEY_PROPOSTE, ""))
            _notice.value = "Maglie confermate per questa stagione."
            caricaMaglie()
        }
    }

    /** Sceglie una delle tre proposte: maglie nuove = più vendite in questa stagione. */
    fun scegliMaglie(i: Int) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val p = _maglie.value.proposte.getOrNull(i) ?: return@launch
            if (!_maglie.value.puoiCambiare) return@launch
            dao.setStato(Stato(Maglie.KEY, p.encode()))
            dao.setStato(Stato(Maglie.KEY_STAGIONE, _season.value))
            dao.setStato(Stato(Maglie.KEY_NOVITA, _season.value))
            dao.setStato(Stato(Maglie.KEY_PROPOSTE, ""))
            _notice.value = "Nuove maglie ${p.marchio}: i tifosi le vogliono subito."
            caricaMaglie()
        }
    }

    fun setPrezzoMaglie(euro: Int) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            dao.setStato(Stato(Maglie.KEY_PREZZO, euro.coerceIn(Maglie.PREZZO_MIN, Maglie.PREZZO_MAX).toString()))
            caricaMaglie()
        }
    }

    /** Avvia i lavori: paga subito dal budget mercato, finiscono dopo le giornate indicate. */
    fun avviaMiglioria(id: String) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val m = Migliorie.trova(id) ?: return@launch
            val t = dao.team(me.id)
            val fatte = Migliorie.decodeFatte(dao.stato("migliorie_fatte"))
            val oggi = oggiEpoch()
            avanzaCantieri(oggi, t.id, 0)   // prima conta i giorni già passati per i cantieri aperti
            val cantieri = Migliorie.decodeCantieri(dao.stato("migliorie_cantieri"))
            val attrezzi = Macchinari.decode(dao.stato(Macchinari.KEY))
            val no = Migliorie.avviabile(m, fatte, cantieri, t.budget, Macchinari.maxCantieri(attrezzi))
            if (no != null) { _notice.value = "${m.nome}: $no."; return@launch }
            dao.updateTeam(t.copy(budget = t.budget - m.costo))
            registra(t.id, "Lavori: ${m.nome}", -m.costo, t.budget - m.costo)
            val gg = BonusObiettivi.durata(Macchinari.durata(m.giornate * 7, attrezzi))
            dao.setStato(Stato("migliorie_cantieri", Migliorie.encodeCantieri(cantieri + (id to gg))))
            _notice.value = "Lavori avviati: ${m.nome}. Pronti tra $gg giorni (${Migliorie.dataFine(oggi, gg)})."
            caricaMigliorie(); refreshClub()
        }
    }

    /**
     * Lavoro 113: porta i cantieri al giorno [giorno] (scala i giorni passati dal segno "cant_ultimo") e applica le
     * migliorie finite. [senzaSegno] = giorni da contare se il segno non c'è ancora.
     */
    private suspend fun avanzaCantieri(giorno: Long, teamId: Long, senzaSegno: Int) {
        val segno = Infortuni.leggiUltimo(dao.stato("cant_ultimo"))
        val nuovo = segno[teamId] == null
        val passati = Infortuni.giorniDa(segno, teamId, giorno)
        val giorni = if (nuovo) senzaSegno else passati
        dao.setStato(Stato("cant_ultimo", Infortuni.scriviUltimo(segno)))
        if (giorni <= 0) return
        val cantieri = Migliorie.decodeCantieri(dao.stato("migliorie_cantieri"))
        if (cantieri.isEmpty()) return
        val (rimasti, finite) = Migliorie.avanza(cantieri, giorni)
        dao.setStato(Stato("migliorie_cantieri", Migliorie.encodeCantieri(rimasti)))
        if (finite.isEmpty()) { caricaMigliorie(); return }
        val fatte = Migliorie.decodeFatte(dao.stato("migliorie_fatte")) + finite.map { it.id }
        dao.setStato(Stato("migliorie_fatte", Migliorie.encodeFatte(fatte)))
        val e = finite.fold(EffettiMiglioria()) { a, m -> a + m.effetti }
        if (e.posti > 0) dao.team(teamId).let { dao.updateTeam(it.copy(stadiumCapacity = it.stadiumCapacity + e.posti)) }
        if (e.tifosi != 0) dao.setStatoInt(StatoKeys.TIFOSI, dao.statoInt(StatoKeys.TIFOSI) + e.tifosi)
        if (e.morale != 0) dao.updatePlayers(dao.playersOnce(teamId).map { it.copy(morale = (it.morale + e.morale).coerceIn(0, 100)) })
        _notice.value = "Lavori finiti: " + finite.joinToString { it.nome } + "."
        caricaMigliorie()
    }

    // ---- Avatar modificati dall'utente (nome -> volto), salvati in Stato "avatar" ----
    private val _avatar = MutableStateFlow<Map<String, AvatarGen.Spec>>(emptyMap())
    val avatar: StateFlow<Map<String, AvatarGen.Spec>> = _avatar
    private fun avvio3() { viewModelScope.launch(Dispatchers.IO + gestoreErrori) { _avatar.value = AvatarGen.decodeMappa(dao.stato("avatar")) } }
    /** Salva il volto di [nome]; con [spec] nullo ripristina quello generato dal nome. */
    fun salvaAvatar(nome: String, spec: AvatarGen.Spec?) {
        val nuova = if (spec == null) _avatar.value - nome else _avatar.value + (nome to spec)
        _avatar.value = nuova
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) { dao.setStato(Stato("avatar", AvatarGen.encodeMappa(nuova))) }
    }

    // ---- Extra: stampa, colloqui, psicologo, marketing, obiettivi, prezzi, giornale, trofei, avanzate, prestiti ----
    data class ExtraStato(
        val psicologo: Int = 0, val marketing: Int = 0,
        val domanda: Relazioni.Domanda? = null, val conferenzaFatta: Boolean = false,
        val colloquiFatti: Set<Long> = emptySet(),
        val obiettivo: Obiettivi.Obiettivo? = null, val posizioneAttesa: Int = 0,
        val prezzi: Map<String, Int> = emptyMap(), val abbonatiPct: Int = 0,
        val premi: List<Premi.Premio> = emptyList(), val giornale: Giornale.Edizione? = null, val conferenza: String = "", val social: List<String> = emptyList(),
        val sfida: Sfide.Sfida? = null, val sfideVinte: Int = 0, val sfidaEsito: String = "",
        val sfideOfferte: List<Sfide.Sfida> = emptyList(), val sfideSerie: Int = 0,
        val album: List<String> = emptyList(),
        val carriera: List<Int> = emptyList(),   // stagioni, titoli, coppe, promozioni, vittorie, gol, derby, partite (07/12)
        val trofei: Set<String> = emptySet(), val avanzate: Avanzate.Totali = Avanzate.Totali(),
        val finestra: Finestre.Stato = Finestre.Stato.ESTIVA, val ultimoGiorno: Boolean = false,
        val prestiti: List<Prestiti.Prestito> = emptyList(),
        val meteo: Meteo.Condizioni? = null, val meteoPartita: String = "", val budget: Long = 0L, val giornata: Int = 1,
        val inPrima: Set<Long> = emptySet(),
        val analista: Int = -1, val squadraB: Map<Long, Int> = emptyMap(), val risultatiB: List<String> = emptyList(), val inviti: List<Long> = emptyList(), val ultras: Int = 60, val coreo: Boolean = false, val prepAuto: Boolean = true, val prepAssunto: Boolean = false, val prepReport: List<String> = emptyList()
    )
    private val _extra = MutableStateFlow(ExtraStato())
    val extra: StateFlow<ExtraStato> = _extra

    private suspend fun inc(chiave: String, by: Int = 1) = dao.setStatoInt(chiave, dao.statoInt(chiave) + by, 0, Int.MAX_VALUE)
    private fun avviso(msg: String) { _notice.value = listOfNotNull(_notice.value, msg).joinToString("\n") }
    private fun segno(v: Int) = if (v > 0) "+$v" else "$v"

    /** Meteo e campo di una giornata: stessi per previsione e partita (seme fisso). */
    private fun condizioni(round: Int, totali: Int, casa: Team, mio: Boolean, fatte: Set<String>, league: String = ""): Meteo.Condizioni {
        val rng = kotlin.random.Random(_season.value.hashCode() * 31 + round * 131 + casa.id.toInt())
        // Clima della nazione della squadra di casa (meteo stile FM)
        val tempo = Meteo.tempo(Meteo.meseDellaGiornata(Turni.giornataMeteo(round, league, totali), totali), Meteo.zona(casa.nazione), rng)
        val campo = Meteo.campo(tempo, mio && "ibrido" in fatte, mio && "riscaldamento" in fatte, 1, rng)
        return Meteo.Condizioni(tempo, campo, Meteo.sera(_season.value, round, casa.id, CoppeEuropee.isEuropea(league)), Meteo.cambio(tempo, campo, rng))
    }

    private suspend fun fissaObiettivo(t: Team) {
        val forze = strengthOf()
        val lega = dao.allTeams().filter { it.nazione == t.nazione && it.campionato == t.campionato }
        val mia = forze[t.id] ?: 0.0
        val pos = lega.count { (forze[it.id] ?: 0.0) > mia } + 1
        val prop = proprieta(t)
        val base = (t.budget / 40).coerceIn(100_000L, 5_000_000L)
        val o = Obiettivi.fissa(Proprieta.posizioneObiettivo(pos, lega.size, prop.ambizione), lega.size,
            (base * Proprieta.fattoreBonus(prop.ricchezza)).toLong())
        dao.setStato(Stato("obiettivo", Obiettivi.encode(o)))
        dao.setStato(Stato("obiettivo_s", _season.value))
        dao.setStatoInt("obiettivo_pos", pos, 0, 999)
    }

    private suspend fun caricaExtra() {
        val me = selectedTeam.value ?: return
        val t = dao.team(me.id)
        Istruzioni.decodifica(dao.stato(Istruzioni.chiave(t.id))).let { Lineup.postiFissi = it.posti; _istruzioni.value = it }
        val s = _season.value
        val ms = dao.matchesOnce(key(t), s)
        val totali = ms.filter { !Cup.isCup(it.round) }.maxOfOrNull { it.round } ?: 38
        val prossima = ms.filter { !it.played }.minOfOrNull { it.round } ?: (totali + 1)
        val g = dao.statoInt(MK.GIORNATA)
        if (Finestre.stato(prossima, totali).aperta) arriviConcordati(me.id)
        val rosa = dao.playersOnce(t.id)
        val fatte = Migliorie.decodeFatte(dao.stato("migliorie_fatte"))
        if (dao.stato("obiettivo_s") != s) fissaObiettivo(t)
        // Previsioni sulla stessa partita che giocherai: campionato, coppa nazionale o coppa continentale
        val prox = (ms + dao.matchesOnce(Cup.key(t.nazione), s) + europaMia(t, s))
            .filter { !it.played && (it.homeTeamId == t.id || it.awayTeamId == t.id) }
            .minByOrNull { Turni.chiave(it) }
        val meteo = prox?.let { m0 -> dao.team(m0.homeTeamId).let { condizioni(m0.round, totali, it, it.id == t.id, fatte, m0.league) } }
        val meteoPartita = prox?.let { m0 ->
            val avv = dao.team(if (m0.homeTeamId == t.id) m0.awayTeamId else m0.homeTeamId)
            "${Turni.etichetta(m0)} · contro ${avv.name}"
        } ?: ""
        val prezzi = Abbonamenti.decode(dao.stato("prezzi"))
        _extra.value = ExtraStato(
            psicologo = dao.statoInt("psicologo"), marketing = dao.statoInt("marketing"),
            domanda = Relazioni.domandaDelGiorno(contestoStampa(t), g), conferenzaFatta = dao.stato("conf_g")?.toIntOrNull() == g,
            colloquiFatti = rosa.filter { dao.stato("col_${it.id}")?.toIntOrNull() == g }.map { it.id }.toSet(),
            obiettivo = Obiettivi.decode(dao.stato("obiettivo")), posizioneAttesa = dao.statoInt("obiettivo_pos"),
            prezzi = prezzi,
            abbonatiPct = Abbonamenti.abbonatiPct(dao.statoInt(StatoKeys.TIFOSI), prezzi.values.average().toInt()),
            premi = Premi.decode(dao.stato("premi")), giornale = Giornale.decode(dao.stato("giornale")), conferenza = dao.stato("conferenza").orEmpty(), social = Social.decode(dao.stato("social")),
            sfida = Sfide.da(dao.stato("sfida")?.toIntOrNull()), sfideVinte = dao.statoInt("sfide_vinte"), sfidaEsito = dao.stato("sfida_esito").orEmpty(),
            sfideOfferte = Sfide.decodeOfferte(dao.stato("sfide_offerte")), sfideSerie = dao.statoInt("sfide_serie"),
            trofei = Achievement.decode(dao.stato("achievement")), avanzate = Avanzate.decode(dao.stato("avanzate")),
            finestra = Finestre.stato(prossima, totali), ultimoGiorno = Finestre.ultimoGiorno(prossima, totali),
            prestiti = Prestiti.decode(dao.stato("prestiti")), meteo = meteo, meteoPartita = meteoPartita, budget = dao.team(me.id).budget, giornata = prossima,
            ultras = dao.stato("ultras")?.toIntOrNull() ?: 60, coreo = dao.stato("coreo") == "1",
            squadraB = SquadraB.decode(dao.stato(SquadraB.KEY)),
            risultatiB = dao.stato(SquadraB.KEY_RIS).orEmpty().split("|").filter { it.isNotBlank() },
            inviti = dao.stato(SquadraB.KEY_INVITI).orEmpty().split(",").mapNotNull { it.toLongOrNull() },
            analista = dao.allStaff().firstOrNull { it.teamId == t.id && it.role == Staffing.ANALISTA }?.skill ?: -1,
            prepAuto = dao.stato(PreparatoreCapo.KEY_AUTO) != "0",
            prepAssunto = dao.allStaff().any { it.teamId == t.id && it.role == Staffing.PREPARATORE && it.specialita == Staffing.GENERALE },
            prepReport = dao.stato(PreparatoreCapo.KEY_REPORT).orEmpty().split("§").filter { it.isNotBlank() }.reversed(),
            inPrima = Giovanili.decodeApparizioni(dao.stato("apparizioni")).map { it.first }.toSet(),
            album = dao.stato("album_gol").orEmpty().split("§").filter { it.isNotBlank() }.reversed(),
            carriera = listOf("c_stagioni", "c_titoli", "c_coppe", "c_prom", "c_vittorie", "c_gol", "c_derby", "c_partite").map { dao.statoInt(it) }
        )
    }

    fun aggiornaExtra() { viewModelScope.launch(Dispatchers.IO + gestoreErrori) { caricaExtra() } }

    /** Bonus dei trofei: li ricarica e dà la reputazione dei trofei "fama" non ancora pagati. */
    private suspend fun ricaricaBonus(teamId: Long) {
        val ids = Achievement.decode(dao.stato("achievement"))
        BonusObiettivi.carica(ids, dao.playersOnce(teamId).map { it.id }.toSet())
        val pagati = Achievement.decode(dao.stato("achievement_fama"))
        val nuovi = Achievement.TUTTI.filter { it.id in ids && it.id !in pagati && it.bonus == BonusObiettivi.Tipo.FAMA }
        if (nuovi.isEmpty()) return
        dao.setStato(Stato("achievement_fama", Achievement.encode(pagati + nuovi.map { it.id })))
        dao.setStatoInt(StatoKeys.REPUTAZIONE, dao.statoInt(StatoKeys.REPUTAZIONE) + nuovi.size * BonusObiettivi.Tipo.FAMA.passo)
    }

    /** Sblocca i trofei raggiunti dalla carriera e li annuncia. */
    private suspend fun aggiornaTrofei() {
        val t = selectedTeam.value ?: return
        val snap = Achievement.Snapshot(
            stagioni = dao.statoInt("c_stagioni"), titoliCampionato = dao.statoInt("c_titoli"), coppe = dao.statoInt("c_coppe"),
            promozioni = dao.statoInt("c_prom"), vittorie = dao.statoInt("c_vittorie"), golSegnati = dao.statoInt("c_gol"),
            derbyVinti = dao.statoInt("c_derby"), migliorieFatte = Migliorie.decodeFatte(dao.stato("migliorie_fatte")).size,
            sponsorAttivi = SponsorDeal.decode(dao.stato("sponsor")).size, budget = dao.team(t.id).budget,
            fiducia = dao.statoInt(StatoKeys.FIDUCIA), tifosi = dao.statoInt(StatoKeys.TIFOSI),
            obiettiviRaggiunti = dao.statoInt("c_obiettivi"), giovaniPromossi = dao.statoInt("c_giovani"),
            colloqui = dao.statoInt("c_colloqui"), conferenze = dao.statoInt("c_conferenze"),
            prestiti = dao.statoInt("c_prestiti"), partiteGiocate = dao.statoInt("c_partite")
        )
        val prima = Achievement.decode(dao.stato("achievement"))
        val nuovi = Achievement.nuovi(prima, snap)
        if (nuovi.isEmpty()) { ricaricaBonus(t.id); return }
        dao.setStato(Stato("achievement", Achievement.encode(prima + nuovi.map { it.id })))
        ricaricaBonus(t.id)
        avviso("Trofeo sbloccato: " + nuovi.joinToString { "${it.icona} ${it.nome}" } + ".")
    }

    /** Sceglie la sfida per la prossima partita tra quelle proposte. */
    fun scegliSfida(id: Int) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            if (Sfide.decodeOfferte(dao.stato("sfide_offerte")).none { it.id == id }) return@launch
            dao.setStato(Stato("sfida", id.toString()))
            aggiornaExtra()
        }
    }

    /** Dopo una partita della tua squadra: statistiche avanzate, giornale, contatori di carriera, trofei. */
    /** Analista video: salva il report dell'ultima partita (se l'hai assunto). */
    private suspend fun salvaAnalisi(me: Team, mioHome: Boolean, r: MatchReport) {
        val sk = dao.allStaff().firstOrNull { it.teamId == me.id && it.role == Staffing.ANALISTA }?.skill ?: return
        dao.setStato(Stato(AnalistaPartita.KEY, AnalistaPartita.encode(AnalistaPartita.analizza(r, mioHome, me.id, sk))))
        // Confidenza tattica: +1 di affinità ai ruoli secondari di chi ha giocato (dati freschi dal database)
        val giocati = r.playedPlayers.filter { it.teamId == me.id }.map { it.id }.toSet()
        val agg = dao.playersOnce(me.id).filter { it.id in giocati }.map { AnalistaPartita.confidenza(it) }
            .filter { it.aff2 > 0 || it.aff3 > 0 || it.aff4 > 0 || it.ruoliExtra.isNotEmpty() }
        if (agg.isNotEmpty()) dao.updatePlayers(agg)
    }

    val analisiUltima: StateFlow<AnalistaPartita.Analisi> = osserva("stato") { AnalistaPartita.decode(dao.stato(AnalistaPartita.KEY)) }
        .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AnalistaPartita.Analisi(emptyList(), emptyList(), emptyList()))

    private val _intesaMia = MutableStateFlow<Map<Pair<Long, Long>, Int>>(emptyMap())
    /** Intesa di coppia di oggi della tua squadra (per le linee in Tattiche). */
    val intesaMia: StateFlow<Map<Pair<Long, Long>, Int>> = _intesaMia
    fun caricaIntesa() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val t = selectedTeam.value ?: return@launch
            _intesaMia.value = intesaOggi(t.id, oggiEpoch())
        }
    }

    private val _istruzioni = MutableStateFlow(Istruzioni.Dati())
    /** Marcatura a uomo e posizione libera della tua squadra (lavoro 9, passo 5). */
    val istruzioni: StateFlow<Istruzioni.Dati> = _istruzioni
    private val _avversariIstr = MutableStateFlow<List<Player>>(emptyList())
    /** I migliori 11 del prossimo avversario di campionato, per scegliere chi marcare. */
    val avversariIstr: StateFlow<List<Player>> = _avversariIstr
    fun caricaIstruzioni() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val t = selectedTeam.value ?: return@launch
            val rosa = dao.playersOnce(t.id)
            val d = Istruzioni.pulisci(Istruzioni.decodifica(dao.stato(Istruzioni.chiave(t.id))), rosa.map { it.id }.toSet())
            Lineup.postiFissi = d.posti
            _istruzioni.value = d
            val prossima = dao.matchesOnce(key(t), _season.value)
                .filter { !Cup.isCup(it.round) && !it.played && (it.homeTeamId == t.id || it.awayTeamId == t.id) }
                .minByOrNull { it.round }
            _avversariIstr.value = prossima?.let { m ->
                dao.playersOnce(if (m.homeTeamId == t.id) m.awayTeamId else m.homeTeamId)
                    .filter { it.injuredRounds == 0 }.sortedByDescending { it.overall }.take(11)
            }.orEmpty()
        }
    }
    private suspend fun istruzioniDi(teamId: Long): Istruzioni.Dati = Istruzioni.decodifica(dao.stato(Istruzioni.chiave(teamId)))
    private fun salvaIstruzioni(d: Istruzioni.Dati) {
        Lineup.postiFissi = d.posti
        _istruzioni.value = d
        val t = selectedTeam.value ?: return
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) { dao.setStato(Stato(Istruzioni.chiave(t.id), Istruzioni.codifica(d))) }
    }
    /** Marcatura a uomo: [avversario] null = toglie (al massimo 2 marcatori). */
    fun setMarcatura(p: Player, avversario: Long?) { salvaIstruzioni(Istruzioni.conMarcatura(_istruzioni.value, p.id, avversario)) }
    /** Posizione libera: (0, 0) toglie lo spostamento. */
    fun setLibera(p: Player, dy: Int, dx: Int) { salvaIstruzioni(Istruzioni.conLibera(_istruzioni.value, p.id, dy, dx)) }

    /** Allenamento di intesa: +3 a ogni coppia di vicini dell'undici, al massimo una volta ogni 7 giorni di gioco. */
    fun allenaIntesa() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val t = selectedTeam.value ?: return@launch
            val oggi = oggiEpoch()
            val kAll = "intesa_allen_${t.id}"
            val ultimo = dao.stato(kAll)?.toLongOrNull() ?: Long.MIN_VALUE
            val manca = Intesa.GIORNI_ALLENAMENTO - (oggi - ultimo)
            if (ultimo != Long.MIN_VALUE && manca > 0) { _notice.value = "Allenamento di intesa già fatto: ripeti tra $manca ${if (manca == 1L) "giorno" else "giorni"}."; return@launch }
            val rosa = dao.playersOnce(t.id)
            val xi = Lineup.resolve(rosa, _formation.value).xi.map { it.id to it.role }
            val k = Intesa.chiave(t.id)
            val m = Intesa.allenamento(Intesa.decode(dao.stato(k)), xi, oggi)
            dao.setStato(Stato(k, Intesa.encode(Intesa.pulisci(m, rosa.map { it.id }.toSet(), oggi))))
            dao.setStato(Stato(kAll, oggi.toString()))
            _intesaMia.value = intesaOggi(t.id, oggi)
            _notice.value = "Allenamento di intesa fatto: +${Intesa.PASSO_ALLENAMENTO} a ogni coppia dell'undici."
        }
    }

    private suspend fun intesaOggi(teamId: Long, oggi: Long): Map<Pair<Long, Long>, Int> =
        Intesa.valori(Intesa.decode(dao.stato(Intesa.chiave(teamId))), oggi)

    /** Intesa di coppia: +5 alle coppie di vicini scese in campo insieme; via le coppie con giocatori fuori rosa. */
    private suspend fun aggiornaIntesa(teamId: Long, r: MatchReport, played: Set<Long>, rosa: List<Player>, giorno: Long) {
        val giocatori = r.playedPlayers.filter { it.id in played }.map { it.id to it.role }
        if (giocatori.size < 2) return
        val k = Intesa.chiave(teamId)
        val m = Intesa.dopoPartita(Intesa.decode(dao.stato(k)), giocatori, giorno)
        dao.setStato(Stato(k, Intesa.encode(Intesa.pulisci(m, rosa.map { it.id }.toSet(), giorno))))
    }

    private suspend fun registraPartita(me: Team, opp: Team, mioHome: Boolean, r: MatchReport, live: Boolean = false) {
        val gf = if (mioHome) r.homeGoals else r.awayGoals
        val gs = if (mioHome) r.awayGoals else r.homeGoals
        dao.setStato(Stato("avanzate", Avanzate.encode(Avanzate.aggiungi(Avanzate.decode(dao.stato("avanzate")), mioHome, r))))
        inc("c_partite"); inc("c_gol", gf)
        proDopoPartita(me)
        iniziativeDopoPartita(me, mioHome, gf, gs, r)
        val derby = Rivalita.isDerby(me.name, opp.name)
        if (gf > gs) { inc("c_vittorie"); if (derby) inc("c_derby") }
        // Tifoserie: rivalità che cresce con gli incontri, coreografia automatica della curva di casa
        val punteggiPrima = Tifoserie.decodePunteggi(dao.stato(Tifoserie.KEY_RIVALI))
        val amici = gemellaggi()
        val gemella = Gemellaggi.gemellate(me.name, opp.name, amici)   // 26/12: con gli amici la rivalità non cresce
        val conRivale = Tifoserie.rivale(me.name, punteggiPrima, Gemellaggi.di(me.name, amici))?.first == opp.name
        if (!gemella) dao.setStato(Stato(Tifoserie.KEY_RIVALI, Tifoserie.encodePunteggi(Tifoserie.aggiorna(punteggiPrima, opp.name, gf, gs))))
        val tifosi = dao.statoInt(StatoKeys.TIFOSI)
        val curvaCasa = if (mioHome) Tifoserie.curva(me.name, me.shortName) else Tifoserie.curva(opp.name, opp.shortName)
        val passioneCasa = if (mioHome) Tifoserie.passione(tifosi, me.stadiumCapacity) else 60
        val scioperoPrima = dao.statoInt(Tifoserie.KEY_SCIOPERO)
        val inSciopero = mioHome && scioperoPrima > 0
        if (inSciopero) {
            // Sciopero ultrà: curva vuota, nessuna coreografia; la giornata viene scontata (incasso dimezzato)
            dao.setStatoInt(Tifoserie.KEY_SCIOPERO, scioperoPrima - 1)
            scalaIncassoSciopero(me)
            salvaPosta(listOf(Posta.Messaggio(oggiEpoch(), Posta.Cat.PARTITA,
                "$curvaCasa in sciopero: curva vuota e nessun coro" + (if (scioperoPrima > 1) " (ancora ${scioperoPrima - 1} giornate)." else ", da domani si torna allo stadio."), "DIRIGENZA")))
        } else {
            val coreo = if (gemella) Gemellaggi.coreografia(curvaCasa, passioneCasa, kotlin.random.Random.Default)
                else Tifoserie.coreografia(curvaCasa, passioneCasa, conRivale, derby, kotlin.random.Random.Default)
            val miei = dao.playersOnce(me.id)
            val delta = if (mioHome) coreo.moraleCasa else if (gemella) Gemellaggi.MORALE else if (conRivale) -coreo.pressioneOspiti else 0
            if (delta != 0 && miei.isNotEmpty()) dao.updatePlayers(miei.map { it.copy(morale = (it.morale + delta).coerceIn(0, 100)) })
            if (coreo.multa > 0) dao.team(me.id).let { dao.updateTeam(it.copy(budget = it.budget - coreo.multa)) }
            salvaPosta(listOf(Posta.Messaggio(oggiEpoch(), Posta.Cat.PARTITA, coreo.testo, "DIRIGENZA")))
            if (mioHome) dao.setStato(Stato(Tifoserie.KEY_STORICO, Tifoserie.aggiungiStorico(dao.stato(Tifoserie.KEY_STORICO),
                Tifoserie.VoceStorico(oggiEpoch(), "vs ${opp.name}: " + coreo.testo.substringAfter(": "), coreo.qualita))))
        }
        if (mioHome) incassoCartelloni(me)
        val voti = r.playedPlayers.filter { it.teamId == me.id }.mapNotNull { p ->
            r.playerRatings[p.id]?.let { p.name to (Math.round(it * 2) / 2.0) }
        }
        creaGiornale(me, opp, mioHome, r, gf, gs, derby, voti)
        dao.setStato(Stato("conferenza", ""))
        salvaAnalisi(me, mioHome, r)
        // Tifoserie: umore della curva (vittorie, derby, prezzi), cori, contestazioni e scioperi
        val curvaMia = Tifoserie.curva(me.name, me.shortName)
        val penPrezzi = if (mioHome) Tifoserie.penalitaPrezzi(me.ticketPrice.toLong(),
            dao.teamsOfLeague(me.nazione, me.campionato).map { it.ticketPrice.toLong() }.average().toLong()) else 0
        val es = Tifoserie.dopoPartita(umoreCurva() + (if (gemella) Gemellaggi.sconto(gf, gs) else 0), dao.statoInt(Tifoserie.KEY_SERIE), gf, gs, derby, penPrezzi,
            dao.statoInt(Tifoserie.KEY_SCIOPERO) > 0, curvaMia)
        dao.setStato(Stato(Tifoserie.KEY_UMORE, es.umore.toString()))
        dao.setStatoInt(Tifoserie.KEY_SERIE, es.serie)
        val postaTifo = ArrayList<Posta.Messaggio>()
        if (es.coro != null) {
            val rosaCoro = dao.playersOnce(me.id)
            if (rosaCoro.isNotEmpty()) dao.updatePlayers(rosaCoro.map { it.copy(morale = (it.morale + es.moraleCoro).coerceIn(0, 100)) })
            postaTifo += Posta.Messaggio(oggiEpoch(), Posta.Cat.PARTITA, "${es.coro} (morale +${es.moraleCoro}).", "DIRIGENZA")
            logTifo(Tifoserie.EV_CORO, "${es.coro} (morale +${es.moraleCoro}).")
        }
        if (es.contestazione) {
            dao.setStatoInt(StatoKeys.TIFOSI, dao.statoInt(StatoKeys.TIFOSI) - 2)
            dao.setStatoInt(StatoKeys.FIDUCIA, dao.statoInt(StatoKeys.FIDUCIA) - 1)
        }
        if (es.sciopero > 0) dao.setStatoInt(Tifoserie.KEY_SCIOPERO, es.sciopero)
        es.testo?.let {
            postaTifo += Posta.Messaggio(oggiEpoch(), Posta.Cat.GIOCATORI, it + (if (es.contestazione) " Fiducia della dirigenza -1." else ""), "DIRIGENZA")
            _notice.value = "📢 $it"
            logTifo(if (es.sciopero > 0) Tifoserie.EV_SCIOPERO else Tifoserie.EV_CONTESTAZIONE, it)
        }
        if (postaTifo.isNotEmpty()) salvaPosta(postaTifo)
        // Sfida della settimana: valutata a fine partita, poi ne arriva una nuova
        Sfide.da(dao.stato("sfida")?.toIntOrNull())?.let { sf ->
            val ok = Sfide.riuscita(sf, gf, gs)
            if (ok) {
                dao.setStatoInt(StatoKeys.FIDUCIA, dao.statoInt(StatoKeys.FIDUCIA) + sf.fiducia)
                dao.setStatoInt(StatoKeys.TIFOSI, dao.statoInt(StatoKeys.TIFOSI) + sf.tifosi)
                dao.setStatoInt("sfide_vinte", dao.statoInt("sfide_vinte") + 1)
            }
            // Serie di sfide riuscite: ogni terza di fila vale un premio extra
            val serie = if (ok) dao.statoInt("sfide_serie") + 1 else 0
            dao.setStatoInt("sfide_serie", serie)
            if (ok && serie % 3 == 0) {
                dao.setStatoInt(StatoKeys.FIDUCIA, dao.statoInt(StatoKeys.FIDUCIA) + 2)
                dao.setStatoInt(StatoKeys.TIFOSI, dao.statoInt(StatoKeys.TIFOSI) + 3)
            }
            dao.setStato(Stato("sfida_esito", (if (ok) "Sfida riuscita: " else "Sfida fallita: ") + sf.testo.lowercase() +
                if (ok) " (+${sf.fiducia} fiducia, +${sf.tifosi} tifosi)." else "."))
        }
        // Tre sfide per la prossima partita (facile, media, difficile): di default la media, la puoi cambiare dal giornale
        val offerte = Sfide.offerte(kotlin.random.Random.Default)
        dao.setStato(Stato("sfide_offerte", Sfide.codice(offerte)))
        dao.setStato(Stato("sfida", offerte[1].id.toString()))
        dao.setStato(Stato("social", Social.encode(Social.post(me.name, opp.name, gf, gs, derby, voti.maxByOrNull { it.second }?.first, null, kotlin.random.Random.Default))))
        societaDopoPartita(me, opp, gf, gs, r, live)
        dopoPartitaV06(me, mioHome, gf, gs, r)
        aggiornaTrofei()
    }

    /** v0.6 dopo ogni tua partita: minuti, voti, prato, premio partita. */
    private suspend fun dopoPartitaV06(me: Team, mioHome: Boolean, gf: Int, gs: Int, r: MatchReport) {
        val rosa = dao.playersOnce(me.id)
        val giocato = if (mioHome) r.homePlayed else r.awayPlayed
        val min = Minutaggio.aggiungi(Minutaggio.decode(dao.stato(Minutaggio.KEY)), rosa.filter { it.starter }.map { it.id }.toSet(), giocato)
        val nPart = dao.statoInt(Minutaggio.KEY_PARTITE) + 1
        dao.setStato(Stato(Minutaggio.KEY, Minutaggio.encode(min))); dao.setStatoInt(Minutaggio.KEY_PARTITE, nPart, 0, 999)
        if (nPart % 4 == 0) {
            val sc = Minutaggio.scontenti(rosa, min, nPart)
            if (sc.isNotEmpty()) {
                dao.updatePlayers(sc.map { it.copy(morale = (it.morale - 3).coerceAtLeast(0)) })
                avviso("Chiedono più spazio: ${sc.joinToString(", ") { it.name }} (morale in calo).")
            }
        }
        // Voti per stagione: stagione:id:somma×10:partite
        val voti = LinkedHashMap<String, Pair<Int, Int>>()
        dao.stato("voti").orEmpty().split(";").forEach { e ->
            val x = e.split(":")
            if (x.size == 4) voti[x[0] + ":" + x[1]] = Pair(x[2].toIntOrNull() ?: 0, x[3].toIntOrNull() ?: 0)
        }
        r.playedPlayers.filter { it.teamId == me.id }.forEach { p ->
            val v = r.playerRatings[p.id] ?: return@forEach
            val k = "${_season.value}:${p.id}"; val (s0, n0) = voti[k] ?: (0 to 0)
            voti[k] = (s0 + Math.round(v * 10).toInt()) to (n0 + 1)
        }
        dao.setStato(Stato("voti", voti.entries.toList().takeLast(600).joinToString(";") { "${it.key}:${it.value.first}:${it.value.second}" }))
        if (mioHome) dao.setStatoInt(Prato.KEY, (Prato.dopoPartita(dao.statoInt(Prato.KEY), dao.statoInt(Prato.KEY_CURA), kotlin.random.Random.Default.nextDouble() < 0.25)
            + Macchinari.bonusPrato(Macchinari.decode(dao.stato(Macchinari.KEY)))).coerceAtMost(100))
        if (dao.stato(PremioPartita.KEY) == "1") {
            dao.setStato(Stato(PremioPartita.KEY, "")); _premio.value = false
            if (gf > gs) {
                val c = PremioPartita.costo(rosa.sumOf { it.salary })
                val tt = dao.team(me.id)
                dao.updateTeam(tt.copy(budget = tt.budget - c))
                registra(tt.id, "Premio partita ai giocatori", -c, tt.budget - c)
            }
        }
    }

    /** Fatti del momento per la conferenza stampa: niente domande su partite che non hai giocato. */
    private suspend fun contestoStampa(t: Team): Relazioni.Contesto {
        val s = _season.value
        val ms = dao.matchesOnce(key(t), s)
        val mie = ms.filter { it.homeTeamId == t.id || it.awayTeamId == t.id }
        val ultima = mie.filter { it.played }.maxByOrNull { it.round }
        val prossima = mie.filter { !it.played }.minByOrNull { it.round }
        val rosa = dao.playersOnce(t.id)
        val forzaMia = rosa.filter { it.injuredRounds == 0 }.sortedByDescending { it.overall }.take(11).map { it.overall }.ifEmpty { listOf(45) }.average().toInt()
        val nomeAvv: suspend (MatchResult) -> String = { m -> dao.team(if (m.homeTeamId == t.id) m.awayTeamId else m.homeTeamId).name }
        val voti = if (ultima == null) emptyList() else rosa.mapNotNull { p ->
            dao.stato(Forma.key(p.id)).orEmpty().split(",").mapNotNull { it.toIntOrNull() }.lastOrNull()?.let { p to it / 10.0 }
        }
        val lega = ms.filter { !Cup.isCup(it.round) }
        val squadre = dao.teamsOfLeague(t.nazione, t.campionato)
        val pos = if (lega.any { it.played }) standings(squadre, lega).indexOfFirst { it.team.id == t.id }.takeIf { it >= 0 }?.plus(1) else null
        val giovane = dao.youthsOnce(t.id).filter { it.season == s }.maxByOrNull { it.overall + it.potential / 2 }?.name
        val avvId = prossima?.let { if (it.homeTeamId == t.id) it.awayTeamId else it.homeTeamId }
        return Relazioni.Contesto(
            squadra = t.name,
            ultima = ultima?.let { m ->
                val casa = m.homeTeamId == t.id
                Triple(nomeAvv(m), if (casa) m.homeGoals else m.awayGoals, if (casa) m.awayGoals else m.homeGoals)
            },
            prossimo = prossima?.let { nomeAvv(it) },
            divario = if (avvId == null) 0 else dao.playersOnce(avvId).filter { it.injuredRounds == 0 }.sortedByDescending { it.overall }
                .take(11).map { it.overall }.ifEmpty { listOf(45) }.average().toInt() - forzaMia,
            migliore = voti.maxByOrNull { it.second }, peggiore = voti.minByOrNull { it.second },
            giovane = giovane, posizione = pos, squadre = squadre.size,
            attesa = dao.statoInt("obiettivo_pos").takeIf { it > 0 },
            finestraAperta = Finestre.stato(prossima?.round ?: 1, lega.maxOfOrNull { it.round } ?: 38).aperta,
            infortunati = rosa.filter { it.injuredRounds > 0 }.map { it.name },
            moraleMedio = rosa.map { it.morale }.ifEmpty { listOf(70) }.average().toInt()
        )
    }

    fun rispondiConferenza(i: Int) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val g = dao.statoInt(MK.GIORNATA)
            if (dao.stato("conf_g")?.toIntOrNull() == g) { _notice.value = "Hai già parlato alla stampa in questa giornata."; return@launch }
            val me = selectedTeam.value ?: return@launch
            val d = Relazioni.domandaDelGiorno(contestoStampa(dao.team(me.id)), g)
            val r = d.risposte.getOrNull(i) ?: return@launch
            dao.setStato(Stato("conf_g", g.toString()))
            dao.setStatoInt(StatoKeys.TIFOSI, dao.statoInt(StatoKeys.TIFOSI) + r.tifosi)
            dao.setStatoInt(StatoKeys.FIDUCIA, dao.statoInt(StatoKeys.FIDUCIA) + r.fiducia)
            if (r.morale != 0 || (r.singolo != 0 && d.playerId != null))
                dao.updatePlayers(dao.playersOnce(me.id).map {
                    val extra = if (it.id == d.playerId) r.singolo else 0
                    it.copy(morale = (it.morale + r.morale + extra).coerceIn(0, 100))
                })
            inc("c_conferenze")
            val chi = d.playerId?.let { id -> dao.playerById(id)?.name }
            _notice.value = "Conferenza stampa: morale ${segno(r.morale)}, tifosi ${segno(r.tifosi)}, dirigenza ${segno(r.fiducia)}" +
                (if (chi != null && r.singolo != 0) ", $chi ${segno(r.singolo)}." else ".")
            aggiornaTrofei(); caricaExtra(); refreshClub()
        }
    }

    fun colloquio(playerId: Long, tono: Relazioni.Tono) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val g = dao.statoInt(MK.GIORNATA)
            val p = dao.playerById(playerId) ?: return@launch
            if (dao.stato("col_$playerId")?.toIntOrNull() == g) { _notice.value = "${p.name} ha già parlato con te in questa giornata."; return@launch }
            val d = Relazioni.colloquio(p, tono, kotlin.random.Random.Default)
            dao.updatePlayer(p.copy(morale = (p.morale + d).coerceIn(0, 100)))
            dao.setStato(Stato("col_$playerId", g.toString()))
            inc("c_colloqui")
            _notice.value = "${p.name}: ${tono.nome.lowercase()}, morale ${segno(d)}."
            aggiornaTrofei(); caricaExtra()
        }
    }

    fun setPsicologo(l: Int) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            dao.setStatoInt("psicologo", l, 0, 3)
            _notice.value = if (l == 0) "Psicologo congedato." else
                "${Relazioni.PSICOLOGO[l.coerceIn(0, 3)]}: ${money(Relazioni.costoPsicologo(l))} l'anno, a fine stagione."
            caricaExtra()
        }
    }

    fun setMarketing(l: Int) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            dao.setStatoInt("marketing", l, 0, 3)
            _notice.value = if (l == 0) "Addetto marketing congedato." else
                "${Sponsors.MARKETING[l.coerceIn(0, 3)]}: ${money(Sponsors.costoMarketing(l))} l'anno, a fine stagione."
            caricaExtra()
        }
    }

    fun cercaSponsor() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            refreshSponsorOffers(me.id)
            _notice.value = "Il marketing ha trovato nuove offerte: le vedi in Dirigenza."
            caricaExtra()
        }
    }

    fun setPrezzo(settore: String, pct: Int) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val m = Abbonamenti.decode(dao.stato("prezzi")).toMutableMap()
            m[settore] = pct.coerceIn(Abbonamenti.PREZZO_MIN, Abbonamenti.PREZZO_MAX)
            dao.setStato(Stato("prezzi", Abbonamenti.encode(m)))
            caricaExtra()
            caricaStadio()
        }
    }

    private suspend fun mercatoAperto(): Boolean { caricaExtra(); return _extra.value.finestra.aperta }

    /** Presta un tuo giocatore a un club della tua nazione fino a fine stagione: incassi la quota del prestito. */
    fun prestaGiocatore(p: Player) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            if (!mercatoAperto()) { _notice.value = "${_extra.value.finestra.nome}: i prestiti si fanno solo nelle finestre."; return@launch }
            if (dao.stato("ffp_blocco") == _season.value) { _notice.value = "Mercato in entrata bloccato per il fair play finanziario."; return@launch }
            if (!Prestiti.puoPrestare(p, dao.playersOnce(me.id).size)) { _notice.value = "Non puoi prestare ${p.name}: rosa troppo corta o giocatore troppo anziano."; return@launch }
            val costo = Prestiti.costo(p)
            val dest = dao.allTeams().filter { it.nazione == me.nazione && it.id != me.id && !AllStar.isAllStar(it) && it.budget >= costo }
                .randomOrNull() ?: run { _notice.value = "Nessun club può prenderlo in prestito."; return@launch }
            val t = dao.team(me.id)
            dao.updatePlayer(p.copy(teamId = dest.id, starter = false))
            dao.updateTeam(dest.copy(budget = dest.budget - costo))
            dao.updateTeam(t.copy(budget = t.budget + costo))
            registra(t.id, "Prestito ${p.name} a ${dest.name}", costo, t.budget + costo)
            val l = Prestiti.decode(dao.stato("prestiti")) + Prestiti.Prestito(p.id, t.id, dest.id, Prestiti.riscatto(p), true)
            dao.setStato(Stato("prestiti", Prestiti.encode(l)))
            inc("c_prestiti")
            _notice.value = "${p.name} in prestito a ${dest.name}: incassi ${money(costo)}. Torna a fine stagione."
            aggiornaTrofei(); caricaExtra(); refreshClub()
        }
    }

    /** Prende in prestito un giocatore di un club della tua nazione: paghi la quota, poi puoi riscattarlo. */
    fun prendiInPrestito(p: Player) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            if (!mercatoAperto()) { _notice.value = "${_extra.value.finestra.nome}: i prestiti si fanno solo nelle finestre."; return@launch }
            if (!Prestiti.puoPrendere(dao.playersOnce(me.id).size)) { _notice.value = "Rosa piena."; return@launch }
            val costo = Prestiti.costo(p)
            val t = dao.team(me.id)
            if (costo > t.budget) { _notice.value = "Budget insufficiente per il prestito (${money(costo)})."; return@launch }
            val origine = dao.team(p.teamId)
            dao.updateTeam(origine.copy(budget = origine.budget + costo))
            dao.updateTeam(t.copy(budget = t.budget - costo))
            dao.updatePlayer(p.copy(teamId = t.id, starter = false))
            registra(t.id, "Prestito ${p.name} da ${origine.name}", -costo, t.budget - costo)
            val l = Prestiti.decode(dao.stato("prestiti")) + Prestiti.Prestito(p.id, origine.id, t.id, Prestiti.riscatto(p), false)
            dao.setStato(Stato("prestiti", Prestiti.encode(l)))
            inc("c_prestiti")
            _notice.value = "${p.name} arriva in prestito da ${origine.name} (${money(costo)}). Riscatto: ${money(Prestiti.riscatto(p))}."
            aggiornaTrofei(); caricaExtra(); refreshClub()
        }
    }

    fun riscatta(playerId: Long) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val l = Prestiti.decode(dao.stato("prestiti"))
            val pr = l.firstOrNull { it.playerId == playerId && !it.inUscita } ?: return@launch
            val t = dao.team(pr.destinazione)
            if (pr.riscatto > t.budget) { _notice.value = "Budget insufficiente per il riscatto (${money(pr.riscatto)})."; return@launch }
            val origine = dao.team(pr.origine)
            dao.updateTeam(origine.copy(budget = origine.budget + pr.riscatto))
            dao.updateTeam(t.copy(budget = t.budget - pr.riscatto))
            registra(t.id, "Riscatto giocatore", -pr.riscatto, t.budget - pr.riscatto)
            dao.setStato(Stato("prestiti", Prestiti.encode(l - pr)))
            _notice.value = "Riscatto completato: ${money(pr.riscatto)}."
            caricaExtra(); refreshClub()
        }
    }

    /** A fine stagione tutti i prestiti finiscono: i giocatori tornano al club di origine. */
    private suspend fun chiudiPrestiti() {
        val l = Prestiti.decode(dao.stato("prestiti"))
        if (l.isEmpty()) return
        l.forEach { pr -> dao.playerById(pr.playerId)?.let { dao.updatePlayer(it.copy(teamId = pr.origine, starter = false)) } }
        dao.setStato(Stato("prestiti", ""))
    }

    /** Le squadre All Star esistono una volta sola: ogni decennio ha la sua, con i giocatori storpiati. */
    /** Icone da giovani (25/12): al massimo [quante] nuove, in squadre a caso; chi è già arrivato non torna. */
    private suspend fun arrivanoIcone(quante: Int) {
        val k = it.androcalcio.engine.Icone.CHIAVE
        val arrivate = it.androcalcio.engine.Icone.decode(dao.stato(k))
        if (arrivate.size >= it.androcalcio.engine.Icone.TUTTE.size) return
        val presenti = dao.allPlayersRaw().mapNotNullTo(HashSet()) { p -> p.name.takeIf { n -> it.androcalcio.engine.Icone.di(n) != null } }
        val nuove = it.androcalcio.engine.Icone.arrivano(dao.allTeams(), arrivate, presenti, quante, kotlin.random.Random.Default)
        if (nuove.isNotEmpty()) dao.insertPlayers(nuove)
        dao.setStato(Stato(k, it.androcalcio.engine.Icone.encode(arrivate + presenti + nuove.map { p -> p.name })))
    }

    /**
     * Fa arrivare tutte le icone che mancano (26/12 sera, richiesta di Marco): carriere già iniziate, salvataggi caricati e partite importate.
     * Non tocca chi c'è già; chi è arrivato e si è ritirato non torna.
     */
    private suspend fun iconeSubito(avvisa: Boolean) {
        val I = it.androcalcio.engine.Icone
        val prima = I.decode(dao.stato(I.CHIAVE)).size
        db.withTransaction { arrivanoIcone(I.TUTTE.size) }
        val nuove = I.decode(dao.stato(I.CHIAVE)).size - prima
        if (avvisa && nuove > 0) salvaPosta(listOf(Posta.Messaggio(oggiEpoch(), Posta.Cat.MERCATO, "Sono arrivate $nuove icone, ragazzi di 10 anni con un grande futuro: le trovi in Cerca › Icone.", "MERCATO")))
    }

    /**
     * Abilità e potenziale sulla scala nuova ([it.androcalcio.engine.Scala], 27/12): una volta sola per ogni database (carriera nuova, vecchia,
     * slot caricato, file importato). Nelle carriere già iniziate prima si copia tutto nello slot "prima della modifica".
     */
    private suspend fun scalaNuova(carrieraVecchia: Boolean) {
        val S = it.androcalcio.engine.Scala
        if (dao.stato(S.CHIAVE) != null) return
        val mia = prefs.getLong("team_id", -1L)
        if (carrieraVecchia) runCatching {
            val t = dao.allTeams().firstOrNull { t -> t.id == mia }
            if (t != null) SaveSlots.save(ctx, db, SaveSlots.PRIMA, t.id, t.name, prefs.getInt("season_year", 2026), seasonName(prefs.getInt("season_year", 2026)))
            _slots.value = SaveSlots.list(ctx)
        }
        val rng = kotlin.random.Random.Default
        db.withTransaction {
            dao.allPlayersRaw().map { p -> (if (p.teamId != mia) S.icona(p, rng) else null) ?: S.giocatore(p) }.chunked(500).forEach { l -> dao.updatePlayers(l) }
            dao.allYouths().map { y -> S.ragazzo(y) }.chunked(500).forEach { l -> dao.updateYouths(l) }
            val scuole = it.androcalcio.engine.ScuoleCalcio
            dao.stato(scuole.CHIAVE)?.let { testo ->
                val st = scuole.decode(testo, mia)
                if (st.bambini.isNotEmpty()) dao.setStato(Stato(scuole.CHIAVE, scuole.encode(st.copy(bambini = st.bambini.map { b -> S.bambino(b) }))))
            }
            // confronti "com'era un mese fa": ripartono da oggi, altrimenti sembrerebbero tutti calati
            for (k in listOf(PreparatoreCapo.KEY_SNAP, PreparatoreCapo.KEY_SNAP_VIV)) dao.stato(k)?.let { v ->
                dao.setStato(Stato(k, PreparatoreCapo.codifica(PreparatoreCapo.decodifica(v).mapValues { e -> (e.value - S.PUNTI).coerceAtLeast(S.MINIMO) }))) }
            for (y in dao.youthsOnce(mia)) dao.stato("viv_prev_${y.id}")?.toIntOrNull()?.let { v -> dao.setStato(Stato("viv_prev_${y.id}", (v - S.PUNTI).coerceAtLeast(S.MINIMO).toString())) }
            dao.setStato(Stato(S.CHIAVE, "1"))
        }
        if (carrieraVecchia && mia > 0) salvaPosta(listOf(Posta.Messaggio(oggiEpoch(), Posta.Cat.MERCATO,
            "Abilità riviste: tutti i giocatori valgono 15 punti in meno, le gemme sono rare. Le icone e Gabriele Jannino restano com'erano. I prezzi e gli ingaggi non cambiano.", "MERCATO")))
    }

    private suspend fun assicuraAllStar() {
        val esistenti = dao.allTeams().filter { AllStar.isAllStar(it) }.map { it.name }.toSet()
        for (d in AllStar.DECENNI) {
            if (d.nome in esistenti) continue
            val id = dao.insertTeams(listOf(AllStar.squadra(d))).first()
            // se la scala nuova e' gia' applicata, la squadra arriva gia' convertita
            dao.insertPlayers(AllStar.rosa(d, id).let { l -> if (dao.stato(it.androcalcio.engine.Scala.CHIAVE) != null) l.map { p -> it.androcalcio.engine.Scala.giocatore(p) } else l })
        }
    }

    private suspend fun ripristinaAllStar() {
        val ids = dao.allTeams().filter { AllStar.isAllStar(it) }.map { it.id }.toSet()
        if (ids.isEmpty()) return
        val rosa = dao.allPlayers().filter { it.teamId in ids && (it.injuredRounds > 0 || it.condition < 100) }
        if (rosa.isNotEmpty()) dao.updatePlayers(rosa.map { it.copy(injuredRounds = 0, condition = 100) })
    }

    /** Infortuni extra nei livelli difficili: ogni partita c'è una piccola probabilità che un giocatore si faccia male. */
    private fun infortunioExtra(prima: List<Player>, dopo: List<Player>, giocati: Set<Long>, rng: kotlin.random.Random): List<Player> {
        val pct = -Difficolta.prevenzioneExtra(_opzioni.value.difficolta, profiloPersonalizzato())
        if (pct <= 0 || rng.nextInt(100) >= pct) return dopo
        val sani = dopo.filter { it.id in giocati && it.injuredRounds == 0 }
        val v = sani.randomOrNull(rng) ?: return dopo
        return dopo.map { if (it.id == v.id) Infortuni.inPartita(it, rng) else it }
    }

    // ---- Opzioni (schermata Opzioni): salvate nelle preferenze ----
    data class Opzioni(val difficolta: Int = Difficolta.NORMALE, val velocita: Int = 1, val suoni: Boolean = true, val musicaMenu: Boolean = true)
    private val _opzioni = MutableStateFlow(Opzioni(
        prefs.getInt("difficolta5", if (prefs.contains("difficolta")) Difficolta.daVecchio(prefs.getInt("difficolta", 1)) else Difficolta.NORMALE),
        prefs.getInt("velocita_live", 1), prefs.getBoolean("suoni_on", true), prefs.getBoolean("musica_menu", true)))
    val opzioni: StateFlow<Opzioni> = _opzioni
    fun setMusicaMenu(on: Boolean) {
        prefs.edit().putBoolean("musica_menu", on).apply(); _opzioni.value = _opzioni.value.copy(musicaMenu = on)
    }
    fun setSuoni(on: Boolean) {
        prefs.edit().putBoolean("suoni_on", on).apply(); _opzioni.value = _opzioni.value.copy(suoni = on)
    }
    fun setDifficolta(d: Int) {
        prefs.edit().putInt("difficolta5", d).apply(); _opzioni.value = _opzioni.value.copy(difficolta = d)
    }

    /** Profilo "Personalizzata": budget, incassi, infortuni e dirigenza in percentuale. */
    fun profiloPersonalizzato() = Difficolta.Profilo(
        prefs.getInt("dif_budget", 100), prefs.getInt("dif_incassi", 100),
        prefs.getInt("dif_infortuni", 100), prefs.getInt("dif_dirigenza", 100)).coerente()
    private val _profilo = MutableStateFlow(profiloPersonalizzato())
    val profilo: StateFlow<Difficolta.Profilo> = _profilo
    fun setProfilo(p: Difficolta.Profilo) {
        val c = p.coerente()
        prefs.edit().putInt("dif_budget", c.budget).putInt("dif_incassi", c.incassi)
            .putInt("dif_infortuni", c.infortuni).putInt("dif_dirigenza", c.dirigenza).apply()
        _profilo.value = c
    }
    fun setVelocita(v: Int) {
        prefs.edit().putInt("velocita_live", v).apply(); _opzioni.value = _opzioni.value.copy(velocita = v)
    }

    // ---- Partita dal vivo: pausa, velocità, cambi e mentalità decisi da te ----
    /** Cosa è cambiato a un tuo giocatore dopo la partita (morale, infortunio, condizione, crescita). */
    data class EsitoGiocatore(
        val moraleDelta: Int, val infortunioTurni: Int, val condizione: Int, val miglioramenti: List<String>
    )
    data class LiveInfo(
        val m: LiveMatch, val tick: Int = 0, val paused: Boolean = false, val speed: Int = 1,
        val userHome: Boolean = true, val league: MatchResult? = null, val saved: Boolean = false,
        val meteo: String = "", val esito: Map<Long, EsitoGiocatore> = emptyMap(),
        val atmosfera: String = "",
        val tempo: Meteo.Tempo = Meteo.Tempo.NUVOLOSO, val prato: Meteo.Campo = Meteo.Campo.BUONO,
        /** Meteo completo (sera, cambio in partita) per la grafica. */
        val condizioni: Meteo.Condizioni? = null,
        val rigori: it.androcalcio.engine.SerieRigori? = null,
        /** C1: partita simulata con cronaca veloce a testo (nessuna grafica, nessuna azione giocabile). */
        val testo: Boolean = false,
        /** Lavoro 6: dati delle formazioni prima del fischio (allenatori, stadio). */
        val pre: PrePartita = PrePartita()
    )
    data class PrePartita(
        val allenatoreCasa: String = "", val allenatoreOspiti: String = "",
        val stileCasa: String = "", val stileOspiti: String = "",
        val stadio: String = "", val capienza: Int = 0,
        /** Ex della tua squadra fra gli avversari (vuoto = nessuno). */
        val ex: String = "",
        /** 26/12: per la scheda degli allenatori prima del fischio. */
        val casa: Momento = Momento(), val ospiti: Momento = Momento()
    )
    /** Momento di una squadra: ultime cinque in campionato (V, N, P), posizione (0 = non ancora in classifica), fama dell'allenatore 0..100. */
    data class Momento(val ultime: String = "", val posizione: Int = 0, val squadre: Int = 0, val fama: Int = 0)
    private suspend fun momentoDi(t: Team, mia: Boolean): Momento {
        val ms = dao.matchesOnce(key(t), _season.value).filter { !Cup.isCup(it.round) }
        val fama = if (mia) dao.statoInt(StatoKeys.REPUTAZIONE) else Allenatori.decode(dao.stato(Allenatori.KEY))[t.id]?.fama ?: Allenatori.FAMA_INIZIALE
        val sq = if (ms.any { it.played }) standings(dao.teamsOfLeague(t.nazione, t.campionato), ms) else emptyList()
        return Momento(it.androcalcio.engine.ClassificaExtra.forma(t.id, ms), sq.indexOfFirst { r -> r.team.id == t.id } + 1, sq.size, fama.coerceIn(0, 100))
    }
    private var pendingCup: MatchResult? = null
    private val _live = MutableStateFlow<LiveInfo?>(null)
    val live: StateFlow<LiveInfo?> = _live
    private var liveJob: kotlinx.coroutines.Job? = null

    private fun bump() { _live.value = _live.value?.let { it.copy(tick = it.tick + 1) } }

    private suspend fun buildLive(home: Team, away: Team, userHome: Boolean, league: MatchResult?): LiveInfo {
        val staffBy = dao.allStaff().groupBy { it.teamId }
        val me = if (userHome) home else away
        val squalMie = Disciplina.decode(dao.stato("squal")).keys
        val rosaCompleta = dao.playersOnce(me.id)
        val all = conPremio(rosaCompleta.filter { it.id !in squalMie })
        val nSqual = rosaCompleta.size - all.size
        if (nSqual > 0) avviso("$nSqual ${if (nSqual == 1) "squalificato" else "squalificati"}: oggi non gioca${if (nSqual == 1) "" else "no"}.")
        val res = Lineup.resolve(all, _formation.value)
        if (res.notes.isNotEmpty()) _notice.value = res.notes.joinToString("\n")
        val dentroMio = res.xi.map { it.id }.toSet()
        val myBench = Medical.available(all).filter { it.id !in dentroMio }
        val opp = Medical.available(dao.playersOnce(if (userHome) away.id else home.id))
        val oppF = schemaInPartita(if (userHome) away.id else home.id, kotlin.random.Random.Default)
        val tiriMe = tiriDi(me.id)
        val msLega = dao.matchesOnce(key(me), _season.value)
        val totaliMeteo = msLega.filter { !Cup.isCup(it.round) }.maxOfOrNull { it.round } ?: 38
        // Senza partita di calendario (spareggi) si è a fine stagione, non alla 1ª giornata
        val cond = condizioni(league?.round ?: totaliMeteo, totaliMeteo, home,
            userHome, Migliorie.decodeFatte(dao.stato("migliorie_fatte")), league?.league ?: "")
        val ultrasM = dao.stato("ultras")?.toIntOrNull() ?: 60
        val scioperoOra = userHome && dao.statoInt(Tifoserie.KEY_SCIOPERO) > 0
        val coreo = userHome && !scioperoOra && dao.stato("coreo") == "1"
        val atm = if (scioperoOra) Tifoserie.ATMOSFERA_SCIOPERO else (Atmosfera.valore(dao.statoInt(StatoKeys.TIFOSI), userHome, home.stadiumCapacity) +
            (if (userHome) (ultrasM - 60) / 6 else 0) + (if (coreo) 8 else 0)).coerceIn(0, 100).let { a0 ->
                if (!userHome) a0 else {
                    // Stadio personale: strutture (copertura, luci, maxischermo...) e curva piena scaldano l'ambiente
                    val fatteS = Migliorie.decodeFatte(dao.stato("migliorie_fatte"))
                    val curva = StadioPersonale.settori(fatteS).first { it.id == "curva" }
                    val rc = Abbonamenti.riempimento(0.5, dao.statoInt(StatoKeys.TIFOSI),
                        Abbonamenti.decode(dao.stato("prezzi")).getValue("curva"), curva.elasticita)
                    (StadioPersonale.atmosfera(a0, fatteS, rc) + IdeeStaff.attuale.casa + DirittiTv.orario.atmosfera).coerceIn(0, 100)   // lavoro 108: irrigazione, erba, coro
                }
            }
        if (coreo) dao.setStato(Stato("coreo", ""))
        // Prevenzione infortuni: i punti tolti alla fragilità dei tuoi giocatori contano dal vivo
        selectedTeam.value?.let { t -> dao.playersOnce(t.id).forEach { pl -> dao.stato(Fisio.chiavePrev(pl.id))?.toIntOrNull()?.let { Fisio.riduzioni[pl.id] = it } } }
        aggiornaModIniziative()
        aggiornaTv()
        ricaricaCarico()
        // 16/12 (Marco): in campo le maglie dell'editor (e la divisa della tua squadra) al posto dei colori del club
        val (homeK, awayK) = runCatching {
            val mia = selectedTeam.value?.id
            val club = Maglie.decodeClub(dao.stato(Maglie.KEY_CLUB))
            suspend fun divisa(t: Team) = if (t.id == mia) Maglie.Divisa.decode(dao.stato(Maglie.KEY)) else club[t.id]
            val dh = divisa(home); val da = divisa(away)
            val (kh, ka) = Maglie.kitInCampo(dh, da, home.colorPrimary)
            it.androcalcio.ui.MaglieInCampo.kit = listOfNotNull(kh?.let { home.id to it }, ka?.let { away.id to it }).toMap()
            val (ch, ca) = Maglie.coloriInCampo(dh, da, home.colorPrimary)
            (ch?.let { home.copy(colorPrimary = it.first, colorSecondary = it.second) } ?: home) to
                (ca?.let { away.copy(colorPrimary = it.first, colorSecondary = it.second) } ?: away)
        }.getOrDefault(home to away)
        val m = LiveMatch(
            homeK, if (userHome) res.xi else opp, awayK, if (userHome) opp else res.xi,
            if (userHome) _formation.value else oppF, if (userHome) oppF else _formation.value,
            Staffing.skill(staffBy, home.id, Staffing.ALLENATORE), Staffing.skill(staffBy, away.id, Staffing.ALLENATORE),
            if (userHome) _mentality.value else null, if (userHome) null else _mentality.value,
            if (userHome) myBench else null, if (userHome) null else myBench,
            manualHome = userHome, manualAway = !userHome,
            homePress = if (userHome) _pressing.value else null, awayPress = if (userHome) null else _pressing.value,
            homeLine = if (userHome) _line.value else null, awayLine = if (userHome) null else _line.value,
            homeAmp = if (userHome) _ampiezza.value else Ampiezza.NORMALE, awayAmp = if (userHome) Ampiezza.NORMALE else _ampiezza.value,
            homeStile = if (userHome) null else Staffing.stile(staffBy, home.id),
            awayStile = if (userHome) Staffing.stile(staffBy, away.id) else null,
            homeTiri = if (userHome) tiriMe else SetPieces.NONE, awayTiri = if (userHome) SetPieces.NONE else tiriMe,
            meteoGol = cond.fattoreGol() * (if (userHome) Prato.fattore(dao.statoInt(Prato.KEY)) else 1.0),
            trapH = userHome && _trappola.value, trapA = !userHome && _trappola.value,
            homePiano = if (userHome) _piano.value else pianoAi(home, opp, staffBy, grandi()),
            awayPiano = if (userHome) pianoAi(away, opp, staffBy, grandi()) else _piano.value,
            arbitro = Disciplina.arbitro(dao.statoInt("c_partite") + 1, _season.value.hashCode().toLong()),
            varAttivo = true, immersivo = true, atmosfera = atm,
            homeFasce = if (userHome) _fasce.value else Fasce.MISTO, awayFasce = if (userHome) Fasce.MISTO else _fasce.value,
            homeSchema = if (userHome) _schemaPiazzati.value else SchemaPiazzati.NORMALE,
            awaySchema = if (userHome) SchemaPiazzati.NORMALE else _schemaPiazzati.value,
            homePiazzati = if (userHome) _piazzati.value else null, awayPiazzati = if (userHome) null else _piazzati.value,
            homePosizioni = if (userHome) _posizioniFase.value else null, awayPosizioni = if (userHome) null else _posizioniFase.value,
            // intesa di coppia: solo partite ufficiali (league = null è un'amichevole)
            homeIntesa = if (league != null) intesaOggi(home.id, oggiEpoch()) else emptyMap(),
            awayIntesa = if (league != null) intesaOggi(away.id, oggiEpoch()) else emptyMap(),
            homeIstr = if (userHome) istruzioniDi(home.id) else Istruzioni.Dati(),
            awayIstr = if (userHome) Istruzioni.Dati() else istruzioniDi(away.id),
            meteo = cond,
            mente = Mente.decode(dao.stato(Mente.KEY)),
            panchinaH = panchinaDi(staffBy, home.id), panchinaA = panchinaDi(staffBy, away.id)
        )
        m.rigoriMiei = userHome   // rigori giocabili (lavoro 11)
        m.analistaMio = staffBy[if (userHome) home.id else away.id]?.firstOrNull { it.role == Staffing.ANALISTA }?.skill?.let { (it + IdeeStaff.attuale.analisi).coerceAtMost(99) } ?: -1   // lavoro 96
        m.azioniGiocabili = it.androcalcio.engine.ModoPartita.giocaTutto   // azioni giocabili (lavori 9 e 10)
        m.parateGiocabili = prefs.getBoolean("parate_giocabili", false)   // parate giocabili (miglioria 14)
        m.infortuniAScelta = true   // 26/12: se si fa male un tuo giocatore decidi tu
        m.piazzatiGiocabili = prefs.getBoolean("piazzati_giocabili", true)   // piazzati giocabili (Marco 09/12): acceso di default
        val exOggi = exContro(me, if (userHome) away else home, opp)
        m.ex = exOggi
        assistVisti.clear(); assistUltimo = -1; _consiglio.value = null
        // Lavoro 6: allenatori e stadio per le formazioni prima della partita
        val mioNome = nomeAllenatoreSalvato().let { (n, c) -> "$n $c".trim() }.ifEmpty { "Tu" }
        fun allenatore(t: Team) = if (t.id == me.id) mioNome else staffBy[t.id]?.firstOrNull { it.role == Staffing.ALLENATORE }?.name ?: "—"
        fun stileDi(t: Team) = if (t.id == me.id) "" else Staffing.stile(staffBy, t.id)?.label.orEmpty()
        val stadio = (if (home.id == me.id) dao.stato(StadioPersonale.KEY_NOME)?.takeIf { it.isNotBlank() } else null)
            ?: StadioPersonale.nomePredefinito(home.name)
        return LiveInfo(m, speed = _opzioni.value.velocita, userHome = userHome, league = league, meteo = cond.descrizione(),
            atmosfera = "${Atmosfera.etichetta(atm)} ($atm%)",
            tempo = cond.tempo, prato = cond.campo, condizioni = cond,
            pre = PrePartita(allenatore(home), allenatore(away), stileDi(home), stileDi(away), stadio, home.stadiumCapacity,
                exOggi.firstOrNull()?.let { e -> "Ex in campo · " + ExInCampo.riga(e) }.orEmpty(),
                casa = momentoDi(home, home.id == me.id), ospiti = momentoDi(away, away.id == me.id)))
    }

    /** Abilità di allenatore e vice (50 = neutro se manca): quanto sanno scuotere la squadra dopo un gol subito. */
    private fun panchinaDi(staffBy: Map<Long, List<it.androcalcio.data.Staff>>, id: Long): Pair<Int, Int> =
        Staffing.skill(staffBy, id, Staffing.ALLENATORE) to Staffing.skill(staffBy, id, Staffing.ASSISTENTE)

    // Assistente dell'allenatore in partita: consiglio corrente, livello scelto (0 attivo, 1 discreto, 2 muto)
    private val _assistLiv = MutableStateFlow(prefs.getInt("assistente_livello", 0).coerceIn(0, 2))
    val assistenteLivello: StateFlow<Int> = _assistLiv
    fun setAssistenteLivello(v: Int) {
        prefs.edit().putInt("assistente_livello", v).apply(); _assistLiv.value = v
        if (v == 2) _consiglio.value = null
    }
    private val _consiglio = MutableStateFlow<AssistenteLive.Consiglio?>(null)
    val consiglio: StateFlow<AssistenteLive.Consiglio?> = _consiglio
    private val assistVisti = mutableSetOf<String>()
    private var assistUltimo = -1

    private fun aggiornaAssistente(i: LiveInfo) {
        val cur = _consiglio.value
        if (cur != null && i.m.minute - cur.minuto > 8) _consiglio.value = null
        if (_consiglio.value != null) return
        val c = AssistenteLive.consiglia(i.m, i.userHome, AssistenteLive.Livello.values()[_assistLiv.value], assistVisti, assistUltimo) ?: return
        _consiglio.value = c; assistVisti += c.id; assistUltimo = c.minuto
        if (c.urgenza >= 3 && i.m.minute > 3) setLivePaused(true)   // un consiglio urgente ferma la partita per lasciarti decidere
    }

    fun chiudiConsiglio() { _consiglio.value = null; setLivePaused(false) }

    /** Esegue l'azione proposta (tranne il cambio, che apre la scelta del sostituto) e restituisce l'azione. */
    fun applicaConsiglio(): AssistenteLive.Azione? {
        val c = _consiglio.value ?: return null
        when (val a = c.azione) {
            is AssistenteLive.Azione.Mentalita -> liveMentality(a.m)
            is AssistenteLive.Azione.Contropiede -> liveContropiede(a.on)
            is AssistenteLive.Azione.Ritmo -> liveRitmo(a.r)
            else -> {}
        }
        _consiglio.value = null
        if (c.azione !is AssistenteLive.Azione.Cambio) setLivePaused(false)
        return c.azione
    }

    private fun startTicker() {
        liveJob?.cancel()
        liveJob = viewModelScope.launch(gestoreErrori) {
            var cambioFatto = false
            var ultimoCond = -10
            while (true) {
                val i = _live.value ?: return@launch
                if (i.m.finished) break
                // L'orologio aspetta la fine dell'azione animata (Marco 07/12), al massimo 8 secondi (i secondi dell'orologio rallentano, non si fermano)
                var attesa = 0
                while (azioneInCorso && attesa < 80 && (_live.value?.let { !it.paused && it.speed < 20 } == true)) { kotlinx.coroutines.delay(100); attesa++ }
                while (it.androcalcio.ui.StilePartita.prepara && (_live.value?.let { v -> v.speed < 20 && !v.testo } == true)) kotlinx.coroutines.delay(100)   // 83Kfake: si aspetta lo stadio
                if (!i.paused) {
                    i.m.step()
                    if (!i.testo) aggiornaAssistente(i)   // nella cronaca a testo un consiglio urgente metteva in pausa e nessuno poteva riprendere
                    val c = _cambioPronto.value
                    if (c > 0 && !cambioFatto && i.m.minute >= c) { cambioFatto = true; i.m.cambioProgrammato(i.userHome) }
                    val cc = _cambioCond.value
                    if (cc != 0 && i.m.minute - ultimoCond >= 5 && i.m.cambioCondizionato(i.userHome, cc)) ultimoCond = i.m.minute
                    bump()
                }
                if (i.testo && i.m.finished) break
                kotlinx.coroutines.delay((if (i.testo) (if (i.speed >= 20) 15L else 450L) else if (i.speed >= 20) 100L else if (i.speed <= 0) 8000L else 4000L / i.speed).let { if (_risparmio.value) maxOf(it, 125L) else it })
            }
            // C1: a fine cronaca si passa al resoconto normale (veloce, senza replay)
            if (_live.value?.testo == true) _live.value = _live.value?.copy(speed = 20)
            finishLive()
        }
    }

    /** C1: "Salta al risultato" della cronaca a testo. */
    fun saltaAlRisultato() { _live.value = _live.value?.copy(speed = 20, paused = false) }

    /** Prossima giornata guardando la tua partita: le altre si giocano subito in automatico. */
    fun playNextRoundLive(testo: Boolean = false) {
        lavoroLungo("Preparazione della partita…") {
            val t = selectedTeam.value ?: return@lavoroLungo
            if (!prontoPerLaPartita()) return@lavoroLungo
            val ms = dao.matchesOnce(key(t), _season.value) + dao.matchesOnce(Cup.key(t.nazione), _season.value) +
                europaMia(t, _season.value)
            val mine = ms.filter { !it.played && (it.homeTeamId == t.id || it.awayTeamId == t.id) }.minByOrNull { Turni.chiave(it) }
            if (mine == null && ms.none { !it.played }) return@lavoroLungo
            runRounds(false, mine?.id, fino = mine?.let { Turni.chiave(it) })
            if (mine == null) { _notice.value = "Non hai altre partite in programma: le restanti sono state simulate."; return@lavoroLungo }
            val teamsById = squadreInGioco(t, listOf(mine))
            val h = teamsById[mine.homeTeamId] ?: return@lavoroLungo
            val a = teamsById[mine.awayTeamId] ?: return@lavoroLungo
            val li = buildLive(h, a, h.id == t.id, mine)
            if (testo) {
                li.m.senzaScelte()
                _live.value = li.copy(testo = true, speed = 1)
            } else _live.value = li
            startTicker()
        }
    }

    fun setLivePaused(p: Boolean) { _live.value = _live.value?.copy(paused = p) }
    /** Un'azione animata è in corso nella partita dal vivo: l'orologio aspetta (scritta da LiveMatchScreen). */
    @Volatile var azioneInCorso = false
    fun setLiveSpeed(x: Int) { _live.value = _live.value?.copy(speed = x) }
    fun liveSub(out: Player, inP: Player) {
        val i = _live.value ?: return
        if (!i.m.substitute(i.userHome, out, inP)) _notice.value = "Cambio non possibile."
        bump()
    }
    /** Infortunio di un tuo giocatore: [entra] lo sostituisce, [tieni] lo lascia in campo, altrimenti esce e si resta in meno. */
    fun liveInfortunio(entra: Player? = null, tieni: Boolean = false) {
        val i = _live.value ?: return
        if (!i.m.risolviInfortunio(entra, tieni)) _notice.value = "Cambio non possibile."
        bump()
    }
    fun liveModulo(f: Formation) { val i = _live.value ?: return; i.m.setModulo(i.userHome, f); bump() }
    fun liveRitmo(r: Ritmo) { val i = _live.value ?: return; i.m.setRitmo(i.userHome, r); bump() }
    /** Urlo dalla panchina (lavoro 12): false se è troppo presto dall'ultimo. */
    fun liveUrla(u: it.androcalcio.engine.Urli.Urlo): Boolean { val i = _live.value ?: return false; val ok = i.m.urla(i.userHome, u); bump(); return ok }
    /** Parola a un giocatore (lavoro 12): effetto in partita; il morale cambia anche nel database. */
    fun liveParla(p: Player, w: it.androcalcio.engine.Urli.Parola): it.androcalcio.engine.Urli.Esito? {
        val i = _live.value ?: return null
        val e = i.m.parla(i.userHome, p, w) ?: return null
        if (e.morale != 0) viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            dao.updatePlayers(dao.playersOnce(me.id).filter { it.id == p.id }.map { it.copy(morale = (it.morale + e.morale).coerceIn(0, 100)) })
        }
        bump()
        return e
    }
    fun liveContropiede(on: Boolean) { val i = _live.value ?: return; i.m.setContropiede(i.userHome, on); bump() }
    fun livePressing(p: Pressing) { val i = _live.value ?: return; i.m.setPressing(i.userHome, p); bump() }
    fun liveLine(l: DefLine) { val i = _live.value ?: return; i.m.setLine(i.userHome, l); bump() }

    fun liveMentality(m: Mentality) {
        val i = _live.value ?: return
        i.m.setMentality(i.userHome, m); bump()
    }
    /** Salta alla fine: i cambi rimasti li fa l'allenatore. */
    fun liveSkip() {
        val i = _live.value ?: return
        i.m.runToEnd(); bump()
    }

    /** Fine partita: per il campionato salva risultato, marcatori, infortuni e forma. */
    private suspend fun finishLive() {
        val i = _live.value ?: return
        if (i.saved) return
        val mr = i.league
        var esito: Map<Long, EsitoGiocatore> = emptyMap()
        if (mr != null) {
            val r = i.m.report()
            val t = selectedTeam.value
            val prima = t?.let { dao.playersOnce(it.id) }.orEmpty().associateBy { it.id }
            // Forma: si aggiungono i voti dei giocatori della tua squadra (ultimi cinque)
            if (t != null) for (p in r.playedPlayers) if (p.id in (if (i.userHome) r.homePlayed else r.awayPlayed)) {
                val k = Forma.key(p.id)
                dao.setStato(Stato(k, Market.registraVoto(p.id, r.playerRatings[p.id] ?: 6.0, dao.stato(k))))
            }
            val lg = mr.league
            dao.updateMatch(mr.copy(homeGoals = r.homeGoals, awayGoals = r.awayGoals, played = true))
            salvaStatistiche(_season.value, HashMap<Long, PlayerStat>().also { accumulaStat(it, _season.value, mr.homeTeamId, mr.awayTeamId, r) })
            dao.insertGoals(r.events.filter { it.type == EventType.GOAL && it.playerId != 0L }.map {
                Goal(season = _season.value, league = lg, round = mr.round,
                    teamId = if (it.home) mr.homeTeamId else mr.awayTeamId, playerId = it.playerId)
            })
            // Album dei gol (07/12): i gol della tua squadra, con marcatore, minuto e risultato finale (ultimi 40)
            t?.let { tm ->
                val avv = dao.team(if (mr.homeTeamId == tm.id) mr.awayTeamId else mr.homeTeamId)
                val miei = r.events.filter { it.type == EventType.GOAL && it.home == i.userHome }
                if (miei.isNotEmpty()) {
                    val ris = if (i.userHome) "${r.homeGoals}-${r.awayGoals}" else "${r.awayGoals}-${r.homeGoals}"
                    val nuove = miei.map { e ->
                        val chi = e.text.substringAfter("! ", "").substringBefore(" (").ifBlank { "?" }
                        "${_season.value}¦${e.minute}'¦$chi¦${avv.shortName}¦$ris"
                    }
                    val vecchie = dao.stato("album_gol").orEmpty().split("§").filter { it.isNotBlank() }
                    dao.setStato(Stato("album_gol", (vecchie + nuove).takeLast(40).joinToString("§")))
                }
            }
            t?.let {
                registraPartita(it, dao.team(if (mr.homeTeamId == it.id) mr.awayTeamId else mr.homeTeamId), mr.homeTeamId == it.id, r, live = true)
                dopoMiaPartita(it.id, mr.copy(homeGoals = r.homeGoals, awayGoals = r.awayGoals), evento = true)
            }
            val staffBy = dao.allStaff().groupBy { it.teamId }
            val rng = kotlin.random.Random.Default
            val giornoIntesa = if (Turni.eCampionato(Turni.chiave(mr))) DateGiornate.data(DateGiornate.anno(_season.value), mr.round).toEpochDay() else oggiEpoch()
            // lavoro 111: giorni di stop passati dall'ultima volta (la tua squadra li scala ogni giorno vissuto)
            val ultimoInf = Infortuni.leggiUltimo(dao.stato(Infortuni.KEY_ULTIMO))
            val giornoM = Turni.data(DateGiornate.anno(_season.value), Turni.chiave(mr)).toEpochDay()
            for (id in listOf(mr.homeTeamId, mr.awayTeamId)) {
                val played = if (id == mr.homeTeamId) r.homePlayed else r.awayPlayed
                val beforeP = dao.playersOnce(id)
                aggiornaIntesa(id, r, played, beforeP, giornoIntesa)
                val aggiornati = Medical.afterMatch(beforeP, played, Staffing.cura(staffBy, id), rng,
                    planFor(id, t?.id), Staffing.skill(staffBy, id, Staffing.ALLENATORE), Infortuni.giorniDa(ultimoInf, id, giornoM)).also { accrueInsurance(id, beforeP, it); registraInfortuni(id, beforeP, it) }
                val finali0 = if (id == t?.id) infortunioExtra(beforeP, aggiornati, played, rng) else aggiornati
                // Chi si è fatto male durante la partita resta fuori qualche giorno
                val finali = finali0.map { p -> if (p.id !in r.infortunati) p else r.referti[p.id]?.let { x -> p.copy(injuredRounds = maxOf(p.injuredRounds, x.giorni), infortunio = Infortuni.codifica(x.tipo, maxOf(p.injuredRounds, x.giorni))) }
                    ?: if (p.injuredRounds == 0) Infortuni.inPartita(p, rng) else p }
                scriviGiocatori(finali.map { p -> if (p.id in played) apprendiRuolo(p) else p })
            }
            dao.setStato(Stato(Infortuni.KEY_ULTIMO, Infortuni.scriviUltimo(ultimoInf)))
            if (Tratti.sporco) { Tratti.sporco = false; dao.setStato(Stato("tratti", Tratti.encode())) }
            // Cosa è cambiato ai miei giocatori, per la schermata di fine partita
            if (t != null) esito = dao.playersOnce(t.id).mapNotNull { dopo ->
                val p = prima[dopo.id] ?: return@mapNotNull null
                val novita = buildList {
                    if (dopo.overall != p.overall) add("Livello ${if (dopo.overall > p.overall) "+" else ""}${dopo.overall - p.overall}")
                    if (dopo.fo != p.fo) add("Forma ${if (dopo.fo > p.fo) "+" else ""}${dopo.fo - p.fo}")
                    listOf(Triple(dopo.sec2, dopo.aff2, p.aff2 to p.sec2), Triple(dopo.sec3, dopo.aff3, p.aff3 to p.sec3),
                        Triple(dopo.sec4, dopo.aff4, p.aff4 to p.sec4)).plus(RuoliExtra.decode(dopo.ruoliExtra).map { (r, a) ->
                            Triple(r, a, (RuoliExtra.decode(p.ruoliExtra)[r] ?: -1) to r) }).forEach { (ruolo, aff, vecchio) ->
                        if (ruolo.isNotEmpty() && (ruolo != vecchio.second || aff > vecchio.first))
                            add("Ruolo ${TacticalRoles.label(ruolo)} al $aff%")
                    }
                }
                dopo.id to EsitoGiocatore(dopo.morale - p.morale, dopo.injuredRounds.takeIf { it > p.injuredRounds } ?: 0,
                    dopo.condition, novita)
            }.toMap()
        }
        var serie: it.androcalcio.engine.SerieRigori? = null
        if (mr != null && Cup.isCup(mr.round)) {
            // Partita di coppa: supplementari e rigori se in parità (i rigori li scegli tu), poi il turno successivo
            selectedTeam.value?.let { t ->
                val europea = CoppeEuropee.isEuropea(mr.league)
                val tutte = dao.matchesOnce(if (europea) mr.league else Cup.key(t.nazione), _season.value)
                val partita = tutte.find { it.id == mr.id }
                val prov = partita?.let {
                    if (europea) CoppeEuropee.finalizza(it, tutte, kotlin.random.Random.Default)
                    else Cup.finalize(it, tutte, kotlin.random.Random.Default)
                }
                if (prov != null && prov.homePens >= 0) {
                    pendingCup = prov.copy(homePens = -1, awayPens = -1)
                    serie = it.androcalcio.engine.SerieRigori(i.userHome,
                        rigoristiCasa = i.m.rigoristi(true), rigoristiOspiti = i.m.rigoristi(false), analista = i.m.analistaMio)
                    _notice.value = "Parità anche dopo i supplementari (${prov.homeGoals}-${prov.awayGoals}): si va ai rigori."
                } else {
                    if (prov != null && prov != partita) dao.updateMatch(prov)
                    chiudiCoppa(t)
                }
            }
        }
        val gs = garaSp
        if (mr == null && gs != null && gs.esito == null && gs.parziale == null) {
            val r = i.m.report()
            var ga = if (gs.altoInCasa) r.homeGoals else r.awayGoals
            var gb = if (gs.altoInCasa) r.awayGoals else r.homeGoals
            val pari = { gs.decisiva && gs.precAlto + ga == gs.precBasso + gb }
            if (pari() && gs.regola != Spareggi.Regola.PIAZZATA) {
                val rngS = kotlin.random.Random.Default
                val sa = Spareggi.poisson(Spareggi.ET_LAMBDA, rngS); val sb = Spareggi.poisson(Spareggi.ET_LAMBDA, rngS)
                ga += sa; gb += sb
                val (sc, so) = if (gs.altoInCasa) sa to sb else sb to sa
                avviso("Supplementari: ${i.m.home.name} $sc, ${i.m.away.name} $so.")
            }
            if (pari() && gs.regola == Spareggi.Regola.SUPPL_RIGORI) {
                gs.parziale = ga to gb
                serie = it.androcalcio.engine.SerieRigori(i.userHome,
                        rigoristiCasa = i.m.rigoristi(true), rigoristiOspiti = i.m.rigoristi(false), analista = i.m.analistaMio)
                avviso("Ancora parità: si va ai rigori.")
            } else {
                gs.esito = EsitoGara(ga, gb)
                if (pari()) avviso("Parità: passa la squadra meglio piazzata in campionato.")
            }
        }
        if (mr == null && gs == null) chiudiAmichevole(i)
        _live.value = _live.value?.copy(saved = true, tick = i.tick + 1, esito = esito, rigori = serie)
    }

    /** Fine del turno di coppa: risolve le altre partite e sorteggia il turno successivo. */
    private suspend fun chiudiCoppa(t: Team) {
        finalizeCup(t.nazione, _season.value, kotlin.random.Random.Default)
        val ck = Cup.key(t.nazione)
        val nation = dao.allTeams().filter { it.nazione == t.nazione }
        dao.insertMatches(Cup.nextStage(dao.matchesOnce(ck, _season.value), nation, strengthOf(),
            _season.value, ck, t.nazione, kotlin.random.Random.Default))
        avanzaEuropa(_season.value)
    }

    /** Rigore in partita: lato 0/1/2, -1 = lo lascio al computer. */
    /** Azione giocata: esito per il motore (0 gol, 1 parata, 2 fuori, 3 palla persa, -1 computer). */
    fun azioneLive(esito: Int, chi: Player?) { _live.value?.m?.risolviAzione(esito, chi); bump() }

    /** Entra in campo o esci (lavoro 10): da ora le occasioni si giocano con i tasti. */
    fun setAzioniGiocabili(on: Boolean) { _live.value?.m?.azioniGiocabili = on; bump() }

    fun rigoreLive(lato: Int) { _live.value?.m?.risolviRigore(lato); bump() }

    /** Parate giocabili (miglioria 14): accese o spente, si ricorda per le prossime partite. */
    fun setParateGiocabili(on: Boolean) { _live.value?.m?.parateGiocabili = on; prefs.edit().putBoolean("parate_giocabili", on).apply(); bump() }
    fun parataLive(lato: Int) { _live.value?.m?.risolviParata(lato); bump() }

    /** Piazzati giocabili (Marco 09/12): punizioni e angoli della tua squadra con la freccia; si ricorda. */
    fun setPiazzatiGiocabili(on: Boolean) { _live.value?.m?.piazzatiGiocabili = on; prefs.edit().putBoolean("piazzati_giocabili", on).apply(); bump() }
    fun piazzatoLive(scelta: Int) { _live.value?.m?.risolviPiazzato(scelta); bump() }

    fun scegliRigore(lato: Int) { _live.value?.rigori?.scegli(lato); bump() }

    fun chiudiRigori() {
        val i = _live.value ?: return
        val s = i.rigori ?: return
        val gs = garaSp
        if (gs != null && pendingCup == null) {
            if (!s.finita) return
            val (ga, gb) = gs.parziale ?: return
            val (rc, ro) = s.risultato()
            gs.esito = if (gs.altoInCasa) EsitoGara(ga, gb, rc, ro) else EsitoGara(ga, gb, ro, rc)
            _notice.value = "Rigori: $rc-$ro."
            _live.value = _live.value?.copy(rigori = null, tick = i.tick + 1)
            return
        }
        val base = pendingCup ?: return
        if (!s.finita) return
        pendingCup = null
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            dao.updateMatch(base.copy(homePens = s.golCasa, awayPens = s.golOspiti))
            selectedTeam.value?.let { chiudiCoppa(it) }
            _notice.value = "Rigori: ${s.golCasa}-${s.golOspiti}."
            _live.value = _live.value?.copy(rigori = null, tick = (_live.value?.tick ?: 0) + 1)
        }
    }

    // ---- Playoff e playout con le regole reali: se c'è la tua squadra si gioca dal vivo, le altre si simulano ----
    /** Esito di una gara di spareggio dal punto di vista della meglio piazzata (supplementari compresi). */
    private data class EsitoGara(val golAlto: Int, val golBasso: Int, val rigAlto: Int = -1, val rigBasso: Int = -1)
    private class GaraSpareggio(val decisiva: Boolean, val precAlto: Int, val precBasso: Int, val altoInCasa: Boolean,
                                val regola: Spareggi.Regola, val attesa: kotlinx.coroutines.CompletableDeferred<EsitoGara>) {
        var esito: EsitoGara? = null
        var parziale: Pair<Int, Int>? = null
    }
    private var garaSp: GaraSpareggio? = null

    private suspend fun giocaTurno(alto: Long, basso: Long, titolo: String, t: Spareggi.Turno, me: Team,
                                   forza: Map<Long, Double>, punti: Map<Long, Int>, rng: kotlin.random.Random): Long {
        val regola = t.regolaPer(punti[alto] != null && punti[alto] == punti[basso])
        if (me.id != alto && me.id != basso) return Spareggi.simulaTurno(alto, basso, t.gare, regola, forza, rng)
        var ga = 0; var gb = 0; var ra = -1; var rb = -1
        for (leg in 1..t.gare) {
            val altoInCasa = t.gare == 1 || leg == 2
            val nome = "$titolo – ${t.nome}" + if (t.gare == 2) (if (leg == 1) " (andata)" else " (ritorno)") else ""
            val g = GaraSpareggio(leg == t.gare, ga, gb, altoInCasa, regola, kotlinx.coroutines.CompletableDeferred())
            garaSp = g
            val dopo = if (leg == t.gare) "Regola: ${regola.testo}." else "Si decide al ritorno."
            _notice.value = if (leg == 2) "$nome. Andata: $ga-$gb per la meglio piazzata. $dopo" else "$nome. $dopo"
            val (h, a) = if (altoInCasa) alto to basso else basso to alto
            _live.value = buildLive(dao.team(h), dao.team(a), h == me.id, null)
            startTicker()
            val e = g.attesa.await()
            garaSp = null
            ga += e.golAlto; gb += e.golBasso
            if (e.rigAlto >= 0) { ra = e.rigAlto; rb = e.rigBasso }
        }
        return Spareggi.passaTurno(alto, basso, ga, gb, ra, rb)
    }

    fun closeLive() {
        val i = _live.value ?: return
        if (!i.m.finished || i.rigori != null) return
        liveJob?.cancel()
        _live.value = null
        val g = garaSp
        if (g != null) {   // gara di playoff/playout: la chiusura della stagione riprende da qui
            val r = i.m.report()
            g.attesa.complete(g.esito ?: if (g.altoInCasa) EsitoGara(r.homeGoals, r.awayGoals) else EsitoGara(r.awayGoals, r.homeGoals))
        } else viewModelScope.launch(Dispatchers.IO + gestoreErrori) { autoSalva() }
    }

    private val _role = MutableStateFlow("%")
    val marketRole: StateFlow<String> = _role
    fun setMarketRole(r: String) { _role.value = r }

    val market: StateFlow<List<Player>> =
        combine(selectedTeam, _role) { t, r -> t to r }
            .flatMapLatest { (t, r) ->
                if (t == null) flowOf(emptyList()) else dao.market(t.id, r)
            }
            .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _offer = MutableStateFlow<OfferResult?>(null)
    val offerResult: StateFlow<OfferResult?> = _offer
    fun clearOffer() { _offer.value = null }

    private fun myStrengthNow(): Int =
        players.value.map { it.overall }.sortedDescending().take(11).average().takeIf { !it.isNaN() }?.toInt() ?: 45

    private fun appealFor(p: Player): Double {
        val c = _club.value
        return Market.appeal(p, myStrengthNow(), c.reputazione, c.fiducia, c.tifosi, c.clima)
    }

    /** Ingaggio annuo che il giocatore chiederebbe alla tua squadra, per la durata indicata. */
    fun wageAsk(p: Player, years: Int = 3): Long = Market.askedWage(p, appealFor(p), years)

    /** Margine del budget ingaggi: budget ingaggi meno monte ingaggi attuale della rosa. */
    fun wageRoom(): Long = (selectedTeam.value?.wageBudget ?: 0L) - players.value.sumOf { it.salary }

    /** Chiavi dello stato di mercato, per giocatore. */
    private object MK {
        const val GIORNATA = "giornata_mercato"     // contatore delle giornate giocate
        fun no(id: Long) = "no_$id"                 // risposte negative consecutive del giocatore (su 3)
        fun cool(id: Long) = "cool_$id"             // vecchio: giornata da cui il giocatore torna a trattare
        fun coolGiorno(id: Long) = "coolg_$id"      // lavoro 114: giorno (epochDay) da cui torna a trattare
        fun pend(id: Long) = "pend_$id"             // prezzo proposto al club (0 = nessuna); dopo l'ok, prezzo concordato
        fun clubOk(id: Long) = "clubok_$id"         // 1 = il club ha accettato: si tratta con il giocatore
    }

    /**
     * Rilegge i dati solo quando le tabelle indicate cambiano (niente polling: meno CPU e batteria).
     * Emette subito il valore iniziale; le notifiche ravvicinate vengono unite.
     */
    private fun <T> osserva(vararg tabelle: String, carica: suspend () -> T): Flow<T> = callbackFlow {
        val obs = object : InvalidationTracker.Observer(arrayOf(*tabelle)) {
            override fun onInvalidated(tables: Set<String>) { trySend(Unit) }
        }
        trySend(Unit)
        db.invalidationTracker.addObserver(obs)
        awaitClose { db.invalidationTracker.removeObserver(obs) }
    }.conflate().map {
        // Se una scrittura (nuova carriera, importazione) chiude la lettura a metà, si riprova una volta invece di chiudere l'app
        try { carica() } catch (e: IllegalStateException) { kotlinx.coroutines.delay(200); carica() }
    }.flowOn(Dispatchers.IO)

    /** Giocatori per cui il club ha già accettato (si tratta con il giocatore). */
    val clubAccepted: StateFlow<Set<Long>> = osserva("stato") {
        dao.pendingClubOffers().mapNotNull { s ->
            s.chiave.removePrefix("pend_").toLongOrNull()?.takeIf { dao.statoInt(MK.clubOk(it)) == 1 }
        }.toSet()
    }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    /** Stagione mostrata nella scheda statistiche (null = stagione in corso). */
    private val _statSeason = MutableStateFlow<String?>(null)
    val statSeasonAttiva: StateFlow<String> = combine(_statSeason, _season) { a, b -> a ?: b }
        .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), _season.value)
    val playerStats: StateFlow<List<PlayerStat>> = statSeasonAttiva.flatMapLatest { s ->
        osserva("player_stats") { dao.statsOf(s) }
    }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    /** Voto medio per giocatore nella stagione mostrata (solo la tua squadra: i voti si registrano nelle tue partite). */
    val votiMedi: StateFlow<Map<Long, Double>> = combine(statSeasonAttiva, playerStats) { s, _ -> s }.mapLatest { s ->
        dao.stato("voti").orEmpty().split(";").mapNotNull { e ->
            val x = e.split(":")
            if (x.size == 4 && x[0] == s) {
                val n = (x[3].toDoubleOrNull() ?: 0.0)
                val id = x[1].toLongOrNull()
                if (id != null && n > 0) id to (x[2].toDouble() / 10.0 / n) else null
            } else null
        }.toMap()
    }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())
    val statSeasons: StateFlow<List<String>> = osserva("player_stats") { dao.statsSeasons() }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val clausole: StateFlow<List<Clausola>> = osserva("clausole") { dao.clausoleOnce() }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val scoutMissions: StateFlow<List<ScoutMission>> = osserva("scout_missions") { dao.missionsOnce() }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun pickStatSeason(s: String) { _statSeason.value = s }

    /** Convocazioni e presenze in nazionale, per la schermata Nazionali. */
    val convocazioniAll: StateFlow<List<Convocazione>> = osserva("convocazioni") { dao.allConvocazioni() }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val nazionaleAll: StateFlow<List<NazionaleStat>> = osserva("nazionale_stats") { dao.allNazionaleStats() }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    private val _nazStagione = MutableStateFlow<String?>(null)
    val nazStagione: StateFlow<String> = combine(_nazStagione, _season) { a, b -> a ?: b }
        .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), _season.value)
    fun pickNazStagione(s: String) { _nazStagione.value = s }

    /** Tiri della squadra: rigoristi, punizionisti, battitori d'angolo e capitano scelto (liste in ordine di priorità). */
    suspend fun tiriDi(teamId: Long): SetPieces {
        suspend fun ids(k: String): List<Long> = dao.stato(k).orEmpty().split(",").mapNotNull { it.toLongOrNull() }
        return SetPieces(ids("rig_$teamId"), ids("pun_$teamId"), ids("ang_$teamId"), dao.stato("cap_$teamId")?.toLongOrNull())
    }

    /** Salva i tiri della squadra scelta; liste vuote o capitano vuoto = decide il capitano in campo. */
    fun salvaTiri(t: SetPieces) {
        val id = selectedTeam.value?.id ?: return
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            dao.setStato(Stato("rig_$id", t.rigori.joinToString(",")))
            dao.setStato(Stato("pun_$id", t.punizioni.joinToString(",")))
            dao.setStato(Stato("ang_$id", t.angoli.joinToString(",")))
            dao.setStato(Stato("cap_$id", t.capitano?.toString().orEmpty()))
            _notice.value = "Tiri e capitano salvati."
        }
    }

    val tiriUser: StateFlow<SetPieces> = selectedTeam.flatMapLatest { t ->
        osserva("stato") { if (t == null) SetPieces.NONE else tiriDi(t.id) }
    }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SetPieces.NONE)

    /** Un ruolo diverso dal naturale si impara giocandoci: dopo [PARTITE_PER_RUOLO] partite rende al 100%. */
    private suspend fun apprendiRuolo(p: Player): Player {
        val r = TacticalRoles.assigned(p)
        if (r.isEmpty() || r == p.pos) return p
        if ((r == p.sec2 && p.aff2 >= 100) || (r == p.sec3 && p.aff3 >= 100) || (r == p.sec4 && p.aff4 >= 100)) return p
        if ((RuoliExtra.decode(p.ruoliExtra)[r] ?: 0) >= 100) return p
        val key = "esp_${p.id}_$r"
        val n = (dao.stato(key)?.toIntOrNull() ?: 0) + 1
        dao.setStato(Stato(key, n.toString()))
        if (n < PARTITE_PER_RUOLO) return p
        return when {
            r == p.sec2 -> p.copy(aff2 = 100)
            r == p.sec3 -> p.copy(aff3 = 100)
            r == p.sec4 -> p.copy(aff4 = 100)
            RuoliExtra.conosce(p, r) -> RuoliExtra.cambia(p, r) { 100 }
            p.sec2.isEmpty() -> p.copy(sec2 = r, aff2 = 100)
            else -> p.copy(sec3 = r, aff3 = 100)   // sostituisce il terzo ruolo
        }
    }

    /** Nazionale allenata dall'utente ("" = nessuna), offerta pendente e rosa convocabile. */
    val nazioneAllenata: StateFlow<String> = osserva("stato") { dao.stato("nazione_allenata").orEmpty() }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")
    val offertaNazionale: StateFlow<String> = osserva("stato") { dao.stato("offerta_nazionale").orEmpty() }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")
    val rosaNazionale: StateFlow<List<Player>> = osserva("rosa_nazionale", "players") {
        val ids = dao.rosaNazionale().map { it.playerId }.toSet()
        dao.allPlayers().filter { it.id in ids }
    }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    /** Tutti i giocatori con la nazionalità della nazionale allenata: candidati alla convocazione. */
    val giocatoriNazionalita: StateFlow<List<Player>> = nazioneAllenata.flatMapLatest { n ->
        osserva("players", "teams") {
            val asIds = dao.allTeams().filter { AllStar.isAllStar(it) }.map { it.id }.toSet()
            if (n.isEmpty()) emptyList() else dao.allPlayers().filter { it.nationality == n && it.teamId !in asIds }
        }
    }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun aggiungiConvocato(p: Player) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val n = dao.stato("nazione_allenata").orEmpty()
            if (n.isEmpty() || p.nationality != n) return@launch
            if (dao.rosaNazionale().size >= Nazionali.CONVOCATI) {
                _notice.value = "La rosa è piena: ${Nazionali.CONVOCATI} convocati al massimo."
                return@launch
            }
            dao.insertRosaNazionale(RosaNazionale(p.id, n))
        }
    }

    fun togliConvocato(p: Player) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) { dao.deleteRosaNazionale(p.id) }
    }

    /** Risposta all'offerta di una nazionale: accettando diventi ct (club e nazionale insieme). */
    fun rispondiNazionale(accetta: Boolean) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val n = dao.stato("offerta_nazionale").orEmpty()
            if (n.isEmpty()) return@launch
            dao.setStato(Stato("offerta_nazionale", ""))
            if (accetta && dao.stato("nazione_allenata").isNullOrEmpty()) {
                dao.setStato(Stato("nazione_allenata", n))
                dao.clearRosaNazionale()
                _notice.value = "Sei il ct della nazionale di $n. Costruisci la rosa dalla schermata Nazionali."
            }
        }
    }

    /** Dimissioni: penalità di 15 punti di reputazione e scelta di una nuova squadra. */
    fun dimettiti() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            dao.setStatoInt(StatoKeys.REPUTAZIONE, (dao.statoInt(StatoKeys.REPUTAZIONE) - 15).coerceAtLeast(0))
            dao.setStato(Stato("esonero", "0"))
            dao.setStato(Stato("offerte", ClubOffer.encode(emptyList())))
            prefs.edit().putBoolean("partita_iniziata", false).apply()
            _started.value = false
            _notice.value = "Ti sei dimesso (-15 di reputazione). Scegli la nuova squadra."
        }
    }

    /** Parere del vice allenatore sulla trattativa con il giocatore: monte ingaggi, durata e clausole richieste. */
    fun consiglioVice(p: Player, years: Int): String {
        val ask = wageAsk(p, years)
        return buildString {
            append(if (ask <= wageRoom()) "L'ingaggio chiesto rientra nel monte ingaggi. "
                   else "Il monte ingaggi non regge: serve spazio per ${money(ask)}. ")
            if (p.age >= 31 && years > 2) append("Oltre 2 anni chiede il 10% in più: una durata più corta costa meno. ")
            if (p.age < 24 && years < 3) append("Giovane: con 3 anni o più chiede il 10% in meno. ")
            append("Clausole richieste: bonus se 30 presenze, 20 gol, vittoria di campionato o coppa.")
        }
    }

    /** Offerta del tuo club: per un giocatore sotto contratto passa prima dal club, poi dal giocatore. */
    fun offer(p: Player, price: Long, wage: Long = wageAsk(p), years: Int = 3) {
        viewModelScope.launch(gestoreErrori) {
            val buyer = selectedTeam.value ?: return@launch
            val delusoGiorni = giorniDeluso(p.id)
            when {
                dao.stato("ffp_blocco") == _season.value ->
                    _offer.value = OfferResult.Rejected("Mercato in entrata bloccato per il fair play finanziario: hai speso troppo rispetto agli incassi.")
                AccordiMercato.decode(dao.stato(AccordiMercato.chiave(p.id)))?.let { AccordiMercato.ancoraValido(it, p.name, p.teamId, buyer.id) } == true ->
                    _offer.value = OfferResult.Rejected("${p.name} ha già firmato: arriva il primo giorno di mercato aperto.")
                players.value.size >= Market.MAX_SQUAD ->
                    _offer.value = OfferResult.Rejected("Rosa piena (massimo ${Market.MAX_SQUAD} giocatori).")
                delusoGiorni > 0 ->
                    _offer.value = OfferResult.Rejected("${p.name} è deluso e non tratta: torna disponibile tra $delusoGiorni giorni.")
                p.teamId == Market.SVINCOLATO_ID || preContratto(p) || dao.statoInt(MK.clubOk(p.id)) == 1 ->
                    _offer.value = playerTalk(p, buyer, wage, years)
                else -> _offer.value = clubTalk(p, buyer, price, years, controDi(p.id))
            }
        }
    }

    /** Offerta al club con fino a 2 tuoi giocatori più i soldi (lavoro 5). Lista vuota = solo soldi. */
    fun offerConContropartite(p: Player, soldi: Long, mie: List<Player>, years: Int = 3) {
        viewModelScope.launch(gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val mieOra = mie.mapNotNull { dao.playerById(it.id) }.filter { it.teamId == me.id }
            MercatoMondo.controRifiutata(mieOra, p)?.let { _offer.value = OfferResult.Rejected(it); return@launch }
            if (players.value.size - mieOra.size < Market.MIN_SQUAD) { _offer.value = OfferResult.Rejected("Rosa troppo corta (minimo ${Market.MIN_SQUAD})."); return@launch }
            dao.setStato(Stato(MercatoMondo.KEY_CONTRO + p.id, MercatoMondo.encodeContro(mieOra.map { it.id })))
            offer(p, soldi, wageAsk(p, years), years)
        }
    }

    /** Contropartite già offerte per questo giocatore (ancora tue). */
    private suspend fun controDi(id: Long): List<Player> {
        val me = selectedTeam.value?.id ?: return emptyList()
        return MercatoMondo.decodeContro(dao.stato(MercatoMondo.KEY_CONTRO + id)).mapNotNull { dao.playerById(it) }.filter { it.teamId == me }
    }

    /** Giorni che mancano perché un giocatore deluso torni a trattare. I salvataggi vecchi (giornate) valgono 7 l'una. */
    private suspend fun giorniDeluso(id: Long): Int {
        val oggi = oggiEpoch()
        val vecchio = dao.statoInt(MK.cool(id)) - dao.statoInt(MK.GIORNATA)
        if (dao.stato(MK.coolGiorno(id)) == null && vecchio > 0) {
            dao.setStato(Stato(MK.coolGiorno(id), (oggi + vecchio * 7).toString()))
            dao.setStato(Stato(MK.cool(id), "0"))
        }
        return ((dao.stato(MK.coolGiorno(id))?.toLongOrNull() ?: 0L) - oggi).coerceIn(0L, 400L).toInt()
    }

    /** Trattativa col club: la risposta non è immediata se l'offerta è valida (arriva alla prossima giornata). */
    private suspend fun clubTalk(p: Player, buyer: Team, soldi: Long, years: Int, contro: List<Player> = emptyList()): OfferResult {
        // Con reputazione alta il club chiede un po' meno. Le contropartite valgono come soldi (lavoro 5)
        val valoreContro = MercatoMondo.valoreTotale(0L, contro)
        val price = soldi + valoreContro
        val gemella = dao.allTeams().firstOrNull { it.id == p.teamId }?.let { Gemellaggi.gemellate(buyer.name, it.name, gemellaggi()) } == true
        val d = Market.richiestaClub(p, dao.statoInt(StatoKeys.REPUTAZIONE)) * (if (gemella) 100 - Gemellaggi.SCONTO_MERCATO else 100) / 100   // società gemellata: chiede meno
        val squadraVenditrice = dao.playersOnce(p.teamId)
        val titolareChiave = squadraVenditrice.sortedByDescending { it.overall }.take(3).any { it.id == p.id }
        return when {
            soldi > buyer.budget -> OfferResult.Rejected("Budget insufficiente.")
            titolareChiave && price < (d * 1.4).toLong() ->
                OfferResult.Rejected("${p.name} è un titolare chiave: il club non lo cede sotto ${money((d * 1.4).toLong())}.")
            price < (d * 0.85).toLong() -> OfferResult.Rejected("Offerta troppo bassa: il club non tratta.")
            price < d -> OfferResult.Counter(p, MercatoMondo.arrotonda((d - valoreContro).coerceAtLeast(0L)), 0L, years)
            else -> {
                dao.setStatoInt(MK.pend(p.id), soldi.coerceIn(1L, Int.MAX_VALUE.toLong()).toInt(), 0, Int.MAX_VALUE)
                OfferResult.Pending("Il club valuta la proposta: la risposta arriva il giorno dopo.")
            }
        }
    }

    /** Trattativa col giocatore: ingaggio e durata. Dopo tre risposte negative l'affare salta. */
    private suspend fun playerTalk(p: Player, buyer: Team, wage: Long, years: Int): OfferResult {
        val appeal = appealFor(p)
        val ask = Market.askedWage(p, appeal, years)
        return when {
            wage > wageRoom() ->
                OfferResult.Rejected("Oltre il budget ingaggi: restano ${money(wageRoom().coerceAtLeast(0))} l'anno.")
            Market.refuses(p, myStrengthNow(), appeal) ->
                negativa(p, "${p.name} rifiuta: preferisce una squadra più forte e vincente.")
            wage >= ask -> chiudiAffare(p, buyer, wage, years)
            wage >= (ask * Allenatori.tolleranzaConReputazione(Market.tolleranza(p), dao.statoInt(StatoKeys.REPUTAZIONE))).toLong() ->
                OfferResult.WageCounter(p, 0L, ask, years)
            else -> negativa(p, "${p.name} chiede almeno ${money(ask)} l'anno.")
        }
    }

    /** Risposta negativa del giocatore: alla terza l'affare salta e il giocatore resta indisponibile per un periodo. */
    private suspend fun negativa(p: Player, msg: String): OfferResult {
        val n = dao.statoInt(MK.no(p.id)) + 1
        if (n < 3) {
            dao.setStatoInt(MK.no(p.id), n)
            return OfferResult.Rejected("$msg Risposta negativa $n di 3.")
        }
        val giorni = Market.cooldown(p) * 7
        dao.setStatoInt(MK.no(p.id), 0)
        dao.setStato(Stato(MK.coolGiorno(p.id), (oggiEpoch() + giorni).toString()))
        return OfferResult.Rejected("$msg Terza risposta negativa: l'affare salta. ${p.name} è deluso e non tratta per $giorni giorni.")
    }

    /** Firma: il prezzo concordato col club (zero per gli svincolati) va al club venditore. */
    /** Pre-contratto: nella finestra di gennaio un giocatore all'ultimo anno si firma senza pagare il club. */
    fun preContratto(p: Player): Boolean = p.teamId != Market.SVINCOLATO_ID && p.contract <= 1 && _extra.value.finestra == Finestre.Stato.INVERNALE

    /** A mercato chiuso il giocatore di un altro club firma ma arriva (e si paga) all'apertura. Svincolati: subito. */
    private suspend fun chiudiAffare(p: Player, buyer: Team, wage: Long, years: Int): OfferResult {
        if (p.teamId == Market.SVINCOLATO_ID || preContratto(p) || mercatoAperto()) return firma(p, buyer, wage, years)
        val a = AccordiMercato.Accordo(p.teamId, buyer.id, wage, years, dao.statoInt(MK.pend(p.id)).toLong(), p.name)
        dao.setStato(Stato(AccordiMercato.chiave(p.id), AccordiMercato.encode(a)))
        dao.setStatoInt(MK.pend(p.id), 0)
        dao.setStatoInt(MK.clubOk(p.id), 0)
        dao.setStatoInt(MK.no(p.id), 0)
        return OfferResult.Accepted("${p.name} firma: arriva il primo giorno di mercato aperto. Pagherai in quel momento.")
    }

    private val lucchettoAccordi = kotlinx.coroutines.sync.Mutex()

    /** Mercato aperto: arrivano i giocatori già firmati. Chiamata da caricaExtra (non da closeSeason). */
    private suspend fun arriviConcordati(miaId: Long) {
        if (_chiusura.value) return
        lucchettoAccordi.lock()
        try {
            for (s in dao.accordiMercato()) {
                val a = AccordiMercato.decode(s.valore) ?: continue
                val pid = s.chiave.removePrefix(AccordiMercato.PREFISSO).toLongOrNull() ?: continue
                // L'accordo si toglie prima di pagare: non si può pagare due volte
                dao.setStato(Stato(s.chiave, ""))
                val p = dao.playerById(pid)
                val testo = when {
                    p == null || !AccordiMercato.ancoraValido(a, p.name, p.teamId, miaId) -> "Affare saltato per ${a.nome}: non è più disponibile."
                    dao.stato("ffp_blocco") == _season.value -> "Affare saltato per ${a.nome}: mercato bloccato dal fair play finanziario."
                    dao.playersOnce(miaId).size >= Market.MAX_SQUAD -> "Affare saltato per ${a.nome}: la rosa è piena."
                    else -> when (val r = firma(p, dao.team(miaId), a.ingaggio, a.anni, a.prezzo)) {
                        is OfferResult.Accepted -> "Mercato aperto: ${a.nome} è arrivato."
                        is OfferResult.Rejected -> if (r.msg.startsWith("Visite")) r.msg else "Affare saltato per ${a.nome}: soldi insufficienti."
                        else -> "Affare saltato per ${a.nome}."
                    }
                }
                avviso(testo)
                salvaPosta(listOf(Posta.Messaggio(oggiEpoch(), Posta.Cat.MERCATO, testo, "MERCATO")))
            }
        } finally { lucchettoAccordi.unlock() }
    }

    private suspend fun firma(p: Player, buyer: Team, wage: Long, years: Int, concordato: Long? = null): OfferResult {
        val svincolato = p.teamId == Market.SVINCOLATO_ID || (concordato == null && preContratto(p))
        // Lavoro 5: visite mediche. Più è bravo il tuo fisioterapista, più scopre i problemi nascosti
        if (!MercatoMondo.visitaSuperata(p, MercatoMondo.probScoperta(abilitaFisio()), kotlin.random.Random.Default)) {
            dao.setStatoInt(MK.pend(p.id), 0); dao.setStatoInt(MK.clubOk(p.id), 0); dao.setStatoInt(MK.no(p.id), 0)
            dao.setStato(Stato(MercatoMondo.KEY_CONTRO + p.id, ""))
            dao.setStato(Stato(MK.coolGiorno(p.id), (oggiEpoch() + 60).toString()))
            return OfferResult.Rejected("Visite mediche non superate per ${p.name} (${MercatoMondo.motivoVisita(p)}): affare saltato. Il tuo staff medico ti ha evitato un acquisto rischioso.")
        }
        val contro = if (svincolato) emptyList() else controDi(p.id)
        val fee = if (svincolato) 0L else concordato ?: dao.statoInt(MK.pend(p.id)).toLong()
        val comm = Agenti.commissione(p, wage, years)
        // Acquisto a rate: metà subito, metà a fine stagione (nessun interesse)
        val dilazione = if (_rateMercato.value && fee >= 1_000_000L) fee / 2 else 0L
        val subito = fee - dilazione
        // Bonus firma: solo per i giocatori svincolati, un decimo dell'ingaggio annuo, pagato una volta alla firma
        val bonusFirma = if (svincolato) wage / 10 else 0L
        if (subito + comm + bonusFirma > buyer.budget) return OfferResult.Rejected("Budget insufficiente: prezzo ${money(fee)}, commissione agente ${money(comm)}, bonus firma ${money(bonusFirma)}.")
        if (!svincolato) {
            val seller = dao.team(p.teamId)
            dao.updateTeam(seller.copy(budget = seller.budget + fee))
            // Contropartite: passano al club venditore
            contro.forEach { c ->
                dao.updatePlayer(c.copy(teamId = seller.id, starter = false))
                effettiPartenza(c, buyer)
            }
        }
        dao.setStato(Stato(MercatoMondo.KEY_CONTRO + p.id, ""))
        dao.updateTeam(buyer.copy(budget = buyer.budget - subito - comm - bonusFirma))
        if (dilazione > 0L) dao.setStato(Stato("rate_mercato", ((dao.stato("rate_mercato")?.toLongOrNull() ?: 0L) + dilazione).toString()))
        dao.updatePlayer(p.copy(teamId = buyer.id, salary = wage, contract = years))
        dao.upsertClausole(listOf(Clausola(playerId = p.id, teamId = buyer.id,
            bonusPresenze = wage / 2, bonusGol = wage / 2, bonusCampionato = wage, bonusCoppa = wage / 2)))
        registra(buyer.id, "Acquisto ${p.name}" + (if (dilazione > 0L) " (metà subito)" else ""), -subito, buyer.budget - subito)
        val cart = Cartellini.decode(dao.stato(Cartellini.KEY)).filter { it.playerId != p.id }
        dao.setStato(Stato(Cartellini.KEY, Cartellini.encode(if (fee > 0L) cart + Cartellini.Cartellino(p.id, fee, years.coerceAtLeast(1)) else cart)))
        if (comm > 0) registra(buyer.id, "Commissione agente (${Agenti.nomeAgente(p)})", -comm, buyer.budget - subito - comm)
        if (bonusFirma > 0) registra(buyer.id, "Bonus firma ${p.name}", -bonusFirma, buyer.budget - subito - comm - bonusFirma)
        dao.setStatoInt(MK.pend(p.id), 0)
        dao.setStatoInt(MK.clubOk(p.id), 0)
        dao.setStatoInt(MK.no(p.id), 0)
        if (buyer.id == selectedTeam.value?.id) effettiArrivo(p, buyer, wage)
        val durata = "$years ${if (years == 1) "anno" else "anni"}"
        val costo = (if (fee > 0) " e ${money(fee)} al club" + (if (dilazione > 0L) " (${money(dilazione)} a fine stagione)" else "") else "") + (if (comm > 0) ", più ${money(comm)} all'agente" else "")
        val conContro = if (contro.isNotEmpty()) ". Al club vanno anche ${contro.joinToString(" e ") { it.name }}" else ""
        return OfferResult.Accepted("${p.name} firma: ${money(wage)} l'anno per $durata$costo$conContro" + (if (bonusFirma > 0) ", bonus firma ${money(bonusFirma)}." else "."))
    }

    private fun cambiaMorale(rosa: List<Player>, delta: Map<Long, Int>): List<Player> =
        rosa.filter { it.id in delta }.map { it.copy(morale = (it.morale + (delta[it.id] ?: 0)).coerceIn(0, 100)) }

    /**
     * Arrivo di un giocatore nella tua rosa: chi gioca nel suo ruolo teme di perdere il posto, un ingaggio molto alto
     * fa gelosia, un campione (84+, o più forte di tutti nel ruolo) alza il morale; da 90 in su anche tifosi, clima e sponsor.
     */
    private suspend fun effettiArrivo(p: Player, buyer: Team, wage: Long) {
        val rosa = dao.playersOnce(buyer.id).filter { it.id != p.id }
        if (rosa.isEmpty()) return
        val delta = HashMap<Long, Int>()
        val note = ArrayList<String>()
        val rivali = rosa.filter { it.role == p.role && it.overall < p.overall }.sortedByDescending { it.overall }.take(2)
        rivali.forEach { delta[it.id] = (delta[it.id] ?: 0) - 3 }
        if (rivali.isNotEmpty()) note += "${rivali.joinToString { it.name }} temono di perdere il posto (morale -3)"
        val media = rosa.map { it.salary }.average()
        if (wage > media * 2.0) {
            val gelosi = rosa.filter { it.overall >= p.overall - 5 && it.salary * 2 < wage }.take(5)
            gelosi.forEach { delta[it.id] = (delta[it.id] ?: 0) - 2 }
            if (gelosi.isNotEmpty()) note += "${gelosi.size} compagni non gradiscono l'ingaggio di ${money(wage)} (morale -2)"
        }
        val migliore = rosa.filter { it.role == p.role }.maxOfOrNull { it.overall } ?: 0
        val bonus = when {
            p.overall >= 75 -> 4
            p.overall >= 69 -> 2
            p.overall >= migliore + 5 && migliore > 0 -> 1
            else -> 0
        }
        if (bonus > 0) {
            rosa.forEach { delta[it.id] = (delta[it.id] ?: 0) + bonus }
            note += "L'arrivo di ${p.name} dà fiducia a tutta la rosa (morale +$bonus)"
        }
        if (p.overall >= 75) {
            dao.setStatoInt(StatoKeys.TIFOSI, dao.statoInt(StatoKeys.TIFOSI) + 6)
            dao.setStatoInt(StatoKeys.CLIMA, dao.statoInt(StatoKeys.CLIMA) + 5)
            val premio = (SponsorDeal.decode(dao.stato("sponsor")).sumOf { it.annual } / 20).coerceAtLeast(100_000L)
            val tt = dao.team(buyer.id)
            dao.updateTeam(tt.copy(budget = tt.budget + premio))
            registra(tt.id, "Sponsor: effetto campione ${p.name}", premio, tt.budget + premio)
            note += "Tifosi in festa (+6), clima +5 e gli sponsor versano ${money(premio)}"
        }
        // Curva: un big fa festa, un giocatore preso da un club rivale no
        val venditore = runCatching { dao.team(p.teamId) }.getOrNull()
        val daRivale = venditore != null && venditore.id != buyer.id &&
            (Rivalita.isDerby(buyer.name, venditore.name) || Tifoserie.rivale(buyer.name, Tifoserie.decodePunteggi(dao.stato(Tifoserie.KEY_RIVALI)), Gemellaggi.di(buyer.name, gemellaggi()))?.first == venditore.name)
        val ev = Tifoserie.acquisto(p.name, p.overall, daRivale)
        if (ev.delta != 0) dao.setStato(Stato(Tifoserie.KEY_UMORE, (umoreCurva() + ev.delta).coerceIn(0, 100).toString()))
        ev.testo?.let { note += it.removeSuffix("."); logTifo(Tifoserie.EV_MERCATO, it) }
        if (delta.isNotEmpty()) dao.updatePlayers(cambiaMorale(rosa, delta))
        if (note.isNotEmpty()) avviso(note.joinToString(". ") + ".")
    }

    /** Sciopero ultrà: la partita in casa perde metà dell'incasso (stima di una giornata), scalato subito dal bilancio. */
    private suspend fun scalaIncassoSciopero(me: Team) {
        val squadre = dao.teamsOfLeague(me.nazione, me.campionato).size.coerceAtLeast(2)
        val giornata = Economia.incassoStadio(me.stadiumCapacity, me.ticketPrice, 0.5, squadre) / Economia.partiteInCasa(squadre)
        val perdita = Tifoserie.incassoSciopero(giornata)
        if (perdita <= 0L) return
        val t = dao.team(me.id)
        dao.updateTeam(t.copy(budget = t.budget - perdita))
        registra(t.id, "Sciopero ultrà: incasso dimezzato", -perdita, t.budget - perdita)
    }

    /** Cartelloni dello stadio: a ogni partita in casa entra l'annuo dei contratti validi diviso per le partite in casa. */
    private suspend fun incassoCartelloni(me: Team) {
        val squadre = dao.teamsOfLeague(me.nazione, me.campionato).size.coerceAtLeast(2)
        val anno = prefs.getInt("season_year", 2026)
        val v = Cartelloni.incassoPartita(Cartelloni.decode(dao.stato(Cartelloni.KEY)), anno, Economia.partiteInCasa(squadre))
        if (v <= 0L) return
        val t = dao.team(me.id)
        dao.updateTeam(t.copy(budget = t.budget + v))
        registra(t.id, "Cartelloni pubblicitari", v, t.budget + v)
    }

    /** Merchandising di fine stagione (spostato fuori da closeSeason per il limite di dimensione): ricavo dalle maglie. */
    private suspend fun merchFineStagione(me: Team, finals: Map<Pair<String, String>, List<it.androcalcio.engine.StandingRow>>, s: String): Long {
        val cl = finals[me.nazione to me.campionato].orEmpty()
        val pos = cl.indexOfFirst { it.team.id == me.id }
        val frac = if (pos < 0 || cl.size < 2) 0.5 else (cl.size - 1 - pos).toDouble() / (cl.size - 1)
        return venditeMaglie(dao.team(me.id), frac).also { v ->
            dao.setStato(Stato("maglie_vendute_$s", "${v.maglie}|${v.prezzo}|${v.ricavo}"))
        }.ricavo
    }

    /**
     * Tifoserie delle squadre del computer, a fine stagione (fuori da closeSeason, che è al limite di dimensione Java).
     * Umore dalla posizione finale; sotto 15 sciopero di 1..5 giornate: l'incasso stimato di quelle giornate si dimezza.
     * Notizia in posta solo per gli scioperi nel tuo campionato.
     */
    private suspend fun tifoSquadreFineStagione(me: Team, teamsPrima: List<Team>,
                                                finals: Map<Pair<String, String>, List<it.androcalcio.engine.StandingRow>>) {
        arrivanoIcone(it.androcalcio.engine.Icone.PER_STAGIONE)   // qui e non in closeSeason, che è al limite di grandezza
        val umori = Tifoserie.decodePunteggi(dao.stato(Tifoserie.KEY_SQUADRE)).toMutableMap()
        val ora = dao.allTeams().associateBy { it.id }
        val aggiornate = ArrayList<Team>()
        val posta = ArrayList<Posta.Messaggio>()
        for (t in teamsPrima) {
            if (t.id == me.id) continue
            val cl = finals[t.nazione to t.campionato].orEmpty()
            val u = Tifoserie.umoreFineStagione(umori[t.name] ?: Tifoserie.UMORE_INIZIALE, cl.indexOfFirst { it.team.id == t.id }, cl.size)
            umori[t.name] = u
            if (u >= Tifoserie.SOGLIA_SCIOPERO) continue
            val g = Tifoserie.giornateSciopero(u)
            val squadre = cl.size.coerceAtLeast(2)
            val taglio = Tifoserie.taglioScioperoStagione(Economia.incassoStadio(t.stadiumCapacity, t.ticketPrice, 0.5, squadre),
                Economia.partiteInCasa(squadre), g)
            val nt = ora[t.id] ?: continue
            if (taglio > 0) aggiornate += nt.copy(budget = (nt.budget - taglio).coerceAtLeast(0))
            if (t.nazione == me.nazione && t.campionato == me.campionato)
                posta += Posta.Messaggio(oggiEpoch(), Posta.Cat.GIOCATORI,
                    "${Tifoserie.curva(t.name, t.shortName)} in sciopero: $g giornate senza tifo, incasso del ${t.name} ridotto di ${money(taglio)}.", "DIRIGENZA")
        }
        if (aggiornate.isNotEmpty()) dao.updateTeams(aggiornate)
        dao.setStato(Stato(Tifoserie.KEY_SQUADRE, Tifoserie.encodePunteggi(umori)))
        if (posta.isNotEmpty()) salvaPosta(posta)
    }

    /** Registro eventi della curva (ultimi 20), mostrato nella schermata Tifoserie. */
    private suspend fun logTifo(tipo: Int, testo: String) {
        dao.setStato(Stato(Tifoserie.KEY_EVENTI, Tifoserie.aggiungiEvento(dao.stato(Tifoserie.KEY_EVENTI), oggiEpoch(), tipo, testo)))
    }

    /** Dati della schermata Tifoserie. */
    data class TifoStato(
        val curva: String = "", val umore: Int = Tifoserie.UMORE_INIZIALE, val sciopero: Int = 0, val serie: Int = 0,
        val passione: Int = 0, val rivali: List<Pair<String, Int>> = emptyList(), val rivaleAttuale: Pair<String, Int>? = null,
        val storico: List<Tifoserie.VoceStorico> = emptyList(), val eventi: List<Tifoserie.VoceStorico> = emptyList(),
        /** 26/12: squadre gemellate e squadre a cui si può proporre (con la probabilità del sì). */
        val amiche: List<String> = emptyList(), val proposte: List<PropostaGemella> = emptyList(), val nuoveAmiche: Int = 0
    )
    data class PropostaGemella(val squadra: Team, val probabilita: Int, val attesa: Int)

    // ---- Gemellaggi (26/12, richiesta di Marco): regole in engine/Gemellaggi ----
    private suspend fun gemellaggi(): Gemellaggi.Stato = Gemellaggi.decode(dao.stato(Gemellaggi.KEY))

    /** Le squadre gemellate con la mia, sempre aggiornate. */
    val gemelleMie: StateFlow<List<String>> = combine(selectedTeam, osserva("stato") { gemellaggi() }) { t, s -> t?.let { Gemellaggi.di(it.name, s) }.orEmpty() }
        .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private suspend fun proposteGemellaggio(me: Team, s: Gemellaggi.Stato, punti: Map<String, Int>): List<PropostaGemella> {
        val umore = umoreCurva(); val oggi = oggiEpoch(); val no = Gemellaggi.decodeNo(dao.stato(Gemellaggi.KEY_NO))
        val mia = Tifoserie.rivale(me.name, punti, Gemellaggi.di(me.name, s))?.first
        return dao.allTeams().filter { it.id != me.id && !AllStar.isAllStar(it) }.map { t ->
            PropostaGemella(t, Gemellaggi.probabilita(me.name, t.name, umore, punti[t.name] ?: 0, t.nazione == me.nazione, s, mia), Gemellaggi.attesa(no, t.name, oggi))
        }.filter { it.probabilita > 0 }.sortedWith(compareBy({ it.squadra.nazione != me.nazione }, { it.squadra.campionato != me.campionato }, { it.squadra.name }))
    }

    /** Propone il gemellaggio a un'altra curva: può dire di no, e allora si aspetta un po' prima di riprovare. */
    fun proponiGemellaggio(altra: Team) { viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
        val me = selectedTeam.value ?: return@launch
        val s = gemellaggi()
        if (Gemellaggi.nuoviDi(me.name, s) >= Gemellaggi.MAX && !Gemellaggi.storico(me.name, altra.name)) { _notice.value = "La curva ha già ${Gemellaggi.MAX} gemellaggi nuovi: prima sciogline uno."; return@launch }
        val p = proposteGemellaggio(me, s, Tifoserie.decodePunteggi(dao.stato(Tifoserie.KEY_RIVALI))).firstOrNull { it.squadra.id == altra.id } ?: return@launch
        if (p.attesa > 0) { _notice.value = "${altra.name} ha già detto no: riprova tra ${p.attesa} giorni."; return@launch }
        val testo = if (kotlin.random.Random.nextInt(100) < p.probabilita) {
            dao.setStato(Stato(Gemellaggi.KEY, Gemellaggi.encode(Gemellaggi.aggiungi(s, me.name, altra.name))))
            dao.setStato(Stato(Tifoserie.KEY_UMORE, (umoreCurva() + Gemellaggi.UMORE_NUOVO).coerceIn(0, 100).toString()))
            "Nuovo gemellaggio: ${me.name} e ${altra.name} si scambiano le sciarpe (umore della curva +${Gemellaggi.UMORE_NUOVO})."
        } else {
            dao.setStato(Stato(Gemellaggi.KEY_NO, Gemellaggi.encodeNo(Gemellaggi.decodeNo(dao.stato(Gemellaggi.KEY_NO)) + (altra.name to oggiEpoch()))))
            "La curva di ${altra.name} ha detto no al gemellaggio. Si può riprovare tra ${Gemellaggi.ATTESA} giorni."
        }
        chiudiGemellaggio(testo)
    } }

    fun sciogliGemellaggio(altra: String) { viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
        val me = selectedTeam.value ?: return@launch
        val s = gemellaggi()
        if (!Gemellaggi.gemellate(me.name, altra, s)) return@launch
        dao.setStato(Stato(Gemellaggi.KEY, Gemellaggi.encode(Gemellaggi.togli(s, me.name, altra))))
        dao.setStato(Stato(Gemellaggi.KEY_NO, Gemellaggi.encodeNo(Gemellaggi.decodeNo(dao.stato(Gemellaggi.KEY_NO)) + (altra to oggiEpoch()))))
        dao.setStato(Stato(Tifoserie.KEY_UMORE, (umoreCurva() + Gemellaggi.UMORE_ROTTO).coerceIn(0, 100).toString()))
        chiudiGemellaggio("Gemellaggio con $altra sciolto: la curva non l'ha presa bene (umore ${Gemellaggi.UMORE_ROTTO}).")
    } }

    private suspend fun chiudiGemellaggio(testo: String) {
        _notice.value = "🤝 $testo"
        logTifo(Tifoserie.EV_CORO, testo)
        salvaPosta(listOf(Posta.Messaggio(oggiEpoch(), Posta.Cat.PARTITA, testo, "DIRIGENZA")))
        caricaTifo()
    }

    /** Amichevole con una squadra gemellata: è una festa. Restituisce l'incasso in più. */
    private suspend fun festaGemellaggio(me: Team, avversari: List<Team>, incasso: Map<Long, Long>): Long {
        val s = gemellaggi(); val amiche = avversari.filter { Gemellaggi.gemellate(me.name, it.name, s) }
        if (amiche.isEmpty()) return 0L
        dao.setStatoInt(StatoKeys.TIFOSI, dao.statoInt(StatoKeys.TIFOSI) + Gemellaggi.FESTA_TIFOSI * amiche.size)
        logTifo(Tifoserie.EV_CORO, "Festa del gemellaggio con ${amiche.joinToString { it.name }}: cori insieme e tifosi in più.")
        return amiche.sumOf { incasso[it.id] ?: 0L } * Gemellaggi.FESTA_INCASSO / 100
    }
    private val _tifo = MutableStateFlow(TifoStato())
    val tifo: StateFlow<TifoStato> = _tifo

    fun caricaTifo() { viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
        val me = selectedTeam.value ?: return@launch
        val punt = Tifoserie.decodePunteggi(dao.stato(Tifoserie.KEY_RIVALI))
        val amici = gemellaggi(); val amiche = Gemellaggi.di(me.name, amici)
        val rivali = punt.entries.filter { it.key !in amiche }.sortedByDescending { it.value }.take(5).map { it.key to it.value }
        _tifo.value = TifoStato(
            curva = Tifoserie.curva(me.name, me.shortName), umore = umoreCurva(), sciopero = dao.statoInt(Tifoserie.KEY_SCIOPERO),
            serie = dao.statoInt(Tifoserie.KEY_SERIE), passione = Tifoserie.passione(dao.statoInt(StatoKeys.TIFOSI), me.stadiumCapacity),
            rivali = rivali, rivaleAttuale = Tifoserie.rivale(me.name, punt, amiche),
            amiche = amiche, nuoveAmiche = Gemellaggi.nuoviDi(me.name, amici), proposte = proposteGemellaggio(me, amici, punt),
            storico = Tifoserie.decodeStorico(dao.stato(Tifoserie.KEY_STORICO)).reversed(),
            eventi = Tifoserie.decodeStorico(dao.stato(Tifoserie.KEY_EVENTI)).reversed()
        )
    } }

    /** Umore della curva (0..100), salvato nella chiave "ultras". */
    private suspend fun umoreCurva(): Int = dao.stato(Tifoserie.KEY_UMORE)?.toIntOrNull() ?: Tifoserie.UMORE_INIZIALE

    /**
     * Conferenza stampa (lavoro 9c): morale di tutta la tua rosa e umore della curva cambiano di poco;
     * la frase scelta va nel giornale (chiave `conferenza`).
     */
    fun applicaConferenza(scelte: List<it.androcalcio.engine.FinePartita.Risposta>) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val (m, t) = it.androcalcio.engine.FinePartita.effetto(scelte)
            if (m != 0) dao.updatePlayers(dao.playersOnce(me.id).map { p -> p.copy(morale = (p.morale + m).coerceIn(0, 100)) })
            if (t != 0) dao.setStato(Stato(Tifoserie.KEY_UMORE, (umoreCurva() + t).coerceIn(0, 100).toString()))
            dao.setStato(Stato("conferenza", scelte.firstOrNull()?.testo.orEmpty()))
            _notice.value = "Conferenza stampa: morale squadra ${if (m >= 0) "+" else ""}$m, umore curva ${if (t >= 0) "+" else ""}$t."
        }
    }

    /** Cessione: se parte un leader, un amico di qualcuno o un campione (84+), lo spogliatoio ne risente. */
    private suspend fun effettiPartenza(p: Player, me: Team) {
        val rosa = dao.playersOnce(me.id).filter { it.id != p.id }
        if (rosa.isEmpty()) return
        val delta = HashMap<Long, Int>()
        val note = ArrayList<String>()
        if (Leadership.carisma(p) >= 70) {
            rosa.forEach { delta[it.id] = (delta[it.id] ?: 0) - 3 }
            note += "${p.name} era un leader: lo spogliatoio lo rimpiange (morale -3)"
        }
        val amici = rosa.filter { it.nationality == p.nationality }.take(3)
        amici.forEach { delta[it.id] = (delta[it.id] ?: 0) - 3 }
        if (amici.isNotEmpty()) note += "${amici.joinToString { it.name }} perdono un amico (morale -3)"
        if (p.overall >= 69) {
            rosa.forEach { delta[it.id] = (delta[it.id] ?: 0) - 2 }
            dao.setStatoInt(StatoKeys.TIFOSI, dao.statoInt(StatoKeys.TIFOSI) - 4)
            note += "La cessione di un campione delude squadra e tifosi (morale -2, tifosi -4)"
        }
        // Curva: cedere il migliore o una bandiera (5+ stagioni nel club) costa -10; una bandiera con umore sotto 30 fa scioperare
        val stagioni = Disciplina.decode(dao.stato("storia_anni"))[p.id] ?: 0
        val ev = Tifoserie.cessione(p.name, p.overall >= rosa.maxOf { it.overall }, stagioni, umoreCurva(),
            dao.statoInt(Tifoserie.KEY_SCIOPERO) > 0)
        if (ev.delta != 0) dao.setStato(Stato(Tifoserie.KEY_UMORE, (umoreCurva() + ev.delta).coerceIn(0, 100).toString()))
        if (ev.sciopero > 0) dao.setStatoInt(Tifoserie.KEY_SCIOPERO, ev.sciopero)
        ev.testo?.let {
            note += it.removeSuffix(".")
            logTifo(if (ev.sciopero > 0) Tifoserie.EV_SCIOPERO else Tifoserie.EV_MERCATO, it)
            salvaPosta(listOf(Posta.Messaggio(oggiEpoch(), Posta.Cat.MERCATO, it, "DIRIGENZA")))
        }
        if (delta.isNotEmpty()) dao.updatePlayers(cambiaMorale(rosa, delta))
        if (note.isNotEmpty()) avviso(note.joinToString(". ") + ".")
    }

    /** Il club risponde alle proposte il giorno dopo (lavoro 114), e comunque entro la partita successiva. */
    private suspend fun risolviMercato() {
        mercatoAperto()   // prima di giocare: se la finestra è aperta, arrivano i giocatori già firmati
        dao.setStatoInt(MK.GIORNATA, dao.statoInt(MK.GIORNATA) + 1, 0, Int.MAX_VALUE)
        processaMissioni(kotlin.random.Random.Default, oggiEpoch(), 7)
        generaVoce(kotlin.random.Random.Default)
        risolviOfferte()
    }

    private suspend fun risolviOfferte() {
        val rng = kotlin.random.Random.Default
        for (s in dao.pendingClubOffers()) {
            val pid = s.chiave.removePrefix("pend_").toLongOrNull() ?: continue
            val prezzo = s.valore.toLongOrNull() ?: 0L
            if (prezzo <= 0L || dao.statoInt(MK.clubOk(pid)) == 1) continue
            val p = dao.playerById(pid) ?: continue
            val valore = prezzo + MercatoMondo.valoreTotale(0L, controDi(pid))
            if (rng.nextInt(100) < (if (_extra.value.ultimoGiorno) 97 else 85) && valore >= Market.richiestaClub(p, dao.statoInt(StatoKeys.REPUTAZIONE))) {
                dao.setStatoInt(MK.clubOk(pid), 1)
                _notice.value = "${p.name}: il club accetta. Ora puoi trattare con il giocatore."
            } else {
                dao.setStatoInt(MK.pend(pid), 0)
                _notice.value = "${p.name}: il club respinge la proposta."
            }
        }
    }

    // ---- Campionati e coppe (16/12): classifiche, risultati, marcatori di ogni campionato e tabelloni delle coppe nazionali ----
    data class Marcatore(val player: Player?, val teamId: Long, val gol: Int)
    data class CampionatoVista(val partite: List<MatchResult> = emptyList(), val marcatori: List<Marcatore> = emptyList())

    suspend fun vistaCampionato(nazione: String, campionato: String): CampionatoVista = withContext(Dispatchers.IO) {
        val chiave = "$nazione|$campionato"
        val partite = dao.matchesOnce(chiave, _season.value).filter { !Cup.isCup(it.round) }
        val gol = dao.goals(chiave, _season.value).first()
        val top = gol.groupBy { it.playerId }.map { (id, g) -> Triple(id, g.last().teamId, g.size) }
            .sortedByDescending { it.third }.take(20)
        CampionatoVista(partite, top.map { (id, tid, n) -> Marcatore(dao.playerById(id), tid, n) })
    }

    suspend fun partiteCoppaNazione(nazione: String): List<MatchResult> = withContext(Dispatchers.IO) {
        dao.matchesOnce(Cup.key(nazione), _season.value)
    }

    // ---- Lavoro 5: mercato mondiale (lista vendite, offerte ricevute, visite mediche) ----
    data class OffertaVista(val o: MercatoMondo.Offerta, val giocatore: Player?, val club: Team?, val contro: List<Player>)
    data class MercatoMondoStato(val lista: Map<Long, Long> = emptyMap(), val offerte: List<OffertaVista> = emptyList())
    private val _mm = MutableStateFlow(MercatoMondoStato())
    val mercatoMondo: StateFlow<MercatoMondoStato> = _mm
    /** Novità di mercato arrivate durante CONTINUA (per fermarsi). */
    private var mercatoNovita = 0
    private val lucchettoMM = kotlinx.coroutines.sync.Mutex()

    fun caricaMercatoMondo() { viewModelScope.launch(Dispatchers.IO + gestoreErrori) { aggiornaMM() } }

    private suspend fun aggiornaMM() {
        val lista = MercatoMondo.decodeLista(dao.stato(MercatoMondo.KEY_LISTA))
        val offerte = MercatoMondo.decode(dao.stato(MercatoMondo.KEY_OFFERTE))
        val ids = offerte.flatMap { it.contropartite + it.playerId }.toSet()
        val pl = ids.mapNotNull { dao.playerById(it) }.associateBy { it.id }
        val tm = dao.allTeams().associateBy { it.id }
        _mm.value = MercatoMondoStato(lista, offerte.sortedByDescending { it.id }.map { o ->
            OffertaVista(o, pl[o.playerId], tm[o.clubId], o.contropartite.mapNotNull { pl[it] })
        })
    }

    private suspend fun salvaOfferte(l: List<MercatoMondo.Offerta>) {
        // Le offerte chiuse restano 10 giorni per leggerne l'esito, poi spariscono
        val oggi = oggiEpoch()
        dao.setStato(Stato(MercatoMondo.KEY_OFFERTE, MercatoMondo.encode(l.filter { it.fase != MercatoMondo.Fase.CHIUSA || it.scade + 10 >= oggi })))
    }

    fun mettiInVendita(p: Player, prezzo: Long) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val l = MercatoMondo.decodeLista(dao.stato(MercatoMondo.KEY_LISTA)).toMutableMap()
            l[p.id] = MercatoMondo.arrotonda(prezzo.coerceAtLeast(10_000L))
            dao.setStato(Stato(MercatoMondo.KEY_LISTA, MercatoMondo.encodeLista(l)))
            _notice.value = "${p.name} è nella lista vendite a ${money(l[p.id]!!)}: le offerte arrivano a mercato aperto, da tutto il mondo."
            aggiornaMM()
        }
    }

    fun togliDaVendita(p: Player) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val l = MercatoMondo.decodeLista(dao.stato(MercatoMondo.KEY_LISTA)) - p.id
            dao.setStato(Stato(MercatoMondo.KEY_LISTA, MercatoMondo.encodeLista(l)))
            aggiornaMM()
        }
    }

    /** Accetti l'offerta: il club tratta con il giocatore, la risposta arriva il giorno dopo. */
    fun accettaOfferta(id: Long) = modificaOfferta(id) { o, me ->
        val p = dao.playerById(o.playerId)
        val contro = o.contropartite.mapNotNull { dao.playerById(it) }
        val rosa = dao.playersOnce(me.id).size
        when {
            !mercatoAperto() -> o to "Il mercato è chiuso: l'offerta non vale più."
            p == null || p.teamId != me.id -> o.copy(fase = MercatoMondo.Fase.CHIUSA, nota = "Giocatore non più in rosa") to "Il giocatore non è più in rosa."
            MercatoMondo.decode(dao.stato(MercatoMondo.KEY_OFFERTE)).any { it.playerId == o.playerId && it.fase == MercatoMondo.Fase.GIOCATORE } ->
                o to "Hai già accettato un'altra offerta per ${p.name}: aspetta la risposta di domani."
            contro.size != o.contropartite.size || contro.any { it.teamId != o.clubId } ->
                o.copy(fase = MercatoMondo.Fase.CHIUSA, nota = "Contropartite non più disponibili") to "Le contropartite non sono più disponibili: l'offerta decade."
            rosa - 1 < Market.MIN_SQUAD && contro.isEmpty() -> o to "Rosa troppo corta (minimo ${Market.MIN_SQUAD})."
            rosa - 1 + contro.size > Market.MAX_SQUAD -> o to "Con le contropartite la rosa supera ${Market.MAX_SQUAD} giocatori."
            else -> o.copy(fase = MercatoMondo.Fase.GIOCATORE, nota = "") to "Hai accettato: ${dao.team(o.clubId).name} ora tratta con ${p.name}. Risposta domani."
        }
    }

    fun rifiutaOfferta(id: Long) = modificaOfferta(id) { o, me ->
        val p = dao.playerById(o.playerId)
        var msg = "Offerta rifiutata."
        if (p != null && p.teamId == me.id && !o.inVendita) {
            // Scelta di Marco: a volte (non sempre) il giocatore ci resta male se il club era più forte
            val forzaMia = dao.playersOnce(me.id).map { it.overall }.sortedDescending().take(11).average().toInt()
            val forzaClub = dao.playersOnce(o.clubId).map { it.overall }.sortedDescending().take(11).average().toInt()
            if (kotlin.random.Random.Default.nextDouble() < MercatoMondo.probDelusione(p, forzaMia, forzaClub)) {
                dao.updatePlayer(p.copy(morale = (p.morale - MercatoMondo.MORALE_DELUSIONE).coerceAtLeast(0)))
                msg = "Offerta rifiutata. ${p.name} ci è rimasto male: sognava ${dao.team(o.clubId).name} (morale -${MercatoMondo.MORALE_DELUSIONE})."
                salvaPosta(listOf(Posta.Messaggio(oggiEpoch(), Posta.Cat.GIOCATORI, msg.removePrefix("Offerta rifiutata. "), "MERCATO")))
            }
        }
        o.copy(fase = MercatoMondo.Fase.CHIUSA, nota = "Rifiutata da te") to msg
    }

    /** Controproposta: chiedi più soldi (massimo 2 volte). Il club risponde il giorno dopo. */
    fun chiediDiPiu(id: Long, soldi: Long) = modificaOfferta(id) { o, _ ->
        when {
            !mercatoAperto() -> o to "Il mercato è chiuso."
            o.rilanci >= 2 -> o to "Hai già chiesto di più due volte: ora accetta o rifiuta."
            soldi <= o.soldi -> o to "Chiedi più di ${money(o.soldi)}."
            else -> o.copy(fase = MercatoMondo.Fase.CONTRO, richiesta = MercatoMondo.arrotonda(soldi), rilanci = o.rilanci + 1) to
                "Hai chiesto ${money(soldi)}: il club risponde domani."
        }
    }

    private fun modificaOfferta(id: Long, f: suspend (MercatoMondo.Offerta, Team) -> Pair<MercatoMondo.Offerta, String>) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            lucchettoMM.lock()
            try {
                val l = MercatoMondo.decode(dao.stato(MercatoMondo.KEY_OFFERTE))
                val o = l.firstOrNull { it.id == id && it.fase == MercatoMondo.Fase.NUOVA } ?: run { _notice.value = "Offerta non più valida."; return@launch }
                val (nuova, msg) = f(o, me)
                salvaOfferte(l.map { if (it.id == id) nuova else it })
                _notice.value = msg
            } finally { lucchettoMM.unlock() }
            aggiornaMM()
        }
    }

    /** Un giorno di mercato mondiale (o [giorni] in blocco): risposte dei club, scadenze, nuove offerte. */
    private suspend fun giornoMercatoMondo(oggi: Long, giorni: Int) {
        val me = selectedTeam.value ?: return
        val rng = kotlin.random.Random.Default
        lucchettoMM.lock()
        val posta = mutableListOf<Posta.Messaggio>()
        try {
            // La finestra cambia solo dopo le partite: basta lo stato già caricato (niente caricaExtra ogni giorno)
            val aperto = _extra.value.finestra.aperta
            var l = MercatoMondo.decode(dao.stato(MercatoMondo.KEY_OFFERTE))
            if (l.isEmpty() && !aperto) return
            // Risposte del giorno dopo
            l = l.map { o ->
                if (!aperto && o.fase != MercatoMondo.Fase.CHIUSA)
                    return@map o.copy(fase = MercatoMondo.Fase.CHIUSA, nota = "Mercato chiuso")
                when (o.fase) {
                    MercatoMondo.Fase.CONTRO -> {
                        val club = dao.team(o.clubId).name
                        when (val r = MercatoMondo.rispondi(o, rng)) {
                            is MercatoMondo.Risposta.Accetta -> o.copy(soldi = r.soldi, fase = MercatoMondo.Fase.NUOVA, scade = oggi + MercatoMondo.GIORNI_VALIDITA)
                                .also { posta += Posta.Messaggio(oggi, Posta.Cat.MERCATO, "$club accetta la tua richiesta: ${money(r.soldi)}. Ora decidi tu.", "MERCATO") }
                            is MercatoMondo.Risposta.Rilancia -> o.copy(soldi = r.soldi, fase = MercatoMondo.Fase.NUOVA, scade = oggi + MercatoMondo.GIORNI_VALIDITA)
                                .also { posta += Posta.Messaggio(oggi, Posta.Cat.MERCATO, "$club non arriva alla tua richiesta: ultima offerta ${money(r.soldi)}.", "MERCATO") }
                            MercatoMondo.Risposta.Ritira -> o.copy(fase = MercatoMondo.Fase.CHIUSA, nota = "Il club si è ritirato")
                                .also { posta += Posta.Messaggio(oggi, Posta.Cat.MERCATO, "$club si ritira: la tua richiesta era troppo alta.", "MERCATO") }
                        }
                    }
                    MercatoMondo.Fase.GIOCATORE -> concludiCessione(o, me.id, oggi, rng, posta)
                    MercatoMondo.Fase.NUOVA -> if (o.scade < oggi) o.copy(fase = MercatoMondo.Fase.CHIUSA, nota = "Scaduta") else o
                    MercatoMondo.Fase.CHIUSA -> o
                }
            }
            // Le altre offerte per un giocatore appena ceduto decadono
            val ceduti = l.filter { it.fase == MercatoMondo.Fase.CHIUSA && it.nota == "Ceduto" && it.scade == oggi }.associate { it.playerId to it.id }
            l = l.map { if (ceduti[it.playerId].let { c -> c != null && c != it.id } && it.fase != MercatoMondo.Fase.CHIUSA)
                it.copy(fase = MercatoMondo.Fase.CHIUSA, nota = "Giocatore già ceduto", scade = oggi) else it }
            // Nuove offerte: poche, solo a mercato aperto, al massimo una per volta
            if (aperto) {
                val lista = MercatoMondo.decodeLista(dao.stato(MercatoMondo.KEY_LISTA))
                val rosa = dao.playersOnce(me.id)
                val prob = 1.0 - Math.pow(1.0 - MercatoMondo.probGiorno(lista.keys.count { id -> rosa.any { it.id == id } }), giorni.toDouble())
                if (rosa.size > Market.MIN_SQUAD && rng.nextDouble() < prob) {
                    val aperte = l.filter { it.fase != MercatoMondo.Fase.CHIUSA }.map { it.playerId }.toSet()
                    val candidati = rosa.filter { it.id !in aperte }
                    if (candidati.isNotEmpty()) {
                        val p = Fisio.sceltaPesata(candidati, rng) { MercatoMondo.pesoBersaglio(it, it.id in lista) }
                        val tutti = dao.allPlayers().groupBy { it.teamId }
                        val media = tutti.mapValues { (_, ps) -> ps.map { it.overall }.sortedDescending().take(11).average() }
                        val offertaSoldi = (lista[p.id] ?: Market.value(p)) * 8 / 10
                        val club = dao.allTeams().filter { t -> MercatoMondo.clubAdatto(t, media[t.id] ?: 0.0, p, offertaSoldi, me.id) }.randomOrNull(rng)
                        if (club != null) {
                            val id = (l.maxOfOrNull { it.id } ?: 0L) + 1
                            MercatoMondo.crea(id, p, club, tutti[club.id].orEmpty(), lista[p.id], oggi, rng)?.let { o ->
                                l = l + o
                                val nomiContro = o.contropartite.mapNotNull { c -> tutti[club.id]?.firstOrNull { it.id == c }?.name }
                                posta += Posta.Messaggio(oggi, Posta.Cat.MERCATO,
                                    "Offerta di ${club.name} (${club.nazione}) per ${p.name}: ${money(o.soldi)}" +
                                        (if (nomiContro.isNotEmpty()) " più ${nomiContro.joinToString(" e ")}" else "") +
                                        (if (p.id !in lista) " (non era in vendita)" else "") + ". Vale 3 giorni: rispondi da Mercato › Offerte.", "MERCATO")
                            }
                        }
                    }
                }
            }
            salvaOfferte(l)
        } finally { lucchettoMM.unlock() }
        if (posta.isNotEmpty()) { salvaPosta(posta); mercatoNovita += posta.size }
        aggiornaMM()
    }

    /** Il club ha parlato con il giocatore: se accetta, visite mediche e poi la cessione vera. */
    private suspend fun concludiCessione(o: MercatoMondo.Offerta, mia: Long, oggi: Long, rng: kotlin.random.Random, posta: MutableList<Posta.Messaggio>): MercatoMondo.Offerta {
        val p = dao.playerById(o.playerId)
        val club = dao.team(o.clubId)
        val me = dao.team(mia)
        fun chiudi(nota: String, testo: String): MercatoMondo.Offerta {
            posta += Posta.Messaggio(oggi, Posta.Cat.MERCATO, testo, "MERCATO")
            return o.copy(fase = MercatoMondo.Fase.CHIUSA, nota = nota, scade = oggi)
        }
        if (p == null || p.teamId != mia) return chiudi("Giocatore non più in rosa", "Affare saltato con ${club.name}: il giocatore non è più in rosa.")
        val contro = o.contropartite.mapNotNull { dao.playerById(it) }
        if (contro.size != o.contropartite.size || contro.any { it.teamId != club.id }) return chiudi("Contropartite non disponibili", "Affare saltato con ${club.name}: le contropartite non sono più disponibili.")
        if (club.budget < o.soldi) return chiudi("Il club non ha più i soldi", "Affare saltato: ${club.name} non ha più i soldi.")
        val forzaMia = dao.playersOnce(mia).map { it.overall }.sortedDescending().take(11).average().toInt()
        val forzaClub = dao.playersOnce(club.id).map { it.overall }.sortedDescending().take(11).average().toInt()
        if (!MercatoMondo.giocatoreAccetta(p, forzaMia, forzaClub, me.budget, club.budget, rng))
            return chiudi("Il giocatore ha detto no", "${p.name} non vuole andare a ${club.name}: resta con te.")
        if (!MercatoMondo.visitaSuperata(p, MercatoMondo.PROB_SCOPERTA_ALTRI, rng))
            return chiudi("Visite mediche non superate", "Visite mediche non superate a ${club.name} per ${p.name} (${MercatoMondo.motivoVisita(p)}): affare saltato.")
        // Cessione: soldi (con rate e clausola di rivendita come prima), contropartite a te
        val conClausola = prefs.getBoolean("rivendita_on", false)
        val prezzo = if (conClausola) Cartellini.prezzoConClausola(o.soldi) else o.soldi
        val dil = Cartellini.dilazione(prezzo, _rateMercato.value)
        val subito = prezzo - dil
        dao.updateTeam(me.copy(budget = me.budget + subito))
        dao.updateTeam(club.copy(budget = club.budget - prezzo))
        dao.updatePlayer(p.copy(teamId = club.id, starter = false))
        contro.forEach { dao.updatePlayer(it.copy(teamId = mia, starter = false)) }
        if (prezzo > 0L) registra(mia, "Vendita ${p.name} a ${club.name}" + (if (dil > 0L) " (metà subito)" else ""), subito, me.budget + subito)
        proRegistraRecompra(p, club, prezzo)
        if (dil > 0L) dao.setStato(Stato(Cartellini.KEY_CREDITI, ((dao.stato(Cartellini.KEY_CREDITI)?.toLongOrNull() ?: 0L) + dil).toString()))
        val carts = Cartellini.decode(dao.stato(Cartellini.KEY))
        val valoreContro = contro.sumOf { MercatoMondo.valoreContropartita(it) }
        val plus = Cartellini.plusvalenza(prezzo + valoreContro, carts.firstOrNull { it.playerId == p.id })
        dao.setStato(Stato(Cartellini.KEY, Cartellini.encode(carts.filter { it.playerId != p.id } +
            contro.map { Cartellini.Cartellino(it.id, MercatoMondo.valoreContropartita(it), it.contract.coerceAtLeast(1)) })))
        dao.setStato(Stato(Cartellini.KEY_PLUS, Cartellini.aggiungiPlus(dao.stato(Cartellini.KEY_PLUS), _season.value, plus)))
        if (conClausola) dao.setStato(Stato(Cartellini.KEY_RIVENDITE, Cartellini.encodeR(
            Cartellini.decodeR(dao.stato(Cartellini.KEY_RIVENDITE)).filter { it.playerId != p.id } +
                Cartellini.Rivendita(p.id, Cartellini.PCT_RIVENDITA, p.name))))
        dao.setStato(Stato(MercatoMondo.KEY_LISTA, MercatoMondo.encodeLista(MercatoMondo.decodeLista(dao.stato(MercatoMondo.KEY_LISTA)) - p.id)))
        caricaFinExtra()
        effettiPartenza(p, me)
        contro.forEach { effettiArrivo(it, dao.team(mia), it.salary) }
        return chiudi("Ceduto", "${p.name} ceduto a ${club.name} per ${money(prezzo)}" +
            (if (contro.isNotEmpty()) " più ${contro.joinToString(" e ") { it.name }}" else "") +
            (if (dil > 0L) " (${money(dil)} a fine stagione)" else "") +
            (if (plus >= 0) ". Plusvalenza ${money(plus)}." else ". Minusvalenza ${money(-plus)}."))
    }

    /** Abilità media dei tuoi fisioterapisti (-1 = nessuno): serve alle visite mediche quando compri. */
    private suspend fun abilitaFisio(): Int =
        dao.staffOnce(selectedTeam.value?.id ?: 0).filter { it.role == Staffing.FISIOTERAPISTA }.map { it.skill }
            .takeIf { it.isNotEmpty() }?.average()?.toInt() ?: -1

    /** Rosa di una squadra qualunque, aggiornata in tempo reale (scheda squadra e trattative). */
    fun rosaDi(teamId: Long): kotlinx.coroutines.flow.Flow<List<Player>> = dao.playersOf(teamId).sicuro()

    /** Scheda di una squadra qualunque (consultazione): posizione attesa dalla forza, finanze, rosa, rivalità. */
    suspend fun infoSquadra(t: Team): InfoSquadra {
        val tutti = dao.allPlayers().groupBy { it.teamId }
        val lega = dao.allTeams().filter { it.nazione == t.nazione && it.campionato == t.campionato }
        val classifica = lega.sortedByDescending { SquadraInfo.media(tutti[it.id].orEmpty()) }
        val posizione = classifica.indexOfFirst { it.id == t.id } + 1
        val ps = tutti[t.id].orEmpty()
        return InfoSquadra(
            campionato = t.campionato,
            sponsor = t.sponsor,
            stadio = t.stadiumCapacity,
            posizioneAttesa = SquadraInfo.aspettativa(posizione, lega.size),
            media = SquadraInfo.media(ps),
            rosa = ps.size,
            budget = t.budget,
            budgetIngaggi = t.wageBudget,
            monteIngaggi = ps.sumOf { it.salary },
            ruoliCarenti = SquadraInfo.ruoliCarenti(ps),
            capitano = SquadraInfo.capitano(ps),
            rivale = Rivalita.rivaleDi(t.name),
            gemelle = Gemellaggi.di(t.name, gemellaggi())
        )
    }

    // ---- Centro Pro: dati salvati nel database della carriera ----
    data class Recompra(val playerId: Long, val nome: String, val club: String, val prezzo: Long)
    data class ProStato(
        val carico: String = "MEDIO", val piani: Map<Long, String> = emptyMap(),
        val promesse: List<GestionalePro.Promessa> = emptyList(), val eventi: Set<String> = emptySet(),
        val recompraOn: Boolean = false, val recompra: List<Recompra> = emptyList()
    )
    private val _pro = MutableStateFlow(ProStato())
    val pro: StateFlow<ProStato> = _pro

    private fun codificaPiani(m: Map<Long, String>) = m.entries.joinToString(",") { "${it.key}:${it.value}" }
    private fun decodificaPiani(s: String?) = s.orEmpty().split(",").mapNotNull { r ->
        val c = r.split(":"); val id = c.getOrNull(0)?.toLongOrNull(); if (id == null || c.size < 2) null else id to c[1]
    }.toMap()
    private fun codificaRecompra(l: List<Recompra>) = l.joinToString("§") { "${it.playerId}|${it.nome}|${it.club}|${it.prezzo}" }
    private fun decodificaRecompra(s: String?) = s.orEmpty().split("§").mapNotNull { r ->
        val c = r.split("|"); val id = c.getOrNull(0)?.toLongOrNull(); val pr = c.getOrNull(3)?.toLongOrNull()
        if (id == null || pr == null) null else Recompra(id, c[1], c[2], pr)
    }

    fun caricaPro() { viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
        val s = _season.value
        _pro.value = ProStato(
            carico = dao.stato("pro_carico") ?: "MEDIO", piani = decodificaPiani(dao.stato("pro_piani")),
            promesse = GestionalePro.decodePromesse(dao.stato("pro_promesse")),
            eventi = GestionalePro.Evento.values().filter { dao.stato("pro_ev_${s}_${it.name}") == "1" }.map { it.name }.toSet(),
            recompraOn = dao.stato("pro_recompra_on") == "1", recompra = decodificaRecompra(dao.stato("pro_recompra")))
    } }

    fun proCarico(c: GestionalePro.Carico) { viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
        dao.setStato(Stato("pro_carico", c.name)); caricaPro() } }

    fun proPiano(id: Long, piano: GestionalePro.Piano?) { viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
        val nuovo = if (piano == null) _pro.value.piani - id else _pro.value.piani + (id to piano.name)
        dao.setStato(Stato("pro_piani", codificaPiani(nuovo))); caricaPro() } }

    fun proRecompraOn(on: Boolean) { viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
        dao.setStato(Stato("pro_recompra_on", if (on) "1" else "0")); caricaPro() } }

    fun proPromessa(testo: String, posMax: Int, giornate: Int, giornataOggi: Int) { viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
        val l = GestionalePro.decodePromesse(dao.stato("pro_promesse"))
        if (l.count { it.aperta } >= 2) { _notice.value = "Hai già due promesse aperte: mantienile prima di farne altre."; return@launch }
        val nuova = GestionalePro.Promessa((l.maxOfOrNull { it.id } ?: 0) + 1, testo, posMax, giornataOggi + giornate)
        dao.setStato(Stato("pro_promesse", GestionalePro.encodePromesse((l + nuova).takeLast(10))))
        caricaPro()
        _notice.value = "Promessa fatta alla stampa: \"$testo\" entro ${DateGiornate.giorno(DateGiornate.anno(_season.value), nuova.scadenza)}."
    } }

    /** Controlla le promesse scadute: mantenerle dà fiducia e tifosi, tradirle li toglie. */
    fun proVerifica(giornata: Int, posizione: Int?) { viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
        val prima = GestionalePro.decodePromesse(dao.stato("pro_promesse"))
        val dopo = GestionalePro.verifica(prima, giornata, posizione)
        if (dopo == prima) return@launch
        dao.setStato(Stato("pro_promesse", GestionalePro.encodePromesse(dopo)))
        val mantenute = dopo.indices.count { prima[it].aperta && dopo[it].stato == 1 }
        val tradite = dopo.indices.count { prima[it].aperta && dopo[it].stato == 2 }
        val d = mantenute * 4 - tradite * 6
        if (d != 0) {
            dao.setStato(Stato(StatoKeys.FIDUCIA, (dao.statoInt(StatoKeys.FIDUCIA) + d).coerceIn(0, 100).toString()))
            dao.setStato(Stato(StatoKeys.TIFOSI, (dao.statoInt(StatoKeys.TIFOSI) + d / 2).coerceIn(0, 100).toString()))
        }
        _notice.value = when {
            tradite > 0 && mantenute > 0 -> "Promesse alla stampa: $mantenute mantenute, $tradite tradite."
            tradite > 0 -> "Hai tradito una promessa alla stampa: fiducia e tifosi calano."
            else -> "Promessa mantenuta! Fiducia e tifosi salgono."
        }
        caricaPro()
    } }

    fun proEvento(e: GestionalePro.Evento) { viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
        val me = selectedTeam.value ?: return@launch
        val t = dao.team(me.id)
        val chiave = "pro_ev_${_season.value}_${e.name}"
        if (dao.stato(chiave) == "1") { _notice.value = "${e.nome}: già organizzato in questa stagione."; return@launch }
        if (!GestionalePro.disponibile(e, t.stadiumCapacity)) { _notice.value = "${e.nome}: serve uno stadio da almeno ${e.minCapienza} posti."; return@launch }
        if (t.budget < e.costo) { _notice.value = "${e.nome}: non hai i fondi per l'organizzazione."; return@launch }
        val utile = GestionalePro.utileEvento(e, t.stadiumCapacity, dao.statoInt(StatoKeys.REPUTAZIONE))
        dao.updateTeam(t.copy(budget = t.budget + utile))
        registra(t.id, e.nome, utile, t.budget + utile)
        dao.setStato(Stato(chiave, "1"))
        dao.setStato(Stato(StatoKeys.TIFOSI, (dao.statoInt(StatoKeys.TIFOSI) + e.tifosi).coerceIn(0, 100).toString()))
        caricaPro()
        _notice.value = "${e.nome}: " + (if (utile >= 0) "utile di ${money(utile)}." else "perdita di ${money(-utile)}.")
    } }

    fun proRiacquista(playerId: Long) { viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
        val me = selectedTeam.value ?: return@launch
        val r = decodificaRecompra(dao.stato("pro_recompra")).firstOrNull { it.playerId == playerId } ?: return@launch
        val t = dao.team(me.id)
        val p = dao.allPlayers().firstOrNull { it.id == playerId } ?: return@launch
        if (p.teamId == me.id) { _notice.value = "${r.nome} è già con te."; return@launch }
        if (t.budget < r.prezzo) { _notice.value = "Per riscattare ${r.nome} servono ${money(r.prezzo)}."; return@launch }
        val club = dao.team(p.teamId)
        dao.updateTeam(t.copy(budget = t.budget - r.prezzo)); dao.updateTeam(club.copy(budget = club.budget + r.prezzo))
        dao.updatePlayer(p.copy(teamId = me.id, starter = false))
        registra(t.id, "Recompra ${r.nome}", -r.prezzo, t.budget - r.prezzo)
        dao.setStato(Stato("pro_recompra", codificaRecompra(decodificaRecompra(dao.stato("pro_recompra")).filter { it.playerId != playerId })))
        caricaPro()
        _notice.value = "${r.nome} è tornato da te per ${money(r.prezzo)} (clausola di recompra)."
    } }

    /** Dopo la cessione: se la clausola di recompra è attiva, registra il diritto di riacquisto (+25%). */
    private suspend fun proRegistraRecompra(p: Player, club: Team, prezzo: Long) {
        if (dao.stato("pro_recompra_on") != "1") return
        val l = decodificaRecompra(dao.stato("pro_recompra")).filter { it.playerId != p.id }
        dao.setStato(Stato("pro_recompra", codificaRecompra((l + Recompra(p.id, p.name, club.name, (prezzo * 1.25).toLong())).takeLast(10))))
    }

    /** Discorso all'intervallo: cambia il morale dei titolari, subito in partita e nel database. */
    fun proDiscorso(d: GestionalePro.Discorso) { viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
        val i = _live.value ?: return@launch
        val m = i.m
        val gf = if (i.userHome) m.hg else m.ag
        val gs = if (i.userHome) m.ag else m.hg
        val delta = GestionalePro.effettoDiscorso(d, gf, gs, kotlin.random.Random(System.nanoTime()))
        val xi = if (i.userHome) m.xiH else m.xiA
        for (k in xi.indices) xi[k] = xi[k].copy(morale = (xi[k].morale + delta).coerceIn(0, 100))
        val me = selectedTeam.value
        if (me != null) dao.updatePlayers(dao.playersOnce(me.id).filter { p -> xi.any { it.id == p.id } }
            .map { it.copy(morale = (it.morale + delta).coerceIn(0, 100)) })
        _notice.value = when {
            delta >= 3 -> "Discorso riuscito: la squadra rientra carica (morale +$delta)."
            delta > 0 -> "Discorso utile: morale +$delta."
            delta == 0 -> "Discorso senza effetto: la squadra non cambia."
            else -> "Discorso sbagliato: i giocatori restano storditi (morale $delta)."
        }
        bump()
    } }

    /** Dopo ogni tua partita: i giovani possono migliorare di un punto (piano e mentore aiutano). */
    private suspend fun proDopoPartita(me: Team) {
        val piani = decodificaPiani(dao.stato("pro_piani"))
        val rosa = dao.playersOnce(me.id)
        val carico = GestionalePro.carico(dao.stato("pro_carico"))
        val rng = kotlin.random.Random(System.nanoTime())
        val agg = GestionalePro.giovani(rosa).mapNotNull { g ->
            val piano = GestionalePro.piano(piani[g.id])
            val prob = GestionalePro.probCrescita(g, piano != null, GestionalePro.mentore(g, rosa) != null, carico) * BonusObiettivi.fattoreCrescita(g.id) * IdeeStaff.fattoreCrescita(me.id)
            if (rng.nextDouble() * 100 >= prob) null
            else when (piano) {
                GestionalePro.Piano.TECNICA -> g.copy(overall = g.overall + 1, qu = (g.qu + 1).coerceAtMost(99), pa = (g.pa + 1).coerceAtMost(99))
                GestionalePro.Piano.FISICO -> g.copy(overall = g.overall + 1, ve = (g.ve + 1).coerceAtMost(99), re = (g.re + 1).coerceAtMost(99))
                GestionalePro.Piano.MENTALE -> g.copy(overall = g.overall + 1, morale = (g.morale + 3).coerceAtMost(100))
                null -> g.copy(overall = g.overall + 1)
            }
        }
        if (agg.isNotEmpty()) dao.updatePlayers(agg)
    }

    val youths: StateFlow<List<Youth>> =
        selectedTeam.flatMapLatest { t ->
            if (t == null) flowOf(emptyList()) else dao.youths(t.id)
        }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val scouted: StateFlow<List<Player>> =
        selectedTeam.flatMapLatest { t ->
            if (t == null) flowOf(emptyList()) else dao.scouted(t.id)
        }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Ragazzi dei vivai degli altri club osservati dai tuoi scout. */
    val scoutedGiovani: StateFlow<List<Youth>> =
        selectedTeam.flatMapLatest { t ->
            if (t == null) flowOf(emptyList()) else dao.scoutedYouths(t.id)
        }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val reports: StateFlow<List<ScoutReport>> =
        selectedTeam.flatMapLatest { t ->
            if (t == null) flowOf(emptyList()) else dao.reports(t.id)
        }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _notice = MutableStateFlow<String?>(null)
    val notice: StateFlow<String?> = _notice
    fun clearNotice() { _notice.value = null }

    fun generateYouths() {
        viewModelScope.launch(gestoreErrori) {
            val t = selectedTeam.value ?: return@launch
            val s = _season.value
            if (t.youthClaimed == s) return@launch
            val bonus = Strutture.bonusVivaio(dao.statoInt(Strutture.VIVAIO)) +
                Migliorie.effetti(Migliorie.decodeFatte(dao.stato("migliorie_fatte"))).vivaio
            val primaVolta = dao.youthsOnce(t.id).isEmpty()
            dao.insertYouths(if (primaVolta) Giovanili.iniziale(t, s, bonusVivaio = bonus) else Giovanili.nuovaLeva(t, s, bonusVivaio = bonus))
            dao.updateTeam(t.copy(youthClaimed = s))
            _notice.value = if (primaVolta) "Il settore giovanile ha ${Giovanili.iniziale(t, s).size} ragazzi dai ${Giovanili.ETA_MIN} ai ${Giovanili.ETA_MAX} anni."
                else "Sono arrivati 5 nuovi ragazzi nelle giovanili."
        }
    }

    // ---- Settore giovanile: scheda dei progressi e apparizioni in prima squadra ----
    private val _scheda = MutableStateFlow<Giovanili.Scheda?>(null)
    val scheda: StateFlow<Giovanili.Scheda?> = _scheda
    fun chiudiScheda() { _scheda.value = null }

    fun richiediScheda(y: Youth) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val t = selectedTeam.value ?: return@launch
            val prima = dao.stato("viv_prev_${y.id}")?.toIntOrNull() ?: y.overall
            _scheda.value = Giovanili.scheda(y, prima, dao.team(t.id).youthCoachSkill)
        }
    }

    /** Il ragazzo si aggrega alla prima squadra per la prossima partita, poi torna nelle giovanili. */
    fun apparizione(y: Youth) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            if (!Giovanili.puoDebuttare(y)) { _notice.value = "${y.name} è troppo giovane: servono almeno ${Giovanili.ETA_APPARIZIONE} anni."; return@launch }
            val corrente = Giovanili.decodeApparizioni(dao.stato("apparizioni"))
            if (corrente.any { it.first == y.id }) { _notice.value = "${y.name} è già con la prima squadra."; return@launch }
            if (dao.playersOnce(me.id).size >= Market.MAX_SQUAD) { _notice.value = "Rosa piena (massimo ${Market.MAX_SQUAD})."; return@launch }
            val p = Attr.fill(Player(teamId = me.id, name = y.name, role = y.role, age = y.age, overall = y.overall, morale = 80,
                salary = 0, nationality = y.nationality, potential = y.potential, contract = 1), kotlin.random.Random)
            val ids = dao.insertPlayers(listOf(p))
            dao.setStato(Stato("apparizioni", Giovanili.encodeApparizioni(corrente + (y.id to ids.first()))))
            _notice.value = "${y.name} è con la prima squadra per la prossima partita: schieralo in Tattica."
            caricaExtra()
        }
    }

    /** Dopo la partita gli aggregati tornano nelle giovanili; chi ha giocato guadagna esperienza. */
    private suspend fun concludiApparizioni() {
        val l = Giovanili.decodeApparizioni(dao.stato("apparizioni"))
        if (l.isEmpty()) return
        val stats = dao.statsOf(_season.value).associateBy { it.playerId }
        val youths = dao.allYouths().associateBy { it.id }
        val righe = mutableListOf<String>()
        l.forEach { (yid, pid) ->
            val p = dao.playerById(pid) ?: return@forEach
            val y = youths[yid]
            val giocato = (stats[pid]?.presenze ?: 0) > 0
            if (y != null && giocato) dao.updateYouths(listOf(y.copy(overall = (y.overall + 2).coerceAtMost(y.potential))))
            dao.deletePlayer(p)
            righe += "${p.name}: " + if (giocato) "ha giocato, esperienza preziosa (+2)" else "è rimasto in panchina"
        }
        dao.setStato(Stato("apparizioni", ""))
        if (righe.isNotEmpty()) avviso("Apparizioni: " + righe.joinToString("; ") + ". Tornano nelle giovanili.")
    }

    /** Fine stagione: i giovani crescono di un anno; a 18 anni chi non è stato promosso lascia il vivaio. */
    private suspend fun cresciGiovani(me: Team): String {
        concludiApparizioni()
        val noteScuole = scuoleFineStagione(me)
        val tutti = dao.allYouths()
        if (tutti.isEmpty()) return noteScuole.trim()
        val rng = kotlin.random.Random.Default
        val coach = dao.team(me.id).youthCoachSkill
        val bonus = Strutture.bonusVivaio(dao.statoInt(Strutture.VIVAIO)) +
            Migliorie.effetti(Migliorie.decodeFatte(dao.stato("migliorie_fatte"))).vivaio
        val restano = ArrayList<Youth>(); val via = ArrayList<Youth>(); val progressi = ArrayList<Pair<Youth, Int>>()
        tutti.forEach { y ->
            dao.setStato(Stato("viv_prev_${y.id}", y.overall.toString()))
            val g = Giovanili.cresci(y, rng, coach, bonus)
            if (Giovanili.scaduto(g)) via += y else { restano += g; progressi += g to (g.overall - y.overall) }
        }
        dao.updateYouths(restano)
        via.forEach { dao.deleteYouth(it) }
        dao.cleanReportsGiovani()
        val top = progressi.sortedByDescending { it.second }.take(3).joinToString { "${it.first.name} +${it.second}" }
        return "Vivaio: tutti crescono di un anno (migliori: $top)." +
            (if (via.isNotEmpty()) " Lasciano per limiti d'età: ${via.joinToString { it.name }}." else "") +
            " Chiedi la scheda ai tuoi allenatori dalla sezione Vivaio." + noteScuole
    }

    fun promote(y: Youth) {
        viewModelScope.launch(gestoreErrori) {
            if (players.value.size >= Market.MAX_SQUAD) {
                _notice.value = "Rosa piena (massimo ${Market.MAX_SQUAD} giocatori)."
                return@launch
            }
            val app = Giovanili.decodeApparizioni(dao.stato("apparizioni"))
            val aggregato = app.firstOrNull { it.first == y.id }
            if (aggregato != null) {
                // Già in rosa per l'apparizione: diventa un giocatore a tutti gli effetti
                dao.playerById(aggregato.second)?.let { dao.updatePlayer(it.copy(salary = 30_000, contract = 3)) }
                dao.setStato(Stato("apparizioni", Giovanili.encodeApparizioni(app - aggregato)))
            } else dao.insertPlayer(
                Attr.fill(Player(teamId = y.teamId, name = y.name, role = y.role, age = y.age,
                    overall = y.overall, morale = 75, salary = 30_000, nationality = y.nationality,
                    potential = y.potential, contract = 3), kotlin.random.Random)
            )
            dao.deleteYouth(y)
            inc("c_giovani")
            _notice.value = "${y.name} promosso in prima squadra."
        }
    }

    /** Stato dell'assicurazione infortuni della tua squadra (salvato nelle preferenze). */
    private val _insurance = MutableStateFlow(prefs.getInt("assicurazione", Insurance.NONE).coerceIn(0, 2))
    val insurance: StateFlow<Int> = _insurance
    fun setInsurance(level: Int) {
        _insurance.value = level
        prefs.edit().putInt("assicurazione", level).apply()
    }

    /** Presenze e gol di una partita, accumulati in memoria e salvati a fine giornata. */
    private fun accumulaStat(acc: MutableMap<Long, PlayerStat>, season: String, homeId: Long, awayId: Long, r: MatchReport) {
        fun riga(pid: Long, tid: Long): PlayerStat = acc[pid] ?: PlayerStat(season, pid, tid)
        r.homePlayed.forEach { pid -> riga(pid, homeId).let { acc[pid] = it.copy(presenze = it.presenze + 1) } }
        r.awayPlayed.forEach { pid -> riga(pid, awayId).let { acc[pid] = it.copy(presenze = it.presenze + 1) } }
        r.events.filter { it.type == EventType.GOAL && it.playerId != 0L }.forEach { e ->
            val pid = e.playerId
            riga(pid, if (e.home) homeId else awayId).let { acc[pid] = it.copy(gol = it.gol + 1) }
        }
    }

    /** Somma le statistiche accumulate a quelle già salvate della stagione. */
    private suspend fun salvaStatistiche(season: String, acc: MutableMap<Long, PlayerStat>) {
        if (acc.isEmpty()) return
        val gia = dao.statsOf(season).associateBy { it.playerId }
        dao.upsertStats(acc.values.map { n ->
            val vecchia = gia[n.playerId]
            if (vecchia == null) n else n.copy(presenze = vecchia.presenze + n.presenze, gol = vecchia.gol + n.gol)
        })
        acc.clear()
    }

    /** Il club ha più osservatori: la loro abilità migliore è quella usata per la scheda squadra e le scoperte. */
    private suspend fun syncScoutSkill(teamId: Long) {
        val t = dao.team(teamId)
        val migliore = dao.staffOnce(teamId).filter { it.role == Staffing.SCOUT }.maxOfOrNull { it.skill }
        dao.updateTeam(t.copy(scoutSkill = migliore ?: Staffing.VUOTO))
    }

    /** Dati per il pubblico visibile: umore della curva di casa, ultima coreografia, derby. Solo lettura. */
    data class DatiPubblico(val umore: Int, val preferita: Pubblico.Coreo?, val derby: Boolean)

    suspend fun datiPubblico(home: Team, away: Team, userHome: Boolean): DatiPubblico {
        val umore = if (userHome) dao.stato(Tifoserie.KEY_UMORE)?.toIntOrNull() ?: 60
            else Tifoserie.decodePunteggi(dao.stato(Tifoserie.KEY_SQUADRE))[home.name] ?: 60
        val ultima = if (userHome) Tifoserie.decodeStorico(dao.stato(Tifoserie.KEY_STORICO)).lastOrNull()?.testo else null
        return DatiPubblico(umore.coerceIn(0, 100), Pubblico.daTesto(ultima), Rivalita.isDerby(home.name, away.name))
    }

    /** Presentazione con inni (solo visiva) per finali di coppa e Supercoppa; null = partita normale. */
    suspend fun presentazione(m: MatchResult?): it.androcalcio.engine.Presentazione.Info? {
        if (m == null || !it.androcalcio.engine.Cup.isCup(m.round)) return null
        val stage = it.androcalcio.engine.Cup.stageOf(m.round)
        val quante = dao.matchesOnce(m.league, m.season).count { x -> it.androcalcio.engine.Cup.stageOf(x.round) == stage }
        return it.androcalcio.engine.Presentazione.info(m, quante)
    }

    /** Manda un osservatore a cercare in un'area del mondo: rientra dopo alcune giornate. */
    fun inviaOsservatore(s: Staff, area: String) {
        viewModelScope.launch(gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            if (dao.missionsOnce().any { it.staffId == s.id }) {
                _notice.value = "${s.name} è già in missione."
                return@launch
            }
            val giorni = Missioni.durata(s.skill) * 7
            processaMissioni(kotlin.random.Random.Default, oggiEpoch(), 0)
            dao.saveMissions(listOf(ScoutMission(teamId = me.id, staffId = s.id, area = area, giornate = Missioni.inGiorni(giorni))))
            _notice.value = "${s.name} parte per $area: rientro tra $giorni giorni."
        }
    }

    /** Ricerca mirata: l'osservatore parte con i filtri dell'archivio e porta giocatori veri che li rispettano. */
    fun inviaRicercaMirata(s: Staff, filtro: ArchivioScout.Filtro) {
        viewModelScope.launch(gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            if (!ArchivioScout.attivo(filtro)) { _notice.value = "Scegli almeno un filtro prima di mandare l'osservatore."; return@launch }
            if (dao.missionsOnce().any { it.staffId == s.id }) { _notice.value = "${s.name} è già in missione."; return@launch }
            val costo = Scouting.cost(s.skill, Scouting.scala(dao.playersOnce(me.id)))
            if (costo > me.budget) { _notice.value = "Budget insufficiente (servono ${money(costo)})."; return@launch }
            val giorni = ArchivioScout.durata(s.skill) * 7
            processaMissioni(kotlin.random.Random.Default, oggiEpoch(), 0)
            dao.saveMissions(listOf(ScoutMission(teamId = me.id, staffId = s.id, area = ArchivioScout.codifica(filtro), giornate = Missioni.inGiorni(giorni))))
            dao.updateTeam(me.copy(budget = me.budget - costo))
            registra(me.id, "Ricerca mirata (${s.name})", -costo, me.budget - costo)
            _notice.value = "${s.name} parte per una ricerca mirata (${money(costo)}): rientro tra $giorni giorni."
        }
    }

    /** Al rientro: cerca tra i giocatori degli altri club (e gli svincolati) e li mette nell'archivio con una osservazione. */
    private suspend fun rientroMirata(m: ScoutMission, scout: Staff, rng: kotlin.random.Random) {
        val filtro = ArchivioScout.decodifica(m.area)
        val prestiti = Prestiti.decode(dao.stato("prestiti")).map { it.playerId }.toSet()
        val club = dao.allTeams().filter { !AllStar.isAllStar(it) }.associateBy { it.id }
        val candidati = dao.allPlayersRaw()
            .filter { it.teamId != m.teamId && (it.teamId == Market.SVINCOLATO_ID || it.teamId in club) }
            .filter { dao.report(m.teamId, it.id) == null }
            .map { ArchivioScout.voceVera(it, club[it.teamId], prestiti) }
        val trovati = ArchivioScout.cerca(filtro, scout.skill, candidati, rng)
        if (trovati.isNotEmpty()) dao.upsertReports(trovati.map { ScoutReport(m.teamId, it.id, 1) })
        if (trovati.isNotEmpty()) dao.setStato(Stato(StaffMomenti.KEY_SCOUT, StaffMomenti.codificaScout(scout.name, "la ricerca mirata", trovati.size)))
        _notice.value = if (trovati.isEmpty()) "${scout.name} rientra dalla ricerca mirata senza trovare nessuno nuovo."
            else "${scout.name} rientra dalla ricerca mirata: ${trovati.size} giocatori nuovi nell'archivio."
    }

    /**
     * Le missioni avanzano coi giorni (segno "miss_ultimo"; [senzaSegno] se non c'è); al rientro gli osservatori
     * portano giocatori svincolati.
     */
    private suspend fun processaMissioni(rng: kotlin.random.Random, giorno: Long, senzaSegno: Int) {
        val segno = Infortuni.leggiUltimo(dao.stato("miss_ultimo"))
        val nuovo = segno[0L] == null
        val dalSegno = Infortuni.giorniDa(segno, 0L, giorno)
        val passati = if (nuovo) senzaSegno else dalSegno
        dao.setStato(Stato("miss_ultimo", Infortuni.scriviUltimo(segno)))
        if (passati <= 0) return
        val staff = dao.allStaff().associateBy { it.id }
        for (m in dao.missionsOnce()) {
            val restanti = Missioni.giorniRimasti(m.giornate) - passati
            if (restanti > 0) { dao.saveMissions(listOf(m.copy(giornate = Missioni.inGiorni(restanti)))); continue }
            dao.deleteMissions(listOf(m))
            val sc = staff[m.staffId] ?: continue
            if (ArchivioScout.eMirata(m.area)) { rientroMirata(m, sc, rng); continue }
            val trovati = Missioni.trova(m.area, (sc.skill + IdeeStaff.bonusArea(m.area)).coerceAtMost(99), rng)
            if (trovati.isNotEmpty()) dao.insertPlayers(trovati)
            if (trovati.isNotEmpty()) dao.setStato(Stato(StaffMomenti.KEY_SCOUT, StaffMomenti.codificaScout(sc.name, m.area, trovati.size)))
            _notice.value = if (trovati.isEmpty()) "${sc.name} rientra da ${m.area} senza giocatori interessanti."
                else "${sc.name} rientra da ${m.area}: ${trovati.size} svincolati disponibili nel mercato."
        }
    }

    /** Nazionali con una rosa sufficiente per convocare: i giocatori raggruppati per nazionalità. */
    private suspend fun nazioniPool(): Map<String, List<Player>> {
        val asIds = dao.allTeams().filter { AllStar.isAllStar(it) }.map { it.id }.toSet()
        return dao.allPlayers().filter { it.teamId != Market.SVINCOLATO_ID && it.teamId !in asIds }.groupBy { it.nationality }
            .filter { (_, ps) -> Medical.available(ps).size >= Nazionali.MIN_ROSA }
    }

    /** Registra convocazioni, presenze e gol di una partita tra nazionali. */
    private suspend fun registraNazionale(
        season: String, competizione: String, round: Int, casa: String, trasf: String,
        convCasa: List<Player>, convTrasf: List<Player>, r: MatchReport
    ) {
        val esito = "$casa ${r.homeGoals}-${r.awayGoals} $trasf"
        dao.insertConvocazioni(
            convCasa.map { Convocazione(season = season, competizione = competizione, round = round,
                playerId = it.id, nazione = casa, risultato = esito) } +
                convTrasf.map { Convocazione(season = season, competizione = competizione, round = round,
                    playerId = it.id, nazione = trasf, risultato = esito) }
        )
        val acc = HashMap<Long, NazionaleStat>()
        val gia = dao.nazionaleStatsOf(season).associateBy { it.playerId }
        fun riga(pid: Long, naz: String): NazionaleStat = acc[pid] ?: gia[pid] ?: NazionaleStat(season, pid, naz)
        r.homePlayed.forEach { pid -> riga(pid, casa).let { acc[pid] = it.copy(presenze = it.presenze + 1) } }
        r.awayPlayed.forEach { pid -> riga(pid, trasf).let { acc[pid] = it.copy(presenze = it.presenze + 1) } }
        r.events.filter { it.type == EventType.GOAL && it.playerId != 0L }.forEach { e ->
            riga(e.playerId, if (e.home) casa else trasf).let { acc[e.playerId] = it.copy(gol = it.gol + 1) }
        }
        dao.upsertNazionaleStats(acc.values.toList())
    }

    /**
     * Sosta per le nazionali (miglioria 18): nella settimana prima della giornata [round] le nazionali giocano due
     * partite; i convocati tornano per la giornata (non saltano più il club) con gli effetti di [Nazionali.rientro].
     */
    private suspend fun giocaDataNazionali(season: String, round: Int) {
        if (round !in Nazionali.DATE) return
        if (dao.convocazioniData(season, Nazionali.chiave(round, 0)).isNotEmpty()) return
        for (partita in 0..1) giocaUnaDataNazionali(season, round, partita)
        rientroDallaSosta(season, round)
    }

    /** Gli effetti del rientro sui convocati della sosta; per la tua squadra un avviso con chi torna stanco, infortunato o migliorato. */
    private suspend fun rientroDallaSosta(season: String, round: Int) {
        val ids = (dao.convocazioniData(season, Nazionali.chiave(round, 0)) + dao.convocazioniData(season, Nazionali.chiave(round, 1)) +
            dao.convocazioniData(season, Nazionali.chiaveU21(round))).map { it.playerId }.toSet()
        if (ids.isEmpty()) return
        val club = dao.allTeams().associateBy { it.id }
        val rng = kotlin.random.Random(season.hashCode() * 31L + round)
        val mio = selectedTeam.value?.id
        val note = ArrayList<String>()
        val aggiornati = dao.allPlayers().filter { it.id in ids }.map { p ->
            val (q, nota) = Nazionali.rientro(p, Nazionali.lontano(p.nationality, club[p.teamId]?.nazione.orEmpty()), rng)
            if (p.teamId == mio && nota != null) note += nota
            q
        }
        dao.updatePlayers(aggiornati)
        val miei = aggiornati.count { it.teamId == mio }
        if (miei > 0) avviso("Fine della sosta per le nazionali: tornano $miei convocati." + if (note.isEmpty()) "" else " " + note.joinToString("; ") + ".")
    }

    /**
     * Amichevole durante la sosta (miglioria 18): la tua squadra gioca con chi non è convocato contro un club della
     * tua nazione di categoria simile. Una per sosta. Chi gioca perde un po' di condizione; il morale segue il risultato.
     */
    fun amichevoleSosta() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val s = _season.value
            val prossima = dao.matchesOnce(key(me), s).filter { !it.played && (it.homeTeamId == me.id || it.awayTeamId == me.id) }
                .minOfOrNull { it.round } ?: return@launch
            if (prossima !in Nazionali.DATE) { _notice.value = "Non c'è una sosta prima della prossima giornata."; return@launch }
            val chiave = "amich_sosta_${s}_$prossima"
            if (dao.stato(chiave) == "1") { _notice.value = "Hai già giocato l'amichevole di questa sosta."; return@launch }
            // Chi andrà in nazionale: i migliori 23 di ogni nazione
            val convocati = nazioniPool().values.flatMap { Nazionali.convoca(it) }.map { it.id }.toSet()
            val miei = Medical.available(dao.playersOnce(me.id)).filter { it.id !in convocati }
            if (miei.size < Nazionali.MIN_ROSA) { _notice.value = "Restano solo ${miei.size} giocatori: troppo pochi per un'amichevole."; return@launch }
            val forza = strengthOf()
            val mia = forza[me.id] ?: 0.0
            val avv = dao.allTeams().filter { it.id != me.id && it.nazione == me.nazione && !AllStar.isAllStar(it) }
                .sortedBy { Math.abs((forza[it.id] ?: 0.0) - mia * 0.9) }.take(5).randomOrNull() ?: return@launch
            val loro = Medical.available(dao.playersOnce(avv.id)).filter { it.id !in convocati }
            if (loro.size < Nazionali.MIN_ROSA) { _notice.value = "${avv.name} non ha abbastanza giocatori: riprova."; return@launch }
            val rng = kotlin.random.Random(s.hashCode() * 17L + prossima)
            val xiMio = miei.sortedByDescending { it.overall }.take(16); val xiLoro = loro.sortedByDescending { it.overall }.take(16)
            val r = Nazionali.gioca(me, xiMio, avv, xiLoro, rng)
            val diff = r.homeGoals - r.awayGoals
            val giocato = r.homePlayed.toSet()
            dao.updatePlayers(miei.filter { it.id in giocato }.map { p ->
                p.copy(condition = (p.condition - 5).coerceAtLeast(40), morale = (p.morale + diff.coerceIn(-1, 2)).coerceIn(0, 100))
            })
            dao.setStato(Stato(chiave, "1"))
            _notice.value = "Amichevole durante la sosta: ${me.name} ${r.homeGoals}-${r.awayGoals} ${avv.name}. " +
                (if (diff > 0) "Vittoria: il morale sale." else if (diff < 0) "Sconfitta: qualcuno è deluso." else "Pareggio.") +
                " Chi ha giocato è un po' più stanco."
        }
    }

    private suspend fun giocaUnaDataNazionali(season: String, round: Int, partita: Int) {
        val rng = kotlin.random.Random.Default
        val pool = nazioniPool().toMutableMap()
        val base = dao.allTeams().firstOrNull() ?: return
        // La nazionale allenata dall'utente usa la sua rosa e gioca sempre
        val mia = dao.stato("nazione_allenata").orEmpty()
        if (mia.isNotEmpty()) {
            val ids = dao.rosaNazionale().map { it.playerId }.toSet()
            val rosa = dao.allPlayers().filter { it.id in ids }
            if (Medical.available(rosa).size >= Nazionali.MIN_ROSA) pool[mia] = rosa else pool.remove(mia)
        }
        val ordine = (if (mia.isNotEmpty() && pool.containsKey(mia)) listOf(mia) else emptyList()) +
            (pool.keys - listOf(mia)).shuffled(rng)
        ordine.chunked(2).filter { it.size == 2 }.forEachIndexed { i, coppia ->
            val a = coppia[0]
            val b = coppia[1]
            val ca = Nazionali.convoca(pool.getValue(a))
            val cb = Nazionali.convoca(pool.getValue(b))
            val r = Nazionali.gioca(Nazionali.squadra(base, a, 2 * i), ca, Nazionali.squadra(base, b, 2 * i + 1), cb, rng)
            registraNazionale(season, "Amichevole internazionale", Nazionali.chiave(round, partita), a, b, ca, cb, r)
        }
    }

    /** Nazionali Under 21 (solo IA): giocatori con al massimo 21 anni, calendario proprio. */
    private suspend fun poolU21(): Map<String, List<Player>> =
        nazioniPool().mapNotNull { (n, ps) ->
            val g = Nazionali.eleggibiliU21(ps)
            if (Medical.available(g).size >= Nazionali.MIN_ROSA) Nazionali.nomeU21(n) to g else null
        }.toMap()

    private suspend fun giocaDataU21(season: String, round: Int) {
        if (round !in Nazionali.DATE_U21) return
        if (dao.convocazioniData(season, Nazionali.chiaveU21(round)).isNotEmpty()) return
        val rng = kotlin.random.Random.Default
        val pool = poolU21()
        val base = dao.allTeams().firstOrNull() ?: return
        pool.keys.shuffled(rng).chunked(2).filter { it.size == 2 }.forEachIndexed { i, coppia ->
            val ca = Nazionali.convoca(pool.getValue(coppia[0]))
            val cb = Nazionali.convoca(pool.getValue(coppia[1]))
            val r = Nazionali.gioca(Nazionali.squadra(base, coppia[0], 2 * i), ca, Nazionali.squadra(base, coppia[1], 2 * i + 1), cb, rng)
            registraNazionale(season, "Amichevole Under 21", Nazionali.chiaveU21(round), coppia[0], coppia[1], ca, cb, r)
        }
    }

    /** Eliminazione diretta: turni sorteggiati, il pareggio si decide a caso (come ai rigori). */
    /** Restituisce le nazionali uscite sotto le attese (ct esonerato): il posto in classifica di forza decide l'attesa. */
    private suspend fun eliminazione(
        season: String, nome: String, partecipanti: List<String>, pool: Map<String, List<Player>>,
        base: Team, rng: kotlin.random.Random
    ): List<String> {
        if (partecipanti.size < 2) return emptyList()
        val uscite = HashMap<String, Int>()   // nazione -> numero di squadre rimaste nel turno in cui è uscita
        var turno = partecipanti.shuffled(rng)
        while (turno.size > 1) {
            val etichetta = when (turno.size) { 32 -> "Sedicesimi"; 16 -> "Ottavi"; 8 -> "Quarti"; 4 -> "Semifinali"; 2 -> "Finale"; else -> "Turno" }
            val prossimo = ArrayList<String>()
            turno.chunked(2).filter { it.size == 2 }.forEachIndexed { i, coppia ->
                val a = coppia[0]
                val b = coppia[1]
                val ca = Nazionali.convoca(pool.getValue(a))
                val cb = Nazionali.convoca(pool.getValue(b))
                val r = Nazionali.gioca(Nazionali.squadra(base, a, 2 * i), ca, Nazionali.squadra(base, b, 2 * i + 1), cb, rng)
                registraNazionale(season, "$nome · $etichetta", 0, a, b, ca, cb, r)
                val vince = when {
                    r.homeGoals > r.awayGoals -> a
                    r.homeGoals < r.awayGoals -> b
                    else -> if (rng.nextBoolean()) a else b
                }
                prossimo += vince
                uscite[if (vince == a) b else a] = turno.size
            }
            turno = prossimo
        }
        dao.insertAlbo(listOf(AlboEntry(season = season, nazione = if (nome == "Mondiali") "Mondo" else "Europa",
            competizione = nome, vincitore = turno.first())))
        // Attese: le prime 4 per forza devono arrivare in semifinale, le 5-8 ai quarti (o oltre)
        return uscite.filter { (n, size) ->
            val posto = partecipanti.indexOf(n) + 1
            val attesa = when { posto <= 4 -> 4; posto <= 8 -> 8; posto <= 16 -> 16; else -> 32 }
            size > attesa
        }.keys.toList()
    }

    /** Mondiali (32 squadre), Europei e Under 21 (16 europee) a fine stagione, nelle stagioni giuste. */
    /** Restituisce le nazionali i cui ct sono stati esonerati per risultati sotto le attese. */
    private suspend fun tornei(season: String, annoInizio: Int): List<String> {
        val rng = kotlin.random.Random.Default
        val pool = nazioniPool()
        val base = dao.allTeams().firstOrNull() ?: return emptyList()
        val licenziati = ArrayList<String>()
        if (Nazionali.mondiale(annoInizio)) {
            val top = pool.keys.sortedByDescending { Nazionali.forza(pool.getValue(it)) }
                .let { it.take(Nazionali.partecipanti(it.size, Nazionali.SQUADRE_MONDIALI)) }
            licenziati += eliminazione(season, "Mondiali", top, pool, base, rng)
        }
        if (Nazionali.europei(annoInizio)) {
            val top = pool.keys.filter { it in Nazionali.EUROPA }
                .sortedByDescending { Nazionali.forza(pool.getValue(it)) }
                .let { it.take(Nazionali.partecipanti(it.size, Nazionali.SQUADRE_EUROPEI)) }
            licenziati += eliminazione(season, "Europei", top, pool, base, rng)
        }
        if (Nazionali.europeoU21(annoInizio)) {
            val pu = poolU21()
            val top = pu.keys.filter { Nazionali.senzaU21(it) in Nazionali.EUROPA }
                .sortedByDescending { Nazionali.forza(pu.getValue(it)) }
                .let { it.take(Nazionali.partecipanti(it.size, Nazionali.SQUADRE_EUROPEI)) }
            eliminazione(season, "Europeo Under 21", top, pu, base, rng)   // i ct delle U21 non vengono esonerati
        }
        return licenziati.distinct()
    }

    /**
     * Potenziale e carattere visti dal tuo staff: i tuoi li valuta l'allenatore in seconda, gli altri gli scout
     * (in base alle osservazioni). Senza valutazione il potenziale resta nascosto.
     */
    private suspend fun conStima(d: DettaglioGiocatore, p: Player): DettaglioGiocatore {
        val me = selectedTeam.value ?: return d
        val staff = dao.staffOnce(me.id)
        val rosa = dao.playersOnce(me.id)
        val ricca = me.budget >= 30_000_000L
        return if (p.teamId == me.id) {
            val vice = staff.firstOrNull { it.role == Staffing.ASSISTENTE }
            val st = if (vice == null) Conoscenza.Stima("Nessun allenatore in seconda", 0, null, Personalita.tipo(p).nome)
                else Conoscenza.stima(p, "All. in seconda ${vice.name}", Conoscenza.daStaff(vice.skill)).copy(carattere = Personalita.tipo(p).nome)
            val psi = staff.firstOrNull { it.role == Staffing.PSICOLOGO }
            val mente = Mente.decode(dao.stato(Mente.KEY))
            d.copy(stima = st, parereRosa = if (vice == null) "" else Conoscenza.ruoloInRosa(p, rosa, st.forbice), mio = true,
                mente = if (psi != null) Mente.valori(p, mente) else null,
                parerePsi = Psicologo.parere(p.name, Mente.valori(p, mente), Personalita.tipo(p), 100, psi?.skill),
                testFisio = Fisio.testo(dao.stato(Fisio.chiaveTest(p.id))),
                preferenze = Preferenze.testo(p, nomiClub(), nomiAllenatori(), rosa))
        } else {
            val obs = dao.report(me.id, p.id)?.observations ?: 0
            val c = Conoscenza.daScout(obs, me.scoutSkill)
            val st = Conoscenza.stima(p, if (obs == 0) "Mai osservato" else "Scout ($obs osservazioni)", c)
            val psi = staff.firstOrNull { it.role == Staffing.PSICOLOGO }
            d.copy(stima = st, affinita = if (c >= Conoscenza.MIN_CARATTERE) Conoscenza.affinita(p, rosa, ricca) else null,
                parerePsi = Psicologo.parere(p.name, Mente.valori(p, Mente.decode(dao.stato(Mente.KEY))), Personalita.tipo(p), c, psi?.skill))
        }
    }

    /** Club (senza All Star) e allenatori in carica, per le preferenze dei giocatori. */
    private suspend fun nomiClub(): List<String> = dao.allTeams().filter { !AllStar.isAllStar(it) }.map { it.name }
    private suspend fun nomiAllenatori(): List<String> = dao.allStaff().filter { it.role == Staffing.ALLENATORE && it.teamId > 0 }.map { it.name }

    /** Scheda completa di un giocatore: squadra, clausola, stagioni, nazionale e convocazioni. */
    /** Tutoraggio dalla scheda giocatore: assegna [tutorId] per [ruolo] (solo i tuoi). */
    fun assegnaTutor(p: Player, tutorId: Long, ruolo: String) { viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
        val fresco = dao.playerById(p.id) ?: return@launch
        val tutor = dao.playerById(tutorId) ?: return@launch
        if (fresco.teamId != tutor.teamId || fresco.teamId != selectedTeam.value?.id || !Tutoraggio.puoImparare(fresco)) return@launch
        dao.updatePlayer(Tutoraggio.assegna(fresco, tutor, ruolo))
        _notice.value = "${tutor.name} insegna ${TacticalRoles.label(ruolo)} a ${fresco.name}."
    } }
    fun togliTutor(p: Player) { viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
        val fresco = dao.playerById(p.id) ?: return@launch
        dao.updatePlayer(Tutoraggio.togli(fresco)); _notice.value = "Tutoraggio sospeso per ${fresco.name}."
    } }

    suspend fun dettaglioGiocatore(p: Player): DettaglioGiocatore {
        val fresco = dao.playerById(p.id) ?: p
        val squadra = if (fresco.teamId == Market.SVINCOLATO_ID) "Svincolato"
            else dao.allTeams().firstOrNull { it.id == fresco.teamId }?.name ?: "—"
        return DettaglioGiocatore(
            player = fresco,
            squadra = squadra,
            clausola = dao.clausoleOnce().firstOrNull { it.playerId == p.id },
            stagioni = dao.allStats().filter { it.playerId == p.id }.sortedByDescending { it.season },
            nazionaleStagioni = dao.allNazionaleStats().filter { it.playerId == p.id }.sortedByDescending { it.season },
            convocazioni = dao.convocazioniDi(p.id),
            squadreStagioni = dao.allTeams().associate { it.id to it.name },
            votiStagioni = dao.stato("voti").orEmpty().split(";").mapNotNull { e ->
                val x = e.split(":"); if (x.size == 4 && x[1] == p.id.toString()) x[0] to ((x[2].toDoubleOrNull() ?: 0.0) / 10.0 / (x[3].toDoubleOrNull() ?: 1.0).coerceAtLeast(1.0)) else null
            }.toMap(),
            infortuni = StoricoInfortuni.decode(dao.stato(StoricoInfortuni.KEY)).filter { it.playerId == p.id }.map { it.stagione to it.turni },
            minutiPct = if (fresco.teamId == selectedTeam.value?.id) Minutaggio.percentuale(Minutaggio.decode(dao.stato(Minutaggio.KEY))[p.id] ?: 0, dao.statoInt(Minutaggio.KEY_PARTITE)) else null,
            storico = dao.storicoDi(p.id),
            forma = dao.stato(Forma.key(p.id)).orEmpty().split(",").mapNotNull { it.toIntOrNull()?.let { v -> v / 10.0 } }
        ).let { d ->
            val rosa = if (fresco.teamId == selectedTeam.value?.id) dao.playersOnce(fresco.teamId) else emptyList()
            conStima(d.copy(tutorTesto = Tutoraggio.testo(fresco, rosa.associateBy { it.id }),
                tutorOpzioni = Tutoraggio.opzioni(fresco, rosa).map { Triple(it.tutor.id, it.ruolo, "${it.tutor.name} · ${TacticalRoles.label(it.ruolo)} ${it.aff}%") }), fresco)
        }
    }

    /** Storico infortuni della tua squadra (per la scheda giocatore). */
    private suspend fun registraInfortuni(teamId: Long, before: List<Player>, after: List<Player>) {
        if (teamId != selectedTeam.value?.id) return
        val n = StoricoInfortuni.nuovi(before, after, _season.value)
        if (n.isNotEmpty()) dao.setStato(Stato(StoricoInfortuni.KEY, StoricoInfortuni.encode(StoricoInfortuni.decode(dao.stato(StoricoInfortuni.KEY)) + n)))
    }

    /** Premio partita promesso: il morale sale solo per questa gara. */
    private suspend fun conPremio(ps: List<Player>): List<Player> =
        if (dao.stato(PremioPartita.KEY) == "1") ps.map { it.copy(morale = (it.morale + PremioPartita.MORALE).coerceAtMost(100)) } else ps

    fun promettiPremio(si: Boolean) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            dao.setStato(Stato(PremioPartita.KEY, if (si) "1" else ""))
            _premio.value = si
            if (si) _notice.value = "Premio partita promesso: ${money(PremioPartita.costo(players.value.sumOf { it.salary }))} se vincete la prossima."
        }
    }
    private val _premio = MutableStateFlow(false)
    val premioPromesso: StateFlow<Boolean> = _premio

    /** Dopo una gara: accumula il rimborso per gli infortuni nuovi della tua squadra (pagato a fine stagione). */
    private fun accrueInsurance(teamId: Long, before: List<Player>, after: List<Player>) {
        val lvl = _insurance.value
        if (lvl == Insurance.NONE || teamId != selectedTeam.value?.id) return
        val prev = before.associateBy { it.id }
        val me = selectedTeam.value
        val turni = Insurance.turni(teams.value.count { me != null && it.nazione == me.nazione && it.campionato == me.campionato })
        val add = after.sumOf { a ->
            val b = prev[a.id]
            if (b != null && b.injuredRounds == 0 && a.injuredRounds > 0) Insurance.refund(a.salary, Infortuni.settimane(a.injuredRounds), lvl, turni) else 0L
        }
        if (add > 0) prefs.edit().putLong("ins_pending", prefs.getLong("ins_pending", 0L) + add).apply()
    }

    /** Sceglie lo sponsor della tua squadra: l'incasso arriva a fine stagione. */
    fun setSponsor(name: String) {
        viewModelScope.launch(gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            dao.updateTeam(me.copy(sponsor = name))
            _notice.value = "Sponsor: $name (${money(Sponsorship.annual(name))} l'anno)."
        }
    }

    /** Amplia lo stadio della tua squadra di un blocco di posti, pagato dal budget. */
    fun expandStadium() {
        viewModelScope.launch(gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            if (!Stadium.canExpand(me.stadiumCapacity)) {
                _notice.value = "Stadio al massimo (${Stadium.MAX_CAPACITY} posti)."
                return@launch
            }
            if (Stadium.blockCost > me.budget) {
                _notice.value = "Budget insufficiente (servono ${money(Stadium.blockCost)})."
                return@launch
            }
            dao.updateTeam(me.copy(stadiumCapacity = me.stadiumCapacity + Stadium.STEP, budget = me.budget - Stadium.blockCost))
            registra(me.id, "Ampliamento stadio (+${Stadium.STEP} posti)", -Stadium.blockCost, me.budget - Stadium.blockCost)
            _notice.value = "Stadio ampliato a ${me.stadiumCapacity + Stadium.STEP} posti."
        }
    }

    fun discard(y: Youth) { viewModelScope.launch(gestoreErrori) { dao.deleteYouth(y) } }

    // ---- Scuole calcio affiliate (lavoro 74): segnalano bambini da seguire al massimo 5 anni ----
    private val _scuole = MutableStateFlow<ScuoleCalcio.Stato?>(null)
    val scuole: StateFlow<ScuoleCalcio.Stato?> = _scuole
    private val _catalogoScuole = MutableStateFlow<List<ScuoleCalcio.Scuola>>(emptyList())
    private val _limiteScuole = MutableStateFlow(ScuoleCalcio.MIN_AFFILIATE)
    /** Quante scuole puoi affiliare ora (dipende dalla reputazione). */
    val limiteScuole: StateFlow<Int> = _limiteScuole
    val catalogoScuole: StateFlow<List<ScuoleCalcio.Scuola>> = _catalogoScuole

    private suspend fun leggiScuole(me: Team): ScuoleCalcio.Stato {
        _catalogoScuole.value = ScuoleCalcio.catalogo(me.id, Scouting.scala(dao.playersOnce(me.id)))
        _limiteScuole.value = ScuoleCalcio.limite(dao.statoInt(StatoKeys.REPUTAZIONE))
        return ScuoleCalcio.decode(dao.stato(ScuoleCalcio.CHIAVE), me.id).also { _scuole.value = it }
    }

    private suspend fun scriviScuole(st: ScuoleCalcio.Stato) {
        dao.setStato(Stato(ScuoleCalcio.CHIAVE, ScuoleCalcio.encode(st)))
        _scuole.value = st
    }

    private suspend fun bonusVivaioAttuale() = Strutture.bonusVivaio(dao.statoInt(Strutture.VIVAIO)) +
        Migliorie.effetti(Migliorie.decodeFatte(dao.stato("migliorie_fatte"))).vivaio

    fun caricaScuole() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) { leggiScuole(selectedTeam.value ?: return@launch) }
    }

    /** Affiliazione: paga la quota dell'anno e la scuola segnala subito i suoi bambini. */
    fun affiliaScuola(idScuola: Int) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = dao.team(selectedTeam.value?.id ?: return@launch)
            val st = leggiScuole(me)
            val s = _catalogoScuole.value.firstOrNull { it.id == idScuola } ?: return@launch
            if (idScuola in st.affiliate) return@launch
            val limite = ScuoleCalcio.limite(dao.statoInt(StatoKeys.REPUTAZIONE))
            if (st.affiliate.size >= limite) {
                _notice.value = "Con la tua reputazione puoi avere al massimo $limite scuole affiliate (fino a ${ScuoleCalcio.MAX_AFFILIATE}): disdici una scuola o fai crescere la reputazione."; return@launch
            }
            if (s.costo > me.budget) { _notice.value = "Budget insufficiente (servono ${money(s.costo)})."; return@launch }
            val nuovi = ScuoleCalcio.segnala(s, me.nazione.ifEmpty { "Italia" }, st.prossimoId, kotlin.random.Random.Default, bonusVivaioAttuale())
            scriviScuole(st.copy(affiliate = st.affiliate + idScuola, bambini = st.bambini + nuovi, prossimoId = st.prossimoId + nuovi.size))
            dao.updateTeam(me.copy(budget = me.budget - s.costo))
            registra(me.id, "Affiliazione ${s.nome}", -s.costo, me.budget - s.costo)
            _notice.value = "${s.nome} è affiliata (${money(s.costo)} all'anno). Ha segnalato ${nuovi.size} bambini: valutali nella scheda Scuole."
        }
    }

    /** Disdetta: la scuola non segnala più nessuno; i suoi bambini restano seguiti fino alla scadenza. */
    fun disdiciScuola(idScuola: Int) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val st = leggiScuole(me)
            scriviScuole(st.copy(affiliate = st.affiliate - idScuola))
            _notice.value = "Affiliazione disdetta: dalla prossima stagione la scuola non segnala più bambini (la quota pagata non si rimborsa)."
        }
    }

    /** L'allenatore delle giovanili valuta il bambino (una volta a stagione): la stima del potenziale si stringe. */
    fun valutaBambino(id: Long) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = dao.team(selectedTeam.value?.id ?: return@launch)
            val st = leggiScuole(me)
            val b0 = st.bambini.firstOrNull { it.id == id } ?: return@launch
            val s = _season.value
            val b = if (b0.valutatoIn == s) b0 else b0.copy(valutazioni = b0.valutazioni + 1, valutatoIn = s)
            if (b != b0) scriviScuole(st.copy(bambini = st.bambini.map { if (it.id == id) b else it }))
            val y = ScuoleCalcio.comeYouth(b, me.id, s)
            val stima = Conoscenza.stimaGiovane(y, "All. giovanili", ScuoleCalcio.conoscenza(b, me.youthCoachSkill))
            val potMedio = stima.forbice?.let { (it.first + it.last) / 2 }
            val scuola = _catalogoScuole.value.firstOrNull { it.id == b.scuola }?.nome ?: "Scuola calcio"
            val anniRestanti = ScuoleCalcio.MAX_ANNI - b.anni
            _scheda.value = Giovanili.Scheda(
                "${b.nome} · ${b.eta} anni · ${b.ruolo}",
                listOf(
                    "Scuola: $scuola",
                    "Livello: ${Youths.judge(b.livello)} (${b.livello})",
                    "Potenziale secondo l'allenatore: ${stima.testo} · conoscenza ${stima.conoscenza}%",
                    "Seguito da ${b.anni} stagion${if (b.anni == 1) "e" else "i"} su ${ScuoleCalcio.MAX_ANNI}" +
                        if (anniRestanti <= 0) " · ULTIMO ANNO" else "",
                    if (ScuoleCalcio.puoEntrareNelVivaio(b)) "Ha l'età per entrare nel vivaio."
                        else "Potrà entrare nel vivaio a ${Giovanili.ETA_MIN} anni.",
                    if (b0.valutatoIn == s) "Già valutato in questa stagione: la stima non cambia." else "Nuova valutazione fatta."
                ),
                ScuoleCalcio.consiglio(b, potMedio)
            )
        }
    }

    fun promuoviBambino(id: Long) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val st = leggiScuole(me)
            val b = st.bambini.firstOrNull { it.id == id } ?: return@launch
            if (!ScuoleCalcio.puoEntrareNelVivaio(b)) {
                _notice.value = "${b.nome} ha ${b.eta} anni: nel vivaio si entra da ${Giovanili.ETA_MIN} anni."; return@launch
            }
            if (dao.youthsOnce(me.id).size >= ScoutingGiovani.MAX_MIO_VIVAIO) {
                _notice.value = "Il tuo vivaio è pieno (massimo ${ScoutingGiovani.MAX_MIO_VIVAIO} ragazzi)."; return@launch
            }
            dao.insertYouths(listOf(ScuoleCalcio.inVivaio(b, me.id, _season.value)))
            scriviScuole(st.copy(bambini = st.bambini.filter { it.id != id }))
            _notice.value = "${b.nome} entra nel tuo vivaio."
        }
    }

    fun mandaViaBambino(id: Long) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val st = leggiScuole(me)
            val b = st.bambini.firstOrNull { it.id == id } ?: return@launch
            scriviScuole(st.copy(bambini = st.bambini.filter { it.id != id }))
            _notice.value = "${b.nome} non è più seguito dal club."
        }
    }

    /** Fine stagione delle scuole (chiamata da cresciGiovani, non da closeSeason). */
    private suspend fun scuoleFineStagione(me: Team): String {
        val st = leggiScuole(me)
        if (st.affiliate.isEmpty() && st.bambini.isEmpty()) return ""
        val fresco = dao.team(me.id)
        val f = ScuoleCalcio.fineStagione(st, _catalogoScuole.value, fresco.budget,
            me.nazione.ifEmpty { "Italia" }, kotlin.random.Random.Default, bonusVivaioAttuale())
        scriviScuole(f.stato)
        if (f.costo > 0) {
            dao.updateTeam(fresco.copy(budget = fresco.budget - f.costo))
            registra(me.id, "Quote scuole calcio affiliate", -f.costo, fresco.budget - f.costo)
        }
        return " Scuole calcio: ${f.nuovi} bambini nuovi segnalati" +
            (if (f.costo > 0) " (quote ${money(f.costo)})" else "") +
            (if (f.via.isNotEmpty()) "; dopo ${ScuoleCalcio.MAX_ANNI} anni lasciano: ${f.via.joinToString()}" else "") +
            (if (f.disdette.isNotEmpty()) "; budget insufficiente, disdette: ${f.disdette.joinToString()}" else "") + "."
    }

    fun sendScout(nazione: String, campionato: String) {
        viewModelScope.launch(gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val cost = Scouting.cost(me.scoutSkill, Scouting.scala(dao.playersOnce(me.id)))
            if (cost > me.budget) {
                _notice.value = "Budget insufficiente (servono ${money(cost)})."
                return@launch
            }
            val picks = dao.leaguePlayers(nazione, campionato, me.id).shuffled().take(6)
            if (picks.isEmpty()) {
                _notice.value = "Nessun giocatore da osservare in questo campionato."
                return@launch
            }
            dao.upsertReports(picks.map {
                ScoutReport(me.id, it.id, (dao.report(me.id, it.id)?.observations ?: 0) + 1)
            })
            dao.updateTeam(me.copy(budget = me.budget - cost))
            registra(me.id, "Scouting (${picks.size} giocatori)", -cost, me.budget - cost)
            _notice.value = "Lo scout ha osservato ${picks.size} giocatori (${money(cost)})."
        }
    }

    /** Missione negli altri vivai di un campionato: osserva 2 ragazzi in ciascuno di 4 club. */
    fun sendScoutGiovani(nazione: String, campionato: String) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val cost = Scouting.cost(me.scoutSkill, Scouting.scala(dao.playersOnce(me.id)))
            if (cost > me.budget) { _notice.value = "Budget insufficiente (servono ${money(cost)})."; return@launch }
            val rng = kotlin.random.Random.Default
            val club = dao.clubsOfLeague(nazione, campionato, me.id)
            if (club.isEmpty()) { _notice.value = "Nessun vivaio da osservare in questo campionato."; return@launch }
            val s = _season.value
            val vivai = HashMap<Long, List<Youth>>()
            club.shuffled(rng).take(ScoutingGiovani.CLUB_PER_MISSIONE + 2).forEach { c ->
                var l = dao.youthsOnce(c.id)
                if (l.size < ScoutingGiovani.MIN_VIVAIO_AI) {
                    dao.insertYouths(if (l.isEmpty()) Giovanili.iniziale(c, s, rng) else Giovanili.nuovaLeva(c, s, rng))
                    l = dao.youthsOnce(c.id)
                }
                vivai[c.id] = l
            }
            val picks = ScoutingGiovani.scegli(vivai, rng)
            if (picks.isEmpty()) { _notice.value = "Gli scout non hanno trovato nessuno."; return@launch }
            dao.upsertReports(picks.map {
                ScoutReport(me.id, ScoutingGiovani.chiave(it), (dao.report(me.id, ScoutingGiovani.chiave(it))?.observations ?: 0) + 1)
            })
            dao.updateTeam(me.copy(budget = me.budget - cost))
            registra(me.id, "Scouting vivai (${picks.size} ragazzi)", -cost, me.budget - cost)
            _notice.value = "Lo scout ha visto ${picks.size} ragazzi nei vivai di $campionato (${money(cost)})."
        }
    }

    /**
     * Missione mirata nel vivaio di un solo club (metà prezzo): lo scout osserva i 3 ragazzi più interessanti
     * e manda il rapporto nella posta, con le stime già dentro il messaggio (come in FM27).
     */
    // ---- Editor globale: società, staff e giocatori di qualsiasi squadra ----
    data class SquadraEd(val players: List<Player> = emptyList(), val staff: List<Staff> = emptyList())
    private val edTeam = MutableStateFlow<Long?>(null)
    fun apriSquadraEd(teamId: Long?) { edTeam.value = teamId }
    val squadraEd: StateFlow<SquadraEd> = edTeam.flatMapLatest { id ->
        if (id == null) flowOf(SquadraEd())
        else combine(dao.playersDiSquadra(id), dao.staffOf(id)) { p, s -> SquadraEd(p.sortedBy { it.name }, s) }
    }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SquadraEd())

    fun salvaStaffEd(s: Staff) { viewModelScope.launch(Dispatchers.IO + gestoreErrori) { dao.updateStaffs(listOf(s)) } }
    fun eliminaStaffEd(s: Staff) { viewModelScope.launch(Dispatchers.IO + gestoreErrori) { dao.deleteStaffs(listOf(s)) } }

    /** Ruoli extra illimitati (v25: colonna ruoliExtra del giocatore); il motore partita li userà quando saranno collegati. */
    suspend fun ruoliExtraDi(id: Long): List<Pair<String, Int>> = RuoliExtra.decode(dao.playerById(id)?.ruoliExtra).map { it.key to it.value }

    // ---- Psicologo e mentalità ----
    val menteDelta: StateFlow<Map<Long, IntArray>> = osserva("stato") { Mente.decode(dao.stato(Mente.KEY)) }
        .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    /** Editor: fissa i valori mentali assoluti di un giocatore. */
    fun salvaMente(p: Player, assoluti: IntArray) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val m = Mente.decode(dao.stato(Mente.KEY)) + (p.id to Mente.deltaPer(p, assoluti))
            dao.setStato(Stato(Mente.KEY, Mente.encode(m)))
        }
    }

    data class PsiStato(
        val nome: String? = null, val skill: Int = 0,
        val problemi: List<Psicologo.Problema> = emptyList(), val nascosti: Int = 0,
        val mente: Map<Long, IntArray> = emptyMap(), val clima: Int = 60, val affiatamento: Int = 50,
        val attesa: Map<String, Int> = emptyMap(),   // chiave -> giorni che mancano al prossimo intervento
        val report: String = ""
    )
    private val _psi = MutableStateFlow(PsiStato())
    val psi: StateFlow<PsiStato> = _psi

    private suspend fun oggiEpoch(): Long = calcolaGiorno()?.oggi?.toEpochDay() ?: java.time.LocalDate.now().toEpochDay()

    fun caricaPsi() { viewModelScope.launch(Dispatchers.IO + gestoreErrori) { _psi.value = statoPsi() } }

    private suspend fun statoPsi(): PsiStato {
        val me = selectedTeam.value ?: return PsiStato()
        val psi = dao.staffOnce(me.id).firstOrNull { it.role == Staffing.PSICOLOGO }
        val rosa = dao.playersOnce(me.id)
        val mente = Mente.decode(dao.stato(Mente.KEY))
        val clima = dao.statoInt(StatoKeys.CLIMA)
        val tutti = Psicologo.problemi(rosa, mente, clima)
        val visti = if (psi == null) emptyList() else tutti.take(Psicologo.visibili(psi.skill))
        val oggi = oggiEpoch()
        val cd = Psicologo.decodeCd(dao.stato(Psicologo.KEY_CD))
        val attesa = cd.mapValues { (k, g) -> ((if (k.startsWith("lav_")) Psicologo.ATTESA_LAVORO else Psicologo.ATTESA_SEDUTA) - (oggi - g)).toInt() }
            .filterValues { it > 0 }
        return PsiStato(psi?.name, psi?.skill ?: 0, visti, tutti.size - visti.size, mente, clima,
            Mente.affiatamento(rosa, mente, clima), attesa, dao.stato(Psicologo.KEY_REPORT).orEmpty().split("§").lastOrNull().orEmpty())
    }

    private suspend fun pagaPsi(me: Team, cost: Long, cosa: String): Boolean {
        val t = dao.team(me.id)
        if (cost > t.budget) { _notice.value = "Budget insufficiente (servono ${money(cost)})."; return false }
        dao.updateTeam(t.copy(budget = t.budget - cost))
        registra(t.id, cosa, -cost, t.budget - cost)
        return true
    }

    private suspend fun segnaCd(chiave: String) {
        val cd = Psicologo.decodeCd(dao.stato(Psicologo.KEY_CD)).filterValues { oggiEpoch() - it < 30 } + (chiave to oggiEpoch())
        dao.setStato(Stato(Psicologo.KEY_CD, Psicologo.encodeCd(cd)))
    }

    /** Seduta su un problema rilevato dallo psicologo. */
    fun psiSeduta(chiave: String) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val st = statoPsi()
            val psi = st.nome ?: return@launch
            val pb = st.problemi.firstOrNull { it.chiave == chiave } ?: return@launch
            if ((st.attesa[chiave] ?: 0) > 0) return@launch
            if (!pagaPsi(me, Psicologo.costoSeduta(st.skill, pb.tipo), "Psicologo: ${pb.tipo.azione.lowercase()}")) return@launch
            val rosa = dao.playersOnce(me.id)
            val es = Psicologo.seduta(pb, rosa, st.skill, kotlin.random.Random.Default)
            var mente = st.mente
            es.mente.forEach { (id, a, q) -> rosa.firstOrNull { it.id == id }?.let { mente = Mente.aggiungi(mente, it, a, q) } }
            dao.setStato(Stato(Mente.KEY, Mente.encode(mente)))
            dao.updatePlayers(rosa.filter { it.id in es.morale }.map { it.copy(morale = (it.morale + es.morale.getValue(it.id)).coerceIn(0, 100)) })
            if (es.clima != 0) dao.setStatoInt(StatoKeys.CLIMA, (st.clima + es.clima).coerceIn(0, 100))
            dao.setStatoInt("psi_interventi", dao.statoInt("psi_interventi") + 1)
            segnaCd(chiave)
            _notice.value = "🧠 $psi: ${es.testo}"
            _psi.value = statoPsi()
        }
    }

    /** Lavoro individuale su un valore mentale di un tuo giocatore. */
    fun psiLavoro(p: Player, a: Mente.Attr) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val st = statoPsi()
            val psi = st.nome ?: return@launch
            if ((st.attesa["lav_${p.id}"] ?: 0) > 0) return@launch
            if (!pagaPsi(me, Psicologo.costoLavoro(st.skill), "Psicologo: lavoro su ${a.nome.lowercase()} di ${p.name}")) return@launch
            val q = Psicologo.lavoro(Mente.valori(p, st.mente), a, st.skill, kotlin.random.Random.Default)
            if (q > 0) dao.setStato(Stato(Mente.KEY, Mente.encode(Mente.aggiungi(st.mente, p, a, q))))
            dao.setStatoInt("psi_interventi", dao.statoInt("psi_interventi") + 1)
            segnaCd("lav_${p.id}")
            _notice.value = if (q > 0) "🧠 $psi: ${p.name} migliora la ${a.nome.lowercase()} (+$q)." else "🧠 $psi: ${p.name} non risponde al lavoro, per ora."
            _psi.value = statoPsi()
        }
    }

    private suspend fun scriviReportPsi(periodo: String): String? {
        val me = selectedTeam.value ?: return null
        val st = statoPsi()
        val nome = st.nome ?: return null
        val rep = Psicologo.report(nome, periodo, dao.playersOnce(me.id), st.mente, st.clima, st.problemi, dao.statoInt("psi_interventi"))
        dao.setStato(Stato(Psicologo.KEY_REPORT, PreparatoreCapo.aggiungi(dao.stato(Psicologo.KEY_REPORT), rep)))
        salvaPosta(listOf(Posta.Messaggio(oggiEpoch(), Posta.Cat.STAFF, rep.lineSequence().take(2).joinToString(" · ") + " (apri lo Psicologo)", "PSICOLOGO")))
        return rep
    }

    /** Report su richiesta. */
    fun psiReport() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            if (selectedTeam.value == null) return@launch
            if (scriviReportPsi("su richiesta") == null) { _notice.value = "Nessuno psicologo nello staff."; return@launch }
            _notice.value = "🧠 Report dello psicologo pronto (anche nella posta)."
            _psi.value = statoPsi()
        }
    }

    /** A inizio mese: lo psicologo lavora da solo su un giocatore, il clima si muove con l'affiatamento, poi il report. */
    private suspend fun psicologoMensile(mesePrec: String) {
        val me = selectedTeam.value ?: return
        val psi = dao.staffOnce(me.id).firstOrNull { it.role == Staffing.PSICOLOGO }
        val rosa = dao.playersOnce(me.id)
        var mente = Mente.decode(dao.stato(Mente.KEY))
        val clima = dao.statoInt(StatoKeys.CLIMA)
        val aff = Mente.affiatamento(rosa, mente, clima)
        dao.setStatoInt(StatoKeys.CLIMA, (clima + (aff - 55) / 10).coerceIn(0, 100))
        if (psi == null) return
        val rng = kotlin.random.Random.Default
        // il più fragile riceve un aiuto spontaneo sul suo punto debole
        rosa.minByOrNull { Mente.valori(it, mente).min() }?.let { p ->
            val v = Mente.valori(p, mente)
            val a = Mente.Attr.values().minByOrNull { v[it.ordinal] }!!
            val q = Psicologo.lavoro(v, a, psi.skill, rng)
            if (q > 0) mente = Mente.aggiungi(mente, p, a, q)
        }
        dao.setStato(Stato(Mente.KEY, Mente.encode(mente)))
        scriviReportPsi(mesePrec)
        dao.setStatoInt("psi_interventi", 0)
    }


    // ======================= Diritti TV e streaming =======================
    data class TvUi(val offerte: List<DirittiTv.Offerta> = emptyList(), val contratti: List<DirittiTv.Contratto> = emptyList(), val mesi: Int = 10)
    private val _tv = MutableStateFlow(TvUi())
    val tv: StateFlow<TvUi> = _tv

    /** Quota TV intera che la tua squadra prenderebbe a fine stagione; [frac] 1 = prima, 0 = ultima. */
    private suspend fun quotaTvMia(t: Team, frac: Double): Long {
        val chiavi = dao.allTeams().filter { it.nazione == t.nazione && !AllStar.isAllStar(it) }.groupBy { it.nazione to it.campionato }
        val catena = Divisioni.catena(chiavi.keys) { k -> chiavi.getValue(k).minOf { it.id } }
        val tier = Divisioni.livello(t.nazione to t.campionato, catena)
        return (Economia.diritti(tier, t.nazione) * Economia.quotaTv(frac)).toLong()
    }

    private suspend fun meseGioco(): Int = (calcolaGiorno()?.oggi ?: java.time.LocalDate.now()).monthValue

    /** Contratti della stagione in corso, orario per il calendario; se serve chiude la stagione vecchia e porta offerte nuove. */
    private suspend fun aggiornaTv() {
        val t0 = selectedTeam.value ?: return
        val t = dao.team(t0.id)
        val s = _season.value
        chiudiTv(t)
        val contratti = DirittiTv.decodeContratti(dao.stato(DirittiTv.KEY_CONTRATTI)).filter { it.stagione == s }
        DirittiTv.orario = contratti.firstOrNull { it.tipo == DirittiTv.Tipo.TV }?.orario ?: DirittiTv.Orario.NESSUNO
        val mesi = DirittiTv.mesiRimasti(meseGioco())
        var offerte = DirittiTv.decodeOfferte(dao.stato(DirittiTv.KEY_OFFERTE), s)
        if (offerte == null) {
            val lega = dao.teamsOfLeague(t.nazione, t.campionato)
            val forze = lega.map { x -> dao.playersOnce(x.id).map { it.overall }.sortedDescending().take(11).average().let { if (it.isNaN()) 40.0 else it } to x.id }
            val frac = Economia.forzaRelativa(forze.firstOrNull { it.second == t.id }?.first ?: 55.0, forze.map { it.first })
            offerte = DirittiTv.offerte(quotaTvMia(t, frac), mesi, kotlin.random.Random.Default)
            dao.setStato(Stato(DirittiTv.KEY_OFFERTE, DirittiTv.encodeOfferte(s, offerte)))
            salvaPosta(listOf(Posta.Messaggio(oggiEpoch(), Posta.Cat.STAFF, "Sono arrivate le offerte di TV e streaming: scegli tu.", "COMMERCIALE")))
        }
        _tv.value = TvUi(offerte, contratti, mesi)
    }

    fun caricaTv() { viewModelScope.launch(Dispatchers.IO + gestoreErrori) { aggiornaTv() } }

    private suspend fun pagaTv(teamId: Long, importo: Long, label: String) {
        if (importo == 0L) return
        val t = dao.team(teamId)
        dao.updateTeam(t.copy(budget = t.budget + importo))
        registra(teamId, label, importo, t.budget + importo)
    }

    /** Ogni mese di campionato: la rata di ogni contratto. */
    private suspend fun tvMensile(mesePrec: String) {
        val t = selectedTeam.value ?: return
        val mese = mesePrec.substringAfter("-").toIntOrNull() ?: return
        if (mese in 6..7) return
        val s = _season.value
        val nuovi = DirittiTv.decodeContratti(dao.stato(DirittiTv.KEY_CONTRATTI)).map { c ->
            val rata = if (c.stagione == s) minOf(c.rata, c.residuo) else 0L
            if (rata > 0) pagaTv(t.id, rata, "${c.tipo.nome}: ${c.nome}")
            c.copy(pagato = c.pagato + rata)
        }
        dao.setStato(Stato(DirittiTv.KEY_CONTRATTI, DirittiTv.encodeContratti(nuovi)))
    }

    /** Stagione finita: saldo dei contratti e via la quota TV che closeSeason ha già accreditato. */
    private suspend fun chiudiTv(t: Team) {
        val contratti = DirittiTv.decodeContratti(dao.stato(DirittiTv.KEY_CONTRATTI))
        val vecchi = contratti.filter { it.stagione != _season.value }
        if (vecchi.isEmpty()) return
        val salvata = dao.stato(DirittiTv.KEY_CHIUSURA).orEmpty().split("|")
        if (salvata.size < 2 || vecchi.none { it.stagione == salvata[0] }) return
        dao.setStato(Stato(DirittiTv.KEY_CONTRATTI, DirittiTv.encodeContratti(contratti - vecchi.toSet())))
        vecchi.forEach { pagaTv(t.id, it.residuo, "${it.tipo.nome}: saldo ${it.nome}") }
        pagaTv(t.id, -DirittiTv.daTogliere(salvata[1].toLongOrNull() ?: 0L, vecchi), "Diritti TV già venduti con i tuoi contratti")
    }

    /** Prima di closeSeason: ricorda quale quota TV ti verrà accreditata (dalla classifica finale). */
    private suspend fun preparaChiusuraTv() {
        val t = selectedTeam.value ?: return
        val s = _season.value
        val cl = standings(dao.teamsOfLeague(t.nazione, t.campionato),
            dao.matchesOnce(key(t), s).filter { !Cup.isCup(it.round) })
        val pos = cl.indexOfFirst { it.team.id == t.id }
        if (pos < 0) return
        val frac = (cl.size - 1 - pos).toDouble() / (cl.size - 1).coerceAtLeast(1)
        dao.setStato(Stato(DirittiTv.KEY_CHIUSURA, "$s|${quotaTvMia(dao.team(t.id), frac)}"))
    }

    fun firmaTv(nome: String) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val t = selectedTeam.value ?: return@launch
            val s = _season.value
            val offerte = DirittiTv.decodeOfferte(dao.stato(DirittiTv.KEY_OFFERTE), s) ?: return@launch
            val o = offerte.firstOrNull { it.nome == nome } ?: return@launch
            val contratti = DirittiTv.decodeContratti(dao.stato(DirittiTv.KEY_CONTRATTI))
            if (contratti.any { it.stagione == s && it.tipo == o.tipo }) return@launch
            val mesi = DirittiTv.mesiRimasti(meseGioco())
            // l'offerta era calcolata sui mesi di allora: se sono passati, si riduce in proporzione
            val mesiOfferta = _tv.value.mesi.coerceAtLeast(mesi)
            val totale = o.totale * mesi / mesiOfferta
            dao.setStato(Stato(DirittiTv.KEY_CONTRATTI, DirittiTv.encodeContratti(contratti + DirittiTv.Contratto(s, o.tipo, o.nome, totale, o.orario, mesi))))
            dao.setStato(Stato(DirittiTv.KEY_OFFERTE, DirittiTv.encodeOfferte(s, offerte.filter { it.tipo != o.tipo })))
            dao.setStatoInt(StatoKeys.TIFOSI, (dao.statoInt(StatoKeys.TIFOSI) + o.tifosi).coerceIn(0, 100))
            val pop = dao.stato(IdeeStaff.KEY_POP)?.toIntOrNull() ?: IdeeStaff.POP_BASE
            dao.setStato(Stato(IdeeStaff.KEY_POP, (pop + o.pop).coerceIn(0, 100).toString()))
            _notice.value = "Firmato con ${o.nome}: ${money(totale)} a ${t.name}, pagati mese per mese."
            aggiornaTv()
        }
    }

    fun trattaTv(nome: String) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val s = _season.value
            val offerte = DirittiTv.decodeOfferte(dao.stato(DirittiTv.KEY_OFFERTE), s) ?: return@launch
            val o = offerte.firstOrNull { it.nome == nome && !it.trattata } ?: return@launch
            val n = DirittiTv.tratta(o, kotlin.random.Random.Default)
            dao.setStato(Stato(DirittiTv.KEY_OFFERTE, DirittiTv.encodeOfferte(s, offerte.mapNotNull { if (it.nome == nome) n else it })))
            _notice.value = if (n == null) "${o.nome} ritira l'offerta." else "${o.nome} alza l'offerta a ${money(n.totale)}."
            aggiornaTv()
        }
    }

    // ======================= Lavoro 108: le 100 idee di giardiniere, fisioterapisti e marketing =======================
    data class IniziativeUi(
        val stato: IdeeStaff.Stato = IdeeStaff.Stato(), val stagione: String = "", val skill: Map<IdeeStaff.Ruolo, Int> = emptyMap(),
        val scala: Double = 1.0, val pop: Int = IdeeStaff.POP_BASE, val prato: Int = 80, val tifosi: Int = 60, val mese: Int = 1,
        val report: String = "", val mod: IdeeStaff.Mod = IdeeStaff.Mod(), val costiMese: Long = 0, val budget: Long = 0,
        val citta: String = "", val altre: List<String> = emptyList(), val teamId: Long = 0,
        val storico: Map<Long, Pair<Int, Int>> = emptyMap(), val zoneInfortuni: Map<String, Int> = emptyMap(), val schede: Map<String, List<String>> = emptyMap()
    ) {
        fun presente(r: IdeeStaff.Ruolo) = (skill[r] ?: -1) >= 0
    }
    private val _iniziative = MutableStateFlow(IniziativeUi())
    val iniziative: StateFlow<IniziativeUi> = _iniziative

    private suspend fun statoIniziative() = IdeeStaff.Stato(
        IdeeStaff.decodeSet(dao.stato(IdeeStaff.KEY_SERVIZI)), IdeeStaff.decodeSet(dao.stato(IdeeStaff.KEY_STRUTTURE)),
        IdeeStaff.decodeMap(dao.stato(IdeeStaff.KEY_SCELTE)).mapValues { it.value.toIntOrNull() ?: 0 },
        IdeeStaff.decodeMap(dao.stato(IdeeStaff.KEY_AZIONI)), IdeeStaff.decodeEventi(dao.stato(IdeeStaff.KEY_EVENTI)),
        IdeeStaff.decodeMap(dao.stato(IdeeStaff.KEY_SKILL)).mapNotNull { (k, v) -> IdeeStaff.Ruolo.values().firstOrNull { it.name == k }?.let { r -> r to (v.toIntOrNull() ?: 0) } }.toMap(),
        IdeeStaff.decodeSet(dao.stato(IdeeStaff.KEY_PROVATE)))

    /** Bravura per ruolo (-1 = nessun collaboratore). Marketing: dal livello dell'addetto (0 = nessuno). */
    private suspend fun skillIniziative(teamId: Long, st: IdeeStaff.Stato): Map<IdeeStaff.Ruolo, Int> {
        val staff = dao.staffOnce(teamId)
        val gia = staff.firstOrNull { it.role == Staffing.TUTTOFARE }?.skill ?: -1
        val fis = staff.filter { it.role == Staffing.FISIOTERAPISTA }.map { it.skill }.takeIf { it.isNotEmpty() }?.average()?.toInt() ?: -1
        val mk = dao.statoInt("marketing").let { if (it <= 0) -1 else (30 + it * 18 + (st.skillBonus[IdeeStaff.Ruolo.MARKETING] ?: 0)).coerceAtMost(99) }
        fun uno(ruolo: String) = staff.filter { it.role == ruolo }.maxOfOrNull { it.skill } ?: -1
        fun media(ruolo: String) = staff.filter { it.role == ruolo }.map { it.skill }.takeIf { it.isNotEmpty() }?.average()?.toInt() ?: -1
        return mapOf(IdeeStaff.Ruolo.GIARDINIERE to gia, IdeeStaff.Ruolo.FISIO to fis, IdeeStaff.Ruolo.MARKETING to mk,
            // il mister sei tu: le idee dell'allenatore valgono anche senza nessuno in quel posto (bravura 60)
            IdeeStaff.Ruolo.ALLENATORE to (uno(Staffing.ALLENATORE).takeIf { it >= 0 } ?: 60),
            IdeeStaff.Ruolo.VICE to uno(Staffing.ASSISTENTE), IdeeStaff.Ruolo.GIOVANILI to uno(Staffing.GIOVANILI),
            IdeeStaff.Ruolo.PREPARATORE to media(Staffing.PREPARATORE), IdeeStaff.Ruolo.ANALISTA to uno(Staffing.ANALISTA),
            IdeeStaff.Ruolo.PSICOLOGO to uno(Staffing.PSICOLOGO), IdeeStaff.Ruolo.FONDAMENTALI to media(Staffing.TECNICO),
            IdeeStaff.Ruolo.OSSERVATORI to uno(Staffing.SCOUT))
    }

    /** Carica gli effetti continui per il motore (infortuni, recupero, atmosfera). */
    private suspend fun aggiornaModIniziative() {
        val t = selectedTeam.value ?: return
        val st = statoIniziative()
        val sk = skillIniziative(t.id, st)
        IdeeStaff.squadra = t.id
        // senza il collaboratore le sue idee si fermano
        val presenti = st.copy(servizi = st.servizi.filterTo(mutableSetOf()) { id -> IdeeStaff.trova(id)?.let { (sk[it.ruolo] ?: -1) >= 0 } == true })
        IdeeStaff.attuale = IdeeStaff.mod(presenti, _season.value, { r -> (sk[r] ?: -1).coerceAtLeast(0) })
        IdeeStaff.vinteDiFila = dao.statoInt("ini_serie")
    }

    fun caricaIniziative() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val t0 = selectedTeam.value ?: return@launch
            val t = dao.team(t0.id)
            val st = statoIniziative()
            val sk = skillIniziative(t.id, st)
            val stag = _season.value
            aggiornaModIniziative()
            val rosa = dao.playersOnce(t.id)
            val storia = StoricoInfortuni.decode(dao.stato(StoricoInfortuni.KEY)).filter { v -> rosa.any { it.id == v.playerId } }
            val zone = rosa.filter { it.injuredRounds > 0 }.mapNotNull { Infortuni.info(it)?.tipo?.zona?.name }.groupingBy { it }.eachCount()
            _iniziative.value = IniziativeUi(st, stag, sk, IdeeStaff.scala(t.stadiumCapacity), dao.stato(IdeeStaff.KEY_POP)?.toIntOrNull() ?: IdeeStaff.POP_BASE,
                dao.statoInt(Prato.KEY), dao.statoInt(StatoKeys.TIFOSI), (calcolaGiorno()?.oggi ?: java.time.LocalDate.now()).monthValue,
                dao.stato(IdeeStaff.KEY_REPORT).orEmpty(), IdeeStaff.attuale,
                IdeeStaff.euro(IdeeStaff.costiMensili(st, stag), IdeeStaff.scala(t.stadiumCapacity)), t.budget,
                t.name, dao.teamsOfLeague(t.nazione, t.campionato).filter { it.id != t.id }.map { it.name }, t.id,
                storia.groupBy { it.playerId }.mapValues { (_, l) -> l.size to l.sumOf { it.turni } }, zone, schedeIniziative(t, rosa))
        }
    }

    private suspend fun salvaStatoIniziative(st: IdeeStaff.Stato) {
        dao.setStato(Stato(IdeeStaff.KEY_SERVIZI, IdeeStaff.encodeSet(st.servizi)))
        dao.setStato(Stato(IdeeStaff.KEY_PROVATE, IdeeStaff.encodeSet(it.androcalcio.engine.AlberoIdee.provate(st))))
        dao.setStato(Stato(IdeeStaff.KEY_STRUTTURE, IdeeStaff.encodeSet(st.strutture)))
        dao.setStato(Stato(IdeeStaff.KEY_SCELTE, IdeeStaff.encodeMap(st.scelte.mapValues { it.value.toString() })))
        dao.setStato(Stato(IdeeStaff.KEY_AZIONI, IdeeStaff.encodeMap(st.azioni)))
        dao.setStato(Stato(IdeeStaff.KEY_EVENTI, IdeeStaff.encodeEventi(st.eventi)))
        dao.setStato(Stato(IdeeStaff.KEY_SKILL, IdeeStaff.encodeMap(st.skillBonus.entries.associate { it.key.name to it.value.toString() })))
    }

    /** Applica un effetto una tantum: punti, soldi (già in euro), bravura, guarigioni, infortuni. Restituisce le righe di riepilogo. */
    private suspend fun applicaEffIniziativa(teamId: Long, ruolo: IdeeStaff.Ruolo, e: IdeeStaff.Eff, euro: Long, etichetta: String): List<String> {
        val righe = mutableListOf<String>()
        suspend fun punti(k: String, v: Int, nome: String) { if (v != 0) { dao.setStatoInt(k, dao.statoInt(k) + v); righe += "$nome ${if (v > 0) "+" else ""}$v" } }
        punti(StatoKeys.TIFOSI, e.tifosi, "tifosi"); punti(StatoKeys.FIDUCIA, e.fiducia, "fiducia"); punti(StatoKeys.CLIMA, e.clima, "clima")
        punti(Prato.KEY, e.prato, "prato")
        if (e.pop != 0) { val p = (dao.stato(IdeeStaff.KEY_POP)?.toIntOrNull() ?: IdeeStaff.POP_BASE) + e.pop
            dao.setStato(Stato(IdeeStaff.KEY_POP, p.coerceIn(0, 100).toString())); righe += "popolarità ${if (e.pop > 0) "+" else ""}${e.pop}" }
        if (euro != 0L) { val t = dao.team(teamId); dao.updateTeam(t.copy(budget = t.budget + euro)); registra(teamId, etichetta, euro, t.budget + euro); righe += money(euro) }
        if (e.skill != 0) {
            val ruoloStaff = when (ruolo) { IdeeStaff.Ruolo.GIARDINIERE -> Staffing.TUTTOFARE; IdeeStaff.Ruolo.FISIO -> Staffing.FISIOTERAPISTA; else -> null }
            if (ruoloStaff != null) dao.updateStaffs(dao.staffOnce(teamId).filter { it.role == ruoloStaff }.map { it.copy(skill = (it.skill + e.skill).coerceAtMost(99)) })
            righe += "bravura +${e.skill}"
        }
        applicaEffSquadra(teamId, e, righe)
        if (e.guarisci > 0) dao.playersOnce(teamId).filter { it.injuredRounds > 1 }.maxByOrNull { it.injuredRounds }?.let { p ->
            // lavoro 111: guarisci è in settimane, lo stop in giorni
            val n = (p.injuredRounds - e.guarisci * Infortuni.SETTIMANA).coerceAtLeast(1); dao.updatePlayers(listOf(p.copy(injuredRounds = n)))
            righe += "${p.name}: ${p.injuredRounds - n} giorni di stop in meno"
        }
        if (e.infortuna > 0 && kotlin.random.Random.Default.nextInt(100) < e.infortuna)
            dao.playersOnce(teamId).filter { it.injuredRounds == 0 && it.role != "P" }.randomOrNull()?.let { p ->
                val q = Infortuni.inPartita(p, kotlin.random.Random.Default); dao.updatePlayers(listOf(q))
                righe += "${p.name} si è fermato: ${q.injuredRounds} giorni"
            }
        return righe
    }

    /** Idee nuove: morale, forma, intesa e crescita dei parametri (prima squadra e vivaio). */
    private suspend fun applicaEffSquadra(teamId: Long, e: IdeeStaff.Eff, righe: MutableList<String>) {
        if (e.morale == 0 && e.forma == 0 && e.intesa == 0 && e.attr.isEmpty()) return
        val rng = kotlin.random.Random.Default
        val rosa = dao.playersOnce(teamId)
        val xi = Lineup.resolve(rosa, _formation.value).xi
        val titolari = xi.map { it.id }.toSet()
        fun esce(k: String) = e.attr[k]?.let { rng.nextInt(100) < it } == true
        var cresciuti = 0
        val nuovi = rosa.map { p ->
            var q = p.copy(morale = (p.morale + e.morale).coerceIn(0, 100), fo = if (e.forma == 0) p.fo else (p.fo + e.forma).coerceIn(40, 99))
            if (esce("morale")) q = q.copy(morale = (q.morale + 3).coerceAtMost(100))
            if (p.id !in titolari) {
                if (esce("panca")) q = q.copy(morale = (q.morale + 3).coerceAtMost(100))
                if (esce("riserve")) q = q.copy(fo = (q.fo + 3).coerceAtMost(99))
            }
            if (p.injuredRounds == 0) {
                val prima = q
                fun su(v: Int) = (v + 1).coerceAtMost(99)
                if (p.role == "P") { if (esce("gm")) q = q.copy(gm = su(q.gm)) }
                else {
                    if (esce("pa")) q = q.copy(pa = su(q.pa))
                    if (esce("dr")) q = q.copy(dr = su(q.dr))
                    if (esce("fi")) q = q.copy(fi = su(q.fi))
                    if (esce("en")) q = q.copy(en = su(q.en))
                    if (esce("ti")) q = q.copy(ti = su(q.ti))
                    if (esce("ri")) q = q.copy(ri = su(q.ri))
                }
                if (esce("ve")) q = q.copy(ve = su(q.ve))
                if (esce("re")) q = q.copy(re = su(q.re))
                if (esce("qu")) q = q.copy(qu = su(q.qu))
                if (q != prima) cresciuti++
            }
            q
        }
        if (nuovi != rosa) dao.updatePlayers(nuovi)
        if (e.morale != 0) righe += "morale ${if (e.morale > 0) "+" else ""}${e.morale}"
        if (e.forma != 0) righe += "forma +${e.forma}"
        if (cresciuti > 0) righe += "$cresciuti giocatori migliorati"
        if (e.attr.keys.any { it.startsWith("giov") }) {
            val su = dao.youthsOnce(teamId).filter { y ->
                y.overall < y.potential && (esce("giov") || (y.role == "P" && esce("giovP")) || (y.role == "A" && esce("giovA")))
            }.map { it.copy(overall = it.overall + 1) }
            if (su.isNotEmpty()) { dao.updateYouths(su); righe += "${su.size} ragazzi del vivaio migliorati" }
        }
        if (e.intesa > 0) {
            val oggi = oggiEpoch()
            val k = Intesa.chiave(teamId)
            var m = Intesa.decode(dao.stato(k))
            repeat(e.intesa.coerceAtMost(4)) { m = Intesa.allenamento(m, xi.map { it.id to it.role }, oggi) }
            dao.setStato(Stato(k, Intesa.encode(Intesa.pulisci(m, rosa.map { it.id }.toSet(), oggi))))
            _intesaMia.value = intesaOggi(teamId, oggi)
            righe += "intesa in crescita"
        }
    }

    /** Dopo ogni tua partita: serie di vittorie, ripartenza dopo un brutto ko, mappa dei tiri. */
    private suspend fun iniziativeDopoPartita(me: Team, mioHome: Boolean, gf: Int, gs: Int, r: MatchReport) {
        aggiornaModIniziative()
        dao.setStatoInt("ini_serie", if (gf > gs) dao.statoInt("ini_serie") + 1 else 0)
        IdeeStaff.vinteDiFila = dao.statoInt("ini_serie")
        val ko = IdeeStaff.attuale.ko
        if (ko > 0 && gs - gf >= 3) dao.updatePlayers(dao.playersOnce(me.id).map { it.copy(morale = (it.morale + ko).coerceAtMost(100)) })
        dao.setStato(Stato(IdeeStaff.KEY_MAPPA, IdeeStaff.aggiungiMappa(dao.stato(IdeeStaff.KEY_MAPPA), mioHome, r.events)))
    }

    /** Le schede informative delle idee nuove, con i dati veri della carriera. */
    private suspend fun schedeIniziative(t: Team, rosa: List<Player>): Map<String, List<String>> {
        val s = _season.value
        val partite = (dao.matchesOnce(key(t), s) + dao.matchesOnce(Cup.key(t.nazione), s) + europaMia(t, s))
            .filter { it.homeTeamId == t.id || it.awayTeamId == t.id }
        val prossima = partite.filter { !it.played }.minByOrNull { Turni.chiave(it) }
        val avvId = prossima?.let { if (it.homeTeamId == t.id) it.awayTeamId else it.homeTeamId }
        val tutte = dao.allTeams().associateBy { it.id }
        val avv = avvId?.let { tutte[it] }
        val loro = if (avvId != null) dao.playersOnce(avvId) else emptyList()
        val undici = if (loro.isEmpty()) emptyList() else Medical.available(loro).sortedByDescending { it.overall }.let { l ->
            l.filter { it.role == "P" }.take(1) + l.filter { it.role != "P" }.take(10) }
        val gialli = Disciplina.decode(dao.stato("gialli"))
        val altri = dao.allPlayersRaw().filter { it.teamId != t.id }
        val media = rosa.map { it.overall }.average().takeIf { !it.isNaN() }?.toInt() ?: 45
        fun nome(p: Player) = "${p.name} (${p.role}, ${p.overall})"
        fun alla(p: Player) = if (p.teamId in tutte) "${nome(p)} · ${tutte.getValue(p.teamId).name}" else "${nome(p)} · svincolato"
        val ultime = partite.filter { it.played }.sortedByDescending { Turni.chiave(it) }.take(8).map {
            "${tutte[it.homeTeamId]?.name} ${it.homeGoals} - ${it.awayGoals} ${tutte[it.awayTeamId]?.name}" }
        val mappa = dao.stato(IdeeStaff.KEY_MAPPA)
        val senzaAvv = listOf("Nessun avversario in calendario.")
        val reparti = listOf("P" to 1, "D" to 4, "C" to 4, "A" to 2).map { (r, n) ->
            r to (rosa.filter { it.role == r }.map { it.overall }.sortedDescending().take(n).average().takeIf { !it.isNaN() }?.toInt() ?: 0) }.sortedBy { it.second }
        val campione = rosa.maxByOrNull { it.overall }
        return mapOf(
            "AL19" to ultime.ifEmpty { listOf("Nessuna partita giocata.") },
            "VI1" to listOf("Clima: ${dao.statoInt(StatoKeys.CLIMA)}/100") + rosa.sortedBy { it.morale }.take(5).map { "${it.name}: morale ${it.morale}" },
            "VI2" to rosa.sortedByDescending { it.condition }.map { "${IdeeStaff.semaforo(100 - it.condition + 20)} ${it.name}: condizione ${it.condition}, forma ${it.fo}" },
            "VI13" to rosa.filter { (gialli[it.id] ?: 0) >= Disciplina.DIFFIDA }.map { "${it.name}: ${gialli[it.id]} ammonizioni" }.ifEmpty { listOf("Nessun diffidato.") },
            "VI14" to rosa.filter { it.contract <= 1 }.map { "${nome(it)}: ultimo anno" }.ifEmpty { listOf("Nessun contratto in scadenza.") },
            "VI17" to Lineup.resolve(rosa, _formation.value).xi.filter { it.role != "P" }.sortedBy { it.condition }.take(3)
                .map { "Esce per primo: ${it.name} (condizione ${it.condition})" },
            "GI20" to dao.youthsOnce(t.id).sortedByDescending { it.overall }.map { "${it.name}, ${it.age} anni: ${it.overall} · margine ${(it.potential - it.overall).coerceAtLeast(0)}" }
                .ifEmpty { listOf("Vivaio vuoto.") },
            "PR14" to rosa.sortedBy { it.condition }.map { "${it.name}: VE ${it.ve} · RE ${it.re} · condizione ${it.condition}" },
            "AN5" to if (undici.isEmpty()) senzaAvv else listOf("${avv?.name}: i difensori più deboli") +
                undici.filter { it.role == "D" }.sortedBy { it.overall }.take(2).map { nome(it) },
            "AN11" to IdeeStaff.righeMappa(mappa, false),
            "AN12" to IdeeStaff.righeMappa(mappa, true),
            "AN15" to (avvId?.let { id -> partite.filter { it.played && (it.homeTeamId == id || it.awayTeamId == id) }.map {
                "${tutte[it.homeTeamId]?.name} ${it.homeGoals} - ${it.awayGoals} ${tutte[it.awayTeamId]?.name}" } }
                .orEmpty().ifEmpty { listOf("Nessun precedente in questa stagione.") }),
            "AN17" to if (undici.isEmpty()) senzaAvv else listOf("${avv?.name}:") + undici.map { nome(it) },
            "AN18" to if (undici.isEmpty()) senzaAvv else listOf("Panchina di ${avv?.name}:") +
                (Medical.available(loro) - undici.toSet()).sortedByDescending { it.overall }.take(7).map { nome(it) },
            "OS6" to altri.filter { it.teamId == Market.SVINCOLATO_ID }.sortedByDescending { it.overall }.take(8).map { nome(it) }
                .ifEmpty { listOf("Nessuno svincolato.") },
            "OS7" to altri.filter { it.teamId in tutte && it.contract <= 1 && it.overall in (media - 3)..(media + 6) }
                .sortedByDescending { it.overall }.take(8).map { alla(it) }.ifEmpty { listOf("Nessun nome interessante.") },
            "OS15" to (campione?.let { c -> altri.filter { it.role == c.role && it.overall >= c.overall - 8 }
                .sortedBy { Market.value(it) }.take(5).map { "Al posto di ${c.name}: ${alla(it)} · ${money(Market.value(it))}" } }
                .orEmpty().ifEmpty { listOf("Nessun sosia trovato.") }),
            "OS19" to reparti.map { (r, v) -> "Reparto $r: media titolari $v" + if (r == reparti.first().first) " · da rinforzare" else "" },
            "PS18" to listOf("Clima: ${dao.statoInt(StatoKeys.CLIMA)}/100",
                "Scontenti (morale sotto 45): ${rosa.count { it.morale < 45 }}", "Sereni (morale 70 o più): ${rosa.count { it.morale >= 70 }}")
        )
    }

    private fun azioneIniziativa(blocco: suspend (Team, IdeeStaff.Stato, Double) -> String?) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val t0 = selectedTeam.value ?: return@launch
            val t = dao.team(t0.id)
            blocco(t, statoIniziative(), IdeeStaff.scala(t.stadiumCapacity))?.let { _notice.value = it }
            caricaIniziative()
        }
    }

    /** Avviso se l'idea è ancora chiusa nell'albero (engine/AlberoIdee), null se si può usare. */
    private fun ideaChiusa(id: String, st: IdeeStaff.Stato): String? = if (it.androcalcio.engine.AlberoIdee.aperta(id, st)) null
        else "Prima prova «${it.androcalcio.engine.AlberoIdee.padre(id)?.let { p -> IdeeStaff.trova(p)?.nome }.orEmpty()}»."

    fun setServizio(id: String, on: Boolean) = azioneIniziativa { _, st, _ ->
        val i = IdeeStaff.trova(id) ?: return@azioneIniziativa null
        if (on) ideaChiusa(id, st)?.let { return@azioneIniziativa it }
        // sospeso: resta fra le provate, così le idee sotto non si richiudono
        salvaStatoIniziative(st.copy(servizi = if (on) st.servizi + id else st.servizi - id, provate = st.provate + id))
        if (on) "${i.nome}: attivo." else "${i.nome}: sospeso."
    }

    fun setSceltaIniziativa(id: String, idx: Int) = azioneIniziativa { _, st, _ ->
        val i = IdeeStaff.trova(id) ?: return@azioneIniziativa null
        if (idx != 0) ideaChiusa(id, st)?.let { return@azioneIniziativa it }
        salvaStatoIniziative(st.copy(scelte = st.scelte + (id to idx), provate = it.androcalcio.engine.AlberoIdee.provate(st)))
        "${i.nome}: ${i.opzioni.getOrNull(idx)?.nome}."
    }

    fun compraStruttura(id: String) = azioneIniziativa { t, st, sc ->
        val i = IdeeStaff.trova(id) ?: return@azioneIniziativa null
        if (id in st.strutture) return@azioneIniziativa null
        ideaChiusa(id, st)?.let { return@azioneIniziativa it }
        val costo = IdeeStaff.euro(i.costo, sc)
        if (t.budget < costo) return@azioneIniziativa "Servono ${money(costo)}: in cassa non bastano."
        salvaStatoIniziative(st.copy(strutture = st.strutture + id))
        applicaEffIniziativa(t.id, i.ruolo, IdeeStaff.Eff(), -costo, i.nome)
        "${i.nome}: fatto (${money(costo)})."
    }

    fun faiAzioneIniziativa(id: String) = azioneIniziativa { t, st, sc ->
        val i = IdeeStaff.trova(id) ?: return@azioneIniziativa null
        val stag = _season.value
        if (st.azioneFatta(id, stag)) return@azioneIniziativa "${i.nome}: già fatto in questa stagione."
        ideaChiusa(id, st)?.let { return@azioneIniziativa it }
        val costo = IdeeStaff.euro(i.costo, sc)
        if (costo > 0 && t.budget < costo) return@azioneIniziativa "Servono ${money(costo)}: in cassa non bastano."
        val skill = skillIniziative(t.id, st)[i.ruolo]?.coerceAtLeast(0) ?: 40
        val e = IdeeStaff.conBravura(i.eff, skill)
        salvaStatoIniziative(st.copy(azioni = st.azioni + (id to stag)))
        val righe = applicaEffIniziativa(t.id, i.ruolo, e, IdeeStaff.euro(e.soldi, sc) - costo, i.nome)
        "${i.nome}: " + righe.joinToString(", ").ifBlank { "fatto" } + "."
    }

    fun rispondiEvento(r: IdeeStaff.Ruolo, idx: Int) = azioneIniziativa { t, st, sc ->
        val (id, marchio) = st.eventi[r] ?: return@azioneIniziativa null
        val i = IdeeStaff.trova(id) ?: return@azioneIniziativa null
        val o = i.opzioni.getOrNull(idx) ?: return@azioneIniziativa null
        salvaStatoIniziative(st.copy(eventi = st.eventi - r))
        val righe = applicaEffIniziativa(t.id, r, o.eff, IdeeStaff.euro(o.eff.soldi, sc), i.nome + (marchio?.let { " ($it)" } ?: ""))
        "${i.nome}: ${o.nome}. " + righe.joinToString(", ")
    }

    /** Ogni mese: costi e ricavi delle idee attive, effetti mensili, premi e penali, eventi nuovi, report. */
    private suspend fun iniziativeMensili(mesePrec: String) {
        val t0 = selectedTeam.value ?: return
        val t = dao.team(t0.id)
        var st = statoIniziative()
        val sk = skillIniziative(t.id, st)
        val sc = IdeeStaff.scala(t.stadiumCapacity)
        val stag = _season.value
        val rng = kotlin.random.Random.Default
        val righe = mutableListOf("Report di $mesePrec")
        // eventi rimasti senza risposta: decide il collaboratore (la scelta più prudente)
        st.eventi.forEach { (r, ev) ->
            val i = IdeeStaff.trova(ev.first) ?: return@forEach
            val o = i.opzioni[IdeeStaff.rispostaDiDefault(i)]
            righe += "${r.nome}: «${i.nome}» senza risposta, si è scelto «${o.nome}». " +
                applicaEffIniziativa(t.id, r, o.eff, IdeeStaff.euro(o.eff.soldi, sc), i.nome).joinToString(", ")
        }
        st = st.copy(eventi = emptyMap())
        // servizi, strutture e scelte: costi, ricavi, effetti del mese
        val skillOk: (IdeeStaff.Ruolo) -> Int = { r -> (sk[r] ?: -1).coerceAtLeast(0) }
        val mens = IdeeStaff.mensili(st, stag, skillOk)
        val mod = IdeeStaff.mod(st, stag, skillOk)
        val costi = IdeeStaff.euro(IdeeStaff.costiMensili(st, stag), sc)
        val squadre = dao.teamsOfLeague(t.nazione, t.campionato).size.coerceAtLeast(2)
        val incassoAnno = Economia.incassoStadio(t.stadiumCapacity, t.ticketPrice, 0.5, squadre)
        val pop = dao.stato(IdeeStaff.KEY_POP)?.toIntOrNull() ?: IdeeStaff.POP_BASE
        val ricPct = mod.ric + IdeeStaff.ricaviDaPopolarita(pop)
        val extra = (incassoAnno * mod.inc + incassoAnno * 8 / 10 * ricPct) / 100 / 12
        val netto = IdeeStaff.euro(mens.soldi, sc) + extra - costi
        if (costi > 0 || extra != 0L || mens.soldi != 0L)
            righe += "Conti: costi ${money(costi)}, entrate ${money(IdeeStaff.euro(mens.soldi, sc) + extra)} (incasso ${mod.inc}%, ricavi $ricPct%)."
        val eff = applicaEffIniziativa(t.id, IdeeStaff.Ruolo.MARKETING, mens.copy(soldi = 0), netto, "Iniziative dello staff ($mesePrec)")
        if (eff.isNotEmpty()) righe += "Effetti del mese: " + eff.joinToString(", ")
        // premi e penali
        val rosa = dao.playersOnce(t.id)
        val meseN = mesePrec.substringAfter("-").toIntOrNull() ?: 1
        IdeeStaff.regole(meseN, dao.statoInt(Prato.KEY), rosa.count { it.injuredRounds > 0 }, dao.statoInt(StatoKeys.TIFOSI), pop,
            (sk[IdeeStaff.Ruolo.GIARDINIERE] ?: -1) >= 0, (sk[IdeeStaff.Ruolo.FISIO] ?: -1) >= 0, (sk[IdeeStaff.Ruolo.MARKETING] ?: -1) >= 0).forEach { rg ->
            righe += rg.testo + ": " + applicaEffIniziativa(t.id, IdeeStaff.Ruolo.MARKETING, rg.eff, IdeeStaff.euro(rg.eff.soldi, sc), rg.testo).joinToString(", ")
        }
        if ((sk[IdeeStaff.Ruolo.GIARDINIERE] ?: -1) >= 0) righe += IdeeStaff.diario(dao.statoInt(Prato.KEY), rng)
        // eventi nuovi
        val visti = IdeeStaff.decodeSet(dao.stato("ini_visti"))
        val nuovi = mutableMapOf<IdeeStaff.Ruolo, Pair<String, String?>>()
        IdeeStaff.Ruolo.values().filter { (sk[it] ?: -1) >= 0 }.forEach { r ->
            IdeeStaff.estraiEvento(r, visti, rosa.any { it.injuredRounds > 1 }, rng)?.let { nuovi[r] = it }
        }
        st = st.copy(eventi = nuovi)
        salvaStatoIniziative(st)
        dao.setStato(Stato("ini_visti", IdeeStaff.encodeSet((visti + nuovi.values.map { it.first }).toList().takeLast(12).toSet())))
        if (nuovi.isNotEmpty()) salvaPosta(nuovi.map { (r, ev) ->
            val i = IdeeStaff.trova(ev.first)
            Posta.Messaggio(oggiEpoch(), Posta.Cat.STAFF, "${r.nome}: ${i?.nome}${ev.second?.let { " ($it)" } ?: ""}. Serve una tua decisione.", r.vai)
        })
        dao.setStato(Stato(IdeeStaff.KEY_REPORT, righe.joinToString("\n")))
        aggiornaModIniziative()
    }

    /** Esiti dei test fisici e giocatori già operati in questa stagione (per la scheda Fisioterapisti). */
    data class FisioStato(val test: Map<Long, String> = emptyMap(), val operati: Set<Long> = emptySet(),
                          val prev: Map<Long, Int> = emptyMap(), val carico: Set<Long> = emptySet())
    private val _fisio = MutableStateFlow(FisioStato())
    val fisio: StateFlow<FisioStato> = _fisio

    fun caricaFisio() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val rosa = dao.playersOnce(me.id)
            _fisio.value = FisioStato(
                rosa.mapNotNull { p -> Fisio.testo(dao.stato(Fisio.chiaveTest(p.id)))?.let { p.id to it } }.toMap(),
                rosa.filter { dao.stato(Fisio.chiaveOperato(it.id)) == _season.value }.map { it.id }.toSet(),
                rosa.mapNotNull { p -> dao.stato(Fisio.chiavePrev(p.id))?.toIntOrNull()?.let { p.id to it } }.toMap(),
                rosa.filter { dao.stato(Fisio.chiaveCarico(it.id)) == "1" }.map { it.id }.toSet())
            Fisio.riduzioni.clear(); Fisio.riduzioni.putAll(_fisio.value.prev)
            Fisio.caricoLeggero.clear(); Fisio.caricoLeggero.addAll(_fisio.value.carico)
        }
    }

    /** Frecce di tendenza dell'abilità (Marco 09/12): +1 sta migliorando, −1 peggiorando, 0 stabile (dall'ultimo cambio nello storico). */
    private val _tendenze = MutableStateFlow<Map<Long, Int>>(emptyMap())
    val tendenze: StateFlow<Map<Long, Int>> = _tendenze
    /** Frecce su forma, SF e morale (calcolate a ogni giorno passato da [salvaGiorni]). */
    private val _tendenzeFM = MutableStateFlow<Map<Long, TendenzaFM.Tendenza>>(emptyMap())
    val tendenzeFM: StateFlow<Map<Long, TendenzaFM.Tendenza>> = _tendenzeFM
    fun caricaTendenze() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            _tendenzeFM.value = dao.playersOnce(me.id).associate { p -> p.id to TendenzaFM.decodifica(dao.stato(TendenzaFM.chiaveTendenza(p.id))) }
            _tendenze.value = dao.playersOnce(me.id).associate { p ->
                val r = dao.storicoDi(p.id).sortedBy { it.giorno }
                val ultimo = r.lastOrNull()?.overall
                val prima = r.dropLast(1).lastOrNull { it.overall != ultimo }?.overall
                p.id to (if (ultimo == null || prima == null) 0 else (ultimo - prima).coerceIn(-1, 1))
            }
        }
    }

    /** Prevenzione a pagamento: abbassa davvero il rischio di infortunio (fino a −${Fisio.PREV_MAX} punti). Più bravo il fisio, più scende. */
    fun prevenzione(p: Player) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = dao.team(selectedTeam.value?.id ?: return@launch)
            val gia = dao.stato(Fisio.chiavePrev(p.id))?.toIntOrNull() ?: 0
            if (gia >= Fisio.PREV_MAX) { _notice.value = "${p.name}: prevenzione già al massimo."; return@launch }
            val sk = fisioSkill(Staffing.PREVENZIONE)
            val cost = Fisio.costoPrevenzione(sk, gia)
            if (cost > me.budget) { _notice.value = "Budget insufficiente (servono ${money(cost)})."; return@launch }
            val nuovo = (gia + Fisio.puntiPrevenzione(sk)).coerceAtMost(Fisio.PREV_MAX)
            dao.setStato(Stato(Fisio.chiavePrev(p.id), nuovo.toString()))
            dao.updateTeam(me.copy(budget = me.budget - cost))
            registra(me.id, "Prevenzione ${p.name}", -cost, me.budget - cost)
            _notice.value = "${p.name}: propensione agli infortuni −${nuovo - gia} (${money(cost)})."
            caricaFisio()
        }
    }

    /** Carico leggero: gratis, la propensione scende piano (1 punto a settimana di gioco). */
    fun caricoLeggero(p: Player, on: Boolean) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            dao.setStato(Stato(Fisio.chiaveCarico(p.id), if (on) "1" else "0"))
            caricaFisio()
        }
    }

    private suspend fun fisioSkill(spec: String): Int =
        dao.staffOnce(selectedTeam.value?.id ?: 0).firstOrNull { it.role == Staffing.FISIOTERAPISTA && it.specialita == spec }?.skill ?: Staffing.NEUTRAL

    /** Test a pagamento sulla propensione agli infortuni: più bravo il fisio della prevenzione, più preciso. */
    fun testFisio(p: Player) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = dao.team(selectedTeam.value?.id ?: return@launch)
            val sk = fisioSkill(Staffing.PREVENZIONE)
            val cost = Fisio.costoTest(sk)
            if (cost > me.budget) { _notice.value = "Budget insufficiente (servono ${money(cost)})."; return@launch }
            val esito = Fisio.esegui(p, sk, kotlin.random.Random.Default)
            dao.setStato(Stato(Fisio.chiaveTest(p.id), esito))
            dao.updateTeam(me.copy(budget = me.budget - cost))
            registra(me.id, "Test fisico ${p.name}", -cost, me.budget - cost)
            _notice.value = "${p.name}: ${Fisio.testo(esito)} (${money(cost)})."
            caricaFisio()
        }
    }

    /** Operazione: costa, accorcia lo stop secondo il fisio del recupero, ma può esserci una ricaduta. Una per stagione. */
    fun operaGiocatore(p: Player) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = dao.team(selectedTeam.value?.id ?: return@launch)
            val fresco = dao.playerById(p.id) ?: return@launch
            if (fresco.injuredRounds < Fisio.GIORNI_MIN_OPERAZIONE || dao.stato(Fisio.chiaveOperato(p.id)) == _season.value) return@launch
            val sk = fisioSkill(Staffing.RECUPERO)
            val cost = Fisio.costoOperazione(fresco, fresco.injuredRounds)
            if (cost > me.budget) { _notice.value = "Budget insufficiente (servono ${money(cost)})."; return@launch }
            val (turni, ricaduta) = Fisio.opera(fresco.injuredRounds, sk, kotlin.random.Random.Default)
            dao.updatePlayers(listOf(fresco.copy(injuredRounds = turni)))
            dao.setStato(Stato(Fisio.chiaveOperato(p.id), _season.value))
            dao.updateTeam(me.copy(budget = me.budget - cost))
            registra(me.id, "Operazione ${p.name}", -cost, me.budget - cost)
            _notice.value = if (ricaduta) "${p.name}: complicazioni, ricaduta. Stop di $turni giorni."
                else "${p.name} operato: rientra tra $turni giorni invece di ${fresco.injuredRounds}."
            caricaFisio()
        }
    }

    fun sendScoutVivaio(clubId: Long) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val cost = Scouting.cost(me.scoutSkill, Scouting.scala(dao.playersOnce(me.id))) / 2
            if (cost > me.budget) { _notice.value = "Budget insufficiente (servono ${money(cost)})."; return@launch }
            val c = dao.team(clubId)
            val s = _season.value
            var l = dao.youthsOnce(c.id)
            if (l.size < ScoutingGiovani.MIN_VIVAIO_AI) {
                dao.insertYouths(if (l.isEmpty()) Giovanili.iniziale(c, s) else Giovanili.nuovaLeva(c, s))
                l = dao.youthsOnce(c.id)
            }
            // Lo scout bravo trova i migliori: ordina per potenziale "visto" con un errore che cala con la sua abilità
            val rng = kotlin.random.Random.Default
            val err = (100 - me.scoutSkill) / 4 + 2
            val picks = l.sortedByDescending { it.potential + rng.nextInt(-err, err + 1) }.take(3)
            if (picks.isEmpty()) { _notice.value = "Vivaio vuoto."; return@launch }
            val righe = picks.map { y ->
                val k = ScoutingGiovani.chiave(y)
                val obs = (dao.report(me.id, k)?.observations ?: 0) + 1
                dao.upsertReports(listOf(ScoutReport(me.id, k, obs)))
                val st = Conoscenza.stimaGiovane(y, "Scout", Conoscenza.daScout(obs, me.scoutSkill))
                "${y.name} (${y.role}, ${y.age} anni): pot. ${st.testo}"
            }
            dao.updateTeam(me.copy(budget = me.budget - cost))
            registra(me.id, "Scouting vivaio ${c.name}", -cost, me.budget - cost)
            val giorno = calcolaGiorno()?.oggi?.toEpochDay() ?: java.time.LocalDate.now().toEpochDay()
            salvaPosta(listOf(Posta.Messaggio(giorno, Posta.Cat.MERCATO,
                "Rapporto scout sul vivaio ${c.name} (${VivaioClub.specialita(c).nome}): " + righe.joinToString(" · "), "VIVAIO")))
            _notice.value = "Rapporto sul vivaio ${c.name} arrivato nella posta (${money(cost)})."
        }
    }

    fun followGiovane(y: Youth) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val costo = Scouting.followCost(Scouting.scala(dao.playersOnce(me.id)))
            if (costo > me.budget) { _notice.value = "Budget insufficiente."; return@launch }
            val k = ScoutingGiovani.chiave(y)
            dao.upsertReports(listOf(ScoutReport(me.id, k, (dao.report(me.id, k)?.observations ?: 0) + 1)))
            dao.updateTeam(me.copy(budget = me.budget - costo))
            registra(me.id, "Osservazione ${y.name} (vivaio)", -costo, me.budget - costo)
        }
    }

    /** Porta nel tuo vivaio un ragazzo di un altro club, pagando il cartellino. */
    fun ingaggiaGiovane(y: Youth) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val prezzo = ScoutingGiovani.prezzo(y)
            if (dao.youthsOnce(me.id).size >= ScoutingGiovani.MAX_MIO_VIVAIO) {
                _notice.value = "Il tuo vivaio è pieno (massimo ${ScoutingGiovani.MAX_MIO_VIVAIO} ragazzi)."; return@launch
            }
            if (prezzo > me.budget) { _notice.value = "Budget insufficiente (servono ${money(prezzo)})."; return@launch }
            dao.updateYouths(listOf(y.copy(teamId = me.id, season = _season.value)))
            dao.deleteReport(me.id, ScoutingGiovani.chiave(y))
            dao.updateTeam(me.copy(budget = me.budget - prezzo))
            registra(me.id, "Cartellino ${y.name} (vivaio)", -prezzo, me.budget - prezzo)
            _notice.value = "${y.name} entra nel tuo vivaio (${money(prezzo)})."
        }
    }

    fun followPlayer(p: Player) {
        viewModelScope.launch(gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val costo = Scouting.followCost(Scouting.scala(dao.playersOnce(me.id)))
            if (costo > me.budget) {
                _notice.value = "Budget insufficiente."
                return@launch
            }
            val obs = (dao.report(me.id, p.id)?.observations ?: 0) + 1
            dao.upsertReports(listOf(ScoutReport(me.id, p.id, obs)))
            dao.updateTeam(me.copy(budget = me.budget - costo))
            registra(me.id, "Osservazione ${p.name}", -costo, me.budget - costo)
        }
    }

    /** Domanda personalizzati/predefiniti: solo dopo "Nuova carriera" nel menu iniziale, se c'è una copia personalizzata. */
    val askStartup = MutableStateFlow(false)
    /** true = l'app è stata riaperta dopo aver caricato uno slot: niente intro e niente menu iniziale. */
    val dopoCaricamento: Boolean = prefs.getBoolean("dopo_caricamento", false).also { if (it) prefs.edit().remove("dopo_caricamento").commit() }
    /** C'è una carriera in corso (letto subito dalle preferenze, senza aspettare il database): serve alla conferma di "Nuova carriera". */
    val carrieraInCorso: Boolean get() = prefs.contains("team_id")
    /** "Nuova carriera" del menu iniziale. */
    fun nuovaCarriera() { if (customFile.exists()) askStartup.value = true else chooseStartup(1) }

    /** 0 = personalizzati, 1 = predefiniti, 2 = continua come ora. Nessuna copia viene sovrascritta. */
    fun chooseStartup(choice: Int) {
        askStartup.value = false
        if (choice == 2) return
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            caricamentoDati.value = true
            try {
                when (choice) {
                    0 -> try {
                        // un blocco unico: se qualcosa va storto il database resta com'era
                        importaAtomico { DataIO.import(dao, DataIO.soloDati(customFile.readText())) }
                        iconeSubito(avvisa = false); scalaNuova(carrieraVecchia = false)
                        // carriera nuova: squadra, stagione e scelte in memoria ripartono da zero
                        applicaStatoReset(dao.stato("avatar").orEmpty())
                        _notice.value = "Dati personalizzati caricati."
                    } catch (e: Throwable) {
                        if (e is kotlinx.coroutines.CancellationException) throw e
                        it.androcalcio.ui.UltimoErrore.salva(ctx, e)
                        _notice.value = "Copia personalizzata non valida: nessuna modifica."
                    }
                    1 -> try {
                        val avatar = db.withTransaction { resetDefaultsNow() }
                        applicaStatoReset(avatar)
                        _notice.value = "Dati predefiniti caricati."
                    } catch (e: Throwable) {
                        if (e is kotlinx.coroutines.CancellationException) throw e
                        it.androcalcio.ui.UltimoErrore.salva(ctx, e)
                        _notice.value = "Errore nel caricare i dati predefiniti: ${e.javaClass.simpleName} ${e.message ?: ""}".take(300)
                    }
                }
            } finally {
                caricamentoDati.value = false
            }
        }
    }

    // ---- Database predefinito dell'utente: squadre, giocatori, staff e volti modificati nell'editor ----
    private val predefinitoFile = File(app.filesDir, "predefinito_utente.json")

    fun salvaComePredefinito() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val j = org.json.JSONObject(DataIO.export(dao))
            listOf("statistiche", "clausole", "convocazioni", "rosaNazionale", "nazionaleStats", "tiri").forEach { j.remove(it) }
            j.put("stato", org.json.JSONObject().apply { dao.stato("avatar")?.let { put("avatar", it) } })
            predefinitoFile.writeText(j.toString())
            _notice.value = "Le tue modifiche sono ora il database predefinito: le userà ogni nuova carriera."
        }
    }

    fun tornaAlPredefinitoOriginale() {
        predefinitoFile.delete()
        _notice.value = "Database predefinito: di nuovo quello originale del gioco."
    }

    /** Solo database (dentro la transazione). Restituisce il testo dell'avatar da applicare dopo. */
    private suspend fun resetDefaultsNow(): String? {
        DataIO.wipe(dao)
        var avatar: String? = null
        val mio = predefinitoFile.takeIf { it.exists() }?.let { f ->
            try {
                DataIO.import(dao, f.readText())
                org.json.JSONObject(f.readText()).optJSONObject("stato")?.optString("avatar")?.takeIf { it.isNotEmpty() }?.let {
                    dao.setStato(Stato("avatar", it)); avatar = it
                }
                true
            } catch (e: Exception) { DataIO.wipe(dao); avatar = null; false }
        } ?: false
        if (!mio) {
            SeedData.insertInto(ctx, dao)
            SeedData.insertGiappone(ctx, dao)
            SeedData.insertEuropa(ctx, dao)
        }
        arrivanoIcone(it.androcalcio.engine.Icone.TUTTE.size)
        assicuraAllStar()
        scalaNuova(carrieraVecchia = false)
        assegnaNumeri(0L)
        return avatar
    }

    /** Stato in memoria dopo il ripristino: solo a database finito, così le schermate non vedono dati a metà. */
    private fun applicaStatoReset(avatar: String?) {
        prefs.edit().remove("team_id").putBoolean("partita_iniziata", false).putInt("season_year", 2026).apply()
        Market.formaMedia.clear(); Market.formaVoti.clear()
        selectedId.value = null
        _started.value = false
        _season.value = seasonName(2026)
        if (avatar != null) _avatar.value = AvatarGen.decodeMappa(avatar)
    }

    fun resetDefaults() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            caricamentoDati.value = true
            try {
                val avatar = db.withTransaction { resetDefaultsNow() }
                applicaStatoReset(avatar)
                _notice.value = "Dati predefiniti ripristinati."
            } catch (e: Throwable) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                it.androcalcio.ui.UltimoErrore.salva(ctx, e)
                _notice.value = "Errore nel ripristino: ${e.javaClass.simpleName} ${e.message ?: ""}".take(300)
            } finally {
                caricamentoDati.value = false
            }
        }
    }

    fun saveCustom() {
        if (bloccatoDaChiusura()) return
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            customFile.writeText(DataIO.export(dao))
            _notice.value = "Copia personalizzata salvata."
        }
    }

    fun exportEditorTo(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            try {
                val text = DataIO.exportEditor(dao)
                ctx.contentResolver.openOutputStream(uri)?.use { it.write(text.toByteArray()) }
                _notice.value = "Database editor esportato (serie, squadre, giocatori)."
            } catch (e: Exception) {
                _notice.value = "Esportazione editor non riuscita."
            }
        }
    }

    fun exportTo(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            try {
                val text = DataIO.export(dao)
                ctx.contentResolver.openOutputStream(uri)?.use { it.write(text.toByteArray()) }
                _notice.value = "Dati esportati."
            } catch (e: Exception) {
                _notice.value = "Esportazione non riuscita."
            }
        }
    }

    /** Importazione tutto o niente: se fallisce a metà restano i dati di prima, anche le scelte tenute in memoria. */
    private suspend fun <T> importaAtomico(blocco: suspend () -> T): T {
        val formaMedia = HashMap(Market.formaMedia)
        val formaVoti = HashMap(Market.formaVoti)
        val fondamentali = Fondamentali.attivi
        try {
            return db.withTransaction { blocco() }
        } catch (e: Throwable) {
            Market.formaMedia.clear(); Market.formaMedia.putAll(formaMedia)
            Market.formaVoti.clear(); Market.formaVoti.putAll(formaVoti)
            Fondamentali.attivi = fondamentali
            it.androcalcio.engine.Tratti.decode(dao.stato("tratti"))
            it.androcalcio.engine.Training.individuali = it.androcalcio.engine.Training.decodeInd(dao.stato("allen_ind"))
            throw e
        }
    }

    fun importEditorFrom(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            try {
                val text = ctx.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: error("vuoto")
                val n = importaAtomico { DataIO.importEditor(dao, text) }
                iconeSubito(avvisa = false)
                _notice.value = "Importate $n squadre dal database editor."
            } catch (e: Exception) {
                _notice.value = "File editor non valido: nessuna modifica."
            }
        }
    }

    fun importFrom(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            try {
                val text = ctx.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: error("vuoto")
                val n = importaAtomico { DataIO.import(dao, text) }
                iconeSubito(avvisa = true); scalaNuova(carrieraVecchia = false)
                _notice.value = "Importate $n squadre."
            } catch (e: Exception) {
                _notice.value = "File non valido: nessuna modifica."
            }
        }
    }

    fun saveTeam(t: Team) { if (bloccatoDaChiusura()) return; viewModelScope.launch(gestoreErrori) { dao.updateTeam(t) } }

    /**
     * Scrive i giocatori di un'operazione lunga (simulazione, amichevoli). I dati che l'editor gestisce
     * (nome, ruolo, età, valori, contratto...) vengono presi dal database, così una modifica fatta nell'editor
     * durante la simulazione non viene annullata. Morale, condizione, infortuni, forma, energia e ruoli appresi
     * restano quelli della simulazione.
     */
    private suspend fun scriviGiocatori(snap: List<Player>) {
        if (snap.isEmpty()) return
        val attuali = snap.map { it.teamId }.distinct().flatMap { dao.playersOnce(it) }.associateBy { it.id }
        dao.updatePlayers(snap.map { s ->
            val f = attuali[s.id] ?: return@map s
            s.copy(
                name = f.name, role = f.role, age = f.age, overall = f.overall, potential = f.potential,
                nationality = f.nationality, foot = f.foot, pos = f.pos, numero = f.numero,
                ve = f.ve, re = f.re, ag = f.ag, qu = f.qu, gm = f.gm, pa = f.pa, dr = f.dr, fi = f.fi, ti = f.ti, ri = f.ri,
                salary = f.salary, contract = f.contract
            )
        })
    }
    /**
     * Salva le modifiche dell'editor. Rilegge il giocatore dal database e scrive solo i campi
     * che l'editor gestisce, così i valori cambiati nel frattempo dal gioco (es. morale, infortuni) non tornano indietro.
     */
    /** [ruoliExtra] = nuova lista (ruolo, affinità) dall'editor; null = invariati. Doppioni e ruoli già usati vengono scartati. */
    fun savePlayer(p: Player, ruoliExtra: List<Pair<String, Int>>? = null) {
        if (bloccatoDaChiusura()) return
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val attuale = dao.playerById(p.id) ?: return@launch
            dao.updatePlayer(attuale.copy(
                ruoliExtra = if (ruoliExtra == null) attuale.ruoliExtra else RuoliExtra.encode(LinkedHashMap<String, Int>().also { m ->
                    val usati = setOf(p.pos, p.sec2, p.sec3, p.sec4)
                    ruoliExtra.forEach { (r, a) -> if (r.isNotEmpty() && r !in usati && r !in m) m[r] = a }
                }),
                name = p.name, role = p.role, age = p.age, overall = p.overall, potential = p.potential,
                morale = p.morale, salary = p.salary, nationality = p.nationality, foot = p.foot, pos = p.pos,
                sec2 = p.sec2, aff2 = p.aff2, sec3 = p.sec3, aff3 = p.aff3, sec4 = p.sec4, aff4 = p.aff4,
                ruoloPartita = p.ruoloPartita, compito = p.compito,
                ve = p.ve, re = p.re, ag = p.ag, qu = p.qu, fo = p.fo, gm = p.gm, en = p.en, pa = p.pa,
                dr = p.dr, fi = p.fi, ti = p.ti, ri = p.ri,
                condition = p.condition, contract = p.contract, numero = p.numero, injuredRounds = p.injuredRounds
            ))
        }
    }
    /** Ruolo in cui il giocatore scende in campo (uno dei tre ruoli: naturale o affine). */
    /**
     * Tattica: mette [entra] al posto di [esce] nello stesso ruolo. L'undici attuale diventa la scelta esplicita
     * (titolari = undici mostrato, meno chi esce, più chi entra).
     */
    fun scambiaTitolare(undici: List<Long>, esce: Player, entra: Player) {
        if ((esce.role == "P") != (entra.role == "P")) { _notice.value = "Il portiere si cambia solo con un altro portiere."; return }
        viewModelScope.launch(gestoreErrori) { faiScambio(undici, esce, entra) }
    }

    private suspend fun faiScambio(undici: List<Long>, esce: Player, entra: Player) {
        val rosa = dao.playersOnce(esce.teamId)
        val esceDb = rosa.firstOrNull { it.id == esce.id } ?: esce
        val entraDb = rosa.firstOrNull { it.id == entra.id } ?: entra
        // Marco 20/12: il ruolo è quello del posto, mai un ruolo di un'altra linea (prima un centrale entrava "ala destra")
        val rp = Lineup.ruoloDelPosto(_formation.value, undici.indexOf(esce.id), esceDb, entraDb)
        val ruolo = rp.ifEmpty { entraDb.pos }
        val stessoRuolo = TacticalRoles.assigned(esceDb) == ruolo
        val tit = (undici.toSet() - esce.id) + entra.id
        salvaIstruzioni(Istruzioni.scambia(_istruzioni.value, undici, esce.id, entra.id))
        setPiano(_piano.value.scambiaPosti(esce.id, entra.id))
        dao.updatePlayers(rosa.map { p ->
            when (p.id) {
                // Chi entra prende il ruolo del posto (e il compito, se il ruolo è lo stesso)
                entra.id -> p.copy(starter = true, ruoloPartita = rp, compito = if (stessoRuolo) esceDb.compito else "")
                // Chi va in panchina torna al suo ruolo naturale: niente ruoli vecchi quando rientra
                esce.id -> p.copy(starter = false, ruoloPartita = "", compito = "")
                else -> p.copy(starter = p.id in tit)
            }
        })
        _notice.value = "${entra.name} entra al posto di ${esce.name} come ${TacticalRoles.label(ruolo)}."
    }

    /** Applica un consiglio del vice su ruoli e movimenti (Marco 09/12): ruoli, compiti, cambio di titolare, marcatura, posizione libera. */
    fun applicaMossa(m: ViceTattico.Mossa) {
        viewModelScope.launch(gestoreErrori) {
            val t = selectedTeam.value ?: return@launch
            m.modulo?.let { setFormation(it) }
            m.stile?.let { applicaStile(it, chiedi = false) }
            if (m.entra != null || m.undici.size == 11) liberaPosti()
            val rosa = dao.playersOnce(t.id)
            val tit0 = rosa.filter { it.starter && it.injuredRounds == 0 }.map { it.id }
            val undici = if (tit0.size == 11) tit0.toSet() else assistantAdvice.value?.xi?.map { it.id }?.toSet() ?: tit0.toSet()
            val tit = m.entra?.let { (esce, entra) -> undici - esce + entra } ?: (if (m.undici.size == 11) m.undici.toSet() else undici)
            val cambiati = rosa.mapNotNull { p ->
                var q = p
                m.ruoli[p.id]?.let { r -> q = q.copy(ruoloPartita = if (r == q.pos) "" else r, compito = "") }
                m.compiti[p.id]?.let { c -> q = q.copy(compito = c) }
                if (m.entra != null || m.undici.size == 11) q = q.copy(starter = q.id in tit)
                if (q != p) q else null
            }
            if (cambiati.isNotEmpty()) dao.updatePlayers(cambiati)
            var ist = _istruzioni.value
            m.marca?.let { (mio, suo) -> ist = Istruzioni.conMarcatura(ist, mio, suo) }
            m.libera?.let { (id, dy, dx) -> ist = Istruzioni.conLibera(ist, id, dy, dx) }
            if (ist != _istruzioni.value) salvaIstruzioni(ist)
            _notice.value = "Consiglio del vice applicato."
        }
    }

    /** Scambia il ruolo in campo di due giocatori trascinati uno sull'altro. */
    fun scambiaPosti(a: Player, b: Player) {
        if (a.id == b.id) return
        if ((a.role == "P") != (b.role == "P")) { _notice.value = "Il portiere si cambia solo con un altro portiere."; return }
        viewModelScope.launch(gestoreErrori) {
            val tutti = dao.playersOnce(a.teamId)
            val rosa = tutti.associateBy { it.id }
            val fa = rosa[a.id] ?: return@launch
            val fb = rosa[b.id] ?: return@launch
            val undici = Lineup.perPosti(Lineup.resolve(tutti, _formation.value).xi, _formation.value).map { it.id }
            val ra = TacticalRoles.assigned(fa); val rb = TacticalRoles.assigned(fb)
            salvaIstruzioni(Istruzioni.scambia(_istruzioni.value, undici, fa.id, fb.id))
            setPiano(_piano.value.scambiaPosti(fa.id, fb.id))
            // Ruolo e compito restano al posto in campo
            dao.updatePlayers(listOf(
                fa.copy(ruoloPartita = if (rb == fa.pos) "" else rb, compito = fb.compito),
                fb.copy(ruoloPartita = if (ra == fb.pos) "" else ra, compito = fa.compito)
            ))
            _notice.value = "${fa.name} e ${fb.name} si scambiano la posizione."
        }
    }

    fun setRuoloPartita(p: Player, ruolo: String) { viewModelScope.launch(gestoreErrori) { dao.updatePlayer(p.copy(ruoloPartita = ruolo, compito = "")) } }
    /** Trascinamento in una zona libera della Tattica FM: posizione libera + ruolo della zona, sul giocatore riletto dal database. */
    fun spostaInZona(p: Player, dy: Int, dx: Int, zona: String) {
        setLibera(p, dy, dx)
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val f = dao.playerById(p.id) ?: return@launch
            val r = if (zona == f.pos) "" else zona
            if (f.ruoloPartita != r) dao.updatePlayer(f.copy(ruoloPartita = r, compito = ""))
            _notice.value = "${f.name}: ora gioca da $zona"
        }
    }
    /** Compito di ruolo scelto per il giocatore nel ruolo in cui gioca ("" = nessuno). */
    fun setCompito(p: Player, codice: String) { viewModelScope.launch(gestoreErrori) { dao.updatePlayer(p.copy(compito = codice)) } }
    fun deletePlayer(p: Player) { if (bloccatoDaChiusura()) return; viewModelScope.launch(gestoreErrori) { dao.deletePlayer(p) } }

    /** Editor: ingaggi di giocatori e staff della squadra selezionata a 1 (Marco 09/12). Si può rimettere a mano dalla scheda del giocatore. */
    fun ingaggiAUno() {
        if (bloccatoDaChiusura()) return
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val t = selectedTeam.value ?: return@launch
            val gg = IngaggiEditor.giocatori(dao.playersOnce(t.id))
            val ss = IngaggiEditor.staff(dao.staffOnce(t.id))
            if (gg.isNotEmpty()) dao.updatePlayers(gg)
            if (ss.isNotEmpty()) dao.updateStaffs(ss)
            _notice.value = "Ingaggi a 1: ${gg.size} giocatori e ${ss.size} dello staff (${t.name})."
        }
    }

    fun addPlayer() {
        if (bloccatoDaChiusura()) return
        viewModelScope.launch(gestoreErrori) {
            val t = selectedTeam.value ?: return@launch
            dao.insertPlayer(Attr.fill(Player(teamId = t.id, name = "Nuovo giocatore", role = "C", age = 22,
                overall = 60, morale = 70, salary = 50_000, nationality = t.nazione.ifEmpty { "Italia" }), kotlin.random.Random))
        }
    }

    fun renew(p: Player, years: Int, bonusGol: Boolean = false, rescissoria: Boolean = false) {
        viewModelScope.launch(gestoreErrori) {
            if (p.morale < 40) {
                _notice.value = "${p.name} rifiuta di rinnovare (morale basso)."
                return@launch
            }
            // Clausole concesse in cambio di uno sconto sull'ingaggio: bonus gol raddoppiato (-6%), rescissoria (-8%)
            var wage = Progression.wage(p)
            if (bonusGol) {
                wage = wage * 94 / 100
                val base = maxOf(p.salary, 100_000L)
                val c = dao.clausoleOnce().firstOrNull { it.playerId == p.id } ?: Clausola(p.id, p.teamId, base / 2, base / 2, base, base / 2)
                dao.upsertClausole(listOf(c.copy(bonusGol = c.bonusGol * 2)))
            }
            if (rescissoria) {
                wage = wage * 92 / 100
                dao.setStato(Stato("resc_${p.id}", (Market.value(p) * 3).toString()))
            } else dao.setStato(Stato("resc_${p.id}", ""))
            dao.updatePlayer(p.copy(contract = years, salary = wage))
            _notice.value = "${p.name} ha rinnovato per $years anni a ${money(wage)} l'anno" +
                (if (bonusGol) ", con bonus gol doppio" else "") + (if (rescissoria) " e clausola rescissoria" else "") + "."
        }
    }

    /** Coreografia degli ultras: costa 15.000 € e carica l'atmosfera della prossima partita in casa. */
    fun coreografia() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val t = selectedTeam.value ?: return@launch
            val tt = dao.team(t.id)
            if (dao.stato("coreo") == "1") { _notice.value = "La coreografia è già pronta."; return@launch }
            if (tt.budget < 15_000L) { _notice.value = "Budget insufficiente per la coreografia."; return@launch }
            dao.updateTeam(tt.copy(budget = tt.budget - 15_000L))
            registra(tt.id, "Coreografia ultras", -15_000L, tt.budget - 15_000L)
            dao.setStato(Stato("coreo", "1"))
            aggiornaExtra()
            _notice.value = "🎆 Coreografia pronta per la prossima partita in casa."
        }
    }

    /** Clausole rescissorie: a fine stagione un club può pagarle e portarsi via un giocatore forte. */
    private suspend fun rescissorie(meId: Long, budget: Long, rng: kotlin.random.Random, note: MutableList<String>): Long {
        val rosa = dao.playersOnce(meId)
        var incasso = 0L
        val altre = dao.allTeams().filter { it.id != meId && it.nazione == dao.team(meId).nazione && !AllStar.isAllStar(it) }
        for (p in rosa) {
            val clausola = dao.stato("resc_${p.id}")?.toLongOrNull() ?: continue
            if (p.overall >= 57 && altre.isNotEmpty() && rng.nextDouble() < 0.2) {
                dao.updatePlayer(p.copy(teamId = altre[rng.nextInt(altre.size)].id, starter = false))
                incasso += clausola
                registra(meId, "Rescissoria: ${p.name}", clausola, budget + incasso)
                note += "${p.name} se ne va pagando la clausola rescissoria: incassi ${money(clausola)}."
            }
            dao.setStato(Stato("resc_${p.id}", ""))
        }
        return incasso
    }

    val goals: StateFlow<List<Goal>> =
        combine(selectedTeam, _season) { t, s -> t to s }
            .flatMapLatest { (t, s) -> if (t == null) flowOf(emptyList()) else dao.goals(key(t), s) }
            .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Senza i giocatori All Star: non si possono ingaggiare, cercare né confrontare
    val allPlayers: StateFlow<List<Player>> =
        combine(osserva("players") { dao.allPlayers() }, teams) { ps, ts ->
            val asIds = ts.filter { AllStar.isAllStar(it) }.map { it.id }.toSet()
            ps.filter { it.teamId !in asIds }
        }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ---- Staff: allenatore e preparatore della tua squadra ----
    val staff: StateFlow<List<Staff>> =
        selectedTeam.flatMapLatest { t ->
            if (t == null) flowOf(emptyList()) else dao.staffOf(t.id)
        }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _candidates = MutableStateFlow(Staffing.candidates(kotlin.random.Random.Default))
    val candidates: StateFlow<List<Staff>> = _candidates

    // Scala degli stipendi dello staff in base alla categoria del club (vedi Staffing.scalaCategoria)
    private val _scalaStipendi = MutableStateFlow(1.0)
    val scalaStipendi: StateFlow<Double> = _scalaStipendi
    private var candidatiScalati = false

    private suspend fun scalaDi(me: Team): Double {
        val media = dao.playersOnce(me.id).map { it.overall }.average().takeIf { !it.isNaN() } ?: 40.0
        return Staffing.scalaCategoria(media).also { _scalaStipendi.value = it }
    }

    private suspend fun nuoviCandidati(me: Team) {
        val sc = scalaDi(me)
        _candidates.value = senzaGiaVisti(me.id, Staffing.candidates(kotlin.random.Random.Default, 2, sc) +
            Staffing.candidatiOsservatori(kotlin.random.Random.Default, 3, sc) +
            Staffing.candidatiFondamentali(kotlin.random.Random.Default, 2, sc))
    }

    fun refreshCandidates() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) { selectedTeam.value?.let { nuoviCandidati(it) } }
    }

    /** Corso di formazione pagato dal club: l'abilità sale un po', una volta a stagione per persona. */
    fun faiCorso(s: Staff) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val chiave = "corso_staff_${_season.value}"
            val fatti = decodeIds(dao.stato(chiave))
            if (s.id in fatti) { _notice.value = "${s.name} ha già fatto un corso questa stagione."; return@launch }
            if (s.skill >= 95) { _notice.value = "${s.name} è già al massimo."; return@launch }
            val costo = Staffing.costoCorso(s.skill, scalaDi(me))
            val tt = dao.team(me.id)
            if (tt.budget < costo) { _notice.value = "Budget insufficiente per il corso (${money(costo)})."; return@launch }
            dao.updateTeam(tt.copy(budget = tt.budget - costo))
            registra(tt.id, "Corso di formazione: ${s.name}", -costo, tt.budget - costo)
            val nuova = (s.skill + Staffing.guadagnoCorso(s.skill)).coerceAtMost(95)
            dao.updateStaffs(listOf(s.copy(skill = nuova)))
            if (s.role == Staffing.SCOUT) syncScoutSkill(me.id) else syncTeamSkill(me.id, s.role, nuova)
            dao.setStato(Stato(chiave, (fatti + s.id).joinToString(";")))
            _notice.value = "${s.name} ha fatto il corso (${money(costo)}): abilità $nuova."
        }
    }

    /** Corso per tutto lo staff che non lo ha ancora fatto in questa stagione, in ordine, finché il budget regge. */
    fun faiCorsiATutti() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val chiave = "corso_staff_${_season.value}"
            var fatti = decodeIds(dao.stato(chiave))
            val scala = scalaDi(me)
            var tt = dao.team(me.id)
            var n = 0; var speso = 0L; var saltati = mutableListOf<String>()
            for (s in dao.staffOnce(me.id).sortedBy { it.skill }) {
                if (s.id in fatti || s.skill >= 95) continue
                val costo = Staffing.costoCorso(s.skill, scala)
                if (tt.budget < costo) { saltati += s.name; continue }
                tt = tt.copy(budget = tt.budget - costo)
                registra(tt.id, "Corso di formazione: ${s.name}", -costo, tt.budget)
                val nuova = (s.skill + Staffing.guadagnoCorso(s.skill)).coerceAtMost(95)
                dao.updateStaffs(listOf(s.copy(skill = nuova)))
                if (s.role == Staffing.SCOUT) syncScoutSkill(me.id) else syncTeamSkill(me.id, s.role, nuova)
                fatti = fatti + s.id; n++; speso += costo
            }
            dao.updateTeam(tt)
            dao.setStato(Stato(chiave, fatti.joinToString(";")))
            _notice.value = when {
                n == 0 && saltati.isEmpty() -> "Tutto lo staff ha già fatto il corso questa stagione."
                saltati.isEmpty() -> "Corso fatto a $n figure: ${money(speso)} in totale."
                else -> "Corso fatto a $n figure (${money(speso)}). Budget insufficiente per: ${saltati.joinToString(", ")}."
            }
        }
    }

    /** Rinnovo automatico dello staff: a fine contratto (fine stagione) rinnova per 3 anni. Salvato nel database della carriera. */
    val rinnovoAutoStaff: StateFlow<Boolean> = osserva("stato") {
        selectedTeam.value != null && dao.stato("rinnovo_auto_staff") == "1"
    }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    fun impostaRinnovoAutoStaff(on: Boolean) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) { dao.setStato(Stato("rinnovo_auto_staff", if (on) "1" else "")) }
    }

    // ---- Delega allo staff ----
    val delegati: StateFlow<Set<String>> = osserva("stato") { Delega.decode(dao.stato(Delega.KEY)) }
        .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    /** Accende o spegne la delega di [ruoli]; chi viene acceso lavora subito. */
    fun impostaDelega(ruoli: Set<String>, on: Boolean) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val ora = Delega.decode(dao.stato(Delega.KEY))
            dao.setStato(Stato(Delega.KEY, Delega.encode(if (on) ora + ruoli else ora - ruoli)))
            if (on) {
                eseguiDeleghe()
                _notice.value = "Delega attiva: quello che fa lo staff arriva nella posta."
            }
        }
    }

    /** I delegati svolgono i loro compiti. Un messaggio in posta riassume cosa hanno fatto. */
    private suspend fun eseguiDeleghe() {
        val attivi = Delega.decode(dao.stato(Delega.KEY))
        if (attivi.isEmpty()) return
        val id = selectedTeam.value?.id ?: return
        val staff = dao.staffOnce(id)
        val oggi = oggiEpoch()
        val rng = kotlin.random.Random.Default
        val fatto = ArrayList<String>()
        fun ha(r: String) = r in attivi && staff.any { it.role == r }
        suspend fun paga(costo: Long, cosa: String): Boolean {
            val t = dao.team(id)
            if (costo > t.budget) return false
            dao.updateTeam(t.copy(budget = t.budget - costo))
            registra(id, cosa, -costo, t.budget - costo)
            return true
        }

        if (ha(Staffing.PSICOLOGO)) {
            var st = statoPsi()
            for (pb in st.problemi) {
                if ((st.attesa[pb.chiave] ?: 0) > 0) continue
                if (!paga(Psicologo.costoSeduta(st.skill, pb.tipo), "Psicologo (delega): ${pb.tipo.azione.lowercase()}")) break
                val rosa = dao.playersOnce(id)
                val es = Psicologo.seduta(pb, rosa, st.skill, rng)
                var mente = st.mente
                es.mente.forEach { (pid, a, q) -> rosa.firstOrNull { it.id == pid }?.let { mente = Mente.aggiungi(mente, it, a, q) } }
                dao.setStato(Stato(Mente.KEY, Mente.encode(mente)))
                dao.updatePlayers(rosa.filter { it.id in es.morale }.map { it.copy(morale = (it.morale + es.morale.getValue(it.id)).coerceIn(0, 100)) })
                if (es.clima != 0) dao.setStatoInt(StatoKeys.CLIMA, (st.clima + es.clima).coerceIn(0, 100))
                dao.setStatoInt("psi_interventi", dao.statoInt("psi_interventi") + 1)
                segnaCd(pb.chiave)
                fatto += "Psicologo: ${es.testo}"
                st = statoPsi()
            }
            val ultimo = dao.stato("delega_psi_lavoro")?.toLongOrNull()
            if (ultimo == null || oggi - ultimo >= 7) {
                val p = dao.playersOnce(id).filter { (st.attesa["lav_${it.id}"] ?: 0) <= 0 }.minByOrNull { Mente.valori(it, st.mente).min() }
                if (p != null && paga(Psicologo.costoLavoro(st.skill), "Psicologo (delega): lavoro su ${p.name}")) {
                    val v = Mente.valori(p, st.mente)
                    val a = Mente.Attr.values().minByOrNull { v[it.ordinal] }!!
                    val q = Psicologo.lavoro(v, a, st.skill, rng)
                    if (q > 0) dao.setStato(Stato(Mente.KEY, Mente.encode(Mente.aggiungi(st.mente, p, a, q))))
                    dao.setStatoInt("psi_interventi", dao.statoInt("psi_interventi") + 1)
                    segnaCd("lav_${p.id}")
                    dao.setStato(Stato("delega_psi_lavoro", oggi.toString()))
                    fatto += "Psicologo: lavoro su ${p.name}" + if (q > 0) " (+$q ${a.nome.lowercase()})" else " (nessun miglioramento)"
                }
            }
        }

        if (ha(Staffing.FISIOTERAPISTA)) {
            val stagione = _season.value
            for (p in dao.playersOnce(id).filter { it.injuredRounds >= Delega.TURNI_OPERAZIONE }) {
                if (dao.stato(Fisio.chiaveOperato(p.id)) == stagione) continue
                if (!paga(Fisio.costoOperazione(p, p.injuredRounds), "Operazione (delega): ${p.name}")) continue
                val (turni, ricaduta) = Fisio.opera(p.injuredRounds, fisioSkill(Staffing.RECUPERO), rng)
                dao.updatePlayers(listOf(p.copy(injuredRounds = turni)))
                dao.setStato(Stato(Fisio.chiaveOperato(p.id), stagione))
                fatto += "Fisio: ${p.name} operato, " + (if (ricaduta) "ricaduta, " else "") + "stop di $turni giorni"
            }
            val sk = fisioSkill(Staffing.PREVENZIONE)
            val daTestare = dao.playersOnce(id).firstOrNull { it.starter && it.injuredRounds == 0 && dao.stato(Fisio.chiaveTest(it.id)).isNullOrEmpty() }
            if (daTestare != null && paga(Fisio.costoTest(sk), "Test fisico (delega): ${daTestare.name}")) {
                val esito = Fisio.esegui(daTestare, sk, rng)
                dao.setStato(Stato(Fisio.chiaveTest(daTestare.id), esito))
                fatto += "Fisio: ${daTestare.name}, ${Fisio.testo(esito)}"
            }
        }

        if (ha(Staffing.PREPARATORE)) {
            dao.setStato(Stato(PreparatoreCapo.KEY_AUTO, "1"))
            val coppie = Analisi.riposo(dao.playersOnce(id), Disciplina.decode(dao.stato("squal")).keys)
            coppie.forEach { (esce, entra) ->
                dao.updatePlayer(esce.copy(starter = false))
                dao.updatePlayer(entra.copy(starter = true))
            }
            if (coppie.isNotEmpty()) fatto += "Preparatori: riposo " + coppie.joinToString(", ") { "${it.first.name} → ${it.second.name}" }
        }

        if (ha(Staffing.ASSISTENTE)) {
            val kAmich = "delega_amich_${_season.value}"
            if (dao.stato(kAmich) != "1") {
                dao.setStato(Stato(kAmich, "1"))
                delegaAmichevoli()
                fatto += "Vice: organizza le amichevoli"
            }
            val ultimo = dao.stato("intesa_allen_$id")?.toLongOrNull()
            if (ultimo == null || oggi - ultimo >= Intesa.GIORNI_ALLENAMENTO) {
                val rosa = dao.playersOnce(id)
                val xi = Lineup.resolve(rosa, _formation.value).xi.map { it.id to it.role }
                val k = Intesa.chiave(id)
                val m = Intesa.allenamento(Intesa.decode(dao.stato(k)), xi, oggi)
                dao.setStato(Stato(k, Intesa.encode(Intesa.pulisci(m, rosa.map { it.id }.toSet(), oggi))))
                dao.setStato(Stato("intesa_allen_$id", oggi.toString()))
                fatto += "Vice: allenamento di intesa"
            }
        }

        if (ha(Staffing.TUTTOFARE)) {
            val cura = Delega.curaPrato(dao.statoInt(Prato.KEY))
            if (cura != dao.statoInt(Prato.KEY_CURA)) {
                dao.setStatoInt(Prato.KEY_CURA, cura, 0, 2)
                fatto += "Giardiniere: cura del prato ${Prato.CURE[cura].lowercase()}"
            }
        }

        if (ha(Staffing.SCOUT)) {
            val inMissione = dao.missionsOnce().map { it.staffId }.toSet()
            staff.filter { it.role == Staffing.SCOUT && it.id !in inMissione }.forEach { s ->
                val area = Missioni.AREE.random(rng).nome
                val giornate = Missioni.durata(s.skill)
                dao.saveMissions(listOf(ScoutMission(teamId = id, staffId = s.id, area = area, giornate = Missioni.inGiorni(giornate * 7))))
                fatto += "Osservatore ${s.name}: parte per $area"
            }
        }

        if (ha(Staffing.TECNICO)) {
            val rosa = dao.playersOnce(id)
            val vivi = rosa.map { it.id }.toSet()
            val m = Fondamentali.decode(dao.stato(Fondamentali.KEY)).mapValues { e -> e.value.filter { it in vivi } }.toMutableMap()
            var presi = 0
            staff.filter { it.role == Staffing.TECNICO }.forEach { all ->
                val gia = m[all.specialita].orEmpty()
                val occupati = m.values.flatten().toSet()
                val nuovi = rosa.filter { it.id !in occupati && it.role != "P" }.sortedBy { it.age }
                    .take((Fondamentali.posti(all.skill) - gia.size).coerceAtLeast(0)).map { it.id }
                if (nuovi.isNotEmpty()) { m[all.specialita] = gia + nuovi; presi += nuovi.size }
            }
            if (presi > 0) {
                dao.setStato(Stato(Fondamentali.KEY, Fondamentali.encode(m)))
                fatto += "Fondamentali: $presi giocatori assegnati"
            }
        }

        if (fatto.isNotEmpty()) salvaPosta(listOf(Posta.Messaggio(oggi, Posta.Cat.STAFF, "Staff delegato · " + fatto.joinToString(" · "), "DELEGA")))
    }

    // ---- Annunci per lo staff: pubblichi, rispondono gli interessati, le risposte si rinnovano ogni mese ----
    val annunci: StateFlow<List<Annunci.Annuncio>> = osserva("stato") {
        val t = selectedTeam.value
        if (t == null) emptyList() else Annunci.decodeAnnunci(dao.stato(Annunci.KEY_ANNUNCI + t.id))
    }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val candidatiAnnunci: StateFlow<List<Staff>> = osserva("stato") {
        val t = selectedTeam.value
        if (t == null) emptyList() else Annunci.decodeCand(dao.stato(Annunci.KEY_CAND + t.id))
    }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Posto da cercare scelto altrove (es. toccando "Allenatore in seconda" nella rosa): la schermata Staff propone l'annuncio. */
    val staffFocus = MutableStateFlow<Staffing.Posto?>(null)

    private suspend fun meseChiave(): String = (calcolaGiorno()?.oggi ?: java.time.LocalDate.now()).let { "${it.year}-${it.monthValue}" }

    /** Risposte agli annunci; [nuove] = nuova pubblicazione (persone casuali). Chi è già nel tuo staff non risponde. */
    private suspend fun generaRisposte(me: Team, lista: List<Annunci.Annuncio>, nuove: Boolean = false): List<Staff> {
        val mese = meseChiave()
        val media = dao.playersOnce(me.id).map { it.overall }.average().takeIf { !it.isNaN() } ?: 40.0
        val f = Annunci.fascino(media, me.budget)
        val sc = scalaDi(me)
        return senzaGiaVisti(me.id, lista.flatMap { a ->
            if (nuove) Annunci.risposte(me.id, a, mese, f, sc, kotlin.random.Random.Default) else Annunci.risposte(me.id, a, mese, f, sc)
        })
    }

    /** Chi è stato nel tuo staff (anche licenziato o sostituito): chiave `staff_storico_<squadra>`, nomi separati da `|`. */
    private suspend fun storicoStaff(teamId: Long): Set<String> =
        dao.stato("staff_storico_$teamId")?.split('|')?.filter { it.isNotBlank() }?.toSet() ?: emptySet()

    private suspend fun ricordaStaff(teamId: Long, nomi: List<String>) {
        val tutti = storicoStaff(teamId) + nomi.filter { it.isNotBlank() }
        dao.setStato(Stato("staff_storico_$teamId", tutti.joinToString("|")))
    }

    /** Candidati con nomi mai visti nel tuo staff (attuale o passato) né ripetuti tra loro: chi coincide prende un nome nuovo. */
    private suspend fun senzaGiaVisti(teamId: Long, lista: List<Staff>): List<Staff> {
        val esclusi = (storicoStaff(teamId) + dao.staffOnce(teamId).map { it.name }).toMutableSet()
        return lista.map { c ->
            val n = if (c.name in esclusi) it.androcalcio.engine.NomiStaff.nuovo(kotlin.random.Random.Default, esclusi) else c.name
            esclusi += n
            if (n == c.name) c else c.copy(name = n)
        }
    }

    /** Pubblica un annuncio per un posto: costa poco e le risposte arrivano subito. Con [altri] aggiunge una nuova decina a un annuncio già attivo. */
    fun pubblicaAnnuncio(role: String, spec: String, altri: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val a = Annunci.Annuncio(role, spec)
            val att = Annunci.decodeAnnunci(dao.stato(Annunci.KEY_ANNUNCI + me.id))
            val esiste = att.any { it.chiave == a.chiave }
            if (esiste && !altri) { _notice.value = "Hai già un annuncio per ${a.nome.lowercase()}."; return@launch }
            if (me.budget < Annunci.COSTO) { _notice.value = "Budget insufficiente per l'annuncio (${money(Annunci.COSTO)})."; return@launch }
            dao.updateTeam(me.copy(budget = me.budget - Annunci.COSTO))
            if (!esiste) dao.setStato(Stato(Annunci.KEY_ANNUNCI + me.id, Annunci.encodeAnnunci(att + a)))
            val prima = Annunci.decodeCand(dao.stato(Annunci.KEY_CAND + me.id))
            val rispo = generaRisposte(me, listOf(a), nuove = true)
            dao.setStato(Stato(Annunci.KEY_CAND + me.id, Annunci.encodeCand(prima + rispo)))
            dao.setStato(Stato(Annunci.KEY_MESE + me.id, meseChiave()))
            _notice.value = if (rispo.isEmpty()) "Annuncio pubblicato per ${a.nome.lowercase()}: nessuno ha risposto, riprova il mese prossimo."
                else "Annuncio pubblicato: ${rispo.size} ${if (rispo.size == 1) "risposta" else "risposte"} per ${a.nome.lowercase()}."
        }
    }

    fun ritiraAnnuncio(a: Annunci.Annuncio) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val att = Annunci.decodeAnnunci(dao.stato(Annunci.KEY_ANNUNCI + me.id)).filter { it.chiave != a.chiave }
            dao.setStato(Stato(Annunci.KEY_ANNUNCI + me.id, Annunci.encodeAnnunci(att)))
            val cand = Annunci.decodeCand(dao.stato(Annunci.KEY_CAND + me.id)).filter { !(it.role == a.role && it.specialita == a.specialita) }
            dao.setStato(Stato(Annunci.KEY_CAND + me.id, Annunci.encodeCand(cand)))
        }
    }

    /** Ogni nuovo mese i candidati cambiano: chi non è stato assunto se ne va e arrivano nuove risposte. */
    fun aggiornaCandidatiStaff() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            if (!candidatiScalati) { candidatiScalati = true; nuoviCandidati(me) }
            val mese = meseChiave()
            if (dao.stato(Annunci.KEY_MESE + me.id) == mese) return@launch
            val att = Annunci.decodeAnnunci(dao.stato(Annunci.KEY_ANNUNCI + me.id))
            dao.setStato(Stato(Annunci.KEY_CAND + me.id, Annunci.encodeCand(generaRisposte(me, att))))
            dao.setStato(Stato(Annunci.KEY_MESE + me.id, mese))
        }
    }

    private suspend fun consumaCandidato(me: Team, c: Staff) {
        val cand = Annunci.decodeCand(dao.stato(Annunci.KEY_CAND + me.id))
        dao.setStato(Stato(Annunci.KEY_CAND + me.id, Annunci.encodeCand(cand.filter { !(it.name == c.name && it.role == c.role && it.specialita == c.specialita) })))
        if (c.role != Staffing.SCOUT) {
            val att = Annunci.decodeAnnunci(dao.stato(Annunci.KEY_ANNUNCI + me.id)).filter { !(it.role == c.role && it.specialita == c.specialita) }
            dao.setStato(Stato(Annunci.KEY_ANNUNCI + me.id, Annunci.encodeAnnunci(att)))
            val resto = Annunci.decodeCand(dao.stato(Annunci.KEY_CAND + me.id)).filter { !(it.role == c.role && it.specialita == c.specialita) }
            dao.setStato(Stato(Annunci.KEY_CAND + me.id, Annunci.encodeCand(resto)))
        }
    }

    /** Rinnovo del contratto di un membro dello staff: scegli gli anni, l'ingaggio dipende da bravura e durata. */
    fun rinnovaStaff(s: Staff, anni: Int) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value
            // 16/12: la memoria dei trofei fa restare lo staff più volentieri (sconto fino al 15%)
            val sconto = (dao.stato("trofei_sconto_staff")?.toIntOrNull() ?: 0).coerceIn(0, 15)
            val base = Annunci.nuovoIngaggio(s, anni, if (me != null) scalaDi(me) else 1.0)
            val nuovo = s.copy(contract = anni, salary = base * (100 - sconto) / 100)
            dao.updateStaffs(listOf(nuovo))
            _notice.value = "${s.name} rinnova per $anni ${if (anni == 1) "anno" else "anni"}: ${money(nuovo.salary)} l'anno."
        }
    }

    /** Assume un candidato: sostituisce chi occupava già quel ruolo. Lo stipendio si paga a fine stagione. */
    fun hire(c: Staff) {
        viewModelScope.launch(gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            if (c.role == Staffing.SCOUT) {
                if (dao.staffOnce(me.id).count { it.role == Staffing.SCOUT } >= Staffing.MAX_OSSERVATORI) {
                    _notice.value = "Hai già ${Staffing.MAX_OSSERVATORI} osservatori: licenziane uno per assumerne un altro."
                    return@launch
                }
                dao.addStaff(c.copy(id = 0, teamId = me.id))
                ricordaStaff(me.id, listOf(c.name))
                syncScoutSkill(me.id)
                consumaCandidato(me, c)
                _candidates.value = _candidates.value - c
                _notice.value = "${c.name} ingaggiato come osservatore. Stipendio ${money(c.salary)} l'anno, pagato a fine stagione."
                return@launch
            }
            val old = dao.staffOnce(me.id).filter { it.role == c.role && it.specialita == c.specialita }
            if (old.isNotEmpty()) dao.deleteStaffs(old)
            dao.addStaff(c.copy(id = 0, teamId = me.id))
            ricordaStaff(me.id, old.map { it.name } + c.name)
            syncTeamSkill(me.id, c.role, c.skill)
            consumaCandidato(me, c)
            _candidates.value = _candidates.value - c
            val sost = old.firstOrNull()?.let { " Sostituisce ${it.name}." } ?: ""
            _notice.value = "${c.name} ingaggiato come ${Staffing.roleName(c.role, c.specialita).lowercase()}.$sost " +
                "Stipendio ${money(c.salary)} l'anno, pagato a fine stagione."
        }
    }

    fun fire(s: Staff) {
        viewModelScope.launch(gestoreErrori) {
            dao.deleteStaffs(listOf(s))
            ricordaStaff(s.teamId, listOf(s.name))
            dao.deleteMissions(dao.missionsOnce().filter { it.staffId == s.id })
            syncTeamSkill(s.teamId, s.role, Staffing.VUOTO)
            _notice.value = "${s.name} è stato licenziato."
        }
    }

    /** Vivaio e scout leggono le abilità del club: assumere le aggiorna, lasciare il ruolo vuoto le riporta a VUOTO. */
    private suspend fun syncTeamSkill(teamId: Long, role: String, skill: Int) {
        val t = dao.team(teamId)
        when (role) {
            Staffing.GIOVANILI -> dao.updateTeam(t.copy(youthCoachSkill = skill))
            Staffing.SCOUT -> syncScoutSkill(teamId)
        }
    }

    /** Fine stagione: età, crescita, ritiri, contratti, bilancio; nuova stagione. */
    /** Supplementari e rigori per le partite di coppa giocate in parità (una sola volta per partita). */
    private suspend fun finalizeCup(nazione: String, s: String, rng: kotlin.random.Random): List<MatchResult> =
        finalizeKey(Cup.key(nazione), s, rng)

    /** Per ogni squadra delle partite date: quanti Cinici ci sono tra i suoi cinque rigoristi (migliori per ri, portiere escluso). */
    private suspend fun ciniciRigori(partite: List<MatchResult>): Map<Long, Int> =
        partite.flatMap { listOf(it.homeTeamId, it.awayTeamId) }.distinct().associateWith { id ->
            dao.playersOnce(id).filter { it.role != "P" }.sortedByDescending { it.ri }.take(5)
                .count { Tratti.cinico(it) }
        }

    /** Come finalizeCup, per una qualunque chiave di competizione a eliminazione (coppa o supercoppa). */
    private suspend fun finalizeKey(key: String, s: String, rng: kotlin.random.Random): List<MatchResult> {
        val all = dao.matchesOnce(key, s)
        val cin = ciniciRigori(all.filter { it.played && it.homePens < 0 })
        val changed = all.filter { it.played && it.homePens < 0 }.mapNotNull { m ->
            Cup.finalize(m, all, rng, cin).takeIf { it != m }
        }
        if (changed.isNotEmpty()) dao.updateMatches(changed)
        return changed
    }

    /** Partita di campionato simulata in chiusura stagione (fuori da closeSeason, che è al limite di dimensione). */
    private suspend fun simChiusura(
        h: Team, a: Team, me: Team, hx: List<Player>, ax: List<Player>, hb: List<Player>?, ab: List<Player>?,
        staffBy: Map<Long, List<Staff>>
    ): MatchReport = MatchEngine.simulate(
        h, hx, a, ax,
        if (h.id == me.id) _formation.value else schemaInPartita(h.id, kotlin.random.Random.Default),
        if (a.id == me.id) _formation.value else schemaInPartita(a.id, kotlin.random.Random.Default),
        Staffing.skill(staffBy, h.id, Staffing.ALLENATORE),
        Staffing.skill(staffBy, a.id, Staffing.ALLENATORE),
        homeMent = if (h.id == me.id) _mentality.value else null,
        awayMent = if (a.id == me.id) _mentality.value else null,
        homeBench = hb, awayBench = ab,
        homePress = if (h.id == me.id) _pressing.value else null,
        awayPress = if (a.id == me.id) _pressing.value else null,
        homeLine = if (h.id == me.id) _line.value else null,
        awayLine = if (a.id == me.id) _line.value else null,
        homeStile = if (h.id == me.id) null else Staffing.stile(staffBy, h.id),
        awayStile = if (a.id == me.id) null else Staffing.stile(staffBy, a.id),
        homePiano = if (h.id == me.id) _piano.value else pianoAi(h, hx, staffBy, grandi()),
        awayPiano = if (a.id == me.id) _piano.value else pianoAi(a, ax, staffBy, grandi())
    )

    /** Simula una partita di coppa in chiusura stagione: stesse regole delle giornate di campionato. */
    private suspend fun simCupMatch(
        h: Team, a: Team, me: Team, cache: HashMap<Long, List<Player>>,
        staffBy: Map<Long, List<Staff>>, rng: kotlin.random.Random
    ): MatchReport {
        val formations = Formation.values()
        fun xi(id: Long) = cache[id].orEmpty().let {
            if (id == me.id) Lineup.resolve(it, _formation.value).xi else Medical.available(it)
        }
        fun bench(id: Long, xi: List<Player>) =
            if (id == me.id) Medical.available(cache[id].orEmpty()) - xi.toSet() else null
        val hx = xi(h.id); val ax = xi(a.id)
        val r = MatchEngine.simulate(
            h, hx, a, ax,
            if (h.id == me.id) _formation.value else schemaInPartita(h.id, kotlin.random.Random.Default),
            if (a.id == me.id) _formation.value else schemaInPartita(a.id, kotlin.random.Random.Default),
            Staffing.skill(staffBy, h.id, Staffing.ALLENATORE),
            Staffing.skill(staffBy, a.id, Staffing.ALLENATORE),
            homeMent = if (h.id == me.id) _mentality.value else null,
            awayMent = if (a.id == me.id) _mentality.value else null,
            homeBench = bench(h.id, hx), awayBench = bench(a.id, ax),
            homePress = if (h.id == me.id) _pressing.value else null,
            awayPress = if (a.id == me.id) _pressing.value else null,
            homeLine = if (h.id == me.id) _line.value else null,
            awayLine = if (a.id == me.id) _line.value else null,
            homeStile = if (h.id == me.id) null else Staffing.stile(staffBy, h.id),
            awayStile = if (a.id == me.id) null else Staffing.stile(staffBy, a.id),
            homePiano = if (h.id == me.id) _piano.value else pianoAi(h, hx, staffBy, grandi()),
            awayPiano = if (a.id == me.id) _piano.value else pianoAi(a, ax, staffBy, grandi()),
            rng = rng
        )
        cache[h.id] = Medical.afterMatch(cache[h.id] ?: emptyList(), r.homePlayed,
            Staffing.cura(staffBy, h.id), rng,
            planFor(h.id, me.id), Staffing.skill(staffBy, h.id, Staffing.ALLENATORE))
            .also { accrueInsurance(h.id, cache[h.id] ?: emptyList(), it) }
        cache[a.id] = Medical.afterMatch(cache[a.id] ?: emptyList(), r.awayPlayed,
            Staffing.cura(staffBy, a.id), rng,
            planFor(a.id, me.id), Staffing.skill(staffBy, a.id, Staffing.ALLENATORE))
            .also { accrueInsurance(a.id, cache[a.id] ?: emptyList(), it) }
        return r
    }

    /**
     * Numeri di maglia di inizio stagione, per tutte le squadre. Chi ha già un numero lo mantiene.
     * Restituisce la nota da mostrare: chi li ha assegnati (allenatore in seconda o società).
     */
    private suspend fun assegnaNumeri(meId: Long): String {
        val ritirati = Storia.decodeBandiere(dao.stato("storia_hall")).filter { Storia.magliaRitirata(it) }.map { it.numero }.toSet()
        val updated = dao.allPlayers().groupBy { it.teamId }.flatMap { (tid, ps) ->
            val nums = ShirtNumbers.assign(ps, if (tid == meId) ritirati else emptySet())
            ps.filter { nums[it.id] != it.numero }.map { it.copy(numero = nums[it.id] ?: 0) }
        }
        if (updated.isNotEmpty()) dao.updatePlayers(updated)
        val vice = meId != 0L && dao.staffOnce(meId).any { it.role == Staffing.ASSISTENTE }
        return if (vice) "I numeri di maglia li ha assegnati l'allenatore in seconda."
        else "Senza allenatore in seconda, i numeri di maglia li ha assegnati la società."
    }

    /** Rosa dopo la fine della stagione: crescita, ritiri (con ricambio dal vivaio sullo stesso ID), contratti. */
    private class RosaFineStagione(
        val updated: ArrayList<Player>, val removed: ArrayList<Player>, val added: ArrayList<Player>,
        val leavers: ArrayList<String>, val ritirati: ArrayList<Player>, val declino: MutableSet<Long>
    )

    private fun rinnovaRosa(
        t: Team, me: Team, rng: kotlin.random.Random, r: RosaFineStagione, byTeam: Map<Long, List<Player>>,
        staffBy: Map<Long, List<Staff>>, bonusMio: Int, prelazioneIds: Set<Long>, inferiori: Map<String, List<Team>>
    ): List<Player> {
        val updated = r.updated; val removed = r.removed; val added = r.added
        val leavers = r.leavers; val ritirati = r.ritirati; val declino = r.declino
        val primeDiv = CoppeEuropee.PRIME_DIVISIONI
        val keep = ArrayList<Player>()
        val ritiratiPrima = ritirati.size
        (byTeam[t.id] ?: emptyList()).forEach { p ->
            val a = Progression.advance(p, rng, Staffing.skill(staffBy, t.id, Staffing.ALLENATORE),
                if (t.id == me.id) bonusMio else 0,
                mentore = Mentori.bonus(p, byTeam[t.id] ?: emptyList()))
            val infortunioGrave = p.age >= 33 && p.injuredRounds >= 20 * Infortuni.SETTIMANA && a.id !in declino   // 20 giornate = 140 giorni (lavoro 111)
            val scendeDiCategoria = infortunioGrave && t.campionato == primeDiv[t.nazione] &&
                inferiori[t.nazione].orEmpty().isNotEmpty() && rng.nextBoolean()
            when {
                a.age >= Progression.retireAge(a) || (a.id in declino && a.contract <= 0) -> {
                    removed += p; ritirati += p; declino -= p.id
                    if (t.id == me.id) leavers += "${p.name} (ritiro)"
                }
                scendeDiCategoria -> {
                    val dest = inferiori[t.nazione].orEmpty().random(rng)
                    val f = a.copy(teamId = dest.id, contract = rng.nextInt(1, 3), salary = (a.salary / 3).coerceAtLeast(30_000L))
                    updated += f; declino += f.id
                    if (t.id == me.id) leavers += "${p.name} (infortunio grave: scende in ${dest.campionato})"
                    if (dest.id == me.id) avviso("${p.name} arriva da una categoria superiore dopo un infortunio grave: 1-2 anni, poi si ritira.")
                }
                infortunioGrave -> {
                    removed += p; ritirati += p
                    if (t.id == me.id) leavers += "${p.name} (ritiro per infortunio)"
                }
                a.contract <= 0 && t.id == me.id && a.id in prelazioneIds && a.age <= SquadraB.ETA_MAX -> {
                    // Prelazione sul satellite: contratto in scadenza, rinnovo automatico di 3 anni allo stesso ingaggio
                    val f = a.copy(contract = 3)
                    updated += f; keep += f
                    avviso("Prelazione: ${p.name} (satellite) resta con te per 3 anni, stesso ingaggio.")
                }
                a.contract <= 0 && t.id == me.id -> {
                    removed += p
                    leavers += "${p.name} (contratto scaduto)"
                }
                else -> {
                    val f = if (a.contract <= 0) Progression.renewAI(a, rng) else a
                    updated += f
                    keep += f
                }
            }
        }
        // Chi si è ritirato viene sostituito da un giovane del vivaio dello stesso ruolo, con lo stesso ID
        val loro = ritirati.drop(ritiratiPrima)
        loro.forEach { r -> added += Progression.newYoung(t, rng, false, r.role).copy(id = r.id) }
        val noKeeper = keep.none { it.role == "P" } && loro.none { it.role == "P" }
        repeat((16 - keep.size - loro.size).coerceAtLeast(0)) { i ->
            added += Progression.newYoung(t, rng, i == 0 && noKeeper)
        }
        return keep
    }

    /** Bonus di rendimento di fine stagione: aggiorna le clausole e restituisce quanto paga ogni club. */
    private suspend fun pagaClausole(
        s: String, teamsNow: List<Team>, byTeam: Map<Long, List<Player>>, campioni: Set<Long>, coppeVinte: Set<Long>
    ): HashMap<Long, Long> {
        val statAll = dao.statsOf(s).associateBy { it.playerId }
        val clausoleGia = dao.clausoleOnce().associateBy { it.playerId }
        val clauseNuove = ArrayList<Clausola>()
        val pagaSquadra = HashMap<Long, Long>()
        for (t in teamsNow) {
            for (p in byTeam[t.id].orEmpty()) {
                val base = maxOf(p.salary, 100_000L)
                val c = (clausoleGia[p.id] ?: Clausola(p.id, t.id, base / 2, base / 2, base, base / 2)).copy(teamId = t.id)
                clauseNuove += c
                val st = statAll[p.id]
                var pay = 0L
                if ((st?.presenze ?: 0) >= 30) pay += c.bonusPresenze
                if ((st?.gol ?: 0) >= 20) pay += c.bonusGol
                if (t.id in campioni) pay += c.bonusCampionato
                if (t.id in coppeVinte) pay += c.bonusCoppa
                if (pay > 0) pagaSquadra[t.id] = (pagaSquadra[t.id] ?: 0L) + pay
            }
        }
        dao.upsertClausole(clauseNuove)
        return pagaSquadra
    }

    /** I giocatori ritirati lasciano l'ID a un giovane nuovo: cancella tutto ciò che nel gioco era legato a quell'ID. */
    private suspend fun dimenticaGiocatori(ids: Set<Long>) {
        if (ids.isEmpty()) return
        ids.toList().chunked(500).forEach { c ->
            dao.deleteStatsDi(c); dao.deleteGoalsDi(c); dao.deleteConvocazioniDi(c)
            dao.deleteNazionaleStatsDi(c); dao.deleteRosaNazionaleDi(c); dao.deleteReportsDi(c)
        }
        for (k in listOf("capitano", "vicecapitano")) if (dao.stato(k)?.toLongOrNull() in ids) dao.setStato(Stato(k, ""))
        dao.setStato(Stato("preferiti", decodeIds(dao.stato("preferiti")).filter { it !in ids }.joinToString(";")))
        for (k in listOf("squal", "gialli"))
            dao.setStato(Stato(k, Disciplina.encode(Disciplina.decode(dao.stato(k)).filterKeys { it !in ids })))
        dao.setStato(Stato("allen_ind", Training.encodeInd(Training.decodeInd(dao.stato("allen_ind")).filterKeys { it !in ids })))
        dao.setStato(Stato("apparizioni", Giovanili.encodeApparizioni(Giovanili.decodeApparizioni(dao.stato("apparizioni")).filter { it.second !in ids })))
        dao.setStato(Stato(SquadraB.KEY, SquadraB.encode(SquadraB.decode(dao.stato(SquadraB.KEY)).filterKeys { it !in ids })))
        // Voti per stagione: stagione:id:somma:partite
        dao.setStato(Stato("voti", dao.stato("voti").orEmpty().split(";").filter { e ->
            e.isNotBlank() && e.split(":").getOrNull(1)?.toLongOrNull() !in ids }.joinToString(";")))
        val tratti = Tratti.encode().split(";").filter { it.toLongOrNull() !in ids }.joinToString(";")
        Tratti.decode(tratti)
        dao.setStato(Stato("tratti", tratti))
    }

    /** True mentre la stagione si chiude: editor e salvataggio della copia aspettano (la chiusura riscrive giocatori e squadre). */
    private val _chiusura = MutableStateFlow(false)
    val chiusuraInCorso: StateFlow<Boolean> = _chiusura
    private fun bloccatoDaChiusura(): Boolean {
        if (!_chiusura.value) return false
        _notice.value = "Chiusura stagione in corso: attendi qualche secondo e riprova."
        return true
    }

    /** Staff a fine stagione: un anno di contratto in meno; col rinnovo automatico il mio staff in scadenza rinnova per 3 anni. Fuori da closeSeason (limite di dimensione). */
    private suspend fun staffAFineStagione(staffAll: List<Staff>, me: Team): List<Staff> {
        val auto = dao.stato("rinnovo_auto_staff") == "1"
        val scala = scalaDi(me)
        return staffAll.map { s0 ->
            val c = s0.copy(contract = s0.contract - 1)
            if (auto && c.contract <= 0 && c.teamId == me.id) c.copy(contract = 3, salary = Annunci.nuovoIngaggio(c, 3, scala)) else c
        }
    }

    /**
     * Fine stagione (lavoro 97): prima fotografa le classifiche finali, poi chiama closeSeason (che non si tocca).
     * La foto usa lo stesso calcolo di closeSeason (stesse squadre, stesse partite).
     */
    fun chiudiStagione() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            runCatching { fotografaClassifiche() }
            runCatching { preparaChiusuraTv() }
            closeSeason()
            // finita la chiusura (anche dopo i playoff giocati dal vivo) si controlla subito
            _chiusura.first { it }; _chiusura.first { !it }
            runCatching { controllaFineStagione() }
            runCatching { aggiornaTv() }
        }
    }

    private suspend fun fotografaClassifiche() {
        val me = selectedTeam.value ?: return
        val s = _season.value
        val leghe = dao.allTeams().filter { !AllStar.isAllStar(it) }.groupBy { it.nazione to it.campionato }
        val mia = me.nazione to me.campionato
        val foto = LinkedHashMap<String, List<ArchivioClassifiche.Riga>>()
        var partiteMie = 0; var posVista = 0
        for ((k, ts) in leghe) {
            val partite = dao.matchesOnce("${k.first}|${k.second}", s)
            val cl = standings(ts, partite).map { ArchivioClassifiche.Riga(it.team.id, it.team.name, it.pts, it.played) }
            foto["${k.first}|${k.second}"] = if (k == mia) cl else cl.take(3)
            if (k == mia) {
                partiteMie = partite.count { it.played && (it.homeTeamId == me.id || it.awayTeamId == me.id) }
                posVista = standings(ts, partite.filter { !Cup.isCup(it.round) }).indexOfFirst { it.team.id == me.id } + 1
            }
        }
        dao.setStato(Stato(ArchivioClassifiche.PREFISSO + s,
            ArchivioClassifiche.encode(ArchivioClassifiche.Foto(me.id, me.nazione, me.campionato, partiteMie, posVista, foto))))
    }

    /** Alla stagione dopo: confronta la foto con l'Albo d'oro e con il campionato attuale (una volta sola). */
    private suspend fun controllaFineStagione() {
        val anno = prefs.getInt("season_year", 2026)
        val prec = seasonName(anno - 1)
        if (dao.stato(ArchivioClassifiche.CONTROLLATA) == prec) return
        val f = ArchivioClassifiche.decode(dao.stato(ArchivioClassifiche.PREFISSO + prec)) ?: return
        dao.setStato(Stato(ArchivioClassifiche.CONTROLLATA, prec))
        val ora = dao.allTeams().firstOrNull { it.id == f.mioId } ?: return
        val vincitore = dao.albo().first().firstOrNull { it.season == prec && it.nazione == f.nazione && it.competizione == "Campionato ${f.campionato}" }?.vincitore
        val chiavi = dao.allTeams().filter { it.nazione == f.nazione && !AllStar.isAllStar(it) }.groupBy { it.nazione to it.campionato }
        val catena = Divisioni.catena(chiavi.keys) { k -> chiavi.getValue(k).minOf { it.id } }
        val massima = catena.firstOrNull()?.second == f.campionato
        ArchivioClassifiche.controlla(f, prec, vincitore, ora.campionato, massima)?.let { avviso(it) }
    }

    fun closeSeason() {
        if (!_chiusura.compareAndSet(false, true)) return
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            ensureAiStaff(me.id)
            val rng = kotlin.random.Random.Default
            val s = _season.value
            chiudiPrestiti()
            val teamsNow = dao.allTeams().filter { !AllStar.isAllStar(it) }
            val cache = HashMap(dao.allPlayers().groupBy { it.teamId })
            val byTeam = cache
            val leagues = teamsNow.groupBy { it.nazione to it.campionato }
            val formations = Formation.values()
            val staffAll = dao.allStaff()
            val staffBy = staffAll.groupBy { it.teamId }

            // 1) Tutti i campionati: genera il calendario se manca e gioca le partite rimaste
            val finals = HashMap<Pair<String, String>, List<it.androcalcio.engine.StandingRow>>()
            val statAcc = HashMap<Long, PlayerStat>()
            val goalsSeason = ArrayList<Goal>()
            for ((nc, ts) in leagues) {
                val key = "${nc.first}|${nc.second}"
                if (dao.fixtureCount(key, s) == 0) {
                    dao.insertMatches(Fixtures.generate(ts.map { it.id }, s, key))
                }
                val byId = ts.associateBy { it.id }
                // In ordine di giornata: gli infortunati saltano davvero i turni successivi
                val turniLega = dao.matchesOnce(key, s).filter { !it.played }.map { it.round }.distinct()
                turniLega.forEach { giocaDataNazionali(s, it); giocaDataU21(s, it) }
                val assentiLega: Map<Int, Set<Long>> = turniLega.associateWith { r ->
                    if (Cup.isCup(r)) emptySet() else dao.convocazioniData(s, r).map { it.playerId }.toSet()
                }
                val sims = dao.matchesOnce(key, s).filter { !it.played }.sortedBy { it.round }.mapNotNull { m ->
                    val h = byId[m.homeTeamId]
                    val a = byId[m.awayTeamId]
                    if (h == null || a == null) null else {
                        val assenti = assentiLega[m.round].orEmpty()
                        fun xi(id: Long) = cache[id].orEmpty().filter { it.id !in assenti }.let {
                            if (id == me.id) Lineup.resolve(it, _formation.value).xi else Medical.available(it)
                        }
                        fun bench(id: Long, xi: List<Player>) =
                            if (id == me.id) Medical.available(cache[id].orEmpty().filter { it.id !in assenti }) - xi.toSet() else null
                        val hx = xi(h.id); val ax = xi(a.id)
                        val r = simChiusura(h, a, me, hx, ax, bench(h.id, hx), bench(a.id, ax), staffBy)
                        cache[h.id] = Medical.afterMatch(cache[h.id] ?: emptyList(), r.homePlayed,
                            Staffing.cura(staffBy, h.id), rng,
                            planFor(h.id, me.id), Staffing.skill(staffBy, h.id, Staffing.ALLENATORE))
                            .also { accrueInsurance(h.id, cache[h.id] ?: emptyList(), it) }
                        cache[a.id] = Medical.afterMatch(cache[a.id] ?: emptyList(), r.awayPlayed,
                            Staffing.cura(staffBy, a.id), rng,
                            planFor(a.id, me.id), Staffing.skill(staffBy, a.id, Staffing.ALLENATORE))
                            .also { accrueInsurance(a.id, cache[a.id] ?: emptyList(), it) }
                        accumulaStat(statAcc, s, h.id, a.id, r)
                        goalsSeason += r.events.filter { it.type == EventType.GOAL && it.playerId != 0L }.map {
                            Goal(season = s, league = m.league, round = m.round,
                                teamId = if (it.home) h.id else a.id, playerId = it.playerId)
                        }
                        m.copy(homeGoals = r.homeGoals, awayGoals = r.awayGoals, played = true)
                    }
                }
                dao.updateMatches(sims)
                dao.insertGoals(goalsSeason)
                goalsSeason.clear()
                finals[nc] = standings(ts, dao.matchesOnce(key, s))
            }

            // 1b) Coppe nazionali: tutti i turni, con i successivi sorteggiati man mano
            val strength = strengthOf()
            for (nazione in teamsNow.map { it.nazione }.distinct()) {
                val nTeams = teamsNow.filter { it.nazione == nazione }
                val ck = Cup.key(nazione)
                if (dao.fixtureCount(ck, s) == 0) {
                    dao.insertMatches(Cup.firstStage(nTeams.map { it.id }, s, ck, rng, nazione))
                }
                val byId = nTeams.associateBy { it.id }
                while (true) {
                    val pending = dao.matchesOnce(ck, s).filter { !it.played }.sortedBy { it.round }
                    if (pending.isEmpty()) break
                    val done = pending.mapNotNull { m ->
                        val h = byId[m.homeTeamId] ?: return@mapNotNull null
                        val a = byId[m.awayTeamId] ?: return@mapNotNull null
                        val r = simCupMatch(h, a, me, cache, staffBy, rng)
                        accumulaStat(statAcc, s, h.id, a.id, r)
                        m.copy(homeGoals = r.homeGoals, awayGoals = r.awayGoals, played = true)
                    }
                    if (done.isEmpty()) break
                    dao.updateMatches(done)
                    finalizeCup(nazione, s, rng)
                    dao.insertMatches(Cup.nextStage(dao.matchesOnce(ck, s), nTeams, strength, s, ck,
                        nazione, rng))
                }
            }

            // 1c) Supercoppa del paese: a fine coppa; Spagna = final four (semifinali + finale)
            for (nazione in teamsNow.map { it.nazione }.distinct()) {
                val nTeams = teamsNow.filter { it.nazione == nazione }
                val byId = nTeams.associateBy { it.id }
                val sk = Cup.superKey(nazione)
                val fin = Cup.finalMatch(dao.matchesOnce(Cup.key(nazione), s)) ?: continue
                val cupWinner = Cup.winnerOfTie(listOf(fin), strength)
                val cupRunner = if (cupWinner == fin.homeTeamId) fin.awayTeamId else fin.homeTeamId
                val firstDiv = leagues.keys.firstOrNull { it.first == nazione }?.let { finals[it] }
                val leagueTop = firstDiv.orEmpty().map { it.team.id }
                if (dao.fixtureCount(sk, s) == 0) {
                    dao.insertMatches(Cup.superFirst(nazione, s, sk, leagueTop, cupWinner, cupRunner))
                }
                while (true) {
                    val all = dao.matchesOnce(sk, s)
                    val pending = all.filter { !it.played }.sortedBy { it.round }
                    if (pending.isEmpty()) {
                        val semis = all.filter { Cup.stageOf(it.round) == Cup.SUPER_STAGE }
                        val hasFinal = all.any { Cup.stageOf(it.round) == Cup.SUPER_FINAL_STAGE }
                        if (nazione == "Spagna" && semis.size == 2 && !hasFinal) {
                            val w = semis.map { Cup.winnerOfTie(listOf(it), strength) }
                            dao.insertMatches(listOf(Cup.superFinal(s, sk, w[0], w[1])))
                            continue
                        }
                        break
                    }
                    val done = pending.mapNotNull { m ->
                        val h = byId[m.homeTeamId] ?: return@mapNotNull null
                        val a = byId[m.awayTeamId] ?: return@mapNotNull null
                        val r = simCupMatch(h, a, me, cache, staffBy, rng)
                        accumulaStat(statAcc, s, h.id, a.id, r)
                        m.copy(homeGoals = r.homeGoals, awayGoals = r.awayGoals, played = true)
                    }
                    if (done.isEmpty()) break
                    dao.updateMatches(done)
                    finalizeKey(sk, s, rng)
                }
            }

            // 1c2) Coppe europee: tutte le partite rimaste, anche le tue, poi i premi
            val eu = simulaEuropa(s, teamsNow, me, cache, staffBy, rng, statAcc, strength)
            val euPartite = eu.partite
            val premioEu = eu.premio
            val euFase = eu.fase

            salvaStatistiche(s, statAcc)

            // 1d) Albo d'oro: campioni di ogni divisione, coppa e supercoppa della stagione
            val teamById = teamsNow.associateBy { it.id }
            val alboRows = ArrayList<AlboEntry>()
            val coppeVinte = HashSet<Long>()
            leagues.keys.forEach { k ->
                finals[k]?.firstOrNull()?.let {
                    alboRows += AlboEntry(season = s, nazione = k.first, competizione = "Campionato ${k.second}",
                        vincitore = it.team.name)
                }
            }
            for (nazione in teamsNow.map { it.nazione }.distinct()) {
                for ((label, key) in listOf("Coppa" to Cup.key(nazione), "Supercoppa" to Cup.superKey(nazione))) {
                    val fin = Cup.finalMatch(dao.matchesOnce(key, s)) ?: continue
                    val w = Cup.winnerOfTie(listOf(fin), strength)
                    teamById[w]?.let { alboRows += AlboEntry(season = s, nazione = nazione, competizione = label, vincitore = it.name) }
                    if (label == "Coppa") coppeVinte += w
                }
            }
            alboRows += CoppeEuropee.albo(s, euPartite, strength, teamById.mapValues { it.value.name })
            dao.deleteAlboSeason(s)
            dao.insertAlbo(alboRows)
            Nazionali.DATE.forEach { giocaDataNazionali(s, it) }
            Nazionali.DATE_U21.forEach { giocaDataU21(s, it) }
            // Ct vacanti: esonerati per risultati sotto le attese, oppure dimissioni (3% a stagione per nazione)
            val vacanti = ArrayList<String>()
            vacanti += tornei(s, prefs.getInt("season_year", 2026))
            nazioniPool().keys.forEach { if (kotlin.random.Random.Default.nextDouble() < 0.03) vacanti += it }

            fineStagioneAllenatore(s, me, leagues, finals, cache, alboRows, teamsNow, vacanti, rng)

            // 2) Premi, promozioni e retrocessioni (divisioni ordinate per comparsa nella lista)
            val moves = HashMap<Long, String>()
            val prizes = HashMap<Long, Long>()
            val posInfo = HashMap<Long, String>()
            val promoted = HashSet<Long>()
            val relegated = HashSet<Long>()
            val serieC = { k: Pair<String, String> -> k.second.startsWith("Serie C") }
            // Playoff e playout: gare secche, in parità passa la meglio piazzata (Spareggi)
            val forzaPO = strengthOf()
            val spareggiNote = ArrayList<String>()
            val alboPO = ArrayList<AlboEntry>()
            val nomePO = { id: Long -> teamsNow.firstOrNull { it.id == id }?.name ?: "?" }
            val puntiPO = finals.values.flatten().associate { it.team.id to it.pts }
            leagues.keys.groupBy { it.first }.forEach { (_, keys) ->
                // Catena A → B (Serie C esclusa: ha i suoi gironi)
                val catena = Divisioni.catena(keys) { k -> leagues.getValue(k).minOf { it.id } }
                keys.forEach { k ->
                    val st = finals.getValue(k)
                    val size = st.size
                    val tier = Divisioni.livello(k, catena)
                    st.forEachIndexed { pos, row ->
                        val frac = (size - 1 - pos).toDouble() / (size - 1).coerceAtLeast(1)
                        prizes[row.team.id] = Economia.premioStagione(tier, frac, k.first)   // premio di piazzamento + diritti TV
                        posInfo[row.team.id] = "${pos + 1}º su $size in ${k.second}"
                    }
                }
                catena.forEachIndexed { tier, k ->
                    if (tier + 1 < catena.size) {
                        val lk = catena[tier + 1]
                        val st = finals.getValue(k)
                        val low = finals.getValue(lk)
                        val kk = minOf(3, st.size / 4, low.size / 4)
                        st.takeLast(kk).forEach { moves[it.team.id] = lk.second; relegated += it.team.id }
                        // Promozioni: le prime kk-1 dirette, l'ultimo posto con i playoff tra le 4 successive
                        val dirette = if (kk >= 2 && low.size >= kk + 3) kk - 1 else kk
                        low.take(dirette).forEach { moves[it.team.id] = k.second; promoted += it.team.id }
                        val candPO = low.drop(dirette).take(if (k.first == "Italia") 6 else 4)
                        // Regole Serie B: terza promossa direttamente con più di 14 punti sulla quarta; ai playoff solo chi è entro 14 punti dalla terza
                        val terzaDiretta = dirette < kk && k.first == "Italia" && candPO.size >= 2 && candPO[0].pts - candPO[1].pts > 14
                        if (terzaDiretta) {
                            moves[candPO[0].team.id] = k.second; promoted += candPO[0].team.id
                            spareggiNote += "Playoff ${lk.second} non disputati: ${candPO[0].team.name} ha più di 14 punti sulla quarta e sale in ${k.second}."
                        }
                        val inGaraPO = if (k.first == "Italia") candPO.filter { candPO[0].pts - it.pts <= 14 } else candPO
                        if (dirette < kk && !terzaDiretta) Spareggi.playoffNazione(k.first, inGaraPO.map { it.team.id }) { a, bb, tr ->
                            giocaTurno(a, bb, "Playoff ${lk.second}", tr, me, forzaPO, puntiPO, rng) }?.let { (w, f) ->
                            moves[w] = k.second; promoted += w
                            spareggiNote += "Playoff ${lk.second}: ${nomePO(w)} batte ${nomePO(f)} in finale e sale in ${k.second}."
                            alboPO += AlboEntry(season = s, nazione = k.first, competizione = "Playoff ${lk.second}", vincitore = nomePO(w))
                        }
                    }
                }
                // Serie B ↔ gironi di Serie C: 4 retrocessioni dalla B (distribuite sui gironi),
                // 4 promozioni in B: la vincitrice di ogni girone più la migliore seconda
                val b = catena.getOrNull(1)
                val gironi = keys.filter { serieC(it) }.sortedBy { it.second }
                if (b != null && gironi.isNotEmpty()) {
                    val stB = finals.getValue(b)
                    val nGiu = minOf(4, stB.size / 4)
                    // Playout: le ultime 3 scendono, la quart'ultima e la quint'ultima si giocano la salvezza
                    val giu = if (nGiu == 4 && stB.size >= 10 && stB[stB.size - 5].pts - stB[stB.size - 4].pts > 4) {
                        spareggiNote += "Playout ${b.second} non disputato: più di 4 punti di distacco, ${stB[stB.size - 4].team.name} retrocede."
                        stB.takeLast(4)
                    } else if (nGiu == 4 && stB.size >= 10) {
                        val alto = stB[stB.size - 5].team.id; val basso = stB[stB.size - 4].team.id
                        val perde = if (giocaTurno(alto, basso, "Playout ${b.second}", Spareggi.B_PLAYOUT, me, forzaPO, puntiPO, rng) == alto) basso else alto
                        spareggiNote += "Playout ${b.second}: retrocede ${nomePO(perde)}, si salva ${nomePO(if (perde == alto) basso else alto)}."
                        stB.takeLast(3) + stB.first { it.team.id == perde }
                    } else stB.takeLast(nGiu)
                    giu.forEachIndexed { i, row ->
                        moves[row.team.id] = gironi[i % gironi.size].second
                        relegated += row.team.id
                    }
                    gironi.forEach { g ->
                        finals.getValue(g).firstOrNull()?.let { w ->
                            moves[w.team.id] = b.second
                            promoted += w.team.id
                        }
                    }
                    // Quarta promozione: playoff tra le seconde dei gironi e la migliore terza
                    val ordina = compareByDescending<it.androcalcio.engine.StandingRow> { it.pts }.thenByDescending { it.gd }
                    val seconde = gironi.mapNotNull { g -> finals.getValue(g).getOrNull(1) }.sortedWith(ordina)
                    val terza = gironi.mapNotNull { g -> finals.getValue(g).getOrNull(2) }.sortedWith(ordina).firstOrNull()
                    val seeds = (seconde + listOfNotNull(terza)).map { it.team.id }
                    Spareggi.tabellone4(seeds, Spareggi.C_SEMIFINALE, Spareggi.C_FINALE) { a, bb, tr ->
                        giocaTurno(a, bb, "Playoff Serie C", tr, me, forzaPO, puntiPO, rng) }?.let { (w, f) ->
                        moves[w] = b.second; promoted += w
                        spareggiNote += "Playoff Serie C: ${nomePO(w)} batte ${nomePO(f)} e sale in ${b.second}."
                        alboPO += AlboEntry(season = s, nazione = b.first, competizione = "Playoff Serie C", vincitore = nomePO(w))
                    }
                }
            }
            if (alboPO.isNotEmpty()) dao.insertAlbo(alboPO)
            noteSpareggi = spareggiNote.filter { n -> n.contains(me.name) }
            // Qualificazioni: prima divisione di ogni nazione europea (Champions, Europa, Conference)
            // e di Brasile e Argentina (Copa Sudamericana)
            val europei = HashMap<Long, String>()
            qualificateEuropee(s, finals, strength, europei)
            // Classifiche di fine stagione della tua nazione, con l'esito di ogni squadra
            _fine.value = FineStagione(
                stagione = s,
                divisioni = leagues.keys.filter { it.first == me.nazione }
                    .sortedBy { k -> leagues.getValue(k).minOf { it.id } }
                    .map { k ->
                        DivisioneFine(k.second, finals.getValue(k).mapIndexed { i, row ->
                            val id = row.team.id
                            val esito = when {
                                id in promoted -> "Promossa in ${moves[id]}"
                                id in relegated -> "Retrocessa in ${moves[id]}"
                                else -> europei[id].orEmpty()
                            }
                            RigaFine(i + 1, row.team.name, row.pts, esito, id == me.id)
                        })
                    }
            )
            // Fama degli allenatori delle altre squadre: il piazzamento li fa salire o scendere
            run {
                val voci = Allenatori.decode(dao.stato(Allenatori.KEY)).toMutableMap()
                for ((_, st) in finals) {
                    st.forEachIndexed { pos, row ->
                        val id = row.team.id
                        if (id == me.id) return@forEachIndexed
                        val nome = staffBy[id]?.firstOrNull { it.role == Staffing.ALLENATORE }?.name ?: return@forEachIndexed
                        val fama = voci[id]?.fama ?: Allenatori.FAMA_INIZIALE
                        val d = Allenatori.variazioneStagione(pos + 1, st.size, id in promoted, id in relegated)
                        voci[id] = Allenatori.Voce(id, nome, Allenatori.clamp(fama + d))
                    }
                }
                dao.setStato(Stato(Allenatori.KEY, Allenatori.encode(voci.values)))
            }
            // Promozione o retrocessione incidono sulla reputazione dell'allenatore
            if (me.id in promoted) dao.setStatoInt(StatoKeys.REPUTAZIONE, dao.statoInt(StatoKeys.REPUTAZIONE) + 4)
            if (me.id in relegated) dao.setStatoInt(StatoKeys.REPUTAZIONE, dao.statoInt(StatoKeys.REPUTAZIONE) - 8)
            val updated = ArrayList<Player>()
            val removed = ArrayList<Player>()
            val added = ArrayList<Player>()
            val leavers = ArrayList<String>()
            var report = ""
            var meNet = 0L
            // Voci economiche della tua squadra, lette una volta sola (le sim sono già concluse)
            val insPending = prefs.getLong("ins_pending", 0L)
            prefs.edit().putLong("ins_pending", 0L).apply()
            val insPremium = Insurance.premium(_insurance.value)
            val deals = SponsorDeal.decode(dao.stato("sponsor"))
            val meSp = deals.sumOf { it.annual }
            val coach = coachSalary()
            val dealsNext = deals.map { it.copy(years = it.years - 1) }
            dao.setStato(Stato("sponsor", SponsorDeal.encode(dealsNext.filter { it.years > 0 })))
            val expired = dealsNext.filter { it.years <= 0 }.map { it.name }
            // v0.7: merchandising = vendite delle maglie (tifosi, piazzamento, campioni, novità, bellezza, negozi, prezzo)
            val meMc = merchFineStagione(me, finals, s)
            val livAll = dao.statoInt(Strutture.ALLENAMENTO)
            val effMig = Migliorie.effetti(Migliorie.decodeFatte(dao.stato("migliorie_fatte")))
            val upkeep = Strutture.manutenzione(livAll) + Strutture.manutenzione(dao.statoInt(Strutture.VIVAIO))
            var extraIncasso = 0L
            var extraPrezzi = 0L; var obBonus = 0L; var obFid = 0; var obPresente = false; var obRaggiunto = false
            var costoPsico = 0L; var costoMkt = 0L; var difAdj = 0L; var extraTotale = 0L
            val livDif = _opzioni.value.difficolta
            val profDif = profiloPersonalizzato()
            // Clausole di rendimento per tutti i giocatori (anche IA): a fine stagione il club paga i bonus raggiunti
            val campioni = finals.values.mapNotNull { it.firstOrNull()?.team?.id }.toSet()
            val statAll = dao.statsOf(s).associateBy { it.playerId }
            val pagaSquadra = pagaClausole(s, teamsNow, byTeam, campioni, coppeVinte)
            val clausePay = pagaSquadra[me.id] ?: 0L
            val prelazioneIds = SquadraB.decode(dao.stato(SquadraB.KEY)).filterValues { it == 1 }.keys
            // Ritiri: per età, o per infortunio grave in età avanzata (in questo caso a volte si scende di categoria
            // per un anno o due e poi ci si ritira). Il giovane che lo sostituisce prende il suo ID.
            val declino = decodeIds(dao.stato("declino")).toMutableSet()
            val ritirati = ArrayList<Player>()
            val primeDiv = CoppeEuropee.PRIME_DIVISIONI
            val inferiori = teamsNow.groupBy { it.nazione }.mapValues { (n, l) -> l.filter { primeDiv[n] != null && it.campionato != primeDiv[n] } }
            val newTeams = teamsNow.map { t ->
                val keep = rinnovaRosa(t, me, rng, RosaFineStagione(updated, removed, added, leavers, ritirati, declino), byTeam, staffBy,
                    Strutture.bonusAllenamento(livAll) + effMig.crescitaPct, prelazioneIds, inferiori)
                val wages = keep.sumOf { it.salary } + (staffBy[t.id]?.sumOf { it.salary } ?: 0L)
                // Solo le squadre della stessa nazione: "Serie A" e "Primera" esistono in più paesi
                val lg = teamsNow.filter { it.nazione == t.nazione && it.campionato == t.campionato }.associate { x ->
                    x.id to cache[x.id].orEmpty().map { it.overall }.sortedDescending().take(11).average() }
                val rel = Economia.forzaRelativa(lg[t.id] ?: 0.0, lg.values)
                val gate = Economia.incassoStadio(t.stadiumCapacity, t.ticketPrice, rel, lg.size)
                val net = gate - wages   // monte ingaggi intero (scala reale)
                val newLeague = moves[t.id]
                if (t.id == me.id) {
                    meNet = net
                    extraIncasso = gate * effMig.incassoPct / 100
                    val posFin = finals[t.nazione to t.campionato]?.indexOfFirst { it.team.id == t.id }?.let { it + 1 } ?: 0
                    extraPrezzi = (gate * (Abbonamenti.fattore(t.stadiumCapacity, t.ticketPrice, rel, dao.statoInt(StatoKeys.TIFOSI),
                        Abbonamenti.decode(dao.stato("prezzi")), Economia.partiteInCasa(lg.size),
                        StadioPersonale.settori(Migliorie.decodeFatte(dao.stato("migliorie_fatte")))) - 1.0)).toLong()
                    val ob = Obiettivi.decode(dao.stato("obiettivo"))
                    if (ob != null && posFin > 0) {
                        obPresente = true
                        obRaggiunto = Obiettivi.raggiunto(ob, posFin)
                        obBonus = if (obRaggiunto) ob.bonus else 0L
                        obFid = Obiettivi.fiducia(ob, posFin)
                    }
                    costoPsico = Relazioni.costoPsicologo(dao.statoInt("psicologo"))
                    costoMkt = Sponsors.costoMarketing(dao.statoInt("marketing"))
                    difAdj = Difficolta.incassi(gate + meSp + meMc, livDif, profDif) - (gate + meSp + meMc)
                    extraTotale = extraIncasso + effMig.merchAnno - effMig.manutenzione + extraPrezzi + obBonus - costoPsico - costoMkt + difAdj + premioEu
                    val fate = when {
                        t.id in promoted -> "Promossa in $newLeague!"
                        t.id in relegated -> "Retrocessa in $newLeague."
                        else -> ""
                    }
                    report = "${posInfo[t.id] ?: ""}. $fate Premio ${money(prizes[t.id] ?: 0L)}, " +
                        "bilancio ${money(net)}." +
                        (euFase?.let { " $it, premi ${money(premioEu)}." } ?: "")
                }
                t.copy(
                    budget = (t.budget + net + (prizes[t.id] ?: 0L) +
                        (if (t.id == me.id) meSp + meMc - insPremium + insPending - coach - upkeep + extraTotale else 0L) - (pagaSquadra[t.id] ?: 0L)).coerceAtLeast(0),
                    campionato = newLeague ?: t.campionato
                )
            }
            dao.updatePlayers(updated)
            dao.deletePlayers(removed)
            dao.setStato(Stato("declino", declino.joinToString(";")))
            dimenticaGiocatori(ritirati.mapTo(HashSet()) { it.id })
            val idRimasti = updated.mapTo(HashSet()) { it.id }
            dao.deleteClausole(dao.clausoleOnce().filter { c -> c.playerId !in idRimasti })
            dao.insertPlayers(added)
            // Talenti precoci: tre a stagione, in club a caso; i nomi restano da scoprire
            val talenti = it.androcalcio.engine.Talenti.genera(teamsNow, rng, 3)
            dao.insertPlayers(talenti)
            dao.updateTeams(newTeams)
            tifoSquadreFineStagione(me, teamsNow, finals)
            newTeams.find { it.id == me.id }?.let { nt ->
                val pr = prizes[me.id] ?: 0L
                val lines = buildList {
                    add("Bilancio di fine stagione (incassi, ingaggi)" to meNet)
                    if (pr != 0L) add("Premio piazzamento" to pr)
                    if (premioEu > 0L) add("Coppe europee: premi" to premioEu)
                    if (meSp > 0) add("Sponsor (${deals.size} contratti)" to meSp)
                    add("Ingaggio allenatore" to -coach)
                    if (clausePay > 0) add("Clausole giocatori" to -clausePay)
                    if (upkeep > 0) add("Manutenzione strutture" to -upkeep)
                    add("Maglie e merchandising" to meMc)
                    if (extraIncasso > 0) add("Migliorie stadio: incassi extra" to extraIncasso)
                    if (effMig.merchAnno > 0) add("Migliorie: store, museo e servizi" to effMig.merchAnno)
                    if (effMig.manutenzione != 0L) add("Manutenzione migliorie" to -effMig.manutenzione)
                    if (extraPrezzi != 0L) add("Prezzi per settore: effetto sugli incassi" to extraPrezzi)
                    if (obBonus > 0L) add("Obiettivo dirigenza raggiunto: bonus" to obBonus)
                    if (costoPsico > 0L) add("Psicologo" to -costoPsico)
                    if (costoMkt > 0L) add("Addetto marketing" to -costoMkt)
                    if (difAdj != 0L) add("Difficoltà: effetto sugli incassi" to difAdj)
                    if (insPremium > 0) add("Premio assicurazione" to -insPremium)
                    if (insPending > 0) add("Rimborso infortuni" to insPending)
                }
                var saldo = nt.budget - lines.sumOf { it.second }
                lines.forEach { (label, importo) ->
                    saldo += importo
                    registra(me.id, label, importo, saldo)
                }
            }

            // Obiettivo della dirigenza, contatori di carriera, premi individuali e trofei
            if (obPresente) {
                dao.setStatoInt(StatoKeys.FIDUCIA, dao.statoInt(StatoKeys.FIDUCIA) + Difficolta.fiducia(obFid, livDif, profDif))
                if (obRaggiunto) inc("c_obiettivi")
            }
            inc("c_stagioni")
            if (me.id in campioni) inc("c_titoli")
            if (me.id in coppeVinte) inc("c_coppe")
            if (me.id in promoted) inc("c_prom")
            run {
                val legaIds = teamsNow.filter { it.nazione == me.nazione && it.campionato == me.campionato }.map { it.id }.toSet()
                val giocatori = cache.values.flatten().associateBy { it.id }
                val premi = Premi.assegna(statAll.values.filter { it.teamId in legaIds }, giocatori) +
                    (finals[me.nazione to me.campionato]?.firstOrNull()?.let { Premi.Premio("Allenatore dell'anno", 0L, "Il tecnico di ${it.team.name}") }
                        ?.let { listOf(it) } ?: emptyList())
                dao.setStato(Stato("premi", Premi.encode(premi)))
            }
            dao.setStato(Stato("obiettivo_s", ""))
            ripristinaAllStar()
            aggiornaTrofei()

            // Staff: un anno di contratto in meno; chi arriva a zero lascia la squadra
            val staffNext = staffAFineStagione(staffAll, me)
            dao.updateStaffs(staffNext.filter { it.contract > 0 })
            dao.deleteStaffs(staffNext.filter { it.contract <= 0 })
            dao.deleteMissions(dao.missionsOnce().filter { m -> staffNext.none { it.id == m.staffId && it.contract > 0 } })
            staffNext.filter { it.contract <= 0 && it.teamId == me.id }.forEach {
                leavers += "${it.name} (${Staffing.roleName(it.role).lowercase()}, contratto scaduto)"
            }
            // Il club torna senza figura: vivaio e scout riprendono l'abilità "vuoto"
            staffNext.filter { it.contract <= 0 }.forEach { syncTeamSkill(it.teamId, it.role, Staffing.VUOTO) }
            val noteVivaio = cresciGiovani(me)
            dao.clearGoals()
            val y = prefs.getInt("season_year", 2026) + 1
            prefs.edit().putInt("season_year", y).apply()
            _season.value = seasonName(y)
            val numeri = assegnaNumeri(me.id)

            _notice.value = null
            chiudiStagioneSocieta(me.id, s)
            val noteSocieta = _notice.value.orEmpty()
            refreshSponsorOffers(selectedTeam.value?.id ?: me.id)
            refreshClub()
            aggiornaClassifica()
            _notice.value = "Nuova stagione ${seasonName(y)}. $report $numeri Sono emersi ${talenti.size} talenti precoci nei club." +
                (if (noteVivaio.isNotEmpty()) " $noteVivaio" else "") +
                (if (expired.isNotEmpty()) " Sponsor scaduti: ${expired.joinToString(", ")}." else "") +
                (if (leavers.isNotEmpty()) " Lasciano: ${leavers.joinToString(", ")}." else "") +
                (if (noteSocieta.isNotEmpty()) " $noteSocieta" else "")
        }.invokeOnCompletion { _chiusura.value = false }
    }

    /** Albo d'oro: campioni per stagione. */
    val albo: StateFlow<List<AlboEntry>> =
        dao.albo().sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Chiede un'amichevole per uno dei due posti: l'avversario può accettare o rifiutare. */
    fun requestFriendly(opponentId: Long) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val s = _season.value
            val booked = dao.matchesOnce(Friendlies.key(me.id), s)
            if (booked.size >= Friendlies.COUNT) { _notice.value = "Hai già fissato tutte le amichevoli."; return@launch }
            if (booked.any { it.homeTeamId == opponentId || it.awayTeamId == opponentId }) {
                _notice.value = "Squadra già impegnata in un'amichevole."; return@launch
            }
            val opp = dao.allTeams().firstOrNull { it.id == opponentId } ?: return@launch
            val strength = strengthOf()
            val gemella = Gemellaggi.gemellate(me.name, opp.name, gemellaggi())   // gli amici accettano sempre
            if (!gemella && !AllStar.isAllStar(opp) && !Friendlies.accepts(strength[me.id] ?: 0.0, strength[opp.id] ?: 0.0, kotlin.random.Random.Default)) {
                _notice.value = "${opp.name} ha rifiutato l'amichevole."; return@launch
            }
            dao.insertMatches(listOf(Friendlies.fixture(me.id, opp.id, booked.size, s)))
            _notice.value = if (gemella) "🤝 ${opp.name} è gemellata: festa del gemellaggio fissata." else "${opp.name} ha accettato: amichevole fissata."
        }
    }

    private fun kScelta(s: String) = "amich_scelta_$s"

    /** Come si scelgono le amichevoli quest'anno: "ASS" (delega all'allenatore in seconda), "IO" o null se non ancora chiesto. */
    val sceltaAmichevoli: StateFlow<String?> = osserva("stato") { dao.stato(kScelta(_season.value)) }
        .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun scegliAmichevoli(delega: Boolean) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            dao.setStato(Stato(kScelta(_season.value), if (delega) "ASS" else "IO"))
            if (delega) delegaAmichevoli()
        }
    }

    /** L'allenatore in seconda fissa le amichevoli mancanti con squadre di forza simile della stessa nazione. */
    fun delegaAmichevoli() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val s = _season.value
            val booked = dao.matchesOnce(Friendlies.key(me.id), s).toMutableList()
            val forza = strengthOf()
            val mia = forza[me.id] ?: 0.0
            val amiche = Gemellaggi.di(me.name, gemellaggi())      // prima le squadre gemellate, poi quelle di forza simile
            val candidati = dao.allTeams().filter { it.id != me.id && it.nazione == me.nazione && !AllStar.isAllStar(it) }
                .sortedWith(compareBy({ it.name !in amiche }, { Math.abs((forza[it.id] ?: 0.0) - mia) })).toMutableList()
            var fissate = 0
            for (opp in candidati) {
                if (booked.size >= Friendlies.COUNT) break
                if (booked.any { it.homeTeamId == opp.id || it.awayTeamId == opp.id }) continue
                if (opp.name !in amiche && !Friendlies.accepts(mia, forza[opp.id] ?: 0.0, kotlin.random.Random.Default)) continue
                val m = Friendlies.fixture(me.id, opp.id, booked.size, s)
                dao.insertMatches(listOf(m)); booked += m; fissate++
            }
            _notice.value = "L'allenatore in seconda ha fissato $fissate amichevoli."
        }
    }

    /** Assegna un giovane (max 23 anni) alla squadra B, al satellite (livello 1) o lo toglie (null). */
    fun setSquadraB(p: Player, livello: Int?) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val m = SquadraB.decode(dao.stato(SquadraB.KEY)).toMutableMap()
            if (livello == null) m.remove(p.id) else {
                if (p.age > SquadraB.ETA_MAX) { _notice.value = "${p.name} ha più di ${SquadraB.ETA_MAX} anni."; return@launch }
                if (p.id !in m && m.size >= SquadraB.MAX) { _notice.value = "Squadra B al completo (${SquadraB.MAX})."; return@launch }
                m[p.id] = livello
            }
            dao.setStato(Stato(SquadraB.KEY, SquadraB.encode(m)))
            aggiornaExtra()
        }
    }

    /** Accetta un invito: amichevole fissata subito, anche in stagione. */
    fun accettaInvito(opponentId: Long) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val s = _season.value
            val booked = dao.matchesOnce(Friendlies.key(me.id), s)
            if (booked.any { it.homeTeamId == opponentId || it.awayTeamId == opponentId }) { _notice.value = "Squadra già impegnata in un'amichevole."; return@launch }
            val opp = dao.allTeams().firstOrNull { it.id == opponentId } ?: return@launch
            dao.insertMatches(listOf(Friendlies.fixture(me.id, opp.id, booked.size, s)))
            val resto = dao.stato(SquadraB.KEY_INVITI).orEmpty().split(",").filter { it != opponentId.toString() && it.isNotBlank() }
            dao.setStato(Stato(SquadraB.KEY_INVITI, resto.joinToString(",")))
            aggiornaExtra()
            _notice.value = "Invito accettato: amichevole con ${opp.name}."
        }
    }

    private fun incassoAmichevole(t: Team): Long = t.stadiumCapacity.toLong() * t.ticketPrice * 7 / 10

    /** 26/12: amichevole in corso dal vivo (null = nessuna). Prima si potevano solo simulare. */
    private var amicaLive: MatchResult? = null

    /** Gioca dal vivo (2D o 3D) un'amichevole già fissata, anche contro le All Star. */
    fun giocaAmichevoleLive(id: Long) {
        lavoroLungo("Preparazione dell'amichevole…") {
            val t = selectedTeam.value ?: return@lavoroLungo
            val m = dao.matchesOnce(Friendlies.key(t.id), _season.value).firstOrNull { it.id == id && !it.played } ?: return@lavoroLungo
            ripristinaAllStar()
            val squadre = squadreInGioco(t, listOf(m))
            val h = squadre[m.homeTeamId] ?: return@lavoroLungo
            val a = squadre[m.awayTeamId] ?: return@lavoroLungo
            amicaLive = m
            _live.value = buildLive(h, a, h.id == t.id, null)
            startTicker()
        }
    }

    /** Fine dell'amichevole dal vivo: risultato, incasso, stanchezza e infortuni come in quelle simulate. Non tocca classifica, forma e statistiche. */
    private suspend fun chiudiAmichevole(i: LiveInfo) {
        val m = amicaLive ?: return
        amicaLive = null
        val me = selectedTeam.value ?: return
        val r = i.m.report()
        dao.updateMatch(m.copy(homeGoals = r.homeGoals, awayGoals = r.awayGoals, played = true))
        val staffBy = dao.allStaff().groupBy { it.teamId }; val rng = kotlin.random.Random.Default
        for (id in listOf(m.homeTeamId, m.awayTeamId)) {
            val giocato = if (id == m.homeTeamId) r.homePlayed else r.awayPlayed
            val prima = dao.playersOnce(id)
            val dopo = Medical.afterMatch(prima, giocato, Staffing.cura(staffBy, id), rng, planFor(id, me.id), Staffing.skill(staffBy, id, Staffing.ALLENATORE))
            scriviGiocatori(dopo.map { p -> if (p.id !in r.infortunati) p else r.referti[p.id]?.let { x ->
                p.copy(injuredRounds = maxOf(p.injuredRounds, x.giorni), infortunio = Infortuni.codifica(x.tipo, maxOf(p.injuredRounds, x.giorni))) } ?: p })
        }
        ripristinaAllStar()
        val casa = m.homeTeamId == me.id; val altra = dao.team(if (casa) m.awayTeamId else m.homeTeamId)
        val base = if (casa) mapOf(altra.id to incassoAmichevole(me)) else emptyMap()
        val gate = base.values.sum() + festaGemellaggio(me, listOf(altra), base)
        if (gate > 0) {
            val nt = dao.team(me.id).let { it.copy(budget = it.budget + gate) }
            dao.updateTeam(nt); registra(me.id, "Incasso amichevole di precampionato", gate, nt.budget)
        }
    }

    /** Gioca le amichevoli di precampionato fissate e ancora da giocare. */
    fun playFriendlies() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val s = _season.value
            val pending = dao.matchesOnce(Friendlies.key(me.id), s).filter { !it.played }
            if (pending.isEmpty()) { _notice.value = "Nessuna amichevole da giocare."; return@launch }
            ripristinaAllStar()
            val pool = dao.allTeams()
            val byIdAll = pool.associateBy { it.id }
            val myTeam = byIdAll[me.id] ?: return@launch
            val rng = kotlin.random.Random.Default
            val fresh = HashMap(dao.allPlayers().groupBy { it.teamId })
            val staffNew = dao.allStaff().groupBy { it.teamId }
            val done = pending.sortedBy { it.round }.mapNotNull { m ->
                val h = byIdAll[m.homeTeamId] ?: return@mapNotNull null
                val a = byIdAll[m.awayTeamId] ?: return@mapNotNull null
                val r = simCupMatch(h, a, myTeam, fresh, staffNew, rng)
                m.copy(homeGoals = r.homeGoals, awayGoals = r.awayGoals, played = true)
            }
            dao.updateMatches(done)
            scriviGiocatori(fresh.values.flatten())
            val inCasa = done.filter { it.homeTeamId == me.id }.associate { it.awayTeamId to incassoAmichevole(myTeam) }
            val gate = inCasa.values.sum() + festaGemellaggio(myTeam, done.mapNotNull { byIdAll[if (it.homeTeamId == me.id) it.awayTeamId else it.homeTeamId] }, inCasa)
            if (gate > 0) {
                val nt = myTeam.copy(budget = myTeam.budget + gate)
                dao.updateTeam(nt)
                registra(me.id, "Incasso amichevole di precampionato", gate, nt.budget)
            }
            _notice.value = "Amichevoli giocate."
        }
    }

    // ---- Nuova partita: scelta di nazione, campionato e squadra ----
    // Le installazioni già in uso (con una squadra salvata) risultano come partita già iniziata.
    private val _started = MutableStateFlow(
        app.getSharedPreferences("androcalcio", 0).let { it.getBoolean("partita_iniziata", it.contains("team_id")) })
    val started: StateFlow<Boolean> = _started

    /** Nome e cognome dell'allenatore (tu), scelti all'avvio della carriera. */
    private val _allenatore = MutableStateFlow(
        prefs.getString("coach_nome", null)?.takeIf { it.isNotBlank() }?.let { n ->
            "$n ${prefs.getString("coach_cognome", "").orEmpty()}".trim()
        })
    val allenatore: StateFlow<String?> = _allenatore

    /** Classifica degli allenatori: tu (fama = reputazione) e gli allenatori delle altre squadre. */
    private val _classificaAllenatori = MutableStateFlow<List<Allenatori.Riga>>(emptyList())
    val classificaAllenatori: StateFlow<List<Allenatori.Riga>> = _classificaAllenatori

    private fun avvio4() { viewModelScope.launch(Dispatchers.IO + gestoreErrori) { aggiornaClassifica() } }

    private suspend fun aggiornaClassifica() {
        val squadre = dao.allTeams().associateBy { it.id }
        val me = selectedTeam.value?.id
        val voci = Allenatori.decode(dao.stato(Allenatori.KEY))
        val righe = ArrayList<Allenatori.Riga>()
        for (staff in dao.allStaff()) {
            if (staff.role != Staffing.ALLENATORE || staff.teamId == 0L || staff.teamId == me) continue
            val squadra = squadre[staff.teamId]?.name ?: continue
            righe += Allenatori.Riga(staff.name, squadra, voci[staff.teamId]?.fama ?: Allenatori.FAMA_INIZIALE, false, staff.teamId)
        }
        val nome = _allenatore.value
        if (nome != null && me != null) {
            righe += Allenatori.Riga(nome, squadre[me]?.name.orEmpty(), dao.statoInt(StatoKeys.REPUTAZIONE), true, me)
        }
        _classificaAllenatori.value = righe.sortedByDescending { it.fama }
    }

    /** Messaggio di benvenuto del presidente, mostrato una volta all'inizio della carriera. */
    private val _presidente = MutableStateFlow<String?>(null)
    val presidente: StateFlow<String?> = _presidente
    fun chiudiPresidente() { _presidente.value = null }

    /** Classifiche e esiti dell'ultima fine stagione (null finché non si chiude una stagione). */
    private val _fine = MutableStateFlow<FineStagione?>(null)
    val fine: StateFlow<FineStagione?> = _fine
    fun chiudiFine() { _fine.value = null }

    /** Forza (media dei migliori 11) e monte ingaggi attuale di ogni squadra, per la schermata di scelta. */
    data class TeamInfo(val strength: Int, val wages: Long)
    val teamInfo: StateFlow<Map<Long, TeamInfo>> = osserva("players") { dao.allPlayers() }.map { all ->
        all.groupBy { it.teamId }.mapValues { (_, ps) ->
            TeamInfo(ps.map { it.overall }.sortedDescending().take(11).average().toInt(), ps.sumOf { it.salary })
        }
    }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    // ---- Dirigenza: fiducia, tifosi, reputazione e richieste di fondi ----
    data class ClubState(val fiducia: Int, val tifosi: Int, val reputazione: Int, val clima: Int,
                         val richieste: Set<String>, val esonero: Boolean,
                         val offerte: List<ClubOffer> = emptyList(),
                         val sponsor: List<SponsorDeal> = emptyList(), val sponsorOfferte: List<SponsorDeal> = emptyList(),
                         val stipendioAllenatore: Long = 0L, val livAllenamento: Int = 1, val livVivaio: Int = 1,
                         val proprieta: Proprieta.Dati? = null, val proprietario: String = "", val obiettivoTesto: String = "")
    private val _club = MutableStateFlow(ClubState(60, 60, 30, 60, emptySet(), false))
    val club: StateFlow<ClubState> = _club

    private suspend fun refreshClub() {
        val prop = selectedTeam.value?.let { proprieta(dao.team(it.id)).also(::applicaProprieta) }
        _mutui.value = Mutui.decode(dao.stato("mutui"))
        _debitoRate.value = dao.stato("rate_mercato")?.toLongOrNull() ?: 0L
        val year = prefs.getInt("season_year", 2026).toString()
        _club.value = ClubState(
            dao.statoInt(StatoKeys.FIDUCIA), dao.statoInt(StatoKeys.TIFOSI),
            dao.statoInt(StatoKeys.REPUTAZIONE), dao.statoInt(StatoKeys.CLIMA),
            ClubRequests.TIPI.filter { dao.stato(StatoKeys.RICHIESTA + it) == year }.toSet(),
            dao.stato("esonero") == "1", ClubOffer.decode(dao.stato("offerte")),
            SponsorDeal.decode(dao.stato("sponsor")), SponsorDeal.decode(dao.stato("sponsor_offerte")),
            coachSalary(), dao.statoInt(Strutture.ALLENAMENTO), dao.statoInt(Strutture.VIVAIO),
            prop, dao.stato(NuovoProprietario.KEY).orEmpty(),
            Obiettivi.decode(dao.stato("obiettivo"))?.let { "${it.tipo.nome}: entro il ${it.posizioneMax}º posto" }.orEmpty())
    }

    // ---- Presidente (lavoro 9, passo 3): finestra nei momenti chiave, testo dalla Proprietà ----
    private val _momentoPresidente = MutableStateFlow<PresidenteMomenti.Messaggio?>(null)
    val momentoPresidente: StateFlow<PresidenteMomenti.Messaggio?> = _momentoPresidente
    /** Momenti chiusi in questa sessione: evita che ricompaiano prima che il salvataggio sia scritto. */
    private val presidenteChiusi = java.util.Collections.synchronizedSet(mutableSetOf<String>())

    /** Chiamata dalla Home: se c'è un momento chiave non ancora visto prepara il messaggio. */
    fun controllaMomentoPresidente() {
        if (_momentoPresidente.value != null) return
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val t = selectedTeam.value ?: return@launch
            caricaExtra()
            val ex = _extra.value
            val precedente = seasonName(prefs.getInt("season_year", 2026) - 1)
            val trofeo = dao.albo().first().firstOrNull { it.season == precedente && it.vincitore == t.name }?.competizione
            val ob = ex.obiettivo?.let { "${it.tipo.nome}: entro il ${it.posizioneMax}º posto" }.orEmpty()
            val c = PresidenteMomenti.Contesto(_season.value, ex.giornata, ex.finestra == Finestre.Stato.INVERNALE,
                dao.statoInt(StatoKeys.FIDUCIA), Club.sogliaEsonero, trofeo, ob)
            val visti = PresidenteMomenti.decodificaVisti(dao.stato(PresidenteMomenti.KEY_VISTI)) + presidenteChiusi.toSet()
            if (_momentoPresidente.value == null) _momentoPresidente.value = PresidenteMomenti.messaggio(c, proprieta(dao.team(t.id)), visti)
        }
    }

    /** Chiude la finestra e segna il momento come visto (non ricompare per questa stagione). */
    fun chiudiMomentoPresidente() {
        val m = _momentoPresidente.value ?: return
        _momentoPresidente.value = null
        presidenteChiusi += m.chiave
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val visti = PresidenteMomenti.decodificaVisti(dao.stato(PresidenteMomenti.KEY_VISTI)) + m.chiave
            dao.setStato(Stato(PresidenteMomenti.KEY_VISTI, PresidenteMomenti.codificaVisti(visti.toList().takeLast(40).toSet())))
        }
    }

    // ---- Staff (lavoro 13): medico per gli infortuni gravi, osservatore al rientro ----
    private val _momentoStaff = MutableStateFlow<StaffMomenti.Messaggio?>(null)
    val momentoStaff: StateFlow<StaffMomenti.Messaggio?> = _momentoStaff
    private val staffChiusi = java.util.Collections.synchronizedSet(mutableSetOf<String>())

    /** Chiamata dalla Home dopo il presidente: prima l'osservatore rientrato, poi un infortunio grave non ancora comunicato. */
    fun controllaMomentoStaff() {
        if (_momentoStaff.value != null) return
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val t = selectedTeam.value ?: return@launch
            val visti = StaffMomenti.decodificaVisti(dao.stato(StaffMomenti.KEY_VISTI)) + staffChiusi.toSet()
            val scout = StaffMomenti.messaggioScout(dao.stato(StaffMomenti.KEY_SCOUT))?.takeIf { it.chiave !in visti }
            val msg = scout ?: run {
                val g = StaffMomenti.infortunioGrave(dao.playersOnce(t.id), _season.value, visti) ?: return@run null
                val medico = dao.staffOnce(t.id).firstOrNull { it.role == Staffing.FISIOTERAPISTA }?.name ?: "Il fisioterapista"
                StaffMomenti.messaggioInfortunio(g.first, g.second, g.third, _season.value, medico)
            }
            if (msg != null && _momentoStaff.value == null) _momentoStaff.value = msg
        }
    }

    fun chiudiMomentoStaff() {
        val m = _momentoStaff.value ?: return
        _momentoStaff.value = null
        staffChiusi += m.chiave
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val visti = StaffMomenti.decodificaVisti(dao.stato(StaffMomenti.KEY_VISTI)) + m.chiave
            dao.setStato(Stato(StaffMomenti.KEY_VISTI, StaffMomenti.codificaVisti(visti.toList().takeLast(60).toSet())))
            if (m.chi == StaffMomenti.Chi.OSSERVATORE) dao.setStato(Stato(StaffMomenti.KEY_SCOUT, ""))
        }
    }

    private fun avvio5() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            // Partite già in corso: prime offerte sponsor se non ne sono mai arrivate
            val tid = prefs.getLong("team_id", -1L)
            if (tid > 0 && dao.stato("sponsor_offerte") == null && dao.stato("sponsor") == null) refreshSponsorOffers(tid)
            refreshClub()
            runCatching { controllaFineStagione() }   // lavoro 97
            runCatching { aggiornaTv() }
        }
    }

    /** Richiesta di fondi alla dirigenza: una per tipo e per stagione; accettata in base a fiducia e tifosi. */
    fun requestFunds(tipo: String, importo: Long) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val c = _club.value
            val year = prefs.getInt("season_year", 2026).toString()
            when {
                dao.stato(StatoKeys.RICHIESTA + tipo) == year ->
                    _notice.value = "Per $tipo hai già chiesto fondi in questa stagione."
                !Club.canRequestFunds(c.fiducia, c.tifosi) ->
                    _notice.value = "La dirigenza rifiuta: fiducia o appoggio dei tifosi troppo bassi."
                importo > Club.maxFunds(c.fiducia) ->
                    _notice.value = "La dirigenza rifiuta: massimo ${money(Club.maxFunds(c.fiducia))} con questa fiducia."
                tipo == "ingaggi" -> {
                    // Il presidente alza il tetto del monte ingaggi: non sono soldi in cassa
                    dao.setStato(Stato(StatoKeys.RICHIESTA + tipo, year))
                    dao.updateTeam(dao.team(me.id).let { it.copy(wageBudget = it.wageBudget + importo) })
                    _notice.value = "Accettata: monte ingaggi +${money(importo)} l'anno."
                }
                else -> {
                    dao.setStato(Stato(StatoKeys.RICHIESTA + tipo, year))
                    val arrivo = (importo * Club.quotaFondi).toLong()
                    val nuovo = me.budget + arrivo
                    dao.updateTeam(me.copy(budget = nuovo))
                    registra(me.id, "Fondi dirigenza ($tipo)", arrivo, nuovo)
                    _notice.value = if (arrivo < importo) "Accettata: ${money(importo)} per $tipo, ma il proprietario ne versa solo ${money(arrivo)}."
                        else "Accettata: ${money(importo)} per $tipo."
                }
            }
            refreshClub()
        }
    }

    /** Accetta un'offerta di panchina; con `chiediGaranzie` chiedi il 50% in più (serve reputazione ≥ 50, altrimenti salta). */
    fun acceptOffer(o: ClubOffer, chiediGaranzie: Boolean) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val c = _club.value
            val rest = c.offerte.filter { it.teamId != o.teamId }
            if (chiediGaranzie && c.reputazione < ClubOffers.RICHIESTA_GARANZIE_REP_MIN) {
                dao.setStato(Stato("offerte", ClubOffer.encode(rest)))
                _notice.value = "Il club ritira l'offerta: la tua reputazione non permette di chiedere garanzie."
                refreshClub(); return@launch
            }
            val team = dao.team(o.teamId)
            val garanzia = if (chiediGaranzie) o.garanzia * 3 / 2 else o.garanzia
            dao.updateTeam(team.copy(budget = team.budget + garanzia))
            dao.setStato(Stato("stipendio_allenatore", o.stipendio.toString()))
            dao.setStato(Stato(ProfiloAllenatore.KEY_INIZIO, _season.value))
            dao.setStato(Stato("esonero", "0")); dao.setStato(Stato("offerte", ""))
            dao.setStatoInt(StatoKeys.FIDUCIA, 60); dao.setStatoInt(StatoKeys.TIFOSI, 60); dao.setStatoInt(StatoKeys.CLIMA, 60)
            selectTeam(team)
            _notice.value = "Nuova panchina: ${team.name}. Garanzia ${money(garanzia)}, ingaggio ${money(o.stipendio)} l'anno."
            refreshClub()
        }
    }

    /** Ingaggio annuo dell'allenatore: dal contratto firmato, altrimenti in base alla reputazione. */
    private suspend fun coachSalary(): Long =
        dao.stato("stipendio_allenatore")?.toLongOrNull() ?: (200_000L + dao.statoInt(StatoKeys.REPUTAZIONE) * 20_000L)

    private suspend fun myStrength(teamId: Long): Int =
        dao.playersOnce(teamId).map { it.overall }.sortedDescending().take(11).average().takeIf { !it.isNaN() }?.toInt() ?: 45

    /** Nuove offerte sponsor per lo slot libero (se ce n'è uno). */
    private suspend fun refreshSponsorOffers(teamId: Long) {
        val active = SponsorDeal.decode(dao.stato("sponsor"))
        val fama = Sponsors.fama(dao.statoInt(StatoKeys.TIFOSI), dao.statoInt(StatoKeys.REPUTAZIONE))
        dao.setStato(Stato("sponsor_offerte", SponsorDeal.encode(
            Sponsors.offers(active, myStrength(teamId), fama, kotlin.random.Random.Default, dao.statoInt("marketing")))))
    }

    fun acceptSponsor(d: SponsorDeal) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val active = SponsorDeal.decode(dao.stato("sponsor"))
            if (active.size >= Sponsors.MAX_ATTIVI) { _notice.value = "Hai già ${Sponsors.MAX_ATTIVI} sponsor attivi."; return@launch }
            val list = active + d
            dao.setStato(Stato("sponsor", SponsorDeal.encode(list)))
            if (active.isEmpty()) dao.updateTeam(me.copy(sponsor = d.name))   // il primo è lo sponsor di maglia
            refreshSponsorOffers(me.id)
            _notice.value = "Firmato con ${d.name}: ${money(d.annual)} l'anno per ${d.years} ${if (d.years == 1) "anno" else "anni"}."
            refreshClub()
        }
    }

    fun rejectSponsors() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            dao.setStato(Stato("sponsor_offerte", ""))
            _notice.value = "Offerte rifiutate: ne arriveranno altre a fine stagione."
            refreshClub()
        }
    }

    // ---- Spogliatoio: clima, tifosi a ogni giornata ed eventi con scelte ----
    private val _evento = MutableStateFlow<Evento?>(null)
    val evento: StateFlow<Evento?> = _evento

    private suspend fun dopoMiaPartita(me: Long, m: MatchResult, evento: Boolean) {
        concludiApparizioni()
        val gf = if (m.homeTeamId == me) m.homeGoals else m.awayGoals
        val gs = if (m.homeTeamId == me) m.awayGoals else m.homeGoals
        // La fama dell'allenatore cresce con i risultati
        dao.setStatoInt(StatoKeys.REPUTAZIONE, Allenatori.clamp(dao.statoInt(StatoKeys.REPUTAZIONE) + Allenatori.dallaPartita(gf, gs)))
        // La fiducia della dirigenza segue ogni risultato
        dao.setStatoInt(StatoKeys.FIDUCIA, Allenatori.clamp(dao.statoInt(StatoKeys.FIDUCIA) +
            Difficolta.fiducia(Allenatori.fiduciaPartita(gf, gs), _opzioni.value.difficolta, profiloPersonalizzato())))
        aggiornaClassifica()
        val (dc, dt0) = Spogliatoio.dopoPartita(gf, gs)
        // Derby: la piazza si accende. Vittoria/sconfitta pesano di più su tifosi e dirigenza.
        val rivale = dao.team(if (m.homeTeamId == me) m.awayTeamId else m.homeTeamId).name
        val derby = Rivalita.isDerby(dao.team(me).name, rivale)
        val dt = if (derby) dt0 * 2 else dt0
        if (derby) {
            val dFid = when { gf > gs -> 2; gf < gs -> -2; else -> 0 }
            dao.setStatoInt(StatoKeys.FIDUCIA, dao.statoInt(StatoKeys.FIDUCIA) + dFid)
            _notice.value = when { gf > gs -> "Derby vinto contro $rivale: tifosi in festa."
                gf < gs -> "Derby perso contro $rivale: la piazza è furiosa."
                else -> "Derby contro $rivale finito in parità." }
        }
        val clima = (dao.statoInt(StatoKeys.CLIMA) + dc).coerceIn(0, 100)
        dao.setStatoInt(StatoKeys.CLIMA, clima)
        dao.setStatoInt(StatoKeys.TIFOSI, dao.statoInt(StatoKeys.TIFOSI) + dt)
        val spinta = Spogliatoio.spintaMorale(clima)
        val psico = Psicologo.livello(dao.staffOnce(me).firstOrNull { it.role == Staffing.PSICOLOGO }?.skill)
        val rosa = dao.playersOnce(me)
        val clubNomi = nomiClub(); val alleNomi = nomiAllenatori()
        val mioAll = dao.staffOnce(me).firstOrNull { it.role == Staffing.ALLENATORE }?.name
        val nomeMio = dao.team(me).name
        dao.updatePlayers(rosa.map {
            it.copy(morale = (it.morale + spinta + Relazioni.recuperoPsicologo(psico, it) +
                Preferenze.bonusMorale(it, nomeMio, mioAll, clubNomi, alleNomi, rosa)).coerceIn(0, 100)) })
        personalitaDopoPartita(me, gf, gs)
        if (evento && _evento.value == null) provaNotteBrava(me, rosa)
        if (evento && _evento.value == null) {
            val prep = dao.allStaff().any { it.teamId == me && it.role == Staffing.PREPARATORE }
            _evento.value = Spogliatoio.evento(rosa, clima, dao.statoInt(StatoKeys.FIDUCIA),
                dao.statoInt(StatoKeys.TIFOSI), gf < gs, prep, kotlin.random.Random.Default)
        }
        refreshClub()
    }

    /** Lavoro 12: a volte uno con poca professionalità esce la sera; effetti subito, scelta tua (vedi engine/NottiBrave). */
    private suspend fun provaNotteBrava(me: Long, rosa: List<Player>) {
        val partite = dao.statoInt("c_partite")
        if (partite - dao.statoInt(NottiBrave.KEY_ULTIMA) < NottiBrave.PARTITE_MIN) return
        val rng = kotlin.random.Random.Default
        if (rng.nextInt(100) >= NottiBrave.CHANCE) return
        val delta = Mente.decode(dao.stato(Mente.KEY))
        val p = NottiBrave.candidato(rosa, delta, rng) ?: return
        val recidive = NottiBrave.decodeRecidive(dao.stato(NottiBrave.KEY_RECIDIVE))
        val capId = dao.stato("capitano")?.toLongOrNull() ?: 0L
        val capitano = rosa.firstOrNull { it.id == capId } ?: rosa.filter { it.role != "P" }.maxByOrNull { Leadership.punteggio(it) }
        val n = NottiBrave.genera(p, delta, recidive[p.id] ?: 0, capitano, rng)
        dao.updatePlayer(p.copy(condition = (p.condition + n.effetto.condizione).coerceIn(0, 100), pesoDelta = p.pesoDelta + n.effetto.pesoDecimi))
        dao.setStato(Stato(NottiBrave.KEY_RECIDIVE, NottiBrave.encodeRecidive(recidive + (p.id to n.recidive))))
        dao.setStatoInt(NottiBrave.KEY_ULTIMA, partite, 0, Int.MAX_VALUE)
        _evento.value = n.evento
    }

    // ---- Testo e tutorial ----
    private val _testoPct = MutableStateFlow(prefs.getInt("testo_pct", 100))
    val testoPct: StateFlow<Int> = _testoPct
    fun setTesto(p: Int) { prefs.edit().putInt("testo_pct", p).apply(); _testoPct.value = p }
    private val _tutorial = MutableStateFlow(!prefs.getBoolean("tutorial_visto", false))
    val tutorial: StateFlow<Boolean> = _tutorial
    fun chiudiTutorial() { prefs.edit().putBoolean("tutorial_visto", true).apply(); _tutorial.value = false }
    fun apriTutorial() { _tutorial.value = true }
    /** Risparmio batteria: la partita dal vivo avanza al massimo 8 volte al secondo (meno CPU e schermo che si ridisegna). */
    private val _risparmio = MutableStateFlow(prefs.getBoolean("risparmio", false))
    val risparmio: StateFlow<Boolean> = _risparmio
    fun setRisparmio(b: Boolean) { prefs.edit().putBoolean("risparmio", b).apply(); _risparmio.value = b }

    // ---- Società: disciplina, personalità, scambi, fair play, storia, autosalvataggio ----
    data class SocietaStato(
        val gialli: Map<Long, Int> = emptyMap(), val squal: Map<Long, Int> = emptyMap(),
        val arbitro: Disciplina.Arbitro? = null,
        val richieste: List<Personalita.Richiesta> = emptyList(),
        val ffp: FairPlay.Esito? = null, val ffpBlocco: Boolean = false,
        val scontri: Map<String, Storia.Scontro> = emptyMap(), val record: Storia.Record = Storia.Record(),
        val hall: List<Storia.Bandiera> = emptyList(),
        val partite: List<Analisi.Partita> = emptyList(), val stat: List<PlayerStat> = emptyList(),
        val mutui: List<Mutui.Mutuo> = emptyList(),
        val prossima: String? = null, val precedenti: Storia.Scontro? = null,
        val netto: Long = 0L, val rimanenti: Int = 0, val debitoRate: Long = 0L,
        val voci: List<String> = emptyList(), val seguiti: List<Player> = emptyList(),
        val andamento: List<Int> = emptyList(), val squadreLega: Int = 0,
        val minuti: Map<Long, Int> = emptyMap(), val minutiPartite: Int = 0,
        val rientri: Map<Long, String> = emptyMap()   // lavoro 112: squalificato → data del rientro
    )
    private val _societa = MutableStateFlow(SocietaStato())
    val societa: StateFlow<SocietaStato> = _societa

    fun aggiornaSocieta() { viewModelScope.launch(Dispatchers.IO + gestoreErrori) { caricaSocieta() } }

    private suspend fun caricaSocieta() {
        val me = selectedTeam.value ?: return
        val t = dao.team(me.id)
        val ops = FairPlay.decode(dao.stato("ffp_perdite"))
        val tutte = dao.matchesOnce(key(t), _season.value).filter { !Cup.isCup(it.round) }
        val prossimaPartita = tutte.filter { !it.played && (it.homeTeamId == t.id || it.awayTeamId == t.id) }.minByOrNull { it.round }
        val nomeProssima = prossimaPartita?.let { m -> dao.team(if (m.homeTeamId == t.id) m.awayTeamId else m.homeTeamId).name }
        val scontri = Storia.decodeScontri(dao.stato("scontri"))
        val netto = dao.movimentiStagioneOnce(t.id, _season.value)
            .filter { Bilancio.categoria(it.label) !in setOf("Mercato", "Mutui") }.sumOf { it.importo }
        val idSeguiti = decodeIds(dao.stato("preferiti")).toSet()
        val squal = Disciplina.decode(dao.stato("squal"))
        val rientri = dateRientro(t, squal)
        _societa.value = SocietaStato(
            rientri = rientri,
            gialli = Disciplina.decode(dao.stato("gialli")), squal = squal,
            arbitro = Disciplina.arbitro(dao.statoInt("c_partite") + 1, _season.value.hashCode().toLong()),
            richieste = Personalita.decode(dao.stato("richieste")),
            ffp = if (ops.isEmpty()) null else FairPlay.valuta(ops.map { -it.second }, t.budget),
            ffpBlocco = dao.stato("ffp_blocco") == _season.value,
            scontri = Storia.decodeScontri(dao.stato("scontri")), record = Storia.decodeRecord(dao.stato("storia_rec")),
            hall = Storia.decodeBandiere(dao.stato("storia_hall")),
            partite = Analisi.partiteMie(dao.matchesOnce(key(t), _season.value).filter { !Cup.isCup(it.round) }, t.id),
            stat = dao.statsOf(_season.value).filter { it.teamId == t.id },
            mutui = Mutui.decode(dao.stato("mutui")),
            prossima = nomeProssima, precedenti = nomeProssima?.let { scontri[it] },
            netto = netto, rimanenti = tutte.count { !it.played }, debitoRate = dao.stato("rate_mercato")?.toLongOrNull() ?: 0L,
            voci = dao.stato("voci").orEmpty().split("|").filter { it.isNotBlank() },
            seguiti = if (idSeguiti.isEmpty()) emptyList() else dao.allPlayers().filter { it.id in idSeguiti },
            andamento = dao.allTeams().filter { it.nazione == t.nazione && it.campionato == t.campionato }.let { lega ->
                it.androcalcio.engine.Andamento.posizioni(t.id, lega, dao.matchesOnce(key(t), _season.value).filter { !Cup.isCup(it.round) })
            },
            squadreLega = dao.allTeams().count { it.nazione == t.nazione && it.campionato == t.campionato },
            minuti = Minutaggio.decode(dao.stato(Minutaggio.KEY)), minutiPartite = dao.statoInt(Minutaggio.KEY_PARTITE)
        )
    }

    private fun decodeIds(s: String?): List<Long> = s.orEmpty().split(";").mapNotNull { it.toLongOrNull() }

    /** Preferiti: giocatori da seguire sul mercato. */
    fun togglePreferito(p: Player) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val l = decodeIds(dao.stato("preferiti")).toMutableList()
            if (!l.remove(p.id)) l.add(p.id)
            dao.setStato(Stato("preferiti", l.joinToString(";")))
            caricaSocieta()
        }
    }
    val preferiti: StateFlow<Set<Long>> = osserva("stato") { decodeIds(dao.stato("preferiti")).toSet() }
        .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    /** Capitano scelto (0 = automatico). */
    val capitanoScelto: StateFlow<Long> = osserva("stato") { dao.stato("capitano")?.toLongOrNull() ?: 0L }
        .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)
    fun scegliCapitano(p: Player?) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val id = p?.id ?: 0L
            dao.setStato(Stato("capitano", if (id == 0L) "" else id.toString()))
            Leadership.scelto = id
            if (p != null) _notice.value = "${p.name} è il nuovo capitano."
        }
    }

    /** Vicecapitano (0 = nessuno). */
    val viceScelto: StateFlow<Long> = osserva("stato") { dao.stato("vicecapitano")?.toLongOrNull() ?: 0L }
        .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)
    fun scegliVice(p: Player?) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val id = p?.id ?: 0L
            dao.setStato(Stato("vicecapitano", if (id == 0L) "" else id.toString()))
            Leadership.vice = id
            if (p != null) _notice.value = "${p.name} è il vicecapitano."
        }
    }

    /** Formazioni salvate: 3 posti con titolari, modulo e tattica. */
    /** Media forma per giocatore della squadra selezionata (solo chi ha giocato). */
    val formeRosa: StateFlow<Map<Long, Double>> = osserva("stato") {
        val tid = selectedTeam.value?.id ?: return@osserva emptyMap<Long, Double>()
        dao.playersOnce(tid).mapNotNull { p ->
            Forma.media(Forma.leggi(dao.stato(Forma.key(p.id))))?.let { p.id to it }
        }.toMap()
    }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    /** Giocatore del mese: miglior media delle ultime cinque partite (almeno tre voti). */
    val giocatoreDelMese: StateFlow<String?> = osserva("stato") {
        val tid = selectedTeam.value?.id ?: return@osserva null
        dao.playersOnce(tid).mapNotNull { p ->
            val v = Forma.leggi(dao.stato(Forma.key(p.id)))
            if (v.size >= 3) p.name to v.average() else null
        }.maxByOrNull { it.second }?.let { (nome, m) -> "$nome · media ${"%.1f".format(m).replace('.', ',')} nelle ultime partite" }
    }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /** Posizione attuale in classifica della tua squadra nel campionato in corso (null se non disponibile). */
    val posizioneOggi: StateFlow<Int?> = osserva("matches", "teams") {
        val t = selectedTeam.value ?: return@osserva null
        val lega = dao.allTeams().filter { it.nazione == t.nazione && it.campionato == t.campionato }
        val cl = standings(lega, dao.matchesOnce(key(t), _season.value).filter { !Cup.isCup(it.round) })
        cl.indexOfFirst { it.team.id == t.id }.takeIf { it >= 0 }?.plus(1)
    }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /** Calendario a giorni: oggi, data e avversario della prossima giornata, diario delle attività e preparazione. */
    data class GiornoStato(
        val oggi: java.time.LocalDate, val prossima: java.time.LocalDate?, val giornata: Int?,
        val avversario: String?, val casa: Boolean, val diario: Map<Long, CalendarioGiorni.Attivita>, val prep: Int,
        val etichetta: String = ""
    ) {
        val giornoPartita get() = prossima != null && !oggi.isBefore(prossima)
        val giorniMancanti get() = prossima?.let { java.time.temporal.ChronoUnit.DAYS.between(oggi, it).toInt() } ?: 0
    }

    private suspend fun calcolaGiorno(): GiornoStato? {
        val t = selectedTeam.value ?: return null
        val s = _season.value
        val ms = dao.matchesOnce(key(t), s) + dao.matchesOnce(Cup.key(t.nazione), s) + europaMia(t, s)
        val ultima = ms.filter { it.played }.maxOfOrNull { Turni.chiave(it) }
        val r = ms.filter { !it.played }.minOfOrNull { Turni.chiave(it) }
        val oggi = CalendarioGiorni.oggi(s, dao.stato(CalendarioGiorni.KEY_OGGI + s)?.toLongOrNull(), ultima)
        // La tua prossima partita: la prima che ti riguarda, anche se nel turno in corso riposi
        val mia = ms.filter { !it.played && (it.homeTeamId == t.id || it.awayTeamId == t.id) }.minByOrNull { Turni.chiave(it) }
        val turnoMio = mia?.let { Turni.chiave(it) } ?: r
        val avv = mia?.let { m -> dao.team(if (m.homeTeamId == t.id) m.awayTeamId else m.homeTeamId).name }
        return GiornoStato(oggi, turnoMio?.let { CalendarioGiorni.data(s, it) }, mia?.let { if (Cup.isCup(it.round)) null else it.round } ?: turnoMio?.let { Turni.giornata(it) },
            avv, mia?.homeTeamId == t.id,
            CalendarioGiorni.leggiDiario(dao.stato(CalendarioGiorni.KEY_DIARIO + s)), dao.statoInt(CalendarioGiorni.KEY_PREP),
            mia?.let { Turni.etichetta(it) }.orEmpty())
    }

    val giorno: StateFlow<GiornoStato?> = osserva("stato", "matches") { calcolaGiorno() }
        .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /** Salva l'esito dei giorni vissuti: rosa, preparazione, diario e nuovo giorno corrente. */
    private suspend fun salvaGiorni(rosa: List<Player>, prep: Int, diario: Map<Long, CalendarioGiorni.Attivita>, nuovoOggi: java.time.LocalDate) {
        val s = _season.value
        // Tutoraggio: passano tanti giorni quanti ne separano il giorno salvato dal nuovo
        val prima = dao.stato(CalendarioGiorni.KEY_OGGI + s)?.toLongOrNull()
        val giorniPassati = if (prima == null) 1 else (nuovoOggi.toEpochDay() - prima).toInt().coerceIn(1, 120)
        // lavoro 111: gli stop della tua squadra scendono di un giorno per ogni giorno vissuto
        val ultimoInf = Infortuni.leggiUltimo(dao.stato(Infortuni.KEY_ULTIMO))
        val teamInf = selectedTeam.value?.id
        val rosaInf = if (teamInf == null) rosa else {
            val n = if (ultimoInf[teamInf] == null) giorniPassati else Infortuni.giorniDa(ultimoInf, teamInf, nuovoOggi.toEpochDay())
            ultimoInf[teamInf] = maxOf(ultimoInf[teamInf] ?: 0L, nuovoOggi.toEpochDay())
            dao.setStato(Stato(Infortuni.KEY_ULTIMO, Infortuni.scriviUltimo(ultimoInf)))
            val rng = kotlin.random.Random.Default
            rosa.map { Infortuni.scala(it, n, rng, IdeeStaff.extraGuarigione(it.teamId)) }
        }
        dao.updatePlayers(Tutoraggio.avanza(rosaInf, giorniPassati))
        teamInf?.let { avanzaCantieri(nuovoOggi.toEpochDay(), it, giorniPassati) }
        processaMissioni(kotlin.random.Random.Default, nuovoOggi.toEpochDay(), giorniPassati)
        risolviOfferte()
        // Frecce su forma, SF e morale: confronto con i valori salvati all'ultimo giorno passato
        rosa.forEach { p ->
            dao.setStato(Stato(TendenzaFM.chiaveTendenza(p.id), TendenzaFM.codifica(TendenzaFM.calcola(p, dao.stato(TendenzaFM.chiaveUltimo(p.id))))))
            dao.setStato(Stato(TendenzaFM.chiaveUltimo(p.id), TendenzaFM.scrivi(p)))
        }
        // Carico leggero: la propensione agli infortuni scende piano
        rosa.filter { dao.stato(Fisio.chiaveCarico(it.id)) == "1" }.forEach { p ->
            val gia = dao.stato(Fisio.chiavePrev(p.id))?.toIntOrNull() ?: 0
            val nuovo = (gia + Fisio.puntiCarico(giorniPassati)).coerceAtMost(Fisio.PREV_MAX)
            if (nuovo != gia) { dao.setStato(Stato(Fisio.chiavePrev(p.id), nuovo.toString())); Fisio.riduzioni[p.id] = nuovo }
        }
        ricaricaCarico()
        dao.setStatoInt(CalendarioGiorni.KEY_PREP, prep)
        dao.setStato(Stato(CalendarioGiorni.KEY_DIARIO + s, CalendarioGiorni.scriviDiario(diario)))
        dao.setStato(Stato(CalendarioGiorni.KEY_OGGI + s, nuovoOggi.toEpochDay().toString()))
        registraStorico(nuovoOggi.toEpochDay())
        capoMensile(nuovoOggi, diario)
        eseguiDeleghe()
    }

    /** Registra abilità e potenziale dei tuoi giocatori e di quelli osservati, solo se sono cambiati dall'ultima volta. */
    private suspend fun registraStorico(giorno: Long) {
        val t = selectedTeam.value ?: return
        val ultimi = dao.ultimiStorici().associateBy { it.playerId }
        val osservati = reports.value.mapNotNull { dao.playerById(it.playerId) }
        val righe = (dao.playersOnce(t.id) + osservati).distinctBy { it.id }.mapNotNull { StoricoValori.nuovaRiga(ultimi[it.id], it, giorno) }
        if (righe.isNotEmpty()) dao.upsertStorico(righe)
    }

    /** Il preparatore capo è attivo: opzione accesa e preparatore generale assunto. Restituisce la sua abilità, o null. */
    private suspend fun capoAttivo(): Pair<Int, String>? {
        val t = selectedTeam.value ?: return null
        if (dao.stato(PreparatoreCapo.KEY_AUTO) == "0") return null
        val p = dao.allStaff().firstOrNull { it.teamId == t.id && it.role == Staffing.PREPARATORE && it.specialita == Staffing.GENERALE } ?: return null
        return p.skill to p.name
    }

    fun setPrepAuto(on: Boolean) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) { dao.setStato(Stato(PreparatoreCapo.KEY_AUTO, if (on) "1" else "0")); aggiornaExtra() }
    }

    /** A inizio mese: report del mese chiuso, crescita del vivaio e nuovo piano dei reparti. */
    private suspend fun capoMensile(oggi: java.time.LocalDate, diario: Map<Long, CalendarioGiorni.Attivita>) {
        val t = selectedTeam.value ?: return
        val mese = PreparatoreCapo.meseDi(oggi)
        val ultimo = dao.stato(PreparatoreCapo.KEY_MESE)
        var rosa = dao.playersOnce(t.id)
        var viv = dao.youthsOnce(t.id)
        // Squadra B e satellite: crescita mensile (più forte con un buon preparatore capo)
        val membriB = SquadraB.decode(dao.stato(SquadraB.KEY)).filterKeys { id -> rosa.any { it.id == id } }
        var cresB = 0
        if (ultimo != null && ultimo != mese && membriB.isNotEmpty()) {
            val rngB = kotlin.random.Random.Default
            val skB = capoAttivo()?.first ?: 50
            // Partita mensile della squadra B, simulata dall'allenatore in seconda (senza vice non si gioca)
            val vice = dao.allStaff().firstOrNull { it.teamId == t.id && it.role == Staffing.ASSISTENTE }
            var bonusB = 0.0
            if (vice != null) {
                val rosaB = rosa.filter { it.id in membriB }
                val avv = dao.allTeams().filter { it.id != t.id && it.nazione == t.nazione && !AllStar.isAllStar(it) }.randomOrNull(rngB)
                if (avv != null && rosaB.isNotEmpty()) {
                    val giovaniAvv = dao.playersOnce(avv.id).filter { it.age <= SquadraB.ETA_MAX }.map { it.overall }.sortedDescending().take(8)
                    val forzaAvv = if (giovaniAvv.size >= 5) giovaniAvv.average() else dao.playersOnce(avv.id).map { it.overall }.average() - 8
                    val (gf, gs) = SquadraB.partita(rosaB.map { it.overall }.average(), forzaAvv, vice.skill, rngB)
                    bonusB = SquadraB.bonusEsito(gf, gs)
                    dao.setStato(Stato(SquadraB.KEY_RIS, SquadraB.aggiungiRisultato(dao.stato(SquadraB.KEY_RIS), "$gf-$gs:${avv.name.replace("|", " ").replace(":", " ")}")))
                    avviso("Squadra B (allenatore in seconda): $gf-$gs contro ${avv.name}.")
                }
            }
            rosa = rosa.map { p ->
                val lv = membriB[p.id]
                if (lv != null && p.overall < p.potential && rngB.nextDouble() < SquadraB.probabilita(lv, skB, bonusB)) { cresB++; p.copy(overall = p.overall + 1) } else p
            }
            dao.updatePlayers(rosa.filter { it.id in membriB })
        }
        if (ultimo != null && ultimo != mese) {
            val capo = capoAttivo()
            if (capo != null) {
                val rng = kotlin.random.Random.Default
                val prima = PreparatoreCapo.decodifica(dao.stato(PreparatoreCapo.KEY_SNAP))
                val vivPrima = PreparatoreCapo.decodifica(dao.stato(PreparatoreCapo.KEY_SNAP_VIV))
                viv = viv.map { PreparatoreCapo.cresciVivaio(it, capo.first, rng) }
                dao.updateYouths(viv)
                val (piani, descr) = PreparatoreCapo.pianiReparti(rosa)
                Training.individuali = piani
                dao.setStato(Stato("allen_ind", Training.encodeInd(piani)))
                val mesePrec = ultimo
                val giorniMese = diario.filter { PreparatoreCapo.meseDi(java.time.LocalDate.ofEpochDay(it.key)) == mesePrec }.values
                val rep = PreparatoreCapo.report(capo.second, mesePrec, rosa, prima, viv, vivPrima,
                    giorniMese.count { it == CalendarioGiorni.Attivita.ALLENAMENTO || it == CalendarioGiorni.Attivita.RITIRO },
                    giorniMese.count { it == CalendarioGiorni.Attivita.RIPOSO }, descr,
                    if (membriB.isEmpty()) "" else "Squadra B/U23: ${membriB.size} giocatori (${membriB.count { it.value == 1 }} al satellite), $cresB miglioramenti.")
                dao.setStato(Stato(PreparatoreCapo.KEY_REPORT, PreparatoreCapo.aggiungi(dao.stato(PreparatoreCapo.KEY_REPORT), rep)))
                _notice.value = "📋 Report mensile del preparatore capo disponibile (scheda Rosa)."
            }
        }
        if (ultimo != null && ultimo != mese) psicologoMensile(ultimo)
        if (ultimo != null && ultimo != mese) iniziativeMensili(ultimo)   // lavoro 108: le 100 idee dello staff
        if (ultimo != null && ultimo != mese) tvMensile(ultimo)
        if (ultimo != null && ultimo != mese) {
            // Amichevoli su invito: due club della tua nazione ti propongono una partita
            val rngI = kotlin.random.Random.Default
            val candidati = dao.allTeams().filter { it.id != t.id && it.nazione == t.nazione && !AllStar.isAllStar(it) }
            dao.setStato(Stato(SquadraB.KEY_INVITI, candidati.shuffled(rngI).take(2).joinToString(",") { it.id.toString() }))
        }
        if (ultimo != mese) {
            dao.setStato(Stato(PreparatoreCapo.KEY_SNAP, PreparatoreCapo.codifica(rosa.associate { it.id to it.overall })))
            dao.setStato(Stato(PreparatoreCapo.KEY_SNAP_VIV, PreparatoreCapo.codifica(viv.associate { it.id to it.overall })))
            dao.setStato(Stato(PreparatoreCapo.KEY_MESE, mese))
        }
    }

    /** Nei soli giorni di allenamento può scoppiare una lite (vedi Spogliatoio.lite). */
    private suspend fun provaLite(me: Long, giorno: Long) {
        if (_evento.value != null) return
        val ultima = dao.statoInt("lite_ultima")
        if (ultima != 0 && giorno - ultima in 0 until Spogliatoio.LITE_PAUSA) return
        val e = Spogliatoio.lite(dao.playersOnce(me), dao.statoInt(StatoKeys.CLIMA), kotlin.random.Random.Default) ?: return
        dao.setStatoInt("lite_ultima", giorno.toInt(), 0, Int.MAX_VALUE)
        _evento.value = e
    }

    /** Vive il giorno corrente con l'attività scelta e passa al giorno dopo. */
    fun viviGiorno(a: CalendarioGiorni.Attivita) {
        avanzaGiorni {
            val g = calcolaGiorno() ?: return@avanzaGiorni
            val t = selectedTeam.value ?: return@avanzaGiorni
            if (g.giornoPartita) { _notice.value = "Oggi si gioca: vai alla partita."; return@avanzaGiorni }
            if (a == CalendarioGiorni.Attivita.RITIRO) {
                if (g.oggi.monthValue !in 7..8) { _notice.value = "Il ritiro si fa solo a luglio e agosto."; return@avanzaGiorni }
                val tt = dao.team(t.id)
                if (tt.budget < CalendarioGiorni.COSTO_RITIRO) { _notice.value = "Budget insufficiente per il ritiro."; return@avanzaGiorni }
                dao.updateTeam(tt.copy(budget = tt.budget - CalendarioGiorni.COSTO_RITIRO))
                registra(tt.id, "Ritiro precampionato", -CalendarioGiorni.COSTO_RITIRO, tt.budget - CalendarioGiorni.COSTO_RITIRO)
            }
            val diario = g.diario.toMutableMap().also { it[g.oggi.toEpochDay()] = a }
            salvaGiorni(dao.playersOnce(t.id).map { CalendarioGiorni.applica(it, a) }, CalendarioGiorni.prep(g.prep, a), diario, g.oggi.plusDays(1))
            if (a == CalendarioGiorni.Attivita.ALLENAMENTO) provaLite(t.id, g.oggi.toEpochDay())
            _notice.value = "${a.icona} ${a.label} · ${CalendarioGiorni.nomeGiorno(g.oggi)}"
        }
    }

    /** Casella messaggi (persistita in Stato "posta"). */
    val posta: StateFlow<List<Posta.Messaggio>> =
        osserva("stato") { Posta.decode(dao.stato(Posta.KEY)) }
            .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private suspend fun fotoPosta(): Posta.Snapshot? {
        val t = selectedTeam.value ?: return null
        val s = _season.value
        val rosa = dao.playersOnce(t.id)
        val coppe = dao.matchesOnce(Cup.key(t.nazione), s).size + europaMia(t, s).size
        return Posta.Snapshot(
            finestraAperta = mercatoAperto(),
            infortunati = rosa.filter { it.injuredRounds > 0 }.map { it.id }.toSet(),
            scadenze = rosa.filter { it.contract <= 1 }.map { it.id }.toSet(),
            offerte = ClubOffer.decode(dao.stato("offerte")).size,
            richieste = Personalita.decode(dao.stato("richieste")).size,
            candidati = Annunci.decodeCand(dao.stato(Annunci.KEY_CAND + t.id)).size,
            cantieri = Migliorie.decodeCantieri(dao.stato("migliorie_cantieri")).size,
            partiteCoppa = coppe,
            staffInScadenza = dao.allStaff().filter { it.teamId == t.id && it.contract <= 1 }
                .map { Staffing.roleName(it.role, it.specialita) + " " + it.name }.toSet(),
            sponsorInScadenza = SponsorDeal.decode(dao.stato("sponsor")).filter { it.years <= 1 }.map { it.name }.toSet(),
            reportMese = dao.stato(PreparatoreCapo.KEY_MESE).orEmpty()
        )
    }

    private suspend fun salvaPosta(nuovi: List<Posta.Messaggio>) {
        if (nuovi.isEmpty()) return
        val P = Posta
        dao.setStato(Stato(P.KEY, P.encode(P.decode(dao.stato(P.KEY)) + nuovi)))
    }

    fun segnaPostaLetta() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val P = Posta
            dao.setStato(Stato(P.KEY, P.encode(P.decode(dao.stato(P.KEY)).map { it.copy(letto = true) })))
        }
    }

    /** Un giorno con l'attività automatica (o del preparatore capo). Restituisce false se è giorno di partita. */
    private suspend fun vivi1Giorno(): Boolean {
        val g = calcolaGiorno() ?: return false
        val t = selectedTeam.value ?: return false
        val partita = g.prossima ?: return false
        aggiornaModIniziative()
        if (g.giornoPartita) return false
        val rosa = dao.playersOnce(t.id)
        val capo = capoAttivo()
        val (nuova, a) = if (capo != null) PreparatoreCapo.giornata(rosa, g.oggi, partita, capo.first)
            else CalendarioGiorni.automatica(g.oggi, partita).let { x -> rosa.map { CalendarioGiorni.applica(it, x) } to x }
        val diario = g.diario.toMutableMap().also { it[g.oggi.toEpochDay()] = a }
        salvaGiorni(nuova, CalendarioGiorni.prep(g.prep, a), diario, g.oggi.plusDays(1))
        if (a == CalendarioGiorni.Attivita.ALLENAMENTO) provaLite(t.id, g.oggi.toEpochDay())
        applicaSospesiImprevisti(t.id, g.oggi.toEpochDay())
        provaImprevisto(t.id, g.oggi.toEpochDay(), 1)
        giornoMercatoMondo(g.oggi.toEpochDay(), 1)
        return true
    }

    /** true mentre passano i giorni: un secondo tocco non fa partire un altro avanzamento. */
    private val avanzando = java.util.concurrent.atomic.AtomicBoolean(false)

    private fun avanzaGiorni(blocco: suspend () -> Unit) {
        if (bloccatoDaChiusura() || !avanzando.compareAndSet(false, true)) return
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            try { blocco() } finally { avanzando.set(false) }
        }
    }

    /** CONTINUA ibrido: passa i giorni da solo e si ferma al prossimo evento o alla partita. */
    fun continuaGiorno() {
        avanzaGiorni {
            var giorni = 0
            imprevistiArrivati = 0
            mercatoNovita = 0
            val nuovi = mutableListOf<Posta.Messaggio>()
            while (giorni < 120) {
                val prima = fotoPosta()
                if (!vivi1Giorno()) break
                giorni++
                val dopo = fotoPosta()
                val g = calcolaGiorno()
                if (prima != null && dopo != null && g != null) {
                    val nomi = dao.playersOnce(selectedTeam.value!!.id).associate { it.id to it.name }
                    nuovi += Posta.diff(prima, dopo, nomi, g.oggi.toEpochDay())
                }
                if (nuovi.isNotEmpty() || _evento.value != null || imprevistiArrivati > 0 || mercatoNovita > 0) break
            }
            salvaPosta(nuovi)
            val g = calcolaGiorno()
            _notice.value = when {
                giorni == 0 -> "Oggi si gioca: vai alla partita."
                nuovi.isNotEmpty() -> "${nuovi.size} nuovi messaggi · $giorni giorni passati"
                imprevistiArrivati > 0 -> "Le conseguenze di un imprevisto sono arrivate: leggi la posta · $giorni giorni passati"
                mercatoNovita > 0 -> "Novità di mercato: leggi la posta o Mercato › Offerte · $giorni giorni passati"
                g?.giornoPartita == true -> "Giorno della partita ($giorni giorni passati)."
                else -> "$giorni giorni passati."
            }
        }
    }

    /** Salta al giorno della partita: allenamento, con riposo ogni tre giorni e il giorno prima. */
    fun saltaAllaPartita() {
        avanzaGiorni { portaAlGiornoPartita(true) }
    }

    /** Vive in automatico i giorni che mancano alla partita. Restituisce quanti ne ha vissuti. */
    private suspend fun portaAlGiornoPartita(avvisa: Boolean): Int {
        run {
            val g = calcolaGiorno() ?: return 0
            val t = selectedTeam.value ?: return 0
            val partita = g.prossima ?: return 0
            var rosa = dao.playersOnce(t.id)
            var prep = g.prep
            val diario = g.diario.toMutableMap()
            var d = g.oggi
            var n = 0
            val capo = capoAttivo()
            while (d.isBefore(partita)) {
                val (nuova, a) = if (capo != null) PreparatoreCapo.giornata(rosa, d, partita, capo.first)
                    else CalendarioGiorni.automatica(d, partita).let { x -> rosa.map { CalendarioGiorni.applica(it, x) } to x }
                rosa = nuova
                prep = CalendarioGiorni.prep(prep, a)
                diario[d.toEpochDay()] = a
                d = d.plusDays(1); n++
            }
            if (n == 0) { if (avvisa) _notice.value = "Oggi si gioca: vai alla partita."; return 0 }
            salvaGiorni(rosa, prep, diario, partita)
            applicaSospesiImprevisti(t.id, partita.toEpochDay())
            provaImprevisto(t.id, partita.toEpochDay(), n)
            giornoMercatoMondo(partita.toEpochDay(), n)
            if (avvisa) _notice.value = "Giorno della partita: ${CalendarioGiorni.nomeGiorno(partita)} ($n giorni vissuti)."
            return n
        }
    }

    /** Si gioca solo nel giorno della partita; la preparazione accumulata diventa morale. */
    private suspend fun prontoPerLaPartita(): Boolean {
        selectedTeam.value?.let { pulisciRuoliPanchina(it.id) }
        capoAttivo()?.let { c ->
            val t = selectedTeam.value
            if (t != null) setTraining(PreparatoreCapo.piano(dao.playersOnce(t.id), c.first, dao.statoInt(MK.GIORNATA)))
        }
        var g = calcolaGiorno() ?: return true
        if (g.prossima != null && !g.giornoPartita) {
            // Mai bloccare il gioco: i giorni che mancano passano in automatico (allenamento e riposo)
            val n = portaAlGiornoPartita(false)
            _notice.value = "Sono passati $n giorni di preparazione automatica."
            g = calcolaGiorno() ?: return true
        }
        if (g.prep > 0) {
            val t = selectedTeam.value ?: return true
            dao.updatePlayers(dao.playersOnce(t.id).map { it.copy(morale = (it.morale + g.prep * 2).coerceAtMost(99)) })
            dao.setStatoInt(CalendarioGiorni.KEY_PREP, 0)
        }
        return true
    }

    val formazioniSalvate: StateFlow<List<FormazioniSalvate.Preset?>> = osserva("stato") { FormazioniSalvate.decode(dao.stato(FormazioniSalvate.KEY)) }
        .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), List(FormazioniSalvate.POSTI) { null })
    fun salvaFormazione(posto: Int) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val xi = players.value.filter { it.starter }.map { it.id }
            val l = FormazioniSalvate.decode(dao.stato(FormazioniSalvate.KEY)).toMutableList()
            l[posto] = FormazioniSalvate.Preset("${_formation.value.label} · ${_mentality.value.label}", _formation.value.ordinal,
                _mentality.value.ordinal, _pressing.value.ordinal, _line.value.ordinal, xi)
            dao.setStato(Stato(FormazioniSalvate.KEY, FormazioniSalvate.encode(l)))
            _notice.value = "Formazione salvata nel posto ${posto + 1}."
        }
    }
    fun caricaFormazione(posto: Int) {
        viewModelScope.launch(gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val p = FormazioniSalvate.decode(dao.stato(FormazioniSalvate.KEY)).getOrNull(posto) ?: return@launch
            Formation.values().getOrNull(p.modulo)?.let { setFormation(it) }
            Mentality.values().getOrNull(p.mentalita)?.let { setMentality(it) }
            Pressing.values().getOrNull(p.pressing)?.let { setPressing(it) }
            DefLine.values().getOrNull(p.linea)?.let { setLine(it) }
            val ps = dao.playersOnce(me.id)
            val xi = p.titolari.filter { id -> ps.any { it.id == id } }.toSet()
            dao.updatePlayers(ps.map { it.copy(starter = it.id in xi) })
            _notice.value = if (xi.size < p.titolari.size) "Formazione caricata: ${p.titolari.size - xi.size} titolari non sono più in rosa."
                else "Formazione ${posto + 1} caricata."
        }
    }

    // ---- Le mie tattiche (10/12): salvate con un nome, caricabili quando vuoi ----
    val tattichePersonali: StateFlow<List<TattichePersonali.Tattica>> = osserva("stato") { TattichePersonali.decode(dao.stato(TattichePersonali.KEY)) }
        .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun salvaTatticaMia(nome: String) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val t = selectedTeam.value ?: return@launch
            val rosa = dao.playersOnce(t.id)
            val xi = rosa.filter { it.starter }
            val tt = TattichePersonali.Tattica(
                nome, _formation.value.ordinal, _mentality.value.ordinal, _pressing.value.ordinal, _line.value.ordinal,
                _ampiezza.value.ordinal, _fasce.value.ordinal, _schemaPiazzati.value.ordinal,
                _piano.value.codifica(), Istruzioni.codifica(_istruzioni.value),
                xi.map { it.id }, xi.associate { it.id to (it.ruoloPartita to it.compito) }
            )
            val l = TattichePersonali.decode(dao.stato(TattichePersonali.KEY))
            val nuova = TattichePersonali.salva(l, tt)
            if (nuova == null) {
                _notice.value = if (TattichePersonali.pulisciNome(nome).isEmpty()) "Scrivi un nome per la tattica."
                    else "Hai già ${TattichePersonali.MAX} tattiche: eliminane una."
            } else {
                dao.setStato(Stato(TattichePersonali.KEY, TattichePersonali.encode(nuova)))
                _notice.value = "Tattica \"${TattichePersonali.pulisciNome(nome)}\" salvata."
            }
        }
    }

    fun eliminaTatticaMia(nome: String) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val l = TattichePersonali.decode(dao.stato(TattichePersonali.KEY))
            dao.setStato(Stato(TattichePersonali.KEY, TattichePersonali.encode(TattichePersonali.elimina(l, nome))))
        }
    }

    fun caricaTatticaMia(nome: String) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val t = TattichePersonali.decode(dao.stato(TattichePersonali.KEY)).firstOrNull { it.nome.equals(nome, ignoreCase = true) } ?: return@launch
            Formation.values().getOrNull(t.modulo)?.let { setFormation(it) }
            Mentality.values().getOrNull(t.mentalita)?.let { setMentality(it) }
            Pressing.values().getOrNull(t.pressing)?.let { setPressing(it) }
            DefLine.values().getOrNull(t.linea)?.let { setLine(it) }
            Ampiezza.values().getOrNull(t.ampiezza)?.let { setAmpiezza(it) }
            Fasce.values().getOrNull(t.fasce)?.let { setFasce(it) }
            SchemaPiazzati.values().getOrNull(t.schema)?.let { setSchemaPiazzati(it) }
            setPiano(PianoTattico.decodifica(t.piano))
            val rosa = dao.playersOnce(me.id)
            val ids = rosa.map { it.id }.toSet()
            salvaIstruzioni(Istruzioni.pulisci(Istruzioni.decodifica(t.istruzioni), ids))
            val xi = t.titolari.filter { it in ids && rosa.first { p -> p.id == it }.injuredRounds == 0 }.toSet()
            dao.updatePlayers(rosa.map { p ->
                val r = t.ruoli[p.id]
                var q = if (xi.size == 11 || xi.isNotEmpty()) p.copy(starter = p.id in xi) else p
                if (r != null && p.id in xi) q = q.copy(ruoloPartita = r.first, compito = r.second)
                q
            })
            val mancano = t.titolari.size - xi.size
            _notice.value = if (mancano > 0) "Tattica \"${t.nome}\" caricata: $mancano titolari non disponibili (ceduti o infortunati), completa l'undici."
                else "Tattica \"${t.nome}\" caricata."
        }
    }

    /** Allenamento individuale: un giocatore segue un focus diverso dalla squadra (null = come la squadra). */
    val allenamentoInd: StateFlow<Map<Long, Int>> = osserva("stato") { Training.decodeInd(dao.stato("allen_ind")).mapValues { it.value.ordinal } }
        .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())
    fun setAllenamentoInd(p: Player, focus: Int?) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val m = Training.decodeInd(dao.stato("allen_ind")).toMutableMap()
            if (focus == null) m.remove(p.id) else m[p.id] = TrainFocus.values()[focus]
            Training.individuali = m
            dao.setStato(Stato("allen_ind", Training.encodeInd(m)))
        }
    }

    /** Cartelloni dello stadio: contratti e offerte, con la stagione in corso (anno di inizio). */
    data class CartelloniStato(val dati: Cartelloni.Dati = Cartelloni.Dati(emptyList(), emptyList()), val anno: Int = 2026,
                               val lcd: Boolean = false, val sponsor: List<String> = emptyList())
    val cartelloni: StateFlow<CartelloniStato> = osserva("stato") {
        CartelloniStato(Cartelloni.decode(dao.stato(Cartelloni.KEY)), prefs.getInt("season_year", 2026), haLcd(),
            SponsorDeal.decode(dao.stato("sponsor")).map { d -> d.name })
    }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CartelloniStato())

    /** Spot dei megaschermi scelti in Marketing (22/12). */
    val spotScelte: StateFlow<Map<String, it.androcalcio.engine.SpotMarketing.Scelta>> = osserva("stato") {
        it.androcalcio.engine.SpotMarketing.decode(dao.stato(it.androcalcio.engine.SpotMarketing.KEY))
    }.sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())
    fun scegliSpot(sponsor: String, s: it.androcalcio.engine.SpotMarketing.Scelta) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val m = it.androcalcio.engine.SpotMarketing.decode(dao.stato(it.androcalcio.engine.SpotMarketing.KEY)) + (sponsor to s)
            dao.setStato(Stato(it.androcalcio.engine.SpotMarketing.KEY, it.androcalcio.engine.SpotMarketing.encode(m)))
        }
    }

    private suspend fun haLcd() = "lcd" in Migliorie.decodeFatte(dao.stato("migliorie_fatte"))

    /** All'apertura della schermata Stadio: offerte nuove per i settori liberi, una volta per stagione. */
    fun preparaCartelloni() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val anno = prefs.getInt("season_year", 2026)
            val d = Cartelloni.decode(dao.stato(Cartelloni.KEY))
            val lcd = haLcd()
            val appenaLcd = lcd && dao.stato("cartelloni_lcd") == null   // appena montati gli LCD: arrivano altre offerte
            if (!Cartelloni.servonoOfferte(d, anno) && !appenaLcd) return@launch
            if (appenaLcd) dao.setStato(Stato("cartelloni_lcd", "1"))
            // base: sponsor di maglia firmato, altrimenti quanto ne offrirebbe uno oggi (3 anni)
            val maglia = SponsorDeal.decode(dao.stato("sponsor")).firstOrNull { it.tipo == "maglia" }?.annual
                ?: Sponsors.annual(myStrength(me.id), 0, Sponsors.fama(dao.statoInt(StatoKeys.TIFOSI), dao.statoInt(StatoKeys.REPUTAZIONE)), 3)
            dao.setStato(Stato(Cartelloni.KEY, Cartelloni.encode(Cartelloni.nuoveOfferte(d, anno, maglia, kotlin.random.Random.Default,
                if (lcd) Cartelloni.MAX_LCD else 1))))
        }
    }

    fun accettaCartellone(o: Cartelloni.Voce) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val anno = prefs.getInt("season_year", 2026)
            val nuovo = Cartelloni.accetta(Cartelloni.decode(dao.stato(Cartelloni.KEY)), o, anno, if (haLcd()) Cartelloni.MAX_LCD else 1)
            if (nuovo == null) { _notice.value = "Offerta non più disponibile."; return@launch }
            dao.setStato(Stato(Cartelloni.KEY, Cartelloni.encode(nuovo)))
            val nome = Cartelloni.settore(o.settore)?.nome ?: o.settore
            _notice.value = "Cartelloni $nome: ${o.societa}, ${money(o.annuo)} l'anno per ${o.anni} ${if (o.anni == 1) "anno" else "anni"}."
        }
    }

    /** Allenatori dei fondamentali: assegnazioni salvate (specialità -> giocatori). */
    val fondamentali: StateFlow<Map<String, List<Long>>> = osserva("stato") { Fondamentali.decode(dao.stato(Fondamentali.KEY)) }
        .sicuro().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    /** Assegna un giocatore all'allenatore di un fondamentale (null = nessuno), se l'allenatore c'è e ha posto. */
    fun setFondamentale(p: Player, spec: String?) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val m = Fondamentali.decode(dao.stato(Fondamentali.KEY)).mapValues { e -> e.value.filter { it != p.id } }.toMutableMap()
            if (spec != null) {
                val st = dao.staffOnce(me.id)
                val rosa = dao.playersOnce(me.id).map { it.id }.toSet()
                val all = st.firstOrNull { it.role == Staffing.TECNICO && it.specialita == spec }
                val f = Fondamentali.perSpec(spec) ?: return@launch
                if (all == null) { _notice.value = "Nessun allenatore per ${f.nome}: assumilo dallo Staff."; return@launch }
                // tiene solo chi conta davvero (in rosa, entro i posti) prima di aggiungere
                m[spec] = m[spec].orEmpty().filter { it in rosa }.take(Fondamentali.posti(all.skill))
                if (m[spec]!!.size >= Fondamentali.posti(all.skill)) { _notice.value = "${all.name} segue già ${m[spec]!!.size} giocatori."; return@launch }
                m[spec] = m[spec]!! + p.id
                _notice.value = "${p.name} segue ${f.nome} con ${all.name}."
            }
            dao.setStato(Stato(Fondamentali.KEY, Fondamentali.encode(m)))
        }
    }

    /** All'avvio rimette in funzione capitano e allenamenti individuali salvati. */
    private fun ripristinaScelte() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            Leadership.scelto = dao.stato("capitano")?.toLongOrNull() ?: 0L
            Leadership.vice = dao.stato("vicecapitano")?.toLongOrNull() ?: 0L
            _premio.value = dao.stato(PremioPartita.KEY) == "1"
            Training.individuali = Training.decodeInd(dao.stato("allen_ind"))
            Tratti.decode(dao.stato("tratti"))
        }
    }
    private fun avvio6() { ripristinaScelte() }

    /** Riposo automatico: i titolari stanchi cedono il posto a un sostituto riposato dello stesso ruolo. */
    fun riposoAutomatico() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val rosa = dao.playersOnce(me.id)
            val squal = Disciplina.decode(dao.stato("squal")).keys
            val coppie = Analisi.riposo(rosa, squal)
            if (coppie.isEmpty()) { _notice.value = "Nessun cambio utile: nessun titolare stanco ha un sostituto riposato."; return@launch }
            coppie.forEach { (esce, entra) ->
                dao.updatePlayer(esce.copy(starter = false))
                dao.updatePlayer(entra.copy(starter = true))
            }
            _notice.value = "Riposo: " + coppie.joinToString(", ") { "${it.first.name} → ${it.second.name}" }
            caricaSocieta()
        }
    }

    /** Voce di mercato: a volte un club segue uno dei tuoi migliori giocatori. Ne restano al massimo sei. */
    private suspend fun generaVoce(rng: kotlin.random.Random) {
        if (rng.nextDouble() > 0.35) return
        val me = selectedTeam.value ?: return
        val mio = dao.playersOnce(me.id).sortedByDescending { it.overall }.take(8).ifEmpty { return }.random(rng)
        val club = dao.allTeams().filter { it.nazione == me.nazione && it.id != me.id && !AllStar.isAllStar(it) }.ifEmpty { return }.random(rng)
        val cifra = (Market.value(mio) * (0.9 + rng.nextDouble() * 0.5)).toLong()
        val g = dao.statoInt(MK.GIORNATA)
        val testo = "${DateGiornate.breve(java.time.LocalDate.ofEpochDay(oggiEpoch()))}: il ${club.name} segue ${mio.name}. Si parla di ${money(cifra)}."
        val l = listOf(testo) + dao.stato("voci").orEmpty().split("|").filter { it.isNotBlank() }
        dao.setStato(Stato("voci", l.take(6).joinToString("|")))
    }

    // ---- Backup su file ----
    fun esportaSlot(n: Int, uri: android.net.Uri) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val ok = try { ctx.contentResolver.openOutputStream(uri)?.use { SaveSlots.esporta(ctx, n, it) } ?: false } catch (e: Exception) { false }
            _notice.value = if (ok) "Slot $n esportato nel file." else "Esportazione non riuscita (slot vuoto o file non scrivibile)."
        }
    }

    /** Condivide uno slot con il menu di Android (WhatsApp, email, Drive): file zip con nome chiaro. */
    fun condividiSlot(n: Int) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val info = SaveSlots.list(ctx).firstOrNull { it.n == n }
            if (info == null || info.empty) { _notice.value = "Lo slot $n è vuoto."; return@launch }
            val dir = java.io.File(ctx.cacheDir, "condivisi").apply { mkdirs() }
            dir.listFiles()?.filter { it.name.startsWith("Androcalcio_") && it.name.endsWith(".zip") }?.forEach { it.delete() }
            val f = java.io.File(dir, "Androcalcio_${it.androcalcio.ui.nomeFile(info)}.zip")
            val ok = try { f.outputStream().use { SaveSlots.esporta(ctx, n, it) } } catch (e: Exception) { false }
            if (!ok) { _notice.value = "Non riesco a preparare il file da condividere."; return@launch }
            val uri = androidx.core.content.FileProvider.getUriForFile(ctx, ctx.packageName + ".files", f)
            val i = android.content.Intent(android.content.Intent.ACTION_SEND).setType("application/zip")
                .putExtra(android.content.Intent.EXTRA_STREAM, uri)
                .putExtra(android.content.Intent.EXTRA_TEXT, "Carriera Androcalcio: ${info.teamName}, stagione ${info.season}. Aprila con Salvataggi › Importa.")
                .addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            withContext(Dispatchers.Main) {
                ctx.startActivity(android.content.Intent.createChooser(i, "Condividi la carriera").addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }

    /** Riepilogo della stagione in CSV: classifica, rosa, bilancio. */
    fun esportaCsv(uri: android.net.Uri) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val t = selectedTeam.value ?: return@launch
            val ok = try {
                val lega = dao.allTeams().filter { it.nazione == t.nazione && it.campionato == t.campionato }
                val cl = it.androcalcio.engine.standings(lega, dao.matchesOnce(key(t), _season.value).filter { !Cup.isCup(it.round) })
                val st = dao.statsOf(_season.value).associateBy { it.playerId }
                val testo = it.androcalcio.engine.EsportaCsv.riepilogo(_season.value, t.name, cl, dao.playersOnce(t.id),
                    st.mapValues { it.value.gol }, st.mapValues { it.value.presenze },
                    Bilancio.riepilogo(dao.movimentiStagioneOnce(t.id, _season.value)))
                ctx.contentResolver.openOutputStream(uri)?.use { it.write(("\uFEFF" + testo).toByteArray(Charsets.UTF_8)) } != null
            } catch (e: Exception) { false }
            _notice.value = if (ok) "Riepilogo esportato in CSV." else "Esportazione CSV non riuscita."
        }
    }

    fun importaSlot(n: Int, uri: android.net.Uri) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val ok = try { ctx.contentResolver.openInputStream(uri)?.use { SaveSlots.importa(ctx, n, it, db.openHelper.readableDatabase.version) } ?: false } catch (e: Exception) { false }
            _slots.value = SaveSlots.list(ctx)
            _notice.value = if (ok) "File importato nello slot $n. Premi Carica per giocarlo." else "File non valido o di un'altra versione dell'app: non posso importarlo."
        }
    }

    /** Lavoro 112: data della prima partita che ogni squalificato potrà giocare (se già in calendario). */
    private suspend fun dateRientro(t: Team, squal: Map<Long, Int>): Map<Long, String> {
        if (squal.isEmpty()) return emptyMap()
        val s = _season.value
        val turni = (dao.matchesOnce(key(t), s) + dao.matchesOnce(Cup.key(t.nazione), s) + europaMia(t, s))
            .filter { !it.played && (it.homeTeamId == t.id || it.awayTeamId == t.id) }.map { Turni.chiave(it) }
        val anno = DateGiornate.anno(s)
        return squal.mapNotNull { (id, n) ->
            Disciplina.turnoRientro(turni, n)?.let { id to DateGiornate.breve(Turni.data(anno, it)) }
        }.toMap()
    }

    /** Dopo ogni tua partita: scontri diretti e cartellini (diffide, squalifiche, rossi). */
    private suspend fun societaDopoPartita(me: Team, opp: Team, gf: Int, gs: Int, r: MatchReport, live: Boolean) {
        dao.setStato(Stato("scontri", Storia.encodeScontri(Storia.aggiornaScontro(Storia.decodeScontri(dao.stato("scontri")), opp.name, gf, gs))))
        if (gf > gs) {
            val premio = Sponsors.premioVittoria(SponsorDeal.decode(dao.stato("sponsor")).sumOf { it.annual }, gs == 0)
            val tt = dao.team(me.id)
            dao.updateTeam(tt.copy(budget = tt.budget + premio))
            registra(tt.id, "Sponsor: premio vittoria", premio, tt.budget + premio)
        }
        val rng = kotlin.random.Random.Default
        val inCampo = r.playedPlayers.filter { it.teamId == me.id }
        if (inCampo.isEmpty()) return
        val arb = Disciplina.arbitro(dao.statoInt("c_partite"), _season.value.hashCode().toLong())
        val prima = Disciplina.Registro(Disciplina.decode(dao.stato("gialli")), Disciplina.decode(dao.stato("squal")))
        val ids = inCampo.map { it.id }.toSet()
        // Cartellini veri della partita: la doppia ammonizione vale come rosso e non conta come due gialli
        val esito = Disciplina.Esito(
            r.events.filter { it.type == EventType.YELLOW && it.playerId in ids && it.playerId !in r.espulsi }.map { it.playerId },
            r.espulsi.filter { it in ids })
        val dopo = Disciplina.applica(prima, prima.squal.keys, esito, rng)
        dao.setStato(Stato("gialli", Disciplina.encode(dopo.gialli)))
        dao.setStato(Stato("squal", Disciplina.encode(dopo.squal)))
        val nome = (dao.playersOnce(me.id).associateBy { it.id })
        val note = ArrayList<String>()
        val rientri = dateRientro(dao.team(me.id), dopo.squal)
        fun rientro(id: Long) = rientri[id]?.let { " Rientra $it." } ?: ""
        esito.rossi.forEach { id -> nome[id]?.let { note += "Espulso ${it.name}: ${dopo.squal[id] ?: 1} giornate di squalifica." + rientro(id) } }
        esito.gialli.filter { dopo.squal[it] != null && (prima.squal[it] ?: 0) < (dopo.squal[it] ?: 0) && it !in esito.rossi }
            .forEach { id -> nome[id]?.let { note += "${it.name} squalificato per somma di ammonizioni." + rientro(id) } }
        Disciplina.diffidati(dopo).filter { (prima.gialli[it] ?: 0) < Disciplina.DIFFIDA }
            .forEach { id -> nome[id]?.let { note += "${it.name} è diffidato." } }
        if (note.isNotEmpty()) avviso(note.joinToString(" "))
    }

    /** Dopo la partita: la personalità cambia il morale; i mercenari chiedono aumenti, gli ambiziosi la cessione. */
    private suspend fun personalitaDopoPartita(meId: Long, gf: Int, gs: Int) {
        val rosa = dao.playersOnce(meId)
        if (rosa.isEmpty()) return
        val nessunTitolare = rosa.none { it.starter }
        val mente = Mente.decode(dao.stato(Mente.KEY))
        dao.updatePlayers(rosa.map { p ->
            val giocato = nessunTitolare || p.starter
            val d = Mente.correggiMorale(Personalita.moraleDopo(p, gf, gs, giocato), Mente.valori(p, mente))
            p.copy(morale = (p.morale + d).coerceIn(0, 100))
        })
        val esistenti = Personalita.decode(dao.stato("richieste")).filter { rq -> rosa.any { it.id == rq.playerId } }
        val nuove = Personalita.nuove(dao.playersOnce(meId), esistenti, kotlin.random.Random.Default)
        dao.setStato(Stato("richieste", Personalita.encode(esistenti + nuove)))
        if (nuove.isNotEmpty()) {
            val nomi = rosa.associateBy { it.id }
            avviso(nuove.joinToString(" ") { rq ->
                val n = nomi[rq.playerId]?.name ?: "Un giocatore"
                if (rq.tipo == Personalita.Richiesta.AUMENTO) "$n chiede un aumento (vedi Società)." else "$n chiede di essere ceduto (vedi Società)."
            })
        }
    }

    fun rispondiRichiesta(rq: Personalita.Richiesta, accetta: Boolean) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val resto = Personalita.decode(dao.stato("richieste")).filter { it.playerId != rq.playerId }
            dao.setStato(Stato("richieste", Personalita.encode(resto)))
            val p = dao.playerById(rq.playerId)
            if (p == null || p.teamId != me.id) { caricaSocieta(); return@launch }
            when {
                rq.tipo == Personalita.Richiesta.AUMENTO && accetta -> {
                    dao.updatePlayer(p.copy(salary = rq.importo, morale = (p.morale + 12).coerceAtMost(100)))
                    _notice.value = "${p.name} ha accettato il nuovo ingaggio di ${money(rq.importo)} l'anno."
                }
                rq.tipo == Personalita.Richiesta.AUMENTO -> {
                    dao.updatePlayer(p.copy(morale = (p.morale - 10).coerceAtLeast(0)))
                    _notice.value = "${p.name} resta, ma non l'ha presa bene."
                }
                accetta -> {
                    // Lavoro 5: niente più vendita immediata, va nella lista vendite al valore di mercato
                    val l = MercatoMondo.decodeLista(dao.stato(MercatoMondo.KEY_LISTA)) + (p.id to MercatoMondo.prezzoSuggerito(p))
                    dao.setStato(Stato(MercatoMondo.KEY_LISTA, MercatoMondo.encodeLista(l)))
                    _notice.value = "${p.name} è nella lista vendite: le offerte arrivano a mercato aperto (Mercato › Offerte)."
                }
                else -> {
                    dao.updatePlayer(p.copy(morale = (p.morale - 8).coerceAtLeast(0)))
                    _notice.value = "${p.name} resta controvoglia."
                }
            }
            caricaSocieta()
        }
    }

    /** Scambio di un tuo giocatore con uno di un altro club, più un conguaglio che paghi tu. */
    fun proponiScambio(mio: Player, loro: Player, conguaglio: Long) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            if (!mercatoAperto()) { _notice.value = "${_extra.value.finestra.nome}: gli scambi si fanno solo nelle finestre di mercato."; return@launch }
            if (dao.stato("ffp_blocco") == _season.value) { _notice.value = "Mercato in entrata bloccato per il fair play finanziario."; return@launch }
            val t = dao.team(me.id)
            if (conguaglio < 0 || conguaglio > t.budget) { _notice.value = "Conguaglio non valido o budget insufficiente."; return@launch }
            val m = dao.playerById(mio.id); val l = dao.playerById(loro.id)
            if (m == null || l == null || m.teamId != t.id || l.teamId == t.id) { _notice.value = "Scambio non più possibile."; return@launch }
            val altro = dao.team(l.teamId)
            when (val e = Scambi.valuta(m, l, conguaglio)) {
                is Scambi.Esito.Ok -> {
                    dao.updatePlayer(m.copy(teamId = altro.id, starter = false))
                    dao.updatePlayer(l.copy(teamId = t.id, starter = false))
                    if (conguaglio > 0) {
                        dao.updateTeam(altro.copy(budget = altro.budget + conguaglio))
                        dao.updateTeam(t.copy(budget = t.budget - conguaglio))
                        registra(t.id, "Acquisto (scambio) ${l.name}", -conguaglio, t.budget - conguaglio)
                    }
                    _notice.value = e.msg
                }
                is Scambi.Esito.Contro -> _notice.value = "${altro.name} vuole almeno ${money(e.conguaglio)} di conguaglio."
                is Scambi.Esito.No -> _notice.value = e.msg
            }
        }
    }

    // ---- Mutui bancari ----
    private val _mutui = MutableStateFlow<List<Mutui.Mutuo>>(emptyList())
    val mutui: StateFlow<List<Mutui.Mutuo>> = _mutui

    fun caricaMutui() { viewModelScope.launch(Dispatchers.IO + gestoreErrori) { _mutui.value = Mutui.decode(dao.stato("mutui")); caricaFinExtra() } }

    /** Dati di Finanze aggiunti in v0.6 (cartellini, rivendite, nuovo stadio, prato, proprietario). */
    data class FinExtra(
        val rivendita: Boolean = false, val crediti: Long = 0L, val plusvalenze: Long = 0L,
        val cartellini: List<Pair<String, Cartellini.Cartellino>> = emptyList(), val rivendite: List<Cartellini.Rivendita> = emptyList(),
        val stadio: NuovoStadio.Progetto? = null, val prato: Int = 80, val cura: Int = 0, val proprietario: String = "", val salvataggi: Int = 0
    )
    private val _finExtra = MutableStateFlow(FinExtra())
    val finExtra: StateFlow<FinExtra> = _finExtra

    private suspend fun caricaFinExtra() {
        val nomi = dao.allPlayers().associate { it.id to it.name }
        _finExtra.value = FinExtra(
            rivendita = prefs.getBoolean("rivendita_on", false),
            crediti = dao.stato(Cartellini.KEY_CREDITI)?.toLongOrNull() ?: 0L,
            plusvalenze = Cartellini.plusvalenzeStagione(dao.stato(Cartellini.KEY_PLUS), _season.value),
            cartellini = Cartellini.decode(dao.stato(Cartellini.KEY)).mapNotNull { c -> nomi[c.playerId]?.let { it to c } },
            rivendite = Cartellini.decodeR(dao.stato(Cartellini.KEY_RIVENDITE)),
            stadio = NuovoStadio.decode(dao.stato(NuovoStadio.KEY)),
            prato = dao.statoInt(Prato.KEY), cura = dao.statoInt(Prato.KEY_CURA),
            proprietario = dao.stato(NuovoProprietario.KEY).orEmpty(), salvataggi = dao.statoInt(NuovoProprietario.KEY_SALVATAGGI)
        )
    }

    fun setRivendita(b: Boolean) { prefs.edit().putBoolean("rivendita_on", b).apply(); viewModelScope.launch(Dispatchers.IO + gestoreErrori) { caricaFinExtra() } }
    fun setCuraPrato(l: Int) { viewModelScope.launch(Dispatchers.IO + gestoreErrori) { dao.setStatoInt(Prato.KEY_CURA, l, 0, 2); caricaFinExtra() } }

    /** Avvia il progetto del nuovo stadio: niente anticipo, una rata a ogni fine stagione per 3 stagioni. */
    fun avviaNuovoStadio(posti: Int) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val t = selectedTeam.value ?: return@launch
            when {
                NuovoStadio.decode(dao.stato(NuovoStadio.KEY)) != null -> _notice.value = "C'è già un nuovo stadio in costruzione."
                posti <= t.stadiumCapacity -> _notice.value = "Il nuovo stadio deve essere più grande dell'attuale."
                else -> {
                    val p = NuovoStadio.nuovo(posti)
                    dao.setStato(Stato(NuovoStadio.KEY, NuovoStadio.encode(p)))
                    _notice.value = "Progetto approvato: $posti posti, ${money(NuovoStadio.costo(posti))} in ${NuovoStadio.ANNI} rate da ${money(p.rata)} a fine stagione."
                }
            }
            caricaFinExtra()
        }
    }

    /** Chiede un mutuo: l'importo entra subito nel budget mercato. */
    fun chiediMutuo(bancaId: Int, importo: Long) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val attivi = Mutui.decode(dao.stato("mutui"))
            when (val e = Mutui.richiedi(attivi, bancaId, importo)) {
                is Mutui.Esito.No -> _notice.value = e.msg
                is Mutui.Esito.Ok -> {
                    val t = dao.team(me.id)
                    dao.updateTeam(t.copy(budget = t.budget + importo))
                    registra(t.id, "Mutuo ${Mutui.banca(bancaId)?.nome.orEmpty()}: erogazione", importo, t.budget + importo)
                    dao.setStato(Stato("mutui", Mutui.encode(e.lista)))
                    _mutui.value = e.lista
                    _notice.value = "Mutuo di ${money(importo)} firmato. Rata annuale ${money(e.mutuo.rata)} per ${e.mutuo.anni} anni."
                }
            }
        }
    }

    /** Estingue in anticipo un mutuo (residuo più penale del 2%). */
    fun estinguiMutuo(bancaId: Int) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val attivi = Mutui.decode(dao.stato("mutui"))
            val m = attivi.firstOrNull { it.banca == bancaId } ?: return@launch
            val t = dao.team(me.id)
            val costo = Mutui.costoEstinzione(m)
            if (costo > t.budget) { _notice.value = "Budget insufficiente per estinguere: servono ${money(costo)}."; return@launch }
            dao.updateTeam(t.copy(budget = t.budget - costo))
            registra(t.id, "Estinzione mutuo ${Mutui.banca(bancaId)?.nome.orEmpty()}", -costo, t.budget - costo)
            val resto = attivi.filter { it.banca != bancaId }
            dao.setStato(Stato("mutui", Mutui.encode(resto)))
            _mutui.value = resto
            _notice.value = "Mutuo estinto (${money(costo)}, penale inclusa)."
        }
    }

    private val _rateMercato = MutableStateFlow(prefs.getBoolean("rate_mercato", false))
    val rateMercato: StateFlow<Boolean> = _rateMercato
    fun setRateMercato(b: Boolean) { prefs.edit().putBoolean("rate_mercato", b).apply(); _rateMercato.value = b }
    private val _debitoRate = MutableStateFlow(0L)
    val debitoRate: StateFlow<Long> = _debitoRate

    /** Sposta un mutuo su una banca più economica (penale 2% sul residuo, pagata subito). */
    fun rifinanziaMutuo(da: Int, a: Int) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val attivi = Mutui.decode(dao.stato("mutui"))
            when (val e = Mutui.rifinanzia(attivi, da, a)) {
                is Mutui.Esito.No -> _notice.value = e.msg
                is Mutui.Esito.Ok -> {
                    val vecchio = attivi.first { it.banca == da }
                    val penale = Mutui.penaleRifinanziamento(vecchio)
                    val t = dao.team(me.id)
                    if (penale > t.budget) { _notice.value = "Budget insufficiente per la penale: ${money(penale)}."; return@launch }
                    dao.updateTeam(t.copy(budget = t.budget - penale))
                    registra(t.id, "Estinzione mutuo ${Mutui.banca(da)?.nome.orEmpty()} (rifinanziamento)", -penale, t.budget - penale)
                    dao.setStato(Stato("mutui", Mutui.encode(e.lista)))
                    _mutui.value = e.lista
                    _notice.value = "Debito spostato su ${Mutui.banca(a)?.nome.orEmpty()} al ${"%.1f".format(e.mutuo.tasso * 100)}%. Nuova rata ${money(e.mutuo.rata)}."
                }
            }
        }
    }

    /** Fine stagione: rate dei mutui e degli acquisti a rate, poi i tagli del presidente se il debito è alto. */
    private suspend fun pagaMutui(meId: Long) {
        fineStagioneV06(meId)
        val attivi = Mutui.decode(dao.stato("mutui"))
        val rateDovute = dao.stato("rate_mercato")?.toLongOrNull() ?: 0L
        if (attivi.isEmpty() && rateDovute <= 0L) { _debitoRate.value = 0L; return }
        var t = dao.team(meId)
        val nuovi = ArrayList<Mutui.Mutuo>()
        val note = ArrayList<String>()
        for (m in attivi) {
            val nome = Mutui.banca(m.banca)?.nome.orEmpty()
            val r = Mutui.paga(m, t.budget)
            if (r.interessi > 0) { t = t.copy(budget = t.budget - r.interessi); registra(meId, "Interessi mutuo $nome", -r.interessi, t.budget) }
            if (r.capitale > 0) { t = t.copy(budget = t.budget - r.capitale); registra(meId, "Rimborso mutuo $nome", -r.capitale, t.budget) }
            if (r.mora > 0) note += "$nome: budget insufficiente, mora ${money(r.mora)}."
            else if (r.nuovo == null) note += "Mutuo $nome estinto."
            r.nuovo?.let { nuovi += it }
        }
        if (rateDovute > 0L) {
            val paga = rateDovute.coerceAtMost(t.budget.coerceAtLeast(0L))
            if (paga > 0L) { t = t.copy(budget = t.budget - paga); registra(meId, "Acquisto: saldo rata", -paga, t.budget) }
            val resto = rateDovute - paga
            dao.setStato(Stato("rate_mercato", if (resto > 0L) resto.toString() else ""))
            if (resto > 0L) note += "Rate degli acquisti non pagate per ${money(resto)}: restano da saldare."
            _debitoRate.value = resto
        }
        val taglio = Mutui.taglio(Mutui.debitoTotale(nuovi))
        if (taglio > 0L) {
            t = t.copy(budget = t.budget - taglio)
            registra(meId, "Tagli del presidente (debito alto)", -taglio, t.budget)
            note += "Il presidente taglia ${money(taglio)} dal budget: hai troppi debiti."
        }
        dao.updateTeam(t)
        dao.setStato(Stato("mutui", Mutui.encode(nuovi)))
        _mutui.value = nuovi
        note.forEach { avviso(it) }
    }

    /** A fine stagione: fair play finanziario, record, Hall of Fame. `vecchia` è il nome della stagione appena chiusa. */
    /**
     * 16/12 (Marco): i trofei della stagione entrano nella memoria del club; ogni fine stagione la memoria
     * (100%, 66%, 33% nelle 3 stagioni) migliora dirigenza, tifosi, spogliatoio, morale dei giocatori e rinnovi dello staff.
     */
    private suspend fun memoriaTrofei(meId: Long, vecchia: String) {
        val me = dao.team(meId)
        val massima = dao.allTeams().filter { it.nazione == me.nazione }.groupBy { it.campionato }
            .minByOrNull { e -> e.value.minOf { it.id } }?.key
        val vinti = dao.albo().first().filter { it.season == vecchia && it.vincitore == me.name }
        val nuovi = vinti.map { a ->
            val massimaSerie = a.competizione == "Campionato $massima"
            MemoriaTrofei.Trofeo(vecchia, MemoriaTrofei.punti(a.competizione, massimaSerie), a.competizione)
        }
        val mem = MemoriaTrofei.pulisci(MemoriaTrofei.decode(dao.stato(MemoriaTrofei.KEY)).filter { it.stagione != vecchia } + nuovi, vecchia)
        dao.setStato(Stato(MemoriaTrofei.KEY, MemoriaTrofei.encode(mem)))
        val e = MemoriaTrofei.effetti(MemoriaTrofei.bonus(mem, vecchia))
        dao.setStato(Stato("trofei_sconto_staff", e.scontoStaffPct.toString()))
        if (mem.isEmpty()) return
        dao.setStatoInt(StatoKeys.FIDUCIA, dao.statoInt(StatoKeys.FIDUCIA) + e.fiducia)
        dao.setStatoInt(StatoKeys.TIFOSI, dao.statoInt(StatoKeys.TIFOSI) + e.tifosi)
        dao.setStatoInt(StatoKeys.CLIMA, dao.statoInt(StatoKeys.CLIMA) + e.clima)
        if (e.morale > 0) dao.playersOnce(meId).forEach { p -> dao.updatePlayer(p.copy(morale = (p.morale + e.morale).coerceAtMost(100))) }
        val elenco = mem.joinToString(", ") { "${it.nome} ${it.stagione}" }
        salvaPosta(listOf(Posta.Messaggio(oggiEpoch(), Posta.Cat.GIOCATORI,
            (if (nuovi.isNotEmpty()) "Trofei vinti: ${nuovi.joinToString(", ") { it.nome }}. " else "Il ricordo dei trofei pesa ancora. ") +
                "Memoria del club ($elenco): dirigenza +${e.fiducia}, tifosi +${e.tifosi}, spogliatoio +${e.clima}, morale giocatori +${e.morale}" +
                (if (e.scontoStaffPct > 0) ", lo staff rinnova chiedendo il ${e.scontoStaffPct}% in meno." else "."), "DIRIGENZA")))
    }

    private suspend fun chiudiStagioneSocieta(meId: Long, vecchia: String) {
        pagaMutui(meId)
        runCatching { memoriaTrofei(meId, vecchia) }
        // Fair play: perdita operativa degli ultimi tre anni
        val t0 = dao.team(meId)
        val ops = (FairPlay.decode(dao.stato("ffp_perdite")).filter { it.first != vecchia } +
            (vecchia to FairPlay.operativo(dao.movimentiStagioneOnce(meId, vecchia)))).takeLast(FairPlay.ANNI)
        dao.setStato(Stato("ffp_perdite", FairPlay.encode(ops)))
        val e = FairPlay.valuta(ops.map { -it.second }, t0.budget)
        if (e.sforamento > 0) {
            val multa = e.multa.coerceIn(0L, t0.budget.coerceAtLeast(0L))
            dao.updateTeam(t0.copy(budget = t0.budget - multa))
            registra(t0.id, "Multa fair play", -multa, t0.budget - multa)
            if (e.blocco) dao.setStato(Stato("ffp_blocco", _season.value))
            avviso("Fair play finanziario: perdita di ${money(e.perdita)} in tre anni, oltre la soglia di ${money(e.soglia)}. Multa ${money(multa)}" +
                (if (e.blocco) " e mercato in entrata bloccato per la nuova stagione." else "."))
        } else if (dao.stato("ffp_blocco") == vecchia) dao.setStato(Stato("ffp_blocco", ""))
        salvaDallaBancarotta(meId)
        // Record di stagione
        val ms = dao.matchesOnce(key(dao.team(meId)), vecchia).filter { it.played && !Cup.isCup(it.round) }.sortedBy { it.round }
        val ris = ms.map { m -> if (m.homeTeamId == meId) m.homeGoals to m.awayGoals else m.awayGoals to m.homeGoals }
        val vecchio = Storia.decodeRecord(dao.stato("storia_rec"))
        val nuovo = Storia.nuoviRecord(vecchio, ris, vecchia)
        dao.setStato(Stato("storia_rec", Storia.encodeRecord(nuovo)))
        if (nuovo.punti > vecchio.punti && vecchio.punti > 0) avviso("Nuovo record di punti del club: ${nuovo.punti}.")
        // Hall of Fame: anni con la squadra, media e gol in carriera
        val rosa = dao.playersOnce(meId)
        val anni = Disciplina.decode(dao.stato("storia_anni")).filterKeys { id -> rosa.any { it.id == id } }.toMutableMap()
        rosa.forEach { anni[it.id] = (anni[it.id] ?: 0) + 1 }
        dao.setStato(Stato("storia_anni", Disciplina.encode(anni)))
        val gol = HashMap<Long, Int>()
        dao.statsSeasons().forEach { st -> dao.statsOf(st).forEach { gol[it.playerId] = (gol[it.playerId] ?: 0) + it.gol } }
        val hall = Storia.decodeBandiere(dao.stato("storia_hall")).toMutableList()
        val nuovi = ArrayList<String>()
        rosa.forEach { p ->
            val a = anni[p.id] ?: 0; val g = gol[p.id] ?: 0
            if (hall.none { it.nome == p.name } && Storia.inHall(a, p.overall, g)) {
                hall += Storia.Bandiera(p.name, p.numero, a, g, p.overall); nuovi += p.name
            }
        }
        dao.setStato(Stato("storia_hall", Storia.encodeBandiere(hall)))
        if (nuovi.isNotEmpty()) avviso("Entrano nella Hall of Fame del club: ${nuovi.joinToString(", ")}.")
    }

    /** Fine stagione v0.6: crediti delle cessioni a rate, ammortamenti, rivendite, nuovo stadio, cura del prato. */
    private var noteSpareggi: List<String> = emptyList()

    private suspend fun fineStagioneV06(meId: Long) {
        var t = dao.team(meId)
        val note = ArrayList<String>(noteSpareggi).also { noteSpareggi = emptyList() }
        val cred = dao.stato(Cartellini.KEY_CREDITI)?.toLongOrNull() ?: 0L
        if (cred > 0L) {
            t = t.copy(budget = t.budget + cred); registra(meId, "Vendita: incasso rata", cred, t.budget)
            dao.setStato(Stato(Cartellini.KEY_CREDITI, "")); note += "Incassate le rate delle cessioni: ${money(cred)}."
        }
        dao.setStato(Stato(Cartellini.KEY, Cartellini.encode(Cartellini.avanza(Cartellini.decode(dao.stato(Cartellini.KEY))))))
        // Rivendite: il club che lo ha comprato può cederlo a un altro club della stessa nazione
        val rng = kotlin.random.Random.Default
        t = t.copy(budget = t.budget + rescissorie(meId, t.budget, rng, note))
        if (SquadraB.decode(dao.stato(SquadraB.KEY)).any { it.value == 1 }) {
            t = t.copy(budget = t.budget - SquadraB.COSTO_SATELLITE)
            registra(meId, "Squadra satellite", -SquadraB.COSTO_SATELLITE, t.budget)
            note += "Squadra satellite: costo annuo ${money(SquadraB.COSTO_SATELLITE)}."
        }
        val rimaste = ArrayList<Cartellini.Rivendita>()
        for (r in Cartellini.decodeR(dao.stato(Cartellini.KEY_RIVENDITE))) {
            val p = dao.playerById(r.playerId) ?: continue
            if (p.teamId == meId) continue
            val da = dao.team(p.teamId)
            val valore = Market.value(p)
            // Di solito un club della stessa nazione, ogni tanto uno straniero (le leghe estere ci sono tutte)
            val possibili = dao.allTeams().filter { it.id != da.id && it.id != meId && !AllStar.isAllStar(it) && it.budget >= valore }
            val stessaNazione = possibili.filter { it.nazione == da.nazione }
            val compratore = (if (stessaNazione.isEmpty() || rng.nextDouble() < 0.25) possibili else stessaNazione).randomOrNull(rng)
            if (compratore == null || rng.nextDouble() >= Cartellini.probRivendita(p)) { rimaste += r; continue }
            dao.updatePlayer(p.copy(teamId = compratore.id, starter = false))
            dao.updateTeam(compratore.copy(budget = compratore.budget - valore))
            dao.updateTeam(da.copy(budget = da.budget + valore))
            val quota = valore * r.pct / 100
            t = t.copy(budget = t.budget + quota); registra(meId, "Percentuale rivendita ${p.name}", quota, t.budget)
            note += "${p.name} passa da ${da.name} a ${compratore.name} per ${money(valore)}: incassi il ${r.pct}% (${money(quota)})."
        }
        dao.setStato(Stato(Cartellini.KEY_RIVENDITE, Cartellini.encodeR(rimaste)))
        // Nuovo stadio: rata annuale, alla fine la nuova capienza
        NuovoStadio.decode(dao.stato(NuovoStadio.KEY))?.let { pr ->
            t = t.copy(budget = t.budget - pr.rata); registra(meId, "Ampliamento: nuovo stadio (rata)", -pr.rata, t.budget)
            if (pr.anniRimasti <= 1) {
                t = t.copy(stadiumCapacity = pr.posti); dao.setStato(Stato(NuovoStadio.KEY, ""))
                dao.setStatoInt(Prato.KEY, 100); note += "Il nuovo stadio è pronto: ${pr.posti} posti!"
            } else dao.setStato(Stato(NuovoStadio.KEY, NuovoStadio.encode(pr.copy(anniRimasti = pr.anniRimasti - 1))))
        }
        val cura = Prato.costoCura(dao.statoInt(Prato.KEY_CURA))
        if (cura > 0L) { t = t.copy(budget = t.budget - cura); registra(meId, "Ampliamento: cura del prato", -cura, t.budget) }
        dao.setStatoInt(Prato.KEY, (dao.statoInt(Prato.KEY) + 30).coerceAtMost(100))   // in estate il prato si rifà
        dao.setStato(Stato(Minutaggio.KEY, "")); dao.setStatoInt(Minutaggio.KEY_PARTITE, 0, 0, 999)
        // Bonus fedeltà: dopo almeno 3 stagioni nel club un premio del 3% dell'ingaggio e +3 di morale (solo se la cassa regge)
        val rosaFedele = dao.playersOnce(meId)
        val permanenza = Fedelta.avanzaId(Fedelta.decode(dao.stato(Fedelta.KEY)), rosaFedele.map { it.id to it.name })
        dao.setStato(Stato(Fedelta.KEY, Fedelta.encode(permanenza)))
        val fedeli = rosaFedele.filter { (permanenza[it.id.toString()] ?: 0) >= Fedelta.ANNI_MIN }
        val totFedelta = fedeli.sumOf { Fedelta.bonus(it.salary) }
        if (fedeli.isNotEmpty() && t.budget > totFedelta * 2) {
            t = t.copy(budget = t.budget - totFedelta); registra(meId, "Bonus fedeltà", -totFedelta, t.budget)
            dao.updatePlayers(fedeli.map { it.copy(morale = (it.morale + Fedelta.MORALE).coerceAtMost(99)) })
            avviso("Bonus fedeltà a ${fedeli.size} ${if (fedeli.size == 1) "giocatore" else "giocatori"} con almeno ${Fedelta.ANNI_MIN} stagioni nel club (${money(totFedelta)}): morale +${Fedelta.MORALE}.")
        }
        dao.updateTeam(t)
        note.forEach { avviso(it) }
    }

    /** Bancarotta: se la cassa è finita e ci sono debiti, un nuovo proprietario salva la società (come nella realtà). */
    private suspend fun salvaDallaBancarotta(meId: Long) {
        val t = dao.team(meId)
        val mutui = Mutui.decode(dao.stato("mutui"))
        val rate = dao.stato("rate_mercato")?.toLongOrNull() ?: 0L
        val debiti = Mutui.debitoTotale(mutui) + rate
        val ingaggi = dao.playersOnce(meId).sumOf { it.salary } + dao.staffOnce(meId).sumOf { it.salary }
        if (!NuovoProprietario.inCrisi(t.budget, debiti, ingaggi)) return
        val div = dao.allTeams().filter { it.nazione == t.nazione }.map { Divisioni.gruppo(it.campionato) }.distinct()
            .let { l -> if (t.campionato.startsWith("Serie C")) 2 else l.indexOf(Divisioni.gruppo(t.campionato)).coerceAtLeast(0) }
        val capitale = NuovoProprietario.ricapitalizzazione(ingaggi, div)
        val nome = NuovoProprietario.nome(kotlin.random.Random.Default, dao.stato(NuovoProprietario.KEY))
        val nuovo = t.budget.coerceAtLeast(0L) + capitale
        dao.updateTeam(t.copy(budget = nuovo))
        registra(meId, "Nuovo proprietario: ricapitalizzazione", capitale, nuovo)
        dao.setStato(Stato("mutui", "")); _mutui.value = emptyList()
        dao.setStato(Stato("rate_mercato", "")); _debitoRate.value = 0L
        dao.setStato(Stato("ffp_perdite", "")); dao.setStato(Stato("ffp_blocco", ""))
        dao.setStato(Stato(NuovoProprietario.KEY, nome))
        salvaProprieta(meId, Proprieta.nuovo(kotlin.random.Random.Default))
        dao.setStatoInt(NuovoProprietario.KEY_SALVATAGGI, dao.statoInt(NuovoProprietario.KEY_SALVATAGGI) + 1, 0, 999)
        dao.setStatoInt(StatoKeys.FIDUCIA, NuovoProprietario.FIDUCIA_NUOVA)
        dao.setStatoInt(StatoKeys.TIFOSI, dao.statoInt(StatoKeys.TIFOSI) + 5)
        avviso(NuovoProprietario.messaggio(nome, debiti, capitale, ::money))
    }

    /** Autosalvataggio: ogni 4 partite tue, nello slot dedicato. */
    private suspend fun autoSalva() {
        val t = selectedTeam.value ?: return
        val n = dao.statoInt("c_partite")
        if (n - dao.statoInt("auto_ultimo") < 4) return
        try {
            withContext(Dispatchers.IO) {
                SaveSlots.save(ctx, db, SaveSlots.AUTO, t.id, t.name, prefs.getInt("season_year", 2026), _season.value)
            }
            dao.setStatoInt("auto_ultimo", n, 0, Int.MAX_VALUE)
            _slots.value = SaveSlots.list(ctx)
        } catch (e: Exception) { /* l'autosalvataggio non deve mai disturbare il gioco */ }
    }

    /** C4: "Chiedi al capitano / al vice", una volta al mese di calendario. */
    fun chiediAlCapitano() {
        if (_evento.value != null) { _notice.value = "Prima rispondi all'evento in corso."; return }
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val oggi = calcolaGiorno()?.oggi ?: return@launch
            val mese = oggi.year * 12 + oggi.monthValue
            if (dao.statoInt("consulta_mese") == mese) { _notice.value = "Hai già parlato con il capitano questo mese."; return@launch }
            val rosa = dao.playersOnce(me.id)
            val capId = dao.stato("capitano")?.toLongOrNull() ?: 0L
            val viceId = dao.stato("vicecapitano")?.toLongOrNull() ?: 0L
            val capitano = rosa.firstOrNull { it.id == capId } ?: rosa.filter { it.role != "P" }.maxByOrNull { Leadership.punteggio(it) }
            val vice = rosa.firstOrNull { it.id == viceId && it.id != capitano?.id }
            val rng = kotlin.random.Random.Default
            // risponde il capitano; se c'è un vice, a volte risponde lui (così anche il vice conta)
            val (chi, ruolo) = if (vice != null && rng.nextInt(100) < 35) vice to "vice capitano" else (capitano to "capitano")
            if (chi == null) { _notice.value = "Non hai un capitano."; return@launch }
            dao.setStatoInt("consulta_mese", mese, 0, Int.MAX_VALUE)
            _evento.value = ConsultaCapitano.consulta(rosa, chi, ruolo, rng)
        }
    }

    // ---- C5: imprevisti spiritosi (engine/Imprevisti.kt) ----
    /** Quanti effetti futuri di imprevisti sono arrivati durante CONTINUA (per fermarsi e farteli leggere). */
    private var imprevistiArrivati = 0

    /** Applica un effetto alla tua squadra. Restituisce i soldi realmente spesi o incassati (i costi non superano il budget). */
    private suspend fun applicaEffettoImprevisto(me: Long, e: Imprevisti.Ef, nomeA: String, etichetta: String): Long {
        var soldi = 0L
        if (e.s != 0) {
            val t = dao.team(me)
            val scala = IdeeStaff.scala(t.stadiumCapacity)
            val voluti = IdeeStaff.euro(e.s * 1000L, scala)
            soldi = if (voluti < 0) -minOf(-voluti, t.budget.coerceAtLeast(0L)) else voluti
            if (soldi != 0L) {
                dao.updateTeam(t.copy(budget = t.budget + soldi))
                registra(me, etichetta, soldi, t.budget + soldi)
            }
        }
        if (e.c != 0) dao.setStatoInt(StatoKeys.CLIMA, dao.statoInt(StatoKeys.CLIMA) + e.c)
        if (e.f != 0) dao.setStatoInt(StatoKeys.FIDUCIA, dao.statoInt(StatoKeys.FIDUCIA) + e.f)
        if (e.t != 0) dao.setStatoInt(StatoKeys.TIFOSI, dao.statoInt(StatoKeys.TIFOSI) + e.t)
        if (e.r != 0) dao.setStatoInt(StatoKeys.REPUTAZIONE, dao.statoInt(StatoKeys.REPUTAZIONE) + e.r)
        if (e.p != 0) dao.setStatoInt(Prato.KEY, dao.statoInt(Prato.KEY) + e.p, 10, 100)
        if (e.o != 0) {
            val pop = dao.stato(IdeeStaff.KEY_POP)?.toIntOrNull() ?: IdeeStaff.POP_BASE
            dao.setStato(Stato(IdeeStaff.KEY_POP, (pop + e.o).coerceIn(0, 100).toString()))
        }
        if (e.m != 0 || e.k != 0 || e.i > 0) {
            val rosa = dao.playersOnce(me)
            val sano = rosa.filter { it.name == nomeA && it.injuredRounds == 0 }.firstOrNull()
                ?: rosa.filter { it.injuredRounds == 0 }.randomOrNull()
            dao.updatePlayers(rosa.map { p ->
                val stop = if (e.i > 0 && sano != null && p.id == sano.id) e.i else 0
                p.copy(morale = (p.morale + e.m).coerceIn(0, 100), condition = (p.condition + e.k).coerceIn(0, 100),
                    injuredRounds = if (stop > 0) stop else p.injuredRounds,
                    infortunio = if (stop > 0) "BOT:$stop" else p.infortunio)
            })
        }
        return soldi
    }

    /** Un imprevisto a caso, al massimo uno al giorno. [giorni] = giorni passati in un colpo solo (salta alla partita). */
    private suspend fun provaImprevisto(me: Long, giorno: Long, giorni: Int) {
        if (_evento.value != null) return
        if (dao.statoInt(Imprevisti.KEY_ULTIMO) == giorno.toInt()) return
        val rng = kotlin.random.Random.Default
        if (!Imprevisti.arriva(giorni, rng)) { provaBiagio(me, giorno, giorni, rng); return }
        val rosa = dao.playersOnce(me)
        if (rosa.size < 2) return
        val visti = Imprevisti.decodeVisti(dao.stato(Imprevisti.KEY_VISTI))
        val imp = Imprevisti.scegli(visti, rng)
        dao.setStato(Stato(Imprevisti.KEY_VISTI, Imprevisti.aggiungiVisto(visti, imp.id).joinToString(",")))
        dao.setStatoInt(Imprevisti.KEY_ULTIMO, giorno.toInt(), 0, Int.MAX_VALUE)
        _evento.value = Imprevisti.evento(imp, rosa, dao.team(me).name, rng)
    }

    /** I guai di Biagio (23/12): solo se quel giorno non c'è un altro imprevisto, mai più di uno al giorno. */
    private suspend fun provaBiagio(me: Long, giorno: Long, giorni: Int, rng: kotlin.random.Random) {
        val b = it.androcalcio.engine.Biagio
        if (!b.arriva(giorni, rng)) return
        val rosa = dao.playersOnce(me)
        if (rosa.size < 2) return
        val visti = Imprevisti.decodeVisti(dao.stato(b.KEY_VISTI))
        val imp = b.scegli(visti, rng)
        dao.setStato(Stato(b.KEY_VISTI, b.aggiungiVisto(visti, imp.id).joinToString(",")))
        dao.setStatoInt(Imprevisti.KEY_ULTIMO, giorno.toInt(), 0, Int.MAX_VALUE)
        _evento.value = Imprevisti.evento(imp, rosa, dao.team(me).name, rng)
    }

    private suspend fun amiciziaBiagio(): Int = dao.stato(it.androcalcio.engine.Biagio.KEY_AMICIZIA)?.toIntOrNull() ?: it.androcalcio.engine.Biagio.AMICIZIA_BASE

    /** Effetto di un imprevisto; per i guai di Biagio conta anche quanto ti vuole bene. */
    private suspend fun effettoConBiagio(id: Int, e: Imprevisti.Ef): Imprevisti.Ef =
        if (it.androcalcio.engine.Biagio.trova(id) == null) e else it.androcalcio.engine.Biagio.conAmicizia(e, amiciziaBiagio())

    /** Quello che Biagio dice oggi in Home: prima le urgenze, poi il consiglio del giorno. */
    data class ParoleBiagio(val testo: String, val amicizia: Int)
    suspend fun paroleBiagio(): ParoleBiagio? = kotlinx.coroutines.withContext(Dispatchers.IO) {
        val t = selectedTeam.value ?: return@withContext null
        val rosa = dao.playersOnce(t.id)
        val oggi = calcolaGiorno()?.oggi?.toEpochDay() ?: java.time.LocalDate.now().toEpochDay()
        val b = it.androcalcio.engine.Biagio
        val testo = b.urgente(dao.statoInt(StatoKeys.FIDUCIA), dao.statoInt(StatoKeys.CLIMA), dao.statoInt(StatoKeys.TIFOSI),
            rosa.count { it.condition < 60 && it.injuredRounds == 0 }, rosa.count { it.injuredRounds > 0 }, t.budget) ?: if (oggi % 3 == 0L) b.consiglio(oggi / 3) else it.androcalcio.engine.BiagioBattute.TUTTE.let { l -> l[Math.floorMod(oggi * 37L, l.size.toLong()).toInt()] }
        ParoleBiagio(testo, amiciziaBiagio())
    }

    /** Applica gli effetti a medio e lungo termine arrivati a scadenza e li racconta nella Posta. */
    private suspend fun applicaSospesiImprevisti(me: Long, oggi: Long) {
        val sospesi = Imprevisti.decodeSospesi(dao.stato(Imprevisti.KEY_SOSPESI))
        if (sospesi.isEmpty()) return
        val (scaduti, restano) = sospesi.partition { it.due <= oggi }
        if (scaduti.isEmpty()) return
        val msg = mutableListOf<Posta.Messaggio>()
        for (x in scaduti) {
            val imp = Imprevisti.trova(x.id) ?: continue
            val o = imp.opz.getOrNull(x.opz) ?: continue
            val f = (if (x.fase == 'M') o.medio else o.lungo) ?: continue
            val efF = effettoConBiagio(x.id, f.ef)
            val soldi = applicaEffettoImprevisto(me, efF, x.a, "Imprevisto: ${imp.titolo}")
            val riga = Imprevisti.riassunto(efF, soldi)
            val testo = Imprevisti.testo(f.testo, x.a, x.b, dao.team(me).name)
            msg += Posta.Messaggio(x.due, Posta.Cat.GIOCATORI, "${imp.titolo}: $testo${if (riga.isNotEmpty()) " ($riga)" else ""}", "SOCIETA")
        }
        dao.setStato(Stato(Imprevisti.KEY_SOSPESI, Imprevisti.encodeSospesi(restano)))
        salvaPosta(msg)
        imprevistiArrivati += msg.size
        refreshClub()
    }

    /** Risposta a un imprevisto: effetto subito, poi gli effetti futuri restano in sospeso. */
    private fun scegliImprevisto(e: Evento, c: Scelta) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value?.id ?: return@launch
            val imp = Imprevisti.trova(e.imprevistoId) ?: return@launch
            val idx = e.scelte.indexOf(c).coerceAtLeast(0)
            val o = imp.opz.getOrNull(idx) ?: return@launch
            val (a, b) = e.soggetto.split("|").let { (it.getOrNull(0) ?: "") to (it.getOrNull(1) ?: "") }
            val efS = effettoConBiagio(imp.id, o.subito)
            if (it.androcalcio.engine.Biagio.trova(imp.id) != null) dao.setStato(Stato(it.androcalcio.engine.Biagio.KEY_AMICIZIA,
                it.androcalcio.engine.Biagio.nuovaAmicizia(amiciziaBiagio(), imp.id, idx).toString()))
            val soldi = applicaEffettoImprevisto(me, efS, a, "Imprevisto: ${imp.titolo}")
            val oggi = calcolaGiorno()?.oggi?.toEpochDay() ?: java.time.LocalDate.now().toEpochDay()
            val nuovi = Imprevisti.sospesiDa(imp, idx, oggi, a, b)
            if (nuovi.isNotEmpty())
                dao.setStato(Stato(Imprevisti.KEY_SOSPESI, Imprevisti.encodeSospesi(Imprevisti.decodeSospesi(dao.stato(Imprevisti.KEY_SOSPESI)) + nuovi)))
            val riga = Imprevisti.riassunto(efS, soldi)
            val club = dao.team(me).name
            _notice.value = Imprevisti.testo(o.esito, a, b, club) + if (riga.isNotEmpty()) "  ($riga)" else ""
            refreshClub()
        }
    }

    fun scegli(e: Evento, c: Scelta) {
        _evento.value = null
        if (e.imprevistoId != 0) { scegliImprevisto(e, c); return }
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val rosa = dao.playersOnce(me.id)
            dao.updatePlayers(rosa.map { p ->
                val dm = if (p.id in e.giocatori) c.morale else if (e.giocatori.isEmpty()) c.morale else 0
                p.copy(morale = (p.morale + dm).coerceIn(0, 100), condition = (p.condition + c.condizione).coerceIn(0, 100))
            })
            val chi = rosa.firstOrNull { it.id == e.giocatori.firstOrNull() }
            // Nella lite pagano entrambi
            val multati = if (e.mostraEffetti) rosa.filter { it.id in e.giocatori } else listOfNotNull(chi)
            if (c.multaPct > 0) multati.forEach { chi ->
                val multa = NottiBrave.multa(chi.salary, c.multaPct)
                val t = dao.team(me.id); val nuovo = t.budget - multa
                dao.updateTeam(t.copy(budget = nuovo)); registra(me.id, "Multa a ${chi.name}", -multa, nuovo)
            }
            if (chi != null && c.fuoriRosa) dao.updatePlayer(dao.playersOnce(me.id).first { it.id == chi.id }.copy(starter = false))
            dao.setStatoInt(StatoKeys.CLIMA, dao.statoInt(StatoKeys.CLIMA) + c.clima)
            dao.setStatoInt(StatoKeys.FIDUCIA, dao.statoInt(StatoKeys.FIDUCIA) + c.fiducia)
            dao.setStatoInt(StatoKeys.TIFOSI, dao.statoInt(StatoKeys.TIFOSI) + c.tifosi)
            _notice.value = c.esito
            refreshClub()
        }
    }

    /** Sale di livello una struttura della tua squadra, pagata dal budget mercato. */
    fun upgrade(tipo: String) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val me = selectedTeam.value ?: return@launch
            val liv = dao.statoInt(tipo)
            when {
                liv >= Strutture.MAX -> _notice.value = "Struttura già al livello massimo."
                Strutture.costo(liv) > me.budget -> _notice.value = "Budget insufficiente (servono ${money(Strutture.costo(liv))})."
                else -> {
                    val c = Strutture.costo(liv)
                    dao.updateTeam(me.copy(budget = me.budget - c))
                    dao.setStatoInt(tipo, liv + 1, 1, Strutture.MAX)
                    registra(me.id, if (tipo == Strutture.ALLENAMENTO) "Centro allenamento liv. ${liv + 1}" else "Vivaio liv. ${liv + 1}", -c, me.budget - c)
                    _notice.value = "Livello ${liv + 1}. ${Strutture.descrizione(tipo, liv + 1)}."
                }
            }
            refreshClub()
        }
    }

    /** [staffCompleto] (lavoro 3): true = i posti dello staff ancora vuoti vengono coperti subito, come per le squadre AI; false = assumi tu dagli annunci. */
    fun startGame(team: Team, nome: String, cognome: String, staffCompleto: Boolean = false) {
        selectTeam(team)
        prefs.edit().putBoolean("partita_iniziata", true)
            .putString("coach_nome", nome).putString("coach_cognome", cognome).apply()
        _presidente.value = Presidente.benvenuto(team.name, nome, cognome)
        _allenatore.value = "$nome $cognome"
        _started.value = true
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            // Stadio e centro di allenamento appartengono al club: se il club cambia, ripartono da zero.
            val proprietario = dao.stato("strutture_club").orEmpty()
            if (proprietario.isNotBlank() && proprietario != team.id.toString()) {
                listOf("migliorie_fatte", "migliorie_cantieri", "liv_allenamento", "liv_vivaio")
                    .forEach { k -> dao.setStato(Stato(k, "")) }
            }
            dao.setStato(Stato("strutture_club", team.id.toString()))
            dao.setStato(Stato(ProfiloAllenatore.KEY_INIZIO, _season.value))
            if (staffCompleto) {
                val attuale = dao.staffOnce(team.id)
                val mancanti = Staffing.POSTI.filter { p -> attuale.none { Staffing.stessoPosto(it, p) } }
                val rosa = dao.playersOnce(team.id)
                if (mancanti.isNotEmpty() && rosa.isNotEmpty())
                    dao.insertStaffs(Staffing.aiStaff(team.id, rosa.map { it.overall }.average(), mancanti, kotlin.random.Random.Default))
            }
            // Difficoltà scelta nelle Opzioni: cambia il budget di mercato iniziale della nuova carriera.
            val liv = _opzioni.value.difficolta
            if (liv != Difficolta.NORMALE) {
                val t = dao.team(team.id)
                dao.updateTeam(t.copy(budget = Difficolta.budgetIniziale(t.budget, liv, profiloPersonalizzato())))
            }
            refreshSponsorOffers(team.id); refreshClub(); aggiornaClassifica()
        }
    }

    fun selectTeam(team: Team) {
        selectedId.value = team.id
        prefs.edit().putLong("team_id", team.id).apply()
    }

    // ---- Salvataggi: 3 slot con copia completa della partita ----
    private val _slots = MutableStateFlow(SaveSlots.list(app))
    val slots: StateFlow<List<SlotInfo>> = _slots

    fun saveSlot(n: Int) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val t = selectedTeam.value ?: return@launch
            try {
                SaveSlots.save(ctx, db, n, t.id, t.name, prefs.getInt("season_year", 2026), _season.value)
                _notice.value = "Partita salvata nello slot $n."
            } catch (e: Exception) {
                _notice.value = "Salvataggio non riuscito: ${e.message}"
            }
            _slots.value = SaveSlots.list(ctx)
        }
    }

    fun deleteSlot(n: Int) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            SaveSlots.delete(ctx, n)
            _slots.value = SaveSlots.list(ctx)
            _notice.value = "Slot $n cancellato."
        }
    }

    /** Carica lo slot e riavvia l'app: il database in uso non si può sostituire a caldo. */
    /** Salva nel primo slot libero (o nello slot 1 se sono tutti pieni), poi chiude l'app. */
    fun salvaEEsci(onFatto: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val t = selectedTeam.value
            if (t != null) {
                // slot pieni: si usa l'autosalvataggio, mai uno slot scelto da te
                val libero = _slots.value.firstOrNull { it.teamName == null && it.n <= SaveSlots.COUNT }?.n ?: SaveSlots.AUTO
                try {
                    SaveSlots.save(ctx, db, libero, t.id, t.name, prefs.getInt("season_year", 2026), _season.value)
                } catch (e: Exception) {
                    _notice.value = "Salvataggio non riuscito: ${e.message}"
                    return@launch
                }
                _slots.value = SaveSlots.list(ctx)
            }
            withContext(Dispatchers.Main) { onFatto() }
        }
    }

    /** Nome e cognome salvati all'ultima carriera, per precompilare la scelta di una nuova. */
    fun nomeAllenatoreSalvato(): Pair<String, String> =
        prefs.getString("coach_nome", "").orEmpty() to prefs.getString("coach_cognome", "").orEmpty()

    /** Nuovo campionato: stessi club e giocatori; si ricomincia dalla scelta di squadra e allenatore. */
    fun nuovoCampionato() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            // Una nuova carriera riparte da valori neutri: niente fiducia, sponsor o esonero ereditati.
            // Resta la carriera (fama, titoli, storia, stadio, allenamento); il resto riparte da zero
            DataIO.CHIAVI_STATO.filter { it !in DataIO.CHIAVI_CARRIERA }.forEach { k -> dao.setStato(Stato(k, "")) }
            dao.setStato(Stato("offerte", ""))
            listOf("gialli", "squal", "richieste", "storia_anni").forEach { dao.setStato(Stato(it, "")) }
        }
        prefs.edit().remove("team_id").putBoolean("partita_iniziata", false).apply()
        selectedId.value = null
        _started.value = false
        _fine.value = null
        _presidente.value = null
    }

    fun loadSlot(n: Int) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val ok = try { SaveSlots.load(ctx, n) } catch (e: Exception) { false }
            if (!ok) {
                _notice.value = "Slot $n non caricabile."
                return@launch
            }
            prefs.edit().putBoolean("dopo_caricamento", true).commit()
            val i = ctx.packageManager.getLaunchIntentForPackage(ctx.packageName)
            i?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            if (i != null) ctx.startActivity(i)
            Runtime.getRuntime().exit(0)
        }
    }

    // Avvio: tutte le operazioni iniziali partono SOLO quando ogni proprietà è già creata.
    // Prima alcune partivano a metà costruzione e trovavano stati ancora nulli (crash all'avvio, v0.4-v0.6).
    init { avvio1(); avvio2(); avvio3(); avvio4(); avvio5(); avvio6(); avvio7() }

    /** Carico leggero: chi lo ha acceso cresce meno (Fisio.fattoreCrescita). Ricaricato all'avvio, a ogni giorno e prima delle partite. */
    private suspend fun ricaricaCarico() {
        val t = selectedTeam.value ?: return
        val acceso = dao.playersOnce(t.id).filter { dao.stato(Fisio.chiaveCarico(it.id)) == "1" }.map { it.id }
        Fisio.caricoLeggero.clear(); Fisio.caricoLeggero.addAll(acceso)
        ricaricaBonus(t.id)
    }
    init { viewModelScope.launch(Dispatchers.IO + gestoreErrori) { selectedTeam.collect { if (it != null) { convertiInfortuniInGiorni(); ricaricaCarico() } } } }

    /**
     * Lavoro 111, una tantum: i salvataggi vecchi hanno gli stop in giornate; diventano giorni (×7), anche lo storico
     * degli infortuni. Chiave [Infortuni.KEY_GIORNI]: fatto una volta sola.
     */
    private suspend fun convertiInfortuniInGiorni() {
        if (dao.stato(Infortuni.KEY_GIORNI) == "1") return
        val daConvertire = dao.allPlayers().filter { it.injuredRounds > 0 }
        if (daConvertire.isNotEmpty()) dao.updatePlayers(daConvertire.map { Infortuni.inGiorni(it) })
        val storico = StoricoInfortuni.decode(dao.stato(StoricoInfortuni.KEY))
        if (storico.isNotEmpty()) dao.setStato(Stato(StoricoInfortuni.KEY,
            StoricoInfortuni.encode(storico.map { it.copy(turni = it.turni * Infortuni.SETTIMANA) })))
        dao.setStato(Stato(Infortuni.KEY_GIORNI, "1"))
    }

    /** Allenatori dei fondamentali: tiene aggiornate le assegnazioni valide (allenatore in carica, giocatori in rosa, posti). */
    private fun avvio7() {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            combine(
                selectedTeam.flatMapLatest { t -> if (t == null) flowOf(emptyList()) else dao.staffOf(t.id) },
                players, osserva("stato") { dao.stato(Fondamentali.KEY) }
            ) { st, ps, raw -> Fondamentali.validi(Fondamentali.decode(raw), st, ps.map { it.id }.toSet()) }
                .collect { Fondamentali.attivi = it }
        }
    }

    // ---- 21/12: profilo allenatore, cerca lavoro, finanze FM, editor in carriera ----
    data class SchedaAllenatore(
        val nome: String, val squadra: String, val teamId: Long, val mio: Boolean, val mezzeStelle: Int, val stile: String,
        val fama: Int, val reputazione: String, val posto: ProfiloAllenatore.Posto?, val anni: Int, val inizio: String,
        val carriera: List<ProfiloAllenatore.Stagione> = emptyList(), val undici: List<ProfiloAllenatore.Storico> = emptyList(),
        val ingaggio: Long = 0L, val contratto: Int = 0,
        // 21/12 sera: preferenze tattiche (modulo, mentalità, pressing, linea, filosofia dello stile)
        val modulo: String = "", val mentalita: String = "", val pressing: String = "", val linea: String = "", val filosofia: String = ""
    ) { val titoli: Int get() = carriera.sumOf { it.titoli.size } }

    data class PostoLavoro(val team: Team, val allenatore: String, val posto: ProfiloAllenatore.Posto, val classifica: String,
                           val probabilita: Int, val candidato: Boolean)

    /** Posto di ogni allenatore delle altre squadre (classifica attuale contro le attese). */
    private suspend fun postiAllenatori(): Map<Long, Pair<ProfiloAllenatore.Posto, String>> {
        val teams = dao.allTeams().filter { !AllStar.isAllStar(it) }
        val forza = dao.allPlayers().groupBy { it.teamId }.mapValues { (_, ps) -> ps.map { it.overall }.sortedDescending().take(11).average() }
        val staffBy = dao.allStaff().groupBy { it.teamId }
        val fama = Allenatori.decode(dao.stato(Allenatori.KEY))
        val out = HashMap<Long, Pair<ProfiloAllenatore.Posto, String>>()
        teams.groupBy { key(it) }.forEach { (k, lega) ->
            val ms = dao.matchesOnce(k, _season.value).filter { !Cup.isCup(it.round) }
            val tab = standings(lega, ms)
            val giocate = tab.maxOfOrNull { it.played } ?: 0
            val str = lega.associate { it.id to (forza[it.id] ?: 0.0) }
            lega.forEach { t ->
                val pos = tab.indexOfFirst { it.team.id == t.id } + 1
                val ha = staffBy[t.id].orEmpty().any { it.role == Staffing.ALLENATORE }
                val p = ProfiloAllenatore.sicurezza(ha, pos, Club.expectedRank(str, t.id), lega.size,
                    fama[t.id]?.fama ?: Allenatori.FAMA_INIZIALE, giocate)
                out[t.id] = p to (if (pos > 0 && giocate > 0) "${pos}º su ${lega.size} (attesa ${Club.expectedRank(str, t.id)}º)" else t.campionato)
            }
        }
        return out
    }

    /** Scheda di un allenatore: la tua (con carriera e miglior undici) o quella dell'allenatore di un'altra squadra. */
    suspend fun schedaAllenatore(teamId: Long): SchedaAllenatore = withContext(Dispatchers.IO) {
        val t = dao.team(teamId)
        val mio = teamId == selectedTeam.value?.id
        val rep = dao.statoInt(StatoKeys.REPUTAZIONE)
        if (mio) {
            val (n, c) = nomeAllenatoreSalvato()
            val inizio = dao.stato(ProfiloAllenatore.KEY_INIZIO).orEmpty().ifBlank { _season.value }
            SchedaAllenatore("$n $c".trim().ifEmpty { "Tu" }, t.name, teamId, true, Staffing.mezzeStelle(rep),
                StileTattico.values().firstOrNull { it.name == prefs.getString("stile_preferito", "") }?.nome ?: "Nessuno stile applicato in Tattica",
                rep, ProfiloAllenatore.etichettaReputazione(rep), null, ProfiloAllenatore.anniIncarico(inizio, _season.value), inizio,
                ProfiloAllenatore.decodeCarriera(dao.stato(ProfiloAllenatore.KEY_CARRIERA)).reversed(),
                ProfiloAllenatore.miglioreUndici(ProfiloAllenatore.decodeUndici(dao.stato(ProfiloAllenatore.KEY_UNDICI))),
                coachSalary(), 0, _formation.value.label, _mentality.value.label, _pressing.value.label, _line.value.label,
                StileTattico.values().firstOrNull { it.name == prefs.getString("stile_preferito", "") }?.sintesi.orEmpty())
        } else {
            val staffBy = dao.allStaff().groupBy { it.teamId }
            val s = staffBy[teamId]?.firstOrNull { it.role == Staffing.ALLENATORE }
            val fama = Allenatori.decode(dao.stato(Allenatori.KEY))[teamId]?.fama ?: Allenatori.FAMA_INIZIALE
            val posto = runCatching { postiAllenatori()[teamId]?.first }.getOrNull()
            val base = Staffing.stile(staffBy, teamId)
            val tatt = runCatching { it.androcalcio.engine.StiliAi.scegli(teamId, base, dao.playersOnce(teamId), teamId in grandi()) }.getOrNull()
            SchedaAllenatore(s?.name ?: "Panchina libera", t.name, teamId, false, Staffing.mezzeStelle(s?.skill ?: 0),
                tatt?.nome ?: base?.label.orEmpty(), fama, ProfiloAllenatore.etichettaReputazione(fama),
                posto, 0, "", ingaggio = s?.salary ?: 0L, contratto = s?.contract ?: 0,
                modulo = it.androcalcio.engine.schemaAbituale(teamId).label, mentalita = base?.mentalita?.label.orEmpty(),
                pressing = base?.pressing?.label.orEmpty(), linea = base?.linea?.label.orEmpty(), filosofia = tatt?.sintesi.orEmpty())
        }
    }

    /** Cerca lavoro: panchine libere, a rischio e in bilico, con la probabilità che rispondano alla tua candidatura. */
    suspend fun postiDiLavoro(): List<PostoLavoro> = withContext(Dispatchers.IO) {
        val mia = selectedTeam.value?.id
        val teams = dao.allTeams().filter { !AllStar.isAllStar(it) }
        val forza = dao.allPlayers().groupBy { it.teamId }.mapValues { (_, ps) -> ps.map { it.overall }.sortedDescending().take(11).average() }
        val rango = teams.sortedByDescending { forza[it.id] ?: 0.0 }.mapIndexed { i, t -> t.id to i }.toMap()
        val staffBy = dao.allStaff().groupBy { it.teamId }
        val rep = dao.statoInt(StatoKeys.REPUTAZIONE)
        val gia = candidature()
        val posti = postiAllenatori()
        teams.filter { it.id != mia }.mapNotNull { t ->
            val (p, cl) = posti[t.id] ?: return@mapNotNull null
            if (p != ProfiloAllenatore.Posto.LIBERO && p != ProfiloAllenatore.Posto.A_RISCHIO && p != ProfiloAllenatore.Posto.IN_BILICO) return@mapNotNull null
            PostoLavoro(t, staffBy[t.id]?.firstOrNull { it.role == Staffing.ALLENATORE }?.name ?: "—", p, cl,
                (ProfiloAllenatore.probabilitaCandidatura(rep, rango[t.id] ?: 0, teams.size, p) * 100).toInt(), t.id in gia)
        }.sortedWith(compareBy<PostoLavoro> { it.posto.ordinal }.thenBy { rango[it.team.id] ?: 0 }).take(30)
    }

    private suspend fun candidature(): Set<Long> {
        val raw = dao.stato(ProfiloAllenatore.KEY_CANDIDATURE).orEmpty()
        if (raw.substringBefore(":") != _season.value) return emptySet()
        return raw.substringAfter(":").split(",").mapNotNull { it.toLongOrNull() }.toSet()
    }

    /** Candidatura a una panchina (una per club a stagione): se il club risponde, l'offerta arriva in Dirigenza. */
    fun candidati(p: PostoLavoro, dopo: () -> Unit = {}) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            val gia = candidature()
            if (p.team.id in gia) { _notice.value = "Ti sei già candidato a ${p.team.name} in questa stagione."; return@launch }
            dao.setStato(Stato(ProfiloAllenatore.KEY_CANDIDATURE, _season.value + ":" + (gia + p.team.id).joinToString(",")))
            if (kotlin.random.Random.Default.nextInt(100) < p.probabilita) {
                val rep = dao.statoInt(StatoKeys.REPUTAZIONE)
                val g = (p.team.budget / 4 * (50 + rep) / 100).coerceAtLeast(1_000_000L) / 100_000L * 100_000L
                val st = (200_000L + rep * 20_000L) / 100_000L * 100_000L
                val offerte = ClubOffer.decode(dao.stato("offerte")).filter { it.teamId != p.team.id } + ClubOffer(p.team.id, g, st)
                dao.setStato(Stato("offerte", ClubOffer.encode(offerte)))
                _notice.value = "${p.team.name} ti ha risposto: c'è un'offerta in Dirigenza."
            } else _notice.value = "${p.team.name} ha scelto un altro profilo. Riprova con un altro club."
            refreshClub()
            withContext(Dispatchers.Main) { dopo() }
        }
    }

    /** Finanze in stile FM: fondo stipendi, monte ingaggi (giocatori e staff) e spesa netta sul mercato della stagione. */
    data class FondiFm(val fondo: Long, val ingaggiGiocatori: Long, val ingaggiStaff: Long, val entrateMercato: Long, val usciteMercato: Long) {
        val margine: Long get() = fondo - ingaggiGiocatori - ingaggiStaff
        val spesaNetta: Long get() = usciteMercato - entrateMercato
    }

    suspend fun fondiFm(): FondiFm? = withContext(Dispatchers.IO) {
        val t = selectedTeam.value?.let { dao.team(it.id) } ?: return@withContext null
        val mov = dao.movimentiStagioneOnce(t.id, _season.value)
        val mercato = listOf("Acquisto", "Vendita", "Cartellino", "Riscatto", "Recompra", "Rescissoria", "Prestito")
        val m = mov.filter { mv -> mercato.any { mv.label.startsWith(it) } }
        FondiFm(t.wageBudget, dao.playersOnce(t.id).sumOf { it.salary }, dao.staffOnce(t.id).sumOf { it.salary },
            m.filter { it.importo > 0 }.sumOf { it.importo }, -m.filter { it.importo < 0 }.sumOf { it.importo })
    }

    /** Editor in carriera (come in FM): modifiche immediate a giocatori, strutture e reputazione. */
    fun editorCarriera(azione: String, p: Player? = null, valore: Int = 0) {
        viewModelScope.launch(Dispatchers.IO + gestoreErrori) {
            when (azione) {
                "morale" -> p?.let { dao.updatePlayer(dao.playersOnce(it.teamId).firstOrNull { x -> x.id == it.id }?.copy(morale = valore.coerceIn(0, 100)) ?: return@launch) }
                "cura" -> p?.let { dao.updatePlayer(dao.playersOnce(it.teamId).firstOrNull { x -> x.id == it.id }?.copy(injuredRounds = 0, condition = 100) ?: return@launch) }
                "svincola" -> p?.let { dao.updatePlayer(dao.playersOnce(it.teamId).firstOrNull { x -> x.id == it.id }?.copy(teamId = Market.SVINCOLATO_ID) ?: return@launch) }
                "allenamento" -> dao.setStatoInt(Strutture.ALLENAMENTO, valore.coerceIn(1, Strutture.MAX))
                "vivaio" -> dao.setStatoInt(Strutture.VIVAIO, valore.coerceIn(1, Strutture.MAX))
                "reputazione" -> dao.setStatoInt(StatoKeys.REPUTAZIONE, valore.coerceIn(0, 100))
            }
            _notice.value = when (azione) {
                "morale" -> "${p?.name}: morale $valore."; "cura" -> "${p?.name} è guarito."
                "svincola" -> "${p?.name} è svincolato."; "reputazione" -> "Reputazione $valore."
                else -> "Struttura al livello $valore."
            }
            refreshClub()
        }
    }

    /** 21/12: carriera per anno e storico dei giocatori per il profilo allenatore (fuori da closeSeason, già al limite di dimensione). */
    private suspend fun registraCarriera(s: String, me: Team, campionato: String, pos: Int, squadre: Int, titoli: List<String>, rosa: List<Player>) {
        runCatching {
            dao.setStato(Stato(ProfiloAllenatore.KEY_CARRIERA, ProfiloAllenatore.encodeCarriera(ProfiloAllenatore.aggiungi(
                ProfiloAllenatore.decodeCarriera(dao.stato(ProfiloAllenatore.KEY_CARRIERA)),
                ProfiloAllenatore.Stagione(s, me.name, campionato, pos, squadre, titoli)))))
            val miei = rosa.associateBy { it.id }
            val righe = dao.statsOf(s).filter { it.teamId == me.id }.mapNotNull { st -> miei[st.playerId]?.let { Triple(it, st.presenze, st.gol) } }
            dao.setStato(Stato(ProfiloAllenatore.KEY_UNDICI, ProfiloAllenatore.encodeUndici(
                ProfiloAllenatore.aggiornaStorico(ProfiloAllenatore.decodeUndici(dao.stato(ProfiloAllenatore.KEY_UNDICI)), righe))))
            if (dao.stato(ProfiloAllenatore.KEY_INIZIO).isNullOrBlank()) dao.setStato(Stato(ProfiloAllenatore.KEY_INIZIO, s))
        }
    }

    /** Fine stagione dell'allenatore: fiducia, tifosi, reputazione, carriera, esonero e offerte (fuori da closeSeason, al limite di dimensione). */
    private suspend fun fineStagioneAllenatore(s: String, me: Team, leagues: Map<Pair<String, String>, List<Team>>,
            finals: Map<Pair<String, String>, List<it.androcalcio.engine.StandingRow>>, cache: Map<Long, List<Player>>,
            alboRows: List<AlboEntry>, teamsNow: List<Team>, vacanti: List<String>, rng: kotlin.random.Random) {
        // 1e) Fiducia della dirigenza, umore dei tifosi e reputazione dell'allenatore
        val myKey = leagues.entries.firstOrNull { e -> e.value.any { it.id == me.id } }?.key
        val myTable = myKey?.let { finals[it] }.orEmpty()
        val myPos = myTable.indexOfFirst { it.team.id == me.id } + 1
        if (myPos > 0) {
            val strs = myTable.associate { r ->
                r.team.id to cache[r.team.id].orEmpty().map { it.overall }.sortedDescending().take(11).average()
            }
            val exp = Club.expectedRank(strs, me.id)
            val cupWon = alboRows.any { it.competizione == "Coppa" && it.vincitore == me.name }
            val champion = myPos == 1
            val titles = alboRows.count { it.vincitore == me.name }
            val fid = dao.statoInt(StatoKeys.FIDUCIA) + Club.fiduciaDelta(myPos, exp, cupWon, champion)
            dao.setStatoInt(StatoKeys.FIDUCIA, fid)
            dao.setStatoInt(StatoKeys.TIFOSI, dao.statoInt(StatoKeys.TIFOSI) + Club.tifosiDelta(myPos, exp, champion))
            dao.setStatoInt(StatoKeys.REPUTAZIONE, dao.statoInt(StatoKeys.REPUTAZIONE) +
                Club.reputazioneDelta(myPos, exp, titles))
            registraCarriera(s, me, myKey?.second.orEmpty(), myPos, myTable.size, alboRows.filter { it.vincitore == me.name }.map { it.competizione }, cache[me.id].orEmpty())
            val fired = Club.shouldFire(fid)
            dao.setStato(Stato("esonero", if (fired) "1" else "0"))
            val allStr = cache.mapValues { (_, ps) -> ps.map { it.overall }.sortedDescending().take(11).average() }
            dao.setStato(Stato("offerte", ClubOffer.encode(ClubOffers.make(allStr,
                teamsNow.associate { it.id to it.budget }, me.id, dao.statoInt(StatoKeys.REPUTAZIONE), fired, rng))))
            // Offerta dalla nazionale: ct vacante (esonero o dimissioni), oppure a fine stagione con reputazione alta
            val fineStagione = dao.statoInt(StatoKeys.REPUTAZIONE) >= 50 && rng.nextDouble() < 0.5
            if (dao.stato("nazione_allenata").isNullOrEmpty() && (vacanti.isNotEmpty() || fineStagione)) {
                val nazioni = if (vacanti.isNotEmpty()) vacanti.distinct() else nazioniPool().keys.toList()
                if (nazioni.isNotEmpty()) {
                    dao.setStato(Stato("offerta_nazionale", nazioni.random(rng)))
                    _notice.value = "Una nazionale ti ha fatto un'offerta: vedi la schermata Nazionali."
                }
            }
        }
    }

    /** 21/12: giornale più vario: marcatori, mercato dall'ultima edizione, espulsi (fuori da registraPartita per la dimensione). */
    private suspend fun creaGiornale(me: Team, opp: Team, mioHome: Boolean, r: MatchReport, gf: Int, gs: Int, derby: Boolean, voti: List<Pair<String, Double>>) {
        val nomiG = r.playedPlayers.associate { it.id to it.name }
        val marcatoriG = r.events.filter { it.type == EventType.GOAL && it.home == mioHome }.mapNotNull { nomiG[it.playerId] }
        val ultimoMov = dao.stato("giornale_mov")?.toLongOrNull() ?: 0L
        val movNuovi = dao.movimentiStagioneOnce(me.id, _season.value).filter { it.id > ultimoMov }
        movNuovi.maxOfOrNull { it.id }?.let { dao.setStato(Stato("giornale_mov", it.toString())) }
        val acquistiG = movNuovi.filter { it.label.startsWith("Acquisto ") && !it.label.contains("saldo") }.map { it.label.removePrefix("Acquisto ").removePrefix("(scambio) ").substringBefore(" (") }
        val cessioniG = movNuovi.filter { it.label.startsWith("Vendita ") }.map { it.label.removePrefix("Vendita ").substringBefore(" a ") }
        val espulsiG = r.espulsi.count { id -> r.playedPlayers.any { it.id == id && it.teamId == me.id } }
        val edizione = Giornale.crea(me.name, opp.name, gf, gs, derby, voti, kotlin.random.Random.Default,
            marcatoriG, acquistiG, cessioniG, espulsiG)
        dao.setStato(Stato("giornale", Giornale.encode(conEx(edizione, me, opp, mioHome, r, gf, gs, acquistiG.isNotEmpty() || cessioniG.isNotEmpty()))))
    }

    /** Ex in campo (24/12): memoria di chi ha giocato con te; la prima volta si riempie dalle statistiche salvate. */
    private suspend fun memoriaEx(me: Team): ExInCampo.Memoria = ExInCampo.decode(dao.stato(ExInCampo.KEY), me.id)
        ?: ExInCampo.daStatistiche(me.id, dao.allStats().filter { it.teamId == me.id }.sortedBy { it.season }.map { Triple(it.playerId, it.presenze, it.gol) })

    private suspend fun exContro(me: Team, opp: Team, loro: List<Player>): List<ExInCampo.Ex> {
        val rivale = Rivalita.isDerby(me.name, opp.name) || Tifoserie.rivale(me.name, Tifoserie.decodePunteggi(dao.stato(Tifoserie.KEY_RIVALI)), Gemellaggi.di(me.name, gemellaggi()))?.first == opp.name
        val prestati = Prestiti.decode(dao.stato("prestiti")).filter { it.inUscita }.map { it.playerId }.toSet()
        return ExInCampo.trova(memoriaEx(me), loro.map { it.id to it.name }, rivale, prestati)
    }

    /** Giornale, tifosi e posta se un ex ha giocato contro di te; poi la memoria si aggiorna con la partita di oggi. */
    private suspend fun conEx(g: Giornale.Edizione, me: Team, opp: Team, mioHome: Boolean, r: MatchReport, gf: Int, gs: Int, mercato: Boolean): Giornale.Edizione {
        val rng = kotlin.random.Random.Default
        val gol = r.events.filter { it.type == EventType.GOAL && it.playerId != 0L }
        val ex = exContro(me, opp, r.playedPlayers.filter { it.teamId == opp.id })
        val bomber = ex.firstOrNull { e -> gol.any { it.home != mioHome && it.playerId == e.id } }
        dao.setStato(Stato(ExInCampo.KEY, ExInCampo.encode(ExInCampo.dopoPartita(memoriaEx(me),
            r.playedPlayers.filter { it.teamId == me.id }.map { it.id }, gol.filter { it.home == mioHome }.map { it.playerId }))))
        val e = bomber ?: ex.firstOrNull() ?: return g
        val delta = ExInCampo.tifosi(ex, bomber != null, gf > gs, mioHome)
        if (delta != 0) {
            dao.setStatoInt(StatoKeys.TIFOSI, (dao.statoInt(StatoKeys.TIFOSI) + delta).coerceIn(0, 100))
            val chi = if (delta < 0) e else ex.first { it.accoglienza == ExInCampo.Accoglienza.APPLAUSI }
            salvaPosta(listOf(Posta.Messaggio(oggiEpoch(), Posta.Cat.PARTITA, ExInCampo.messaggio(chi, delta), "DIRIGENZA")))
        }
        // il mercato appena fatto resta in prima pagina, a meno che l'ex non abbia segnato
        if (mercato && bomber == null) return g
        val spalla = ExInCampo.spalla(e, bomber != null, gf > gs, rng)
        return if (bomber != null && gf <= gs) g.copy(titolo = ExInCampo.titolo(e, me.name, rng), spalla = spalla) else g.copy(spalla = spalla)
    }
}
