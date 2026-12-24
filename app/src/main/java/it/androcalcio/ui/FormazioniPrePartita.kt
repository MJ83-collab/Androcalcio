package it.androcalcio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.AndrocalcioViewModel
import it.androcalcio.data.Player
import it.androcalcio.data.Team
import it.androcalcio.engine.Formation
import it.androcalcio.ui.components.PcAction
import it.androcalcio.ui.components.Text

/**
 * Lavoro 6: prima del fischio d'inizio, come PC Calcio 6.
 * Pagina 1: formazioni delle due squadre (titolari, panchina, allenatore e modulo, arbitro, stadio, meteo).
 * Pagina 2: le squadre in campo, ogni giocatore con numero, overall e condizione.
 * "Salta" chiude tutto e si passa alla monetina. Solo partite dal vivo 2D e 3D.
 */
private val BluPc = Color(0xFF0B2A6B)
private val BluPcChiaro = Color(0xFF1C4AA8)
private val GialloPc = Color(0xFFFFD54A)

@Composable
fun FormazioniPrePartita(info: AndrocalcioViewModel.LiveInfo, onFine: () -> Unit) {
    var pagina by remember { mutableStateOf(0) }
    val m = info.m
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(BluPc, Color(0xFF06173D)))).clickable(remember { MutableInteractionSource() }, null) {}) {
        Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (pagina == 0) "FORMAZIONI" else "IN CAMPO", color = GialloPc, fontSize = 20.sp,
                    fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                PcAction(onClick = onFine) { Text("Salta") }
            }
            Text("${m.home.name}  –  ${m.away.name}", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Text("${info.pre.stadio} (${info.pre.capienza} posti) · Arbitro ${m.arbitro.nome}" +
                (if (info.meteo.isNotBlank()) " · ${info.meteo}" else ""),
                color = Color(0xFFB9C9F0), fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            if (info.pre.ex.isNotBlank()) Text(info.pre.ex, color = GialloPc, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Box(Modifier.weight(1f).fillMaxWidth()) {
                if (pagina == 0) Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ColonnaSquadra(m.home, m.homeF, m.xiH, m.benchH, info.pre.allenatoreCasa, info.pre.stileCasa, Modifier.weight(1f))
                    ColonnaSquadra(m.away, m.awayF, m.xiA, m.benchA, info.pre.allenatoreOspiti, info.pre.stileOspiti, Modifier.weight(1f))
                } else CampoPrePartita(m.home, m.away, m.homeF, m.awayF, m.xiH, m.xiA, Modifier.fillMaxSize())
            }
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                if (pagina == 0) PcAction(onClick = { pagina = 1 }) { Text("In campo ▶") }
                else PcAction(onClick = onFine) { Text("Calcio d'inizio ▶") }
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

/** Colore della condizione: verde in forma, giallo così così, rosso stanco. */
private fun coloreCondizione(c: Int) = when { c >= 85 -> Color(0xFF4CE07A); c >= 70 -> Color(0xFFFFD54A); else -> Color(0xFFFF5A4A) }

@Composable
private fun CampoPrePartita(home: Team, away: Team, hf: Formation, af: Formation, xiH: List<Player>, xiA: List<Player>, modifier: Modifier) {
    BoxWithConstraints(modifier) {
        val w = maxWidth; val h = maxHeight
        Canvas(Modifier.fillMaxSize()) {
            // Campo verticale a strisce: ospiti in alto, casa in basso
            val strisce = 10
            for (i in 0 until strisce) drawRect(if (i % 2 == 0) Color(0xFF2E8B3A) else Color(0xFF287A33),
                Offset(0f, size.height * i / strisce), Size(size.width, size.height / strisce + 1f))
            val linea = Color(0xCCFFFFFF); val st = Stroke(2f)
            drawRect(linea, Offset(4f, 4f), Size(size.width - 8f, size.height - 8f), style = st)
            drawLine(linea, Offset(4f, size.height / 2), Offset(size.width - 4f, size.height / 2), 2f)
            drawCircle(linea, size.minDimension * 0.12f, Offset(size.width / 2, size.height / 2), style = st)
            val aw = size.width * 0.5f; val ah = size.height * 0.13f
            drawRect(linea, Offset((size.width - aw) / 2, 4f), Size(aw, ah), style = st)
            drawRect(linea, Offset((size.width - aw) / 2, size.height - 4f - ah), Size(aw, ah), style = st)
        }
        @Composable
        fun Gioc(n: Int, p: Player, x: Float, y: Float, colore: Color) {
            val dot = 26.dp
            Column(Modifier.offset(w * x - 30.dp, h * y - dot / 2).width(60.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(dot).background(colore, CircleShape).border(2.dp, Color.White, CircleShape), contentAlignment = Alignment.Center) {
                    Text("$n", color = if (colore.red + colore.green + colore.blue > 2f) Color.Black else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
                }
                Text(p.name.substringAfterLast(' '), Modifier.apriScheda(p), color = Color.White, fontSize = 9.sp, maxLines = 1, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${p.overall} ", color = GialloPc, fontSize = 9.sp, fontWeight = FontWeight.Black)
                    Box(Modifier.width(24.dp).height(4.dp).background(Color(0x66000000))) {
                        Box(Modifier.fillMaxHeight().width(24.dp * (p.condition.coerceIn(0, 100) / 100f)).background(coloreCondizione(p.condition)))
                    }
                }
            }
        }
        val cc = Color(home.colorPrimary.toInt())
        var co = Color(away.colorPrimary.toInt())
        if (kotlin.math.abs(cc.red - co.red) + kotlin.math.abs(cc.green - co.green) + kotlin.math.abs(cc.blue - co.blue) < 0.45f) co = Color(away.colorSecondary.toInt())
        // coords(): (profondità dalla propria porta, larghezza). Casa in basso, ospiti in alto (specchiati)
        val ch = hf.coords(); val ca = af.coords()
        numbered(xiH, hf).forEachIndexed { i, (n, p) -> ch.getOrNull(i)?.let { (prof, ny) -> Gioc(n, p, ny.coerceIn(0.08f, 0.92f), (1f - prof * 0.95f).coerceIn(0.06f, 0.94f), cc) } }
        numbered(xiA, af).forEachIndexed { i, (n, p) -> ca.getOrNull(i)?.let { (prof, ny) -> Gioc(n, p, (1f - ny).coerceIn(0.08f, 0.92f), (prof * 0.95f).coerceIn(0.06f, 0.94f), co) } }
        Text("Numero, media e barra della condizione (verde in forma, giallo così così, rosso stanco)",
            color = Color.White, fontSize = 9.sp, modifier = Modifier.align(Alignment.BottomCenter).background(Color(0x88000000)).padding(2.dp))
    }
}
