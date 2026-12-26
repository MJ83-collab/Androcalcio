package it.androcalcio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.ui.components.sfoglia
import it.androcalcio.AndrocalcioViewModel
import it.androcalcio.data.MatchResult
import it.androcalcio.data.Team
import it.androcalcio.engine.Cup
import it.androcalcio.engine.Divisioni
import it.androcalcio.ui.components.PaperPanel
import it.androcalcio.ui.components.PaperRow
import it.androcalcio.ui.components.PcChip
import it.androcalcio.ui.components.Text
import it.androcalcio.ui.theme.AC

/**
 * Campionati e coppe (16/12, scelte di Marco): ogni nazione e divisione con classifica (zone e forma),
 * risultati per giornata e marcatori; coppe nazionali con tabellone per turni. Parte dalla tua nazione e divisione.
 * Le coppe europee e sudamericane restano nelle loro schermate.
 */
@Composable
fun CampionatiScreen(
    teams: List<Team>, mia: Team?,
    carica: suspend (String, String) -> AndrocalcioViewModel.CampionatoVista,
    caricaCoppa: suspend (String) -> List<MatchResult>
) {
    val miaId = mia?.id ?: 0L
    val nazioni = remember(teams) {
        teams.map { it.nazione }.filter { it.isNotBlank() }.distinct()
            .sortedWith(compareBy({ it != mia?.nazione }, { it }))
    }
    var nazione by rememberSaveable { mutableStateOf(mia?.nazione ?: nazioni.firstOrNull().orEmpty()) }
    // Divisioni della nazione in ordine: la prima è la massima serie
    val divisioni = remember(teams, nazione) {
        teams.filter { it.nazione == nazione }.groupBy { it.campionato }.entries
            .sortedBy { e -> e.value.minOf { it.id } }.map { it.key }
    }
    val COPPA = "§coppa"
    var scelta by rememberSaveable(nazione) {
        mutableStateOf(if (nazione == mia?.nazione) mia?.campionato.orEmpty() else divisioni.firstOrNull().orEmpty())
    }
    var tab by rememberSaveable { mutableStateOf(0) }   // 0 classifica, 1 risultati, 2 marcatori
    val byId = remember(teams) { teams.associateBy { it.id } }

    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Campionati e coppe", style = MaterialTheme.typography.headlineSmall)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(nazioni) { n -> PcChip(selected = n == nazione, onClick = { nazione = n }, label = { Text(n) }) }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(divisioni) { d -> PcChip(selected = d == scelta, onClick = { scelta = d }, label = { Text(d) }) }
            item { PcChip(selected = scelta == COPPA, onClick = { scelta = COPPA }, label = { Text("🏆 Coppa") }) }
        }
        if (scelta == COPPA) {
            var partite by remember(nazione) { mutableStateOf<List<MatchResult>?>(null) }
            LaunchedEffect(nazione) { partite = caricaCoppa(nazione) }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                TabelloneCoppa(partite, byId, miaId)
            }
        } else {
            var vista by remember(nazione, scelta) { mutableStateOf<AndrocalcioViewModel.CampionatoVista?>(null) }
            LaunchedEffect(nazione, scelta) { vista = carica(nazione, scelta) }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Classifica", "Risultati", "Marcatori").forEachIndexed { i, n -> PcChip(tab == i, { tab = i }, { Text(n) }) }
            }
            val v = vista
            Column(Modifier.weight(1f).fillMaxWidth().sfoglia(listOf(0, 1, 2), tab) { tab = it }.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                when {
                    v == null -> Text("Carico…", color = AC.TextDim)
                    tab == 0 -> {
                        val lega = teams.filter { it.nazione == nazione && it.campionato == scelta }
                        val tiers = teams.filter { it.nazione == nazione }.groupBy { Divisioni.gruppo(it.campionato) }
                            .entries.sortedBy { e -> e.value.minOf { it.id } }.map { it.key }
                        if (v.partite.none { it.played }) Text("Il campionato non è ancora iniziato.", color = AC.TextDim, fontSize = 12.sp)
                        TabellaClassifica(lega, v.partite, tiers, tiers.indexOf(Divisioni.gruppo(scelta)), miaId)
                    }
                    tab == 1 -> RisultatiPerGiornata(v.partite, byId, miaId)
                    else -> Marcatori(v.marcatori, byId)
                }
            }
        }
    }
}

@Composable
private fun RisultatiPerGiornata(partite: List<MatchResult>, byId: Map<Long, Team>, miaId: Long) {
    if (partite.isEmpty()) { Text("Nessuna partita in calendario.", color = AC.TextDim); return }
    val ultima = partite.maxOf { it.round }
    val giocata = partite.filter { it.played }.maxOfOrNull { it.round } ?: 1
    var giornata by remember(partite) { mutableStateOf(giocata) }
    Text("Giornata $giornata di $ultima", color = AC.Text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items((1..ultima).toList()) { r -> PcChip(selected = r == giornata, onClick = { giornata = r }, label = { Text("$r") }) }
    }
    PaperPanel(Modifier.fillMaxWidth()) {
        partite.filter { it.round == giornata }.forEachIndexed { i, m -> MatchLine(m, byId, miaId, i) }
    }
}

@Composable
private fun Marcatori(l: List<AndrocalcioViewModel.Marcatore>, byId: Map<Long, Team>) {
    if (l.isEmpty()) { Text("Ancora nessun gol.", color = AC.TextDim); return }
    PaperPanel(Modifier.fillMaxWidth()) {
        l.forEachIndexed { i, mk ->
            PaperRow(i) {
                Text("${i + 1}", Modifier.width(26.dp), textAlign = TextAlign.Center, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AC.PaperText)
                Column(Modifier.weight(1f)) {
                    val p = mk.player
                    Text(p?.name ?: "Giocatore ritirato", Modifier.then(if (p != null) Modifier.apriScheda(p) else Modifier),
                        fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AC.PaperText, maxLines = 1)
                    Text(byId[mk.teamId]?.name.orEmpty(), fontSize = 10.sp, color = AC.ColBlue, maxLines = 1)
                }
                Text("${mk.gol}", Modifier.width(36.dp), textAlign = TextAlign.Center, fontSize = 13.sp, fontWeight = FontWeight.Black, color = AC.ColOrange)
            }
        }
    }
}

/** Tabellone della coppa nazionale per turni: ogni turno con le sue partite (andata e ritorno dove previsti). */
@Composable
private fun TabelloneCoppa(partite: List<MatchResult>?, byId: Map<Long, Team>, miaId: Long) {
    when {
        partite == null -> { Text("Carico…", color = AC.TextDim); return }
        partite.isEmpty() -> { Text("La coppa non è ancora iniziata: il primo turno si sorteggia con il calendario della coppa.", color = AC.TextDim); return }
    }
    partite!!.groupBy { Cup.stageOf(it.round) }.toSortedMap().forEach { (stage, ms) ->
        val squadre = ms.flatMap { listOf(it.homeTeamId, it.awayTeamId) }.distinct().size
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(Cup.stageName(stage, squadre), color = AC.Accent, fontWeight = FontWeight.Black, fontSize = 14.sp, modifier = Modifier.weight(1f))
            Text("${ms.count { it.played }}/${ms.size} giocate", color = AC.TextDim, fontSize = 11.sp)
        }
        PaperPanel(Modifier.fillMaxWidth()) {
            val gare = ms.groupBy { it.round }.toSortedMap().values.toList()
            gare.forEachIndexed { k, g ->
                Text(when { gare.size == 1 -> "Gara unica"; k == 0 -> "Andata"; else -> "Ritorno" },
                    color = AC.PaperText, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp, top = 4.dp))
                g.forEachIndexed { i, m -> MatchLine(m, byId, miaId, i) }
            }
        }
    }
}
