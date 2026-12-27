package it.androcalcio.engine

import it.androcalcio.data.Player
import it.androcalcio.data.Team
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Partita giocata minuto per minuto: si può fermare, fare cambi e cambiare mentalità,
 * poi riprendere. Quello che è già successo resta. MatchEngine.simulate la gioca tutta di fila.
 * manualHome / manualAway: i cambi di quella squadra li decide l'utente (niente cambi automatici).
 */
private const val ANGOLO_QUOTA = 0.4
/**
 * Rigore in partita: probabilità di segnare RIGORE_BASE + RIGORE_RI * ri / 99 (più il bonus del Cinico).
 * Dal 25/11 conta l'attributo ri (rigori), non più fi: ri ha meno scarto tra i ruoli (A +2, C -5, D -12 sul livello; fi A +8, C -8, D -22).
 * Era 0,70 + 0,2: la conversione misurata era 84,8%, sopra le medie reali (75-80%); con 0,64 scende a circa 79%.
 */
internal const val RIGORE_BASE = 0.64
internal const val RIGORE_RI = 0.20

/** Inizio del testo di un colpo leggero (COMMENTO): la grafica lo riconosce e mette il giocatore a terra. */
const val COLPO = "Colpo:"

/** Scelta prima della partita (07/12): "Gioca in 3D" = tutte le occasioni si giocano con i tasti. */
object ModoPartita { var giocaTutto = false }

class LiveMatch(
    val home: Team, homePlayers: List<Player>,
    val away: Team, awayPlayers: List<Player>,
    var homeF: Formation, var awayF: Formation,
    private val homeCoach: Int, private val awayCoach: Int,
    private var homeMent: Mentality?, private var awayMent: Mentality?,
    homeBench: List<Player>?, awayBench: List<Player>?,
    private val rng: Random = Random.Default,
    var manualHome: Boolean = false,
    var manualAway: Boolean = false,
    homePress: Pressing? = null, awayPress: Pressing? = null,   // null = sceglie l'AI
    homeLine: DefLine? = null, awayLine: DefLine? = null,
    homeAmp: Ampiezza = Ampiezza.NORMALE, awayAmp: Ampiezza = Ampiezza.NORMALE,
    homeStile: Stile? = null, awayStile: Stile? = null,
    private val homeTiri: SetPieces = SetPieces.NONE, private val awayTiri: SetPieces = SetPieces.NONE,
    private val meteoGol: Double = 1.0,  // meteo e campo: moltiplicano le azioni pericolose (Meteo.Condizioni.fattoreGol)
    var trapH: Boolean = false, var trapA: Boolean = false,   // trappola del fuorigioco (vale solo con la linea alta)
    val arbitro: Disciplina.Arbitro = Disciplina.Arbitro("Arbitro", 2, 2),
    val varAttivo: Boolean = true,
    /** Partita raccontata: arbitro che può sbagliare, VAR, percorso della palla e telecronaca. Le simulazioni restano pulite. */
    private val immersivo: Boolean = false,
    /** Atmosfera dello stadio 0..100 (vedi Atmosfera): conta solo nella partita dal vivo. */
    private val atmosfera: Int = 50,
    homeFasce: Fasce = Fasce.MISTO, awayFasce: Fasce = Fasce.MISTO,
    private val homeSchema: SchemaPiazzati = SchemaPiazzati.NORMALE, private val awaySchema: SchemaPiazzati = SchemaPiazzati.NORMALE,
    /** Calci piazzati personalizzati (miglioria 7): solo la tua squadra; null = come prima. */
    private val homePiazzati: PiazzatiPersonali.Piano? = null, private val awayPiazzati: PiazzatiPersonali.Piano? = null,
    /** Posizioni per fase della lavagna (Marco 09/12): solo la tua squadra; null = come prima. */
    val homePosizioni: PosizioniFase.Piano? = null, val awayPosizioni: PosizioniFase.Piano? = null,
    /** Piano tattico a due fasi (solo la tua squadra; null = nessun effetto). */
    val homePiano: PianoTattico? = null, val awayPiano: PianoTattico? = null,
    /** Intesa di coppia di oggi (vuota = nessun effetto, es. amichevoli). */
    private val homeIntesa: Map<Pair<Long, Long>, Int> = emptyMap(),
    private val awayIntesa: Map<Pair<Long, Long>, Int> = emptyMap(),
    /** Marcatura a uomo e posizione libera (vuote = nessun effetto). */
    private val homeIstr: Istruzioni.Dati = Istruzioni.Dati(),
    private val awayIstr: Istruzioni.Dati = Istruzioni.Dati(),
    /** Meteo della partita (null = nessun effetto oltre a [meteoGol]): pesa su gioco, portieri, fatica e infortuni. */
    val meteo: Meteo.Condizioni? = null,
    /** Reazione al gol subito (23/12 sera): mentalità dei giocatori (differenze salvate) e abilità di allenatore e vice, casa e ospiti. */
    private val mente: Map<Long, IntArray> = emptyMap(),
    private val panchinaH: Pair<Int, Int> = 50 to 50, private val panchinaA: Pair<Int, Int> = 50 to 50
) {
    // ---- Reazione al gol subito (engine/ReazioneGol): solo partita dal vivo, nessun numero casuale in più ----
    fun menteDi(p: Player): IntArray = Mente.valori(p, mente)
    private var scossaH = 0.0; private var scossaA = 0.0
    private var minutoSubitoH = -100; private var minutoSubitoA = -100
    private var vistiH = 0; private var vistiA = 0
    /** Scossa della squadra dopo l'ultimo gol subito (-1 smarrita, +1 furiosa); 0 se è passato. */
    fun scossa(casa: Boolean): Double = if (casa) (if (minute - minutoSubitoH in 0..ReazioneGol.MINUTI) scossaH else 0.0) else (if (minute - minutoSubitoA in 0..ReazioneGol.MINUTI) scossaA else 0.0)
    private fun controllaGol() {
        if (!immersivo) return
        fun subito(casa: Boolean) {
            val xi = if (casa) xiH else xiA; val sotto = if (casa) ag - hg else hg - ag; val (all, vice) = if (casa) panchinaH else panchinaA
            val s = ReazioneGol.scossa(xi, ::menteDi, sotto, all, vice)
            if (casa) { scossaH = s; minutoSubitoH = minute } else { scossaA = s; minutoSubitoA = minute }
            val sq = if (casa) home.name else away.name
            val t = ReazioneGol.trascinatore(xi, ::menteDi)?.name?.trim()?.split(" ")?.lastOrNull()
            events += MatchEvent(minute, EventType.COMMENTO, casa, ReazioneGol.frase(sq, s, t), 0.5f, 0.5f)
            if (s < 0.12) events += MatchEvent(minute, EventType.COMMENTO, casa, ReazioneGol.fraseVice(sq, vice), 0.5f, 0.5f)
        }
        if (ag > vistiA) subito(true)
        if (hg > vistiH) subito(false)
        vistiH = hg; vistiA = ag
    }

    private val campo = if (immersivo) Atmosfera.fattore(atmosfera) else 1.0
    val extraH = StatExtra()
    val extraA = StatExtra()
    /** Flusso a parte per falli, angoli e fuorigioco: non cambia gol e risultati delle partite (taratura lavoro 14). */
    private val rngS = Random(home.name.hashCode() * 31L + away.name.hashCode() * 7919L + home.id * 131 + away.id)
    private val vistaCasa = manualHome
    private val rngI: Random = if (immersivo) Random(rng.nextLong()) else rng   // flusso separato: non altera il resto della partita

    /** Tappe della palla verso il punto finale: dal centrocampo, con passaggi che cambiano lato. */
    private fun percorso(homeAtt: Boolean, fine: Pair<Float, Float>): List<Pair<Float, Float>> {
        if (!immersivo) return emptyList()
        val sx = if (homeAtt) 0.28f + rngI.nextFloat() * 0.15f else 0.72f - rngI.nextFloat() * 0.15f
        // la strada verso il tiro segue lo stile: tanti tocchi corti, pochi lanci, oppure la fascia (24/12)
        val lv = (if (homeAtt) homePiano else awayPiano)?.passaggi?.livello ?: 0
        val n = (3 + rngI.nextInt(3) - lv).coerceIn(if (lv < 0) 4 else 2, if (lv > 0) 3 else 6)   // si costruisce: mai meno di due passaggi (25/12)
        val largo = (if (homeAtt) homeFasce else awayFasce) == Fasce.LATERALE; val lato = if (rngI.nextBoolean()) 0.10f else 0.90f
        val pts = ArrayList<Pair<Float, Float>>()
        pts += sx to (0.25f + rngI.nextFloat() * 0.5f)
        pts += Conclusioni.tappe(homeAtt, sx, fine, List(n) { i -> (0.15f + rngI.nextFloat() * 0.7f).let { y -> if (largo && i == n - 1) lato else y } })
        pts += fine
        return pts
    }

    /** Controllo dell'arbitro e del VAR su un gol azione. True = il gol vale. Non tocca il punteggio. */
    private fun golValido(homeAtt: Boolean, squadra: String, chi: String, x: Float, y: Float): Boolean {
        if (!immersivo) return true
        val mancato = when (arbitro.capacita) { 1 -> 0.55; 2 -> 0.30; else -> 0.12 }
        if (rngI.nextDouble() < 0.04) {   // gol irregolare (fuorigioco o fallo)
            if (rngI.nextDouble() > mancato) {
                events += MatchEvent(minute, EventType.VAR, homeAtt, "Gol annullato dall'arbitro: $chi ($squadra) era in posizione irregolare", x, y)
                return false
            }
            if (varAttivo && rngI.nextDouble() < 0.85) {
                events += MatchEvent(minute, EventType.VAR, homeAtt, "VAR: controllo in corso... gol annullato a $chi ($squadra)", x, y)
                return false
            }
            return true   // nessuno se ne accorge
        }
        if (rngI.nextDouble() < (3 - arbitro.capacita) * 0.012) {   // l'arbitro annulla un gol buono
            if (varAttivo && rngI.nextDouble() < 0.8) {
                events += MatchEvent(minute, EventType.VAR, homeAtt, "VAR: l'arbitro aveva annullato, ma il gol di $chi ($squadra) è valido!", x, y)
                return true
            }
            events += MatchEvent(minute, EventType.VAR, homeAtt, "Gol annullato dall'arbitro per un presunto fallo di $chi ($squadra): decisione contestata", x, y)
            return false
        }
        return true
    }
    var fuorigiocoH = 0; private set   // fuorigioco fischiati alla squadra di casa
    var fuorigiocoA = 0; private set
    private fun split(ps: List<Player>, bench: List<Player>?, f: Formation): Pair<MutableList<Player>, MutableList<Player>> =
        if (bench != null) ps.toMutableList() to bench.toMutableList()
        else Lineup.coachPickConPanchina(ps, f).let { (xi, panchina) -> xi.toMutableList() to panchina.toMutableList() }

    val xiH: MutableList<Player>; val benchH: MutableList<Player>
    val xiA: MutableList<Player>; val benchA: MutableList<Player>
    init {
        split(homePlayers, homeBench, homeF).let { xiH = it.first; benchH = it.second }
        split(awayPlayers, awayBench, awayF).let { xiA = it.first; benchA = it.second }
    }
    // Chi è sceso in campo (titolari + chi è entrato), per il calo di condizione a fine partita
    private val playedH = xiH.map { it.id }.toMutableSet()
    private val playedA = xiA.map { it.id }.toMutableSet()
    // Pagelle: partono da 6, salgono con i gol, scendono con i cartellini
    private val rated = HashMap<Long, Player>().apply { (xiH + xiA).forEach { put(it.id, it) } }
    private val pRatings = HashMap<Long, Double>().apply { rated.keys.forEach { put(it, 6.0) } }
    private fun bump(p: Player, d: Double) { pRatings[p.id] = (pRatings[p.id] ?: 6.0) + d }

    private val energy = HashMap<Long, Double>()
    // Ammonizioni a testa (la seconda è rosso), espulsi e infortunati durante la partita
    private val gialli = HashMap<Long, Int>()

    // ---- Interazione in partita (lavoro 12 di Marco, 09/12): urla dalla panchina e parole ai singoli.
    // Solo per la squadra che le usa: senza urla né parole tutti i fattori valgono 1 e non si estrae nessun numero in più.
    var urloH: Urli.Urlo? = null; private set
    var urloA: Urli.Urlo? = null; private set
    private var urloFinoH = -1; private var urloFinoA = -1
    private var ultimoUrloH = -100; private var ultimoUrloA = -100
    private val caricaGol = HashMap<Long, Pair<Double, Int>>()   // id -> fattore sul suo tiro, fino al minuto
    private val pesoTiroExtra = HashMap<Long, Double>()          // id -> peso nella scelta di chi tira
    private val calmi = HashSet<Long>()                          // chi ha ricevuto "Calmati"
    fun votoLive(id: Long): Double = pRatings[id] ?: 6.0
    /** Minuti che mancano per poter urlare di nuovo (0 = si può). */
    fun attesaUrlo(homeSide: Boolean): Int = (Urli.PAUSA - (minute - if (homeSide) ultimoUrloH else ultimoUrloA)).coerceAtLeast(0)
    fun urloAttivo(homeSide: Boolean): Urli.Urlo? = if (homeSide) urloH?.takeIf { minute <= urloFinoH } else urloA?.takeIf { minute <= urloFinoA }
    fun urla(homeSide: Boolean, u: Urli.Urlo): Boolean {
        if (finished || attesaUrlo(homeSide) > 0) return false
        if (u == Urli.Urlo.REAGITE) {
            if (homeSide && scossa(true) != 0.0) scossaH = ReazioneGol.sprono(scossaH, panchinaH.first)
            if (!homeSide && scossa(false) != 0.0) scossaA = ReazioneGol.sprono(scossaA, panchinaA.first)
        }
        if (homeSide) { urloH = u; urloFinoH = minute + Urli.DURATA; ultimoUrloH = minute }
        else { urloA = u; urloFinoA = minute + Urli.DURATA; ultimoUrloA = minute }
        events += MatchEvent(minute, EventType.TACTIC, homeSide, "${(if (homeSide) home else away).shortName}, dalla panchina: \"${u.grido}\"", 0.5f, 0.5f)
        return true
    }
    fun parla(homeSide: Boolean, p: Player, parola: Urli.Parola): Urli.Esito? {
        val xi = if (homeSide) xiH else xiA
        val k = xi.indexOfFirst { it.id == p.id }
        if (finished || k < 0) return null
        val e = Urli.esito(parola, xi[k], votoLive(p.id), gialli[p.id] ?: 0)
        if (e.morale != 0) xi[k] = xi[k].copy(morale = (xi[k].morale + e.morale).coerceIn(0, 100))
        if (e.gol != 1.0) caricaGol[p.id] = e.gol to (minute + Urli.DURATA_PAROLA)
        e.pesoTiro?.let { pesoTiroExtra[p.id] = it }
        if (e.calmo) calmi += p.id
        events += MatchEvent(minute, EventType.COMMENTO, homeSide, e.testo, 0.5f, 0.5f, p.id)
        refresh()
        return e
    }
    private fun fattoreGol(id: Long): Double = caricaGol[id]?.takeIf { minute <= it.second }?.first ?: 1.0
    private val espulsi = mutableSetOf<Long>()
    private val infortunati = mutableSetOf<Long>()
    // Minuto di ingresso e di uscita di chi ha cambiato, per i minuti giocati a fine partita
    private val minIn = HashMap<Long, Int>()
    private val minOut = HashMap<Long, Int>()
    /** Chi è uscito per un cambio: non può più rientrare. */
    val usciti = mutableSetOf<Long>()
    /** Minuti giocati da un giocatore (0 se non è sceso in campo). */
    fun minutiGiocati(id: Long): Int =
        if (id !in playedH && id !in playedA) 0 else ((minOut[id] ?: minute) - (minIn[id] ?: 0)).coerceAtLeast(0)
    var subsH = 0; private set
    var subsA = 0; private set
    // Ritmo di squadra (solo la tua squadra lo sceglie in partita)
    var ritmoH = homePiano?.ritmo ?: Ritmo.NORMALE; private set
    var ritmoA = awayPiano?.ritmo ?: Ritmo.NORMALE; private set
    // Contropiede: con meno possesso, le ripartenze sono più pericolose
    var contropiedeH = homePiano?.transizione == Transizione.CONTROPIEDE; private set
    var contropiedeA = awayPiano?.transizione == Transizione.CONTROPIEDE; private set
    fun setContropiede(homeSide: Boolean, on: Boolean) {
        if (finished) return
        if (homeSide) contropiedeH = on else contropiedeA = on
        val t = if (homeSide) home else away
        events += MatchEvent(minute, EventType.TACTIC, homeSide,
            "${t.shortName} ${if (on) "gioca in contropiede" else "torna al gioco normale"}", 0.5f, 0.5f)
    }
    private fun conAttacco(r: MatchEngine.Ratings, k: Double, fx: Effetti = Effetti.NEUTRO, intesa: Double = 1.0) =
        MatchEngine.Ratings(r.atk * k * fx.atk * intesa, r.mid * intesa, r.def * fx.def * intesa, r.gk, r.stamina, r.players)
    // Intesa di coppia: bonus fino a +3% su attacco, centrocampo e difesa (ricalcolato a ogni cambio)
    private fun bonusIntesa(xi: List<Player>, v: Map<Pair<Long, Long>, Int>) = Intesa.bonus(xi.map { it.id to it.role }, v)
    private var intH = bonusIntesa(xiH, homeIntesa)
    private var intA = bonusIntesa(xiA, awayIntesa)
    // Effetti del piano tattico (ricalcolati a ogni cambio: dipendono dagli undici in campo)
    private var fxH = conInterpretazione(homePiano?.effetti(xiH) ?: Effetti.NEUTRO, true)
    private var fxA = conInterpretazione(awayPiano?.effetti(xiA) ?: Effetti.NEUTRO, false)
    /** 24/12: più la squadra è brava e affiatata, meglio interpreta lo stile del mister (±2%). */
    private fun conInterpretazione(e: Effetti, casa: Boolean): Effetti {
        val k = if (casa) Interpretazione.effetto(homePiano, xiH, homeF, homeIntesa) else Interpretazione.effetto(awayPiano, xiA, awayF, awayIntesa)
        return if (k == 1.0) e else e.copy(poss = e.poss * k, atk = e.atk * k)
    }
    /** Giocate viste in campo: per giocatore (fatte come chiede il mister, totali). Vuoto se la partita è simulata. */
    val giocate: MutableMap<Long, IntArray> = HashMap()
    /** Chi ha seguito la tattica tra chi è in campo: giocatore e percentuale, dal migliore (25/12). */
    fun tatticaSeguita(casa: Boolean): List<Pair<Player, Int>> {
        val g = if (casa) Interpretazione.gradi(homePiano?.stile, xiH.toList(), homeF, homeIntesa) else Interpretazione.gradi(awayPiano?.stile, xiA.toList(), awayF, awayIntesa)
        return g.map { (p, v) ->
            val n = giocate[p.id]; val teoria = v * 100f
            p to Math.round(if (n == null || n[1] < 4) teoria else (teoria + n[0] * 100f / n[1]) / 2f)
        }.sortedByDescending { it.second }
    }
    /** Che cosa vuole il mister di questa squadra adesso, e quanto ognuno lo interpreta: guida i movimenti in campo. */
    fun interpretazione(casa: Boolean): Interpretazione.Squadra =
        if (casa) Interpretazione.squadra(homePiano, Interpretazione.idee(homePiano, pressH, lineH, ampH, homeFasce, ritmoH, mH, contropiedeH), xiH.toList(), homeF, homeIntesa,
            homeIstr, Lineup.perPosti(xiA.toList(), awayF), giocate)
        else Interpretazione.squadra(awayPiano, Interpretazione.idee(awayPiano, pressA, lineA, ampA, awayFasce, ritmoA, mA, contropiedeA), xiA.toList(), awayF, awayIntesa,
            awayIstr, Lineup.perPosti(xiH.toList(), homeF), giocate)
    // Istruzioni (marcatura, posizione libera): al massimo ±5%, ricalcolate a ogni cambio
    private var istH = Istruzioni.effetto(homeIstr, xiH, xiA)
    private var istA = Istruzioni.effetto(awayIstr, xiA, xiH)
    private fun conIstr(r: MatchEngine.Ratings, mio: Istruzioni.Effetto, suo: Istruzioni.Effetto) =
        if (mio == Istruzioni.Effetto() && suo == Istruzioni.Effetto()) r
        else MatchEngine.Ratings(r.atk * Istruzioni.attacco(mio, suo), r.mid, r.def * mio.difesa, r.gk, r.stamina, r.players)
    // Meteo (tetto 8%): ricalcolato a ogni cambio e quando il tempo cambia
    // Vento (fisica, passo 2): alle spalle o contro, si gira nel secondo tempo; entro ±3% su tiri da lontano e cross
    private val chiaveVento = meteo?.let { Vento.chiave(home.id, away.id, it) } ?: 0L
    /** Vento nella scena al minuto [min] (casa attacca a destra); calmo senza meteo. */
    fun vento(min: Int = minute): Vento.Stato = meteo?.let { Vento.alMinuto(it, chiaveVento, min) } ?: Vento.CALMO
    private fun pesoMeteo(xi: List<Player>, fasce: Fasce, min: Int, casa: Boolean) =
        meteo?.let { Meteo.peso(Vento.conVento(Meteo.effetti(it, min), Vento.bonus(vento(min), casa)), xi, fasce) } ?: Meteo.Peso()
    private var meteoH = pesoMeteo(xiH, homeFasce, 0, true)
    private var meteoA = pesoMeteo(xiA, awayFasce, 0, false)
    private fun conMeteo(r: MatchEngine.Ratings, m: Meteo.Peso) =
        if (m == Meteo.Peso()) r
        else MatchEngine.Ratings(r.atk * m.attacco, r.mid * m.centrocampo, r.def, r.gk * m.portiere, r.stamina, r.players)
    private var h = conMeteo(conIstr(conAttacco(MatchEngine.ratings(xiH, homeF, homeCoach), 1.0, fxH, intH), istH, istA), meteoH)
    private var a = conMeteo(conIstr(conAttacco(MatchEngine.ratings(xiA, awayF, awayCoach), 1.0, fxA, intA), istA, istH), meteoA)
    private val pHome = h.mid * MatchEngine.HOME_BONUS / (h.mid * MatchEngine.HOME_BONUS + a.mid)

    val events = mutableListOf(MatchEvent(0, EventType.KICKOFF, true, "Calcio d'inizio", 0.5f, 0.5f))
    var minute = 0; private set
    var hg = 0; private set
    var ag = 0; private set
    private var hs = 0; private var asht = 0
    /** Dati per il tabellone dal vivo: tiri e possesso stimato della squadra di casa (%). */
    val tiriCasa get() = hs
    val tiriOspiti get() = asht
    val possessoCasa get() = (pHome * 100).toInt()
    /** Fine della partita: 90' più il recupero (calcolato al 90' solo nella partita dal vivo). */
    var fine = 90; private set
    /** Recupero del primo tempo (solo partita dal vivo): minuti giocati restando al 45' prima dell'intervallo. */
    var recuperoPrimo = 0; private set
    var oltre45 = 0; private set
    private var intervallo = false
    /** Minuto da mostrare sull'orologio: 45+2, 90+3... */
    val etichetta: String get() = if (minute == 45 && oltre45 > 0) "45+$oltre45" else etichettaMinuto(minute)
    val finished get() = minute >= fine && rigoreInAttesa == null && azioneInAttesa == null && parataInAttesa == null && piazzatoInAttesa == null && infortunioInAttesa == null

    /** Fischio finale scritto dopo l'ultima scelta (rigore o azione all'ultimo minuto), con il risultato giusto. */
    private fun fischioFinale() {
        if (minute >= fine && rigoreInAttesa == null && azioneInAttesa == null && parataInAttesa == null && piazzatoInAttesa == null && infortunioInAttesa == null && events.none { it.type == EventType.FULLTIME })
            events += MatchEvent(minute, EventType.FULLTIME, true, "Fine partita $hg-$ag", 0.5f, 0.5f)
    }

    // Mentalità iniziale delle squadre AI: in base al rapporto di forza
    private fun startMent(own: MatchEngine.Ratings, opp: MatchEngine.Ratings, bonus: Double): Mentality {
        val q = (own.atk + own.mid + own.def) * bonus / (opp.atk + opp.mid + opp.def)
        return when { q < 0.93 -> Mentality.DIFENSIVA; q > 1.07 -> Mentality.OFFENSIVA; else -> Mentality.EQUILIBRATA }
    }
    // Con l'allenatore della squadra AI, la tattica di base è quella del suo stile; altrimenti decide la forza
    private val baseH = homeStile?.mentalita ?: startMent(h, a, MatchEngine.HOME_BONUS)
    private val baseA = awayStile?.mentalita ?: startMent(a, h, 1.0 / MatchEngine.HOME_BONUS)
    var mH = homeMent ?: baseH; private set
    var mA = awayMent ?: baseA; private set

    fun energyOf(p: Player): Double = energy[p.id] ?: 1.0

    // Pressing e linea delle squadre AI, rispetto all'avversario:
    // pressing alto se hanno più resistenza (RE), linea alta se i difensori sono più veloci (VE) degli attaccanti avversari
    private fun avg(ps: List<Player>, role: String?, f: (Player) -> Int): Double =
        ps.filter { if (role == null) it.role != "P" else it.role == role }.map(f).average().let { if (it.isNaN()) 60.0 else it }
    private fun aiPress(own: List<Player>, opp: List<Player>): Pressing {
        val d = avg(own, null) { it.re } - avg(opp, null) { it.re }
        return when { d > 4 -> Pressing.ALTO; d < -4 -> Pressing.BASSO; else -> Pressing.MEDIO }
    }
    private fun aiLine(own: List<Player>, opp: List<Player>): DefLine {
        val d = avg(own, "D") { it.ve } - avg(opp, "A") { it.ve }
        return when { d > 4 -> DefLine.ALTA; d < -4 -> DefLine.BASSA; else -> DefLine.MEDIA }
    }
    // Squadre AI con uno stile del piano (homePress nullo = AI): pressing, linea, ampiezza e fasce vengono dallo stile
    private val stileAiH = if (homePress == null) homePiano?.stile else null
    private val stileAiA = if (awayPress == null) awayPiano?.stile else null
    var pressH = homePress ?: stileAiH?.pressing ?: homeStile?.pressing ?: aiPress(xiH, xiA); private set
    var pressA = awayPress ?: stileAiA?.pressing ?: awayStile?.pressing ?: aiPress(xiA, xiH); private set
    var lineH = homeLine ?: stileAiH?.linea ?: homeStile?.linea ?: aiLine(xiH, xiA); private set
    var lineA = awayLine ?: stileAiA?.linea ?: awayStile?.linea ?: aiLine(xiA, xiH); private set

    var ampH = stileAiH?.ampiezza ?: homeAmp; private set
    var ampA = stileAiA?.ampiezza ?: awayAmp; private set
    private val homeFasce: Fasce = stileAiH?.fasce ?: homeFasce
    private val awayFasce: Fasce = stileAiA?.fasce ?: awayFasce
    fun setAmpiezza(homeSide: Boolean, a: Ampiezza) { if (homeSide) ampH = a else ampA = a }

    // Posizioni per fase della lavagna (Marco 09/12): ricalcolate quando cambiano modulo, pressing, linea o ampiezza
    private var chiavePosH: Any? = null; private var chiavePosA: Any? = null
    private var effPosH = PosizioniFase.Effetto.NEUTRO; private var effPosA = PosizioniFase.Effetto.NEUTRO
    /** Effetto delle posizioni per fase di una squadra (neutro senza spostamenti). */
    fun effettoPosizioni(casa: Boolean): PosizioniFase.Effetto {
        val piano = (if (casa) homePosizioni else awayPosizioni) ?: return PosizioniFase.Effetto.NEUTRO
        val f = if (casa) homeF else awayF
        val t = Cervello.Tattica.di(if (casa) pressH else pressA, if (casa) lineH else lineA, if (casa) ampH else ampA, Mentality.EQUILIBRATA)
        val chiave = Triple(f, t, piano)
        if (casa) { if (chiave != chiavePosH) { chiavePosH = chiave; effPosH = PosizioniFase.effetto(piano, f, t) }; return effPosH }
        if (chiave != chiavePosA) { chiavePosA = chiave; effPosA = PosizioniFase.effetto(piano, f, t) }
        return effPosA
    }

    /** Cambio programmato dall'allenatore: usa la logica del cambio automatico. Restituisce true se ha cambiato. */
    fun cambioProgrammato(homeSide: Boolean): Boolean =
        autoSub(homeSide, if (homeSide) hg < ag else ag < hg)

    /**
     * Cambio con condizioni scelte dall'allenatore (maschera di bit, vedi CambiCondizioni). Fa al massimo un cambio
     * per chiamata. Restituisce true se ha cambiato.
     */
    fun cambioCondizionato(homeSide: Boolean, cond: Int): Boolean {
        if (finished || cond == 0 || minute < 30) return false
        val xi = if (homeSide) xiH else xiA
        val bench = if (homeSide) benchH else benchA
        if ((if (homeSide) subsH else subsA) >= MatchEngine.MAX_SUBS || bench.isEmpty()) return false
        val mio = if (homeSide) hg else ag
        val loro = if (homeSide) ag else hg
        val gioc = xi.filter { it.role != "P" }
        fun migliore(ruolo: String) = bench.filter { it.role == ruolo }.maxByOrNull { it.overall }
        if (cond and CambiCondizioni.AMMONITO != 0) {
            val g = gioc.filter { (gialli[it.id] ?: 0) >= 1 }.minByOrNull { energyOf(it) }
            val inP = g?.let { migliore(it.role) }
            if (g != null && inP != null) { doSub(homeSide, g, inP); return true }
        }
        if (cond and CambiCondizioni.STANCO != 0) {
            val g = gioc.filter { energyOf(it) < 0.75 }.minByOrNull { energyOf(it) }
            val inP = g?.let { migliore(it.role) }
            if (g != null && inP != null) { doSub(homeSide, g, inP); return true }
        }
        if (cond and CambiCondizioni.SOTTO != 0 && minute >= 60 && mio < loro) {
            val g = gioc.filter { it.role != "A" }.minByOrNull { energyOf(it) }
            val inP = migliore("A")
            if (g != null && inP != null) { doSub(homeSide, g, inP); return true }
        }
        if (cond and CambiCondizioni.SOPRA != 0 && minute >= 75 && mio > loro) {
            val g = gioc.filter { it.role == "A" }.minByOrNull { energyOf(it) }
                ?: gioc.filter { it.role == "C" }.minByOrNull { energyOf(it) }
            val inP = migliore("D") ?: migliore("C")
            if (g != null && inP != null) { doSub(homeSide, g, inP); return true }
        }
        return false
    }

    fun setPressing(homeSide: Boolean, p: Pressing) { if (homeSide) pressH = p else pressA = p }
    fun setLine(homeSide: Boolean, l: DefLine) { if (homeSide) lineH = l else lineA = l }

    /** Cambia il ritmo di una squadra durante la partita. */
    fun setRitmo(homeSide: Boolean, r: Ritmo) {
        if (finished) return
        if (homeSide) ritmoH = r else ritmoA = r
        refresh()
        val t = if (homeSide) home else away
        events += MatchEvent(minute, EventType.TACTIC, homeSide, "${t.shortName} gioca a ritmo ${r.label.lowercase()}", 0.5f, 0.5f)
    }

    /** Cambio di modulo dal vivo: i giocatori restano in campo, cambiano posizioni e peso di ogni reparto. */
    fun setModulo(homeSide: Boolean, f: Formation) {
        if (finished) return
        if (homeSide) homeF = f else awayF = f
        refresh()
        val t = if (homeSide) home else away
        events += MatchEvent(minute, EventType.TACTIC, homeSide, "${t.shortName} passa al modulo ${f.label}", 0.5f, 0.5f)
    }

    /** Con la linea alta, gli attaccanti avversari veloci trovano più spazio alle spalle. */
    private fun speedPenalty(line: DefLine, attackers: List<Player>): Double {
        if (line != DefLine.ALTA) return 1.0
        val ve = attackers.filter { it.role == "A" }.map { it.ve }.average().let { if (it.isNaN()) 45.0 else it }
        return 1.0 - ((ve - 50).coerceAtLeast(0.0) / 400.0)
    }

    /** Mentalità scelta dall'utente a partita in corso. */
    fun setMentality(homeSide: Boolean, m: Mentality) {
        if (homeSide) { homeMent = m; mH = m } else { awayMent = m; mA = m }
    }

    // Nel finale le squadre AI cambiano atteggiamento in base al punteggio
    private fun live(fixed: Mentality?, base: Mentality, mine: Int, theirs: Int): Mentality = when {
        fixed != null -> fixed
        minute > 70 && mine < theirs -> Mentality.OFFENSIVA
        minute > 75 && mine - theirs == 1 -> Mentality.DIFENSIVA
        // In parità nel finale chi non parte offensivo si accontenta (più pareggi, come in Serie A)
        minute > 82 && mine == theirs && base != Mentality.OFFENSIVA -> Mentality.DIFENSIVA
        else -> base
    }

    private fun refresh() {
        fxH = conInterpretazione(homePiano?.effetti(xiH) ?: Effetti.NEUTRO, true)
        fxA = conInterpretazione(awayPiano?.effetti(xiA) ?: Effetti.NEUTRO, false)
        intH = bonusIntesa(xiH, homeIntesa); intA = bonusIntesa(xiA, awayIntesa)
        istH = Istruzioni.effetto(homeIstr, xiH, xiA); istA = Istruzioni.effetto(awayIstr, xiA, xiH)
        meteoH = pesoMeteo(xiH, homeFasce, minute, true); meteoA = pesoMeteo(xiA, awayFasce, minute, false)
        h = conMeteo(conIstr(conAttacco(MatchEngine.ratings(xiH, homeF, homeCoach, energy), ritmoH.attacco, fxH, intH), istH, istA), meteoH)
        a = conMeteo(conIstr(conAttacco(MatchEngine.ratings(xiA, awayF, awayCoach, energy), ritmoA.attacco, fxA, intA), istA, istH), meteoA)
    }

    private fun doSub(homeSide: Boolean, out: Player, inP0: Player) {
        val xi = if (homeSide) xiH else xiA
        val bench = if (homeSide) benchH else benchA
        // Marco 20/12: chi entra prende il ruolo del posto se è della sua linea, altrimenti gioca nel suo ruolo naturale
        val ra = TacticalRoles.assigned(out)
        val stessaLinea = inP0.role != "P" && ModuloEffettivo.linea(ra)?.toString() == inP0.role
        val inP = if (stessaLinea) inP0.copy(ruoloPartita = if (ra == inP0.pos) "" else ra, compito = out.compito)
                  else inP0.copy(ruoloPartita = "", compito = "")
        xi[xi.indexOf(out)] = inP; bench -= inP0
        usciti += out.id; bench.removeAll { it.id == out.id || it.id in usciti }
        (if (homeSide) playedH else playedA) += inP.id
        minOut[out.id] = minute; minIn[inP.id] = minute
        rated[inP.id] = inP; pRatings.putIfAbsent(inP.id, 6.0)
        if (homeSide) subsH++ else subsA++
        val t = if (homeSide) home else away
        events += MatchEvent(minute, EventType.SUB, homeSide,
            "Sostituzione (${t.shortName}): ${inP.name} per ${out.name}", 0.5f, 0.5f)
        refresh()
    }

    /** Cambio deciso dall'utente. Restituisce false se non è possibile. */
    fun substitute(homeSide: Boolean, out: Player, inP: Player): Boolean {
        val xi = if (homeSide) xiH else xiA
        val bench = if (homeSide) benchH else benchA
        val used = if (homeSide) subsH else subsA
        if (finished || used >= MatchEngine.MAX_SUBS || out !in xi || inP !in bench || inP.id in usciti) return false
        doSub(homeSide, out, inP)
        if (infortunioInAttesa?.giocatore?.id == out.id) infortunioInAttesa = null   // l'hai già cambiato dalla schermata Cambi
        return true
    }

    // Cambio automatico: esce il più stanco che ha un sostituto, entra il migliore dello stesso ruolo
    // (se la squadra perde dopo il 60', meglio un attaccante al posto di un difensore o centrocampista)
    private fun autoSub(homeSide: Boolean, losing: Boolean): Boolean {
        val xi = if (homeSide) xiH else xiA
        val bench = if (homeSide) benchH else benchA
        for (tired in xi.filter { it.role != "P" }.sortedBy { energyOf(it) }) {
            if (energyOf(tired) > 0.82 && !(losing && minute > 60)) return false
            val wantAtk = losing && minute > 60 && tired.role != "A"
            val inP = (if (wantAtk) bench.filter { it.role == "A" }.maxByOrNull { Attr.atk(it) } else null)
                ?: bench.filter { it.role == tired.role }.maxByOrNull { it.overall }
                ?: continue
            doSub(homeSide, tired, inP)
            return true
        }
        return false
    }

    private fun pos(homeAttacks: Boolean): Pair<Float, Float> {
        val a = rng.nextFloat(); val b = rng.nextFloat()   // due numeri come prima: la sequenza del motore non cambia
        return Conclusioni.inCampo(Conclusioni.posto(a, b), homeAttacks)
    }

    /**
     * Rigori giocabili (lavoro 11, 07/12): se la tua squadra tira o subisce un rigore nella partita dal vivo,
     * la partita si ferma e scegli tu il lato (tiro o tuffo). null = nessun rigore da giocare.
     * [rigoriMiei]: true = la tua squadra è in casa, false = in trasferta, null = rigori automatici.
     */
    class RigoreInAttesa(
        val casaTira: Boolean, val tiratore: Player, val tuTiri: Boolean,
        internal val pGoal: Double, internal val x: Float, internal val y: Float, internal val zona: String,
        /** Aiuto dell'analista video (lavoro 96): dove calcia il loro rigorista o dove si tuffa il loro portiere. */
        val aiuto: String? = null
    )
    var rigoriMiei: Boolean? = null
    /** Bravura dell'analista video della tua squadra (-1 = nessuno): abitudini sui rigori (AbitudiniRigori). */
    var analistaMio: Int = -1

    /**
     * Azioni giocabili (lavori 9 e 10, 07/12): con [azioniGiocabili] attivo, ogni occasione da gol della partita dal vivo
     * si ferma in [azioneInAttesa]: la giochi tu (attacco o difesa) e il risultato lo passi a [risolviAzione].
     */
    class AzioneInAttesa(
        val casaAttacca: Boolean, val tiratore: Player?, val pGoal: Double, val x: Float, val y: Float,
        val tuAttacchi: Boolean, internal val giocatori: List<Player>, internal val difensori: List<Player>
    )
    var azioniGiocabili = false

    /**
     * Parate giocabili (miglioria 14, 07/12): sui tiri in porta degli avversari la partita si ferma e scegli dove
     * tuffarti (0 sinistra, 1 centro, 2 destra). Il tiro va in [zona]: se indovini il gol vale la metà, se sbagli
     * vale 1,25 volte; tirando a caso la media non cambia. [r] è il numero già estratto dal motore.
     */
    class ParataInAttesa(
        val casaTira: Boolean, val tiratore: Player?, val zona: Int,
        internal val pGoal: Double, internal val r: Double, internal val x: Float, internal val y: Float, internal val xi: List<Player>
    )
    var parateGiocabili = false
    var parataInAttesa: ParataInAttesa? = null
        private set

    fun risolviParata(lato: Int) {
        val pa = parataInAttesa ?: return
        parataInAttesa = null
        val inPorta = pa.pGoal + (1 - pa.pGoal) * Taratura.PARATE
        val g = pa.pGoal / inPorta
        val gEff = when { lato < 0 -> g; lato == pa.zona -> g * 0.5; else -> (g * 1.25).coerceAtMost(0.95) }
        // Stesso numero del motore, rimesso in scala sui tiri in porta: gol se cade sotto la nuova probabilità
        val rNuovo = if (pa.r / inPorta < gEff) 0.0 else pa.pGoal + 1e-9
        esitoTiro(rNuovo, pa.pGoal, pa.casaTira, pa.tiratore, pa.xi, pa.x, pa.y)
        if (lato >= 0) events += MatchEvent(minute, EventType.COMMENTO, pa.casaTira,
            "Tuffo ${SerieRigori.nomeLato(lato).lowercase()}, tiro ${SerieRigori.nomeLato(pa.zona).lowercase()}", 0.5f, 0.5f)
        fischioFinale()
    }

    /** Gol, parata o fuori per un tiro su azione, dato il numero estratto [r] (stessa regola di sempre). */
    private fun esitoTiro(r: Double, pGoal: Double, homeAtt: Boolean, sh: Player?, giocatori: List<Player>, x: Float, y: Float) {
        val team = if (homeAtt) home else away
        val who = sh?.name ?: "Attaccante"
        when {
            r < pGoal && !golValido(homeAtt, team.shortName, who, x, y) -> Unit   // annullato: resta il tiro
            r < pGoal -> {
                if (homeAtt) hg++ else ag++
                sh?.let { bump(it, 1.0) }
                val ass = assistman(giocatori, sh)
                ass?.let { bump(it, 0.4) }
                events += MatchEvent(minute, EventType.GOAL, homeAtt,
                    "Gol! $who (${team.shortName})" + (ass?.let { ", assist ${it.name}" } ?: ""),
                    x, y, sh?.id ?: 0L, ass?.id ?: 0L, percorso(homeAtt, x to y))
            }
            r < pGoal + (1 - pGoal) * Taratura.PARATE -> events += MatchEvent(
                minute, EventType.SAVE, homeAtt, "Tiro di $who, para il portiere", x, y, 0, 0, percorso(homeAtt, x to y))
            else -> events += MatchEvent(minute, EventType.MISS, homeAtt, "Tiro di $who fuori", x, y, 0, 0, percorso(homeAtt, x to y))
        }
    }
    var azioneInAttesa: AzioneInAttesa? = null
        private set

    /** Esito dell'azione giocata: 0 gol, 1 parata, 2 fuori, 3 palla persa o recuperata; -1 = decide il computer. */
    fun risolviAzione(esito: Int, marcatore: Player? = null) {
        val a = azioneInAttesa ?: return
        azioneInAttesa = null
        val team = if (a.casaAttacca) home else away
        val es = if (esito >= 0) esito else rngI.nextDouble().let { r ->
            if (r < a.pGoal) 0 else if (r < a.pGoal + (1 - a.pGoal) * Taratura.PARATE) 1 else 2 }
        val sh = marcatore ?: a.tiratore
        val who = sh?.name ?: "Attaccante"
        val perc = percorso(a.casaAttacca, a.x to a.y)
        when (es) {
            0 -> {
                if (a.casaAttacca) hg++ else ag++
                sh?.let { bump(it, 1.0) }
                val ass = assistman(a.giocatori, sh)
                ass?.let { bump(it, 0.4) }
                events += MatchEvent(minute, EventType.GOAL, a.casaAttacca,
                    "Gol! $who (${team.shortName})" + (ass?.let { ", assist ${it.name}" } ?: ""), a.x, a.y, sh?.id ?: 0L, ass?.id ?: 0L, perc)
            }
            1 -> events += MatchEvent(minute, EventType.SAVE, a.casaAttacca, "Tiro di $who, para il portiere", a.x, a.y, 0, 0, perc)
            2 -> events += MatchEvent(minute, EventType.MISS, a.casaAttacca, "Tiro di $who fuori", a.x, a.y, 0, 0, perc)
            else -> events += MatchEvent(minute, EventType.COMMENTO, a.casaAttacca,
                if (a.tuAttacchi) "Azione sfumata: ${team.shortName} perde palla" else "Palla recuperata: azione di ${team.shortName} fermata", 0.5f, 0.5f)
        }
        fischioFinale()
    }
    /**
     * Piazzati giocabili (Marco 09/12): punizioni e angoli della tua squadra (vedi [PiazzatiGiocabili]).
     * [r] e [paratoSeNonGol] sono i numeri già estratti dal motore: la scelta non cambia la sequenza dei numeri.
     */
    class PiazzatoInAttesa(
        val casaTira: Boolean, val battitore: Player, val angolo: Boolean, val indizio: String,
        internal val chiSegna: Player, internal val pGoal: Double, internal val r: Double, internal val paratoSeNonGol: Boolean,
        internal val x: Float, internal val y: Float, internal val scena: List<Pair<Float, Float>>, internal val zona: String, internal val kind: String
    )
    var piazzatiGiocabili = false
    var piazzatoInAttesa: PiazzatoInAttesa? = null
        private set

    /** Scelta: vedi [PiazzatiGiocabili]; -1 = decide il computer (esito uguale a prima). */
    fun risolviPiazzato(scelta: Int) {
        val p = piazzatoInAttesa ?: return
        piazzatoInAttesa = null
        val pEff = (p.pGoal * PiazzatiGiocabili.fattore(p.angolo, scelta, p.r)).coerceAtMost(0.95)
        // Angolo: il cross va dove hai mirato
        val scena = if (scelta >= 0 && p.angolo && p.scena.size >= 3) p.scena.toMutableList().also {
            val band = p.scena.first().second
            val piano = PiazzatiPersonali.Piano(angolo = when (scelta % 3) { 0 -> PiazzatiPersonali.Angolo.PRIMO_PALO; 1 -> PiazzatiPersonali.Angolo.CENTRO; else -> PiazzatiPersonali.Angolo.SECONDO_PALO })
            it[it.size - 2] = PiazzatiPersonali.puntoCross(piano, true, p.casaTira, band)
        } else p.scena
        val parato = if (p.r < p.pGoal) PiazzatiGiocabili.parataDaCifre(p.r) else p.paratoSeNonGol
        esitoPiazzato(p.r < pEff, parato, p.casaTira, p.battitore, p.chiSegna, p.kind, p.zona + PiazzatiGiocabili.testoScelta(p.angolo, scelta), p.x, p.y, scena)
        fischioFinale()
    }

    private fun esitoPiazzato(gol: Boolean, parato: Boolean, homeAtt: Boolean, taker: Player, chiSegna: Player, kind: String, zona: String,
                              x: Float, y: Float, scena: List<Pair<Float, Float>>) {
        val team = if (homeAtt) home else away
        if (gol) {
            if (homeAtt) hg++ else ag++
            bump(chiSegna, 1.0)
            if (chiSegna !== taker) bump(taker, 0.4)   // assist del battitore
            events += MatchEvent(minute, EventType.GOAL, homeAtt,
                "Gol su $kind! ${chiSegna.name} (${team.shortName})$zona", x, y, chiSegna.id, if (chiSegna !== taker) taker.id else 0, scena)
        } else if (parato) {
            events += MatchEvent(minute, EventType.SAVE, homeAtt, "$kind di ${chiSegna.name}$zona, para il portiere", x, y, 0, 0, scena)
        } else {
            events += MatchEvent(minute, EventType.MISS, homeAtt, "$kind di ${chiSegna.name}$zona, fuori", x, y, 0, 0, scena)
        }
    }
    var rigoreInAttesa: RigoreInAttesa? = null
        private set

    /** Lato scelto: 0 sinistra, 1 centro, 2 destra; -1 = decide il computer per entrambi. */
    fun risolviRigore(lato: Int) {
        val r = rigoreInAttesa ?: return
        rigoreInAttesa = null
        fun latoCpu() = rngI.nextDouble().let { if (it < 0.42) 0 else if (it < 0.58) 1 else 2 }
        // Lavoro 96: il computer segue le abitudini (60 su 100); se decide il computer per te, i tuoi seguono l'analista
        val gk = AbitudiniRigori.portiere(if (r.casaTira) xiA else xiH)
        val tiro = when {
            !r.tuTiri -> AbitudiniRigori.scelta(AbitudiniRigori.latoTiro(r.tiratore), rngI.nextDouble())
            lato >= 0 -> lato
            else -> AbitudiniRigori.sceltaMia(gk?.let { AbitudiniRigori.tuffoLetto(it, analistaMio) }?.let(AbitudiniRigori::contrario),
                { rngI.nextDouble() }) { latoCpu() }
        }
        val tuffo = when {
            r.tuTiri -> gk?.let { AbitudiniRigori.scelta(AbitudiniRigori.latoTuffo(it), rngI.nextDouble()) } ?: latoCpu()
            lato >= 0 -> lato
            else -> AbitudiniRigori.sceltaMia(AbitudiniRigori.tiroLetto(r.tiratore, analistaMio), { rngI.nextDouble() }) { latoCpu() }
        }
        val team = if (r.casaTira) home else away
        // Fuori: un terzo degli errori del rigorista; stesso lato: parato 6 volte su 10 (al centro 8 su 10)
        val fuori = rngI.nextDouble() < (1 - r.pGoal) * 0.35
        val parato = !fuori && tiro == tuffo && rngI.nextDouble() < (if (tiro == 1) 0.8 else 0.6)
        val gx = if (r.casaTira) 0.99f else 0.01f
        val gy = when (tiro) { 0 -> 0.44f; 1 -> 0.5f; else -> 0.56f } + if (fuori) (if (tiro == 1) -0.09f else (tiro - 1) * 0.05f) else 0f
        val scena = listOf((if (r.casaTira) 0.88f else 0.12f) to 0.5f, gx to gy)
        val dove = " (tiro ${SerieRigori.nomeLato(tiro).lowercase()}, portiere ${SerieRigori.nomeLato(tuffo).lowercase()})"
        when {
            fuori -> events += MatchEvent(minute, EventType.MISS, r.casaTira, "Rigore di ${r.tiratore.name}${r.zona}, fuori", r.x, r.y, 0, 0, scena)
            parato -> events += MatchEvent(minute, EventType.SAVE, r.casaTira, "Rigore di ${r.tiratore.name}${r.zona}, para il portiere", r.x, r.y, 0, 0, scena)
            else -> {
                if (r.casaTira) hg++ else ag++
                bump(r.tiratore, 1.0)
                events += MatchEvent(minute, EventType.GOAL, r.casaTira,
                    "Gol su Rigore! ${r.tiratore.name} (${team.shortName})${r.zona}", r.x, r.y, r.tiratore.id, 0, scena)
            }
        }
        fischioFinale()
        if (lato >= 0) events += MatchEvent(minute, EventType.COMMENTO, r.casaTira, dove.trim().removePrefix("(").removeSuffix(")").replaceFirstChar { it.uppercase() }, 0.5f, 0.5f)
    }

    // ---- Infortunio dei tuoi (26/12, Marco: "mi ha fatto il cambio in automatico, non va bene"): decide il mister ----
    /** Un tuo giocatore è a terra: la partita aspetta la scelta di [risolviInfortunio]. */
    class InfortunioInAttesa(val casa: Boolean, val giocatore: Player, val referto: InfortunioLive.Referto)
    var infortunioInAttesa: InfortunioInAttesa? = null
        private set
    /** Acceso solo nella partita dal vivo con le schermate; spento, il cambio lo fa il vice come nelle simulazioni. */
    var infortuniAScelta = false
    private val referti = HashMap<Long, InfortunioLive.Referto>()
    private val acciaccatoDal = HashMap<Long, Int>()
    /** Referto di chi si è fatto male in questa partita (anche se è rimasto in campo). */
    fun referto(id: Long): InfortunioLive.Referto? = referti[id]
    fun cambiFiniti(casa: Boolean) = (if (casa) subsH else subsA) >= MatchEngine.MAX_SUBS

    /** [entra] = chi lo sostituisce; [tieni] = resta in campo; né l'uno né l'altro = esce e si gioca con uno in meno. */
    fun risolviInfortunio(entra: Player? = null, tieni: Boolean = false): Boolean {
        val a = infortunioInAttesa ?: return false
        val xi = if (a.casa) xiH else xiA; val bench = if (a.casa) benchH else benchA
        val p = xi.firstOrNull { it.id == a.giocatore.id }
        val t = if (a.casa) home else away
        if (entra != null && (cambiFiniti(a.casa) || bench.none { it.id == entra.id } || entra.id in usciti)) return false
        if (tieni && !a.referto.resta) return false
        infortunioInAttesa = null
        if (p == null) return true
        if (tieni) {
            acciaccatoDal[p.id] = minute
            energy[p.id] = (energyOf(p) * a.referto.gravita.energia).coerceAtLeast(0.40)
            events += MatchEvent(minute, EventType.COMMENTO, a.casa, "${p.name} stringe i denti e resta in campo (${a.referto.tipo.nome})", 0.5f, 0.5f, p.id)
            refresh()
        } else {
            acciaccatoDal.remove(p.id)?.let { da -> referti[p.id] = InfortunioLive.dopoAverGiocato(a.referto, minute - da) }
            events += MatchEvent(minute, EventType.INJURY, a.casa, "Infortunio per ${p.name} (${t.shortName}): ${a.referto.tipo.nome}", 0.5f, 0.5f, p.id)
            if (entra != null) doSub(a.casa, p, bench.first { it.id == entra.id })
            else { xi.remove(p); minOut[p.id] = minute; usciti += p.id; refresh() }
        }
        fischioFinale()
        return true
    }

    /** Nessuno sceglie (partita finita in automatico): entra il migliore del ruolo, se c'è un cambio. */
    private fun risolviDaSolo() {
        val a = infortunioInAttesa ?: return; val b = if (a.casa) benchH else benchA
        risolviInfortunio(if (cambiFiniti(a.casa)) null else b.filter { it.role == a.giocatore.role }.maxByOrNull { it.overall } ?: b.maxByOrNull { it.overall })
    }

    /** Chi gioca da infortunato può non farcela più: si torna dal mister. */
    private fun controllaAcciaccati() {
        for (id in acciaccatoDal.keys.toList()) {
            val casa = xiH.any { it.id == id }
            val p = (if (casa) xiH else xiA).firstOrNull { it.id == id }
            if (p == null) { val da = acciaccatoDal.remove(id) ?: continue; referti[id]?.let { r -> referti[id] = InfortunioLive.dopoAverGiocato(r, minute - da) }; continue }
            val r = referti[id] ?: continue
            if (infortunioInAttesa == null && rngI.nextDouble() < r.gravita.rischioMinuto) {
                val peggio = InfortunioLive.peggiora(r); referti[id] = peggio
                infortunioInAttesa = InfortunioInAttesa(casa, p, peggio)
                events += MatchEvent(minute, EventType.COMMENTO, casa, "$COLPO ${p.name} non ce la fa più: l'infortunio è peggiorato", 0.5f, 0.5f, p.id)
                if (!infortuniAScelta) risolviDaSolo()
            }
        }
    }

    /** Gioca un minuto. */
    fun step() {
        if (finished) return
        if (rigoreInAttesa != null || azioneInAttesa != null || parataInAttesa != null || piazzatoInAttesa != null || infortunioInAttesa != null) return   // si aspetta la tua scelta
        controllaGol()   // gol arrivati da rigori, piazzati e azioni giocate da te
        val prima = events.size
        // Recupero del primo tempo: si resta al 45' per i minuti di recupero
        val nuovoMinuto = !(minute == 45 && oltre45 < recuperoPrimo)
        if (nuovoMinuto) minute++ else oltre45++
        // Fatica minuto per minuto, per tutte le squadre: resistenza, forma, età, pressing, ritmo e stile
        // Il tempo cambia: avviso in telecronaca e nuovi effetti da subito
        meteo?.cambio?.takeIf { nuovoMinuto && it.minuto == minute }?.let { c ->
            events += MatchEvent(minute, EventType.COMMENTO, true, Meteo.testoCambio(c), 0.5f, 0.5f)
            refresh()
        }
        // Secondo tempo: si cambia campo e il vento si gira (solo se c'è vento: senza, nulla cambia)
        if (nuovoMinuto && minute == 46 && !vento(46).calmo) refresh()
        xiH.forEach { p -> energy[p.id] = (energyOf(p) - MatchEngine.faticaMinuto(p) * pressH.drain * ritmoH.consumo * fxH.drain * meteoH.fatica * IdeeStaff.fattoreFatica(home.id, p.age) * (urloAttivo(true)?.fatica ?: 1.0)).coerceAtLeast(0.40) }
        xiA.forEach { p -> energy[p.id] = (energyOf(p) - MatchEngine.faticaMinuto(p) * pressA.drain * ritmoA.consumo * fxA.drain * meteoA.fatica * IdeeStaff.fattoreFatica(away.id, p.age) * (urloAttivo(false)?.fatica ?: 1.0)).coerceAtLeast(0.40) }
        // Intervallo: un po' di recupero
        if (minute == 46) (xiH + xiA).forEach { p -> energy[p.id] = (energyOf(p) + 0.04 + Scala.piena(p.re) / 2500.0).coerceAtMost(1.0) }
        if (minute % 5 == 0) refresh()
        if (minute > 55) {
            if (minute in 56..85) {
                if (!manualHome && subsH < MatchEngine.MAX_SUBS && rng.nextDouble() < 0.15) autoSub(true, hg < ag)
                if (!manualAway && subsA < MatchEngine.MAX_SUBS && rng.nextDouble() < 0.15) autoSub(false, ag < hg)
            }
            refresh()
        }
        val nH = live(homeMent, baseH, hg, ag)
        val nA = live(awayMent, baseA, ag, hg)
        if (nH != mH && minute > 70) events += MatchEvent(minute, EventType.TACTIC, true,
            "${home.shortName} passa a mentalità ${nH.label.lowercase()}", 0.5f, 0.5f)
        if (nA != mA && minute > 70) events += MatchEvent(minute, EventType.TACTIC, false,
            "${away.shortName} passa a mentalità ${nA.label.lowercase()}", 0.5f, 0.5f)
        mH = nH; mA = nA
        if (rng.nextDouble() < MatchEngine.ATTACK_PER_MINUTE * meteoGol * (mH.tempo + mA.tempo) / 2) {
            val posH = effettoPosizioni(true); val posA = effettoPosizioni(false)
            val ph = h.mid * MatchEngine.HOME_BONUS * campo * pressH.poss * lineH.poss * ampH.poss * fxH.poss * posH.possesso * (urloAttivo(true)?.possesso ?: 1.0)
            val pNow = ph / (ph + a.mid * pressA.poss * lineA.poss * ampA.poss * fxA.poss * posA.possesso * (urloAttivo(false)?.possesso ?: 1.0))
            val homeAtt = rng.nextDouble() < pNow
            azione = if (homeAtt) 1 else 2
            val att = if (homeAtt) h else a
            val dfn = if (homeAtt) a else h
            val team = if (homeAtt) home else away
            val mAtt = if (homeAtt) mH else mA
            val mDef = if (homeAtt) mA else mH
            val lAtt = if (homeAtt) lineH else lineA
            val lDef = if (homeAtt) lineA else lineH
            val defPen = speedPenalty(lDef, if (homeAtt) xiH else xiA)
            val ampAtt = if (homeAtt) ampH else ampA
            val ampDef = if (homeAtt) ampA else ampH
            var ratio = att.atk * mAtt.atk * lAtt.atk * ampAtt.atk / (dfn.def * mDef.def * lDef.def * ampDef.def * defPen)
            val contro = if (homeAtt) contropiedeH else contropiedeA
            if (contro && (if (homeAtt) pNow else 1 - pNow) < 0.5) ratio *= 1.12
            ratio *= if (homeAtt) homeFasce.fattore(xiH) else awayFasce.fattore(xiA)
            // Posizioni per fase: le tue occasioni (attacco) e quelle che concedi (subito); nessun numero in più estratto
            ratio *= if (homeAtt) posH.attacco * posA.subito else posA.attacco * posH.subito
            // Urla dalla panchina (lavoro 12): occasioni create da chi attacca e concesse da chi difende
            urloAttivo(homeAtt)?.let { ratio *= it.attacco }
            urloAttivo(!homeAtt)?.let { ratio *= it.subito }
            // Gol subito da poco: chi attacca furioso o smarrito, chi difende scosso o concentrato
            ratio *= ReazioneGol.attacco(if (homeAtt) scossaH else scossaA, minute - (if (homeAtt) minutoSubitoH else minutoSubitoA)) *
                ReazioneGol.subito(if (homeAtt) scossaA else scossaH, minute - (if (homeAtt) minutoSubitoA else minutoSubitoH))
            ratio *= IdeeStaff.fattoreAzione(team.id, (if (homeAtt) away else home).id, !homeAtt, minute)   // idee dello staff
            // Trappola del fuorigioco: spesso ferma l'azione, ma se salta l'attaccante va in porta da solo
            val trappola = (if (homeAtt) trapA else trapH) && lDef == DefLine.ALTA
            val rT = rng.nextDouble()
            if (trappola && rT < 0.16) {
                if (homeAtt) fuorigiocoH++ else fuorigiocoA++
                val (x, y) = pos(homeAtt)
                events += MatchEvent(minute, EventType.OFFSIDE, homeAtt, "Fuorigioco (${team.shortName}): la trappola funziona", x, y)
                ratio = 0.0
            } else if (trappola && rT < 0.21) ratio *= 1.8
            if (ratio > 0.0 && rng.nextDouble() < (0.45 * ratio).coerceIn(0.2, 0.7)) {
                if (homeAtt) hs++ else asht++
                val pesoBase: (Player) -> Double = (if (homeAtt) homePiano else awayPiano)?.let { pn -> { p: Player -> pn.pesoTiro(p) } } ?: { 1.0 }
                val sh = MatchEngine.shooter(att.players, rng, if (pesoTiroExtra.isEmpty()) pesoBase else { p: Player -> pesoBase(p) * (pesoTiroExtra[p.id] ?: 1.0) })
                val who = sh?.name ?: "Attaccante"
                val (x, y) = pos(homeAtt)
                val pGoal = (Taratura.GOL_TIRO * (att.atk / dfn.gk).pow(1.5) *
                    (if (homeAtt) MatchEngine.HOME_FINISH else 1.0)).coerceIn(Taratura.GOL_TIRO_MIN, Taratura.GOL_TIRO_MAX) *
                    // Cinico: nel finale con il risultato in bilico finalizza meglio (vedi Tratti.fattoreFinale)
                    (sh?.let { Tratti.fattoreFinale(it, minute, if (homeAtt) hg else ag, if (homeAtt) ag else hg) } ?: 1.0) *
                    (sh?.let { fattoreGol(it.id) } ?: 1.0)   // parola al giocatore (lavoro 12)
                if (immersivo && azioniGiocabili && rigoriMiei != null) {
                    // Azione giocabile (lavori 9 e 10): la partita si ferma e l'occasione la giochi tu
                    azioneInAttesa = AzioneInAttesa(homeAtt, sh, pGoal, x, y, homeAtt == rigoriMiei, if (homeAtt) xiH else xiA, if (homeAtt) xiA else xiH)
                } else {
                val r = rng.nextDouble()
                if (immersivo && parateGiocabili && rigoriMiei != null && homeAtt != rigoriMiei && r < pGoal + (1 - pGoal) * Taratura.PARATE)
                    // Parata giocabile (miglioria 14): tiro in porta degli avversari, scegli tu il tuffo
                    parataInAttesa = ParataInAttesa(homeAtt, sh, ((r * 1_000_003).toLong() % 3).toInt(), pGoal, r, x, y, att.players)   // lato dalle cifre di r: nessun numero in più estratto
                else if (immersivo && r < pGoal && rngI.nextInt(Conclusioni.RARO) == 0) {   // portiere fuori dai pali: gol da lontanissimo
                    val (lx, ly) = Conclusioni.inCampo(Conclusioni.daCentrocampo(rngI.nextFloat(), rngI.nextFloat()), homeAtt)
                    esitoTiro(r, pGoal, homeAtt, sh, att.players, lx, ly)
                }
                else esitoTiro(r, pGoal, homeAtt, sh, att.players, x, y)
                }
            }
        }
        contaMinuto()
        // Calci piazzati: rigore raro e in area, punizione più frequente dal limite
        if (rng.nextDouble() < MatchEngine.PENALTY_PER_MINUTE) setPiece(penalty = true)
        else if (rng.nextDouble() < MatchEngine.SHOT_FREEKICK_PER_MINUTE) setPiece(penalty = false)
        if (rng.nextDouble() < (if (immersivo) Taratura.GIALLI_MINUTO * (0.7 + 0.3 * arbitro.severita) else Taratura.GIALLI_MINUTO)) {
            val side = rng.nextBoolean()
            val ps = (if (side) xiH else xiA).filter { it.role != "P" }
            val evita = IdeeStaff.cartellinoEvitato((if (side) home else away).id)
            if (ps.isNotEmpty() && (evita <= 0.0 || rng.nextDouble() >= evita)) {
                val primo = MatchEngine.aggressive(ps, rng)
                // Chi è già ammonito sta più attento: spesso il fallo lo fa un compagno (lavoro 14, meno rossi)
                val p = if ((gialli[primo.id] ?: 0) >= 1 && (rng.nextDouble() < Taratura.AMMONITO_PRUDENTE || primo.id in calmi))
                    ps.filter { (gialli[it.id] ?: 0) == 0 }.randomOrNull(rng) ?: primo else primo
                val t = if (side) home else away
                bump(p, -0.5)
                val n = (gialli[p.id] ?: 0) + 1
                gialli[p.id] = n
                events += MatchEvent(minute, EventType.YELLOW, side, "Ammonito ${p.name} (${t.shortName})", 0.5f, 0.5f, p.id)
                if (n >= 2) espelli(side, p, "doppia ammonizione")
            }
        }
        // Rosso diretto e infortuni in partita: rari
        if (rng.nextDouble() < Taratura.ROSSO_DIRETTO_MINUTO) {
            val side = rng.nextBoolean()
            val ps = (if (side) xiH else xiA).filter { it.role != "P" }
            if (ps.isNotEmpty()) {
                val p = MatchEngine.aggressive(ps, rng)
                if (immersivo && rngI.nextDouble() < (3 - arbitro.capacita) * 0.12) {   // rosso sbagliato
                    if (varAttivo && rngI.nextDouble() < 0.8) events += MatchEvent(minute, EventType.VAR, side,
                        "VAR: rosso cancellato per ${p.name}, l'intervento era regolare", 0.5f, 0.5f, p.id)
                    else espelli(side, p, "decisione contestata")
                } else espelli(side, p, "gioco violento")
            }
        }
        // Rigore dubbio: più frequente con un arbitro scarso; il VAR a volte lo concede dopo la revisione
        if (immersivo && rngI.nextDouble() < 0.0008 * (1.0 + (3 - arbitro.capacita) * 0.4)) {
            val casa = rngI.nextBoolean()
            val sq = if (casa) home.shortName else away.shortName
            events += MatchEvent(minute, if (varAttivo) EventType.VAR else EventType.COMMENTO, casa,
                if (varAttivo) "VAR: tocco di mano in area, rigore per $sq!" else "Rigore concesso a $sq per un contatto dubbio", 0.5f, 0.5f)
            setPiece(penalty = true, forzaCasa = casa)
        }
        if (rng.nextDouble() < 0.0006 * meteoH.infortuni) infortunio(rng.nextBoolean())
        // Colpo leggero (solo partita dal vivo, flusso separato): resta a terra qualche secondo, poi riprende zoppicando
        if (immersivo && rngI.nextDouble() < 0.004) colpo(rngI.nextBoolean())
        if (acciaccatoDal.isNotEmpty()) controllaAcciaccati()
        if (minute == 45 && nuovoMinuto && immersivo) {
            // VAR, infortuni e colpi del primo tempo fanno recuperare il tempo perso
            val var1 = events.count { it.type == EventType.VAR && it.minute <= 45 }
            val inf1 = events.count { (it.type == EventType.INJURY || (it.type == EventType.COMMENTO && it.text.startsWith(COLPO))) && it.minute <= 45 }
            recuperoPrimo = (var1 + inf1 / 2 + rngI.nextInt(0, 2)).coerceIn(0, 4)
            if (recuperoPrimo > 0) events += MatchEvent(45, EventType.COMMENTO, true,
                "Recupero primo tempo: $recuperoPrimo ${if (recuperoPrimo == 1) "minuto" else "minuti"}", 0.5f, 0.5f)
        }
        if (minute == 45 && !intervallo && oltre45 >= recuperoPrimo) {
            intervallo = true
            events += MatchEvent(45, EventType.HALFTIME, true, "Fine primo tempo", 0.5f, 0.5f)
        }
        if (minute == 90 && immersivo && fine == 90) {
            // Recupero: cambi, infortuni e controlli VAR fanno allungare la partita
            val rec = (1 + (subsH + subsA) / 3 + infortunati.size + events.count { it.type == EventType.VAR } / 2 + rngI.nextInt(0, 2)).coerceIn(1, 7)
            fine = 90 + rec
            events += MatchEvent(90, EventType.COMMENTO, true, "Recupero: $rec ${if (rec == 1) "minuto" else "minuti"}", 0.5f, 0.5f)
        }
        if (minute == fine) fischioFinale()
        controllaGol()
        if (immersivo) { statisticheMinuto(); registraCalore(); telecronaca(prima) }
    }

    private var azione = 0   // 0 nessuna azione nel minuto, 1 casa, 2 ospiti

    /** Falli (aggressività e pressing), angoli e fuorigioco delle azioni: solo conteggi, dal flusso [rngS]. */
    private fun contaMinuto() {
        fun aggr(xi: List<Player>) = if (xi.isEmpty()) 0.0 else xi.map { Scala.piena(it.ag) }.average() / 99.0
        val fH = Taratura.FALLI_MINUTO * (0.75 + 0.5 * aggr(xiH)) * pressH.drain
        val fA = Taratura.FALLI_MINUTO * (0.75 + 0.5 * aggr(xiA)) * pressA.drain
        if (rngS.nextDouble() < fH) extraH.falli++
        if (rngS.nextDouble() < fA) extraA.falli++
        if (azione != 0) {
            val e = if (azione == 1) extraH else extraA
            if (rngS.nextDouble() < Taratura.ANGOLI_AZIONE) e.angoli++
            if (rngS.nextDouble() < Taratura.FUORIGIOCO_AZIONE) e.fuorigioco++
        }
        azione = 0
    }

    /** Mappa di calore: per ogni giocatore, i minuti passati in ciascuna zona (8 colonne x 5 righe, casa verso destra). */
    val calore = HashMap<Long, IntArray>()

    private fun registraCalore() {
        val ev = events.lastOrNull { it.percorso.isNotEmpty() && minute - it.minute <= 2 }
        val bx = ev?.x ?: 0.5f; val by = ev?.y ?: 0.5f
        fun reg(xi: List<Player>, f: Formation, casa: Boolean) {
            val ordine = Lineup.perPosti(xi, f)
            val coords = f.coords()
            val segno = if (casa) 1f else -1f
            ordine.forEachIndexed { i, p ->
                val (fx, fy) = coords.getOrNull(i) ?: return@forEachIndexed
                val base = if (casa) fx else 1f - fx
                var x = base + (bx - 0.5f) * 0.2f
                if (ev != null && i > 0) x += if (ev.home == casa) segno * (0.04f + 0.35f * base) else -segno * 0.15f * base
                val y = fy + (by - fy) * 0.12f
                val cella = (x.coerceIn(0f, 0.999f) * 8).toInt() + (y.coerceIn(0f, 0.999f) * 5).toInt() * 8
                calore.getOrPut(p.id) { IntArray(40) }[cella]++
            }
        }
        reg(xiH, homeF, true); reg(xiA, awayF, false)
    }

    private fun forzaDuello(xi: List<Player>): Double =
        if (xi.isEmpty()) 1.0 else xi.map { Scala.piena(it.ag) + Scala.piena(it.re) }.average() * xi.map { energyOf(it) }.average()

    /** Passaggi, duelli e chilometri del minuto: dipendono da possesso, qualità, aggressività, resistenza e fatica. */
    private fun statisticheMinuto() {
        fun corsa(e: StatExtra, xi: List<Player>, r: Ritmo) {
            e.km += xi.sumOf { (0.088 + 0.04 * Scala.piena(it.re) / 99.0) * Math.sqrt(energyOf(it)) * Math.sqrt(r.consumo) }
        }
        fun passaggi(e: StatExtra, xi: List<Player>, quota: Double) {
            if (xi.isEmpty()) return
            val acc = (Taratura.PASSAGGI_BASE + Taratura.PASSAGGI_PA * xi.map { Scala.piena(it.pa) }.average() / 99.0).coerceIn(0.6, 0.93)
            val n = (quota * Taratura.PASSAGGI_MINUTO + rngI.nextInt(0, 3)).roundToInt()
            repeat(n) { e.passaggi++; if (rngI.nextDouble() < acc) e.passaggiRiusciti++ }
        }
        corsa(extraH, xiH, ritmoH); corsa(extraA, xiA, ritmoA)
        passaggi(extraH, xiH, pHome); passaggi(extraA, xiA, 1.0 - pHome)
        val fh = forzaDuello(xiH); val fa = forzaDuello(xiA)
        repeat(1 + rngI.nextInt(0, 2)) {
            extraH.duelli++; extraA.duelli++
            if (rngI.nextDouble() < fh / (fh + fa)) extraH.duelliVinti++ else extraA.duelliVinti++
        }
    }

    /** Coppia di telecronisti estratta a caso per questa partita. */
    val telecronisti: Coppia = Coppia.sorteggia(kotlin.random.Random.Default)
    private var presentati = false
    /** Ex della tua squadra fra gli avversari (engine/ExInCampo): solo parole, nessun effetto sul gioco. */
    var ex: List<ExInCampo.Ex> = emptyList()

    /** Un commento a caldo sull'ultimo episodio, oppure ogni cinque minuti un commento di fondo con un indizio. */
    private fun telecronaca(primaDi: Int) {
        if (!presentati) { presentati = true; events += MatchEvent(minute, EventType.COMMENTO, vistaCasa, telecronisti.presentazione(), 0.5f, 0.5f)
            val loro = (if (vistaCasa) xiA else xiH).map { it.id }.toSet()
            ex.firstOrNull { it.id in loro }?.let { e -> events += MatchEvent(minute, EventType.COMMENTO, vistaCasa, "${telecronisti.prima.nome}: ${ExInCampo.benvenuto(e, rngI)}", 0.5f, 0.5f) } }
        val nuovi = events.subList(primaDi, events.size)
        // 09/12: anche cartellini, VAR, infortuni e cambi hanno la loro frase (prima il riquadro restava con frasi vecchie e scollegate)
        val episodio = nuovi.lastOrNull { it.type in setOf(EventType.GOAL, EventType.SAVE, EventType.MISS, EventType.OFFSIDE, EventType.RED,
            EventType.YELLOW, EventType.VAR, EventType.INJURY, EventType.SUB) }
        if (episodio != null) {
            val nome = (xiH + xiA + benchH + benchA).firstOrNull { it.id == episodio.playerId && it.id != 0L }?.name?.trim()?.split(" ")?.lastOrNull()
            val sq = if (episodio.home) home.name else away.name
            if (episodio.type == EventType.GOAL && episodio.home != vistaCasa) ex.firstOrNull { it.id == episodio.playerId }?.let { e ->
                events += MatchEvent(minute, EventType.COMMENTO, vistaCasa, "${telecronisti.prima.nome}: ${ExInCampo.gol(e, rngI)}", 0.5f, 0.5f)
                return
            }
            val classiche = if (rngI.nextBoolean()) Telecronaca.reazione(episodio, nome, telecronisti, rngI) else emptyList()
            val righe = classiche.ifEmpty {
                listOfNotNull(CronacaViva.reazione(episodio, nome ?: sq, sq, rngI)?.let { "${telecronisti.prima.nome}: $it" })
            }
            righe.forEach { t -> events += MatchEvent(minute, EventType.COMMENTO, vistaCasa, t, 0.5f, 0.5f) }
            return
        }
        // Gioco in corso: quasi ogni minuto una frase su chi ha la palla e cosa fa (dove non c'è il commento di fondo)
        if (minute % 5 != 2 && rngI.nextInt(100) < 70) {
            val casa = rngI.nextInt(100) < possessoCasa
            val xi = (if (casa) xiH else xiA).filter { it.role != "P" }
            if (xi.size >= 2) {
                val g = xi[rngI.nextInt(xi.size)]
                val c = xi.filter { it.id != g.id }.let { it[rngI.nextInt(it.size)] }
                fun cognome(p: Player) = p.name.trim().split(" ").last()
                val t = CronacaViva.azione(if (casa) home.name else away.name, cognome(g), cognome(c), minute,
                    if (casa) possessoCasa else 100 - possessoCasa, rngI)
                events += MatchEvent(minute, EventType.COMMENTO, vistaCasa, "${telecronisti.prima.nome}: $t", 0.5f, 0.5f)
                return
            }
        }
        val testo = if (episodio != null) null
        else if (minute % 5 == 2 && minute < 90) {
            val mio = if (vistaCasa) xiH else xiA
            val loro = if (vistaCasa) xiA else xiH
            fun en(l: List<Player>) = if (l.isEmpty()) 1.0 else l.map { energyOf(it) }.average()
            Telecronaca.commento(Telecronaca.Quadro(
                minute, if (vistaCasa) hg else ag, if (vistaCasa) ag else hg,
                if (vistaCasa) possessoCasa else 100 - possessoCasa,
                if (vistaCasa) hs else asht, if (vistaCasa) asht else hs,
                en(mio), en(loro), mio.size < 11, loro.size < 11, arbitro,
                if (vistaCasa) mH else mA, MatchEngine.MAX_SUBS - (if (vistaCasa) subsH else subsA)), rngI, telecronisti)
        } else null
        if (testo != null) events += MatchEvent(minute, EventType.COMMENTO, vistaCasa, testo, 0.5f, 0.5f)
    }

    /** Rigore, punizione o calcio d'angolo per una squadra a caso: tira il primo della lista in campo, altrimenti il capitano. */
    private fun setPiece(penalty: Boolean, forzaCasa: Boolean? = null) {
        val homeAtt = forzaCasa ?: rng.nextBoolean()
        val inCampo = (if (homeAtt) xiH else xiA)
        val tiri = if (homeAtt) homeTiri else awayTiri
        val angolo = !penalty && rng.nextDouble() < ANGOLO_QUOTA
        val lista = when { penalty -> tiri.rigori; angolo -> tiri.angoli; else -> tiri.punizioni }
        val taker = tiri.tiratore(lista, inCampo.filter { it.role != "P" }) ?: return
        val team = if (homeAtt) home else away
        val (x, y) = if (penalty) Pair(if (homeAtt) 0.9f else 0.1f, 0.5f) else if (angolo || ((if (homeAtt) homePiazzati else awayPiazzati)?.punizione ?: PiazzatiPersonali.Punizione.DIRETTA) != PiazzatiPersonali.Punizione.DIRETTA) pos(homeAtt)
            else { val a = rng.nextFloat(); val b = rng.nextFloat(); Conclusioni.inCampo(Conclusioni.punizione(a, b), homeAtt) }
        val kind = when { penalty -> "Rigore"; angolo -> "Calcio d'angolo"; else -> "Punizione" }
        if (homeAtt) hs++ else asht++
        val schema = if (homeAtt) homeSchema else awaySchema
        // Schema personale (miglioria 7): uomo di riferimento, fattore di adattamento, punto del cross nella scena
        val piano = if (penalty) null else if (homeAtt) homePiazzati else awayPiazzati
        val rif = piano?.let { PiazzatiPersonali.riferimento(it, inCampo, taker) }
        val chiSegna = piano?.let { PiazzatiPersonali.marcatore(it, angolo, taker, rif) } ?: taker
        val scena = scenaPiazzato(homeAtt, penalty, angolo, x to y, piano)
        val zona = if (immersivo) zonaTiro() else ""
        val pGoal = when {
            penalty -> Tratti.rigore(RIGORE_BASE + RIGORE_RI * Scala.piena(taker.ri) / 99.0, taker)   // il Cinico sbaglia meno
            // punizioni e angoli: stessa probabilità, così la taratura non cambia (lo schema scelto la sposta)
            else -> (0.04 + 0.08 * Scala.piena(taker.ti) / 99.0) * (if (angolo) schema.angoli else schema.punizioni) *
                (piano?.let { PiazzatiPersonali.fattore(it, angolo, taker, rif) } ?: 1.0)
        } * IdeeStaff.fattorePiazzato(team.id, (if (homeAtt) away else home).id, penalty, angolo)   // idee dello staff
        if (penalty && immersivo && rigoriMiei != null) {
            val tuTiri = homeAtt == rigoriMiei
            val aiuto = if (tuTiri) AbitudiniRigori.aiutoTuffo(AbitudiniRigori.portiere(if (homeAtt) xiA else xiH), analistaMio)
                else AbitudiniRigori.aiutoTiro(taker, analistaMio)
            rigoreInAttesa = RigoreInAttesa(homeAtt, taker, tuTiri, pGoal, x, y, zona, aiuto)
            return
        }
        // Stessi numeri di sempre, estratti subito: con la scelta in sospeso la sequenza del motore non cambia
        val r = rng.nextDouble()
        val parato = r >= pGoal && rng.nextBoolean()
        // Piazzati giocabili (Marco 09/12): punizioni dirette e angoli della tua squadra si fermano per mirare
        val diretta = angolo || piano == null || piano.punizione == PiazzatiPersonali.Punizione.DIRETTA
        if (!penalty && diretta && immersivo && piazzatiGiocabili && rigoriMiei == homeAtt) {
            piazzatoInAttesa = PiazzatoInAttesa(homeAtt, taker, angolo, PiazzatiGiocabili.indizio(angolo, r),
                chiSegna, pGoal, r, parato, x, y, scena, zona, kind)
            return
        }
        esitoPiazzato(r < pGoal, parato, homeAtt, taker, chiSegna, kind, zona, x, y, scena)
    }

    /**
     * Rigoristi per una serie di rigori dopo la partita: prima quelli della lista dei tiri in campo, poi gli altri
     * per rigori (ri), il portiere per ultimo. Confronto per riferimento (nei test gli id sono 0).
     */
    fun rigoristi(homeSide: Boolean): List<Player> {
        val xi = if (homeSide) xiH else xiA
        val lista = (if (homeSide) homeTiri else awayTiri).rigori
            .mapNotNull { id -> xi.firstOrNull { it.id == id && id != 0L } }
            .fold(emptyList<Player>()) { acc, p -> if (acc.any { it === p }) acc else acc + p }
        val altri = xi.filter { p -> lista.none { it === p } }
            .sortedWith(compareBy<Player> { it.role == "P" }.thenByDescending { it.ri })
        return lista + altri
    }

    /** Zona di porta scelta dal battitore (solo nella partita raccontata). */
    private fun zonaTiro(): String = when (rngI.nextInt(5)) {
        0 -> " all'incrocio"; 1 -> " sul palo lungo"; 2 -> " sul primo palo"; 3 -> " rasoterra"; else -> " centrale"
    }

    /** Scena del piazzato: dove parte il battitore e dove arriva la palla. */
    private fun scenaPiazzato(homeAtt: Boolean, penalty: Boolean, angolo: Boolean, fine: Pair<Float, Float>,
                              piano: PiazzatiPersonali.Piano? = null): List<Pair<Float, Float>> {
        if (!immersivo) return emptyList()
        val gx = if (homeAtt) 0.99f else 0.01f
        if (piano != null && angolo) {
            val band = if (rngI.nextBoolean()) 0.02f else 0.98f
            val c = PiazzatiPersonali.puntoCross(piano, true, homeAtt, band)
            return if (piano.angolo == PiazzatiPersonali.Angolo.CORTO)
                listOf(gx to band, c, (if (homeAtt) 0.9f else 0.1f) to 0.5f, fine)   // corto, poi cross al centro
            else listOf(gx to band, c, fine)
        }
        if (piano != null && !penalty && piano.punizione != PiazzatiPersonali.Punizione.DIRETTA) {
            // tocco corto e tiro: si batte dal limite, mai da metà campo (25/12)
            val lontano = (if (homeAtt) 1f - fine.first else fine.first) + 0.18f
            val d = if (piano.punizione == PiazzatiPersonali.Punizione.CROSS) lontano else lontano.coerceAtMost(Conclusioni.MASSIMA)
            val spot = Conclusioni.inCampo(d to (0.2f + rngI.nextFloat() * 0.6f), homeAtt)
            return if (piano.punizione == PiazzatiPersonali.Punizione.CROSS) listOf(spot, PiazzatiPersonali.puntoCross(piano, false, homeAtt, 0.5f), fine)
            else listOf(spot, spot.first to (spot.second + if (spot.second < 0.5f) 0.05f else -0.05f), fine)
        }
        return when {
            penalty -> listOf((if (homeAtt) 0.88f else 0.12f) to 0.5f, gx to (0.42f + rngI.nextFloat() * 0.16f))
            angolo -> {
                val alto = rngI.nextBoolean()
                listOf(gx to (if (alto) 0.02f else 0.98f), (if (homeAtt) 0.9f else 0.1f) to (0.35f + rngI.nextFloat() * 0.3f), fine)
            }
            else -> listOf(fine, gx to 0.5f)   // si tira da dov'è il fallo (25/12: prima 19 metri più indietro, anche da metà campo)
        }
    }

    /** Chi fa l'assist a un gol: nel 70% dei casi qualcuno dei compagni, soprattutto centrocampisti con buon passaggio. */
    private fun assistman(xi: List<Player>, scorer: Player?): Player? {
        if (rng.nextDouble() > 0.7) return null
        val c = xi.filter { it.id != scorer?.id && it.role != "P" }
        if (c.isEmpty()) return null
        val w = c.map { (it.pa + it.qu + 2 * Scala.PUNTI) / 2.0 * (if (it.role == "C") 1.6 else if (it.role == "A") 1.2 else 0.6) }
        var r = rng.nextDouble() * w.sum()
        for (i in c.indices) { r -= w[i]; if (r <= 0) return c[i] }
        return c.last()
    }

    /** Espulsione: la squadra resta in dieci, senza sostituto. */
    private fun espelli(homeSide: Boolean, p: Player, motivo: String) {
        val xi = if (homeSide) xiH else xiA
        if (!xi.remove(p)) return
        espulsi += p.id
        bump(p, -1.5)
        val t = if (homeSide) home else away
        events += MatchEvent(minute, EventType.RED, homeSide, "Espulso ${p.name} (${t.shortName}): $motivo", 0.5f, 0.5f, p.id)
        refresh()
    }

    /** Colpo leggero: nessun effetto sul gioco, solo la scena in campo (giocatore a terra, poi zoppica). */
    private fun colpo(homeSide: Boolean) {
        val p = (if (homeSide) xiH else xiA).filter { it.role != "P" }.randomOrNull(rngI) ?: return
        val t = if (homeSide) home else away
        events += MatchEvent(minute, EventType.COMMENTO, homeSide, "$COLPO ${p.name} (${t.shortName}) resta a terra dopo un contrasto, poi si rialza", 0.5f, 0.5f, p.id)
    }

    /** Infortunio in campo: esce subito, entra il miglior panchinaro dello stesso ruolo se ci sono cambi. */
    private fun infortunio(homeSide: Boolean) {
        val xi = if (homeSide) xiH else xiA
        val ps = xi.filter { it.role != "P" }
        if (ps.isEmpty()) return
        val p = Fisio.sceltaPesata(ps, rng) { Infortuni.pesoScelta(it) }
        infortunati += p.id
        val t = if (homeSide) home else away
        if (infortuniAScelta && (if (homeSide) manualHome else manualAway)) {
            if (infortunioInAttesa != null || p.id in referti) return      // già a terra, o gioca già da infortunato: ci pensa controllaAcciaccati
            val r = InfortunioLive.referto(Infortuni.inPartita(p, rngI)); referti[p.id] = r
            infortunioInAttesa = InfortunioInAttesa(homeSide, p, r)
            events += MatchEvent(minute, EventType.COMMENTO, homeSide, "$COLPO ${p.name} (${t.shortName}) resta a terra: entrano i medici", 0.5f, 0.5f, p.id)
            return
        }
        events += MatchEvent(minute, EventType.INJURY, homeSide, "Infortunio per ${p.name} (${t.shortName})", 0.5f, 0.5f, p.id)
        val bench = if (homeSide) benchH else benchA
        val sub = bench.filter { it.role == p.role }.maxByOrNull { it.overall } ?: bench.maxByOrNull { it.overall }
        if ((if (homeSide) subsH else subsA) < MatchEngine.MAX_SUBS && sub != null) doSub(homeSide, p, sub)
        else { xi.remove(p); refresh() }
    }

    /** Pagelle finali: 3 minimo, 10 massimo, con un decimale. */
    private fun finalRatings(): Map<Long, Double> =
        pRatings.mapValues { (_, v) -> (v.coerceIn(3.0, 10.0) * 10).roundToInt() / 10.0 }

    /**
     * Cronaca a testo: nessuno può rispondere, quindi rigori, azioni, parate, piazzati e infortuni si decidono da soli.
     * Prima un tuo rigore restava in attesa per sempre e "Salta al risultato" bloccava l'app (segnalazione di Marco, 27/12).
     */
    fun senzaScelte() {
        infortuniAScelta = false; risolviDaSolo()
        rigoriMiei = null; risolviRigore(-1)
        azioniGiocabili = false; risolviAzione(-1)
        parateGiocabili = false; risolviParata(-1)
        piazzatiGiocabili = false; risolviPiazzato(-1)
    }

    /** Gioca fino alla fine; i cambi rimasti li fa l'allenatore. */
    fun runToEnd() {
        risolviDaSolo()
        manualHome = false; manualAway = false; infortuniAScelta = false
        rigoriMiei = null; risolviRigore(-1)   // nessuno sceglie: rigori automatici
        azioniGiocabili = false; risolviAzione(-1)
        parateGiocabili = false; risolviParata(-1)
        piazzatiGiocabili = false; risolviPiazzato(-1)
        while (!finished) step()
    }

    fun report() = MatchReport(home, away, hg, ag, hs, asht, (pHome * 100).toInt(), events.toList(), homeF, awayF,
        playedH.toSet(), playedA.toSet(), xiH.toList(), xiA.toList(),
        rated.values.toList(), finalRatings(), infortunati.toSet(), espulsi.toSet(),
        if (immersivo) extraH else null, if (immersivo) extraA else null,
        conteggi(true), conteggi(false),
        referti.mapValues { (id, r) -> acciaccatoDal[id]?.let { da -> InfortunioLive.dopoAverGiocato(r, minute - da) } ?: r })

    private fun conteggi(casa: Boolean): Conteggi {
        val ev = events.filter { it.home == casa }
        val e = if (casa) extraH else extraA
        return Conteggi(
            tiri = if (casa) hs else asht,
            inPorta = ev.count { it.type == EventType.GOAL || it.type == EventType.SAVE },
            falli = e.falli + ev.count { it.type == EventType.YELLOW || it.type == EventType.RED },
            angoli = e.angoli + ev.count { it.text.contains("Calcio d'angolo") && it.type in setOf(EventType.GOAL, EventType.SAVE, EventType.MISS) },
            fuorigioco = e.fuorigioco + (if (casa) fuorigiocoH else fuorigiocoA),
            gialli = ev.count { it.type == EventType.YELLOW },
            rossi = ev.count { it.type == EventType.RED },
            rigori = ev.count { it.text.contains("Rigore") && it.type in setOf(EventType.GOAL, EventType.SAVE, EventType.MISS) })
    }
}
