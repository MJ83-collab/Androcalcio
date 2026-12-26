package it.androcalcio.ui

import it.androcalcio.ui.components.PcAction
import it.androcalcio.ui.components.PcChip

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.collectAsState
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import it.androcalcio.ui.components.PaperPanel
import it.androcalcio.ui.components.PaperRow
import androidx.compose.animation.core.animateFloatAsState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import it.androcalcio.ui.components.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import it.androcalcio.AndrocalcioViewModel
import it.androcalcio.data.Player
import it.androcalcio.engine.EventType
import it.androcalcio.engine.MatchEngine
import it.androcalcio.engine.TacticalRoles
import it.androcalcio.ui.components.Crest
import it.androcalcio.ui.components.GlassCard
import it.androcalcio.ui.theme.AC

/** Partita a tutto schermo: letto anche da AndrocalcioApp per nascondere la barra in alto. */
object SchermoPartita { var intero by androidx.compose.runtime.mutableStateOf(false) }

/** Pannello della partita dal vivo aperto dalla barra in basso. */
private enum class LivePanel { NESSUNO, TATTICA, STAT, ASSISTENTE, VOTI }

/** Partita dal vivo: tabellone in alto, campo grande al centro con telecronaca e vice, fascia comandi in basso. */
@Composable
fun LiveMatchScreen(info: AndrocalcioViewModel.LiveInfo, vm: AndrocalcioViewModel, onProssima: () -> Unit = {}) {
    val m = info.m
    @Suppress("UNUSED_VARIABLE") val t = info.tick   // ricomposizione a ogni minuto
    val tutti = m.events.toList()
    // Telecronaca e cronaca restano sincronizzate con il campo: il testo di un'azione compare quando la palla ha finito il tragitto
    var mostrati by remember { mutableStateOf(tutti.size) }
    val cronacaLive = remember { androidx.compose.runtime.mutableStateListOf<String>() }
    val events = tutti.take(mostrati.coerceAtMost(tutti.size))
    val ignorati = setOf(EventType.YELLOW, EventType.SUB, EventType.TACTIC, EventType.RED, EventType.INJURY,
        EventType.COMMENTO, EventType.VAR)
    val last = events.lastOrNull { it.type !in ignorati }
    val lastGoal = events.lastOrNull { it.type == EventType.GOAL }
    // Meteo del minuto in corso: può cambiare a partita iniziata
    val cond = info.condizioni
    val (tempoOra, pratoOra) = cond?.let { c -> it.androcalcio.engine.Meteo.alMinuto(c, m.minute) } ?: (info.tempo to info.prato)
    val lento = tempoOra == it.androcalcio.engine.Meteo.Tempo.PIOGGIA || tempoOra == it.androcalcio.engine.Meteo.Tempo.NEVE ||
        pratoOra == it.androcalcio.engine.Meteo.Campo.PESANTE || pratoOra == it.androcalcio.engine.Meteo.Campo.PESSIMO
    // Velocità dell'animazione legata alla velocità scelta (Marco 07/12): ×½ metà, ×2 doppio, ×4 quadruplo; ×20 senza animazioni
    // Vento del minuto (fisica, passo 2): nella scena casa attacca a destra; si gira nel secondo tempo
    val ventoOra = m.vento()
    val ritmoAnim = when (info.speed) { 0 -> 0.5f; 1 -> 1f; 2 -> 2f; 4 -> 4f; else -> 1f }
    // Le istruzioni del mister in campo (24/12): si rifanno a ogni minuto e a ogni comando
    val tattiche = remember(m, m.minute, info.tick) { m.interpretazione(true) to m.interpretazione(false) }
    val palla = rememberPalla(tutti, m.minute, m.possessoCasa, info.speed >= 20, m.homeF, m.awayF, if (lento) 1.25f else 1f,
        terreno = it.androcalcio.engine.PallaFisica.terreno(tempoOra, pratoOra), vento = ventoOra, arbitro = m.arbitro, inPausa = info.paused || StilePartita.prepara,
        scalaTempo = ritmoAnim, onAzione = { vm.azioneInCorso = it }, tattiche = tattiche)
    val pallaCorrente = androidx.compose.runtime.rememberUpdatedState(palla)
    androidx.compose.runtime.LaunchedEffect(tutti.size) {
        if (tutti.size < mostrati) mostrati = tutti.size
        if (tutti.size > mostrati) {
            val nuovi = tutti.subList(mostrati, tutti.size)
            if (info.speed < 4 && nuovi.any { it.percorso.isNotEmpty() }) {
                // il tempo passato in pausa non conta: prima, dopo 7 secondi di pausa, il gol si leggeva in anticipo (26/12)
                if (PausaVera.finche(900) { pallaCorrente.value.inVolo }) PausaVera.finche(7000) { !pallaCorrente.value.inVolo }
                kotlinx.coroutines.delay(200)
            }
            mostrati = tutti.size
            cronacaLive.clear()   // lavoro 110: arrivato l'esito, il racconto dell'azione lascia il posto all'episodio
        }
    }
    // Lavoro 110: telecronaca scritta che segue la palla (chi la tiene, a chi la passa, dove, il tiro)
    val nomiIdx = remember(m.xiH.toList(), m.xiA.toList(), m.homeF, m.awayF) {
        val h = numbered(m.xiH.toList(), m.homeF); val a = numbered(m.xiA.toList(), m.awayF)
        Array(22) { i -> (if (i < 11) h else a).firstOrNull { it.first == (i % 11) + 1 }?.second?.name.orEmpty() }
    }
    val nomiId = remember(m.xiH.toList(), m.xiA.toList()) { (m.xiH.toList() + m.xiA.toList()).associate { it.id to it.name } }
    val nomiIdxOra = androidx.compose.runtime.rememberUpdatedState(nomiIdx); val nomiIdOra = androidx.compose.runtime.rememberUpdatedState(nomiId)   // dopo un cambio valgono i nomi nuovi
    androidx.compose.runtime.LaunchedEffect(info.speed >= 4) {
        if (info.speed >= 4) { cronacaLive.clear(); return@LaunchedEffect }
        val rng = kotlin.random.Random.Default
        var tenuta = -1; var detto = -1; var tiroVisto: Any? = null; var ultima = 0L
        while (true) {
            kotlinx.coroutines.delay(120)
            val s = pallaCorrente.value.sim ?: continue
            // 24/12: gioco fermo, o palla di nessuno da un po': la frase di prima non vale più, si toglie
            if (cronacaLive.isNotEmpty() && (s.fermo != null || (s.possessore < 0 && System.currentTimeMillis() - ultima > 2500L))) { cronacaLive.clear(); tenuta = -1 }
            if (s.fermo != null) continue
            val tr = s.scenaTiro
            // un tiro si racconta una volta sola, quando il piede tocca la palla
            val chiaveTiro = tr?.let { t -> Triple(t.tiratoreId, t.daX, t.daY) }
            if (tr != null && tr.t < 0f) continue
            if (tr != null && chiaveTiro != tiroVisto) {
                tiroVisto = chiaveTiro
                nomiIdOra.value[tr.tiratoreId]?.let { n ->
                    cronacaLive.add(it.androcalcio.engine.CronacaLive.tiro(it.androcalcio.engine.CronacaLive.corto(n),
                        tr.tipo == it.androcalcio.engine.TipoGol.Tipo.TESTA || tr.tipo == it.androcalcio.engine.TipoGol.Tipo.TUFFO_TESTA, rng))
                    ultima = System.currentTimeMillis()
                }
                continue
            }
            val p = s.possessore
            if (p < 0 || p == tenuta) continue
            val prima = tenuta; tenuta = p
            // al massimo una frase ogni 0,8 s (a ×1), così si riesce a leggere
            val ora = System.currentTimeMillis()
            if (ora - ultima < (800 / ritmoAnim.coerceAtLeast(0.5f)).toLong() && detto >= 0) continue
            val stessa = prima >= 0 && (prima < 11) == (p < 11)
            val nome = it.androcalcio.engine.CronacaLive.corto(nomiIdxOra.value.getOrElse(p) { "" })
            if (nome.isBlank()) continue
            val primaNome = nomiIdxOra.value.getOrNull(detto.takeIf { it >= 0 && stessa } ?: -1)?.let { n -> it.androcalcio.engine.CronacaLive.corto(n) }
            cronacaLive.add(it.androcalcio.engine.CronacaLive.possesso(primaNome, nome, stessa && primaNome != null,
                it.androcalcio.engine.CronacaLive.zona(s.x, s.y, p < 11), rng))
            while (cronacaLive.size > 3) cronacaLive.removeAt(0)
            detto = p; ultima = ora
        }
    }
    val ctxAudio = androidx.compose.ui.platform.LocalContext.current.applicationContext
    val suoni = androidx.compose.runtime.remember { it.androcalcio.audio.Riproduttore(ctxAudio) }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { suoni.rilascia() } }
    var replay by remember { mutableStateOf<it.androcalcio.engine.MatchEvent?>(null) }
    var subOpen by remember { mutableStateOf(false) }
    var pausaPrima by remember { mutableStateOf(false) }   // per riprendere da sola dopo il cambio
    var panel by remember { mutableStateOf(LivePanel.NESSUNO) }
    val mySubs = if (info.userHome) m.subsH else m.subsA
    val consiglio by vm.consiglio.collectAsState()
    val livello by vm.assistenteLivello.collectAsState()
    // Fischio finale: prima voti e statistiche di ogni giocatore, poi si passa alla partita successiva
    // 24/12: dal vivo prima si premia il migliore in campo (non a ×20, non in Simula partita, non prima dei rigori finali)
    var premiato by remember(m) { mutableStateOf(m.finished || info.testo || !Vista3D.attiva) }
    if (m.finished) {
        if (!premiato && info.speed < 20 && info.rigori == null) MiglioreInCampo(remember(m) { m.report() }) { premiato = true } else FinePartitaScreen(info, vm, onProssima)
        return
    }

    Schermo60()
    val basso = schermoBasso()   // telefono steso: comandi su una riga sola, campo alto quanto lo schermo
    // Prima del fischio d'inizio: monetina (solo scena). La partita resta ferma finché non finisce.
    var preMonetina by remember(m) { mutableStateOf(m.minute <= 1 && info.speed < 20) }
    // Partite importanti (finali di coppa, Supercoppa): prima la presentazione con gli inni, poi la monetina
    var garaFinale by remember(m) { mutableStateOf(false) }   // resta vero anche dopo la presentazione
    var presInfo by remember(m) { mutableStateOf<it.androcalcio.engine.Presentazione.Info?>(null) }
    var presControllata by remember(m) { mutableStateOf(!preMonetina) }
    // Lavoro 6: formazioni e squadre in campo prima di tutto (saltabili), solo dal vivo 2D/3D
    var preIngresso by remember(m) { mutableStateOf(preMonetina && !info.testo && Vista3D.attiva && Grafica.livello >= 1) }   // 22/12: le squadre entrano in campo
    var preStelle by remember(m) { mutableStateOf(preMonetina && !info.testo) }   // 26/12: stelle e allenatori
    var preFormazioni by remember(m) { mutableStateOf(preMonetina && !info.testo) }
    androidx.compose.runtime.LaunchedEffect(m) {
        if (preMonetina) vm.setLivePaused(true)
        if (preMonetina) { presInfo = vm.presentazione(info.league); if (presInfo != null) garaFinale = true }
        presControllata = true
    }

    // Esultanza dopo il gol: parte quando la scena del gol si chiude, la partita resta ferma 4-5 secondi
    var esultanza by remember { mutableStateOf<it.androcalcio.engine.Esultanza.Attiva?>(null) }
    // Pubblico: solo 3 secondi dopo il gol (decisione di Marco 07/12), il campo resta in primo piano
    var pubblico by remember { mutableStateOf(false) }
    var golPendente by remember { mutableStateOf<it.androcalcio.engine.MatchEvent?>(null) }
    var contaGol by remember { mutableStateOf(0) }
    val scopeEsultanza = androidx.compose.runtime.rememberCoroutineScope()
    // Lavoro 107: fine dell'esultanza (a tempo o con "Salta"): poi il replay, che ha il suo "Salta"
    var lavoroEsultanza by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var dopoEsultanza by remember { mutableStateOf<(() -> Unit)?>(null) }

    // Pubblico sugli spalti (ui/Spalti): umore della curva e coreografia dalle Tifoserie, reazioni agli eventi
    val datiPub by androidx.compose.runtime.produceState(AndrocalcioViewModel.DatiPubblico(60, null, false), m) {
        value = vm.datiPubblico(m.home, m.away, info.userHome)
    }
    val suoniOn = vm.opzioni.collectAsState().value.suoni
    androidx.compose.runtime.LaunchedEffect(info.speed, datiPub, suoniOn) {
        if (info.speed < 20 && suoniOn) { suoni.avviaSottofondo(it.androcalcio.engine.Suoni.volumeFolla(datiPub.umore, datiPub.derby)); suoni.pausaSottofondo(info.paused || m.finished) } else suoni.pausaSottofondo(true)
    }
    // Il sottofondo della folla cambia con la partita: più forte negli attacchi e nel finale in bilico, più basso se si perde
    androidx.compose.runtime.LaunchedEffect(m.minute, m.possessoCasa >= 50, datiPub, suoniOn, events.size) {
        if (suoniOn) {
            val recenti = events.filter { e -> e.minute >= m.minute - 3 && (e.type == EventType.SAVE || e.type == EventType.MISS || e.type == EventType.GOAL) }
            val gc = events.count { e -> e.type == EventType.GOAL && e.home }; val go = events.count { e -> e.type == EventType.GOAL && !e.home }
            val situ = it.androcalcio.engine.Suoni.intensitaSituazione(m.minute, gc, go, m.possessoCasa >= 50, recenti.count { e -> e.home }, recenti.count { e -> !e.home })
            suoni.volumeFolla((it.androcalcio.engine.Suoni.volumeFolla(datiPub.umore, datiPub.derby) * (0.5f + situ)).coerceIn(0.1f, 1f))
        }
    }
    androidx.compose.runtime.LaunchedEffect(info.paused, m.finished, suoniOn) { if (info.speed < 20 && suoniOn) suoni.pausaSottofondo(info.paused || m.finished) }
    // Tocchi di palla del campo 3D: suonano solo dal vivo, con i suoni accesi e fuori pausa
    androidx.compose.runtime.DisposableEffect(info.paused, m.finished, suoniOn, info.speed) {
        it.androcalcio.engine.Suoni.campo = if (suoniOn && !info.paused && !m.finished && info.speed < 20) suoni else it.androcalcio.engine.Suoni.Silenzio
        onDispose { it.androcalcio.engine.Suoni.campo = it.androcalcio.engine.Suoni.Silenzio }
    }
    // Pubblico vivo (motore, pezzo 3, 08/12): un momento alla volta (gesti, scritta, suono), il più forte copre il più debole
    var tifoMom by remember { mutableStateOf<it.androcalcio.engine.Tifo.Momento?>(null) }
    var tifoInizio by remember { mutableStateOf(0L) }
    val scopeTifo = androidx.compose.runtime.rememberCoroutineScope()
    val suoniOra = androidx.compose.runtime.rememberUpdatedState(suoniOn && info.speed < 20)
    fun avviaTifo(mo: it.androcalcio.engine.Tifo.Momento) {
        val trascorso = (System.nanoTime() - tifoInizio) / 1_000_000_000f
        if (!it.androcalcio.engine.Tifo.copre(mo, tifoMom, trascorso)) return
        tifoMom = mo; tifoInizio = System.nanoTime()
        if (suoniOra.value) mo.suono?.let { ef -> suoni.suona(ef) }
    }
    androidx.compose.runtime.LaunchedEffect(tifoMom, tifoInizio) {
        val mo = tifoMom ?: return@LaunchedEffect
        kotlinx.coroutines.delay((mo.durata * 1000).toLong()); tifoMom = null
    }
    val golCasaOra = events.count { e -> e.type == EventType.GOAL && e.home }
    val golOspitiOra = events.count { e -> e.type == EventType.GOAL && !e.home }
    val partitaOra = androidx.compose.runtime.rememberUpdatedState(Triple(m.minute, golCasaOra, golOspitiOra))
    val nomeCoro = it.androcalcio.engine.Tifo.nomeCoro(m.home.name, m.home.shortName)
    // Cori della curva ripetuti, con il nome della squadra: più spesso con l'umore alto; fermi in pausa, a fine partita e ad alta velocità
    androidx.compose.runtime.LaunchedEffect(info.paused, m.finished, info.speed, datiPub) {
        var n = 0L
        while (!info.paused && !m.finished && info.speed < 20) {
            kotlinx.coroutines.delay(it.androcalcio.engine.Pubblico.pausaCori(datiPub.umore) * 1000L)
            val (mi, gc, go) = partitaOra.value
            if (n % 3L == 2L) { n++; avviaTifo(it.androcalcio.engine.Tifo.momentoCoroOspiti(m.away.shortName.ifBlank { m.away.name }, gc, go)) }   // 22/12: cantano anche gli ospiti
            else avviaTifo(it.androcalcio.engine.Tifo.momentoCoro(it.androcalcio.engine.Tifo.coro(nomeCoro, gc, go, m.home.id + mi + n++)))
        }
    }
    // Ola nel finale vinto di 2 o più gol: ogni 20-35 secondi
    androidx.compose.runtime.LaunchedEffect(info.paused, m.finished, info.speed) {
        val rnd = java.util.Random(m.home.id * 13L + m.away.id)
        while (!info.paused && !m.finished && info.speed < 20) {
            kotlinx.coroutines.delay(20_000L + rnd.nextInt(15_000))
            val (mi, gc, go) = partitaOra.value
            if (it.androcalcio.engine.Tifo.olaPossibile(mi, gc, go)) avviaTifo(it.androcalcio.engine.Tifo.momentoOla())
        }
    }
    // Derby e finali (22/12): scritta gigante della curva, telone e fumogeni
    val finale = remember(m) { info.league?.let { l -> it.androcalcio.engine.Cup.isCup(l.round) && it.androcalcio.engine.Cup.stageOf(l.round) == it.androcalcio.engine.CoppeEuropee.STAGE_FINALE } == true }
    val coreoSpeciale = if (finale || garaFinale) it.androcalcio.engine.Pubblico.Coreo.SCRITTA_FINALE else if (datiPub.derby) it.androcalcio.engine.Pubblico.Coreo.SCRITTA_DERBY else null
    remember(m) { it.androcalcio.ui.components.FangoPartita.azzera(); it.androcalcio.ui.components.RegistroAzione.azzera(); 0 }
    val spotScelte by vm.spotScelte.collectAsState()
    // Spettacolo sugli spalti (22/12): la festa parte solo quando i gol aumentano (non se il VAR ne toglie uno)
    val spettacoloGol = remember(m) { longArrayOf(0L, golCasaOra.toLong(), golOspitiOra.toLong(), 1L) }   // quando, gol casa, gol ospiti, di chi
    if (golCasaOra > spettacoloGol[1] || golOspitiOra > spettacoloGol[2]) {
        spettacoloGol[0] = System.nanoTime(); spettacoloGol[3] = if (golCasaOra > spettacoloGol[1]) 1L else 0L
    } else if (golCasaOra < spettacoloGol[1] || golOspitiOra < spettacoloGol[2]) spettacoloGol[0] = 0L
    spettacoloGol[1] = golCasaOra.toLong(); spettacoloGol[2] = golOspitiOra.toLong()
    val cartSpot by vm.cartelloni.collectAsState()
    val tifoVista = run {
        val ch = Color(m.home.colorPrimary); val oc = Color(m.away.colorPrimary)
        val simile = kotlin.math.abs(ch.red - oc.red) + kotlin.math.abs(ch.green - oc.green) + kotlin.math.abs(ch.blue - oc.blue) < 0.45f
        val mo = tifoMom
        it.androcalcio.ui.components.TifoVista(
            mo?.casa ?: it.androcalcio.engine.Tifo.Gesto.NORMALE, mo?.ospiti ?: it.androcalcio.engine.Tifo.Gesto.NORMALE,
            tifoInizio, mo?.durata ?: 0f,
            it.androcalcio.engine.Tifo.presenzaCasa(m.minute, golCasaOra, golOspitiOra),
            ch to Color(m.home.colorSecondary),
            if (simile) Color(m.away.colorSecondary) to oc else oc to Color(m.away.colorSecondary),
            it.androcalcio.ui.components.SpettacoloVista(
                it.androcalcio.engine.Pubblico.inCorso(m.minute, m.home.id * 1000L + m.away.id, datiPub.umore, datiPub.derby, datiPub.preferita, coreoSpeciale),
                m.home.id * 100L + m.minute / 4, it.androcalcio.engine.Pubblico.striscione(m.home.id * 31L + m.away.id),
                m.home.name, m.home.shortName.take(5).uppercase(), m.away.shortName.take(5).uppercase(), golCasaOra, golOspitiOra, m.minute,
                (if (info.userHome) it.androcalcio.engine.Cartelloni.nomiCampo(cartSpot.dati, cartSpot.anno, cartSpot.sponsor) else emptyList())
                    .ifEmpty { listOf("Pizzeria Vesuvio", "Officina Saetta", "Gelateria Polare") },
                spettacoloGol[0], spettacoloGol[3] == 1L, Lingua.inglese, spotScelte))
    }
    var sintesi by remember { mutableStateOf<Pair<List<it.androcalcio.engine.MatchEvent>, Int>?>(null) }
    var reazionePub by remember { mutableStateOf<it.androcalcio.engine.Pubblico.Reazione?>(null) }
    androidx.compose.runtime.LaunchedEffect(reazionePub) { if (reazionePub != null) { kotlinx.coroutines.delay(6000); reazionePub = null } }

    // Cartelloni a bordo campo: in casa i tuoi (cartelloni firmati e sponsor del club); fuori casa non si vedono i tuoi
    val cart by vm.cartelloni.collectAsState()
    CartelliCampo.nomi = if (info.userHome)
        it.androcalcio.engine.Cartelloni.nomiCampo(cart.dati, cart.anno, cart.sponsor)
    else listOf("Stadio ${m.home.name}", "Forza ${m.home.shortName}", "Sport TV")
    CartelliCampo.lcd = info.userHome && cart.lcd
    // Curva con coreografie: sopra il campo, nella partita e nel replay
    val curva: @Composable () -> Unit = {
            val ch = Color(m.home.colorPrimary); val oc = Color(m.away.colorPrimary)
            val simile = kotlin.math.abs(ch.red - oc.red) + kotlin.math.abs(ch.green - oc.green) + kotlin.math.abs(ch.blue - oc.blue) < 0.45f
            Spalti(ch, Color(m.home.colorSecondary), if (simile) Color(m.away.colorSecondary) else oc, if (simile) oc else Color(m.away.colorSecondary),
                it.androcalcio.engine.Pubblico.densita(it.androcalcio.engine.Pubblico.valoreAtmosfera(info.atmosfera), datiPub.umore), datiPub.umore,
                it.androcalcio.engine.Pubblico.inCorso(m.minute, m.home.id * 1000L + m.away.id, datiPub.umore, datiPub.derby, datiPub.preferita, coreoSpeciale),
                reazionePub, it.androcalcio.engine.Pubblico.striscione(m.home.id * 31L + m.away.id),
                figura = m.home.id * 100L + m.minute / 4)
                }

    // Scene a tutto schermo (engine/Scene): gol, rigori, cartellini, VAR, recupero... (non a velocità ×20)
    var momento by remember { mutableStateOf<Pair<it.androcalcio.engine.MatchEvent, it.androcalcio.engine.Scene.Scena>?>(null) }
    var visti by remember { mutableStateOf(events.size) }
    var ultimaMinore by remember { mutableStateOf<Int?>(null) }
    // Cambio di tempo coperto da una scena più importante nello stesso minuto: si mostra subito dopo
    var meteoPendente by remember { mutableStateOf<Pair<it.androcalcio.engine.MatchEvent, it.androcalcio.engine.Scene.Scena>?>(null) }
    androidx.compose.runtime.LaunchedEffect(events.size) {
        if (events.size > visti) {
            val nuovi = events.subList(visti, events.size)
            visti = events.size
            if (info.speed < 20 && suoniOn) nuovi.forEach { e ->
                it.androcalcio.engine.Suoni.perEvento(e.type).filter { ef -> ef != it.androcalcio.engine.Suoni.Effetto.FOLLA }.forEach { ef -> suoni.suona(ef) }
                // Pubblico vivo: se lo stadio ha un momento per l'evento, il suono lo dà lui (anche in ritardo: VAR, piazzati, barella)
                if (it.androcalcio.engine.Tifo.momenti(e).isEmpty() && e.type != EventType.FULLTIME)
                    it.androcalcio.engine.Suoni.pubblicoPerEvento(e).forEach { ef -> suoni.suona(ef) }
            }
            it.androcalcio.engine.Pubblico.reazione(nuovi)?.let { r -> reazionePub = r }
            // Gesti, scritte e suoni del pubblico vivo (2D e 3D): anche senza suono, non a velocità ×20
            if (info.speed < 20) nuovi.forEach { e ->
                val fino = tutti.subList(0, (tutti.indexOf(e) + 1).coerceAtLeast(1))
                it.androcalcio.engine.Tifo.momenti(e, fino.count { x -> x.type == EventType.GOAL && x.home }, fino.count { x -> x.type == EventType.GOAL && !x.home })
                    .forEach { mo ->
                        if (mo.ritardo <= 0f) avviaTifo(mo)
                        else scopeTifo.launch { kotlinx.coroutines.delay((mo.ritardo / ritmoAnim * 1000).toLong()); avviaTifo(mo) }
                    }
            }
            if (info.speed < 20) {
                nuovi.lastOrNull { e -> e.type == EventType.GOAL }?.let { g -> golPendente = g }
                val scelta = it.androcalcio.engine.Scene.scegli(nuovi, ultimaMinore)
                nuovi.firstOrNull { e -> it.androcalcio.engine.Scene.da(e)?.tipo == it.androcalcio.engine.Scene.Tipo.METEO }?.let { e ->
                    if (scelta?.first != e) meteoPendente = e to it.androcalcio.engine.Scene.da(e)!!
                }
                if (scelta != null) {
                    if (!scelta.second.maggiore && scelta.second.tipo != it.androcalcio.engine.Scene.Tipo.RECUPERO &&
                        scelta.second.tipo != it.androcalcio.engine.Scene.Tipo.METEO) ultimaMinore = scelta.first.minute
                    momento = scelta
                }
            }
        }
    }

    androidx.compose.runtime.LaunchedEffect(golPendente, momento == null, preMonetina) {
        val g = golPendente
        if (g != null && momento == null && !preMonetina) {
            golPendente = null
            val eraInPausa = info.paused
            contaGol++
            esultanza = it.androcalcio.engine.Esultanza.Attiva(contaGol,
                it.androcalcio.engine.Esultanza.scegli(kotlin.random.Random(g.text.hashCode() * 31 + g.minute)), g.home, g.playerId)
            if (!eraInPausa) vm.setLivePaused(true)
            pubblico = true
            scopeEsultanza.launch { kotlinx.coroutines.delay(3000); pubblico = false }
            // Fine dell'esultanza in una coroutine a parte: cambiare golPendente qui sopra riavvia questo effetto
            val fine: () -> Unit = {
                esultanza = null; dopoEsultanza = null; lavoroEsultanza = null
                // Replay automatico del gol (sempre saltabile con "Salta replay"); non a velocità alta né se eri già in pausa
                if (!eraInPausa && info.speed < 4) replay = g else if (!eraInPausa) vm.setLivePaused(false)
            }
            dopoEsultanza = fine
            lavoroEsultanza = scopeEsultanza.launch {
                kotlinx.coroutines.delay(it.androcalcio.engine.Esultanza.DURATA_MS.toLong())
                fine()
            }
        }
    }

    androidx.compose.runtime.LaunchedEffect(meteoPendente, momento == null, golPendente == null, esultanza == null) {
        if (meteoPendente != null && momento == null && golPendente == null && esultanza == null) {
            momento = meteoPendente
            meteoPendente = null
        }
    }

    // Campo (2D o 3D): riq = null nella schermata normale, dimensione data a tutto schermo
    // Orologio con i secondi (Marco 07/12: col minuto fermo sembrava bloccato): i secondi scorrono sempre;
    // se il minuto aspetta la fine dell'azione, gli ultimi secondi rallentano invece di fermarsi.
    var secondi by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    val pausaOrologio = androidx.compose.runtime.rememberUpdatedState(info.paused || StilePartita.prepara)
    val velOrologio = androidx.compose.runtime.rememberUpdatedState(info.speed)
    androidx.compose.runtime.LaunchedEffect(m.etichetta) {
        secondi = 0
        var trascorso = 0f
        var prima = 0L
        while (true) androidx.compose.runtime.withFrameNanos { ns ->
            if (prima != 0L && !pausaOrologio.value) trascorso += (ns - prima) / 1e9f
            prima = ns
            val sp = velOrologio.value
            val base = if (sp <= 0) 8f else 4f / sp
            secondi = if (trascorso <= base) (trascorso / base * 52f).toInt()
                else (52f + 7f * (1f - kotlin.math.exp(-(trascorso - base) / 2.5f))).toInt().coerceAtMost(59)
        }
    }
    val orologio = if (info.speed >= 20) "${m.etichetta}'" else "${m.etichetta}:${secondi.toString().padStart(2, '0')}"
    val campo: @Composable (Modifier?) -> Unit = { riq ->
                Box {
                MangaPitch(m.home, m.away, palla.x, palla.y, m.homeF, m.awayF, m.xiH.toList(), m.xiA.toList(), palla.attacco, palla.scia, palla.quota, palla.inVolo,
                tempoOra, pratoOra, m.lineH, m.lineA, palla.sim,
                m.homePiano?.ruoliNonPoss.orEmpty(), m.awayPiano?.ruoliNonPoss.orEmpty(), mioCasa = info.userHome,
                esultanza = esultanza,
                live = m, tattiche = tattiche,
                sera = cond?.sera == true,
                usura = cond?.let { c -> it.androcalcio.engine.Meteo.usuraPartita(c, m.minute) } ?: 0f,
                pozze = cond?.let { c -> it.androcalcio.engine.Meteo.pozzanghere(c, m.minute) } ?: 0,
                neve = cond?.let { c -> it.androcalcio.engine.Meteo.neveATerra(c, m.minute) } ?: 0f,
                vento = ventoOra,
                tatticaCasa = it.androcalcio.engine.Cervello.Tattica.di(m.pressH, m.lineH, m.ampH, m.mH),
                tatticaOspiti = it.androcalcio.engine.Cervello.Tattica.di(m.pressA, m.lineA, m.ampA, m.mA),
                spostamentiCasa = spostamentiDi(m, true), spostamentiOspiti = spostamentiDi(m, false),
                ritmo = ritmoAnim,
                minuto = m.minute,
                vista3D = Vista3D.attiva,
                hud3D = if (!Vista3D.attiva) null else it.androcalcio.ui.components.Hud3D(
                    m.home, m.away,
                    if (mostrati >= tutti.size) m.hg else events.count { it.type == EventType.GOAL && it.home },
                    if (mostrati >= tutti.size) m.ag else events.count { it.type == EventType.GOAL && !it.home },
                    orologio, tempoOra.icona + it.androcalcio.engine.Vento.freccia(ventoOra).let { f -> if (f.isEmpty()) "" else " $f" },
                    it.androcalcio.engine.Falso3D.cartellini(events),
                    events.indexOfLast { e -> it.androcalcio.engine.Falso3D.scritta(e) != null }.takeIf { it >= 0 }
                        ?.let { i -> (i + 1) to it.androcalcio.engine.Falso3D.scritta(events[i])!! },
                    gol = events.lastOrNull { it.type == EventType.GOAL }?.let { g ->
                        val nome = g.text.substringAfter("! ").substringBefore(" (").substringAfterLast(' ').ifBlank { "" }
                        Triple(nome, events.count { it.type == EventType.GOAL && it.playerId == g.playerId && g.playerId != 0L }.coerceAtLeast(1),
                            it.androcalcio.engine.TipoGol.di(g)?.takeIf { t -> t.speciale }?.nome)
                    }),
                riquadro = riq,
                tifo = tifoVista)
                tifoMom?.scritta?.let { sc -> ScrittaTifo(sc, Modifier.align(Alignment.TopCenter).padding(top = 6.dp)) }
                // Lavoro 110: la frase dell'azione anche sul campo (si legge anche a tutto schermo)
                cronacaLive.lastOrNull()?.let { fr ->
                    Text("🎙 $fr", color = androidx.compose.ui.graphics.Color.White, fontSize = 12.sp, maxLines = 1,
                        modifier = Modifier.align(Alignment.BottomStart).padding(start = 6.dp, bottom = 44.dp)   // sopra i nomi dei giocatori
                            .background(androidx.compose.ui.graphics.Color(0xAA000000), androidx.compose.foundation.shape.RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp))
                }
                // Lavoro 107: "Salta" sempre visibile durante l'esultanza (salta solo l'esultanza: il replay parte lo stesso)
                if (esultanza != null) androidx.compose.material3.TextButton(
                    onClick = { lavoroEsultanza?.cancel(); dopoEsultanza?.invoke() },
                    modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp)
                        .background(androidx.compose.ui.graphics.Color(0xCC000000), androidx.compose.foundation.shape.RoundedCornerShape(6.dp))) {
                    Text("Salta ⏭", color = androidx.compose.ui.graphics.Color.White, fontSize = 13.sp)
                }
                }
    }

    androidx.activity.compose.BackHandler(enabled = SchermoPartita.intero) { SchermoPartita.intero = false }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { SchermoPartita.intero = false } }
    // Lavoro 98: tutto schermo in 3D = telefono in orizzontale, campo su tutto lo schermo, barre di sistema nascoste
    val pienoOrizz = SchermoPartita.intero   // vale per 2D e 3D (lavoro 102)
    val ctxSchermo = androidx.compose.ui.platform.LocalContext.current
    androidx.compose.runtime.DisposableEffect(pienoOrizz) {
        val att = ctxSchermo.attivita()
        if (pienoOrizz && att != null) {
            att.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            androidx.core.view.WindowCompat.getInsetsController(att.window, att.window.decorView).apply {
                systemBarsBehavior = androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            }
        }
        onDispose {
            if (pienoOrizz && att != null) {
                att.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                androidx.core.view.WindowCompat.getInsetsController(att.window, att.window.decorView).show(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            }
        }
    }
    var viceLive by remember { mutableStateOf(false) }
    var urliAperto by remember { mutableStateOf(false) }
    var parlaAperto by remember { mutableStateOf(false) }
    var interPausa by remember { mutableStateOf(false) }   // la partita si ferma mentre parli e riparte quando chiudi
    fun apriInter(apri: () -> Unit) { if (!info.paused) { interPausa = true; vm.setLivePaused(true) }; apri() }
    fun chiudiInter() { if (interPausa) { interPausa = false; vm.setLivePaused(false) } }
    var viceInPausa by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize().fondoApp(Brush.verticalGradient(listOf(AC.Night, AC.NightHi)))) {
    ChiediVice(
        parere = {
            val gm = if (info.userHome) m.hg else m.ag
            val gl = if (info.userHome) m.ag else m.hg
            it.androcalcio.engine.ParereVice.partita(it.androcalcio.engine.AssistenteLive.tutti(m, info.userHome), m.minute, gm, gl)
        },
        onApplicaLive = { az ->
            when (az) {
                is it.androcalcio.engine.AssistenteLive.Azione.Mentalita -> vm.liveMentality(az.m)
                is it.androcalcio.engine.AssistenteLive.Azione.Contropiede -> vm.liveContropiede(az.on)
                is it.androcalcio.engine.AssistenteLive.Azione.Ritmo -> vm.liveRitmo(az.r)
                is it.androcalcio.engine.AssistenteLive.Azione.Cambio -> {}
            }
            if (az is it.androcalcio.engine.AssistenteLive.Azione.Cambio) {
                // La partita è già ferma per il dialogo: dopo il cambio riparte come prima di aprirlo
                pausaPrima = if (viceInPausa) false else info.paused
                viceInPausa = false; viceLive = false
                vm.setLivePaused(true); subOpen = true
            } else { viceLive = false; if (viceInPausa) { viceInPausa = false; vm.setLivePaused(false) } }
        },
        aperto = viceLive,
        onChiudi = { viceLive = false; if (viceInPausa) { viceInPausa = false; vm.setLivePaused(false) } }
    )
    if (urliAperto) UrliDialog(m.attesaUrlo(info.userHome), m.urloAttivo(info.userHome), { vm.liveUrla(it) }) { urliAperto = false; chiudiInter() }
    if (parlaAperto) ParlaDialog((if (info.userHome) m.xiH else m.xiA).toList(), { m.votoLive(it) }, { p, w -> vm.liveParla(p, w)?.testo }) { parlaAperto = false; chiudiInter() }
    Column(Modifier.fillMaxSize()) {
        val larga = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= 720
        // spazio per il campo col telefono steso: lo schermo meno la fascia dei comandi
        val altoCampo = (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp / 0.84f - 92f).coerceIn(220f, 420f).dp
        val colA: androidx.compose.foundation.lazy.LazyListScope.() -> Unit = {
            item { Scoreboard(m.home, m.away, if (mostrati >= tutti.size) m.hg else events.count { it.type == EventType.GOAL && it.home }, if (mostrati >= tutti.size) m.ag else events.count { it.type == EventType.GOAL && !it.home }, orologio + if (info.paused) " · pausa" else "") }
            item { PossessoBar(m.possessoCasa) }
        }
        val colB: androidx.compose.foundation.lazy.LazyListScope.() -> Unit = {
            consiglio?.let { c ->
                item {
                    AssistenteBubble(c, onApplica = {
                        val az = vm.applicaConsiglio()
                        if (az is it.androcalcio.engine.AssistenteLive.Azione.Cambio) { pausaPrima = info.paused; vm.setLivePaused(true); subOpen = true }
                    }, onChiudi = { vm.chiudiConsiglio() })
                }
            }
            item { PcChip(selected = false, onClick = { if (!info.paused) { viceInPausa = true; vm.setLivePaused(true) }; viceLive = true }, label = { Text("🧠 Chiedi al vice") }) }
            item { PcChip(selected = panel == LivePanel.VOTI, onClick = { panel = if (panel == LivePanel.VOTI) LivePanel.NESSUNO else LivePanel.VOTI },
                label = { Text("⭐ Voti e condizione") }) }
            if (!m.finished) item {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PcChip(selected = m.urloAttivo(info.userHome) != null, onClick = { apriInter { urliAperto = true } },
                        label = { Text(m.urloAttivo(info.userHome)?.let { "📣 ${it.nome}" } ?: "📣 Urla") })
                    PcChip(selected = false, onClick = { apriInter { parlaAperto = true } }, label = { Text("🗣️ Parla a un giocatore") })
                }
            }
            item { Text("Arbitro: ${m.arbitro.nome} · ${m.arbitro.scheda}" + (if (m.varAttivo) " · VAR" else "") +
                (if (info.atmosfera.isNotEmpty()) " · Stadio ${info.atmosfera}" else ""),
                color = AC.NavyText, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            if (lastGoal != null && m.minute - lastGoal.minute <= 3) {
                item { GolBanner("GOL! " + lastGoal.text, lastGoal.minute) }
                item { PcChip(selected = false, onClick = { vm.setLivePaused(true); replay = lastGoal }, label = { Text("▶ Replay del gol") }) }
                if (m.finished && events.count { it.type == EventType.GOAL } > 1) item {
                    PcChip(selected = false, onClick = { sintesi = events.filter { it.type == EventType.GOAL } to 0 }, label = { Text("▶ Rivedi tutti i gol") })
                }
            }
        }
        val colC: androidx.compose.foundation.lazy.LazyListScope.() -> Unit = {
            // Pubblico solo per 3 secondi dopo il gol: il resto del tempo il campo sale
            if (pubblico) item { curva() }
            item(key = "campo") { campo(if (basso) Modifier.fillMaxWidth().height(altoCampo) else null) }   // chiave fissa: se sopra compare o sparisce una riga, il campo 3D non si ricarica
            esultanza?.let { e ->
                item {
                    Text("🎉 ${e.tipo.nome}!" + if (e.tipo.scritta.isNotEmpty()) "  ·  ${e.tipo.scritta}" else "", color = AC.Accent, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
            item {
                val ctx = androidx.compose.ui.platform.LocalContext.current
                @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PcChip(selected = !Vista3D.attiva, onClick = { Vista3D.imposta(ctx, false) }, label = { Text("Vista 2D") })
                    PcChip(selected = Vista3D.attiva, onClick = { Vista3D.imposta(ctx, true) }, label = { Text("Vista 3D") })
                    if (Vista3D.attiva) PcChip(selected = false, onClick = { Telecamera.prossima(ctx) }, label = { Text("🎥 ${Telecamera.tipo.nome}") })
                    PcChip(selected = false, onClick = { SchermoPartita.intero = true }, label = { Text("⛶ Tutto schermo") })
                }
            }
            item {
                val mia = if (info.userHome) m.home else m.away
                Text("● La tua squadra: ${mia.name} (alone giallo) · attacca verso ${if (info.userHome) "destra →" else "← sinistra"}",
                    color = AC.Accent, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
            item { TelecronacaBubble(events, m.minute, cronacaLive.toList(), tutti.size > mostrati) }
        }
        val colD: androidx.compose.foundation.lazy.LazyListScope.() -> Unit = {
            when (panel) {
                LivePanel.TATTICA -> {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("MODULO", color = AC.NavyText, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                val attuale = if (info.userHome) m.homeF else m.awayF
                                listOf(it.androcalcio.engine.Formation.F442, it.androcalcio.engine.Formation.F433,
                                    it.androcalcio.engine.Formation.F352, it.androcalcio.engine.Formation.F451,
                                    it.androcalcio.engine.Formation.F433A, it.androcalcio.engine.Formation.F4231A).forEach { f ->
                                    PcChip(selected = f == attuale, onClick = { vm.liveModulo(f) }, label = { Text(f.label) })
                                }
                            }
                        }
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("RITMO", color = AC.NavyText, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                val attuale = if (info.userHome) m.ritmoH else m.ritmoA
                                it.androcalcio.engine.Ritmo.values().forEach { r ->
                                    PcChip(selected = r == attuale, onClick = { vm.liveRitmo(r) }, label = { Text(r.label) })
                                }
                            }
                        }
                    }
                    item {
                        val contro = if (info.userHome) m.contropiedeH else m.contropiedeA
                        PcChip(selected = contro, onClick = { vm.liveContropiede(!contro) },
                            label = { Text(if (contro) "Contropiede: attivo" else "Contropiede: off") })
                    }
                    item { MentalityPicker(if (info.userHome) m.mH else m.mA) { vm.liveMentality(it) } }
                    item {
                        TacticsPicker(
                            if (info.userHome) m.pressH else m.pressA, if (info.userHome) m.lineH else m.lineA,
                            { vm.livePressing(it) }, { vm.liveLine(it) }
                        )
                    }
                }
                LivePanel.VOTI -> item {
                    val energia: (Player) -> Int = { p -> (p.condition * m.energyOf(p)).toInt().coerceIn(0, 100) }
                    VotiLive(if (info.userHome) m.home else m.away, if (info.userHome) m.xiH.toList() else m.xiA.toList(),
                        if (info.userHome) m.away else m.home, if (info.userHome) m.xiA.toList() else m.xiH.toList(),
                        { m.votoLive(it.id) }, energia)
                }
                LivePanel.STAT -> item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatPanel(m.tiriCasa, m.tiriOspiti, m.possessoCasa, m.extraH, m.extraA)
                        it.androcalcio.ui.MappaCaloreSquadra(
                            (if (info.userHome) m.xiH else m.xiA).mapNotNull { p -> m.calore[p.id] }, info.userHome)
                    }
                }
                LivePanel.ASSISTENTE -> item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("IL TUO VICE", color = AC.NavyText, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Attivo", "Discreto", "Muto").forEachIndexed { i, l ->
                                PcChip(selected = livello == i, onClick = { vm.setAssistenteLivello(i) }, label = { Text(l) })
                            }
                        }
                        Text(when (livello) {
                            0 -> "Ti ricorda tutto: cambi, tattica, arbitro."
                            1 -> "Parla solo per le cose importanti e ferma la partita."
                            else -> "Non parla. Decidi tutto tu."
                        }, color = Color.White, fontSize = 12.sp)
                    }
                }
                LivePanel.NESSUNO -> item { CronacaPanel(events.filter { it.type != EventType.COMMENTO }.reversed().take(12)) }
            }
            item { PcAction(onClick = { vm.liveSkip() }, modifier = Modifier.fillMaxWidth()) { Text("Termina partita") } }
        }
        if (pienoOrizz) {
            // Tutto schermo in orizzontale (lavori 98 e 102): solo campo, comandi piccoli in alto al centro
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                if (Vista3D.attiva) campo(Modifier.fillMaxSize())
                else {
                    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        val w = minOf(maxWidth, maxHeight * 1.45f)
                        campo(Modifier.width(w).height(w / 1.45f))
                    }
                    // Nel 2D non c'è il tabellone disegnato sul campo: risultato e minuto nell'angolo
                    val golC = if (mostrati >= tutti.size) m.hg else events.count { it.type == EventType.GOAL && it.home }
                    val golO = if (mostrati >= tutti.size) m.ag else events.count { it.type == EventType.GOAL && !it.home }
                    Text("${m.home.name} $golC - $golO ${m.away.name}\n$orologio", Modifier.align(Alignment.TopStart).padding(6.dp),
                        color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
                val ctx = androidx.compose.ui.platform.LocalContext.current
                Row(Modifier.align(Alignment.TopCenter).padding(top = 2.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    PcChip(selected = info.paused, onClick = { vm.setLivePaused(!info.paused) }, label = { Text(if (info.paused) "▶" else "❚❚", fontSize = 11.sp) })
                    if (Vista3D.attiva) PcChip(selected = false, onClick = { Telecamera.prossima(ctx) }, label = { Text("🎥", fontSize = 11.sp) })
                    PcChip(selected = false, onClick = { Vista3D.imposta(ctx, !Vista3D.attiva) }, label = { Text(if (Vista3D.attiva) "2D" else "3D", fontSize = 11.sp) })
                    PcChip(selected = true, onClick = { SchermoPartita.intero = false }, label = { Text("⤡", fontSize = 11.sp) })
                }
            }
        } else if (larga) Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LazyColumn(Modifier.weight(1.2f).fillMaxHeight(), contentPadding = PaddingValues(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { if (!basso) colA(); colC() }
            LazyColumn(Modifier.weight(1f).fillMaxHeight(), contentPadding = PaddingValues(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { if (basso) colA(); colB(); colD() }
        } else LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            colA(); colB(); colC(); colD()
        }
        // Fascia comandi fissa in basso (nascosta nel tutto schermo orizzontale)
        if (!pienoOrizz) Column(Modifier.fillMaxWidth().background(AC.Night).padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            // Due righe da quattro (22/12): con otto pulsanti in fila le scritte erano tagliate; col telefono steso ci stanno tutti
            val altri: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
                NeonTile(if (m.azioniGiocabili) "In campo" else "Entra", Icons.Filled.PlayArrow, m.azioniGiocabili, Modifier.weight(1f), glifo = "🎮") {
                    vm.setAzioniGiocabili(!m.azioniGiocabili)
                }
                NeonTile(if (m.parateGiocabili) "Parate ✓" else "Parate", Icons.Filled.PlayArrow, m.parateGiocabili, Modifier.weight(1f), glifo = "🧤") {
                    vm.setParateGiocabili(!m.parateGiocabili)
                }
                NeonTile(if (m.piazzatiGiocabili) "Piazzati ✓" else "Piazzati", Icons.Filled.PlayArrow, m.piazzatiGiocabili, Modifier.weight(1f), glifo = "🎯") {
                    vm.setPiazzatiGiocabili(!m.piazzatiGiocabili)
                }
                NeonTile(if (info.paused) "Riprendi" else "Pausa", Icons.Filled.PlayArrow, info.paused, Modifier.weight(1f),
                    glifo = if (info.paused) null else "❚❚", colore = if (info.paused) AC.Ok else null) {
                    vm.setLivePaused(!info.paused)
                }
            }
            RigaODue(basso, {
                listOf(0, 1, 2, 4, 20).forEach { x ->
                    PcChip(selected = info.speed == x, onClick = { vm.setLiveSpeed(x) }, label = { Text(if (x == 0) "×½" else "×$x", fontSize = 12.sp) })
                }
            }) {
                NeonTile("Tattica", Icons.Filled.Edit, panel == LivePanel.TATTICA, Modifier.weight(1f)) {
                    panel = if (panel == LivePanel.TATTICA) LivePanel.NESSUNO else LivePanel.TATTICA
                    // Aprendo la tattica la partita si ferma; riparte solo quando premi "Riprendi"
                    if (panel == LivePanel.TATTICA) vm.setLivePaused(true)
                }
                NeonTile("Cambi $mySubs/${MatchEngine.MAX_SUBS}", Icons.Filled.Refresh, false, Modifier.weight(1f),
                    enabled = mySubs < MatchEngine.MAX_SUBS) { pausaPrima = info.paused; vm.setLivePaused(true); subOpen = true }
                NeonTile(when (livello) { 0 -> "Vice"; 1 -> "Vice·"; else -> "Muto" }, Icons.Filled.Person,
                    panel == LivePanel.ASSISTENTE, Modifier.weight(1f)) {
                    panel = if (panel == LivePanel.ASSISTENTE) LivePanel.NESSUNO else LivePanel.ASSISTENTE
                }
                NeonTile("Stat", Icons.Filled.List, panel == LivePanel.STAT, Modifier.weight(1f)) {
                    panel = if (panel == LivePanel.STAT) LivePanel.NESSUNO else LivePanel.STAT
                }
                if (basso) altri()
            }
            if (!basso) Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) { altri() }
        }
    }
    replay?.let { ev ->
        it.androcalcio.ui.ReplayGol(ev, m, tifoVista) { replay = null; vm.setLivePaused(false) }
    }
    // Sintesi a fine partita: i gol uno dopo l'altro (ogni "Salta replay" passa al successivo)
    sintesi?.let { (lista, k) ->
        val ev = lista.getOrNull(k)
        if (ev == null) sintesi = null
        else it.androcalcio.ui.ReplayGol(ev, m, tifoVista) { sintesi = if (k + 1 < lista.size) lista to (k + 1) else null }
    }
    // Infortunio di un tuo giocatore (26/12): prima si vede la caduta, poi decidi tu
    m.infortunioInAttesa?.let { a ->
        var mostra by remember(a) { mutableStateOf(false) }
        var scegli by remember(a) { mutableStateOf(false) }
        val eraInPausa = remember(a) { info.paused }
        androidx.compose.runtime.LaunchedEffect(a) {
            if (info.speed < 20) PausaVera.aspetta(1900)
            vm.setLivePaused(true); mostra = true
        }
        fun chiudi(entra: Player?, tieni: Boolean) { vm.liveInfortunio(entra, tieni); if (!eraInPausa) vm.setLivePaused(false) }
        val panca = (if (a.casa) m.benchH else m.benchA).toList().filter { it.id !in m.usciti }
        val rimasti = if (panca.isEmpty()) 0 else MatchEngine.MAX_SUBS - (if (a.casa) m.subsH else m.subsA)
        if (mostra && replay == null && momento == null && esultanza == null) {
            if (scegli) SubDialog(
                xi = (if (a.casa) m.xiH else m.xiA).toList(), bench = panca, energy = { (m.energyOf(it) * 100).toInt() },
                ammoniti = events.filter { it.type == EventType.YELLOW }.map { it.playerId }.toSet(), referti = { m.referto(it) }, esce = a.giocatore,
                onDone = { _, entra -> scegli = false; if (entra != null) chiudi(entra, false) })
            else InfortunioDialog(a, rimasti, { scegli = true }, { chiudi(null, true) }, { chiudi(null, false) })
        }
    }
    // Discorso all'intervallo: la partita si ferma e scegli cosa dire alla squadra
    var discorsoFatto by remember { mutableStateOf(false) }
    val intervalloVisto = events.any { it.type == EventType.HALFTIME } && mostrati >= tutti.size && !m.finished && m.minute <= 60
    // Lavoro 101: prima escono tutti nel tunnel (7 s), poi spogliatoi (discorso), poi rientrano e si schierano
    var spogliatoi by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(intervalloVisto) {
        if (intervalloVisto && !discorsoFatto) {
            vm.setLivePaused(true)
            if (info.speed < 20) { palla.sim?.intervallo(); kotlinx.coroutines.delay(7000) }
            spogliatoi = true
        }
    }
    if (intervalloVisto && !discorsoFatto && spogliatoi && replay == null && m.rigoreInAttesa == null && m.azioneInAttesa == null && m.parataInAttesa == null && m.piazzatoInAttesa == null) {
        it.androcalcio.ui.DiscorsoIntervalloDialog(if (info.userHome) m.hg else m.ag, if (info.userHome) m.ag else m.hg) {
            vm.proDiscorso(it); discorsoFatto = true; palla.sim?.secondoTempo(); vm.setLivePaused(false)
        }
    }
    // Pausa vera (26/12): tutto fermo, tranne quando la partita aspetta una scena (esultanza, replay, intervallo, azione giocata)
    val ferma = info.paused && replay == null && sintesi == null && esultanza == null && golPendente == null && momento == null && !preMonetina &&
        !(intervalloVisto && !discorsoFatto) && m.azioneInAttesa == null
    androidx.compose.runtime.SideEffect { PausaVera.ferma = ferma }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { PausaVera.ferma = false } }
    // Controller durante la partita: pausa e telecamera (di partenza Menu e Vista)
    val ctxPad = androidx.compose.ui.platform.LocalContext.current
    val lettorePad = androidx.compose.runtime.remember { it.androcalcio.engine.Comandi.Lettore({ Controller.mappa }, { it.androcalcio.engine.Comandi.Fase.PARTITA }) { a, giu ->
        if (giu) when (a) {
            it.androcalcio.engine.Comandi.Azione.PAUSA -> vm.live.value?.let { l -> vm.setLivePaused(!l.paused) }
            it.androcalcio.engine.Comandi.Azione.TELECAMERA -> Telecamera.prossima(ctxPad)
            else -> Unit
        }
    } }
    AscoltaController { t, giu -> lettorePad.evento(t, giu); false }
    if (m.rigoreInAttesa == null) m.azioneInAttesa?.let { a -> AzioneGiocabile(a, m.home, m.away, m.hg, m.ag, orologio, cond?.sera == true, tifoVista) { es, chi -> vm.azioneLive(es, chi) } }
    m.rigoreInAttesa?.let { r -> RigoreLiveDialog(r, if (r.casaTira) m.home.shortName else m.away.shortName) { vm.rigoreLive(it) } }
    if (m.rigoreInAttesa == null) m.parataInAttesa?.let { pa -> ParataLiveDialog(pa) { vm.parataLive(it) } }
    m.piazzatoInAttesa?.let { pz -> PiazzatoLiveDialog(pz) { vm.piazzatoLive(it) } }   // piazzati giocabili (Marco 09/12)
    // Tendina tra le scene (gol, intervallo, fine), come in ISS: strisce nere che chiudono e riaprono lo schermo
    val nScene = tutti.count { it.type == EventType.GOAL || it.type == EventType.HALFTIME || it.type == EventType.FULLTIME }
    val tendina = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(1f) }
    val primaVolta = androidx.compose.runtime.remember { intArrayOf(-1) }
    androidx.compose.runtime.LaunchedEffect(nScene) {
        if (primaVolta[0] >= 0 && nScene > primaVolta[0] && info.speed < 20) {
            tendina.snapTo(0f); tendina.animateTo(1f, androidx.compose.animation.core.tween(800))
        }
        primaVolta[0] = nScene
    }
    if (tendina.value < 1f) androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
        val k = tendina.value; val c = if (k < 0.5f) k * 2f else (1f - k) * 2f
        val n = 10; val hh = size.height / n
        for (i in 0 until n) {
            val w = size.width * c
            drawRect(Color.Black, androidx.compose.ui.geometry.Offset(if (i % 2 == 0) 0f else size.width - w, i * hh), androidx.compose.ui.geometry.Size(w, hh + 1f))
        }
    }
    val presDaMostrare = presInfo
    if (preMonetina && preFormazioni) {
        FormazioniPrePartita(info) { preFormazioni = false }
    } else if (preMonetina && presDaMostrare != null) {
        PresentazioneScena(presDaMostrare, m.home, m.away, suoniOn) { presInfo = null }
    } else if (preMonetina && preIngresso && presControllata && !garaFinale) {
        IngressoInCampo(m.home, m.away, m.xiH.toList(), m.xiA.toList()) { preIngresso = false }
    } else if (preMonetina && preStelle && presControllata) {
        PresentazioneSquadre(info) { preStelle = false }
    } else if (preMonetina && presControllata) MonetinaScena(if (info.userHome) m.home else m.away, if (info.userHome) m.away else m.home) {
        preMonetina = false; vm.setLivePaused(false)
    }
    momento?.let { (ev, scena) ->
        val tutti = m.xiH + m.xiA + m.benchH + m.benchA
        val pz = if (scena.tipo in setOf(it.androcalcio.engine.Scene.Tipo.GOL_RIGORE, it.androcalcio.engine.Scene.Tipo.RIGORE_PARATO,
                it.androcalcio.engine.Scene.Tipo.RIGORE_SBAGLIATO, it.androcalcio.engine.Scene.Tipo.GOL_PUNIZIONE,
                it.androcalcio.engine.Scene.Tipo.PUNIZIONE)) it.androcalcio.engine.Piazzato.piano(ev) else null
        if (pz != null) CalcioPiazzato(ev, pz, if (ev.home) m.home else m.away, tutti.firstOrNull { it.id == ev.playerId }, { momento = null })
        else MomentoChiave(scena, ev.text, if (ev.home) m.home else m.away,
            tutti.firstOrNull { it.id == ev.playerId }, { momento = null })
    }
    }

    if (subOpen) SubDialog(
        xi = if (info.userHome) m.xiH.toList() else m.xiA.toList(),
        bench = (if (info.userHome) m.benchH.toList() else m.benchA.toList()).filter { it.id !in m.usciti },
        energy = { (m.energyOf(it) * 100).toInt() },
        ammoniti = events.filter { it.type == EventType.YELLOW }.map { it.playerId }.toSet(),
        referti = { m.referto(it) },
        // Dopo il cambio la partita resta in pausa: la fai ripartire tu con "Riprendi"
        onDone = { out, inP -> if (out != null && inP != null) vm.liveSub(out, inP); subOpen = false }
    )
}

/** Barra del possesso: ciano per la casa, magenta per gli ospiti. */
@Composable
private fun PossessoBar(casa: Int) {
    val c = casa.coerceIn(1, 99)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("$c%", color = AC.Neon, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, modifier = Modifier.width(40.dp))
        Row(Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp))) {
            Box(Modifier.weight(c.toFloat()).fillMaxHeight().background(AC.Neon))
            Box(Modifier.weight((100 - c).toFloat()).fillMaxHeight().background(AC.NeonPink))
        }
        Text("${100 - c}%", color = AC.NeonPink, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp,
            textAlign = TextAlign.End, modifier = Modifier.width(40.dp))
    }
}

/** Fascia gialla del gol, come in TV. */
@Composable
private fun GolBanner(testo: String, minuto: Int) {
    Box(
        Modifier.fillMaxWidth().background(AC.GoalBanner, RoundedCornerShape(4.dp)).padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("$testo (${it.androcalcio.engine.etichettaMinuto(minuto)}')", color = AC.Night, fontWeight = FontWeight.Black, fontSize = 15.sp,
            maxLines = 2, textAlign = TextAlign.Center)
    }
}

/** Velocità e comandi: due righe col telefono dritto, una sola col telefono steso. */
@Composable
private fun RigaODue(unica: Boolean, prima: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit, dopo: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    if (unica) Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) { prima(); dopo() }
    else {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) { prima() }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { dopo() }
    }
}

/** Pulsante della barra comandi: icona sopra, scritta sotto, bordo ciano se attivo. */
@Composable
private fun NeonTile(label: String, icon: ImageVector, on: Boolean, modifier: Modifier = Modifier,
                     enabled: Boolean = true, glifo: String? = null, colore: Color? = null, onClick: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    val col = colore ?: if (!enabled) AC.TextDim else if (on) AC.Neon else Color.White
    Column(
        modifier.clip(shape).background(Brush.verticalGradient(listOf(AC.NightHi, AC.Night)))
            .border(1.5.dp, if (on) AC.Neon else AC.Neon.copy(alpha = 0.3f), shape)
            .clickable(enabled = enabled, onClick = onClick).padding(vertical = if (schermoBasso()) 3.dp else 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (glifo != null) Text(glifo, color = col, fontSize = 18.sp, fontWeight = FontWeight.Black)
        else Icon(icon, contentDescription = label, tint = col)
        Text(label.uppercase(), color = col, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
    }
}

/** Statistiche della partita su carta bianca. */
@Composable
internal fun StatPanel(
    tiriCasa: Int, tiriOspiti: Int, possesso: Int,
    extraCasa: it.androcalcio.engine.StatExtra? = null, extraOspiti: it.androcalcio.engine.StatExtra? = null
) {
    PaperPanel(Modifier.fillMaxWidth()) {
        val righe = buildList {
            add("Tiri" to "$tiriCasa - $tiriOspiti")
            add("Possesso" to "$possesso% - ${100 - possesso}%")
            if (extraCasa != null && extraOspiti != null) {
                add("Falli" to "${extraCasa.falli} - ${extraOspiti.falli}")
                add("Angoli" to "${extraCasa.angoli} - ${extraOspiti.angoli}")
                add("Fuorigioco" to "${extraCasa.fuorigioco} - ${extraOspiti.fuorigioco}")
                add("Passaggi" to "${extraCasa.passaggi} - ${extraOspiti.passaggi}")
                add("Precisione" to "${extraCasa.precisione}% - ${extraOspiti.precisione}%")
                add("Duelli vinti" to "${extraCasa.duelliVinti} - ${extraOspiti.duelliVinti}")
                add("Km percorsi" to "%.1f - %.1f".format(extraCasa.km, extraOspiti.km))
            }
        }
        righe.forEachIndexed { i, (k, v) ->
            PaperRow(i) {
                Text(k, Modifier.weight(1f), color = AC.PaperText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(v, color = AC.ColBlue, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

/** Ruolo dettagliato del giocatore (DC, TS, MED...) o, se manca, la lettera del reparto. */
private fun posTxt(p: Player) = p.pos.ifEmpty { p.role }

/** Affinità % del giocatore con un ruolo dettagliato; null se non è tra i suoi ruoli. */
private fun affinita(p: Player, ruolo: String): Int? = when {
    ruolo.isEmpty() -> null
    p.pos == ruolo -> 100
    p.sec2 == ruolo -> p.aff2
    p.sec3 == ruolo -> p.aff3
    p.sec4 == ruolo -> p.aff4
    else -> it.androcalcio.engine.RuoliExtra.affinita(p, ruolo)
}

private fun reparto(r: String) = when (r) { "P" -> "portiere"; "D" -> "difensore"; "C" -> "centrocampista"; else -> "attaccante" }

/**
 * Cambi in un colpo d'occhio: a sinistra chi è in campo (energia a barra), a destra la panchina.
 * In alto il cambio consigliato (il più stanco con il miglior sostituto) applicabile con un tocco.
 * Toccando chi esce, la panchina si ordina e si colora per compatibilità col suo ruolo.
 */
@Composable
private fun SubDialog(
    xi: List<Player>, bench: List<Player>, energy: (Player) -> Int, ammoniti: Set<Long>,
    /** Infortunati di oggi (26/12) e, se è un cambio per infortunio, chi deve uscire. */
    referti: (Long) -> it.androcalcio.engine.InfortunioLive.Referto? = { null }, esce: Player? = null,
    onDone: (Player?, Player?) -> Unit
) {
    var out by remember { mutableStateOf<Player?>(esce?.let { e -> xi.firstOrNull { it.id == e.id } }) }
    val basso = schermoBasso()
    var inP by remember { mutableStateOf<Player?>(null) }
    fun compat(p: Player, o: Player): Int = affinita(p, TacticalRoles.assigned(o)) ?: if (p.role == o.role) 60 else 0
    fun ordina(o: Player) = bench.sortedWith(compareByDescending<Player> { compat(it, o) }.thenByDescending { it.overall })
    // Consiglio del vice: il più stanco (non portiere) e il suo miglior sostituto compatibile
    // 26/12: prima di tutti chi gioca infortunato; e niente consiglio se nessuno è davvero stanco (consigliava cambi al 98% di energia)
    val stanco = xi.firstOrNull { referti(it.id) != null } ?: xi.filter { it.role != "P" }.minByOrNull { energy(it) - if (it.id in ammoniti) 8 else 0 }?.takeIf { energy(it) - (if (it.id in ammoniti) 8 else 0) < 85 }
    val sostituto = stanco?.let { s -> ordina(s).firstOrNull { compat(it, s) >= 60 } }
    val o = out
    AlertDialog(
        onDismissRequest = { onDone(null, null) },
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxWidth(0.96f),
        title = { Text(if (esce != null) "CHI ENTRA AL SUO POSTO?" else "CAMBI · partita in pausa (riparte con Riprendi)", fontWeight = FontWeight.ExtraBold, fontSize = if (basso) 13.sp else 16.sp, maxLines = if (basso) 1 else 2) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (stanco != null && sostituto != null && o == null) {
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(AC.Accent.copy(alpha = 0.18f))
                        .clickable { onDone(stanco, sostituto) }.padding(8.dp)) {
                        Text("⚡ CAMBIO CONSIGLIATO (tocca per farlo)", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = AC.Accent)
                        Text("Esce ${stanco.name} (${energy(stanco)}%) → entra ${sostituto.name} (${posTxt(sostituto)}, ${compat(sostituto, stanco)}%)",
                            fontSize = 13.sp, color = AC.Text, fontWeight = FontWeight.Bold)
                    }
                }
                Text(if (o == null) "1) Tocca chi esce a sinistra" else "2) Tocca chi entra a destra: verde = adatto al ruolo di ${o.name}",
                    fontSize = 12.sp, color = AC.TextDim)
                Row(Modifier.fillMaxWidth().heightIn(max = 400.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        item { Text("IN CAMPO", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = AC.Ok) }
                        items(xi) { p ->
                            val e = energy(p)
                            val sel = p == o
                            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp))
                                .background(if (sel) AC.Danger.copy(alpha = 0.35f) else AC.Surface)
                                .let { q -> referti(p.id)?.let { r -> q.border(2.dp, coloreGravita(r.gravita), RoundedCornerShape(4.dp)) } ?: q }
                                .clickable(enabled = esce == null) { out = if (sel) null else p; inP = null }.padding(5.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    it.androcalcio.ui.components.RuoloChip(p.role, posTxt(p))
                                    Text(" ${p.name}", fontSize = 12.sp, color = AC.Text, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                                Row(Modifier.fillMaxWidth().padding(top = 2.dp).height(5.dp).clip(RoundedCornerShape(3.dp)).background(Color(0x33FFFFFF))) {
                                    Box(Modifier.weight(e.coerceIn(1, 100).toFloat()).fillMaxHeight()
                                        .background(if (e < 80) AC.Danger else if (e < 90) AC.Warn else AC.Ok))
                                    if (e < 100) Box(Modifier.weight((100 - e).toFloat()).fillMaxHeight())
                                }
                                referti(p.id)?.let { r -> Text("🩹 INFORTUNATO · ${r.gravita.nome}", fontSize = 11.sp, color = coloreGravita(r.gravita), fontWeight = FontWeight.ExtraBold)
                                    Text(r.testo, fontSize = 10.sp, color = AC.Text) }
                                Text("liv ${p.overall} · energia $e%" + if (p.id in ammoniti) " · 🟨" else "", fontSize = 10.sp, color = AC.TextDim)
                            }
                        }
                    }
                    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        item { Text("PANCHINA", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = AC.Warn) }
                        items(if (o == null) bench.sortedBy { it.role } else ordina(o)) { p ->
                            val c = o?.let { compat(p, it) }
                            val sel = p == inP
                            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp))
                                .background(when { sel -> AC.Ok.copy(alpha = 0.4f); c != null && c >= 80 -> AC.Ok.copy(alpha = 0.15f); else -> AC.Surface })
                                .clickable(enabled = o != null) { inP = p }.padding(5.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    it.androcalcio.ui.components.RuoloChip(p.role, posTxt(p))
                                    Text(" ${p.name}", fontSize = 12.sp, color = AC.Text, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                                Text("liv ${p.overall} · cond ${p.condition}%" + (c?.let { " · ${it}%" } ?: ""), fontSize = 10.sp,
                                    color = when { c == null -> AC.TextDim; c >= 80 -> AC.Ok; c >= 50 -> AC.Warn; else -> AC.Danger })
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            PcAction(onClick = { onDone(out, inP) }, enabled = out != null && inP != null) {
                Text(if (out != null && inP != null) "⇄ ${out!!.name} → ${inP!!.name}" else "Conferma cambio", maxLines = 1)
            }
        },
        dismissButton = { TextButton(onClick = { onDone(null, null) }) { Text("Chiudi") } }
    )
}


/** Scritta del pubblico vivo (cori, "OOOH!", "FUORI!"...) sopra il campo, come uno striscione che compare. */
@Composable
private fun ScrittaTifo(testo: String, modifier: Modifier = Modifier) {
    Text(testo, color = Color(0xFFFFE066), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold,
        modifier = modifier.background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp)).padding(horizontal = 10.dp, vertical = 2.dp))
}

/** Activity che ospita la schermata (serve per girare lo schermo e nascondere le barre). */
private fun android.content.Context.attivita(): android.app.Activity? {
    var c: android.content.Context? = this
    while (c is android.content.ContextWrapper) { if (c is android.app.Activity) return c; c = c.baseContext }
    return null
}
