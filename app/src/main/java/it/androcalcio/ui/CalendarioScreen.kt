package it.androcalcio.ui

import it.androcalcio.engine.CoppeEuropee
import it.androcalcio.engine.DateGiornate
import it.androcalcio.engine.Divisioni
import it.androcalcio.ui.components.PcAction
import it.androcalcio.ui.components.PcChip

import androidx.compose.runtime.remember
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import it.androcalcio.engine.Friendlies
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.layout.Arrangement
import it.androcalcio.engine.Mentality
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import it.androcalcio.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import it.androcalcio.data.MatchResult
import it.androcalcio.data.Team
import it.androcalcio.engine.standings
import it.androcalcio.engine.Cup
import it.androcalcio.engine.Turni
import it.androcalcio.ui.components.SectionTitle
import it.androcalcio.ui.components.Crest
import it.androcalcio.ui.theme.AC
import it.androcalcio.ui.components.HeadCell
import it.androcalcio.ui.components.PaperRow
import it.androcalcio.ui.components.PaperPanel
import it.androcalcio.ui.components.PcButton
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarioScreen(
    team: Team?,
    teams: List<Team>,
    matches: List<MatchResult>,
    onNext: () -> Unit,
    season: String,
    onClose: () -> Unit,
    mentality: Mentality = Mentality.EQUILIBRATA,
    onMentality: (Mentality) -> Unit = {},
    onNextLive: () -> Unit = onNext,
    cupMatches: List<MatchResult> = emptyList(),
    friendlyMatches: List<MatchResult> = emptyList(),
    onRequestFriendly: (Long) -> Unit = {},
    onPlayFriendlies: () -> Unit = {},
    inviti: List<Long> = emptyList(), onInvito: (Long) -> Unit = {},
    onSimulaFino: (Int) -> Unit = {},
    giorno: it.androcalcio.AndrocalcioViewModel.GiornoStato? = null,
    onAttivita: (it.androcalcio.engine.CalendarioGiorni.Attivita) -> Unit = {},
    onSalta: () -> Unit = {},
    onMercato: () -> Unit = {},
    sceltaAmichevoli: String? = "IO",
    onSceltaAmichevoli: (Boolean) -> Unit = {},
    forza: Map<Long, Int> = emptyMap(),
    onAmichevoleSosta: () -> Unit = {}
) {
    var askNext by remember { mutableStateOf(false) }
    var chiediAmichevoli by remember { mutableStateOf(false) }
    var amichevoliAperte by rememberSaveable { mutableStateOf(false) }
    if (askNext) AlertDialog(
        onDismissRequest = { askNext = false },
        title = { Text("La tua partita") },
        text = {
            val ctx = androidx.compose.ui.platform.LocalContext.current
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PcAction(onClick = { askNext = false; onNext() }, modifier = Modifier.fillMaxWidth()) { Text("Simula partita") }
                Text("Il risultato arriva subito.", fontSize = 11.sp)
                PcAction(onClick = { askNext = false; it.androcalcio.engine.ModoPartita.giocaTutto = false; Vista3D.imposta(ctx, false); onNextLive() }, modifier = Modifier.fillMaxWidth()) { Text("Simula in 2D") }
                Text("La guardi dall'alto, con pausa, cambi e mentalità.", fontSize = 11.sp)
                PcAction(onClick = { askNext = false; it.androcalcio.engine.ModoPartita.giocaTutto = false; Vista3D.imposta(ctx, true); onNextLive() }, modifier = Modifier.fillMaxWidth()) { Text("Simula in 3D") }
                Text("La guardi in 3D; con il tasto 🎮 Entra giochi tu le occasioni.", fontSize = 11.sp)
                PcAction(onClick = { askNext = false; it.androcalcio.engine.ModoPartita.giocaTutto = true; Vista3D.imposta(ctx, true); onNextLive() }, modifier = Modifier.fillMaxWidth()) { Text("Gioca in 3D") }
                Text("Giochi tu ogni occasione, in attacco e in difesa, con croce e tasti come in ISS Deluxe.", fontSize = 11.sp)
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = { askNext = false }) { Text("Annulla") } }
    )
    if (team == null) return
    if (amichevoliAperte) {
        AmichevoliScreen(team, teams, friendlyMatches, { onRequestFriendly(it) }, onPlayFriendlies, { amichevoliAperte = false }, inviti, onInvito, forza)
        return
    }
    val byId = teams.associateBy { it.id }
    var tab by rememberSaveable { mutableStateOf(CalendarioApertura.prendi()) }
    var round by rememberSaveable { mutableStateOf(0) } // 0 = automatica
    val nextRound = matches.filter { !it.played }.minOfOrNull { it.round }
    val cupPending = cupMatches.any { !it.played }
    val pending = nextRound != null || cupPending
    val lastRound = matches.maxOfOrNull { it.round } ?: 1
    val shown = if (round == 0) (nextRound ?: lastRound) else round
    val tutte = matches + cupMatches
    // Il turno successivo che ti riguarda: i turni di coppa in cui non giochi passano da soli
    val miaProssima = tutte.any { !it.played && (it.homeTeamId == team.id || it.awayTeamId == team.id) }
    // Prima del campionato servono almeno cinque amichevoli fissate e giocate
    val amichevoliPronte = friendlyMatches.size >= Friendlies.MIN && friendlyMatches.all { it.played }
    val bloccoAmichevoli = false   // le amichevoli non sono obbligatorie

    // Tutta la pagina scorre (Marco 07/12: la lista delle partite restava tagliata)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PcButton("Calendario", { tab = 0 }, Modifier.weight(1f), main = tab == 0)
            PcButton("Campionato", { tab = 1 }, Modifier.weight(1f), main = tab == 1)
            PcButton("Coppa", { tab = 2 }, Modifier.weight(1f), main = tab == 2)
            PcButton("Tutte", { tab = 3 }, Modifier.weight(1f), main = tab == 3)
        }
        if (chiediAmichevoli) androidx.compose.material3.AlertDialog(
            onDismissRequest = { chiediAmichevoli = false },
            title = { Text("Amichevoli di quest'anno") },
            text = { Text("Vuoi delegare la scelta delle squadre all'allenatore in seconda o sceglierle tu? La domanda si ripete a ogni inizio stagione.") },
            confirmButton = { androidx.compose.material3.TextButton({
                chiediAmichevoli = false; onSceltaAmichevoli(true)
                onAttivita(it.androcalcio.engine.CalendarioGiorni.Attivita.AMICHEVOLE); amichevoliAperte = true
            }) { Text("Delego all'allenatore in seconda") } },
            dismissButton = { androidx.compose.material3.TextButton({
                chiediAmichevoli = false; onSceltaAmichevoli(false)
                onAttivita(it.androcalcio.engine.CalendarioGiorni.Attivita.AMICHEVOLE); amichevoliAperte = true
            }) { Text("Scelgo io") } }
        )
        // Scheda Campionato: solo la classifica, a pieno schermo (niente riquadro del giorno né pulsanti di gioco)
        if (tab != 1) {
        if (giorno != null) GiornoCard(giorno, { a ->
            if (a == it.androcalcio.engine.CalendarioGiorni.Attivita.AMICHEVOLE && sceltaAmichevoli == null) chiediAmichevoli = true
            else {
                onAttivita(a)
                if (a == it.androcalcio.engine.CalendarioGiorni.Attivita.AMICHEVOLE) amichevoliAperte = true
            }
        }, onSalta)
        val giornoOk = giorno == null || giorno.prossima == null || giorno.giornoPartita
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            // Chiede 2D o simulazione solo se la tua squadra gioca nella prossima giornata
            PcButton("Prossima giornata", {
                round = 0
                if (miaProssima) { askNext = true } else { onNext() }
            }, Modifier.fillMaxWidth(), main = true, enabled = pending && !bloccoAmichevoli)
        }
        // Simula fino a: 5 giornate, apertura del mercato invernale, vigilia del prossimo derby
        if (nextRound != null && !bloccoAmichevoli) {
            val totali = lastRound
            val mercato = totali / 2 - 2
            val derby = matches.filter { !it.played && (it.homeTeamId == team.id || it.awayTeamId == team.id) }.sortedBy { it.round }
                .firstOrNull { m -> val o = byId[if (m.homeTeamId == team.id) m.awayTeamId else m.homeTeamId]; o != null && it.androcalcio.engine.Rivalita.isDerby(team.name, o.name) }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Simula fino a:", color = AC.Text, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterVertically))
                PcChip(false, { round = 0; onSimulaFino(nextRound + 4) }, { Text("+5 giornate") })
                if (nextRound <= mercato) PcChip(false, { round = 0; onSimulaFino(mercato) }, { Text("Mercato invernale") })
                if (derby != null && derby.round > nextRound) PcChip(false, { round = 0; onSimulaFino(derby.round - 1) }, { Text("Vigilia del derby (${DateGiornate.giorno(DateGiornate.anno(season), derby.round)})") })
            }
        }
        }


        if (!pending && matches.isNotEmpty()) {
            PcButton("Chiudi stagione e passa alla successiva", { round = 0; onClose() }, Modifier.fillMaxWidth(), main = true)
        }

        if (tab == 2) {
            Text("Coppa ${team.nazione} · $season", color = AC.Text,
                style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            Column {
                SectionTitle("Amichevoli di precampionato")
                PcButton("Amichevoli: ${friendlyMatches.size}/${Friendlies.COUNT} fissate", { amichevoliAperte = true },
                    Modifier.fillMaxWidth())
                if (cupMatches.isEmpty()) {
                    Text("Coppa non ancora sorteggiata.", color = AC.Text)
                }
                cupMatches.groupBy { m -> CoppeEuropee.isEuropea(m.league) to Cup.stageOf(m.round) }
                    .toSortedMap(compareBy({ it.first }, { it.second })).forEach { (chiave, ms) ->
                    val stage = chiave.second
                    val teamsIn = ms.flatMap { listOf(it.homeTeamId, it.awayTeamId) }.toSet().size
                    SectionTitle(if (chiave.first) {
                        val c = CoppeEuropee.coppaDi(ms.first().league)
                        "${c?.nome ?: "Coppa europea"} · ${it.androcalcio.engine.CoppeEuropee.nomeTurno(stage)}"
                    } else Cup.stageName(stage, teamsIn))
                    PaperPanel(Modifier.fillMaxWidth()) {
                        ms.sortedBy { it.round }.forEachIndexed { i, m -> MatchLine(m, byId, team.id, i) }
                    }
                }
            }
        } else if (tab == 3) {
            Text("Tutte le tue partite · $season", color = AC.Text,
                style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            Column {
                fun mine(m: MatchResult) = m.homeTeamId == team.id || m.awayTeamId == team.id
                val league = matches.filter(::mine).sortedBy { it.round }
                val cups = cupMatches.filter(::mine).sortedBy { Turni.chiave(it) }
                val friends = friendlyMatches.sortedBy { it.round }
                if (league.isNotEmpty()) {
                    SectionTitle("Campionato")
                    PaperPanel(Modifier.fillMaxWidth()) {
                        league.forEachIndexed { i, m -> MatchLine(m, byId, team.id, i) }
                    }
                }
                if (cups.isNotEmpty()) {
                    SectionTitle("Coppa e supercoppa")
                    PaperPanel(Modifier.fillMaxWidth()) {
                        cups.forEachIndexed { i, m -> MatchLine(m, byId, team.id, i, Turni.testo(DateGiornate.anno(season), Turni.chiave(m))) }
                    }
                }
                if (friends.isNotEmpty()) {
                    SectionTitle("Amichevoli")
                    PaperPanel(Modifier.fillMaxWidth()) {
                        friends.forEachIndexed { i, m -> MatchLine(m, byId, team.id, i) }
                    }
                }
                if (league.isEmpty() && cups.isEmpty() && friends.isEmpty()) {
                    Text("Nessuna partita in programma.", color = AC.Text)
                }
            }
        } else if (tab == 0) {
            Text("${DateGiornate.testo(DateGiornate.anno(season), shown)} · $shown/$lastRound · ${team.campionato}", color = AC.Text,
                style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            if (matches.any { it.round == shown && it.homeTeamId == team.id } && it.androcalcio.engine.DirittiTv.etichetta().isNotEmpty())
                Text(it.androcalcio.engine.DirittiTv.etichetta() + " (la tua partita in casa)", color = AC.TextDim, style = MaterialTheme.typography.bodySmall)
            // Sosta per le nazionali (miglioria 18): avviso e amichevole del club con chi resta
            if (shown in it.androcalcio.engine.Nazionali.DATE) {
                val sosta = it.androcalcio.engine.DateGiornate.dataSosta(DateGiornate.anno(season), shown)
                Text("🌍 Sosta per le nazionali prima di questa giornata" + (sosta?.let { d -> " (${d.dayOfMonth}/${d.monthValue})" } ?: "") +
                    ": i convocati tornano per la partita.", color = AC.TextDim, style = MaterialTheme.typography.bodySmall)
                if (shown == nextRound) PcAction(onClick = onAmichevoleSosta, modifier = Modifier.fillMaxWidth()) {
                    Text("Organizza un'amichevole durante la sosta")
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items((1..lastRound).toList()) { r ->
                    PcChip(selected = r == shown, onClick = { round = r }, label = { Text("$r") })
                }
            }
            Column {
                PaperPanel(Modifier.fillMaxWidth()) {
                    matches.filter { it.round == shown }.forEachIndexed { i, m -> MatchLine(m, byId, team.id, i) }
                }
            }
        } else {
            Text("${DateGiornate.testo(DateGiornate.anno(season), shown)} · $shown/$lastRound · ${team.campionato}", color = AC.Text,
                style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items((1..lastRound).toList()) { r ->
                    PcChip(selected = r == shown, onClick = { round = r }, label = { Text("$r") })
                }
            }
            val league = teams.filter { it.nazione == team.nazione && it.campionato == team.campionato }
            // Divisioni della nazione in ordine: la prima è la massima serie
            val tiers = teams.filter { it.nazione == team.nazione }.groupBy { Divisioni.gruppo(it.campionato) }
                .entries.sortedBy { e -> e.value.minOf { it.id } }.map { it.key }
            val tier = tiers.indexOf(Divisioni.gruppo(team.campionato))
            val kk = minOf(3, league.size / 4)
            var lato by rememberSaveable { mutableStateOf(0) }   // 0 totale, 1 casa, 2 trasferta
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Totale", "Casa", "Trasferta").forEachIndexed { i, n -> PcChip(lato == i, { lato = i }, { Text(n) }) }
            }
            val fino = matches.filter { it.round <= shown }
            val rows = when (lato) {
                1 -> it.androcalcio.engine.ClassificaExtra.lato(league, fino, true)
                2 -> it.androcalcio.engine.ClassificaExtra.lato(league, fino, false)
                else -> standings(league, fino)
            }
            // Playoff: nelle serie minori l'ultimo posto promozione si gioca tra le 4 successive
            val dirette = if (kk >= 2 && league.size >= kk + 3) kk - 1 else kk
            val heads = listOf("G", "V", "N", "P", "GF", "GS", "DR", "PT")
            val headColor = listOf(AC.ColBlue, AC.ColGreen, AC.ColBlue, AC.ColEn, AC.ColBlue, AC.ColBlue, AC.ColBlue, AC.ColOrange)
            Column {
                PaperPanel(Modifier.fillMaxWidth()) {
                    Column(Modifier.horizontalScroll(rememberScrollState())) {
                        Row(Modifier.background(androidx.compose.ui.graphics.Color(0xFF0A1A6B)).padding(horizontal = 6.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                            HeadCell("", androidx.compose.ui.graphics.Color.White, Modifier.width(if (lato == 0 && (tier > 0 || tier < tiers.lastIndex)) 64.dp else 14.dp))
                            HeadCell("N", androidx.compose.ui.graphics.Color.White, Modifier.width(22.dp))
                            HeadCell("SQUADRA", androidx.compose.ui.graphics.Color.White, Modifier.width(128.dp), TextAlign.Start)
                            heads.forEach { h -> HeadCell(h, androidx.compose.ui.graphics.Color(0xFF8FB4FF), Modifier.width(if (h == "DR" || h == "PT") 32.dp else 26.dp)) }
                            HeadCell("FORMA", androidx.compose.ui.graphics.Color(0xFF8FB4FF), Modifier.width(70.dp))
                        }
                        rows.forEachIndexed { i, r ->
                            val mine = r.team.id == team.id
                            val c = if (mine) AC.ColBlue else AC.PaperText
                            val zone = when {
                                lato == 0 && tier > 0 && i < dirette -> "▲"
                                lato == 0 && tier > 0 && i < dirette + 4 && dirette < kk -> "◆"
                                lato == 0 && tier in 0 until tiers.lastIndex && i >= rows.size - kk -> "▼"
                                else -> ""
                            }
                            PaperRow(i, Modifier.then(if (mine) Modifier.background(AC.Mine) else Modifier)) {
                                val larga = lato == 0 && (tier > 0 || tier < tiers.lastIndex)
                                Box(Modifier.width(if (larga) 64.dp else 14.dp).padding(end = 4.dp)) {
                                    if (zone.isNotEmpty()) Text(when (zone) { "▲" -> "PROMOSSA"; "◆" -> "PLAY-OFF"; else -> "RETROCESSA" },
                                        Modifier.fillMaxWidth().clip(RoundedCornerShape(3.dp))
                                            .background(when (zone) { "▲" -> AC.ColGreen; "◆" -> AC.ColOrange; else -> AC.ColEn }),
                                        fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, textAlign = TextAlign.Center, maxLines = 1)
                                }
                                Text("${i + 1}", Modifier.width(22.dp).background(androidx.compose.ui.graphics.Color(0xFF0A1A6B)),
                                    textAlign = TextAlign.Center, fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold, color = androidx.compose.ui.graphics.Color.White)
                                Row(Modifier.width(128.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Crest(r.team, 18.dp)
                                    Text(r.team.name, Modifier.padding(start = 6.dp).apriSquadra(r.team), color = c, maxLines = 1,
                                        fontSize = 12.sp, fontWeight = if (mine) FontWeight.ExtraBold else FontWeight.Medium)
                                }
                                val cells = listOf(r.played, r.won, r.drawn, r.lost, r.gf, r.ga, r.gd, r.pts)
                                cells.forEachIndexed { k, v ->
                                    Text("$v", Modifier.width(if (k >= 6) 32.dp else 26.dp).padding(horizontal = 1.dp)
                                        .background(if (k == 7) AC.ColOrange.copy(alpha = if (mine) 0.9f else 0.55f) else headColor[k].copy(alpha = if (mine) 0.30f else 0.12f)),
                                        textAlign = TextAlign.Center,
                                        fontSize = 12.sp, color = if (k == 7) Color.White else c,
                                        fontWeight = if (k == 7) FontWeight.ExtraBold else FontWeight.Medium)
                                }
                                val forma = it.androcalcio.engine.ClassificaExtra.forma(r.team.id, fino)
                                Row(Modifier.width(70.dp), horizontalArrangement = Arrangement.Center) {
                                    forma.forEach { ch ->
                                        Text("$ch", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color.White,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(1.dp).width(12.dp).background(when (ch) { 'V' -> AC.ColGreen; 'N' -> AC.ColOrange; else -> AC.ColEn }))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Riga di una partita (casa - trasferta, risultato in riquadro nero), evidenziata se è della tua squadra. */
@Composable
private fun MatchLine(m: MatchResult, byId: Map<Long, Team>, teamId: Long, i: Int, data: String = "") {
    val h = byId[m.homeTeamId]
    val a = byId[m.awayTeamId]
    val mine = m.homeTeamId == teamId || m.awayTeamId == teamId
    val c = if (mine) AC.ColBlue else AC.PaperText
    val w = if (mine) FontWeight.ExtraBold else FontWeight.Medium
    PaperRow(i, Modifier.then(if (mine) Modifier.background(AC.Mine) else Modifier)) {
        if (data.isNotEmpty()) Text(data, Modifier.padding(end = 4.dp), fontSize = 10.sp, color = AC.PaperText)
        IconaCompetizione(m, byId[teamId]?.nazione ?: "")
        Text(h?.name ?: "?", Modifier.weight(1f).let { m -> if (h != null) m.apriSquadra(h) else m }, color = c, fontWeight = w,
            textAlign = TextAlign.End, fontSize = 12.sp, maxLines = 1)
        Box(
            Modifier.padding(horizontal = 6.dp).widthIn(min = 54.dp).background(AC.Btn).padding(vertical = 3.dp),
            contentAlignment = Alignment.Center
        ) {
            val pens = if (m.homePens >= 0) "  rig ${m.homePens}-${m.awayPens}" else ""
            Text(if (m.played) "${m.homeGoals} - ${m.awayGoals}$pens" else "-", color = Color.White,
                fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
        }
        Text(a?.name ?: "?", Modifier.weight(1f).let { m -> if (a != null) m.apriSquadra(a) else m }, color = c, fontWeight = w, fontSize = 12.sp, maxLines = 1)
    }
}

/** Icona a sinistra della partita: bandiera della nazione per il campionato, icona diversa per coppa, supercoppa e amichevole. */
@Composable
private fun IconaCompetizione(m: MatchResult, nazione: String) {
    Box(Modifier.width(26.dp), contentAlignment = Alignment.Center) {
        when {
            m.league.startsWith("AMICHEVOLE") -> Text("🤝", fontSize = 13.sp)
            m.league.startsWith("COPPA") ->
                Text(if (m.round >= Cup.SUPER_ROUND) "🥇" else "🏆", fontSize = 13.sp)
            else -> Bandiera(nazione)
        }
    }
}

/** Gagliardetto con i colori della nazione (tricolore per l'Italia). */
@Composable
private fun Bandiera(nazione: String) {
    val colori = when (nazione) {
        "Italia" -> listOf(Color(0xFF009246), Color.White, Color(0xFFCE2B37))
        "Spagna" -> listOf(Color(0xFFAA151B), Color(0xFFF1BF00), Color(0xFFAA151B))
        "Inghilterra" -> listOf(Color.White, Color(0xFFCF142B), Color.White)
        "Germania" -> listOf(Color.Black, Color(0xFFDD0000), Color(0xFFFFCE00))
        "Francia" -> listOf(Color(0xFF002395), Color.White, Color(0xFFED2939))
        "Brasile" -> listOf(Color(0xFF009C3B), Color(0xFFFFDF00), Color(0xFF009C3B))
        "Argentina" -> listOf(Color(0xFF74ACDF), Color.White, Color(0xFF74ACDF))
        "Giappone" -> listOf(Color.White, Color(0xFFBC002D), Color.White)
        "Olanda" -> listOf(Color(0xFFAE1C28), Color.White, Color(0xFF21468B))
        "Portogallo" -> listOf(Color(0xFF006600), Color(0xFFFF0000), Color(0xFFFF0000))
        "Belgio" -> listOf(Color.Black, Color(0xFFFAE042), Color(0xFFED2939))
        "Scozia" -> listOf(Color(0xFF005EB8), Color.White, Color(0xFF005EB8))
        "Turchia" -> listOf(Color(0xFFE30A17), Color.White, Color(0xFFE30A17))
        "Grecia" -> listOf(Color(0xFF0D5EAF), Color.White, Color(0xFF0D5EAF))
        // v0.9: campionati nuovi (le croci diventano strisce)
        "Croazia" -> listOf(Color(0xFFFF0000), Color.White, Color(0xFF171796))
        "Polonia" -> listOf(Color.White, Color(0xFFDC143C))
        "Serbia" -> listOf(Color(0xFFC6363C), Color(0xFF0C4076), Color.White)
        "Austria" -> listOf(Color(0xFFED2939), Color.White, Color(0xFFED2939))
        "Rep. Ceca" -> listOf(Color.White, Color(0xFFD7141A))
        "Ucraina" -> listOf(Color(0xFF0057B7), Color(0xFFFFD700))
        "Svizzera" -> listOf(Color(0xFFD52B1E), Color.White, Color(0xFFD52B1E))
        "Danimarca" -> listOf(Color(0xFFC8102E), Color.White, Color(0xFFC8102E))
        "Svezia" -> listOf(Color(0xFF006AA7), Color(0xFFFECC00), Color(0xFF006AA7))
        "Norvegia" -> listOf(Color(0xFFBA0C2F), Color.White, Color(0xFF00205B), Color.White, Color(0xFFBA0C2F))
        // v0.9: Sud America e MLS
        "Uruguay" -> listOf(Color(0xFF7BAFDE), Color.White, Color(0xFF7BAFDE))
        "Cile" -> listOf(Color(0xFF0039A6), Color.White, Color(0xFFD52B1E))
        "Colombia" -> listOf(Color(0xFFFCD116), Color(0xFF003893), Color(0xFFCE1126))
        "Paraguay" -> listOf(Color(0xFFD52B1E), Color.White, Color(0xFF0038A8))
        "Perù" -> listOf(Color(0xFFD91023), Color.White, Color(0xFFD91023))
        "Ecuador" -> listOf(Color(0xFFFFDD00), Color(0xFF034EA2), Color(0xFFED1C24))
        "Stati Uniti" -> listOf(Color(0xFFB22234), Color.White, Color(0xFF3C3B6E))
        else -> listOf(Color.Gray, Color.LightGray, Color.Gray)
    }
    Row(Modifier.width(18.dp).height(12.dp).clip(RoundedCornerShape(2.dp))) {
        colori.forEach { c -> Box(Modifier.weight(1f).fillMaxHeight().background(c)) }
    }
}

/** Scheda con cui si apre il Calendario (1 = Campionato, cioè la classifica); si usa una volta e torna a 0. */
object CalendarioApertura {
    var tab = 0
    fun prendi(): Int = tab.also { tab = 0 }
}
