package it.androcalcio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import it.androcalcio.AndrocalcioViewModel
import it.androcalcio.data.Team
import it.androcalcio.engine.AllStar
import it.androcalcio.engine.Maglie
import it.androcalcio.ui.components.PcAction
import it.androcalcio.ui.components.PcChip
import it.androcalcio.ui.components.SectionTitle
import it.androcalcio.ui.components.Text
import it.androcalcio.ui.components.money
import it.androcalcio.ui.theme.AC

/**
 * 16/12 (Marco): editor delle maglie nell'Editor dati, per tutte le squadre. Si cambiano stile, tre colori,
 * colletto e bordino di casa, trasferta e terza. Per la tua squadra in carriera lo paga lo studio grafico
 * e la qualità della produzione sale; per le altre squadre è gratis.
 */
@Composable
fun EditorMaglie(vm: AndrocalcioViewModel, iniziale: Team?, studio: Boolean = false, onChiudi: () -> Unit) {
    // Marco 20/12: lo studio grafico della tua squadra sta in Marketing ([studio] = true, solo la tua squadra);
    // l'Editor dati modifica gratis le maglie di tutte le altre squadre.
    val teams by vm.teams.collectAsStateWithLifecycle()
    val mia = vm.selectedTeam.collectAsStateWithLifecycle().value
    val avviata = vm.started.collectAsStateWithLifecycle().value
    val elenco = remember(teams, mia?.id, avviata) {
        if (studio) listOfNotNull(mia)
        else teams.filter { !AllStar.isAllStar(it) && !(avviata && it.id == mia?.id) }
            .sortedWith(compareBy({ it.id != iniziale?.id }, { it.nazione }, { it.name }))
    }
    var squadra by remember { mutableStateOf(if (studio) mia else (iniziale?.takeIf { t -> elenco.any { it.id == t.id } } ?: elenco.firstOrNull())) }
    var dati by remember(squadra?.id) { mutableStateOf<AndrocalcioViewModel.MagliaEditor?>(null) }
    var divisa by remember(squadra?.id) { mutableStateOf<Maglie.Divisa?>(null) }
    var quale by remember { mutableStateOf(0) }   // 0 casa, 1 trasferta, 2 terza
    var salvate by remember { mutableStateOf(0) }
    LaunchedEffect(squadra?.id, salvate) {
        if (salvate > 0) kotlinx.coroutines.delay(600)
        squadra?.let { t -> vm.magliaPerEditor(t).also { dati = it; divisa = it.divisa } }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (studio) "Studio grafico" else "Editor maglie", color = AC.Accent, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, modifier = Modifier.weight(1f))
            PcAction(onClick = onChiudi) { Text("Chiudi") }
        }
        if (!studio) {
            if (avviata && mia != null) Text("Le maglie di ${mia.name} si disegnano in Marketing › Studio grafico.", color = AC.TextDim, fontSize = 11.sp)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(elenco, key = { it.id }) { t -> PcChip(selected = t.id == squadra?.id, onClick = { squadra = t }, label = { Text(t.name) }) }
            }
        }
        val d = divisa; val info = dati; val t = squadra
        if (d == null || info == null || t == null) { Text("Carico…", color = AC.TextDim); return@Column }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            d.kit.forEachIndexed { i, k ->
                Column(Modifier.clickable { quale = i }, horizontalAlignment = Alignment.CenterHorizontally) {
                    MagliaKit(k, Modifier.size(if (i == quale) 96.dp else 70.dp, if (i == quale) 86.dp else 63.dp), d.marchio, info.sponsor)
                    Text(listOf("Casa", "Trasferta", "Terza")[i], color = if (i == quale) AC.Accent else AC.TextDim, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        val bel = Maglie.bellezzaEffettiva(d, info.qualita)
        Text("Disegno ${Maglie.bellezza(d)}/100 · bellezza vera $bel/100 (qualità produzione ${info.qualita}/100)", color = AC.Text, fontSize = 12.sp)
        val k = d.kit[quale]
        fun aggiorna(nuovo: Maglie.Kit) {
            divisa = when (quale) { 0 -> d.copy(casa = nuovo); 1 -> d.copy(trasferta = nuovo); else -> d.copy(terza = nuovo) }
        }
        SectionTitle("Stile")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(Maglie.Stile.values().toList()) { s -> PcChip(selected = s == k.stile, onClick = { aggiorna(k.copy(stile = s)) }, label = { Text(s.nome) }) }
        }
        listOf("Colore principale" to 0, "Secondo colore" to 1, "Dettagli (colletto e bordino)" to 2).forEach { (nome, n) ->
            SectionTitle(nome)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(Maglie.PALETTE) { (etichetta, c) ->
                    val attuale = when (n) { 0 -> k.c1; 1 -> k.c2; else -> k.c3 }
                    Box(Modifier.size(34.dp).background(Color(c), CircleShape)
                        .border(if (attuale == c) 3.dp else 1.dp, if (attuale == c) AC.Accent else Color.White.copy(alpha = 0.5f), CircleShape)
                        .clickable { aggiorna(when (n) { 0 -> k.copy(c1 = c); 1 -> k.copy(c2 = c); else -> k.copy(c3 = c) }) })
                }
            }
        }
        SectionTitle("Colletto e bordino")
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Maglie.Colletto.values().forEach { c -> PcChip(selected = c == k.colletto, onClick = { aggiorna(k.copy(colletto = c)) }, label = { Text(c.nome) }) }
            PcChip(selected = k.bordino, onClick = { aggiorna(k.copy(bordino = !k.bordino)) }, label = { Text("Bordino") })
        }
        if (info.mia) Text("La tua squadra: ogni salvataggio lo fa lo studio grafico, costa ${money(info.costo)} e alza la qualità della produzione.",
            color = AC.TextDim, fontSize = 11.sp)
        PcAction(onClick = { vm.salvaMagliaEditor(t, d); salvate++ }, modifier = Modifier.fillMaxWidth()) {
            Text(if (info.mia) "Salva (studio grafico ${money(info.costo)})" else "Salva le maglie di ${t.name}")
        }
    }
}
