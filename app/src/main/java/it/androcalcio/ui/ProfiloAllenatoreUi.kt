package it.androcalcio.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.AndrocalcioViewModel
import it.androcalcio.data.Player
import it.androcalcio.engine.AssistantCoach
import it.androcalcio.engine.ProfiloAllenatore
import it.androcalcio.ui.components.PaperPanel
import it.androcalcio.ui.components.PaperRow
import it.androcalcio.ui.components.PcAction
import it.androcalcio.ui.components.SectionTitle
import it.androcalcio.ui.components.Stelle
import it.androcalcio.ui.components.Text
import it.androcalcio.ui.components.money
import it.androcalcio.ui.theme.AC

/** Nomi degli allenatori cliccabili (21/12): al tocco si apre la scheda dell'allenatore di quella squadra. */
val LocalApriAllenatore = compositionLocalOf<(Long) -> Unit> { {} }

@Composable
fun Modifier.apriAllenatore(teamId: Long): Modifier {
    val apri = LocalApriAllenatore.current
    return this.clickable { apri(teamId) }
}

/** Scheda di un allenatore come finestra (da qualunque schermata). */
@Composable
fun AllenatoreDialog(teamId: Long, vm: AndrocalcioViewModel, onClose: () -> Unit) {
    val s by produceState<AndrocalcioViewModel.SchedaAllenatore?>(null, teamId) { value = vm.schedaAllenatore(teamId) }
    AlertDialog(
        onDismissRequest = onClose, containerColor = AC.Paper, title = null,
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val x = s
                if (x == null) Text("Caricamento…", color = AC.PaperText) else ProfiloContenuto(x)
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("Chiudi") } }
    )
}

@Composable
private fun Riga(i: Int, etichetta: String, valore: String, colore: Color = AC.PaperText) {
    PaperRow(i) {
        Text(etichetta, Modifier.weight(1f), color = AC.ColBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Text(valore, color = colore, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
    }
}

/** Contenuto del profilo: dati, reputazione a stelle, carriera per anno e miglior undici (solo il tuo). */
@Composable
fun ProfiloContenuto(s: AndrocalcioViewModel.SchedaAllenatore) {
    PaperPanel(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(s.nome, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = AC.PaperText)
            Text(if (s.mio) "Allenatore di ${s.squadra}" else s.squadra, Modifier.apriSquadraNome(s.squadra), color = AC.ColBlue, fontSize = 13.sp)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (s.mio) "REPUTAZIONE" else "BRAVURA", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = AC.ColBlue)
                Stelle(s.mezzeStelle, 16.sp, AC.ColOrange)
            }
        }
    }
    PaperPanel(Modifier.fillMaxWidth()) {
        var i = 0
        Riga(i++, "Fama", "${s.fama}/100 · ${s.reputazione}")
        if (s.stile.isNotBlank()) Riga(i++, "Stile preferito", s.stile)
        if (s.modulo.isNotBlank()) Riga(i++, "Modulo preferito", s.modulo)
        if (s.mentalita.isNotBlank()) Riga(i++, "Mentalità", s.mentalita)
        if (s.pressing.isNotBlank()) Riga(i++, "Pressing", s.pressing)
        if (s.linea.isNotBlank()) Riga(i++, "Linea difensiva", s.linea)
        s.posto?.let { Riga(i++, "Posto", "${it.emoji} ${it.etichetta}", if (it == ProfiloAllenatore.Posto.A_RISCHIO) AC.Danger else AC.PaperText) }
        if (s.mio) {
            Riga(i++, "In panchina dal", "${s.inizio} (${s.anni} ${if (s.anni == 1) "anno" else "anni"})")
            Riga(i++, "Titoli vinti", "${s.titoli}")
            Riga(i++, "Ingaggio", "${money(s.ingaggio)} l'anno")
        } else if (s.ingaggio > 0) {
            Riga(i++, "Ingaggio", "${money(s.ingaggio)} l'anno")
            Riga(i++, "Contratto", "${s.contratto} ${if (s.contratto == 1) "anno" else "anni"}")
        }
    }
    if (s.filosofia.isNotBlank()) PaperPanel(Modifier.fillMaxWidth()) {
        PaperRow(0) { Text("Filosofia: ${s.filosofia}", color = AC.PaperText, fontSize = 12.sp) }
    }
    if (!s.mio) return
    SectionTitle("Carriera per anno")
    PaperPanel(Modifier.fillMaxWidth()) {
        if (s.carriera.isEmpty()) PaperRow(0) { Text("La prima stagione si scrive a fine campionato.", color = AC.PaperText, fontSize = 12.sp) }
        s.carriera.forEachIndexed { i, c ->
            PaperRow(i) {
                Column(Modifier.weight(1f)) {
                    Text("${c.stagione} · ${c.squadra}", color = AC.PaperText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(c.campionato + if (c.titoli.isNotEmpty()) " · 🏆 ${c.titoli.joinToString(", ")}" else "", color = AC.ColBlue, fontSize = 11.sp)
                }
                Text(if (c.posizione > 0) "${c.posizione}º/${c.squadre}" else "—", color = AC.PaperText, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
    SectionTitle("Miglior undici di sempre (4-4-2)")
    PaperPanel(Modifier.fillMaxWidth()) {
        if (s.undici.isEmpty()) PaperRow(0) { Text("Entra chi gioca almeno 10 partite in una stagione con te.", color = AC.PaperText, fontSize = 12.sp) }
        s.undici.forEachIndexed { i, g ->
            PaperRow(i) {
                Text(g.ruolo, Modifier.width(22.dp), color = AC.ColBlue, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                Text(g.nome, Modifier.weight(1f), color = AC.PaperText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("${g.presenze} pres · ${g.gol} gol", color = AC.PaperLine, fontSize = 11.sp)
                Text("  ${g.overall}", color = AC.ColBlue, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

/** Schermata Profilo allenatore: il tuo profilo e la ricerca di una nuova panchina. */
@Composable
fun ProfiloAllenatoreScreen(vm: AndrocalcioViewModel, teamId: Long) {
    var tab by remember { mutableIntStateOf(0) }
    var giro by remember { mutableIntStateOf(0) }
    Column {
        TabRow(selectedTabIndex = tab) {
            Tab(tab == 0, { tab = 0 }, text = { Text("Profilo") })
            Tab(tab == 1, { tab = 1 }, text = { Text("Cerca lavoro") })
        }
        if (tab == 0) {
            val s by produceState<AndrocalcioViewModel.SchedaAllenatore?>(null, teamId) { value = vm.schedaAllenatore(teamId) }
            Column(Modifier.verticalScroll(rememberScrollState()).padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                s?.let { ProfiloContenuto(it) } ?: Text("Caricamento…")
            }
        } else {
            val posti by produceState<List<AndrocalcioViewModel.PostoLavoro>?>(null, giro) { value = vm.postiDiLavoro() }
            LazyColumn(contentPadding = PaddingValues(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    Text("Panchine libere o con l'allenatore in difficoltà. Puoi candidarti una volta per club a stagione: " +
                        "se il club risponde, l'offerta arriva in Dirigenza e decidi tu se accettarla.", color = AC.TextDim, fontSize = 12.sp)
                }
                val l = posti
                if (l == null) item { Text("Caricamento…") }
                else if (l.isEmpty()) item { Text("Nessun posto libero o in bilico in questo momento.", color = AC.TextDim) }
                else items(l, key = { it.team.id }) { p ->
                    PaperPanel(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(p.team.name, Modifier.weight(1f).apriSquadra(p.team), color = AC.PaperText, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                Text("${p.posto.emoji} ${p.posto.etichetta}", color = if (p.posto == ProfiloAllenatore.Posto.A_RISCHIO) AC.Danger else AC.ColBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Text("All. ${p.allenatore} · ${p.classifica}", Modifier.apriAllenatore(p.team.id), color = AC.PaperText, fontSize = 12.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Possibilità di risposta: ${p.probabilita}%", Modifier.weight(1f), color = AC.ColBlue, fontSize = 12.sp)
                                PcAction(onClick = { vm.candidati(p) { giro++ } }, enabled = !p.candidato) {
                                    Text(if (p.candidato) "Inviata" else "Candidati")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Centro pre-partita (FM): giocatore chiave e punti forti/deboli dell'avversario contro i tuoi reparti. */
@Composable
fun CentroPrePartita(a: AssistantCoach.Advice) {
    if (a.opponentXI.isEmpty()) return
    val (forti, deboli) = remember(a) { ProfiloAllenatore.fortiDeboli(a.xi, a.opponentXI) }
    val chiave = remember(a) { ProfiloAllenatore.giocatoreChiave(a.opponentXI) }
    SectionTitle("Centro pre-partita")
    PaperPanel(Modifier.fillMaxWidth()) {
        var i = 0
        chiave?.let { p ->
            PaperRow(i++, Modifier.apriScheda(p)) {
                Text("⭐ Giocatore chiave", Modifier.weight(1f), color = AC.ColBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("${p.name} (${p.role}, ${p.overall}) ⓘ", color = AC.PaperText, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
        PaperRow(i++) { Text("PUNTI FORTI", color = Color(0xFFC62828), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold) }
        if (forti.isEmpty()) PaperRow(i++) { Text("Nessun reparto nettamente superiore al tuo.", color = AC.PaperText, fontSize = 12.sp) }
        forti.forEach { PaperRow(i++) { Text("⚠ $it", color = AC.PaperText, fontSize = 12.sp) } }
        PaperRow(i++) { Text("PUNTI DEBOLI", color = Color(0xFF2E7D32), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold) }
        if (deboli.isEmpty()) PaperRow(i++) { Text("Nessun reparto nettamente inferiore al tuo.", color = AC.PaperText, fontSize = 12.sp) }
        deboli.forEach { PaperRow(i++) { Text("✔ $it", color = AC.PaperText, fontSize = 12.sp) } }
    }
}

/** Finanze in stile FM: fondo stipendi, ingaggi e spesa netta sul mercato. */
@Composable
fun FondiFmPanel(vm: AndrocalcioViewModel, chiave: Any?) {
    val f by produceState<AndrocalcioViewModel.FondiFm?>(null, chiave) { value = vm.fondiFm() }
    val x = f ?: return
    SectionTitle("Fondi (come in FM)")
    PaperPanel(Modifier.fillMaxWidth()) {
        var i = 0
        Riga(i++, "Fondo stipendi", "${money(x.fondo)} l'anno")
        Riga(i++, "Ingaggi giocatori", money(x.ingaggiGiocatori))
        Riga(i++, "Ingaggi staff", money(x.ingaggiStaff))
        Riga(i++, if (x.margine >= 0) "Margine libero" else "Sforamento", money(kotlin.math.abs(x.margine)),
            if (x.margine >= 0) Color(0xFF2E7D32) else AC.Danger)
        Riga(i++, "Entrate mercato (stagione)", money(x.entrateMercato))
        Riga(i++, "Uscite mercato (stagione)", money(x.usciteMercato))
        Riga(i++, "Spesa netta", (if (x.spesaNetta < 0) "+" else "") + money(kotlin.math.abs(x.spesaNetta)),
            if (x.spesaNetta <= 0) Color(0xFF2E7D32) else AC.Danger)
    }
}

/** Editor in carriera (come in FM): morale, cura, svincolo, strutture, reputazione. Le modifiche valgono subito. */
@Composable
fun EditorCarrieraScreen(vm: AndrocalcioViewModel, tutti: List<Player>, liv: Pair<Int, Int>, reputazione: Int) {
    var cerca by remember { mutableStateOf("") }
    var scelto by remember { mutableStateOf<Player?>(null) }
    var morale by remember { mutableStateOf(50f) }
    var rep by remember(reputazione) { mutableStateOf(reputazione.toFloat()) }
    var conferma by remember { mutableStateOf(false) }
    // 21/12 sera: la tastiera si chiude con "Cerca", toccando fuori o scorrendo la lista
    val focus = androidx.compose.ui.platform.LocalFocusManager.current
    val tastiera = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
    fun chiudi() { focus.clearFocus(); tastiera?.hide() }
    val chiudiScorrendo = remember {
        object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {
            override fun onPreScroll(available: androidx.compose.ui.geometry.Offset, source: androidx.compose.ui.input.nestedscroll.NestedScrollSource): androidx.compose.ui.geometry.Offset {
                if (kotlin.math.abs(available.y) > 2f) chiudi()
                return androidx.compose.ui.geometry.Offset.Zero
            }
        }
    }
    Column(Modifier.imePadding()) {
    OutlinedTextField(cerca, { cerca = it }, Modifier.fillMaxWidth().padding(10.dp, 8.dp), label = { Text("Cerca un giocatore (almeno 3 lettere)") }, singleLine = true,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Search),
        keyboardActions = androidx.compose.foundation.text.KeyboardActions(onSearch = { chiudi() }, onDone = { chiudi() }),
        trailingIcon = { if (cerca.isNotEmpty()) TextButton(onClick = { cerca = ""; chiudi() }) { Text("✕") } })
    LazyColumn(Modifier.weight(1f).nestedScroll(chiudiScorrendo)
        .pointerInput(Unit) { detectTapGestures(onTap = { chiudi() }) },
        contentPadding = PaddingValues(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Text("Editor in carriera: le modifiche valgono subito nella carriera in corso, come l'editor in gioco di Football Manager. " +
                "Usalo con giudizio: cambia l'equilibrio del gioco.", color = AC.TextDim, fontSize = 12.sp)
        }
        val trovati = if (cerca.trim().length < 3) emptyList() else tutti.filter { it.name.contains(cerca.trim(), ignoreCase = true) }.take(30)
        items(trovati, key = { it.id }) { p ->
            PaperPanel(Modifier.fillMaxWidth().clickable { chiudi(); scelto = p; morale = p.morale.toFloat() }) {
                PaperRow(0) {
                    Text(p.name, Modifier.weight(1f), color = AC.PaperText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("${p.role} ${p.overall} · morale ${p.morale}" + if (p.injuredRounds > 0) " · 🚑 ${p.injuredRounds}g" else "",
                        color = AC.ColBlue, fontSize = 11.sp)
                }
            }
        }
        item { SectionTitle("Allenatore e strutture") }
        item {
            PaperPanel(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(8.dp)) {
                    Text("Reputazione: ${rep.toInt()}", color = AC.PaperText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Slider(rep, { rep = it }, valueRange = 0f..100f, onValueChangeFinished = { vm.editorCarriera("reputazione", valore = rep.toInt()) })
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Centro allenamento: ${liv.first}", Modifier.weight(1f), color = AC.PaperText, fontSize = 13.sp)
                        TextButton(onClick = { vm.editorCarriera("allenamento", valore = liv.first - 1) }) { Text("−") }
                        TextButton(onClick = { vm.editorCarriera("allenamento", valore = liv.first + 1) }) { Text("+") }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Vivaio: ${liv.second}", Modifier.weight(1f), color = AC.PaperText, fontSize = 13.sp)
                        TextButton(onClick = { vm.editorCarriera("vivaio", valore = liv.second - 1) }) { Text("−") }
                        TextButton(onClick = { vm.editorCarriera("vivaio", valore = liv.second + 1) }) { Text("+") }
                    }
                }
            }
        }
    }
    }
    scelto?.let { p ->
        AlertDialog(
            onDismissRequest = { scelto = null }, title = { Text(p.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Morale: ${morale.toInt()}")
                    Slider(morale, { morale = it }, valueRange = 0f..100f)
                    PcAction(onClick = { vm.editorCarriera("morale", p, morale.toInt()) }, modifier = Modifier.fillMaxWidth()) { Text("Applica morale") }
                    PcAction(onClick = { vm.editorCarriera("cura", p); scelto = null }, modifier = Modifier.fillMaxWidth(),
                        enabled = p.injuredRounds > 0 || p.condition < 100) { Text("Cura (guarito e in forma)") }
                    PcAction(onClick = { conferma = true }, modifier = Modifier.fillMaxWidth(),
                        enabled = p.teamId != it.androcalcio.engine.Market.SVINCOLATO_ID) { Text("Svincola") }
                }
            },
            confirmButton = { TextButton(onClick = { scelto = null }) { Text("Chiudi") } }
        )
        if (conferma) AlertDialog(
            onDismissRequest = { conferma = false }, title = { Text("Svincolare ${p.name}?") },
            text = { Text("Lascia la squadra senza indennizzo e diventa svincolato. Non si annulla.") },
            confirmButton = { TextButton(onClick = { vm.editorCarriera("svincola", p); conferma = false; scelto = null }) { Text("Svincola") } },
            dismissButton = { TextButton(onClick = { conferma = false }) { Text("Annulla") } }
        )
    }
}
