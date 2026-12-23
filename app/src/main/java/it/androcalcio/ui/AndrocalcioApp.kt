package it.androcalcio.ui

import it.androcalcio.engine.Infortuni
import it.androcalcio.ui.components.Stelle
import android.app.Activity

import it.androcalcio.ui.components.PcAction
import it.androcalcio.ui.components.bevel
import it.androcalcio.ui.components.PcChip

import it.androcalcio.engine.PremioPartita
import it.androcalcio.engine.DefLine
import it.androcalcio.engine.Pressing
import it.androcalcio.engine.TacticalRoles
import it.androcalcio.engine.TrainingPlan
import it.androcalcio.engine.Formation
import it.androcalcio.engine.Lineup
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.AccountCircle
import it.androcalcio.ui.components.PcIconBadge
import it.androcalcio.ui.components.FlagBox
import it.androcalcio.ui.theme.PcTitle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.AlertDialog
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import it.androcalcio.ui.components.Text
import it.androcalcio.ui.components.maiuscolo
import it.androcalcio.ui.components.dimAdattiva
import it.androcalcio.ui.components.dimParola
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import it.androcalcio.engine.standings
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import it.androcalcio.AndrocalcioViewModel
import it.androcalcio.data.Movimento
import it.androcalcio.engine.Stadium
import it.androcalcio.engine.Sponsorship
import it.androcalcio.engine.AllStar
import it.androcalcio.engine.Strutture
import it.androcalcio.engine.Insurance
import it.androcalcio.data.Player
import it.androcalcio.data.Team
import it.androcalcio.engine.Progression
import it.androcalcio.ui.components.Crest
import it.androcalcio.ui.components.GlassCard
import it.androcalcio.ui.components.PcButton
import it.androcalcio.ui.components.PaperRow
import it.androcalcio.ui.components.HeadCell
import it.androcalcio.ui.components.PaperPanel
import it.androcalcio.ui.components.SectionTitle
import it.androcalcio.ui.components.StatChip
import it.androcalcio.ui.components.money
import it.androcalcio.ui.theme.AC
import androidx.compose.foundation.layout.Spacer
import it.androcalcio.engine.Bilancio
import it.androcalcio.engine.Mutui

enum class Screen(val label: String, val icon: ImageVector, val desc: String, val tint: Color) {
    HOME("Home", Icons.Filled.Home, "", Color(0xFF3F6FD8)),
    ROSA("Rosa", Icons.Filled.Person, "Giocatori e valori", Color(0xFF2F8F4E)),
    TATTICA("Tattica", Icons.Filled.Place, "Undici, ruoli e campo", Color(0xFF3AA35B)),
    AVVERSARIO("Avversario", Icons.Filled.Search, "Prossimo rivale e assistente", Color(0xFFC0392B)),
    PARTITA("Partita", Icons.Filled.PlayArrow, "Simulazione 2D", Color(0xFFE08A12)),
    MERCATO("Mercato", Icons.Filled.ShoppingCart, "Acquisti e cessioni", Color(0xFFD4A017)),
    VIVAIO("Vivaio", Icons.Filled.Face, "Giovani e scouting", Color(0xFF4CAF50)),
    SQUADRE("Squadre", Icons.Filled.Refresh, "Elenco squadre", Color(0xFF5B6BC8)),
    CALENDARIO("Calendario", Icons.Filled.DateRange, "Giornate e risultati", Color(0xFF2E86C1)),
    FINANZE("Finanze", Icons.Filled.AccountBox, "Bilancio e sponsor", Color(0xFF1E9E7A)),
    DIRIGENZA("Dirigenza", Icons.Filled.AccountBox, "Fiducia, tifosi, fondi", Color(0xFFB9770E)),
    STAFF("Staff", Icons.Filled.AccountCircle, "Allenatori e preparatori", Color(0xFF8E5BC8)),
    STATISTICHE("Statistiche", Icons.Filled.List, "Marcatori e portieri", Color(0xFF2874A6)),
    NAZIONALI("Nazionali", Icons.Filled.Star, "Convocazioni e tornei", Color(0xFF8E44AD)),
    EDITOR("Editor", Icons.Filled.Edit, "Modifica i dati", Color(0xFF7F8C8D)),
    SALVATAGGI("Salvataggi", Icons.Filled.Done, "Salva e carica la partita", Color(0xFF16A085)),
    ALBO("Albo d'oro", Icons.Filled.Star, "Campioni per stagione", Color(0xFFC9A227)),
    STRUTTURE("Stadio e centro", Icons.Filled.Build, "Migliorie, cantieri, ritorni", Color(0xFF00897B)),
    STADIO("Stadio", Icons.Filled.Home, "Nome, settori, prezzi, atmosfera", Color(0xFF00695C)),
    MAGLIE("Maglie", Icons.Filled.Star, "Divise, sponsor tecnico, vendite", Color(0xFFC62828)),
    EUROPA("Coppe europee", Icons.Filled.Star, "Sorteggi, gironi, tabellone", Color(0xFF283593)),
    CAMPIONATI("Campionati e coppe", Icons.Filled.List, "Classifiche, risultati, marcatori, tabelloni", Color(0xFF0A1A6B)),
    SUDAMERICA("Coppe sudamericane", Icons.Filled.Star, "Sorteggi, gironi, tabellone", Color(0xFF2E7D32)),
    RELAZIONI("Stampa", Icons.Filled.Person, "Conferenze, colloqui, psicologo", Color(0xFFAD1457)),
    COMMERCIALE("Marketing", Icons.Filled.ShoppingCart, "Sponsor e marketing", Color(0xFFEF6C00)),
    OBIETTIVI("Obiettivi", Icons.Filled.Done, "Dirigenza, premi, trofei", Color(0xFF6A1B9A)),
    GIORNALE("Giornale", Icons.Filled.List, "Pagelle, meteo, xG", Color(0xFF455A64)),
    PRESTITI("Prestiti", Icons.Filled.Refresh, "Finestre e prestiti", Color(0xFF1565C0)),
    SOCIETA("Società", Icons.Filled.Person, "Disciplina, scambi, storia", Color(0xFF00838F)),
    OPZIONI("Opzioni", Icons.Filled.Settings, "Difficoltà e velocità", Color(0xFF607D8B)),
    POSTA("Messaggi", Icons.Filled.Email, "Eventi e avvisi", Color(0xFF3F6FD8)),
    PREPARATORI("Preparatori", Icons.Filled.Person, "Attività per giocatore", Color(0xFFC0392B)),
    FISIO("Fisioterapisti", Icons.Filled.Add, "Infermeria e rischi", Color(0xFFD32F2F)),
    GIARDINIERE("Giardiniere", Icons.Filled.Build, "Campo e cantieri", Color(0xFF5BA83A)),
    ANALISTA("Analista video", Icons.Filled.Search, "Ultima partita e avversario", Color(0xFFC9A227)),
    PSICOLOGO("Psicologo", Icons.Filled.Face, "Problemi, mentalità, report", Color(0xFF00897B)),
    TIFOSERIE("Tifoserie", Icons.Filled.Star, "Curva, rivalità, scioperi", Color(0xFFB9770E)),
    ALLENAMENTO("Allenamento", Icons.Filled.Refresh, "Focus, fondamentali, parametri", Color(0xFF2F8F4E)),
    ARCHIVIO("Centro scouting", Icons.Filled.Search, "Osservatori, rapporti con voto, ricerca", Color(0xFF8E5BC8)),
    PRO("Centro Pro", Icons.Filled.Star, "Dati, fair play, giovani, promesse, eventi", Color(0xFF1565C0)),
    GUIDA("Guida", Icons.Filled.Info, "Come si gioca, sezione per sezione", Color(0xFF546E7A)),
    PROFILO("Profilo allenatore", Icons.Filled.AccountCircle, "Carriera, titoli, cerca lavoro", Color(0xFF37474F)),
    EDITOR_CARRIERA("Editor in carriera", Icons.Filled.Edit, "Morale, cure, svincoli, strutture", Color(0xFF616161))
}

private val bottomTabs = listOf(
    Screen.HOME, Screen.ROSA, Screen.PARTITA, Screen.MERCATO, Screen.VIVAIO
)

@Composable
private fun AndrocalcioContenuto(vm: AndrocalcioViewModel) {
    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
    var menuAperto by rememberSaveable { mutableStateOf(false) }
    // Tablet e schermi larghi: menu sempre visibile e contenuto centrato
    val larga = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= 720
    val teams by vm.teams.collectAsStateWithLifecycle()
    // Gli All Star esistono solo per le amichevoli: non compaiono in carriera, vivai, scouting, mercato, squadre e statistiche
    val teamsReali = remember(teams) { teams.filter { !AllStar.isAllStar(it) } }
    val team by vm.selectedTeam.collectAsStateWithLifecycle()
    val players by vm.players.collectAsStateWithLifecycle()
    val matches by vm.matches.collectAsStateWithLifecycle()
    val cupMatches by vm.cupMatches.collectAsStateWithLifecycle()
    val friendlyMatches by vm.friendlyMatches.collectAsStateWithLifecycle()
    val season by vm.season.collectAsStateWithLifecycle()
    val globalNotice by vm.notice.collectAsStateWithLifecycle()

    UltimoErroreDialog()
    val caricamento by vm.caricamentoDati.collectAsStateWithLifecycle()
    if (caricamento) {
        // Blocca ogni tocco finché il database non è pronto
        androidx.compose.ui.window.Dialog(
            onDismissRequest = {},
            properties = androidx.compose.ui.window.DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                androidx.compose.material3.CircularProgressIndicator()
                Text("Caricamento dei dati…", color = androidx.compose.ui.graphics.Color.White)
            }
        }
    }
    val attesa by vm.attesa.collectAsStateWithLifecycle()
    attesa?.let { testo ->
        // Simulazione in sottofondo (Marco 20/12): l'app non si blocca, ma non si tocca finché non ha finito
        androidx.compose.ui.window.Dialog(
            onDismissRequest = {},
            properties = androidx.compose.ui.window.DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                androidx.compose.material3.CircularProgressIndicator()
                Text(testo, color = androidx.compose.ui.graphics.Color.White)
                Text("Si giocano anche gli altri campionati: può volerci qualche secondo.", color = androidx.compose.ui.graphics.Color.White, fontSize = 11.sp)
            }
        }
    }
    val ask by vm.askStartup.collectAsStateWithLifecycle()
    if (ask) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Quali dati vuoi usare?") },
            text = { Text("Nuova carriera: hai una copia personalizzata dei dati. Quale vuoi usare?") },
            confirmButton = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PcAction(onClick = { vm.chooseStartup(0) }, modifier = Modifier.fillMaxWidth()) { Text("Personalizzati") }
                    PcAction(onClick = { vm.chooseStartup(1) }, modifier = Modifier.fillMaxWidth()) { Text("Predefiniti") }
                }
            }
        )
    }

    if (globalNotice != null && screen != Screen.VIVAIO && screen != Screen.EDITOR) {
        AlertDialog(
            onDismissRequest = { vm.clearNotice() },
            title = { Text("Androcalcio") },
            text = { Text(globalNotice ?: "") },
            confirmButton = { TextButton(onClick = { vm.clearNotice() }) { Text("OK") } }
        )
    }

    val presidente by vm.presidente.collectAsStateWithLifecycle()
    presidente?.let { msg ->
        AlertDialog(
            onDismissRequest = { vm.chiudiPresidente() },
            title = { Text("Il presidente") },
            text = { Text(msg) },
            confirmButton = {
                TextButton(onClick = { vm.chiudiPresidente(); screen = Screen.CALENDARIO }) { Text("Fissa le amichevoli") }
            },
            dismissButton = { TextButton(onClick = { vm.chiudiPresidente(); screen = Screen.HOME }) { Text("Salta le amichevoli") } }
        )
    }
    val fineStagione by vm.fine.collectAsStateWithLifecycle()
    val activity = LocalContext.current as? Activity
    // Festa scudetto (22/12): giro di campo prima delle classifiche, solo se hai vinto la massima serie
    var festaVista by rememberSaveable { mutableStateOf("") }
    val scudetto = fineStagione?.let { f -> f.divisioni.firstOrNull()?.takeIf { d -> d.righe.firstOrNull()?.let { r -> r.mia && r.posizione == 1 } == true }?.let { d -> d.nome to f.stagione } }
    val squadraFesta by vm.selectedTeam.collectAsStateWithLifecycle()
    if (scudetto != null && festaVista != scudetto.second && squadraFesta != null)
        FestaScudetto(squadraFesta!!, scudetto.first, scudetto.second) { festaVista = scudetto.second }
    else fineStagione?.let { f ->
        FineStagioneDialog(f,
            onSalvaEsci = { vm.salvaEEsci { activity?.finishAffinity() } },
            onNuovo = { vm.nuovoCampionato() }) { vm.chiudiFine() }
    }

    val clubNow by vm.club.collectAsStateWithLifecycle()
    if (clubNow.esonero && screen != Screen.DIRIGENZA) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Esonerato") },
            text = { Text("La dirigenza ti ha esonerato. Scegli una delle offerte di panchina.") },
            confirmButton = { TextButton(onClick = { screen = Screen.DIRIGENZA }) { Text("Vedi offerte") } }
        )
    }
    val ev by vm.evento.collectAsStateWithLifecycle()
    ev?.let { e ->
        AlertDialog(
            onDismissRequest = {},
            title = { Text(e.titolo) },
            text = { if (it.androcalcio.engine.Biagio.trova(e.imprevistoId) != null) it.androcalcio.ui.components.BiagioRacconta(e.testo) else Text(e.testo) },
            confirmButton = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    e.scelte.forEach { c ->
                        PcAction(onClick = { vm.scegli(e, c) }, modifier = Modifier.fillMaxWidth()) { Text(c.label) }
                        if (e.mostraEffetti) {
                            fun segno(n: Int) = if (n > 0) "+$n" else "$n"
                            Text("Morale dei due ${segno(c.morale)} · clima spogliatoio ${segno(c.clima)}", fontSize = 12.sp)
                            if (c.multaPct > 0) Text("Multa: ${c.multaPct}% dello stipendio a testa", fontSize = 12.sp)
                        }
                    }
                }
            }
        )
    }
    val started by vm.started.collectAsStateWithLifecycle()
    if (!started && teams.isNotEmpty()) {
        val info by vm.teamInfo.collectAsStateWithLifecycle()
        NuovaPartitaScreen(teamsReali, info, vm.nomeAllenatoreSalvato()) { t, nome, cognome, staff -> vm.startGame(t, nome, cognome, staff); screen = Screen.HOME }
        return
    }

    BackHandler(enabled = screen != Screen.HOME) { screen = Screen.HOME }
    // Biagio in Home: le parole si aggiornano a ogni ritorno in Home e dopo ogni scelta
    var paroleBiagio by remember { mutableStateOf<AndrocalcioViewModel.ParoleBiagio?>(null) }
    LaunchedEffect(screen, ev, team?.id, team?.budget) { if (screen == Screen.HOME) paroleBiagio = vm.paroleBiagio() }

    // CONTINUA, sempre visibile in ogni schermata come in Football Manager: nei giorni liberi passa al giorno dopo,
    // nel giorno della partita porta alla schermata Partita
    val giornoGlobale by vm.giorno.collectAsStateWithLifecycle()
    val inDiretta by vm.live.collectAsStateWithLifecycle()

    // Potenziale stimato dal tuo staff (vice per i tuoi, scout per gli altri): serve alle stelle vuote delle liste
    val rapportiStelle by vm.reports.collectAsStateWithLifecycle()
    val staffStelle by vm.staff.collectAsStateWithLifecycle()
    val potenzialeStimato: (Player) -> Int? = remember(rapportiStelle, staffStelle, team) {
        val obs = rapportiStelle.associate { it.playerId to it.observations }
        val vice = staffStelle.firstOrNull { s -> s.role == it.androcalcio.engine.Staffing.ASSISTENTE }?.skill
        val me = team
        ({ p: Player -> if (me == null) null else it.androcalcio.engine.Conoscenza.potenzialeMezze(p, p.teamId == me.id, vice, me.scoutSkill, obs[p.id] ?: 0) })
    }

    val scalaScouting = remember(players) { it.androcalcio.engine.Scouting.scala(players) }
    androidx.compose.runtime.CompositionLocalProvider(it.androcalcio.ui.components.LocalPotenzialeStimato provides potenzialeStimato,
        LocalScalaScouting provides scalaScouting,
        it.androcalcio.ui.components.LocalParoleBiagio provides paroleBiagio) {
    Scaffold(
        containerColor = AC.Bg,
        bottomBar = {
            val g = giornoGlobale
            if (inDiretta == null) {
                val libero = g != null && g.prossima != null && !g.giornoPartita
                val haPartita = g != null && g.prossima != null
                val testo = when {
                    libero && g!!.giorniMancanti == 1 -> "CONTINUA ▶ partita"
                    libero -> "CONTINUA ▶ prossimo evento"
                    haPartita -> "CONTINUA ▶ vai alla partita"
                    else -> "CONTINUA ▶ calendario"
                }
                Box(
                    Modifier.fillMaxWidth().background(Color.Black.copy(alpha = 0.55f))
                        .padding(horizontal = 10.dp, vertical = 6.dp).navigationBarsPadding()
                ) {
                    val nonLetti = vm.posta.collectAsStateWithLifecycle().value.count { !it.letto }
                    val apriCerca = LocalApriCerca.current
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PcButton("🔍", { apriCerca() }, Modifier)
                        if (nonLetti > 0) PcButton("✉ $nonLetti", { screen = Screen.POSTA }, Modifier)
                        PcButton(testo, {
                            when {
                                libero -> vm.continuaGiorno()
                                haPartita -> screen = Screen.PARTITA
                                else -> screen = Screen.CALENDARIO
                            }
                        }, Modifier.weight(1f), main = true)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().let { m ->
                if (AC.tema == 3) m.marmo()
                else m.background(
                    if (AC.pc7) androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(Color(0xFF4652B8), Color(0xFF2A3A8C), Color(0xFF1B2461)))
                    else androidx.compose.ui.graphics.Brush.verticalGradient(listOf(AC.Bg, AC.Surface)))
            }
        ) {
        if (inDiretta == null || !SchermoPartita.intero) HeaderBar(team, season, screen)
        // Notizie in alto: avviso lampeggiante finché non le leggi (non in partita e non nella casella stessa)
        run {
            val msgs = vm.posta.collectAsStateWithLifecycle().value
            val nuovi = msgs.filter { !it.letto }
            if (nuovi.isNotEmpty() && screen != Screen.POSTA && inDiretta == null) {
                val ultimo = nuovi.last()
                val lampo by androidx.compose.animation.core.rememberInfiniteTransition(label = "notizie").animateFloat(
                    0.55f, 1f, androidx.compose.animation.core.infiniteRepeatable(
                        androidx.compose.animation.core.tween(700), androidx.compose.animation.core.RepeatMode.Reverse), label = "a")
                Row(Modifier.fillMaxWidth().background(coloreCategoria(ultimo.cat).copy(alpha = lampo))
                    .clickable { screen = Screen.POSTA }.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("📩 ${nuovi.size}", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    Text("  ${ultimo.testo}", Modifier.weight(1f), color = Color.White, fontSize = 12.sp, maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    Text("LEGGI ▸", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                }
            }
        }
        Row(Modifier.weight(1f)) {
        Box(Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.widthIn(max = 1400.dp).fillMaxSize()) {
            val liveInfo by vm.live.collectAsStateWithLifecycle()
            val li = liveInfo
            if (li != null && li.testo && !li.m.finished) SimulaTestoScreen(li, vm) else if (li != null) LiveMatchScreen(li, vm) { screen = Screen.PARTITA } else when (screen) {
                Screen.HOME -> {
                    val tm = team
                    val amichevoli by vm.friendlyMatches.collectAsStateWithLifecycle()
                    val nextGara = if (tm == null) null else it.androcalcio.engine.Turni.prossima(
                        matches + cupMatches, tm.id, it.androcalcio.engine.Cup.superKey(tm.nazione))
                    // Prima della 1ª giornata, se ci sono amichevoli da giocare, la prossima partita è l'amichevole
                    val iniziato = matches.any { m -> m.played && !it.androcalcio.engine.Cup.isCup(m.round) }
                    val nextAm = if (iniziato) null else amichevoli.filter { !it.played }.minByOrNull { it.round }
                    val next = nextAm ?: nextGara
                    val oppId = next?.let { if (it.homeTeamId == tm?.id) it.awayTeamId else it.homeTeamId }
                    val exHome by vm.extra.collectAsStateWithLifecycle()
                    androidx.compose.runtime.LaunchedEffect(next?.id) { vm.aggiornaExtra() }
                    HomeScreen(team, players, season, next, teams.firstOrNull { it.id == oppId }, { screen = it }, teams, matches, exHome.meteo, exHome.meteoPartita)
                    AggiornamentoAvvio()
                    // Presidente nei momenti chiave (non insieme al benvenuto di inizio carriera)
                    val momento by vm.momentoPresidente.collectAsStateWithLifecycle()
                    LaunchedEffect(team?.id, matches.count { it.played }) { vm.controllaMomentoPresidente() }
                    val mom = momento
                    if (mom != null && presidente == null && tm != null)
                        PresidenteMomentoDialog(mom, "Il presidente", Color(tm.colorPrimary.toInt())) { vm.chiudiMomentoPresidente() }
                    // Staff: infortunio grave (medico) o osservatore rientrato; solo quando il presidente non parla
                    val momStaff by vm.momentoStaff.collectAsStateWithLifecycle()
                    LaunchedEffect(team?.id, matches.count { it.played }, momento == null) { if (momento == null) vm.controllaMomentoStaff() }
                    val ms = momStaff
                    if (ms != null && mom == null && presidente == null && tm != null) StaffMomentoDialog(ms) { vm.chiudiMomentoStaff() }
                }
                Screen.STRUTTURE -> {
                    val mig by vm.migliorie.collectAsStateWithLifecycle()
                    LaunchedEffect(team?.id) { vm.aggiornaMigliorie() }
                    // Anche nella vista del tuo stadio i cartelloni hanno i tuoi sponsor (non quelli dell'ultima trasferta)
                    val cartMiei by vm.cartelloni.collectAsStateWithLifecycle()
                    CartelliCampo.nomi = it.androcalcio.engine.Cartelloni.nomiCampo(cartMiei.dati, cartMiei.anno, cartMiei.sponsor)
                    CartelliCampo.lcd = cartMiei.lcd
                    MigliorieScreen(team, mig, { vm.organizzaEvento(it) }, { vm.compraMacchinario(it) }) { vm.avviaMiglioria(it) }
                }
                Screen.EUROPA -> {
                    val eu by vm.europa.collectAsStateWithLifecycle()
                    LaunchedEffect(team?.id, matches.size, cupMatches.size) { vm.aggiornaEuropa() }
                    EuropaScreen(eu, teams, team?.id ?: 0L)
                }
                Screen.SUDAMERICA -> {
                    val eu by vm.europa.collectAsStateWithLifecycle()
                    LaunchedEffect(team?.id, matches.size, cupMatches.size) { vm.aggiornaEuropa() }
                    EuropaScreen(eu, teams, team?.id ?: 0L, sud = true)
                }
                Screen.STADIO -> {
                    val sta by vm.stadio.collectAsStateWithLifecycle()
                    val cart by vm.cartelloni.collectAsStateWithLifecycle()
                    LaunchedEffect(team?.id) { vm.aggiornaStadio(); vm.preparaCartelloni() }
                    StadioScreen(sta, { vm.setNomeStadio(it) }, { vm.setColoreStadio(it) }, { s, p -> vm.setPrezzo(s, p) },
                        { screen = Screen.STRUTTURE }, cart, { vm.accettaCartellone(it) })
                }
                Screen.MAGLIE -> {
                    val mg by vm.maglie.collectAsStateWithLifecycle()
                    LaunchedEffect(team?.id, season) { vm.aggiornaMaglie() }
                    MaglieScreen(mg, { vm.tieniMaglie() }, { vm.scegliMaglie(it) }, { vm.setPrezzoMaglie(it) })
                }
                Screen.SOCIETA -> {
                    val soc by vm.societa.collectAsStateWithLifecycle()
                    val tuttiG by vm.allPlayers.collectAsStateWithLifecycle()
                    LaunchedEffect(team?.id, players.size) { vm.aggiornaSocieta() }
                    SocietaScreen(team, teams, players, tuttiG, soc, { r, ok -> vm.rispondiRichiesta(r, ok) }, { m, l, c -> vm.proponiScambio(m, l, c) }, { vm.riposoAutomatico() }, { vm.chiediAlCapitano() })
                }
                Screen.OPZIONI -> {
                    val op by vm.opzioni.collectAsStateWithLifecycle()
                    val prof by vm.profilo.collectAsStateWithLifecycle()
                    val testo by vm.testoPct.collectAsStateWithLifecycle()
                    OpzioniScreen(op, { vm.setDifficolta(it) }, { vm.setVelocita(it) }, prof, { vm.setProfilo(it) },
                        testo, { vm.setTesto(it) }, { vm.apriTutorial() },
                        vm.risparmio.collectAsStateWithLifecycle().value, { vm.setRisparmio(it) },
                        vm.temaNero.collectAsStateWithLifecycle().value, { vm.setTemaNero(it) }, { vm.setSuoni(it) }, { vm.setMusicaMenu(it) })
                }
                Screen.RELAZIONI -> {
                    val ex by vm.extra.collectAsStateWithLifecycle()
                    LaunchedEffect(team?.id, players.size) { vm.aggiornaExtra() }
                    RelazioniScreen(ex, players, { vm.rispondiConferenza(it) }, { id, t -> vm.colloquio(id, t) }, { screen = Screen.PSICOLOGO })
                }
                Screen.COMMERCIALE -> {
                    val ex by vm.extra.collectAsStateWithLifecycle()
                    val cl by vm.club.collectAsStateWithLifecycle()
                    LaunchedEffect(team?.id) { vm.aggiornaExtra() }
                    LaunchedEffect(team?.id) { vm.caricaIniziative() }
                    val ini by vm.iniziative.collectAsStateWithLifecycle()
                    var studioGrafico by rememberSaveable { mutableStateOf(false) }
                    if (studioGrafico) EditorMaglie(vm, team, studio = true) { studioGrafico = false }
                    else CommercialeScreen(ex, cl, { vm.setMarketing(it); vm.caricaIniziative() }, { vm.cercaSponsor() }, { vm.acceptSponsor(it) }, { s, p -> vm.setPrezzo(s, p) }) {
                        // Marco 20/12: lo studio grafico delle maglie sta qui, non nell'Editor
                        PcAction(onClick = { studioGrafico = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("🎨 Studio grafico: disegna le tue maglie (a pagamento, alza la qualità)")
                        }
                        val tvUi by vm.tv.collectAsStateWithLifecycle()
                        androidx.compose.runtime.LaunchedEffect(team?.id) { vm.caricaTv() }
                        DirittiTvSezione(tvUi, { vm.firmaTv(it) }, { vm.trattaTv(it) })
                        val cartSpot by vm.cartelloni.collectAsStateWithLifecycle(); val scelteSpot by vm.spotScelte.collectAsStateWithLifecycle()
                        SezioneSpot(it.androcalcio.engine.Cartelloni.nomiCampo(cartSpot.dati, cartSpot.anno, cartSpot.sponsor), scelteSpot) { n, s -> vm.scegliSpot(n, s) }
                        SezioneIniziative(it.androcalcio.engine.IdeeStaff.Ruolo.MARKETING, ini, players, azioniIniziative(vm))
                    }
                }
                Screen.PRO -> CentroProScreen(vm) { screen = it }
                Screen.OBIETTIVI -> {
                    val ex by vm.extra.collectAsStateWithLifecycle()
                    val cl by vm.club.collectAsStateWithLifecycle()
                    LaunchedEffect(team?.id) { vm.aggiornaExtra() }
                    ObiettiviScreen(ex, cl, vm.posizioneOggi.collectAsStateWithLifecycle().value)
                }
                Screen.PREPARATORI -> {
                    LaunchedEffect(Unit) { vm.caricaTendenze() }
                    SchedaPreparatori(vm.staff.collectAsStateWithLifecycle().value, players, giornoGlobale, { screen = Screen.STAFF },
                        vm.training.collectAsStateWithLifecycle().value, vm.tendenze.collectAsStateWithLifecycle().value,
                        vm.tendenzeFM.collectAsStateWithLifecycle().value)
                }
                Screen.ANALISTA -> {
                    val consigli by vm.assistantAdvice.collectAsStateWithLifecycle()
                    val ex by vm.extra.collectAsStateWithLifecycle()
                    LaunchedEffect(team?.id) { vm.aggiornaExtra() }
                    SchedaAnalista(vm.staff.collectAsStateWithLifecycle().value, vm.analisiUltima.collectAsStateWithLifecycle().value,
                        { screen = Screen.STAFF }) { AvversarioScreen(consigli, ex.analista) }
                }
                Screen.FISIO -> {
                    LaunchedEffect(Unit) { vm.caricaFisio(); vm.caricaIniziative() }
                    val ini by vm.iniziative.collectAsStateWithLifecycle()
                    SchedaFisio(vm.staff.collectAsStateWithLifecycle().value, players, { screen = Screen.STAFF },
                        vm.fisio.collectAsStateWithLifecycle().value, { vm.testFisio(it) }, { vm.operaGiocatore(it) },
                        { vm.prevenzione(it) }, { p, on -> vm.caricoLeggero(p, on) }) {
                        SezioneIniziative(it.androcalcio.engine.IdeeStaff.Ruolo.FISIO, ini, players, azioniIniziative(vm))
                    }
                }
                Screen.PSICOLOGO -> {
                    LaunchedEffect(Unit) { vm.caricaPsi() }
                    SchedaPsicologo(vm.staff.collectAsStateWithLifecycle().value, players, vm.psi.collectAsStateWithLifecycle().value,
                        { screen = Screen.STAFF }, { vm.psiSeduta(it) }, { p, a -> vm.psiLavoro(p, a) }, { vm.psiReport() },
                        delegato = it.androcalcio.engine.Staffing.PSICOLOGO in vm.delegati.collectAsStateWithLifecycle().value,
                        onDelega = { on -> vm.impostaDelega(setOf(it.androcalcio.engine.Staffing.PSICOLOGO), on) })
                }
                Screen.GIARDINIERE -> {
                    val mig by vm.migliorie.collectAsStateWithLifecycle()
                    LaunchedEffect(team?.id) { vm.aggiornaMigliorie(); vm.caricaIniziative() }
                    val ini by vm.iniziative.collectAsStateWithLifecycle()
                    // 09/12 (Marco): nel Giardiniere anche tutta la parte lavori: disegno, cantieri, migliorie, macchinari
                    val stf = vm.staff.collectAsStateWithLifecycle().value
                    MigliorieScreen(team, mig, { vm.organizzaEvento(it) }, { vm.compraMacchinario(it) },
                        testa = { TestaGiardiniere(stf, { SezioneIniziative(it.androcalcio.engine.IdeeStaff.Ruolo.GIARDINIERE, ini, players, azioniIniziative(vm)) }) { screen = Screen.STAFF } }) { vm.avviaMiglioria(it) }
                }
                Screen.POSTA -> {
                    val msgs by vm.posta.collectAsStateWithLifecycle()
                    LaunchedEffect(msgs.count { !it.letto }) { if (msgs.any { !it.letto }) { kotlinx.coroutines.delay(1500); vm.segnaPostaLetta() } }
                    PostaScreen(msgs) { v -> screen = Screen.values().firstOrNull { it.name == v } ?: Screen.HOME }
                }
                Screen.GIORNALE -> {
                    val ex by vm.extra.collectAsStateWithLifecycle()
                    LaunchedEffect(team?.id) { vm.aggiornaExtra() }
                    val classifica = remember(teams, matches, team?.id) {
                        team?.let { t -> standings(teams.filter { it.nazione == t.nazione && it.campionato == t.campionato }, matches) } ?: emptyList()
                    }
                    GiornaleScreen(ex, { vm.scegliSfida(it) }, { vm.coreografia() }, classifica, team)
                }
                Screen.PRESTITI -> {
                    val ex by vm.extra.collectAsStateWithLifecycle()
                    val tutti by vm.allPlayers.collectAsStateWithLifecycle()
                    LaunchedEffect(team?.id) { vm.aggiornaExtra() }
                    val tm = team
                    if (tm != null) {
                        val nomi = teams.associate { it.id to it.name }
                        val altri = tutti.filter { p -> p.teamId != tm.id && teams.any { t -> t.id == p.teamId && t.nazione == tm.nazione } }
                            .sortedByDescending { it.overall }.filter { it.overall <= 80 }
                        PrestitiScreen(ex, tm, players, altri, nomi, { vm.prestaGiocatore(it) }, { vm.prendiInPrestito(it) }, { vm.riscatta(it) })
                    }
                }
                Screen.ROSA -> {
                    val modulo by vm.formation.collectAsStateWithLifecycle()
                    val press by vm.pressing.collectAsStateWithLifecycle()
                    val linea by vm.line.collectAsStateWithLifecycle()
                    val allen by vm.training.collectAsStateWithLifecycle()
                    val consigli by vm.assistantAdvice.collectAsStateWithLifecycle()
                    RosaScreen(team, players, { p, y, b, r -> vm.renew(p, y, b, r) },
                        modulo, { vm.setFormation(it) }, { vm.toggleStarter(it) }, { vm.coachLineup() },
                        press, linea, { vm.setPressing(it) }, { vm.setLine(it) },
                        allen, { vm.setTraining(it) }, { p, r -> vm.setRuoloPartita(p, r) },
                        consigli, { vm.applyAssistantXI() }, { vm.applyAssistantTattica() },
                        onCercaVice = { _ -> vm.staffFocus.value = it.androcalcio.engine.Staffing.Posto(it.androcalcio.engine.Staffing.ASSISTENTE); screen = Screen.STAFF },
                        forme = vm.formeRosa.collectAsStateWithLifecycle().value,
                        mese = vm.giocatoreDelMese.collectAsStateWithLifecycle().value,
                        capoAuto = vm.extra.collectAsStateWithLifecycle().value.prepAuto,
                        capoAssunto = vm.extra.collectAsStateWithLifecycle().value.prepAssunto,
                        capoReport = vm.extra.collectAsStateWithLifecycle().value.prepReport,
                        onCapoAuto = { vm.setPrepAuto(it) },
                        squadraB = vm.extra.collectAsStateWithLifecycle().value.squadraB,
                        onSquadraB = { p, l -> vm.setSquadraB(p, l) },
                        risultatiB = vm.extra.collectAsStateWithLifecycle().value.risultatiB,
                        onAllenamento = { screen = Screen.ALLENAMENTO })
                }
                Screen.ALLENAMENTO -> {
                    val allen by vm.training.collectAsStateWithLifecycle()
                    LaunchedEffect(Unit) { vm.caricaTendenze() }
                    AllenamentoScreen(players, vm.staff.collectAsStateWithLifecycle().value, allen, { vm.setTraining(it) },
                        vm.fondamentali.collectAsStateWithLifecycle().value, { p, s -> vm.setFondamentale(p, s) },
                        { screen = Screen.ROSA }, { screen = Screen.STAFF }, vm.tendenze.collectAsStateWithLifecycle().value,
                        vm.tendenzeFM.collectAsStateWithLifecycle().value)
                }
                Screen.ARCHIVIO -> {
                    val osservati by vm.scouted.collectAsStateWithLifecycle()
                    val rapporti by vm.reports.collectAsStateWithLifecycle()
                    val exArc by vm.extra.collectAsStateWithLifecycle()
                    LaunchedEffect(team?.id) { vm.aggiornaExtra() }
                    val inPrestito = remember(exArc.prestiti) { exArc.prestiti.map { it.playerId }.toSet() }
                    val staffArc by vm.staff.collectAsStateWithLifecycle()
                    val missioniArc by vm.scoutMissions.collectAsStateWithLifecycle()
                    ArchivioScreen(osservati, rapporti, teamsReali, team?.scoutSkill ?: 0, inPrestito,
                        staffArc.filter { st -> st.role == it.androcalcio.engine.Staffing.SCOUT }, missioniArc,
                        { s, f -> vm.inviaRicercaMirata(s, f) }, { screen = Screen.STAFF }, players, { s, area -> vm.inviaOsservatore(s, area) })
                }
                Screen.SQUADRE -> {   // solo consultazione: la panchina cambia con le offerte
                    var rosaDi by remember { mutableStateOf<Team?>(null) }
                    var scheda by remember { mutableStateOf<Team?>(null) }
                    val sel = rosaDi
                    if (sel == null) {
                        TeamList(teamsReali, team?.id) { rosaDi = it }
                    } else {
                        val rosaSq by remember(sel.id) { vm.rosaDi(sel.id) }.collectAsStateWithLifecycle(emptyList())
                        val offerSq by vm.offerResult.collectAsStateWithLifecycle()
                        val clubOkSq by vm.clubAccepted.collectAsStateWithLifecycle()
                        SquadraRosaScreen(sel, team, rosaSq, teamsReali, players, clubOkSq,
                            { p, y -> vm.wageAsk(p, y) }, vm.wageRoom(), { p, y -> vm.consiglioVice(p, y) }, { vm.preContratto(it) },
                            offerSq, { p, price, w, y -> vm.offer(p, price, w, y) }, { vm.clearOffer() },
                            { scheda = sel }, { rosaDi = null },
                            { p, soldi, mie, y -> vm.offerConContropartite(p, soldi, mie, y) })
                    }
                    scheda?.let { t -> SquadraSchedaDialog(t, { x -> vm.infoSquadra(x) }, { scheda = null }) }
                }
                Screen.PARTITA -> {
                    val ment by vm.mentality.collectAsStateWithLifecycle()
                    val modulo by vm.formation.collectAsStateWithLifecycle()
                    ProssimaPartitaScreen(team, teams, matches, cupMatches, friendlyMatches,
                        { vm.playNextRoundLive() }, { vm.playNextRoundLive(true) }, { screen = Screen.CALENDARIO },
                        ment, { vm.setMentality(it) }, modulo, { vm.setFormation(it) })
                }
                Screen.CALENDARIO -> {
                    val ment by vm.mentality.collectAsStateWithLifecycle()
                    val sceltaAmich by vm.sceltaAmichevoli.collectAsStateWithLifecycle()
                    CalendarioScreen(team, teams, matches, { vm.playNextRound() }, season,
                        { vm.chiudiStagione() }, ment, { vm.setMentality(it) }, { vm.playNextRoundLive() },
                        cupMatches = cupMatches,
                        friendlyMatches = friendlyMatches,
                        onRequestFriendly = { vm.requestFriendly(it) },
                        onPlayFriendlies = { vm.playFriendlies() },
                        inviti = vm.extra.collectAsStateWithLifecycle().value.inviti,
                        onInvito = { vm.accettaInvito(it) },
                        forza = vm.teamInfo.collectAsStateWithLifecycle().value.mapValues { it.value.strength },
                        onSimulaFino = { vm.simulaFino(it) },
                        onAmichevoleSosta = { vm.amichevoleSosta() },
                        giorno = vm.giorno.collectAsStateWithLifecycle().value,
                        onAttivita = { a ->
                            vm.viviGiorno(a)
                            if (a == it.androcalcio.engine.CalendarioGiorni.Attivita.AMICHEVOLE && sceltaAmich == "ASS") vm.delegaAmichevoli()
                        },
                        onSalta = { vm.saltaAllaPartita() },
                        onMercato = { screen = Screen.MERCATO },
                        sceltaAmichevoli = sceltaAmich,
                        onSceltaAmichevoli = { vm.scegliAmichevoli(it) })
                }
                Screen.MERCATO -> {
                    val market by vm.market.collectAsStateWithLifecycle()
                    val role by vm.marketRole.collectAsStateWithLifecycle()
                    val offer by vm.offerResult.collectAsStateWithLifecycle()
                    val clubOk by vm.clubAccepted.collectAsStateWithLifecycle()
                    val mm by vm.mercatoMondo.collectAsStateWithLifecycle()
                    LaunchedEffect(Unit) { vm.caricaMercatoMondo() }
                    MercatoScreen(
                        team, teamsReali, players, market, role, offer,
                        { vm.setMarketRole(it) }, { p, price, w, y -> vm.offer(p, price, w, y) },
                        { p, y -> vm.wageAsk(p, y) }, vm.wageRoom(),
                        clubOk, { p, y -> vm.consiglioVice(p, y) },
                        { vm.clearOffer() }, { vm.preContratto(it) },
                        mm, { p, prezzo -> vm.mettiInVendita(p, prezzo) }, { vm.togliDaVendita(it) },
                        { vm.accettaOfferta(it) }, { vm.rifiutaOfferta(it) }, { id, soldi -> vm.chiediDiPiu(id, soldi) },
                        { p, soldi, mie, y -> vm.offerConContropartite(p, soldi, mie, y) }
                    )
                }
                Screen.VIVAIO -> {
                    val youths by vm.youths.collectAsStateWithLifecycle()
                    val scouted by vm.scouted.collectAsStateWithLifecycle()
                    val scoutedGio by vm.scoutedGiovani.collectAsStateWithLifecycle()
                    val reports by vm.reports.collectAsStateWithLifecycle()
                    val notice by vm.notice.collectAsStateWithLifecycle()
                    val exViv by vm.extra.collectAsStateWithLifecycle()
                    val schedaViv by vm.scheda.collectAsStateWithLifecycle()
                    LaunchedEffect(team?.id) { vm.aggiornaExtra(); vm.caricaScuole() }
                    VivaioScreen(
                        team, teamsReali, players, youths, scouted, reports, notice, season,
                        { vm.generateYouths() }, { vm.promote(it) }, { vm.discard(it) },
                        { n, c -> vm.sendScout(n, c) }, { vm.followPlayer(it) }, { vm.clearNotice() },
                        exViv.inPrima, schedaViv, { vm.richiediScheda(it) }, { vm.apparizione(it) }, { vm.chiudiScheda() },
                        scoutedGio, { n, c -> vm.sendScoutGiovani(n, c) }, { vm.followGiovane(it) }, { vm.ingaggiaGiovane(it) },
                        { vm.sendScoutVivaio(it) },
                        vm.staff.collectAsStateWithLifecycle().value.firstOrNull { s -> s.role == it.androcalcio.engine.Staffing.PSICOLOGO }?.skill,
                        vm.scuole.collectAsStateWithLifecycle().value, vm.catalogoScuole.collectAsStateWithLifecycle().value,
                        { vm.affiliaScuola(it) }, { vm.disdiciScuola(it) }, { vm.valutaBambino(it) },
                        { vm.promuoviBambino(it) }, { vm.mandaViaBambino(it) },
                        vm.limiteScuole.collectAsStateWithLifecycle().value
                    )
                }
                Screen.EDITOR -> {
                    val notice by vm.notice.collectAsStateWithLifecycle()
                    EditorScreen(vm, team, players, notice)
                }
                Screen.FINANZE -> {
                    val movimenti by vm.movimenti.collectAsStateWithLifecycle()
                    val movStagione by vm.movimentiStagione.collectAsStateWithLifecycle()
                    val stagione by vm.season.collectAsStateWithLifecycle()
                    val assicurazione by vm.insurance.collectAsStateWithLifecycle()
                    val cl by vm.club.collectAsStateWithLifecycle()
                    LaunchedEffect(team?.id) { vm.caricaMutui() }
                    FinanzeScreen(team, players, movimenti, { vm.expandStadium() }, { vm.setSponsor(it) },
                        cl.livAllenamento, cl.livVivaio, { vm.upgrade(it) },
                        assicurazione, { vm.setInsurance(it) }, movStagione, stagione,
                        vm.mutui.collectAsStateWithLifecycle().value, { b, i -> vm.chiediMutuo(b, i) }, { vm.estinguiMutuo(it) },
                        vm.rateMercato.collectAsStateWithLifecycle().value, { vm.setRateMercato(it) },
                        vm.debitoRate.collectAsStateWithLifecycle().value, { d, a -> vm.rifinanziaMutuo(d, a) },
                        vm.finExtra.collectAsStateWithLifecycle().value, { vm.setRivendita(it) }, { vm.avviaNuovoStadio(it) }, { vm.setCuraPrato(it) },
                        fondiFm = { FondiFmPanel(vm, movStagione) })
                }
                Screen.NAZIONALI -> {
                    val conv by vm.convocazioniAll.collectAsStateWithLifecycle()
                    val nazStats by vm.nazionaleAll.collectAsStateWithLifecycle()
                    val alboNaz by vm.albo.collectAsStateWithLifecycle()
                    val nazStagione by vm.nazStagione.collectAsStateWithLifecycle()
                    val stagioniNaz by vm.statSeasons.collectAsStateWithLifecycle()
                    val mia by vm.nazioneAllenata.collectAsStateWithLifecycle()
                    val offertaN by vm.offertaNazionale.collectAsStateWithLifecycle()
                    val candidatiN by vm.giocatoriNazionalita.collectAsStateWithLifecycle()
                    val rosaN by vm.rosaNazionale.collectAsStateWithLifecycle()
                    NazionaleScreen((stagioniNaz + season).distinct().sorted(), nazStagione,
                        { vm.pickNazStagione(it) }, conv, nazStats, alboNaz,
                        mia, offertaN, candidatiN, rosaN,
                        { vm.aggiungiConvocato(it) }, { vm.togliConvocato(it) }, { vm.rispondiNazionale(it) },
                        vm.allPlayers.collectAsStateWithLifecycle().value,
                        vm.teams.collectAsStateWithLifecycle().value.associate { it.id to it.name })
                }
                Screen.STATISTICHE -> {
                    val goals by vm.goals.collectAsStateWithLifecycle()
                    val everyone by vm.allPlayers.collectAsStateWithLifecycle()
                    val statStagioni by vm.statSeasons.collectAsStateWithLifecycle()
                    val statAttiva by vm.statSeasonAttiva.collectAsStateWithLifecycle()
                    val statGiocatori by vm.playerStats.collectAsStateWithLifecycle()
                    val clausoleAll by vm.clausole.collectAsStateWithLifecycle()
                    val votiMedi by vm.votiMedi.collectAsStateWithLifecycle()
                    StatsScreen(team, teamsReali, matches, goals, everyone, season, statGiocatori, statStagioni,
                        statAttiva, { vm.pickStatSeason(it) }, clausoleAll, votiMedi)
                }
                Screen.DIRIGENZA -> {
                    val c by vm.club.collectAsStateWithLifecycle()
                    DirigenzaScreen(team, c, teamsReali, { tipo, importo -> vm.requestFunds(tipo, importo) }, { o, ask -> vm.acceptOffer(o, ask) },
                        { vm.acceptSponsor(it) }, { vm.rejectSponsors() }, { vm.dimettiti() }, { screen = Screen.TIFOSERIE })
                }
                Screen.TIFOSERIE -> {
                    LaunchedEffect(team?.id) { vm.caricaTifo() }
                    TifoserieScreen(vm.tifo.collectAsStateWithLifecycle().value)
                }
                Screen.STAFF -> {
                    val staffList by vm.staff.collectAsStateWithLifecycle()
                    val cands by vm.candidates.collectAsStateWithLifecycle()
                    val missioni by vm.scoutMissions.collectAsStateWithLifecycle()
                    val allenatoreNome by vm.allenatore.collectAsStateWithLifecycle()
                    StaffScreen(
                        team, staffList, cands,
                        { vm.hire(it) }, { vm.fire(it) }, { vm.refreshCandidates() },
                        missioni, { s, area -> vm.inviaOsservatore(s, area) },
                        allenatore = allenatoreNome,
                        annunci = vm.annunci.collectAsStateWithLifecycle().value,
                        risposte = vm.candidatiAnnunci.collectAsStateWithLifecycle().value,
                        onPubblica = { r, sp -> vm.pubblicaAnnuncio(r, sp) },
                        onAltri = { r, sp -> vm.pubblicaAnnuncio(r, sp, altri = true) },
                        onRitira = { vm.ritiraAnnuncio(it) },
                        onRinnova = { s, a -> vm.rinnovaStaff(s, a) },
                        focus = vm.staffFocus.collectAsStateWithLifecycle().value,
                        onFocusUsato = { vm.staffFocus.value = null },
                        scala = vm.scalaStipendi.collectAsStateWithLifecycle().value,
                        onCorso = { vm.faiCorso(it) },
                        onCorsiTutti = { vm.faiCorsiATutti() },
                        rinnovoAuto = vm.rinnovoAutoStaff.collectAsStateWithLifecycle().value,
                        onRinnovoAuto = { vm.impostaRinnovoAutoStaff(it) },
                        delegati = vm.delegati.collectAsStateWithLifecycle().value,
                        onDelega = { r, on -> vm.impostaDelega(r, on) },
                        onArchivio = { screen = Screen.ARCHIVIO },
                        idee = {
                            val ini by vm.iniziative.collectAsStateWithLifecycle()
                            val rosaIdee by vm.players.collectAsStateWithLifecycle()
                            androidx.compose.runtime.LaunchedEffect(team?.id, staffList.size) { vm.caricaIniziative() }
                            IdeeDelloStaff(ini, rosaIdee, azioniIniziative(vm))
                        }
                    )
                    androidx.compose.runtime.LaunchedEffect(Unit) { vm.aggiornaCandidatiStaff() }
                }
                Screen.TATTICA -> {
                    val modulo by vm.formation.collectAsStateWithLifecycle()
                    val press by vm.pressing.collectAsStateWithLifecycle()
                    val linea by vm.line.collectAsStateWithLifecycle()
                    val consigli by vm.assistantAdvice.collectAsStateWithLifecycle()
                    val tiriU by vm.tiriUser.collectAsStateWithLifecycle()
                    var stileFm by remember { mutableStateOf(true) }
                    val piano by vm.piano.collectAsStateWithLifecycle()
                    val intesa by vm.intesaMia.collectAsStateWithLifecycle()
                    val istruzioni by vm.istruzioni.collectAsStateWithLifecycle()
                    val avversariIstr by vm.avversariIstr.collectAsStateWithLifecycle()
                    androidx.compose.runtime.LaunchedEffect(Unit) { vm.caricaIntesa(); vm.caricaIstruzioni() }
                    Column(Modifier.fillMaxSize()) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Una sola vista tattica (Stile FM); le impostazioni che solo la vecchia Classica aveva stanno in "Altre impostazioni"
                            if (stileFm) PcButton("Altre impostazioni: rigoristi, premio, cambi, formazioni salvate ›", { stileFm = false }, Modifier.fillMaxWidth())
                            else PcButton("‹ Torna alla tattica", { stileFm = true }, Modifier.fillMaxWidth())
                        }
                        Box(Modifier.weight(1f)) {
                            if (stileFm) {
                                androidx.compose.runtime.LaunchedEffect(Unit) { vm.pulisciPanchina() }
                                TatticaFmScreen(
                                    players, modulo, { vm.cambiaModulo(it) },
                                    piano, { vm.setPiano(it) }, { vm.applicaStile(it) },
                                    press, { vm.setPressing(it) }, linea, { vm.setLine(it) },
                                    vm.ampiezza.collectAsStateWithLifecycle().value, { vm.setAmpiezza(it) },
                                    vm.fasce.collectAsStateWithLifecycle().value, { vm.setFasce(it) },
                                    vm.schemaPiazzati.collectAsStateWithLifecycle().value, { vm.setSchemaPiazzati(it) },
                                    vm.trappola.collectAsStateWithLifecycle().value, { vm.setTrappola(it) },
                                    { p, r -> vm.setRuoloPartita(p, r) }, { p, r -> vm.setRuoloSenzaPalla(p, r) }, { p, c -> vm.setCompito(p, c) },
                                    { p, i -> vm.setIstrGiocatore(p, i) },
                                    { xiIds, esce, entra -> vm.scambiaTitolare(xiIds, esce, entra) },
                                    { a, b -> vm.scambiaPosti(a, b) },
                                    intesa, istruzioni, avversariIstr,
                                    { p, a -> vm.setMarcatura(p, a) }, { p, y, x -> vm.setLibera(p, y, x) },
                                    { p, y, x, z -> vm.spostaInZona(p, y, x, z) },
                                    { vm.allenaIntesa() },
                                    vm.piazzati.collectAsStateWithLifecycle().value, { vm.setPiazzati(it) },
                                    vm.posizioniFase.collectAsStateWithLifecycle().value, { vm.setPosizioniFase(it) },
                                    vm.tattichePersonali.collectAsStateWithLifecycle().value,
                                    { vm.salvaTatticaMia(it) }, { vm.caricaTatticaMia(it) }, { vm.eliminaTatticaMia(it) },
                                    onModuloAuto = { vm.setFormation(it) }
                                )
                            } else {
                                TatticaScreen(players, modulo, { vm.setFormation(it) }, { vm.coachLineup() },
                        press, linea, { vm.setPressing(it) }, { vm.setLine(it) },
                        { p, r -> vm.setRuoloPartita(p, r) },
                        consigli, { vm.applyAssistantXI() }, { vm.applyAssistantTattica() },
                        { screen = Screen.AVVERSARIO }, tiriU, { vm.salvaTiri(it) }, { p, c -> vm.setCompito(p, c) },
                        vm.ampiezza.collectAsStateWithLifecycle().value, { vm.setAmpiezza(it) },
                        vm.cambioPronto.collectAsStateWithLifecycle().value, { vm.setCambioPronto(it) },
                        vm.trappola.collectAsStateWithLifecycle().value, { vm.setTrappola(it) },
                        vm.formazioniSalvate.collectAsStateWithLifecycle().value, { vm.salvaFormazione(it) }, { vm.caricaFormazione(it) },
                        vm.premioPromesso.collectAsStateWithLifecycle().value,
                        PremioPartita.costo(players.sumOf { p -> p.salary }), { vm.promettiPremio(it) },
                        cambioCond = vm.cambioCond.collectAsStateWithLifecycle().value, onCambioCond = { vm.setCambioCond(it) },
                        fasce = vm.fasce.collectAsStateWithLifecycle().value, onFasce = { vm.setFasce(it) },
                        schema = vm.schemaPiazzati.collectAsStateWithLifecycle().value, onSchema = { vm.setSchemaPiazzati(it) },
                        intesa = intesa, libera = vm.istruzioni.collectAsStateWithLifecycle().value.libera, soloExtra = true)
                            }
                        }
                    }
                }
                Screen.AVVERSARIO -> {
                    val consigli by vm.assistantAdvice.collectAsStateWithLifecycle()
                    androidx.compose.runtime.LaunchedEffect(Unit) { vm.aggiornaExtra() }
                    val exAvv = vm.extra.collectAsStateWithLifecycle().value
                    AvversarioScreen(consigli, exAvv.analista, exAvv.meteo, exAvv.meteoPartita)
                }
                Screen.GUIDA -> GuidaScreen()
                Screen.PROFILO -> team?.let { ProfiloAllenatoreScreen(vm, it.id) }
                Screen.EDITOR_CARRIERA -> {
                    val tuttiG by vm.allPlayers.collectAsStateWithLifecycle()
                    val clE by vm.club.collectAsStateWithLifecycle()
                    EditorCarrieraScreen(vm, tuttiG, clE.livAllenamento to clE.livVivaio, clE.reputazione)
                }
                Screen.CAMPIONATI -> CampionatiScreen(teamsReali, team, { n, c -> vm.vistaCampionato(n, c) }, { vm.partiteCoppaNazione(it) })
                Screen.ALBO -> {
                    val albo by vm.albo.collectAsStateWithLifecycle()
                    val classifica by vm.classificaAllenatori.collectAsStateWithLifecycle()
                    AlboScreen(albo, classifica)
                }
                Screen.SALVATAGGI -> {
                    val slots by vm.slots.collectAsStateWithLifecycle()
                    SalvataggiScreen(slots, team?.name, season,
                        { vm.saveSlot(it) }, { vm.loadSlot(it) }, { vm.deleteSlot(it) },
                        { n, u -> vm.esportaSlot(n, u) }, { n, u -> vm.importaSlot(n, u) }, { vm.esportaCsv(it) }, { vm.condividiSlot(it) })
                }
                else -> ComingSoon(screen)
            }
            // Chiedi al vice (Marco 09/12): tasto sempre disponibile nelle schermate importanti, fuori dalla partita
            if (li == null && screen in setOf(Screen.TATTICA, Screen.ROSA, Screen.ALLENAMENTO, Screen.PREPARATORI, Screen.MERCATO)) {
                var viceAperto by remember { mutableStateOf(false) }
                val adviceVice by vm.assistantAdvice.collectAsStateWithLifecycle()
                val pianoVice by vm.training.collectAsStateWithLifecycle()
                val istrVice by vm.istruzioni.collectAsStateWithLifecycle()
                val moduloVice by vm.formation.collectAsStateWithLifecycle()
                val pressVice by vm.pressing.collectAsStateWithLifecycle()
                val lineaVice by vm.line.collectAsStateWithLifecycle()
                val ampVice by vm.ampiezza.collectAsStateWithLifecycle()
                TastoVice({ viceAperto = true }, Modifier.align(Alignment.BottomEnd))
                ChiediVice(
                    parere = {
                        when (screen) {
                            Screen.TATTICA -> it.androcalcio.engine.ParereVice.formazione(players, adviceVice, it.androcalcio.engine.ViceTattico.Stato(istrVice, moduloVice, pressVice, lineaVice, ampVice))
                            Screen.ROSA -> it.androcalcio.engine.ParereVice.rosa(players)
                            Screen.MERCATO -> it.androcalcio.engine.ParereVice.mercato(players, team?.budget ?: 0L, it.androcalcio.engine.Market.MAX_SQUAD)
                            else -> it.androcalcio.engine.ParereVice.allenamento(players, pianoVice)
                        }
                    },
                    onApplicaXI = { vm.applyAssistantXI() },
                    onApplicaTattica = { vm.applyAssistantTattica() },
                    onMossa = { vm.applicaMossa(it) },
                    aperto = viceAperto,
                    onChiudi = { viceAperto = false }
                )
            }
        }
        }
        // Menu laterale a scomparsa: chiuso resta solo una linguetta, così le schermate hanno tutto lo spazio
        // v0.9: le coppe sudamericane compaiono solo nelle carriere con i paesi sudamericani nuovi
        val nascoste = if (it.androcalcio.engine.CoppaSudamericana.siGioca(teamsReali)) emptySet() else setOf(Screen.SUDAMERICA)
        if (larga) SideMenu(screen, nascoste) { screen = it } else {
            MenuLinguetta(menuAperto) { menuAperto = !menuAperto }
            if (menuAperto) SideMenu(screen, nascoste) { screen = it; menuAperto = false }
        }
        }
        }
    }
    }
}

/** Barra in alto: squadra e stagione a sinistra, titolo della schermata a destra. */
@Composable
fun HeaderBar(team: Team?, season: String, screen: Screen) {
    if (AC.pc7) { HeaderBarPc7(team, season, screen); return }
    Row(
        Modifier.fillMaxWidth().background(Color.Black.copy(alpha = 0.45f))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (team != null) Crest(team, size = 34.dp)
        Column(Modifier.padding(start = 10.dp).weight(1f)) {
            Text(team?.name ?: "Androcalcio", style = MaterialTheme.typography.titleSmall, maxLines = 1)
            Text("${flagOf(team?.nazione ?: "")} ${team?.campionato ?: ""} · Stagione $season",
                style = MaterialTheme.typography.bodySmall, color = AC.TextDim, maxLines = 1)
        }
        Text(
            if (screen == Screen.HOME) "ANDROCALCIO" else maiuscolo(screen.label),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = AC.Accent,
            fontSize = dimAdattiva(maiuscolo(screen.label), 16f, 14), maxLines = 1, softWrap = false
        )
    }
}

/** Barra in alto stile PC Calcio 7: riquadri squadra a sinistra, banda del titolo al centro, cartellino data a destra. */
@Composable
fun HeaderBarPc7(team: Team?, season: String, screen: Screen) {
    val shape = RoundedCornerShape(3.dp)
    Row(
        Modifier.fillMaxWidth().background(AC.Surface).border(1.dp, AC.Border)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Column(Modifier.weight(1.15f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(
                Modifier.fillMaxWidth().clip(shape).background(Color(0xFFD5DEF5)).border(1.dp, AC.Btn, shape).bevel(w = 1.dp)
                    .padding(horizontal = 5.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (team != null) { Crest(team, size = 20.dp); Spacer(Modifier.width(5.dp)) }
                Text(team?.name ?: "Androcalcio", color = AC.PaperText, fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold, maxLines = 1)
            }
            Row(
                Modifier.fillMaxWidth().clip(shape).background(Color(0xFF2E3F8F)).border(1.dp, AC.Btn, shape).bevel(w = 1.dp)
                    .padding(horizontal = 5.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlagBox(team?.nazione ?: "")
                Spacer(Modifier.width(5.dp))
                Text(team?.campionato ?: "", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Box(
            Modifier.weight(1.2f).height(40.dp).clip(shape)
                .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(AC.BannerTop, AC.BannerBottom)))
                .border(2.dp, Color(0xFF2B3A7A), shape).bevel(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                if (screen == Screen.HOME) "ANDROCALCIO" else maiuscolo(screen.label),
                color = Color.White, fontSize = dimAdattiva(maiuscolo(screen.label), 13f, 12), fontFamily = PcTitle,
                letterSpacing = 1.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleMedium.copy(
                    shadow = androidx.compose.ui.graphics.Shadow(Color(0xFF1B2A66), blurRadius = 4f)
                )
            )
        }
        Column(
            Modifier.weight(0.8f).clip(shape).background(Color.White).border(1.dp, AC.Btn, shape).bevel(w = 1.dp)
                .padding(vertical = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Stagione", color = AC.PaperText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(season, color = Color(0xFF1E3FA0), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

/** Menu laterale: in PC 7 colonna di pulsanti navy in rilievo con icona e voce su una riga sola. */
/** Linguetta del menu laterale: ☰ per aprirlo, › per chiuderlo. */
@Composable
private fun MenuLinguetta(aperto: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.width(26.dp).fillMaxHeight()
            .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(AC.NavyTop, AC.NavyBottom)))
            .border(1.dp, AC.NavyBorder)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(if (aperto) "›" else "☰", color = AC.Accent, fontSize = 20.sp, fontWeight = FontWeight.Black)
    }
}

/** Voci del menu in ordine alfabetico nella lingua scelta (Marco 08/12); la Home resta in cima. */
private fun inOrdineAlfabetico(voci: List<Screen>): List<Screen> {
    val ing = Lingua.inglese
    val c = java.text.Collator.getInstance(if (ing) java.util.Locale.ENGLISH else java.util.Locale.ITALIAN).apply { strength = java.text.Collator.PRIMARY }
    fun nome(s: Screen) = if (ing) Traduzioni.en(s.label) else s.label
    return voci.filter { it == Screen.HOME } + voci.filter { it != Screen.HOME }.sortedWith { a, b -> c.compare(nome(a), nome(b)) }
}

@Composable
fun SideMenu(current: Screen, nascoste: Set<Screen> = emptySet(), onSelect: (Screen) -> Unit) {
    if (AC.pc7) {
        Column(
            Modifier.width(104.dp).fillMaxHeight()
                .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0xFF141B5C), Color(0xFF0A0F3A))))
                .border(1.dp, Color(0xFF060A2A))
                .verticalScroll(rememberScrollState()).padding(4.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            inOrdineAlfabetico(Screen.values().filter { it !in nascoste }).forEach { sc ->
                val on = sc == current
                val shape = RoundedCornerShape(2.dp)
                Row(
                    Modifier.fillMaxWidth().clip(shape)
                        .background(androidx.compose.ui.graphics.Brush.verticalGradient(
                            if (on) listOf(Color(0xFF0A0A12), Color(0xFF23233A)) else listOf(AC.NavyTop, AC.NavyBottom)))
                        .border(1.dp, if (on) AC.Accent else AC.NavyBorder, shape)
                        .bevel(raised = !on, w = 1.dp)
                        .clickable { onSelect(sc) }
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PcIconBadge(sc.icon, sc.tint, size = 20.dp)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        maiuscolo(sc.label), color = if (on) AC.Accent else Color.White,
                        fontSize = dimParola(maiuscolo(sc.label), 10f, 10), fontWeight = FontWeight.ExtraBold, letterSpacing = 0.2.sp, lineHeight = 11.sp,
                        maxLines = 2, softWrap = true, overflow = TextOverflow.Clip   // voci lunghe (inglese) su due righe, non tagliate
                    )
                }
            }
        }
        return
    }
    Column(
        Modifier.width(84.dp).fillMaxHeight().background(Color.Black.copy(alpha = 0.3f))
            .verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        inOrdineAlfabetico(Screen.values().filter { it !in nascoste }).forEach { sc ->
            val on = sc == current
            Text(
                sc.label,
                modifier = Modifier.fillMaxWidth()
                    .background(if (on) AC.Accent.copy(alpha = 0.2f) else Color.Transparent)
                    .clickable { onSelect(sc) }
                    .padding(horizontal = 10.dp, vertical = 11.dp),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (on) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (on) AC.Accent else AC.Text,
                maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun HomeScreen(
    team: Team?, players: List<Player>, season: String = "",
    prossima: it.androcalcio.data.MatchResult? = null, avversario: Team? = null, go: (Screen) -> Unit,
    teams: List<Team> = emptyList(), matches: List<it.androcalcio.data.MatchResult> = emptyList(),
    meteo: it.androcalcio.engine.Meteo.Condizioni? = null, meteoPartita: String = ""
) {
    if (team == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Caricamento...", color = AC.TextDim)
        }
        return
    }
    // Home in stile PC Calcio 7 (menu a quattro blocchi); la vecchia home resta sotto, non più usata
    if (true) { HomePc(team, season, prossima, avversario, go, teams, matches, players, meteo, meteoPartita); return }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(if (AC.pc7) 10.dp else 16.dp),
        verticalArrangement = Arrangement.spacedBy(if (AC.pc7) 10.dp else 12.dp)
    ) {
        HomeBanner(team, season)
        if (prossima != null && avversario != null) ProssimaPartitaCard(team, avversario, prossima) { go(Screen.PARTITA) }
        GlassCard(Modifier.fillMaxWidth()) {
            Row(
                Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Crest(team, size = 64.dp)
                Column(Modifier.padding(start = 16.dp)) {
                    Text(team.name, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Sponsor: ${team.sponsor}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AC.TextDim
                    )
                }
            }
        }

        if (AC.pc7) {
            val media = if (players.isEmpty()) 0 else players.sortedByDescending { it.overall }.take(11).map { it.overall }.average().toInt()
            PaperPanel(Modifier.fillMaxWidth()) {
                listOf(
                    "Budget" to money(team.budget),
                    "Stadio" to "${team.stadiumCapacity} posti",
                    "Giocatori in rosa" to "${players.size}",
                    "Media dei titolari" to "$media"
                ).forEachIndexed { i, (k, v) ->
                    PaperRow(i) {
                        Text(k, Modifier.weight(1f), color = AC.PaperText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(v, color = if (i == 0) AC.ColGreen else AC.ColBlue, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        } else Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatChip("Budget", money(team.budget), Modifier.weight(1f))
            StatChip("Stadio", "${team.stadiumCapacity}", Modifier.weight(1f))
            StatChip("Rosa", "${players.size}", Modifier.weight(1f))
        }

        SectionTitle("Menu")
        val tiles = listOf(
            Screen.ROSA, Screen.TATTICA, Screen.PARTITA, Screen.AVVERSARIO, Screen.MERCATO, Screen.VIVAIO,
            Screen.CALENDARIO, Screen.FINANZE, Screen.DIRIGENZA, Screen.STAFF, Screen.STATISTICHE, Screen.NAZIONALI, Screen.EDITOR,
            Screen.STRUTTURE, Screen.STADIO, Screen.EUROPA, Screen.CAMPIONATI, Screen.RELAZIONI, Screen.COMMERCIALE, Screen.OBIETTIVI, Screen.PRO, Screen.GIORNALE, Screen.PRESTITI,
            Screen.POSTA, Screen.SOCIETA, Screen.SQUADRE, Screen.SALVATAGGI, Screen.ALBO, Screen.GUIDA, Screen.OPZIONI,
            Screen.PROFILO, Screen.EDITOR_CARRIERA
        )
        tiles.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(if (AC.pc7) 8.dp else 12.dp)) {
                row.forEach { s -> MenuTile(s, Modifier.weight(1f)) { go(s) } }
                if (row.size == 1) Box(Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun MenuTile(s: Screen, modifier: Modifier = Modifier, onClick: () -> Unit) {
    if (AC.pc7) {
        // Pulsante navy in rilievo: icona colorata in alto, voce in maiuscolo e descrizione ben leggibile
        val shape = RoundedCornerShape(2.dp)
        Column(
            modifier.height(112.dp).clip(shape)
                .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(AC.NavyTop, AC.NavyBottom)))
                .border(2.dp, AC.NavyBorder, shape).bevel(w = 1.5.dp)
                .clickable(onClick = onClick).padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PcIconBadge(s.icon, s.tint, size = 38.dp)
            Text(maiuscolo(s.label), Modifier.padding(top = 6.dp), color = Color.White, fontSize = dimAdattiva(maiuscolo(s.label), 13f, 14),
                fontWeight = FontWeight.Black, letterSpacing = 0.5.sp, maxLines = 1, softWrap = false,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelSmall.copy(
                    shadow = androidx.compose.ui.graphics.Shadow(Color.Black, androidx.compose.ui.geometry.Offset(1f, 1f), 2f)))
            Text(s.desc, color = AC.NavyText, fontSize = 11.sp, maxLines = 2, lineHeight = 13.sp,
                textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis)
        }
        return
    }
    GlassCard(modifier.clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick)) {
        Column(Modifier.padding(16.dp)) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(12.dp))
                    .background(AC.Accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(s.icon, contentDescription = s.label, tint = AC.Accent)
            }
            Text(
                s.label,
                modifier = Modifier.padding(top = 12.dp),
                style = MaterialTheme.typography.titleMedium,
                fontSize = dimAdattiva(s.label, 16f, 13), maxLines = 1, softWrap = false
            )
            Text(s.desc, style = MaterialTheme.typography.bodySmall, color = AC.TextDim)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamList(teams: List<Team>, selectedId: Long?, onSelect: (Team) -> Unit) {
    val leagues = teams.map { "${it.nazione} · ${it.campionato}" }.distinct()
    val current = teams.firstOrNull { it.id == selectedId }
    var league by rememberSaveable {
        mutableStateOf(current?.let { "${it.nazione} · ${it.campionato}" } ?: "")
    }
    val active = if (league in leagues) league else leagues.firstOrNull().orEmpty()
    val shown = teams.filter { "${it.nazione} · ${it.campionato}" == active }

    Column(Modifier.fillMaxSize()) {
        Text(
            "Squadre (consultazione)",
            modifier = Modifier.padding(start = 16.dp, top = 16.dp),
            style = MaterialTheme.typography.headlineSmall
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(leagues) { l ->
                PcChip(
                    selected = l == active,
                    onClick = { league = l },
                    label = { Text(l) }
                )
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(shown, key = { it.id }) { t ->
                GlassCard(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                        .clickable { onSelect(t) }
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Crest(t, size = 48.dp)
                        Column(Modifier.padding(start = 14.dp)) {
                            Text(
                                t.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (t.id == selectedId) AC.Accent else AC.Text
                            )
                            Text(
                                "${t.sponsor} · Stadio ${t.stadiumCapacity}",
                                style = MaterialTheme.typography.bodySmall,
                                color = AC.TextDim
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun roleColor(role: String): Color = when (role) {
    "P" -> AC.Warn
    "D" -> AC.Accent2
    "C" -> AC.Ok
    else -> AC.Danger
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RosaScreen(
    team: Team?, players: List<Player>, onRenew: (Player, Int, Boolean, Boolean) -> Unit,
    formation: Formation, onFormation: (Formation) -> Unit,
    onToggleStarter: (Player) -> Unit, onCoach: () -> Unit,
    press: Pressing, line: DefLine, onPress: (Pressing) -> Unit, onLine: (DefLine) -> Unit,
    training: TrainingPlan, onTraining: (TrainingPlan) -> Unit,
    onRole: (Player, String) -> Unit = { _, _ -> },
    advice: it.androcalcio.engine.AssistantCoach.Advice? = null, onApplyXI: () -> Unit = {},
    onApplyTattica: () -> Unit = {},
    onCercaVice: (Unit) -> Unit = {},
    forme: Map<Long, Double> = emptyMap(), mese: String? = null,
    capoAuto: Boolean = true, capoAssunto: Boolean = false, capoReport: List<String> = emptyList(), onCapoAuto: (Boolean) -> Unit = {},
    squadraB: Map<Long, Int> = emptyMap(), onSquadraB: (Player, Int?) -> Unit = { _, _ -> }, risultatiB: List<String> = emptyList(),
    onAllenamento: () -> Unit = {}
) {
    if (team == null) return
    var renew by remember { mutableStateOf<Player?>(null) }
    var sheet by remember { mutableStateOf<Player?>(null) }
    sheet?.let { p -> SchedaGiocatore(p, team, onClose = { sheet = null }, onRenew = { renew = p; sheet = null }) }
    renew?.let { p ->
        var years by remember(p) { mutableStateOf(3) }
        var cBonus by remember(p) { mutableStateOf(false) }
        var cResc by remember(p) { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { renew = null },
            title = { Text("Rinnovo ${p.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Contratto attuale: ${p.contract} anni · ${money(p.salary)}")
                    Text("Richiesta: ${money(Progression.wage(p))} l'anno", color = AC.Accent)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..5).forEach { y ->
                            PcChip(selected = years == y, onClick = { years = y }, label = { Text("$y") })
                        }
                    }
                    PcChip(selected = cBonus, onClick = { cBonus = !cBonus }, label = { Text("Bonus gol doppio (ingaggio -6%)") })
                    PcChip(selected = cResc, onClick = { cResc = !cResc }, label = { Text("Clausola rescissoria (ingaggio -8%)") })
                }
            },
            confirmButton = { PcAction(onClick = { onRenew(p, years, cBonus, cResc); renew = null; cBonus = false; cResc = false }) { Text("Rinnova") } },
            dismissButton = { TextButton(onClick = { renew = null }) { Text("Annulla") } }
        )
    }
    LazyColumn(
        contentPadding = PaddingValues(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { MediaSquadraBar(team, players) }
        item { AssistantCard(advice, onApplyXI, onApplyTattica, onCerca = { onCercaVice(Unit) }) }
        item {
            // Turnover: titolari stanchi e panchinari in forma dello stesso ruolo
            val stanchi = players.filter { it.starter && it.injuredRounds == 0 && it.condition < 70 }
            if (stanchi.isNotEmpty()) {
                val suggerimenti = stanchi.mapNotNull { s ->
                    players.filter { !it.starter && it.injuredRounds == 0 && it.condition >= 85 && it.role == s.role }
                        .maxByOrNull { it.overall }?.let { "${s.name} → ${it.name}" }
                }
                PaperPanel(Modifier.fillMaxWidth()) {
                    Text("🔄 TURNOVER CONSIGLIATO  " + stanchi.joinToString(", ") { "${it.name} (${it.condition}%)" },
                        Modifier.padding(10.dp), fontWeight = FontWeight.ExtraBold, color = AC.PaperText, fontSize = 12.sp)
                    if (suggerimenti.isNotEmpty()) Text("Possibili cambi: " + suggerimenti.joinToString("; "),
                        Modifier.padding(start = 10.dp, end = 10.dp, bottom = 10.dp), color = AC.PaperText, fontSize = 12.sp)
                }
            }
        }
        if (mese != null) item {
            PaperPanel(Modifier.fillMaxWidth()) {
                Text("⭐ GIOCATORE DEL MESE  " + mese, Modifier.padding(10.dp), fontWeight = FontWeight.ExtraBold, color = AC.PaperText, fontSize = 13.sp)
            }
        }
        item { RosaTable(players, onToggleStarter, { sheet = it }, onRole, forme, Color(team.colorPrimary) to Color(team.colorSecondary)) }
        item { FormazioneCard(players, formation, onFormation, onCoach) }
        item { GlassCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) { TacticsPicker(press, line, onPress, onLine) } } }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SectionTitle("Allenamento")
                    Text("Focus ${training.focus.label.lowercase()}" +
                        (if (training.focus != it.androcalcio.engine.TrainFocus.RIPOSO) " · intensità ${training.intensity.label.lowercase()}" else "") +
                        ". Rosa per reparto, parametri e allenatori dei fondamentali.",
                        style = MaterialTheme.typography.bodySmall, color = AC.TextDim)
                    PcAction(onClick = onAllenamento, modifier = Modifier.fillMaxWidth()) { Text("Apri Allenamento") }
                }
            }
        }
        item { PreparatoreCapoCard(capoAuto, capoAssunto, capoReport, onCapoAuto) }
        item { SquadraBCard(players, squadraB, onSquadraB, risultatiB) }
    }
}

/** Testata della rosa come in PC Calcio: stemma, nome e media dei titolari a stelle. */
@Composable
private fun MediaSquadraBar(team: Team, players: List<Player>) {
    val media = if (players.isEmpty()) 0 else players.sortedByDescending { it.overall }.take(11).map { it.overall }.average().toInt()
    val shape = RoundedCornerShape(2.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape)
            .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(AC.NavyTop, AC.NavyBottom)))
            .border(2.dp, AC.NavyBorder, shape).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Crest(team, 36.dp)
        Column(Modifier.weight(1f).padding(start = 8.dp)) {
            Text(team.name.uppercase(), color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp, maxLines = 1)
            Text("MEDIA SQUADRA", color = AC.NavyText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        Stelle(it.androcalcio.engine.Staffing.mezzeStelle(media), 16.sp, AC.Accent)
        Text(" $media", color = AC.Neon, fontWeight = FontWeight.Black, fontSize = 18.sp)
    }
}

private fun roleName(r: String) = when (r) { "P" -> "POR"; "D" -> "DIF"; "C" -> "MED"; else -> "ATT" }

/** Ordine dei gruppi di ruolo in rosa: portieri, difensori, centrocampisti, attaccanti. */
private fun ordineRuolo(r: String) = when (r) { "P" -> 0; "D" -> 1; "C" -> 2; else -> 3 }
private fun ruoloTitolo(r: String) = when (r) { "P" -> "PORTIERI"; "D" -> "DIFENSORI"; "C" -> "CENTROCAMPISTI"; else -> "ATTACCANTI" }

/** Rosa a tabella su carta bianca (stile PC Calcio 7). Scorre in orizzontale per mostrare tutte le colonne. */
@Composable
private fun RosaTable(
    players: List<Player>, onToggleStarter: (Player) -> Unit, onOpen: (Player) -> Unit,
    onRole: (Player, String) -> Unit, forme: Map<Long, Double> = emptyMap(),
    maglia: Pair<Color, Color>? = null
) {
    val stats = listOf("EN", "VE", "RE", "AG", "QU", "SF", "MO", "ME")
    val statColor = listOf(AC.ColEn, AC.ColBlue, AC.ColBlue, AC.ColBlue, AC.ColBlue, AC.ColBlue, AC.ColGreen, AC.ColOrange)
    var roleFor by remember { mutableStateOf<Player?>(null) }
    roleFor?.let { rp ->
        AlertDialog(
            onDismissRequest = { roleFor = null },
            title = { Text("Ruolo di ${rp.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Ruolo naturale al 100%. Gli affini pesano con la loro affinità.",
                        color = AC.TextDim, style = MaterialTheme.typography.bodySmall)
                    TacticalRoles.options(rp).forEach { (r, a) ->
                        PcChip(
                            selected = TacticalRoles.assigned(rp) == r,
                            onClick = { onRole(rp, if (r == rp.pos) "" else r); roleFor = null },
                            label = { Text("${TacticalRoles.label(r)} · $a%") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = { PcAction(onClick = { roleFor = null }) { Text("Chiudi") } }
        )
    }
    PaperPanel(Modifier.fillMaxWidth()) {
        Column(Modifier.horizontalScroll(rememberScrollState())) {
            Row(Modifier.padding(horizontal = 6.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                HeadCell("T", AC.PaperText, Modifier.width(24.dp))
                HeadCell("N°", AC.PaperText, Modifier.width(26.dp))
                HeadCell("", AC.PaperText, Modifier.width(25.dp))
                HeadCell("GIOCATORE", AC.PaperText, Modifier.width(118.dp), TextAlign.Start)
                HeadCell("", AC.PaperText, Modifier.width(62.dp))
                stats.forEachIndexed { i, h -> HeadCell(h, statColor[i], Modifier.width(30.dp)) }
                HeadCell("CT", AC.ColGreen, Modifier.width(28.dp))
                HeadCell("RUOLO", AC.PaperText, Modifier.width(74.dp))
            }
            // Sezioni come nell'originale: titolari, convocati (panchina), non convocati (infortunati)
            val tit = players.filter { it.starter && Infortuni.convocabile(it) }
            val conv = players.filter { !it.starter && Infortuni.convocabile(it) }
            val fuori = players.filter { !Infortuni.convocabile(it) }
            // Tre fasce colorate ben distinte: in campo (verde), in panchina (arancio), indisponibili (rosso)
            val sezioni = listOf(
                Triple("IN CAMPO · TITOLARI ${tit.size}/11", tit, AC.ColGreen),
                Triple("A DISPOSIZIONE · PANCHINA ${conv.size}", conv, AC.ColOrange),
                Triple("INDISPONIBILI · INFERMERIA ${fuori.size}", fuori, AC.ColEn))
            Text("Tocca il quadratino a sinistra per mettere un giocatore in campo o in panchina.",
                Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 10.sp, color = AC.PaperDim)
            var idx = 0
            sezioni.forEach { (titolo, lista, colSez) -> if (lista.isNotEmpty()) {
                Text(titolo, Modifier.fillMaxWidth().background(colSez).padding(vertical = 5.dp),
                    textAlign = TextAlign.Center, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            var ruoloCorrente = ""
            lista.sortedBy { ordineRuolo(it.role) }.forEach { p ->
                if (p.role != ruoloCorrente) {   // intestazione per ogni gruppo di ruolo
                    ruoloCorrente = p.role
                    Text("— ${ruoloTitolo(p.role)} —", Modifier.fillMaxWidth().background(AC.PaperLine).padding(vertical = 2.dp),
                        textAlign = TextAlign.Center, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = AC.PaperText)
                }
                val i = idx++
                PaperRow(i, Modifier.clickable { onOpen(p) }) {
                    Text(when { !Infortuni.convocabile(p) -> "✚"; p.starter -> "T"; else -> "P" },
                        Modifier.width(24.dp).padding(2.dp).background(when { !Infortuni.convocabile(p) -> AC.ColEn; p.starter -> AC.ColGreen; else -> AC.ColOrange })
                            .clickable(enabled = Infortuni.convocabile(p)) { onToggleStarter(p) },
                        color = Color.White, textAlign = TextAlign.Center, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    Text(if (p.numero > 0) "${p.numero}" else "-", Modifier.width(26.dp), textAlign = TextAlign.Center,
                        fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AC.PaperText)
                    androidx.compose.runtime.CompositionLocalProvider(it.androcalcio.ui.components.LocalMagliaSquadra provides maglia) {
                        it.androcalcio.ui.components.Avatar(p.name, 22.dp, Modifier.padding(end = 3.dp))
                    }
                    it.androcalcio.ui.components.RuoloChip(p.role, p.pos, Modifier.padding(end = 3.dp))
                    Text(it.androcalcio.engine.Forma.icona(forme[p.id]) + p.name + if (p.injuredRounds > 0) " ✚" else "", Modifier.width(88.dp), maxLines = 1,
                        color = if (p.injuredRounds > 0) AC.ColEn else AC.PaperText,
                        fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    it.androcalcio.ui.components.StelleGiocatore(p, 11.sp, Color(0xFFE0A800), Modifier.width(62.dp))
                    val values = listOf(p.condition, p.ve, p.re, p.ag, p.qu, p.fo, p.morale, p.overall)
                    values.forEachIndexed { k, v ->
                        Text("$v", Modifier.width(30.dp), textAlign = TextAlign.Center, fontSize = 12.sp,
                            fontWeight = if (k == 7) FontWeight.ExtraBold else FontWeight.Medium,
                            color = if (k == 0) (if (v < 60) AC.ColEn else if (v < 80) AC.ColOrange else AC.PaperText)
                                    else if (k == 6) (if (v < 50) AC.ColEn else if (v < 65) AC.ColOrange else AC.PaperText)
                                    else coloreValore(v))
                    }
                    Text("${p.contract}", Modifier.width(28.dp), textAlign = TextAlign.Center, fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold, color = coloreContratto(p.contract))
                    // Ruolo in campo con l'affinità: tocca per passare al ruolo affine successivo
                    val opts = TacticalRoles.options(p)
                    val cur = TacticalRoles.assigned(p)
                    val affCur = opts.firstOrNull { it.first == cur }?.second ?: 100
                    Text(
                        if (p.pos.isEmpty()) roleName(p.role) else "$cur $affCur%",
                        Modifier.width(74.dp).clickable(enabled = opts.size > 1) { roleFor = p },
                        textAlign = TextAlign.Center,
                        fontSize = 11.sp, fontWeight = FontWeight.ExtraBold,
                        color = if (affCur < 100) AC.ColOrange else AC.PaperText
                    )
                }
            }
            } }
        }
    }
}

@Composable
fun FinanzeScreen(
    team: Team?, players: List<Player>, movimenti: List<Movimento> = emptyList(),
    onExpand: () -> Unit = {}, onSponsor: (String) -> Unit = {},
    livAllenamento: Int = 1, livVivaio: Int = 1, onUpgrade: (String) -> Unit = {},
    insurance: Int = 0, onInsurance: (Int) -> Unit = {},
    bilancioStagione: List<Movimento> = emptyList(), stagione: String = "",
    mutui: List<Mutui.Mutuo> = emptyList(), onMutuo: (Int, Long) -> Unit = { _, _ -> }, onEstingui: (Int) -> Unit = {},
    rateMercato: Boolean = false, onRate: (Boolean) -> Unit = {}, debitoRate: Long = 0L, onRifinanzia: (Int, Int) -> Unit = { _, _ -> },
    extra: it.androcalcio.AndrocalcioViewModel.FinExtra = it.androcalcio.AndrocalcioViewModel.FinExtra(),
    onRivendita: (Boolean) -> Unit = {}, onNuovoStadio: (Int) -> Unit = {}, onCuraPrato: (Int) -> Unit = {},
    fondiFm: @Composable () -> Unit = {}
) {
    if (team == null) return
    val wages = players.sumOf { it.salary }
    val gate = (team.stadiumCapacity * team.ticketPrice * 0.7).toLong()
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Situazione: tabella a due colonne
        PaperPanel(Modifier.fillMaxWidth()) {
            listOf(
                "Budget mercato" to money(team.budget),
                "Budget ingaggi (annuo)" to money(team.wageBudget),
                "Ingaggi della rosa (annui)" to money(wages),
                "Incasso stimato a partita" to money(gate),
                "Prezzo biglietto" to "€ ${team.ticketPrice}",
                "Stadio" to "${team.stadiumCapacity} posti",
                "Sponsor" to team.sponsor
            ).forEachIndexed { i, (k, v) ->
                PaperRow(i) {
                    Text(k, Modifier.weight(1f), color = AC.PaperText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(v, color = if (i == 0) AC.ColGreen else AC.ColBlue, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        fondiFm()
        GlassCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SectionTitle("Stadio")
                Text(
                    "+${Stadium.STEP} posti per ${money(Stadium.blockCost)}. Più posti, più incasso. Tetto ${Stadium.MAX_CAPACITY}.",
                    color = AC.TextDim, style = MaterialTheme.typography.bodySmall
                )
                PcButton("Amplia stadio", onExpand, main = true,
                    enabled = Stadium.canExpand(team.stadiumCapacity) && team.budget >= Stadium.blockCost)

                SectionTitle("Strutture")
                listOf(Strutture.ALLENAMENTO to livAllenamento, Strutture.VIVAIO to livVivaio).forEach { (tipo, liv) ->
                    Text("${if (tipo == Strutture.ALLENAMENTO) "Centro di allenamento" else "Vivaio"} · livello $liv/${Strutture.MAX}",
                        color = AC.Text, style = MaterialTheme.typography.titleSmall)
                    Text(Strutture.descrizione(tipo, liv) + " · manutenzione " + money(Strutture.manutenzione(liv)) + " l'anno",
                        color = AC.TextDim, style = MaterialTheme.typography.bodySmall)
                    PcButton(if (liv >= Strutture.MAX) "Livello massimo" else "Migliora · ${money(Strutture.costo(liv))}",
                        { onUpgrade(tipo) }, main = true, enabled = liv < Strutture.MAX && team.budget >= Strutture.costo(liv))
                }

                SectionTitle("Sponsor e merchandising")
                Text(
                    "Incassati a fine stagione. Maglie e merchandising: vedi la schermata Maglie.",
                    color = AC.TextDim, style = MaterialTheme.typography.bodySmall
                )
                Text("Gli sponsor si gestiscono in Dirigenza (fino a 5 contratti pluriennali).",
                    color = AC.TextDim, style = MaterialTheme.typography.bodySmall)

                SectionTitle("Assicurazione infortuni")
                Text(
                    "Premio a fine stagione; rimborsa una quota dell'ingaggio per ogni settimana di stop.",
                    color = AC.TextDim, style = MaterialTheme.typography.bodySmall
                )
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        Insurance.NONE to "Nessuna",
                        Insurance.BASE to "Base · ${money(Insurance.premium(Insurance.BASE))} (50%)",
                        Insurance.FULL to "Completa · ${money(Insurance.premium(Insurance.FULL))} (100%)"
                    ).forEach { (lvl, label) -> PcButton(label, { onInsurance(lvl) }, main = insurance == lvl) }
                }
            }
        }

        // Mutui bancari
        GlassCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SectionTitle("Mutui bancari")
                Text(
                    "Soldi subito nel budget, rata a fine stagione (capitale + interessi). Una banca alla volta, debito massimo ${money(Mutui.TETTO_DEBITO)}. " +
                        "Se a fine stagione non c'è budget, scatta la mora del ${(Mutui.MORA * 100).toInt()}%. Debito attuale: ${money(Mutui.debitoTotale(mutui))}.",
                    color = AC.TextDim, style = MaterialTheme.typography.bodySmall
                )
                val deb = Mutui.debitoTotale(mutui)
                Text("Fiducia del presidente: ${Mutui.fiducia(deb)}%" + if (Mutui.taglio(deb) > 0) " · taglio previsto ${money(Mutui.taglio(deb))}" else "",
                    color = if (Mutui.fiducia(deb) < 60) AC.ColEn else AC.TextDim, style = MaterialTheme.typography.bodySmall)
                Text("Acquisti a rate: metà del prezzo subito, metà a fine stagione." + if (debitoRate > 0) " Da saldare: ${money(debitoRate)}." else "",
                    color = AC.TextDim, style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PcChip(!rateMercato, { onRate(false) }, { Text("Pago tutto") })
                    PcChip(rateMercato, { onRate(true) }, { Text("A rate") })
                }
                Mutui.banche.forEach { b ->
                    val attivo = mutui.firstOrNull { it.banca == b.id }
                    Text(b.nome, color = AC.Text, style = MaterialTheme.typography.titleSmall)
                    Text("\"${b.slogan}\"", color = AC.TextDim, style = MaterialTheme.typography.bodySmall, fontStyle = FontStyle.Italic)
                    Text("Tasso ${"%.1f".format(b.tasso * 100)}% · fino a ${money(b.tetto)} · ${b.anni} anni",
                        color = AC.TextDim, style = MaterialTheme.typography.bodySmall)
                    if (attivo != null) {
                        Text("In corso: residuo ${money(attivo.residuo)}, rata ${money(attivo.rata)}, ancora ${attivo.anni} anni.",
                            color = AC.ColOrange, style = MaterialTheme.typography.bodySmall)
                        PcButton("Estingui · ${money(Mutui.costoEstinzione(attivo))}", { onEstingui(b.id) },
                            enabled = team.budget >= Mutui.costoEstinzione(attivo))
                        val piuEconomiche = Mutui.banche.filter { x -> x.tasso < attivo.tasso && mutui.none { it.banca == x.id } && attivo.residuo <= x.tetto }
                        if (piuEconomiche.isNotEmpty()) {
                            Text("Rifinanzia (penale ${money(Mutui.penaleRifinanziamento(attivo))}):", color = AC.TextDim, style = MaterialTheme.typography.bodySmall)
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                piuEconomiche.forEach { x -> PcChip(false, { onRifinanzia(b.id, x.id) }, { Text("${x.nome.take(18)}… ${"%.1f".format(x.tasso * 100)}%") }) }
                            }
                        }
                    } else {
                        val max = Mutui.massimo(b, mutui)
                        val importi = listOf(1_000_000L, max / 2, max).map { (it / 100_000L) * 100_000L }
                            .filter { it >= 500_000L && it <= max }.distinct()
                        if (importi.isEmpty()) Text("Non disponibile (debito massimo raggiunto).", color = AC.TextDim, style = MaterialTheme.typography.bodySmall)
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            importi.forEach { imp ->
                                PcButton("${money(imp)} · rata ${money(Mutui.rata(imp, b.tasso, b.anni))}", { onMutuo(b.id, imp) })
                            }
                        }
                    }
                }
            }
        }

        FinanzeV06(team, extra, onRivendita, onNuovoStadio, onCuraPrato)

        // Bilancio di stagione
        val righe = remember(bilancioStagione) { Bilancio.riepilogo(bilancioStagione) }
        val entrate = righe.sumOf { it.entrate }
        val uscite = righe.sumOf { it.uscite }
        SectionTitle("Bilancio di stagione $stagione")
        PaperPanel(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(horizontal = 6.dp, vertical = 5.dp)) {
                HeadCell("CATEGORIA", AC.PaperText, Modifier.weight(1f), TextAlign.Start)
                HeadCell("ENTRATE", AC.ColGreen, Modifier.width(78.dp), TextAlign.End)
                HeadCell("USCITE", AC.ColEn, Modifier.width(78.dp), TextAlign.End)
            }
            if (righe.isEmpty()) {
                PaperRow(0) { Text("Nessun movimento in questa stagione.", color = AC.PaperText, fontSize = 12.sp) }
            }
            righe.forEachIndexed { i, r ->
                PaperRow(i) {
                    Text(r.categoria, Modifier.weight(1f), color = AC.PaperText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(if (r.entrate > 0) money(r.entrate) else "-", Modifier.width(78.dp), textAlign = TextAlign.End,
                        color = AC.PaperText, fontSize = 12.sp)
                    Text(if (r.uscite > 0) money(r.uscite) else "-", Modifier.width(78.dp), textAlign = TextAlign.End,
                        color = AC.PaperText, fontSize = 12.sp)
                }
            }
            if (righe.isNotEmpty()) {
                val risultato = entrate - uscite
                PaperRow(righe.size) {
                    Text("TOTALE", Modifier.weight(1f), color = AC.PaperText, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    Text(money(entrate), Modifier.width(78.dp), textAlign = TextAlign.End, color = AC.ColGreen,
                        fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    Text(money(uscite), Modifier.width(78.dp), textAlign = TextAlign.End, color = AC.ColEn,
                        fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
                PaperRow(righe.size + 1) {
                    Text("RISULTATO", Modifier.weight(1f), color = AC.PaperText, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    Text((if (risultato >= 0) "+" else "") + money(risultato), color = if (risultato >= 0) AC.ColGreen else AC.ColEn,
                        fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        GraficoCassa(movimenti)

        // Movimenti di cassa
        SectionTitle("Movimenti di cassa")
        PaperPanel(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(horizontal = 6.dp, vertical = 5.dp)) {
                HeadCell("VOCE", AC.PaperText, Modifier.weight(1f), TextAlign.Start)
                HeadCell("IMPORTO", AC.ColBlue, Modifier.width(76.dp), TextAlign.End)
                HeadCell("SALDO", AC.ColOrange, Modifier.width(76.dp), TextAlign.End)
            }
            if (movimenti.isEmpty()) {
                PaperRow(0) { Text("Nessun movimento registrato.", color = AC.PaperText, fontSize = 12.sp) }
            }
            movimenti.forEachIndexed { i, m ->
                PaperRow(i) {
                    Column(Modifier.weight(1f)) {
                        Text(m.label, color = AC.PaperText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(m.season, color = AC.PaperLine, fontSize = 10.sp)
                    }
                    Text((if (m.importo >= 0) "+" else "") + money(m.importo), Modifier.width(76.dp), textAlign = TextAlign.End,
                        color = if (m.importo >= 0) AC.ColGreen else AC.ColEn, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    Text(money(m.saldo), Modifier.width(76.dp), textAlign = TextAlign.End, color = AC.PaperText, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun ComingSoon(s: Screen) {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        GlassCard {
            Column(
                Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(s.icon, contentDescription = s.label, tint = AC.Accent)
                Text(
                    s.label,
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    "In arrivo nei prossimi passi",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AC.TextDim
                )
            }
        }
    }
}

/** Modulo, conteggio dei titolari per ruolo e proposta dell'allenatore. */
@Composable
private fun FormazioneCard(
    players: List<Player>, formation: Formation,
    onFormation: (Formation) -> Unit, onCoach: () -> Unit
) {
    val xi = players.filter { it.starter }
    val need = Lineup.needs(formation)
    GlassCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Formazione", style = MaterialTheme.typography.titleMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(Formation.values().toList()) { f ->
                    PcChip(selected = f == formation, onClick = { onFormation(f) }, label = { Text(f.label) })
                }
            }
            val ok = xi.size == 11 && need.all { (r, n) -> xi.count { it.role == r } == n }
            Text(
                "Titolari ${xi.size}/11 · " + need.entries.joinToString("  ") { (r, n) -> "$r ${xi.count { it.role == r }}/$n" },
                color = if (ok) AC.Ok else AC.Warn, style = MaterialTheme.typography.bodySmall
            )
            if (xi.any { !Infortuni.convocabile(it) }) Text(
                "Hai titolari infortunati: in partita l'allenatore li sostituisce.",
                color = AC.Danger, style = MaterialTheme.typography.bodySmall
            )
            if (xi.isEmpty()) Text("Nessun titolare scelto: decide l'allenatore.",
                color = AC.TextDim, style = MaterialTheme.typography.bodySmall)
            PcAction(onClick = onCoach) { Text("Chiedi all'allenatore") }
            Text("Tocca ● / ○ per mettere o togliere un titolare.",
                color = AC.TextDim, style = MaterialTheme.typography.bodySmall)
        }
    }
}

/** Root: rende disponibili da ovunque la scheda giocatore e il caricamento dei suoi dati. */
@Composable
fun AndrocalcioApp(vm: AndrocalcioViewModel = viewModel()) {
    var schedaAperta by remember { mutableStateOf<Player?>(null) }
    var squadraAperta by remember { mutableStateOf<Team?>(null) }
    var nazioneAperta by remember { mutableStateOf<String?>(null) }
    var cercaAperta by remember { mutableStateOf(false) }
    var allenatoreAperto by remember { mutableStateOf<Long?>(null) }
    var avatarAperto by remember { mutableStateOf<String?>(null) }
    val avatarMod by vm.avatar.collectAsStateWithLifecycle()
    val squadre by vm.teams.collectAsStateWithLifecycle()
    val tutti by vm.allPlayers.collectAsStateWithLifecycle()
    val testoPct by vm.testoPct.collectAsStateWithLifecycle()
    val tutorial by vm.tutorial.collectAsStateWithLifecycle()
    val avviata by vm.started.collectAsStateWithLifecycle()
    val dens = androidx.compose.ui.platform.LocalDensity.current
    // Scelta della lingua: solo la prima volta (poi si cambia in Opzioni)
    var linguaOk by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(Lingua.scelta) }
    if (!linguaOk) { SceltaLingua { linguaOk = true }; return }
    // Intro di 10 secondi a ogni avvio dell'app (non dopo una rotazione); un tocco la salta
    var intro by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(!vm.dopoCaricamento) }
    if (intro) { IntroScena { intro = false }; return }
    // Musica dei menu (22/12): tace in partita e quando l'app non si vede
    val opMusica by vm.opzioni.collectAsStateWithLifecycle()
    val inPartita = vm.live.collectAsStateWithLifecycle().value != null
    val ctxMusica = LocalContext.current
    var davanti by remember { mutableStateOf(true) }
    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_START) { davanti = true }
    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_STOP) { davanti = false; it.androcalcio.audio.MusicaMenu.aggiorna(ctxMusica, false) }
    LaunchedEffect(opMusica.musicaMenu, opMusica.suoni, inPartita, davanti) {
        it.androcalcio.audio.MusicaMenu.aggiorna(ctxMusica, opMusica.musicaMenu && opMusica.suoni && !inPartita && davanti)
    }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { it.androcalcio.audio.MusicaMenu.libera() } }
    // Menu iniziale: solo Nuova carriera e Carica carriera
    var menu by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(!vm.dopoCaricamento) }
    if (menu) {
        MenuIniziale(
            ultima = vm.selectedTeam.collectAsStateWithLifecycle().value?.name ?: if (vm.carrieraInCorso) "in corso" else null,
            slots = vm.slots.collectAsStateWithLifecycle().value,
            onNuova = { vm.nuovaCarriera(); menu = false },
            onContinua = { menu = false },
            onCaricaSlot = { vm.loadSlot(it) })
        return
    }
    // Offerta partita dalla scheda del giocatore (da qualunque schermata)
    var offertaA by remember { mutableStateOf<Player?>(null) }
    var offertaDaScheda by remember { mutableStateOf(false) }
    val miaSquadra = vm.selectedTeam.collectAsStateWithLifecycle().value
    CompositionLocalProvider(
        androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(dens.density, dens.fontScale * testoPct / 100f),
        LocalApriGiocatore provides { schedaAperta = it },
        LocalCaricaGiocatore provides { vm.dettaglioGiocatore(it) },
        LocalAzioni provides AzioniGiocatore(
            vm.selectedTeam.collectAsStateWithLifecycle().value?.id ?: -1L, vm.preferiti.collectAsStateWithLifecycle().value, vm.capitanoScelto.collectAsStateWithLifecycle().value,
            vm.allenamentoInd.collectAsStateWithLifecycle().value,
            { vm.togglePreferito(it) }, { vm.scegliCapitano(it) }, { p, f -> vm.setAllenamentoInd(p, f) },
            vm.viceScelto.collectAsStateWithLifecycle().value, { vm.scegliVice(it) },
            { p, tid, r -> vm.assegnaTutor(p, tid, r) }, { vm.togliTutor(it) },
            puoOffrire = { p -> miaSquadra != null && p.teamId != miaSquadra.id && (p.teamId == it.androcalcio.engine.Market.SVINCOLATO_ID ||
                squadre.any { t -> t.id == p.teamId && !AllStar.isAllStar(t) }) },
            onOfferta = { offertaA = it }),
        LocalApriSquadra provides { squadraAperta = it },
        LocalApriSquadraPerNome provides { n -> squadre.firstOrNull { it.name == n }?.let { squadraAperta = it } },
        LocalApriNazione provides { nazioneAperta = it },
        LocalApriCerca provides { cercaAperta = true },
        LocalApriAllenatore provides { allenatoreAperto = it },
        it.androcalcio.ui.components.LocalAvatarModificati provides avatarMod,
        it.androcalcio.ui.components.LocalModificaAvatar provides { n -> avatarAperto = n }
    ) {
        AndrocalcioContenuto(vm)
        if (tutorial && avviata) TutorialDialog { vm.chiudiTutorial() }
        schedaAperta?.let { p -> SchedaGiocatore(p, null, onClose = { schedaAperta = null }) }
        if (miaSquadra != null) offertaA?.let { p ->
            val rosa by vm.players.collectAsStateWithLifecycle()
            val clubOk by vm.clubAccepted.collectAsStateWithLifecycle()
            TrattativaDialog(p, miaSquadra, squadre.associateBy { it.id }, rosa, clubOk, { x, y -> vm.wageAsk(x, y) }, vm.wageRoom(),
                { x, y -> vm.consiglioVice(x, y) }, { vm.preContratto(it) },
                { x, price, w, y -> offertaDaScheda = true; vm.offer(x, price, w, y) },
                { x, soldi, mie, y -> offertaDaScheda = true; vm.offerConContropartite(x, soldi, mie, y) }) { offertaA = null }
        }
        if (offertaDaScheda) {
            val risposta by vm.offerResult.collectAsStateWithLifecycle()
            RisultatoOfferta(risposta, { x, price, w, y -> vm.offer(x, price, w, y) }) { vm.clearOffer(); offertaDaScheda = false }
        }
        squadraAperta?.let { t -> SquadraSchedaDialog(t, { x -> vm.infoSquadra(x) }, { squadraAperta = null }) }
        if (cercaAperta) CercaDialog(squadre, tutti) { cercaAperta = false }
        allenatoreAperto?.let { id -> AllenatoreDialog(id, vm) { allenatoreAperto = null } }
        avatarAperto?.let { n ->
            AvatarEditorDialog(n, it.androcalcio.engine.AvatarGen.specDi(n, avatarMod), avatarMod.containsKey(n),
                { sp -> vm.salvaAvatar(n, sp) }, { vm.salvaAvatar(n, null) }, { avatarAperto = null })
        }
        nazioneAperta?.let { n ->
            val asIds = squadre.filter { it.nazione == AllStar.NAZIONE }.map { it.id }.toSet()
            NazioneSchedaDialog(n, tutti.filter { it.teamId !in asIds }, squadre, { nazioneAperta = null })
        }
    }
}


/** Colore di ogni categoria di messaggi (come in FM27): partita blu, mercato verde, giocatori arancio, staff viola. */
fun coloreCategoria(c: it.androcalcio.engine.Posta.Cat): Color = when (c) {
    it.androcalcio.engine.Posta.Cat.PARTITA -> Color(0xFF1E5FC8)
    it.androcalcio.engine.Posta.Cat.MERCATO -> Color(0xFF2E8B3A)
    it.androcalcio.engine.Posta.Cat.GIOCATORI -> Color(0xFFD96A00)
    it.androcalcio.engine.Posta.Cat.STAFF -> Color(0xFF7B3FC4)
}
