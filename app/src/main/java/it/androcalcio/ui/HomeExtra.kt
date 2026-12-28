package it.androcalcio.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import it.androcalcio.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.AndrocalcioViewModel
import it.androcalcio.data.MatchResult
import it.androcalcio.data.Team
import it.androcalcio.engine.Turni
import it.androcalcio.engine.Difficolta
import it.androcalcio.ui.components.Crest
import it.androcalcio.ui.components.PaperPanel
import it.androcalcio.ui.components.PaperRow
import it.androcalcio.ui.components.PcChip
import it.androcalcio.ui.components.SectionTitle
import it.androcalcio.ui.components.money
import it.androcalcio.ui.theme.AC
import it.androcalcio.ui.theme.PcTitle

/** Testata della home: logo Androcalcio in giallo su notte, stagione e budget in una pillola. */
@Composable
fun HomeBanner(team: Team, season: String) {
    val shape = RoundedCornerShape(4.dp)
    Column(
        Modifier.fillMaxWidth()
            .background(Brush.verticalGradient(listOf(AC.NavyTop, AC.Night)), shape)
            .border(2.dp, AC.NavyBorder, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        val ctx = LocalContext.current
        val versione = remember {
            runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: ""
        }
        // Logo e versione sulla stessa riga: il logo non va mai a capo
        Row(verticalAlignment = Alignment.Bottom) {
            Text("ANDROCALCIO", Modifier.weight(1f, fill = false), color = AC.Accent, fontFamily = PcTitle, fontSize = 22.sp,
                letterSpacing = 0.5.sp, maxLines = 1, softWrap = false,
                style = MaterialTheme.typography.headlineMedium.copy(shadow = Shadow(Color.Black, Offset(2f, 3f), 4f)))
            if (versione.isNotEmpty()) Text("v$versione", Modifier.padding(start = 8.dp, bottom = 3.dp),
                color = AC.NavyText, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (season.isEmpty()) team.campionato else "Stagione $season · ${team.campionato}",
                Modifier.weight(1f), color = AC.NavyText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(money(team.budget), color = AC.Night, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.background(AC.Accent, RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 3.dp))
        }
    }
}

/** Prossima partita in stile notturno: casa in ciano, ospiti in magenta; tocco = vai alla partita. */
@Composable
fun ProssimaPartitaCard(me: Team, avversario: Team, m: MatchResult, onGioca: () -> Unit) {
    val home = if (m.homeTeamId == me.id) me else avversario
    val away = if (m.homeTeamId == me.id) avversario else me
    if (AC.pc7) {
        Column(Modifier.fillMaxWidth().clickable(onClick = onGioca), horizontalAlignment = Alignment.CenterHorizontally) {
            Turni.banner(m).let { (titolo, numero) -> BannerPartita(home, away, titolo, numero) }
            if (!it.androcalcio.engine.Cup.isCup(m.round) && m.homeTeamId == me.id && it.androcalcio.engine.DirittiTv.etichetta().isNotEmpty())
                Text(it.androcalcio.engine.DirittiTv.etichetta(), color = AC.TextDim, fontSize = 11.sp)
            Text("Tocca per andare alla partita", color = AC.TextDim, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
        }
        return
    }
    val shape = RoundedCornerShape(10.dp)
    Column(
        Modifier.fillMaxWidth()
            .background(Brush.verticalGradient(listOf(AC.NightHi, AC.Night)), shape)
            .border(1.5.dp, AC.Neon.copy(alpha = 0.6f), shape)
            .clickable(onClick = onGioca).padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("PROSSIMA PARTITA · ${Turni.etichetta(m).uppercase()}", color = AC.Neon, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
        // diritti TV: l'orario vale per le tue partite di campionato in casa
        if (!it.androcalcio.engine.Cup.isCup(m.round) && m.homeTeamId == me.id && it.androcalcio.engine.DirittiTv.etichetta().isNotEmpty())
            Text(it.androcalcio.engine.DirittiTv.etichetta(), color = AC.Text, fontSize = 11.sp)
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Crest(home, 44.dp)
                Text(home.name, color = AC.Neon, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, textAlign = TextAlign.Center)
            }
            Text("VS", color = Color.White, fontFamily = PcTitle, fontSize = 20.sp)
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Crest(away, 44.dp)
                Text(away.name, color = AC.NeonPink, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, textAlign = TextAlign.Center)
            }
        }
        Text("Tocca per andare alla partita", color = AC.TextDim, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
    }
}

/** Opzioni come in PC Calcio 7: difficoltà (vale per la prossima carriera) e velocità della partita dal vivo. */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun OpzioniScreen(op: AndrocalcioViewModel.Opzioni, onDifficolta: (Int) -> Unit, onVelocita: (Int) -> Unit,
                  profilo: Difficolta.Profilo = Difficolta.PROFILI[Difficolta.NORMALE], onProfilo: (Difficolta.Profilo) -> Unit = {},
                  testoPct: Int = 100, onTesto: (Int) -> Unit = {}, onTutorial: () -> Unit = {},
                  risparmio: Boolean = false, onRisparmio: (Boolean) -> Unit = {},
                  temaNero: Int = 0, onTemaNero: (Int) -> Unit = {}, onSuoni: (Boolean) -> Unit = {}, onMusica: (Boolean) -> Unit = {}) {
    val ctxL = androidx.compose.ui.platform.LocalContext.current
    // 26/12 sera: a pagine da sfogliare, richiesta di Marco
    it.androcalcio.ui.components.Pagine(listOf("Generale", "Partita", "Effetti", "Difficoltà", "Suoni", "Aspetto")) { pagina -> it.androcalcio.ui.components.PaginaScorrevole {
        when (pagina) {
            0 -> {
                SectionTitle("Versione e aggiornamenti")
                AggiornamentoSezione()
                SectionTitle("Lingua")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PcChip(selected = !Lingua.inglese, onClick = { Lingua.imposta(ctxL, false) },
                        label = { Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) { BandieraItalia(); androidx.compose.material3.Text("Italiano") } })
                    PcChip(selected = Lingua.inglese, onClick = { Lingua.imposta(ctxL, true) },
                        label = { Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) { BandieraInglese(); androidx.compose.material3.Text("English") } })
                }
                PcChip(selected = false, onClick = onTutorial, label = { Text("Rivedi il tutorial") })
            }
            1 -> {
                SectionTitle("Grafica 3D")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Bassa", "Media", "Alta").forEachIndexed { i, nome ->
                        PcChip(selected = Grafica.livello == i, onClick = { Grafica.imposta(ctxL, i) }, label = { Text(nome) })
                    }
                }
                SectionTitle("Stile della partita 3D")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PcChip(selected = !StilePartita.moderno, onClick = { StilePartita.imposta(ctxL, false) }, label = { Text("retroHD") })
                    PcChip(selected = StilePartita.moderno, onClick = { StilePartita.imposta(ctxL, true) }, label = { Text("83Kfake") })
                }
                Text(if (StilePartita.moderno) "3D moderno, lo stile di partenza: intro, ingresso in campo, partita e replay." else "Pixel art: intro, ingresso in campo, partita e replay.", color = AC.TextDim, fontSize = 12.sp)
                if (StilePartita.moderno && StilePartita.misura.isNotEmpty()) { Text("Ultima velocità misurata:", color = AC.TextDim, fontSize = 12.sp); Text(StilePartita.misura, color = AC.Text, fontSize = 12.sp) }
                StilePartita.guasto?.let { g -> Text("83Kfake non va su questo telefono, si gioca in retroHD:", color = AC.TextDim, fontSize = 12.sp); Text(g, color = AC.Text, fontSize = 12.sp) }
                SectionTitle("Cappellino di Biagio")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Sempre", "A volte", "Mai").forEachIndexed { i, nome -> PcChip(selected = Cappellino.scelta == i, onClick = { Cappellino.imposta(ctxL, i) }, label = { Text(nome) }) }
                }
                SectionTitle("Velocità partita dal vivo")
                Row(Modifier.horizontalScroll(androidx.compose.foundation.rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0, 1, 2, 4, 20).forEach { x -> PcChip(selected = op.velocita == x, onClick = { onVelocita(x) }, label = { Text(if (x == 0) "×½" else "×$x") }) }
                }
            }
            2 -> {
                SectionTitle("Effetti speciali in campo")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PcChip(selected = EffettiScelti.attivi, onClick = { EffettiScelti.impostaEffetti(ctxL, true) }, label = { Text("Accesi") })
                    PcChip(selected = !EffettiScelti.attivi, onClick = { EffettiScelti.impostaEffetti(ctxL, false) }, label = { Text("Spenti") })
                }
                Text("Palla di fuoco, coriandoli, fuochi d'artificio e altri 38. Solo da vedere: il risultato non cambia.", color = AC.TextDim, fontSize = 12.sp)
                SectionTitle("Modalità Testoni")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PcChip(selected = !EffettiScelti.testoni, onClick = { EffettiScelti.impostaTestoni(ctxL, false) }, label = { Text("No, sono serio") })
                    PcChip(selected = EffettiScelti.testoni, onClick = { EffettiScelti.impostaTestoni(ctxL, true) }, label = { Text("Sì, testoni!") })
                }
                Text("Teste giganti e assurdità in campo: palle pazze, giganti, dischi volanti. Il risultato non cambia.", color = AC.TextDim, fontSize = 12.sp)
            }
            3 -> {
                SectionTitle("Difficoltà")
                androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Difficolta.NOMI.forEachIndexed { i, nome ->
                        PcChip(selected = op.difficolta == i, onClick = { onDifficolta(i) }, label = { Text(nome) })
                    }
                }
                DifficoltaBarra(op.difficolta)
                Text(Difficolta.descrizione(op.difficolta, profilo), color = AC.TextDim, fontSize = 12.sp)
                if (op.difficolta == Difficolta.PERSONALIZZATA) {
                    SectionTitle("Profilo personalizzato")
                    ProfiloSlider("Budget iniziale", profilo.budget, 30, 250) { onProfilo(profilo.copy(budget = it)) }
                    ProfiloSlider("Incassi", profilo.incassi, 50, 200) { onProfilo(profilo.copy(incassi = it)) }
                    ProfiloSlider("Infortuni", profilo.infortuni, 30, 250) { onProfilo(profilo.copy(infortuni = it)) }
                    ProfiloSlider("Severità dirigenza", profilo.dirigenza, 30, 250) { onProfilo(profilo.copy(dirigenza = it)) }
                }
                SectionTitle("Informazione")
                PaperPanel(Modifier.fillMaxWidth()) {
                    listOf(
                        "Difficoltà" to Difficolta.descrizione(op.difficolta),
                        "Quando vale" to "Dalla prossima nuova carriera (scelta della squadra).",
                        "Velocità" to "Velocità di partenza delle partite dal vivo; durante la gara puoi cambiarla."
                    ).forEachIndexed { i, (k, v) ->
                        PaperRow(i) {
                            Text(k, Modifier.padding(end = 8.dp), color = AC.PaperText, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                            Text(v, Modifier.weight(1f), color = AC.ColBlue, fontSize = 12.sp)
                        }
                    }
                }
            }
            4 -> {
                SectionTitle("Suoni e musica in partita")
                Row(Modifier.horizontalScroll(androidx.compose.foundation.rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PcChip(selected = op.suoni, onClick = { onSuoni(true) }, label = { Text("Accesi") })
                    PcChip(selected = !op.suoni, onClick = { onSuoni(false) }, label = { Text("Spenti") })
                }
                SectionTitle("Musica nei menu")
                Row(Modifier.horizontalScroll(androidx.compose.foundation.rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PcChip(selected = op.musicaMenu, onClick = { onMusica(true) }, label = { Text("Accesa") })
                    PcChip(selected = !op.musicaMenu, onClick = { onMusica(false) }, label = { Text("Spenta") })
                }
            }
            else -> {
                SectionTitle("Dimensione del testo")
                Row(Modifier.horizontalScroll(androidx.compose.foundation.rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(85, 100, 115, 130).forEach { p -> PcChip(selected = testoPct == p, onClick = { onTesto(p) }, label = { Text("$p%") }) }
                }
                SectionTitle("Risparmio batteria")
                Row(Modifier.horizontalScroll(androidx.compose.foundation.rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PcChip(selected = !risparmio, onClick = { onRisparmio(false) }, label = { Text("Normale") })
                    PcChip(selected = risparmio, onClick = { onRisparmio(true) }, label = { Text("Risparmio") })
                }
                SectionTitle("Tema")
                Row(Modifier.horizontalScroll(androidx.compose.foundation.rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PcChip(selected = temaNero == 0, onClick = { onTemaNero(0) }, label = { Text("Blu") })
                    PcChip(selected = temaNero == 1, onClick = { onTemaNero(1) }, label = { Text("Nero (meno batteria)") })
                    PcChip(selected = temaNero == 2, onClick = { onTemaNero(2) }, label = { Text("Chiaro") })
                    PcChip(selected = temaNero == 3, onClick = { onTemaNero(3) }, label = { Text("Manga") })
                }
            }
        }
    } }
}

/** Barra a tacche verde-rossa come nella schermata opzioni originale. */
@Composable
private fun DifficoltaBarra(livello: Int) {
    val tacche = 12
    val accese = (livello + 1) * tacche / Difficolta.NOMI.size
    Row(Modifier.fillMaxWidth().background(AC.Night, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        for (i in 0 until tacche) {
            val col = if (i < tacche / 2) AC.Ok else if (i < tacche * 5 / 6) AC.Warn else AC.Danger
            Box(Modifier.weight(1f).height(16.dp).background(if (i < accese) col else col.copy(alpha = 0.2f)))
        }
    }
}

@Composable
private fun ProfiloSlider(nome: String, valore: Int, min: Int, max: Int, onFine: (Int) -> Unit) {
    var v by remember(valore) { mutableStateOf(valore.toFloat()) }
    Column(Modifier.fillMaxWidth()) {
        Text("$nome: ${v.toInt()}%", color = AC.Text, fontSize = 12.sp)
        Slider(value = v, onValueChange = { v = (Math.round(it / 5f) * 5).toFloat() }, valueRange = min.toFloat()..max.toFloat(),
            onValueChangeFinished = { onFine(v.toInt()) })
    }
}
