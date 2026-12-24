package it.androcalcio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import it.androcalcio.ui.components.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.data.SlotInfo
import it.androcalcio.ui.components.PcAction

/**
 * Menu dopo l'intro: solo "Nuova carriera" e "Carica carriera" (decisione di Marco 04/12).
 * [ultima] = nome della squadra della carriera in corso (null se non c'è).
 */
@Composable
fun MenuIniziale(ultima: String?, slots: List<SlotInfo>, onNuova: () -> Unit, onContinua: () -> Unit, onCaricaSlot: (Int) -> Unit) {
    var carica by remember { mutableStateOf(false) }
    var conferma by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Titolone("ANDROCALCIO", 40)
            Text("by Marco & Biagio", Modifier.padding(bottom = 10.dp), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            it.androcalcio.ui.components.BiagioParla(null, null)
            androidx.compose.foundation.layout.Spacer(Modifier.padding(4.dp))
            if (!carica) {
                PcAction(onClick = { if (ultima != null) conferma = true else onNuova() }, modifier = Modifier.fillMaxWidth()) {
                    Text("NUOVA CARRIERA", fontSize = 18.sp, fontWeight = FontWeight.Black)
                }
                PcAction(onClick = { carica = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("CARICA CARRIERA", fontSize = 18.sp, fontWeight = FontWeight.Black)
                }
            } else {
                val pieni = slots.filter { !it.empty }
                if (ultima == null && pieni.isEmpty()) Text("Nessuna carriera salvata.", color = Color.White)
                if (ultima != null) PcAction(onClick = onContinua, modifier = Modifier.fillMaxWidth()) {
                    Text("Ultima carriera: $ultima")
                }
                pieni.forEach { s ->
                    PcAction(onClick = { onCaricaSlot(s.n) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Slot ${s.n}: ${s.teamName} · ${s.season ?: ""} · ${s.date ?: ""}")
                    }
                }
                TextButton(onClick = { carica = false }) { Text("‹ Indietro", color = Color.White) }
            }
        }
    }
    if (conferma) AlertDialog(
        onDismissRequest = { conferma = false },
        title = { Text("Nuova carriera") },
        text = { Text("La carriera in corso ($ultima) sarà cancellata. Se vuoi tenerla, prima salvala in uno slot. Continuare?") },
        confirmButton = { TextButton(onClick = { conferma = false; onNuova() }) { Text("Sì, nuova carriera") } },
        dismissButton = { TextButton(onClick = { conferma = false }) { Text("Annulla") } }
    )
}
