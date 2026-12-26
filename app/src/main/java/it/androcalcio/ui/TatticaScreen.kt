package it.androcalcio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import it.androcalcio.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.data.Player
import it.androcalcio.engine.AssistantCoach
import it.androcalcio.engine.DefLine
import it.androcalcio.engine.Formation
import it.androcalcio.engine.Lineup
import it.androcalcio.engine.Pressing
import it.androcalcio.engine.TacticalRoles
import it.androcalcio.ui.components.HeadCell
import it.androcalcio.ui.components.PaperPanel
import it.androcalcio.ui.components.PaperRow
import it.androcalcio.ui.components.PcButton
import it.androcalcio.ui.components.PcChip
import it.androcalcio.ui.components.SectionTitle
import it.androcalcio.ui.theme.AC

/** Undici ordinato per linee (portiere, difesa, centrocampo, attacco), come le posizioni del modulo. */
fun orderedXI(xi: List<Player>, formation: Formation? = null): List<Player> =
    if (formation != null) Lineup.perPosti(xi, formation)
    else xi.sortedBy { when (it.role) { "P" -> 0; "D" -> 1; "C" -> 2; else -> 3 } }

private fun dem(role: String) = when (role) { "P" -> "POR"; "D" -> "DIF"; "C" -> "MED"; else -> "ATT" }

/** Posizione (x lungo il campo, y in larghezza, 0..1) che il ruolo occupa nell'icona del mini-campo. */
private fun roleSpot(code: String, role: String): Offset = when (code) {
    "POR" -> Offset(0.10f, 0.5f)
    "TD" -> Offset(0.30f, 0.85f)
    "TS" -> Offset(0.30f, 0.15f)
    "DC" -> Offset(0.28f, 0.5f)
    "MED" -> Offset(0.45f, 0.5f)
    "REG" -> Offset(0.50f, 0.5f)
    "INT" -> Offset(0.55f, 0.28f)
    "MP" -> Offset(0.70f, 0.5f)
    "ES" -> Offset(0.70f, 0.14f)
    "FD" -> Offset(0.50f, 0.85f)
    "FS" -> Offset(0.50f, 0.15f)
    "AD" -> Offset(0.75f, 0.85f)
    "AS" -> Offset(0.75f, 0.15f)
    "CA" -> Offset(0.88f, 0.5f)
    else -> when (role) {
        "P" -> Offset(0.10f, 0.5f); "D" -> Offset(0.28f, 0.5f); "C" -> Offset(0.50f, 0.5f); else -> Offset(0.85f, 0.5f)
    }
}

/** Mini-campo verde con un pallino bianco nella posizione del ruolo (come l'icona originale). */
@Composable
private fun RoleIcon(code: String, role: String) {
    Canvas(Modifier.size(width = 30.dp, height = 18.dp)) {
        drawRect(Color(0xFF2E7D32))
        drawRect(Color.White, style = Stroke(1.2f))
        drawLine(Color.White, Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), 1f)
        val s = roleSpot(code, role)
        drawCircle(Color.White, size.height * 0.2f, Offset(s.x * size.width, s.y * size.height))
        drawCircle(Color.Black, size.height * 0.2f, Offset(s.x * size.width, s.y * size.height), style = Stroke(1f))
    }
}

/** Colore della cella in base al valore: rosso basso, arancio medio, nero alto. */
private fun cellColor(v: Int) = if (v < 50) AC.ColEn else Color(0xFF5A6A9A)

/**
 * Tabella dei titolari come nella schermata Tattica originale: N°, giocatore,
 * EN VE RE AG QU SF MO ME, ruolo con mini-campo e demarcazione (POR/DIF/MED/ATT).
 */
@Composable
fun LineupTable(xi: List<Player>, onRole: ((Player) -> Unit)? = null, onOpen: ((Player) -> Unit)? = null) {
    val heads = listOf("EN", "VE", "RE", "AG", "QU", "SF", "MO", "ME")
    val colors = listOf(AC.ColEn, AC.ColBlue, AC.ColBlue, AC.ColBlue, AC.ColBlue, AC.ColBlue, AC.ColGreen, AC.ColOrange)
    PaperPanel(Modifier.fillMaxWidth()) {
        Column(Modifier.horizontalScroll(rememberScrollState())) {
            Row(Modifier.padding(horizontal = 6.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                HeadCell("N°", AC.PaperText, Modifier.width(26.dp))
                HeadCell("GIOCATORE", AC.PaperText, Modifier.width(112.dp), TextAlign.Start)
                heads.forEachIndexed { i, h -> HeadCell(h, colors[i], Modifier.width(30.dp)) }
                HeadCell("RUOLO", AC.PaperText, Modifier.width(120.dp))
                HeadCell("DEM", AC.PaperText, Modifier.width(36.dp))
            }
            xi.forEachIndexed { i, p ->
                PaperRow(i, Modifier.clickable(enabled = onOpen != null) { onOpen?.invoke(p) }) {
                    Text(if (p.numero > 0) "${p.numero}" else "${i + 1}", Modifier.width(26.dp),
                        textAlign = TextAlign.Center, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = AC.PaperText)
                    Text(p.name + if (p.condition < 60) " ↓" else "", Modifier.width(112.dp).apriScheda(p), maxLines = 1,
                        fontWeight = FontWeight.Bold, fontSize = 12.sp, color = AC.PaperText)
                    listOf(p.condition, p.ve, p.re, p.ag, p.qu, p.fo, p.morale, p.overall).forEachIndexed { k, v ->
                        Text("$v", Modifier.width(30.dp), textAlign = TextAlign.Center, fontSize = 12.sp,
                            fontWeight = if (k == 0 || k == 7) FontWeight.ExtraBold else FontWeight.Bold,
                            color = when (k) { 0 -> AC.ColEn; 7 -> AC.ColOrange; else -> cellColor(v) })
                    }
                    val code = TacticalRoles.assigned(p)
                    Row(
                        Modifier.width(120.dp).clickable(enabled = onRole != null) { onRole?.invoke(p) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RoleIcon(code, p.role)
                        Text(TacticalRoles.label(code).uppercase(), Modifier.padding(start = 4.dp), maxLines = 1,
                            fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AC.ColBlue)
                    }
                    Text(dem(p.role), Modifier.width(36.dp), textAlign = TextAlign.Center, fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold, color = AC.PaperText)
                }
            }
        }
    }
}

/** Campo orizzontale con i giocatori numerati e le frecce di avanzamento di centrocampisti e attaccanti. */
@Composable
fun TacticPitch(xi: List<Player>, formation: Formation, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val ordered = orderedXI(xi, formation)
    val coords = formation.coords()
    Canvas(modifier.fillMaxWidth().aspectRatio(1.7f).background(AC.PitchB)) {
        // strisce del prato
        val stripe = size.width / 12f
        for (k in 0 until 12 step 2) drawRect(AC.PitchA, Offset(k * stripe, 0f), Size(stripe, size.height))
        val line = Color.White.copy(alpha = 0.85f)
        val st = Stroke(2f)
        drawRect(line, Offset(6f, 6f), Size(size.width - 12f, size.height - 12f), style = st)
        drawLine(line, Offset(size.width / 2, 6f), Offset(size.width / 2, size.height - 6f), 2f)
        drawCircle(line, size.height * 0.16f, Offset(size.width / 2, size.height / 2), style = st)
        val boxW = size.width * 0.14f; val boxH = size.height * 0.56f
        drawRect(line, Offset(6f, (size.height - boxH) / 2), Size(boxW, boxH), style = st)
        drawRect(line, Offset(size.width - 6f - boxW, (size.height - boxH) / 2), Size(boxW, boxH), style = st)
        val r = size.height * 0.062f
        ordered.forEachIndexed { i, p ->
            val c = coords.getOrNull(i) ?: return@forEachIndexed
            // la propria metà campo si estende su quasi tutta la larghezza, portiere a sinistra
            val x = size.width * (0.05f + (c.first - 0.05f) / 0.41f * 0.78f)
            val y = size.height * (0.08f + c.second * 0.84f)
            if (p.role == "C" || p.role == "A") arrow(Offset(x + r, y), r, if (p.role == "A") Color(0xFFFFE23D) else Color.White)
            // Stile Androcalcio: pallino notte con anello ciano (portiere giallo) e alone, come nella partita dal vivo
            val ring = if (p.role == "P") AC.GoalBanner else AC.Neon
            drawCircle(ring.copy(alpha = 0.28f), r * 1.6f, Offset(x, y))
            drawCircle(AC.Night, r, Offset(x, y))
            drawCircle(ring, r, Offset(x, y), style = Stroke(r * 0.28f))
            val label = if (p.numero > 0) "${p.numero}" else "${i + 1}"
            val tl = measurer.measure(label, TextStyle(fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.White))
            drawText(tl, topLeft = Offset(x - tl.size.width / 2f, y - tl.size.height / 2f))
        }
    }
}

private fun DrawScope.arrow(from: Offset, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(from.x + r * 0.2f, from.y - r * 0.55f)
        lineTo(from.x + r * 1.5f, from.y)
        lineTo(from.x + r * 0.2f, from.y + r * 0.55f)
        close()
    }
    drawPath(path, color)
}

/** Schermata Tattica: undici, campo, schemi e parametri come nel gioco originale. */
@Composable
fun TatticaScreen(
    players: List<Player>,
    formation: Formation, onFormation: (Formation) -> Unit,
    onCoach: () -> Unit,
    press: Pressing, line: DefLine, onPress: (Pressing) -> Unit, onLine: (DefLine) -> Unit,
    onRole: (Player, String) -> Unit,
    advice: AssistantCoach.Advice?, onApplyXI: () -> Unit, onApplyTattica: () -> Unit,
    onOpenAvversario: () -> Unit,
    tiri: it.androcalcio.engine.SetPieces = it.androcalcio.engine.SetPieces.NONE,
    onSalvaTiri: (it.androcalcio.engine.SetPieces) -> Unit = {},
    onCompito: (Player, String) -> Unit = { _, _ -> },
    ampiezza: it.androcalcio.engine.Ampiezza = it.androcalcio.engine.Ampiezza.NORMALE,
    onAmpiezza: (it.androcalcio.engine.Ampiezza) -> Unit = {},
    cambioPronto: Int = 0, onCambioPronto: (Int) -> Unit = {},
    trappola: Boolean = false, onTrappola: (Boolean) -> Unit = {},
    formazioni: List<it.androcalcio.engine.FormazioniSalvate.Preset?> = emptyList(),
    onSalvaFormazione: (Int) -> Unit = {}, onCaricaFormazione: (Int) -> Unit = {},
    premio: Boolean = false, costoPremio: Long = 0L, onPremio: (Boolean) -> Unit = {},
    cambioCond: Int = 0, onCambioCond: (Int) -> Unit = {},
    fasce: it.androcalcio.engine.Fasce = it.androcalcio.engine.Fasce.MISTO, onFasce: (it.androcalcio.engine.Fasce) -> Unit = {},
    schema: it.androcalcio.engine.SchemaPiazzati = it.androcalcio.engine.SchemaPiazzati.NORMALE,
    onSchema: (it.androcalcio.engine.SchemaPiazzati) -> Unit = {},
    intesa: Map<Pair<Long, Long>, Int> = emptyMap(),
    libera: Map<Long, Pair<Int, Int>> = emptyMap(),
    soloExtra: Boolean = false   // dentro Stile FM: solo le impostazioni che la vista FM non ha
) {
    val xi = orderedXI(Lineup.resolve(players, formation).xi, formation)
    var roleFor by remember { mutableStateOf<Player?>(null) }
    var tiriAperti by remember { mutableStateOf(false) }
    if (tiriAperti) TiriDialog(players, tiri, { tiriAperti = false }, { onSalvaTiri(it); tiriAperti = false })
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
                    Text("Compiti di ruolo: bonus di rendimento in questo ruolo.", color = AC.TextDim,
                        style = MaterialTheme.typography.bodySmall)
                    it.androcalcio.engine.Compiti.perRuolo(TacticalRoles.assigned(rp)).forEach { c ->
                        PcChip(
                            selected = rp.compito == c.codice,
                            onClick = { onCompito(rp, if (rp.compito == c.codice) "" else c.codice) },
                            label = { Text(c.nome) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    it.androcalcio.engine.Compiti.trova(rp.compito)?.let { c ->
                        Text(c.descrizione, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = { PcButton("Chiudi", { roleFor = null }, main = true) }
        )
    }
    var consiglioAperto by remember { mutableStateOf(false) }
    if (consiglioAperto) {
        // Un solo tasto (Marco 09/12): prima c'erano Allenatore, Consigliato e Tattica
        AlertDialog(
            onDismissRequest = { consiglioAperto = false },
            title = { Text("Consiglio dell'allenatore in seconda", fontSize = 16.sp) },
            text = {
                Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (advice?.assistantName == null) {
                        Text("Non hai un allenatore in seconda: assumilo dallo Staff per avere i suoi consigli. Intanto puoi far scegliere l'undici migliore all'allenatore.", fontSize = 12.sp)
                    } else {
                        Text("${advice.assistantName} consiglia:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        advice.xiNotes.forEach { Text("• $it", fontSize = 12.sp) }
                        advice.tatticaNota?.let { Text("Tattica: $it", fontSize = 12.sp) }
                        if (advice.xiNotes.isEmpty() && advice.tatticaNota == null) Text("Nessun avviso: l'undici va bene così.", fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Column(horizontalAlignment = Alignment.End) {
                    if (advice?.assistantName != null) TextButton(onClick = { onApplyXI(); consiglioAperto = false }) { Text("Applica l'undici") }
                    if (advice?.tattica != null) TextButton(onClick = { onApplyTattica(); consiglioAperto = false }) { Text("Applica la tattica") }
                    if (advice?.assistantName == null) TextButton(onClick = { onCoach(); consiglioAperto = false }) { Text("Undici automatico") }
                }
            },
            dismissButton = { TextButton(onClick = { consiglioAperto = false }) { Text("Chiudi") } }
        )
    }
    LazyColumn(contentPadding = PaddingValues(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { PcButton("Tiri e capitano", { tiriAperti = true }, Modifier.fillMaxWidth()) }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                Box(Modifier.weight(1f)) { LineupTable(xi, onRole = { roleFor = it }) }
                Column(Modifier.width(120.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PcButton("Consiglio allenatore in seconda", { consiglioAperto = true }, Modifier.fillMaxWidth())
                    PcButton("Ver rivale", onOpenAvversario, Modifier.fillMaxWidth(), main = true)
                }
            }
        }
        if (!soloExtra) item { FormationBoard(xi, formation, Color(0xFFC62828)) }
        if (!soloExtra) item { it.androcalcio.ui.components.FormazioneAvatar(xi, formation, titolo = "Formazione ufficiale", libera = libera) }
        if (!soloExtra) item { Box(Modifier.fillMaxWidth().border2()) { TacticPitch(xi, formation) } }
        if (!soloExtra) item { it.androcalcio.ui.components.SezioneIntesa(xi, formation, intesa) }
        if (!soloExtra) item {
            SectionTitle("Tattiche predefinite")
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Formation.values().forEach { f -> PcChip(formation == f, { onFormation(f) }, { Text(f.label) }) }
            }
        }
        item {
            if (!soloExtra) {      // nella Tattica a pagine stanno già in Attacco, Difesa e Calci piazzati
            SectionTitle("Pressing")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Pressing.values().forEach { p -> PcChip(press == p, { onPress(p) }, { Text(p.label) }) }
            }
            SectionTitle("Linea difensiva")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DefLine.values().forEach { l -> PcChip(line == l, { onLine(l) }, { Text(l.label) }) }
            }
            SectionTitle("Ampiezza")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                it.androcalcio.engine.Ampiezza.values().forEach { a -> PcChip(ampiezza == a, { onAmpiezza(a) }, { Text(a.label) }) }
            }
            SectionTitle("Gioco sulle fasce")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                it.androcalcio.engine.Fasce.values().forEach { f -> PcChip(fasce == f, { onFasce(f) }, { Text(f.label) }) }
            }
            Text(fasce.descrizione, color = AC.TextDim, fontSize = 12.sp)
            SectionTitle("Schema calci piazzati")
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                it.androcalcio.engine.SchemaPiazzati.values().forEach { s -> PcChip(schema == s, { onSchema(s) }, { Text(s.label) }) }
            }
            Text(schema.descrizione, color = AC.TextDim, fontSize = 12.sp)
            }
            SectionTitle("Cambio programmato")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(0 to "Spento", 60 to "60'", 70 to "70'", 80 to "80'").forEach { (m, l) -> PcChip(cambioPronto == m, { onCambioPronto(m) }, { Text(l) }) }
            }
            SectionTitle("Cambi con condizioni")
            Text("Un cambio ogni 5 minuti al massimo, dal 30'. Puoi sceglierne più di una.", color = AC.TextDim, fontSize = 12.sp)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                it.androcalcio.engine.CambiCondizioni.TUTTE.forEach { (bit, l) ->
                    val on = cambioCond and bit != 0
                    PcChip(on, { onCambioCond(if (on) cambioCond and bit.inv() else cambioCond or bit) }, { Text(l) }, Modifier.fillMaxWidth())
                }
            }
            if (!soloExtra) {
            SectionTitle("Trappola del fuorigioco")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PcChip(!trappola, { onTrappola(false) }, { Text("No") })
                PcChip(trappola, { onTrappola(true) }, { Text("Sì") })
            }
            Text(if (line != DefLine.ALTA) "Funziona solo con la linea alta." else "Ferma molte azioni, ma se salta l'avversario va in porta da solo.",
                color = AC.TextDim, fontSize = 12.sp)
            }
            SectionTitle("Premio partita")
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PcChip(!premio, { onPremio(false) }, { Text("Nessuno") })
                PcChip(premio, { onPremio(true) }, { Text("Prometti ${it.androcalcio.ui.components.money(costoPremio)}") })
            }
            Text("Morale più alto nella prossima partita. Si paga solo se vinci.", color = AC.TextDim, fontSize = 12.sp)
            SectionTitle("Formazioni salvate")
            formazioni.forEachIndexed { i, f ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${i + 1}. ${f?.nome ?: "vuoto"}", Modifier.weight(1f), color = AC.Text, fontSize = 13.sp)
                    PcChip(false, { onSalvaFormazione(i) }, { Text("Salva") })
                    if (f != null) PcChip(false, { onCaricaFormazione(i) }, { Text("Carica") })
                }
            }
        }
    }
}

private fun Modifier.border2(): Modifier =
    this.then(Modifier.background(AC.Btn).padding(2.dp))

/** Formazione verticale come le grafiche TV: campo in prospettiva, giocatori con maglia, numero e nome in etichetta. */
@Composable
fun FormationBoard(xi: List<Player>, formation: Formation, shirt: Color, modifier: Modifier = Modifier) {
    val ordered = orderedXI(xi, formation)
    val coords = formation.coords()
    androidx.compose.foundation.layout.BoxWithConstraints(
        modifier.fillMaxWidth().aspectRatio(0.8f)
            .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFF2E7D32), Color(0xFF1B5E20))))
    ) {
        val w = maxWidth; val h = maxHeight
        Canvas(Modifier.matchParentSize()) {
            val l = Color.White.copy(alpha = 0.7f); val st = Stroke(3f)
            val path = Path().apply {
                moveTo(size.width * 0.18f, size.height * 0.04f); lineTo(size.width * 0.82f, size.height * 0.04f)
                lineTo(size.width * 0.97f, size.height * 0.97f); lineTo(size.width * 0.03f, size.height * 0.97f); close()
            }
            drawPath(path, l, style = st)
            drawLine(l, Offset(size.width * 0.1f, size.height * 0.5f), Offset(size.width * 0.9f, size.height * 0.5f), 3f)
            drawCircle(l, size.width * 0.12f, Offset(size.width / 2, size.height * 0.5f), style = st)
            drawRect(l, Offset(size.width * 0.25f, size.height * 0.80f), Size(size.width * 0.5f, size.height * 0.17f), style = st)
        }
        ordered.forEachIndexed { i, p ->
            val c = coords.getOrNull(i) ?: return@forEachIndexed
            // c.first: 0.05 portiere .. 0.46 attacco → dal basso verso l'alto
            val yf = 0.90f - (c.first - 0.05f) / 0.41f * 0.80f
            val xf = c.second
            Column(
                Modifier.offset(x = w * xf - 34.dp, y = h * yf - 22.dp).width(68.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(Modifier.size(30.dp).background(if (p.role == "P") Color(0xFF29B6F6) else shirt,
                    androidx.compose.foundation.shape.RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                    .border(1.dp, Color.Black, androidx.compose.foundation.shape.RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 3.dp, bottomEnd = 3.dp)),
                    contentAlignment = Alignment.Center) {
                    Text(if (p.numero > 0) "${p.numero}" else "${i + 1}", color = Color.White, fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        style = TextStyle(shadow = androidx.compose.ui.graphics.Shadow(Color.Black, blurRadius = 4f)))
                }
                Text(p.name.substringAfter(". ").uppercase(), Modifier.background(Color.White).padding(horizontal = 3.dp),
                    color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            }
        }
    }
}

/** Rigoristi, punizionisti, battitori d'angolo e capitano. Ordine = priorità; se vuoto decide il capitano in campo. */
@Composable
private fun TiriDialog(
    players: List<Player>,
    iniziali: it.androcalcio.engine.SetPieces,
    onChiudi: () -> Unit,
    onSalva: (it.androcalcio.engine.SetPieces) -> Unit
) {
    var rig by remember { mutableStateOf(iniziali.rigori) }
    var pun by remember { mutableStateOf(iniziali.punizioni) }
    var ang by remember { mutableStateOf(iniziali.angoli) }
    var cap by remember { mutableStateOf(iniziali.capitano) }
    fun alterna(l: List<Long>, id: Long) = if (id in l) l - id else l + id
    AlertDialog(
        onDismissRequest = onChiudi,
        title = { Text("Tiri e capitano") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("R = rigori, P = punizioni, A = angoli: il numero indica la priorità. " +
                    "Se una lista è vuota o i suoi giocatori sono fuori, decide il capitano (C) in campo.",
                    color = AC.TextDim, style = MaterialTheme.typography.bodySmall)
                players.sortedByDescending { it.overall }.forEach { p ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${p.name} (${p.role})", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                        PcButton(if (p.id in rig) "R${rig.indexOf(p.id) + 1}" else "R", { rig = alterna(rig, p.id) }, main = p.id in rig)
                        PcButton(if (p.id in pun) "P${pun.indexOf(p.id) + 1}" else "P", { pun = alterna(pun, p.id) }, main = p.id in pun)
                        PcButton(if (p.id in ang) "A${ang.indexOf(p.id) + 1}" else "A", { ang = alterna(ang, p.id) }, main = p.id in ang)
                        PcButton("C", { cap = if (cap == p.id) null else p.id }, main = cap == p.id)
                    }
                }
            }
        },
        confirmButton = { PcButton("Salva", { onSalva(it.androcalcio.engine.SetPieces(rig, pun, ang, cap)) }, main = true) },
        dismissButton = { PcButton("Annulla", onChiudi) }
    )
}
