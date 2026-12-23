package it.androcalcio.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import it.androcalcio.engine.Urli
import it.androcalcio.ui.components.Text

/** Urla dalla panchina (lavoro 12): 5 scelte, una ogni [Urli.PAUSA] minuti, effetto per [Urli.DURATA] minuti. */
@Composable
fun UrliDialog(attesa: Int, attivo: Urli.Urlo?, onUrla: (Urli.Urlo) -> Unit, onChiudi: () -> Unit) {
    AlertDialog(
        onDismissRequest = onChiudi,
        title = { Text("📣 Urla dalla panchina", fontSize = 16.sp) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                attivo?.let { Text("Ora vale: ${it.nome}", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                if (attesa > 0) Text("Potrai urlare di nuovo tra $attesa minuti.", fontSize = 12.sp, color = Color(0xFFE57373))
                else Text("L'effetto dura ${Urli.DURATA} minuti. Poi devi aspettare ${Urli.PAUSA} minuti.", fontSize = 12.sp)
                Urli.Urlo.entries.forEach { u ->
                    Column(Modifier.fillMaxWidth().clickable(enabled = attesa == 0) { onUrla(u); onChiudi() }.padding(vertical = 4.dp)) {
                        Text(u.nome, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (attesa == 0) Color.Unspecified else Color.Gray)
                        Text(u.spiega, fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onChiudi) { Text("Chiudi") } }
    )
}

/** Parla a un giocatore (lavoro 12): prima scegli chi (con il voto di ora), poi cosa dirgli. */
@Composable
fun ParlaDialog(xi: List<Player>, voto: (Long) -> Double, onParla: (Player, Urli.Parola) -> String?, onChiudi: () -> Unit) {
    var scelto by remember { mutableStateOf<Player?>(null) }
    var esito by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onChiudi,
        title = { Text(scelto?.let { "🗣️ Parla con ${it.name}" } ?: "🗣️ Parla a un giocatore", fontSize = 16.sp) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val e = esito
                val g = scelto
                when {
                    e != null -> Text(e, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    g == null -> xi.forEach { p ->
                        val v = voto(p.id)
                        Row(Modifier.fillMaxWidth().clickable { scelto = p }.padding(vertical = 5.dp)) {
                            Text("${p.role}  ${p.name}", Modifier.weight(1f), fontSize = 13.sp)
                            Text("voto ${"%.1f".format(v)} · morale ${p.morale}", fontSize = 12.sp,
                                color = if (v >= 6.5) Color(0xFF43A047) else if (v < 6.0) Color(0xFFE53935) else Color.Gray)
                        }
                    }
                    else -> Urli.Parola.entries.forEach { w ->
                        Column(Modifier.fillMaxWidth().clickable { esito = onParla(g, w) ?: "Non è più in campo." }.padding(vertical = 4.dp)) {
                            Text(w.nome, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(w.spiega, fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onChiudi) { Text("Chiudi") } },
        dismissButton = { if (scelto != null && esito == null) TextButton(onClick = { scelto = null }) { Text("‹ Indietro") } }
    )
}
