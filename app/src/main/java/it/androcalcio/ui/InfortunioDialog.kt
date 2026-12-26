package it.androcalcio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.engine.InfortunioLive
import it.androcalcio.engine.Infortuni
import it.androcalcio.engine.LiveMatch
import it.androcalcio.ui.components.Avatar
import it.androcalcio.ui.components.PcAction
import it.androcalcio.ui.components.Text
import it.androcalcio.ui.theme.AC

/** Colore della gravità: giallo, arancio, rosso, rosso scuro. */
internal fun coloreGravita(g: InfortunioLive.Gravita): Color = when (g) {
    InfortunioLive.Gravita.LIEVE -> Color(0xFFFFD54A)
    InfortunioLive.Gravita.MEDIA -> Color(0xFFFF9A3C)
    InfortunioLive.Gravita.GRAVE -> Color(0xFFFF5A4A)
    InfortunioLive.Gravita.GRAVISSIMA -> Color(0xFFD81B3A)
}

/** Un tuo giocatore si è fatto male (26/12, richiesta di Marco): quanto è grave, e decidi tu. */
@Composable
internal fun InfortunioDialog(a: LiveMatch.InfortunioInAttesa, cambi: Int, onCambia: () -> Unit, onTieni: () -> Unit, onEsce: () -> Unit) {
    val r = a.referto; val g = r.gravita; val c = coloreGravita(g)
    AlertDialog(
        onDismissRequest = {},
        title = { Text(if (r.peggiorato) "L'INFORTUNIO È PEGGIORATO" else "INFORTUNIO", fontWeight = FontWeight.Black, fontSize = 18.sp, color = c) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Avatar(a.giocatore.name, 54.dp)
                    Column {
                        androidx.compose.material3.Text(a.giocatore.name, color = AC.Text, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        Text(r.tipo.nome, color = AC.Text, fontSize = 14.sp)
                    }
                }
                Text("Gravità: ${g.nome}", color = c, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (i in 1..4) Box(Modifier.weight(1f).height(9.dp).clip(RoundedCornerShape(4.dp)).background(if (i <= g.tacche) c else Color(0x33FFFFFF)))
                }
                Text("Stop previsto: ${Infortuni.testoGiorni(r.giorni)}", color = AC.Text, fontSize = 13.sp)
                Text(when {
                    !r.resta -> "Non può continuare: deve uscire."
                    g == InfortunioLive.Gravita.LIEVE -> "Può restare: rende un po' meno e rischia poco."
                    g == InfortunioLive.Gravita.MEDIA -> "Può restare, ma rende meno e può peggiorare. Starà fuori più a lungo."
                    else -> "Sconsigliato tenerlo: rende la metà e il rischio di peggiorare è alto."
                }, color = AC.TextDim, fontSize = 13.sp)
                Text(if (cambi > 0) "Cambi rimasti: $cambi" else "Cambi finiti", color = AC.TextDim, fontSize = 12.sp)
            }
        },
        confirmButton = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (cambi > 0) PcAction(onClick = onCambia, modifier = Modifier.fillMaxWidth()) { Text("Scegli chi entra") }
                if (r.resta) PcAction(onClick = onTieni, modifier = Modifier.fillMaxWidth()) { Text("Tienilo in campo") }
                if (cambi <= 0) PcAction(onClick = onEsce, modifier = Modifier.fillMaxWidth()) { Text("Esce: si gioca con uno in meno") }
            }
        }
    )
}
