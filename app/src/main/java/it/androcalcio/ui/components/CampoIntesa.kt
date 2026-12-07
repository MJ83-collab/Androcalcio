package it.androcalcio.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import it.androcalcio.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.data.Player
import it.androcalcio.engine.Formation
import it.androcalcio.engine.Intesa
import it.androcalcio.ui.theme.AC

/** Colori delle linee di intesa: 70+ verde scuro e spessa, 50-69 verde chiaro, 30-49 giallo sottile. */
private val VERDE_SCURO = Color(0xFF1FA34A)
private val VERDE_CHIARO = Color(0xFF9BE07A)
private val GIALLO = Color(0xFFFFD54F)
private fun stileLinea(v: Int): Pair<Color, Float> = when {
    v >= 70 -> VERDE_SCURO to 6f
    v >= 50 -> VERDE_CHIARO to 4f
    else -> GIALLO to 2.5f
}

/**
 * Sezione "Linee di intesa" (stile FM27 Partnership lines): pulsante che mostra o nasconde un campo in più
 * con l'undici e le linee tra i compagni vicini. Il campo di Tattiche di sempre resta com'è.
 * [xi] in ordine di posto del modulo (orderedXI), [intesa] = intesa di oggi per coppia.
 */
@Composable
fun SezioneIntesa(xi: List<Player>, formation: Formation, intesa: Map<Pair<Long, Long>, Int>) {
    var aperta by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        PcButton(if (aperta) "Nascondi linee di intesa" else "Linee di intesa", { aperta = !aperta }, Modifier.fillMaxWidth())
        if (aperta) {
            CampoIntesa(xi, formation, intesa)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Legenda(VERDE_SCURO, 6f, "70+"); Legenda(VERDE_CHIARO, 4f, "50-69"); Legenda(GIALLO, 2.5f, "30-49")
            }
            Text("L'intesa cresce giocando vicini (stesso reparto o reparti accanto) e cala se non giocano insieme. " +
                "Sotto 30 nessuna linea. In partita dà fino a +3% alla squadra.",
                color = AC.TextDim, fontSize = 11.sp)
        }
    }
}

@Composable
private fun Legenda(c: Color, spessore: Float, testo: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.width(22.dp).height((spessore / 2f).dp.coerceAtLeast(1.dp)).background(c))
        Text(testo, color = AC.TextDim, fontSize = 11.sp)
    }
}

@Composable
private fun CampoIntesa(xi: List<Player>, formation: Formation, intesa: Map<Pair<Long, Long>, Int>) {
    val coords = formation.coords()
    // Campo verticale (attacco in alto), come il campo Stile FM: x = larghezza, y = altezza (0..1)
    val punti = xi.mapIndexedNotNull { i, p ->
        val c = coords.getOrNull(i) ?: return@mapIndexedNotNull null
        Intesa.Punto(p.id, p.role, c.second, 0.88f - (c.first - 0.05f) / 0.41f * 0.74f)
    }
    val linee = Intesa.linee(punti, intesa)
    val perId = punti.associateBy { it.id }
    BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(0.78f).clip(RoundedCornerShape(8.dp))
        .border(1.dp, AC.TextDim.copy(alpha = 0.4f), RoundedCornerShape(8.dp))) {
        val w = maxWidth; val h = maxHeight
        Canvas(Modifier.matchParentSize()) {
            val strisce = 10
            for (i in 0 until strisce) drawRect(if (i % 2 == 0) AC.PitchA else AC.PitchB,
                Offset(0f, size.height * i / strisce), Size(size.width, size.height / strisce + 1f))
            val l = Color.White.copy(alpha = 0.5f); val st = Stroke(2.5f)
            drawRect(l, Offset(size.width * 0.04f, size.height * 0.02f), Size(size.width * 0.92f, size.height * 0.96f), style = st)
            drawLine(l, Offset(size.width * 0.04f, size.height * 0.5f), Offset(size.width * 0.96f, size.height * 0.5f), 2.5f)
            drawCircle(l, size.width * 0.12f, Offset(size.width / 2, size.height * 0.5f), style = st)
            drawRect(l, Offset(size.width * 0.27f, size.height * 0.83f), Size(size.width * 0.46f, size.height * 0.15f), style = st)
            // linee di intesa sotto i pallini: prima le più deboli, così le verdi restano sopra
            linee.sortedBy { it.third }.forEach { (a, b, v) ->
                val pa = perId[a] ?: return@forEach; val pb = perId[b] ?: return@forEach
                val (col, sp) = stileLinea(v)
                drawLine(col, Offset(size.width * pa.x, size.height * pa.y), Offset(size.width * pb.x, size.height * pb.y),
                    sp * density / 2f, cap = StrokeCap.Round)
            }
        }
        xi.forEachIndexed { i, p ->
            val pt = perId[p.id] ?: return@forEachIndexed
            Column(Modifier.offset(x = w * pt.x - 30.dp, y = h * pt.y - 14.dp).width(60.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(28.dp).clip(CircleShape).background(AC.Night)
                    .border(2.dp, if (p.role == "P") AC.GoalBanner else AC.Neon, CircleShape),
                    contentAlignment = Alignment.Center) {
                    Text(if (p.numero > 0) "${p.numero}" else "${i + 1}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
                Text(p.name.substringAfterLast(' '), color = Color.White, fontSize = 9.sp, maxLines = 1,
                    overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
            }
        }
    }
}
