package it.androcalcio.ui

import it.androcalcio.ui.components.TrofeoIcona
import it.androcalcio.ui.components.trofeoDa
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import it.androcalcio.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.clickable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import it.androcalcio.ui.components.Avatar
import androidx.compose.ui.unit.sp
import it.androcalcio.data.AlboEntry
import it.androcalcio.data.Convocazione
import it.androcalcio.data.NazionaleStat
import it.androcalcio.data.Player
import it.androcalcio.engine.Market
import it.androcalcio.engine.Nazionali
import it.androcalcio.ui.components.PcButton
import it.androcalcio.ui.components.money

/** Nazionali: offerta, rosa della nazionale allenata, tornei, nazionali e convocazioni della stagione scelta. */
@Composable
fun NazionaleScreen(
    stagioni: List<String>,
    stagione: String,
    onStagione: (String) -> Unit,
    convocazioni: List<Convocazione>,
    nazionale: List<NazionaleStat>,
    albo: List<AlboEntry>,
    mia: String,
    offerta: String,
    candidati: List<Player>,
    rosa: List<Player>,
    onAggiungi: (Player) -> Unit,
    onTogli: (Player) -> Unit,
    onRispondi: (Boolean) -> Unit,
    tutti: List<Player> = emptyList(),
    squadre: Map<Long, String> = emptyMap()
) {
    var schedaNaz by rememberSaveable { mutableStateOf<String?>(null) }
    schedaNaz?.let { nz -> SchedaNazionale(nz, tutti, squadre, naz0 = nazionale, convocazioni = convocazioni, albo = albo, stagione = stagione) { schedaNaz = null } }
    val conv = convocazioni.filter { it.season == stagione }
    val naz = nazionale.filter { it.season == stagione }
    val tornei = albo.filter { it.season == stagione && (it.competizione == "Mondiali" || it.competizione == "Europei") }
    val partite = conv.groupBy { Triple(it.competizione, it.round, it.risultato) }.keys.toList()
    var ruolo by rememberSaveable { mutableStateOf("Tutti") }
    var ordine by rememberSaveable { mutableStateOf("Media") }
    val rosaIds = rosa.map { it.id }.toSet()
    val filtrati = candidati
        .filter { ruolo == "Tutti" || it.role == ruolo }
        .let { l -> if (ordine == "Valore") l.sortedByDescending { Market.value(it) } else l.sortedByDescending { it.overall } }

    LazyColumn(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        item { Text("NAZIONALI", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold) }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(stagioni) { s -> PcButton(s, { onStagione(s) }, main = s == stagione) }
            }
        }
        if (mia.isEmpty() && offerta.isNotEmpty()) {
            item {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("OFFERTA DALLA NAZIONALE", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    Text("La federazione di $offerta ti vuole come ct.", fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PcButton("Accetta", { onRispondi(true) }, Modifier.weight(1f), main = true)
                        PcButton("Rifiuta", { onRispondi(false) }, Modifier.weight(1f))
                    }
                }
            }
        }
        if (mia.isNotEmpty()) {
            item { Text("CT DI ${mia.uppercase()} · rosa ${rosa.size}/${Nazionali.CONVOCATI}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold) }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("Tutti", "P", "D", "C", "A")) { r -> PcButton(r, { ruolo = r }, main = r == ruolo) }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PcButton("Ordina per media", { ordine = "Media" }, main = ordine == "Media")
                    PcButton("Ordina per valore", { ordine = "Valore" }, main = ordine == "Valore")
                }
            }
            items(filtrati) { p ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Avatar(p.name, 28.dp)
                    Text("${p.name} (${p.role}) · media ${p.overall} · ${money(Market.value(p))}",
                        Modifier.weight(1f), fontSize = 12.sp)
                    if (p.id in rosaIds) PcButton("Togli", { onTogli(p) })
                    else PcButton("Aggiungi", { onAggiungi(p) })
                }
            }
        }
        item { Text("TORNEI", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold) }
        items(listOf("Mondiali", "Europei")) { nome ->
            val vincitore = tornei.firstOrNull { it.competizione == nome }?.vincitore
            Row(verticalAlignment = Alignment.CenterVertically) {
                TrofeoIcona(trofeoDa(nome), lato = 34.dp)
                Text("$nome: " + (vincitore?.let { v -> "vince $v" } ?: "non ancora disputati"), fontSize = 13.sp,
                    modifier = Modifier.padding(start = 6.dp))
            }
        }
        item { Text("NAZIONALI DELLA STAGIONE", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold) }
        if (naz.isEmpty()) item { Text("Nessuna convocazione in questa stagione.", fontSize = 12.sp) }
        items(naz.groupBy { it.nazione }.toList().sortedByDescending { (_, v) -> v.sumOf { it.gol } }) { (nazione, righe) ->
            val giocatori = righe.map { it.playerId }.distinct().size
            Text("$nazione · $giocatori convocati · ${righe.sumOf { it.presenze }} presenze · ${righe.sumOf { it.gol }} gol ›",
                fontSize = 13.sp, modifier = Modifier.fillMaxWidth().clickable { schedaNaz = nazione }.padding(vertical = 5.dp))
        }
        item { Text("PARTITE E CONVOCAZIONI", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold) }
        if (partite.isEmpty()) item { Text("Nessuna partita internazionale.", fontSize = 12.sp) }
        items(partite) { (competizione, giornata, risultato) ->
            Column(Modifier.fillMaxWidth()) {
                Text(risultato, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(if (giornata > 0) "$competizione · ${it.androcalcio.engine.Nazionali.descriviTurno(giornata, it.androcalcio.engine.DateGiornate.anno(stagione))}" else competizione, fontSize = 11.sp)
            }
        }
    }
}


/** Scheda della nazionale (Marco 09/12): convocati attuali con club e ruolo, forza, tornei vinti e partite della stagione. */
@Composable
private fun SchedaNazionale(
    nazione: String, tutti: List<Player>, squadre: Map<Long, String>, naz0: List<NazionaleStat>,
    convocazioni: List<Convocazione>, albo: List<AlboEntry>, stagione: String, onChiudi: () -> Unit
) {
    val u21 = Nazionali.isU21(nazione)
    val base = Nazionali.senzaU21(nazione)
    val rosa = tutti.filter { it.nationality == base && (!u21 || it.age <= Nazionali.ETA_U21) }
    val conv = Nazionali.convoca(rosa)
    val stat = naz0.filter { it.season == stagione && it.nazione == nazione }.associateBy { it.playerId }
    val titoli = albo.filter { it.vincitore == nazione && (it.competizione == "Mondiali" || it.competizione == "Europei") }
    val partite = convocazioni.filter { it.season == stagione && it.nazione == nazione }.map { it.risultato }.distinct()
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onChiudi,
        title = { Text(nazione, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Forza (media dei convocati): ${"%.1f".format(Nazionali.forza(rosa))} · giocatori disponibili: ${rosa.size}", fontSize = 12.sp)
                Text("Titoli: " + (if (titoli.isEmpty()) "nessuno" else titoli.joinToString(", ") { "${it.competizione} ${it.season}" }), fontSize = 12.sp)
                Text("CONVOCATI ATTUALI (${conv.size})", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                if (conv.isEmpty()) Text("Nessun convocabile.", fontSize = 12.sp)
                conv.forEach { p ->
                    val st = stat[p.id]
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        it.androcalcio.ui.components.RuoloChip(p.role, p.pos)
                        Column(Modifier.weight(1f)) {
                            Text(p.name, Modifier.apriScheda(p), fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text((squadre[p.teamId] ?: "svincolato") + (st?.let { " · ${it.presenze} pres. ${it.gol} gol" } ?: ""), fontSize = 10.sp)
                        }
                        Text("${p.overall}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
                Text("PARTITE DELLA STAGIONE", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                if (partite.isEmpty()) Text("Nessuna partita.", fontSize = 12.sp)
                partite.forEach { Text(it, fontSize = 12.sp) }
            }
        },
        confirmButton = { androidx.compose.material3.TextButton(onClick = onChiudi) { Text("Chiudi") } }
    )
}
