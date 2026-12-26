package it.androcalcio.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.data.Player
import it.androcalcio.data.Team
import it.androcalcio.engine.Icone
import it.androcalcio.engine.AllStar
import it.androcalcio.engine.Market
import it.androcalcio.ui.components.Avatar
import it.androcalcio.ui.components.Crest
import it.androcalcio.ui.components.SectionTitle
import it.androcalcio.ui.components.Text
import it.androcalcio.ui.theme.AC

/** Lavoro 2: apre la ricerca di squadre e giocatori da qualunque schermata (tasto 🔍 in basso). */
val LocalApriCerca = compositionLocalOf<() -> Unit> { {} }

/** Minuscole e senza accenti, così "Nicolo" trova "Nicolò". */
internal fun normalizzaRicerca(s: String): String =
    java.text.Normalizer.normalize(s.trim().lowercase(), java.text.Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")

private fun siglaRuolo(r: String) = when (r) { "P" -> "POR"; "D" -> "DIF"; "C" -> "MED"; else -> "ATT" }

/**
 * Ricerca unica per nome: squadre e giocatori di tutto il gioco (All Star esclusi).
 * Toccando un risultato si chiude la ricerca e si apre la scheda relativa.
 */
@Composable
fun CercaDialog(squadre: List<Team>, giocatori: List<Player>, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("🔍 Cerca") },
        text = {
            Column(Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                CercaContenuto(squadre, giocatori, onClose)
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("Chiudi") } }
    )
}

/** C2: campo di ricerca e risultati (squadre, nazionali, giocatori), usato dal dialogo 🔍 e dal tab Cerca di Società. */
@Composable
fun CercaContenuto(squadre: List<Team>, giocatori: List<Player>, onClose: () -> Unit) {
    var q by rememberSaveable { mutableStateOf("") }
    val apriSquadra = LocalApriSquadra.current
    val apriGiocatore = LocalApriGiocatore.current
    val apriNazione = LocalApriNazione.current
    val valide = remember(squadre) { squadre.filter { !AllStar.isAllStar(it) } }
    val nomi = remember(valide) { valide.associateBy { it.id } }
    val nazioni = remember(valide) { valide.map { it.nazione }.filter { it.isNotBlank() }.distinct() }
    val chiave = normalizzaRicerca(q)
    val pronto = chiave.length >= 2
    val squadreTrovate = remember(chiave, valide) {
        if (!pronto) emptyList() else valide.filter { normalizzaRicerca(it.name).contains(chiave) }.take(8)
    }
    val nazioniTrovate = remember(chiave, nazioni) {
        if (!pronto) emptyList() else nazioni.filter { normalizzaRicerca(it).contains(chiave) }.take(6)
    }
    var soloIcone by rememberSaveable { mutableStateOf(false) }
    val giocatoriTrovati = remember(chiave, giocatori, nomi, soloIcone) {
        if (soloIcone) giocatori.filter { Icone.di(it.name) != null && (it.teamId in nomi || it.teamId == Market.SVINCOLATO_ID) && normalizzaRicerca(it.name).contains(chiave) }
            .sortedByDescending { it.potential }
        else if (!pronto) emptyList() else giocatori.filter {
            (it.teamId in nomi || it.teamId == Market.SVINCOLATO_ID) && normalizzaRicerca(it.name).contains(chiave)
        }.sortedByDescending { it.overall }.take(20)
    }
    OutlinedTextField(q, { q = it }, Modifier.fillMaxWidth(), label = { Text("Nome di squadra, nazionale o giocatore") }, singleLine = true)
    it.androcalcio.ui.components.PcChip(soloIcone, { soloIcone = !soloIcone }, { Text("★ Icone") })
    if (soloIcone) Text("I campioni del passato che ricominciano da ragazzi: tocca un nome per la scheda e l'offerta.", color = AC.TextDim, fontSize = 12.sp)
    else if (!pronto) Text("Scrivi almeno due lettere. Cerco in tutti i club.", color = AC.TextDim, fontSize = 12.sp)
    else if (squadreTrovate.isEmpty() && nazioniTrovate.isEmpty() && giocatoriTrovati.isEmpty()) Text("Nessun risultato.", color = AC.TextDim, fontSize = 12.sp)
    if (squadreTrovate.isNotEmpty()) {
        SectionTitle("Squadre")
        squadreTrovate.forEach { t ->
            Row(Modifier.fillMaxWidth().clickable { onClose(); apriSquadra(t) }.padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Crest(t, 24.dp)
                Column(Modifier.weight(1f).padding(start = 8.dp)) {
                    Text(t.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                    Text("${t.nazione} · ${t.campionato}", fontSize = 11.sp, color = AC.TextDim, maxLines = 1)
                }
            }
        }
    }
    if (nazioniTrovate.isNotEmpty()) {
        SectionTitle("Nazionali")
        nazioniTrovate.forEach { n ->
            Row(Modifier.fillMaxWidth().clickable { onClose(); apriNazione(n) }.padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text("🏳 $n", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
            }
        }
    }
    if (giocatoriTrovati.isNotEmpty()) {
        SectionTitle("Giocatori")
        giocatoriTrovati.forEach { p ->
            Row(Modifier.fillMaxWidth().clickable { onClose(); apriGiocatore(p) }.padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Avatar(p.name, 30.dp)
                Column(Modifier.weight(1f).padding(start = 8.dp)) {
                    Text(p.name, color = AC.Text, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                    Text("${siglaRuolo(p.role)} · ${p.age} anni · ${nomi[p.teamId]?.name ?: "Svincolato"}",
                        fontSize = 11.sp, color = AC.TextDim, maxLines = 1)
                }
                Text("${p.overall}", fontSize = 13.sp, color = AC.Accent2, fontWeight = FontWeight.Bold)
            }
        }
    }
}
