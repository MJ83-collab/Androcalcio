package it.androcalcio.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import it.androcalcio.ui.components.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import it.androcalcio.data.Player
import it.androcalcio.data.ScoutMission
import it.androcalcio.data.ScoutReport
import it.androcalcio.data.Staff
import it.androcalcio.data.Team
import it.androcalcio.engine.ArchivioScout
import it.androcalcio.engine.Raccomandazione
import it.androcalcio.engine.Missioni
import it.androcalcio.engine.Personalita
import it.androcalcio.ui.components.GlassCard
import it.androcalcio.ui.components.PaperPanel
import it.androcalcio.ui.components.PaperRow
import it.androcalcio.ui.components.PcAction
import it.androcalcio.ui.components.PcChip
import it.androcalcio.ui.components.StelleGiocatore
import it.androcalcio.ui.components.money
import it.androcalcio.ui.theme.AC

/** Scala di costo dello scouting per la categoria del club (1 = massima serie, meno nelle serie minori). */
val LocalScalaScouting = androidx.compose.runtime.compositionLocalOf { 1.0 }

/**
 * Archivio degli osservatori: tutti i giocatori che hai osservato, con i rapporti salvati.
 * Filtri a scomparsa e ordinamento; tocca un giocatore per la scheda. Potenziale e carattere sono quelli stimati dallo staff.
 */
@Composable
fun ArchivioScreen(
    osservati: List<Player>, reports: List<ScoutReport>, teams: List<Team>, scoutSkill: Int,
    prestiti: Set<Long>, osservatori: List<Staff>, missioni: List<ScoutMission>,
    onMirata: (Staff, ArchivioScout.Filtro) -> Unit, onIndietro: () -> Unit,
    rosa: List<Player> = emptyList(), onArea: (Staff, String) -> Unit = { _, _ -> }
) {
    // Centro scouting come FM (Marco 07/12): Panoramica (osservatori e incarichi), Rapporti (voto A+…D sulla tua rosa), Ricerca (filtri)
    var scheda by remember { mutableStateOf(0) }
    var soloConsigliati by remember { mutableStateOf(false) }
    var perVoto by remember { mutableStateOf(true) }
    val voci = remember(osservati, reports, teams, scoutSkill, prestiti) {
        val obs = reports.associate { it.playerId to it.observations }
        val club = teams.associateBy { it.id }
        osservati.map { ArchivioScout.voce(it, club[it.teamId], obs[it.id] ?: 0, scoutSkill, prestiti) }
    }
    var f by remember { mutableStateOf(ArchivioScout.Filtro()) }
    var ordine by remember { mutableStateOf(ArchivioScout.Ordine.ABILITA) }
    var decresc by remember { mutableStateOf(true) }
    var filtriAperti by remember { mutableStateOf(false) }
    var piu by remember { mutableStateOf(false) }
    var clip by remember { mutableStateOf<ArchivioScout.Voce?>(null) }   // miglioria 2: clip 3D dell'osservatore
    clip?.let { v -> ClipScoutDialog(v.p, v.squadra?.let { Color(it.colorPrimary.toInt()) } ?: Color(0xFF607D8B)) { clip = null } }
    var mirata by remember { mutableStateOf(false) }
    val scala = LocalScalaScouting.current

    val giudizi = remember(voci, rosa) { voci.associate { it.p.id to Raccomandazione.valuta(it.p, it.forbice, rosa) } }
    val lista = remember(voci, f, ordine, decresc, giudizi, soloConsigliati, perVoto) {
        val base = ArchivioScout.ordina(ArchivioScout.filtra(voci, f), ordine, decresc)
            .filter { !soloConsigliati || (giudizi[it.p.id]?.peso ?: 0) >= 4 }
        if (perVoto) base.sortedByDescending { giudizi[it.p.id]?.peso ?: 0 } else base
    }
    val nazioni = remember(voci) { voci.map { it.p.nationality }.distinct().sorted() }
    val campionati = remember(voci) { voci.mapNotNull { it.squadra?.campionato?.takeIf { c -> c.isNotEmpty() } }.distinct().sorted() }
    val attivi = ArchivioScout.Filtro().let { z -> listOf(
        f.ruolo != z.ruolo, f.etaMin != z.etaMin || f.etaMax != z.etaMax, f.nazione != z.nazione, f.campionato != z.campionato,
        f.abilitaMin != z.abilitaMin, f.potenzialeMin != z.potenzialeMin, f.prezzoMax != z.prezzoMax, f.piede != z.piede,
        f.contrattoMax != z.contrattoMax, f.carattere != z.carattere, f.stipendioMax != z.stipendioMax,
        f.soloSvincolati, f.soloPrestito
    ).count { it } }

    if (mirata) AlertDialog(
        onDismissRequest = { mirata = false },
        title = { Text("Ricerca mirata") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (attivi == 0) Text("Apri i filtri e scegline almeno uno: l'osservatore cercherà giocatori nuovi che li rispettano.", color = AC.TextDim)
                else Text("L'osservatore parte con i filtri scelti e, al rientro, porta da 3 a 5 giocatori nuovi nell'archivio. " +
                    "Uno bravo trova di più e sceglie tra i migliori. Parte l'osservatore che scegli:", color = AC.TextDim, style = MaterialTheme.typography.bodySmall)
                if (osservatori.isEmpty()) Text("Non hai osservatori: assumine dallo Staff.", color = AC.Danger)
                if (attivi > 0) osservatori.forEach { s ->
                    val occupato = missioni.any { it.staffId == s.id }
                    PcAction(onClick = { onMirata(s, f); mirata = false }, enabled = !occupato, modifier = Modifier.fillMaxWidth()) {
                        Text(if (occupato) "${s.name} (in missione)"
                            else "${s.name} · ${money(it.androcalcio.engine.Scouting.cost(s.skill, scala))} · rientro in ${ArchivioScout.durata(s.skill) * 7} giorni")
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { mirata = false }) { Text("Chiudi") } }
    )

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Centro scouting", Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall)
                TextButton(onClick = onIndietro) { Text("Staff") }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Panoramica", "Rapporti", "Ricerca").forEachIndexed { i, nome ->
                    PcChip(selected = scheda == i, onClick = { scheda = i }, label = { Text(nome) })
                }
            }
        }
        if (scheda == 0) {
            item {
                val consigliati = giudizi.values.count { it.peso >= 4 }
                GlassCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${voci.size} giocatori nei rapporti · $consigliati consigliati (A+, A, B+)", style = MaterialTheme.typography.titleSmall)
                        Text("Il voto confronta ogni giocatore con chi hai già nello stesso ruolo. " +
                            "Più osservazioni = stima più precisa di potenziale e carattere.", color = AC.TextDim, style = MaterialTheme.typography.bodySmall)
                        PcAction(onClick = { scheda = 1; soloConsigliati = true }, modifier = Modifier.fillMaxWidth()) { Text("Vedi i consigliati") }
                    }
                }
            }
            item { Text("I TUOI OSSERVATORI", color = AC.TextDim, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
            if (osservatori.isEmpty()) item { Text("Non hai osservatori: assumine dallo Staff.", color = AC.Danger) }
            osservatori.forEach { s ->
                item {
                    val m = missioni.firstOrNull { it.staffId == s.id }
                    GlassCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${s.name} · abilità ${s.skill}", style = MaterialTheme.typography.titleSmall)
                            if (m != null) Text("In missione: ${m.area} · rientro tra ${it.androcalcio.engine.Missioni.giorniRimasti(m.giornate)} giorni", color = AC.Warn, fontSize = 13.sp)
                            else {
                                Text("Libero. Incarico: scegli dove mandarlo (oppure usa Ricerca per una ricerca mirata).", color = AC.TextDim, fontSize = 12.sp)
                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Missioni.AREE.forEach { a ->
                                        PcChip(selected = false, onClick = { onArea(s, a.nome) }, label = { Text(a.nome, fontSize = 12.sp) })
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (scheda == 2) item {
            GlassCard(Modifier.fillMaxWidth().clickable { filtriAperti = !filtriAperti }) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Filtri" + if (attivi > 0) " ($attivi attivi)" else "", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                    Text(if (filtriAperti) "Chiudi ▲" else "Apri ▼", color = AC.TextDim, fontSize = 13.sp)
                }
            }
        }
        if (scheda == 2 && filtriAperti) {
            item {
                GlassCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Scelta("Ruolo", listOf("Tutti" to null, "Portiere" to "P", "Difensore" to "D", "Centrocampista" to "C", "Attaccante" to "A"), f.ruolo) { f = f.copy(ruolo = it) }
                        Scelta("Età", listOf("Tutte" to (null to null), "Fino a 21" to (null to 21), "22-28" to (22 to 28), "Da 29" to (29 to null)),
                            f.etaMin to f.etaMax) { f = f.copy(etaMin = it.first, etaMax = it.second) }
                        Scelta("Abilità minima", listOf("Qualsiasi" to 0, "60" to 60, "70" to 70, "80" to 80), f.abilitaMin) { f = f.copy(abilitaMin = it) }
                        Scelta("Potenziale minimo (stimato)", listOf("Qualsiasi" to 0, "70" to 70, "80" to 80, "90" to 90), f.potenzialeMin) { f = f.copy(potenzialeMin = it) }
                        Scelta("Prezzo massimo", listOf("Qualsiasi" to null, "1 M" to 1_000_000L, "5 M" to 5_000_000L, "20 M" to 20_000_000L, "50 M" to 50_000_000L),
                            f.prezzoMax) { f = f.copy(prezzoMax = it) }
                        Scelta("Solo", listOf("Tutti" to 0, "Svincolati" to 1, "In prestito" to 2),
                            if (f.soloSvincolati) 1 else if (f.soloPrestito) 2 else 0) { f = f.copy(soloSvincolati = it == 1, soloPrestito = it == 2) }
                        TextButton(onClick = { piu = !piu }) { Text(if (piu) "Meno filtri ▲" else "Più filtri ▼") }
                        if (piu) {
                            Scelta("Piede", listOf("Tutti" to null, "Destro" to "D", "Mancino" to "S", "Ambidestro" to "A"), f.piede) { f = f.copy(piede = it) }
                            Scelta("Contratto", listOf("Qualsiasi" to null, "Scade entro 1 anno" to 1, "Entro 2 anni" to 2), f.contrattoMax) { f = f.copy(contrattoMax = it) }
                            Scelta("Stipendio massimo", listOf("Qualsiasi" to null, "250 mila" to 250_000L, "1 M" to 1_000_000L, "3 M" to 3_000_000L),
                                f.stipendioMax) { f = f.copy(stipendioMax = it) }
                            Scelta("Carattere (se noto)", listOf<Pair<String, String?>>("Tutti" to null) + Personalita.Tipo.values().map { it.nome to it.nome }, f.carattere) { f = f.copy(carattere = it) }
                            if (nazioni.isNotEmpty()) Scelta("Nazione", listOf<Pair<String, String?>>("Tutte" to null) + nazioni.map { it to it }, f.nazione) { f = f.copy(nazione = it) }
                            if (campionati.isNotEmpty()) Scelta("Campionato", listOf<Pair<String, String?>>("Tutti" to null) + campionati.map { it to it }, f.campionato) { f = f.copy(campionato = it) }
                        }
                        if (attivi > 0) TextButton(onClick = { f = ArchivioScout.Filtro() }) { Text("Azzera i filtri") }
                    }
                }
            }
        }

        if (scheda == 2) item {
            PcAction(onClick = { mirata = true }, modifier = Modifier.fillMaxWidth()) { Text("Manda un osservatore con questi filtri") }
        }
        if (scheda == 2) item {
            PcAction(onClick = { scheda = 1 }, modifier = Modifier.fillMaxWidth()) { Text("Vedi i rapporti filtrati (${lista.size})") }
        }
        if (scheda == 1) item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PcChip(selected = perVoto, onClick = { perVoto = !perVoto }, label = { Text("Per voto", fontSize = 12.sp) })
                PcChip(selected = soloConsigliati, onClick = { soloConsigliati = !soloConsigliati }, label = { Text("Solo consigliati", fontSize = 12.sp) })
                if (attivi > 0) PcChip(selected = true, onClick = { f = ArchivioScout.Filtro() }, label = { Text("Filtri: $attivi ✕", fontSize = 12.sp) })
            }
        }
        if (scheda == 1) item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ArchivioScout.Ordine.values().forEach { o ->
                        PcChip(selected = ordine == o, onClick = {
                            if (ordine == o) decresc = !decresc else { ordine = o; decresc = o != ArchivioScout.Ordine.ETA && o != ArchivioScout.Ordine.NOME && o != ArchivioScout.Ordine.STIPENDIO }
                        }, label = { Text(o.nome + if (ordine == o && o != ArchivioScout.Ordine.NOME) (if (decresc) " ↓" else " ↑") else "", fontSize = 12.sp) })
                    }
                }
                Text("${lista.size} di ${voci.size} giocatori. Tocca di nuovo l'ordine scelto per invertirlo.", style = MaterialTheme.typography.bodySmall, color = AC.TextDim)
            }
        }

        if (scheda != 1) { } else if (voci.isEmpty()) {
            item { Text("L'archivio è vuoto: osserva dei giocatori dal Mercato o dal Vivaio e compariranno qui.", color = AC.TextDim) }
        } else if (lista.isEmpty()) {
            item { Text("Nessun giocatore con questi filtri.", color = AC.TextDim) }
        } else item {
            PaperPanel(Modifier.fillMaxWidth()) {
                lista.forEachIndexed { i, v ->
                    PaperRow(i, Modifier.apriScheda(v.p)) {
                        val g = giudizi[v.p.id]
                        if (g != null) Text(g.voto, Modifier.width(30.dp), color = when (g.peso) { 6, 5 -> Color(0xFF1B8A2E); 4 -> Color(0xFF5B9A1E); 3 -> Color(0xFFC27A00); 2 -> Color(0xFF8A6A00); else -> Color(0xFFB3261E) },
                            fontSize = 16.sp, fontWeight = FontWeight.Black)
                        Column(Modifier.weight(1f)) {
                            Text("${v.p.name} · ${v.p.role} · ${v.p.age} anni", color = AC.PaperText, fontSize = 13.sp,
                                fontWeight = FontWeight.Medium, maxLines = 1)
                            if (g != null) Text(g.testo, color = AC.PaperText, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(riga2(v), color = AC.PaperDim, fontSize = 11.sp, maxLines = 2)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            StelleGiocatore(v.p, 11.sp, Color(0xFFC27A00), Modifier.width(78.dp))
                            if (v.osservazioni > 0) Text("▶ Clip", Modifier.clickable { clip = v }.padding(vertical = 2.dp),
                                color = Color(0xFF1565C0), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(if (v.svincolato) "Svincolato" else money(v.prezzo), color = AC.PaperText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

private fun riga2(v: ArchivioScout.Voce): String {
    val club = if (v.svincolato) "Svincolato" else v.squadra?.name ?: "?"
    val pot = v.forbice?.let { "pot. ${it.first}–${it.last}" } ?: "pot. ?"
    val extra = listOfNotNull(v.carattere, if (v.inPrestito) "in prestito" else null, "${v.osservazioni} oss.")
    return (listOf(club, pot) + extra).joinToString(" · ")
}

/** Riga di scelta con riquadri: una sola voce attiva per volta. */
@Composable
private fun <T> Scelta(titolo: String, opzioni: List<Pair<String, T>>, scelto: T, onScelto: (T) -> Unit) {
    Column {
        Text(titolo, style = MaterialTheme.typography.labelMedium, color = AC.TextDim)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            opzioni.forEach { (nome, valore) ->
                PcChip(selected = scelto == valore, onClick = { onScelto(valore) }, label = { Text(nome, fontSize = 12.sp) })
            }
        }
    }
}
