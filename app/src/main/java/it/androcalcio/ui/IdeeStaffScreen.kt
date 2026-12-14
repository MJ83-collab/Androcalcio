package it.androcalcio.ui

import androidx.compose.foundation.Canvas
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
 * In cima l'evento che aspetta una risposta; sotto i gruppi (servizi, strutture, azioni, scelte, schede) da aprire con un tocco.
 */
@Composable
fun SezioneIniziative(r: Ruolo, u: AndrocalcioViewModel.IniziativeUi, rosa: List<Player>, az: AzioniIniziative) {
    SectionTitle("Idee e iniziative · ${r.nome}")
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
        PaperPanel(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (marchio != null) { LogoInventato(marchio, 40.dp); Text("  ", fontSize = 4.sp) }
                Column(Modifier.weight(1f)) {
                    Text("📩 ${i.nome}", color = AC.PaperText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    if (marchio != null) Text(marchio, color = AC.PaperText, fontSize = 12.sp)
                }
            }
            Text(i.descr, color = AC.PaperText, fontSize = 12.sp)
            Text("Se non rispondi entro fine mese, il collaboratore sceglie «${i.opzioni.last().nome}».", color = AC.PaperDim, fontSize = 11.sp)
            i.opzioni.forEachIndexed { k, o ->
                PcButton("${o.nome}  ·  ${descrEff(o.eff, u.scala)}", { az.risposta(r, k) }, Modifier.fillMaxWidth(), compatto = true, main = k == 0)
            }
        }
    }

    val gruppi = listOf(Tipo.SERVIZIO, Tipo.STRUTTURA, Tipo.AZIONE, Tipo.SCELTA, Tipo.INFO)
    var aperto by remember(r) { mutableStateOf<Tipo?>(null) }
    gruppi.forEach { g ->
        val idee = IdeeStaff.di(r).filter { it.tipo == g }
        if (idee.isEmpty()) return@forEach
        val attivi = idee.count { i -> when (g) {
            Tipo.SERVIZIO -> i.id in u.stato.servizi; Tipo.STRUTTURA -> i.id in u.stato.strutture
            Tipo.AZIONE -> u.stato.azioneFatta(i.id, u.stagione); Tipo.SCELTA -> u.stato.scelta(i.id) != 0; else -> false } }
        Row(Modifier.fillMaxWidth().clickable { aperto = if (aperto == g) null else g }.heightIn(min = 40.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(g.nome, color = AC.Text, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (g != Tipo.INFO) Text("$attivi/${idee.size}  ", color = AC.TextDim, fontSize = 12.sp)
            Text(if (aperto == g) "▲" else "▼", color = AC.TextDim, fontSize = 12.sp)
        }
        if (aperto == g) PaperPanel(Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                idee.forEach { i -> if (g == Tipo.INFO) SchedaInfo(i, u, rosa) else RigaIdea(i, u, az) }
            }
        }
    }
    if (u.report.isNotBlank() && r == Ruolo.MARKETING) {
        SectionTitle("Report mensile (M33)")
        PaperPanel(Modifier.fillMaxWidth()) { u.report.lines().forEach { Text(it, color = AC.PaperText, fontSize = 12.sp) } }
    }
}

@Composable
private fun RigaIdea(i: IdeeStaff.Idea, u: AndrocalcioViewModel.IniziativeUi, az: AzioniIniziative) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (i.marchio != null) { LogoInventato(i.marchio, 30.dp); Text(" ", fontSize = 4.sp) }
            Text("${i.id} · ${i.nome}", color = AC.PaperText, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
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
        Text("${i.id} · ${i.nome}", color = AC.PaperText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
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

/**
 * Logo inventato di un marchio (Marco: "loghi inventati"): forma, colori e iniziali ricavati dal nome, sempre uguali per lo stesso nome.
 */
@Composable
fun LogoInventato(nome: String, lato: Dp) {
    val h = nome.hashCode()
    val palette = listOf(Color(0xFFE53935), Color(0xFF1E88E5), Color(0xFF43A047), Color(0xFFFB8C00), Color(0xFF8E24AA),
        Color(0xFF00897B), Color(0xFFFDD835), Color(0xFF6D4C41), Color(0xFF3949AB), Color(0xFFD81B60))
    val c1 = palette[Math.floorMod(h, palette.size)]
    val c2 = palette[Math.floorMod(h / 7 + 3, palette.size)].let { if (it == c1) Color.White else it }
    val forma = Math.floorMod(h / 13, 4)
    val iniziali = nome.split(' ').filter { it.isNotBlank() && it[0].isLetter() }.take(2).joinToString("") { it.take(1).uppercase() }
    androidx.compose.foundation.layout.Box(Modifier.size(lato), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(lato)) {
            val w = size.width
            when (forma) {
                0 -> { drawCircle(c1, w / 2); drawCircle(c2, w / 2, style = Stroke(w * 0.08f)) }
                1 -> { drawRect(c1); drawRect(c2, style = Stroke(w * 0.08f)) }
                2 -> { val p = Path().apply { moveTo(w * 0.1f, 0f); lineTo(w * 0.9f, 0f); lineTo(w * 0.9f, w * 0.55f); lineTo(w / 2, w); lineTo(w * 0.1f, w * 0.55f); close() }
                    drawPath(p, c1); drawPath(p, c2, style = Stroke(w * 0.07f)) }
                else -> { val p = Path().apply { moveTo(w / 2, 0f); lineTo(w, w / 2); lineTo(w / 2, w); lineTo(0f, w / 2); close() }
                    drawPath(p, c1); drawPath(p, c2, style = Stroke(w * 0.07f)) }
            }
            drawLine(c2, Offset(w * 0.2f, w * 0.78f), Offset(w * 0.8f, w * 0.78f), w * 0.05f)
        }
        Text(iniziali, color = Color.White, fontSize = (lato.value * 0.32f).sp, fontWeight = FontWeight.Black)
    }
}
