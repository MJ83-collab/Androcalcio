package it.androcalcio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.data.Player
import it.androcalcio.engine.PiazzatiPersonali
import it.androcalcio.engine.PiazzatiPersonali.Angolo
import it.androcalcio.engine.PiazzatiPersonali.Punizione
import it.androcalcio.ui.components.PcChip
import it.androcalcio.ui.components.Text

/**
 * Calci piazzati personalizzati (miglioria 7, 07/12): zona del cross sugli angoli, uomo di riferimento in area e
 * schema delle punizioni. Mostra subito quanto lo schema è adatto ai giocatori (efficacia stimata).
 */
@Composable
fun PiazzatiDialog(xi: List<Player>, attuale: PiazzatiPersonali.Piano?, onSalva: (PiazzatiPersonali.Piano?) -> Unit, onChiudi: () -> Unit) {
    var piano by remember { mutableStateOf(attuale ?: PiazzatiPersonali.Piano()) }
    val battAngolo = xi.filter { it.role != "P" }.maxByOrNull { it.pa }
    val battPunizione = xi.filter { it.role != "P" }.maxByOrNull { it.ti }
    val rifAngolo = PiazzatiPersonali.riferimento(piano, xi, battAngolo)
    val rifPunizione = PiazzatiPersonali.riferimento(piano, xi, battPunizione)
    fun stima(f: Double) = ((f - 1.0) * 100).toInt().let { if (it >= 0) "+$it%" else "$it%" }
    val fAngolo = battAngolo?.let { PiazzatiPersonali.fattore(piano, true, it, rifAngolo) } ?: 1.0
    val fPunizione = battPunizione?.let { PiazzatiPersonali.fattore(piano, false, it, rifPunizione) } ?: 1.0

    AlertDialog(
        onDismissRequest = onChiudi,
        title = { Text("⚽ Calci piazzati personalizzati", fontSize = 16.sp) },
        text = {
            Column(Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Calcio d'angolo: dove va il cross", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Angolo.values().forEach { a -> PcChip(piano.angolo == a, { piano = piano.copy(angolo = a) }, { Text(a.nome, fontSize = 11.sp) }) }
                }
                Text(piano.angolo.spiega, fontSize = 11.sp)
                Text("Punizione: come si batte", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Punizione.values().forEach { p -> PcChip(piano.punizione == p, { piano = piano.copy(punizione = p) }, { Text(p.nome, fontSize = 11.sp) }) }
                }
                Text(piano.punizione.spiega, fontSize = 11.sp)
                Text("Chi colpisce di testa in area", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("Sceglie solo chi colpisce il cross: NON cambia ruoli né formazione. Qui i 5 migliori di testa.", fontSize = 11.sp)
                PcChip(piano.riferimentoId == 0L, { piano = piano.copy(riferimentoId = 0L) }, { Text("Automatico: il migliore di testa", fontSize = 11.sp) })
                xi.filter { it.role != "P" && it.id != battAngolo?.id }.sortedByDescending { PiazzatiPersonali.testa(it) }.take(5).forEach { p ->
                    PcChip(piano.riferimentoId == p.id, { piano = piano.copy(riferimentoId = p.id) }, {
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            it.androcalcio.ui.components.RuoloChip(p.role, p.pos)
                            Text("${p.name} · testa ${PiazzatiPersonali.testa(p)}", fontSize = 11.sp)
                        }
                    })
                }
                Text("Efficacia stimata — angoli ${stima(fAngolo)} (riferimento ${rifAngolo?.name ?: "-"}), punizioni ${stima(fPunizione)}.",
                    fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (fAngolo + fPunizione >= 2.0) Color(0xFF2E7D32) else Color(0xFFC62828))
                Text("Vale solo nelle tue partite. Con il cross il gol va all'uomo di riferimento e l'assist al battitore. I battitori restano quelli scelti in «Altre impostazioni».", fontSize = 11.sp)
            }
        },
        confirmButton = { TextButton(onClick = { onSalva(piano); onChiudi() }) { Text("Usa questi schemi") } },
        dismissButton = { TextButton(onClick = { onSalva(null); onChiudi() }) { Text("Non usarli") } }
    )
}
