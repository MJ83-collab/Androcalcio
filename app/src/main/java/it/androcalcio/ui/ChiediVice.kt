package it.androcalcio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.engine.ParereVice
import it.androcalcio.ui.components.Text

/** Pulsante "Chiedi al vice" (Marco 09/12): sempre disponibile; il parere si calcola solo quando lo si apre. */
@Composable
fun ChiediVice(
    parere: () -> ParereVice.Parere,
    onApplicaXI: () -> Unit = {},
    onApplicaTattica: () -> Unit = {},
    onApplicaLive: (it.androcalcio.engine.AssistenteLive.Azione) -> Unit = {},
    onMossa: (it.androcalcio.engine.ViceTattico.Mossa) -> Unit = {},
    aperto: Boolean,
    onChiudi: () -> Unit
) {
    if (!aperto) return
    val p = parere()
    AlertDialog(
        onDismissRequest = onChiudi,
        title = { Text("🧠 Il vice: ${p.titolo}", fontSize = 16.sp) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                p.punti.forEachIndexed { i, pt ->
                    Column {
                        Text("${i + 1}. ${pt.testo}", fontSize = 13.sp, fontWeight = if (pt.urgenza >= 3) FontWeight.Bold else FontWeight.Normal)
                        when (pt.azione) {
                            ParereVice.Azione.APPLICA_XI -> TextButton(onClick = { onApplicaXI(); onChiudi() }) { Text("Applica l'undici consigliato") }
                            ParereVice.Azione.APPLICA_TATTICA -> TextButton(onClick = { onApplicaTattica(); onChiudi() }) { Text("Applica la tattica") }
                            null -> {}
                        }
                        pt.mossa?.let { m -> TextButton(onClick = { onMossa(m); onChiudi() }) { Text("Applica") } }
                        pt.live?.let { az ->
                            TextButton(onClick = { onApplicaLive(az) }) {
                                Text(if (az is it.androcalcio.engine.AssistenteLive.Azione.Cambio) "Scegli il cambio" else "Applica")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onChiudi) { Text("Chiudi") } }
    )
}

/** Piccolo tasto da mettere in un angolo della schermata. */
@Composable
fun TastoVice(onClick: () -> Unit, modifier: Modifier = Modifier) {
    // Lavoro 0: tondo piccolo e semitrasparente, in basso a destra, per non coprire i giocatori delle liste
    androidx.compose.foundation.layout.Box(
        modifier.padding(end = 8.dp, bottom = 8.dp).size(44.dp)
            .background(androidx.compose.ui.graphics.Color(0xCC0A1A6B), androidx.compose.foundation.shape.CircleShape)
            .border(1.dp, androidx.compose.ui.graphics.Color.White.copy(alpha = 0.6f), androidx.compose.foundation.shape.CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) { Text("🧠", fontSize = 20.sp) }
}
