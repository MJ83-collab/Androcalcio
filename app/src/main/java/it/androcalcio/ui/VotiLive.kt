package it.androcalcio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.data.Player
import it.androcalcio.data.Team
import it.androcalcio.ui.components.Text
import it.androcalcio.ui.theme.AC

/** Voti e condizione durante la partita, su due colonne come in Football Manager: a sinistra la tua squadra. */
@Composable
fun VotiLive(mia: Team, miei: List<Player>, loro: Team, avversari: List<Player>,
             voto: (Player) -> Double, condizione: (Player) -> Int) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("VOTI E CONDIZIONE", color = AC.NavyText, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
        Text("voto · condizione", color = Color.White, fontSize = 10.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Colonna(mia.shortName, miei, voto, condizione, Modifier.weight(1f))
            Colonna(loro.shortName, avversari, voto, condizione, Modifier.weight(1f))
        }
    }
}

@Composable
private fun Colonna(titolo: String, giocatori: List<Player>, voto: (Player) -> Double, condizione: (Player) -> Int, modifier: Modifier) {
    val ordine = listOf("P", "D", "C", "A")
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(titolo, color = AC.Accent, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
        giocatori.sortedBy { ordine.indexOf(it.role) }.forEach { p ->
            val v = voto(p).coerceIn(3.0, 10.0)
            val c = condizione(p)
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)).background(AC.Surface).padding(horizontal = 5.dp, vertical = 3.dp)) {
                Text("${p.pos.ifEmpty { p.role }} ${p.name}", Modifier.apriScheda(p), color = AC.Text, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("%.1f".format(v), color = if (v >= 7.0) AC.Ok else if (v < 5.5) AC.Danger else AC.Text,
                        fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                    Text("$c%", color = if (c < 70) AC.Danger else if (c < 85) AC.Warn else AC.Ok, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
