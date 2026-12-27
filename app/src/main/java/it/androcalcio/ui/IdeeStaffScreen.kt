package it.androcalcio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import it.androcalcio.engine.AlberoIdee
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.AndrocalcioViewModel
import it.androcalcio.data.Player
import it.androcalcio.engine.Fisio
import it.androcalcio.engine.IdeeStaff
import it.androcalcio.engine.Infortuni
import it.androcalcio.engine.IdeeStaff.Ruolo
import it.androcalcio.engine.IdeeStaff.Tipo
import it.androcalcio.engine.Prato
import it.androcalcio.ui.components.PaperPanel
import it.androcalcio.ui.components.PcButton
import it.androcalcio.ui.components.PcChip
import it.androcalcio.ui.components.SectionTitle
import it.androcalcio.ui.components.Text
import it.androcalcio.ui.components.money
import it.androcalcio.ui.theme.AC

/** Collega le azioni al ViewModel. */
fun azioniIniziative(vm: AndrocalcioViewModel) = AzioniIniziative({ i, on -> vm.setServizio(i, on) }, { vm.compraStruttura(it) },
    { vm.faiAzioneIniziativa(it) }, { i, k -> vm.setSceltaIniziativa(i, k) }, { r, k -> vm.rispondiEvento(r, k) })

/** Azioni sulle idee (dal ViewModel). */
class AzioniIniziative(
    val servizio: (String, Boolean) -> Unit, val struttura: (String) -> Unit, val azione: (String) -> Unit,
    val scelta: (String, Int) -> Unit, val risposta: (Ruolo, Int) -> Unit
)

/**
 * Lavoro 108: "Idee e iniziative" di un collaboratore (giardiniere, fisioterapisti, marketing).
 * In cima l'evento che aspetta una risposta; sotto l'albero delle idee ([AlberoDelRuolo]).
 */
@Composable
fun SezioneIniziative(r: Ruolo, u: AndrocalcioViewModel.IniziativeUi, rosa: List<Player>, az: AzioniIniziative) {
    SectionTitle("Idee: ${r.nome}")
    if (!u.presente(r)) {
        Text(if (r == Ruolo.MARKETING) "Assumi un addetto marketing (qui sopra) per usare le idee del marketing."
            else "Serve un collaboratore in questo ruolo: assumilo dalla schermata Staff.", color = AC.TextDim, fontSize = 12.sp)
        return
    }
    val skill = u.skill[r] ?: 0
    Text("Bravura $skill/99: gli effetti positivi valgono ×${"%.1f".format(IdeeStaff.fattore(skill))}. Soldi scalati sul tuo stadio. Cassa: ${money(u.budget)}.",
        color = AC.TextDim, fontSize = 11.sp)
    val costiRuolo = IdeeStaff.attive(u.stato, u.stagione).filter { it.first.ruolo == r }.sumOf { IdeeStaff.costoMese(it.first, u.stato) }
    if (costiRuolo > 0) Text("Costi mensili di questo ruolo: ${money(IdeeStaff.euro(costiRuolo, u.scala))}", color = AC.Text, fontSize = 12.sp)

    // Evento in attesa
    u.stato.eventi[r]?.let { (id, marchio) ->
        val i = IdeeStaff.trova(id) ?: return@let
        PaperPanel(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DisegnoIdea(id, 56.dp); Text("  ", fontSize = 6.sp)
                if (marchio != null) { LogoInventato(marchio, 40.dp); Text("  ", fontSize = 4.sp) }
                Column(Modifier.weight(1f)) {
                    Text("📩 ${i.nome}", color = AC.PaperText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    if (marchio != null) Text(marchio, color = AC.PaperText, fontSize = 12.sp)
                }
            }
            Text(i.descr, color = AC.PaperText, fontSize = 12.sp)
            Text("Se non rispondi entro fine mese, il collaboratore sceglie «${i.opzioni.last().nome}».", color = AC.PaperDim, fontSize = 11.sp)
            i.opzioni.forEachIndexed { k, o ->
                PcButton(o.nome, { az.risposta(r, k) }, Modifier.fillMaxWidth(), compatto = true, main = k == 0)
                Text(descrEff(o.eff, u.scala), color = AC.PaperText, fontSize = 12.sp)
            }
        } }
    }

    AlberoDelRuolo(r, u, rosa, az)
    if (u.report.isNotBlank() && r == Ruolo.MARKETING) {
        SectionTitle("Report mensile (M33)")
        PaperPanel(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) { u.report.lines().forEach { Text(it, color = AC.PaperText, fontSize = 12.sp) } } }
    }
}

/**
 * Le idee di un ruolo come albero (27/12, richiesta di Marco): un riquadro per ramo, un disegno per idea, linee dorate dove la strada è aperta.
 * Un tocco apre la scheda con descrizione, costo, effetto e pulsante. Regole in engine/AlberoIdee.
 */
@Composable
private fun AlberoDelRuolo(r: Ruolo, u: AndrocalcioViewModel.IniziativeUi, rosa: List<Player>, az: AzioniIniziative) {
    var aperta by remember(r) { mutableStateOf<String?>(null) }
    val idee = remember(r) { IdeeStaff.di(r).filter { it.tipo != Tipo.EVENTO && it.tipo != Tipo.INFO } }
    Text("Provate ${idee.count { AlberoIdee.provata(it.id, u.stato) }} su ${idee.size}. Tocca un disegno: ogni idea provata apre quelle sotto.", color = AC.Text, fontSize = 12.sp)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("● attiva", color = OroAlbero, fontSize = 11.sp); Text("● da usare", color = Color(0xFFEEF2FF), fontSize = 11.sp); Text("● chiusa", color = Color(0xFF8A92B4), fontSize = 11.sp)
    }
    AlberoIdee.rami(r).forEach { ramo -> RamoIdee(ramo, u) { aperta = it } }
    val eventi = remember(r) { IdeeStaff.di(r).filter { it.tipo == Tipo.EVENTO } }
    if (eventi.isNotEmpty()) {
        Text("Eventi: capitano da soli", color = AC.Text, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
        eventi.chunked(4).forEach { riga ->
            Row(Modifier.fillMaxWidth()) {
                riga.forEach { e -> Column(Modifier.weight(1f).clickable { aperta = e.id }.padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    DisegnoIdea(e.id, 52.dp); Text(e.nome, color = AC.TextDim, fontSize = 10.sp, maxLines = 2, textAlign = TextAlign.Center, lineHeight = 12.sp) } }
                repeat(4 - riga.size) { Column(Modifier.weight(1f)) {} }
            }
        }
    }
    aperta?.let { id -> IdeeStaff.trova(id)?.let { i ->
        Dialog({ aperta = null }) {
            PaperPanel(Modifier.fillMaxWidth()) {
                Column(Modifier.heightIn(max = 560.dp).verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val padre = AlberoIdee.padre(id)?.let { IdeeStaff.trova(it) }
                    val libera = AlberoIdee.aperta(id, u.stato)
                    DisegnoIdea(id, 120.dp, Modifier.align(Alignment.CenterHorizontally), spento = !libera, anello = if (accesa(i, u)) OroAlbero else null)
                    if (i.tipo != Tipo.INFO) Text(TIPI_IDEA[i.tipo].orEmpty(), color = AC.PaperDim, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                    when {
                        i.tipo == Tipo.INFO -> SchedaInfo(i, u, rosa)
                        i.tipo == Tipo.EVENTO -> {
                            Text(i.nome, color = AC.PaperText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(i.descr, color = AC.PaperText, fontSize = 13.sp)
                            i.opzioni.forEach { o -> Text("• ${o.nome}: ${descrEff(o.eff, u.scala)}", color = AC.PaperText, fontSize = 12.sp) }
                        }
                        libera -> RigaIdea(i, u, az)
                        else -> {
                            Text(i.nome, color = AC.PaperText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(i.descr, color = AC.PaperText, fontSize = 13.sp)
                            Text(descrEff(i.eff, u.scala).takeIf { i.opzioni.isEmpty() } ?: i.opzioni.drop(1).joinToString(" · ") { it.nome }, color = AC.PaperText, fontSize = 12.sp)
                            Text("🔒 Si apre dopo «${padre?.nome.orEmpty()}».", color = AC.ColEn, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    PcButton("CHIUDI", { aperta = null }, Modifier.fillMaxWidth(), compatto = true)
                }
            }
        }
    } }
}

private val OroAlbero = Color(0xFFFFD54A)
private val TIPI_IDEA = mapOf(Tipo.SERVIZIO to "Servizio: costo ogni mese", Tipo.STRUTTURA to "Struttura: si paga una volta", Tipo.AZIONE to "Azione: una a stagione",
    Tipo.SCELTA to "Scelta: si cambia quando vuoi", Tipo.EVENTO to "Evento: capita da solo")

/** L'idea sta lavorando adesso. */
private fun accesa(i: IdeeStaff.Idea, u: AndrocalcioViewModel.IniziativeUi) = when (i.tipo) {
    Tipo.SERVIZIO -> i.id in u.stato.servizi; Tipo.STRUTTURA -> i.id in u.stato.strutture
    Tipo.AZIONE -> u.stato.azioneFatta(i.id, u.stagione); Tipo.SCELTA -> u.stato.scelta(i.id) != 0; else -> false
}

@Composable
private fun RamoIdee(ramo: AlberoIdee.Ramo, u: AndrocalcioViewModel.IniziativeUi, tocca: (String) -> Unit) {
    val posti = remember(ramo) { AlberoIdee.disponi(ramo) }
    val righe = ramo.radice.altezza; val foglie = ramo.radice.foglie
    Column(Modifier.fillMaxWidth().background(Color(0x3310142E), RoundedCornerShape(8.dp)).padding(8.dp)) {
        Text(ramo.nome, color = AC.Text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        BoxWithConstraints(Modifier.fillMaxWidth().padding(top = 6.dp)) {
            val largo = maxWidth; val colonna = minOf(largo / foglie, 132.dp); val lato = minOf(colonna * 0.78f, 66.dp); val passo = lato + 56.dp
            val inizio = (largo - colonna * foglie) / 2
            fun cx(p: AlberoIdee.Posto): Dp = inizio + colonna * foglie * p.x
            Canvas(Modifier.fillMaxWidth().height(passo * righe - 14.dp)) {
                val perId = posti.associateBy { it.id }
                for (p in posti) {
                    val q = p.padre?.let { perId[it] } ?: continue
                    val x0 = cx(q).toPx(); val y0 = (passo * q.riga + lato).toPx(); val x1 = cx(p).toPx(); val y1 = (passo * p.riga).toPx(); val ym = y1 - 9.dp.toPx()
                    val c = if (AlberoIdee.aperta(p.id, u.stato)) OroAlbero else Color(0xFF6A7298)
                    val tratto = Path().apply { moveTo(x0, y0 - 2.dp.toPx()); lineTo(x0, ym); lineTo(x1, ym); lineTo(x1, y1) }
                    drawPath(tratto, c, style = Stroke(3.dp.toPx()))
                }
            }
            posti.sortedBy { AlberoIdee.aperta(it.id, u.stato) }.forEach { p ->
                val i = IdeeStaff.trova(p.id) ?: return@forEach
                val libera = AlberoIdee.aperta(p.id, u.stato); val piena = accesa(i, u)
                val largoNodo = minOf(colonna - 4.dp, 118.dp)
                Column(Modifier.offset(cx(p) - largoNodo / 2, passo * p.riga).width(largoNodo).clickable { tocca(p.id) }, horizontalAlignment = Alignment.CenterHorizontally) {
                    Box { DisegnoIdea(p.id, lato, spento = !libera, anello = if (piena) OroAlbero else null)
                        if (!libera) Text("🔒", fontSize = 13.sp, modifier = Modifier.align(Alignment.BottomEnd))
                        else if (piena) Text("✓", color = Color(0xFF14162B), fontSize = 12.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center,
                            modifier = Modifier.align(Alignment.TopEnd).background(OroAlbero, RoundedCornerShape(9.dp)).width(18.dp)) }
                    // lo sfondo copre la linea che scende dal centro: il nome resta leggibile
                    Text(i.nome, color = if (libera) AC.Text else AC.TextDim, fontSize = 10.sp, lineHeight = 12.sp, maxLines = 3, textAlign = TextAlign.Center, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.background(Color(0xE0232B66), RoundedCornerShape(4.dp)).padding(horizontal = 3.dp, vertical = 1.dp))
                }
            }
        }
    }
}

@Composable
private fun RigaIdea(i: IdeeStaff.Idea, u: AndrocalcioViewModel.IniziativeUi, az: AzioniIniziative) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (i.marchio != null) { LogoInventato(i.marchio, 30.dp); Text(" ", fontSize = 4.sp) }
            Text(i.nome, color = AC.PaperText, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        }
        Text(i.descr, color = AC.PaperDim, fontSize = 11.sp)
        val e = descrEff(i.eff, u.scala)
        when (i.tipo) {
            Tipo.SERVIZIO -> {
                val on = i.id in u.stato.servizi
                Text("${money(IdeeStaff.euro(i.costo, u.scala))} al mese · $e", color = AC.PaperText, fontSize = 11.sp)
                PcButton(if (on) "ATTIVO ✓ (tocca per sospendere)" else "ATTIVA", { az.servizio(i.id, !on) }, Modifier.fillMaxWidth(), compatto = true, main = on)
            }
            Tipo.STRUTTURA -> {
                val fatta = i.id in u.stato.strutture
                Text("${money(IdeeStaff.euro(i.costo, u.scala))} una volta · $e", color = AC.PaperText, fontSize = 11.sp)
                if (fatta) Text("✓ Costruita", color = AC.Ok, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                else PcButton("COSTRUISCI", { az.struttura(i.id) }, Modifier.fillMaxWidth(), compatto = true)
            }
            Tipo.AZIONE -> {
                val fatta = u.stato.azioneFatta(i.id, u.stagione)
                Text((if (i.costo > 0) "${money(IdeeStaff.euro(i.costo, u.scala))} · " else "") + e, color = AC.PaperText, fontSize = 11.sp)
                if (fatta) Text("✓ Fatta in questa stagione", color = AC.Ok, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                else PcButton("FAI ORA", { az.azione(i.id) }, Modifier.fillMaxWidth(), compatto = true)
            }
            Tipo.SCELTA -> {
                val sel = u.stato.scelta(i.id)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                    i.opzioni.forEachIndexed { k, o -> PcChip(sel == k, { az.scelta(i.id, k) }, { Text(o.nome, fontSize = 11.sp, maxLines = 2) }, Modifier.weight(1f)) }
                }
                i.opzioni.getOrNull(sel)?.let { o ->
                    Text((if (o.costoMese > 0) "${money(IdeeStaff.euro(o.costoMese, u.scala))} al mese · " else "") + descrEff(o.eff, u.scala),
                        color = AC.PaperText, fontSize = 11.sp)
                }
            }
            else -> {}
        }
    }
}

/** Le schede informative (INFO): premi, meteo, zone, semaforo, storico, sagoma, fiducia, popolarità, mappa. */
@Composable
private fun SchedaInfo(i: IdeeStaff.Idea, u: AndrocalcioViewModel.IniziativeUi, rosa: List<Player>) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(i.nome, color = AC.PaperText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Text(i.descr, color = AC.PaperDim, fontSize = 11.sp)
        val t = 11.sp
        when (i.id) {
            "G29" -> Text("🌦 " + IdeeStaff.consiglioMeteo(u.mese), color = AC.PaperText, fontSize = t)
            "G30" -> IdeeStaff.zone(u.prato, u.teamId + u.mese).forEach { (z, v) -> Barra("$z: $v (${Prato.etichetta(v)})", v) }
            "G28" -> Text("Prato ora: ${u.prato}/100", color = AC.PaperText, fontSize = t)
            "F11" -> rosa.sortedByDescending { Fisio.fragilita(it) }.forEach { p ->
                Text("${IdeeStaff.semaforo(Fisio.fragilita(p))} ${p.name}", color = AC.PaperText, fontSize = t) }
            "F12" -> if (u.storico.isEmpty()) Text("Nessun infortunio registrato.", color = AC.PaperText, fontSize = t)
                else rosa.filter { it.id in u.storico }.sortedByDescending { u.storico[it.id]!!.second }.forEach { p ->
                    val (n, g) = u.storico.getValue(p.id); Text("${p.name}: $n infortuni, $g giorni persi", color = AC.PaperText, fontSize = t) }
            "F13" -> Sagoma(u.zoneInfortuni)
            "F31" -> rosa.sortedBy { it.name }.forEach { p ->
                val f = IdeeStaff.fiduciaFisio(u.skill[Ruolo.FISIO] ?: 0, u.storico[p.id]?.first ?: 0, p.id)
                Barra("${p.name}: $f", f) }
            "F33" -> Text("Infortunati ora: ${rosa.count { it.injuredRounds > 0 }}", color = AC.PaperText, fontSize = t)
            "M27" -> Text("Tifosi ora: ${u.tifosi}/100 (obiettivo 70)", color = AC.PaperText, fontSize = t)
            "M28", "M29" -> Barra("Popolarità: ${u.pop}/100 · ricavi ${IdeeStaff.ricaviDaPopolarita(u.pop).let { if (it >= 0) "+$it" else "$it" }}%", u.pop)
            "M30" -> IdeeStaff.mappaTifosi(u.citta, u.altre, u.pop, u.teamId).forEach { (c, p) -> Barra("$c: $p%", p) }
            "G34", "M33" -> Text(u.report.lines().firstOrNull { it.startsWith(if (i.id == "G34") "Diario" else "Report") } ?: "Arriva a fine mese.",
                color = AC.PaperText, fontSize = t)
            else -> u.schede[i.id].orEmpty().forEach { Text(it, color = AC.PaperText, fontSize = t) }
        }
    }
}

@Composable
private fun Barra(testo: String, v: Int) {
    Column {
        Text(testo, color = AC.PaperText, fontSize = 11.sp)
        Row(Modifier.fillMaxWidth().height(5.dp).background(Color(0x33000000))) {
            val f = (v.coerceIn(0, 100) / 100f)
            if (f > 0f) Row(Modifier.weight(f).height(5.dp).background(if (v >= 60) AC.Ok else if (v >= 35) Color(0xFFFFB300) else AC.ColEn)) {}
            if (f < 1f) Row(Modifier.weight(1f - f).height(5.dp)) {}
        }
    }
}

/** F13: sagoma del corpo con un pallino rosso dove c'è un infortunio in corso (il numero è quanti giocatori). */
@Composable
private fun Sagoma(zone: Map<String, Int>) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(80.dp, 140.dp)) {
            val w = size.width; val h = size.height
            val pelle = Color(0xFF9E9E9E)
            drawCircle(pelle, w * 0.11f, Offset(w / 2, h * 0.09f))
            drawRect(pelle, Offset(w * 0.33f, h * 0.17f), Size(w * 0.34f, h * 0.36f))
            drawRect(pelle, Offset(w * 0.18f, h * 0.18f), Size(w * 0.12f, h * 0.32f))
            drawRect(pelle, Offset(w * 0.70f, h * 0.18f), Size(w * 0.12f, h * 0.32f))
            drawRect(pelle, Offset(w * 0.35f, h * 0.53f), Size(w * 0.13f, h * 0.44f))
            drawRect(pelle, Offset(w * 0.52f, h * 0.53f), Size(w * 0.13f, h * 0.44f))
            val punti = mapOf("CONTATTO" to Offset(w / 2, h * 0.09f), "COSTOLE" to Offset(w * 0.6f, h * 0.32f),
                "MUSCOLO" to Offset(w * 0.42f, h * 0.62f), "GINOCCHIO" to Offset(w * 0.58f, h * 0.75f),
                "CAVIGLIA" to Offset(w * 0.42f, h * 0.93f), "MALATTIA" to Offset(w / 2, h * 0.25f))
            zone.forEach { (z, n) -> punti[z]?.let { drawCircle(Color(0xFFE53935), w * (0.06f + 0.02f * n.coerceAtMost(3)), it) } }
        }
        Column(Modifier.padding(start = 10.dp)) {
            if (zone.isEmpty()) Text("Nessun infortunio in corso.", color = AC.PaperText, fontSize = 11.sp)
            zone.forEach { (z, n) -> Text("● ${z.lowercase().replaceFirstChar { it.uppercase() }}: $n", color = AC.PaperText, fontSize = 11.sp) }
        }
    }
}

private val NOMI_ATTR = mapOf("gm" to "crescita gioco di mani", "pa" to "crescita passaggio", "dr" to "crescita dribbling",
    "fi" to "crescita rifinitura", "en" to "crescita entrate", "ti" to "crescita tiro", "ri" to "crescita rigori", "ve" to "crescita velocità",
    "re" to "crescita resistenza", "qu" to "crescita qualità", "morale" to "morale su per chi è giù", "riserve" to "forma riserve",
    "panca" to "morale panchina", "giov" to "crescita vivaio", "giovP" to "crescita portieri giovani", "giovA" to "crescita attaccanti giovani",
    "sudam" to "Sud America", "brasile" to "Brasile", "africa" to "Africa", "europa" to "Europa", "prom" to "Promesse")

/** Idee degli otto ruoli nuovi: si sceglie il collaboratore e si apre la sua sezione. */
@Composable
fun IdeeDelloStaff(u: AndrocalcioViewModel.IniziativeUi, rosa: List<Player>, az: AzioniIniziative) {
    var scelto by remember { mutableStateOf(Ruolo.ALLENATORE) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SectionTitle("Idee dello staff")
        Ruolo.values().drop(3).chunked(2).forEach { riga ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                riga.forEach { r -> PcChip(scelto == r, { scelto = r }, { Text(r.nome, fontSize = 11.sp, maxLines = 1) }, Modifier.weight(1f)) }
            }
        }
        SezioneIniziative(scelto, u, rosa, az)
    }
}

/** Riassunto leggibile di un effetto. */
fun descrEff(e: IdeeStaff.Eff, scala: Double): String = buildList {
    fun p(v: Int, n: String) { if (v != 0) add("$n ${if (v > 0) "+" else ""}$v") }
    p(e.tifosi, "tifosi"); p(e.fiducia, "fiducia"); p(e.clima, "clima"); p(e.prato, "prato"); p(e.pop, "popolarità")
    if (e.soldi != 0L) add((if (e.soldi > 0) "+" else "") + money(IdeeStaff.euro(e.soldi, scala)))
    if (e.skill != 0) add("bravura +${e.skill}")
    if (e.guarisci != 0) add("−${e.guarisci * Infortuni.SETTIMANA} giorni al più infortunato")
    if (e.infortuna != 0) add("${e.infortuna}% che qualcuno si fermi")
    p(e.morale, "morale"); p(e.forma, "forma"); if (e.intesa > 0) add("intesa fra i titolari")
    e.attr.filterValues { it > 0 }.forEach { (k, v) -> add("${NOMI_ATTR[k] ?: k} " + if (k in IdeeStaff.AREE) "+$v bravura" else "$v%") }
    p(e.atk, "occasioni %"); p(e.def, "occasioni concesse in meno %"); p(e.pun, "gol su punizione %"); p(e.ang, "gol su angolo %")
    p(e.difp, "loro piazzati meno pericolosi %"); p(e.rig, "rigori %"); p(e.par, "rigori avversari in meno %"); p(e.cart, "cartellini in meno %")
    p(e.fatica, "fatica in meno %"); p(e.cresc, "crescita %"); p(e.vivaio, "potenziale vivaio"); p(e.scout, "precisione osservatori")
    p(e.affari, "sconto mercato %"); p(e.analisi, "bravura analista"); p(e.ko, "morale dopo un brutto ko"); p(e.trasf, "occasioni in trasferta %")
    p(e.ripresa, "occasioni nella ripresa %"); p(e.serie, "occasioni dopo tre vittorie %"); p(e.anziani, "fatica over 32 in meno %")
    p(e.inc, "incasso %"); p(e.ric, "ricavi %"); p(e.rischio, "infortuni in meno %"); p(e.rec, "guarigione più rapida %"); p(e.casa, "atmosfera in casa")
}.joinToString(", ").ifBlank { "nessun effetto" }

