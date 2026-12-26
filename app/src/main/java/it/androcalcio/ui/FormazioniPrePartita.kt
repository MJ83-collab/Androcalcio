package it.androcalcio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.AndrocalcioViewModel
import it.androcalcio.data.Player
import it.androcalcio.data.Team
import it.androcalcio.engine.Formation
import it.androcalcio.ui.components.Crest
import it.androcalcio.ui.components.PcAction
import it.androcalcio.ui.components.Text

/**
 * Lavoro 6: prima del fischio d'inizio, come PC Calcio 6.
 * Pagina 1: formazioni delle due squadre (titolari, panchina, allenatore e modulo, arbitro, stadio, meteo).
 * Pagine 2 e 3: casa e ospiti in campo, una carta per giocatore (24/12, vedi [FormazioneACarte]), con la tattica della tua squadra.
 * "Salta" chiude tutto e si passa alla monetina. Solo partite dal vivo 2D e 3D.
 */
private val BluPc = Color(0xFF0B2A6B)
private val BluPcChiaro = Color(0xFF1C4AA8)
private val GialloPc = Color(0xFFFFD54A)

@Composable
fun FormazioniPrePartita(info: AndrocalcioViewModel.LiveInfo, onFine: () -> Unit) {
    var pagina by remember { mutableStateOf(0) }
    val m = info.m
    val basso = schermoBasso()
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(BluPc, Color(0xFF06173D)))).clickable(remember { MutableInteractionSource() }, null) {}) {
        Column(Modifier.fillMaxSize().padding(if (basso) 6.dp else 10.dp), verticalArrangement = Arrangement.spacedBy(if (basso) 3.dp else 6.dp)) {
            // telefono steso (26/12): titolo, partita e pulsanti su una riga, il resto è tutto campo
            if (basso) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (pagina == 0) "FORMAZIONI" else "IN CAMPO · " + (if (pagina == 1) m.homeF else m.awayF).label, color = GialloPc, fontSize = 16.sp, fontWeight = FontWeight.Black, maxLines = 1)
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    androidx.compose.material3.Text(if (pagina == 0) "${m.home.name}  –  ${m.away.name}" else (if (pagina == 1) m.home else m.away).name.uppercase(), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    Text("${info.pre.stadio} · Arbitro ${m.arbitro.nome}" + (if (info.meteo.isNotBlank()) " · ${info.meteo}" else ""), color = Color(0xFFB9C9F0), fontSize = 10.sp, maxLines = 1)
                }
                PcAction(onClick = onFine) { Text("Salta") }
                if (pagina == 0) PcAction(onClick = { pagina = 1 }) { Text("In campo ▶") }
                else if (pagina == 1) PcAction(onClick = { pagina = 2 }) { Text(if (info.userHome) "Avversari ▶" else "La tua squadra ▶") }
                else PcAction(onClick = onFine) { Text("Avanti ▶") }
            }
            if (!basso) Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (pagina == 0) "FORMAZIONI" else "IN CAMPO · " + (if (pagina == 1) m.homeF else m.awayF).label, color = GialloPc, fontSize = 20.sp,
                    fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                PcAction(onClick = onFine) { Text("Salta") }
            }
            if (!basso) Text("${m.home.name}  –  ${m.away.name}", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            if (!basso) Text("${info.pre.stadio} (${info.pre.capienza} posti) · Arbitro ${m.arbitro.nome}" +
                (if (info.meteo.isNotBlank()) " · ${info.meteo}" else ""),
                color = Color(0xFFB9C9F0), fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            if (info.pre.ex.isNotBlank() && !basso) Text(info.pre.ex, color = GialloPc, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Box(Modifier.weight(1f).fillMaxWidth()) {
                if (pagina == 0) Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ColonnaSquadra(m.home, m.homeF, m.xiH, m.benchH, info.pre.allenatoreCasa, info.pre.stileCasa, Modifier.weight(1f))
                    ColonnaSquadra(m.away, m.awayF, m.xiA, m.benchA, info.pre.allenatoreOspiti, info.pre.stileOspiti, Modifier.weight(1f))
                } else {
                    val casa = pagina == 1; val sq = if (casa) m.home else m.away; val f = if (casa) m.homeF else m.awayF; val xi = if (casa) m.xiH else m.xiA
                    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (!basso) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Crest(sq, 30.dp)
                            Column(Modifier.weight(1f)) {
                                Text(sq.name.uppercase(), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black, maxLines = 1)
                                // la tattica si legge solo della tua squadra
                                if (casa == info.userHome) { val t = remember(m) { m.interpretazione(casa) }; val pc = Math.round(t.grado * 100)
                                    Text(((if (casa) m.homePiano else m.awayPiano)?.stile?.nome ?: "Nessuno stile scelto") + " · Interpretazione $pc%",
                                        color = if (pc >= 65) Color(0xFF4CE07A) else if (pc >= 45) GialloPc else Color(0xFFFF8A6A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                } else Text("La squadra avversaria", color = Color(0xFFB9C9F0), fontSize = 12.sp)
                            }
                        }
                        FormazioneACarte(sq, xi, f, Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(10.dp)))
                    }
                }
            }
            if (!basso) Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                if (pagina == 0) PcAction(onClick = { pagina = 1 }) { Text("In campo ▶") }
                else if (pagina == 1) PcAction(onClick = { pagina = 2 }) { Text(if (info.userHome) "Avversari ▶" else "La tua squadra ▶") }
                else PcAction(onClick = onFine) { Text("Avanti ▶") }
            }
        }
    }
}

@Composable
private fun ColonnaSquadra(t: Team, f: Formation, xi: List<Player>, panchina: List<Player>, allenatore: String, stile: String, modifier: Modifier) {
    val colore = Color(t.colorPrimary.toInt())
    Column(modifier.fillMaxHeight().clip(RoundedCornerShape(8.dp)).background(Color(0x33FFFFFF)).border(1.dp, BluPcChiaro, RoundedCornerShape(8.dp))
        .verticalScroll(rememberScrollState()).padding(6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(12.dp).background(colore, CircleShape).border(1.dp, Color.White, CircleShape))
            Text(" ${t.name.uppercase()}", color = GialloPc, fontSize = 12.sp, fontWeight = FontWeight.Black, maxLines = 1)
        }
        Text("Modulo ${f.label}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text("All. $allenatore ⓘ" + (if (stile.isNotBlank()) " ($stile)" else ""), Modifier.apriAllenatore(t.id), color = Color(0xFFB9C9F0), fontSize = 10.sp, maxLines = 2)
        numbered(xi, f).forEach { (n, p) -> RigaFormazione(n.toString(), p) }
        if (panchina.isNotEmpty()) {
            Text("PANCHINA", color = GialloPc, fontSize = 10.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 4.dp))
            panchina.forEachIndexed { i, p -> RigaFormazione((12 + i).toString(), p, panca = true) }
        }
    }
}

@Composable
private fun RigaFormazione(num: String, p: Player, panca: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(num, color = GialloPc, fontSize = 11.sp, fontWeight = FontWeight.Black, modifier = Modifier.width(20.dp), textAlign = TextAlign.End)
        Text(" ${p.pos.ifEmpty { p.role }}", color = Color(0xFF9FB4E8), fontSize = 9.sp, modifier = Modifier.width(30.dp))
        Text(p.name, color = if (panca) Color(0xFFCCD6F5) else Color.White, fontSize = 11.sp, maxLines = 1,
            fontWeight = if (panca) FontWeight.Normal else FontWeight.Bold, modifier = Modifier.weight(1f).apriScheda(p))
        Text("${p.overall}", color = Color(0xFFFFB74D), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
    }
}
