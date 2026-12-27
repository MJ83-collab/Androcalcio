package it.androcalcio.ui

import androidx.compose.foundation.background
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
import it.androcalcio.data.Staff
import it.androcalcio.engine.Fondamentali
import it.androcalcio.engine.Staffing
import it.androcalcio.engine.TrainingPlan
import it.androcalcio.ui.components.GlassCard
import it.androcalcio.ui.components.PaperPanel
import it.androcalcio.ui.components.PaperRow
import it.androcalcio.ui.components.PcChip
import it.androcalcio.ui.components.SectionTitle
import it.androcalcio.ui.components.Stelle
import it.androcalcio.ui.theme.AC

/**
 * Allenamento in stile PC Calcio 7: focus e intensità della squadra, rosa per reparto con stelle, SF (forma),
 * ME (morale) e GA (fondamentale seguito); tocchi un giocatore e vedi i parametri e l'allenatore del fondamentale.
 */
@Composable
fun AllenamentoScreen(
    players: List<Player>, staff: List<Staff>, plan: TrainingPlan, onPlan: (TrainingPlan) -> Unit,
    assegnazioni: Map<String, List<Long>>, onAssegna: (Player, String?) -> Unit,
    onIndietro: () -> Unit, onStaff: () -> Unit, tendenze: Map<Long, Int> = emptyMap(),
    tendenzeFM: Map<Long, it.androcalcio.engine.TendenzaFM.Tendenza> = emptyMap()
) {
    var scelto by remember { mutableStateOf<Long?>(null) }
    val attivi = Fondamentali.validi(assegnazioni, staff, players.map { it.id }.toSet())
    fun allenatore(spec: String) = staff.firstOrNull { it.role == Staffing.TECNICO && it.specialita == spec }
    fun occupati(spec: String) = attivi.values.count { it == Fondamentali.perSpec(spec)?.attr }

    val reparti = listOf("P" to "Portieri", "D" to "Difensori", "C" to "Mediani", "A" to "Attaccanti").filter { (r, _) -> players.any { it.role == r } }
    // 26/12 (Marco): pagine da sfogliare a sinistra e a destra, una per reparto
    it.androcalcio.ui.components.Pagine(listOf("Programma") + reparti.map { it.second }) { pagina ->
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (pagina == 0) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Allenamento", Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall)
                TextButton(onClick = onIndietro) { Text("Indietro") }
            }
        }
        item { GlassCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) { TrainingPicker(plan, onPlan) } } }

        item { SectionTitle("Allenatori dei fondamentali") }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Fondamentali.LISTA.forEach { f ->
                    val a = allenatore(f.spec)
                    val txt = if (a == null) "${f.sigla} vacante" else "${f.sigla} ${occupati(f.spec)}/${Fondamentali.posti(a.skill)}"
                    PcChip(selected = a != null, onClick = { if (a == null) onStaff() }, label = { Text(txt, fontSize = 12.sp) })
                }
            }
        }
        item {
            Text("Ogni allenatore segue un giocatore per stella: quel fondamentale cresce il 50% in più. " +
                "Tocca un posto vacante per assumere dallo Staff.", style = MaterialTheme.typography.bodySmall, color = AC.TextDim)
        }

        } else {
            val (r, titolo) = reparti.getOrNull(pagina - 1) ?: return@LazyColumn
            val gruppo = players.filter { it.role == r }.sortedByDescending { it.overall }
            item { SectionTitle(titolo) }
            item {
                PaperPanel(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
                        Intest("Giocatore", Modifier.weight(1f)); Intest("OVR", Modifier.width(40.dp)); Intest("Valore", Modifier.width(70.dp))
                        Intest("SF", Modifier.width(30.dp)); Intest("ME", Modifier.width(30.dp)); Intest("GA", Modifier.width(30.dp))
                    }
                    gruppo.forEachIndexed { i, p ->
                        val ga = attivi[p.id]?.uppercase() ?: "–"
                        PaperRow(i, Modifier.clickable { scelto = if (scelto == p.id) null else p.id }
                            .then(if (scelto == p.id) Modifier.background(Color(0x332B57C9)) else Modifier)) {
                            Text(p.name, Modifier.weight(1f), color = AC.PaperText, fontSize = 13.sp,
                                fontWeight = if (scelto == p.id) FontWeight.ExtraBold else FontWeight.Medium, maxLines = 1)
                            OvrFreccia(p.overall, tendenze[p.id] ?: 0, Modifier.width(40.dp))
                            it.androcalcio.ui.components.StelleGiocatore(p, 11.sp, Color(0xFFC27A00), Modifier.width(70.dp))
                            NumeroFreccia("${p.fo}", colore(p.fo), tendenzeFM[p.id]?.sf ?: 0, Modifier.width(30.dp))
                            NumeroFreccia("${p.morale}", colore(p.morale), tendenzeFM[p.id]?.morale ?: 0, Modifier.width(30.dp))
                            Text(ga, Modifier.width(30.dp), color = if (ga == "–") AC.PaperDim else Color(0xFF1565C0),
                                fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
            gruppo.firstOrNull { it.id == scelto }?.let { p ->
                item { SchedaParametri(p, attivi[p.id], ::allenatore, ::occupati, onAssegna) }
            }
        }
    }
    }
}

/** Overall del giocatore (sempre il primo valore) con freccia verde in su / rossa in giù se sta migliorando o peggiorando. */
/** Numero con una freccia piccola accanto: ▲ verde sale, ▼ rossa scende, niente se stabile (Marco 09/12). */
@Composable
fun NumeroFreccia(testo: String, colore: Color, tendenza: Int, modifier: Modifier = Modifier, fontSize: androidx.compose.ui.unit.TextUnit = 12.sp) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(testo, color = colore, fontSize = fontSize, fontWeight = FontWeight.Bold)
        if (tendenza > 0) Text("▲", color = Color(0xFF2E7D32), fontSize = 8.sp)
        else if (tendenza < 0) Text("▼", color = Color(0xFFC62828), fontSize = 8.sp)
    }
}

@Composable
fun OvrFreccia(ovr: Int, tendenza: Int, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Text("$ovr", color = colore(it.androcalcio.engine.Scala.piena(ovr)), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
        if (tendenza > 0) Text("▲", color = Color(0xFF2E7D32), fontSize = 10.sp)
        else if (tendenza < 0) Text("▼", color = Color(0xFFC62828), fontSize = 10.sp)
    }
}

@Composable
private fun Intest(t: String, m: Modifier) = Text(t, m, color = AC.PaperDim, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)

private fun colore(v: Int) = when {
    v >= 80 -> Color(0xFF2E7D32)
    v >= 60 -> Color(0xFF101418)
    v >= 45 -> Color(0xFFC27A00)
    else -> Color(0xFFC62828)
}

/** Parametri del giocatore scelto con le stelle e scelta dell'allenatore del fondamentale. */
@Composable
private fun SchedaParametri(
    p: Player, attuale: String?, allenatore: (String) -> Staff?, occupati: (String) -> Int, onAssegna: (Player, String?) -> Unit
) {
    GlassCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("${p.name} · ${p.age} anni", style = MaterialTheme.typography.titleSmall)
            val par = listOf("VE" to p.ve, "RE" to p.re, "AG" to p.ag, "QU" to p.qu, "GM" to p.gm, "EN" to p.en,
                "PA" to p.pa, "DR" to p.dr, "FI" to p.fi, "TI" to p.ti, "RI" to p.ri)
            par.chunked(2).forEach { riga ->
                Row(Modifier.fillMaxWidth()) {
                    riga.forEach { (s, v) ->
                        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            Text(s, Modifier.width(28.dp), fontWeight = FontWeight.ExtraBold, fontSize = 12.sp,
                                color = if (s.lowercase() == attuale) AC.Accent2 else Color.Unspecified)
                            Stelle(Staffing.mezzeStelle(v), 12.sp)
                            Text(" $v", fontSize = 12.sp, color = AC.TextDim)
                        }
                    }
                    if (riga.size == 1) Row(Modifier.weight(1f)) {}
                }
            }
            Text("Allenatore del fondamentale", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PcChip(selected = attuale == null, onClick = { onAssegna(p, null) }, label = { Text("Nessuno", fontSize = 12.sp) })
                Fondamentali.LISTA.forEach { f ->
                    val a = allenatore(f.spec)
                    val mio = attuale == f.attr
                    val libero = a != null && (mio || occupati(f.spec) < Fondamentali.posti(a.skill))
                    PcChip(selected = mio, onClick = { if (libero && !mio) onAssegna(p, f.spec) },
                        label = { Text(f.sigla, fontSize = 12.sp, color = if (libero) Color.Unspecified else Color.Gray) })
                }
            }
            Text("Spenti: allenatore vacante o già al completo.", fontSize = 11.sp, color = AC.TextDim)
        }
    }
}
